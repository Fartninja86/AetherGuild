package com.example.frontier.render

import com.example.data.GraphicsApiBackend
import com.example.data.GraphicsPerformanceState
import com.example.model.survival.OutpostStatus
import com.example.model.survival.SectorScar
import com.example.ui.frontier.FrontierJuiceEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * Immutable frame packet consumed by [Frontier3DRenderer].
 * Built directly from the frozen `FrontierSnapshot` / `SectorFrontierState`.
 */
data class FrontierSceneFrame(
    val sectorId: String,
    val scar: SectorScar,
    val outpostStatus: OutpostStatus,
    val unrest: Int,
    val heroApFraction: Float,
    val inCombat: Boolean = false,
    val compassBearingDeg: Float = 0f
) {
    /**
     * Quantized key used to skip redundant `syncFrame(...)` GPU uploads when
     * sector, scar, outpost status, unrest, combat state, and AP bucket are unchanged.
     */
    val deduplicationKey: String
        get() {
            val apBucket = (heroApFraction.coerceIn(0f, 1f) * 20f).roundToInt() // 5% AP buckets
            return "$sectorId|${scar.name}|${outpostStatus.name}|$unrest|$apBucket|$inCombat"
        }
}

/**
 * PBR atmosphere & post-processing uniform bundle driven by active [SectorScar]
 * and [FrontierQualityTier].
 */
data class FrontierAtmosphereProfile(
    val fogColorHex: Long,
    val fogDensity: Float,
    val skyZenithHex: Long,
    val skyHorizonHex: Long,
    val riftTintHex: Long,
    val emissiveIntensity: Float,
    val emissivePulseSpeedHz: Float,
    val metallicBias: Float,
    val roughnessBias: Float,
    val shadowIblMode: ShadowIblMode
) {
    companion object {
        fun forSector(
            scar: SectorScar,
            outpostStatus: OutpostStatus,
            unrest: Int,
            tier: FrontierQualityTier
        ): FrontierAtmosphereProfile {
            val unrestNorm = (unrest.coerceIn(0, 100) / 100f)
            val siegeDarken = if (outpostStatus == OutpostStatus.RUINED) 0.10f else 0f
            return when (scar) {
                SectorScar.CLEAR -> FrontierAtmosphereProfile(
                    fogColorHex = 0xFF1A2533,
                    fogDensity = 0.012f + unrestNorm * 0.008f + siegeDarken * 0.04f,
                    skyZenithHex = 0xFF0E1626,
                    skyHorizonHex = 0xFF284152,
                    riftTintHex = scar.tintHex,
                    emissiveIntensity = 0.10f,
                    emissivePulseSpeedHz = 0.0f,
                    metallicBias = 0.15f,
                    roughnessBias = 0.65f,
                    shadowIblMode = tier.shadowIblMode
                )
                SectorScar.FLOODED -> FrontierAtmosphereProfile(
                    fogColorHex = 0xFF13263B,
                    fogDensity = 0.022f + unrestNorm * 0.012f,
                    skyZenithHex = 0xFF0A1424,
                    skyHorizonHex = 0xFF234A6E,
                    riftTintHex = scar.tintHex,
                    emissiveIntensity = 0.20f,
                    emissivePulseSpeedHz = 0.35f,
                    metallicBias = 0.35f,
                    roughnessBias = 0.28f,
                    shadowIblMode = tier.shadowIblMode
                )
                SectorScar.ASHFALL -> FrontierAtmosphereProfile(
                    fogColorHex = 0xFF331B1A,
                    fogDensity = 0.030f + unrestNorm * 0.016f,
                    skyZenithHex = 0xFF170D0E,
                    skyHorizonHex = 0xFF5A2A22,
                    riftTintHex = scar.tintHex,
                    emissiveIntensity = 0.55f,
                    emissivePulseSpeedHz = 0.65f,
                    metallicBias = 0.12f,
                    roughnessBias = 0.82f,
                    shadowIblMode = tier.shadowIblMode
                )
                SectorScar.SIEGED -> FrontierAtmosphereProfile(
                    fogColorHex = 0xFF2B2214,
                    fogDensity = 0.026f + unrestNorm * 0.014f,
                    skyZenithHex = 0xFF14100C,
                    skyHorizonHex = 0xFF594420,
                    riftTintHex = scar.tintHex,
                    emissiveIntensity = 0.68f,
                    emissivePulseSpeedHz = 1.0f,
                    metallicBias = 0.45f,
                    roughnessBias = 0.48f,
                    shadowIblMode = tier.shadowIblMode
                )
                SectorScar.RIFT_VEINS -> FrontierAtmosphereProfile(
                    fogColorHex = 0xFF1F1633,
                    fogDensity = 0.025f + unrestNorm * 0.014f,
                    skyZenithHex = 0xFF0D081C,
                    skyHorizonHex = 0xFF432A6B,
                    riftTintHex = scar.tintHex,
                    emissiveIntensity = if (tier == FrontierQualityTier.LITE) 0.35f else 1.15f,
                    emissivePulseSpeedHz = if (tier == FrontierQualityTier.LITE) 0.0f else 1.35f,
                    metallicBias = 0.55f,
                    roughnessBias = 0.32f,
                    shadowIblMode = tier.shadowIblMode
                )
            }
        }
    }
}

