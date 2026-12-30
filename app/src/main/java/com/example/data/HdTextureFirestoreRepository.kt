package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File

@Keep
@IgnoreExtraProperties
data class HdTextureManifest(
    val textureId: String = "",
    val displayName: String = "",
    val category: String = HdTextureCategory.WORLD.name,
    val mimeType: String = "image/jpeg",
    val totalBytes: Long = 0L,
    val chunkCount: Int = 0,
    val chunkSizeBytes: Int = HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES,
    val sha256: String = "",
    val version: Int = 1,
    val uploadedByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HdTextureChunk(
    val textureId: String = "",
    val index: Int = 0,
    val byteCount: Int = 0,
    val base64Data: String = "",
    val sha256: String = "",
    val uploadedByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class HdPushSummary(
    val totalCatalogCount: Int,
    val uploadedCount: Int,
    val skippedExistingCount: Int,
    val totalBytesUploaded: Long
)

data class HdDownloadSummary(
    val totalTextureCount: Int,
    val downloadedFromFirestoreCount: Int,
    val alreadyCachedCount: Int,
    val pushedMissingToFirestoreCount: Int,
    val totalBytesOnDisk: Long,
    val activeStorageLabel: String
)

/**
 * Uploads chunked HD texture packs to Cloud Firestore (`/hd_textures/{textureId}/chunks/{chunkId}`)
 * and downloads + reassembles them onto external/SD card storage for capable devices.
 */
class HdTextureFirestoreRepository(
    context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    ),
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val appContext = context.applicationContext

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required to sync HD textures through Firestore.")
    }

    /**
     * Pushes all catalog HD texture files to Firestore in <= 180 KB binary chunks.
     * Skips manifests already present in Firestore with matching SHA-256 or owned by another uploader.
     */
    suspend fun pushBundledHdTexturesToFirestore(
        forceUpdateOwned: Boolean = false,
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): Result<HdPushSummary> = withContext(Dispatchers.IO) {
        val collectionPath = COLLECTION_HD_TEXTURES
        var currentPath = collectionPath
        try {
            val uid = requireUserId()
            onProgress(0.04f, "Checking HD texture manifests in Firestore...")
            val existingSnap = db.collection(COLLECTION_HD_TEXTURES).get().await()
            val existingById = existingSnap.documents.mapNotNull { doc ->
                val manifest = runCatching {
                    doc.toObject(HdTextureManifest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.getOrNull() ?: parseManifestFromSnapshot(doc)
                manifest?.let { doc.id to it }
            }.toMap()

            val catalog = HdTextureCatalog.entries
            var uploadedCount = 0
            var skippedCount = 0
            var totalBytesUploaded = 0L

            catalog.forEachIndexed { idx, entry ->
                currentPath = "$COLLECTION_HD_TEXTURES/${entry.textureId}"
                val bytes = appContext.resources.openRawResource(entry.drawableResId).use { it.readBytes() }
                val sha256 = HdTextureCatalog.sha256Hex(bytes)
                val existing = existingById[entry.textureId]

                val alreadyUpToDate = existing != null &&
                    existing.sha256.equals(sha256, ignoreCase = true) &&
                    existing.version >= entry.version &&
                    !forceUpdateOwned
                val ownedByAnotherUser = existing != null && existing.uploadedByUid != uid

                if (alreadyUpToDate || ownedByAnotherUser) {
                    skippedCount += 1
                    val p = ((idx + 1).toFloat() / catalog.size.toFloat()).coerceIn(0.05f, 1f)
                    onProgress(p, "Verified ${entry.displayName} in Firestore (${idx + 1}/${catalog.size})")
                    return@forEachIndexed
                }

                val chunks = HdTextureCatalog.chunkBytes(bytes, HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES)
                val manifestRef = db.collection(COLLECTION_HD_TEXTURES).document(entry.textureId)

                val existingChunksMap = if (existing != null) {
                    runCatching {
                        manifestRef.collection(SUBCOLLECTION_CHUNKS).get().await()
                            .documents.associateBy { it.id }
                    }.getOrDefault(emptyMap())
                } else {
                    emptyMap()
                }

                val isManifestUpdate = existing != null
                val totalOps = chunks.size + 1
                var opsDone = 0

                // Commit up to 12 chunks per WriteBatch so RPC payload stays well under Firestore 10 MB limit
                val chunkBatches = chunks.withIndex().chunked(12)
                for (batchSlice in chunkBatches) {
                    val batch = db.batch()
                    for ((chunkIdx, chunkBytes) in batchSlice) {
                        val chunkId = HdTextureCatalog.chunkDocId(chunkIdx)
                        val chunkRef = manifestRef.collection(SUBCOLLECTION_CHUNKS).document(chunkId)
                        val encoded = HdTextureCatalog.encodeChunkBase64(chunkBytes)
                        val chunkSha = HdTextureCatalog.sha256Hex(chunkBytes)

                        if (existingChunksMap.containsKey(chunkId)) {
                            batch.update(
                                chunkRef,
                                mapOf(
                                    "byteCount" to chunkBytes.size,
                                    "base64Data" to encoded,
                                    "sha256" to chunkSha,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        } else {
                            batch.set(
                                chunkRef,
                                mapOf(
                                    "textureId" to entry.textureId,
                                    "index" to chunkIdx,
                                    "byteCount" to chunkBytes.size,
                                    "base64Data" to encoded,
                                    "sha256" to chunkSha,
                                    "uploadedByUid" to uid,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                        opsDone += 1
                    }
                    batch.commit().await()
                    val subProgress = (idx + (opsDone.toFloat() / totalOps.toFloat())) / catalog.size.toFloat()
                    onProgress(
                        subProgress.coerceIn(0.05f, 0.99f),
                        "Pushing ${entry.displayName} chunks ($opsDone/${chunks.size})..."
                    )
                }

                if (isManifestUpdate) {
                    manifestRef.update(
                        mapOf(
                            "displayName" to entry.displayName.take(80),
                            "category" to entry.category.name,
                            "mimeType" to "image/jpeg",
                            "totalBytes" to bytes.size.toLong(),
                            "chunkCount" to chunks.size,
                            "chunkSizeBytes" to HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES,
                            "sha256" to sha256,
                            "version" to entry.version,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    manifestRef.set(
                        mapOf(
                            "textureId" to entry.textureId,
                            "displayName" to entry.displayName.take(80),
                            "category" to entry.category.name,
                            "mimeType" to "image/jpeg",
                            "totalBytes" to bytes.size.toLong(),
                            "chunkCount" to chunks.size,
                            "chunkSizeBytes" to HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES,
                            "sha256" to sha256,
                            "version" to entry.version,
                            "uploadedByUid" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }

                uploadedCount += 1
                totalBytesUploaded += bytes.size.toLong()
                val p = ((idx + 1).toFloat() / catalog.size.toFloat()).coerceIn(0.05f, 1f)
                onProgress(p, "Pushed ${entry.displayName} to Firestore (${idx + 1}/${catalog.size})")
            }

            onProgress(1f, "All ${catalog.size} HD textures ready in Firestore!")
            Result.success(
                HdPushSummary(
                    totalCatalogCount = catalog.size,
                    uploadedCount = uploadedCount,
                    skippedExistingCount = skippedCount,
                    totalBytesUploaded = totalBytesUploaded
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Downloads chunked HD texture manifests from Firestore into [ExternalStorageCacheManager]
     * (`textures_hd`, SD card when available, up to 500 MB cap). If Firestore does not yet have
     * all catalog HD textures published, publishes missing entries first when [autoPushMissing] is true.
     */
    suspend fun downloadHdTexturesFromFirestore(
        storageManager: ExternalStorageCacheManager,
        isLowRamDevice: Boolean = false,
        autoPushMissing: Boolean = true,
        forceRedownload: Boolean = false,
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): Result<HdDownloadSummary> = withContext(Dispatchers.IO) {
        var currentPath = COLLECTION_HD_TEXTURES
        try {
            requireUserId()
            onProgress(0.03f, "Connecting to Firestore HD Texture Vault...")
            var manifestSnap = db.collection(COLLECTION_HD_TEXTURES).get().await()
            var manifests = manifestSnap.documents.mapNotNull { parseManifestFromSnapshot(it) }
            val existingIds = manifests.map { it.textureId }.toSet()
            val missingCatalogCount = HdTextureCatalog.entries.count { it.textureId !in existingIds }

            var pushedMissingCount = 0
            if (autoPushMissing && missingCatalogCount > 0) {
                val pushRes = pushBundledHdTexturesToFirestore(
                    forceUpdateOwned = false,
                    onProgress = { p, msg ->
                        onProgress((p * 0.42f).coerceIn(0.04f, 0.44f), msg)
                    }
                )
                pushRes.onSuccess { pushedMissingCount = it.uploadedCount }
                pushRes.getOrThrow()
                manifestSnap = db.collection(COLLECTION_HD_TEXTURES).get().await()
                manifests = manifestSnap.documents.mapNotNull { parseManifestFromSnapshot(it) }
            }

            if (manifests.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("No HD textures found in Firestore.")
                )
            }

            val hdDir = storageManager.resolveCacheDir(HD_TEXTURE_SUBDIR, lowGraphicsMode = false)
            val snapBefore = storageManager.inspectStorage(
                lowGraphicsMode = false,
                isLowRamDevice = isLowRamDevice
            )

            val sortedManifests = manifests.sortedBy { it.textureId }
            var downloadedCount = 0
            var alreadyCachedCount = 0
            var totalBytesOnDisk = 0L
            val progressStart = if (pushedMissingCount > 0) 0.45f else 0.08f
            val progressSpan = 0.96f - progressStart

            sortedManifests.forEachIndexed { idx, manifest ->
                currentPath = "$COLLECTION_HD_TEXTURES/${manifest.textureId}"
                val targetFile = File(hdDir, "${manifest.textureId}.jpg")
                val cachedMatches = !forceRedownload &&
                    targetFile.exists() &&
                    targetFile.length() == manifest.totalBytes &&
                    runCatching {
                        HdTextureCatalog.sha256Hex(targetFile.readBytes())
                            .equals(manifest.sha256, ignoreCase = true)
                    }.getOrDefault(false)

                if (cachedMatches) {
                    alreadyCachedCount += 1
                    totalBytesOnDisk += targetFile.length()
                    val p = progressStart + ((idx + 1).toFloat() / sortedManifests.size.toFloat()) * progressSpan
                    onProgress(p, "Cached HD ${manifest.displayName} (${idx + 1}/${sortedManifests.size})")
                    return@forEachIndexed
                }

                currentPath = "$COLLECTION_HD_TEXTURES/${manifest.textureId}/$SUBCOLLECTION_CHUNKS"
                val chunksSnap = db.collection(COLLECTION_HD_TEXTURES)
                    .document(manifest.textureId)
                    .collection(SUBCOLLECTION_CHUNKS)
                    .orderBy("index", Query.Direction.ASCENDING)
                    .get()
                    .await()

                val indexedChunks = chunksSnap.documents.mapNotNull { doc ->
                    val chunkIdx = (doc.getLong("index") ?: doc.get("index") as? Number)?.toInt()
                    val base64 = doc.getString("base64Data")
                    if (chunkIdx != null && !base64.isNullOrEmpty()) chunkIdx to base64 else null
                }

                val assembled = HdTextureCatalog.reassembleAndVerify(
                    indexedBase64Chunks = indexedChunks,
                    expectedSha256 = manifest.sha256,
                    expectedTotalBytes = manifest.totalBytes.toInt()
                ) ?: throw IllegalStateException(
                    "HD texture integrity mismatch for ${manifest.textureId} (${indexedChunks.size}/${manifest.chunkCount} chunks)."
                )

                val tmpFile = File(hdDir, "${manifest.textureId}.jpg.tmp")
                tmpFile.writeBytes(assembled)
                if (targetFile.exists()) targetFile.delete()
                if (!tmpFile.renameTo(targetFile)) {
                    targetFile.writeBytes(assembled)
                    tmpFile.delete()
                }
                downloadedCount += 1
                totalBytesOnDisk += targetFile.length()

                val p = progressStart + ((idx + 1).toFloat() / sortedManifests.size.toFloat()) * progressSpan
                val mbDone = "%.1f".format(totalBytesOnDisk / (1024.0 * 1024.0))
                onProgress(
                    p.coerceIn(progressStart, 0.96f),
                    "Downloaded ${manifest.displayName} ($mbDone MB on ${snapBefore.activeLocationLabel})"
                )
            }

            runCatching {
                val marker = File(hdDir, ".hd_pack_ready")
                marker.writeText(
                    "source=firestore;count=${sortedManifests.size};bytes=$totalBytesOnDisk;storage=${snapBefore.activeLocationLabel}"
                )
            }
            storageManager.trimCacheToBudget(lowGraphicsMode = false, isLowRamDevice = isLowRamDevice)
            HdTextureRuntimeCache.invalidate()

            onProgress(1f, "HD Pack downloaded via Firestore (${sortedManifests.size} textures ready)!")
            Result.success(
                HdDownloadSummary(
                    totalTextureCount = sortedManifests.size,
                    downloadedFromFirestoreCount = downloadedCount,
                    alreadyCachedCount = alreadyCachedCount,
                    pushedMissingToFirestoreCount = pushedMissingCount,
                    totalBytesOnDisk = totalBytesOnDisk,
                    activeStorageLabel = snapBefore.activeLocationLabel
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, currentPath)
            Result.failure(e)
        }
    }

    private fun parseManifestFromSnapshot(doc: DocumentSnapshot): HdTextureManifest? {
        val typed = runCatching {
            doc.toObject(HdTextureManifest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrNull()
        if (typed != null && typed.textureId.isNotBlank() && typed.totalBytes > 0L) return typed

        val raw = doc.data ?: return null
        val textureId = (raw["textureId"] as? String)?.ifBlank { doc.id } ?: return null
        val displayName = (raw["displayName"] as? String) ?: textureId
        val category = (raw["category"] as? String) ?: HdTextureCategory.WORLD.name
        val mimeType = (raw["mimeType"] as? String) ?: "image/jpeg"
        val totalBytes = (raw["totalBytes"] as? Number)?.toLong() ?: return null
        val chunkCount = (raw["chunkCount"] as? Number)?.toInt() ?: return null
        val chunkSizeBytes = (raw["chunkSizeBytes"] as? Number)?.toInt() ?: HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES
        val sha256 = (raw["sha256"] as? String) ?: return null
        val version = (raw["version"] as? Number)?.toInt() ?: 1
        val uploadedByUid = (raw["uploadedByUid"] as? String) ?: ""
        return HdTextureManifest(
            textureId = textureId,
            displayName = displayName,
            category = category,
            mimeType = mimeType,
            totalBytes = totalBytes,
            chunkCount = chunkCount,
            chunkSizeBytes = chunkSizeBytes,
            sha256 = sha256,
            version = version,
            uploadedByUid = uploadedByUid
        )
    }

    companion object {
        const val COLLECTION_HD_TEXTURES = "hd_textures"
        const val SUBCOLLECTION_CHUNKS = "chunks"
        const val HD_TEXTURE_SUBDIR = "textures_hd"
    }
}
