package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectKind
import com.example.model.AetherCreature
import com.example.model.BossPhaseMechanic
import com.example.model.DungeonFloorModifier
import com.example.model.FinisherAuraStyle
import com.example.model.GearPerkId
import com.example.model.GuildRank
import com.example.model.HeroClass
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.SphereGridCatalog
import com.example.ui.components.HeroPortraitAvatarFromDna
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
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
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

private enum class FinisherPhase {
    NONE,
    VICTORY_CINEMATIC,
    DEFEAT_CINEMATIC
}

@Composable
fun ActionCombatOverlay(
    session: ActiveCombatSession,
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    equippedPerk: GearPerkId? = null,
    guildRank: GuildRank = GuildRank.INITIATE,
    auraStyle: FinisherAuraStyle = FinisherAuraStyle.HERO_DEFAULT,
    onPlaySfx: (SoundEffectKind) -> Unit = {},
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    onCancelRetreat: () -> Unit,
    onCombatFinished: (victory: Boolean, remainingHp: Int, maxHp: Int, potionsUsed: Int) -> Unit
) {
    BackHandler(onBack = onCancelRetreat)

    val heroStats = remember(hero, activeCreature, equippedPerk, guildRank) {
        SphereGridCatalog.computeStats(hero, activeCreature, equippedPerk, guildRank)
    }
    val heroClass = hero.heroClassEnum()
    val baseDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        HeroIdentityCatalog.resolveDna(hero)
    }
    val heroDna = remember(baseDna, auraStyle) {
        if (auraStyle.primaryColor != null && auraStyle.secondaryColor != null) {
            baseDna.copy(
                primaryAccent = auraStyle.primaryColor,
                secondaryAccent = auraStyle.secondaryColor
            )
        } else baseDna
    }

    val dungeonSession = session as? ActiveCombatSession.DungeonBattle
    val floorModifier = dungeonSession?.floorModifier ?: DungeonFloorModifier.NONE
    val bossMechanic = dungeonSession?.bossMechanic ?: BossPhaseMechanic.NONE
    val effectiveCooldownScale = (heroStats.cooldownScale * floorModifier.cooldownScale).coerceIn(0.50f, 1.0f)
    val initialHp = dungeonSession?.initialHeroHp?.takeIf { it > 0 }?.coerceIn(1, heroStats.maxHp) ?: heroStats.maxHp

    var playerX by remember { mutableFloatStateOf(0.25f) }
    var playerY by remember { mutableFloatStateOf(0.55f) }
    var moveDirX by remember { mutableFloatStateOf(0f) }
    var moveDirY by remember { mutableFloatStateOf(0f) }
    var facingAngle by remember { mutableFloatStateOf(0f) }

    var enemyX by remember { mutableFloatStateOf(0.75f) }
    var enemyY by remember { mutableFloatStateOf(0.45f) }

    var heroHp by remember { mutableIntStateOf(initialHp) }
    var enemyHp by remember { mutableIntStateOf(session.foeMaxHp) }
    var potionsLeft by remember { mutableIntStateOf(hero.potionsCount.toInt()) }
    var potionsUsed by remember { mutableIntStateOf(0) }

    var attackCooldownMs by remember { mutableLongStateOf(0L) }
    var dashCooldownMs by remember { mutableLongStateOf(0L) }
    var invulnMs by remember { mutableLongStateOf(0L) }
    var skillCooldownMs by remember { mutableLongStateOf(0L) }
    var companionCooldownMs by remember { mutableLongStateOf(0L) }
    var slashEffectMs by remember { mutableLongStateOf(0L) }

    // Gear Perk combat timers
    var emberBurnMs by remember { mutableLongStateOf(0L) }
    var burnTickAccumulatorMs by remember { mutableLongStateOf(0L) }
    var regenAccumulatorMs by remember { mutableLongStateOf(0L) }

    // Fair telegraphed enemy attack state machine + Boss Phase II Mechanics
    var enemyCooldownMs by remember { mutableLongStateOf(900L) }
    var enemyWindupMs by remember { mutableLongStateOf(0L) }
    var telegraphX by remember { mutableFloatStateOf(0.75f) }
    var telegraphY by remember { mutableFloatStateOf(0.45f) }
    var phaseTwoTriggered by remember { mutableStateOf(false) }
    var bossShieldHp by remember { mutableIntStateOf(0) }
    var totemActive by remember { mutableStateOf(false) }
    var totemHp by remember { mutableIntStateOf(0) }
    var totemX by remember { mutableFloatStateOf(0.50f) }
    var totemY by remember { mutableFloatStateOf(0.28f) }
    var totemHealTimerMs by remember { mutableLongStateOf(2400L) }
    var radialNovaTimerMs by remember { mutableLongStateOf(2800L) }

    var projectiles by remember { mutableStateOf(listOf<Projectile>()) }
    var floatingTexts by remember { mutableStateOf(listOf<FloatingHitText>()) }
    var battleEnded by remember { mutableStateOf(false) }

    // Victory Finisher & Defeat Sequence state
    var finisherPhase by remember { mutableStateOf(FinisherPhase.NONE) }
    var finisherProgress by remember { mutableFloatStateOf(0f) }
    var finisherReadyToContinue by remember { mutableStateOf(false) }
    var finisherCompletedDispatched by remember { mutableStateOf(false) }

    fun dispatchCombatResult(victory: Boolean) {
        if (!finisherCompletedDispatched) {
            finisherCompletedDispatched = true
            onCombatFinished(victory, heroHp, heroStats.maxHp, potionsUsed)
        }
    }

    fun spawnText(text: String, x: Float, y: Float, color: Color) {
        val maxTexts = if (lowGraphicsMode) 4 else 10
        floatingTexts = (floatingTexts + FloatingHitText(text, x, y, color, 0.72f)).takeLast(maxTexts)
    }

    fun applyHeroDamageToFoe(rawDamage: Int, isSkillOrBeast: Boolean, color: Color, labelPrefix: String = "-") {
        var finalDamage = (rawDamage * floorModifier.playerDamageMultiplier).roundToInt().coerceAtLeast(6)
        if (bossShieldHp > 0) {
            if (isSkillOrBeast) {
                val shieldBurst = (finalDamage * 2.2f).roundToInt().coerceAtLeast(18)
                bossShieldHp = (bossShieldHp - shieldBurst).coerceAtLeast(0)
                spawnText("WARD -$shieldBurst", enemyX, enemyY - 0.11f, AetherCyan)
                if (bossShieldHp == 0) {
                    val stagger = (finalDamage * 0.65f).roundToInt().coerceAtLeast(15)
                    enemyHp = (enemyHp - stagger).coerceAtLeast(0)
                    enemyCooldownMs = 1900L
                    enemyWindupMs = 0L
                    spawnText("SHIELD SHATTER! -$stagger", enemyX, enemyY - 0.14f, GuildGold)
                }
            } else {
                val reduced = (finalDamage * 0.45f).roundToInt().coerceAtLeast(4)
                bossShieldHp = (bossShieldHp - reduced / 2).coerceAtLeast(0)
                enemyHp = (enemyHp - reduced).coerceAtLeast(0)
                spawnText("WARDED -$reduced", enemyX, enemyY - 0.06f, AetherCyan)
            }
        } else {
            enemyHp = (enemyHp - finalDamage).coerceAtLeast(0)
            spawnText("$labelPrefix$finalDamage", enemyX, enemyY - 0.06f, color)
        }
        if (heroStats.lifestealOnHitPct > 0f && heroHp > 0) {
            val heal = (heroStats.maxHp * heroStats.lifestealOnHitPct).roundToInt().coerceAtLeast(2)
            heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
        }
        if (heroStats.emberBurnDamageBonus > 0) {
            emberBurnMs = 4000L
        }
    }

    fun hitTotemIfNear(x: Float, y: Float, dmg: Int): Boolean {
        if (!totemActive || totemHp <= 0) return false
        if (hypot(totemX - x, totemY - y) <= 0.24f) {
            totemHp = (totemHp - dmg).coerceAtLeast(0)
            spawnText("TOTEM -$dmg", totemX, totemY - 0.06f, GuildGold)
            if (totemHp == 0) {
                totemActive = false
                spawnText("OBELISK DESTROYED!", totemX, totemY - 0.10f, EmeraldSage)
            }
            return true
        }
        return false
    }

    fun performBasicAttack() {
        if (attackCooldownMs > 0L || battleEnded) return
        attackCooldownMs = 360L
        slashEffectMs = 180L
        onPlaySfx(SoundEffectKind.HIT)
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
                color = heroDna.primaryAccent
            )
        } else {
            val dmg = (rawDmg - session.foeDef / 3).coerceAtLeast(10)
            if (hitTotemIfNear(playerX, playerY, dmg)) {
                return
            }
            val dist = hypot(enemyX - playerX, enemyY - playerY)
            if (dist <= 0.24f) {
                applyHeroDamageToFoe(dmg, isSkillOrBeast = false, color = GuildGold)
            } else {
                spawnText("Whiff!", playerX, playerY - 0.06f, Color.LightGray)
            }
        }
    }

    fun performDodgeDash() {
        if (dashCooldownMs > 0L || battleEnded) return
        dashCooldownMs = (1100L * effectiveCooldownScale).toLong().coerceAtLeast(450L)
        invulnMs = 420L
        onPlaySfx(SoundEffectKind.DASH)
        val dx = if (moveDirX != 0f || moveDirY != 0f) moveDirX else cos(facingAngle)
        val dy = if (moveDirX != 0f || moveDirY != 0f) moveDirY else sin(facingAngle)
        val len = hypot(dx, dy).coerceAtLeast(0.01f)
        playerX = (playerX + (dx / len) * 0.17f).coerceIn(0.08f, 0.92f)
        playerY = (playerY + (dy / len) * 0.17f).coerceIn(0.10f, 0.90f)
        spawnText("DASH!", playerX, playerY - 0.07f, AetherCyan)

        if (heroStats.dashShockwaveMultiplier > 0f) {
            val shockDmg = ((heroStats.atk + heroStats.mag) * 0.55f * heroStats.dashShockwaveMultiplier).roundToInt().coerceAtLeast(12)
            hitTotemIfNear(playerX, playerY, shockDmg)
            if (hypot(enemyX - playerX, enemyY - playerY) <= 0.28f) {
                applyHeroDamageToFoe(shockDmg, isSkillOrBeast = false, color = AetherCyan, labelPrefix = "ZAP -")
            }
        }
    }

    fun performSphereSkill() {
        if (skillCooldownMs > 0L || battleEnded) return
        skillCooldownMs = (3400L * effectiveCooldownScale).toLong().coerceAtLeast(1350L)
        onPlaySfx(SoundEffectKind.SKILL)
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
        hitTotemIfNear(playerX, playerY, power)
        if (dist <= 0.42f || heroClass == HeroClass.CHRONOMANCER) {
            applyHeroDamageToFoe(power, isSkillOrBeast = true, color = AmethystArcane, labelPrefix = "$skillName -")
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
        companionCooldownMs = (4500L * effectiveCooldownScale).toLong().coerceAtLeast(1800L)
        onPlaySfx(SoundEffectKind.BEAST)
        val resonanceMult = (if (heroStats.hasBeastResonanceBoost) 1.4f else 1f) + heroStats.beastAssistMultiplierBonus
        val dmg = ((activeCreature.baseAtk + activeCreature.bond / 3) * 1.4f * resonanceMult).toInt().coerceAtLeast(18)
        applyHeroDamageToFoe(dmg, isSkillOrBeast = true, color = EmeraldSage, labelPrefix = "${activeCreature.customName} -")
        val healPct = 0.10f + heroStats.beastAssistHealBonus
        val heal = (heroStats.maxHp * healPct).toInt().coerceAtLeast(10)
        heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
    }

    fun usePotion() {
        if (potionsLeft <= 0 || heroHp >= heroStats.maxHp || battleEnded) return
        potionsLeft--
        potionsUsed++
        onPlaySfx(SoundEffectKind.ELIXIR)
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

            // Gear Perk: Periodic HP Regen & Ember Burn DoT
            if (heroStats.periodicRegenPct > 0f && heroHp > 0 && heroHp < heroStats.maxHp) {
                regenAccumulatorMs += dtMs
                if (regenAccumulatorMs >= 4000L) {
                    regenAccumulatorMs = 0L
                    val heal = (heroStats.maxHp * heroStats.periodicRegenPct).roundToInt().coerceAtLeast(4)
                    heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
                    spawnText("+$heal Ward", playerX, playerY - 0.06f, EmeraldSage)
                }
            }
            if (emberBurnMs > 0L && heroStats.emberBurnDamageBonus > 0 && enemyHp > 0) {
                emberBurnMs = (emberBurnMs - dtMs).coerceAtLeast(0L)
                burnTickAccumulatorMs += dtMs
                if (burnTickAccumulatorMs >= 1000L) {
                    burnTickAccumulatorMs = 0L
                    enemyHp = (enemyHp - heroStats.emberBurnDamageBonus).coerceAtLeast(0)
                    spawnText("-${heroStats.emberBurnDamageBonus} Burn", enemyX, enemyY - 0.10f, EmberCoral)
                }
            }

            // Boss Phase II activation threshold
            if (bossMechanic != BossPhaseMechanic.NONE && !phaseTwoTriggered && enemyHp in 1..(session.foeMaxHp * 0.58f).roundToInt()) {
                phaseTwoTriggered = true
                spawnText("PHASE II: ${bossMechanic.label}!", enemyX, enemyY - 0.14f, AmethystArcane)
                when (bossMechanic) {
                    BossPhaseMechanic.ELEMENTAL_BARRIER -> {
                        bossShieldHp = (session.foeMaxHp * 0.26f).roundToInt().coerceAtLeast(35)
                    }
                    BossPhaseMechanic.SUMMON_TOTEM -> {
                        totemActive = true
                        totemHp = (session.foeMaxHp * 0.24f).roundToInt().coerceAtLeast(30)
                        totemX = if (enemyX > 0.5f) 0.28f else 0.72f
                        totemY = 0.26f
                        totemHealTimerMs = 2400L
                    }
                    BossPhaseMechanic.RADIAL_SHOCKWAVE -> {
                        radialNovaTimerMs = 1400L
                    }
                    BossPhaseMechanic.NONE -> {}
                }
            }

            // Boss Phase II ongoing behavior
            if (phaseTwoTriggered && enemyHp > 0) {
                if (bossMechanic == BossPhaseMechanic.SUMMON_TOTEM && totemActive) {
                    totemHealTimerMs -= dtMs
                    if (totemHealTimerMs <= 0L) {
                        totemHealTimerMs = 2500L
                        val mend = (session.foeMaxHp * 0.04f).roundToInt().coerceAtLeast(8)
                        enemyHp = (enemyHp + mend).coerceAtMost(session.foeMaxHp)
                        spawnText("+$mend Obelisk", enemyX, enemyY - 0.10f, EmeraldSage)
                    }
                } else if (bossMechanic == BossPhaseMechanic.RADIAL_SHOCKWAVE) {
                    radialNovaTimerMs -= dtMs
                    if (radialNovaTimerMs <= 0L) {
                        radialNovaTimerMs = 3100L
                        val boltCount = if (lowGraphicsMode) 4 else 6
                        val novaBolts = (0 until boltCount).map { idx ->
                            val ang = (idx * (2.0 * PI / boltCount)).toFloat()
                            Projectile(
                                xNorm = enemyX,
                                yNorm = enemyY,
                                vx = cos(ang) * 0.52f,
                                vy = sin(ang) * 0.52f,
                                fromPlayer = false,
                                damage = (session.foeAtk * 0.75f).roundToInt().coerceAtLeast(6),
                                color = AmethystArcane
                            )
                        }
                        projectiles = projectiles + novaBolts
                        spawnText("NOVA!", enemyX, enemyY - 0.10f, AmethystArcane)
                    }
                }
            }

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
                val foeSpeedNorm = (session.foeSpeed * floorModifier.foeSpeedMultiplier) / 700f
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

            // Projectiles (player & boss Phase II bolts)
            val survivingProjectiles = mutableListOf<Projectile>()
            projectiles.forEach { proj ->
                val nx = proj.xNorm + proj.vx * dtSec
                val ny = proj.yNorm + proj.vy * dtSec
                if (nx in 0.02f..0.98f && ny in 0.02f..0.98f) {
                    if (proj.fromPlayer && totemActive && hypot(nx - totemX, ny - totemY) <= 0.09f) {
                        hitTotemIfNear(totemX, totemY, proj.damage)
                    } else if (proj.fromPlayer && hypot(nx - enemyX, ny - enemyY) <= 0.09f) {
                        applyHeroDamageToFoe(proj.damage, isSkillOrBeast = proj.color == AmethystArcane, color = proj.color)
                    } else if (!proj.fromPlayer && hypot(nx - playerX, ny - playerY) <= 0.08f) {
                        if (invulnMs <= 0L) {
                            val dmg = (proj.damage - heroStats.def / 4).coerceAtLeast(5)
                            heroHp = (heroHp - dmg).coerceAtLeast(0)
                            spawnText("-$dmg", playerX, playerY - 0.06f, EmberCoral)
                        } else {
                            spawnText("GRAZE!", playerX, playerY - 0.06f, AetherCyan)
                        }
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
                val won = enemyHp <= 0
                onPlaySfx(if (won) SoundEffectKind.FINISHER else SoundEffectKind.DEFEAT)
                finisherPhase = if (won) FinisherPhase.VICTORY_CINEMATIC else FinisherPhase.DEFEAT_CINEMATIC
            }
        }
    }

    // Victory Finisher / Defeat Cinematic timeline (never skipped by lingering combat taps; works cleanly in Lite Mode too)
    LaunchedEffect(finisherPhase) {
        if (finisherPhase == FinisherPhase.NONE) return@LaunchedEffect
        val isVictory = finisherPhase == FinisherPhase.VICTORY_CINEMATIC
        finisherReadyToContinue = false

        if (!animationsEnabled) {
            // Lite Mode: 2 clean low-overhead freeze frames so finisher still displays clearly without heavy GPU animation
            finisherProgress = 0.25f
            delay(450L)
            finisherProgress = 0.78f
            delay(750L)
            finisherProgress = 1f
            finisherReadyToContinue = true
            delay(2600L)
            dispatchCombatResult(isVictory)
            return@LaunchedEffect
        }

        val totalMs = if (isVictory) 2100L else 1850L
        val startNanos = withFrameNanos { it }
        while (!finisherCompletedDispatched) {
            val now = withFrameNanos { it }
            val elapsedMs = (now - startNanos) / 1_000_000L
            finisherProgress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            if (elapsedMs >= totalMs) {
                finisherReadyToContinue = true
                delay(2600L)
                dispatchCombatResult(isVictory)
                break
            }
        }
    }

    val shakeOffset = remember(finisherPhase, finisherProgress, animationsEnabled) {
        if (animationsEnabled && finisherPhase == FinisherPhase.DEFEAT_CINEMATIC && finisherProgress < 0.55f) {
            val amp = (1f - finisherProgress / 0.55f) * 14f
            IntOffset(
                x = (sin(finisherProgress * 45f) * amp).roundToInt(),
                y = (cos(finisherProgress * 37f) * amp * 0.6f).roundToInt()
            )
        } else if (animationsEnabled && finisherPhase == FinisherPhase.VICTORY_CINEMATIC && finisherProgress in 0.28f..0.62f) {
            val amp = 9f
            IntOffset(
                x = (sin(finisherProgress * 60f) * amp).roundToInt(),
                y = (cos(finisherProgress * 52f) * amp * 0.5f).roundToInt()
            )
        } else {
            IntOffset.Zero
        }
    }

    Scaffold(containerColor = ObsidianBg) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .offset { shakeOffset }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Combat Header & HP Bars + Custom Hero Portrait
                Surface(
                    color = ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroPortraitAvatarFromDna(
                                dna = heroDna,
                                size = 46.dp,
                                lowGraphicsMode = lowGraphicsMode,
                                showBadges = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.foeName, style = MaterialTheme.typography.titleMedium, color = EmberCoral)
                                Text(
                                    "${session.foeTitle} • ${session.tacticsHint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            IconButton(onClick = onCancelRetreat) {
                                Icon(Icons.Rounded.Close, contentDescription = "Retreat")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${hero.heroName} HP $heroHp/${heroStats.maxHp}", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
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

                        if (floorModifier != DungeonFloorModifier.NONE || phaseTwoTriggered || equippedPerk != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (floorModifier != DungeonFloorModifier.NONE) {
                                    Text(
                                        text = "Mod: ${floorModifier.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                                if (equippedPerk != null) {
                                    Text(
                                        text = "• ${equippedPerk.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GuildGold
                                    )
                                }
                                if (phaseTwoTriggered) {
                                    Text(
                                        text = "• PHASE II: ${bossMechanic.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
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
                        .background(
                            if (lowGraphicsMode) {
                                Brush.verticalGradient(listOf(ObsidianSurface, ObsidianBg))
                            } else {
                                Brush.radialGradient(listOf(Color(0xFF202840), ObsidianBg))
                            }
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Arena ring markings
                        drawCircle(
                            color = heroDna.primaryAccent.copy(alpha = 0.22f),
                            radius = minOf(size.width, size.height) * 0.42f,
                            center = Offset(size.width / 2f, size.height / 2f),
                            style = Stroke(width = 3f)
                        )

                        // Enemy telegraphed attack ring
                        if (enemyWindupMs > 0L && finisherPhase == FinisherPhase.NONE) {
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
                                color = heroDna.primaryAccent.copy(alpha = 0.48f),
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

                        val lungeP = if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC) {
                            (finisherProgress / 0.28f).coerceIn(0f, 1f)
                        } else 0f
                        val enemyLungeP = if (finisherPhase == FinisherPhase.DEFEAT_CINEMATIC) {
                            (finisherProgress / 0.30f).coerceIn(0f, 1f)
                        } else 0f

                        val drawPlayerX = playerX + (enemyX - 0.14f - playerX) * lungeP
                        val drawPlayerY = playerY + (enemyY - playerY) * lungeP
                        val drawEnemyX = enemyX + (playerX + 0.14f - enemyX) * enemyLungeP
                        val drawEnemyY = enemyY + (playerY - enemyY) * enemyLungeP

                        val eCenter = Offset(drawEnemyX * size.width, drawEnemyY * size.height)
                        val pCenter = Offset(drawPlayerX * size.width, drawPlayerY * size.height)

                        // Finisher dramatic dark backdrop inside arena only
                        if (finisherPhase != FinisherPhase.NONE) {
                            drawRect(
                                color = if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC) {
                                    Color(0xFF090D18).copy(alpha = 0.45f)
                                } else {
                                    Color(0xFF2B0609).copy(alpha = 0.52f)
                                }
                            )
                            // Energy tether / surge trail between hero and target
                            if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC) {
                                drawLine(
                                    color = heroDna.primaryAccent.copy(alpha = 0.72f),
                                    start = Offset(playerX * size.width, playerY * size.height),
                                    end = pCenter,
                                    strokeWidth = 10f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Boss Phase II Summoned Mending Obelisk
                        if (totemActive && totemHp > 0 && finisherPhase == FinisherPhase.NONE) {
                            val totCenter = Offset(totemX * size.width, totemY * size.height)
                            drawCircle(
                                color = EmeraldSage.copy(alpha = 0.25f),
                                radius = 28.dp.toPx(),
                                center = totCenter
                            )
                            drawCircle(
                                color = EmeraldSage,
                                radius = 14.dp.toPx(),
                                center = totCenter,
                                style = Stroke(width = 4f)
                            )
                            drawLine(
                                color = GuildGold.copy(alpha = 0.45f),
                                start = totCenter,
                                end = Offset(enemyX * size.width, enemyY * size.height),
                                strokeWidth = 4f
                            )
                        }

                        // Enemy token (shatters into light shards during Victory Finisher!)
                        if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC && finisherProgress > 0.32f) {
                            val shatterP = ((finisherProgress - 0.32f) / 0.68f).coerceIn(0f, 1f)
                            val shardCount = if (lowGraphicsMode) 4 else 8
                            for (i in 0 until shardCount) {
                                val ang = (i * (2.0 * PI / shardCount)).toFloat() + shatterP * 1.4f
                                val dist = shatterP * minOf(size.width, size.height) * 0.30f
                                val sx = eCenter.x + cos(ang) * dist
                                val sy = eCenter.y + sin(ang) * dist
                                drawCircle(
                                    color = heroDna.primaryAccent.copy(alpha = (1f - shatterP * 0.75f).coerceIn(0.15f, 1f)),
                                    radius = (13.dp.toPx() * (1f - shatterP * 0.5f)).coerceAtLeast(3f),
                                    center = Offset(sx, sy)
                                )
                            }
                        } else {
                            if (bossShieldHp > 0) {
                                drawCircle(
                                    color = AetherCyan.copy(alpha = 0.30f),
                                    radius = 33.dp.toPx(),
                                    center = eCenter
                                )
                                drawCircle(
                                    color = AetherCyan,
                                    radius = 33.dp.toPx(),
                                    center = eCenter,
                                    style = Stroke(width = 4f)
                                )
                            }
                            drawCircle(color = EmberCoral, radius = 22.dp.toPx(), center = eCenter)
                            drawCircle(color = ObsidianBg, radius = 14.dp.toPx(), center = eCenter, style = Stroke(width = 3f))
                        }

                        // Hero token (glows bright during Victory Finisher, cracks on Defeat)
                        val heroColor = when {
                            finisherPhase == FinisherPhase.DEFEAT_CINEMATIC -> EmberCoral.copy(alpha = 0.75f)
                            finisherPhase == FinisherPhase.VICTORY_CINEMATIC -> GuildGold
                            invulnMs > 0L -> AetherCyan
                            else -> heroDna.primaryAccent
                        }
                        if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC) {
                            drawCircle(
                                color = heroDna.primaryAccent.copy(alpha = 0.45f),
                                radius = 34.dp.toPx(),
                                center = pCenter,
                                style = Stroke(width = 5f)
                            )
                        }
                        drawCircle(color = heroColor, radius = 22.dp.toPx(), center = pCenter)
                        drawCircle(color = ObsidianBg, radius = 13.dp.toPx(), center = pCenter, style = Stroke(width = 3f))

                        // Class-specific Final Attack Animation on the Arena Canvas
                        if (finisherPhase == FinisherPhase.VICTORY_CINEMATIC) {
                            val burstP = ((finisherProgress - 0.20f) / 0.65f).coerceIn(0f, 1f)
                            if (burstP > 0f) {
                                val maxBlastR = minOf(size.width, size.height) * 0.42f * burstP
                                val alphaFade = (1f - burstP * 0.55f).coerceIn(0.15f, 1f)
                                drawCircle(
                                    color = heroDna.primaryAccent.copy(alpha = alphaFade),
                                    radius = maxBlastR,
                                    center = eCenter,
                                    style = Stroke(width = 10f * (1f - burstP * 0.5f))
                                )
                                when (heroClass) {
                                    HeroClass.AETHERBLADE -> {
                                        val slashLen = minOf(size.width, size.height) * 0.30f * burstP
                                        drawLine(
                                            color = GuildGold.copy(alpha = alphaFade),
                                            start = Offset(eCenter.x - slashLen, eCenter.y - slashLen),
                                            end = Offset(eCenter.x + slashLen, eCenter.y + slashLen),
                                            strokeWidth = 14f,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = heroDna.secondaryAccent.copy(alpha = alphaFade),
                                            start = Offset(eCenter.x + slashLen, eCenter.y - slashLen * 0.85f),
                                            end = Offset(eCenter.x - slashLen, eCenter.y + slashLen * 0.85f),
                                            strokeWidth = 12f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    HeroClass.CHRONOMANCER -> {
                                        drawCircle(
                                            color = AmethystArcane.copy(alpha = alphaFade),
                                            radius = maxBlastR * 0.65f,
                                            center = eCenter,
                                            style = Stroke(width = 7f)
                                        )
                                        if (!lowGraphicsMode) {
                                            for (spoke in 0 until 6) {
                                                val ang = (spoke * PI / 3.0 + burstP * 2.5).toFloat()
                                                drawLine(
                                                    color = AetherCyan.copy(alpha = alphaFade),
                                                    start = eCenter,
                                                    end = Offset(
                                                        eCenter.x + cos(ang) * maxBlastR,
                                                        eCenter.y + sin(ang) * maxBlastR
                                                    ),
                                                    strokeWidth = 5f,
                                                    cap = StrokeCap.Round
                                                )
                                            }
                                        }
                                    }
                                    HeroClass.VERDANT_WARDEN -> {
                                        for (leaf in 0 until (if (lowGraphicsMode) 4 else 8)) {
                                            val ang = (leaf * PI / 4.0 + burstP * 3.0).toFloat()
                                            drawLine(
                                                color = EmeraldSage.copy(alpha = alphaFade),
                                                start = Offset(
                                                    eCenter.x + cos(ang) * (maxBlastR * 0.25f),
                                                    eCenter.y + sin(ang) * (maxBlastR * 0.25f)
                                                ),
                                                end = Offset(
                                                    eCenter.x + cos(ang + 0.35f) * maxBlastR,
                                                    eCenter.y + sin(ang + 0.35f) * maxBlastR
                                                ),
                                                strokeWidth = 8f,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                    HeroClass.RUNESMITH -> {
                                        val hammerDrop = minOf(size.width, size.height) * 0.26f * (1f - burstP)
                                        val impact = Offset(eCenter.x, eCenter.y - hammerDrop)
                                        drawCircle(
                                            color = GuildGold.copy(alpha = alphaFade),
                                            radius = maxBlastR * 0.48f,
                                            center = impact
                                        )
                                        drawLine(
                                            color = EmberCoral.copy(alpha = alphaFade),
                                            start = Offset(eCenter.x - maxBlastR * 0.8f, eCenter.y),
                                            end = Offset(eCenter.x + maxBlastR * 0.8f, eCenter.y),
                                            strokeWidth = 10f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        } else if (finisherPhase == FinisherPhase.DEFEAT_CINEMATIC) {
                            // Defeat crimson shatter & fading aura around hero
                            val defP = finisherProgress.coerceIn(0f, 1f)
                            drawRect(color = Color(0xFF4A0A0A).copy(alpha = 0.42f * defP))
                            val r = minOf(size.width, size.height) * 0.24f * (0.5f + defP * 0.6f)
                            drawCircle(
                                color = EmberCoral.copy(alpha = (1f - defP * 0.4f)),
                                radius = r,
                                center = pCenter,
                                style = Stroke(width = 6f)
                            )
                            drawLine(
                                color = EmberCoral,
                                start = Offset(pCenter.x - 24f, pCenter.y - 24f),
                                end = Offset(pCenter.x + 24f, pCenter.y + 24f),
                                strokeWidth = 5f
                            )
                            drawLine(
                                color = EmberCoral,
                                start = Offset(pCenter.x + 24f, pCenter.y - 24f),
                                end = Offset(pCenter.x - 24f, pCenter.y + 24f),
                                strokeWidth = 5f
                            )
                        }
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
                                enabled = potionsLeft > 0 && !battleEnded,
                                modifier = Modifier.height(48.dp).testTag("combat_potion_button")
                            ) {
                                Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Elixir ($potionsLeft)", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = ::performCompanionAssist,
                                enabled = activeCreature != null && companionCooldownMs == 0L && !battleEnded,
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
                                enabled = dashCooldownMs == 0L && !battleEnded,
                                colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                modifier = Modifier.height(48.dp).testTag("combat_dash_button")
                            ) {
                                Icon(Icons.Rounded.DirectionsRun, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (dashCooldownMs > 0) "${(dashCooldownMs / 1000) + 1}s" else "Dash")
                            }
                            Button(
                                onClick = ::performSphereSkill,
                                enabled = skillCooldownMs == 0L && !battleEnded,
                                colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                modifier = Modifier.height(48.dp).testTag("combat_skill_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (skillCooldownMs > 0) "${(skillCooldownMs / 1000) + 1}s" else "Skill")
                            }
                            Button(
                                onClick = ::performBasicAttack,
                                enabled = !battleEnded,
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

            // Full-Battle Victory Finisher & Defeat Cut-In Banners (Top & Bottom strips leave center arena animation 100% visible!)
            if (finisherPhase != FinisherPhase.NONE) {
                val isVictory = finisherPhase == FinisherPhase.VICTORY_CINEMATIC
                val bannerScale = if (animationsEnabled) {
                    (0.88f + (finisherProgress.coerceAtMost(0.30f) / 0.30f) * 0.12f)
                } else 1f
                val bannerAlpha = if (animationsEnabled) {
                    (finisherProgress * 4.5f).coerceIn(0f, 1f)
                } else 1f

                // Top Cut-In Banner (over header bar)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag(if (isVictory) "battle_victory_finisher_overlay" else "battle_defeat_sequence_overlay")
                ) {
                    Surface(
                        color = ObsidianSurface.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isVictory) heroDna.primaryAccent else EmberCoral
                        ),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 460.dp)
                            .fillMaxWidth()
                            .scale(bannerScale)
                            .alpha(bannerAlpha)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HeroPortraitAvatarFromDna(
                                dna = heroDna,
                                size = 64.dp,
                                lowGraphicsMode = lowGraphicsMode,
                                showBadges = false,
                                modifier = Modifier.alpha(if (isVictory) 1f else 0.72f)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isVictory) "VICTORY FINISHER!" else "FALLEN IN BATTLE",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isVictory) GuildGold else EmberCoral
                                )
                                Text(
                                    text = "${hero.heroName} • ${heroDna.gender.displayName} ${heroDna.race.displayName} ${heroClass.displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isVictory) AetherCyan else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isVictory) {
                                        "Final Art: ${heroDna.signatureFinisherTitle} shatters ${session.foeName}!"
                                    } else {
                                        "${session.foeName} broke your guard — retreating to safety!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isVictory) GuildGold else EmberCoral
                                )
                            }
                        }
                    }

                    // Bottom Action Strip (appears over controls once the strike lands; prevents accidental skips from battle taps)
                    Surface(
                        color = ObsidianSurface.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, if (isVictory) EmeraldSage else EmberCoral),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 440.dp)
                            .fillMaxWidth()
                            .alpha(bannerAlpha)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (finisherReadyToContinue) {
                                    if (isVictory) "${session.foeName} vanquished!" else "Tactical retreat complete."
                                } else {
                                    if (isVictory) "Executing ${heroDna.signatureFinisherTitle}..." else "Shield shattered..."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isVictory) EmeraldSage else EmberCoral,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { dispatchCombatResult(isVictory) },
                                enabled = finisherReadyToContinue,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isVictory) GuildGold else EmberCoral,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("battle_finisher_continue_button")
                            ) {
                                Text(if (finisherReadyToContinue) "Continue" else "...")
                            }
                        }
                    }
                }
            }
        }
    }
}
