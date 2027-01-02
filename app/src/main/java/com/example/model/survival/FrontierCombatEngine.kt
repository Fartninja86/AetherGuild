package com.example.model.survival

import com.example.model.FfActionCombatEngine
import com.example.model.FfElement
import com.example.model.HeroClass
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * The 3 unified real-time Frontier combat actions.
 */
enum class FrontierCombatAction(
    val label: String,
    val baseApCost: Int,
    val shortHint: String
) {
    STRIKE_FINISHER("Strike", 6, "3-hit chain → Finisher"),
    GUARD_DODGE("Guard", 5, "Timed parry refunds AP"),
    CHARTER_SKILL("Charter", 18, "Law-tuned heavy skill")
}

/**
 * The 4-state Frontier enemy AI machine.
 */
enum class FrontierEnemyAiState(val displayLabel: String) {
    PATROL("Patrolling"),
    TELEGRAPH("Telegraph!"),
    STRIKE_RECOVER("Strike / Recover"),
    LEASH("Leashing")
}

enum class FrontierCombatOutcome {
    ONGOING,
    VICTORY,
    DEFEAT,
    LEASHED_ESCAPE
}

data class FrontierCombatState(
    val sectorId: String,
    val foeName: String,
    val foeHp: Int,
    val foeMaxHp: Int,
    val foeAtk: Int,
    val foeDef: Int,
    val heroHp: Int,
    val heroMaxHp: Int,
    val heroAp: Int,
    val maxAp: Int,
    val comboStep: Int = 0, // 0..3
    val stagger: Float = 0f, // 0..100
    val isStaggered: Boolean = false,
    val staggerTimerSec: Float = 0f,
    val enemyState: FrontierEnemyAiState = FrontierEnemyAiState.PATROL,
    val enemyStateTimerSec: Float = 1.6f,
    val enemyDistanceMeters: Float = 6.0f,
    val guardActiveSec: Float = 0f,
    val lastActionEvent: String = "Engage with Strike, Guard, or Charter Skill.",
    val perfectParries: Int = 0,
    val hitstopMs: Long = 0L,
    val shakeIntensity: Float = 0f,
    val outcome: FrontierCombatOutcome = FrontierCombatOutcome.ONGOING
)

/**
 * Pure JVM Frontier Combat Engine built directly on top of [FfActionCombatEngine]
 * so combat rules stay unified on one real-time action spine:
 * - 3 actions: Strike/Finisher, Guard/Dodge (with timed-guard AP refund), 1 Charter Skill.
 * - 4-state enemy AI: Patrol, Telegraph, Strike/Recover, Leash.
 * - Uses the shared AP pool with zero passive out-of-combat regen.
 */
object FrontierCombatEngine {
    const val TIMED_PARRY_AP_REFUND = 16
    const val FINISHER_AP_REFUND = 8
    const val LEASH_DISTANCE_METERS = 22f
    const val HERO_BASE_ATK = 24
    const val HERO_BASE_DEF = 10
    const val HERO_BASE_SPD = 14

    fun startEncounter(snapshot: FrontierSnapshot): FrontierCombatState {
        val sector = snapshot.currentSector
        return FrontierCombatState(
            sectorId = sector.sectorId,
            foeName = sector.foeName,
            foeHp = sector.foeBaseHp,
            foeMaxHp = sector.foeBaseHp,
            foeAtk = sector.foeBaseAtk,
            foeDef = sector.foeBaseDef,
            heroHp = snapshot.heroHp,
            heroMaxHp = snapshot.maxHp,
            heroAp = snapshot.heroAp,
            maxAp = snapshot.maxAp,
            enemyState = FrontierEnemyAiState.PATROL,
            enemyStateTimerSec = 1.3f,
            enemyDistanceMeters = 5.5f,
            lastActionEvent = "${sector.foeName} patrols ${sector.landmark} (${sector.scar.displayName})."
        )
    }

