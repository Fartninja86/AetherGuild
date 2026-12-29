package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.AmbientMusicZone
import com.example.audio.SoundEffectKind
import com.example.model.CinematicCutscene
import com.example.model.CutsceneFxKind
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen widescreen letterboxed Movie Scene Theater with:
 * - Ken Burns camera pans over bespoke painted artwork (static crisp frame on Android Lite)
 * - Atmospheric particle FX (Rain, Embers, Floating Lanterns, Starlight Rift, Golden Petals)
 * - Dramatic twist screen-shake & flash transitions
 * - Synchronized PCM16 cinematic SFX, ambient music zone shifts, and Gemini neural voice acting
 */
@Composable
fun CinematicCutscenePlayer(
    cutscene: CinematicCutscene,
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    animationResolution: com.example.data.AnimationResolutionPreference = com.example.data.AnimationResolutionPreference.AUTO,
    onPlaySfx: (SoundEffectKind) -> Unit = {},
    onShiftMusicZone: (AmbientMusicZone) -> Unit = {},
    onSpeakVoiceCue: (speakerTag: String, voiceName: String, actingDirection: String, line: String) -> Unit = { _, _, _, _ -> },
    onStopVoice: () -> Unit = {},
    onDismiss: () -> Unit
) {
    BackHandler {
        onStopVoice()
        onDismiss()
    }

    var slideIdx by remember(cutscene.id) { mutableIntStateOf(0) }
    var autoPlay by remember(cutscene.id) { mutableStateOf(true) }
    var voiceMuted by remember { mutableStateOf(false) }
    var displayedChars by remember(cutscene.id, slideIdx) { mutableIntStateOf(0) }
    var flashAlpha by remember(cutscene.id, slideIdx) { mutableFloatStateOf(0f) }
    var shakePx by remember(cutscene.id, slideIdx) { mutableFloatStateOf(0f) }

    val slide = cutscene.slides.getOrElse(slideIdx) { cutscene.slides.first() }
    val isLastSlide = slideIdx >= cutscene.slides.lastIndex

    // Smooth atmospheric loop (gated completely when animationsEnabled == false!)
    val fxProgress by if (animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "cutscene_fx_loop")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 8500, easing = LinearEasing)),
            label = "cutscene_fx_t"
        )
    } else {
        remember { mutableFloatStateOf(0.35f) }
    }

    val vignetteBrush = remember {
        Brush.verticalGradient(
            0f to Color.Black.copy(alpha = 0.78f),
            0.20f to Color.Transparent,
            0.56f to Color.Black.copy(alpha = 0.28f),
            0.84f to Color.Black.copy(alpha = 0.88f),
            1f to Color.Black.copy(alpha = 0.96f)
        )
    }

    // Audio cues + ambient music shift fire ONCE per shot (never re-fired on mute toggle!)
    LaunchedEffect(cutscene.id, slideIdx) {
        onShiftMusicZone(slide.musicZone)
        onPlaySfx(slide.sfxCue)
        if (!voiceMuted) {
            slide.voiceCue?.let { cue ->
                onSpeakVoiceCue(
                    cue.speakerTag,
                    cue.prebuiltVoiceName,
                    cue.actingDirection,
                    slide.caption.trim('"')
                )
            }
        }
    }

    LaunchedEffect(cutscene.id, slideIdx, animationsEnabled) {
        if (animationsEnabled && (slide.shakeOnEnter || slide.flashColorHex != null)) {
            flashAlpha = if (slide.flashColorHex != null) 0.55f else 0f
            for (step in 0..8) {
                shakePx = if (slide.shakeOnEnter) (if (step % 2 == 0) 1f else -1f) * (10f - step * 1.1f) else 0f
                flashAlpha = (flashAlpha - 0.065f).coerceAtLeast(0f)
                delay(32L)
            }
            shakePx = 0f
            flashAlpha = 0f
        } else {
            shakePx = 0f
            flashAlpha = 0f
        }
    }

    LaunchedEffect(cutscene.id, slideIdx, animationsEnabled) {
        if (!animationsEnabled) {
            displayedChars = slide.caption.length
        } else {
            displayedChars = 0
            while (displayedChars < slide.caption.length) {
                displayedChars = (displayedChars + 2).coerceAtMost(slide.caption.length)
                delay(24L)
            }
        }
    }

    // Gentle auto-advance so players can relax and watch it like a real movie scene
    LaunchedEffect(cutscene.id, slideIdx, autoPlay) {
        if (!autoPlay) return@LaunchedEffect
        delay(slide.autoAdvanceMs)
        if (slideIdx < cutscene.slides.lastIndex) {
            slideIdx += 1
        }
    }

    Dialog(
        onDismissRequest = {
            onStopVoice()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Scaffold(
            containerColor = Color.Black,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .padding(padding)
                    .testTag("cinematic_cutscene_player")
            ) {
                // Full-bleed painted scene with subtle Ken Burns pan & shake
                AnimatedContent(
                    targetState = slide,
                    transitionSpec = { fadeIn(tween(if (animationsEnabled) 520 else 0)) togetherWith fadeOut(tween(if (animationsEnabled) 320 else 0)) },
                    label = "cutscene_shot_transition",
                    modifier = Modifier.fillMaxSize()
                ) { activeSlide ->
                    val kenBurnsScale = if (animationsEnabled) 1.04f + (fxProgress * 0.09f) else 1.0f
                    val kenBurnsX = if (animationsEnabled) ((fxProgress - 0.5f) * 34f * activeSlide.panDirection) else 0f

                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = activeSlide.backdropResId),
                            contentDescription = activeSlide.moodBadge,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = kenBurnsScale
                                    scaleY = kenBurnsScale
                                    translationX = kenBurnsX + shakePx
                                }
                        )

                        // Atmospheric Movie FX Layer (respects Android Lite, lowGraphicsMode & 480p/720p resolution!)
                        if (animationsEnabled) {
                            CutsceneAtmosphereCanvas(
                                fxKind = activeSlide.fxKind,
                                progress = fxProgress,
                                lowGraphicsMode = lowGraphicsMode,
                                animationResolution = animationResolution,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Cinematic vignette & letterbox shading for crisp subtitle contrast
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(vignetteBrush)
                        )
                    }
                }

                // Plot-Twist / Impact Flash overlay
                if (flashAlpha > 0f && slide.flashColorHex != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(slide.flashColorHex).copy(alpha = flashAlpha))
                    )
                }

                // Cinema Top Letterbox Control Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = cutscene.accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = cutscene.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = GuildGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${cutscene.subtitle} • Shot ${slideIdx + 1}/${cutscene.slides.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan,
                            maxLines = 1
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { autoPlay = !autoPlay },
                            modifier = Modifier.testTag("cutscene_toggle_autoplay")
                        ) {
                            Icon(
                                imageVector = if (autoPlay) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (autoPlay) "Pause auto-play" else "Resume auto-play",
                                tint = if (autoPlay) GuildGold else Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                voiceMuted = !voiceMuted
                                if (voiceMuted) onStopVoice()
                            },
                            modifier = Modifier.testTag("cutscene_toggle_mute")
                        ) {
                            Icon(
                                imageVector = if (voiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (voiceMuted) "Unmute scene voice" else "Mute scene voice",
                                tint = if (voiceMuted) EmberCoral else AetherCyan
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onStopVoice()
                                onDismiss()
                            },
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cutscene_skip_button")
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Skip", color = Color.White)
                        }
                    }
                }

                // Cinema Bottom Subtitle Theater Panel
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (slideIdx + 1).toFloat() / cutscene.slides.size.coerceAtLeast(1) },
                        color = cutscene.accent,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )

                    Surface(
                        color = Color(0xCC0D1021),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, cutscene.accent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (displayedChars < slide.caption.length) {
                                    displayedChars = slide.caption.length
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = slide.speakerLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = cutscene.accent.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = slide.moodBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cutscene.accent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = slide.caption.take(displayedChars),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cutscene_caption_text")
                            )
                            slide.voiceCue?.let { cue ->
                                OutlinedButton(
                                    onClick = {
                                        voiceMuted = false
                                        autoPlay = false // Let the player hear the full voice line without jumping
                                        onSpeakVoiceCue(
                                            cue.speakerTag,
                                            cue.prebuiltVoiceName,
                                            cue.actingDirection,
                                            slide.caption.trim('"')
                                        )
                                    },
                                    border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("cutscene_replay_voice")
                                ) {
                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Replay Voice (${cue.prebuiltVoiceName})", color = AetherCyan, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (displayedChars < slide.caption.length) {
                                    displayedChars = slide.caption.length
                                } else if (slideIdx > 0) {
                                    slideIdx -= 1
                                }
                            },
                            enabled = slideIdx > 0 || displayedChars < slide.caption.length,
                            border = BorderStroke(1.dp, ObsidianOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cutscene_prev_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(if (displayedChars < slide.caption.length) "Reveal" else "Back")
                        }
                        Button(
                            onClick = {
                                if (isLastSlide) {
                                    onStopVoice()
                                    onDismiss()
                                } else {
                                    slideIdx += 1
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("cutscene_next_button")
                        ) {
                            Text(if (isLastSlide) "Finish Scene" else "Next Shot", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(5.dp))
                            Icon(
                                imageVector = if (isLastSlide) Icons.Rounded.AutoAwesome else Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CutsceneAtmosphereCanvas(
    fxKind: CutsceneFxKind,
    progress: Float,
    lowGraphicsMode: Boolean,
    animationResolution: com.example.data.AnimationResolutionPreference,
    modifier: Modifier = Modifier
) {
    val is480p = lowGraphicsMode || animationResolution == com.example.data.AnimationResolutionPreference.P480
    val count = when {
        is480p -> 12
        fxKind == CutsceneFxKind.RAIN -> 38
        fxKind == CutsceneFxKind.STARLIGHT_RIFT -> 30
        else -> 22
    }
    val rainColor = remember { Color(0x66B3E5FC) }
    val emberOrange = remember { Color(0xAAFF7043) }
    val emberGold = remember { Color(0xCCFFD54F) }
    val lanternGlow = remember { Color(0x33FFD54F) }
    val lanternCore = remember { Color(0xCCFFEB99) }
    val riftAmethyst = remember { Color(0xBBA28CFF) }
    val riftCyan = remember { Color(0xBB4CC4E8) }
    val riftGold = remember { Color(0xBBFFE082) }
    val petalGold = remember { Color(0xBBE3B341) }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until count) {
            val seed = (i * 197 + 31) % 1000 / 1000f
            val seed2 = (i * 421 + 73) % 1000 / 1000f
            when (fxKind) {
                CutsceneFxKind.RAIN -> {
                    val x = ((seed + progress * 0.45f) % 1f) * w
                    val y = ((seed2 + progress * 3.6f) % 1f) * h
                    drawLine(
                        color = rainColor,
                        start = Offset(x, y),
                        end = Offset(x - 10f, y + 36f),
                        strokeWidth = 2f
                    )
                }
                CutsceneFxKind.EMBERS -> {
                    val x = (seed + sin(progress * 6.28f + i) * 0.04f).coerceIn(0f, 1f) * w
                    val y = ((1f - ((seed2 + progress * 1.4f) % 1f))) * h
                    drawCircle(
                        color = if (i % 2 == 0) emberOrange else emberGold,
                        radius = 2.5f + (i % 4) * 1.4f,
                        center = Offset(x, y)
                    )
                }
                CutsceneFxKind.LANTERNS -> {
                    val x = (seed + sin(progress * 4.5f + i * 0.9f) * 0.025f).coerceIn(0f, 1f) * w
                    val y = ((1f - ((seed2 + progress * 0.55f) % 1f))) * h
                    drawCircle(
                        color = lanternGlow,
                        radius = 12f + (i % 3) * 5f,
                        center = Offset(x, y)
                    )
                    drawCircle(
                        color = lanternCore,
                        radius = 4f + (i % 2) * 1.5f,
                        center = Offset(x, y)
                    )
                }
                CutsceneFxKind.STARLIGHT_RIFT -> {
                    val x = (seed + cos(progress * 5.2f + i) * 0.06f).coerceIn(0f, 1f) * w
                    val y = ((seed2 + progress * (0.9f + (i % 3) * 0.35f)) % 1f) * h
                    val starColor = when (i % 3) {
                        0 -> riftAmethyst
                        1 -> riftCyan
                        else -> riftGold
                    }
                    drawCircle(color = starColor, radius = 2.5f + (i % 4) * 1.8f, center = Offset(x, y))
                    if (i % 5 == 0) {
                        drawLine(
                            color = starColor.copy(alpha = 0.5f),
                            start = Offset(x, y),
                            end = Offset(x + 22f, y - 22f),
                            strokeWidth = 2f
                        )
                    }
                }
                CutsceneFxKind.GOLDEN_PETALS -> {
                    val x = ((seed + sin(progress * 6.28f + i * 0.6f) * 0.05f + 1f) % 1f) * w
                    val y = ((seed2 + progress * 0.85f) % 1f) * h
                    drawCircle(
                        color = petalGold,
                        radius = 3.5f + (i % 3) * 1.5f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
