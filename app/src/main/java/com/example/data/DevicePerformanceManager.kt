package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GraphicsModePreference(val label: String, val subtitle: String) {
    AUTO("Auto (AI Lite Guard)", "Automatically optimizes animations & graphics for your hardware"),
    HIGH("High Fidelity", "Full victory finishers, glowing auras, and smooth particles"),
    LITE("Lite Performance", "Turns off animations & uses low graphics for maximum speed")
}

enum class AnimationResolutionPreference(val label: String, val subtitle: String) {
    AUTO("Auto (480p/720p Adaptive)", "Automatically scales between 480p Fast & 720p HD based on hardware"),
    P480("480p Fast Animation", "Optimized lightweight animations & 480p rendering for lite devices"),
    P720("720p HD Animation", "Full 720p cinematic canvas scale & smooth high-density particle FX")
}

enum class ScreenOrientationPreference(val label: String, val subtitle: String, val androidOrientation: Int) {
    LANDSCAPE_FIRST("Landscape (Recommended)", "Wide tactical view for battle, town bastion & minimap", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
    AUTO_ROTATE("Auto-Rotate", "Rotates naturally with device sensor", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED),
    PORTRAIT("Portrait", "Classic single-handed vertical screen", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
}

enum class GraphicsApiBackend(val label: String, val detail: String) {
    VULKAN_PRIMARY("Vulkan (Primary)", "Modern low-overhead GPU pipeline active"),
    OPENGLES_3_0_FALLBACK("OpenGL ES 3.0 (Fallback)", "Vulkan unavailable; running OpenGL ES 3.0 fallback"),
    SOFTWARE_LITE_FALLBACK("Lite Compatibility Renderer", "Ultra-safe fallback for low-spec hardware")
}

data class DeviceHardwareSnapshot(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val isLowRamFlag: Boolean,
    val cpuCores: Int,
    val sdkInt: Int,
    val systemAnimatorScale: Float,
    val modelLabel: String,
    val supportsVulkan: Boolean = false,
    val supportsGles30: Boolean = true,
    val graphicsApi: GraphicsApiBackend = GraphicsApiBackend.OPENGLES_3_0_FALLBACK
) {
    val isLiteHardware: Boolean
        get() = isLowRamFlag ||
            (totalRamMb in 1L..3200L) ||
            cpuCores <= 4 ||
            systemAnimatorScale == 0f
}

data class GraphicsPerformanceState(
    val preference: GraphicsModePreference = GraphicsModePreference.AUTO,
    val orientationPreference: ScreenOrientationPreference = ScreenOrientationPreference.LANDSCAPE_FIRST,
    val animationResolution: AnimationResolutionPreference = AnimationResolutionPreference.AUTO,
    val animationsEnabled: Boolean = true,
    val lowGraphicsMode: Boolean = false,
    val autoDetectedLite: Boolean = false,
    val aiEvaluated: Boolean = false,
    val advisorReason: String = "Checking device hardware profile...",
    val hardware: DeviceHardwareSnapshot = DeviceHardwareSnapshot(
        totalRamMb = 4096L,
        availableRamMb = 2048L,
        isLowRamFlag = false,
        cpuCores = 8,
        sdkInt = Build.VERSION.SDK_INT,
        systemAnimatorScale = 1f,
        modelLabel = Build.MODEL.orEmpty().ifBlank { "Android Device" }
    )
)

class DevicePerformanceManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<GraphicsPerformanceState> = _state.asStateFlow()

    fun inspectHardware(): DeviceHardwareSnapshot {
        val am = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        var totalMb = 4096L
        var availMb = 2048L
        var lowRamFlag = false
        if (am != null) {
            am.getMemoryInfo(memInfo)
            if (memInfo.totalMem > 0L) {
                totalMb = memInfo.totalMem / (1024L * 1024L)
                availMb = memInfo.availMem / (1024L * 1024L)
            }
            lowRamFlag = am.isLowRamDevice || memInfo.lowMemory
        }
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val animatorScale = try {
            Settings.Global.getFloat(appContext.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        } catch (_: Exception) {
            1f
        }
        val model = listOfNotNull(
            Build.MANUFACTURER?.takeIf { it.isNotBlank() },
            Build.MODEL?.takeIf { it.isNotBlank() }
        ).joinToString(" ").ifBlank { "Android Device" }

        val pm = appContext.packageManager
        val hasVulkan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL) ||
                pm.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
        } else {
            false
        }
        val glEsVersion = am?.deviceConfigurationInfo?.reqGlEsVersion ?: 0x00020000
        val hasGles30 = glEsVersion >= 0x00030000
        val backend = resolveGraphicsApi(
            supportsVulkan = hasVulkan,
            supportsGles30 = hasGles30,
            isLowRamFlag = lowRamFlag
        )

        return DeviceHardwareSnapshot(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            isLowRamFlag = lowRamFlag,
            cpuCores = cores,
            sdkInt = Build.VERSION.SDK_INT,
            systemAnimatorScale = animatorScale,
            modelLabel = model,
            supportsVulkan = hasVulkan,
            supportsGles30 = hasGles30,
            graphicsApi = backend
        )
    }

