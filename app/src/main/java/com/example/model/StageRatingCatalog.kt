package com.example.model

enum class MasteryStage(
    val code: String,
    val displayName: String,
    val colorHex: Long
) {
    F("F", "Stage F", 0xFF8C97A8),
    E("E", "Stage E", 0xFF7FA89B),
    D("D", "Stage D", 0xFF69B578),
    C("C", "Stage C", 0xFF4CC4B0),
    B("B", "Stage B", 0xFF48AEE6),
    A("A", "Stage A", 0xFF8E7CFF),
    S("S", "Stage S", 0xFFE3B341),
    SS("SS", "Stage SS", 0xFFFF884D),
    SSS("SSS", "Stage SSS", 0xFFFF5E7E)
}

enum class MasterySubLevel(
    val step: Int,
    val label: String
) {
    LOW(1, "Low"),
    MID(2, "Mid"),
    LATE(3, "Late"),
    PEAK(4, "Peak")
}

data class StageRating(
    val rank: Int,
    val stage: MasteryStage,
    val subLevel: MasterySubLevel
) {
    val shortLabel: String get() = "${stage.code} • ${subLevel.label}"
    val fullLabel: String get() = "Stage ${stage.code} (${subLevel.label})"
    val stepSummary: String get() = "Step ${subLevel.step}/4: ${subLevel.label}"

    fun nextRating(): StageRating? =
        if (rank >= StageRatingCatalog.MAX_STAGE_RANK) null else StageRatingCatalog.fromRank(rank + 1)

    fun nextAdvanceSummary(): String {
        val next = nextRating() ?: return "Pinnacle SSS • Peak Mastered"
        return if (subLevel == MasterySubLevel.PEAK) {
            "Peak -> Advances to Stage ${next.stage.code} (${next.subLevel.label})"
        } else {
            "Next -> ${next.shortLabel}"
        }
    }
}

object StageRatingCatalog {
    const val SUB_LEVELS_PER_STAGE = 4
    const val MAX_STAGE_RANK = 36 // 9 stages (F..SSS) x 4 sub-levels (Low, Mid, Late, Peak)
    const val XP_PER_PROFESSION_STEP = 40L

    val allRatings: List<StageRating> = buildList {
        MasteryStage.entries.forEach { stage ->
            MasterySubLevel.entries.forEach { sub ->
                val rank = stage.ordinal * SUB_LEVELS_PER_STAGE + sub.step
                add(StageRating(rank = rank, stage = stage, subLevel = sub))
            }
        }
    }

    fun fromRank(rank: Int): StageRating {
        val clamped = rank.coerceIn(1, MAX_STAGE_RANK)
        return allRatings[clamped - 1]
    }

    fun fromStage(stage: MasteryStage, subLevel: MasterySubLevel): StageRating =
        fromRank(stage.ordinal * SUB_LEVELS_PER_STAGE + subLevel.step)

    fun forProfessionXp(xp: Long): StageRating {
        val rank = ((xp.coerceAtLeast(0L) / XP_PER_PROFESSION_STEP).toInt() + 1).coerceIn(1, MAX_STAGE_RANK)
        return fromRank(rank)
    }

    fun professionProgressFraction(xp: Long): Float {
        val safeXp = xp.coerceAtLeast(0L)
        val maxXp = (MAX_STAGE_RANK - 1) * XP_PER_PROFESSION_STEP
        if (safeXp >= maxXp) return 1f
        return (safeXp % XP_PER_PROFESSION_STEP).toFloat() / XP_PER_PROFESSION_STEP.toFloat()
    }

    fun professionXpIntoStep(xp: Long): Long {
        val safeXp = xp.coerceAtLeast(0L)
        val maxXp = (MAX_STAGE_RANK - 1) * XP_PER_PROFESSION_STEP
        return if (safeXp >= maxXp) XP_PER_PROFESSION_STEP else safeXp % XP_PER_PROFESSION_STEP
    }

