package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ProfessionType
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class MasterMiniGameResult(
    val profession: ProfessionType,
    val score: Int,
    val objectivesMet: List<String>,
    val bonusProfXp: Int,
    val bonusAp: Int,
    val insightRewardLabel: String
)

@Composable
fun MasterMiniGameDialog(
    profession: ProfessionType,
    heroLevel: Int = 1,
    isMusicMuted: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onDismiss: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    BackHandler(onBack = onDismiss)

    var slowMotion by remember { mutableStateOf(false) }
    var showTierGuide by remember { mutableStateOf(true) }
    var attemptSeed by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, AetherCyan),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Watching ${profession.masterName}",
                            style = MaterialTheme.typography.titleLarge,
                            color = GuildGold
                        )
                        Text(
                            text = when (profession) {
                                ProfessionType.BLACKSMITHING -> "Anvil Forge Rhythm (Lv.$heroLevel)"
                                ProfessionType.ALCHEMY -> "Cauldron Essence Sequence (Lv.$heroLevel)"
                                ProfessionType.RUNE_INSCRIPTION -> "Concentric Sigil Alignment (Lv.$heroLevel)"
                                ProfessionType.BEAST_TAMING -> "Heartbeat Sanctuary Bond (Lv.$heroLevel)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = AetherCyan
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onToggleMusicMute, modifier = Modifier.testTag("master_minigame_mute_button")) {
                            Icon(
                                imageVector = if (isMusicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMusicMuted) "Unmute mini-game music" else "Mute mini-game music",
                                tint = if (isMusicMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_master_minigame")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close mini-game")
                        }
                    }
                }

                // Pace & Guide Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { slowMotion = !slowMotion },
                        border = BorderStroke(1.dp, if (slowMotion) EmeraldSage else AetherCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (slowMotion) EmeraldSage.copy(alpha = 0.16f) else Color.Transparent,
                            contentColor = if (slowMotion) EmeraldSage else AetherCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("toggle_watch_slow_motion")
                    ) {
                        Icon(
                            imageVector = if (slowMotion) Icons.Rounded.SlowMotionVideo else Icons.Rounded.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (slowMotion) "Slow Mo: ON" else "Pace: Calm", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { showTierGuide = !showTierGuide },
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (showTierGuide) GuildGold.copy(alpha = 0.14f) else Color.Transparent,
                            contentColor = GuildGold
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("toggle_watch_reward_guide")
                    ) {
                        Icon(
                            imageVector = if (showTierGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("3/3 Guide", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                AnimatedVisibility(visible = showTierGuide) {
                    RewardTierLegendCard(profession = profession)
                }

                key(attemptSeed) {
                    when (profession) {
                        ProfessionType.BLACKSMITHING -> BlacksmithMiniGame(
                            heroLevel = heroLevel,
                            slowMotion = slowMotion,
                            onRetry = { attemptSeed++ },
                            onComplete = onComplete
                        )
                        ProfessionType.ALCHEMY -> AlchemyMiniGame(
                            heroLevel = heroLevel,
                            slowMotion = slowMotion,
                            onRetry = { attemptSeed++ },
                            onComplete = onComplete
                        )
                        ProfessionType.RUNE_INSCRIPTION -> RuneMiniGame(
                            heroLevel = heroLevel,
                            slowMotion = slowMotion,
                            onRetry = { attemptSeed++ },
                            onComplete = onComplete
                        )
                        ProfessionType.BEAST_TAMING -> BeastTamingMiniGame(
                            heroLevel = heroLevel,
                            slowMotion = slowMotion,
                            onRetry = { attemptSeed++ },
                            onComplete = onComplete
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardTierLegendCard(profession: ProfessionType) {
    val tiers = remember(profession) { MasterMiniGameRules.rewardTiersFor(profession) }
    val tip = remember(profession) { MasterMiniGameRules.masterTipFor(profession) }

    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("master_reward_tier_guide")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = GuildGold, modifier = Modifier.size(16.dp))
                Text(
                    text = "How to Reach Higher Results (Free to Retry)",
                    style = MaterialTheme.typography.labelMedium,
                    color = GuildGold,
                    fontWeight = FontWeight.Bold
                )
            }
            tiers.forEach { tier ->
                val tierColor = when (tier.tierLabel) {
                    "3/3" -> EmeraldSage
                    "2/3" -> AetherCyan
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = tierColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, tierColor.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = tier.tierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tierColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tier.requirement,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tier.rewardSummary,
                            style = MaterialTheme.typography.labelSmall,
                            color = tierColor
                        )
                    }
                }
            }
            Text(
                text = "Pro Tip: $tip",
                style = MaterialTheme.typography.bodySmall,
                color = AetherCyan
            )
        }
    }
}

@Composable
private fun ObjectiveRow(label: String, completed: Boolean, rewardHint: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (completed) "Completed" else "Pending",
            tint = if (completed) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (completed) EmeraldSage else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = rewardHint,
                style = MaterialTheme.typography.labelSmall,
                color = GuildGold
            )
        }
    }
}

