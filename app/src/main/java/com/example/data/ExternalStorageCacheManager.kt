package com.example.data

import android.content.Context
import android.os.Environment
import android.os.StatFs
import java.io.File

/**
 * Represents a detected app-specific storage volume (internal flash or removable SD card).
 * Uses zero-permission Android app-specific directories (`getExternalFilesDirs` /
 * `getExternalCacheDirs`) for full Google Play compliance.
 */
data class StorageVolumeInfo(
    val label: String,
    val path: String,
    val isRemovableSdCard: Boolean,
    val totalMb: Long,
    val freeMb: Long,
    val cacheUsedMb: Double
)

data class GameStorageSnapshot(
    val preferExternalSd: Boolean,
    val activeLocationLabel: String,
    val activePath: String,
    val isUsingSdCard: Boolean,
    val hasRemovableSdCard: Boolean,
    val maxCacheBudgetMb: Int,
    val activeCacheUsedMb: Double,
    val memoryTierLabel: String = "HD Texture Pool (500 MB)",
    val volumes: List<StorageVolumeInfo>
)

/**
 * Manages optional SD-card / external app-specific storage for high-capacity caches
 * (up to 500 MB on capable devices; leaner cap on Android Lite devices) so players
 * can keep internal storage free while maximizing asset cache performance.
 */
class ExternalStorageCacheManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isPreferSdCardEnabled(): Boolean = runCatching {
        prefs.getBoolean(KEY_PREFER_SD_CARD, true)
    }.getOrDefault(true)

    fun setPreferSdCardEnabled(prefer: Boolean) {
        prefs.edit().putBoolean(KEY_PREFER_SD_CARD, prefer).apply()
    }

    fun inspectStorage(
        lowGraphicsMode: Boolean = false,
        isLowRamDevice: Boolean = false
    ): GameStorageSnapshot {
        val preferSd = isPreferSdCardEnabled()
        val budgetMb = resolveBudgetMb(lowGraphicsMode, isLowRamDevice)
        val tierLabel = resolveMemoryTierLabel(lowGraphicsMode, isLowRamDevice)
        val volumes = mutableListOf<StorageVolumeInfo>()

        val externalCacheDirs: List<File> = runCatching {
            appContext.getExternalCacheDirs().filterNotNull()
        }.getOrDefault(emptyList())

        externalCacheDirs.forEachIndexed { index, dir ->
            val mounted = runCatching {
                Environment.getExternalStorageState(dir) == Environment.MEDIA_MOUNTED
            }.getOrDefault(false)
            if (mounted || dir.exists()) {
                val isRemovable = runCatching {
                    Environment.isExternalStorageRemovable(dir)
                }.getOrDefault(false)
                val stats = readStatFsMb(dir)
                val usedMb = directorySizeBytes(dir) / (1024.0 * 1024.0)
                val label = if (isRemovable) {
                    "SD Card (External)"
                } else if (index == 0) {
                    "Internal Shared Storage"
                } else {
                    "External Volume ${index + 1}"
                }
                volumes.add(
                    StorageVolumeInfo(
                        label = label,
                        path = dir.absolutePath,
                        isRemovableSdCard = isRemovable,
                        totalMb = stats.first,
                        freeMb = stats.second,
                        cacheUsedMb = usedMb
                    )
                )
            }
        }

        // Always include private internal cache directory as a guaranteed fallback
        if (volumes.isEmpty()) {
            val internalDir = appContext.cacheDir
            val stats = readStatFsMb(internalDir)
            val usedMb = directorySizeBytes(internalDir) / (1024.0 * 1024.0)
            volumes.add(
                StorageVolumeInfo(
                    label = "Internal App Storage",
                    path = internalDir.absolutePath,
                    isRemovableSdCard = false,
                    totalMb = stats.first,
                    freeMb = stats.second,
                    cacheUsedMb = usedMb
                )
            )
        }

        val sdVolume = volumes.firstOrNull { it.isRemovableSdCard && it.freeMb >= MIN_SD_FREE_MB }
        val chosen = if (preferSd && sdVolume != null) {
            sdVolume
        } else {
            volumes.maxByOrNull { it.freeMb } ?: volumes.first()
        }

        return GameStorageSnapshot(
            preferExternalSd = preferSd,
            activeLocationLabel = chosen.label,
            activePath = chosen.path,
            isUsingSdCard = chosen.isRemovableSdCard,
            hasRemovableSdCard = volumes.any { it.isRemovableSdCard },
            maxCacheBudgetMb = budgetMb,
            activeCacheUsedMb = chosen.cacheUsedMb,
            memoryTierLabel = tierLabel,
            volumes = volumes
        )
    }

    /**
     * Actively trims oldest cache files when used cache exceeds the active tier budget
     * (64 MB Ultra-Lite, 128 MB Lite, or 500 MB HD Textures / High Performance).
     */
    fun trimCacheToBudget(
        lowGraphicsMode: Boolean = false,
        isLowRamDevice: Boolean = false
    ): Long {
        val budgetBytes = resolveBudgetMb(lowGraphicsMode, isLowRamDevice) * 1024L * 1024L
        val allDirs = buildList {
            add(appContext.cacheDir)
            runCatching { addAll(appContext.getExternalCacheDirs().filterNotNull()) }
        }.distinctBy { it.absolutePath }

        val files = allDirs.flatMap { dir ->
            runCatching {
                dir.walkTopDown().filter { it.isFile }.toList()
            }.getOrDefault(emptyList())
        }.sortedBy { it.lastModified() }

        var totalBytes = files.sumOf { it.length() }
        var freedBytes = 0L
        for (file in files) {
            if (totalBytes <= budgetBytes) break
            val size = file.length()
            if (runCatching { file.delete() }.getOrDefault(false)) {
                totalBytes -= size
                freedBytes += size
            }
        }
        return freedBytes
    }

    /**
     * Resolves the best directory for large audio/texture/voice caches without requiring
     * broad storage permissions. Automatically falls back to internal cache if SD is absent
     * or low on space.
     */
    fun resolveCacheDir(subDirName: String, lowGraphicsMode: Boolean = false): File {
        val snap = inspectStorage(lowGraphicsMode)
        val base = File(snap.activePath)
        val target = File(base, subDirName)
        return runCatching {
            if (!target.exists()) target.mkdirs()
            if (target.exists() && target.canWrite()) target else File(appContext.cacheDir, subDirName).apply { mkdirs() }
        }.getOrElse {
            File(appContext.cacheDir, subDirName).apply { mkdirs() }
        }
    }

    /**
     * Clears app-specific cache files across internal and removable SD card directories.
     */
    fun clearGameCaches(): Long {
        var clearedBytes = 0L
        val allDirs = buildList {
            add(appContext.cacheDir)
            runCatching { addAll(appContext.getExternalCacheDirs().filterNotNull()) }
        }.distinctBy { it.absolutePath }

        allDirs.forEach { dir ->
            runCatching {
                dir.listFiles()?.forEach { child ->
                    clearedBytes += directorySizeBytes(child)
                    child.deleteRecursively()
                }
            }
        }
        return clearedBytes
    }

    private fun readStatFsMb(dir: File): Pair<Long, Long> = runCatching {
        val stat = StatFs(dir.absolutePath)
        val total = stat.totalBytes / (1024L * 1024L)
        val free = stat.availableBytes / (1024L * 1024L)
        total to free
    }.getOrDefault(0L to 0L)

    private fun directorySizeBytes(file: File): Long = runCatching {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    companion object {
        private const val PREFS_NAME = "aetherguild_storage_prefs"
        private const val KEY_PREFER_SD_CARD = "prefer_external_sd_card"
        const val MAX_CACHE_BUDGET_MB = 500
        const val LITE_CACHE_BUDGET_MB = 128
        const val ULTRA_LITE_CACHE_BUDGET_MB = 64
        private const val MIN_SD_FREE_MB = 256L

        fun resolveBudgetMb(lowGraphicsMode: Boolean, isLowRamDevice: Boolean): Int = when {
            isLowRamDevice -> ULTRA_LITE_CACHE_BUDGET_MB
            lowGraphicsMode -> LITE_CACHE_BUDGET_MB
            else -> MAX_CACHE_BUDGET_MB
        }

        fun resolveMemoryTierLabel(lowGraphicsMode: Boolean, isLowRamDevice: Boolean): String = when {
            isLowRamDevice -> "Ultra-Lite Pool (64 MB max)"
            lowGraphicsMode -> "Lite Fast Pool (128 MB max)"
            else -> "HD Textures Pool (500 MB max)"
        }
    }
}