/**
 * Snapshot exposed to the Compose HUD overlay pinned on top of the render bridge.
 */
data class FrontierRenderState(
    val backend: GraphicsApiBackend,
    val tier: FrontierQualityTier,
    val activeFrame: FrontierSceneFrame? = null,
    val atmosphere: FrontierAtmosphereProfile? = null,
    val activeMaterial: PbrMaterialSet? = null,
    val lastFeedback: TierClampedFeedback? = null,
    val syncCount: Int = 0,
    val skippedDuplicateSyncCount: Int = 0,
    val feedbackEventCount: Int = 0,
    val estimatedSceneMemoryBytes: Long = 0L,
    val warnings: List<String> = emptyList(),
    val released: Boolean = false
) {
    val withinMemoryCeiling: Boolean
        get() = estimatedSceneMemoryBytes <= tier.targetSceneTextureMemoryBytes

    val estimatedSceneMemoryMb: Float
        get() = estimatedSceneMemoryBytes / (1024f * 1024f)
}

/**
 * Thin 3D render bridge interface decoupling `FrontierVerticalSliceScreen` / HUD
 * from Vulkan or OpenGL ES 3.0 scene backends.
 */
interface Frontier3DRenderer {
    val backend: GraphicsApiBackend
    val qualityTier: FrontierQualityTier
    val renderState: StateFlow<FrontierRenderState>

    fun syncFrame(frame: FrontierSceneFrame)
    fun applyFeedback(event: FrontierJuiceEvent)
    fun release()
}

/**
 * Low-level GPU backend contract implemented by Vulkan primary or OpenGL ES 3.0 fallback.
 */
interface FrontierGpuBackend {
    val apiBackend: GraphicsApiBackend
    fun onFrameSynced(
        frame: FrontierSceneFrame,
        atmosphere: FrontierAtmosphereProfile,
        material: PbrMaterialSet
    )
    fun onFeedbackCue(feedback: TierClampedFeedback)
    fun release()
}

/**
 * OpenGL ES 3.0 PBR-tinted shader specification & fallback backend.
 * Provides real GLSL ES 3.0 vertex & fragment sources (supporting albedo, OpenGL +Y normal,
 * ORM occlusion/roughness/metallic, emissive `RIFT_VEINS` pulse, fog, and camera shake).
 */
class FrontierGles30Backend : FrontierGpuBackend {
    override val apiBackend: GraphicsApiBackend = GraphicsApiBackend.OPENGLES_3_0_FALLBACK

    @Volatile
    var lastFrame: FrontierSceneFrame? = null
        private set

    @Volatile
    var lastAtmosphere: FrontierAtmosphereProfile? = null
        private set

    @Volatile
    var lastFeedback: TierClampedFeedback? = null
        private set

    @Volatile
    var isReleased: Boolean = false
        private set

    override fun onFrameSynced(
        frame: FrontierSceneFrame,
        atmosphere: FrontierAtmosphereProfile,
        material: PbrMaterialSet
    ) {
        if (isReleased) return
        lastFrame = frame
        lastAtmosphere = atmosphere
    }

    override fun onFeedbackCue(feedback: TierClampedFeedback) {
        if (isReleased) return
        lastFeedback = feedback
    }

