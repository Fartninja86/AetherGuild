package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import com.example.data.rememberHdPainter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Motion choreography profiles for the GPU-accelerated 2.5D/3D camera rig.
 * Uses pure graphicsLayer perspective transforms (rotationX/Y, cameraDistance,
 * multi-plane parallax depth slicing) with zero extra APK weight and automatic
 * static-frame downgrade on Android Lite devices.
 */
enum class DepthCameraPreset {
    ORBIT_DRIFT,
    DOLLY_PUSH,
    CRANE_REVEAL,
    HERO_SWEEP
}

private data class CameraTransformSnapshot(
    val farRotY: Float,
    val farRotX: Float,
    val farScale: Float,
    val farTx: Float,
    val farTy: Float
)

private fun computeCameraTransform(
    t: Float,
    cameraPreset: DepthCameraPreset,
    tiltDegrees: Float,
    panDirection: Float
): CameraTransformSnapshot {
    val angle = t * (2.0 * PI)
    val waveA = sin(angle).toFloat()
    val waveB = cos(angle).toFloat()
    val waveHalf = sin(angle * 0.5).toFloat()

    return when (cameraPreset) {
        DepthCameraPreset.ORBIT_DRIFT -> CameraTransformSnapshot(
            farRotY = waveA * tiltDegrees * panDirection,
            farRotX = waveB * (tiltDegrees * 0.42f),
            farScale = 1.16f + (waveHalf * 0.045f),
            farTx = waveA * 22f * panDirection,
            farTy = waveB * 11f
        )
        DepthCameraPreset.DOLLY_PUSH -> CameraTransformSnapshot(
            farRotY = waveA * (tiltDegrees * 0.55f) * panDirection,
            farRotX = -1.5f + waveB * (tiltDegrees * 0.35f),
            farScale = 1.13f + (t * 0.13f),
            farTx = (t - 0.5f) * 32f * panDirection,
            farTy = (0.5f - t) * 14f
        )
        DepthCameraPreset.CRANE_REVEAL -> CameraTransformSnapshot(
            farRotY = waveB * (tiltDegrees * 0.65f) * panDirection,
            farRotX = 4.2f - (t * 6.5f),
            farScale = 1.19f - (waveHalf * 0.05f),
            farTx = waveA * 18f * panDirection,
            farTy = (0.5f - t) * 26f
        )
        DepthCameraPreset.HERO_SWEEP -> CameraTransformSnapshot(
            farRotY = (t - 0.5f) * tiltDegrees * 1.6f * panDirection,
            farRotX = waveA * (tiltDegrees * 0.38f),
            farScale = 1.18f + (sin(t * PI).toFloat() * 0.055f),
            farTx = (0.5f - t) * 38f * panDirection,
            farTy = waveA * 9f
        )
    }
}

/**
 * Renders any painted artwork resource as a multi-plane 2.5D/3D depth scene:
 * 1. Perspective-tilted far backdrop plane (rotationX/Y + slow dolly zoom).
 * 2. Counter-shifted midground depth echo plane for tactile parallax volume.
 * 3. Optional tilted 3D perspective horizon plane (ideal for academy/nexus/tutorials).
 * 4. Volumetric drifting light shafts (skipped when lowGraphicsMode == true).
 * 5. Two depth-sorted particle planes (far slow dust + near fast glowing motes).
 *
 * Reads animation progress lazily inside graphicsLayer / Canvas so host screens
 * never recompose on animation ticks, and renders statically on Android Lite.
 */
