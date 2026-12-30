package com.example.data

import android.content.Context
import android.util.Log
import androidx.annotation.Keep
import com.example.R
import com.example.model.HeroProfile
import com.example.model.HeroProfileTokenGuard
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class AuditSubsystem(val label: String) {
    GRAPHICS_API("Graphics & API"),
    STORAGE_CACHE("SD & Cache Pool"),
    HD_TEXTURES("HD Textures"),
    CLOUD_SAVE("Save & Auth"),
    AUDIO_VOICE("Audio & Voice")
}

enum class AuditSeverity(val label: String) {
    HEALTHY("OK"),
    REPAIRED("AUTO-FIXED"),
    WARNING("WARN"),
    ERROR("ISSUE")
}

data class SystemAuditIssue(
    val id: String,
    val subsystem: AuditSubsystem,
    val severity: AuditSeverity,
    val title: String,
    val detail: String,
    val workaroundApplied: String? = null
)

data class SystemAuditReport(
    val generatedAtMs: Long,
    val deviceLabel: String,
    val graphicsApiLabel: String,
    val storageLocationLabel: String,
    val hdPackSyncedCount: Int,
    val hdPackTotalCount: Int,
    val cacheUsedMb: Double,
    val cacheBudgetMb: Int,
    val issues: List<SystemAuditIssue>,
    val repairedCount: Int,
    val warningCount: Int,
    val summary: String,
    val aiDiagnosis: String = "",
    val aiRecommendedAction: String = "",
    val cloudSynced: Boolean = false
) {
    fun toCompactIssuesSummary(): String {
        val joined = issues.joinToString(" | ") { issue ->
            val fix = issue.workaroundApplied?.let { " -> Fix: $it" }.orEmpty()
            "[${issue.severity.label}] ${issue.subsystem.label}: ${issue.title}$fix"
        }
        return joined.take(1950)
    }

    fun toShareableReportText(): String = buildString {
        appendLine("=== Riftborn Exile System Audit Report ===")
        appendLine("Device: $deviceLabel")
        appendLine("Graphics API: $graphicsApiLabel")
        appendLine("Storage Pool: $storageLocationLabel (${"%.1f".format(cacheUsedMb)} / $cacheBudgetMb MB)")
        appendLine("HD Texture Pack: $hdPackSyncedCount / $hdPackTotalCount verified")
        appendLine("Auto-Repaired: $repairedCount | Warnings/Issues: $warningCount")
        appendLine("Summary: $summary")
        if (aiDiagnosis.isNotBlank()) {
            appendLine("AI Diagnosis: $aiDiagnosis")
        }
        if (aiRecommendedAction.isNotBlank()) {
            appendLine("Recommended Workaround: $aiRecommendedAction")
        }
        appendLine("Subsystem Log:")
        issues.forEach { issue ->
            appendLine("- [${issue.severity.label}] [${issue.subsystem.label}] ${issue.title}: ${issue.detail}")
            issue.workaroundApplied?.let { appendLine("  Workaround applied: $it") }
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AuditLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceLabel: String = "",
    val graphicsApi: String = "",
    val hdPackSyncedCount: Int = 0,
    val cacheUsedMb: Double = 0.0,
    val repairedCount: Int = 0,
    val warningCount: Int = 0,
    val summary: String = "",
    val aiDiagnosis: String = "",
    val issuesSummary: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CloudAuditRepairResult(
    val auditLogId: String,
    val report: SystemAuditReport,
    val hdRepairNote: String
)

/**
 * Intelligent on-device & cloud-backed System Health Audit and Self-Healing Engine.
 * Inspects Vulkan/OpenGL ES 3.0 fallbacks, Android Lite guards, 500 MB SD/external caches,
 * SHA-256/JPEG HD texture integrity, hero save schema bounds, and audio/TTS fallback states,
 * applies automatic workarounds, persists a local ring-buffer error log, optionally enriches
 * diagnoses via Gemini (`AetherAiEngine`), and syncs logs + repairs HD vault files via Firestore.
 */
class SystemHealthAuditManager(
    context: Context,
    private val authProvider: () -> FirebaseAuth? = { runCatching { Firebase.auth }.getOrNull() }
) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun runDeterministicAuditAndRepair(
        perfManager: DevicePerformanceManager,
        storageManager: ExternalStorageCacheManager,
        savedHero: HeroProfile? = null,
        isGuest: Boolean = true,
        voiceError: String? = null,
        musicMuted: Boolean = false
    ): SystemAuditReport = withContext(Dispatchers.IO) {
        val issues = mutableListOf<SystemAuditIssue>()
        var repairedCount = 0
        var warningCount = 0

        // 1. Hardware, Vulkan / GLES 3.0 Fallback & Android Lite Auto-Guard
        val hw = perfManager.inspectHardware()
        val perfState = perfManager.state.value
        if (hw.isLiteHardware && perfState.preference == GraphicsModePreference.AUTO &&
            (perfState.animationsEnabled || !perfState.lowGraphicsMode)
        ) {
            perfManager.applyAiRecommendation(
                turnOffAnimations = true,
                useLowGraphics = true,
                reason = "Audit Auto-Guard: Lite hardware (${hw.totalRamMb}MB RAM) switched to 480p low-graphics."
            )
            repairedCount += 1
            issues += SystemAuditIssue(
                id = "gfx_lite_guard",
                subsystem = AuditSubsystem.GRAPHICS_API,
                severity = AuditSeverity.REPAIRED,
                title = "Engaged Android Lite Protection",
                detail = "Low-spec device (${hw.totalRamMb}MB RAM, ${hw.cpuCores} cores) still had animations enabled.",
                workaroundApplied = "Disabled heavy animations and forced 480p low-graphics mode."
            )
        } else if (hw.graphicsApi == GraphicsApiBackend.SOFTWARE_LITE_FALLBACK) {
            warningCount += 1
            issues += SystemAuditIssue(
                id = "gfx_software_fallback",
                subsystem = AuditSubsystem.GRAPHICS_API,
                severity = AuditSeverity.WARNING,
                title = "Software Lite Compatibility Active",
                detail = "Neither Vulkan nor OpenGL ES 3.0 reported active by hardware driver.",
                workaroundApplied = "Kept Canvas Lite static-frame fallback engaged."
            )
        } else {
            issues += SystemAuditIssue(
                id = "gfx_api_ok",
                subsystem = AuditSubsystem.GRAPHICS_API,
                severity = AuditSeverity.HEALTHY,
                title = "${hw.graphicsApi.label} Ready",
                detail = "${hw.modelLabel} (${hw.totalRamMb}MB RAM, ${hw.cpuCores} cores) • ${perfState.animationResolution.label}"
            )
        }

        // 2. Storage & SD Card Cache Sweeper (64 MB / 128 MB / 500 MB tiers)
        var storageSnap = storageManager.inspectStorage(
            lowGraphicsMode = perfManager.state.value.lowGraphicsMode,
            isLowRamDevice = hw.isLowRamFlag
        )
        val removedTmpCount = cleanOrphanedTempFiles()
        if (removedTmpCount > 0) {
            repairedCount += 1
            issues += SystemAuditIssue(
                id = "storage_tmp_cleanup",
                subsystem = AuditSubsystem.STORAGE_CACHE,
                severity = AuditSeverity.REPAIRED,
                title = "Cleaned $removedTmpCount Interrupted Cache Temp File(s)",
                detail = "Detected incomplete *.tmp artifacts from interrupted downloads.",
                workaroundApplied = "Removed stale temp files and reclaimed disk space."
            )
        }
        val activeVol = storageSnap.volumes.firstOrNull { it.path == storageSnap.activePath }
        val isOverBudget = storageSnap.activeCacheUsedMb > storageSnap.maxCacheBudgetMb * 0.95
        val isLowDisk = activeVol != null && activeVol.freeMb in 1L..96L
        if (isOverBudget || isLowDisk) {
            val freed = storageManager.trimCacheToBudget(
                lowGraphicsMode = perfManager.state.value.lowGraphicsMode,
                isLowRamDevice = hw.isLowRamFlag
            )
            storageSnap = storageManager.inspectStorage(
                lowGraphicsMode = perfManager.state.value.lowGraphicsMode,
                isLowRamDevice = hw.isLowRamFlag
            )
            repairedCount += 1
            val freedMb = "%.1f".format(freed / (1024.0 * 1024.0))
            issues += SystemAuditIssue(
                id = "storage_trim",
                subsystem = AuditSubsystem.STORAGE_CACHE,
                severity = AuditSeverity.REPAIRED,
                title = "Cache Budget Auto-Trimmed ($freedMb MB Freed)",
                detail = "Active cache neared ${storageSnap.maxCacheBudgetMb} MB cap or low free space.",
                workaroundApplied = "Evicted oldest cache entries cleanly."
            )
        } else {
            issues += SystemAuditIssue(
                id = "storage_ok",
                subsystem = AuditSubsystem.STORAGE_CACHE,
                severity = AuditSeverity.HEALTHY,
                title = "${storageSnap.activeLocationLabel} Healthy",
                detail = "${"%.1f".format(storageSnap.activeCacheUsedMb)} / ${storageSnap.maxCacheBudgetMb} MB used" +
                    if (storageSnap.hasRemovableSdCard) " • SD card mounted" else " • Internal fallback ready"
            )
        }

        // 3. HD Texture Pack Integrity & Bundled Fallback Guard
        val hdDir = storageManager.resolveCacheDir(HdTextureFirestoreRepository.HD_TEXTURE_SUBDIR, lowGraphicsMode = false)
        var removedCorruptHd = 0
        var validHdCount = 0
        var validHdBytes = 0L
        HdTextureCatalog.entries.forEach { entry ->
            val file = File(hdDir, "${entry.textureId}.jpg")
            if (file.exists()) {
                if (isValidJpegFile(file)) {
                    validHdCount += 1
                    validHdBytes += file.length()
                } else if (runCatching { file.delete() }.getOrDefault(false)) {
                    removedCorruptHd += 1
                }
            }
        }
        if (removedCorruptHd > 0) {
            HdTextureRuntimeCache.invalidate()
            repairedCount += 1
            issues += SystemAuditIssue(
                id = "hd_corrupt_purged",
                subsystem = AuditSubsystem.HD_TEXTURES,
                severity = AuditSeverity.REPAIRED,
                title = "Purged $removedCorruptHd Corrupt HD Texture File(s)",
                detail = "Invalid or zero-byte JPEG files failed header integrity validation.",
                workaroundApplied = "Deleted corrupt cache files; safe bundled artwork fallback engaged."
            )
        }
        if (perfManager.state.value.hdTexturesInstalled && validHdCount == 0) {
            perfManager.setHdTexturesInstalled(false)
            HdTextureRuntimeCache.invalidate()
            repairedCount += 1
            issues += SystemAuditIssue(
                id = "hd_flag_reconciled",
                subsystem = AuditSubsystem.HD_TEXTURES,
                severity = AuditSeverity.REPAIRED,
                title = "Reset Stale HD Texture Flag",
                detail = "HD pack was marked installed, but cached files were cleared by OS/user.",
                workaroundApplied = "Switched renderer safely back to bundled assets until re-downloaded."
            )
        } else if (!hw.isLiteHardware && validHdCount in 1 until HdTextureCatalog.entries.size) {
            warningCount += 1
            issues += SystemAuditIssue(
                id = "hd_partial_pack",
                subsystem = AuditSubsystem.HD_TEXTURES,
                severity = AuditSeverity.WARNING,
                title = "Partial HD Pack ($validHdCount/${HdTextureCatalog.entries.size} Verified)",
                detail = "Remaining textures use crisp bundled fallback until Firestore repair completes.",
                workaroundApplied = "Missing files automatically fall back to bundled art."
            )
        } else {
            issues += SystemAuditIssue(
                id = "hd_ok",
                subsystem = AuditSubsystem.HD_TEXTURES,
                severity = AuditSeverity.HEALTHY,
                title = if (validHdCount >= HdTextureCatalog.entries.size) {
                    "All ${HdTextureCatalog.entries.size} HD Textures Verified (${"%.1f".format(validHdBytes / (1024.0 * 1024.0))} MB)"
                } else {
                    "Bundled Fallback Art Ready ($validHdCount/${HdTextureCatalog.entries.size} cached HD)"
                },
                detail = "Zero broken asset references; ${if (hw.isLiteHardware) "Lite mode protects RAM." else "Firestore HD sync ready."}"
            )
        }

        // 4. Cloud Save & Auth Integrity Check
        if (savedHero != null) {
            val rawMap = mapOf<String, Any>(
                "heroName" to savedHero.heroName,
                "heroClass" to savedHero.heroClass,
                "level" to savedHero.level,
                "xp" to savedHero.xp,
                "ap" to savedHero.ap,
                "sphereLevels" to savedHero.sphereLevels,
                "gold" to savedHero.gold,
                "powerSpheres" to savedHero.powerSpheres,
                "manaSpheres" to savedHero.manaSpheres,
                "abilitySpheres" to savedHero.abilitySpheres,
                "keySpheres" to savedHero.keySpheres,
                "activeNodeId" to savedHero.activeNodeId,
                "unlockedNodeIds" to savedHero.unlockedNodeIds,
                "townTier" to savedHero.townTier,
                "townDayPhase" to savedHero.townDayPhase,
                "dungeonsCleared" to savedHero.dungeonsCleared,
                "arenaRating" to savedHero.arenaRating,
                "arenaWins" to savedHero.arenaWins,
                "activeCreatureId" to savedHero.activeCreatureId,
                "blacksmithXp" to savedHero.blacksmithXp,
                "alchemyXp" to savedHero.alchemyXp,
                "runeXp" to savedHero.runeXp,
                "tamingXp" to savedHero.tamingXp,
                "potionsCount" to savedHero.potionsCount,
                "weaponTier" to savedHero.weaponTier,
                "charmTier" to savedHero.charmTier
            )
            val sanitized = HeroProfileTokenGuard.sanitizeHeroUpdates(rawMap, savedHero.heroClassEnum().startNodeId)
            val diffKeys = sanitized.filter { (k, v) -> rawMap[k] != v }.keys
            if (diffKeys.isNotEmpty()) {
                warningCount += 1
                issues += SystemAuditIssue(
                    id = "save_bounds_drift",
                    subsystem = AuditSubsystem.CLOUD_SAVE,
                    severity = AuditSeverity.WARNING,
                    title = "Hero Save Field Bounds Notice (${diffKeys.size})",
                    detail = "Fields needing schema clamping: ${diffKeys.joinToString(", ")}.",
                    workaroundApplied = "Sanitized automatically prior to cloud writes."
                )
            } else {
                issues += SystemAuditIssue(
                    id = "save_ok",
                    subsystem = AuditSubsystem.CLOUD_SAVE,
                    severity = AuditSeverity.HEALTHY,
                    title = if (isGuest) "Guest Save Verified" else "Cloud Save & Auth Verified",
                    detail = "${savedHero.heroName} (Lv.${savedHero.level}, ${savedHero.unlockedNodeIds.size}/600 tokens)"
                )
            }
        } else {
            issues += SystemAuditIssue(
                id = "save_empty",
                subsystem = AuditSubsystem.CLOUD_SAVE,
                severity = AuditSeverity.HEALTHY,
                title = if (isGuest) "Ready for New Local Hero" else "Google Auth Ready for Cloud Save",
                detail = "No active hero slot created yet."
            )
        }

        // 5. Audio & Neural Voice Fallback Verification
        if (!voiceError.isNullOrBlank()) {
            warningCount += 1
            issues += SystemAuditIssue(
                id = "audio_voice_err",
                subsystem = AuditSubsystem.AUDIO_VOICE,
                severity = AuditSeverity.WARNING,
                title = "Voice Synthesizer Fallback Active",
                detail = voiceError.take(140),
                workaroundApplied = "On-screen subtitles & SFX cues keep story readable."
            )
        } else {
            issues += SystemAuditIssue(
                id = "audio_ok",
                subsystem = AuditSubsystem.AUDIO_VOICE,
                severity = AuditSeverity.HEALTHY,
                title = "Audio & Voice Subsystems Ready",
                detail = if (musicMuted) "Music muted by player; SFX & subtitles healthy." else "Ambient synth, SFX & Gemini TTS pipeline ready."
            )
        }

        val summary = when {
            repairedCount > 0 && warningCount == 0 -> "Self-healed $repairedCount item(s); all subsystems healthy."
            repairedCount > 0 || warningCount > 0 -> "Auto-repaired $repairedCount item(s) with $warningCount advisory notice(s)."
            else -> "All 5 core subsystems passed inspection with zero errors."
        }

        val report = SystemAuditReport(
            generatedAtMs = System.currentTimeMillis(),
            deviceLabel = hw.modelLabel.take(78),
            graphicsApiLabel = hw.graphicsApi.label.take(58),
            storageLocationLabel = storageSnap.activeLocationLabel,
            hdPackSyncedCount = validHdCount,
            hdPackTotalCount = HdTextureCatalog.entries.size,
            cacheUsedMb = storageSnap.activeCacheUsedMb,
            cacheBudgetMb = storageSnap.maxCacheBudgetMb,
            issues = issues,
            repairedCount = repairedCount,
            warningCount = warningCount,
            summary = summary.take(390)
        )
        persistLocalReport(report)
        report
    }

    suspend fun enrichWithAiDiagnosis(
        report: SystemAuditReport,
        aiEngine: AetherAiEngine,
        perfManager: DevicePerformanceManager
    ): SystemAuditReport {
        val hw = perfManager.inspectHardware()
        val promptSnapshot = buildString {
            appendLine("Device: ${report.deviceLabel}, RAM: ${hw.totalRamMb}MB (avail ${hw.availableRamMb}MB), cores: ${hw.cpuCores}, lowRamFlag: ${hw.isLowRamFlag}")
            appendLine("Graphics: ${report.graphicsApiLabel}, AnimationsOn: ${perfManager.state.value.animationsEnabled}, LowGfx: ${perfManager.state.value.lowGraphicsMode}")
            appendLine("Storage: ${report.storageLocationLabel}, Used: ${"%.1f".format(report.cacheUsedMb)}/${report.cacheBudgetMb}MB, HD Textures: ${report.hdPackSyncedCount}/${report.hdPackTotalCount}")
            appendLine("Audit Summary: ${report.summary}")
            appendLine("Findings: ${report.toCompactIssuesSummary()}")
        }
        val aiRes = aiEngine.analyzeSystemDiagnostics(promptSnapshot)
        return aiRes.fold(
            onSuccess = { analysis ->
                if (analysis.suggestLiteMode && perfManager.state.value.preference == GraphicsModePreference.AUTO) {
                    perfManager.applyAiRecommendation(
                        turnOffAnimations = true,
                        useLowGraphics = true,
                        reason = "AI Audit advised Lite graphics protection: ${analysis.headline}"
                    )
                }
                report.copy(
                    aiDiagnosis = analysis.headline,
                    aiRecommendedAction = analysis.recommendedAction
                ).also { persistLocalReport(it) }
            },
            onFailure = {
                val localFallbackAction = if (report.warningCount > 0) {
                    "Run Firestore Storage Repair while signed in, or keep Lite/Bundled fallbacks active."
                } else {
                    "All subsystems verified locally; no manual changes required."
                }
                report.copy(
                    aiDiagnosis = report.summary,
                    aiRecommendedAction = localFallbackAction
                )
            }
        )
    }

    /**
     * Sends the latest audit error log to owner-scoped `/users/{uid}/audit_logs/{logId}`
     * and repairs Firestore HD texture storage (`/hd_textures`) + local SD cache parity.
     */
    suspend fun sendAuditLogAndRepairFirestoreStorage(
        report: SystemAuditReport,
        perfManager: DevicePerformanceManager,
        storageManager: ExternalStorageCacheManager,
        onProgress: (Float, String) -> Unit = { _, _ -> }
    ): Result<CloudAuditRepairResult> = withContext(Dispatchers.IO) {
        val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        var currentPath = "users"
        try {
            val currentAuth = authProvider()
            val uid = currentAuth?.currentUser?.uid
                ?: throw IllegalStateException("Google Sign-In is required to upload audit logs and repair Firestore storage.")
            val logsCollection = db.collection("users").document(uid).collection("audit_logs")
            val logDoc = logsCollection.document()
            currentPath = logDoc.path

            onProgress(0.15f, "Uploading diagnostic audit log to Firestore...")
            val payload = mapOf(
                "userId" to uid,
                "deviceLabel" to report.deviceLabel.ifBlank { "Android Device" }.take(80),
                "graphicsApi" to report.graphicsApiLabel.ifBlank { "OpenGL ES 3.0" }.take(60),
                "hdPackSyncedCount" to report.hdPackSyncedCount.coerceIn(0, 128),
                "cacheUsedMb" to report.cacheUsedMb.coerceIn(0.0, 4096.0),
                "repairedCount" to report.repairedCount.coerceIn(0, 256),
                "warningCount" to report.warningCount.coerceIn(0, 256),
                "summary" to report.summary.ifBlank { "Audit completed." }.take(400),
                "aiDiagnosis" to report.aiDiagnosis.take(1200),
                "issuesSummary" to report.toCompactIssuesSummary().take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            logDoc.set(payload).await()

            onProgress(0.35f, "Verifying & repairing Firestore HD Texture Vault...")
            val hdRepo = HdTextureFirestoreRepository(appContext, db = db, auth = currentAuth)
            val hw = perfManager.inspectHardware()
            var hdNote = ""

            if (!hw.isLiteHardware) {
                val dlSummary = hdRepo.downloadHdTexturesFromFirestore(
                    storageManager = storageManager,
                    isLowRamDevice = hw.isLowRamFlag,
                    autoPushMissing = true,
                    forceRedownload = false
                ) { p, msg ->
                    onProgress((0.35f + p * 0.60f).coerceIn(0.35f, 0.96f), msg)
                }.getOrThrow()
                if (dlSummary.totalTextureCount >= HdTextureCatalog.entries.size) {
                    perfManager.setHdTexturesInstalled(true)
                }
                hdNote = "Repaired Firestore Vault (${dlSummary.pushedMissingToFirestoreCount} pushed, ${dlSummary.downloadedFromFirestoreCount} downloaded, ${dlSummary.alreadyCachedCount} cached)."
            } else {
                val pushSummary = hdRepo.pushBundledHdTexturesToFirestore(forceUpdateOwned = false) { p, msg ->
                    onProgress((0.35f + p * 0.60f).coerceIn(0.35f, 0.96f), msg)
                }.getOrThrow()
                hdNote = "Lite device preserved local cache; verified Firestore HD Vault (${pushSummary.uploadedCount} pushed, ${pushSummary.skippedExistingCount} verified)."
            }

            val updatedReport = report.copy(
                hdPackSyncedCount = HdTextureRuntimeCache.inspectCachedPack(appContext, hw.isLowRamFlag).syncedFileCount,
                cloudSynced = true,
                aiDiagnosis = report.aiDiagnosis.ifBlank { hdNote }.take(1200)
            )
            persistLocalReport(updatedReport)

            runCatching {
                logDoc.update(
                    mapOf(
                        "aiDiagnosis" to updatedReport.aiDiagnosis.take(1200),
                        "summary" to hdNote.take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            onProgress(1f, hdNote)
            Result.success(
                CloudAuditRepairResult(
                    auditLogId = logDoc.id,
                    report = updatedReport,
                    hdRepairNote = hdNote
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun fetchRecentCloudAuditLogs(userId: String, limit: Long = 8L): Result<List<AuditLogEntry>> =
        withContext(Dispatchers.IO) {
            val uid = authProvider()?.currentUser?.uid
            val path = "users/$userId/audit_logs"
            if (uid.isNullOrBlank() || uid != userId) {
                return@withContext Result.failure(IllegalStateException("Google Sign-In required to read cloud audit logs."))
            }
            try {
                val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
                val snap = db.collection("users").document(uid).collection("audit_logs")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(limit)
                    .get()
                    .await()
                val items = snap.documents.mapNotNull { parseAuditLog(it) }
                Result.success(items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, path)
                Result.failure(e)
            }
        }

    fun loadLocalAuditHistory(): List<SystemAuditReport> {
        val raw = runCatching { prefs.getString(KEY_HISTORY_JSON, null) }.getOrNull() ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val issuesArr = obj.optJSONArray("issues") ?: JSONArray()
                    val issues = buildList {
                        for (j in 0 until issuesArr.length()) {
                            val io = issuesArr.optJSONObject(j) ?: continue
                            add(
                                SystemAuditIssue(
                                    id = io.optString("id"),
                                    subsystem = AuditSubsystem.entries.firstOrNull { it.name == io.optString("subsystem") }
                                        ?: AuditSubsystem.GRAPHICS_API,
                                    severity = AuditSeverity.entries.firstOrNull { it.name == io.optString("severity") }
                                        ?: AuditSeverity.HEALTHY,
                                    title = io.optString("title"),
                                    detail = io.optString("detail"),
                                    workaroundApplied = io.optString("workaround").takeIf { it.isNotBlank() }
                                )
                            )
                        }
                    }
                    add(
                        SystemAuditReport(
                            generatedAtMs = obj.optLong("generatedAtMs"),
                            deviceLabel = obj.optString("deviceLabel"),
                            graphicsApiLabel = obj.optString("graphicsApiLabel"),
                            storageLocationLabel = obj.optString("storageLocationLabel"),
                            hdPackSyncedCount = obj.optInt("hdPackSyncedCount"),
                            hdPackTotalCount = obj.optInt("hdPackTotalCount", HdTextureCatalog.entries.size),
                            cacheUsedMb = obj.optDouble("cacheUsedMb", 0.0),
                            cacheBudgetMb = obj.optInt("cacheBudgetMb", 128),
                            issues = issues,
                            repairedCount = obj.optInt("repairedCount"),
                            warningCount = obj.optInt("warningCount"),
                            summary = obj.optString("summary"),
                            aiDiagnosis = obj.optString("aiDiagnosis"),
                            aiRecommendedAction = obj.optString("aiRecommendedAction"),
                            cloudSynced = obj.optBoolean("cloudSynced", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistLocalReport(report: SystemAuditReport) {
        runCatching {
            val existing = loadLocalAuditHistory().filterNot { it.generatedAtMs == report.generatedAtMs }
            val combined = (listOf(report) + existing).take(MAX_LOCAL_HISTORY)
            val arr = JSONArray()
            combined.forEach { item ->
                val issuesArr = JSONArray()
                item.issues.forEach { issue ->
                    issuesArr.put(
                        JSONObject().apply {
                            put("id", issue.id)
                            put("subsystem", issue.subsystem.name)
                            put("severity", issue.severity.name)
                            put("title", issue.title)
                            put("detail", issue.detail)
                            put("workaround", issue.workaroundApplied.orEmpty())
                        }
                    )
                }
                arr.put(
                    JSONObject().apply {
                        put("generatedAtMs", item.generatedAtMs)
                        put("deviceLabel", item.deviceLabel)
                        put("graphicsApiLabel", item.graphicsApiLabel)
                        put("storageLocationLabel", item.storageLocationLabel)
                        put("hdPackSyncedCount", item.hdPackSyncedCount)
                        put("hdPackTotalCount", item.hdPackTotalCount)
                        put("cacheUsedMb", item.cacheUsedMb)
                        put("cacheBudgetMb", item.cacheBudgetMb)
                        put("repairedCount", item.repairedCount)
                        put("warningCount", item.warningCount)
                        put("summary", item.summary)
                        put("aiDiagnosis", item.aiDiagnosis)
                        put("aiRecommendedAction", item.aiRecommendedAction)
                        put("cloudSynced", item.cloudSynced)
                        put("issues", issuesArr)
                    }
                )
            }
            prefs.edit().putString(KEY_HISTORY_JSON, arr.toString()).apply()
        }.onFailure { err ->
            Log.w(TAG, "Failed persisting local audit history", err)
        }
    }

    private fun cleanOrphanedTempFiles(): Int {
        var deleted = 0
        val allDirs = buildList {
            add(appContext.cacheDir)
            runCatching { addAll(appContext.getExternalCacheDirs().filterNotNull()) }
        }.distinctBy { it.absolutePath }

        allDirs.forEach { dir ->
            runCatching {
                dir.walkTopDown()
                    .filter { it.isFile && (it.name.endsWith(".tmp") || it.name.endsWith(".part")) }
                    .forEach { file ->
                        if (runCatching { file.delete() }.getOrDefault(false)) deleted += 1
                    }
            }
        }
        return deleted
    }

    private fun isValidJpegFile(file: File): Boolean = runCatching {
        if (!file.exists() || file.length() < 128L) return@runCatching false
        file.inputStream().use { input ->
            val header = ByteArray(2)
            if (input.read(header) != 2) return@runCatching false
            (header[0].toInt() and 0xFF) == 0xFF && (header[1].toInt() and 0xFF) == 0xD8
        }
    }.getOrDefault(false)

    private fun parseAuditLog(doc: DocumentSnapshot): AuditLogEntry? {
        val typed = runCatching {
            doc.toObject(AuditLogEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrNull()
        if (typed != null && typed.summary.isNotBlank()) return typed
        val raw = doc.data ?: return null
        return AuditLogEntry(
            id = doc.id,
            userId = (raw["userId"] as? String).orEmpty(),
            deviceLabel = (raw["deviceLabel"] as? String).orEmpty(),
            graphicsApi = (raw["graphicsApi"] as? String).orEmpty(),
            hdPackSyncedCount = (raw["hdPackSyncedCount"] as? Number)?.toInt() ?: 0,
            cacheUsedMb = (raw["cacheUsedMb"] as? Number)?.toDouble() ?: 0.0,
            repairedCount = (raw["repairedCount"] as? Number)?.toInt() ?: 0,
            warningCount = (raw["warningCount"] as? Number)?.toInt() ?: 0,
            summary = (raw["summary"] as? String).orEmpty(),
            aiDiagnosis = (raw["aiDiagnosis"] as? String).orEmpty(),
            issuesSummary = (raw["issuesSummary"] as? String).orEmpty(),
            createdAt = raw["createdAt"] as? Timestamp,
            updatedAt = raw["updatedAt"] as? Timestamp
        )
    }

    companion object {
        private const val TAG = "SystemHealthAudit"
        private const val PREFS_NAME = "aetherguild_audit_prefs"
        private const val KEY_HISTORY_JSON = "audit_history_json"
        private const val MAX_LOCAL_HISTORY = 12
    }
}
