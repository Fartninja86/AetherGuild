package com.example.ui.frontier

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ColorMatrix
import com.example.R
import com.example.data.GraphicsPerformanceState
import com.example.model.survival.SectorScar

/**
 * Phase 2.3 Drawable budget scaler & single Rift-Scarred Frontier color-grading pass.
 * Reuses ONLY the 4 salvaged mood-anchor drawables (`img_scene_cosmic_rift_*`,
 * `img_scene_rain_refuge_*`, `img_riftborn_logo_*`, `img_title_hero_vista_*`) and
 * scales decoding via [DevicePerformanceManager] so Android Lite devices never spike memory.
 */
object FrontierDrawableScaler {

    enum class MoodAnchor(@DrawableRes val resId: Int, val label: String) {
        COSMIC_RIFT(R.drawable.img_scene_cosmic_rift_1798522414188, "Cosmic Rift"),
        RAIN_REFUGE(R.drawable.img_scene_rain_refuge_1798522413705, "Rain Refuge"),
        RIFTBORN_LOGO(R.drawable.img_riftborn_logo_1798523166982, "Riftborn Crest"),
        TITLE_VISTA(R.drawable.img_title_hero_vista_1798523166764, "Frontier Vista")
    }

    fun targetMaxDimensionPx(perfState: GraphicsPerformanceState): Int = when {
        perfState.lowGraphicsMode || perfState.hardware.isLiteHardware -> 480
        !perfState.animationsEnabled -> 640
        else -> 1080
    }

    fun targetCacheByteBudget(perfState: GraphicsPerformanceState): Int = when {
        perfState.lowGraphicsMode || perfState.hardware.isLiteHardware -> 4 * 1024 * 1024 // 4 MB Lite cap
        else -> 16 * 1024 * 1024 // 16 MB High cap
    }

    fun computeInSampleSize(rawWidth: Int, rawHeight: Int, maxDimPx: Int): Int {
        var sample = 1
        val largest = maxOf(rawWidth, rawHeight)
        if (largest <= maxDimPx || maxDimPx <= 0) return 1
        while ((largest / sample) > maxDimPx) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }

    fun anchorForSector(scar: SectorScar, hasHearth: Boolean): MoodAnchor = when {
        scar == SectorScar.RIFT_VEINS || scar == SectorScar.SIEGED -> MoodAnchor.COSMIC_RIFT
        hasHearth -> MoodAnchor.RAIN_REFUGE
        scar == SectorScar.FLOODED -> MoodAnchor.RAIN_REFUGE
        else -> MoodAnchor.TITLE_VISTA
    }

    /**
     * One consistent Rift-Scarred Frontier color-grading pass applied across all mood anchors:
     * slightly desaturated slate shadows, cool obsidian lift, and crisp contrast.
     */
    fun frontierColorGradeMatrix(scar: SectorScar): ColorMatrix {
        val (rTint, gTint, bTint) = when (scar) {
            SectorScar.CLEAR -> Triple(0.92f, 0.96f, 1.00f)
            SectorScar.FLOODED -> Triple(0.78f, 0.92f, 1.08f)
            SectorScar.ASHFALL -> Triple(1.08f, 0.86f, 0.80f)
            SectorScar.SIEGED -> Triple(1.06f, 0.94f, 0.78f)
            SectorScar.RIFT_VEINS -> Triple(0.96f, 0.82f, 1.12f)
        }
        val base = ColorMatrix(
            floatArrayOf(
                rTint * 0.96f, 0f, 0f, 0f, -6f,
                0f, gTint * 0.96f, 0f, 0f, -4f,
                0f, 0f, bTint * 0.98f, 0f, 4f,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val sat = ColorMatrix().apply { setToSaturation(if (scar == SectorScar.CLEAR) 0.82f else 0.74f) }
        base.timesAssign(sat)
        return base
    }

    private var cachedBudgetBytes: Int = 0
    private var bitmapCache: LruCache<String, Bitmap>? = null

    fun loadScaledBitmap(
        context: Context,
        anchor: MoodAnchor,
        perfState: GraphicsPerformanceState
    ): Bitmap? {
        val budget = targetCacheByteBudget(perfState)
        if (bitmapCache == null || cachedBudgetBytes != budget) {
            bitmapCache = object : LruCache<String, Bitmap>(budget) {
                override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
            }
            cachedBudgetBytes = budget
        }
        val maxDim = targetMaxDimensionPx(perfState)
        val key = "${anchor.resId}_$maxDim"
        bitmapCache?.get(key)?.takeIf { !it.isRecycled }?.let { return it }

        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, anchor.resId, bounds)
            val sample = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = if (perfState.lowGraphicsMode) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeResource(context.resources, anchor.resId, opts)
            if (decoded != null) bitmapCache?.put(key, decoded)
            decoded
        }.getOrNull()
    }

    fun clearCache() {
        bitmapCache?.evictAll()
    }
}
