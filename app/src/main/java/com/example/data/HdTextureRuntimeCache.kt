package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * CompositionLocal toggled at MainActivity root so composables automatically switch
 * from bundled fallback drawables to the Firestore-downloaded HD textures cached on
 * SD card / external storage whenever HD mode is active and downloaded.
 */
val LocalUseDownloadedHdTextures = staticCompositionLocalOf { false }

data class CachedHdPackSnapshot(
    val syncedFileCount: Int,
    val totalCatalogCount: Int,
    val totalBytesOnDisk: Long,
    val storageLocationLabel: String
)

/**
 * Bounded in-memory LRU cache + disk resolver for HD texture files downloaded from Firestore
 * into `ExternalStorageCacheManager` (`textures_hd/<textureId>.jpg`).
 */
object HdTextureRuntimeCache {
    private val cacheRevision = AtomicInteger(0)

    // Cap decoded bitmap pool to 24 MB so even high-res vistas stay memory-safe
    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.allocationByteCount / 1024).coerceAtLeast(1)
    }

    fun invalidate() {
        cacheRevision.incrementAndGet()
        bitmapCache.evictAll()
    }

    fun revision(): Int = cacheRevision.get()

    fun resolveCachedFile(context: Context, @DrawableRes drawableResId: Int): File? {
        val entry = HdTextureCatalog.byDrawableResId[drawableResId] ?: return null
        val hdDir = ExternalStorageCacheManager(context)
            .resolveCacheDir(HdTextureFirestoreRepository.HD_TEXTURE_SUBDIR, lowGraphicsMode = false)
        val file = File(hdDir, "${entry.textureId}.jpg")
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun inspectCachedPack(context: Context, isLowRamDevice: Boolean = false): CachedHdPackSnapshot {
        val storage = ExternalStorageCacheManager(context)
        val snap = storage.inspectStorage(lowGraphicsMode = false, isLowRamDevice = isLowRamDevice)
        val hdDir = storage.resolveCacheDir(HdTextureFirestoreRepository.HD_TEXTURE_SUBDIR, lowGraphicsMode = false)
        var count = 0
        var bytes = 0L
        HdTextureCatalog.entries.forEach { entry ->
            val f = File(hdDir, "${entry.textureId}.jpg")
            if (f.exists() && f.length() > 0L) {
                count += 1
                bytes += f.length()
            }
        }
        return CachedHdPackSnapshot(
            syncedFileCount = count,
            totalCatalogCount = HdTextureCatalog.entries.size,
            totalBytesOnDisk = bytes,
            storageLocationLabel = snap.activeLocationLabel
        )
    }

    suspend fun loadOrDecode(context: Context, @DrawableRes drawableResId: Int): ImageBitmap? {
        val entry = HdTextureCatalog.byDrawableResId[drawableResId] ?: return null
        val key = "${entry.textureId}_${cacheRevision.get()}"
        bitmapCache.get(key)?.let { cached ->
            if (!cached.isRecycled) return cached.asImageBitmap()
        }
        return withContext(Dispatchers.IO) {
            val file = resolveCachedFile(context, drawableResId) ?: return@withContext null
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath, opts) }.getOrNull()
                ?: return@withContext null
            bitmapCache.put(key, decoded)
            decoded.asImageBitmap()
        }
    }
}

/**
 * Resolves the Firestore-downloaded HD texture file when [LocalUseDownloadedHdTextures] is true
 * and the cached `.jpg` exists on external/SD storage, falling back cleanly to [painterResource].
 */
@Composable
fun rememberHdPainter(@DrawableRes imageResId: Int): Painter {
    val useDownloadedHd = LocalUseDownloadedHdTextures.current
    val fallbackPainter = painterResource(id = imageResId)
    if (!useDownloadedHd || !HdTextureCatalog.byDrawableResId.containsKey(imageResId)) {
        return fallbackPainter
    }

    val context = LocalContext.current
    val rev = remember(useDownloadedHd, imageResId) { HdTextureRuntimeCache.revision() }
    val hdImageBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = imageResId,
        key2 = useDownloadedHd,
        key3 = rev
    ) {
        value = HdTextureRuntimeCache.loadOrDecode(context, imageResId)
    }

    val loaded = hdImageBitmap
    return if (loaded != null) {
        remember(loaded) { BitmapPainter(loaded) }
    } else {
        fallbackPainter
    }
}
