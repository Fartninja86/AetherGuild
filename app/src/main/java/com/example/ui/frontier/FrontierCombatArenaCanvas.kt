package com.example.ui.frontier

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.survival.FrontierCombatAction
import com.example.model.survival.FrontierCombatEngine
import com.example.model.survival.FrontierCombatState
import com.example.model.survival.FrontierEnemyAiState
import com.example.model.survival.FrontierSnapshot
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateMutedText
import kotlin.math.roundToInt

/**
 * Unified 3-action Frontier combat arena using pure Compose Canvas ground telegraphs,
 * directional rift tinting, and a contextual AP Arc (zero retro sprite dependency).
 */
@Composable
internal fun FrontierCombatArena(
    snapshot: FrontierSnapshot,
    combat: FrontierCombatState,
    shakePx: Float,
    animationsEnabled: Boolean,
    onAction: (FrontierCombatAction) -> Unit,
    onPullBackLeash: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sector = snapshot.currentSector
    val scarColor = Color(sector.scar.tintHex)
    val telegraphing = combat.enemyState == FrontierEnemyAiState.TELEGRAPH
    val apFraction by animateFloatAsState(
        targetValue = (combat.heroAp.toFloat() / combat.maxAp.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(if (animationsEnabled) 180 else 0),
        label = "frontier_combat_ap_arc"
    )
    val foeHpFraction = (combat.foeHp.toFloat() / combat.foeMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val heroHpFraction = (combat.heroHp.toFloat() / combat.heroMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(if (animationsEnabled) shakePx.roundToInt() else 0, 0) }
            .testTag("frontier_combat_arena"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Minimal Canvas Arena Stage with Ground Telegraph Ring & Contextual AP Arc
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurface,
            border = BorderStroke(
                width = if (telegraphing) 2.dp else 1.dp,
                color = if (telegraphing) EmberCoral else ObsidianOutline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Atmospheric rift horizon wash
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg,
                                scarColor.copy(alpha = if (telegraphing) 0.22f else 0.12f),
                                ObsidianBg.copy(alpha = 0.96f)
                            )
                        )
                    )
                    // Subtle perspective frontier ground plane lines
                    val horizonY = h * 0.42f
                    drawLine(
                        color = scarColor.copy(alpha = 0.28f),
                        start = Offset(0f, horizonY),
                        end = Offset(w, horizonY),
                        strokeWidth = 1.5f
                    )
                    // Enemy ground telegraph ring (right side)
                    val foeCenter = Offset(w * 0.72f, h * 0.62f)
                    val ringRadius = if (telegraphing) minOf(w, h) * 0.24f else minOf(w, h) * 0.16f
                    drawOval(
                        color = when {
                            combat.isStaggered -> GuildGold.copy(alpha = 0.24f)
                            telegraphing -> EmberCoral.copy(alpha = 0.36f)
                            else -> scarColor.copy(alpha = 0.14f)
                        },
                        topLeft = Offset(foeCenter.x - ringRadius, foeCenter.y - ringRadius * 0.36f),
                        size = Size(ringRadius * 2f, ringRadius * 0.72f)
                    )
                    drawOval(
                        color = when {
                            combat.isStaggered -> GuildGold
                            telegraphing -> EmberCoral
                            else -> scarColor.copy(alpha = 0.65f)
                        },
                        topLeft = Offset(foeCenter.x - ringRadius, foeCenter.y - ringRadius * 0.36f),
                        size = Size(ringRadius * 2f, ringRadius * 0.72f),
                        style = Stroke(width = if (telegraphing) 4f else 2f)
                    )
                    // Abstract Frontier foe monolith silhouette
                    val foeBodyH = h * 0.34f
                    val foeBodyW = w * 0.08f
                    drawRoundRect(
                        color = if (combat.isStaggered) GuildGold else if (telegraphing) EmberCoral else Color(0xFF9AA3BD),
                        topLeft = Offset(foeCenter.x - foeBodyW / 2f, foeCenter.y - foeBodyH),
                        size = Size(foeBodyW, foeBodyH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
                    )

                    // Hero Contextual AP Arc (left side)
                    val heroCenter = Offset(w * 0.27f, h * 0.60f)
                    val arcR = minOf(w, h) * 0.24f
                    drawArc(
                        color = ObsidianOutline.copy(alpha = 0.65f),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(heroCenter.x - arcR, heroCenter.y - arcR),
                        size = Size(arcR * 2f, arcR * 2f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = when {
                            combat.guardActiveSec > 0f -> AetherCyan
                            combat.heroAp < 12 -> EmberCoral
                            else -> GuildGold
                        },
                        startAngle = 140f,
                        sweepAngle = 260f * apFraction,
                        useCenter = false,
                        topLeft = Offset(heroCenter.x - arcR, heroCenter.y - arcR),
                        size = Size(arcR * 2f, arcR * 2f),
                        style = Stroke(width = 7f, cap = StrokeCap.Round)
                    )
                    // Hero spearhead marker
                    val heroBodyH = h * 0.28f
                    drawCircle(
                        color = if (combat.guardActiveSec > 0f) AetherCyan else GuildGold,
                        radius = heroBodyH * 0.28f,
                        center = Offset(heroCenter.x, heroCenter.y - heroBodyH * 0.3f)
                    )
                }

                // Top Foe Telemetry Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = combat.foeName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = ParchmentText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { foeHpFraction },
                            color = if (combat.isStaggered) GuildGold else EmberCoral,
                            trackColor = ObsidianBg,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .padding(top = 4.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                    Surface(
                        color = when {
                            combat.isStaggered -> GuildGold.copy(alpha = 0.22f)
                            telegraphing -> EmberCoral.copy(alpha = 0.25f)
                            else -> ObsidianBg.copy(alpha = 0.85f)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            when {
                                combat.isStaggered -> GuildGold
                                telegraphing -> EmberCoral
                                else -> ObsidianOutline
                            }
                        )
                    ) {
                        Text(
                            text = if (combat.isStaggered) "BREAK" else combat.enemyState.displayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                combat.isStaggered -> GuildGold
                                telegraphing -> EmberCoral
                                else -> AetherCyan
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Bottom Combat Readout
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(ObsidianBg.copy(alpha = 0.72f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HP ${combat.heroHp}/${combat.heroMaxHp} • AP ${combat.heroAp}/${combat.maxAp}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (heroHpFraction < 0.3f) EmberCoral else EmeraldSage
                    )
                    Text(
                        text = "Stagger ${combat.stagger.roundToInt()}% • Dist ${"%.0f".format(combat.enemyDistanceMeters)}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMutedText
                    )
                }
            }
        }

        // Single-line tactical feedback
        Text(
            text = combat.lastActionEvent,
            style = MaterialTheme.typography.bodySmall,
            color = if (telegraphing) EmberCoral else AetherCyan,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // The 3 Unified Combat Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FrontierCombatAction.entries.forEach { action ->
                val cost = FrontierCombatEngine.apCostFor(action, snapshot)
                val container = when (action) {
                    FrontierCombatAction.STRIKE_FINISHER -> GuildGold
                    FrontierCombatAction.GUARD_DODGE -> if (telegraphing) EmberCoral else AetherCyan
                    FrontierCombatAction.CHARTER_SKILL -> AmethystArcane
                }
                val icon = when (action) {
                    FrontierCombatAction.STRIKE_FINISHER -> Icons.Rounded.Bolt
                    FrontierCombatAction.GUARD_DODGE -> Icons.Rounded.Shield
                    FrontierCombatAction.CHARTER_SKILL -> Icons.Rounded.AutoAwesome
                }
                Button(
                    onClick = { onAction(action) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = container,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp)
                        .testTag("frontier_combat_${action.name.lowercase()}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = if (action == FrontierCombatAction.GUARD_DODGE && telegraphing) "PARRY!" else "${cost} AP",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Disengage / Leash control
        OutlinedButton(
            onClick = onPullBackLeash,
            border = BorderStroke(1.dp, ObsidianOutline),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("frontier_combat_leash_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = SlateMutedText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Pull Back / Trigger Leash", color = ParchmentText, style = MaterialTheme.typography.labelMedium)
        }
    }
}
