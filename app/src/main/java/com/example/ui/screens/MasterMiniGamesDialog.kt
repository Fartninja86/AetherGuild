package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RotateRight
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.widthIn
import com.example.model.ProfessionType
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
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

                when (profession) {
                    ProfessionType.BLACKSMITHING -> BlacksmithMiniGame(heroLevel, onDismiss, onComplete)
                    ProfessionType.ALCHEMY -> AlchemyMiniGame(heroLevel, onDismiss, onComplete)
                    ProfessionType.RUNE_INSCRIPTION -> RuneMiniGame(heroLevel, onDismiss, onComplete)
                    ProfessionType.BEAST_TAMING -> BeastTamingMiniGame(heroLevel, onDismiss, onComplete)
                }
            }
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
    onClaim: () -> Unit
) {
    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GuildGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(18.dp))
                Text("Observation Complete (${result.score}/3 Objectives)", style = MaterialTheme.typography.titleSmall, color = GuildGold)
            }
            result.objectivesMet.forEach { obj ->
                Text("• $obj", style = MaterialTheme.typography.bodySmall, color = EmeraldSage)
            }
            Text(
                text = "Valuable Insights: +${result.bonusProfXp} Prof XP, +${result.bonusAp} AP • ${result.insightRewardLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = AetherCyan
            )
            Button(
                onClick = onClaim,
                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("claim_master_insights_button")
            ) {
                Text("Claim Master Insights")
            }
        }
    }
}

