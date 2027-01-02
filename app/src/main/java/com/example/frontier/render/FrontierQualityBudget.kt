package com.example.frontier.render

import com.example.data.GraphicsApiBackend
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.ui.frontier.FrontierJuiceEvent

/**
 * 3-tier quality preset mapped directly from [GraphicsPerformanceState]
 * (single source of truth; never duplicated inside `FrontierSnapshot`).
 */
enum class FrontierQualityTier(
    val displayLabel: String,
    val maxTerrainPropResolutionPx: Int,
    val maxHeroResolutionPx: Int,
    val allowedMaps: Set<PbrMapRole>,
    val scarOverlayMode: ScarOverlayMode,
    val targetSceneTextureMemoryMb: Int,
    val shadowIblMode: ShadowIblMode,
    val feedbackProfile: FeedbackProfile,
    val maxShakePx: Float,
    val allowHitstopStacking: Boolean,
    val allowBloom: Boolean
) {
    LITE(
        displayLabel = "LITE",
        maxTerrainPropResolutionPx = 1024,
        maxHeroResolutionPx = 1024,
        allowedMaps = setOf(PbrMapRole.ALB, PbrMapRole.NRM),
        scarOverlayMode = ScarOverlayMode.TINT_OR_LOW_RES_MASK,
        targetSceneTextureMemoryMb = 96,
        shadowIblMode = ShadowIblMode.BAKED_AO_NO_PCF,
        feedbackProfile = FeedbackProfile.CLAMPED_SHAKE_NO_HITSTOP_STACK,
        maxShakePx = 3.0f,
        allowHitstopStacking = false,
        allowBloom = false
    ),
    STANDARD(
        displayLabel = "STANDARD",
        maxTerrainPropResolutionPx = 2048,
        maxHeroResolutionPx = 2048,
        allowedMaps = setOf(PbrMapRole.ALB, PbrMapRole.NRM, PbrMapRole.ORM),
        scarOverlayMode = ScarOverlayMode.BLENDED_ALB_EMI_PULSE,
        targetSceneTextureMemoryMb = 192,
        shadowIblMode = ShadowIblMode.SINGLE_CASCADE_SOFT,
        feedbackProfile = FeedbackProfile.MICRO_SHAKE_AP_FLASH,
        maxShakePx = 7.5f,
        allowHitstopStacking = false,
        allowBloom = false
    ),
    HIGH(
        displayLabel = "HIGH",
        maxTerrainPropResolutionPx = 2048,
        maxHeroResolutionPx = 4096,
        allowedMaps = setOf(PbrMapRole.ALB, PbrMapRole.NRM, PbrMapRole.ORM, PbrMapRole.EMI, PbrMapRole.MSK),
        scarOverlayMode = ScarOverlayMode.FULL_LAYERED_PARALLAX,
        targetSceneTextureMemoryMb = 320,
        shadowIblMode = ShadowIblMode.CASCADED_FULL_IBL,
        feedbackProfile = FeedbackProfile.FULL_SHAKE_HITSTOP_BLOOM,
        maxShakePx = 14.0f,
        allowHitstopStacking = true,
        allowBloom = true
    );

    val targetSceneTextureMemoryBytes: Long
        get() = targetSceneTextureMemoryMb.toLong() * 1024L * 1024L

    val mapSummaryLabel: String
        get() = when (this) {
            LITE -> "alb+nrm"
            STANDARD -> "alb+nrm+orm"
            HIGH -> "alb+nrm+orm+emi"
        }

    companion object {
        /**
         * Maps the live [GraphicsPerformanceState] (from `DevicePerformanceManager`)
         * to the active [FrontierQualityTier] with zero duplicated graphics prefs.
         */
        fun fromPerformanceState(perfState: GraphicsPerformanceState): FrontierQualityTier = when {
            perfState.preference == GraphicsModePreference.LITE ||
                perfState.lowGraphicsMode ||
                perfState.hardware.isLiteHardware -> LITE
            perfState.preference == GraphicsModePreference.HIGH &&
                perfState.animationsEnabled &&
                !perfState.lowGraphicsMode -> HIGH
            perfState.animationsEnabled &&
                !perfState.hardware.isLowRamFlag &&
                perfState.hardware.totalRamMb >= 6144L -> HIGH
            else -> STANDARD
        }

        /**
         * Resolves the preferred GPU backend respecting Vulkan primary + OpenGL ES 3.0 fallback.
         */
        fun preferredBackend(perfState: GraphicsPerformanceState): GraphicsApiBackend =
            perfState.hardware.graphicsApi
    }
}

enum class ScarOverlayMode(val label: String) {
    TINT_OR_LOW_RES_MASK("Tint / low-res msk"),
    BLENDED_ALB_EMI_PULSE("Blended alb + emi pulse"),
    FULL_LAYERED_PARALLAX("Full layered scar + parallax")
}

enum class ShadowIblMode(val label: String) {
    BAKED_AO_NO_PCF("Baked AO, no dynamic PCF"),
    SINGLE_CASCADE_SOFT("1 cascade / soft shadow"),
    CASCADED_FULL_IBL("Cascaded shadow + full IBL")
}

enum class FeedbackProfile(val label: String) {
    CLAMPED_SHAKE_NO_HITSTOP_STACK("Clamped shake, no hitstop stack"),
    MICRO_SHAKE_AP_FLASH("Micro-shake + AP flash"),
    FULL_SHAKE_HITSTOP_BLOOM("Full shake, hitstop, bloom")
}

/**
 * Feedback cue after applying [FrontierQualityTier] caps to a [FrontierJuiceEvent].
 */
data class TierClampedFeedback(
    val shakeStrength: Float,
    val hitstopMs: Long,
    val flashTintHex: Long?,
    val bloomPulse: Float,
    val stackedHitstopAllowed: Boolean
)

fun FrontierQualityTier.clampFeedback(
    event: FrontierJuiceEvent,
    existingHitstopMs: Long = 0L
): TierClampedFeedback {
    val clampedShake = event.shakeStrength.coerceIn(0f, maxShakePx)
    val rawHitstop = when (this) {
        FrontierQualityTier.LITE -> 0L
        FrontierQualityTier.STANDARD -> event.hitstopMs.coerceAtMost(45L)
        FrontierQualityTier.HIGH -> event.hitstopMs
    }
    val finalHitstop = if (allowHitstopStacking) {
        (existingHitstopMs + rawHitstop).coerceAtMost(180L)
    } else {
        rawHitstop
    }
    val bloom = if (allowBloom && (event.apFlashHex != null || event.shakeStrength >= 8f)) {
        (event.shakeStrength / 14f).coerceIn(0.25f, 1.0f)
    } else {
        0f
    }
    return TierClampedFeedback(
        shakeStrength = clampedShake,
        hitstopMs = finalHitstop,
        flashTintHex = event.apFlashHex,
        bloomPulse = bloom,
        stackedHitstopAllowed = allowHitstopStacking
    )
}
