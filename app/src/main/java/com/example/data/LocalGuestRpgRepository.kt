package com.example.data

import android.content.Context
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.HeroProfileTokenGuard
import com.example.model.LogCategory
import com.example.model.TownDayPhase
import com.example.model.VillagerMemory
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class LocalGuestRpgRepository(context: Context) : RpgDataSource {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _hero = MutableStateFlow(loadHero())
    private val _villagers = MutableStateFlow(loadVillagers())
    private val _creatures = MutableStateFlow(loadCreatures())
    private val _journal = MutableStateFlow(loadJournal())

    override fun observeHeroProfile(userId: String): Flow<HeroProfile?> = _hero.asStateFlow()
    override fun observeVillagers(userId: String): Flow<List<VillagerMemory>> = _villagers.asStateFlow()
    override fun observeCreatures(userId: String): Flow<List<AetherCreature>> = _creatures.asStateFlow()
    override fun observeJournal(userId: String): Flow<List<AdventureLogEntry>> = _journal.asStateFlow()

    override suspend fun createInitialHero(
        heroName: String,
        heroClass: HeroClass,
        starterCreature: AetherCreature,
        initialUnlockedTokens: List<String>
    ): Result<Unit> {
        val cleanName = heroName.trim().take(32).ifBlank { "Aldric" }
        val creatureId = UUID.randomUUID().toString()
        val now = Timestamp.now()

        val savedCreature = starterCreature.copy(
            id = creatureId,
            userId = GUEST_UID,
            createdAt = now,
            updatedAt = now
        )
        val newCreatures = listOf(savedCreature)
        saveCreatures(newCreatures)
        _creatures.value = newCreatures

        val hero = HeroProfile(
            id = GUEST_UID,
            userId = GUEST_UID,
            heroName = cleanName,
            heroClass = heroClass.name,
            level = 1L,
            xp = 0L,
            ap = 15L,
            sphereLevels = 2L,
            gold = 140L,
            powerSpheres = 3L,
            manaSpheres = 2L,
            abilitySpheres = 1L,
            keySpheres = 1L,
            activeNodeId = heroClass.startNodeId,
            unlockedNodeIds = HeroProfileTokenGuard.mergeTokens(listOf(heroClass.startNodeId), initialUnlockedTokens),
            townTier = 1L,
            townDayPhase = TownDayPhase.MORNING.name,
            dungeonsCleared = 0L,
            arenaRating = 1000L,
            arenaWins = 0L,
            activeCreatureId = creatureId,
            blacksmithXp = 0L,
            alchemyXp = 0L,
            runeXp = 0L,
            tamingXp = 0L,
            potionsCount = 3L,
            weaponTier = 1L,
            charmTier = 1L,
            createdAt = now,
            updatedAt = now
        )
        saveHero(hero)
        _hero.value = hero

        val log = AdventureLogEntry(
            id = UUID.randomUUID().toString(),
            userId = GUEST_UID,
            category = LogCategory.TOWN.name,
            title = "$cleanName arrived in Oakhaven",
            narration = "Playing in Guest Chronicle as ${heroClass.displayName} alongside ${starterCreature.customName}.",
            createdAt = now,
            updatedAt = now
        )
        val logs = listOf(log)
        saveJournal(logs)
        _journal.value = logs
        return Result.success(Unit)
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun updateHeroFields(fields: Map<String, Any>): Result<Unit> {
        val current = _hero.value ?: return Result.failure(IllegalStateException("No guest hero created yet."))
        val safe = HeroProfileTokenGuard.sanitizeHeroUpdates(fields, current.heroClassEnum().startNodeId)
        val updated = current.copy(
            heroName = (safe["heroName"] as? String) ?: current.heroName,
            heroClass = (safe["heroClass"] as? String) ?: current.heroClass,
            level = (safe["level"] as? Number)?.toLong() ?: current.level,
            xp = (safe["xp"] as? Number)?.toLong() ?: current.xp,
            ap = (safe["ap"] as? Number)?.toLong() ?: current.ap,
            sphereLevels = (safe["sphereLevels"] as? Number)?.toLong() ?: current.sphereLevels,
            gold = (safe["gold"] as? Number)?.toLong() ?: current.gold,
            powerSpheres = (safe["powerSpheres"] as? Number)?.toLong() ?: current.powerSpheres,
            manaSpheres = (safe["manaSpheres"] as? Number)?.toLong() ?: current.manaSpheres,
            abilitySpheres = (safe["abilitySpheres"] as? Number)?.toLong() ?: current.abilitySpheres,
            keySpheres = (safe["keySpheres"] as? Number)?.toLong() ?: current.keySpheres,
            activeNodeId = (safe["activeNodeId"] as? String) ?: current.activeNodeId,
            unlockedNodeIds = (safe["unlockedNodeIds"] as? List<String>) ?: current.unlockedNodeIds,
            townTier = (safe["townTier"] as? Number)?.toLong() ?: current.townTier,
            townDayPhase = (safe["townDayPhase"] as? String) ?: current.townDayPhase,
            dungeonsCleared = (safe["dungeonsCleared"] as? Number)?.toLong() ?: current.dungeonsCleared,
            arenaRating = (safe["arenaRating"] as? Number)?.toLong() ?: current.arenaRating,
            arenaWins = (safe["arenaWins"] as? Number)?.toLong() ?: current.arenaWins,
            activeCreatureId = (safe["activeCreatureId"] as? String) ?: current.activeCreatureId,
            blacksmithXp = (safe["blacksmithXp"] as? Number)?.toLong() ?: current.blacksmithXp,
            alchemyXp = (safe["alchemyXp"] as? Number)?.toLong() ?: current.alchemyXp,
            runeXp = (safe["runeXp"] as? Number)?.toLong() ?: current.runeXp,
            tamingXp = (safe["tamingXp"] as? Number)?.toLong() ?: current.tamingXp,
            potionsCount = (safe["potionsCount"] as? Number)?.toLong() ?: current.potionsCount,
            weaponTier = (safe["weaponTier"] as? Number)?.toLong() ?: current.weaponTier,
            charmTier = (safe["charmTier"] as? Number)?.toLong() ?: current.charmTier,
            updatedAt = Timestamp.now()
        )
        saveHero(updated)
        _hero.value = updated
        return Result.success(Unit)
    }

    override suspend fun upsertVillagerMemory(
        villagerId: String,
        villagerName: String,
        role: String,
        affinity: Long,
        lastChoiceSummary: String,
        memoryNotes: List<String>,
        lastDialogue: String,
        exists: Boolean
    ): Result<Unit> {
        val currentList = _villagers.value.toMutableList()
        val now = Timestamp.now()
        val existingIdx = currentList.indexOfFirst { it.id == villagerId }
        val entry = VillagerMemory(
            id = villagerId,
            userId = GUEST_UID,
            villagerName = villagerName.take(50),
            role = role.take(60),
            affinity = affinity.coerceIn(0L, 100L),
            lastChoiceSummary = lastChoiceSummary.take(300),
            memoryNotes = memoryNotes.takeLast(20).map { it.take(160) },
            lastDialogue = lastDialogue.take(600),
            createdAt = if (existingIdx >= 0) currentList[existingIdx].createdAt else now,
            updatedAt = now
        )
        if (existingIdx >= 0) currentList[existingIdx] = entry else currentList.add(entry)
        saveVillagers(currentList)
        _villagers.value = currentList
        return Result.success(Unit)
    }

    override suspend fun addCreature(creature: AetherCreature): Result<String> {
        val id = UUID.randomUUID().toString()
        val now = Timestamp.now()
        val saved = creature.copy(id = id, userId = GUEST_UID, createdAt = now, updatedAt = now)
        val updated = _creatures.value + saved
        saveCreatures(updated)
        _creatures.value = updated
        return Result.success(id)
    }

    override suspend fun updateCreature(creatureId: String, fields: Map<String, Any>): Result<Unit> {
        val safe = HeroProfileTokenGuard.sanitizeCreatureUpdates(fields)
        val updated = _creatures.value.map { c ->
            if (c.id != creatureId) c
            else c.copy(
                customName = (safe["customName"] as? String) ?: c.customName,
                epithet = (safe["epithet"] as? String) ?: c.epithet,
                lore = (safe["lore"] as? String) ?: c.lore,
                personality = (safe["personality"] as? String) ?: c.personality,
                level = (safe["level"] as? Number)?.toLong() ?: c.level,
                bond = (safe["bond"] as? Number)?.toLong() ?: c.bond,
                baseAtk = (safe["baseAtk"] as? Number)?.toLong() ?: c.baseAtk,
                baseDef = (safe["baseDef"] as? Number)?.toLong() ?: c.baseDef,
                baseSpd = (safe["baseSpd"] as? Number)?.toLong() ?: c.baseSpd,
                updatedAt = Timestamp.now()
            )
        }
        saveCreatures(updated)
        _creatures.value = updated
        return Result.success(Unit)
    }

    override suspend fun deleteCreature(creatureId: String): Result<Unit> {
        val updated = _creatures.value.filterNot { it.id == creatureId }
        saveCreatures(updated)
        _creatures.value = updated
        return Result.success(Unit)
    }

    override suspend fun addJournalEntry(category: LogCategory, title: String, narration: String): Result<Unit> {
        val now = Timestamp.now()
        val entry = AdventureLogEntry(
            id = UUID.randomUUID().toString(),
            userId = GUEST_UID,
            category = category.name,
            title = title.take(80),
            narration = narration.take(800),
            createdAt = now,
            updatedAt = now
        )
        val updated = (listOf(entry) + _journal.value).take(25)
        saveJournal(updated)
        _journal.value = updated
        return Result.success(Unit)
    }

    private fun saveHero(hero: HeroProfile) {
        val obj = JSONObject().apply {
            put("heroName", hero.heroName)
            put("heroClass", hero.heroClass)
            put("level", hero.level)
            put("xp", hero.xp)
            put("ap", hero.ap)
            put("sphereLevels", hero.sphereLevels)
            put("gold", hero.gold)
            put("powerSpheres", hero.powerSpheres)
            put("manaSpheres", hero.manaSpheres)
            put("abilitySpheres", hero.abilitySpheres)
            put("keySpheres", hero.keySpheres)
            put("activeNodeId", hero.activeNodeId)
            put("unlockedNodeIds", JSONArray(hero.unlockedNodeIds))
            put("townTier", hero.townTier)
            put("townDayPhase", hero.townDayPhase)
            put("dungeonsCleared", hero.dungeonsCleared)
            put("arenaRating", hero.arenaRating)
            put("arenaWins", hero.arenaWins)
            put("activeCreatureId", hero.activeCreatureId)
            put("blacksmithXp", hero.blacksmithXp)
            put("alchemyXp", hero.alchemyXp)
            put("runeXp", hero.runeXp)
            put("tamingXp", hero.tamingXp)
            put("potionsCount", hero.potionsCount)
            put("weaponTier", hero.weaponTier)
            put("charmTier", hero.charmTier)
        }
        prefs.edit().putString(KEY_HERO, obj.toString()).apply()
    }

    private fun loadHero(): HeroProfile? {
        val raw = runCatching { prefs.getString(KEY_HERO, null) }.getOrNull() ?: return null
        return try {
            val obj = JSONObject(raw)
            val unlockedArr = obj.optJSONArray("unlockedNodeIds")
            val unlocked = if (unlockedArr != null) {
                (0 until unlockedArr.length()).mapNotNull { idx ->
                    unlockedArr.optString(idx, "").trim().takeIf { it.isNotEmpty() }
                }
            } else listOf("ab_start")
            val dataMap = mapOf<String, Any?>(
                "userId" to GUEST_UID,
                "heroName" to obj.optString("heroName", "Aldric"),
                "heroClass" to obj.optString("heroClass", HeroClass.AETHERBLADE.name),
                "level" to obj.optLong("level", 1L),
                "xp" to obj.optLong("xp", 0L),
                "ap" to obj.optLong("ap", 15L),
                "sphereLevels" to obj.optLong("sphereLevels", 2L),
                "gold" to obj.optLong("gold", 140L),
                "powerSpheres" to obj.optLong("powerSpheres", 3L),
                "manaSpheres" to obj.optLong("manaSpheres", 2L),
                "abilitySpheres" to obj.optLong("abilitySpheres", 1L),
                "keySpheres" to obj.optLong("keySpheres", 1L),
                "activeNodeId" to obj.optString("activeNodeId", "ab_start"),
                "unlockedNodeIds" to unlocked,
                "townTier" to obj.optLong("townTier", 1L),
                "townDayPhase" to obj.optString("townDayPhase", TownDayPhase.MORNING.name),
                "dungeonsCleared" to obj.optLong("dungeonsCleared", 0L),
                "arenaRating" to obj.optLong("arenaRating", 1000L),
                "arenaWins" to obj.optLong("arenaWins", 0L),
                "activeCreatureId" to obj.optString("activeCreatureId", ""),
                "blacksmithXp" to obj.optLong("blacksmithXp", 0L),
                "alchemyXp" to obj.optLong("alchemyXp", 0L),
                "runeXp" to obj.optLong("runeXp", 0L),
                "tamingXp" to obj.optLong("tamingXp", 0L),
                "potionsCount" to obj.optLong("potionsCount", 3L),
                "weaponTier" to obj.optLong("weaponTier", 1L),
                "charmTier" to obj.optLong("charmTier", 1L)
            )
            HeroProfileTokenGuard.parseHeroFromMap(GUEST_UID, dataMap)
        } catch (_: Exception) {
            null
        }
    }

    private fun saveVillagers(list: List<VillagerMemory>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(JSONObject().apply {
                put("id", v.id)
                put("villagerName", v.villagerName)
                put("role", v.role)
                put("affinity", v.affinity)
                put("lastChoiceSummary", v.lastChoiceSummary)
                put("memoryNotes", JSONArray(v.memoryNotes))
                put("lastDialogue", v.lastDialogue)
            })
        }
        prefs.edit().putString(KEY_VILLAGERS, arr.toString()).apply()
    }

    private fun loadVillagers(): List<VillagerMemory> {
        val raw = runCatching { prefs.getString(KEY_VILLAGERS, null) }.getOrNull() ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = obj.optString("id", "").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val notesArr = obj.optJSONArray("memoryNotes")
                val notes = if (notesArr != null) {
                    (0 until notesArr.length()).mapNotNull { idx -> notesArr.optString(idx, "").takeIf { it.isNotEmpty() } }
                } else emptyList()
                VillagerMemory(
                    id = id,
                    userId = GUEST_UID,
                    villagerName = obj.optString("villagerName"),
                    role = obj.optString("role"),
                    affinity = obj.optLong("affinity", 10L),
                    lastChoiceSummary = obj.optString("lastChoiceSummary"),
                    memoryNotes = notes,
                    lastDialogue = obj.optString("lastDialogue")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCreatures(list: List<AetherCreature>) {
        val arr = JSONArray()
        list.forEach { c ->
            arr.put(JSONObject().apply {
                put("id", c.id)
                put("speciesId", c.speciesId)
                put("customName", c.customName)
                put("epithet", c.epithet)
                put("element", c.element)
                put("lore", c.lore)
                put("personality", c.personality)
                put("level", c.level)
                put("bond", c.bond)
                put("baseAtk", c.baseAtk)
                put("baseDef", c.baseDef)
                put("baseSpd", c.baseSpd)
                put("abilityName", c.abilityName)
            })
        }
        prefs.edit().putString(KEY_CREATURES, arr.toString()).apply()
    }

    private fun loadCreatures(): List<AetherCreature> {
        val raw = runCatching { prefs.getString(KEY_CREATURES, null) }.getOrNull() ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = obj.optString("id", "").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                AetherCreature(
                    id = id,
                    userId = GUEST_UID,
                    speciesId = obj.optString("speciesId"),
                    customName = obj.optString("customName"),
                    epithet = obj.optString("epithet"),
                    element = obj.optString("element"),
                    lore = obj.optString("lore"),
                    personality = obj.optString("personality"),
                    level = obj.optLong("level", 1L),
                    bond = obj.optLong("bond", 20L),
                    baseAtk = obj.optLong("baseAtk", 15L),
                    baseDef = obj.optLong("baseDef", 12L),
                    baseSpd = obj.optLong("baseSpd", 14L),
                    abilityName = obj.optString("abilityName")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveJournal(list: List<AdventureLogEntry>) {
        val arr = JSONArray()
        list.forEach { j ->
            arr.put(JSONObject().apply {
                put("id", j.id)
                put("category", j.category)
                put("title", j.title)
                put("narration", j.narration)
            })
        }
        prefs.edit().putString(KEY_JOURNAL, arr.toString()).apply()
    }

    private fun loadJournal(): List<AdventureLogEntry> {
        val raw = runCatching { prefs.getString(KEY_JOURNAL, null) }.getOrNull() ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val id = obj.optString("id", "").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                AdventureLogEntry(
                    id = id,
                    userId = GUEST_UID,
                    category = obj.optString("category"),
                    title = obj.optString("title"),
                    narration = obj.optString("narration")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun deleteHeroSave(): Result<Unit> {
        prefs.edit().clear().apply()
        _hero.value = null
        _villagers.value = emptyList()
        _creatures.value = emptyList()
        _journal.value = emptyList()
        return Result.success(Unit)
    }

    companion object {
        private const val PREFS_NAME = "aetherguild_guest_save"
        private const val GUEST_UID = "guest_local"
        private const val KEY_HERO = "hero_json"
        private const val KEY_VILLAGERS = "villagers_json"
        private const val KEY_CREATURES = "creatures_json"
        private const val KEY_JOURNAL = "journal_json"
    }
}
