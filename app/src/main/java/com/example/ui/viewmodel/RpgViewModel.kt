package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveBeastErrand
import com.example.data.AetherAiEngine
import com.example.data.AiRivalIntro
import com.example.data.EndgamePrefsStore
import com.example.data.EndgameProgressionState
import com.example.data.RpgDataSource
import com.example.model.AchievementTemplate
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.ArenaRivalTemplate
import com.example.model.BattleLootCatalog
import com.example.model.BattleLootRollResult
import com.example.model.BossPhaseMechanic
import com.example.model.CraftRecipe
import com.example.model.DungeonFloorModifier
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.DungeonRoomType
import com.example.model.DungeonRunState
import com.example.model.EndgameCatalog
import com.example.model.FinisherAuraStyle
import com.example.model.GameWorldCatalog
import com.example.model.GearPerkId
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.HeroRace
import com.example.model.HiddenDungeonTemplate
import com.example.model.LodgingTierTemplate
import com.example.model.LogCategory
import com.example.model.MasterSchoolTemplate
import com.example.model.MasterShopEffect
import com.example.model.MasterShopItem
import com.example.model.MysteryDungeonGenerator
import com.example.model.ProfessionType
import com.example.model.PuzzleKind
import com.example.model.QuestCategory
import com.example.model.QuestDungeonTemplate
import com.example.model.SanctuaryErrandTemplate
import com.example.model.SkillUpgradeOption
import com.example.model.SphereGridCatalog
import com.example.model.SphereNode
import com.example.model.SphereNodeType
import com.example.model.TownEventTemplate
import com.example.model.UiState
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.model.VillagerStoryChapter
import com.example.ui.screens.MasterMiniGameResult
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
        override val tacticsHint: String,
        val floorModifier: DungeonFloorModifier = DungeonFloorModifier.NONE,
        val bossMechanic: BossPhaseMechanic = BossPhaseMechanic.NONE,
        val initialHeroHp: Int? = null,
        val isEndlessSpire: Boolean = false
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

    data class TownBrawl(
        val questId: String,
        override val foeName: String,
        override val foeTitle: String,
        override val foeMaxHp: Int,
        override val foeAtk: Int,
        override val foeDef: Int,
        override val foeSpeed: Float,
        override val foeAttackIntervalMs: Long = 1400L,
        override val tacticsHint: String
    ) : ActiveCombatSession
}

data class BattleOutcomeSummary(
    val foeName: String,
    val victory: Boolean,
    val goldEarned: Long,
    val apEarned: Long,
    val xpEarned: Long,
    val droppedItems: List<String> = emptyList(),
    val droppedClassSkillTitle: String? = null,
    val droppedClassSkillDesc: String? = null,
    val droppedBeastSkillTitle: String? = null,
    val empoweredBeastName: String? = null,
    val discoveredInsightTitle: String? = null,
    val discoveredInsightProgress: String? = null,
    val unlockedHiddenDungeonNow: Boolean = false,
    val narration: String = "",
    val isAiNarrationPending: Boolean = false
)

data class RpgTransientState(
    val aiBusy: Boolean = false,
    val aiStatusMessage: String? = null,
    val bannerMessage: String? = null,
    val errorMessage: String? = null,
    val activeDungeon: DungeonRunState? = null,
    val flavorLoadingRoomIds: Set<String> = emptySet(),
    val activeCombat: ActiveCombatSession? = null,
    val lastBattleSummary: BattleOutcomeSummary? = null,
    val lastMasterNarration: String? = null,
    val rivalIntros: Map<String, AiRivalIntro> = emptyMap(),
    val dynamicQuests: List<GuildQuestTemplate> = emptyList(),
    val dynamicEvents: List<TownEventTemplate> = emptyList()
)