    private fun loadOrientationPref(): ScreenOrientationPreference {
        val raw = prefs.getString(KEY_ORIENTATION_PREF, ScreenOrientationPreference.LANDSCAPE_FIRST.name)
        return ScreenOrientationPreference.entries.firstOrNull { it.name == raw }
            ?: ScreenOrientationPreference.LANDSCAPE_FIRST
    }

    private fun loadResolutionPref(): AnimationResolutionPreference {
        val raw = prefs.getString(KEY_ANIMATION_RES_PREF, AnimationResolutionPreference.AUTO.name)
        return AnimationResolutionPreference.entries.firstOrNull { it.name == raw }
            ?: AnimationResolutionPreference.AUTO
    }

    private fun buildInitialState(): GraphicsPerformanceState {
        val savedPrefName = prefs.getString(KEY_PREF_MODE, GraphicsModePreference.AUTO.name)
        val pref = GraphicsModePreference.entries.firstOrNull { it.name == savedPrefName }
            ?: GraphicsModePreference.AUTO
        val hw = inspectHardware()
        val baseState = resolveForPreference(pref, loadOrientationPref(), hw, aiOverride = null, aiReason = null)
        return baseState.copy(animationResolution = loadResolutionPref())
    }

    fun setPreference(pref: GraphicsModePreference) {
        prefs.edit().putString(KEY_PREF_MODE, pref.name).apply()
        val hw = inspectHardware()
        val current = _state.value
        val resolved = resolveForPreference(pref, current.orientationPreference, hw, aiOverride = null, aiReason = null)
        _state.value = resolved.copy(animationResolution = current.animationResolution)
    }

    fun setOrientationPreference(orientPref: ScreenOrientationPreference) {
        prefs.edit().putString(KEY_ORIENTATION_PREF, orientPref.name).apply()
        _state.value = _state.value.copy(orientationPreference = orientPref)
    }

    fun setAnimationResolutionPreference(resPref: AnimationResolutionPreference) {
        prefs.edit().putString(KEY_ANIMATION_RES_PREF, resPref.name).apply()
        val current = _state.value
        val hw = inspectHardware()
        val isAuto = resPref == AnimationResolutionPreference.AUTO
        val forcedLow = when (resPref) {
            AnimationResolutionPreference.P480 -> true
            AnimationResolutionPreference.P720 -> false
            AnimationResolutionPreference.AUTO -> hw.isLiteHardware
        }
        val resolvedRes = if (isAuto) {
            if (hw.isLiteHardware) AnimationResolutionPreference.P480 else AnimationResolutionPreference.P720
        } else {
            resPref
        }
        _state.value = current.copy(
            animationResolution = resolvedRes,
            lowGraphicsMode = forcedLow,
            autoDetectedLite = hw.isLiteHardware,
            advisorReason = when (resPref) {
                AnimationResolutionPreference.P480 -> "Manual 480p Fast Animation active: optimized lightweight rendering."
                AnimationResolutionPreference.P720 -> "Manual 720p HD Animation active: full cinematic resolution & particle scale."
                AnimationResolutionPreference.AUTO -> if (hw.isLiteHardware) {
                    "Auto Mode: Lite hardware (${hw.totalRamMb}MB RAM) auto-selected 480p Fast animation."
                } else {
                    "Auto Mode: Capable hardware (${hw.totalRamMb}MB RAM) auto-selected 720p HD animation."
                }
            }
        )
    }