@Composable
fun DepthParallaxStage(
    @DrawableRes imageResId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    accentColor: Color = Color(0xFFF3C65F),
    secondaryAccent: Color = Color(0xFF4BE2EC),
    cameraPreset: DepthCameraPreset = DepthCameraPreset.ORBIT_DRIFT,
    panDirection: Float = 1f,
    baseAlpha: Float = 1f,
    tiltDegrees: Float = 6.5f,
    showHorizonGrid: Boolean = false,
    showVolumetricRays: Boolean = true,
    showDepthParticles: Boolean = true,
    cycleDurationMs: Int = 12000,
    progressOverride: Float? = null,
    progressProvider: (() -> Float)? = null,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val density = LocalDensity.current.density.coerceAtLeast(1f)
    val animatedState: State<Float>? = if (progressOverride == null && progressProvider == null && animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "depth_stage_loop")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = cycleDurationMs, easing = LinearEasing)),
            label = "depth_stage_t"
        )
    } else {
        null
    }
    val readProgress: () -> Float = {
        progressOverride ?: progressProvider?.invoke() ?: animatedState?.value ?: 0.25f
    }

    val camDist = (14f * density).coerceAtLeast(8f)
    val painter = rememberHdPainter(imageResId = imageResId)

    Box(modifier = modifier) {
        // Plane 1: Far perspective-tilted artwork backdrop
        Image(
            painter = painter,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            alpha = baseAlpha,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (animationsEnabled) {
                        val cam = computeCameraTransform(readProgress(), cameraPreset, tiltDegrees, panDirection)
                        cameraDistance = camDist
                        rotationY = cam.farRotY
                        rotationX = cam.farRotX
                        scaleX = cam.farScale
                        scaleY = cam.farScale
                        translationX = cam.farTx
                        translationY = cam.farTy
                    } else {
                        scaleX = 1.02f
                        scaleY = 1.02f
                    }
                }
        )

        // Plane 2: Subtle midground parallax slice for 2.5D depth separation
        if (animationsEnabled && !lowGraphicsMode) {
            Image(
                painter = painter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = baseAlpha * 0.20f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val cam = computeCameraTransform(readProgress(), cameraPreset, tiltDegrees, panDirection)
                        cameraDistance = camDist * 0.85f
                        rotationY = -cam.farRotY * 0.45f
                        rotationX = cam.farRotX * 0.55f
                        scaleX = cam.farScale + 0.08f
                        scaleY = cam.farScale + 0.08f
                        translationX = -cam.farTx * 0.55f
                        translationY = -cam.farTy * 0.40f
                    }
            )
        }

        // Plane 3: Optional tilted 3D perspective horizon lines
        if (showHorizonGrid && (!lowGraphicsMode || !animationsEnabled)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPerspectiveHorizon(
                    progress = if (animationsEnabled) readProgress() else 0.15f,
                    primary = secondaryAccent.copy(alpha = 0.16f),
                    glow = accentColor.copy(alpha = 0.10f)
                )
            }
        }

        // Plane 4: Volumetric diagonal light shafts & ambient depth sheen
        if (showVolumetricRays && animationsEnabled && !lowGraphicsMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawVolumetricRays(
                    progress = readProgress(),
                    primary = accentColor,
                    secondary = secondaryAccent,
                    panDirection = panDirection
                )
            }
        }

        // Plane 5: Dual depth-sorted floating 3D dust / starlight motes
        if (showDepthParticles && animationsEnabled) {
            val particleCount = if (lowGraphicsMode) 10 else 22
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawDepthMotes(
                    progress = readProgress(),
                    count = particleCount,
                    primary = accentColor,
                    secondary = secondaryAccent,
                    panDirection = panDirection
                )
            }
        }

        content()
    }
}

/**
 * Wraps any portrait or emblem in a gently orbiting 2.5D/3D perspective frame
 * with a soft sweeping specular highlight. Renders statically on Android Lite.
 */
