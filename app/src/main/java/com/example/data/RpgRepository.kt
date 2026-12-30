package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.HeroProfileTokenGuard
import com.example.model.LogCategory
import com.example.model.TownDayPhase
import com.example.model.VillagerMemory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class RpgRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : RpgDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    override fun observeHeroProfile(userId: String): Flow<HeroProfile?> = flow {
        val uid = auth.currentUser?.uid
        if (uid == null || uid != userId) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    val parsed = runCatching {
                        snapshot.toObject(HeroProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                    parsed ?: snapshot.data?.let { raw ->
                        HeroProfileTokenGuard.parseHeroFromMap(snapshot.id, raw)
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override fun observeVillagers(userId: String): Flow<List<VillagerMemory>> = flow {
        val uid = auth.currentUser?.uid
        if (uid == null || uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/villagers"
        emitAll(
            db.collection("users").document(uid).collection("villagers")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val parsed = runCatching {
                            doc.toObject(VillagerMemory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull()
                        parsed ?: doc.data?.let { raw ->
                            HeroProfileTokenGuard.parseVillagerFromMap(doc.id, raw)
                        }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeCreatures(userId: String): Flow<List<AetherCreature>> = flow {
        val uid = auth.currentUser?.uid
        if (uid == null || uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/creatures"
        emitAll(
            db.collection("users").document(uid).collection("creatures")
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val parsed = runCatching {
                            doc.toObject(AetherCreature::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull()
                        parsed ?: doc.data?.let { raw ->
                            HeroProfileTokenGuard.parseCreatureFromMap(doc.id, raw)
                        }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeJournal(userId: String): Flow<List<AdventureLogEntry>> = flow {
        val uid = auth.currentUser?.uid
        if (uid == null || uid != userId) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$uid/journal"
        emitAll(
            db.collection("users").document(uid).collection("journal")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        val parsed = runCatching {
                            doc.toObject(AdventureLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        }.getOrNull()
                        parsed ?: doc.data?.let { raw ->
                            HeroProfileTokenGuard.parseJournalFromMap(doc.id, raw)
                        }
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override suspend fun createInitialHero(
        heroName: String,
        heroClass: HeroClass,
        starterCreature: AetherCreature,
        initialUnlockedTokens: List<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = heroName.trim().take(32).ifBlank { "Aldric" }
            val userDoc = db.collection("users").document(uid)
            val creatureDoc = userDoc.collection("creatures").document()
            docPath = userDoc.path

            val batch = db.batch()
            val creaturePayload = HeroProfileTokenGuard.sanitizeCreatureCreate(starterCreature).toMutableMap().apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.set(creatureDoc, creaturePayload)

            val cleanTokens = (listOf(heroClass.startNodeId) + initialUnlockedTokens)
                .map { it.trim().take(64) }
                .filter { it.isNotEmpty() }
            val heroPayload = mapOf(
                "userId" to uid,
                "heroName" to cleanName,
                "heroClass" to heroClass.name,
                "level" to 1L,
                "xp" to 0L,
                "ap" to 15L,
                "sphereLevels" to 2L,
                "gold" to 140L,
                "powerSpheres" to 3L,
                "manaSpheres" to 2L,
                "abilitySpheres" to 1L,
                "keySpheres" to 1L,
                "activeNodeId" to heroClass.startNodeId.trim().take(64).ifEmpty { "ab_start" },
                "unlockedNodeIds" to HeroProfileTokenGuard.mergeTokens(cleanTokens),
                "townTier" to 1L,
                "townDayPhase" to TownDayPhase.MORNING.name,
                "dungeonsCleared" to 0L,
                "arenaRating" to 1000L,
                "arenaWins" to 0L,
                "activeCreatureId" to creatureDoc.id.take(128),
                "blacksmithXp" to 0L,
                "alchemyXp" to 0L,
                "runeXp" to 0L,
                "tamingXp" to 0L,
                "potionsCount" to 3L,
                "weaponTier" to 1L,
                "charmTier" to 1L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(userDoc, heroPayload)

            val logDoc = userDoc.collection("journal").document()
            val logPayload = HeroProfileTokenGuard.sanitizeJournalFields(
                category = LogCategory.TOWN,
                title = "$cleanName arrived in Oakhaven",
                narration = "Taking up the mantle of ${heroClass.displayName} alongside ${starterCreature.customName.ifBlank { "your partner" }}, you entered the Guildhall."
            ).toMutableMap().apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            batch.set(logDoc, logPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateHeroFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            docPath = userDoc.path
            val payload = HeroProfileTokenGuard.sanitizeHeroUpdates(fields).toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            try {
                userDoc.update(payload).await()
            } catch (permErr: FirebaseFirestoreException) {
                if (permErr.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw permErr
                val snap = userDoc.get().await()
                val existing = snap.data ?: throw permErr
                val extraKeys = existing.keys - HeroProfileTokenGuard.ALLOWED_HERO_DOC_KEYS
                val missingKeys = HeroProfileTokenGuard.ALLOWED_HERO_DOC_KEYS - existing.keys
                if (extraKeys.isNotEmpty() || missingKeys.isNotEmpty()) {
                    // Non-destructively migrate legacy hero doc into the strict 29-key schema
                    // while preserving all player progress, stats, tokens, and companion ID.
                    val cleanCreate = HeroProfileTokenGuard.buildCleanHeroCreateData(uid, existing, fields)
                        .toMutableMap()
                        .apply {
                            put("createdAt", FieldValue.serverTimestamp())
                            put("updatedAt", FieldValue.serverTimestamp())
                        }
                    userDoc.delete().await()
                    userDoc.set(cleanCreate).await()
                } else {
                    val repaired = HeroProfileTokenGuard.buildRepairedHeroMutableFields(existing, fields)
                        .toMutableMap()
                        .apply { put("updatedAt", FieldValue.serverTimestamp()) }
                    userDoc.update(repaired).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun upsertVillagerMemory(
        villagerId: String,
        villagerName: String,
        role: String,
        affinity: Long,
        lastChoiceSummary: String,
        memoryNotes: List<String>,
        lastDialogue: String,
        exists: Boolean
    ): Result<Unit> {
        val safeId = HeroProfileTokenGuard.sanitizeDocId(villagerId, "villager")
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/villagers/$safeId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("villagers").document(safeId)
            docPath = docRef.path
            val cleanFields = HeroProfileTokenGuard.sanitizeVillagerFields(
                villagerName = villagerName,
                role = role,
                affinity = affinity,
                lastChoiceSummary = lastChoiceSummary,
                memoryNotes = memoryNotes,
                lastDialogue = lastDialogue
            )
            val updatePayload = cleanFields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val createPayload = updatePayload.toMutableMap().apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
            }
            if (exists) {
                try {
                    docRef.update(updatePayload).await()
                } catch (err: FirebaseFirestoreException) {
                    if (err.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        docRef.set(createPayload).await()
                    } else {
                        throw err
                    }
                }
            } else {
                try {
                    docRef.set(createPayload).await()
                } catch (err: FirebaseFirestoreException) {
                    // If the document already existed in Firestore despite stale local cache,
                    // update it without touching the immutable createdAt field.
                    if (err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        docRef.update(updatePayload).await()
                    } else {
                        throw err
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (exists) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addCreature(creature: AetherCreature): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/creatures"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("creatures").document()
            docPath = docRef.path
            val payload = HeroProfileTokenGuard.sanitizeCreatureCreate(creature).toMutableMap().apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateCreature(creatureId: String, fields: Map<String, Any>): Result<Unit> {
        val safeId = HeroProfileTokenGuard.sanitizeDocId(creatureId, "")
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/creatures/$safeId"
        return try {
            val uid = requireUserId()
            require(safeId.isNotEmpty()) { "Creature ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("creatures").document(safeId)
            docPath = docRef.path
            val payload = HeroProfileTokenGuard.sanitizeCreatureUpdates(fields).toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteCreature(creatureId: String): Result<Unit> {
        val safeId = HeroProfileTokenGuard.sanitizeDocId(creatureId, "")
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/creatures/$safeId"
        return try {
            val uid = requireUserId()
            require(safeId.isNotEmpty()) { "Creature ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("creatures").document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun addJournalEntry(category: LogCategory, title: String, narration: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/journal"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("journal").document()
            docPath = docRef.path
            val payload = HeroProfileTokenGuard.sanitizeJournalFields(category, title, narration).toMutableMap().apply {
                put("userId", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteHeroSave(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            docPath = userDoc.path
            for (sub in listOf("villagers", "creatures", "journal", "audit_logs")) {
                val snap = runCatching { userDoc.collection(sub).get().await() }.getOrNull()
                snap?.documents?.chunked(400)?.forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
