package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffectKind
import com.example.model.AetherCreature
import com.example.model.BattleAnimationStyle
import com.example.model.BossPhaseMechanic
import com.example.model.DungeonFloorModifier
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
import com.example.ui.theme.ObsidianSurface
import com.example.ui.viewmodel.ActiveCombatSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private enum class BattleTurnPhase {
    PLAYER_MENU,
    SKILLS_MENU,
    ANIMATING,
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

private val RetroFrameOuter = Color(0xFF101322)
private val RetroFrameInner = Color(0xFF181E34)
private val RetroBorderCream = Color(0xFFF3E5AB)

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

    val dungeonSession = session as? ActiveCombatSession.DungeonBattle
    val isArena = session is ActiveCombatSession.ArenaDuel
    val isBoss = dungeonSession?.isBoss == true
    val isTrainingDummy = (session as? ActiveCombatSession.TownBrawl)?.questId == "q_beginner_combat_test" ||
        session.foeName.contains("dummy", ignoreCase = true)
    val floorModifier = dungeonSession?.floorModifier ?: DungeonFloorModifier.NONE
    val bossMechanic = dungeonSession?.bossMechanic ?: BossPhaseMechanic.NONE

    val initialHp = dungeonSession?.initialHeroHp?.takeIf { it > 0 }?.coerceIn(1, heroStats.maxHp) ?: heroStats.maxHp
    val maxSp = remember(heroStats.mag, hero.level) {
        (30 + heroStats.mag * 2 + hero.level.toInt() * 3).coerceIn(30, 260)
    }

    var heroHp by remember { mutableIntStateOf(initialHp) }
    var heroSp by remember { mutableIntStateOf(maxSp) }
    var foeHp by remember { mutableIntStateOf(session.foeMaxHp) }
    var potionsLeft by remember { mutableIntStateOf(hero.potionsCount.toInt().coerceAtLeast(0)) }
    var potionsUsed by remember { mutableIntStateOf(0) }
    var turnCount by remember { mutableIntStateOf(1) }
    var isGuarding by remember { mutableStateOf(false) }
    var phaseTwoTriggered by remember { mutableStateOf(false) }
    var beastCooldownTurns by remember { mutableIntStateOf(0) }

    var turnPhase by remember { mutableStateOf(BattleTurnPhase.PLAYER_MENU) }
    var narration by remember {
        mutableStateOf(
            when {
                isTrainingDummy -> "The Guild Training Dummy stands ready! Test your skills to earn a Stage Rating."
                isArena -> "Arena Challenger ${session.foeName} steps forward!"
                isBoss -> "Boss Encounter! ${session.foeName} radiates immense power!"
                else -> "A wild ${session.foeName} draws near!"
            }
        )
    }

    // Visual animation state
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

    // EarthBound-style rolling HP odometer when animations enabled
    val displayedHeroHp by animateIntAsState(
        targetValue = heroHp,
        animationSpec = tween(durationMillis = if (animationsEnabled) 420 else 0),
        label = "rolling_hero_hp"
    )
    val displayedFoeHp by animateIntAsState(
        targetValue = foeHp,
        animationSpec = tween(durationMillis = if (animationsEnabled) 320 else 0),
        label = "rolling_foe_hp"
    )

    LaunchedEffect(animationsEnabled, lowGraphicsMode) {
        if (!animationsEnabled) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    timeSec += dt
                }
                lastNanos = now
            }
        }
    }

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
        popups = (popups + item).takeLast(4)
        scope.launch {
            delay(if (animationsEnabled) 950L else 600L)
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
            delay(160L)
            heroHitFlash = false
            foeHitFlash = false
            return
        }
        activeVfxStyle = style
        activeVfxColor = color
        val steps = if (lowGraphicsMode) 12 else 22
        val stepDelay = (durationMs / steps).coerceAtLeast(16L)
        for (i in 0..steps) {
            val p = i.toFloat() / steps.toFloat()
            activeVfxProgress = p
            val lungeArc = sin(p * Math.PI).toFloat()
            when (lungeTarget) {
                "HERO" -> heroLungeX = lungeArc * 38f
                "BEAST" -> companionLungeX = lungeArc * 46f
                "FOE" -> foeLungeX = lungeArc * 44f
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
                screenShakePx *= 0.4f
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

    suspend fun runEnemyTurnAfterDelay() {
        if (foeHp <= 0) {
            onPlaySfx(SoundEffectKind.FINISHER)
            narration = "Victory! ${session.foeName} has been defeated!"
            turnPhase = BattleTurnPhase.VICTORY
            return
        }
        if (isBoss && !phaseTwoTriggered && foeHp <= (session.foeMaxHp / 2)) {
            phaseTwoTriggered = true
            onPlaySfx(SoundEffectKind.SKILL)
            val mechLabel = if (bossMechanic != BossPhaseMechanic.NONE) bossMechanic.label else "Awakened Fury"
            narration = "${session.foeName} surges into Phase II ($mechLabel)!"
            delay(if (animationsEnabled) 850L else 420L)
        }
        narration = "${session.foeName} prepares to strike!"
        delay(if (animationsEnabled) 480L else 200L)

        val baseAtk = (session.foeAtk * if (phaseTwoTriggered) 1.24f else 1.0f).roundToInt()
        val mitigation = heroStats.def * 0.45f
        val variance = Random.nextInt(-2, 5)
        var incoming = (baseAtk - mitigation + variance).roundToInt().coerceAtLeast(if (isTrainingDummy) 4 else 6)
        if (isGuarding) {
            incoming = (incoming * 0.45f).roundToInt().coerceAtLeast(1)
        }

        onPlaySfx(SoundEffectKind.HIT)
        playVfx(
            style = BattleAnimationStyle.ENEMY_STRIKE,
            color = EmberCoral,
            durationMs = 460L,
            shakeStrength = if (isGuarding) 4f else 10f,
            lungeTarget = "FOE"
        )
        heroHp = (heroHp - incoming).coerceAtLeast(0)
        pushPopup(
            text = if (isGuarding) "-$incoming (BLOCKED)" else "-$incoming",
            xFrac = 0.25f,
            yFrac = 0.46f,
            color = if (isGuarding) AetherCyan else EmberCoral
        )
        narration = if (isGuarding) {
            "Guarded! ${session.foeName} deals only $incoming damage!"
        } else {
            "${session.foeName} hits ${hero.heroName} for $incoming damage!"
        }
        isGuarding = false
        if (beastCooldownTurns > 0) beastCooldownTurns -= 1
        heroSp = (heroSp + 4).coerceAtMost(maxSp)

        if (heroHp <= 0) {
            delay(if (animationsEnabled) 600L else 250L)
            onPlaySfx(SoundEffectKind.DEFEAT)
            narration = "${hero.heroName} fell in battle..."
            turnPhase = BattleTurnPhase.DEFEAT
        } else {
            turnCount += 1
            delay(if (animationsEnabled) 520L else 220L)
            turnPhase = BattleTurnPhase.PLAYER_MENU
        }
    }

    fun executeBasicAttack() {
        if (turnPhase != BattleTurnPhase.PLAYER_MENU) return
        turnPhase = BattleTurnPhase.ANIMATING
        scope.launch {
            val isCrit = Random.nextInt(100) < (14 + heroStats.spd / 6).coerceAtMost(35)
            val baseDmg = (heroStats.atk - session.foeDef * 0.35f + Random.nextInt(-2, 5)).coerceAtLeast(8f)
            val dmg = (baseDmg * if (isCrit) 1.65f else 1.0f).roundToInt()
            onPlaySfx(SoundEffectKind.HIT)
            narration = "${hero.heroName} attacks ${session.foeName}!"
            playVfx(
                style = BattleAnimationStyle.BASIC_STRIKE,
                color = GuildGold,
                durationMs = 460L,
                shakeStrength = if (isCrit) 12f else 5f,
                lungeTarget = "HERO"
            )
            foeHp = (foeHp - dmg).coerceAtLeast(0)
            pushPopup(
                text = if (isCrit) "SMASH! -$dmg" else "-$dmg",
                xFrac = 0.72f,
                yFrac = 0.36f,
                color = if (isCrit) GuildGold else Color.White,
                isCrit = isCrit
            )
            narration = if (isCrit) "SMASH!! Critical hit for $dmg damage!" else "${session.foeName} takes $dmg damage!"
            delay(if (animationsEnabled) 460L else 200L)
            runEnemyTurnAfterDelay()
        }
    }

    fun executeSkill(skill: SphereGridCatalog.BattleSkillEntry) {
        if (turnPhase != BattleTurnPhase.SKILLS_MENU && turnPhase != BattleTurnPhase.PLAYER_MENU) return
        if (skill.isBeastCommand && beastCooldownTurns > 0) {
            narration = "Your companion is catching its breath ($beastCooldownTurns turn(s) left)."
            return
        }
        if (heroSp < skill.spCost) {
            narration = "Not enough SP for ${skill.name}! (Need ${skill.spCost} SP)"
            return
        }
        turnPhase = BattleTurnPhase.ANIMATING
        heroSp = (heroSp - skill.spCost).coerceAtLeast(0)
        if (skill.isBeastCommand) beastCooldownTurns = 2

        scope.launch {
            val accent = Color(skill.ratingEval.currentRating.stage.colorHex)
            narration = "${hero.heroName} uses ${skill.name} [${skill.ratingEval.currentRating.shortLabel}]!"
            onPlaySfx(if (skill.isBeastCommand) SoundEffectKind.BEAST else if (skill.usesMagicStat) SoundEffectKind.SKILL else SoundEffectKind.HIT)

            val healAmt = if (skill.healPercent > 0f) (heroStats.maxHp * skill.healPercent).roundToInt().coerceAtLeast(10) else 0
            val offensiveStat = if (skill.usesMagicStat) heroStats.mag else heroStats.atk
            val isCrit = Random.nextInt(100) < 18
            val capMult = if (skill.ratingEval.isAtMaxCap) 1.06f else 1.0f
            val rawDmg = (offensiveStat * skill.powerMultiplier * capMult - session.foeDef * 0.25f + Random.nextInt(0, 8)).coerceAtLeast(12f)
            val dmg = (rawDmg * if (isCrit) 1.45f else 1.0f).roundToInt()

            playVfx(
                style = skill.animationStyle,
                color = accent,
                durationMs = 680L,
                shakeStrength = if (isCrit) 14f else 8f,
                lungeTarget = if (skill.isBeastCommand) "BEAST" else "HERO"
            )

            if (healAmt > 0) {
                heroHp = (heroHp + healAmt).coerceAtMost(heroStats.maxHp)
                pushPopup("+$healAmt HP", 0.25f, 0.36f, EmeraldSage)
            }
            if (skill.animationStyle != BattleAnimationStyle.HEAL_BLOOM && skill.animationStyle != BattleAnimationStyle.GUARD_STANCE) {
                foeHp = (foeHp - dmg).coerceAtLeast(0)
                pushPopup(
                    text = if (isCrit) "CRIT! -$dmg" else "-$dmg",
                    xFrac = 0.72f,
                    yFrac = 0.34f,
                    color = if (isCrit) GuildGold else accent,
                    isCrit = isCrit
                )
                narration = if (healAmt > 0) {
                    "${skill.name} deals $dmg dmg & restores $healAmt HP!"
                } else {
                    "${skill.name} deals $dmg damage (${skill.animationStyle.displayName})!"
                }
            } else {
                if (skill.animationStyle == BattleAnimationStyle.GUARD_STANCE) isGuarding = true
                narration = if (healAmt > 0) "${skill.name} restores $healAmt HP!" else "${skill.name} raises a runic ward!"
            }

            delay(if (animationsEnabled) 520L else 220L)
            runEnemyTurnAfterDelay()
        }
    }

    fun executeGuard() {
        if (turnPhase != BattleTurnPhase.PLAYER_MENU) return
        turnPhase = BattleTurnPhase.ANIMATING
        isGuarding = true
        scope.launch {
            val spGain = (maxSp * 0.22f).roundToInt().coerceAtLeast(8)
            heroSp = (heroSp + spGain).coerceAtMost(maxSp)
            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
            narration = "${hero.heroName} braces in Guard Stance (+$spGain SP)!"
            playVfx(BattleAnimationStyle.GUARD_STANCE, AetherCyan, 420L, lungeTarget = "NONE")
            pushPopup("+$spGain SP", 0.25f, 0.38f, AetherCyan)
            delay(360L)
            runEnemyTurnAfterDelay()
        }
    }

    fun executeElixir() {
        if (turnPhase != BattleTurnPhase.PLAYER_MENU) return
        if (potionsLeft <= 0) {
            narration = "No Elixirs remaining!"
            return
        }
        turnPhase = BattleTurnPhase.ANIMATING
        potionsLeft -= 1
        potionsUsed += 1
        scope.launch {
            val heal = (heroStats.maxHp * 0.48f).roundToInt().coerceAtLeast(35)
            heroHp = (heroHp + heal).coerceAtMost(heroStats.maxHp)
            onPlaySfx(SoundEffectKind.ELIXIR)
            narration = "${hero.heroName} drinks an Elixir and restores $heal HP!"
            playVfx(BattleAnimationStyle.HEAL_BLOOM, EmeraldSage, 520L, lungeTarget = "NONE")
            pushPopup("+$heal HP", 0.25f, 0.38f, EmeraldSage)
            delay(420L)
            runEnemyTurnAfterDelay()
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Top Retro JRPG Narration Message Box
                Surface(
                    color = RetroFrameInner,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, RetroBorderCream),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Turn $turnCount • ${session.foeTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GuildGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            StageRatingBadge(rating = startRoll.rating)
                        }
                        Text(
                            text = narration,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Optional tactics hint strip (dismissible)
                if (showTacticsHint && turnPhase == BattleTurnPhase.PLAYER_MENU) {
                    Surface(
                        color = ObsidianSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onDismissTacticsHint() }
                    ) {
                        Text(
                            text = "Tip: ${session.tacticsHint} (tap to dismiss)",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 2. Center Battlefield Canvas (EarthBound Psychedelic Backdrop + Retro Sprites + VFX)
                Surface(
                    color = RetroFrameOuter,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, RetroBorderCream),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 210.dp)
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

                            val heroPos = Offset(size.width * 0.25f, size.height * 0.64f)
                            val compPos = Offset(size.width * 0.14f, size.height * 0.45f)
                            val enemyPos = Offset(size.width * 0.72f, size.height * 0.56f)
                            val spriteScale = (size.height / 245f).coerceIn(0.85f, 1.55f)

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
                                guarding = isGuarding,
                                koAlpha = if (turnPhase == BattleTurnPhase.DEFEAT) 0.28f else 1f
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
                                koAlpha = if (turnPhase == BattleTurnPhase.VICTORY) 0.18f else 1f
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

                        // Enemy Header HP Plate overlaid neatly in top-right of arena
                        Surface(
                            color = RetroFrameOuter.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (phaseTwoTriggered) EmberCoral else RetroBorderCream),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .widthIn(min = 148.dp, max = 210.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = session.foeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (phaseTwoTriggered) EmberCoral else GuildGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (phaseTwoTriggered) {
                                        Text("P2", style = MaterialTheme.typography.labelSmall, color = EmberCoral)
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (displayedFoeHp.toFloat() / session.foeMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (phaseTwoTriggered) EmberCoral else Color(0xFFFF7043),
                                    trackColor = Color(0xFF2B2D42)
                                )
                                Text(
                                    text = "HP $displayedFoeHp / ${session.foeMaxHp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        // Floor modifier badge (if active)
                        if (floorModifier != DungeonFloorModifier.NONE) {
                            Surface(
                                color = RetroFrameOuter.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AmethystArcane),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = floorModifier.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystArcane,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Floating battle damage / heal popups
                        popups.forEach { pop ->
                            val px = (pop.xFraction * canvasWidthPx).roundToInt() - 40
                            val py = (pop.yFraction * canvasHeightPx).roundToInt() - 18
                            Text(
                                text = pop.text,
                                style = if (pop.isCrit) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = pop.color,
                                modifier = Modifier.offset { IntOffset(px, py) }
                            )
                        }

                        // Victory / Defeat Retro Finisher Overlay
                        if (turnPhase == BattleTurnPhase.VICTORY || turnPhase == BattleTurnPhase.DEFEAT) {
                            val isVictory = turnPhase == BattleTurnPhase.VICTORY
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.62f))
                                    .testTag(if (isVictory) "battle_victory_finisher_overlay" else "battle_defeat_sequence_overlay"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = RetroFrameInner,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(2.5.dp, if (isVictory) GuildGold else EmberCoral),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isVictory) "YOU WON!" else "DEFEATED",
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Black,
                                            color = if (isVictory) GuildGold else EmberCoral
                                        )
                                        Text(
                                            text = if (isVictory) {
                                                "${hero.heroName} defeated ${session.foeName} in $turnCount turn(s)!"
                                            } else {
                                                "Retreat to Oakhaven to recover and sharpen your skills."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            textAlign = TextAlign.Center
                                        )
                                        Button(
                                            onClick = {
                                                onCombatFinished(isVictory, heroHp, heroStats.maxHp, potionsUsed)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isVictory) GuildGold else EmberCoral,
                                                contentColor = ObsidianBg
                                            ),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("battle_finisher_continue_button")
                                        ) {
                                            Text(if (isVictory) "Claim Spoils" else "Return to Safety")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Party Status Cards (EarthBound-style Hero + Beast plates)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = RetroFrameInner,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, if (isGuarding) AetherCyan else RetroBorderCream),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                if (isGuarding) {
                                    Text("GUARD", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("HP", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                LinearProgressIndicator(
                                    progress = { (displayedHeroHp.toFloat() / heroStats.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (displayedHeroHp < heroStats.maxHp * 0.3f) EmberCoral else EmeraldSage,
                                    trackColor = Color(0xFF2B2D42)
                                )
                                Text("$displayedHeroHp/${heroStats.maxHp}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("SP", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                LinearProgressIndicator(
                                    progress = { (heroSp.toFloat() / maxSp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = AetherCyan,
                                    trackColor = Color(0xFF2B2D42)
                                )
                                Text("$heroSp/$maxSp", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }

                    if (activeCreature != null) {
                        Surface(
                            color = RetroFrameInner,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, EmeraldSage),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = activeCreature.customName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldSage,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeCreature.element,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = if (beastCooldownTurns == 0) "Assist Ready" else "CD: $beastCooldownTurns turn(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (beastCooldownTurns == 0) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 4. Bottom Retro Command Menu OR Skills Picker
                Surface(
                    color = RetroFrameInner,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, RetroBorderCream),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (turnPhase == BattleTurnPhase.SKILLS_MENU) {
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
                                Text(
                                    text = "Choose Attack / Skill (${learnedSkills.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuildGold
                                )
                                OutlinedButton(
                                    onClick = { turnPhase = BattleTurnPhase.PLAYER_MENU },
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
                                    .heightIn(max = 180.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(learnedSkills, key = { it.id }) { skill ->
                                    val canCast = heroSp >= skill.spCost && (!skill.isBeastCommand || beastCooldownTurns == 0)
                                    Surface(
                                        color = if (canCast) Color(0xFF232B4A) else Color(0xFF1A1E2E),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (skill.ratingEval.isAtMaxCap) EmberCoral else if (canCast) ObsidianOutline else Color.DarkGray
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = canCast) { executeSkill(skill) }
                                            .testTag("battle_skill_${skill.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = skill.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (canCast) GuildGold else Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${skill.animationStyle.displayName} • ${if (skill.spCost == 0) "Free" else "${skill.spCost} SP"}" +
                                                        if (skill.isBeastCommand && beastCooldownTurns > 0) " • CD $beastCooldownTurns" else "",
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
                        val busy = turnPhase != BattleTurnPhase.PLAYER_MENU
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RetroCommandButton(
                                    label = "Attack",
                                    icon = Icons.Rounded.FlashOn,
                                    accent = GuildGold,
                                    enabled = !busy,
                                    onClick = { executeBasicAttack() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_attack")
                                )
                                RetroCommandButton(
                                    label = "Skills",
                                    icon = Icons.Rounded.AutoAwesome,
                                    accent = AmethystArcane,
                                    enabled = !busy,
                                    onClick = { turnPhase = BattleTurnPhase.SKILLS_MENU },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_skills")
                                )
                                RetroCommandButton(
                                    label = "Guard",
                                    icon = Icons.Rounded.Shield,
                                    accent = AetherCyan,
                                    enabled = !busy,
                                    onClick = { executeGuard() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_guard")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val beastSkill = learnedSkills.firstOrNull { it.isBeastCommand }
                                RetroCommandButton(
                                    label = if (beastSkill != null) "Beast" else "No Beast",
                                    icon = Icons.Rounded.Pets,
                                    accent = EmeraldSage,
                                    enabled = !busy && beastSkill != null && beastCooldownTurns == 0,
                                    onClick = { beastSkill?.let { executeSkill(it) } },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_beast")
                                )
                                RetroCommandButton(
                                    label = "Elixir ($potionsLeft)",
                                    icon = Icons.Rounded.LocalHospital,
                                    accent = EmeraldSage,
                                    enabled = !busy && potionsLeft > 0,
                                    onClick = { executeElixir() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_item")
                                )
                                RetroCommandButton(
                                    label = "Run",
                                    icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                                    accent = EmberCoral,
                                    enabled = !busy,
                                    onClick = onCancelRetreat,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("battle_cmd_run")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RetroCommandButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (enabled) Color(0xFF232B4A) else Color(0xFF171B2B),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, if (enabled) accent else Color(0xFF394058)),
        modifier = modifier
            .height(50.dp)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) accent else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (enabled) Color.White else Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
