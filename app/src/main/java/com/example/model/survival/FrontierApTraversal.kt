package com.example.model.survival

import com.example.model.HeroRace
import kotlin.math.roundToInt

/**
 * The 5 unified AP-consuming Frontier traversal verbs.
 * Zero passive out-of-combat AP regen applies across all verbs.
 */
enum class FrontierTraversalVerb(
    val label: String,
    val baseApCost: Int,
    val fallbackKind: TraversalFailSafe,
    val distanceMeters: Float
) {
    RUN("Run", 6, TraversalFailSafe.STUMBLE_HALT, 12f),
    JUMP("Jump", 8, TraversalFailSafe.LOW_HOP_SLIP, 5f),
    CLIMB("Climb", 14, TraversalFailSafe.LEDGE_SLIP, 7f),
    SWIM("Swim", 12, TraversalFailSafe.SHORE_DRIFT, 9f),
    GLIDE("Glide", 10, TraversalFailSafe.SAFE_DESCENT, 16f)
}

/**
 * Deterministic 0-AP fail-safes that prevent mid-climb, mid-swim, or mid-glide soft-locks.
 */
enum class TraversalFailSafe(
    val label: String,
    val safePositionTag: String,
    val narration: String,
    val distanceFallbackMeters: Float,
    val hpScratchDamage: Int
) {
    NONE("Clear", "ACTIVE", "", 0f, 0),
    STUMBLE_HALT(
        label = "Braked Halt",
        safePositionTag = "GROUNDED_PATH",
        narration = "0 AP — momentum checked safely onto solid ground.",
        distanceFallbackMeters = 2f,
        hpScratchDamage = 0
    ),
    LOW_HOP_SLIP(
        label = "Short Scramble",
        safePositionTag = "GROUNDED_PATH",
        narration = "0 AP — hop falls short, boots land firmly on the lip.",
        distanceFallbackMeters = 1.5f,
        hpScratchDamage = 0
    ),
    LEDGE_SLIP(
        label = "Ledge Slip",
        safePositionTag = "BASE_LEDGE",
        narration = "0 AP — grip gives way; controlled slide back to the base ledge.",
        distanceFallbackMeters = -2f,
        hpScratchDamage = 4
    ),
    SHORE_DRIFT(
        label = "Shore Drift",
        safePositionTag = "NEAREST_SHORE",
        narration = "0 AP — current drifts you at low speed to the nearest shoreline.",
        distanceFallbackMeters = 1f,
        hpScratchDamage = 0
    ),
    SAFE_DESCENT(
        label = "Safe Descent",
        safePositionTag = "SOFT_LANDING",
        narration = "0 AP — wings/cloak flare into a slow controlled drop.",
        distanceFallbackMeters = 3f,
        hpScratchDamage = 2
    )
}

data class TraversalExecutionResult(
    val verb: FrontierTraversalVerb,
    val succeededFullAction: Boolean,
    val apSpent: Int,
    val remainingAp: Int,
    val remainingHp: Int,
    val failSafeTriggered: TraversalFailSafe,
    val safePositionTag: String,
    val deltaMeters: Float,
    val raceMultiplier: Float,
    val sectorMultiplier: Float,
    val feedbackText: String
)

/**
 * Pure JVM AP Traversal rules engine:
 * - Zero passive out-of-combat AP regen.
 * - Human = 1.0x baseline cost multiplier.
 * - Deterministic 0-AP fail-safes guarantee zero soft-locks.
 */
object FrontierApTraversal {

    /**
     * Human is strictly 1.0x baseline as required by Phase 1.3.
     */
    fun raceCostMultiplier(race: HeroRace): Float = when (race) {
        HeroRace.HUMAN -> 1.00f
        HeroRace.SYLVAN_ELF -> 0.88f
        HeroRace.IRONHEART_DWARF -> 1.08f
        HeroRace.DRAKKIN -> 0.96f
        HeroRace.STARBOUND_ASTRALI -> 0.92f
    }

    fun computeApCost(
        verb: FrontierTraversalVerb,
        race: HeroRace,
        sectorApModifier: Float
    ): Int {
        val raw = verb.baseApCost * raceCostMultiplier(race) * sectorApModifier.coerceIn(0.80f, 1.75f)
        return raw.roundToInt().coerceAtLeast(1)
    }

    /**
     * Explicit proof helper: out-of-combat passive regeneration is always 0 AP.
     */
    @Suppress("UNUSED_PARAMETER")
    fun passiveOutOfCombatApRegen(elapsedSeconds: Float): Int = 0

    fun execute(
        snapshot: FrontierSnapshot,
        verb: FrontierTraversalVerb
    ): Pair<FrontierSnapshot, TraversalExecutionResult> {
        val raceMult = raceCostMultiplier(snapshot.heroRace)
        val sectorMult = snapshot.currentSector.apModifier
        val cost = computeApCost(verb, snapshot.heroRace, sectorMult)

        return if (snapshot.heroAp >= cost) {
            val nextAp = (snapshot.heroAp - cost).coerceAtLeast(0)
            val feedback = "${verb.label} (-$cost AP • ${snapshot.heroRace.displayName} ${"%.2f".format(raceMult)}x) — $nextAp/${snapshot.maxAp} AP left."
            val updated = snapshot.copy(
                heroAp = nextAp,
                lastDispatchNote = feedback
            )
            updated to TraversalExecutionResult(
                verb = verb,
                succeededFullAction = true,
                apSpent = cost,
                remainingAp = nextAp,
                remainingHp = updated.heroHp,
                failSafeTriggered = TraversalFailSafe.NONE,
                safePositionTag = "ACTIVE",
                deltaMeters = verb.distanceMeters,
                raceMultiplier = raceMult,
                sectorMultiplier = sectorMult,
                feedbackText = feedback
            )
        } else {
            // Deterministic 0-AP fallback — spends whatever AP remains (down to 0), never soft-locks!
            val failSafe = verb.fallbackKind
            val nextHp = (snapshot.heroHp - failSafe.hpScratchDamage).coerceAtLeast(1)
            val spent = snapshot.heroAp // drain residual sliver cleanly to 0
            val feedback = "${failSafe.label}: ${failSafe.narration}"
            val updated = snapshot.copy(
                heroAp = 0,
                heroHp = nextHp,
                lastDispatchNote = feedback
            )
            updated to TraversalExecutionResult(
                verb = verb,
                succeededFullAction = false,
                apSpent = spent,
                remainingAp = 0,
                remainingHp = nextHp,
                failSafeTriggered = failSafe,
                safePositionTag = failSafe.safePositionTag,
                deltaMeters = failSafe.distanceFallbackMeters,
                raceMultiplier = raceMult,
                sectorMultiplier = sectorMult,
                feedbackText = feedback
            )
        }
    }
}
