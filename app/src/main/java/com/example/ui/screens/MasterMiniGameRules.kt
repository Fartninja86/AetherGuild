package com.example.ui.screens

import com.example.model.ProfessionType
import kotlin.math.abs

/**
 * Pure rules & pacing calculations for the four Watch Master mini-games.
 * Keeps timing windows, visual hit zones, and solvability math in one place
 * so animations stay readable and every 3/3 Master result is genuinely achievable.
 */
object MasterMiniGameRules {
    const val BASE_PROF_XP = 14
    const val BONUS_PROF_XP = 10
    const val BASE_AP = 6
    const val BONUS_AP = 6

    // Blacksmithing hammer & crucible constants (single source of truth for Canvas + hit check)
    const val BLACKSMITH_SWEET_MIN = 0.32f
    const val BLACKSMITH_SWEET_MAX = 0.68f
    const val BLACKSMITH_HEAT_MIN = 0.55f
    const val BLACKSMITH_HEAT_MAX = 0.92f

    // Alchemy constants (single source of truth for UI + completion check)
    const val ALCHEMY_PURITY_MIN = 70
    const val ALCHEMY_MISTAKE_PENALTY = 10
    const val ALCHEMY_MAX_MISTAKES_FOR_BONUS = 1

    // Beast-taming heartbeat ring band (single source of truth for Canvas + hit check)
    const val HEARTBEAT_BAND_MIN = 0.38f
    const val HEARTBEAT_BAND_MAX = 0.85f

    // Slow motion multiplier when the player toggles "Slow Motion"
    const val SLOW_MOTION_FACTOR = 1.55f

    fun blacksmithRequiredStrikes(heroLevel: Int): Int =
        (4 + (heroLevel / 3)).coerceIn(4, 7)

    fun blacksmithRequiredSweetHits(heroLevel: Int): Int =
        (2 + (heroLevel / 5)).coerceIn(2, 4)

    fun blacksmithRequiredHeatedStrikes(heroLevel: Int): Int =
        if (heroLevel >= 6) 3 else 2

    fun blacksmithHammerSweepMs(heroLevel: Int, slowMotion: Boolean): Int {
        val base = (2400L - (heroLevel * 60L)).coerceAtLeast(1650L)
        return if (slowMotion) (base * SLOW_MOTION_FACTOR).toInt() else base.toInt()
    }

    fun blacksmithHeatDecayPerTick(heroLevel: Int, slowMotion: Boolean): Float {
        // Tick is 220ms (~4.5 ticks/s): ~3.1%/s at Lv.1, ~4.8%/s at high levels.
        val base = (0.007f + heroLevel * 0.0004f).coerceAtMost(0.012f)
        return if (slowMotion) base * 0.55f else base
    }

    fun isBlacksmithSweetSpot(cursor: Float): Boolean =
        cursor in BLACKSMITH_SWEET_MIN..BLACKSMITH_SWEET_MAX

    fun isBlacksmithHeatInZone(heat: Float): Boolean =
        heat in BLACKSMITH_HEAT_MIN..BLACKSMITH_HEAT_MAX

    fun blacksmithFeedback(cursor: Float): String {
        return when {
            isBlacksmithSweetSpot(cursor) -> "PERFECT SWEET SPOT! Strike landed right in the glowing center."
            cursor < BLACKSMITH_SWEET_MIN -> "A bit early (${((BLACKSMITH_SWEET_MIN - cursor) * 100).toInt()}% left of zone). Wait for the orb to turn green!"
            else -> "A bit late (${((cursor - BLACKSMITH_SWEET_MAX) * 100).toInt()}% past zone). Tap as the orb enters the gold band!"
        }
    }

    fun alchemyMaxRounds(heroLevel: Int): Int = if (heroLevel >= 4) 3 else 2

    fun alchemyStepHighlightMs(slowMotion: Boolean): Long =
        if (slowMotion) 1400L else 950L

    fun alchemyEarnedBonus(mistakes: Int): Boolean =
        mistakes <= ALCHEMY_MAX_MISTAKES_FOR_BONUS

    fun alchemyEarnedMasterSphere(purity: Int): Boolean =
        purity >= ALCHEMY_PURITY_MIN

    /**
     * Exact minimum number of clockwise 90° rotations to align (inner, middle, outer) to (0, 0, 0)
     * when rotating Middle also advances Inner by +1 step.
     */
    fun runeMinMoves(startInner: Int, startMiddle: Int, startOuter: Int): Int {
        val mMoves = (4 - (startMiddle % 4)) % 4
        val innerAfterMiddle = (startInner + mMoves) % 4
        val iMoves = (4 - innerAfterMiddle) % 4
        val oMoves = (4 - (startOuter % 4)) % 4
        return mMoves + iMoves + oMoves
    }

