package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.SoundEffectKind
import com.example.model.DefenseTowerKind
import com.example.model.GuardFormation
import com.example.model.HeroProfile
import com.example.model.SurgeIntensityTier
import com.example.model.TownDefenseState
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

private data class SurgeMob(
    val id: Int,
    val lane: Int, // 0 = Top, 1 = Center, 2 = Bottom
    val name: String,
    val xFrac: Float, // spawns ~0.92f, attacks wall at 0.19f
    val hp: Int,
    val maxHp: Int,
    val damage: Int,
    val speedPerTick: Float,
    val isElite: Boolean = false
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TownSurgeDefenseBattleDialog(
    hero: HeroProfile,
    defenseState: TownDefenseState,
    surgeTier: SurgeIntensityTier,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onSelectFormation: (GuardFormation) -> Unit,
    onPlaySfx: (SoundEffectKind) -> Unit,
    onCompleteSurge: (victory: Boolean, wallHpRemaining: Int, totalKills: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val wallTier = defenseState.wallTierEnum()
    val maxWallHp = wallTier.maxHp.coerceAtLeast(30)
    var wallHp by remember(surgeTier.tier) { mutableIntStateOf(defenseState.wallCurrentHp.coerceIn(30, maxWallHp)) }
    var currentWave by remember(surgeTier.tier) { mutableIntStateOf(1) }
    var targetedLane by remember { mutableIntStateOf(1) } // 0, 1, 2
    var cannonCharge by remember { mutableIntStateOf(35) } // 0..100
    var mendCooldownTicks by remember { mutableIntStateOf(0) }
    var strikeCooldownTicks by remember { mutableIntStateOf(0) }
    var totalKills by remember { mutableIntStateOf(0) }
    var battleFinished by remember { mutableStateOf(false) }
    var victoryResult by remember { mutableStateOf(false) }
    var statusBanner by remember {
        mutableStateOf("Wave 1/${surgeTier.waveCount} incoming! Target lanes & unleash Hero Surge Strikes!")
    }
    var tickCount by remember { mutableIntStateOf(0) }
    var nextMobId by remember { mutableIntStateOf(1) }
    val activeMobs = remember { mutableStateListOf<SurgeMob>() }

    fun spawnWave(waveNum: Int) {
        val count = surgeTier.monstersPerWave + if (waveNum == surgeTier.waveCount) 1 else 0
        val names = listOf("Rift Stalker", "Gloom Wyvern", "Quarry Golem", "Void Marauder", "Abyssal Fang")
        for (i in 0 until count) {
            val isBoss = waveNum == surgeTier.waveCount && i == 0
            val hpScale = if (isBoss) 2.2f else 1f + (waveNum - 1) * 0.16f
            val hp = (surgeTier.monsterBaseHp * hpScale).roundToInt()
            val dmg = (surgeTier.monsterBaseDmg * (if (isBoss) 1.6f else 1f + (waveNum - 1) * 0.1f)).roundToInt()
            activeMobs += SurgeMob(
                id = nextMobId++,
                lane = i % 3,
                name = if (isBoss) surgeTier.bossName else names[(waveNum + i) % names.size],
                xFrac = 0.86f + (i / 3) * 0.11f,
                hp = hp,
                maxHp = hp,
                damage = dmg,
                speedPerTick = if (isBoss) 0.011f else 0.015f,
                isElite = isBoss
            )
        }
    }

    LaunchedEffect(surgeTier.tier) {
        activeMobs.clear()
        spawnWave(1)
    }

    val heroStrikeDamage = remember(hero.level, hero.weaponTier, defenseState.activeFormation) {
        val base = 36 + hero.level.toInt() * 9 + hero.weaponTier.toInt() * 7
        (base * defenseState.activeFormation.heroSurgeStrikeBonus).roundToInt()
    }

    // Main 8-9Hz deterministic simulation loop (Android Lite friendly)
    LaunchedEffect(battleFinished, surgeTier.tier) {
        while (!battleFinished) {
            delay(135L)
            tickCount++
            if (mendCooldownTicks > 0) mendCooldownTicks--
            if (strikeCooldownTicks > 0) strikeCooldownTicks--

            // Frost slow aura from Frost-Ward Mortars
            val hasFrostTower = defenseState.towers.any { it.isBuilt && it.kind == DefenseTowerKind.FROST_MORTAR }
            val slowMult = if (hasFrostTower) 0.68f else 1f

            // Move & gate-attack mobs
            var wallDamageTaken = 0
            val armor = defenseState.wallArmorTotal()
            for (idx in activeMobs.indices) {
                val mob = activeMobs[idx]
                if (mob.xFrac > 0.21f) {
                    activeMobs[idx] = mob.copy(xFrac = (mob.xFrac - mob.speedPerTick * slowMult).coerceAtLeast(0.20f))
                } else if (tickCount % 6 == 0) {
                    wallDamageTaken += (mob.damage - (armor / 2)).coerceAtLeast(3)
                }
            }

            // Built Towers + Garrison Guard fire every 5 ticks
            if (tickCount % 5 == 0 && activeMobs.isNotEmpty()) {
                val towerDmg = (defenseState.totalTowerDps() * 0.55f).roundToInt().coerceAtLeast(6)
                val guardDmg = (defenseState.guardDps() * 0.65f).roundToInt().coerceAtLeast(6)
                val combinedVolley = towerDmg + guardDmg

                // Prioritize closest enemy in targeted lane or closest overall
                val frontIdx = activeMobs.indices.minByOrNull { idx ->
                    val m = activeMobs[idx]
                    m.xFrac - (if (m.lane == targetedLane) 0.12f else 0f)
                }
                if (frontIdx != null) {
                    val target = activeMobs[frontIdx]
                    activeMobs[frontIdx] = target.copy(hp = target.hp - combinedVolley)
                }

                // Sunflare Beacon heals the wall steadily
                val regen = defenseState.totalWallRegenPerWaveTick()
                if (regen > 0 && wallHp < maxWallHp) {
                    wallHp = (wallHp + regen).coerceAtMost(maxWallHp)
                }
            }

            // Remove defeated mobs & charge Cannon
            var killedNow = 0
            val iter = activeMobs.iterator()
            while (iter.hasNext()) {
                if (iter.next().hp <= 0) {
                    iter.remove()
                    killedNow++
                }
            }
            if (killedNow > 0) {
                totalKills += killedNow
                cannonCharge = (cannonCharge + killedNow * 14).coerceAtMost(100)
            }

            if (wallDamageTaken > 0) {
                wallHp = (wallHp - wallDamageTaken).coerceAtLeast(0)
                if (wallHp <= 0) {
                    battleFinished = true
                    victoryResult = false
                    statusBanner = "Gate breached! Bastion garrison rallying at Inner Keep!"
                    onPlaySfx(SoundEffectKind.HIT)
                    break
                }
            }

            // Wave Progression
            if (activeMobs.isEmpty()) {
                if (currentWave < surgeTier.waveCount) {
                    currentWave++
                    statusBanner = "Wave $currentWave/${surgeTier.waveCount} breaching the Rift!"
                    spawnWave(currentWave)
                    onPlaySfx(SoundEffectKind.CINEMATIC_CHIME)
                } else {
                    battleFinished = true
                    victoryResult = true
                    statusBanner = "SURGE REPELLED! Oakhaven stands victorious!"
                    onPlaySfx(SoundEffectKind.REWARD)
                    break
                }
            }
        }
    }

    fun triggerHeroStrike() {
        if (battleFinished || strikeCooldownTicks > 0) return
        strikeCooldownTicks = 3
        cannonCharge = (cannonCharge + 18).coerceAtMost(100)
        val laneIdx = activeMobs.indices
            .filter { activeMobs[it].lane == targetedLane }
            .minByOrNull { activeMobs[it].xFrac }
            ?: activeMobs.indices.minByOrNull { activeMobs[it].xFrac }
        if (laneIdx != null) {
            val mob = activeMobs[laneIdx]
            val rem = mob.hp - heroStrikeDamage
            if (rem <= 0) {
                activeMobs.removeAt(laneIdx)
                totalKills++
                statusBanner = "Hero Strike vanquished ${mob.name} (-$heroStrikeDamage)!"
            } else {
                activeMobs[laneIdx] = mob.copy(hp = rem)
                statusBanner = "Hero Strike blasted ${mob.name} for $heroStrikeDamage DMG!"
            }
            onPlaySfx(SoundEffectKind.HIT)
        }
    }

    fun triggerBastionCannon() {
        if (battleFinished || cannonCharge < 100) return
        cannonCharge = 0
        val cannonDmg = heroStrikeDamage * 2 + defenseState.totalTowerDps()
        for (i in activeMobs.indices.reversed()) {
            val mob = activeMobs[i]
            val rem = mob.hp - cannonDmg
            if (rem <= 0) {
                activeMobs.removeAt(i)
                totalKills++
            } else {
                activeMobs[i] = mob.copy(hp = rem)
            }
        }
        statusBanner = "AETHER BASTION CANNON swept all 3 lanes (-$cannonDmg DMG)!"
        onPlaySfx(SoundEffectKind.FINISHER)
    }

    fun triggerEmergencyMend() {
        if (battleFinished || mendCooldownTicks > 0 || wallHp >= maxWallHp) return
        mendCooldownTicks = 18
        val healAmt = (maxWallHp * 0.18f).roundToInt().coerceAtLeast(35)
        wallHp = (wallHp + healAmt).coerceAtMost(maxWallHp)
        statusBanner = "Mason Ward patched +$healAmt Wall HP!"
        onPlaySfx(SoundEffectKind.ELIXIR)
    }

    Dialog(
        onDismissRequest = { if (!battleFinished) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscapeWide = maxWidth >= 640.dp && maxWidth > maxHeight

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.5.dp, EmberCoral.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 980.dp)
                    .fillMaxHeight(0.95f)
                    .testTag("town_surge_battle_dialog")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Bar
                    Surface(
                        color = ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${surgeTier.title} • Wave $currentWave/${surgeTier.waveCount}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = statusBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (victoryResult) EmeraldSage else AetherCyan,
                                    maxLines = 1
                                )
                            }
                            if (!battleFinished) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_surge_battle_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Withdraw from Surge")
                                }
                            }
                        }
                    }

                    val canvasPane: @Composable (Modifier) -> Unit = { paneModifier ->
                        Surface(
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, ObsidianOutline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = paneModifier
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Wall HP Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${wallTier.title} (Lv.${wallTier.level})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GuildGold
                                    )
                                    Text(
                                        "$wallHp / $maxWallHp HP • Kills: $totalKills",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (wallHp > maxWallHp / 3) EmeraldSage else EmberCoral
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (wallHp.toFloat() / maxWallHp.toFloat()).coerceIn(0f, 1f) },
                                    color = if (wallHp > maxWallHp / 3) EmeraldSage else EmberCoral,
                                    trackColor = ObsidianSurface,
                                    modifier = Modifier.fillMaxWidth().height(7.dp)
                                )

                                // Live 3-Lane Defense Canvas
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .heightIn(min = 165.dp)
                                        .testTag("surge_defense_canvas")
                                ) {
                                    val w = size.width
                                    val h = size.height

                                    // 3 Lanes
                                    val laneCenters = listOf(h * 0.20f, h * 0.50f, h * 0.80f)
                                    laneCenters.forEachIndexed { laneIdx, yCenter ->
                                        val isTargeted = laneIdx == targetedLane
                                        drawRoundRect(
                                            color = if (isTargeted) GuildGold.copy(alpha = 0.12f) else Color(0xFF141B29),
                                            topLeft = Offset(w * 0.16f, yCenter - h * 0.12f),
                                            size = Size(w * 0.80f, h * 0.24f),
                                            cornerRadius = CornerRadius(10f, 10f)
                                        )
                                        if (isTargeted) {
                                            drawRoundRect(
                                                color = GuildGold.copy(alpha = 0.5f),
                                                topLeft = Offset(w * 0.16f, yCenter - h * 0.12f),
                                                size = Size(w * 0.80f, h * 0.24f),
                                                cornerRadius = CornerRadius(10f, 10f),
                                                style = Stroke(width = 2f)
                                            )
                                        }
                                    }

                                    // Town Wall colored by Wall Tier 1..5
                                    val wallColor = when (wallTier.level) {
                                        1 -> Color(0xFF8C5B32)
                                        2 -> Color(0xFF7B8794)
                                        3 -> Color(0xFF56657A)
                                        4 -> Color(0xFF3898B8)
                                        else -> Color(0xFFD9B24C)
                                    }
                                    drawRoundRect(
                                        color = wallColor,
                                        topLeft = Offset(w * 0.11f, h * 0.05f),
                                        size = Size(w * 0.06f, h * 0.90f),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    if (!lowGraphicsMode && wallTier.level >= 4) {
                                        drawRoundRect(
                                            color = AetherCyan.copy(alpha = 0.35f),
                                            topLeft = Offset(w * 0.105f, h * 0.04f),
                                            size = Size(w * 0.07f, h * 0.92f),
                                            cornerRadius = CornerRadius(10f, 10f),
                                            style = Stroke(width = 3f)
                                        )
                                    }

                                    // Built Defense Towers on wall perimeter
                                    val towerYs = listOf(h * 0.14f, h * 0.38f, h * 0.62f, h * 0.86f)
                                    defenseState.towers.forEachIndexed { tIdx, tower ->
                                        val ty = towerYs.getOrElse(tIdx) { h * 0.5f }
                                        val tColor = if (tower.isBuilt) {
                                            when (tower.kind) {
                                                DefenseTowerKind.BALLISTA -> GuildGold
                                                DefenseTowerKind.ARCANE_PRISM -> AmethystArcane
                                                DefenseTowerKind.FROST_MORTAR -> AetherCyan
                                                DefenseTowerKind.SUNFLARE_BEACON -> EmeraldSage
                                            }
                                        } else {
                                            Color(0xFF3A4152)
                                        }
                                        drawCircle(
                                            color = tColor,
                                            radius = if (tower.isBuilt) 12f + tower.level else 8f,
                                            center = Offset(w * 0.06f, ty)
                                        )
                                        // Occasional tower tracer line when animations enabled
                                        if (animationsEnabled && tower.isBuilt && tickCount % 5 == 0) {
                                            val firstMob = activeMobs.firstOrNull()
                                            if (firstMob != null) {
                                                val my = laneCenters.getOrElse(firstMob.lane) { h * 0.5f }
                                                drawLine(
                                                    color = tColor.copy(alpha = 0.65f),
                                                    start = Offset(w * 0.06f, ty),
                                                    end = Offset(w * firstMob.xFrac.coerceIn(0.18f, 0.95f), my),
                                                    strokeWidth = 2.5f
                                                )
                                            }
                                        }
                                    }

                                    // Guard Squad Dots holding behind gate
                                    val guardCount = (2 + defenseState.guardLevel / 3).coerceAtMost(6)
                                    for (g in 0 until guardCount) {
                                        val gy = h * (0.20f + g * 0.12f)
                                        drawCircle(
                                            color = EmeraldSage,
                                            radius = 7f,
                                            center = Offset(w * 0.19f, gy)
                                        )
                                    }

                                    // Monster Surge Entities
                                    activeMobs.forEach { mob ->
                                        val my = laneCenters.getOrElse(mob.lane) { h * 0.5f }
                                        val mx = w * mob.xFrac.coerceIn(0.19f, 0.95f)
                                        val radius = if (mob.isElite) 16f else 11f
                                        drawCircle(
                                            color = if (mob.isElite) AmethystArcane else EmberCoral,
                                            radius = radius,
                                            center = Offset(mx, my)
                                        )
                                        val hpFrac = (mob.hp.toFloat() / mob.maxHp.toFloat()).coerceIn(0f, 1f)
                                        drawRect(
                                            color = Color(0xFF1F2430),
                                            topLeft = Offset(mx - 14f, my - radius - 8f),
                                            size = Size(28f, 4f)
                                        )
                                        drawRect(
                                            color = EmeraldSage,
                                            topLeft = Offset(mx - 14f, my - radius - 8f),
                                            size = Size(28f * hpFrac, 4f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val controlsPane: @Composable (Modifier) -> Unit = { paneModifier ->
                        Column(
                            modifier = paneModifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (battleFinished) {
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    border = BorderStroke(1.5.dp, if (victoryResult) EmeraldSage else EmberCoral),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            if (victoryResult) "Oakhaven Saved!" else "Tactical Inner-Keep Hold",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (victoryResult) EmeraldSage else EmberCoral
                                        )
                                        Text(
                                            if (victoryResult) {
                                                "Defeated $totalKills surge monsters with $wallHp/$maxWallHp Wall HP intact. Rewards: +${surgeTier.rewardGold}G, +${surgeTier.rewardAp} AP, +${surgeTier.rewardXp} XP."
                                            } else {
                                                "Garrison fell back cleanly to the Inner Keep and raised an emergency barricade. You still earn +${surgeTier.rewardGold / 3}G & +${surgeTier.rewardAp / 3} AP to fortify & try again!"
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Button(
                                            onClick = { onCompleteSurge(victoryResult, wallHp, totalKills) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (victoryResult) EmeraldSage else GuildGold,
                                                contentColor = ObsidianBg
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("claim_surge_outcome_button")
                                        ) {
                                            Text("Claim Outcome & Return to Bastion")
                                        }
                                    }
                                }
                            } else {
                                Text("Target Lane", style = MaterialTheme.typography.labelLarge, color = GuildGold)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Top Lane", "Center", "Bottom").forEachIndexed { idx, label ->
                                        FilterChip(
                                            selected = targetedLane == idx,
                                            onClick = { targetedLane = idx },
                                            label = { Text(label) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("surge_lane_chip_$idx")
                                        )
                                    }
                                }

                                Button(
                                    onClick = ::triggerHeroStrike,
                                    enabled = strikeCooldownTicks == 0,
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("surge_hero_strike_button")
                                ) {
                                    Text(
                                        if (strikeCooldownTicks == 0) "Hero Surge Strike (-$heroStrikeDamage DMG)"
                                        else "Recharging Strike..."
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = ::triggerBastionCannon,
                                        enabled = cannonCharge >= 100,
                                        colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("surge_cannon_overdrive_button")
                                    ) {
                                        Text(if (cannonCharge >= 100) "Fire Cannon!" else "Cannon $cannonCharge%")
                                    }
                                    OutlinedButton(
                                        onClick = ::triggerEmergencyMend,
                                        enabled = mendCooldownTicks == 0 && wallHp < maxWallHp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("surge_mend_wall_button")
                                    ) {
                                        Text(if (mendCooldownTicks == 0) "Patch Wall" else "Mend (${mendCooldownTicks})")
                                    }
                                }

                                Text("Live Guard Formation", style = MaterialTheme.typography.labelLarge, color = AetherCyan)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    GuardFormation.entries.forEach { formation ->
                                        FilterChip(
                                            selected = defenseState.activeFormation == formation,
                                            onClick = { onSelectFormation(formation) },
                                            label = { Text(formation.displayName) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isLandscapeWide) {
                        Row(
                            modifier = Modifier.weight(1f).padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            canvasPane(Modifier.weight(1.3f).fillMaxHeight())
                            controlsPane(Modifier.weight(0.9f).fillMaxHeight())
                        }
                    } else {
                        Column(
                            modifier = Modifier.weight(1f).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            canvasPane(Modifier.fillMaxWidth().weight(1f))
                            controlsPane(Modifier.fillMaxWidth().heightIn(max = 260.dp))
                        }
                    }
                }
            }
        }
    }
}