    /**
     * 36-step score thresholds starting at F • Low (0) and climbing smoothly to SSS • Peak (2600+).
     * Starter Lv.1 builds sit cleanly inside F • Low (< 220), advancing into Mid/Late/Peak as skills,
     * professions, equipment, and Dummy trials progress.
     */
    private val platformThresholds: IntArray = intArrayOf(
        0,    // 1:  F • Low
        220,  // 2:  F • Mid
        255,  // 3:  F • Late
        290,  // 4:  F • Peak
        330,  // 5:  E • Low
        375,  // 6:  E • Mid
        420,  // 7:  E • Late
        465,  // 8:  E • Peak
        515,  // 9:  D • Low
        565,  // 10: D • Mid
        620,  // 11: D • Late
        675,  // 12: D • Peak
        735,  // 13: C • Low
        795,  // 14: C • Mid
        860,  // 15: C • Late
        925,  // 16: C • Peak
        995,  // 17: B • Low
        1065, // 18: B • Mid
        1140, // 19: B • Late
        1215, // 20: B • Peak
        1295, // 21: A • Low
        1375, // 22: A • Mid
        1460, // 23: A • Late
        1545, // 24: A • Peak
        1635, // 25: S • Low
        1725, // 26: S • Mid
        1820, // 27: S • Late
        1915, // 28: S • Peak
        2015, // 29: SS • Low
        2115, // 30: SS • Mid
        2220, // 31: SS • Late
        2325, // 32: SS • Peak
        2435, // 33: SSS • Low
        2550, // 34: SSS • Mid
        2670, // 35: SSS • Late
        2800  // 36: SSS • Peak
    )

    fun minPlatformScoreForRank(rank: Int): Int =
        platformThresholds[rank.coerceIn(1, MAX_STAGE_RANK) - 1]

    fun forPlatformScore(score: Int): StageRating {
        var matchedRank = 1
        for (idx in platformThresholds.indices) {
            if (score >= platformThresholds[idx]) {
                matchedRank = idx + 1
            } else {
                break
            }
        }
        return fromRank(matchedRank)
    }

