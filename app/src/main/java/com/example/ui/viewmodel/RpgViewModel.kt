package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AetherAiEngine
import com.example.data.AiRivalIntro
import com.example.data.RpgDataSource
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.ArenaRivalTemplate
import com.example.model.CraftRecipe
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.DungeonRoomType
import com.example.model.DungeonRunState
import com.example.model.GameWorldCatalog
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.LogCategory
import com.example.model.MasterShopEffect
import com.example.model.MasterShopItem
import com.example.model.MysteryDungeonGenerator
import com.example.model.ProfessionType
import com.example.ui.screens.MasterMiniGameResult
import com.example.model.PuzzleKind
import com.example.model.SphereGridCatalog
import com.example.model.SphereNode
import com.example.model.SphereNodeType
import com.example.model.UiState
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface ActiveCombatSession {
    val foeName: String
    val foeTitle: String
    val foeMaxHp: Int
    val foeAtk: Int
    val foeDef: Int
    val foeSpeed: Float
    val foeAttackIntervalMs: Long
    val tacticsHint: String

    data class DungeonBattle(
        val roomId: String,
        val isBoss: Boolean,
        override val foeName: String,
        override val foeTitle: String,
        override val foeMaxHp: Int,
        override val foeAtk: Int,
        override val foeDef: Int,
        override val foeSpeed: Float,
        override val foeAttackIntervalMs: Long,
        override val tacticsHint: String
    ) : ActiveCombatSession

    data class ArenaDuel(
        val rival: ArenaRivalTemplate,
        val aiIntro: AiRivalIntro?,
        override val foeName: String = rival.name,
        override val foeTitle: String = rival.title,
        override val foeMaxHp: Int = rival.hp,
        override val foeAtk: Int = rival.atk,
        override val foeDef: Int = rival.def,
        override val foeSpeed: Float = rival.speed,
        override val foeAttackIntervalMs: Long = rival.attackIntervalMs,
        override val tacticsHint: String = aiIntro?.tacticalRead ?: rival.tacticsStyle
    ) : ActiveCombatSession
}

data class RpgTransientState(
    val aiBusy: Boolean = false,
    val aiStatusMessage: String? = null,
    val bannerMessage: String? = null,
    val errorMessage: String? = null,
    val activeDungeon: DungeonRunState? = null,
    val activeCombat: ActiveCombatSession? = null,
    val lastCombatNarration: String? = null,
    val lastMasterNarration: String? = null,
    val rivalIntros: Map<String, AiRivalIntro> = emptyMap()
)

