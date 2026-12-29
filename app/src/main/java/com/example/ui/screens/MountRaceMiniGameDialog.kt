package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ComputedMountStats
import com.example.model.MountCategory
import com.example.model.NpcRaceRival
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.random.Random
import kotlinx.coroutines.delay

data class MountRaceLaunchConfig(
    val raceId: String,
    val title: String,
    val subtitle: String,
    val isCup: Boolean,
    val themeHex: Long,
    val distanceMeters: Int,
    val hazardDensity: Float,
    val boostDensity: Float,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardMountXp: Long,
    val rewardProfXp: Long,
    val bonusGearId: String?,
    val rivals: List<NpcRaceRival>
)

private data class TrackObj(
    val id: Int,
    val lane: Int, // 0, 1, 2
    val xProgress: Float, // 1.0 (right spawn) -> -0.1 (left exit)
    val isBoostPad: Boolean
)

/**
 * Tactile 3-lane NPC Mount Racing Mini-Game supporting Animals, Monsters, Vehicles & Mythic Rides.
 * Runs smooth frame updates in full mode and low-power 10Hz ticks in Android Lite mode.
 */
@Composable
fun MountRaceMiniGameDialog(
    config: MountRaceLaunchConfig,
    mountStats: ComputedMountStats,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onDismiss: () -> Unit,
    onRaceFinished: (placement: Int, elapsedMs: Long) -> Unit
) {
    BackHandler(onBack = onDismiss)

    var raceRunId by remember { mutableIntStateOf(0) }
    var raceStarted by remember(raceRunId) { mutableStateOf(false) }
    var raceEnded by remember(raceRunId) { mutableStateOf(false) }
    var reportedResult by remember(raceRunId) { mutableStateOf(false) }

    var playerLane by remember(raceRunId) { mutableIntStateOf(1) }
    var playerMeters by remember(raceRunId) { mutableFloatStateOf(0f) }
    var stamina by remember(raceRunId) { mutableFloatStateOf(mountStats.effectiveStamina.toFloat()) }
    var boostSec by remember(raceRunId) { mutableFloatStateOf(0f) }
    var slowSec by remember(raceRunId) { mutableFloatStateOf(0f) }
    var elapsedMs by remember(raceRunId) { mutableLongStateOf(0L) }
    var statusText by remember(raceRunId) {
        mutableStateOf("Use Up/Down to hit ⚡ Boost Pads and dodge ▲ Hazards. Tap TURBO! to surge past NPCs.")
    }
    var boostsHit by remember(raceRunId) { mutableIntStateOf(0) }
    var hazardsHit by remember(raceRunId) { mutableIntStateOf(0) }

    val rivalProgress = remember(raceRunId) {
        mutableStateListOf(0f, 0f, 0f)
    }
    val trackObjects = remember(raceRunId) { mutableStateListOf<TrackObj>() }
    var nextObjId by remember(raceRunId) { mutableIntStateOf(1) }
    var spawnAccum by remember(raceRunId) { mutableFloatStateOf(0.55f) }
    var scrollOffset by remember(raceRunId) { mutableFloatStateOf(0f) }

    val themeAccent = Color(config.themeHex)
    val maxStam = mountStats.effectiveStamina.toFloat().coerceAtLeast(50f)

    fun stepRace(dt: Float) {
        if (!raceStarted || raceEnded) return
        elapsedMs += (dt * 1000L).toLong().coerceAtLeast(1L)

        // Recover stamina naturally unless boosting
        if (boostSec > 0f) {
            boostSec = (boostSec - dt).coerceAtLeast(0f)
        } else {
            val regen = 8f + mountStats.effectiveHandling * 0.14f
            stamina = (stamina + regen * dt).coerceAtMost(maxStam)
        }
        if (slowSec > 0f) {
            slowSec = (slowSec - dt).coerceAtLeast(0f)
        }

        val baseMps = 44f + mountStats.effectiveSpeed * 0.72f
        val mult = when {
            boostSec > 0f -> 1.62f
            slowSec > 0f -> 0.58f
            else -> 1f
        }
        val playerStep = baseMps * mult * dt
        playerMeters = (playerMeters + playerStep).coerceAtMost(config.distanceMeters.toFloat())
        scrollOffset = (scrollOffset + playerStep * 2.8f) % 80f

        // Update NPC rivals
        config.rivals.forEachIndexed { idx, rival ->
            val wobble = 0.94f + ((elapsedMs / 450L + idx * 7) % 5) * 0.03f
            val npcMps = (52f + rival.baseSpeedScore * 44f) * wobble
            rivalProgress[idx] = (rivalProgress[idx] + npcMps * dt).coerceAtMost(config.distanceMeters.toFloat())
        }

        // Spawn Boost Pads & Hazards
        spawnAccum += dt
        if (spawnAccum >= 0.75f) {
            spawnAccum = 0f
            val rng = Random(elapsedMs + nextObjId * 31L)
            val roll = rng.nextFloat()
            val lane = rng.nextInt(3)
            if (roll < config.boostDensity) {
                trackObjects.add(TrackObj(nextObjId++, lane, 1.04f, isBoostPad = true))
            } else if (roll < config.boostDensity + config.hazardDensity) {
                trackObjects.add(TrackObj(nextObjId++, lane, 1.04f, isBoostPad = false))
            }
        }

        // Advance and collide objects
        val objSpeed = 0.56f * mult
        val iterator = trackObjects.listIterator()
        while (iterator.hasNext()) {
            val obj = iterator.next()
            val nx = obj.xProgress - objSpeed * dt
            if (nx in 0.16f..0.25f && obj.lane == playerLane) {
                if (obj.isBoostPad) {
                    boostsHit++
                    boostSec = maxOf(boostSec, 1.55f + mountStats.effectiveHandling * 0.008f)
                    stamina = (stamina + 14f).coerceAtMost(maxStam)
                    statusText = "⚡ Turbo Pad! +Speed Surge & +14 Stamina!"
                } else {
                    hazardsHit++
                    val armorMitigation = (mountStats.effectiveArmor / 100f).coerceIn(0.1f, 0.75f)
                    slowSec = (1.15f * (1f - armorMitigation)).coerceAtLeast(0.28f)
                    statusText = "▲ Obstacle Bump! (${mountStats.mount.name} Armor softened impact)"
                }
                iterator.remove()
            } else if (nx < -0.08f) {
                iterator.remove()
            } else {
                iterator.set(obj.copy(xProgress = nx))
            }
        }

        if (playerMeters >= config.distanceMeters.toFloat()) {
            raceEnded = true
        }
    }

    val useSmoothLoop = animationsEnabled && !lowGraphicsMode
    LaunchedEffect(raceStarted, raceEnded, raceRunId, useSmoothLoop) {
        if (!raceStarted || raceEnded) return@LaunchedEffect
        if (useSmoothLoop) {
            var last = 0L
            while (raceStarted && !raceEnded) {
                withFrameNanos { now ->
                    if (last != 0L) {
                        val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        stepRace(dt)
                    }
                    last = now
                }
            }
        } else {
            while (raceStarted && !raceEnded) {
                delay(90L)
                stepRace(0.09f)
            }
        }
    }

    val standingPlacement = 1 + rivalProgress.count { it > playerMeters }
    LaunchedEffect(raceEnded) {
        if (raceEnded && !reportedResult) {
            reportedResult = true
            onRaceFinished(standingPlacement, elapsedMs.coerceAtLeast(1200L))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(2.dp, themeAccent),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 580.dp)
                .testTag("mount_race_dialog")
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
                        Text(config.title, style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text("${config.subtitle} • ${mountStats.mount.name} (Lv.${mountStats.level})", style = MaterialTheme.typography.labelSmall, color = themeAccent)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_mount_race_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close race")
                    }
                }

                // Live Position & Stamina telemetry
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("RANK", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                            Text("${standingPlacement}${rankSuffix(standingPlacement)} / 4", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("DISTANCE", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                            Text("${playerMeters.toInt()} / ${config.distanceMeters}m", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("STAMINA", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            Text("${stamina.toInt()}/${maxStam.toInt()}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // NPC Standings Progress Mini-Strip
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        RaceBarRow("You (${mountStats.mount.name})", playerMeters / config.distanceMeters, GuildGold)
                        config.rivals.forEachIndexed { idx, rival ->
                            RaceBarRow("${rival.name} (${rival.mountLabel})", rivalProgress[idx] / config.distanceMeters, Color(rival.colorHex))
                        }
                    }
                }

                // 3-Lane Animated Race Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0F1F))
                        .border(1.5.dp, themeAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().testTag("mount_race_track_canvas")) {
                        val laneH = size.height / 3f
                        for (lane in 0..2) {
                            val top = lane * laneH
                            drawRect(
                                color = if (lane == playerLane) themeAccent.copy(alpha = 0.14f) else Color(0xFF0E1428),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, laneH)
                            )
                            if (lane > 0) {
                                val dashW = 28f
                                var x = -scrollOffset
                                while (x < size.width) {
                                    drawRect(
                                        color = Color.White.copy(alpha = 0.25f),
                                        topLeft = Offset(x, top - 1.5f),
                                        size = Size(dashW, 3f)
                                    )
                                    x += 80f
                                }
                            }
                        }

                        // Boost pads & obstacles
                        trackObjects.forEach { obj ->
                            val cx = obj.xProgress * size.width
                            val cy = (obj.lane + 0.5f) * laneH
                            if (obj.isBoostPad) {
                                drawRoundRect(
                                    color = GuildGold.copy(alpha = 0.85f),
                                    topLeft = Offset(cx - 18f, cy - 11f),
                                    size = Size(36f, 22f),
                                    cornerRadius = CornerRadius(6f, 6f)
                                )
                                drawCircle(AetherCyan, radius = 5f, center = Offset(cx + 6f, cy))
                            } else {
                                val spike = Path().apply {
                                    moveTo(cx, cy - 14f)
                                    lineTo(cx + 14f, cy + 12f)
                                    lineTo(cx - 14f, cy + 12f)
                                    close()
                                }
                                drawPath(spike, EmberCoral)
                            }
                        }

                        // Player Mount in selected lane
                        val heroX = size.width * 0.20f
                        val heroY = (playerLane + 0.5f) * laneH
                        drawMountSilhouette(
                            center = Offset(heroX, heroY),
                            category = mountStats.mount.category,
                            primary = Color(mountStats.mount.primaryHex),
                            accent = Color(mountStats.mount.accentHex),
                            boosting = boostSec > 0f,
                            stumbled = slowSec > 0f
                        )
                    }
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (slowSec > 0f) EmberCoral else if (boostSec > 0f) GuildGold else AetherCyan
                )

                if (!raceStarted) {
                    Button(
                        onClick = { raceStarted = true },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_mount_race_button")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Start Race vs NPCs", fontWeight = FontWeight.Bold)
                    }
                } else if (raceEnded) {
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, if (standingPlacement == 1) GuildGold else AetherCyan),
                        modifier = Modifier.fillMaxWidth().testTag("mount_race_results_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = if (standingPlacement == 1) GuildGold else AetherCyan)
                                Text(
                                    text = "Finished ${standingPlacement}${rankSuffix(standingPlacement)} Place in ${String.format("%.1f", elapsedMs / 1000f)}s!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text("Boost Pads Hit: $boostsHit • Obstacles Bumped: $hazardsHit", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { raceRunId++ },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("replay_mount_race_button")
                                ) {
                                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Race Again")
                                }
                                Button(
                                    onClick = onDismiss,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("claim_race_finish_button")
                                ) {
                                    Text("Done & Collect", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    // Tactile Lane + Boost Controls (48.dp+ touch targets)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { playerLane = (playerLane - 1).coerceAtLeast(0) },
                            enabled = playerLane > 0,
                            modifier = Modifier.weight(1f).height(50.dp).testTag("race_lane_up")
                        ) {
                            Icon(Icons.Rounded.ExpandLess, contentDescription = "Move Up")
                            Text("Up")
                        }
                        OutlinedButton(
                            onClick = { playerLane = (playerLane + 1).coerceAtMost(2) },
                            enabled = playerLane < 2,
                            modifier = Modifier.weight(1f).height(50.dp).testTag("race_lane_down")
                        ) {
                            Icon(Icons.Rounded.ExpandMore, contentDescription = "Move Down")
                            Text("Down")
                        }
                        Button(
                            onClick = {
                                if (stamina >= 22f && boostSec <= 0.1f) {
                                    stamina -= 22f
                                    boostSec = 1.65f + (mountStats.effectiveHandling * 0.01f)
                                    statusText = "⚡ TURBO BOOST ENGAGED!"
                                }
                            },
                            enabled = stamina >= 22f,
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.weight(1.3f).height(50.dp).testTag("race_turbo_boost")
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("TURBO", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RaceBarRow(label: String, progress: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1)
        LinearProgressIndicator(
            progress = { progress.coerceIn(0.02f, 1f) },
            color = color,
            trackColor = ObsidianBg,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
        )
    }
}

private fun DrawScope.drawMountSilhouette(
    center: Offset,
    category: MountCategory,
    primary: Color,
    accent: Color,
    boosting: Boolean,
    stumbled: Boolean
) {
    if (boosting) {
        drawCircle(GuildGold.copy(alpha = 0.28f), radius = 26f, center = center)
        drawLine(AetherCyan, start = Offset(center.x - 32f, center.y), end = Offset(center.x - 12f, center.y), strokeWidth = 5f)
    }
    if (stumbled) {
        drawCircle(EmberCoral.copy(alpha = 0.35f), radius = 22f, center = center)
    }
    when (category) {
        MountCategory.VEHICLE -> {
            drawRoundRect(primary, Offset(center.x - 18f, center.y - 10f), Size(36f, 18f), CornerRadius(6f, 6f))
            drawCircle(accent, radius = 6f, center = Offset(center.x - 10f, center.y + 10f))
            drawCircle(accent, radius = 6f, center = Offset(center.x + 10f, center.y + 10f))
        }
        MountCategory.MONSTER -> {
            val wing = Path().apply {
                moveTo(center.x - 6f, center.y)
                lineTo(center.x - 16f, center.y - 18f)
                lineTo(center.x + 6f, center.y - 6f)
                close()
            }
            drawPath(wing, accent)
            drawOval(primary, Offset(center.x - 16f, center.y - 9f), Size(32f, 18f))
            drawCircle(Color.White, radius = 2.5f, center = Offset(center.x + 10f, center.y - 3f))
        }
        MountCategory.SPIRIT -> {
            drawCircle(accent.copy(alpha = 0.35f), radius = 22f, center = center)
            drawRoundRect(primary, Offset(center.x - 15f, center.y - 10f), Size(30f, 18f), CornerRadius(9f, 9f))
            drawCircle(Color.White, radius = 3f, center = Offset(center.x + 9f, center.y - 4f))
        }
        MountCategory.ANIMAL -> {
            drawRoundRect(primary, Offset(center.x - 16f, center.y - 8f), Size(30f, 16f), CornerRadius(8f, 8f))
            drawCircle(primary, radius = 7f, center = Offset(center.x + 14f, center.y - 8f))
            drawCircle(accent, radius = 2.5f, center = Offset(center.x + 16f, center.y - 9f))
        }
    }
}

private fun rankSuffix(rank: Int): String = when (rank) {
    1 -> "st"
    2 -> "nd"
    3 -> "rd"
    else -> "th"
}