    fun platformStepProgress(score: Int, currentRank: Int): Float {
        if (currentRank >= MAX_STAGE_RANK) return 1f
        val floor = minPlatformScoreForRank(currentRank)
        val ceiling = minPlatformScoreForRank(currentRank + 1)
        val span = (ceiling - floor).coerceAtLeast(1)
        return ((score - floor).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }

    fun pointsToNextPlatformStep(score: Int, currentRank: Int): Int {
        if (currentRank >= MAX_STAGE_RANK) return 0
        return (minPlatformScoreForRank(currentRank + 1) - score).coerceAtLeast(0)
    }

    const val PREFIX_INIT_STAGE = "init_stage_r_"
    const val PREFIX_INIT_AFFINITY = "init_aff_"
    const val MAX_STARTING_STAGE_RANK = 8 // F • Low (1) through E • Peak (8)

    fun rollStartingStage(seed: Long = System.nanoTime()): StartingStageRoll {
        val rng = kotlin.random.Random(seed)
        // Weighted spread across F • Low (1) to E • Peak (8)
        val rollBucket = rng.nextInt(100)
        val rank = when {
            rollBucket < 18 -> 1 // F • Low
            rollBucket < 38 -> 2 // F • Mid
            rollBucket < 55 -> 3 // F • Late
            rollBucket < 69 -> 4 // F • Peak
            rollBucket < 80 -> 5 // E • Low
            rollBucket < 89 -> 6 // E • Mid
            rollBucket < 96 -> 7 // E • Late
            else -> 8            // E • Peak (rare prodigy roll!)
        }
        val affinities = StartingStageAffinity.entries
        val affinity = affinities[rng.nextInt(affinities.size)]
        return StartingStageRoll(rating = fromRank(rank), affinity = affinity)
    }

    fun resolveStartingStage(hero: HeroProfile): StartingStageRoll {
        var rawRank: Int? = null
        var rawAffinityId: String? = null
        for (token in hero.unlockedNodeIds) {
            if (rawRank == null && token.startsWith(PREFIX_INIT_STAGE)) {
                rawRank = token.removePrefix(PREFIX_INIT_STAGE).toIntOrNull()
            } else if (rawAffinityId == null && token.startsWith(PREFIX_INIT_AFFINITY)) {
                rawAffinityId = token.removePrefix(PREFIX_INIT_AFFINITY)
            }
            if (rawRank != null && rawAffinityId != null) break
        }

        if (rawRank != null) {
            val clampedRank = rawRank.coerceIn(1, MAX_STARTING_STAGE_RANK)
            val affinity = StartingStageAffinity.fromId(rawAffinityId) ?: StartingStageAffinity.STEADY
            return StartingStageRoll(rating = fromRank(clampedRank), affinity = affinity)
        }

        // Legacy/fixture heroes without rolled tokens receive a deterministic F-stage baseline.
        val positive = ("${hero.userId}:${hero.heroName}:${hero.heroClass}").hashCode() and 0x7FFFFFFF
        val rank = (positive % 4) + 1 // F • Low .. F • Peak
        val affinities = StartingStageAffinity.entries
        val affinity = affinities[(positive / 4) % affinities.size]
        return StartingStageRoll(rating = fromRank(rank), affinity = affinity)
    }

    fun buildStartingStageTokens(existing: List<String>, roll: StartingStageRoll): List<String> {
        val filtered = existing.filterNot {
            it.startsWith(PREFIX_INIT_STAGE) || it.startsWith(PREFIX_INIT_AFFINITY)
        }
        val newTokens = listOf(
            "$PREFIX_INIT_STAGE${roll.rating.rank.coerceIn(1, MAX_STARTING_STAGE_RANK)}",
            "$PREFIX_INIT_AFFINITY${roll.affinity.id}"
        )
        return HeroProfileTokenGuard.mergeTokens(filtered, newTokens)
    }
}

enum class StartingStageAffinity(
    val id: String,
    val label: String,
    val growthMultiplier: Float,
    val bonusSkillCapSteps: Int,
    val summary: String
) {
    STEADY(
        id = "steady",
        label = "Steady Foundation",
        growthMultiplier = 1.0f,
        bonusSkillCapSteps = 0,
        summary = "Balanced growth across all stages and disciplines."
    ),
    IRON_FOUNDATION(
        id = "iron",
        label = "Iron Foundation",
        growthMultiplier = 1.05f,
        bonusSkillCapSteps = 1,
        summary = "+1 max sub-level potential on martial & forge arts."
    ),
    SWIFT_BLOOM(
        id = "swift",
        label = "Swift Bloom",
        growthMultiplier = 1.12f,
        bonusSkillCapSteps = 0,
        summary = "Faster early-game skill stage climb (+12% growth)."
    ),
    HIDDEN_PRODIGY(
        id = "prodigy",
        label = "Hidden Prodigy",
        growthMultiplier = 1.18f,
        bonusSkillCapSteps = 1,
        summary = "Rare aptitude (+18% skill growth & +1 sub-level ceiling)."
    ),
    ASTRAL_SAVANT(
        id = "astral",
        label = "Astral Savant",
        growthMultiplier = 1.15f,
        bonusSkillCapSteps = 2,
        summary = "Cosmic resonance (+15% growth & +2 sub-level ceiling)."
    );

    companion object {
        private val byId: Map<String, StartingStageAffinity> = entries.associateBy { it.id }
        fun fromId(id: String?): StartingStageAffinity? = if (id == null) null else byId[id]
    }
}

data class StartingStageRoll(
    val rating: StageRating,
    val affinity: StartingStageAffinity
) {
    val summaryLine: String get() = "${rating.fullLabel} • ${affinity.label}"
}

data class SkillStageEvaluation(
    val currentRating: StageRating,
    val maxRating: StageRating,
    val isAtMaxCap: Boolean,
    val efficiencyNote: String
) {
    val capRatioLabel: String
        get() = if (isAtMaxCap) {
            "MAX • ${maxRating.shortLabel}"
        } else {
            "${currentRating.shortLabel} / MAX ${maxRating.shortLabel}"
        }

    val progressTowardCap: Float
        get() = if (maxRating.rank <= 0) 1f else (currentRating.rank.toFloat() / maxRating.rank.toFloat()).coerceIn(0.06f, 1f)
}

enum class BattleAnimationStyle(val displayName: String) {
    BASIC_STRIKE("Strike"),
    SLASH_ARC("Slash Arc"),
    HEAVY_SUNDER("Heavy Sunder"),
    CHRONO_BOLT("Chrono Bolt"),
    ASTRAL_NOVA("Astral Nova"),
    VERDANT_GALE("Verdant Gale"),
    RUNE_METEOR("Rune Meteor"),
    HEAL_BLOOM("Heal Bloom"),
    BEAST_ASSIST("Beast Rush"),
    GUARD_STANCE("Guard Ward"),
    ENEMY_STRIKE("Foe Strike");

    companion object {
        val byName: Map<String, BattleAnimationStyle> = entries.associateBy { it.name }
    }
}

