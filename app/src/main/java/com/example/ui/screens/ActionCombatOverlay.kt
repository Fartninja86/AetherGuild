package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectKind
import com.example.model.AetherCreature
import com.example.model.AetherMateria
import com.example.model.BattleAnimationStyle
import com.example.model.BossPhaseMechanic
import com.example.model.CultivationCatalog
import com.example.model.DungeonFloorModifier
import com.example.model.FfActionCombatEngine
import com.example.model.FfElement
import com.example.model.FfTrilogyCatalog
import com.example.model.FfTrilogyStore
import com.example.model.ProceduralSagaStore
import com.example.model.FinisherAuraStyle
import com.example.model.GearPerkId
import com.example.model.GuildRank
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.SphereGridCatalog
import com.example.model.StageRatingCatalog
import com.example.ui.components.SkillCapBadge
import com.example.ui.components.StageRatingBadge
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.viewmodel.ActiveCombatSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class BattleModeState {
    ACTIVE,
    TACTICAL_SKILLS,
    LIMIT_CINEMATIC,
    VICTORY,
    DEFEAT
}

private data class FloatingBattlePopup(
    val id: Long,
    val text: String,
    val xFraction: Float,
    val yFraction: Float,
    val color: Color,
    val isCrit: Boolean = false
)

