package com.example.model

import com.google.firebase.Timestamp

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
                    val rawList = coerceStringList(value)
                        .map { it.trim().take(64) }
                        .filter { it.isNotEmpty() }
                    val bounded = if (rawList.isEmpty()) {
                        listOf(fallbackStartNodeId.ifBlank { "ab_start" })
                    } else {
                        mergeTokens(rawList, maxTotal = SAFE_MAX_TOKENS)
                    }
                    out[key] = bounded
                }
                "level" -> coerceLongOrNull(value)?.let { out[key] = it.coerceAtLeast(1L) }
                "xp" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 1_000_000_000L) }
                "ap" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 100_000_000L) }
                "sphereLevels" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 1_000_000L) }
                "gold" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 100_000_000L) }
                "powerSpheres", "manaSpheres", "abilitySpheres" ->
                    coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 99_999L) }
                "keySpheres" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 9_999L) }
                "townTier" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(1L, 4L) }
                "dungeonsCleared", "arenaRating", "arenaWins" ->
                    coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 100_000L) }
                "blacksmithXp", "alchemyXp", "runeXp", "tamingXp" ->
                    coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 1_000_000L) }
                "potionsCount" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(0L, 999L) }
                "weaponTier", "charmTier" -> coerceLongOrNull(value)?.let { out[key] = it.coerceIn(1L, 70L) }
                else -> Unit // drop any unknown field rejected by hasOnly() in firestore.rules
            }
        }
        return out
    }

    private fun coerceLongOrNull(value: Any?): Long? = when (value) {
        is Number -> value.toLong()
        is String -> value.trim().toLongOrNull() ?: value.trim().toDoubleOrNull()?.toLong()
        else -> null
    }

    private fun coerceLong(value: Any?, default: Long): Long = coerceLongOrNull(value) ?: default

    private fun coerceString(value: Any?, default: String = ""): String = when (value) {
        is String -> value
        is Number, is Boolean -> value.toString()
        else -> default
    }

    private fun coerceStringList(value: Any?): List<String> = when (value) {
        is List<*> -> value.mapNotNull { item ->
            when (item) {
                is String -> item
                is Number, is Boolean -> item.toString()
                else -> null
            }
        }
        else -> emptyList()
    }

    /**
     * Leniently deserializes a HeroProfile from a raw Firestore document map so legacy
     * type mismatches (Double/Int/String numbers, null lists, extra keys, bad enums)
     * never silently drop a player's saved game or crash the app.
     */
    fun parseHeroFromMap(docId: String, data: Map<String, Any?>): HeroProfile {
        val rawClass = coerceString(data["heroClass"], HeroClass.AETHERBLADE.name)
        val heroClass = HeroClass.fromRaw(rawClass)
        val fallbackStart = heroClass.startNodeId.ifBlank { "ab_start" }
        val rawTokens = coerceStringList(data["unlockedNodeIds"])
            .map { it.trim().take(64) }
            .filter { it.isNotEmpty() }
        val safeTokens = if (rawTokens.isEmpty()) listOf(fallbackStart) else mergeTokens(rawTokens)
        val activeNode = coerceString(data["activeNodeId"], fallbackStart)
            .trim()
            .take(64)
            .ifEmpty { fallbackStart }
        return HeroProfile(
            id = docId,
            userId = coerceString(data["userId"], docId).take(128),
            heroName = coerceString(data["heroName"], "Adventurer").trim().take(32).ifEmpty { "Adventurer" },
            heroClass = heroClass.name,
            level = coerceLong(data["level"], 1L).coerceAtLeast(1L),
            xp = coerceLong(data["xp"], 0L).coerceIn(0L, 1_000_000_000L),
            ap = coerceLong(data["ap"], 0L).coerceIn(0L, 100_000_000L),
            sphereLevels = coerceLong(data["sphereLevels"], 2L).coerceIn(0L, 1_000_000L),
            gold = coerceLong(data["gold"], 120L).coerceIn(0L, 100_000_000L),
            powerSpheres = coerceLong(data["powerSpheres"], 3L).coerceIn(0L, 99_999L),
            manaSpheres = coerceLong(data["manaSpheres"], 2L).coerceIn(0L, 99_999L),
            abilitySpheres = coerceLong(data["abilitySpheres"], 1L).coerceIn(0L, 99_999L),
            keySpheres = coerceLong(data["keySpheres"], 1L).coerceIn(0L, 9_999L),
            activeNodeId = activeNode,
            unlockedNodeIds = safeTokens,
            townTier = coerceLong(data["townTier"], 1L).coerceIn(1L, 4L),
            townDayPhase = TownDayPhase.fromRaw(coerceString(data["townDayPhase"], TownDayPhase.MORNING.name)).name,
            dungeonsCleared = coerceLong(data["dungeonsCleared"], 0L).coerceIn(0L, 100_000L),
            arenaRating = coerceLong(data["arenaRating"], 1000L).coerceIn(0L, 100_000L),
            arenaWins = coerceLong(data["arenaWins"], 0L).coerceIn(0L, 100_000L),
            activeCreatureId = coerceString(data["activeCreatureId"], "").take(128),
            blacksmithXp = coerceLong(data["blacksmithXp"], 0L).coerceIn(0L, 1_000_000L),
            alchemyXp = coerceLong(data["alchemyXp"], 0L).coerceIn(0L, 1_000_000L),
            runeXp = coerceLong(data["runeXp"], 0L).coerceIn(0L, 1_000_000L),
            tamingXp = coerceLong(data["tamingXp"], 0L).coerceIn(0L, 1_000_000L),
            potionsCount = coerceLong(data["potionsCount"], 2L).coerceIn(0L, 999L),
            weaponTier = coerceLong(data["weaponTier"], 1L).coerceIn(1L, 70L),
            charmTier = coerceLong(data["charmTier"], 1L).coerceIn(1L, 70L),
            createdAt = data["createdAt"] as? Timestamp,
            updatedAt = data["updatedAt"] as? Timestamp
        )
    }

    fun parseVillagerFromMap(docId: String, data: Map<String, Any?>): VillagerMemory = VillagerMemory(
        id = docId,
        userId = coerceString(data["userId"], "").take(128),
        villagerName = coerceString(data["villagerName"], "Villager").trim().take(50).ifEmpty { "Villager" },
        role = coerceString(data["role"], "Townsfolk").trim().take(60).ifEmpty { "Townsfolk" },
        affinity = coerceLong(data["affinity"], 10L).coerceIn(0L, 100L),
        lastChoiceSummary = coerceString(data["lastChoiceSummary"], "").trim().take(300),
        memoryNotes = coerceStringList(data["memoryNotes"]).map { it.trim().take(160) }.filter { it.isNotEmpty() }.takeLast(20),
        lastDialogue = coerceString(data["lastDialogue"], "").trim().take(600),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )

    fun parseCreatureFromMap(docId: String, data: Map<String, Any?>): AetherCreature = AetherCreature(
        id = docId,
        userId = coerceString(data["userId"], "").take(128),
        speciesId = coerceString(data["speciesId"], "ember_lynx").trim().take(40).ifEmpty { "ember_lynx" },
        customName = coerceString(data["customName"], "Companion").trim().take(40).ifEmpty { "Companion" },
        epithet = coerceString(data["epithet"], "Loyal Partner").trim().take(60).ifEmpty { "Loyal Partner" },
        element = sanitizeCreatureElement(coerceString(data["element"], CreatureElement.EMBER.name)),
        lore = coerceString(data["lore"], "A loyal Aetherkin companion walking beside you.").trim().take(600),
        personality = coerceString(data["personality"], "Loyal and alert").trim().take(100),
        level = coerceLong(data["level"], 1L).coerceAtLeast(1L),
        bond = coerceLong(data["bond"], 20L).coerceIn(0L, 100L),
        baseAtk = coerceLong(data["baseAtk"], 15L).coerceIn(1L, 1_000_000L),
        baseDef = coerceLong(data["baseDef"], 12L).coerceIn(1L, 1_000_000L),
        baseSpd = coerceLong(data["baseSpd"], 14L).coerceIn(1L, 1_000_000L),
        abilityName = coerceString(data["abilityName"], "Aether Strike").trim().take(50).ifEmpty { "Aether Strike" },
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )

    fun parseJournalFromMap(docId: String, data: Map<String, Any?>): AdventureLogEntry = AdventureLogEntry(
        id = docId,
        userId = coerceString(data["userId"], "").take(128),
        category = LogCategory.fromRaw(coerceString(data["category"], LogCategory.TOWN.name)).name,
        title = coerceString(data["title"], "Chronicle Entry").trim().take(80).ifEmpty { "Chronicle Entry" },
        narration = coerceString(data["narration"], "Recorded in your adventure journal.").trim().take(800),
        createdAt = data["createdAt"] as? Timestamp,
        updatedAt = data["updatedAt"] as? Timestamp
    )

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
        val heroClassRaw = coerceString(pendingUpdates["heroClass"] ?: existingDoc["heroClass"], HeroClass.AETHERBLADE.name)
        val heroClass = HeroClass.fromRaw(heroClassRaw)
        val startNode = heroClass.startNodeId.ifBlank { fallbackStartNodeId.ifBlank { "ab_start" } }

        val mergedRaw = mutableMapOf<String, Any>()
        mergedRaw["heroName"] = coerceString(existingDoc["heroName"], "").trim().take(32).ifEmpty { "Exile" }
        mergedRaw["heroClass"] = heroClass.name
        mergedRaw["level"] = coerceLong(existingDoc["level"], 1L)
        mergedRaw["xp"] = coerceLong(existingDoc["xp"], 0L)
        mergedRaw["ap"] = coerceLong(existingDoc["ap"], 0L)
        mergedRaw["sphereLevels"] = coerceLong(existingDoc["sphereLevels"], 0L)
        mergedRaw["gold"] = coerceLong(existingDoc["gold"], 0L)
        mergedRaw["powerSpheres"] = coerceLong(existingDoc["powerSpheres"], 0L)
        mergedRaw["manaSpheres"] = coerceLong(existingDoc["manaSpheres"], 0L)
        mergedRaw["abilitySpheres"] = coerceLong(existingDoc["abilitySpheres"], 0L)
        mergedRaw["keySpheres"] = coerceLong(existingDoc["keySpheres"], 0L)
        mergedRaw["activeNodeId"] = coerceString(existingDoc["activeNodeId"], "").trim().take(64).ifEmpty { startNode }
        val existingTokens = coerceStringList(existingDoc["unlockedNodeIds"])
        mergedRaw["unlockedNodeIds"] = if (existingTokens.isEmpty()) listOf(startNode) else existingTokens
        mergedRaw["townTier"] = coerceLong(existingDoc["townTier"], 1L)
        mergedRaw["townDayPhase"] = TownDayPhase.fromRaw(coerceString(existingDoc["townDayPhase"], TownDayPhase.MORNING.name)).name
        mergedRaw["dungeonsCleared"] = coerceLong(existingDoc["dungeonsCleared"], 0L)
        mergedRaw["arenaRating"] = coerceLong(existingDoc["arenaRating"], 1000L)
        mergedRaw["arenaWins"] = coerceLong(existingDoc["arenaWins"], 0L)
        mergedRaw["activeCreatureId"] = coerceString(existingDoc["activeCreatureId"], "").take(128)
        mergedRaw["blacksmithXp"] = coerceLong(existingDoc["blacksmithXp"], 0L)
        mergedRaw["alchemyXp"] = coerceLong(existingDoc["alchemyXp"], 0L)
        mergedRaw["runeXp"] = coerceLong(existingDoc["runeXp"], 0L)
        mergedRaw["tamingXp"] = coerceLong(existingDoc["tamingXp"], 0L)
        mergedRaw["potionsCount"] = coerceLong(existingDoc["potionsCount"], 0L)
        mergedRaw["weaponTier"] = coerceLong(existingDoc["weaponTier"], 1L)
        mergedRaw["charmTier"] = coerceLong(existingDoc["charmTier"], 1L)

        pendingUpdates.forEach { (k, v) ->
            if (k in ALLOWED_HERO_MUTABLE_KEYS) mergedRaw[k] = v
        }
        return sanitizeHeroUpdates(mergedRaw, startNode)
    }

    /**
     * Builds a complete clean hero create map (27 non-timestamp keys + `userId`).
     * Caller appends `createdAt = FieldValue.serverTimestamp()` and `updatedAt = FieldValue.serverTimestamp()`
     * so total = exact 29 rule-compliant keys for non-destructive legacy extra-key migration.
     */
    fun buildCleanHeroCreateData(
        uid: String,
        existingDoc: Map<String, Any?>,
        pendingUpdates: Map<String, Any>,
        fallbackStartNodeId: String = "ab_start"
    ): Map<String, Any> {
        val mutable = buildRepairedHeroMutableFields(existingDoc, pendingUpdates, fallbackStartNodeId)
        val out = mutableMapOf<String, Any>("userId" to uid.take(128))
        ALLOWED_HERO_MUTABLE_KEYS.forEach { key ->
            mutable[key]?.let { out[key] = it }
        }
        return out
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
