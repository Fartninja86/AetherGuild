package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.model.AcademyPaceTier
import com.example.model.AcademyTeacher
import com.example.ui.components.Tilt3DPortraitFrame
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun AcademyTeacherDialogCard(
    moodLabel: String,
    speech: String,
    accentColor: Color = GuildGold,
    compact: Boolean = false,
    paceBadge: AcademyPaceTier? = null,
    elapsedSeconds: Int? = null,
    isSpeaking: Boolean = false,
    isVoiceMuted: Boolean = false,
    animationsEnabled: Boolean = true,
    onReplayVoice: (() -> Unit)? = null,
    onTellJoke: (() -> Unit)? = null,
    onToggleVoiceMute: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val portraitSize = if (compact) 52.dp else 82.dp
    val ringAlpha = if (isSpeaking && animationsEnabled) {
        val pulse = rememberInfiniteTransition(label = "teacher_voice_pulse")
        val anim by pulse.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480),
                repeatMode = RepeatMode.Reverse
            ),
            label = "teacher_ring_alpha"
        )
        anim
    } else if (isSpeaking) {
        1.0f
    } else {
        0.9f
    }
    val ringColor = if (isSpeaking) AetherCyan.copy(alpha = ringAlpha) else accentColor
    val ringWidth = if (isSpeaking) 3.dp else 2.dp

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.14f),
                            ObsidianSurface
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (compact) 10.dp else 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Tilt3DPortraitFrame(
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = !animationsEnabled,
                    sheenColor = ringColor,
                    maxTiltDegrees = if (isSpeaking) 11f else 7f,
                    cycleDurationMs = if (isSpeaking) 2600 else 6400,
                    modifier = Modifier
                        .size(portraitSize)
                        .clip(CircleShape)
                        .border(ringWidth, ringColor, CircleShape)
                        .background(ObsidianBg)
                ) {
                    Image(
                        painter = painterResource(id = AcademyTeacher.PORTRAIT_RES),
                        contentDescription = AcademyTeacher.NAME,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (compact) AcademyTeacher.SHORT_NAME else AcademyTeacher.NAME,
                                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GuildGold
                                )
                                if (isSpeaking) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = "Speaking",
                                        tint = AetherCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (!compact) {
                                Text(
                                    text = AcademyTeacher.TITLE,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan
                                )
                            }
                        }

                        if (onReplayVoice != null || onTellJoke != null || onToggleVoiceMute != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (onTellJoke != null) {
                                    IconButton(
                                        onClick = onTellJoke,
                                        modifier = Modifier.testTag("teacher_voice_joke")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SentimentVerySatisfied,
                                            contentDescription = "Hear Professor Quibble tell an unhinged joke",
                                            tint = accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (onReplayVoice != null) {
                                    IconButton(
                                        onClick = onReplayVoice,
                                        modifier = Modifier.testTag("teacher_voice_replay")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Replay,
                                            contentDescription = "Replay Professor Quibble line",
                                            tint = GuildGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (onToggleVoiceMute != null) {
                                    IconButton(
                                        onClick = onToggleVoiceMute,
                                        modifier = Modifier.testTag("teacher_voice_mute")
                                    ) {
                                        Icon(
                                            imageVector = if (isVoiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = if (isVoiceMuted) "Unmute Professor Quibble voice" else "Mute Professor Quibble voice",
                                            tint = if (isVoiceMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = moodLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (paceBadge != null) {
                            val paceColor = Color(paceBadge.accentHex)
                            Surface(
                                color = paceColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, paceColor)
                            ) {
                                Text(
                                    text = if (elapsedSeconds != null) {
                                        "${paceBadge.badgeLabel} • ${elapsedSeconds}s"
                                    } else {
                                        paceBadge.badgeLabel
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = paceColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "\"$speech\"",
                        style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
