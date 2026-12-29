package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FfActionCombatEngine
import com.example.model.FfFoeTactics
import com.example.model.LimitBreakSpec
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg

internal val FfWindowOuter = Color(0xFF0A1022)
internal val FfWindowBg = Color(0xFF101B38)
internal val FfWindowSurface = Color(0xFF192952)
internal val FfBorderSilver = Color(0xFFD9E6FA)

/**
 * Final Fantasy VII Remake-style 2-segment ATB bar.
 * Each 50-unit segment fills Cyan and turns GuildGold when ready to spend on Magic/Skills/Items.
 */
@Composable
internal fun FfDualAtbBar(
    atb: Float,
    modifier: Modifier = Modifier
) {
    val bar1 = (atb / FfActionCombatEngine.ATB_BAR_COST).coerceIn(0f, 1f)
    val bar2 = ((atb - FfActionCombatEngine.ATB_BAR_COST) / FfActionCombatEngine.ATB_BAR_COST).coerceIn(0f, 1f)
    val barsReady = FfActionCombatEngine.availableAtbBars(atb)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "ATB",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (barsReady > 0) GuildGold else AetherCyan
        )
        listOf(bar1, bar2).forEach { fill ->
            val ready = fill >= 1f
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFF23304F))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fill)
                        .fillMaxHeight()
                        .background(if (ready) GuildGold else AetherCyan)
                )
            }
        }
        Text(
            text = "$barsReady/2",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (barsReady > 0) GuildGold else Color.LightGray
        )
    }
}

@Composable
internal fun FfStaggerBar(
    stagger: Float,
    isStaggered: Boolean,
    staggerRemainingSec: Float,
    modifier: Modifier = Modifier
) {
    val ratio = if (isStaggered) {
        (staggerRemainingSec / FfActionCombatEngine.STAGGER_DURATION_SEC).coerceIn(0f, 1f)
    } else {
        (stagger / FfActionCombatEngine.STAGGER_MAX).coerceIn(0f, 1f)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isStaggered) "BREAK! 1.75x DMG" else "STAGGER",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (isStaggered) GuildGold else Color(0xFFFFB74D)
            )
            Text(
                text = if (isStaggered) "${String.format("%.1f", staggerRemainingSec)}s" else "${stagger.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (isStaggered) GuildGold else Color.White
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (isStaggered) GuildGold else Color(0xFFFFA726),
            trackColor = Color(0xFF282B3D)
        )
    }
}

@Composable
internal fun FfLimitBar(
    limit: Float,
    modifier: Modifier = Modifier
) {
    val ratio = (limit / FfActionCombatEngine.LIMIT_MAX).coerceIn(0f, 1f)
    val ready = ratio >= 1f
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "LIM",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (ready) GuildGold else Color(0xFFFF9A4C)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF2A2636))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            if (ready) listOf(Color(0xFFFFC107), Color(0xFFFFF59D))
                            else listOf(EmberCoral, GuildGold)
                        )
                    )
            )
        }
        Text(
            text = if (ready) "MAX!" else "${limit.toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (ready) GuildGold else Color.LightGray
        )
    }
}

@Composable
internal fun FfLimitBreakBanner(
    spec: LimitBreakSpec,
    heroName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(2.5.dp, GuildGold),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF1A102E).copy(alpha = 0.94f),
                        Color(0xFF5D3A00).copy(alpha = 0.95f),
                        Color(0xFF1A102E).copy(alpha = 0.94f)
                    )
                )
            )
            .testTag("battle_limit_break_banner")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(18.dp))
                Text(
                    text = "LIMIT BREAK — ${heroName.uppercase()}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = GuildGold
                )
            }
            Text(
                text = spec.name.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${spec.subtitle} • ${spec.element.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = spec.element.color
            )
        }
    }
}

@Composable
internal fun FfScanInsightPanel(
    foeName: String,
    tactics: FfFoeTactics,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = FfWindowOuter.copy(alpha = 0.95f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.5.dp,
            if (tactics.isMaliciousArenaWarrior) EmberCoral else AetherCyan
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onDismiss)
            .testTag("battle_scan_insight_panel")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        imageVector = if (tactics.isMaliciousArenaWarrior) Icons.Rounded.Warning else Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = if (tactics.isMaliciousArenaWarrior) EmberCoral else AetherCyan,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "INSIGHT: $foeName — ${tactics.maliciousTitle}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (tactics.isMaliciousArenaWarrior) EmberCoral else AetherCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text("tap to hide", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "WEAK: ${tactics.weakness.displayName} (1.5x)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = tactics.weakness.color
                )
                Text(
                    text = "RESIST: ${tactics.resistance.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
                Text(
                    text = "+22% Stagger",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSage
                )
            }
            Text(
                text = tactics.insightSummary,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Counter: ${tactics.parryTip}",
                style = MaterialTheme.typography.labelSmall,
                color = GuildGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun FfCommandButton(
    label: String,
    badge: String? = null,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    highlighted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        highlighted && enabled -> accent.copy(alpha = 0.24f)
        enabled -> FfWindowSurface
        else -> Color(0xFF12182B)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (highlighted && enabled) 2.2.dp else 1.4.dp, if (enabled) accent else Color(0xFF33405E)),
        modifier = modifier
            .height(50.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) accent else Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color.White else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!badge.isNullOrBlank()) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) accent else Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun FfBattleResultsOverlay(
    isVictory: Boolean,
    heroName: String,
    foeName: String,
    elapsedSec: Float,
    maxCombo: Int,
    perfectParries: Int,
    breaksTriggered: Int,
    onContinue: () -> Unit
) {
    val rank = FfActionCombatEngine.battleRankFor(maxCombo, perfectParries, breaksTriggered)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .testTag(if (isVictory) "battle_victory_finisher_overlay" else "battle_defeat_sequence_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FfWindowBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.5.dp, if (isVictory) GuildGold else EmberCoral),
            modifier = Modifier.padding(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isVictory) "VICTORY" else "FALL IN BATTLE",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = if (isVictory) GuildGold else EmberCoral
                )
                Text(
                    text = if (isVictory) {
                        "$heroName defeated $foeName in ${String.format("%.1f", elapsedSec)}s"
                    } else {
                        "Retreat to Oakhaven to recover and sharpen your timing."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                if (isVictory) {
                    Surface(
                        color = FfWindowOuter,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, FfBorderSilver.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Battle Rank", style = MaterialTheme.typography.labelMedium, color = Color.LightGray)
                                Text(rank, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = GuildGold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Max Combo", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Text("${maxCombo}x", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = AetherCyan)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Perfect Parries", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Text("$perfectParries", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldSage)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Stagger Breaks", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                                Text("$breaksTriggered", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFFFFB74D))
                            }
                        }
                    }
                }
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVictory) GuildGold else EmberCoral,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .fillMaxWidth()
                        .testTag("battle_finisher_continue_button")
                ) {
                    Text(if (isVictory) "Claim Spoils" else "Return to Safety", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