@Composable
fun Tilt3DPortraitFrame(
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    sheenColor: Color = Color(0xFFF3C65F),
    maxTiltDegrees: Float = 8f,
    cycleDurationMs: Int = 6400,
    progressOverride: Float? = null,
    progressProvider: (() -> Float)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current.density.coerceAtLeast(1f)
    val animatedState: State<Float>? = if (progressOverride == null && progressProvider == null && animationsEnabled) {
        val inf = rememberInfiniteTransition(label = "portrait_3d_loop")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = cycleDurationMs, easing = LinearEasing)),
            label = "portrait_3d_t"
        )
    } else {
        null
    }
    val readProgress: () -> Float = {
        progressOverride ?: progressProvider?.invoke() ?: animatedState?.value ?: 0f
    }

    Box(
        modifier = modifier.graphicsLayer {
            if (animationsEnabled) {
                val angle = readProgress() * (2.0 * PI)
                cameraDistance = 12f * density
                rotationY = sin(angle).toFloat() * maxTiltDegrees
                rotationX = cos(angle).toFloat() * (maxTiltDegrees * 0.52f)
                translationY = sin(angle).toFloat() * 3.5f
            }
        }
    ) {
        content()
        if (animationsEnabled && !lowGraphicsMode) {
            val sheenColors = remember(sheenColor) {
                listOf(
                    Color.Transparent,
                    sheenColor.copy(alpha = 0.20f),
                    Color.White.copy(alpha = 0.14f),
                    Color.Transparent
                )
            }
            Canvas(modifier = Modifier.matchParentSize()) {
                val t = readProgress()
                val sweepCenter = (t * 1.4f - 0.2f).coerceIn(-0.4f, 1.4f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = sheenColors,
                        start = Offset(sweepCenter * size.width - 80f, 0f),
                        end = Offset(sweepCenter * size.width + 60f, size.height)
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawPerspectiveHorizon(
    progress: Float,
    primary: Color,
    glow: Color
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.62f
    val vanishX = w * (0.5f + sin(progress * 2.0 * PI).toFloat() * 0.05f)

    // Subtle horizon atmosphere glow
    drawRect(
        brush = Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.55f to Color.Transparent,
            0.66f to glow,
            1.0f to Color.Transparent
        )
    )

    // Converging perspective rays (3D floor illusion)
    val rayCount = 9
    for (i in -rayCount / 2..rayCount / 2) {
        val bottomX = w * 0.5f + i * (w * 0.24f)
        drawLine(
            color = primary,
            start = Offset(vanishX, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = 1.2f
        )
    }

    // Receding horizontal depth lines moving forward gently
    val rings = 5
    for (i in 0 until rings) {
        val depth = ((i.toFloat() / rings) + progress * 0.5f) % 1f
        val eased = depth * depth
        val y = horizonY + eased * (h - horizonY)
        drawLine(
            color = primary.copy(alpha = primary.alpha * (0.25f + eased * 0.75f)),
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1f + eased * 1.4f
        )
    }
}

private fun DrawScope.drawVolumetricRays(
    progress: Float,
    primary: Color,
    secondary: Color,
    panDirection: Float
) {
    val w = size.width
    val h = size.height
    val drift = sin(progress * 2.0 * PI).toFloat() * 0.14f * panDirection

    for (i in 0 until 3) {
        val baseX = w * (0.18f + i * 0.31f + drift)
        val rayWidth = w * (0.09f + (i % 2) * 0.05f)
        val color = if (i % 2 == 0) primary else secondary
        val path = Path().apply {
            moveTo(baseX - rayWidth * 0.3f, 0f)
            lineTo(baseX + rayWidth * 0.55f, 0f)
            lineTo(baseX + rayWidth * 1.55f, h)
            lineTo(baseX - rayWidth * 0.15f, h)
            close()
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = 0.14f),
                    color.copy(alpha = 0.05f),
                    Color.Transparent
                )
            )
        )
    }
}

private fun DrawScope.drawDepthMotes(
    progress: Float,
    count: Int,
    primary: Color,
    secondary: Color,
    panDirection: Float
) {
    val w = size.width
    val h = size.height
    for (i in 0 until count) {
        // Depth z in [0.25 (far), 1.0 (near)] drives size, speed, and alpha
        val z = 0.25f + ((i * 0.37f) % 0.75f)
        val seedX = (i * 0.6180339f) % 1f
        val seedY = (i * 0.4142135f) % 1f
        val speedX = (0.06f + z * 0.18f) * panDirection
        val speedY = 0.10f + z * 0.28f

        val rawX = (seedX + sin(progress * 2.0 * PI + i).toFloat() * 0.04f + progress * speedX + 2f) % 1f
        val rawY = (1f - ((seedY + progress * speedY) % 1f))
        val color = when (i % 3) {
            0 -> primary
            1 -> secondary
            else -> Color.White
        }
        val radius = (1.1f + z * 3.4f)
        val alpha = 0.18f + z * 0.46f

        if (z > 0.72f) {
            drawCircle(
                color = color.copy(alpha = alpha * 0.25f),
                radius = radius * 2.4f,
                center = Offset(rawX * w, rawY * h)
            )
        }
        drawCircle(
            color = color.copy(alpha = alpha),
            radius = radius,
            center = Offset(rawX * w, rawY * h)
        )
    }
}
