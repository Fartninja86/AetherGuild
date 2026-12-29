package com.example.data

import android.app.ActivityManager
import android.content.Context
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

enum class ScreenOrientationPreference(val label: String, val subtitle: String, val androidOrientation: Int) {
    LANDSCAPE_FIRST("Landscape (Recommended)", "Wide tactical view for battle, town bastion & minimap", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE),
    AUTO_ROTATE("Auto-Rotate", "Rotates naturally with device sensor", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED),
    PORTRAIT("Portrait", "Classic single-handed vertical screen", android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
}

data class DeviceHardwareSnapshot(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val isLowRamFlag: Boolean,
    val cpuCores: Int,
    val sdkInt: Int,
    val systemAnimatorScale: Float,
    val modelLabel: String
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

        return DeviceHardwareSnapshot(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            isLowRamFlag = lowRamFlag,
            cpuCores = cores,
            sdkInt = Build.VERSION.SDK_INT,
            systemAnimatorScale = animatorScale,
            modelLabel = model
        )
    }

    private fun loadOrientationPref(): ScreenOrientationPreference {
        val raw = prefs.getString(KEY_ORIENTATION_PREF, ScreenOrientationPreference.LANDSCAPE_FIRST.name)
        return ScreenOrientationPreference.entries.firstOrNull { it.name == raw }
            ?: ScreenOrientationPreference.LANDSCAPE_FIRST
    }

    private fun buildInitialState(): GraphicsPerformanceState {
        val savedPrefName = prefs.getString(KEY_PREF_MODE, GraphicsModePreference.AUTO.name)
        val pref = GraphicsModePreference.entries.firstOrNull { it.name == savedPrefName }
            ?: GraphicsModePreference.AUTO
        val hw = inspectHardware()
        return resolveForPreference(pref, loadOrientationPref(), hw, aiOverride = null, aiReason = null)
    }

    fun setPreference(pref: GraphicsModePreference) {
        prefs.edit().putString(KEY_PREF_MODE, pref.name).apply()
        val hw = inspectHardware()
        _state.value = resolveForPreference(pref, _state.value.orientationPreference, hw, aiOverride = null, aiReason = null)
    }

    fun setOrientationPreference(orientPref: ScreenOrientationPreference) {
        prefs.edit().putString(KEY_ORIENTATION_PREF, orientPref.name).apply()
        _state.value = _state.value.copy(orientationPreference = orientPref)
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
        _state.value = current.copy(
            hardware = hw,
            animationsEnabled = !finalNoAnim,
            lowGraphicsMode = finalLowGfx,
            autoDetectedLite = finalNoAnim || finalLowGfx,
            aiEvaluated = true,
            advisorReason = reason.ifBlank {
                if (finalLowGfx) {
                    "AI Lite Optimizer disabled heavy animations and enabled Low Graphics for smooth performance."
                } else {
                    "AI Hardware Check confirmed high graphics & full battle finisher animations."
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
                animationsEnabled = true,
                lowGraphicsMode = false,
                autoDetectedLite = false,
                aiEvaluated = true,
                advisorReason = "Manual High Fidelity enabled: full cinematic finishers & glowing canvas effects active.",
                hardware = hw
            )
            GraphicsModePreference.LITE -> GraphicsPerformanceState(
                preference = pref,
                orientationPreference = orientationPref,
                animationsEnabled = false,
                lowGraphicsMode = true,
                autoDetectedLite = true,
                aiEvaluated = true,
                advisorReason = "Manual Lite Mode active: animations disabled & low graphics engaged for battery/speed.",
                hardware = hw
            )
            GraphicsModePreference.AUTO -> {
                val lite = aiOverride ?: hw.isLiteHardware
                val reason = aiReason ?: if (lite) {
                    "Detected Lite hardware (${hw.totalRamMb}MB RAM, ${hw.cpuCores} cores) — auto-disabled animations & set low graphics."
                } else {
                    "Detected capable hardware (${hw.totalRamMb}MB RAM, ${hw.cpuCores} cores) — full finishers & high graphics active."
                }
                GraphicsPerformanceState(
                    preference = pref,
                    orientationPreference = orientationPref,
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
    }
}