    override fun release() {
        isReleased = true
        lastFrame = null
        lastAtmosphere = null
        lastFeedback = null
    }

    companion object {
        const val VERTEX_SHADER_ES30 = """#version 300 es
precision highp float;
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aTexCoord;
uniform mat4 uViewProj;
uniform vec2 uCameraShakePx;
uniform vec2 uViewportPx;
out vec2 vUv;
out vec3 vNormal;
out float vDepth;
void main() {
    vec4 clip = uViewProj * vec4(aPosition, 1.0);
    clip.xy += (uCameraShakePx / max(uViewportPx, vec2(1.0))) * clip.w;
    gl_Position = clip;
    vUv = aTexCoord;
    vNormal = aNormal;
    vDepth = clip.z / max(clip.w, 0.0001);
}
"""

        const val FRAGMENT_SHADER_ES30 = """#version 300 es
precision mediump float;
in vec2 vUv;
in vec3 vNormal;
in float vDepth;
uniform sampler2D uAlbSrgb;
uniform sampler2D uNrmLinear;
uniform sampler2D uOrmLinear;
uniform sampler2D uEmiSrgb;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform vec3 uRiftTint;
uniform float uEmissiveIntensity;
uniform float uTimeSec;
uniform float uEmissivePulseHz;
uniform float uBloomPulse;
out vec4 fragColor;
void main() {
    vec3 alb = texture(uAlbSrgb, vUv).rgb;
    vec3 nrm = normalize(vNormal * 0.5 + (texture(uNrmLinear, vUv).xyz * 2.0 - 1.0) * 0.5);
    vec3 orm = texture(uOrmLinear, vUv).rgb;
    vec3 emi = texture(uEmiSrgb, vUv).rgb;
    float ao = orm.r;
    float rough = clamp(orm.g, 0.05, 1.0);
    float ndl = max(dot(nrm, normalize(vec3(0.35, 0.85, 0.40))), 0.0);
    float pulse = 1.0 + 0.35 * sin(uTimeSec * 6.28318 * uEmissivePulseHz);
    vec3 lit = alb * ao * (0.28 + 0.72 * ndl * (1.0 - rough * 0.25));
    vec3 emissive = emi * uRiftTint * uEmissiveIntensity * pulse * (1.0 + uBloomPulse);
    float fogFactor = 1.0 - exp(-pow(max(vDepth, 0.0) * uFogDensity * 18.0, 2.0));
    vec3 finalColor = mix(lit + emissive, uFogColor, clamp(fogFactor, 0.0, 1.0));
    fragColor = vec4(finalColor, 1.0);
}
"""
    }
}

/**
 * Metadata spec for the Vulkan-primary pipeline selected when hardware supports Vulkan
 * and is not low-RAM (`GraphicsApiBackend.VULKAN_PRIMARY`).
 */
data class VulkanPrimaryPipelineSpec(
    val apiBackend: GraphicsApiBackend = GraphicsApiBackend.VULKAN_PRIMARY,
    val preferredTextureFormat: String = "VK_FORMAT_ASTC_4x4_UNORM_BLOCK / UASTC transcode",
    val fallbackBackend: GraphicsApiBackend = GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
    val supportsPushConstantsShake: Boolean = true,
    val supportsAsyncPipelineCache: Boolean = true
)

/**
 * Lightweight Vulkan-primary stub sink delegating scene uniforms cleanly until native
 * Filament/Vulkan surface assets are packed; falls back to [FrontierGles30Backend] whenever
 * hardware lacks Vulkan or is low-RAM.
 */
class FrontierVulkanPrimaryBackend(
    val spec: VulkanPrimaryPipelineSpec = VulkanPrimaryPipelineSpec()
) : FrontierGpuBackend {
    override val apiBackend: GraphicsApiBackend = GraphicsApiBackend.VULKAN_PRIMARY

    @Volatile
    var lastFrame: FrontierSceneFrame? = null
        private set

    @Volatile
    var lastFeedback: TierClampedFeedback? = null
        private set

    @Volatile
    var isReleased: Boolean = false
        private set

    override fun onFrameSynced(
        frame: FrontierSceneFrame,
        atmosphere: FrontierAtmosphereProfile,
        material: PbrMaterialSet
    ) {
        if (isReleased) return
        lastFrame = frame
    }

    override fun onFeedbackCue(feedback: TierClampedFeedback) {
        if (isReleased) return
        lastFeedback = feedback
    }

    override fun release() {
        isReleased = true
        lastFrame = null
        lastFeedback = null
    }
}

