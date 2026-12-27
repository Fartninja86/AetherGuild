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
    const val BLACKSMITH_SWEET_MIN = 0.34f
    const val BLACKSMITH_SWEET_MAX = 0.66f
    const val BLACKSMITH_HEAT_MIN = 0.65f
    const val BLACKSMITH_HEAT_MAX = 0.90f

    // Beast-taming heartbeat ring band (single source of truth for Canvas + hit check)
    const val HEARTBEAT_BAND_MIN = 0.42f
    const val HEARTBEAT_BAND_MAX = 0.82f

    // Slow motion multiplier when the player toggles "Slow Motion"
    const val SLOW_MOTION_FACTOR = 1.55f

    fun blacksmithRequiredStrikes(heroLevel: Int): Int =
        (4 + (heroLevel / 3)).coerceIn(4, 7)

    fun blacksmithRequiredSweetHits(heroLevel: Int): Int =
        (3 + (heroLevel / 4)).coerceIn(3, 5)

    fun blacksmithHammerSweepMs(heroLevel: Int, slowMotion: Boolean): Int {
        val base = (2400L - (heroLevel * 60L)).coerceAtLeast(1650L)
        return if (slowMotion) (base * SLOW_MOTION_FACTOR).toInt() else base.toInt()
    }

    fun blacksmithHeatDecayPerTick(heroLevel: Int, slowMotion: Boolean): Float {
        // Tick is 220ms (~4.5 ticks/s): ~3.6%/s at Lv.1, ~5.5%/s at high levels.
        val base = (0.008f + heroLevel * 0.0005f).coerceAtMost(0.015f)
        return if (slowMotion) base * 0.6f else base
    }

    fun isBlacksmithSweetSpot(cursor: Float): Boolean =
        cursor in BLACKSMITH_SWEET_MIN..BLACKSMITH_SWEET_MAX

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
        val buffer = if (heroLevel >= 6) 1 else 2
        return minMoves + buffer
    }

    fun runeAnimationMs(slowMotion: Boolean): Int =
        if (slowMotion) 820 else 520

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
            MasterRewardTier("2/3", "Land enough Sweet-Spots", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Final strike at 65–90% Heat", "+1 Power Sphere")
        )
        ProfessionType.ALCHEMY -> listOf(
            MasterRewardTier("1/3", "Distill every batch", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Zero wrong reagents", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Keep Purity at 80%+", "+1 Elixir & +1 Mana Sphere")
        )
        ProfessionType.RUNE_INSCRIPTION -> listOf(
            MasterRewardTier("1/3", "Align all 3 rings North", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Stay within Par rotations", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Lock Outer ring very last", "+1 Key Sphere")
        )
        ProfessionType.BEAST_TAMING -> listOf(
            MasterRewardTier("1/3", "Finish all mood cues", "+$BASE_PROF_XP XP, +$BASE_AP AP"),
            MasterRewardTier("2/3", "Choose every calming mood", "+$BONUS_PROF_XP Bonus XP, +$BONUS_AP AP"),
            MasterRewardTier("3/3", "Tap inside the Gold Ring", "+1 Ability Sphere & +6% Bond")
        )
    }

    fun masterTipFor(profession: ProfessionType): String = when (profession) {
        ProfessionType.BLACKSMITHING ->
            "Keep Heat above 75% before your final strike, then tap when the orb turns emerald green inside the gold band."
        ProfessionType.ALCHEMY ->
            "Study the glowing order as long as you need before tapping Brew Now. Use Peek Formula anytime if you forget a step."
        ProfessionType.RUNE_INSCRIPTION ->
            "Always solve Middle first (it also rotates Inner), then finish Inner, and tap Outer last to trigger Resonance."
        ProfessionType.BEAST_TAMING ->
            "Read the creature's mood first—there is no timer! Then wait until the pulsing ring glows emerald green before tapping."
    }
}
