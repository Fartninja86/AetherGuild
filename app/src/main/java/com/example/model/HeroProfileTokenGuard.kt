package com.example.model

/**
 * Safely merges and bounds `HeroProfile.unlockedNodeIds` without ever truncating
 * critical identity, progression, academy, guild, or stage tokens.
 */
object HeroProfileTokenGuard {
    const val SAFE_MAX_TOKENS = 600

    private val protectedPrefixes = listOf(
        "race_",
        "gender_",
        "seed_",
        "hero_seed:",
        "id_",
        "init_stage_",
        "init_aff_",
        "init_affinity_",
        "academy_",
        "acad_",
        "guild_",
        "g_sum_",
        "q_act_",
        "q_done_",
        "evt_done_",
        "lodging_",
        "school_",
        "asc_",
        "upg_",
        "drop_skill_",
        "beast_skill_",
        "skill_eval_",
        "stage_",
        "btd_",
        "quest_",
        "event_",
        "summon_",
        "insight_",
        "ab_",
        "vw_",
        "rs_",
        "ch_"
    )

    private val protectedExact = setOf(
        "academy_graduated",
        "guild_member",
        "beginner_supply_done"
    )

    fun isProtectedToken(token: String): Boolean =
        protectedExact.contains(token) || protectedPrefixes.any { token.startsWith(it) }

    fun mergeTokens(
        existing: List<String>,
        additions: List<String> = emptyList(),
        removals: Set<String> = emptySet(),
        maxTotal: Int = SAFE_MAX_TOKENS
    ): List<String> {
        val merged = (existing.filterNot { removals.contains(it) } + additions.filter { it.isNotBlank() })
            .distinct()
        if (merged.size <= maxTotal) return merged

        val (critical, regular) = merged.partition { isProtectedToken(it) }
        val remainingBudget = (maxTotal - critical.size).coerceAtLeast(0)
        return if (critical.size >= maxTotal) {
            critical.take(maxTotal)
        } else {
            critical + regular.takeLast(remainingBudget)
        }
    }
}