class RpgViewModel(
    private val repository: RpgDataSource,
    private val aiEngine: AetherAiEngine,
    private val currentUserId: String
) : ViewModel() {

    val heroState: StateFlow<UiState<HeroProfile?>> = repository.observeHeroProfile(currentUserId)
        .map<HeroProfile?, UiState<HeroProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing hero profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load hero profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val villagersState: StateFlow<List<VillagerMemory>> = repository.observeVillagers(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing villagers", firestoreError ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val creaturesState: StateFlow<List<AetherCreature>> = repository.observeCreatures(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing creatures", firestoreError ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val journalState: StateFlow<List<AdventureLogEntry>> = repository.observeJournal(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing journal", firestoreError ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _transient = MutableStateFlow(RpgTransientState())
    val transient: StateFlow<RpgTransientState> = _transient.asStateFlow()

    fun clearMessages() {
        _transient.update { it.copy(bannerMessage = null, errorMessage = null) }
    }

    fun clearLastCombatNarration() {
        _transient.update { it.copy(lastCombatNarration = null) }
    }

    fun createHero(heroName: String, heroClass: HeroClass) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Awakening your class & companion lore...", errorMessage = null) }
            val species = GameWorldCatalog.speciesById(heroClass.starterSpeciesId)
            val tempHero = HeroProfile(userId = currentUserId, heroName = heroName.ifBlank { "Aldric" }, heroClass = heroClass.name)
            val bioResult = aiEngine.generateCreatureLore(
                species = species,
                hero = tempHero,
                originContext = "Starter spirit partner met at the Oakhaven Guild Gate."
            )
            bioResult.fold(
                onSuccess = { bio ->
                    val starter = AetherCreature(
                        userId = currentUserId,
                        speciesId = species.id,
                        customName = bio.customName,
                        epithet = bio.epithet,
                        element = species.element.name,
                        lore = bio.lore,
                        personality = bio.personality,
                        level = 1L,
                        bond = 30L,
                        baseAtk = species.baseAtk.toLong(),
                        baseDef = species.baseDef.toLong(),
                        baseSpd = species.baseSpd.toLong(),
                        abilityName = species.abilityName
                    )
                    repository.createInitialHero(heroName, heroClass, starter)
                        .onFailure { err ->
                            _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Failed to save hero.") }
                        }
                },
                onFailure = { err ->
                    _transient.update {
                        it.copy(errorMessage = "Gemini AI failed while generating starter lore: ${err.localizedMessage ?: "Please retry."}")
                    }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    // --- Sphere Grid ---
    fun convertApToSphereLevel(hero: HeroProfile) {
        if (hero.ap < 30L) {
            _transient.update { it.copy(errorMessage = "Need 30 AP to crystallize 1 Sphere Level.") }
            return
        }
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "ap" to (hero.ap - 30L),
                    "sphereLevels" to (hero.sphereLevels + 1L)
                )
            ).onSuccess {
                _transient.update { it.copy(bannerMessage = "Crystallized +1 Sphere Level!") }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun moveCursorToNode(hero: HeroProfile, targetNode: SphereNode) {
        val current = SphereGridCatalog.findNode(hero.activeNodeId) ?: return
        if (targetNode.id == current.id) return
        if (!current.neighbors.contains(targetNode.id)) {
            _transient.update { it.copy(errorMessage = "Move along connected sphere paths first.") }
            return
        }
        // Moving into an unvisited node requires 1 Sphere Level; moving onto already-unlocked nodes is free!
        val alreadyUnlocked = hero.unlockedNodeIds.contains(targetNode.id)
        val newSlv = if (alreadyUnlocked) hero.sphereLevels else hero.sphereLevels - 1L
        if (newSlv < 0L) {
            _transient.update { it.copy(errorMessage = "No Sphere Levels remaining. Convert AP or clear dungeons!") }
            return
        }
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "activeNodeId" to targetNode.id,
                    "sphereLevels" to newSlv
                )
            ).onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun unlockActiveNode(hero: HeroProfile) {
        val node = SphereGridCatalog.findNode(hero.activeNodeId) ?: return
        if (hero.unlockedNodeIds.contains(node.id)) {
            _transient.update { it.copy(bannerMessage = "${node.title} is already awakened.") }
            return
        }
        if (!SphereGridCatalog.canUnlockNode(hero, node)) {
            _transient.update { it.copy(errorMessage = "Requires ${SphereGridCatalog.sphereCostFor(node)}.") }
            return
        }

        val updates = mutableMapOf<String, Any>(
            "unlockedNodeIds" to (hero.unlockedNodeIds + node.id).distinct()
        )
        when (node.type) {
            SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> updates["powerSpheres"] = hero.powerSpheres - 1L
            SphereNodeType.MAGIC, SphereNodeType.AGILITY -> updates["manaSpheres"] = hero.manaSpheres - 1L
            SphereNodeType.SKILL -> updates["abilitySpheres"] = hero.abilitySpheres - 1L
            SphereNodeType.LOCK_LV1 -> updates["keySpheres"] = hero.keySpheres - 1L
            SphereNodeType.LOCK_LV2 -> updates["keySpheres"] = hero.keySpheres - 2L
            SphereNodeType.NEXUS -> {
                updates["abilitySpheres"] = hero.abilitySpheres - 1L
                updates["keySpheres"] = hero.keySpheres - 1L
            }
            SphereNodeType.START -> {}
        }

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                val abilityNote = node.unlockedAbility?.let { " Unlocked skill: $it!" } ?: ""
                _transient.update { it.copy(bannerMessage = "Awakened ${node.title}!$abilityNote") }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    // --- Cozy AI Town & Villagers ---
    fun advanceDayPhase(hero: HeroProfile) {
        val next = hero.dayPhaseEnum().next()
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("townDayPhase" to next.name))
                .onSuccess {
                    _transient.update { it.copy(bannerMessage = "Time shifts to ${next.displayName}—villager routines updated.") }
                }
        }
    }

    fun talkToVillager(
        hero: HeroProfile,
        blueprint: VillagerBlueprint,
        existingMemory: VillagerMemory?,
        playerMessage: String
    ) {
        if (playerMessage.isBlank()) return
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "${blueprint.name} is thinking...", errorMessage = null) }
            val currentTier = GameWorldCatalog.computeTownTier(hero, villagersState.value)
            val result = aiEngine.talkToVillager(
                hero = hero,
                blueprint = blueprint,
                memory = existingMemory,
                dayPhase = hero.dayPhaseEnum(),
                townTier = currentTier,
                playerActionOrMessage = playerMessage.trim()
            )
            result.fold(
                onSuccess = { reply ->
                    val newAffinity = ((existingMemory?.affinity ?: 10L) + reply.affinityDelta).coerceIn(0L, 100L)
                    val updatedNotes = (existingMemory?.memoryNotes.orEmpty() + reply.memorySummary).takeLast(20)
                    repository.upsertVillagerMemory(
                        villagerId = blueprint.id,
                        villagerName = blueprint.name,
                        role = blueprint.role,
                        affinity = newAffinity,
                        lastChoiceSummary = reply.memorySummary,
                        memoryNotes = updatedNotes,
                        lastDialogue = reply.dialogue,
                        exists = existingMemory != null
                    ).onSuccess {
                        syncTownTierIfNeeded(hero, villagersState.value)
                    }
                },
                onFailure = { err ->
                    _transient.update {
                        it.copy(errorMessage = "Villager conversation failed: ${err.localizedMessage ?: "AI error"}")
                    }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    private suspend fun syncTownTierIfNeeded(hero: HeroProfile, villagers: List<VillagerMemory>) {
        val computed = GameWorldCatalog.computeTownTier(hero, villagers).toLong()
        if (computed > hero.townTier) {
            val tierInfo = GameWorldCatalog.townTiers.firstOrNull { it.tier == computed.toInt() }
            repository.updateHeroFields(mapOf("townTier" to computed))
            if (tierInfo != null) {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Town Evolved: ${tierInfo.townName}",
                    "Oakhaven grew to Tier ${tierInfo.tier}! New landmarks opened: ${tierInfo.buildings.joinToString(", ")}."
                )
                _transient.update { it.copy(bannerMessage = "Town Evolved to ${tierInfo.townName}!") }
            }
        }
    }

    // --- Professions: Watch Master vs Train with Trainer & Crafting ---
    fun completeWatchMaster(
        hero: HeroProfile,
        result: MasterMiniGameResult,
        activeCreature: AetherCreature?
    ) {
        val profession = result.profession
        val score = result.score.coerceIn(1, 3)
        val xpGain = (14 + result.bonusProfXp).toLong()
        val apGain = (6 + result.bonusAp).toLong()
        val xpField = professionXpFieldName(profession)
        val currentProfXp = GameWorldCatalog.professionXpFor(hero, profession)

        val updates = mutableMapOf<String, Any>(
            xpField to (currentProfXp + xpGain),
            "ap" to (hero.ap + apGain)
        )
        var grantCompanionBond = false
        when {
            result.insightRewardLabel.contains("Power Sphere") -> {
                updates["powerSpheres"] = (hero.powerSpheres + 1L).coerceAtMost(9999L)
            }
            result.insightRewardLabel.contains("Mana Sphere") -> {
                updates["manaSpheres"] = (hero.manaSpheres + 1L).coerceAtMost(9999L)
                updates["potionsCount"] = (hero.potionsCount + 1L).coerceAtMost(999L)
            }
            result.insightRewardLabel.contains("Key Sphere") -> {
                updates["keySpheres"] = (hero.keySpheres + 1L).coerceAtMost(999L)
            }
            result.insightRewardLabel.contains("Ability Sphere") -> {
                updates["abilitySpheres"] = (hero.abilitySpheres + 1L).coerceAtMost(9999L)
                grantCompanionBond = true
            }
        }

        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Watching ${profession.masterName}'s craft...", errorMessage = null) }
            val narrationResult = aiEngine.narrateMasterDemonstration(hero, profession, score, result.objectivesMet)
            repository.updateHeroFields(updates)
            if (grantCompanionBond && activeCreature != null) {
                repository.updateCreature(
                    activeCreature.id,
                    mapOf("bond" to (activeCreature.bond + 6L).coerceAtMost(100L))
                )
            }
            narrationResult.fold(
                onSuccess = { narration ->
                    _transient.update {
                        it.copy(
                            lastMasterNarration = narration,
                            bannerMessage = "Insights from ${profession.masterName}: +$xpGain ${profession.displayName} XP, +$apGain AP (${result.insightRewardLabel})!"
                        )
                    }
                    repository.addJournalEntry(
                        LogCategory.PROFESSION,
                        "Observed ${profession.masterName} ($score/3)",
                        narration
                    )
                },
                onFailure = { err ->
                    _transient.update {
                        it.copy(
                            bannerMessage = "Gained +$xpGain ${profession.displayName} XP & +$apGain AP (${result.insightRewardLabel})!",
                            errorMessage = "Master demonstration narration error: ${err.localizedMessage}"
                        )
                    }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    fun buyFromMaster(
        hero: HeroProfile,
        item: MasterShopItem,
        masterName: String,
        activeCreature: AetherCreature?
    ) {
        if (hero.gold < item.goldCost) {
            _transient.update { it.copy(errorMessage = "Requires ${item.goldCost}G to purchase ${item.name}.") }
            return
        }
        val updates = mutableMapOf<String, Any>("gold" to (hero.gold - item.goldCost))
        var creatureUpdateFields: Map<String, Any>? = null

        when (item.effect) {
            MasterShopEffect.UPGRADE_WEAPON -> {
                if (hero.weaponTier >= 10L) {
                    _transient.update { it.copy(bannerMessage = "Your equipped weapon is already Tier 10!") }
                    return
                }
                updates["weaponTier"] = hero.weaponTier + 1L
            }
            MasterShopEffect.UPGRADE_CHARM -> {
                if (hero.charmTier >= 10L) {
                    _transient.update { it.copy(bannerMessage = "Your Aether Charm is already Tier 10!") }
                    return
                }
                updates["charmTier"] = hero.charmTier + 1L
            }
            MasterShopEffect.UPGRADE_COMPANION_GEAR -> {
                if (activeCreature == null) {
                    _transient.update { it.copy(errorMessage = "Set an active companion in Beasts before equipping companion gear.") }
                    return
                }
                creatureUpdateFields = mapOf(
                    "baseAtk" to (activeCreature.baseAtk + 3L).coerceAtMost(999L),
                    "baseDef" to (activeCreature.baseDef + 3L).coerceAtMost(999L),
                    "baseSpd" to (activeCreature.baseSpd + 2L).coerceAtMost(999L),
                    "bond" to (activeCreature.bond + 10L).coerceAtMost(100L)
                )
            }
            MasterShopEffect.ELIXIR_PACK -> {
                updates["potionsCount"] = (hero.potionsCount + 3L).coerceAtMost(999L)
            }
            MasterShopEffect.POWER_SPHERE -> {
                updates["powerSpheres"] = (hero.powerSpheres + 1L).coerceAtMost(9999L)
            }
            MasterShopEffect.MANA_SPHERE -> {
                updates["manaSpheres"] = (hero.manaSpheres + 1L).coerceAtMost(9999L)
            }
            MasterShopEffect.KEY_SPHERE -> {
                updates["keySpheres"] = (hero.keySpheres + 1L).coerceAtMost(999L)
            }
            MasterShopEffect.ABILITY_SPHERE -> {
                updates["abilitySpheres"] = (hero.abilitySpheres + 1L).coerceAtMost(9999L)
            }
        }

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                if (creatureUpdateFields != null && activeCreature != null) {
                    repository.updateCreature(activeCreature.id, creatureUpdateFields)
                }
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Purchased ${item.name}",
                    "Bought ${item.name} from $masterName for ${item.goldCost}G."
                )
                _transient.update {
                    it.copy(bannerMessage = "Purchased ${item.name} from $masterName!")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Purchase failed.") }
            }
        }
    }

    fun trainWithTrainer(hero: HeroProfile, profession: ProfessionType) {
        val goldCost = 35L
        if (hero.gold < goldCost) {
            _transient.update { it.copy(errorMessage = "Trainer tuition requires $goldCost Gold.") }
            return
        }
        val xpField = professionXpFieldName(profession)
        val currentProfXp = GameWorldCatalog.professionXpFor(hero, profession)
        viewModelScope.launch {
            val newXp = hero.xp + 20L
            val newLevel = computeLevelFromXp(hero.level, newXp)
            val gainedSlv = if (newLevel > hero.level) (newLevel - hero.level) else 0L
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold - goldCost),
                    xpField to (currentProfXp + 28L),
                    "xp" to newXp,
                    "level" to newLevel,
                    "sphereLevels" to (hero.sphereLevels + gainedSlv)
                )
            ).onSuccess {
                _transient.update {
                    it.copy(bannerMessage = "${profession.trainerName} drilled your fundamentals: +28 ${profession.displayName} XP!")
                }
            }
        }
    }

    fun craftRecipe(hero: HeroProfile, recipe: CraftRecipe, activeCreature: AetherCreature?) {
        val profLevel = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(hero, recipe.profession))
        if (profLevel < recipe.requiredProfLevel) {
            _transient.update { it.copy(errorMessage = "Requires ${recipe.profession.displayName} Lv.${recipe.requiredProfLevel}.") }
            return
        }
        if (hero.gold < recipe.goldCost) {
            _transient.update { it.copy(errorMessage = "Requires ${recipe.goldCost} Gold.") }
            return
        }
        val updates = mutableMapOf<String, Any>("gold" to (hero.gold - recipe.goldCost))
        var creatureUpdateFields: Map<String, Any>? = null

        when (recipe.id) {
            "forge_weapon" -> {
                if (hero.weaponTier >= 10L) {
                    _transient.update { it.copy(bannerMessage = "Weapon is already at masterwork Tier 10!") }
                    return
                }
                updates["weaponTier"] = hero.weaponTier + 1L
                updates["powerSpheres"] = hero.powerSpheres + 1L
            }
            "craft_power_sphere" -> updates["powerSpheres"] = hero.powerSpheres + 2L
            "brew_elixir" -> updates["potionsCount"] = (hero.potionsCount + 2L).coerceAtMost(999L)
            "distill_mana_sphere" -> updates["manaSpheres"] = hero.manaSpheres + 2L
            "inscribe_charm" -> {
                if (hero.charmTier >= 10L) {
                    _transient.update { it.copy(bannerMessage = "Charm is already at masterwork Tier 10!") }
                    return
                }
                updates["charmTier"] = hero.charmTier + 1L
            }
            "etch_key_sphere" -> updates["keySpheres"] = hero.keySpheres + 1L
            "upgrade_companion_crest" -> {
                if (activeCreature == null) {
                    _transient.update { it.copy(errorMessage = "Summon or select an active companion in Beasts first.") }
                    return
                }
                creatureUpdateFields = mapOf(
                    "baseAtk" to (activeCreature.baseAtk + 3L).coerceAtMost(999L),
                    "baseDef" to (activeCreature.baseDef + 3L).coerceAtMost(999L),
                    "bond" to (activeCreature.bond + 8L).coerceAtMost(100L)
                )
            }
            "carve_ability_sphere" -> {
                updates["abilitySpheres"] = hero.abilitySpheres + 1L
                if (activeCreature != null) {
                    creatureUpdateFields = mapOf("bond" to (activeCreature.bond + 5L).coerceAtMost(100L))
                }
            }
        }
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                if (creatureUpdateFields != null && activeCreature != null) {
                    repository.updateCreature(activeCreature.id, creatureUpdateFields)
                }
                _transient.update { it.copy(bannerMessage = "Crafted ${recipe.title}: ${recipe.rewardSummary}") }
            }
        }
    }

    private fun professionXpFieldName(profession: ProfessionType): String = when (profession) {
        ProfessionType.BLACKSMITHING -> "blacksmithXp"
        ProfessionType.ALCHEMY -> "alchemyXp"
        ProfessionType.RUNE_INSCRIPTION -> "runeXp"
        ProfessionType.BEAST_TAMING -> "tamingXp"
    }

    // --- Mystery Dungeon ---
    fun enterNewDungeon(hero: HeroProfile) {
        val nextFloor = (hero.dungeonsCleared.toInt() + 1).coerceAtLeast(1)
        val run = MysteryDungeonGenerator.generateRun(nextFloor)
        _transient.update { it.copy(activeDungeon = run, errorMessage = null, bannerMessage = "Entered ${run.themeName} (Floor $nextFloor)!") }
        requestAiFlavorForRoom(run, run.rooms[run.currentRoomId]!!)
    }

    fun moveToDungeonRoom(roomId: String) {
        val run = _transient.value.activeDungeon ?: return
        val current = run.rooms[run.currentRoomId] ?: return
        if (!current.connectedTo.contains(roomId)) return
        val target = run.rooms[roomId] ?: return
        val updatedRoom = target.copy(visited = true)
        val updatedRun = run.copy(
            currentRoomId = roomId,
            rooms = run.rooms + (roomId to updatedRoom)
        )
        _transient.update { it.copy(activeDungeon = updatedRun) }
        if (target.aiClueText.isBlank()) {
            requestAiFlavorForRoom(updatedRun, updatedRoom)
        }
    }

    private fun requestAiFlavorForRoom(run: DungeonRunState, room: DungeonRoom) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "AI Game Master sensing chamber...", errorMessage = null) }
            val result = aiEngine.narrateDungeonRoomAndClue(run.themeName, run.floorNumber, room, room.puzzle)
            result.fold(
                onSuccess = { flavor ->
                    _transient.update { state ->
                        val active = state.activeDungeon ?: return@update state
                        val existingRoom = active.rooms[room.id] ?: return@update state
                        val patched = existingRoom.copy(
                            roomDescription = flavor.roomDescription,
                            aiClueText = flavor.clueText
                        )
                        val clues = if (room.type == DungeonRoomType.CLUE_SHRINE || room.type == DungeonRoomType.PUZZLE_CHAMBER) {
                            (active.collectedClues + "${room.type.label}: ${flavor.clueText}").distinct()
                        } else active.collectedClues
                        state.copy(
                            activeDungeon = active.copy(
                                rooms = active.rooms + (room.id to patched),
                                collectedClues = clues
                            )
                        )
                    }
                },
                onFailure = { err ->
                    _transient.update { it.copy(errorMessage = "Dungeon narration error: ${err.localizedMessage}") }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    fun updatePuzzleInteraction(hero: HeroProfile, roomId: String, updatedPuzzle: DungeonPuzzle) {
        val run = _transient.value.activeDungeon ?: return
        val room = run.rooms[roomId] ?: return
        val solvedNow = updatedPuzzle.checkSolved()
        val finalPuzzle = updatedPuzzle.copy(solved = solvedNow)
        val updatedRoom = room.copy(
            puzzle = finalPuzzle,
            cleared = room.cleared || solvedNow
        )
        val bonusGold = if (solvedNow && !room.cleared) 55 else 0
        val bonusAp = if (solvedNow && !room.cleared) 20 else 0
        _transient.update {
            it.copy(
                activeDungeon = run.copy(
                    rooms = run.rooms + (roomId to updatedRoom),
                    runGoldEarned = run.runGoldEarned + bonusGold,
                    runApEarned = run.runApEarned + bonusAp
                ),
                bannerMessage = if (solvedNow && !room.cleared) "Puzzle Solved! +55 Gold, +20 AP & +1 Mana Sphere!" else null
            )
        }
        if (solvedNow && !room.cleared) {
            viewModelScope.launch {
                repository.updateHeroFields(
                    mapOf(
                        "gold" to (hero.gold + 55L),
                        "ap" to (hero.ap + 20L),
                        "manaSpheres" to (hero.manaSpheres + 1L)
                    )
                )
            }
        }
    }

    fun claimDungeonTreasure(hero: HeroProfile, roomId: String) {
        val run = _transient.value.activeDungeon ?: return
        val room = run.rooms[roomId] ?: return
        if (room.cleared) return
        val updatedRoom = room.copy(cleared = true)
        _transient.update {
            it.copy(
                activeDungeon = run.copy(
                    rooms = run.rooms + (roomId to updatedRoom),
                    runGoldEarned = run.runGoldEarned + 65
                ),
                bannerMessage = "Opened Relic Vault: +65 Gold, +1 Power Sphere, +1 Ability Sphere!"
            )
        }
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold + 65L),
                    "powerSpheres" to (hero.powerSpheres + 1L),
                    "abilitySpheres" to (hero.abilitySpheres + 1L)
                )
            )
        }
    }

    fun clearClueShrine(roomId: String) {
        val run = _transient.value.activeDungeon ?: return
        val room = run.rooms[roomId] ?: return
        if (room.cleared) return
        _transient.update {
            it.copy(
                activeDungeon = run.copy(
                    rooms = run.rooms + (roomId to room.copy(cleared = true)),
                    runApEarned = run.runApEarned + 12
                ),
                bannerMessage = "Absorbed Shrine Wisdom (+12 AP)!"
            )
        }
    }

    fun bondWildDungeonCreature(hero: HeroProfile, roomId: String) {
        val run = _transient.value.activeDungeon ?: return
        val room = run.rooms[roomId] ?: return
        if (room.cleared) return
        val species = GameWorldCatalog.speciesById(room.wildSpeciesId ?: "ember_lynx")

        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Generating creature name & living lore...", errorMessage = null) }
            val bioResult = aiEngine.generateCreatureLore(
                species = species,
                hero = hero,
                originContext = "Encountered inside ${run.themeName} Floor ${run.floorNumber}."
            )
            bioResult.fold(
                onSuccess = { bio ->
                    val creature = AetherCreature(
                        userId = currentUserId,
                        speciesId = species.id,
                        customName = bio.customName,
                        epithet = bio.epithet,
                        element = species.element.name,
                        lore = bio.lore,
                        personality = bio.personality,
                        level = run.floorNumber.toLong().coerceIn(1L, 99L),
                        bond = 25L,
                        baseAtk = (species.baseAtk + run.floorNumber * 2).toLong(),
                        baseDef = (species.baseDef + run.floorNumber * 2).toLong(),
                        baseSpd = (species.baseSpd + run.floorNumber).toLong(),
                        abilityName = species.abilityName
                    )
                    repository.addCreature(creature).onSuccess {
                        repository.updateHeroFields(mapOf("tamingXp" to (hero.tamingXp + 18L)))
                        repository.addJournalEntry(
                            LogCategory.CREATURE,
                            "Bonded with ${bio.customName}",
                            "${bio.customName}, ${bio.epithet} — ${bio.lore}"
                        )
                        _transient.update { state ->
                            val active = state.activeDungeon ?: return@update state
                            state.copy(
                                activeDungeon = active.copy(rooms = active.rooms + (roomId to room.copy(cleared = true))),
                                bannerMessage = "Bonded with ${bio.customName} (${bio.epithet})!"
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _transient.update { it.copy(errorMessage = "Creature lore generation failed: ${err.localizedMessage}") }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    fun startDungeonCombat(room: DungeonRoom) {
        val isBoss = room.type == DungeonRoomType.BOSS_STAIRS
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.DungeonBattle(
                    roomId = room.id,
                    isBoss = isBoss,
                    foeName = room.enemyName,
                    foeTitle = if (isBoss) "Sanctum Floor Warden" else "Dungeon Guardian",
                    foeMaxHp = room.enemyHp,
                    foeAtk = room.enemyAtk,
                    foeDef = room.enemyDef,
                    foeSpeed = if (isBoss) 148f else 128f,
                    foeAttackIntervalMs = if (isBoss) 1300L else 1550L,
                    tacticsHint = room.aiClueText.ifBlank { "Watch for the glowing red ring and dash clear before impact!" }
                )
            )
        }
    }

    // --- Rival Arena ---
    fun prepareRivalIntro(hero: HeroProfile, rival: ArenaRivalTemplate) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "${rival.name} steps onto the arena sand...", errorMessage = null) }
            aiEngine.generateRivalChallenge(hero, rival).fold(
                onSuccess = { intro ->
                    _transient.update { state ->
                        state.copy(rivalIntros = state.rivalIntros + (rival.id to intro))
                    }
                },
                onFailure = { err ->
                    _transient.update { it.copy(errorMessage = "Rival dialogue failed: ${err.localizedMessage}") }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    fun startArenaDuel(rival: ArenaRivalTemplate) {
        val intro = _transient.value.rivalIntros[rival.id]
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.ArenaDuel(
                    rival = rival,
                    aiIntro = intro
                )
            )
        }
    }

    fun cancelActiveCombat() {
        _transient.update { it.copy(activeCombat = null) }
    }

    fun finishActiveCombat(
        hero: HeroProfile,
        activeCreature: AetherCreature?,
        victory: Boolean,
        remainingHp: Int,
        maxHp: Int,
        potionsUsed: Int
    ) {
        val session = _transient.value.activeCombat ?: return
        _transient.update { it.copy(activeCombat = null, aiBusy = true, aiStatusMessage = "AI Game Master narrating climax...") }

        viewModelScope.launch {
            val newPotions = (hero.potionsCount - potionsUsed.toLong()).coerceAtLeast(0L)
            when (session) {
                is ActiveCombatSession.DungeonBattle -> {
                    val run = _transient.value.activeDungeon
                    if (victory && run != null) {
                        val goldReward = if (session.isBoss) 140L else 50L
                        val apReward = if (session.isBoss) 45L else 18L
                        val xpReward = if (session.isBoss) 85L else 35L
                        val newXp = hero.xp + xpReward
                        val newLevel = computeLevelFromXp(hero.level, newXp)
                        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L) + if (session.isBoss) 1L else 0L

                        val updatedRooms = run.rooms + (session.roomId to run.rooms[session.roomId]!!.copy(cleared = true))
                        _transient.update {
                            it.copy(
                                activeDungeon = run.copy(
                                    rooms = updatedRooms,
                                    runGoldEarned = run.runGoldEarned + goldReward.toInt(),
                                    runApEarned = run.runApEarned + apReward.toInt(),
                                    floorCompleted = run.floorCompleted || session.isBoss
                                )
                            )
                        }

                        val updates = mutableMapOf<String, Any>(
                            "gold" to (hero.gold + goldReward),
                            "ap" to (hero.ap + apReward),
                            "xp" to newXp,
                            "level" to newLevel,
                            "sphereLevels" to (hero.sphereLevels + gainedSlv),
                            "potionsCount" to newPotions,
                            "powerSpheres" to (hero.powerSpheres + 1L)
                        )
                        if (session.isBoss) {
                            updates["dungeonsCleared"] = hero.dungeonsCleared + 1L
                            updates["keySpheres"] = hero.keySpheres + 1L
                            updates["abilitySpheres"] = hero.abilitySpheres + 1L
                        }
                        repository.updateHeroFields(updates).onSuccess {
                            val updatedHero = hero.copy(
                                level = newLevel,
                                dungeonsCleared = if (session.isBoss) hero.dungeonsCleared + 1L else hero.dungeonsCleared
                            )
                            syncTownTierIfNeeded(updatedHero, villagersState.value)
                        }
                    } else {
                        repository.updateHeroFields(mapOf("potionsCount" to newPotions))
                    }
                }
                is ActiveCombatSession.ArenaDuel -> {
                    val rival = session.rival
                    if (victory) {
                        val newXp = hero.xp + 55L
                        val newLevel = computeLevelFromXp(hero.level, newXp)
                        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)
                        val updates = mapOf(
                            "gold" to (hero.gold + rival.rewardGold.toLong()),
                            "ap" to (hero.ap + rival.rewardAp.toLong()),
                            "xp" to newXp,
                            "level" to newLevel,
                            "sphereLevels" to (hero.sphereLevels + gainedSlv),
                            "arenaRating" to (hero.arenaRating + 35L),
                            "arenaWins" to (hero.arenaWins + 1L),
                            "manaSpheres" to (hero.manaSpheres + 1L),
                            "potionsCount" to newPotions
                        )
                        repository.updateHeroFields(updates).onSuccess {
                            val updatedHero = hero.copy(
                                level = newLevel,
                                arenaWins = hero.arenaWins + 1L
                            )
                            syncTownTierIfNeeded(updatedHero, villagersState.value)
                        }
                    } else {
                        repository.updateHeroFields(
                            mapOf(
                                "arenaRating" to (hero.arenaRating - 10L).coerceAtLeast(800L),
                                "potionsCount" to newPotions
                            )
                        )
                    }
                }
            }

            aiEngine.narrateActionCombatOutcome(
                hero = hero,
                enemyName = session.foeName,
                victory = victory,
                remainingHp = remainingHp,
                maxHp = maxHp,
                companionName = activeCreature?.customName
            ).fold(
                onSuccess = { narration ->
                    _transient.update { it.copy(lastCombatNarration = narration) }
                    repository.addJournalEntry(
                        category = if (session is ActiveCombatSession.ArenaDuel) LogCategory.ARENA else LogCategory.DUNGEON,
                        title = "${if (victory) "Victory" else "Retreat"} vs ${session.foeName}",
                        narration = narration
                    )
                },
                onFailure = { err ->
                    _transient.update { it.copy(errorMessage = "Combat narration error: ${err.localizedMessage}") }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    // --- Creatures ---
    fun setActiveCreature(creatureId: String) {
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("activeCreatureId" to creatureId))
                .onSuccess { _transient.update { it.copy(bannerMessage = "Active companion updated!") } }
        }
    }

    fun bondWithCreature(hero: HeroProfile, creature: AetherCreature) {
        val goldCost = 25L
        if (hero.gold < goldCost) {
            _transient.update { it.copy(errorMessage = "Sanctuary treat costs 25 Gold.") }
            return
        }
        val newBond = (creature.bond + 12L).coerceAtMost(100L)
        val newLevel = (creature.level + 1L).coerceAtMost(99L)
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold - goldCost),
                    "tamingXp" to (hero.tamingXp + 15L)
                )
            )
            repository.updateCreature(
                creature.id,
                mapOf(
                    "bond" to newBond,
                    "level" to newLevel,
                    "baseAtk" to (creature.baseAtk + 2L).coerceAtMost(999L),
                    "baseDef" to (creature.baseDef + 2L).coerceAtMost(999L),
                    "baseSpd" to (creature.baseSpd + 1L).coerceAtMost(999L)
                )
            ).onSuccess {
                _transient.update { it.copy(bannerMessage = "${creature.customName} reached Lv.$newLevel (Bond $newBond%)!") }
            }
        }
    }

    fun summonSanctuaryCreature(hero: HeroProfile) {
        val goldCost = 85L
        if (hero.gold < goldCost) {
            _transient.update { it.copy(errorMessage = "Sanctuary summoning chime costs 85 Gold.") }
            return
        }
        val species = GameWorldCatalog.creatureSpecies[Random.nextInt(GameWorldCatalog.creatureSpecies.size)]
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Calling a wild Aetherkin with Gemini lore...", errorMessage = null) }
            aiEngine.generateCreatureLore(
                species = species,
                hero = hero,
                originContext = "Drawn to the Sanctuary Grove's harmonic chime at Town Tier ${hero.townTier}."
            ).fold(
                onSuccess = { bio ->
                    val creature = AetherCreature(
                        userId = currentUserId,
                        speciesId = species.id,
                        customName = bio.customName,
                        epithet = bio.epithet,
                        element = species.element.name,
                        lore = bio.lore,
                        personality = bio.personality,
                        level = hero.level.coerceIn(1L, 99L),
                        bond = 20L,
                        baseAtk = (species.baseAtk + hero.level.toInt()).toLong(),
                        baseDef = (species.baseDef + hero.level.toInt()).toLong(),
                        baseSpd = (species.baseSpd + 1).toLong(),
                        abilityName = species.abilityName
                    )
                    repository.updateHeroFields(
                        mapOf(
                            "gold" to (hero.gold - goldCost),
                            "tamingXp" to (hero.tamingXp + 20L)
                        )
                    )
                    repository.addCreature(creature).onSuccess {
                        repository.addJournalEntry(
                            LogCategory.CREATURE,
                            "Summoned ${bio.customName}",
                            "${bio.customName} (${bio.epithet}) joined your Sanctuary."
                        )
                        _transient.update { it.copy(bannerMessage = "Welcomed ${bio.customName}, ${bio.epithet}!") }
                    }
                },
                onFailure = { err ->
                    _transient.update { it.copy(errorMessage = "Creature summoning failed: ${err.localizedMessage}") }
                }
            )
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    private fun computeLevelFromXp(currentLevel: Long, totalXp: Long): Long {
        var lvl = currentLevel
        while (lvl < 99L && totalXp >= lvl * 100L) {
            lvl++
        }
        return lvl
    }

    private companion object {
        const val TAG = "RpgViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
