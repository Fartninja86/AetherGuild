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

    val ALLOWED_HERO_MUTABLE_KEYS = setOf(
        "heroName", "heroClass", "level", "xp", "ap", "sphereLevels",
        "gold", "powerSpheres", "manaSpheres", "abilitySpheres", "keySpheres",
        "activeNodeId", "unlockedNodeIds", "townTier", "townDayPhase",
        "dungeonsCleared", "arenaRating", "arenaWins", "activeCreatureId",
        "blacksmithXp", "alchemyXp", "runeXp", "tamingXp",
        "potionsCount", "weaponTier", "charmTier"
    )

    val ALLOWED_HERO_DOC_KEYS = ALLOWED_HERO_MUTABLE_KEYS + setOf("userId", "createdAt", "updatedAt")

    val ALLOWED_CREATURE_UPDATE_KEYS = setOf(
        "customName", "epithet", "lore", "personality",
        "level", "bond", "baseAtk", "baseDef", "baseSpd"
    )

    private val validElements = setOf("EMBER", "TIDE", "GALE", "STONE", "ASTRAL")
    private val invalidIdChars = Regex("[^a-zA-Z0-9_\\-]")

    fun sanitizeDocId(raw: String, fallback: String = "item"): String {
        val cleaned = raw.trim().replace(invalidIdChars, "_").take(128)
        return cleaned.ifEmpty { fallback.take(128).ifEmpty { "item" } }
    }

    /**
     * Builds a complete, rule-compliant mutable field map for repairing an existing hero
     * document in place (never modifies immutable `userId` or `createdAt`).
     */
    fun buildRepairedHeroMutableFields(
        existingDoc: Map<String, Any?>,
        pendingUpdates: Map<String, Any>,
        fallbackStartNodeId: String = "ab_start"
    ): Map<String, Any> {
        val heroClassRaw = (pendingUpdates["heroClass"] ?: existingDoc["heroClass"]) as? String
        val heroClass = HeroClass.fromRaw(heroClassRaw.orEmpty())
        val startNode = heroClass.startNodeId.ifBlank { fallbackStartNodeId.ifBlank { "ab_start" } }

        val mergedRaw = mutableMapOf<String, Any>()
        mergedRaw["heroName"] = ((existingDoc["heroName"] as? String)?.trim()?.take(32)?.ifEmpty { null }) ?: "Exile"
        mergedRaw["heroClass"] = heroClass.name
        mergedRaw["level"] = (existingDoc["level"] as? Number)?.toLong() ?: 1L
        mergedRaw["xp"] = (existingDoc["xp"] as? Number)?.toLong() ?: 0L
        mergedRaw["ap"] = (existingDoc["ap"] as? Number)?.toLong() ?: 0L
        mergedRaw["sphereLevels"] = (existingDoc["sphereLevels"] as? Number)?.toLong() ?: 0L
        mergedRaw["gold"] = (existingDoc["gold"] as? Number)?.toLong() ?: 0L
        mergedRaw["powerSpheres"] = (existingDoc["powerSpheres"] as? Number)?.toLong() ?: 0L
        mergedRaw["manaSpheres"] = (existingDoc["manaSpheres"] as? Number)?.toLong() ?: 0L
        mergedRaw["abilitySpheres"] = (existingDoc["abilitySpheres"] as? Number)?.toLong() ?: 0L
        mergedRaw["keySpheres"] = (existingDoc["keySpheres"] as? Number)?.toLong() ?: 0L
        mergedRaw["activeNodeId"] = ((existingDoc["activeNodeId"] as? String)?.trim()?.take(64)?.ifEmpty { null }) ?: startNode
        mergedRaw["unlockedNodeIds"] = (existingDoc["unlockedNodeIds"] as? List<*>) ?: listOf(startNode)
        mergedRaw["townTier"] = (existingDoc["townTier"] as? Number)?.toLong() ?: 1L
        mergedRaw["townDayPhase"] = TownDayPhase.fromRaw((existingDoc["townDayPhase"] as? String).orEmpty()).name
        mergedRaw["dungeonsCleared"] = (existingDoc["dungeonsCleared"] as? Number)?.toLong() ?: 0L
        mergedRaw["arenaRating"] = (existingDoc["arenaRating"] as? Number)?.toLong() ?: 1000L
        mergedRaw["arenaWins"] = (existingDoc["arenaWins"] as? Number)?.toLong() ?: 0L
        mergedRaw["activeCreatureId"] = ((existingDoc["activeCreatureId"] as? String) ?: "").take(128)
        mergedRaw["blacksmithXp"] = (existingDoc["blacksmithXp"] as? Number)?.toLong() ?: 0L
        mergedRaw["alchemyXp"] = (existingDoc["alchemyXp"] as? Number)?.toLong() ?: 0L
        mergedRaw["runeXp"] = (existingDoc["runeXp"] as? Number)?.toLong() ?: 0L
        mergedRaw["tamingXp"] = (existingDoc["tamingXp"] as? Number)?.toLong() ?: 0L
        mergedRaw["potionsCount"] = (existingDoc["potionsCount"] as? Number)?.toLong() ?: 0L
        mergedRaw["weaponTier"] = (existingDoc["weaponTier"] as? Number)?.toLong() ?: 1L
        mergedRaw["charmTier"] = (existingDoc["charmTier"] as? Number)?.toLong() ?: 1L

        pendingUpdates.forEach { (k, v) ->
            if (k in ALLOWED_HERO_MUTABLE_KEYS) mergedRaw[k] = v
        }
        return sanitizeHeroUpdates(mergedRaw, startNode)
    }

    fun sanitizeVillagerFields(
        villagerName: String,
        role: String,
        affinity: Long,
        lastChoiceSummary: String,
        memoryNotes: List<String>,
        lastDialogue: String
    ): Map<String, Any> {
        val cleanNotes = memoryNotes
            .map { it.trim().take(160) }
            .filter { it.isNotEmpty() }
            .takeLast(20)
        return mapOf(
            "villagerName" to villagerName.trim().take(50).ifEmpty { "Villager" },
            "role" to role.trim().take(60).ifEmpty { "Townsfolk" },
            "affinity" to affinity.coerceIn(0L, 100L),
            "lastChoiceSummary" to lastChoiceSummary.trim().take(300),
            "memoryNotes" to cleanNotes,
            "lastDialogue" to lastDialogue.trim().take(600)
        )
    }

    fun sanitizeCreatureElement(raw: String): String {
        val upper = raw.trim().uppercase()
        return if (upper in validElements) upper else CreatureElement.EMBER.name
    }

    fun sanitizeCreatureCreate(creature: AetherCreature): Map<String, Any> = mapOf(
        "speciesId" to creature.speciesId.trim().take(40).ifEmpty { "ember_lynx" },
        "customName" to creature.customName.trim().take(40).ifEmpty { "Companion" },
        "epithet" to creature.epithet.trim().take(60).ifEmpty { "Loyal Partner" },
        "element" to sanitizeCreatureElement(creature.element),
        "lore" to creature.lore.trim().take(600).ifEmpty { "A loyal Aetherkin companion walking beside you." },
        "personality" to creature.personality.trim().take(100).ifEmpty { "Loyal and alert" },
        "level" to creature.level.coerceAtLeast(1L),
        "bond" to creature.bond.coerceIn(0L, 100L),
        "baseAtk" to creature.baseAtk.coerceIn(1L, 1_000_000L),
        "baseDef" to creature.baseDef.coerceIn(1L, 1_000_000L),
        "baseSpd" to creature.baseSpd.coerceIn(1L, 1_000_000L),
        "abilityName" to creature.abilityName.trim().take(50).ifEmpty { "Aether Strike" }
    )

    fun sanitizeCreatureUpdates(fields: Map<String, Any>): Map<String, Any> {
        val out = mutableMapOf<String, Any>()
        fields.forEach { (key, value) ->
            when (key) {
                "customName" -> (value as? String)?.trim()?.take(40)?.takeIf { it.isNotEmpty() }?.let { out[key] = it }
                "epithet" -> (value as? String)?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let { out[key] = it }
                "lore" -> (value as? String)?.trim()?.take(600)?.takeIf { it.isNotEmpty() }?.let { out[key] = it }
                "personality" -> (value as? String)?.trim()?.take(100)?.takeIf { it.isNotEmpty() }?.let { out[key] = it }
                "level" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceAtLeast(1L) }
                "bond" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(0L, 100L) }
                "baseAtk", "baseDef", "baseSpd" -> (value as? Number)?.toLong()?.let { out[key] = it.coerceIn(1L, 1_000_000L) }
                else -> Unit // drop immutable/disallowed keys rejected by firestore.rules
            }
        }
        return out
    }

    fun sanitizeJournalFields(category: LogCategory, title: String, narration: String): Map<String, Any> = mapOf(
        "category" to category.name,
        "title" to title.trim().take(80).ifEmpty { "Chronicle Entry" },
        "narration" to narration.trim().take(800).ifEmpty { "Recorded in your adventure journal." }
    )
}
