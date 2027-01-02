package com.example.frontier.render

import android.content.res.AssetManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.GraphicsApiBackend
import com.example.ui.frontier.FrontierJuiceBus
import com.example.ui.theme.ObsidianBg

/**
 * Full-bleed 3D stage shell for the Rift-Scarred Frontier:
 * - Layer 0 (`zIndex = 0f`): Edge-to-edge [Frontier3DStage] (`SurfaceView` outside scroll container so
 *   `LifecycleOwner` / `UiHelper` never thrash while scrolling).
 * - Layer 1 (`zIndex = 1f`): Subtle vertical dark vignette scrim preserving HUD contrast over
 *   bright `FLOODED` / `ASHFALL` / `RIFT_VEINS` lighting without covering the stage like a solid sheet.
 * - Layer 2 (`zIndex = 2f`): Scrollable HUD & action column with `safeDrawing` insets applied strictly
 *   to the HUD layer so the 3D canvas remains edge-to-edge.
 */
@Composable
fun FrontierPlayable3DShell(
    sceneFrame: FrontierSceneFrame,
    feedbackBus: FrontierJuiceBus,
    qualityTier: FrontierQualityTier,
    preferredBackend: GraphicsApiBackend = GraphicsApiBackend.VULKAN_PRIMARY,
    enable3DStage: Boolean = true,
    modifier: Modifier = Modifier,
    hudContent: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val assetManager = context.assets
    // Cache asset listing once per AssetManager so hot frame updates stay O(1).
    val availableAssets = remember(assetManager) {
        collectFrontierAssetPaths(assetManager, root = FrontierMaterialResolver.DEFAULT_ASSET_ROOT)
    }
    val materialResolver = remember(availableAssets) {
        FrontierMaterialResolver(assetExists = { it in availableAssets })
    }
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        if (enable3DStage) {
            // 1. Live edge-to-edge Filament 3D viewport behind the HUD (outside scroll container)
            Frontier3DStage(
                frame = sceneFrame,
                feedbackBus = feedbackBus,
                materialResolver = materialResolver,
                qualityTier = qualityTier,
                preferredBackend = preferredBackend,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(0f)
                    .testTag("frontier_3d_stage_layer")
            )
        } else {
            // Flat scar-tinted fallback preserving legibility without Filament SurfaceView
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(0f)
                    .background(Color(sceneFrame.scar.tintHex).copy(alpha = 0.14f))
                    .testTag("frontier_flat_fallback_layer")
            )
        }

        // 2. Subtle dark edge vignette so monospaced/tabular HUD cards stay crisp over bright lighting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.72f),
                            ObsidianBg.copy(alpha = 0.22f),
                            ObsidianBg.copy(alpha = 0.80f)
                        )
                    )
                )
        )

        // 3. Scrollable HUD & action layer with system insets applied here (not on SurfaceView)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(2f)
                .padding(safePadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("frontier_vertical_slice_root"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = hudContent
        )
    }
}

/**
 * Walks an asset folder safely once and returns full relative paths.
 * Guards against empty directories so `list()` returning `null`/empty on missing dev assets never crashes.
 */
internal fun collectFrontierAssetPaths(
    assetManager: AssetManager,
    root: String
): Set<String> {
    val result = linkedSetOf<String>()
    fun walk(path: String) {
        val entries = runCatching { assetManager.list(path) }.getOrNull().orEmpty()
        if (entries.isEmpty()) return
        for (entry in entries) {
            val child = "$path/$entry"
            val subEntries = runCatching { assetManager.list(child) }.getOrNull().orEmpty()
            if (subEntries.isEmpty()) {
                result += child
            } else {
                walk(child)
            }
        }
    }
    walk(root)
    return result
}
