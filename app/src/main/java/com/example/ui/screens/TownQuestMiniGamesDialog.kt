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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GuildQuestTemplate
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
import kotlin.math.roundToInt

private data class MatchCardModel(
    val uid: Int,
    val pairId: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun MatchingItemsMiniGameDialog(
    quest: GuildQuestTemplate,
    heroLevel: Int = 1,
    isMusicMuted: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onDismiss: () -> Unit,
    onCompleteQuest: (bonusGold: Long, bonusAp: Long) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val cardCatalog = remember {
        listOf(
            Triple("vial", "Sun Vial", Icons.Rounded.LocalDrink to EmberCoral),
            Triple("seal", "Guild Seal", Icons.Rounded.Verified to GuildGold),
            Triple("shard", "Star Shard", Icons.Rounded.AutoAwesome to AetherCyan),
            Triple("herb", "Moon Herb", Icons.Rounded.Spa to EmeraldSage),
            Triple("compass", "Compass", Icons.Rounded.Explore to AmethystArcane),
            Triple("tome", "Cipher Tome", Icons.Rounded.Book to GuildGold),
            Triple("shield", "Aegis Crest", Icons.Rounded.Shield to AmethystArcane)
        )
    }

    // Mini-games scale in difficulty (more card pairs) as hero advances in level
    val basePairs = quest.pairCount.coerceIn(3, cardCatalog.size)
    val pairCount = (basePairs + (heroLevel / 3).toInt()).coerceIn(3, cardCatalog.size)

    val deck = remember(quest.id, pairCount) {
        val selected = cardCatalog.take(pairCount)
        val raw = selected.flatMap { (id, label, iconAndColor) ->
            listOf(
                MatchCardModel(0, id, label, iconAndColor.first, iconAndColor.second),
                MatchCardModel(0, id, label, iconAndColor.first, iconAndColor.second)
            )
        }.shuffled()
        raw.mapIndexed { idx, card -> card.copy(uid = idx) }
    }

    var revealedIndices by remember(quest.id) { mutableStateOf<List<Int>>(emptyList()) }
    var matchedPairIds by remember(quest.id) { mutableStateOf<Set<String>>(emptySet()) }
    var moves by remember(quest.id) { mutableIntStateOf(0) }
    var lockedBoard by remember(quest.id) { mutableStateOf(false) }

    val allMatched = matchedPairIds.size >= pairCount
    val sharpBonusEarned = allMatched && moves <= pairCount * 2

    LaunchedEffect(revealedIndices) {
        if (revealedIndices.size == 2) {
            lockedBoard = true
            val first = deck[revealedIndices[0]]
            val second = deck[revealedIndices[1]]
            if (first.pairId == second.pairId) {
                delay(240L)
                matchedPairIds = matchedPairIds + first.pairId
                revealedIndices = emptyList()
                lockedBoard = false
            } else {
                delay(650L)
                revealedIndices = emptyList()
                lockedBoard = false
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, GuildGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quest.title, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                        Text(
                            text = "Pairs: ${matchedPairIds.size}/$pairCount (Lv.$heroLevel Advanced) • Moves: $moves",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onToggleMusicMute, modifier = Modifier.testTag("match_minigame_mute_button")) {
                            Icon(
                                imageVector = if (isMusicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMusicMuted) "Unmute mini-game music" else "Mute mini-game music",
                                tint = if (isMusicMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_match_minigame")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close mini-game")
                        }
                    }
                }

                Text(
                    text = "Tap two supply crates to uncover and match identical Guild items.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val cols = 4
                val rows = (deck.size + cols - 1) / cols
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until cols) {
                                val index = r * cols + c
                                if (index < deck.size) {
                                    val card = deck[index]
                                    val isMatched = matchedPairIds.contains(card.pairId)
                                    val isRevealed = isMatched || revealedIndices.contains(index)

                                    Surface(
                                        color = when {
                                            isMatched -> EmeraldSage.copy(alpha = 0.2f)
                                            isRevealed -> ObsidianSurfaceHigh
                                            else -> ObsidianBg
                                        },
                                        border = BorderStroke(
                                            1.5.dp,
                                            when {
                                                isMatched -> EmeraldSage
                                                isRevealed -> card.accent
                                                else -> ObsidianOutline
                                            }
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.88f)
                                            .clickable(enabled = !lockedBoard && !isRevealed && !allMatched) {
                                                val next = revealedIndices + index
                                                revealedIndices = next
                                                if (next.size == 2) moves += 1
                                            }
                                            .testTag("match_card_$index")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            if (isRevealed) {
                                                Icon(
                                                    imageVector = card.icon,
                                                    contentDescription = card.label,
                                                    tint = card.accent,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = card.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.QuestionMark,
                                                    contentDescription = "Hidden card",
                                                    tint = GuildGold.copy(alpha = 0.7f),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                if (allMatched) {
                    val bonusGold = if (sharpBonusEarned) 20L else 0L
                    val bonusAp = if (sharpBonusEarned) 8L else 0L
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldSage)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (sharpBonusEarned) "Master Inspector! Sharp-Eyed Bonus Earned!" else "All Supplies Sorted!",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSage
                            )
                            Text(
                                text = "Reward: +${quest.rewardGold + bonusGold}G, +${quest.rewardAp + bonusAp} AP" +
                                    if (quest.rewardSphereSummary.isNotBlank()) " • ${quest.rewardSphereSummary}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = GuildGold
                            )
                        }
                    }

                    Button(
                        onClick = { onCompleteQuest(bonusGold, bonusAp) },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_match_quest_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Complete Quest & Claim")
                    }
                }
            }
        }
    }
}

private data class HiddenTargetItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val xFraction: Float,
    val yFraction: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiddenObjectsMiniGameDialog(
    quest: GuildQuestTemplate,
    heroLevel: Int = 1,
    isMusicMuted: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onDismiss: () -> Unit,
    onCompleteQuest: (bonusGold: Long, bonusAp: Long) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val isHarbor = quest.sceneTheme.contains("Harbor", ignoreCase = true)
    val targets = remember(quest.id, isHarbor) {
        if (isHarbor) {
            listOf(
                HiddenTargetItem("h_map", "Smuggler Map", Icons.Rounded.Map, Color(0xFFE3C88B), 0.16f, 0.72f),
                HiddenTargetItem("h_key", "Dock Key", Icons.Rounded.Key, Color(0xFFD6B96D), 0.48f, 0.80f),
                HiddenTargetItem("h_lantern", "Tide Lantern", Icons.Rounded.Lightbulb, Color(0xFF7ED8E8), 0.80f, 0.28f),
                HiddenTargetItem("h_crate", "Cache Satchel", Icons.Rounded.Backpack, Color(0xFFB58969), 0.68f, 0.64f),
                HiddenTargetItem("h_crest", "Cipher Seal", Icons.Rounded.Shield, Color(0xFFB59CF2), 0.28f, 0.40f)
            )
        } else {
            listOf(
                HiddenTargetItem("p_key", "Golden Key", Icons.Rounded.Key, Color(0xFFD4B56A), 0.18f, 0.66f),
                HiddenTargetItem("p_vial", "Dew Vial", Icons.Rounded.LocalDrink, Color(0xFF75D6C9), 0.47f, 0.56f),
                HiddenTargetItem("p_seal", "Guild Seal", Icons.Rounded.Verified, Color(0xFFE0A95B), 0.82f, 0.36f),
                HiddenTargetItem("p_shard", "Star Shard", Icons.Rounded.AutoAwesome, Color(0xFF9BE4F5), 0.32f, 0.27f),
                HiddenTargetItem("p_ledger", "Ledger", Icons.Rounded.Book, Color(0xFFC59678), 0.74f, 0.75f)
            )
        }
    }

    var foundIds by remember(quest.id) { mutableStateOf<Set<String>>(emptySet()) }
    var hintedId by remember(quest.id) { mutableStateOf<String?>(null) }
    var hintsUsed by remember(quest.id) { mutableIntStateOf(0) }

    val allFound = foundIds.size >= targets.size
    val pulse by rememberInfiniteTransition(label = "hintPulse").animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "hintAlpha"
    )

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
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(quest.title, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                        Text(
                            text = "${quest.sceneTheme} • Found ${foundIds.size}/${targets.size} (Lv.$heroLevel)",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onToggleMusicMute, modifier = Modifier.testTag("hidden_minigame_mute_button")) {
                            Icon(
                                imageVector = if (isMusicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMusicMuted) "Unmute mini-game music" else "Mute mini-game music",
                                tint = if (isMusicMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_hidden_minigame")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search")
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    targets.forEach { item ->
                        val found = foundIds.contains(item.id)
                        Surface(
                            color = if (found) EmeraldSage.copy(alpha = 0.2f) else ObsidianBg,
                            border = BorderStroke(1.dp, if (found) EmeraldSage else ObsidianOutline),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (found) Icons.Rounded.CheckCircle else Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = if (found) EmeraldSage else GuildGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (found) EmeraldSage else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Illustrated Interactive Scene
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg)
                ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        drawRect(
                            brush = Brush.verticalGradient(
                                if (isHarbor) listOf(Color(0xFF0E172E), Color(0xFF1A2945), Color(0xFF111C2C))
                                else listOf(Color(0xFF18223C), Color(0xFF283454), Color(0xFF1E2233))
                            )
                        )
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.28f),
                            radius = w * 0.08f,
                            center = Offset(w * 0.85f, h * 0.16f)
                        )
                        drawRoundRect(
                            color = Color(0xFF202840),
                            topLeft = Offset(w * 0.05f, h * 0.22f),
                            size = Size(w * 0.28f, h * 0.36f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = Color(0xFF26304B),
                            topLeft = Offset(w * 0.64f, h * 0.18f),
                            size = Size(w * 0.30f, h * 0.42f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = if (isHarbor) Color(0xFF332924) else Color(0xFF472C2C),
                            topLeft = Offset(w * 0.10f, h * 0.56f),
                            size = Size(w * 0.80f, h * 0.36f),
                            cornerRadius = CornerRadius(14f, 14f)
                        )
                        drawCircle(
                            color = AetherCyan.copy(alpha = if (isHarbor) 0.22f else 0.18f),
                            radius = w * 0.13f,
                            center = Offset(w * 0.48f, h * 0.66f)
                        )
                    }

                    targets.forEach { item ->
                        val found = foundIds.contains(item.id)
                        val isHinted = hintedId == item.id && !found
                        val targetSizePx = with(density) { 48.dp.toPx() }
                        val offsetX = ((widthPx * item.xFraction) - targetSizePx / 2f).roundToInt().coerceIn(0, (widthPx - targetSizePx).roundToInt().coerceAtLeast(0))
                        val offsetY = ((heightPx * item.yFraction) - targetSizePx / 2f).roundToInt().coerceIn(0, (heightPx - targetSizePx).roundToInt().coerceAtLeast(0))

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset { IntOffset(offsetX, offsetY) }
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        found -> EmeraldSage.copy(alpha = 0.28f)
                                        isHinted -> GuildGold.copy(alpha = 0.30f * pulse)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(enabled = !found) {
                                    foundIds = foundIds + item.id
                                    if (hintedId == item.id) hintedId = null
                                }
                                .testTag("hidden_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (found) EmeraldSage else item.tint,
                                modifier = Modifier
                                    .size(if (found) 26.dp else 22.dp)
                                    .alpha(if (found) 1f else if (isHinted) pulse else 0.72f)
                            )
                        }
                    }
                }

                if (!allFound) {
                    OutlinedButton(
                        onClick = {
                            val nextUnfound = targets.firstOrNull { !foundIds.contains(it.id) }
                            if (nextUnfound != null && hintedId != nextUnfound.id) {
                                hintedId = nextUnfound.id
                                hintsUsed += 1
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hidden_hint_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Use Lantern Hint (pulses an unfound relic)")
                    }
                } else {
                    val bonusGold = if (hintsUsed == 0) 20L else 0L
                    val bonusAp = if (hintsUsed == 0) 8L else 0L
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldSage)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (hintsUsed == 0) "Eagle-Eyed Detective! Bonus Spoils Earned!" else "All Lost Objects Recovered!",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldSage
                            )
                            Text(
                                text = "Reward: +${quest.rewardGold + bonusGold}G, +${quest.rewardAp + bonusAp} AP",
                                style = MaterialTheme.typography.bodySmall,
                                color = GuildGold
                            )
                        }
                    }
                    Button(
                        onClick = { onCompleteQuest(bonusGold, bonusAp) },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_hidden_quest_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Complete Quest & Claim")
                    }
                }
            }
        }
    }
}