/**
 * Final Fantasy-style Action RPG Battle System:
 * - Real-time ATB (2 segments) + Tactical Slow-Mo (14%) when browsing Magic / Abilities
 * - 3-Hit Combo Strike Chain building ATB, Limit Break & Stagger Pressure
 * - Active Parry / Dodge reflex windows against telegraphed enemy signature attacks
 * - Elemental Weaknesses, Libra/Scan Insight (including Malicious Arena Warrior reads), & Stagger Break (1.75x DMG)
 * - Class Limit Break Overdrives with cinematic cut-in banner & multi-hit flurry
 * - Instant Aether Beast Synergy Assist
 * - Android Lite-safe: switches smoothly from frame-synced rendering to gentle fixed ticks when animations are off
 */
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
    showTacticsHint: Boolean = true,
    onDismissTacticsHint: () -> Unit = {},
    onCancelRetreat: () -> Unit,
    onCombatFinished: (victory: Boolean, remainingHp: Int, maxHp: Int, potionsUsed: Int) -> Unit
) {
    val scope = rememberCoroutineScope()
    BackHandler(onBack = onCancelRetreat)

    val heroStats = remember(hero, activeCreature, equippedPerk, guildRank) {
        SphereGridCatalog.computeStats(hero, activeCreature, equippedPerk, guildRank)
    }
    val heroClass = hero.heroClassEnum()
    val activeAscension = remember(hero.unlockedNodeIds) {
        SphereGridCatalog.ascensionClassFor(hero)
    }
    val startRoll = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        StageRatingCatalog.resolveStartingStage(hero)
    }
    val baseDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        HeroIdentityCatalog.resolveDna(hero)
    }
    val heroDna = remember(baseDna, auraStyle) {
        if (auraStyle.primaryColor != null && auraStyle.secondaryColor != null) {
            baseDna.copy(
                primaryAccent = auraStyle.primaryColor,
                secondaryAccent = auraStyle.secondaryColor
            )
        } else {
            baseDna
        }
    }
    val learnedSkills = remember(hero, activeCreature) {
        SphereGridCatalog.buildBattleSkills(hero, activeCreature)
    }
    val limitSpec = remember(heroClass) { FfActionCombatEngine.limitBreakFor(heroClass) }

    val dungeonSession = session as? ActiveCombatSession.DungeonBattle
    val isArena = session is ActiveCombatSession.ArenaDuel
    val isBoss = dungeonSession?.isBoss == true ||
        (session as? ActiveCombatSession.TownBrawl)?.isStoryBoss == true
    val isTrainingDummy = (session as? ActiveCombatSession.TownBrawl)?.questId == "q_beginner_combat_test" ||
        session.foeName.contains("dummy", ignoreCase = true)
    val floorModifier = dungeonSession?.floorModifier ?: DungeonFloorModifier.NONE
    val bossMechanic = dungeonSession?.bossMechanic ?: BossPhaseMechanic.NONE
    val foeTactics = remember(session.foeName, isArena, isBoss, session.tacticsHint) {
        FfActionCombatEngine.resolveFoeTactics(session.foeName, isArena, isBoss, session.tacticsHint)
    }

    val context = LocalContext.current
    val trilogyLoadout = remember(hero.userId) { FfTrilogyStore(context, hero.userId).load() }
    val cultivationRealm = remember(hero.userId) {
        CultivationCatalog.realmForQi(ProceduralSagaStore(context, hero.userId).progress.value.cultivationQi)
    }
    val effectiveMaxHp = remember(heroStats.maxHp, trilogyLoadout, cultivationRealm) {
        ((heroStats.maxHp + cultivationRealm.bonusMaxHp) * trilogyLoadout.maxHpMultiplier())
            .roundToInt()
            .coerceAtLeast(heroStats.maxHp)
    }
    val effectiveAtk = remember(heroStats.atk, trilogyLoadout, cultivationRealm) {
        ((heroStats.atk + cultivationRealm.bonusAtk) * trilogyLoadout.atkMultiplier())
            .roundToInt()
            .coerceAtLeast(heroStats.atk)
    }
    val effectiveDef = remember(heroStats.def, cultivationRealm) {
        heroStats.def + cultivationRealm.bonusDef
    }

    val initialHp = dungeonSession?.initialHeroHp?.takeIf { it > 0 }?.coerceIn(1, effectiveMaxHp) ?: effectiveMaxHp
    val maxSp = remember(heroStats.mag, hero.level, trilogyLoadout) {
        ((36 + heroStats.mag * 2 + hero.level.toInt() * 3) * trilogyLoadout.maxMpMultiplier())
            .roundToInt()
            .coerceIn(36, 360)
    }

    // Core Action RPG state
    var heroHp by remember { mutableIntStateOf(initialHp) }
    var heroSp by remember { mutableIntStateOf(maxSp) }
    var foeHp by remember { mutableIntStateOf(session.foeMaxHp) }
    var potionsLeft by remember { mutableIntStateOf(hero.potionsCount.toInt().coerceAtLeast(0)) }
    var potionsUsed by remember { mutableIntStateOf(0) }
    var warpCooldownSec by remember { mutableFloatStateOf(0f) }

    // Real-time gauges
    var heroAtb by remember { mutableFloatStateOf(FfActionCombatEngine.ATB_BAR_COST) } // Start with 1 bar ready!
    var enemyAtb by remember { mutableFloatStateOf(18f) }
    var staggerGauge by remember { mutableFloatStateOf(0f) }
    var staggerRemainingSec by remember { mutableFloatStateOf(0f) }
    var limitGauge by remember { mutableFloatStateOf(0f) }

    // Action timings & combos
    var comboStep by remember { mutableIntStateOf(0) } // 0 -> next is 1
    var comboResetTimer by remember { mutableFloatStateOf(0f) }
    var strikeCooldownSec by remember { mutableFloatStateOf(0f) }
    var parryActiveSec by remember { mutableFloatStateOf(0f) }
    var parryCooldownSec by remember { mutableFloatStateOf(0f) }
    var beastCooldownSec by remember { mutableFloatStateOf(0f) }
    var telegraphRemainingSec by remember { mutableFloatStateOf(0f) }
    var isScanned by remember { mutableStateOf(false) }
    var showScanPanel by remember { mutableStateOf(false) }
    var phaseTwoTriggered by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    // Battle stats for FF Results Screen
    var maxComboHit by remember { mutableIntStateOf(0) }
    var liveComboCount by remember { mutableIntStateOf(0) }
    var perfectParries by remember { mutableIntStateOf(0) }
    var breaksTriggered by remember { mutableIntStateOf(0) }

    var mode by remember { mutableStateOf(BattleModeState.ACTIVE) }
    var showLimitBanner by remember { mutableStateOf(false) }
    var narration by remember {
        mutableStateOf(
            when {
                isTrainingDummy -> "Build ATB with combos, time PARRY during red warnings, and unleash Skills!"
                foeTactics.isMaliciousArenaWarrior -> "Malicious Challenger ${session.foeName} smirks! Tap SCAN to expose their dirty trick."
                isBoss -> "BOSS: ${session.foeName}! Exploit its weakness to trigger STAGGER BREAK."
                else -> "Engaged ${session.foeName}! Chain 3-hit combos to fill ATB & Limit!"
            }
        )
    }

    // Visual VFX state
    var timeSec by remember { mutableFloatStateOf(0f) }
    var activeVfxStyle by remember { mutableStateOf<BattleAnimationStyle?>(null) }
    var activeVfxProgress by remember { mutableFloatStateOf(0f) }
    var activeVfxColor by remember { mutableStateOf(GuildGold) }
    var heroLungeX by remember { mutableFloatStateOf(0f) }
    var companionLungeX by remember { mutableFloatStateOf(0f) }
    var foeLungeX by remember { mutableFloatStateOf(0f) }
    var heroHitFlash by remember { mutableStateOf(false) }
    var foeHitFlash by remember { mutableStateOf(false) }
    var screenShakePx by remember { mutableFloatStateOf(0f) }
    var popups by remember { mutableStateOf<List<FloatingBattlePopup>>(emptyList()) }
    var popupSeq by remember { mutableIntStateOf(0) }

    val displayedHeroHp by animateIntAsState(
        targetValue = heroHp,
        animationSpec = tween(durationMillis = if (animationsEnabled) 320 else 0),
        label = "ff_rolling_hp"
    )
    val displayedFoeHp by animateIntAsState(
        targetValue = foeHp,
        animationSpec = tween(durationMillis = if (animationsEnabled) 240 else 0),
        label = "ff_rolling_foe_hp"
    )

    val isStaggered = staggerRemainingSec > 0f
    val isTelegraphing = telegraphRemainingSec > 0f && !isStaggered && mode != BattleModeState.VICTORY && mode != BattleModeState.DEFEAT
    val atbBarsReady = FfActionCombatEngine.availableAtbBars(heroAtb)
    val limitReady = limitGauge >= FfActionCombatEngine.LIMIT_MAX

    fun pushPopup(text: String, xFrac: Float, yFrac: Float, color: Color, isCrit: Boolean = false) {
        popupSeq += 1
        val item = FloatingBattlePopup(
            id = popupSeq.toLong(),
            text = text,
            xFraction = xFrac,
            yFraction = yFrac,
            color = color,
            isCrit = isCrit
        )
        popups = (popups + item).takeLast(5)
        scope.launch {
            delay(if (animationsEnabled) 900L else 560L)
            popups = popups.filterNot { it.id == item.id }
        }
    }

    suspend fun playVfx(
        style: BattleAnimationStyle,
        color: Color,
        durationMs: Long,
        shakeStrength: Float = 0f,
        lungeTarget: String = "HERO"
    ) {
        if (!animationsEnabled) {
            if (lungeTarget == "FOE") heroHitFlash = true else if (lungeTarget == "HERO" || lungeTarget == "BEAST") foeHitFlash = true
            delay(110L)
            heroHitFlash = false
            foeHitFlash = false
            return
        }
        activeVfxStyle = style
        activeVfxColor = color
        val steps = if (lowGraphicsMode) 9 else 16
        val stepDelay = (durationMs / steps).coerceAtLeast(16L)
        for (i in 0..steps) {
            val p = i.toFloat() / steps.toFloat()
            activeVfxProgress = p
            val lungeArc = sin(p * Math.PI).toFloat()
            when (lungeTarget) {
                "HERO" -> heroLungeX = lungeArc * 42f
                "BEAST" -> companionLungeX = lungeArc * 50f
                "FOE" -> foeLungeX = lungeArc * 48f
            }
            if (i == steps / 2) {
                if (lungeTarget == "FOE") heroHitFlash = true
                else if (style != BattleAnimationStyle.HEAL_BLOOM && style != BattleAnimationStyle.GUARD_STANCE) foeHitFlash = true
                if (shakeStrength > 0f) {
                    screenShakePx = shakeStrength * (if (i % 2 == 0) 1f else -1f)
                }
            } else if (i > steps / 2 + 2) {
                heroHitFlash = false
                foeHitFlash = false
                screenShakePx *= 0.42f
            }
            delay(stepDelay)
        }
        activeVfxStyle = null
        activeVfxProgress = 0f
        heroLungeX = 0f
        companionLungeX = 0f
        foeLungeX = 0f
        heroHitFlash = false
        foeHitFlash = false
        screenShakePx = 0f
    }

    fun checkVictoryOrPhaseTwo() {
        if (foeHp <= 0 && mode != BattleModeState.VICTORY) {
            telegraphRemainingSec = 0f
            staggerRemainingSec = 0f
            onPlaySfx(SoundEffectKind.FINISHER)
            narration = "VICTORY! ${session.foeName} has fallen!"
            mode = BattleModeState.VICTORY
            return
        }
        if (isBoss && !phaseTwoTriggered && foeHp in 1..(session.foeMaxHp / 2)) {
            phaseTwoTriggered = true
            onPlaySfx(SoundEffectKind.SKILL)
            val mechLabel = if (bossMechanic != BossPhaseMechanic.NONE) bossMechanic.label else "Awakened Fury"
            narration = "PHASE II! ${session.foeName} unleashes $mechLabel!"
            pushPopup("PHASE II!", 0.65f, 0.24f, EmberCoral, isCrit = true)
        }
    }

    fun applyStaggerDamage(delta: Float) {
        val scaledDelta = delta * trilogyLoadout.staggerMultiplier()
        val update = FfActionCombatEngine.advanceStagger(staggerGauge, scaledDelta, isStaggered)
        staggerGauge = update.newValue
        if (update.triggeredBreak) {
            staggerRemainingSec = FfActionCombatEngine.STAGGER_DURATION_SEC
            telegraphRemainingSec = 0f
            breaksTriggered += 1
            limitGauge = (limitGauge + trilogyLoadout.limitGainForWeaknessOrBreak(14f))
                .coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
            if (trilogyLoadout.hasMateria(AetherMateria.RESTORE_ORB)) {
                val healAmt = (effectiveMaxHp * FfTrilogyCatalog.RESTORE_ORB_HEAL_FRACTION).roundToInt().coerceAtLeast(18)
                heroHp = (heroHp + healAmt).coerceAtMost(effectiveMaxHp)
                pushPopup("CUR +$healAmt", 0.24f, 0.34f, EmeraldSage, isCrit = true)
            }
            onPlaySfx(SoundEffectKind.FINISHER)
            pushPopup("BREAK! 1.75x", 0.62f, 0.28f, GuildGold, isCrit = true)
            narration = "STAGGER BREAK! ${session.foeName} is stunned for 5.5s — ALL hits deal 1.75x DMG!"
        }
    }

    fun triggerEnemyImpact() {
        if (mode == BattleModeState.VICTORY || mode == BattleModeState.DEFEAT || foeHp <= 0) return
        val isPerfectParry = parryActiveSec > 0f
        val isDodging = !isPerfectParry && parryCooldownSec > 0.72f
        val dmg = FfActionCombatEngine.computeIncomingEnemyDamage(
            foeAtk = session.foeAtk,
            heroDef = effectiveDef,
            phaseTwo = phaseTwoTriggered,
            isTrainingDummy = isTrainingDummy,
            perfectParry = isPerfectParry,
            dodging = isDodging
        )

        scope.launch {
            if (isPerfectParry) {
                perfectParries += 1
                heroAtb = (heroAtb + FfActionCombatEngine.PARRY_ATB_GAIN).coerceAtMost(FfActionCombatEngine.ATB_MAX)
                limitGauge = (limitGauge + trilogyLoadout.limitGainForParryOrDamage(FfActionCombatEngine.PARRY_LIMIT_GAIN))
                    .coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
                applyStaggerDamage(FfActionCombatEngine.PARRY_STAGGER_GAIN)
                onPlaySfx(SoundEffectKind.REWARD)
                pushPopup("PARRY! -$dmg", 0.22f, 0.42f, GuildGold, isCrit = true)
                narration = "PERFECT PARRY! Countered ${foeTactics.signatureAttackName} (+28 ATB, +24% Stagger!)"
                playVfx(BattleAnimationStyle.GUARD_STANCE, GuildGold, 360L, shakeStrength = 8f, lungeTarget = "HERO")
            } else {
                onPlaySfx(SoundEffectKind.HIT)
                playVfx(BattleAnimationStyle.ENEMY_STRIKE, EmberCoral, 380L, shakeStrength = if (isDodging) 4f else 11f, lungeTarget = "FOE")
                pushPopup(
                    text = if (isDodging) "DODGE -$dmg" else "-$dmg",
                    xFrac = 0.24f,
                    yFrac = 0.44f,
                    color = if (isDodging) AetherCyan else EmberCoral
                )
                narration = if (isDodging) {
                    "Sidestepped ${foeTactics.signatureAttackName} — took only $dmg!"
                } else {
                    "${session.foeName}'s ${foeTactics.signatureAttackName} hits for $dmg!"
                }
            }
            heroHp = (heroHp - dmg).coerceAtLeast(0)
            if (!isPerfectParry) {
                limitGauge = (limitGauge + trilogyLoadout.limitGainForParryOrDamage(9f))
                    .coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
            }
            heroSp = (heroSp + 5).coerceAtMost(maxSp)

            if (heroHp <= 0) {
                telegraphRemainingSec = 0f
                onPlaySfx(SoundEffectKind.DEFEAT)
                narration = "${hero.heroName} fell in battle..."
                mode = BattleModeState.DEFEAT
            }
        }
    }

    // Main real-time Action RPG simulation tick loop (frame-synced OR Android Lite safe 80ms tick)
    LaunchedEffect(mode, animationsEnabled, isBoss, phaseTwoTriggered) {
        if (mode == BattleModeState.VICTORY || mode == BattleModeState.DEFEAT) return@LaunchedEffect

        fun stepSimulation(rawDt: Float) {
            if (mode == BattleModeState.LIMIT_CINEMATIC) return
            val timeScale = if (mode == BattleModeState.TACTICAL_SKILLS) {
                FfActionCombatEngine.TACTICAL_TIME_SCALE
            } else {
                1.0f
            }
            val dt = rawDt * timeScale
            elapsedSec += dt
            if (animationsEnabled) timeSec += rawDt

            // Hero cooldowns tick gently in tactical slow-mo too
            if (strikeCooldownSec > 0f) strikeCooldownSec = (strikeCooldownSec - rawDt).coerceAtLeast(0f)
            if (parryActiveSec > 0f) parryActiveSec = (parryActiveSec - rawDt).coerceAtLeast(0f)
            if (parryCooldownSec > 0f) parryCooldownSec = (parryCooldownSec - rawDt).coerceAtLeast(0f)
            if (warpCooldownSec > 0f) warpCooldownSec = (warpCooldownSec - dt).coerceAtLeast(0f)
            if (beastCooldownSec > 0f) beastCooldownSec = (beastCooldownSec - dt).coerceAtLeast(0f)

            if (comboResetTimer > 0f) {
                comboResetTimer -= dt
                if (comboResetTimer <= 0f) {
                    comboStep = 0
                    liveComboCount = 0
                }
            }

            // Fill Hero ATB smoothly (boosted by FF7 Tempest Materia & FF15 Gale Roast!)
            heroAtb = (heroAtb + FfActionCombatEngine.atbFillPerSec(heroStats.spd) * trilogyLoadout.atbMultiplier() * dt)
                .coerceAtMost(FfActionCombatEngine.ATB_MAX)

            // FF10 Lone Wolf Overdrive passive Limit gain
            val passiveLimit = trilogyLoadout.passiveLimitPerSec()
            if (passiveLimit > 0f) {
                limitGauge = (limitGauge + passiveLimit * dt).coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
            }

            // Passive tiny SP trickle so Action RPG momentum never stalls
            if (heroSp < maxSp && elapsedSec.toInt() % 3 == 0 && rawDt > 0f) {
                // kept light — main SP comes from combos & parries
            }

            // Stagger countdown OR Enemy ATB / Telegraph
            if (staggerRemainingSec > 0f) {
                staggerRemainingSec = (staggerRemainingSec - dt).coerceAtLeast(0f)
                if (staggerRemainingSec <= 0f) {
                    staggerGauge = 0f
                    enemyAtb = 12f
                    narration = "${session.foeName} recovers from Stagger Break!"
                }
            } else if (telegraphRemainingSec > 0f) {
                telegraphRemainingSec = (telegraphRemainingSec - dt).coerceAtLeast(0f)
                if (telegraphRemainingSec <= 0f) {
                    enemyAtb = 0f
                    triggerEnemyImpact()
                }
            } else {
                enemyAtb = (enemyAtb + FfActionCombatEngine.enemyAtbFillPerSec(session.foeSpeed, isBoss, phaseTwoTriggered) * dt)
                    .coerceAtMost(100f)
                if (enemyAtb >= 100f) {
                    telegraphRemainingSec = FfActionCombatEngine.TELEGRAPH_DURATION_SEC
                    narration = "⚠ ${foeTactics.signatureAttackName} incoming — tap PARRY!"
                }
            }
        }

        if (animationsEnabled) {
            var lastNanos = 0L
            while (mode == BattleModeState.ACTIVE || mode == BattleModeState.TACTICAL_SKILLS || mode == BattleModeState.LIMIT_CINEMATIC) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        stepSimulation(dt)
                    }
                    lastNanos = now
                }
            }
        } else {
            while (mode == BattleModeState.ACTIVE || mode == BattleModeState.TACTICAL_SKILLS || mode == BattleModeState.LIMIT_CINEMATIC) {
                delay(80L)
                stepSimulation(0.08f)
            }
        }
    }

    // --- Real-Time Action Handlers ---
    fun performComboStrike() {
        if (mode != BattleModeState.ACTIVE || strikeCooldownSec > 0f || foeHp <= 0) return
        val nextStep = if (comboStep >= 3) 1 else comboStep + 1
        comboStep = nextStep
        comboResetTimer = FfActionCombatEngine.COMBO_RESET_SEC
        strikeCooldownSec = if (nextStep == 3) 0.56f else FfActionCombatEngine.STRIKE_COOLDOWN_SEC
        liveComboCount += 1
        if (liveComboCount > maxComboHit) maxComboHit = liveComboCount

        val hit = FfActionCombatEngine.computeComboHit(
            comboStep = nextStep,
            heroAtk = effectiveAtk,
            heroSpd = heroStats.spd,
            foeDef = session.foeDef,
            tactics = foeTactics,
            isStaggered = isStaggered,
            isScanned = isScanned,
            heroClass = heroClass
        )

        foeHp = (foeHp - hit.damage).coerceAtLeast(0)
        heroAtb = (heroAtb + hit.atbGain).coerceAtMost(FfActionCombatEngine.ATB_MAX)
        limitGauge = (limitGauge + trilogyLoadout.limitGainForStrike(hit.limitGain)).coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
        heroSp = (heroSp + if (nextStep == 3) 5 else 2).coerceAtMost(maxSp)
        applyStaggerDamage(hit.staggerGain)

        val labelPrefix = when {
            isStaggered -> "BREAK! "
            hit.isWeakness -> "WEAK! "
            hit.isCrit -> "CRIT! "
            nextStep == 3 -> "FINISH! "
            else -> ""
        }
        pushPopup(
            text = "$labelPrefix-${hit.damage}",
            xFrac = 0.68f + (nextStep - 2) * 0.05f,
            yFrac = 0.34f + (nextStep % 2) * 0.08f,
            color = when {
                isStaggered || hit.isCrit -> GuildGold
                hit.isWeakness -> foeTactics.weakness.color
                else -> Color.White
            },
            isCrit = hit.isCrit || nextStep == 3 || isStaggered
        )
        onPlaySfx(if (nextStep == 3) SoundEffectKind.SKILL else SoundEffectKind.HIT)
        scope.launch {
            playVfx(
                style = if (nextStep == 3) BattleAnimationStyle.SLASH_ARC else BattleAnimationStyle.BASIC_STRIKE,
                color = if (nextStep == 3) GuildGold else Color.White,
                durationMs = if (nextStep == 3) 340L else 220L,
                shakeStrength = if (nextStep == 3 || hit.isCrit) 10f else 4f,
                lungeTarget = "HERO"
            )
        }
        checkVictoryOrPhaseTwo()
    }

    fun performParryDodge() {
        if (mode != BattleModeState.ACTIVE || parryCooldownSec > 0f) return
        parryActiveSec = FfActionCombatEngine.PARRY_ACTIVE_SEC + trilogyLoadout.bonusParryWindowSec()
        parryCooldownSec = FfActionCombatEngine.PARRY_COOLDOWN_SEC
        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
        narration = if (isTelegraphing) {
            "Parry stance raised! Brace for ${foeTactics.signatureAttackName}!"
        } else {
            "Quick evasive guard! Next strike heavily reduced."
        }
        pushPopup("GUARD", 0.24f, 0.50f, AetherCyan)
    }

    /**
     * FF15-inspired WARP-STRIKE: gap-closing cyan blink costing MP (0 ATB!)
     * dealing heavy damage, shaving enemy charge, and boosting Stagger & ATB.
     */
    fun performWarpStrike() {
        if (mode != BattleModeState.ACTIVE || warpCooldownSec > 0f || foeHp <= 0) return
        if (heroSp < FfTrilogyCatalog.WARP_STRIKE_MP_COST) {
            narration = "Need ${FfTrilogyCatalog.WARP_STRIKE_MP_COST} MP to Warp-Strike!"
            return
        }
        heroSp = (heroSp - FfTrilogyCatalog.WARP_STRIKE_MP_COST).coerceAtLeast(0)
        warpCooldownSec = FfTrilogyCatalog.WARP_STRIKE_COOLDOWN_SEC
        val dmg = trilogyLoadout.warpStrikeDamage(heroStats.atk + cultivationRealm.bonusAtk, session.foeDef, isStaggered)
        foeHp = (foeHp - dmg).coerceAtLeast(0)
        liveComboCount += 1
        if (liveComboCount > maxComboHit) maxComboHit = liveComboCount
        comboResetTimer = FfActionCombatEngine.COMBO_RESET_SEC
        heroAtb = (heroAtb + FfTrilogyCatalog.WARP_STRIKE_ATB_GAIN).coerceAtMost(FfActionCombatEngine.ATB_MAX)
        limitGauge = (limitGauge + trilogyLoadout.limitGainForStrike(10f)).coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
        if (!isStaggered && telegraphRemainingSec <= 0f) {
            enemyAtb = (enemyAtb - 12f).coerceAtLeast(0f)
        }
        applyStaggerDamage(FfTrilogyCatalog.WARP_STRIKE_STAGGER_GAIN)
        onPlaySfx(SoundEffectKind.SKILL)
        pushPopup("WARP! -$dmg", 0.68f, 0.26f, AetherCyan, isCrit = true)
        narration = "WARP-STRIKE! Blinked onto ${session.foeName} for $dmg (+14 ATB, +22 Stagger)!"
        scope.launch {
            playVfx(
                style = BattleAnimationStyle.CHRONO_BOLT,
                color = AetherCyan,
                durationMs = if (animationsEnabled) 290L else 120L,
                shakeStrength = 10f,
                lungeTarget = "HERO"
            )
        }
        checkVictoryOrPhaseTwo()
    }

    fun performScanInsight() {
        if (mode == BattleModeState.VICTORY || mode == BattleModeState.DEFEAT) return
        isScanned = true
        showScanPanel = true
        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
        narration = if (foeTactics.isMaliciousArenaWarrior) {
            "INSIGHT: ${session.foeName} (${foeTactics.maliciousTitle}) — Weak to ${foeTactics.weakness.displayName}!"
        } else {
            "SCAN: Weak to ${foeTactics.weakness.displayName} • Resists ${foeTactics.resistance.displayName} (+22% Stagger!)"
        }
        pushPopup("SCANNED!", 0.68f, 0.24f, AetherCyan)
    }

    fun performSkill(skill: SphereGridCatalog.BattleSkillEntry, freeBeastSynergy: Boolean = false) {
        if (foeHp <= 0) return
        if (freeBeastSynergy) {
            if (beastCooldownSec > 0f) {
                narration = "Companion recovering (${String.format("%.1f", beastCooldownSec)}s)."
                return
            }
            beastCooldownSec = 8.0f
        } else {
            if (heroAtb < FfActionCombatEngine.ATB_BAR_COST) {
                narration = "Need 1 full ATB bar! Land combos to charge ATB."
                return
            }
            if (heroSp < skill.spCost) {
                narration = "Not enough SP for ${skill.name} (Need ${skill.spCost} SP)."
                return
            }
            heroAtb = (heroAtb - FfActionCombatEngine.ATB_BAR_COST).coerceAtLeast(0f)
            heroSp = (heroSp - skill.spCost).coerceAtLeast(0)
        }

        mode = BattleModeState.ACTIVE
        val skillElem = if (skill.isBeastCommand && activeCreature != null) {
            FfElement.fromCreatureElement(activeCreature.element)
        } else {
            FfElement.fromAnimationStyle(skill.animationStyle, skill.usesMagicStat)
        }

        val accent = skillElem.color
        val offensiveStat = if (skill.usesMagicStat) heroStats.mag else effectiveAtk
        val healAmt = if (skill.healPercent > 0f) (effectiveMaxHp * skill.healPercent).roundToInt().coerceAtLeast(12) else 0
        val hit = FfActionCombatEngine.computeSkillHit(
            offensiveStat = offensiveStat,
            powerMultiplier = skill.powerMultiplier,
            skillElement = skillElem,
            isAtMaxCap = skill.ratingEval.isAtMaxCap,
            foeDef = session.foeDef,
            tactics = foeTactics,
            isStaggered = isStaggered,
            isScanned = isScanned,
            isBeast = skill.isBeastCommand
        )

        onPlaySfx(if (skill.isBeastCommand) SoundEffectKind.BEAST else if (skill.usesMagicStat) SoundEffectKind.SKILL else SoundEffectKind.HIT)
        if (healAmt > 0) {
            heroHp = (heroHp + healAmt).coerceAtMost(effectiveMaxHp)
            pushPopup("+$healAmt HP", 0.24f, 0.34f, EmeraldSage)
        }
        if (skill.animationStyle != BattleAnimationStyle.HEAL_BLOOM && skill.animationStyle != BattleAnimationStyle.GUARD_STANCE) {
            foeHp = (foeHp - hit.damage).coerceAtLeast(0)
            liveComboCount += 1
            if (liveComboCount > maxComboHit) maxComboHit = liveComboCount
            comboResetTimer = FfActionCombatEngine.COMBO_RESET_SEC
            heroAtb = (heroAtb + hit.atbGain).coerceAtMost(FfActionCombatEngine.ATB_MAX)
            val skillLimitGain = if (hit.isWeakness) {
                trilogyLoadout.limitGainForWeaknessOrBreak(hit.limitGain)
            } else {
                trilogyLoadout.limitGainForStrike(hit.limitGain)
            }
            limitGauge = (limitGauge + skillLimitGain).coerceAtMost(FfActionCombatEngine.LIMIT_MAX)
            applyStaggerDamage(hit.staggerGain)
            val prefix = when {
                isStaggered -> "BREAK! "
                hit.isWeakness -> "WEAK! "
                hit.isResisted -> "RESIST "
                hit.isCrit -> "CRIT! "
                else -> ""
            }
            pushPopup("$prefix-${hit.damage}", 0.70f, 0.30f, if (hit.isWeakness || isStaggered) GuildGold else accent, isCrit = hit.isWeakness || hit.isCrit)
            narration = if (skill.isBeastCommand) {
                "SYNERGY! ${activeCreature?.customName ?: "Beast"} strikes with ${skillElem.displayName} for ${hit.damage}!"
            } else {
                "${skill.name} (${skillElem.displayName}) deals ${hit.damage}${if (hit.isWeakness) " — WEAKNESS!" else "!"}"
            }
        } else {
            if (skill.animationStyle == BattleAnimationStyle.GUARD_STANCE) parryActiveSec = 1.0f
            narration = if (healAmt > 0) "${skill.name} restores $healAmt HP!" else "${skill.name} raises an Aether Ward!"
        }

        scope.launch {
            playVfx(
                style = skill.animationStyle,
                color = accent,
                durationMs = 520L,
                shakeStrength = if (hit.isWeakness || hit.isCrit) 13f else 7f,
                lungeTarget = if (skill.isBeastCommand) "BEAST" else "HERO"
            )
        }
        checkVictoryOrPhaseTwo()
    }

    fun performLimitBreak() {
        if (!limitReady || mode == BattleModeState.VICTORY || mode == BattleModeState.DEFEAT || foeHp <= 0) return
        mode = BattleModeState.LIMIT_CINEMATIC
        limitGauge = 0f
        showLimitBanner = true
        onPlaySfx(SoundEffectKind.FINISHER)
        narration = "LIMIT BREAK! ${hero.heroName} unleashes ${limitSpec.name.uppercase()}!"

        scope.launch {
            delay(if (animationsEnabled) 750L else 320L)
            showLimitBanner = false

            if (limitSpec.healFraction > 0f || trilogyLoadout.hasMateria(AetherMateria.RESTORE_ORB)) {
                val frac = (limitSpec.healFraction + if (trilogyLoadout.hasMateria(AetherMateria.RESTORE_ORB)) FfTrilogyCatalog.RESTORE_ORB_HEAL_FRACTION else 0f)
                val healAmt = (effectiveMaxHp * frac).roundToInt().coerceAtLeast(25)
                heroHp = (heroHp + healAmt).coerceAtMost(effectiveMaxHp)
                pushPopup("+$healAmt HP", 0.24f, 0.34f, EmeraldSage, isCrit = true)
            }

            val hits = FfActionCombatEngine.computeLimitHitDamages(
                spec = limitSpec,
                heroAtk = effectiveAtk,
                heroMag = heroStats.mag,
                foeDef = session.foeDef,
                tactics = foeTactics,
                isStaggered = isStaggered
            )

            hits.forEachIndexed { idx, dmg ->
                if (foeHp <= 0) return@forEachIndexed
                foeHp = (foeHp - dmg).coerceAtLeast(0)
                liveComboCount += 1
                if (liveComboCount > maxComboHit) maxComboHit = liveComboCount
                onPlaySfx(SoundEffectKind.HIT)
                pushPopup(
                    text = "LIMIT -$dmg",
                    xFrac = 0.60f + (idx % 3) * 0.08f,
                    yFrac = 0.28f + (idx % 2) * 0.12f,
                    color = GuildGold,
                    isCrit = true
                )
                playVfx(
                    style = limitSpec.animationStyle,
                    color = GuildGold,
                    durationMs = 260L,
                    shakeStrength = 14f,
                    lungeTarget = "HERO"
                )
            }

            applyStaggerDamage(limitSpec.staggerGain)
            mode = BattleModeState.ACTIVE
            checkVictoryOrPhaseTwo()
        }
    }

    fun performElixir() {
        if (potionsLeft <= 0) {
            narration = "No Elixirs left!"
            return
        }
        if (heroAtb < FfActionCombatEngine.ATB_BAR_COST) {
            narration = "Need 1 ATB bar to use an Elixir!"
            return
        }
        heroAtb = (heroAtb - FfActionCombatEngine.ATB_BAR_COST).coerceAtLeast(0f)
        potionsLeft -= 1
        potionsUsed += 1
        val heal = (effectiveMaxHp * 0.48f).roundToInt().coerceAtLeast(35)
        heroHp = (heroHp + heal).coerceAtMost(effectiveMaxHp)
        onPlaySfx(SoundEffectKind.ELIXIR)
        pushPopup("+$heal HP", 0.24f, 0.36f, EmeraldSage, isCrit = true)
        narration = "${hero.heroName} drinks an Elixir (+$heal HP)!"
        scope.launch {
            playVfx(BattleAnimationStyle.HEAL_BLOOM, EmeraldSage, 400L, lungeTarget = "NONE")
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight && maxWidth >= 640.dp

            val tickerAndBannerBlock: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Surface(
                        color = FfWindowBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isTelegraphing) 2.2.dp else 1.5.dp,
                            color = when {
                                isStaggered -> GuildGold
                                isTelegraphing -> EmberCoral
                                mode == BattleModeState.TACTICAL_SKILLS -> AetherCyan
                                else -> FfBorderSilver
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        mode == BattleModeState.TACTICAL_SKILLS -> "TACTICAL SLOW-MO (14%)"
                                        isStaggered -> "STAGGER BREAK — 1.75x DMG!"
                                        isTelegraphing -> "⚠ PARRY ${foeTactics.signatureAttackName.uppercase()}!"
                                        liveComboCount >= 2 -> "${liveComboCount}x COMBO • ${session.foeTitle}"
                                        else -> "${String.format("%.1f", elapsedSec)}s • ${session.foeTitle}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isStaggered -> GuildGold
                                        isTelegraphing -> EmberCoral
                                        mode == BattleModeState.TACTICAL_SKILLS -> AetherCyan
                                        else -> GuildGold
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                StageRatingBadge(rating = startRoll.rating)
                            }
                            Text(
                                text = narration,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    AnimatedVisibility(visible = showScanPanel && isScanned) {
                        FfScanInsightPanel(
                            foeName = session.foeName,
                            tactics = foeTactics,
                            onDismiss = { showScanPanel = false }
                        )
                    }

                    if (showTacticsHint && !showScanPanel && mode == BattleModeState.ACTIVE) {
                        Surface(
                            color = FfWindowOuter,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDismissTacticsHint() }
                        ) {
                            Text(
                                text = "Action RPG: Tap STRIKE to chain combos & fill ATB • Tap PARRY on red warning! (tap to dismiss)",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            val battlefieldCanvasBlock: @Composable (Modifier) -> Unit = { boxMod ->
                Surface(
                    color = FfWindowOuter,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, if (isStaggered) GuildGold else FfBorderSilver),
                    modifier = boxMod
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val canvasWidthPx = constraints.maxWidth.toFloat()
                        val canvasHeightPx = constraints.maxHeight.toFloat()

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(screenShakePx.roundToInt(), 0) }
                        ) {
                            drawRetroBattleBackdrop(
                                foeName = session.foeName,
                                isBoss = isBoss,
                                isArena = isArena,
                                isTrainingDummy = isTrainingDummy,
                                phaseTwo = phaseTwoTriggered,
                                timeSec = timeSec,
                                lowGraphicsMode = lowGraphicsMode,
                                animationsEnabled = animationsEnabled
                            )

                            val heroPos = Offset(size.width * 0.25f, size.height * 0.65f)
                            val compPos = Offset(size.width * 0.13f, size.height * 0.46f)
                            val enemyPos = Offset(size.width * 0.72f, size.height * 0.56f)
                            val spriteScale = (size.height / 245f).coerceIn(0.85f, 1.55f)

                            if (isTelegraphing) {
                                val urgency = (1f - (telegraphRemainingSec / FfActionCombatEngine.TELEGRAPH_DURATION_SEC)).coerceIn(0f, 1f)
                                val ringR = (88f - urgency * 32f) * spriteScale
                                drawCircle(
                                    color = EmberCoral.copy(alpha = 0.25f + urgency * 0.5f),
                                    radius = ringR,
                                    center = enemyPos,
                                    style = Stroke(width = 6.dp.toPx())
                                )
                            }

                            if (isStaggered) {
                                drawCircle(
                                    color = GuildGold.copy(alpha = 0.35f),
                                    radius = 64f * spriteScale,
                                    center = enemyPos,
                                    style = Stroke(width = 4.dp.toPx())
                                )
                            }

                            if (parryActiveSec > 0f) {
                                drawCircle(
                                    color = if (isTelegraphing) GuildGold.copy(alpha = 0.75f) else AetherCyan.copy(alpha = 0.6f),
                                    radius = 48f * spriteScale,
                                    center = heroPos,
                                    style = Stroke(width = 5.dp.toPx())
                                )
                            }

                            if (activeCreature != null) {
                                drawCompanionBattleSprite(
                                    center = compPos,
                                    spriteScale = spriteScale,
                                    element = activeCreature.element,
                                    timeSec = timeSec,
                                    lungeX = companionLungeX
                                )
                            }

                            drawHeroBattleSprite(
                                center = heroPos,
                                spriteScale = spriteScale,
                                heroClass = heroClass,
                                dna = heroDna,
                                ascension = activeAscension,
                                timeSec = timeSec,
                                lungeX = heroLungeX,
                                hitFlash = heroHitFlash,
                                guarding = parryActiveSec > 0f,
                                koAlpha = if (mode == BattleModeState.DEFEAT) 0.28f else 1f
                            )

                            drawEnemyBattleSprite(
                                center = enemyPos,
                                spriteScale = spriteScale,
                                foeName = session.foeName,
                                isBoss = isBoss,
                                isArena = isArena,
                                isTrainingDummy = isTrainingDummy,
                                phaseTwo = phaseTwoTriggered,
                                timeSec = timeSec,
                                lungeX = foeLungeX,
                                hitFlash = foeHitFlash,
                                koAlpha = if (mode == BattleModeState.VICTORY) 0.18f else 1f
                            )

                            activeVfxStyle?.let { style ->
                                drawBattleVfx(
                                    style = style,
                                    progress = activeVfxProgress,
                                    heroPos = heroPos,
                                    companionPos = compPos,
                                    enemyPos = enemyPos,
                                    accentColor = activeVfxColor
                                )
                            }
                        }

                        Surface(
                            color = FfWindowOuter.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.2.dp,
                                when {
                                    isStaggered -> GuildGold
                                    isTelegraphing -> EmberCoral
                                    else -> FfBorderSilver.copy(alpha = 0.85f)
                                }
                            ),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .widthIn(min = 160.dp, max = 220.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = session.foeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (phaseTwoTriggered || foeTactics.isMaliciousArenaWarrior) EmberCoral else GuildGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = if (isScanned) foeTactics.weakness.color.copy(alpha = 0.22f) else FfWindowSurface,
                                        shape = RoundedCornerShape(5.dp),
                                        border = BorderStroke(1.dp, if (isScanned) foeTactics.weakness.color else ObsidianOutline)
                                    ) {
                                        Text(
                                            text = if (isScanned) "WK:${foeTactics.weakness.shortCode}" else "WK:?",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isScanned) foeTactics.weakness.color else Color.LightGray,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (displayedFoeHp.toFloat() / session.foeMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = if (phaseTwoTriggered) EmberCoral else Color(0xFFFF7043),
                                    trackColor = Color(0xFF282B3D)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("HP $displayedFoeHp/${session.foeMaxHp}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                    Text(
                                        text = if (isTelegraphing) "ATTACK!" else "CT ${(enemyAtb).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isTelegraphing) EmberCoral else Color.LightGray
                                    )
                                }
                                FfStaggerBar(
                                    stagger = staggerGauge,
                                    isStaggered = isStaggered,
                                    staggerRemainingSec = staggerRemainingSec
                                )
                            }
                        }

                        if (floorModifier != DungeonFloorModifier.NONE) {
                            Surface(
                                color = FfWindowOuter.copy(alpha = 0.86f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AmethystArcane),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = floorModifier.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystArcane,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showLimitBanner,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            FfLimitBreakBanner(spec = limitSpec, heroName = hero.heroName)
                        }

                        popups.forEach { pop ->
                            val px = (pop.xFraction * canvasWidthPx).roundToInt() - 48
                            val py = (pop.yFraction * canvasHeightPx).roundToInt() - 18
                            Text(
                                text = pop.text,
                                style = if (pop.isCrit) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = pop.color,
                                modifier = Modifier.offset { IntOffset(px, py) }
                            )
                        }

                        if (mode == BattleModeState.VICTORY || mode == BattleModeState.DEFEAT) {
                            FfBattleResultsOverlay(
                                isVictory = mode == BattleModeState.VICTORY,
                                heroName = hero.heroName,
                                foeName = session.foeName,
                                elapsedSec = elapsedSec,
                                maxCombo = maxComboHit,
                                perfectParries = perfectParries,
                                breaksTriggered = breaksTriggered,
                                onContinue = {
                                    onCombatFinished(mode == BattleModeState.VICTORY, heroHp, effectiveMaxHp, potionsUsed)
                                }
                            )
                        }
                    }
                }
            }

            val partyStatusPlateBlock: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = FfWindowBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (limitReady || parryActiveSec > 0f) 2.dp else 1.5.dp,
                            color = when {
                                limitReady -> GuildGold
                                parryActiveSec > 0f -> AetherCyan
                                else -> FfBorderSilver
                            }
                        ),
                        modifier = Modifier.weight(1.35f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${hero.heroName} Lv.${hero.level}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GuildGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$displayedHeroHp/$effectiveMaxHp HP",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (displayedHeroHp < effectiveMaxHp * 0.3f) EmberCoral else EmeraldSage
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (displayedHeroHp.toFloat() / effectiveMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (displayedHeroHp < effectiveMaxHp * 0.3f) EmberCoral else EmeraldSage,
                                trackColor = Color(0xFF23304F)
                            )
                            Text(
                                text = "FF7: ${trilogyLoadout.equippedMateria.joinToString("/") { it.shortCode }.ifBlank { "None" }} • FF10: ${trilogyLoadout.overdriveStyle.displayName}${trilogyLoadout.activeCampMeal?.let { " • ${it.title.substringBefore(" ")}" } ?: ""}${if (cultivationRealm.tier > 1) " • Qi T${cultivationRealm.tier}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("MP", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                LinearProgressIndicator(
                                    progress = { (heroSp.toFloat() / maxSp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = AetherCyan,
                                    trackColor = Color(0xFF23304F)
                                )
                                Text("$heroSp/$maxSp", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            FfDualAtbBar(atb = heroAtb)
                            FfLimitBar(limit = limitGauge)
                        }
                    }

                    if (activeCreature != null) {
                        val beastElem = remember(activeCreature.element) {
                            FfElement.fromCreatureElement(activeCreature.element)
                        }
                        Surface(
                            color = FfWindowBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, if (beastCooldownSec <= 0f) beastElem.color else ObsidianOutline),
                            modifier = Modifier.weight(0.65f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = activeCreature.customName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = beastElem.color,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${beastElem.displayName} Assist",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (beastCooldownSec <= 0f) "READY!" else "${String.format("%.1f", beastCooldownSec)}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (beastCooldownSec <= 0f) GuildGold else Color.LightGray
                                )
                                if (isScanned && beastElem == foeTactics.weakness) {
                                    Text(
                                        text = "WEAKNESS!",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GuildGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val commandDeckBlock: @Composable (Modifier) -> Unit = { deckMod ->
                Surface(
                    color = FfWindowBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, if (mode == BattleModeState.TACTICAL_SKILLS) AetherCyan else FfBorderSilver),
                    modifier = deckMod
                ) {
                    if (mode == BattleModeState.TACTICAL_SKILLS) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Magic & Abilities (ATB: $atbBarsReady/2)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = "Tactical Slow-Mo active — costs 1 ATB bar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                                OutlinedButton(
                                    onClick = { mode = BattleModeState.ACTIVE },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("battle_skills_back_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Back")
                                }
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = if (isLandscape) 220.dp else 172.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(learnedSkills, key = { it.id }) { skill ->
                                    val elem = if (skill.isBeastCommand && activeCreature != null) {
                                        FfElement.fromCreatureElement(activeCreature.element)
                                    } else {
                                        FfElement.fromAnimationStyle(skill.animationStyle, skill.usesMagicStat)
                                    }
                                    val hitsWeakness = isScanned && elem == foeTactics.weakness
                                    val canCast = if (skill.isBeastCommand) {
                                        beastCooldownSec <= 0f
                                    } else {
                                        heroAtb >= FfActionCombatEngine.ATB_BAR_COST && heroSp >= skill.spCost
                                    }

                                    Surface(
                                        color = if (canCast) FfWindowSurface else Color(0xFF141B2D),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            if (hitsWeakness && canCast) 1.8.dp else 1.dp,
                                            if (hitsWeakness && canCast) GuildGold else if (canCast) elem.color.copy(alpha = 0.7f) else Color.DarkGray
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canCast) {
                                                performSkill(skill, freeBeastSynergy = skill.isBeastCommand)
                                            }
                                            .testTag("battle_skill_${skill.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = skill.name,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = if (canCast) GuildGold else Color.Gray,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (hitsWeakness) {
                                                        Text(
                                                            text = "WEAK!",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Black,
                                                            color = elem.color
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${elem.displayName} • " +
                                                        if (skill.isBeastCommand) {
                                                            if (beastCooldownSec <= 0f) "Free Synergy" else "CD ${String.format("%.1f", beastCooldownSec)}s"
                                                        } else {
                                                            "1 ATB • ${if (skill.spCost == 0) "0" else skill.spCost} MP"
                                                        },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (canCast) AetherCyan else Color.Gray
                                                )
                                            }
                                            SkillCapBadge(eval = skill.ratingEval)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val controlsActive = mode == BattleModeState.ACTIVE
                        val beastSkill = learnedSkills.firstOrNull { it.isBeastCommand }
                        val nextComboLabel = when (comboStep) {
                            1 -> "Combo 2"
                            2 -> "FINISHER"
                            else -> "Slash 1"
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                FfCommandButton(
                                    label = "Strike",
                                    badge = nextComboLabel,
                                    icon = Icons.Rounded.FlashOn,
                                    accent = GuildGold,
                                    enabled = controlsActive && strikeCooldownSec <= 0f,
                                    highlighted = comboStep == 2,
                                    onClick = { performComboStrike() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_attack")
                                )
                                FfCommandButton(
                                    label = "Warp",
                                    badge = if (warpCooldownSec > 0f) "${String.format("%.1f", warpCooldownSec)}s" else "${FfTrilogyCatalog.WARP_STRIKE_MP_COST}MP",
                                    icon = Icons.Rounded.AutoAwesome,
                                    accent = AetherCyan,
                                    enabled = controlsActive && warpCooldownSec <= 0f && heroSp >= FfTrilogyCatalog.WARP_STRIKE_MP_COST,
                                    highlighted = warpCooldownSec <= 0f && heroSp >= FfTrilogyCatalog.WARP_STRIKE_MP_COST,
                                    onClick = { performWarpStrike() },
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .testTag("battle_cmd_warp")
                                )
                                FfCommandButton(
                                    label = if (isTelegraphing) "PARRY!" else "Dodge",
                                    badge = when {
                                        parryActiveSec > 0f -> "ACTIVE"
                                        parryCooldownSec > 0f -> "${String.format("%.1f", parryCooldownSec)}s"
                                        isTelegraphing -> "NOW!"
                                        else -> "Reflex"
                                    },
                                    icon = Icons.Rounded.Shield,
                                    accent = if (isTelegraphing) GuildGold else AetherCyan,
                                    enabled = controlsActive && parryCooldownSec <= 0f,
                                    highlighted = isTelegraphing,
                                    onClick = { performParryDodge() },
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .testTag("battle_cmd_guard")
                                )
                                if (limitReady) {
                                    FfCommandButton(
                                        label = "LIMIT!",
                                        badge = "MAX",
                                        icon = Icons.Rounded.Whatshot,
                                        accent = GuildGold,
                                        enabled = controlsActive,
                                        highlighted = true,
                                        onClick = { performLimitBreak() },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("battle_cmd_limit")
                                    )
                                } else {
                                    FfCommandButton(
                                        label = "Magic",
                                        badge = "$atbBarsReady/2",
                                        icon = Icons.Rounded.AutoAwesome,
                                        accent = AmethystArcane,
                                        enabled = controlsActive,
                                        highlighted = atbBarsReady > 0,
                                        onClick = { mode = BattleModeState.TACTICAL_SKILLS },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("battle_cmd_skills")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (limitReady) {
                                    FfCommandButton(
                                        label = "Magic",
                                        icon = Icons.Rounded.AutoAwesome,
                                        accent = AmethystArcane,
                                        enabled = controlsActive,
                                        onClick = { mode = BattleModeState.TACTICAL_SKILLS },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("battle_cmd_skills")
                                    )
                                }
                                FfCommandButton(
                                    label = if (beastSkill != null) "Beast" else "None",
                                    badge = if (beastSkill != null && beastCooldownSec <= 0f) "Free" else null,
                                    icon = Icons.Rounded.Pets,
                                    accent = EmeraldSage,
                                    enabled = controlsActive && beastSkill != null && beastCooldownSec <= 0f,
                                    onClick = { beastSkill?.let { performSkill(it, freeBeastSynergy = true) } },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_beast")
                                )
                                FfCommandButton(
                                    label = if (isScanned) "Insight" else "Scan",
                                    badge = if (isScanned) "View" else "Free",
                                    icon = Icons.Rounded.Visibility,
                                    accent = if (foeTactics.isMaliciousArenaWarrior) EmberCoral else AetherCyan,
                                    enabled = controlsActive,
                                    onClick = { performScanInsight() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_scan")
                                )
                                FfCommandButton(
                                    label = "Elixir",
                                    badge = "x$potionsLeft",
                                    icon = Icons.Rounded.LocalHospital,
                                    accent = EmeraldSage,
                                    enabled = controlsActive && potionsLeft > 0 && atbBarsReady > 0,
                                    onClick = { performElixir() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_item")
                                )
                                FfCommandButton(
                                    label = "Run",
                                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                                    accent = EmberCoral,
                                    enabled = controlsActive,
                                    onClick = onCancelRetreat,
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .testTag("battle_cmd_run")
                                )
                            }
                        }
                    }
                }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        tickerAndBannerBlock()
                        battlefieldCanvasBlock(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .heightIn(min = 180.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        partyStatusPlateBlock()
                        commandDeckBlock(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    tickerAndBannerBlock()
                    battlefieldCanvasBlock(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 210.dp)
                    )
                    partyStatusPlateBlock()
                    commandDeckBlock(Modifier.fillMaxWidth())
                }
            }
        }
    }
}
