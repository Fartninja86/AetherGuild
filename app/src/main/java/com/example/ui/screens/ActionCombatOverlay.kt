package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.SphereGridCatalog
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.viewmodel.ActiveCombatSession
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class FloatingHitText(
    val text: String,
    val xNorm: Float,
    val yNorm: Float,
    val color: Color,
    val ttlSec: Float
)

private data class Projectile(
    val xNorm: Float,
    val yNorm: Float,
    val vx: Float,
    val vy: Float,
    val fromPlayer: Boolean,
    val damage: Int,
    val color: Color
)

@Composable
fun ActionCombatOverlay(
    session: ActiveCombatSession,
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    onCancelRetreat: () -> Unit,
    onCombatFinished: (victory: Boolean, remainingHp: Int, maxHp: Int, potionsUsed: Int) -> Unit
) {
    BackHandler(onBack = onCancelRetreat)

    val heroStats = remember(hero, activeCreature) {
        SphereGridCatalog.computeStats(hero, activeCreature)
    }
    val heroClass = hero.heroClassEnum()

    var playerX by remember { mutableFloatStateOf(0.25f) }
    var playerY by remember { mutableFloatStateOf(0.55f) }
    var moveDirX by remember { mutableFloatStateOf(0f) }
    var moveDirY by remember { mutableFloatStateOf(0f) }
    var facingAngle by remember { mutableFloatStateOf(0f) }

    var enemyX by remember { mutableFloatStateOf(0.75f) }
    var enemyY by remember { mutableFloatStateOf(0.45f) }

    var heroHp by remember { mutableIntStateOf(heroStats.maxHp) }
    var enemyHp by remember { mutableIntStateOf(session.foeMaxHp) }
    var potionsLeft by remember { mutableIntStateOf(hero.potionsCount.toInt()) }
    var potionsUsed by remember { mutableIntStateOf(0) }

    var attackCooldownMs by remember { mutableLongStateOf(0L) }
    var dashCooldownMs by remember { mutableLongStateOf(0L) }
    var invulnMs by remember { mutableLongStateOf(0L) }
    var skillCooldownMs by remember { mutableLongStateOf(0L) }
    var companionCooldownMs by remember { mutableLongStateOf(0L) }
    var slashEffectMs by remember { mutableLongStateOf(0L) }

    // Fair telegraphed enemy attack state machine
    var enemyCooldownMs by remember { mutableLongStateOf(900L) }
    var enemyWindupMs by remember { mutableLongStateOf(0L) }
    var telegraphX by remember { mutableFloatStateOf(0.75f) }
    var telegraphY by remember { mutableFloatStateOf(0.45f) }

    var projectiles by remember { mutableStateOf(listOf<Projectile>()) }
    var floatingTexts by remember { mutableStateOf(listOf<FloatingHitText>()) }
    var battleEnded by remember { mutableStateOf(false) }

    fun spawnText(msg: String, x: Float, y: Float, color: Color) {
        floatingTexts = (floatingTexts + FloatingHitText(msg, x, y, color, 0.85f)).takeLast(8)
    }

    fun performBasicAttack() {
        if (attackCooldownMs > 0L || battleEnded) return
        attackCooldownMs = 360L
        slashEffectMs = 180L
        val isRanged = heroClass == HeroClass.CHRONOMANCER || heroClass == HeroClass.VERDANT_WARDEN
        val rawDmg = if (isRanged) (heroStats.mag * 1.15f + heroStats.atk * 0.35f).toInt() else heroStats.atk
        val angle = atan2(enemyY - playerY, enemyX - playerX)
        facingAngle = angle

        if (isRanged) {
            projectiles = projectiles + Projectile(
                xNorm = playerX,
                yNorm = playerY,
                vx = cos(angle) * 0.95f,
                vy = sin(angle) * 0.95f,
                fromPlayer = true,
                damage = (rawDmg - session.foeDef / 3).coerceAtLeast(8),
                color = AetherCyan
            )
        } else {
            val dist = hypot(enemyX - playerX, enemyY - playerY)
            if (dist <= 0.24f) {
                val dmg = (rawDmg - session.foeDef / 3).coerceAtLeast(10)
                enemyHp = (enemyHp - dmg).coerceAtLeast(0)
                spawnText("-$dmg", enemyX, enemyY - 0.06f, GuildGold)
            } else {
                spawnText("Whiff!", playerX, playerY - 0.06f, Color.LightGray)
            }
        }
    }

    fun performDodgeDash() {
        if (dashCooldownMs > 0L || battleEnded) return
        dashCooldownMs = 1100L
        invulnMs = 420L
        val dx = if (moveDirX != 0f || moveDirY != 0f) moveDirX else cos(facingAngle)
        val dy = if (moveDirX != 0f || moveDirY != 0f) moveDirY else sin(facingAngle)
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        playerX = (playerX + (dx / len) * 0.17f).coerceIn(0.08f, 0.92f)
        playerY = (playerY + (dy / len) * 0.17f).coerceIn(0.10f, 0.90f)
        spawnText("DASH!", playerX, playerY - 0.07f, AetherCyan)
    }

    fun performSphereSkill() {
        if (skillCooldownMs > 0L || battleEnded) return
        skillCooldownMs = 3400L
        val skillName = heroStats.highestSkillTitle
        val dist = hypot(enemyX - playerX, enemyY - playerY)
        val power = ((heroStats.atk + heroStats.mag) * heroStats.skillPowerMultiplier - session.foeDef / 4f)
            .toInt()
            .coerceAtLeast(22)

        val effectiveHealPct = when {
            heroStats.skillHealPercent > 0f -> heroStats.skillHealPercent
            skillName.contains("Mending") || skillName.contains("Aegis") -> 0.25f
            else -> 0f
        }
        if (effectiveHealPct > 0f) {
            val heal = (heroStats.maxHp * effectiveHealPct).toInt().coerceAtLeast(20)
            heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
            spawnText("+$heal HP", playerX, playerY - 0.07f, EmeraldSage)
        }
        if (dist <= 0.38f || heroClass == HeroClass.CHRONOMANCER) {
            enemyHp = (enemyHp - power).coerceAtLeast(0)
            spawnText("$skillName -$power!", enemyX, enemyY - 0.08f, AmethystArcane)
        } else {
            val angle = atan2(enemyY - playerY, enemyX - playerX)
            projectiles = projectiles + Projectile(
                xNorm = playerX,
                yNorm = playerY,
                vx = cos(angle) * 1.1f,
                vy = sin(angle) * 1.1f,
                fromPlayer = true,
                damage = power,
                color = AmethystArcane
            )
            spawnText(skillName, playerX, playerY - 0.07f, AmethystArcane)
        }
    }

    fun performCompanionAssist() {
        if (companionCooldownMs > 0L || battleEnded || activeCreature == null) return
        companionCooldownMs = 4500L
        val resonanceMult = (if (heroStats.hasBeastResonanceBoost) 1.4f else 1f) + heroStats.beastAssistMultiplierBonus
        val dmg = ((activeCreature.baseAtk + activeCreature.bond / 3) * 1.4f * resonanceMult).toInt().coerceAtLeast(18)
        enemyHp = (enemyHp - dmg).coerceAtLeast(0)
        val healPct = 0.10f + heroStats.beastAssistHealBonus
        val heal = (heroStats.maxHp * healPct).toInt().coerceAtLeast(10)
        heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
        spawnText("${activeCreature.customName}: -$dmg!", enemyX, enemyY - 0.09f, EmeraldSage)
    }

    fun usePotion() {
        if (potionsLeft <= 0 || heroHp >= heroStats.maxHp || battleEnded) return
        potionsLeft--
        potionsUsed++
        val heal = (heroStats.maxHp * 0.45f).toInt().coerceAtLeast(35)
        heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
        spawnText("+$heal Elixir", playerX, playerY - 0.07f, EmeraldSage)
    }

    // 60fps deterministic action combat loop
    LaunchedEffect(session) {
        var lastNanos = withFrameNanos { it }
        while (!battleEnded) {
            val now = withFrameNanos { it }
            val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            val dtMs = (dtSec * 1000f).toLong()
            lastNanos = now

            attackCooldownMs = (attackCooldownMs - dtMs).coerceAtLeast(0L)
            dashCooldownMs = (dashCooldownMs - dtMs).coerceAtLeast(0L)
            invulnMs = (invulnMs - dtMs).coerceAtLeast(0L)
            skillCooldownMs = (skillCooldownMs - dtMs).coerceAtLeast(0L)
            companionCooldownMs = (companionCooldownMs - dtMs).coerceAtLeast(0L)
            slashEffectMs = (slashEffectMs - dtMs).coerceAtLeast(0L)

            // Hero movement
            val heroMoveSpeed = 0.28f + heroStats.spd * 0.004f
            if (moveDirX != 0f || moveDirY != 0f) {
                playerX = (playerX + moveDirX * heroMoveSpeed * dtSec).coerceIn(0.08f, 0.92f)
                playerY = (playerY + moveDirY * heroMoveSpeed * dtSec).coerceIn(0.10f, 0.90f)
                facingAngle = atan2(moveDirY, moveDirX)
            }

            // Enemy AI state machine: pursue -> windup telegraph -> strike
            if (enemyWindupMs > 0L) {
                enemyWindupMs = (enemyWindupMs - dtMs).coerceAtLeast(0L)
                if (enemyWindupMs == 0L) {
                    val distToTelegraph = hypot(playerX - telegraphX, playerY - telegraphY)
                    if (distToTelegraph <= 0.19f && invulnMs <= 0L) {
                        val dmg = (session.foeAtk - heroStats.def / 3).coerceAtLeast(7)
                        heroHp = (heroHp - dmg).coerceAtLeast(0)
                        spawnText("-$dmg", playerX, playerY - 0.06f, EmberCoral)
                    } else if (distToTelegraph <= 0.19f && invulnMs > 0L) {
                        spawnText("DODGED!", playerX, playerY - 0.06f, AetherCyan)
                    }
                    enemyCooldownMs = session.foeAttackIntervalMs
                }
            } else {
                enemyCooldownMs = (enemyCooldownMs - dtMs).coerceAtLeast(0L)
                val dx = playerX - enemyX
                val dy = playerY - enemyY
                val dist = hypot(dx, dy).coerceAtLeast(0.001f)
                val foeSpeedNorm = session.foeSpeed / 700f
                if (dist > 0.13f) {
                    enemyX = (enemyX + (dx / dist) * foeSpeedNorm * dtSec).coerceIn(0.08f, 0.92f)
                    enemyY = (enemyY + (dy / dist) * foeSpeedNorm * dtSec).coerceIn(0.10f, 0.90f)
                }
                if (enemyCooldownMs == 0L && dist <= 0.34f) {
                    enemyWindupMs = 750L
                    telegraphX = playerX
                    telegraphY = playerY
                }
            }

            // Projectiles
            val survivingProjectiles = mutableListOf<Projectile>()
            projectiles.forEach { proj ->
                val nx = proj.xNorm + proj.vx * dtSec
                val ny = proj.yNorm + proj.vy * dtSec
                if (nx in 0.02f..0.98f && ny in 0.02f..0.98f) {
                    if (proj.fromPlayer && hypot(nx - enemyX, ny - enemyY) <= 0.09f) {
                        enemyHp = (enemyHp - proj.damage).coerceAtLeast(0)
                        spawnText("-${proj.damage}", enemyX, enemyY - 0.06f, proj.color)
                    } else {
                        survivingProjectiles.add(proj.copy(xNorm = nx, yNorm = ny))
                    }
                }
            }
            projectiles = survivingProjectiles

            floatingTexts = floatingTexts.mapNotNull { ft ->
                val nextTtl = ft.ttlSec - dtSec
                if (nextTtl > 0f) ft.copy(yNorm = ft.yNorm - 0.06f * dtSec, ttlSec = nextTtl) else null
            }

            if (enemyHp <= 0 || heroHp <= 0) {
                battleEnded = true
                onCombatFinished(enemyHp <= 0, heroHp, heroStats.maxHp, potionsUsed)
            }
        }
    }

    Scaffold(containerColor = ObsidianBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Combat Header & HP Bars
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.foeName, style = MaterialTheme.typography.titleMedium, color = EmberCoral)
                            Text("${session.foeTitle} • ${session.tacticsHint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                        IconButton(onClick = onCancelRetreat) {
                            Icon(Icons.Rounded.Close, contentDescription = "Retreat")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hero HP $heroHp/${heroStats.maxHp}", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            LinearProgressIndicator(
                                progress = { (heroHp.toFloat() / heroStats.maxHp).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = EmeraldSage,
                                trackColor = ObsidianSurfaceHigh
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Foe HP $enemyHp/${session.foeMaxHp}", style = MaterialTheme.typography.labelSmall, color = EmberCoral)
                            LinearProgressIndicator(
                                progress = { (enemyHp.toFloat() / session.foeMaxHp).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = EmberCoral,
                                trackColor = ObsidianSurfaceHigh
                            )
                        }
                    }
                }
            }

            // Real-Time Action Arena Canvas
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.radialGradient(listOf(Color(0xFF202840), ObsidianBg)))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Arena ring markings
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.22f),
                        radius = minOf(size.width, size.height) * 0.42f,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 3f)
                    )

                    // Enemy telegraphed attack ring
                    if (enemyWindupMs > 0L) {
                        val progress = 1f - (enemyWindupMs / 750f)
                        val tCenter = Offset(telegraphX * size.width, telegraphY * size.height)
                        val maxR = minOf(size.width, size.height) * 0.19f
                        drawCircle(
                            color = EmberCoral.copy(alpha = 0.22f),
                            radius = maxR,
                            center = tCenter
                        )
                        drawCircle(
                            color = EmberCoral,
                            radius = maxR * progress,
                            center = tCenter,
                            style = Stroke(width = 4f)
                        )
                    }

                    // Slash arc
                    if (slashEffectMs > 0L) {
                        val pCenter = Offset(playerX * size.width, playerY * size.height)
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.45f),
                            radius = minOf(size.width, size.height) * 0.18f,
                            center = pCenter,
                            style = Stroke(width = 6f)
                        )
                    }

                    // Projectiles
                    projectiles.forEach { proj ->
                        drawCircle(
                            color = proj.color,
                            radius = 9.dp.toPx(),
                            center = Offset(proj.xNorm * size.width, proj.yNorm * size.height)
                        )
                    }

                    // Companion spirit orb trailing hero
                    if (activeCreature != null) {
                        drawCircle(
                            color = EmeraldSage,
                            radius = 10.dp.toPx(),
                            center = Offset((playerX - 0.06f) * size.width, (playerY + 0.05f) * size.height)
                        )
                    }

                    // Enemy token
                    val eCenter = Offset(enemyX * size.width, enemyY * size.height)
                    drawCircle(color = EmberCoral, radius = 22.dp.toPx(), center = eCenter)
                    drawCircle(color = ObsidianBg, radius = 14.dp.toPx(), center = eCenter, style = Stroke(width = 3f))

                    // Hero token
                    val pCenter = Offset(playerX * size.width, playerY * size.height)
                    drawCircle(
                        color = if (invulnMs > 0L) AetherCyan else GuildGold,
                        radius = 20.dp.toPx(),
                        center = pCenter
                    )
                    drawCircle(
                        color = ObsidianBg,
                        radius = 12.dp.toPx(),
                        center = pCenter,
                        style = Stroke(width = 3f)
                    )
                }

                // Floating damage / dodge tags
                floatingTexts.forEach { ft ->
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(
                                start = (maxWidth * ft.xNorm).coerceIn(8.dp, maxWidth - 96.dp),
                                top = (maxHeight * ft.yNorm).coerceIn(8.dp, maxHeight - 40.dp)
                            )
                    ) {
                        Text(
                            text = ft.text,
                            style = MaterialTheme.typography.labelSmall,
                            color = ft.color,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Bottom Action RPG Controls (Virtual Joystick + Skill Buttons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Virtual Thumbstick
                var stickOffset by remember { mutableStateOf(Offset.Zero) }
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurface)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    stickOffset = Offset.Zero
                                    moveDirX = 0f
                                    moveDirY = 0f
                                },
                                onDragCancel = {
                                    stickOffset = Offset.Zero
                                    moveDirX = 0f
                                    moveDirY = 0f
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                val nx = (stickOffset.x + dragAmount.x).coerceIn(-42f, 42f)
                                val ny = (stickOffset.y + dragAmount.y).coerceIn(-42f, 42f)
                                stickOffset = Offset(nx, ny)
                                moveDirX = nx / 42f
                                moveDirY = ny / 42f
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(color = ObsidianOutline, style = Stroke(width = 3f))
                        drawCircle(
                            color = AetherCyan,
                            radius = 20.dp.toPx(),
                            center = Offset(size.width / 2f + stickOffset.x, size.height / 2f + stickOffset.y)
                        )
                    }
                }

                // Combat Buttons Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = ::usePotion,
                            enabled = potionsLeft > 0,
                            modifier = Modifier.height(48.dp).testTag("combat_potion_button")
                        ) {
                            Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Elixir ($potionsLeft)", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = ::performCompanionAssist,
                            enabled = activeCreature != null && companionCooldownMs == 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                            modifier = Modifier.height(48.dp).testTag("combat_companion_button")
                        ) {
                            Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (companionCooldownMs > 0) "${(companionCooldownMs / 1000) + 1}s" else "Beast")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = ::performDodgeDash,
                            enabled = dashCooldownMs == 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                            modifier = Modifier.height(48.dp).testTag("combat_dash_button")
                        ) {
                            Icon(Icons.Rounded.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (dashCooldownMs > 0) "${(dashCooldownMs / 1000) + 1}s" else "Dash")
                        }
                        Button(
                            onClick = ::performSphereSkill,
                            enabled = skillCooldownMs == 0L,
                            colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                            modifier = Modifier.height(48.dp).testTag("combat_skill_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (skillCooldownMs > 0) "${(skillCooldownMs / 1000) + 1}s" else "Skill")
                        }
                        Button(
                            onClick = ::performBasicAttack,
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier.height(48.dp).testTag("combat_strike_button")
                        ) {
                            Icon(Icons.Rounded.FlashOn, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Strike")
                        }
                    }
                }
            }
        }
    }
}
