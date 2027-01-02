package com.example.frontier.render

import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.GraphicsApiBackend
import com.example.ui.frontier.FrontierJuiceBus

/**
 * Compose host for [FilamentFrontierRenderer] that binds `SurfaceView` creation
 * and `ON_RESUME` / `ON_PAUSE` / `ON_DESTROY` cleanly to [LocalLifecycleOwner].
 *
 * Adapted to this repository's real [FrontierJuiceBus] and [FrontierQualityTier] types.
 */
@Composable
fun Frontier3DStage(
    frame: FrontierSceneFrame,
    feedbackBus: FrontierJuiceBus,
    materialResolver: FrontierMaterialResolver,
    qualityTier: FrontierQualityTier,
    preferredBackend: GraphicsApiBackend = GraphicsApiBackend.VULKAN_PRIMARY,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = remember(materialResolver, preferredBackend, qualityTier) {
        FilamentFrontierRenderer(
            materialResolver = materialResolver,
            preferredBackend = preferredBackend,
            initialTier = qualityTier
        )
    }

    LaunchedEffect(frame.deduplicationKey, qualityTier) {
        renderer.syncFrame(frame)
    }

    LaunchedEffect(feedbackBus, renderer) {
        feedbackBus.events.collect { event ->
            renderer.applyFeedback(event)
        }
    }

    DisposableEffect(lifecycleOwner, renderer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> renderer.resume()
                Lifecycle.Event.ON_PAUSE -> renderer.pause()
                Lifecycle.Event.ON_DESTROY -> renderer.release()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            renderer.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            SurfaceView(context).also { view ->
                renderer.attach(view, qualityTier)
            }
        }
    )
}