    fun apCostFor(action: FrontierCombatAction, snapshot: FrontierSnapshot): Int {
        val raceMult = FrontierApTraversal.raceCostMultiplier(snapshot.heroRace)
        val raw = (action.baseApCost * raceMult * snapshot.currentSector.apModifier)
        val discounted = if (action == FrontierCombatAction.CHARTER_SKILL) {
            raw - snapshot.charterSkillApDiscount
        } else {
            raw
        }
        return discounted.roundToInt().coerceAtLeast(if (action == FrontierCombatAction.GUARD_DODGE) 3 else 4)
    }

    fun performAction(
        state: FrontierCombatState,
        snapshot: FrontierSnapshot,
        action: FrontierCombatAction,
        heroClass: HeroClass = HeroClass.AETHERBLADE,
        rng: Random = Random(snapshot.baseMapSeed + state.foeHp + state.comboStep)
    ): FrontierCombatState {
        if (state.outcome != FrontierCombatOutcome.ONGOING) return state
        val cost = apCostFor(action, snapshot)
        if (state.heroAp < cost) {
            // Deterministic low-AP guard/stumble safety instead of dead-locking input
            return when (action) {
                FrontierCombatAction.GUARD_DODGE -> state.copy(
                    guardActiveSec = 0.45f,
                    lastActionEvent = "0-AP desperate brace — reduced guard raised.",
                    shakeIntensity = 2f
                )
                else -> state.copy(
                    heroAp = state.heroAp,
                    lastActionEvent = "Need $cost AP for ${action.label} — time a Guard to refund +$TIMED_PARRY_AP_REFUND AP!"
                )
            }
        }

        val tactics = FfActionCombatEngine.resolveFoeTactics(
            foeName = state.foeName,
            isArena = false,
            isBoss = state.sectorId == "rift_bastion"
        )
        val remainingAp = (state.heroAp - cost).coerceAtLeast(0)

        return when (action) {
            FrontierCombatAction.STRIKE_FINISHER -> {
                val nextStep = if (state.comboStep >= 3) 1 else state.comboStep + 1
                val hit = FfActionCombatEngine.computeComboHit(
                    comboStep = nextStep,
                    heroAtk = HERO_BASE_ATK + (snapshot.gearTier - 1) * 5,
                    heroSpd = HERO_BASE_SPD,
                    foeDef = state.foeDef,
                    tactics = tactics,
                    isStaggered = state.isStaggered,
                    isScanned = true,
                    heroClass = heroClass,
                    rng = rng
                )
                val nextFoeHp = (state.foeHp - hit.damage).coerceAtLeast(0)
                val staggerRes = FfActionCombatEngine.advanceStagger(state.stagger, hit.staggerGain, state.isStaggered)
                val refund = if (nextStep == 3) FINISHER_AP_REFUND else 0
                val nextAp = (remainingAp + refund).coerceAtMost(state.maxAp)
                val won = nextFoeHp <= 0
                val tag = if (nextStep == 3) "FINISHER (+${refund} AP)" else "Strike $nextStep/3"
                val breakNote = if (staggerRes.triggeredBreak) " • STAGGER BREAK!" else ""
                state.copy(
                    foeHp = nextFoeHp,
                    heroAp = nextAp,
                    comboStep = nextStep,
                    stagger = staggerRes.newValue,
                    isStaggered = state.isStaggered || staggerRes.triggeredBreak,
                    staggerTimerSec = if (staggerRes.triggeredBreak) FfActionCombatEngine.STAGGER_DURATION_SEC else state.staggerTimerSec,
                    enemyDistanceMeters = 3.2f,
                    hitstopMs = if (nextStep == 3 || staggerRes.triggeredBreak) 75L else 30L,
                    shakeIntensity = if (nextStep == 3 || hit.isCrit) 9f else 4f,
                    lastActionEvent = "$tag hits for ${hit.damage}$breakNote",
                    outcome = if (won) FrontierCombatOutcome.VICTORY else FrontierCombatOutcome.ONGOING
                )
            }

            FrontierCombatAction.GUARD_DODGE -> {
                val timedParry = state.enemyState == FrontierEnemyAiState.TELEGRAPH
                val extraRefund = if (snapshot.activeLaws.any { it.lawId == SurvivalLawId.SPARE_STEEL }) 4 else 0
                if (timedParry) {
                    val refund = TIMED_PARRY_AP_REFUND + extraRefund
                    val nextAp = (remainingAp + refund).coerceAtMost(state.maxAp)
                    val staggerRes = FfActionCombatEngine.advanceStagger(
                        state.stagger,
                        FfActionCombatEngine.PARRY_STAGGER_GAIN,
                        state.isStaggered
                    )
                    state.copy(
                        heroAp = nextAp,
                        guardActiveSec = FfActionCombatEngine.PARRY_ACTIVE_SEC,
                        perfectParries = state.perfectParries + 1,
                        stagger = staggerRes.newValue,
                        isStaggered = state.isStaggered || staggerRes.triggeredBreak,
                        staggerTimerSec = if (staggerRes.triggeredBreak) FfActionCombatEngine.STAGGER_DURATION_SEC else state.staggerTimerSec,
                        enemyState = FrontierEnemyAiState.STRIKE_RECOVER,
                        enemyStateTimerSec = 1.4f,
                        hitstopMs = 85L,
                        shakeIntensity = 10f,
                        lastActionEvent = "PERFECT PARRY! +$refund AP refunded • ${state.foeName} staggered!"
                    )
                } else {
                    state.copy(
                        heroAp = remainingAp,
                        guardActiveSec = FfActionCombatEngine.PARRY_ACTIVE_SEC,
                        hitstopMs = 0L,
                        shakeIntensity = 2f,
                        lastActionEvent = "Guard stance raised — time it on Telegraph for +$TIMED_PARRY_AP_REFUND AP!"
                    )
                }
            }

            FrontierCombatAction.CHARTER_SKILL -> {
                val hit = FfActionCombatEngine.computeSkillHit(
                    offensiveStat = HERO_BASE_ATK + (snapshot.gearTier - 1) * 7,
                    powerMultiplier = 1.85f,
                    skillElement = tactics.weakness,
                    isAtMaxCap = false,
                    foeDef = state.foeDef,
                    tactics = tactics,
                    isStaggered = state.isStaggered,
                    isScanned = true,
                    rng = rng
                )
                val nextFoeHp = (state.foeHp - hit.damage).coerceAtLeast(0)
                val staggerRes = FfActionCombatEngine.advanceStagger(state.stagger, hit.staggerGain, state.isStaggered)
                val won = nextFoeHp <= 0
                state.copy(
                    foeHp = nextFoeHp,
                    heroAp = remainingAp,
                    comboStep = 0,
                    stagger = staggerRes.newValue,
                    isStaggered = state.isStaggered || staggerRes.triggeredBreak,
                    staggerTimerSec = if (staggerRes.triggeredBreak) FfActionCombatEngine.STAGGER_DURATION_SEC else state.staggerTimerSec,
                    hitstopMs = 95L,
                    shakeIntensity = 12f,
                    lastActionEvent = "CHARTER SKILL (${tactics.weakness.displayName}) deals ${hit.damage}${if (staggerRes.triggeredBreak) " • BREAK!" else "!"}",
                    outcome = if (won) FrontierCombatOutcome.VICTORY else FrontierCombatOutcome.ONGOING
                )
            }
        }
    }

