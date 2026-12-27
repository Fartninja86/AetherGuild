package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GuildQuestTemplate
import com.example.model.HiddenObjectCatalog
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
import kotlin.math.hypot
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HiddenObjectsMiniGameDialog(
    quest: GuildQuestTemplate,
    heroLevel: Int = 1,
    isMusicMuted: Boolean = false,
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onDismiss: () -> Unit,
    onCompleteQuest: (bonusGold: Long, bonusAp: Long) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val board = remember(quest.id, quest.sceneTheme, heroLevel) {
        HiddenObjectCatalog.buildBoard(
            questId = quest.id,
            sceneTheme = quest.sceneTheme,
            heroLevel = heroLevel
        )
    }

    var foundIds by remember(quest.id) { mutableStateOf<Set<String>>(emptySet()) }
    var hintedId by remember(quest.id) { mutableStateOf<String?>(null) }
    var hintsUsed by remember(quest.id) { mutableIntStateOf(0) }
    var focusRemaining by remember(quest.id) { mutableIntStateOf(board.maxFocus) }
    var focusBroken by remember(quest.id) { mutableStateOf(false) }
    var recoveringFocus by remember(quest.id) { mutableStateOf(false) }
    var feedbackMessage by remember(quest.id) {
        mutableStateOf("Inspect the scene carefully. Watch out for ${board.decoys.size} decoy props!")
    }
    var missedTapPoint by remember(quest.id) { mutableStateOf<Offset?>(null) }
    var missedTapTick by remember(quest.id) { mutableIntStateOf(0) }
    var spyglassZoomed by remember(quest.id) { mutableStateOf(false) }
    var panX by remember(quest.id) { mutableFloatStateOf(0f) }
    var panY by remember(quest.id) { mutableFloatStateOf(0f) }

    val allFound = foundIds.size >= board.targets.size
    val pulse = if (animationsEnabled && !lowGraphicsMode) {
        rememberInfiniteTransition(label = "hintPulse").animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "hintAlpha"
        ).value
    } else {
        0.92f
    }

    val targetZoom = if (spyglassZoomed) 1.85f else 1.0f
    val activeZoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = tween(durationMillis = if (animationsEnabled && !lowGraphicsMode) 220 else 0),
        label = "spyglassZoom"
    )

    LaunchedEffect(spyglassZoomed) {
        if (!spyglassZoomed) {
            panX = 0f
            panY = 0f
        }
    }

    LaunchedEffect(missedTapTick) {
        if (missedTapTick > 0) {
            delay(750L)
            missedTapPoint = null
        }
    }

    LaunchedEffect(recoveringFocus) {
        if (recoveringFocus) {
            delay(2500L)
            focusRemaining = board.maxFocus
            recoveringFocus = false
            feedbackMessage = "Focus restored! Scan the scene slowly to avoid decoys."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, AetherCyan),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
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
                            text = "${board.sceneTitle} • Found ${foundIds.size}/${board.targets.size} • Lv.$heroLevel",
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

                // Focus Meter & Spyglass Magnifier Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (recoveringFocus) EmberCoral else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (recoveringFocus) "Re-focusing..." else "Focus:",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (recoveringFocus) EmberCoral else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            repeat(board.maxFocus) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = if (idx < focusRemaining) EmberCoral else ObsidianOutline,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { spyglassZoomed = !spyglassZoomed },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hidden_spyglass_toggle")
                    ) {
                        Icon(
                            imageVector = if (spyglassZoomed) Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                            contentDescription = if (spyglassZoomed) "Reset zoom" else "Zoom in with spyglass",
                            tint = AetherCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (spyglassZoomed) "Reset 1.0x" else "Spyglass 1.85x", style = MaterialTheme.typography.labelSmall)
                    }
                }

                // Status / Clue Discovery Feedback Strip
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (recoveringFocus) EmberCoral else ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (recoveringFocus) EmberCoral else GuildGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                // Detailed Multi-Layered Interactive Scene with Spyglass Pan & Zoom
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(336.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg)
                ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }
                    val maxPanX = (widthPx * (activeZoom - 1f) / 2f).coerceAtLeast(0f)
                    val maxPanY = (heightPx * (activeZoom - 1f) / 2f).coerceAtLeast(0f)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(spyglassZoomed, activeZoom, maxPanX, maxPanY) {
                                if (spyglassZoomed) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        panX = (panX + dragAmount.x).coerceIn(-maxPanX, maxPanX)
                                        panY = (panY + dragAmount.y).coerceIn(-maxPanY, maxPanY)
                                    }
                                }
                            }
                            .graphicsLayer {
                                scaleX = activeZoom
                                scaleY = activeZoom
                                translationX = panX
                                translationY = panY
                            }
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(board, foundIds, recoveringFocus, allFound, focusRemaining) {
                                    detectTapGestures { offset ->
                                        if (allFound || recoveringFocus) return@detectTapGestures
                                        val tx = (offset.x / size.width).coerceIn(0f, 1f)
                                        val ty = (offset.y / size.height).coerceIn(0f, 1f)
                                        missedTapPoint = Offset(tx, ty)
                                        missedTapTick += 1

                                        val hitDecoy = board.decoys.minByOrNull { decoy ->
                                            hypot((tx - decoy.xFraction).toDouble(), (ty - decoy.yFraction).toDouble())
                                        }?.takeIf { decoy ->
                                            hypot((tx - decoy.xFraction).toDouble(), (ty - decoy.yFraction).toDouble()) <= 0.068
                                        }

                                        val nextFocus = (focusRemaining - 1).coerceAtLeast(0)
                                        focusRemaining = nextFocus
                                        if (nextFocus == 0) {
                                            focusBroken = true
                                            recoveringFocus = true
                                            feedbackMessage = "Out of Focus! Too many false taps — catching breath..."
                                        } else if (hitDecoy != null) {
                                            feedbackMessage = "Decoy: ${hitDecoy.label} — not on your manifest! (-1 Focus)"
                                        } else {
                                            feedbackMessage = "Nothing hidden in that spot (-1 Focus). Try Spyglass zoom!"
                                        }
                                    }
                                }
                        ) {
                            drawHiddenSceneBackdrop(board.theme, lowGraphicsMode)

                            // Camouflaged environmental decoy props
                            val relicRadiusPx = 11.5.dp.toPx()
                            board.decoys.forEach { decoy ->
                                drawRelicShape(
                                    shape = decoy.shape,
                                    center = Offset(size.width * decoy.xFraction, size.height * decoy.yFraction),
                                    radiusPx = relicRadiusPx * decoy.scale,
                                    color = Color(decoy.camoColorHex),
                                    rotationDeg = decoy.rotationDeg,
                                    alpha = 0.66f,
                                    isFound = false
                                )
                            }

                            drawHiddenSceneForeground(board.theme, lowGraphicsMode)

                            missedTapPoint?.let { miss ->
                                val mx = size.width * miss.x
                                val my = size.height * miss.y
                                drawCircle(
                                    color = EmberCoral.copy(alpha = 0.72f),
                                    radius = 16.dp.toPx(),
                                    center = Offset(mx, my),
                                    style = Stroke(width = 2.2.dp.toPx())
                                )
                            }
                        }

                        // Target objects rendered with blended silhouettes inside accessible 48.dp touch targets
                        board.targets.forEach { item ->
                            val found = foundIds.contains(item.id)
                            val isHinted = hintedId == item.id && !found
                            val targetSizePx = with(density) { 48.dp.toPx() }
                            val offsetX = ((widthPx * item.xFraction) - targetSizePx / 2f)
                                .roundToInt()
                                .coerceIn(0, (widthPx - targetSizePx).roundToInt().coerceAtLeast(0))
                            val offsetY = ((heightPx * item.yFraction) - targetSizePx / 2f)
                                .roundToInt()
                                .coerceIn(0, (heightPx - targetSizePx).roundToInt().coerceAtLeast(0))

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .offset { IntOffset(offsetX, offsetY) }
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            found -> EmeraldSage.copy(alpha = 0.24f)
                                            isHinted -> GuildGold.copy(alpha = 0.24f * pulse)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = !found && !recoveringFocus) {
                                        foundIds = foundIds + item.id
                                        if (hintedId == item.id) hintedId = null
                                        feedbackMessage = "Recovered ${item.label}! (${foundIds.size}/${board.targets.size})"
                                    }
                                    .testTag("hidden_item_${item.id}")
                            ) {
                                Canvas(modifier = Modifier.size(30.dp)) {
                                    if (isHinted) {
                                        drawCircle(
                                            color = GuildGold.copy(alpha = 0.85f * pulse),
                                            radius = size.minDimension * 0.48f,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                                    if (found) {
                                        drawCircle(
                                            color = EmeraldSage,
                                            radius = size.minDimension * 0.48f,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                                    drawRelicShape(
                                        shape = item.shape,
                                        center = Offset(size.width / 2f, size.height / 2f),
                                        radiusPx = 11.5.dp.toPx() * item.scale,
                                        color = if (found) EmeraldSage else Color(item.camoColorHex),
                                        rotationDeg = item.rotationDeg,
                                        alpha = if (found) 1f else if (isHinted) pulse else 0.72f,
                                        isFound = found
                                    )
                                }
                            }
                        }
                    }

                    if (spyglassZoomed) {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.84f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Drag to pan • 1.85x Spyglass",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Detailed Clue Checklist with Silhouette Previews
                Text(
                    text = "Investigation Manifest (${foundIds.size}/${board.targets.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = GuildGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    board.targets.forEach { item ->
                        val found = foundIds.contains(item.id)
                        Surface(
                            color = if (found) EmeraldSage.copy(alpha = 0.18f) else ObsidianBg,
                            border = BorderStroke(1.dp, if (found) EmeraldSage else ObsidianOutline),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    drawRelicShape(
                                        shape = item.shape,
                                        center = Offset(size.width / 2f, size.height / 2f),
                                        radiusPx = size.minDimension * 0.44f,
                                        color = if (found) EmeraldSage else Color(item.camoColorHex),
                                        rotationDeg = 0f,
                                        alpha = 1f,
                                        isFound = found
                                    )
                                }
                                Column {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        textDecoration = if (found) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (found) EmeraldSage else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!found) {
                                        Text(
                                            text = item.clueText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!allFound) {
                    OutlinedButton(
                        onClick = {
                            val nextUnfound = board.targets.firstOrNull { !foundIds.contains(it.id) }
                            if (nextUnfound != null) {
                                hintedId = nextUnfound.id
                                hintsUsed += 1
                                feedbackMessage = "Lantern Hint (${nextUnfound.zoneLabel}): ${nextUnfound.label} — ${nextUnfound.clueText}"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("hidden_hint_button")
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Use Lantern Hint (reveals zone & ring, forfeits bonus)")
                    }
                } else {
                    val eagleEyeEarned = hintsUsed == 0 && !focusBroken
                    val bonusGold = if (eagleEyeEarned) board.eagleEyeBonusGold else 0L
                    val bonusAp = if (eagleEyeEarned) board.eagleEyeBonusAp else 0L
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldSage)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (eagleEyeEarned) "Eagle-Eyed Detective! Zero Hints & Unbroken Focus!" else "All ${board.targets.size} Relics Recovered!",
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