@Composable
private fun MiniGameSummaryCard(
    result: MasterMiniGameResult,
    missedHints: List<String>,
    onRetry: () -> Unit,
    onClaim: () -> Unit
) {
    val totalXp = MasterMiniGameRules.BASE_PROF_XP + result.bonusProfXp
    val totalAp = MasterMiniGameRules.BASE_AP + result.bonusAp
    val rankLabel = when (result.score) {
        3 -> "Masterwork (3/3)"
        2 -> "Skilled Observation (2/3)"
        else -> "Basic Pass (1/3)"
    }
    val rankColor = when (result.score) {
        3 -> EmeraldSage
        2 -> AetherCyan
        else -> GuildGold
    }

    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, rankColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = rankColor, modifier = Modifier.size(20.dp))
                Text(rankLabel, style = MaterialTheme.typography.titleSmall, color = rankColor, fontWeight = FontWeight.Bold)
            }
            result.objectivesMet.forEach { obj ->
                Text("✓ $obj", style = MaterialTheme.typography.bodySmall, color = EmeraldSage)
            }
            if (missedHints.isNotEmpty()) {
                Surface(
                    color = EmberCoral.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "How to reach 3/3 next time:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmberCoral
                        )
                        missedHints.forEach { hint ->
                            Text("• $hint", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            Text(
                text = "Total Payout: +$totalXp Prof XP, +$totalAp AP • ${result.insightRewardLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = GuildGold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (result.score < 3) {
                    OutlinedButton(
                        onClick = onRetry,
                        border = BorderStroke(1.dp, AetherCyan),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AetherCyan),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("retry_master_minigame_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Retry", maxLines = 1)
                    }
                }
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier
                        .weight(if (result.score < 3) 1.4f else 1f)
                        .height(48.dp)
                        .testTag("claim_master_insights_button")
                ) {
                    Text(if (result.score == 3) "Claim Masterwork" else "Claim Insights", maxLines = 1)
                }
            }
        }
    }
}