// 1. BLACKSMITHING MINI-GAME: Anvil Forge Rhythm + Bellows Crucible Heat
@Composable
private fun BlacksmithMiniGame(
    heroLevel: Int,
    onDismiss: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    var strikeCount by remember { mutableIntStateOf(0) }
    var sweetHits by remember { mutableIntStateOf(0) }
    var heat by remember { mutableFloatStateOf(0.75f) }
    var finalHeatInZone by remember { mutableStateOf(false) }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }

    // Mini-games get progressively faster and more challenging as hero advances
    val requiredStrikes = (4 + (heroLevel / 3)).coerceIn(4, 7)
    val requiredSweetHits = (3 + (heroLevel / 4)).coerceIn(3, 5)
    val hammerSpeedMs = (1150L - (heroLevel * 45L)).coerceAtLeast(650L)

    LaunchedEffect(finishedResult) {
        while (finishedResult == null) {
            delay(140L)
            heat = (heat - (0.022f + heroLevel * 0.001f)).coerceIn(0.12f, 1f)
        }
    }

    val transition = rememberInfiniteTransition(label = "anvil_hammer")
    val cursor by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = hammerSpeedMs.toInt()),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hammer_cursor"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pump the bellows to keep crucible heat in the 65%–90% golden band, then strike when the spark aligns! (Lv.$heroLevel Challenge)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow("Complete $requiredStrikes Forge Strikes ($strikeCount/$requiredStrikes)", strikeCount >= requiredStrikes, "Base Master Insight")
                ObjectiveRow("Land $requiredSweetHits+ Sweet-Spot Strikes ($sweetHits/$requiredSweetHits)", sweetHits >= requiredSweetHits, "+10 Blacksmith XP & +6 AP")
                ObjectiveRow("Finish in 65%–90% Crucible Heat", finalHeatInZone, "+1 Power Sphere")
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(finishedResult!!) { onComplete(finishedResult!!) }
        } else {
            // Crucible Heat Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Crucible Heat", style = MaterialTheme.typography.labelSmall, color = EmberCoral)
                    Text("${(heat * 100).toInt()}% (Target 65–90%)", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    drawRect(color = ObsidianBg)
                    drawRect(
                        color = GuildGold.copy(alpha = 0.35f),
                        topLeft = Offset(size.width * 0.65f, 0f),
                        size = Size(size.width * 0.25f, size.height)
                    )
                    drawRect(
                        color = if (heat in 0.65f..0.90f) EmeraldSage else EmberCoral,
                        size = Size(size.width * heat, size.height)
                    )
                }
            }

            // Hammer Timing Bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                drawRect(color = ObsidianSurfaceHigh)
                drawRect(
                    color = GuildGold.copy(alpha = 0.42f),
                    topLeft = Offset(size.width * 0.38f, 0f),
                    size = Size(size.width * 0.24f, size.height)
                )
                drawCircle(
                    color = AetherCyan,
                    radius = 12.dp.toPx(),
                    center = Offset(cursor * size.width, size.height / 2f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { heat = (heat + 0.18f).coerceAtMost(0.98f) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pump_bellows_button")
                ) {
                    Text("Pump Bellows")
                }
                Button(
                    onClick = {
                        val hitSweet = abs(cursor - 0.5f) <= 0.14f
                        val nextSweet = if (hitSweet) sweetHits + 1 else sweetHits
                        val nextStrikes = strikeCount + 1
                        val inHeatZone = heat in 0.65f..0.90f
                        sweetHits = nextSweet
                        strikeCount = nextStrikes
                        if (nextStrikes >= 4) {
                            finalHeatInZone = inHeatZone
                            val objectives = buildList {
                                add("Completed 4 Forge Strikes")
                                if (nextSweet >= 3) add("Landed $nextSweet Sweet-Spot Strikes")
                                if (inHeatZone) add("Held Crucible Heat at ${(heat * 100).toInt()}%")
                            }
                            finishedResult = MasterMiniGameResult(
                                profession = ProfessionType.BLACKSMITHING,
                                score = objectives.size.coerceIn(1, 3),
                                objectivesMet = objectives,
                                bonusProfXp = if (nextSweet >= 3) 10 else 0,
                                bonusAp = if (nextSweet >= 3) 6 else 0,
                                insightRewardLabel = if (inHeatZone) "+1 Power Sphere" else "Forge Technique Mastered"
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("observe_technique_button")
                ) {
                    Text("Strike (${strikeCount + 1}/4)")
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
    onDismiss: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    val round1Seq = remember { listOf(0, 1, 2) }
    val round2Seq = remember { listOf(2, 0, 3, 1) }
    val round3Seq = remember { listOf(3, 1, 2, 0, 2) } // Added advanced sequence for higher hero levels

    var round by remember { mutableIntStateOf(1) }
    val maxRounds = if (heroLevel >= 4) 3 else 2

    var showingPreview by remember { mutableStateOf(true) }
    var stepIdx by remember { mutableIntStateOf(0) }
    var mistakes by remember { mutableIntStateOf(0) }
    var purity by remember { mutableIntStateOf(100) }
    var feedback by remember { mutableStateOf("Memorize Elder Lyra's reagent order...") }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }

    val activeSeq = when (round) {
        1 -> round1Seq
        2 -> round2Seq
        else -> round3Seq
    }

    LaunchedEffect(round, showingPreview) {
        if (showingPreview) {
            delay(2600L)
            showingPreview = false
            feedback = "Now add the reagents in exact sequence!"
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Watch Elder Lyra's distillation sequence, then recreate both batches without tainting cauldron purity.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow("Distill Batch 1 & Batch 2 (Round $round/2)", finishedResult != null, "Base Master Insight")
                ObjectiveRow("Zero Wrong Reagents (Mistakes: $mistakes)", mistakes == 0, "+10 Alchemy XP & +6 AP")
                ObjectiveRow("Keep Cauldron Purity >= 80% ($purity%)", purity >= 80, "+1 Sunlit Elixir & +1 Mana Sphere")
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(finishedResult!!) { onComplete(finishedResult!!) }
        } else {
            LinearProgressIndicator(
                progress = { purity / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (purity >= 80) EmeraldSage else EmberCoral,
                trackColor = ObsidianBg
            )

            Text(feedback, style = MaterialTheme.typography.labelMedium, color = AetherCyan)

            if (showingPreview) {
                Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Batch $round Formula:", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeSeq.forEachIndexed { idx, rId ->
                                val reagent = alchemyReagents[rId]
                                Surface(
                                    color = reagent.color.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, reagent.color)
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${reagent.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = reagent.color,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        OutlinedButton(onClick = { showingPreview = false; feedback = "Now add the reagents in exact sequence!" }) {
                            Text("Ready — Brew Now")
                        }
                    }
                }
            } else {
                Text("Step ${stepIdx + 1} of ${activeSeq.size}", style = MaterialTheme.typography.labelSmall, color = GuildGold)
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
                                                    feedback = "Batch ${round - 1} distilled! Memorize Batch $round..."
                                                } else {
                                                    val objectives = buildList {
                                                        add("Distilled All $maxRounds Alchemical Batches")
                                                        if (mistakes == 0) add("Flawless Reagent Sequence")
                                                        if (purity >= 80) add("Maintained $purity% Cauldron Purity")
                                                    }
                                                    finishedResult = MasterMiniGameResult(
                                                        profession = ProfessionType.ALCHEMY,
                                                        score = objectives.size.coerceIn(1, 3),
                                                        objectivesMet = objectives,
                                                        bonusProfXp = if (mistakes == 0) 10 else 0,
                                                        bonusAp = if (mistakes == 0) 6 else 0,
                                                        insightRewardLabel = if (purity >= 80) "+1 Elixir & +1 Mana Sphere" else "Distillation Mastered"
                                                    )
                                                }
                                            } else {
                                                stepIdx = nextStep
                                                feedback = "Added ${reagent.label} cleanly!"
                                            }
                                        } else {
                                            mistakes++
                                            purity = (purity - 15).coerceAtLeast(35)
                                            feedback = "Wrong reagent! Needed ${alchemyReagents[activeSeq[stepIdx]].label} (-15% Purity)."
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
    onDismiss: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    // 0 = aligned North (12 o'clock), 1 = 90°, 2 = 180°, 3 = 270°
    var innerStep by remember { mutableIntStateOf(2) }
    var middleStep by remember { mutableIntStateOf(1) }
    var outerStep by remember { mutableIntStateOf(3) }
    var rotations by remember { mutableIntStateOf(0) }
    var lastAlignedRing by remember { mutableStateOf("") }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }

    val rotationLimit = (8 - (heroLevel / 2)).coerceAtLeast(5)

    fun checkCompletion(nextInner: Int, nextMiddle: Int, nextOuter: Int, nextRotations: Int, ringJustAligned: String) {
        if (nextInner == 0 && nextMiddle == 0 && nextOuter == 0) {
            val efficient = nextRotations <= rotationLimit
            val resonantOrder = ringJustAligned == "outer"
            val objectives = buildList {
                add("Aligned All 3 Runic Rings")
                if (efficient) add("Solved in $nextRotations Rotations (<= $rotationLimit)")
                if (resonantOrder) add("Triggered Outer Ring Golden Resonance")
            }
            finishedResult = MasterMiniGameResult(
                profession = ProfessionType.RUNE_INSCRIPTION,
                score = objectives.size.coerceIn(1, 3),
                objectivesMet = objectives,
                bonusProfXp = if (efficient) 10 else 0,
                bonusAp = if (efficient) 6 else 0,
                insightRewardLabel = if (resonantOrder) "+1 Key Sphere" else "Runic Seal Mastered"
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Align all 3 rune markers to the North Star (top) in <= $rotationLimit rotations. Note: Rotating Middle also shifts Inner by 90°.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow("Align Inner, Middle & Outer Rings", finishedResult != null, "Base Master Insight")
                ObjectiveRow("Solve in <= $rotationLimit Rotations (Used: $rotations)", rotations <= rotationLimit, "+10 Rune XP & +6 AP")
                ObjectiveRow("Lock Outer Ring Last for Resonance", lastAlignedRing == "outer" && finishedResult != null, "+1 Key Sphere")
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(finishedResult!!) { onComplete(finishedResult!!) }
        } else {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    // North Target Notch
                    drawLine(
                        color = GuildGold,
                        start = Offset(center.x, 4f),
                        end = Offset(center.x, 22f),
                        strokeWidth = 4.dp.toPx()
                    )

                    val rings = listOf(
                        Triple(size.minDimension * 0.44f, outerStep, AmethystArcane),
                        Triple(size.minDimension * 0.30f, middleStep, AetherCyan),
                        Triple(size.minDimension * 0.16f, innerStep, GuildGold)
                    )
                    rings.forEach { (r, step, color) ->
                        val aligned = step == 0
                        drawCircle(
                            color = if (aligned) EmeraldSage else color.copy(alpha = 0.55f),
                            radius = r,
                            center = center,
                            style = Stroke(width = if (aligned) 4.dp.toPx() else 2.5.dp.toPx())
                        )
                        val angleRad = (step * 90.0 - 90.0) * PI / 180.0
                        val markerPos = Offset(
                            x = center.x + (r * cos(angleRad)).toFloat(),
                            y = center.y + (r * sin(angleRad)).toFloat()
                        )
                        drawCircle(
                            color = if (aligned) EmeraldSage else color,
                            radius = 7.dp.toPx(),
                            center = markerPos
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        val nextI = (innerStep + 1) % 4
                        val nextR = rotations + 1
                        innerStep = nextI
                        rotations = nextR
                        if (nextI == 0) lastAlignedRing = "inner"
                        checkCompletion(nextI, middleStep, outerStep, nextR, "inner")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_inner_ring")
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Inner", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        val nextM = (middleStep + 1) % 4
                        val nextI = (innerStep + 1) % 4
                        val nextR = rotations + 1
                        middleStep = nextM
                        innerStep = nextI
                        rotations = nextR
                        if (nextM == 0) lastAlignedRing = "middle"
                        checkCompletion(nextI, nextM, outerStep, nextR, "middle")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_middle_ring")
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Middle", maxLines = 1)
                }
                Button(
                    onClick = {
                        val nextO = (outerStep + 1) % 4
                        val nextR = rotations + 1
                        outerStep = nextO
                        rotations = nextR
                        if (nextO == 0) lastAlignedRing = "outer"
                        checkCompletion(innerStep, middleStep, nextO, nextR, "outer")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("rotate_outer_ring")
                ) {
                    Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Outer", maxLines = 1)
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
    onDismiss: () -> Unit,
    onComplete: (MasterMiniGameResult) -> Unit
) {
    var cueIndex by remember { mutableIntStateOf(0) }
    var moodCorrectCount by remember { mutableIntStateOf(0) }
    var pulseSyncCount by remember { mutableIntStateOf(0) }
    var finishedResult by remember { mutableStateOf<MasterMiniGameResult?>(null) }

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
    val pulseSpeedMs = (1200L - (heroLevel * 40L)).coerceAtLeast(700L)
    val pulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = pulseSpeedMs.toInt()),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Read each creature's mood and tap the soothing response while the cyan ring passes through the golden heart band! ($targetCuesCount Cues, Lv.$heroLevel)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(color = ObsidianSurfaceHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ObjectiveRow("Observe $targetCuesCount Sanctuary Cues (${if (finishedResult != null) targetCuesCount else cueIndex}/$targetCuesCount)", finishedResult != null, "Base Master Insight")
                ObjectiveRow("Read All $targetCuesCount Moods Correctly ($moodCorrectCount/$targetCuesCount)", moodCorrectCount == targetCuesCount, "+10 Taming XP & +6 AP")
                ObjectiveRow("Sync $requiredPulses+ Heartbeat Pulses ($pulseSyncCount/$requiredPulses)", pulseSyncCount >= requiredPulses, "+1 Ability Sphere & +6% Bond")
            }
        }

        if (finishedResult != null) {
            MiniGameSummaryCard(finishedResult!!) { onComplete(finishedResult!!) }
        } else {
            val currentCue = beastCues[cueIndex]
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.45f
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.35f),
                        radius = maxR * 0.62f,
                        center = center,
                        style = Stroke(width = 12.dp.toPx())
                    )
                    drawCircle(
                        color = if (pulse in 0.48f..0.76f) EmeraldSage else AetherCyan,
                        radius = maxR * pulse,
                        center = center,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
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
                        val nextMood = if (idx == currentCue.correctIndex) moodCorrectCount + 1 else moodCorrectCount
                        val inHeartBand = pulse in 0.46f..0.78f
                        val nextSync = if (inHeartBand) pulseSyncCount + 1 else pulseSyncCount
                        moodCorrectCount = nextMood
                        pulseSyncCount = nextSync
                        if (cueIndex >= allCues.lastIndex) {
                            val objectives = buildList {
                                add("Observed All $targetCuesCount Sanctuary Cues")
                                if (nextMood == targetCuesCount) add("Read All $targetCuesCount Creature Moods")
                                if (nextSync >= requiredPulses) add("Synced $nextSync Heartbeat Pulses")
                            }
                            finishedResult = MasterMiniGameResult(
                                profession = ProfessionType.BEAST_TAMING,
                                score = objectives.size.coerceIn(1, 3),
                                objectivesMet = objectives,
                                bonusProfXp = if (nextMood == targetCuesCount) 10 else 0,
                                bonusAp = if (nextMood == targetCuesCount) 6 else 0,
                                insightRewardLabel = if (nextSync >= requiredPulses) "+1 Ability Sphere & +6% Bond" else "Empathy Mastered"
                            )
                        } else {
                            cueIndex++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianSurfaceHigh, contentColor = GuildGold),
                    border = BorderStroke(1.dp, AetherCyan),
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
