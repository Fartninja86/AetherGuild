package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LoadingTransitionContext
import com.example.model.LoadingTipsCatalog
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.ui.components.Tilt3DPortraitFrame
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay

/**
 * Lightweight, Android-Lite-friendly loading screen displayed while transitioning
 * between the Academy and the Guild / Main World, or when preparing the Guild Hall.
 * Features a funny character line up top and practical gameplay tips below.
 */
@Composable
fun CharacterLoadingOverlay(
    context: LoadingTransitionContext,
    durationMillis: Int = 2200,
    animationsEnabled: Boolean = true,
    onSpeakQuip: ((com.example.model.GuildCharacterId?, String) -> Unit)? = null,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var slideIndex by remember(context) { mutableIntStateOf(0) }
    val slide = remember(context, slideIndex) {
        LoadingTipsCatalog.slideFor(context, slideIndex)
    }
    val accent = Color(slide.quip.accentHex)

    var progress by remember(context) { mutableFloatStateOf(0.08f) }

    LaunchedEffect(context, slideIndex) {
        onSpeakQuip?.invoke(slide.quip.guildCharacterId, slide.quip.line)
    }

    LaunchedEffect(context, durationMillis) {
        // Discrete lightweight ticks avoid allocating continuous infinite animations on Lite phones
        val steps = if (animationsEnabled) 20 else 6
        val tickDelay = (durationMillis / steps).coerceAtLeast(40).toLong()
        for (i in 1..steps) {
            delay(tickDelay)
            progress = (i.toFloat() / steps.toFloat()).coerceIn(0.08f, 1f)
        }
        onFinished()
    }

    val backdropRes = if (context == LoadingTransitionContext.ACADEMY_TO_GUILD) {
        R.drawable.img_town_evolving_1797824842905
    } else {
        R.drawable.img_scene_found_family_1798522415170
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("character_loading_overlay")
    ) {
        DepthParallaxStage(
            imageResId = backdropRes,
            contentDescription = null,
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = !animationsEnabled,
            accentColor = accent,
            secondaryAccent = AetherCyan,
            cameraPreset = DepthCameraPreset.HERO_SWEEP,
            baseAlpha = 0.55f,
            showHorizonGrid = false,
            showVolumetricRays = true,
            showDepthParticles = true,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg.copy(alpha = 0.55f))
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(if (slide.quip.auraEnabled) 2.dp else 1.5.dp, accent),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (context == LoadingTransitionContext.ACADEMY_TO_GUILD) {
                        "ENTERING OAKHAVEN & THE GUILD"
                    } else {
                        "OPENING THE ADVENTURER'S GUILD"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                // Portrait (Rowan keeps a static lightweight sovereign aura on Lite devices)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(if (slide.quip.auraEnabled) 108.dp else 94.dp)
                ) {
                    if (slide.quip.auraEnabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            GuildGold.copy(alpha = 0.45f),
                                            AmethystArcane.copy(alpha = 0.30f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(2.dp, GuildGold, CircleShape)
                        )
                    }
                    Tilt3DPortraitFrame(
                        animationsEnabled = animationsEnabled,
                        lowGraphicsMode = !animationsEnabled,
                        sheenColor = accent,
                        maxTiltDegrees = 9f,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .border(2.dp, accent, CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = slide.quip.portraitResId),
                            contentDescription = slide.quip.speakerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = slide.quip.speakerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (slide.quip.auraEnabled) GuildGold else accent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = slide.quip.speakerRole,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Laugh-out-loud character line
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "\"${slide.quip.line}\"",
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(14.dp)
                            .testTag("loading_screen_character_quote")
                    )
                }

                // Lightweight linear progress indicator
                LinearProgressIndicator(
                    progress = { progress },
                    color = accent,
                    trackColor = ObsidianBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                // Gameplay tip directly below
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("loading_screen_tip_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = "Gameplay Tip",
                            tint = EmeraldSage,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "TIP • ${slide.tip.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = slide.tip.tip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { slideIndex += 1 },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("loading_screen_next_tip")
                    ) {
                        Text("Next Quip & Tip", maxLines = 1)
                    }
                    Button(
                        onClick = onFinished,
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("loading_screen_skip_button")
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Continue", maxLines = 1)
                    }
                }
            }
        }
        }
    }
}
