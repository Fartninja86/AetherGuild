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

    /**
     * Validates and clamps outgoing hero update payloads to strictly match `firestore.rules`
     * constraints so legacy/oversized saves or accidental unbounded mutations never cause
     * cascading `PERMISSION_DENIED` errors.
     */
    fun sanitizeHeroUpdates(
        fields: Map<String, Any>,
        fallbackStartNodeId: String = "ab_start"
    ): Map<String, Any> {
        val out = mutableMapOf<String, Any>()
        fields.forEach { (key, value) ->
            when (key) {
                "userId", "createdAt" -> Unit // immutable per firestore.rules
                "heroName" -> {
                    val clean = (value as? String)?.trim()?.take(32).orEmpty()
                    if (clean.isNotEmpty()) out[key] = clean
                }
                "heroClass" -> {
                    val raw = value as? String ?: return@forEach
                    out[key] = HeroClass.fromRaw(raw).name
                }
                "townDayPhase" -> {
                    val raw = value as? String ?: return@forEach
                    out[key] = TownDayPhase.fromRaw(raw).name
                }
                "activeNodeId" -> {
                    val clean = (value as? String)?.trim()?.take(64).orEmpty()
                        .ifEmpty { fallbackStartNodeId.take(64).ifEmpty { "ab_start" } }
                    out[key] = clean
                }
                "activeCreatureId" -> {
                    out[key] = ((value as? String) ?: "").take(128)
                }
                "unlockedNodeIds" -> {
                    val rawList = (value as? List<*>)
                        ?.mapNotNull { (it as? String)?.trim()?.take(64) }
                        ?.filter { it.isNotEmpty() }
                        .orEmpty()
                    val bounded = if (rawList.isEmpty()) {
                        listOf(fallbackStartNodeId.ifBlank { "ab_start" })
                    } else {
                        mergeTokens(rawList, maxTotal = SAFE_MAX_TOKENS)
                    }
                    out[key] = bounded
                }
                "level" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceAtLeast(1L) }
                "xp" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 1_000_000_000L) }
                "ap" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 100_000_000L) }
                "sphereLevels" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 1_000_000L) }
                "gold" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 100_000_000L) }
                "powerSpheres", "manaSpheres", "abilitySpheres" ->
                    (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 99_999L) }
                "keySpheres" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 9_999L) }
                "townTier" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(1L, 4L) }
                "dungeonsCleared", "arenaRating", "arenaWins" ->
                    (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 100_000L) }
                "blacksmithXp", "alchemyXp", "runeXp", "tamingXp" ->
                    (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 1_000_000L) }
                "potionsCount" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 999L) }
                "weaponTier", "charmTier" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(1L, 70L) }
                else -> Unit // drop any unknown field rejected by hasOnly() in firestore.rules
            }
        }
        return out
    }
}