// 1. BLACKSMITHING MINI-GAME: Anvil Forge Rhythm + Bellows Crucible Heat
@Composable
private fun BlacksmithMiniGame(
    heroLevel: Int,
    slowMotion: Boolean,
    onRetry: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    var strikeCount by remember { mutableIntStateOf(0) }
    var sweetHits by remember { mutableIntStateOf(0) }
    var heat by remember { mutableFloatStateOf(0.78f) }
    var finalHeatInZone by remember { mutableStateOf(false) }
    var strikeFeedback by remember { mutableStateOf("Tap Strike when the orb turns emerald green inside the gold band.") }
    var lastStrikeSuccess by remember { mutableStateOf<Boolean?>(null) }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }
    var missedHints by remember { mutableStateOf<List<String>>(emptyList()) }

    val requiredStrikes = remember(heroLevel) { MasterMiniGameRules.blacksmithRequiredStrikes(heroLevel) }
    val requiredSweetHits = remember(heroLevel) { MasterMiniGameRules.blacksmithRequiredSweetHits(heroLevel) }
    val hammerSpeedMs = MasterMiniGameRules.blacksmithHammerSweepMs(heroLevel, slowMotion)
    val heatDecay = MasterMiniGameRules.blacksmithHeatDecayPerTick(heroLevel, slowMotion)

    LaunchedEffect(finishedResult, slowMotion, heroLevel) {
        while (finishedResult == null) {
            delay(220L)
            heat = (heat - heatDecay).coerceIn(0.15f, 1f)
        }
    }

    val transition = rememberInfiniteTransition(label = "anvil_hammer")
    val cursor by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = hammerSpeedMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hammer_cursor"
    )

    val heatInZone = heat in MasterMiniGameRules.BLACKSMITH_HEAT_MIN..MasterMiniGameRules.BLACKSMITH_HEAT_MAX
    val cursorInSweetSpot = MasterMiniGameRules.isBlacksmithSweetSpot(cursor)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow(
                    "Complete $requiredStrikes Forge Strikes ($strikeCount/$requiredStrikes)",
                    strikeCount >= requiredStrikes,
                    "1/3 Base (+14 XP, +6 AP)"
                )
                ObjectiveRow(
                    "Land $requiredSweetHits+ Sweet-Spot Strikes ($sweetHits/$requiredSweetHits)",
                    sweetHits >= requiredSweetHits,
                    "2/3 Bonus (+10 XP & +6 AP)"
                )
                ObjectiveRow(
                    "Finish Final Strike in 65%–90% Heat",
                    if (finishedResult != null) finalHeatInZone else heatInZone,
                    "3/3 Master (+1 Power Sphere)"
                )
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(
                result = finishedResult!!,
                missedHints = missedHints,
                onRetry = onRetry,
                onClaim = { onComplete(finishedResult!!) }
            )
        } else {
            // Live Feedback Banner
            Surface(
                color = when (lastStrikeSuccess) {
                    true -> EmeraldSage.copy(alpha = 0.16f)
                    false -> EmberCoral.copy(alpha = 0.15f)
                    null -> AetherCyan.copy(alpha = 0.12f)
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strikeFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = when (lastStrikeSuccess) {
                        true -> EmeraldSage
                        false -> EmberCoral
                        null -> AetherCyan
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            // Crucible Heat Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (heatInZone) "Crucible Heat: IN ZONE" else "Crucible Heat: ${if (heat < MasterMiniGameRules.BLACKSMITH_HEAT_MIN) "TOO COOL — Pump!" else "TOO HOT — Wait!"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (heatInZone) EmeraldSage else EmberCoral
                    )
                    Text("${(heat * 100).toInt()}% (Target 65–90%)", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    drawRect(color = ObsidianBg)
                    drawRect(
                        color = GuildGold.copy(alpha = 0.35f),
                        topLeft = Offset(size.width * MasterMiniGameRules.BLACKSMITH_HEAT_MIN, 0f),
                        size = Size(
                            size.width * (MasterMiniGameRules.BLACKSMITH_HEAT_MAX - MasterMiniGameRules.BLACKSMITH_HEAT_MIN),
                            size.height
                        )
                    )
                    drawRect(
                        color = if (heatInZone) EmeraldSage else EmberCoral,
                        size = Size(size.width * heat, size.height)
                    )
                }
            }

            // Hammer Timing Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (cursorInSweetSpot) "STRIKE NOW — SWEET SPOT!" else "Wait for the glowing center band",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (cursorInSweetSpot) EmeraldSage else AetherCyan
                    )
                    Text(
                        text = if (slowMotion) "Slow Mo" else "Calm Pace",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    drawRect(color = ObsidianSurfaceHigh)
                    val sweetLeft = size.width * MasterMiniGameRules.BLACKSMITH_SWEET_MIN
                    val sweetWidth = size.width * (MasterMiniGameRules.BLACKSMITH_SWEET_MAX - MasterMiniGameRules.BLACKSMITH_SWEET_MIN)
                    drawRect(
                        color = if (cursorInSweetSpot) EmeraldSage.copy(alpha = 0.42f) else GuildGold.copy(alpha = 0.42f),
                        topLeft = Offset(sweetLeft, 0f),
                        size = Size(sweetWidth, size.height)
                    )
                    // Center target guide line
                    drawLine(
                        color = GuildGold,
                        start = Offset(size.width * 0.5f, 0f),
                        end = Offset(size.width * 0.5f, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = if (cursorInSweetSpot) EmeraldSage else AetherCyan,
                        radius = 13.dp.toPx(),
                        center = Offset(cursor * size.width, size.height / 2f)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { heat = (heat + 0.16f).coerceAtMost(0.96f) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pump_bellows_button")
                ) {
                    Text("Pump Bellows")
                }
                Button(
                    onClick = {
                        val hitSweet = MasterMiniGameRules.isBlacksmithSweetSpot(cursor)
                        val nextSweet = if (hitSweet) sweetHits + 1 else sweetHits
                        val nextStrikes = strikeCount + 1
                        val inHeatNow = heat in MasterMiniGameRules.BLACKSMITH_HEAT_MIN..MasterMiniGameRules.BLACKSMITH_HEAT_MAX
                        sweetHits = nextSweet
                        strikeCount = nextStrikes
                        lastStrikeSuccess = hitSweet
                        strikeFeedback = MasterMiniGameRules.blacksmithFeedback(cursor)

                        if (nextStrikes >= requiredStrikes) {
                            finalHeatInZone = inHeatNow
                            val earnedSweetBonus = nextSweet >= requiredSweetHits
                            val objectives = buildList {
                                add("Completed $requiredStrikes Forge Strikes")
                                if (earnedSweetBonus) add("Landed $nextSweet/$requiredSweetHits Sweet-Spot Strikes")
                                if (inHeatNow) add("Finished in Crucible Sweet Zone (${(heat * 100).toInt()}%)")
                            }
                            missedHints = buildList {
                                if (!earnedSweetBonus) {
                                    add("Land $requiredSweetHits Sweet-Spot Strikes ($nextSweet hit). Try toggling Slow Mo ON and tap when the orb turns green.")
                                }
                                if (!inHeatNow) {
                                    add("Finish the final strike with Crucible Heat between 65%–90% (was ${(heat * 100).toInt()}%). Pump Bellows before the last strike!")
                                }
                            }
                            finishedResult = MasterMiniGameResult(
                                profession = ProfessionType.BLACKSMITHING,
                                score = objectives.size.coerceIn(1, 3),
                                objectivesMet = objectives,
                                bonusProfXp = if (earnedSweetBonus) MasterMiniGameRules.BONUS_PROF_XP else 0,
                                bonusAp = if (earnedSweetBonus) MasterMiniGameRules.BONUS_AP else 0,
                                insightRewardLabel = if (inHeatNow) "+1 Power Sphere" else "Forge Technique Mastered"
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (cursorInSweetSpot) EmeraldSage else EmberCoral,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("observe_technique_button")
                ) {
                    Text("Strike (${strikeCount + 1}/$requiredStrikes)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 2. ALCHEMY MINI-GAME: Cauldron Essence Sequence
private data class AlchemyReagent(val id: Int, val label: String, val color: Color)

private val alchemyReagents = listOf(
    AlchemyReagent(0, "Dew-Herb", EmeraldSage),
    AlchemyReagent(1, "Sun-Petal", GuildGold),
    AlchemyReagent(2, "Moon-Salt", AetherCyan),
    AlchemyReagent(3, "Aether-Drop", AmethystArcane)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlchemyMiniGame(
    heroLevel: Int,
    slowMotion: Boolean,
    onRetry: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    val round1Seq = remember { listOf(0, 1, 2) }
    val round2Seq = remember { listOf(2, 0, 3, 1) }
    val round3Seq = remember { listOf(3, 1, 2, 0, 2) }

    var round by remember { mutableIntStateOf(1) }
    val maxRounds = remember(heroLevel) { MasterMiniGameRules.alchemyMaxRounds(heroLevel) }

    var showingPreview by remember { mutableStateOf(true) }
    var highlightedPreviewIdx by remember { mutableIntStateOf(0) }
    var stepIdx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var purity by remember { mutableIntStateOf(100) }
    var feedback by remember { mutableStateOf("Study the highlighted formula at your own pace, then tap Brew Now.") }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }
    var missedHints by remember { mutableStateOf<List<String>>(emptyList()) }

    val activeSeq = when (round) {
        1 -> round1Seq
        2 -> round2Seq
        else -> round3Seq
    }

    // Gentle looping step-by-step spotlight — NEVER auto-hides before the player is ready!
    LaunchedEffect(round, showingPreview, slowMotion) {
        highlightedPreviewIdx = 0
        val stepMs = MasterMiniGameRules.alchemyStepHighlightMs(slowMotion)
        while (showingPreview && finishedResult == null) {
            delay(stepMs)
            highlightedPreviewIdx = (highlightedPreviewIdx + 1) % activeSeq.size
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow(
                    "Distill All Batches (Batch $round/$maxRounds)",
                    finishedResult != null,
                    "1/3 Base (+14 XP, +6 AP)"
                )
                ObjectiveRow(
                    "Zero Wrong Reagents (Mistakes: $mistakes)",
                    mistakes == 0,
                    "2/3 Bonus (+10 XP & +6 AP)"
                )
                ObjectiveRow(
                    "Keep Cauldron Purity >= 80% ($purity%)",
                    purity >= 80,
                    "3/3 Master (+1 Elixir & +1 Mana Sphere)"
                )
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(
                result = finishedResult!!,
                missedHints = missedHints,
                onRetry = onRetry,
                onClaim = { onComplete(finishedResult!!) }
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cauldron Purity", style = MaterialTheme.typography.labelSmall, color = if (purity >= 80) EmeraldSage else EmberCoral)
                    Text("$purity% (Need 80%+ for Master Sphere)", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                }
                LinearProgressIndicator(
                    progress = { purity / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (purity >= 80) EmeraldSage else EmberCoral,
                    trackColor = ObsidianBg
                )
            }

            Text(feedback, style = MaterialTheme.typography.labelMedium, color = AetherCyan)

            if (showingPreview) {
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Batch $round of $maxRounds Formula (No rush — watch the spotlight):",
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeSeq.forEachIndexed { idx, rId ->
                                val reagent = alchemyReagents[rId]
                                val isHighlighted = idx == highlightedPreviewIdx
                                val alreadyAdded = idx < stepIdx
                                Surface(
                                    color = when {
                                        isHighlighted -> reagent.color.copy(alpha = 0.45f)
                                        alreadyAdded -> EmeraldSage.copy(alpha = 0.16f)
                                        else -> reagent.color.copy(alpha = 0.14f)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(if (isHighlighted) 2.dp else 1.dp, if (isHighlighted) GuildGold else reagent.color)
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${reagent.label}${if (alreadyAdded) " ✓" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isHighlighted) MaterialTheme.colorScheme.onSurface else reagent.color,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                showingPreview = false
                                feedback = "Add step ${stepIdx + 1} of ${activeSeq.size} in exact order!"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("alchemy_ready_brew_button")
                        ) {
                            Text(if (stepIdx == 0) "Ready — Brew Now" else "Resume Brewing (Step ${stepIdx + 1}/${activeSeq.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Step ${stepIdx + 1} of ${activeSeq.size}", style = MaterialTheme.typography.labelMedium, color = GuildGold)
                    OutlinedButton(
                        onClick = {
                            showingPreview = true
                            feedback = "Peeking at Batch $round formula — no purity penalty!"
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("alchemy_peek_formula_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Peek Formula")
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    alchemyReagents.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { reagent ->
                                Button(
                                    onClick = {
                                        if (reagent.id == activeSeq[stepIdx]) {
                                            val nextStep = stepIdx + 1
                                            if (nextStep >= activeSeq.size) {
                                                if (round < maxRounds) {
                                                    round++
                                                    stepIdx = 0
                                                    showingPreview = true
                                                    feedback = "Batch ${round - 1} distilled! Study Batch $round at your own pace."
                                                } else {
                                                    val flawless = mistakes == 0
                                                    val pure = purity >= 80
                                                    val objectives = buildList {
                                                        add("Distilled All $maxRounds Alchemical Batches")
                                                        if (flawless) add("Flawless Reagent Sequence (0 Mistakes)")
                                                        if (pure) add("Maintained $purity% Cauldron Purity")
                                                    }
                                                    missedHints = buildList {
                                                        if (!flawless) {
                                                            add("Avoid wrong reagents ($mistakes made). Tap 'Peek Formula' whenever you want to double-check a step.")
                                                        }
                                                        if (!pure) {
                                                            add("Keep Cauldron Purity at 80%+ (ended at $purity%). Each wrong reagent costs -15% purity.")
                                                        }
                                                    }
                                                    finishedResult = MasterMiniGameResult(
                                                        profession = ProfessionType.ALCHEMY,
                                                        score = objectives.size.coerceIn(1, 3),
                                                        objectivesMet = objectives,
                                                        bonusProfXp = if (flawless) MasterMiniGameRules.BONUS_PROF_XP else 0,
                                                        bonusAp = if (flawless) MasterMiniGameRules.BONUS_AP else 0,
                                                        insightRewardLabel = if (pure) "+1 Elixir & +1 Mana Sphere" else "Distillation Mastered"
                                                    )
                                                }
                                            } else {
                                                stepIdx = nextStep
                                                feedback = "Added ${reagent.label} cleanly! Next: step ${nextStep + 1} of ${activeSeq.size}."
                                            }
                                        } else {
                                            mistakes++
                                            purity = (purity - 15).coerceAtLeast(35)
                                            feedback = "Wrong reagent! Needed ${alchemyReagents[activeSeq[stepIdx]].label} (-15% Purity). Tap Peek Formula if unsure!"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = reagent.color, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("reagent_btn_${reagent.id}")
                                ) {
                                    Text(reagent.label, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. RUNE-INSCRIPTION MINI-GAME: Concentric Sigil Rotation
@Composable
private fun RuneMiniGame(
    heroLevel: Int,
    slowMotion: Boolean,
    onRetry: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    // Cumulative clockwise steps so smooth animations never snap backwards from 270° -> 0°.
    val startInner = 2
    val startMiddle = 1
    val startOuter = 3

    var innerTurns by remember { mutableIntStateOf(startInner) }
    var middleTurns by remember { mutableIntStateOf(startMiddle) }
    var outerTurns by remember { mutableIntStateOf(startOuter) }
    var rotations by remember { mutableIntStateOf(0) }
    var lastAlignedRing by remember { mutableStateOf("") }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }
    var missedHints by remember { mutableStateOf<List<String>>(emptyList()) }

    val innerStep = innerTurns % 4
    val middleStep = middleTurns % 4
    val outerStep = outerTurns % 4

    val minMoves = remember(heroLevel) { MasterMiniGameRules.runeMinMoves(startInner, startMiddle, startOuter) }
    val rotationLimit = remember(heroLevel) {
        MasterMiniGameRules.runeRotationLimit(heroLevel, startInner, startMiddle, startOuter)
    }
    val animMs = MasterMiniGameRules.runeAnimationMs(slowMotion)

    val animInner by animateFloatAsState(
        targetValue = innerTurns * 90f,
        animationSpec = tween(durationMillis = animMs, easing = FastOutSlowInEasing),
        label = "rune_inner_angle"
    )
    val animMiddle by animateFloatAsState(
        targetValue = middleTurns * 90f,
        animationSpec = tween(durationMillis = animMs, easing = FastOutSlowInEasing),
        label = "rune_middle_angle"
    )
    val animOuter by animateFloatAsState(
        targetValue = outerTurns * 90f,
        animationSpec = tween(durationMillis = animMs, easing = FastOutSlowInEasing),
        label = "rune_outer_angle"
    )

    val nextHint = when {
        middleStep != 0 -> "Hint: Rotate Middle first — it turns Middle AND Inner together."
        innerStep != 0 -> "Hint: Middle is locked North! Now align Inner to North."
        outerStep != 0 -> "Perfect setup! Rotate Outer last to trigger +1 Key Sphere Resonance!"
        else -> "All rings aligned North!"
    }

    fun checkCompletion(nextI: Int, nextM: Int, nextO: Int, nextRotations: Int, ringJustAligned: String) {
        if (nextI == 0 && nextM == 0 && nextO == 0) {
            val efficient = nextRotations <= rotationLimit
            val resonantOrder = ringJustAligned == "outer"
            val objectives = buildList {
                add("Aligned All 3 Runic Rings")
                if (efficient) add("Solved in $nextRotations Rotations (Par <= $rotationLimit)")
                if (resonantOrder) add("Locked Outer Ring Last (Golden Resonance)")
            }
            missedHints = buildList {
                if (!efficient) {
                    add("Solve in $rotationLimit rotations or fewer (used $nextRotations; best possible is $minMoves). Align Middle first, then Inner, then Outer.")
                }
                if (!resonantOrder) {
                    add("Leave the Outer Ring misaligned until last, then finish with the Outer button to unlock Golden Resonance (+1 Key Sphere).")
                }
            }
            finishedResult = MasterMiniGameResult(
                profession = ProfessionType.RUNE_INSCRIPTION,
                score = objectives.size.coerceIn(1, 3),
                objectivesMet = objectives,
                bonusProfXp = if (efficient) MasterMiniGameRules.BONUS_PROF_XP else 0,
                bonusAp = if (efficient) MasterMiniGameRules.BONUS_AP else 0,
                insightRewardLabel = if (resonantOrder) "+1 Key Sphere" else "Runic Seal Mastered"
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow("Align Inner, Middle & Outer Rings to North ★", finishedResult != null, "1/3 Base (+14 XP, +6 AP)")
                ObjectiveRow(
                    "Solve in <= $rotationLimit Rotations (Used: $rotations, Best: $minMoves)",
                    rotations <= rotationLimit,
                    "2/3 Bonus (+10 XP & +6 AP)"
                )
                ObjectiveRow(
                    "Lock Outer Ring Very Last for Resonance",
                    lastAlignedRing == "outer" && finishedResult != null,
                    "3/3 Master (+1 Key Sphere)"
                )
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(
                result = finishedResult!!,
                missedHints = missedHints,
                onRetry = onRetry,
                onClaim = { onComplete(finishedResult!!) }
            )
        } else {
            Surface(
                color = if (middleStep == 0 && innerStep == 0 && outerStep != 0) EmeraldSage.copy(alpha = 0.16f) else AetherCyan.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = nextHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (middleStep == 0 && innerStep == 0 && outerStep != 0) EmeraldSage else AetherCyan,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    // North Target Star Notch
                    drawLine(
                        color = GuildGold,
                        start = Offset(center.x, 4f),
                        end = Offset(center.x, 26f),
                        strokeWidth = 5.dp.toPx()
                    )
                    drawCircle(
                        color = GuildGold,
                        radius = 4.dp.toPx(),
                        center = Offset(center.x, 6.dp.toPx())
                    )

                    val rings = listOf(
                        Triple(size.minDimension * 0.43f, Triple(outerStep, animOuter, AmethystArcane), outerStep == 0),
                        Triple(size.minDimension * 0.29f, Triple(middleStep, animMiddle, AetherCyan), middleStep == 0),
                        Triple(size.minDimension * 0.15f, Triple(innerStep, animInner, GuildGold), innerStep == 0)
                    )
                    rings.forEach { (r, info, aligned) ->
                        val (_, angleDeg, color) = info
                        drawCircle(
                            color = if (aligned) EmeraldSage else color.copy(alpha = 0.55f),
                            radius = r,
                            center = center,
                            style = Stroke(width = if (aligned) 4.5.dp.toPx() else 3.dp.toPx())
                        )
                        val angleRad = (angleDeg - 90f) * PI / 180.0
                        val markerPos = Offset(
                            x = center.x + (r * cos(angleRad)).toFloat(),
                            y = center.y + (r * sin(angleRad)).toFloat()
                        )
                        drawCircle(
                            color = if (aligned) EmeraldSage else color,
                            radius = 8.dp.toPx(),
                            center = markerPos
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        val nextTurns = innerTurns + 1
                        val nextI = nextTurns % 4
                        val nextR = rotations + 1
                        innerTurns = nextTurns
                        rotations = nextR
                        if (nextI == 0) lastAlignedRing = "inner"
                        checkCompletion(nextI, middleStep, outerStep, nextR, "inner")
                    },
                    border = BorderStroke(1.dp, if (innerStep == 0) EmeraldSage else GuildGold),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("rotate_inner_ring")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Inner", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            if (innerStep == 0) "ALIGNED" else "+90°",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (innerStep == 0) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val nextMTurns = middleTurns + 1
                        val nextITurns = innerTurns + 1
                        val nextM = nextMTurns % 4
                        val nextI = nextITurns % 4
                        val nextR = rotations + 1
                        middleTurns = nextMTurns
                        innerTurns = nextITurns
                        rotations = nextR
                        if (nextM == 0) lastAlignedRing = "middle"
                        checkCompletion(nextI, nextM, outerStep, nextR, "middle")
                    },
                    border = BorderStroke(1.dp, if (middleStep == 0) EmeraldSage else AetherCyan),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("rotate_middle_ring")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Middle", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            if (middleStep == 0) "ALIGNED" else "+Inner",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (middleStep == 0) EmeraldSage else AetherCyan
                        )
                    }
                }
                Button(
                    onClick = {
                        val nextOTurns = outerTurns + 1
                        val nextO = nextOTurns % 4
                        val nextR = rotations + 1
                        outerTurns = nextOTurns
                        rotations = nextR
                        if (nextO == 0) lastAlignedRing = "outer"
                        checkCompletion(innerStep, middleStep, nextO, nextR, "outer")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (middleStep == 0 && innerStep == 0 && outerStep != 0) EmeraldSage else AmethystArcane,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("rotate_outer_ring")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Outer", maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            if (outerStep == 0) "ALIGNED" else "Last!",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

// 4. BEAST-TAMING MINI-GAME: Heartbeat Sanctuary Bond
private data class CreatureMoodCue(
    val cueText: String,
    val options: List<String>,
    val correctIndex: Int
)

private val beastCues = listOf(
    CreatureMoodCue(
        cueText = "An Ember Lynx cub flattens its ears as static crackles along its tail.",
        options = listOf("Kneel & Hum Softly", "Raise Your Lantern High", "Whistle Sharply"),
        correctIndex = 0
    ),
    CreatureMoodCue(
        cueText = "A Gale Fox circles your boots, sniffing your herb pouch curiously.",
        options = listOf("Clap to Get Attention", "Offer a Sun-Berry", "Step Back Quickly"),
        correctIndex = 1
    ),
    CreatureMoodCue(
        cueText = "An Astral Owl shivers beneath moonlit ferns, tucking one wing.",
        options = listOf("Reach for Its Wing", "Shine Bright Aether", "Mirror Slow Breathing"),
        correctIndex = 2
    )
)

@Composable
private fun BeastTamingMiniGame(
    heroLevel: Int,
    slowMotion: Boolean,
    onRetry: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    var cueIndex by remember { mutableIntStateOf(0) }
    var moodCorrectCount by remember { mutableIntStateOf(0) }
    var pulseSyncCount by remember { mutableIntStateOf(0) }
    var cueFeedback by remember { mutableStateOf("Read the mood calmly first, then tap when the ring turns emerald green.") }
    var lastCuePositive by remember { mutableStateOf<Boolean?>(null) }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }
    var missedHints by remember { mutableStateOf<List<String>>(emptyList()) }

    val extraCues = remember {
        listOf(
            CreatureMoodCue(
                cueText = "A Tide Wyrmling bubbles gently in a crystalline pool, splashing cool mist.",
                options = listOf("Offer Fresh Stream Water", "Stir the Water Firmly", "Sing a Tide Lullaby"),
                correctIndex = 2
            ),
            CreatureMoodCue(
                cueText = "A Basalt Tortoise thumps its heavy flipper against the mossy flagstone.",
                options = listOf("Tough Armor Massage", "Gently Scratch Its Ridge", "Offer Iron Ore"),
                correctIndex = 1
            )
        )
    }
    val allCues = remember(heroLevel) {
        if (heroLevel >= 4) (beastCues + extraCues).shuffled() else beastCues
    }
    val targetCuesCount = allCues.size
    val requiredPulses = if (heroLevel >= 3) 3 else 2

    val transition = rememberInfiniteTransition(label = "heartbeat_ring")
    val pulseSpeedMs = MasterMiniGameRules.beastPulseDurationMs(heroLevel, slowMotion)
    val pulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseSpeedMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )
    val inHeartBand = MasterMiniGameRules.isInHeartbeatBand(pulse)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow(
                    "Observe $targetCuesCount Sanctuary Cues (${if (finishedResult != null) targetCuesCount else cueIndex}/$targetCuesCount)",
                    finishedResult != null,
                    "1/3 Base (+14 XP, +6 AP)"
                )
                ObjectiveRow(
                    "Read All $targetCuesCount Moods Correctly ($moodCorrectCount/$targetCuesCount)",
                    moodCorrectCount == targetCuesCount,
                    "2/3 Bonus (+10 XP & +6 AP)"
                )
                ObjectiveRow(
                    "Sync $requiredPulses+ Heartbeat Pulses ($pulseSyncCount/$requiredPulses)",
                    pulseSyncCount >= requiredPulses,
                    "3/3 Master (+1 Ability Sphere & +6% Bond)"
                )
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(
                result = finishedResult!!,
                missedHints = missedHints,
                onRetry = onRetry,
                onClaim = { onComplete(finishedResult!!) }
            )
        } else {
            // Fixed IndexOutOfBoundsException by reading from allCues instead of beastCues!
            val currentCue = allCues[cueIndex.coerceIn(0, allCues.lastIndex)]

            Surface(
                color = when (lastCuePositive) {
                    true -> EmeraldSage.copy(alpha = 0.16f)
                    false -> EmberCoral.copy(alpha = 0.14f)
                    null -> AetherCyan.copy(alpha = 0.12f)
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = cueFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = when (lastCuePositive) {
                        true -> EmeraldSage
                        false -> EmberCoral
                        null -> AetherCyan
                    },
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(modifier = Modifier.size(132.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.46f
                    val innerBandR = maxR * MasterMiniGameRules.HEARTBEAT_BAND_MIN
                    val outerBandR = maxR * MasterMiniGameRules.HEARTBEAT_BAND_MAX
                    val bandMidR = (innerBandR + outerBandR) / 2f
                    val bandWidth = outerBandR - innerBandR
                    // Exact visual match to HEARTBEAT_BAND_MIN..HEARTBEAT_BAND_MAX
                    drawCircle(
                        color = if (inHeartBand) EmeraldSage.copy(alpha = 0.30f) else GuildGold.copy(alpha = 0.28f),
                        radius = bandMidR,
                        center = center,
                        style = Stroke(width = bandWidth)
                    )
                    drawCircle(
                        color = if (inHeartBand) EmeraldSage else AetherCyan,
                        radius = maxR * pulse,
                        center = center,
                        style = Stroke(width = 4.5.dp.toPx())
                    )
                }
                Text(
                    text = if (inHeartBand) "TAP NOW — IN HARMONY!" else "Wait for the ring to enter the gold band",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (inHeartBand) EmeraldSage else GuildGold
                )
            }

            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentCue.cueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            currentCue.options.forEachIndexed { idx, label ->
                Button(
                    onClick = {
                        val rightMood = idx == currentCue.correctIndex
                        val syncedPulse = MasterMiniGameRules.isInHeartbeatBand(pulse)
                        val nextMood = if (rightMood) moodCorrectCount + 1 else moodCorrectCount
                        val nextSync = if (syncedPulse) pulseSyncCount + 1 else pulseSyncCount
                        moodCorrectCount = nextMood
                        pulseSyncCount = nextSync
                        lastCuePositive = rightMood && syncedPulse
                        cueFeedback = when {
                            rightMood && syncedPulse -> "Perfect bond! Right mood + Heartbeat synced!"
                            rightMood && !syncedPulse -> "Right mood! Next cue, tap while the ring is green inside the gold band."
                            !rightMood && syncedPulse -> "Heartbeat synced, but that startled the creature. Look for gentle calming cues!"
                            else -> "Startled the creature & missed the gold band. Take your time — try Slow Mo if helpful!"
                        }

                        if (cueIndex >= allCues.lastIndex) {
                            val perfectMood = nextMood == targetCuesCount
                            val enoughSync = nextSync >= requiredPulses
                            val objectives = buildList {
                                add("Observed All $targetCuesCount Sanctuary Cues")
                                if (perfectMood) add("Read All $targetCuesCount Creature Moods Correctly")
                                if (enoughSync) add("Synced $nextSync/$requiredPulses Heartbeat Pulses")
                            }
                            missedHints = buildList {
                                if (!perfectMood) {
                                    add("Choose the calmest, gentlest action for every creature ($nextMood/$targetCuesCount right).")
                                }
                                if (!enoughSync) {
                                    add("Wait until the ring glows emerald green before tapping your answer ($nextSync/$requiredPulses synced). Slow Mo makes this effortless!")
                                }
                            }
                            finishedResult = MasterMiniGameResult(
                                profession = ProfessionType.BEAST_TAMING,
                                score = objectives.size.coerceIn(1, 3),
                                objectivesMet = objectives,
                                bonusProfXp = if (perfectMood) MasterMiniGameRules.BONUS_PROF_XP else 0,
                                bonusAp = if (perfectMood) MasterMiniGameRules.BONUS_AP else 0,
                                insightRewardLabel = if (enoughSync) "+1 Ability Sphere & +6% Bond" else "Empathy Mastered"
                            )
                        } else {
                            cueIndex++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceHigh, contentColor = GuildGold),
                    border = BorderStroke(1.dp, if (inHeartBand) EmeraldSage else AetherCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("taming_choice_$idx")
                ) {
                    Text(label)
                }
            }
        }
    }
}