    /**
     * Guaranteed-solvable rotation limit based on exact mathematical minimum moves plus buffer.
     */
    fun runeRotationLimit(
        heroLevel: Int,
        startInner: Int,
        startMiddle: Int,
        startOuter: Int
    ): Int {
        val minMoves = runeMinMoves(startInner, startMiddle, startOuter)
        val buffer = if (heroLevel >= 6) 2 else 3
        return minMoves + buffer
    }

    fun runeEarnedResonance(ringJustAligned: String, rotationsUsed: Int, minMoves: Int): Boolean =
        ringJustAligned == "outer" || rotationsUsed <= (minMoves + 1)

    fun runeAnimationMs(slowMotion: Boolean): Int =
        if (slowMotion) 820 else 520

    fun beastRequiredMoods(totalCues: Int): Int =
        (totalCues - 1).coerceAtLeast(1)

    fun beastRequiredPulses(heroLevel: Int): Int =
        if (heroLevel >= 8) 3 else 2

    fun beastPulseDurationMs(heroLevel: Int, slowMotion: Boolean): Int {
        val base = (2400L - (heroLevel * 45L)).coerceAtLeast(1800L)
        return if (slowMotion) (base * SLOW_MOTION_FACTOR).toInt() else base.toInt()
    }

    fun isInHeartbeatBand(pulse: Float): Boolean =
        pulse in HEARTBEAT_BAND_MIN..HEARTBEAT_BAND_MAX

    data class MasterRewardTier(
        val tierLabel: String,
        val requirement: String,
        val rewardSummary: String
    )

    fun rewardTiersFor(profession: ProfessionType): List<MasterRewardTier> = when (profession) {
        ProfessionType.BLACKSMITHING -> listOf(
            MasterRewardTier("1/3", "Finish all strikes", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Hit Sweet-Spot target", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Final strike or 2+ hits in 55–92% Heat", "+1 Power Sphere")
        )
        ProfessionType.ALCHEMY -> listOf(
            MasterRewardTier("1/3", "Distill every batch", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "At most 1 wrong reagent", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Keep Purity at $ALCHEMY_PURITY_MIN%+", "+1 Elixir & +1 Mana Sphere")
        )
        ProfessionType.RUNE_INSCRIPTION -> listOf(
            MasterRewardTier("1/3", "Align all 3 rings North", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Stay within Par rotations", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Finish Outer last OR near-optimal turns", "+1 Key Sphere")
        )
        ProfessionType.BEAST_TAMING -> listOf(
            MasterRewardTier("1/3", "Finish all mood cues", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Calm almost every creature (1 slip ok)", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Sync 2+ taps in the Gold Ring", "+1 Ability Sphere & +6% Bond")
        )
    }

    fun masterInsightSummary(profession: ProfessionType): String = when (profession) {
        ProfessionType.BLACKSMITHING -> "Master Insight: +1 Power Sphere"
        ProfessionType.ALCHEMY -> "Master Insight: +1 Elixir & +1 Mana Sphere"
        ProfessionType.RUNE_INSCRIPTION -> "Master Insight: +1 Key Sphere"
        ProfessionType.BEAST_TAMING -> "Master Insight: +1 Ability Sphere & +6% Bond"
    }

    fun fallbackMasterInsight(profession: ProfessionType, score: Int, rewardLabel: String): String = when (profession) {
        ProfessionType.BLACKSMITHING ->
            "${profession.masterName} nods over the glowing anvil ($score/3). \"Balance heat between steel and breath—every steady hammer fall carries your resolve.\" ($rewardLabel)"
        ProfessionType.ALCHEMY ->
            "${profession.masterName} swirls a shimmering vial ($score/3). \"Patience distills what haste clouds. Watch the sequence and your essence stays pure.\" ($rewardLabel)"
        ProfessionType.RUNE_INSCRIPTION ->
            "${profession.masterName} traces the golden seal ($score/3). \"Align inner currents before locking the outer ring, and the sigil answers effortlessly.\" ($rewardLabel)"
        ProfessionType.BEAST_TAMING ->
            "${profession.masterName} lowers her lantern softly ($score/3). \"Gentle stillness speaks louder than commands—sync your pulse and creatures trust you.\" ($rewardLabel)"
    }

    fun masterTipFor(profession: ProfessionType): String = when (profession) {
        ProfessionType.BLACKSMITHING ->
            "Use Pump Bellows (+12%) and Vent Heat (-12%) to hold 55–92% Heat, then tap Strike when the orb turns emerald green."
        ProfessionType.ALCHEMY ->
            "Use Peek Formula freely anytime. You can make 1 slip and still earn Bonus XP & AP, and 70%+ Purity still earns the Sphere!"
        ProfessionType.RUNE_INSCRIPTION ->
            "Use Undo or Reset anytime for free. Solve Middle first, then Inner, then Outer last for Resonance (+1 Key Sphere)."
        ProfessionType.BEAST_TAMING ->
            "Choose the gentlest calming gesture—1 slip is forgiven! Tap while the pulsing ring glows emerald green inside the gold band."
    }
}