class RpgViewModel(
    private val repository: RpgDataSource,
    private val aiEngine: AetherAiEngine,
    private val currentUserId: String,
    private val endgameStore: EndgamePrefsStore? = null
) : ViewModel() {

    val endgameState: StateFlow<EndgameProgressionState> =
        endgameStore?.state ?: MutableStateFlow(EndgameProgressionState()).asStateFlow()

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

    fun clearLastBattleSummary() {
        _transient.update { it.copy(lastBattleSummary = null) }
    }

    fun createHero(
        heroName: String,
        heroClass: HeroClass,
        race: HeroRace = HeroRace.HUMAN,
        gender: HeroGender = HeroGender.MALE,
        seedCode: String = HeroIdentityCatalog.generateUniqueSeedCode(heroName)
    ) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Awakening your lineage & companion lore...", errorMessage = null) }
            val species = GameWorldCatalog.speciesById(heroClass.starterSpeciesId)
            val initialTokens = HeroIdentityCatalog.buildTokens(
                existingTokens = listOf(heroClass.startNodeId),
                race = race,
                gender = gender,
                seedToken = seedCode
            )
            val tempHero = HeroProfile(
                userId = currentUserId,
                heroName = heroName.ifBlank { "Aldric" },
                heroClass = heroClass.name,
                unlockedNodeIds = initialTokens
            )
            val bioResult = aiEngine.generateCreatureLore(
                species = species,
                hero = tempHero,
                originContext = "Starter spirit partner met at the Oakhaven Guild Gate by a ${gender.displayName} ${race.displayName}."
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
                    repository.createInitialHero(heroName, heroClass, starter, initialTokens)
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

    fun updateHeroAppearance(
        hero: HeroProfile,
        race: HeroRace,
        gender: HeroGender,
        seedCode: String = HeroIdentityCatalog.generateUniqueSeedCode(hero.heroName)
    ) {
        viewModelScope.launch {
            val updatedTokens = HeroIdentityCatalog.buildTokens(
                existingTokens = hero.unlockedNodeIds,
                race = race,
                gender = gender,
                seedToken = seedCode
            )
            repository.updateHeroFields(mapOf("unlockedNodeIds" to updatedTokens))
                .onSuccess {
                    val dna = HeroIdentityCatalog.resolveDnaFromParts(
                        seedCode = seedCode,
                        race = race,
                        gender = gender,
                        heroClass = hero.heroClassEnum(),
                        heroName = hero.heroName
                    )
                    _transient.update {
                        it.copy(bannerMessage = "Updated look: ${dna.uniqueLookSummary}")
                    }
                }
                .onFailure { err ->
                    _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Failed to update appearance.") }
                }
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

    fun exchangeSphereLevelForCrystal(hero: HeroProfile, sphereField: String) {
        val costSlv = if (sphereField == "keySpheres") 2L else 1L
        val label = when (sphereField) {
            "powerSpheres" -> "Power Sphere"
            "manaSpheres" -> "Mana Sphere"
            "abilitySpheres" -> "Ability Sphere"
            "keySpheres" -> "Key Sphere"
            else -> return
        }
        if (hero.sphereLevels < costSlv) {
            _transient.update {
                it.copy(errorMessage = "Need $costSlv Sphere Level(s) to distill 1 $label. Convert 30 AP or clear dungeons.")
            }
            return
        }
        val currentCount = when (sphereField) {
            "powerSpheres" -> hero.powerSpheres
            "manaSpheres" -> hero.manaSpheres
            "abilitySpheres" -> hero.abilitySpheres
            "keySpheres" -> hero.keySpheres
            else -> 0L
        }
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "sphereLevels" to (hero.sphereLevels - costSlv),
                    sphereField to (currentCount + 1L)
                )
            ).onSuccess {
                _transient.update { it.copy(bannerMessage = "Distilled +1 $label for unlocking abilities!") }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage) }
            }
        }
    }

    fun moveCursorToNode(hero: HeroProfile, targetNode: SphereNode) {
        val current = SphereGridCatalog.findNode(hero.activeNodeId) ?: return
        if (targetNode.id == current.id) return
        val canMove = current.neighbors.contains(targetNode.id) ||
            hero.unlockedNodeIds.contains(targetNode.id)
        if (!canMove) {
            _transient.update { it.copy(errorMessage = "Move along connected sphere paths or jump to any awakened node.") }
            return
        }
        // Moving across the Sphere Grid is completely FREE—Spheres are only used to unlock abilities and upgrades.
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf("activeNodeId" to targetNode.id)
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
        val missingReqs = SphereGridCatalog.missingRequirementsForNode(hero, node)
        if (missingReqs.isNotEmpty()) {
            _transient.update { it.copy(errorMessage = "Requirements unmet: ${missingReqs.joinToString(", ")}") }
            return
        }
        if (!SphereGridCatalog.hasSpheresForNode(hero, node)) {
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
            SphereNodeType.PARAGON -> {
                updates["abilitySpheres"] = hero.abilitySpheres - 2L
                updates["powerSpheres"] = hero.powerSpheres - 1L
                updates["manaSpheres"] = hero.manaSpheres - 1L
            }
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

    fun unlockSkillUpgrade(hero: HeroProfile, upgrade: SkillUpgradeOption) {
        if (hero.unlockedNodeIds.contains(upgrade.id)) {
            _transient.update { it.copy(bannerMessage = "${upgrade.title} is already awakened.") }
            return
        }
        val missingReqs = SphereGridCatalog.missingRequirementsForUpgrade(hero, upgrade)
        if (missingReqs.isNotEmpty()) {
            _transient.update { it.copy(errorMessage = "Requirements unmet: ${missingReqs.joinToString(", ")}") }
            return
        }
        if (!SphereGridCatalog.hasSpheresForUpgrade(hero, upgrade)) {
            _transient.update {
                it.copy(errorMessage = "Requires ${SphereGridCatalog.upgradeSphereCostLabel(upgrade)}.")
            }
            return
        }

        val updates = mutableMapOf<String, Any>(
            "unlockedNodeIds" to (hero.unlockedNodeIds + upgrade.id).distinct()
        )
        if (upgrade.powerSphereCost > 0) {
            updates["powerSpheres"] = hero.powerSpheres - upgrade.powerSphereCost
        }
        if (upgrade.manaSphereCost > 0) {
            updates["manaSpheres"] = hero.manaSpheres - upgrade.manaSphereCost
        }
        if (upgrade.abilitySphereCost > 0) {
            updates["abilitySpheres"] = hero.abilitySpheres - upgrade.abilitySphereCost
        }
        if (upgrade.keySphereCost > 0) {
            updates["keySpheres"] = hero.keySpheres - upgrade.keySphereCost
        }

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                _transient.update {
                    it.copy(bannerMessage = "Skill evolved to ${upgrade.title}!")
                }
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

    // --- Mystery Dungeon & Endless Challenge Spire ---
    fun enterNewDungeon(hero: HeroProfile) {
        val nextFloor = (hero.dungeonsCleared.toInt() + 1).coerceAtLeast(1)
        val run = MysteryDungeonGenerator.generateRun(nextFloor)
        _transient.update {
            it.copy(
                activeDungeon = run,
                errorMessage = null,
                bannerMessage = "Entered ${run.themeName} (Floor $nextFloor) • Mod: ${run.floorModifier.title}!"
            )
        }
        requestAiFlavorForRoom(run, run.rooms[run.currentRoomId]!!)
    }

    fun enterEndlessSpire(hero: HeroProfile, startFresh: Boolean = false) {
        if (startFresh) {
            endgameStore?.resetActiveSpireClimb()
        }
        val currentSpireFloor = if (startFresh) 0 else endgameState.value.spireCurrentFloor
        val nextFloor = (currentSpireFloor + 1).coerceAtLeast(1)
        if (currentSpireFloor == 0) {
            endgameStore?.updateSpireProgress(currentFloor = 1, carryHp = 0)
        }
        val run = MysteryDungeonGenerator.generateEndlessSpireRun(nextFloor, hero.level.toInt())
        _transient.update {
            it.copy(
                activeDungeon = run,
                errorMessage = null,
                bannerMessage = "Endless Spire Floor $nextFloor • Mod: ${run.floorModifier.title} (No free heal between floors!)"
            )
        }
        requestAiFlavorForRoom(run, run.rooms[run.currentRoomId]!!)
    }

    fun enterHiddenDungeon(hero: HeroProfile, template: HiddenDungeonTemplate) {
        if (!BattleLootCatalog.isHiddenDungeonUnlocked(hero, template)) {
            val have = BattleLootCatalog.insightCountFor(hero, template)
            _transient.update {
                it.copy(errorMessage = "Need ${template.requiredInsights - have} more insight(s) from battle drops to unlock ${template.name}.")
            }
            return
        }
        val run = MysteryDungeonGenerator.generateHiddenRun(template, hero.level.toInt())
        _transient.update {
            it.copy(
                activeDungeon = run,
                errorMessage = null,
                bannerMessage = "Entered Secret Sanctum: ${template.name}!"
            )
        }
        requestAiFlavorForRoom(run, run.rooms[run.currentRoomId]!!)
    }

    fun enterQuestUnlockedDungeon(hero: HeroProfile, template: QuestDungeonTemplate) {
        if (!GuildQuestCatalog.isQuestDungeonUnlocked(hero, template)) {
            val have = GuildQuestCatalog.completedQuestCount(hero)
            _transient.update {
                it.copy(errorMessage = "Complete ${template.requiredQuestsCompleted - have} more Guild Quest(s) to unlock ${template.name}.")
            }
            return
        }
        val run = MysteryDungeonGenerator.generateQuestRun(template, hero.level.toInt())
        _transient.update {
            it.copy(
                activeDungeon = run,
                errorMessage = null,
                bannerMessage = "Entered Guild Expedition: ${template.name}!"
            )
        }
        requestAiFlavorForRoom(run, run.rooms[run.currentRoomId]!!)
    }

    // --- Adventurer's Guild Quests & Town Events ---
    fun acceptGuildQuest(hero: HeroProfile, quest: GuildQuestTemplate) {
        if (!GuildQuestCatalog.isQuestEligible(hero, quest)) {
            _transient.update { it.copy(errorMessage = "You do not yet meet the Guild requirements for ${quest.title}.") }
            return
        }
        if (GuildQuestCatalog.isQuestActive(hero, quest.id)) {
            _transient.update { it.copy(bannerMessage = "${quest.title} is already in your Active Quests.") }
            return
        }
        val updatedTokens = (hero.unlockedNodeIds + GuildQuestCatalog.activeToken(quest.id)).distinct().take(120)
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("unlockedNodeIds" to updatedTokens)).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Accepted: ${quest.title}",
                    "${quest.giver} posted this contract at the Oakhaven Adventurer's Guild."
                )
                _transient.update {
                    it.copy(bannerMessage = "Signed up for ${quest.title}! Check Active Quests.")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Could not accept quest.") }
            }
        }
    }

    fun completeGuildQuest(
        hero: HeroProfile,
        quest: GuildQuestTemplate,
        bonusGold: Long = 0L,
        bonusAp: Long = 0L
    ) {
        if (GuildQuestCatalog.isQuestCompleted(hero, quest.id)) return
        val wasGuildMember = GuildQuestCatalog.isGuildMember(hero)
        val priorCompleted = GuildQuestCatalog.completedQuestCount(hero)

        val cleaned = hero.unlockedNodeIds.filterNot { it == GuildQuestCatalog.activeToken(quest.id) }
        val additions = buildList {
            add(GuildQuestCatalog.doneToken(quest.id))
            if (quest.category == QuestCategory.BEGINNER_TRIAL) {
                add(GuildQuestCatalog.TOKEN_GUILD_MEMBER)
            }
        }
        val updatedTokens = (cleaned + additions).distinct().take(120)

        val totalGold = quest.rewardGold + bonusGold
        val totalAp = quest.rewardAp + bonusAp
        val newXp = hero.xp + quest.rewardXp
        val newLevel = computeLevelFromXp(hero.level, newXp)
        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

        val updates = mapOf(
            "gold" to (hero.gold + totalGold),
            "ap" to (hero.ap + totalAp),
            "xp" to newXp,
            "level" to newLevel,
            "sphereLevels" to (hero.sphereLevels + gainedSlv),
            "abilitySpheres" to (hero.abilitySpheres + quest.rewardAbilitySpheres).coerceAtMost(9999L),
            "powerSpheres" to (hero.powerSpheres + quest.rewardPowerSpheres).coerceAtMost(9999L),
            "keySpheres" to (hero.keySpheres + quest.rewardKeySpheres).coerceAtMost(999L),
            "unlockedNodeIds" to updatedTokens
        )

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                val newCompleted = priorCompleted + 1
                val updatedHero = hero.copy(level = newLevel, unlockedNodeIds = updatedTokens)
                syncTownTierIfNeeded(updatedHero, villagersState.value)

                val milestoneUnlock = buildString {
                    if (!wasGuildMember && quest.category == QuestCategory.BEGINNER_TRIAL) {
                        append(" Official Guild Membership unlocked!")
                    }
                    val unlockedEvents = GuildQuestCatalog.townEvents.filter { it.requiredQuestsCompleted == newCompleted }
                    val unlockedDungeons = GuildQuestCatalog.questDungeons.filter { it.requiredQuestsCompleted == newCompleted }
                    if (unlockedEvents.isNotEmpty() || unlockedDungeons.isNotEmpty()) {
                        append(" Unlocked: ")
                        append((unlockedEvents.map { it.title } + unlockedDungeons.map { it.name }).joinToString(", "))
                        append("!")
                    }
                }

                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Quest Completed: ${quest.title}",
                    "Earned +${totalGold}G, +${totalAp} AP, +${quest.rewardXp} XP.$milestoneUnlock"
                )
                _transient.update {
                    it.copy(
                        bannerMessage = "Completed ${quest.title}: +${totalGold}G, +${totalAp} AP!$milestoneUnlock"
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Quest completion failed.") }
            }
        }
    }

    fun startTownQuestCombat(quest: GuildQuestTemplate) {
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = quest.id,
                    foeName = quest.targetFoeName.ifBlank { "Town Troublemaker" },
                    foeTitle = quest.targetFoeTitle.ifBlank { "Oakhaven Menace" },
                    foeMaxHp = quest.foeHp,
                    foeAtk = quest.foeAtk,
                    foeDef = quest.foeDef,
                    foeSpeed = quest.foeSpeed,
                    tacticsHint = quest.tacticsHint.ifBlank { "Dash clear of the red attack ring and counterattack!" }
                )
            )
        }
    }

    fun triggerTownEvent(hero: HeroProfile, event: TownEventTemplate) {
        if (!GuildQuestCatalog.isTownEventUnlocked(hero, event)) {
            val need = event.requiredQuestsCompleted - GuildQuestCatalog.completedQuestCount(hero)
            _transient.update { it.copy(errorMessage = "Complete $need more Guild Quest(s) to unlock ${event.title}.") }
            return
        }
        if (GuildQuestCatalog.isTownEventClaimed(hero, event.id)) {
            _transient.update { it.copy(bannerMessage = "You already celebrated ${event.title}!") }
            return
        }
        val updatedTokens = (hero.unlockedNodeIds + GuildQuestCatalog.eventDoneToken(event.id)).distinct().take(120)
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold + event.rewardGold),
                    "ap" to (hero.ap + event.rewardAp),
                    "manaSpheres" to (hero.manaSpheres + event.rewardManaSpheres).coerceAtMost(9999L),
                    "keySpheres" to (hero.keySpheres + event.rewardKeySpheres).coerceAtMost(999L),
                    "abilitySpheres" to (hero.abilitySpheres + event.rewardAbilitySpheres).coerceAtMost(9999L),
                    "unlockedNodeIds" to updatedTokens
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Town Event: ${event.title}",
                    "${event.description} (+${event.rewardGold}G, +${event.rewardAp} AP)"
                )
                _transient.update {
                    it.copy(bannerMessage = "${event.title} celebrated! +${event.rewardGold}G, +${event.rewardAp} AP!")
                }
            }
        }
    }

    fun refreshRandomizedQuestsAndEvents(hero: HeroProfile) {
        if (_transient.value.aiBusy) return
        val townTier = GameWorldCatalog.computeTownTier(hero, villagersState.value).coerceAtLeast(hero.townTier.toInt())
        val completedCount = GuildQuestCatalog.completedQuestCount(hero)
        val seed = System.currentTimeMillis()

        viewModelScope.launch {
            _transient.update {
                it.copy(
                    aiBusy = true,
                    aiStatusMessage = "AI Game Master scripting randomized Guild quests & town events...",
                    errorMessage = null
                )
            }
            val questResult = aiEngine.generateRandomizedQuestBoard(hero, townTier, completedCount, seed)
            val eventResult = aiEngine.generateRandomizedTownEvent(hero, townTier, completedCount, seed + 17L)

            val freshQuests = questResult.getOrElse {
                GuildQuestCatalog.buildRandomizedFallbackQuests(hero, seed)
            }
            val freshEvent = eventResult.getOrElse {
                GuildQuestCatalog.buildRandomizedFallbackEvent(hero, seed + 17L)
            }

            // Keep any dynamic quests the player has already accepted so active progress isn't lost
            val preservedActive = _transient.value.dynamicQuests.filter { GuildQuestCatalog.isQuestActive(hero, it.id) }
            val mergedQuests = (preservedActive + freshQuests).distinctBy { it.id }

            // Keep up to 3 latest dynamic events (keeping unclaimed/recent ones)
            val mergedEvents = (listOf(freshEvent) + _transient.value.dynamicEvents)
                .distinctBy { it.id }
                .take(3)

            val usedAi = questResult.isSuccess || eventResult.isSuccess
            _transient.update {
                it.copy(
                    dynamicQuests = mergedQuests,
                    dynamicEvents = mergedEvents,
                    aiBusy = false,
                    aiStatusMessage = null,
                    bannerMessage = if (usedAi) {
                        "AI scripted ${freshQuests.size} randomized Guild quests & event '${freshEvent.title}'!"
                    } else {
                        "Rolled ${freshQuests.size} randomized Guild quests & event '${freshEvent.title}'!"
                    }
                )
            }
        }
    }

    fun restAtLodgings(hero: HeroProfile, lodging: LodgingTierTemplate) {
        if (!GuildQuestCatalog.isLodgingUnlocked(hero, lodging)) {
            val need = lodging.requiredQuestsCompleted - GuildQuestCatalog.completedQuestCount(hero)
            _transient.update { it.copy(errorMessage = "Complete $need more Guild Quest(s) to unlock ${lodging.name}.") }
            return
        }
        if (hero.gold < lodging.goldRestCost) {
            _transient.update { it.copy(errorMessage = "Upkeep & rest at ${lodging.name} requires ${lodging.goldRestCost}G.") }
            return
        }
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold - lodging.goldRestCost),
                    "ap" to (hero.ap + lodging.restApReward),
                    "potionsCount" to (hero.potionsCount + lodging.restElixirsReward).coerceAtMost(999L),
                    "sphereLevels" to (hero.sphereLevels + lodging.restSphereLevelReward)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Rested at ${lodging.name}",
                    "Gained +${lodging.restApReward} AP, +${lodging.restElixirsReward} Elixir(s)" +
                        if (lodging.restSphereLevelReward > 0) " and +${lodging.restSphereLevelReward} Sphere Level." else "."
                )
                _transient.update {
                    it.copy(
                        bannerMessage = "Rested at ${lodging.name}: +${lodging.restApReward} AP, +${lodging.restElixirsReward} Elixir(s)!"
                    )
                }
            }
        }
    }

    fun trainAtMasterSchool(hero: HeroProfile, school: MasterSchoolTemplate) {
        if (!GuildQuestCatalog.isSchoolUnlocked(hero, school)) {
            val need = school.requiredQuestsCompleted - GuildQuestCatalog.completedQuestCount(hero)
            _transient.update { it.copy(errorMessage = "Complete $need more Guild Quest(s) to gain admission to ${school.schoolName}.") }
            return
        }
        if (hero.level < school.minHeroLevel) {
            _transient.update { it.copy(errorMessage = "${school.schoolName} requires Hero Lv.${school.minHeroLevel}+.") }
            return
        }
        if (hero.gold < school.tuitionGoldCost) {
            _transient.update { it.copy(errorMessage = "${school.schoolName} tuition costs ${school.tuitionGoldCost}G.") }
            return
        }
        val xpField = professionXpFieldName(school.linkedProfession)
        val currentProfXp = GameWorldCatalog.professionXpFor(hero, school.linkedProfession)
        val newXp = hero.xp + 35L
        val newLevel = computeLevelFromXp(hero.level, newXp)
        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold - school.tuitionGoldCost),
                    xpField to (currentProfXp + school.rewardProfessionXp),
                    "ap" to (hero.ap + school.rewardAp),
                    "xp" to newXp,
                    "level" to newLevel,
                    "sphereLevels" to (hero.sphereLevels + gainedSlv)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Studied at ${school.schoolName}",
                    "${school.masterName} instructed you in late-game ${school.linkedProfession.displayName} (+${school.rewardProfessionXp} Prof XP, +${school.rewardAp} AP)."
                )
                _transient.update {
                    it.copy(
                        bannerMessage = "${school.masterName} trained you at ${school.schoolName}: +${school.rewardProfessionXp} ${school.linkedProfession.displayName} XP & +${school.rewardAp} AP!"
                    )
                }
            }
        }
    }

    fun clearActiveDungeon() {
        _transient.update { it.copy(activeDungeon = null) }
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
            _transient.update { state ->
                state.copy(
                    flavorLoadingRoomIds = state.flavorLoadingRoomIds + room.id,
                    errorMessage = null
                )
            }
            val result = aiEngine.narrateDungeonRoomAndClue(run.themeName, run.floorNumber, room, room.puzzle)
            val flavor = result.getOrElse { buildFallbackRoomFlavor(run, room) }
            _transient.update { state ->
                val active = state.activeDungeon
                if (active == null || active.runId != run.runId) {
                    return@update state.copy(flavorLoadingRoomIds = state.flavorLoadingRoomIds - room.id)
                }
                val existingRoom = active.rooms[room.id]
                    ?: return@update state.copy(flavorLoadingRoomIds = state.flavorLoadingRoomIds - room.id)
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
                    ),
                    flavorLoadingRoomIds = state.flavorLoadingRoomIds - room.id
                )
            }
        }
    }

    private fun buildFallbackRoomFlavor(
        run: DungeonRunState,
        room: DungeonRoom
    ): com.example.data.AiDungeonFlavor {
        val desc = when (room.type) {
            DungeonRoomType.ENTRANCE ->
                "Lanternlight spills across the threshold of ${run.themeName} (Floor ${run.floorNumber}), awakening carved directional glyphs along the stone arches."
            DungeonRoomType.PUZZLE_CHAMBER ->
                "A resonant mechanism of amber gears and dormant sigil plates hums across the flagstones of ${run.themeName}."
            DungeonRoomType.CLUE_SHRINE ->
                "Ancient explorers inscribed crystalline tallies along this quiet pedestal inside ${run.themeName}."
            DungeonRoomType.TREASURE ->
                "A gilded relic coffer rests inside a faint protective ward, untouched since the last Guild expedition."
            DungeonRoomType.CREATURE_DEN ->
                "Soft bioluminescent moss carpets this hollow where an untamed Aetherkin watches curiously from the shadows."
            DungeonRoomType.SKIRMISH ->
                "${room.enemyName.ifBlank { "A sanctum sentinel" }} steps forward from the mist, blades ringing across the chamber stone."
            DungeonRoomType.BOSS_STAIRS ->
                "Runic pressure swells around the Apex Sanctum Gate as ${room.enemyName.ifBlank { "the Floor Warden" }} guards the descent."
        }
        val clue = when (room.type) {
            DungeonRoomType.PUZZLE_CHAMBER ->
                room.puzzle?.let { "Study the seal carefully: ${it.solutionSummaryForAi()}" }
                    ?: "Align every rune on the pedestal before forcing the lock."
            DungeonRoomType.CLUE_SHRINE ->
                "Touch the shrine pedestal to claim +12 AP and etch this chamber's route into your chronicle."
            DungeonRoomType.TREASURE ->
                "The ward-ring drops as soon as you open the coffer—claim the spoils before advancing."
            DungeonRoomType.CREATURE_DEN ->
                "Lower your weapon and offer an Aether chime to bond this wild spirit to your Sanctuary."
            DungeonRoomType.SKIRMISH, DungeonRoomType.BOSS_STAIRS ->
                "Watch the glowing crimson telegraph ring—dash clear before impact, then counter with your companion!"
            DungeonRoomType.ENTRANCE ->
                "Follow highlighted corridors on the map grid to uncover shrines, vaults, and the Apex Gate."
        }
        return com.example.data.AiDungeonFlavor(roomDescription = desc, clueText = clue)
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
                bannerMessage = if (solvedNow && !room.cleared) {
                    "Puzzle Solved! +55 Gold, +20 AP & +1 Mana Sphere!"
                } else {
                    it.bannerMessage
                }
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
        val run = _transient.value.activeDungeon
        val isBoss = room.type == DungeonRoomType.BOSS_STAIRS
        val carryHp = if (run?.isEndlessSpire == true) endgameState.value.spireCarryHp.takeIf { it > 0 } else null
        val bossMechanic = if (isBoss) room.bossMechanic else BossPhaseMechanic.NONE
        val hint = if (bossMechanic != BossPhaseMechanic.NONE) {
            "${bossMechanic.telegraphHint} ${room.aiClueText}".trim()
        } else {
            room.aiClueText.ifBlank { "Watch for the glowing red ring and dash clear before impact!" }
        }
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
                    tacticsHint = hint,
                    floorModifier = run?.floorModifier ?: DungeonFloorModifier.NONE,
                    bossMechanic = bossMechanic,
                    initialHeroHp = carryHp,
                    isEndlessSpire = run?.isEndlessSpire == true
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
        val dna = HeroIdentityCatalog.resolveDna(hero)
        val companionLine = activeCreature?.customName?.let { " alongside $it" }.orEmpty()
        val instantNarration = if (victory) {
            "${hero.heroName} unleashed ${dna.signatureFinisherTitle}$companionLine to fell ${session.foeName}!"
        } else {
            "${hero.heroName} weathered ${session.foeName}'s surge and tactically withdrew to regroup."
        }

        val newPotions = (hero.potionsCount - potionsUsed.toLong()).coerceAtLeast(0L)
        var totalGoldEarned = 0L
        var totalApEarned = 0L
        var totalXpEarned = 0L
        var lootRoll: BattleLootRollResult? = null
        var updatedDungeonAfterWin: DungeonRunState? = null
        var heroUpdates: Map<String, Any> = mapOf("potionsCount" to newPotions)
        var syncTierHeroSnapshot: HeroProfile? = null

        when (session) {
            is ActiveCombatSession.DungeonBattle -> {
                val run = _transient.value.activeDungeon
                if (victory && run != null) {
                    val baseGold = if (session.isBoss) 140L else 50L
                    val roll = BattleLootCatalog.rollMonsterLoot(
                        hero = hero,
                        foeName = session.foeName,
                        isBoss = session.isBoss,
                        isArena = false,
                        creatures = creaturesState.value
                    )
                    lootRoll = roll
                    val goldReward = ((baseGold + roll.bonusGold) * run.goldMultiplier).toLong()
                    val spireBonus = if (run.isEndlessSpire) run.spireFloor * 10L else 0L
                    val apReward = ((if (session.isBoss) 45L else 18L) * if (run.isHiddenDungeon) 2L else 1L) + spireBonus
                    val xpReward = ((if (session.isBoss) 85L else 35L) * if (run.isHiddenDungeon) 2L else 1L) + spireBonus

                    val activeExpeditionQuest = GuildQuestCatalog.activeQuests(hero, _transient.value.dynamicQuests)
                        .firstOrNull { it.category == QuestCategory.DUNGEON_EXPEDITION }
                    val expeditionGold = activeExpeditionQuest?.rewardGold ?: 0L
                    val expeditionAp = activeExpeditionQuest?.rewardAp ?: 0L
                    val expeditionXp = activeExpeditionQuest?.rewardXp ?: 0L
                    val expeditionKey = activeExpeditionQuest?.rewardKeySpheres ?: 0L

                    totalGoldEarned = goldReward + expeditionGold
                    totalApEarned = apReward + expeditionAp
                    totalXpEarned = xpReward + expeditionXp

                    val newXp = hero.xp + totalXpEarned
                    val newLevel = computeLevelFromXp(hero.level, newXp)
                    val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L) + if (session.isBoss) 1L else 0L

                    val existingRoom = run.rooms[session.roomId]
                    if (existingRoom != null) {
                        val updatedRooms = run.rooms + (session.roomId to existingRoom.copy(cleared = true))
                        updatedDungeonAfterWin = run.copy(
                            rooms = updatedRooms,
                            runGoldEarned = run.runGoldEarned + goldReward.toInt(),
                            runApEarned = run.runApEarned + apReward.toInt(),
                            floorCompleted = run.floorCompleted || session.isBoss
                        )
                    }

                    if (run.isEndlessSpire) {
                        endgameStore?.updateSpireProgress(
                            currentFloor = run.spireFloor,
                            carryHp = remainingHp.coerceAtLeast(1)
                        )
                    }

                    val bonusConvergenceKey = if (run.floorModifier.extraBossSphere && session.isBoss) 1L else 0L
                    val baseUnlocked = if (activeExpeditionQuest != null) {
                        hero.unlockedNodeIds.filterNot { it == GuildQuestCatalog.activeToken(activeExpeditionQuest.id) } +
                            GuildQuestCatalog.doneToken(activeExpeditionQuest.id)
                    } else {
                        hero.unlockedNodeIds
                    }
                    val newUnlocked = (baseUnlocked + listOfNotNull(
                        roll.droppedClassSkill?.id,
                        roll.droppedBeastSkill?.id,
                        roll.grantedInsightTag
                    )).distinct().take(120)

                    val updates = mutableMapOf<String, Any>(
                        "gold" to (hero.gold + totalGoldEarned),
                        "ap" to (hero.ap + totalApEarned),
                        "xp" to newXp,
                        "level" to newLevel,
                        "sphereLevels" to (hero.sphereLevels + gainedSlv),
                        "potionsCount" to (newPotions + roll.extraElixirs).coerceAtMost(999L),
                        "powerSpheres" to (hero.powerSpheres + 1L + roll.extraPowerSpheres).coerceAtMost(9999L),
                        "manaSpheres" to (hero.manaSpheres + roll.extraManaSpheres).coerceAtMost(9999L),
                        "abilitySpheres" to (hero.abilitySpheres + roll.extraAbilitySpheres + if (session.isBoss) 1L else 0L).coerceAtMost(9999L),
                        "keySpheres" to (hero.keySpheres + expeditionKey + roll.extraKeySpheres + bonusConvergenceKey + if (session.isBoss) 1L else 0L).coerceAtMost(999L),
                        "unlockedNodeIds" to newUnlocked
                    )
                    if (roll.weaponTierUp && hero.weaponTier < 10L) {
                        updates["weaponTier"] = hero.weaponTier + 1L
                    }
                    if (roll.charmTierUp && hero.charmTier < 10L) {
                        updates["charmTier"] = hero.charmTier + 1L
                    }
                    if (session.isBoss) {
                        updates["dungeonsCleared"] = hero.dungeonsCleared + 1L
                    }
                    heroUpdates = updates
                    syncTierHeroSnapshot = hero.copy(
                        level = newLevel,
                        dungeonsCleared = if (session.isBoss) hero.dungeonsCleared + 1L else hero.dungeonsCleared,
                        unlockedNodeIds = newUnlocked
                    )
                } else if (!victory && run?.isEndlessSpire == true) {
                    endgameStore?.resetActiveSpireClimb()
                }
            }
            is ActiveCombatSession.ArenaDuel -> {
                val rival = session.rival
                if (victory) {
                    val roll = BattleLootCatalog.rollMonsterLoot(
                        hero = hero,
                        foeName = session.foeName,
                        isBoss = false,
                        isArena = true,
                        creatures = creaturesState.value
                    )
                    lootRoll = roll
                    val goldReward = rival.rewardGold.toLong() + roll.bonusGold
                    val apReward = rival.rewardAp.toLong()
                    val xpReward = 55L
                    totalGoldEarned = goldReward
                    totalApEarned = apReward
                    totalXpEarned = xpReward

                    val newXp = hero.xp + xpReward
                    val newLevel = computeLevelFromXp(hero.level, newXp)
                    val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

                    val newUnlocked = (hero.unlockedNodeIds + listOfNotNull(
                        roll.droppedClassSkill?.id,
                        roll.droppedBeastSkill?.id,
                        roll.grantedInsightTag
                    )).distinct().take(120)

                    val updates = mutableMapOf<String, Any>(
                        "gold" to (hero.gold + goldReward),
                        "ap" to (hero.ap + apReward),
                        "xp" to newXp,
                        "level" to newLevel,
                        "sphereLevels" to (hero.sphereLevels + gainedSlv),
                        "arenaRating" to (hero.arenaRating + 35L),
                        "arenaWins" to (hero.arenaWins + 1L),
                        "powerSpheres" to (hero.powerSpheres + roll.extraPowerSpheres).coerceAtMost(9999L),
                        "manaSpheres" to (hero.manaSpheres + 1L + roll.extraManaSpheres).coerceAtMost(9999L),
                        "abilitySpheres" to (hero.abilitySpheres + roll.extraAbilitySpheres).coerceAtMost(9999L),
                        "keySpheres" to (hero.keySpheres + roll.extraKeySpheres).coerceAtMost(999L),
                        "potionsCount" to (newPotions + roll.extraElixirs).coerceAtMost(999L),
                        "unlockedNodeIds" to newUnlocked
                    )
                    if (roll.weaponTierUp && hero.weaponTier < 10L) {
                        updates["weaponTier"] = hero.weaponTier + 1L
                    }
                    if (roll.charmTierUp && hero.charmTier < 10L) {
                        updates["charmTier"] = hero.charmTier + 1L
                    }
                    heroUpdates = updates
                    syncTierHeroSnapshot = hero.copy(
                        level = newLevel,
                        arenaWins = hero.arenaWins + 1L
                    )
                } else {
                    heroUpdates = mapOf(
                        "arenaRating" to (hero.arenaRating - 10L).coerceAtLeast(800L),
                        "potionsCount" to newPotions
                    )
                }
            }
            is ActiveCombatSession.TownBrawl -> {
                val quest = (GuildQuestCatalog.quests + _transient.value.dynamicQuests).firstOrNull { it.id == session.questId }
                if (victory) {
                    val roll = BattleLootCatalog.rollMonsterLoot(
                        hero = hero,
                        foeName = session.foeName,
                        isBoss = false,
                        isArena = false,
                        creatures = creaturesState.value
                    )
                    lootRoll = roll
                    val questGold = quest?.rewardGold ?: 65L
                    val questAp = quest?.rewardAp ?: 20L
                    val questXp = quest?.rewardXp ?: 35L
                    totalGoldEarned = questGold + roll.bonusGold
                    totalApEarned = questAp
                    totalXpEarned = questXp

                    val newXp = hero.xp + totalXpEarned
                    val newLevel = computeLevelFromXp(hero.level, newXp)
                    val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

                    val filteredTokens = hero.unlockedNodeIds.filterNot {
                        quest != null && it == GuildQuestCatalog.activeToken(quest.id)
                    }
                    val newUnlocked = (filteredTokens + listOfNotNull(
                        quest?.let { GuildQuestCatalog.doneToken(it.id) },
                        roll.droppedClassSkill?.id,
                        roll.droppedBeastSkill?.id,
                        roll.grantedInsightTag
                    )).distinct().take(120)

                    val updates = mutableMapOf<String, Any>(
                        "gold" to (hero.gold + totalGoldEarned),
                        "ap" to (hero.ap + totalApEarned),
                        "xp" to newXp,
                        "level" to newLevel,
                        "sphereLevels" to (hero.sphereLevels + gainedSlv),
                        "powerSpheres" to (hero.powerSpheres + (quest?.rewardPowerSpheres ?: 0L) + roll.extraPowerSpheres).coerceAtMost(9999L),
                        "manaSpheres" to (hero.manaSpheres + roll.extraManaSpheres).coerceAtMost(9999L),
                        "abilitySpheres" to (hero.abilitySpheres + (quest?.rewardAbilitySpheres ?: 0L) + roll.extraAbilitySpheres).coerceAtMost(9999L),
                        "keySpheres" to (hero.keySpheres + (quest?.rewardKeySpheres ?: 0L) + roll.extraKeySpheres).coerceAtMost(999L),
                        "potionsCount" to (newPotions + roll.extraElixirs).coerceAtMost(999L),
                        "unlockedNodeIds" to newUnlocked
                    )
                    if (roll.weaponTierUp && hero.weaponTier < 10L) {
                        updates["weaponTier"] = hero.weaponTier + 1L
                    }
                    if (roll.charmTierUp && hero.charmTier < 10L) {
                        updates["charmTier"] = hero.charmTier + 1L
                    }
                    heroUpdates = updates
                    syncTierHeroSnapshot = hero.copy(level = newLevel, unlockedNodeIds = newUnlocked)
                }
            }
        }

        val capturedLoot = lootRoll
        val instantSummary = if (victory && capturedLoot != null) {
            val insightDungeon = capturedLoot.grantedInsightDungeon
            val unlockedNow = insightDungeon != null &&
                capturedLoot.grantedInsightNumber >= insightDungeon.requiredInsights
            val displayItems = buildList {
                if (capturedLoot.bonusGold > 0L) add("Monster Gold Pouch (+${capturedLoot.bonusGold}G)")
                addAll(capturedLoot.itemLabels)
            }
            BattleOutcomeSummary(
                foeName = session.foeName,
                victory = true,
                goldEarned = totalGoldEarned,
                apEarned = totalApEarned,
                xpEarned = totalXpEarned,
                droppedItems = displayItems,
                droppedClassSkillTitle = capturedLoot.droppedClassSkill?.title,
                droppedClassSkillDesc = capturedLoot.droppedClassSkill?.description,
                droppedBeastSkillTitle = capturedLoot.droppedBeastSkill?.title,
                empoweredBeastName = capturedLoot.empoweredCreatureName,
                discoveredInsightTitle = insightDungeon?.name,
                discoveredInsightProgress = insightDungeon?.let {
                    "${capturedLoot.grantedInsightNumber}/${it.requiredInsights} Insights"
                },
                unlockedHiddenDungeonNow = unlockedNow,
                narration = instantNarration,
                isAiNarrationPending = true
            )
        } else {
            BattleOutcomeSummary(
                foeName = session.foeName,
                victory = victory,
                goldEarned = totalGoldEarned,
                apEarned = totalApEarned,
                xpEarned = totalXpEarned,
                narration = instantNarration,
                isAiNarrationPending = true
            )
        }

        // Show battle results IMMEDIATELY without waiting for slow AI or network latency
        _transient.update { state ->
            state.copy(
                activeCombat = null,
                activeDungeon = updatedDungeonAfterWin ?: state.activeDungeon,
                lastBattleSummary = instantSummary,
                aiBusy = false,
                aiStatusMessage = null
            )
        }

        // Persist rewards & stream AI battle chronicle concurrently in the background
        viewModelScope.launch {
            launch {
                repository.updateHeroFields(heroUpdates).onSuccess {
                    syncTierHeroSnapshot?.let { snapshot ->
                        syncTownTierIfNeeded(snapshot, villagersState.value)
                    }
                }
                if (victory && capturedLoot != null) {
                    applyBeastSkillDropToCreature(capturedLoot)
                }
            }

            val finalNarration = aiEngine.narrateActionCombatOutcome(
                hero = hero,
                enemyName = session.foeName,
                victory = victory,
                remainingHp = remainingHp,
                maxHp = maxHp,
                companionName = activeCreature?.customName,
                onPartialNarration = { partial ->
                    if (partial.isNotBlank()) {
                        _transient.update { state ->
                            val current = state.lastBattleSummary
                            if (current != null && current.foeName == session.foeName && current.victory == victory) {
                                state.copy(lastBattleSummary = current.copy(narration = partial))
                            } else state
                        }
                    }
                }
            ).getOrElse { instantNarration }

            _transient.update { state ->
                val current = state.lastBattleSummary
                if (current != null && current.foeName == session.foeName && current.victory == victory) {
                    state.copy(
                        lastBattleSummary = current.copy(
                            narration = finalNarration,
                            isAiNarrationPending = false
                        )
                    )
                } else state
            }

            repository.addJournalEntry(
                category = when (session) {
                    is ActiveCombatSession.ArenaDuel -> LogCategory.ARENA
                    is ActiveCombatSession.TownBrawl -> LogCategory.TOWN
                    is ActiveCombatSession.DungeonBattle -> LogCategory.DUNGEON
                },
                title = "${if (victory) "Victory" else "Retreat"} vs ${session.foeName}",
                narration = finalNarration
            )
        }
    }

    private suspend fun applyBeastSkillDropToCreature(roll: BattleLootRollResult) {
        val skill = roll.droppedBeastSkill ?: return
        val creatureId = roll.empoweredCreatureId ?: return
        val creature = creaturesState.value.firstOrNull { it.id == creatureId } ?: return
        repository.updateCreature(
            creatureId = creature.id,
            fields = mapOf(
                "baseAtk" to (creature.baseAtk + skill.atkBoost).coerceAtMost(999L),
                "baseDef" to (creature.baseDef + skill.defBoost).coerceAtMost(999L),
                "baseSpd" to (creature.baseSpd + skill.spdBoost).coerceAtMost(999L),
                "bond" to (creature.bond + 6L).coerceAtMost(100L)
            )
        )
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

    // --- Beast Evolution & Sanctuary Errands ---
    fun evolveCreature(hero: HeroProfile, creature: AetherCreature) {
        val nextTier = EndgameCatalog.beastTierFor(creature).next()
        if (nextTier == null) {
            _transient.update { it.copy(bannerMessage = "${creature.customName} is already at Mythic Apex!") }
            return
        }
        if (creature.bond < nextTier.requiredBond) {
            _transient.update {
                it.copy(errorMessage = "${creature.customName} needs ${nextTier.requiredBond}% Bond to evolve to ${nextTier.label}.")
            }
            return
        }
        if (hero.gold < nextTier.goldCost) {
            _transient.update {
                it.copy(errorMessage = "Evolution ritual requires ${nextTier.goldCost}G.")
            }
            return
        }
        val evolvedEpithet = EndgameCatalog.buildEvolvedEpithet(creature.epithet, nextTier)
        val evolvedLore = (creature.lore + " Ascended to ${nextTier.label} alongside ${hero.heroName}.").take(590)
        val newLevel = (creature.level + 2L).coerceAtMost(99L)

        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold - nextTier.goldCost),
                    "tamingXp" to (hero.tamingXp + 30L)
                )
            )
            repository.updateCreature(
                creature.id,
                mapOf(
                    "epithet" to evolvedEpithet,
                    "lore" to evolvedLore,
                    "level" to newLevel,
                    "baseAtk" to (creature.baseAtk + nextTier.atkGain).coerceAtMost(999L),
                    "baseDef" to (creature.baseDef + nextTier.defGain).coerceAtMost(999L),
                    "baseSpd" to (creature.baseSpd + nextTier.spdGain).coerceAtMost(999L)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.CREATURE,
                    "Evolved: ${creature.customName}",
                    "${creature.customName} ascended to ${nextTier.label} (+${nextTier.atkGain} ATK, +${nextTier.defGain} DEF, +${nextTier.spdGain} SPD)!"
                )
                _transient.update {
                    it.copy(bannerMessage = "${creature.customName} evolved into ${nextTier.label}!")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Evolution failed.") }
            }
        }
    }

    fun startCreatureErrand(creature: AetherCreature, errand: SanctuaryErrandTemplate) {
        if (endgameState.value.activeErrands.containsKey(creature.id)) {
            _transient.update { it.copy(bannerMessage = "${creature.customName} is already on an errand.") }
            return
        }
        val now = System.currentTimeMillis()
        val active = ActiveBeastErrand(
            creatureId = creature.id,
            creatureName = creature.customName,
            errandId = errand.id,
            startedAtMs = now,
            completesAtMs = now + errand.durationSec * 1000L
        )
        endgameStore?.startErrand(active)
        _transient.update {
            it.copy(bannerMessage = "Dispatched ${creature.customName} on '${errand.title}' (${errand.durationSec}s)!")
        }
    }

    fun claimCreatureErrand(hero: HeroProfile, errand: ActiveBeastErrand) {
        if (!errand.isReady()) {
            _transient.update { it.copy(errorMessage = "${errand.creatureName} returns in ${errand.remainingSec()}s.") }
            return
        }
        val template = EndgameCatalog.sanctuaryErrands.firstOrNull { it.id == errand.errandId } ?: return
        endgameStore?.removeErrand(errand.creatureId)

        var insightTag: String? = null
        var insightDungeonName: String? = null
        if (template.grantsInsight) {
            val incomplete = BattleLootCatalog.hiddenDungeons.firstOrNull {
                !BattleLootCatalog.isHiddenDungeonUnlocked(hero, it)
            }
            if (incomplete != null) {
                val nextIdx = (1..incomplete.requiredInsights).firstOrNull { idx ->
                    !hero.unlockedNodeIds.contains("${incomplete.insightPrefix}$idx")
                }
                if (nextIdx != null) {
                    insightTag = "${incomplete.insightPrefix}$nextIdx"
                    insightDungeonName = incomplete.name
                }
            }
        }

        val updatedTokens = if (insightTag != null) {
            (hero.unlockedNodeIds + insightTag).distinct().take(120)
        } else hero.unlockedNodeIds

        val updates = mutableMapOf<String, Any>(
            "gold" to (hero.gold + template.rewardGold),
            "ap" to (hero.ap + template.rewardAp),
            "tamingXp" to (hero.tamingXp + 18L),
            "potionsCount" to (hero.potionsCount + template.rewardElixirs).coerceAtMost(999L),
            "powerSpheres" to (hero.powerSpheres + template.rewardPowerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + template.rewardManaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + template.rewardAbilitySpheres).coerceAtMost(9999L)
        )
        if (insightTag != null) {
            updates["unlockedNodeIds"] = updatedTokens
        }

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                val extra = insightDungeonName?.let { " & Insight for $it" }.orEmpty()
                repository.addJournalEntry(
                    LogCategory.CREATURE,
                    "Errand Complete: ${errand.creatureName}",
                    "${errand.creatureName} returned from ${template.title} with +${template.rewardGold}G, +${template.rewardAp} AP$extra!"
                )
                _transient.update {
                    it.copy(bannerMessage = "${errand.creatureName} returned: +${template.rewardGold}G, +${template.rewardAp} AP$extra!")
                }
            }
        }
    }

    // --- Gear Perks, Auras, Titles, Achievements & 3-Stage Villager Stories ---
    fun selectGearPerk(hero: HeroProfile, perk: GearPerkId?) {
        if (perk != null && !EndgameCatalog.isPerkUnlocked(
                perk = perk,
                hero = hero,
                creatures = creaturesState.value,
                spireBestFloor = endgameState.value.spireBestFloor
            )
        ) {
            _transient.update { it.copy(errorMessage = "Unlock requirement: ${perk.unlockRequirementLabel}") }
            return
        }
        endgameStore?.setEquippedPerk(perk?.id)
        _transient.update {
            it.copy(bannerMessage = perk?.let { p -> "Equipped Gear Perk: ${p.title}" } ?: "Unequipped Gear Perk")
        }
    }

    fun selectFinisherAura(aura: FinisherAuraStyle) {
        endgameStore?.setEquippedAura(aura.id)
        _transient.update { it.copy(bannerMessage = "Finisher Aura set to ${aura.displayName}!") }
    }

    fun selectHeroTitle(title: String?) {
        endgameStore?.setEquippedTitle(title)
        _transient.update {
            it.copy(bannerMessage = title?.let { t -> "Active Title: $t" } ?: "Cleared Hero Title")
        }
    }

    fun claimAchievement(hero: HeroProfile, template: AchievementTemplate) {
        val current = endgameState.value
        if (current.claimedAchievementIds.contains(template.id)) return
        val earned = EndgameCatalog.isAchievementEarned(
            template = template,
            hero = hero,
            creatures = creaturesState.value,
            spireBestFloor = current.spireBestFloor,
            claimedStoryCount = current.claimedStoryChapterIds.size
        )
        if (!earned) {
            _transient.update { it.copy(errorMessage = "Requirement not met: ${template.description}") }
            return
        }
        endgameStore?.markAchievementClaimed(template.id, template.rewardTitle)
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold + template.rewardGold),
                    "ap" to (hero.ap + template.rewardAp),
                    "keySpheres" to (hero.keySpheres + template.rewardKeySpheres).coerceAtMost(999L),
                    "abilitySpheres" to (hero.abilitySpheres + template.rewardAbilitySpheres).coerceAtMost(9999L)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Milestone Claimed: ${template.title}",
                    "Unlocked title '${template.rewardTitle}', +${template.rewardGold}G, +${template.rewardAp} AP!"
                )
                _transient.update {
                    it.copy(bannerMessage = "Milestone Claimed: '${template.rewardTitle}' (+${template.rewardGold}G, +${template.rewardAp} AP)!")
                }
            }
        }
    }

    fun claimVillagerStoryChapter(
        hero: HeroProfile,
        blueprint: VillagerBlueprint,
        existingMemory: VillagerMemory?,
        chapter: VillagerStoryChapter
    ) {
        if (endgameState.value.claimedStoryChapterIds.contains(chapter.id)) return
        val currentAffinity = existingMemory?.affinity ?: 10L
        if (currentAffinity < chapter.requiredAffinity) {
            _transient.update {
                it.copy(errorMessage = "Reach ${chapter.requiredAffinity} Affinity with ${blueprint.name} first (currently $currentAffinity).")
            }
            return
        }
        endgameStore?.markStoryChapterClaimed(chapter.id)

        val updates = mapOf(
            "gold" to (hero.gold + chapter.rewardGold),
            "ap" to (hero.ap + chapter.rewardAp),
            "powerSpheres" to (hero.powerSpheres + chapter.rewardPowerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + chapter.rewardManaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + chapter.rewardAbilitySpheres).coerceAtMost(9999L),
            "keySpheres" to (hero.keySpheres + chapter.rewardKeySpheres).coerceAtMost(999L),
            "tamingXp" to (hero.tamingXp + chapter.rewardTamingXp)
        )
        viewModelScope.launch {
            repository.updateHeroFields(updates)
            val updatedNotes = (existingMemory?.memoryNotes.orEmpty() + "${chapter.title}: ${chapter.storyBeat}".take(120)).takeLast(20)
            repository.upsertVillagerMemory(
                villagerId = blueprint.id,
                villagerName = blueprint.name,
                role = blueprint.role,
                affinity = (currentAffinity + 4L).coerceAtMost(100L),
                lastChoiceSummary = "Completed ${chapter.title}",
                memoryNotes = updatedNotes,
                lastDialogue = chapter.storyBeat,
                exists = existingMemory != null
            )
            repository.addJournalEntry(
                LogCategory.TOWN,
                "${blueprint.name} — ${chapter.title}",
                chapter.storyBeat
            )
            _transient.update {
                it.copy(bannerMessage = "Completed ${chapter.title} with ${blueprint.name}: +${chapter.rewardGold}G, +${chapter.rewardAp} AP!")
            }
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