    fun applyAiRecommendation(
        turnOffAnimations: Boolean,
        useLowGraphics: Boolean,
        reason: String
    ) {
        val current = _state.value
        if (current.preference != GraphicsModePreference.AUTO) return
        val hw = inspectHardware()
        // Never allow AI to force heavy graphics onto a genuine low-RAM / Android Go device
        val finalNoAnim = turnOffAnimations || hw.isLiteHardware
        val finalLowGfx = useLowGraphics || hw.isLiteHardware
        val adaptiveRes = if (hw.isLiteHardware) AnimationResolutionPreference.P480 else current.animationResolution
        _state.value = current.copy(
            hardware = hw,
            animationsEnabled = !finalNoAnim,
            lowGraphicsMode = finalLowGfx,
            autoDetectedLite = finalNoAnim || finalLowGfx,
            animationResolution = adaptiveRes,
            aiEvaluated = true,
            advisorReason = reason.ifBlank {
                if (finalLowGfx) {
                    "AI Lite Optimizer set 480p Fast Animation & Low Graphics for smooth performance."
                } else {
                    "AI Hardware Check confirmed 720p HD Animation & full cinematic renderer."
                }
            }
        )
    }

    private fun resolveForPreference(
        pref: GraphicsModePreference,
        orientationPref: ScreenOrientationPreference,
        hw: DeviceHardwareSnapshot,
        aiOverride: Boolean?,
        aiReason: String?
    ): GraphicsPerformanceState {
        return when (pref) {
            GraphicsModePreference.HIGH -> GraphicsPerformanceState(
                preference = pref,
                orientationPreference = orientationPref,
                animationResolution = AnimationResolutionPreference.P720,
                animationsEnabled = true,
                lowGraphicsMode = false,
                autoDetectedLite = false,
                aiEvaluated = true,
                advisorReason = "Manual High Fidelity enabled: 720p HD animation scale & glowing effects active.",
                hardware = hw
            )
            GraphicsModePreference.LITE -> GraphicsPerformanceState(
                preference = pref,
                orientationPreference = orientationPref,
                animationResolution = AnimationResolutionPreference.P480,
                animationsEnabled = false,
                lowGraphicsMode = true,
                autoDetectedLite = true,
                aiEvaluated = true,
                advisorReason = "Manual Lite Mode active: 480p Fast animation & low graphics engaged.",
                hardware = hw
            )
            GraphicsModePreference.AUTO -> {
                val lite = (aiOverride == true) || hw.isLiteHardware
                val reason = aiReason ?: if (lite) {
                    "Detected Lite hardware (${hw.totalRamMb}MB RAM) — auto-selected 480p Fast animation."
                } else {
                    "Detected capable hardware (${hw.totalRamMb}MB RAM) — auto-selected 720p HD animation."
                }
                GraphicsPerformanceState(
                    preference = pref,
                    orientationPreference = orientationPref,
                    animationResolution = if (lite) AnimationResolutionPreference.P480 else AnimationResolutionPreference.P720,
                    animationsEnabled = !lite,
                    lowGraphicsMode = lite,
                    autoDetectedLite = lite,
                    aiEvaluated = false,
                    advisorReason = reason,
                    hardware = hw
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "aetherguild_perf_prefs"
        private const val KEY_PREF_MODE = "graphics_mode_pref"
        private const val KEY_ORIENTATION_PREF = "screen_orientation_pref"
        private const val KEY_ANIMATION_RES_PREF = "animation_resolution_pref"

        fun resolveGraphicsApi(
            supportsVulkan: Boolean,
            supportsGles30: Boolean,
            isLowRamFlag: Boolean = false
        ): GraphicsApiBackend = when {
            supportsVulkan && !isLowRamFlag -> GraphicsApiBackend.VULKAN_PRIMARY
            supportsGles30 -> GraphicsApiBackend.OPENGLES_3_0_FALLBACK
            else -> GraphicsApiBackend.SOFTWARE_LITE_FALLBACK
        }
    }
}
