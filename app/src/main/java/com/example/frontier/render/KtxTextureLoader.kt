package com.example.frontier.render

import android.content.res.AssetManager
import android.util.Log
import com.google.android.filament.Engine
import com.google.android.filament.Texture
import com.google.android.filament.utils.KTX1Loader
import com.google.android.filament.utils.Utils
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

data class LoadedMaterialTextures(
    val sectorId: String,
    val variant: String,
    val textures: Map<MaterialMapSlot, Texture>
) {
    fun destroy(engine: Engine) {
        textures.values.distinct().forEach { texture ->
            runCatching { engine.destroyTexture(texture) }
        }
    }
}

/**
 * Loads Filament textures from Android assets for only the slots present in
 * [FrontierMaterialBundle.maps], preserving LITE/STANDARD/HIGH memory budgets.
 *
 * Uses `com.google.android.filament.utils.KTX1Loader` from `filament-utils-android:1.82.0`.
 * Note: `KTX1Loader` decodes KTX1 containers; if a KTX2 header is detected, this loader
 * logs a non-fatal warning and skips the slot safely until a Basis/KTX2 transcoder is wired.
 */
class KtxTextureLoader(
    private val assetManager: AssetManager,
    private val tag: String = "KtxTextureLoader",
    private val onWarning: (String) -> Unit = { msg -> Log.w(tag, msg) }
) {
    fun loadBundle(engine: Engine, bundle: FrontierMaterialBundle): LoadedMaterialTextures {
        ensureUtilsInitialized()
        val loaded = linkedMapOf<MaterialMapSlot, Texture>()
        for ((slot, assetPath) in bundle.maps) {
            if (!isAllowedRuntimePath(assetPath)) {
                onWarning("Rejected forbidden runtime image format: $assetPath (slot=$slot)")
                continue
            }
            val bytes = readAssetBytes(assetPath) ?: continue
            if (Ktx2HeaderParser.parse(bytes) != null) {
                onWarning(
                    "Detected KTX2 container for $assetPath (slot=$slot); KTX1Loader requires KTX1 or a Basis/KTX2 transcoder."
                )
                continue
            }
            val buffer = ByteBuffer.allocateDirect(bytes.size).put(bytes).apply { flip() }
            val options = KTX1Loader.Options().apply {
                srgb = isSrgbSlot(slot)
            }
            try {
                val texture = KTX1Loader.createTexture(engine, buffer, options)
                loaded[slot] = texture
            } catch (t: Throwable) {
                onWarning("Failed to decode KTX asset $assetPath (slot=$slot): ${t.message}")
            }
        }
        return LoadedMaterialTextures(
            sectorId = bundle.sectorId,
            variant = bundle.variant,
            textures = loaded
        )
    }

    private fun readAssetBytes(assetPath: String): ByteArray? = try {
        assetManager.open(assetPath).use { it.readBytes() }
    } catch (_: IOException) {
        onWarning("Missing KTX asset: $assetPath")
        null
    }

    companion object {
        private val utilsInitialized = AtomicBoolean(false)

        /**
         * Strict color-space discipline: sRGB only for color/emissive maps;
         * linear for tangent-space normal and packed ORM data.
         */
        fun isSrgbSlot(slot: MaterialMapSlot): Boolean =
            slot == MaterialMapSlot.ALBEDO || slot == MaterialMapSlot.EMISSIVE

        fun isAllowedRuntimePath(assetPath: String): Boolean =
            !Ktx2Naming.isForbiddenRuntimeFormat(assetPath) &&
                (assetPath.endsWith(".ktx2", ignoreCase = true) || assetPath.endsWith(".ktx", ignoreCase = true))

        fun ensureUtilsInitialized(): Boolean {
            if (utilsInitialized.get()) return true
            val ok = runCatching {
                Utils.init()
                true
            }.getOrDefault(false)
            if (ok) utilsInitialized.set(true)
            return ok
        }
    }
}