    /**
     * Advances the 4-state enemy AI (`PATROL` → `TELEGRAPH` → `STRIKE_RECOVER` → `PATROL` or `LEASH`).
     */
    fun tickEnemyAi(
        state: FrontierCombatState,
        dtSec: Float,
        heroPulledBackMeters: Float = 0f,
        rng: Random = Random(state.foeHp + (dtSec * 1000).toInt())
    ): FrontierCombatState {
        if (state.outcome != FrontierCombatOutcome.ONGOING) return state
        val dt = dtSec.coerceIn(0f, 0.25f)
        val nextGuard = (state.guardActiveSec - dt).coerceAtLeast(0f)
        val nextDist = (state.enemyDistanceMeters + heroPulledBackMeters).coerceIn(1.5f, 30f)

        // Leash check when player disengages past tether radius
        if (nextDist >= LEASH_DISTANCE_METERS && state.enemyState != FrontierEnemyAiState.LEASH) {
            return state.copy(
                guardActiveSec = nextGuard,
                enemyDistanceMeters = nextDist,
                enemyState = FrontierEnemyAiState.LEASH,
                enemyStateTimerSec = 1.1f,
                lastActionEvent = "${state.foeName} breaks pursuit and leashes back."
            )
        }

        // Stagger pause
        if (state.isStaggered) {
            val left = (state.staggerTimerSec - dt).coerceAtLeast(0f)
            return if (left <= 0f) {
                state.copy(
                    guardActiveSec = nextGuard,
                    enemyDistanceMeters = nextDist,
                    isStaggered = false,
                    stagger = 0f,
                    staggerTimerSec = 0f,
                    enemyState = FrontierEnemyAiState.PATROL,
                    enemyStateTimerSec = 1.4f,
                    lastActionEvent = "${state.foeName} recovers stance."
                )
            } else {
                state.copy(
                    guardActiveSec = nextGuard,
                    enemyDistanceMeters = nextDist,
                    staggerTimerSec = left
                )
            }
        }

        val timer = state.enemyStateTimerSec - dt
        if (timer > 0f) {
            return state.copy(
                guardActiveSec = nextGuard,
                enemyDistanceMeters = nextDist,
                enemyStateTimerSec = timer,
                shakeIntensity = (state.shakeIntensity - dt * 20f).coerceAtLeast(0f),
                hitstopMs = 0L
            )
        }

        return when (state.enemyState) {
            FrontierEnemyAiState.PATROL -> state.copy(
                guardActiveSec = nextGuard,
                enemyDistanceMeters = nextDist.coerceAtMost(7f),
                enemyState = FrontierEnemyAiState.TELEGRAPH,
                enemyStateTimerSec = FfActionCombatEngine.TELEGRAPH_DURATION_SEC,
                lastActionEvent = "⚠ ${state.foeName} telegraphs a heavy lunge — tap GUARD!"
            )

            FrontierEnemyAiState.TELEGRAPH -> {
                val dodging = nextGuard > 0f
                val dmg = FfActionCombatEngine.computeIncomingEnemyDamage(
                    foeAtk = state.foeAtk,
                    heroDef = HERO_BASE_DEF,
                    phaseTwo = state.foeHp < state.foeMaxHp / 2,
                    isTrainingDummy = false,
                    perfectParry = false,
                    dodging = dodging,
                    rng = rng
                )
                val nextHp = (state.heroHp - dmg).coerceAtLeast(0)
                val lost = nextHp <= 0
                state.copy(
                    heroHp = nextHp,
                    guardActiveSec = nextGuard,
                    enemyDistanceMeters = nextDist,
                    enemyState = FrontierEnemyAiState.STRIKE_RECOVER,
                    enemyStateTimerSec = 1.25f,
                    shakeIntensity = if (dodging) 4f else 11f,
                    hitstopMs = if (dodging) 25L else 60L,
                    lastActionEvent = if (dodging) {
                        "Glanced hit (-$dmg HP)! Enemy recovering."
                    } else {
                        "${state.foeName} strikes for -$dmg HP!"
                    },
                    outcome = if (lost) FrontierCombatOutcome.DEFEAT else FrontierCombatOutcome.ONGOING
                )
            }

            FrontierEnemyAiState.STRIKE_RECOVER -> state.copy(
                guardActiveSec = nextGuard,
                enemyDistanceMeters = nextDist,
                enemyState = FrontierEnemyAiState.PATROL,
                enemyStateTimerSec = 1.35f,
                lastActionEvent = "${state.foeName} circles into Patrol."
            )

            FrontierEnemyAiState.LEASH -> state.copy(
                guardActiveSec = 0f,
                enemyDistanceMeters = 5.5f,
                enemyState = FrontierEnemyAiState.PATROL,
                enemyStateTimerSec = 1.2f,
                lastActionEvent = "Disengaged cleanly from ${state.foeName}.",
                outcome = FrontierCombatOutcome.LEASHED_ESCAPE
            )
        }
    }
}