/**
 * Production thin render bridge wired into `FrontierVerticalSliceScreen`.
 * - Deduplicates `syncFrame(...)` so GPU/material swaps only happen when scene inputs change.
 * - Maps `GraphicsPerformanceState` -> [FrontierQualityTier] (`LITE` / `STANDARD` / `HIGH`).
 * - Resolves KTX2 PBR sets with base-variant fallback + non-fatal warning retention.
 * - Clamps camera shake, hitstop, and bloom from `FrontierJuiceEvent` per active tier.
 */
class FrontierRenderBridge(
    perfState: GraphicsPerformanceState,
    private val assetResolver: PbrAssetResolver,
    private val gpuBackend: FrontierGpuBackend = createDefaultBackend(perfState)
) : Frontier3DRenderer {

    override val qualityTier: FrontierQualityTier = FrontierQualityTier.fromPerformanceState(perfState)
    override val backend: GraphicsApiBackend = gpuBackend.apiBackend

    private val _renderState = MutableStateFlow(
        FrontierRenderState(
            backend = backend,
            tier = qualityTier
        )
    )
    override val renderState: StateFlow<FrontierRenderState> = _renderState.asStateFlow()

    private var lastFrameKey: String? = null
    private val recordedWarnings = ArrayDeque<String>(MAX_RETAINED_WARNINGS)

    override fun syncFrame(frame: FrontierSceneFrame) {
        val current = _renderState.value
        if (current.released) return

        val key = frame.deduplicationKey
        if (key == lastFrameKey) {
            _renderState.value = current.copy(
                skippedDuplicateSyncCount = current.skippedDuplicateSyncCount + 1
            )
            return
        }
        lastFrameKey = key

        val atmosphere = FrontierAtmosphereProfile.forSector(
            scar = frame.scar,
            outpostStatus = frame.outpostStatus,
            unrest = frame.unrest,
            tier = qualityTier
        )
        val material = assetResolver.resolveSectorMaterial(
            sectorId = frame.sectorId,
            scar = frame.scar,
            tier = qualityTier
        )
        material.warningMessage?.let { recordWarning(it) }

        gpuBackend.onFrameSynced(frame, atmosphere, material)
        _renderState.value = current.copy(
            activeFrame = frame,
            atmosphere = atmosphere,
            activeMaterial = material,
            syncCount = current.syncCount + 1,
            estimatedSceneMemoryBytes = material.estimatedMemoryBytes,
            warnings = recordedWarnings.toList()
        )
    }

    override fun applyFeedback(event: FrontierJuiceEvent) {
        val current = _renderState.value
        if (current.released) return

        val existingHitstop = current.lastFeedback?.hitstopMs ?: 0L
        val clamped = qualityTier.clampFeedback(event, existingHitstopMs = existingHitstop)
        gpuBackend.onFeedbackCue(clamped)
        _renderState.value = current.copy(
            lastFeedback = clamped,
            feedbackEventCount = current.feedbackEventCount + 1
        )
    }

    override fun release() {
        val current = _renderState.value
        if (current.released) return
        gpuBackend.release()
        lastFrameKey = null
        _renderState.value = current.copy(released = true)
    }

    private fun recordWarning(msg: String) {
        if (recordedWarnings.lastOrNull() == msg) return
        if (recordedWarnings.size >= MAX_RETAINED_WARNINGS) {
            recordedWarnings.removeFirst()
        }
        recordedWarnings.addLast(msg)
    }

    companion object {
        private const val MAX_RETAINED_WARNINGS = 6

        fun createDefaultBackend(perfState: GraphicsPerformanceState): FrontierGpuBackend =
            when (FrontierQualityTier.preferredBackend(perfState)) {
                GraphicsApiBackend.VULKAN_PRIMARY -> FrontierVulkanPrimaryBackend()
                GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
                GraphicsApiBackend.SOFTWARE_LITE_FALLBACK -> FrontierGles30Backend()
            }
    }
}
