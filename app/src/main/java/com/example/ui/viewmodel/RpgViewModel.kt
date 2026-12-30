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
import com.example.model.AcademyCatalog
import com.example.model.AcademyHouse
import com.example.model.AcademyTeacher
import com.example.model.AcademyTeacherReaction
import com.example.model.AcademyTutorialStep
import com.example.model.AchievementTemplate
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.ArenaRivalTemplate
import com.example.model.AscensionClass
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
import com.example.model.EquipmentBreakthroughQuest
import com.example.model.EquipmentSlot
import com.example.model.FamilyEmotionalEvent
import com.example.model.FamilyGuidanceChoice
import com.example.model.FinisherAuraStyle
import com.example.model.GameWorldCatalog
import com.example.model.GearPerkId
import com.example.model.GuildCastCatalog
import com.example.model.GuildCharacterId
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.GuildSpeechMessage
import com.example.model.GuildSummonAction
import com.example.model.GuildSummonQuest
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.HeroRace
import com.example.model.HiddenDungeonTemplate
import com.example.model.LivingTownEcosystemCatalog
import com.example.model.LodgingTierTemplate
import com.example.model.LogCategory
import com.example.model.CultivationCatalog
import com.example.model.GeneratedSaga
import com.example.model.NomadStoryCatalog
import com.example.model.NomadStoryProgress
import com.example.model.NomadStoryStore
import com.example.model.ProceduralSagaEngine
import com.example.model.ProceduralSagaStore
import com.example.model.SagaChapter
import com.example.model.SagaRunProgress
import com.example.model.StoryChapter
import com.example.model.StoryTownId
import com.example.model.WorldCraftRecipe
import com.example.model.WorldCraftRewardType
import com.example.model.MountAndTravelState
import com.example.model.MountAndTravelStore
import com.example.model.MountAndWorldMapCatalog
import com.example.model.MountGearItem
import com.example.model.MountSpec
import com.example.model.MountUpgradeKind
import com.example.model.DefenseTowerKind
import com.example.model.DefenseTowerSlot
import com.example.model.GuardFormation
import com.example.model.HeroProfileTokenGuard
import com.example.model.MasterSchoolTemplate
import com.example.model.MasterShopEffect
import com.example.model.MasterShopItem
import com.example.model.MysteryDungeonGenerator
import com.example.model.NationalDefenceStance
import com.example.model.ProfessionType
import com.example.model.PuzzleKind
import com.example.model.QuestCategory
import com.example.model.QuestDungeonTemplate
import com.example.model.SanctuaryErrandTemplate
import com.example.model.SkillUpgradeOption
import com.example.model.SphereGridCatalog
import com.example.model.SphereNode
import com.example.model.SphereNodeType
import com.example.model.StageRatingCatalog
import com.example.model.StartingStageRoll
import com.example.model.SurgeIntensityTier
import com.example.model.TownDefenseCatalog
import com.example.model.TownDefenseState
import com.example.model.TownDefenseStore
import com.example.model.TownEventTemplate
import com.example.model.UiState
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.model.VillagerStoryChapter
import com.example.ui.screens.MasterMiniGameResult
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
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
        override val tacticsHint: String,
        val isStoryBoss: Boolean = false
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
    val lastTeacherReaction: AcademyTeacherReaction? = null,
    val lastGuildSpeech: GuildSpeechMessage? = null,
    val rivalIntros: Map<String, AiRivalIntro> = emptyMap(),
    val dynamicQuests: List<GuildQuestTemplate> = emptyList(),
    val dynamicEvents: List<TownEventTemplate> = emptyList()
)

class RpgViewModel(
    private val repository: RpgDataSource,
    private val aiEngine: AetherAiEngine,
    private val currentUserId: String,
    private val endgameStore: EndgamePrefsStore? = null,
    private val storyStore: NomadStoryStore? = null,
    private val sagaStore: ProceduralSagaStore? = null,
    private val mountStore: MountAndTravelStore? = null,
    private val townDefenseStore: TownDefenseStore? = null
) : ViewModel() {

    val endgameState: StateFlow<EndgameProgressionState> =
        endgameStore?.state ?: MutableStateFlow(EndgameProgressionState()).asStateFlow()

    val storyProgress: StateFlow<NomadStoryProgress> =
        storyStore?.state ?: MutableStateFlow(NomadStoryProgress()).asStateFlow()

    val activeSaga: StateFlow<GeneratedSaga> =
        sagaStore?.saga ?: MutableStateFlow(ProceduralSagaEngine.generate(currentUserId, "Nomad", 1)).asStateFlow()

    val sagaProgress: StateFlow<SagaRunProgress> =
        sagaStore?.progress ?: MutableStateFlow(SagaRunProgress()).asStateFlow()

    val mountTravelState: StateFlow<MountAndTravelState> =
        mountStore?.state ?: MutableStateFlow(MountAndTravelState()).asStateFlow()

    val townDefenseState: StateFlow<TownDefenseState> =
        townDefenseStore?.state ?: MutableStateFlow(TownDefenseState()).asStateFlow()

    private val retryTrigger = MutableStateFlow(0)
    private val repairedSaveUids = mutableSetOf<String>()

    fun retryLoadSave(onBeforeRetry: (suspend () -> Unit)? = null) {
        viewModelScope.launch {
            _transient.update { it.copy(errorMessage = null, bannerMessage = "Reloading saved chronicle...") }
            runCatching { onBeforeRetry?.invoke() }
            repairedSaveUids.remove(currentUserId)
            retryTrigger.update { it + 1 }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val heroState: StateFlow<UiState<HeroProfile?>> = retryTrigger
        .flatMapLatest {
            repository.observeHeroProfile(currentUserId)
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
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val villagersState: StateFlow<List<VillagerMemory>> = retryTrigger
        .flatMapLatest {
            repository.observeVillagers(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing villagers", firestoreError ?: error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val creaturesState: StateFlow<List<AetherCreature>> = retryTrigger
        .flatMapLatest {
            repository.observeCreatures(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing creatures", firestoreError ?: error)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val journalState: StateFlow<List<AdventureLogEntry>> = retryTrigger
        .flatMapLatest {
            repository.observeJournal(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing journal", firestoreError ?: error)
                }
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
        seedCode: String = HeroIdentityCatalog.generateUniqueSeedCode(heroName),
        startingStageRoll: StartingStageRoll = StageRatingCatalog.rollStartingStage(),
        onHeroCreated: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Awakening your lineage & companion lore...", errorMessage = null) }
            val species = GameWorldCatalog.speciesById(heroClass.starterSpeciesId)
            val identityTokens = HeroIdentityCatalog.buildTokens(
                existingTokens = listOf(heroClass.startNodeId),
                race = race,
                gender = gender,
                seedToken = seedCode
            )
            val initialTokens = StageRatingCatalog.buildStartingStageTokens(
                existing = identityTokens,
                roll = startingStageRoll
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
            val resolvedBio = bioResult.getOrElse {
                com.example.data.AiCreatureBio(
                    customName = species.archetypeName.substringBefore(" "),
                    epithet = "${species.element.displayName}-Bound Partner",
                    personality = "Loyal, alert, and fiercely protective of ${tempHero.heroName}",
                    lore = "A ${species.archetypeName} discovered near the Oakhaven gate during the twilight rift, choosing to walk beside ${tempHero.heroName} through exile and renewal."
                )
            }
            val starter = AetherCreature(
                userId = currentUserId,
                speciesId = species.id,
                customName = resolvedBio.customName,
                epithet = resolvedBio.epithet,
                element = species.element.name,
                lore = resolvedBio.lore,
                personality = resolvedBio.personality,
                level = 1L,
                bond = 30L,
                baseAtk = species.baseAtk.toLong(),
                baseDef = species.baseDef.toLong(),
                baseSpd = species.baseSpd.toLong(),
                abilityName = species.abilityName
            )
            repository.createInitialHero(heroName, heroClass, starter, initialTokens)
                .onSuccess {
                    if (bioResult.isFailure) {
                        _transient.update {
                            it.copy(bannerMessage = "Entered Oakhaven! (Starter companion lore loaded locally.)")
                        }
                    }
                    onHeroCreated?.invoke()
                }
                .onFailure { err ->
                    _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Failed to save hero.") }
                }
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

    /**
     * One-shot automatic repair for legacy or corrupted saved hero documents whose token list
     * or numeric counters exceed Firestore rule bounds (which otherwise triggers repeated errors).
     */
    fun repairHeroSaveIfNeeded(hero: HeroProfile) {
        if (!repairedSaveUids.add(hero.userId.ifBlank { currentUserId })) return
        val rawMap = mapOf<String, Any>(
            "heroName" to hero.heroName,
            "heroClass" to hero.heroClass,
            "level" to hero.level,
            "xp" to hero.xp,
            "ap" to hero.ap,
            "sphereLevels" to hero.sphereLevels,
            "gold" to hero.gold,
            "powerSpheres" to hero.powerSpheres,
            "manaSpheres" to hero.manaSpheres,
            "abilitySpheres" to hero.abilitySpheres,
            "keySpheres" to hero.keySpheres,
            "activeNodeId" to hero.activeNodeId,
            "unlockedNodeIds" to hero.unlockedNodeIds,
            "townTier" to hero.townTier,
            "townDayPhase" to hero.townDayPhase,
            "dungeonsCleared" to hero.dungeonsCleared,
            "arenaRating" to hero.arenaRating,
            "arenaWins" to hero.arenaWins,
            "activeCreatureId" to hero.activeCreatureId,
            "blacksmithXp" to hero.blacksmithXp,
            "alchemyXp" to hero.alchemyXp,
            "runeXp" to hero.runeXp,
            "tamingXp" to hero.tamingXp,
            "potionsCount" to hero.potionsCount,
            "weaponTier" to hero.weaponTier,
            "charmTier" to hero.charmTier
        )
        val sanitized = HeroProfileTokenGuard.sanitizeHeroUpdates(rawMap, hero.heroClassEnum().startNodeId)
        val changed = sanitized.filter { (key, value) -> rawMap[key] != value }
        if (changed.isEmpty()) return
        viewModelScope.launch {
            repository.updateHeroFields(changed)
                .onSuccess {
                    _transient.update {
                        it.copy(bannerMessage = "Save data repaired automatically to prevent sync errors.")
                    }
                }
                .onFailure { err ->
                    Log.w(TAG, "Auto-repair save skipped", err)
                }
        }
    }

    fun resetHeroSave(onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            _transient.update { it.copy(aiBusy = true, aiStatusMessage = "Permanently deleting saved chronicle...", errorMessage = null) }
            repository.deleteHeroSave()
                .onSuccess {
                    repairedSaveUids.clear()
                    endgameStore?.resetForNewGame()
                    mountStore?.resetForNewGame()
                    storyStore?.resetForNewGame()
                    townDefenseStore?.resetForNewGame()
                    sagaStore?.resetForNewGame("Exile")
                    _transient.update { it.copy(bannerMessage = "Save data permanently deleted. Start fresh anytime!") }
                    onComplete?.invoke()
                }
                .onFailure { err ->
                    _transient.update {
                        it.copy(errorMessage = err.localizedMessage ?: "Failed to permanently delete save data.")
                    }
                }
            _transient.update { it.copy(aiBusy = false, aiStatusMessage = null) }
        }
    }

    // --- Sphere Grid ---
    fun convertApToSphereLevel(hero: HeroProfile) {
        if (hero.ap < 30L) {
            _transient.update { it.copy(errorMessage = "Need 30 AP to crystallize 1 Sphere Level.") }
            return
        }
        val updatedTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.SPHERE_GRID_LESSON)
        val updates = mutableMapOf<String, Any>(
            "ap" to (hero.ap - 30L),
            "sphereLevels" to (hero.sphereLevels + 1L)
        )
        if (updatedTokens != hero.unlockedNodeIds) {
            updates["unlockedNodeIds"] = updatedTokens
        }
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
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
        val updatedTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.SPHERE_GRID_LESSON)
        val moveUpdates = mutableMapOf<String, Any>("activeNodeId" to targetNode.id)
        if (updatedTokens != hero.unlockedNodeIds) {
            moveUpdates["unlockedNodeIds"] = updatedTokens
        }
        viewModelScope.launch {
            repository.updateHeroFields(moveUpdates).onFailure { err ->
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

        val unlockedAfterNode = appendAcademyStepIfActive(
            HeroProfileTokenGuard.mergeTokens(hero.unlockedNodeIds, listOf(node.id)),
            hero,
            AcademyTutorialStep.SPHERE_GRID_LESSON
        )
        val updates = mutableMapOf<String, Any>(
            "unlockedNodeIds" to unlockedAfterNode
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
            "unlockedNodeIds" to HeroProfileTokenGuard.mergeTokens(hero.unlockedNodeIds, listOf(upgrade.id))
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

    fun ascendToHigherClass(hero: HeroProfile, chosenClass: AscensionClass) {
        if (SphereGridCatalog.ascensionClassFor(hero) != null) {
            _transient.update { it.copy(bannerMessage = "You have already ascended to a Higher Class!") }
            return
        }
        val status = SphereGridCatalog.baseTreeCompletion(hero)
        if (!status.isMaxLevel99) {
            _transient.update { it.copy(errorMessage = "Reach Max Level 99 before ascending (now Lv.${hero.level}).") }
            return
        }
        if (!status.isTreeComplete) {
            _transient.update {
                it.copy(
                    errorMessage = "Complete the Origin Skill Tree first (${status.unlockedNodes}/${status.totalNodes} nodes, ${status.unlockedUpgrades}/${status.totalUpgrades} evolutions)."
                )
            }
            return
        }

        val updatedNodes = HeroProfileTokenGuard.mergeTokens(
            hero.unlockedNodeIds,
            listOf(chosenClass.token, chosenClass.originNodeId)
        )

        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "unlockedNodeIds" to updatedNodes,
                    "activeNodeId" to chosenClass.originNodeId,
                    "sphereLevels" to (hero.sphereLevels + 5L),
                    "abilitySpheres" to (hero.abilitySpheres + 3L).coerceAtMost(9999L),
                    "keySpheres" to (hero.keySpheres + 2L).coerceAtMost(999L)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.PROFESSION,
                    "Ascended: ${chosenClass.displayName}",
                    "${hero.heroName} mastered Lv.${hero.level} & the Origin Grid, ascending to ${chosenClass.displayName} (${chosenClass.pathTitle})!"
                )
                _transient.update {
                    it.copy(bannerMessage = "Ascended to ${chosenClass.displayName}! Evolved Skill Tree unlocked (+5 S.Lv, +3 Ability, +2 Key Spheres)!")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Ascension failed.") }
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
        val watchTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEGINNER_PROFESSION)
        if (watchTokens != hero.unlockedNodeIds) {
            updates["unlockedNodeIds"] = watchTokens
        }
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
                onFailure = {
                    val fallback = com.example.ui.screens.MasterMiniGameRules.fallbackMasterInsight(
                        profession = profession,
                        score = score,
                        rewardLabel = result.insightRewardLabel
                    )
                    _transient.update {
                        it.copy(
                            lastMasterNarration = fallback,
                            bannerMessage = "Insights from ${profession.masterName}: +$xpGain ${profession.displayName} XP, +$apGain AP (${result.insightRewardLabel})!"
                        )
                    }
                    repository.addJournalEntry(
                        LogCategory.PROFESSION,
                        "Observed ${profession.masterName} ($score/3)",
                        fallback
                    )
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
                if (GameWorldCatalog.isMaxEquipmentTier(hero.weaponTier)) {
                    _transient.update { it.copy(bannerMessage = "Your weapon is already Celestial Tier 10/10!") }
                    return
                }
                val qQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
                if (qQuest != null) {
                    _transient.update {
                        it.copy(errorMessage = "Weapon at ${qQuest.fromQuality.displayName} Max (10/10)! Complete '${qQuest.title}' to reach ${qQuest.toQuality.displayName}.")
                    }
                    return
                }
                updates["weaponTier"] = hero.weaponTier + 1L
            }
            MasterShopEffect.UPGRADE_CHARM -> {
                if (GameWorldCatalog.isMaxEquipmentTier(hero.charmTier)) {
                    _transient.update { it.copy(bannerMessage = "Your Aether Charm is already Celestial Tier 10/10!") }
                    return
                }
                val qQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)
                if (qQuest != null) {
                    _transient.update {
                        it.copy(errorMessage = "Charm at ${qQuest.fromQuality.displayName} Max (10/10)! Complete '${qQuest.title}' to reach ${qQuest.toQuality.displayName}.")
                    }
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
                    "baseAtk" to (activeCreature.baseAtk + 3L),
                    "baseDef" to (activeCreature.baseDef + 3L),
                    "baseSpd" to (activeCreature.baseSpd + 2L),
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
            val trainTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEGINNER_PROFESSION)
            val trainUpdates = mutableMapOf<String, Any>(
                "gold" to (hero.gold - goldCost),
                xpField to (currentProfXp + 28L),
                "xp" to newXp,
                "level" to newLevel,
                "sphereLevels" to (hero.sphereLevels + gainedSlv)
            )
            if (trainTokens != hero.unlockedNodeIds) {
                trainUpdates["unlockedNodeIds"] = trainTokens
            }
            repository.updateHeroFields(trainUpdates).onSuccess {
                _transient.update {
                    it.copy(bannerMessage = "${profession.trainerName} drilled your fundamentals: +28 ${profession.displayName} XP!")
                }
            }
        }
    }

    fun craftRecipe(hero: HeroProfile, recipe: CraftRecipe, activeCreature: AetherCreature?) {
        val profLevel = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(hero, recipe.profession))
        if (profLevel < recipe.requiredProfLevel) {
            val reqLabel = GameWorldCatalog.professionReqLabel(recipe.requiredProfLevel)
            _transient.update { it.copy(errorMessage = "Requires ${recipe.profession.displayName} $reqLabel.") }
            return
        }
        if (hero.gold < recipe.goldCost) {
            _transient.update { it.copy(errorMessage = "Requires ${recipe.goldCost} Gold.") }
            return
        }
        val updates = mutableMapOf<String, Any>("gold" to (hero.gold - recipe.goldCost))
        val craftTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEGINNER_PROFESSION)
        if (craftTokens != hero.unlockedNodeIds) {
            updates["unlockedNodeIds"] = craftTokens
        }
        var creatureUpdateFields: Map<String, Any>? = null

        when (recipe.id) {
            "forge_weapon" -> {
                if (GameWorldCatalog.isMaxEquipmentTier(hero.weaponTier)) {
                    _transient.update { it.copy(bannerMessage = "Weapon is already at pinnacle Celestial Tier 10/10!") }
                    return
                }
                val qQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
                if (qQuest != null) {
                    _transient.update {
                        it.copy(errorMessage = "Weapon reached ${qQuest.fromQuality.displayName} Max (10/10)! Complete '${qQuest.title}' to unlock ${qQuest.toQuality.displayName}.")
                    }
                    return
                }
                updates["weaponTier"] = hero.weaponTier + 1L
                updates["powerSpheres"] = hero.powerSpheres + 1L
            }
            "craft_power_sphere" -> updates["powerSpheres"] = hero.powerSpheres + 2L
            "brew_elixir" -> updates["potionsCount"] = (hero.potionsCount + 2L).coerceAtMost(999L)
            "distill_mana_sphere" -> updates["manaSpheres"] = hero.manaSpheres + 2L
            "inscribe_charm" -> {
                if (GameWorldCatalog.isMaxEquipmentTier(hero.charmTier)) {
                    _transient.update { it.copy(bannerMessage = "Charm is already at pinnacle Celestial Tier 10/10!") }
                    return
                }
                val qQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)
                if (qQuest != null) {
                    _transient.update {
                        it.copy(errorMessage = "Charm reached ${qQuest.fromQuality.displayName} Max (10/10)! Complete '${qQuest.title}' to unlock ${qQuest.toQuality.displayName}.")
                    }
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
                    "baseAtk" to (activeCreature.baseAtk + 3L),
                    "baseDef" to (activeCreature.baseDef + 3L),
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

    /**
     * Handles both World-Material Crafting (FREE of Gold + SUPERIOR bonus rewards + Profession XP)
     * and standard Store Purchase (costs Gold, grants base item yield).
     */
    fun applyWorldCraftOrStorePurchase(
        hero: HeroProfile,
        recipe: WorldCraftRecipe,
        boughtFromStore: Boolean
    ) {
        val storeCost = LivingTownEcosystemCatalog.storeCostFor(recipe)
        if (boughtFromStore) {
            if (storeCost <= 0L) {
                _transient.update { it.copy(errorMessage = "${recipe.title} can only be crafted from world materials.") }
                return
            }
            if (hero.gold < storeCost) {
                _transient.update { it.copy(errorMessage = "Need $storeCost Gold to buy ${recipe.title} from the store.") }
                return
            }
        }

        val updates = mutableMapOf<String, Any>()
        if (boughtFromStore) {
            updates["gold"] = (hero.gold - storeCost).coerceAtLeast(0L)
        }

        val superiorNote: String
        when (recipe.rewardType) {
            WorldCraftRewardType.GOLD -> {
                val bonus = if (!boughtFromStore) 25L else 0L
                val totalGold = recipe.rewardAmount.toLong() + bonus
                updates["gold"] = hero.gold + totalGold
                superiorNote = if (bonus > 0L) "+${totalGold}G (+${bonus}G Craft Quality Bonus!)" else "+${totalGold}G"
            }
            WorldCraftRewardType.ELIXIRS -> {
                val bonus = if (!boughtFromStore) 1L else 0L
                val total = recipe.rewardAmount.toLong() + bonus
                updates["potionsCount"] = hero.potionsCount + total
                superiorNote = if (bonus > 0L) "+$total Elixirs (+1 Masterwork Bonus!)" else "+$total Elixirs"
            }
            WorldCraftRewardType.AP -> {
                val bonus = if (!boughtFromStore) 15L else 0L
                val total = recipe.rewardAmount.toLong() + bonus
                updates["ap"] = hero.ap + total
                superiorNote = if (bonus > 0L) "+$total AP (+15 Craft Study Bonus!)" else "+$total AP"
            }
            WorldCraftRewardType.POWER_SPHERE -> {
                val total = recipe.rewardAmount.toLong()
                updates["powerSpheres"] = hero.powerSpheres + total
                superiorNote = if (!boughtFromStore) "+$total Power Sphere (+12 Craft XP!)" else "+$total Power Sphere"
            }
            WorldCraftRewardType.MANA_SPHERE -> {
                val total = recipe.rewardAmount.toLong()
                updates["manaSpheres"] = hero.manaSpheres + total
                superiorNote = if (!boughtFromStore) "+$total Mana Sphere (+12 Craft XP!)" else "+$total Mana Sphere"
            }
            WorldCraftRewardType.ABILITY_SPHERE -> {
                val total = recipe.rewardAmount.toLong()
                updates["abilitySpheres"] = hero.abilitySpheres + total
                superiorNote = if (!boughtFromStore) "+$total Ability Sphere (+12 Craft XP!)" else "+$total Ability Sphere"
            }
            WorldCraftRewardType.KEY_SPHERE -> {
                val total = recipe.rewardAmount.toLong()
                updates["keySpheres"] = hero.keySpheres + total
                superiorNote = if (!boughtFromStore) "+$total Key Sphere (+12 Craft XP!)" else "+$total Key Sphere"
            }
            WorldCraftRewardType.PROFESSION_XP -> {
                val prof = recipe.linkedProfession ?: ProfessionType.ALCHEMY
                val field = professionXpFieldName(prof)
                val bonus = if (!boughtFromStore) 12L else 0L
                val current = GameWorldCatalog.professionXpFor(hero, prof)
                val total = recipe.rewardAmount.toLong() + bonus
                updates[field] = current + total
                superiorNote = "+$total ${prof.displayName} XP"
            }
        }

        // Self-crafting always awards +12 bonus Profession XP to the linked trade
        if (!boughtFromStore && recipe.linkedProfession != null && recipe.rewardType != WorldCraftRewardType.PROFESSION_XP) {
            val profField = professionXpFieldName(recipe.linkedProfession)
            val currentProfXp = GameWorldCatalog.professionXpFor(hero, recipe.linkedProfession)
            updates[profField] = currentProfXp + 12L
        }

        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                val prefix = if (boughtFromStore) {
                    "Bought standard ${recipe.title} (-${storeCost}G)"
                } else {
                    "Master-Crafted ${recipe.title}"
                }
                val suffix = if (boughtFromStore) " — Self-crafting grants superior bonuses!" else ""
                _transient.update { it.copy(bannerMessage = "$prefix: $superiorNote$suffix") }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Action failed.") }
            }
        }
    }

    // --- The Nomad's Reckoning Main Storyline ---
    fun travelToStoryTown(townId: StoryTownId) {
        storyStore?.selectTown(townId)
        mountStore?.syncCurrentTown(townId)
        val spec = NomadStoryCatalog.townSpec(townId)
        _transient.update {
            it.copy(bannerMessage = "Traveled to ${spec.name} (${spec.regionLabel}).")
        }
    }

    // --- World Map Fast Travel, Mounts, Vehicles, Gear & Racing Cups ---
    fun fastTravelToMapNode(hero: HeroProfile, node: com.example.model.WorldMapNode) {
        val currentState = mountTravelState.value
        if (!currentState.isNodeUnlocked(node, storyProgress.value)) {
            _transient.update { it.copy(errorMessage = "${node.name} is still locked in the storyline.") }
            return
        }
        if (!currentState.hasVisited(node.id)) {
            _transient.update {
                it.copy(errorMessage = "You have never been to ${node.name} before. Discover it on foot first to unlock Fast Travel.")
            }
            return
        }
        val alreadyThere = currentState.currentMapNodeId == node.id
        if (alreadyThere) {
            _transient.update { it.copy(bannerMessage = "Already stationed at ${node.name}.") }
            return
        }
        val cost = node.fastTravelCostGold
        if (hero.gold < cost) {
            _transient.update {
                it.copy(errorMessage = "Need ${cost}G to fast travel to ${node.name} (you have ${hero.gold}G).")
            }
            return
        }
        val activeStats = currentState.activeMountStats()

        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - cost))).onSuccess {
                val updated = mountStore?.recordFastTravel(node) ?: currentState
                node.linkedStoryTown?.let { storyStore?.selectTown(it) }
                val newStats = updated.activeMountStats()
                val leveledUp = newStats.level > activeStats.level
                val profUp = newStats.profRank != activeStats.profRank
                val lvMsg = if (leveledUp) " • ${newStats.mount.name} Lv.${newStats.level}!" else ""
                val prMsg = if (profUp) " • Rider Rank: ${newStats.profRank.label}!" else ""
                _transient.update {
                    it.copy(
                        bannerMessage = "Fast-traveled to ${node.name} (-${cost}G) on ${activeStats.mount.name} • +${node.travelMountXp} Mount XP$lvMsg$prMsg"
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Fast travel failed.") }
            }
        }
    }

    fun discoverMapNodeOnFoot(node: com.example.model.WorldMapNode) {
        val currentState = mountTravelState.value
        if (!currentState.isNodeUnlocked(node, storyProgress.value)) {
            _transient.update { it.copy(errorMessage = "${node.name} is still sealed beyond the mist.") }
            return
        }
        val firstTime = !currentState.hasVisited(node.id)
        mountStore?.markVisited(node)
        node.linkedStoryTown?.let { storyStore?.selectTown(it) }
        _transient.update {
            it.copy(
                bannerMessage = if (firstTime) {
                    "Discovered ${node.name}! Fast Travel (${node.fastTravelCostGold}G) is now unlocked."
                } else {
                    "Arrived in ${node.name}."
                }
            )
        }
    }

    fun grantOpenWorldReward(hero: HeroProfile, goldDelta: Long, xpDelta: Long, label: String) {
        val safeGold = (hero.gold + goldDelta.coerceAtLeast(0L)).coerceAtMost(999_999_999L)
        val safeXp = (hero.xp + xpDelta.coerceAtLeast(0L))
        val updates = mutableMapOf<String, Any>("gold" to safeGold)
        if (xpDelta > 0L) {
            updates["xp"] = safeXp
        }
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                _transient.update {
                    it.copy(
                        bannerMessage = "$label: +${goldDelta}G" + if (xpDelta > 0L) ", +${xpDelta} XP" else ""
                    )
                }
            }
        }
    }

    fun selectOrUnlockMount(hero: HeroProfile, mount: MountSpec) {
        val cur = mountTravelState.value
        if (cur.unlockedMountIds.contains(mount.id)) {
            mountStore?.equipMount(mount.id)
            _transient.update { it.copy(bannerMessage = "Mounted ${mount.name} (${mount.category.displayName}).") }
            return
        }
        if (hero.gold < mount.unlockCostGold) {
            _transient.update { it.copy(errorMessage = "Need ${mount.unlockCostGold}G to acquire ${mount.name}.") }
            return
        }
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - mount.unlockCostGold))).onSuccess {
                mountStore?.unlockAndEquipMount(mount.id)
                _transient.update {
                    it.copy(bannerMessage = "Unlocked & equipped ${mount.name} (-${mount.unlockCostGold}G)!")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Failed to unlock mount.") }
            }
        }
    }

    fun upgradeMountStat(hero: HeroProfile, mountId: String, kind: MountUpgradeKind) {
        val cur = mountTravelState.value
        val curLvl = cur.upgradesMap[mountId]?.get(kind) ?: 0
        if (curLvl >= kind.maxLevel) {
            _transient.update { it.copy(bannerMessage = "${kind.displayName} is already maxed!") }
            return
        }
        val cost = kind.costForNextLevel(curLvl)
        if (hero.gold < cost) {
            _transient.update { it.copy(errorMessage = "Need ${cost}G for ${kind.displayName}.") }
            return
        }
        val mount = MountAndWorldMapCatalog.mountById(mountId)
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - cost))).onSuccess {
                val nextLvl = mountStore?.applyMountUpgrade(mountId, kind) ?: (curLvl + 1)
                _transient.update {
                    it.copy(bannerMessage = "${mount.name}: ${kind.displayName} Lv.$nextLvl (-${cost}G)!")
                }
            }
        }
    }

    fun buyOrEquipMountGear(hero: HeroProfile, gear: MountGearItem) {
        val cur = mountTravelState.value
        if (cur.ownedGearIds.contains(gear.id)) {
            mountStore?.equipOwnedGear(gear)
            _transient.update { it.copy(bannerMessage = "Equipped ${gear.name} (${gear.slot.displayName}).") }
            return
        }
        if (hero.gold < gear.costGold) {
            _transient.update { it.copy(errorMessage = "Need ${gear.costGold}G to craft ${gear.name}.") }
            return
        }
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - gear.costGold))).onSuccess {
                mountStore?.acquireAndEquipGear(gear)
                _transient.update {
                    it.copy(bannerMessage = "Equipped new ${gear.name} (-${gear.costGold}G)!")
                }
            }
        }
    }

    fun completeMountRace(
        hero: HeroProfile,
        raceId: String,
        raceTitle: String,
        isCup: Boolean,
        placement: Int,
        elapsedMs: Long,
        baseGold: Long,
        baseAp: Long,
        baseMountXp: Long,
        baseProfXp: Long,
        bonusGearId: String?
    ) {
        val placementScale = when (placement) {
            1 -> 1.0f
            2 -> 0.65f
            3 -> 0.40f
            else -> 0.25f
        }
        val earnedGold = (baseGold * placementScale).toLong().coerceAtLeast(15L)
        val earnedAp = (baseAp * placementScale).toLong().coerceAtLeast(8L)
        val earnedMountXp = (baseMountXp * placementScale).toLong().coerceAtLeast(15L)
        val earnedProfXp = (baseProfXp * placementScale).toLong().coerceAtLeast(12L)

        val curStats = mountTravelState.value.activeMountStats()
        val gearUnlock = if (placement == 1 && bonusGearId != null && !mountTravelState.value.ownedGearIds.contains(bonusGearId)) {
            bonusGearId
        } else null

        val updated = mountStore?.recordRaceOutcome(
            raceId = raceId,
            isCup = isCup,
            placement = placement,
            elapsedMs = elapsedMs,
            gainedMountXp = earnedMountXp,
            gainedProfXp = earnedProfXp,
            unlockedGearId = gearUnlock
        ) ?: mountTravelState.value
        val nextStats = updated.activeMountStats()

        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold + earnedGold),
                    "ap" to (hero.ap + earnedAp)
                )
            ).onSuccess {
                val placeText = when (placement) {
                    1 -> "1st Place GOLD"
                    2 -> "2nd Place Silver"
                    3 -> "3rd Place Bronze"
                    else -> "4th Place Finish"
                }
                val bonusText = buildString {
                    if (nextStats.level > curStats.level) append(" • ${nextStats.mount.name} Lv.${nextStats.level}!")
                    if (nextStats.profRank != curStats.profRank) append(" • Rider Rank ${nextStats.profRank.label}!")
                    if (gearUnlock != null) {
                        MountAndWorldMapCatalog.gearById(gearUnlock)?.let { append(" • Trophy Gear: ${it.name}!") }
                    }
                }
                _transient.update {
                    it.copy(
                        bannerMessage = "$raceTitle: $placeText! +${earnedGold}G, +${earnedAp} AP, +${earnedMountXp} Mount XP$bonusText"
                    )
                }
            }
        }
    }

    fun markMountTutorialDone() {
        mountStore?.markTutorialCompleted()
    }

    fun startStoryBossBattle(chapter: StoryChapter) {
        val boss = chapter.bossBattle ?: return
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = chapter.id,
                    foeName = boss.name,
                    foeTitle = boss.title,
                    foeMaxHp = boss.hp,
                    foeAtk = boss.atk,
                    foeDef = boss.def,
                    foeSpeed = boss.speed,
                    tacticsHint = boss.tacticsHint,
                    isStoryBoss = true
                )
            )
        }
    }

    fun completeStoryChapter(hero: HeroProfile, chapter: StoryChapter, choiceId: String?) {
        val current = storyProgress.value
        if (current.isChapterCompleted(chapter.id)) return
        if (!current.isChapterUnlocked(chapter)) {
            _transient.update { it.copy(errorMessage = "Complete the previous chapter first.") }
            return
        }
        if (chapter.bossBattle != null) {
            startStoryBossBattle(chapter)
            return
        }
        val choice = choiceId?.let { cid -> chapter.choices.firstOrNull { it.id == cid } }
        val totalGold = chapter.rewardGold + (choice?.bonusGold ?: 0L)
        val totalAp = chapter.rewardAp + (choice?.bonusAp ?: 0L)
        val totalElixirs = choice?.bonusElixirs ?: 0L
        val newXp = hero.xp + chapter.rewardXp
        val newLevel = computeLevelFromXp(hero.level, newXp)
        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

        val updates = mutableMapOf<String, Any>(
            "gold" to (hero.gold + totalGold),
            "ap" to (hero.ap + totalAp),
            "xp" to newXp,
            "level" to newLevel,
            "sphereLevels" to (hero.sphereLevels + gainedSlv),
            "powerSpheres" to (hero.powerSpheres + chapter.rewardPowerSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + chapter.rewardAbilitySpheres).coerceAtMost(9999L),
            "keySpheres" to (hero.keySpheres + chapter.rewardKeySpheres).coerceAtMost(999L),
            "potionsCount" to (hero.potionsCount + totalElixirs).coerceAtMost(999L)
        )
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                storyStore?.markChapterComplete(chapter, choiceId)
                val unlockNote = chapter.unlocksTownId?.let {
                    " • Unlocked ${NomadStoryCatalog.townSpec(it).name}!"
                } ?: ""
                _transient.update {
                    it.copy(
                        bannerMessage = "Story Ch.${chapter.chapterNumber} Complete: ${chapter.title}! (+${totalGold}G, +${totalAp} AP$unlockNote)"
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Failed to save story progress.") }
            }
        }
    }

    fun applyFoundFamilyChoiceReward(
        hero: HeroProfile,
        event: FamilyEmotionalEvent,
        choice: FamilyGuidanceChoice
    ) {
        val updates = mutableMapOf<String, Any>()
        if (choice.rewardGold > 0L) updates["gold"] = hero.gold + choice.rewardGold
        if (choice.rewardAp > 0L) updates["ap"] = hero.ap + choice.rewardAp
        if (choice.rewardElixirs > 0L) {
            updates["potionsCount"] = (hero.potionsCount + choice.rewardElixirs).coerceAtMost(999L)
        }
        viewModelScope.launch {
            if (updates.isNotEmpty()) {
                repository.updateHeroFields(updates).onSuccess {
                    _transient.update {
                        it.copy(bannerMessage = "${event.leadNpcName}: \"${choice.outcomeLine}\" (+${choice.bondGain}% Family Bond)")
                    }
                }
            } else {
                _transient.update {
                    it.copy(bannerMessage = "${event.leadNpcName}: \"${choice.outcomeLine}\" (+${choice.bondGain}% Family Bond)")
                }
            }
        }
    }

    // --- Random Cosmic / Supernatural / Cultivation Saga Engine ---
    fun syncSagaHeroName(heroName: String) {
        if (heroName.isNotBlank()) sagaStore?.syncHeroName(heroName)
    }

    fun cultivateQi(hero: HeroProfile) {
        val before = CultivationCatalog.realmForQi(sagaProgress.value.cultivationQi)
        val updated = sagaStore?.addCultivationQi(30) ?: return
        val after = CultivationCatalog.realmForQi(updated.cultivationQi)
        val breakthrough = if (after.tier > before.tier) " BREAKTHROUGH -> ${after.title}!" else ""
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "ap" to (hero.ap + 6L),
                    "xp" to (hero.xp + 10L)
                )
            ).onSuccess {
                _transient.update {
                    it.copy(bannerMessage = "Cultivated +30 Qi (+6 AP, +10 XP).$breakthrough")
                }
            }.onFailure { err ->
                _transient.update {
                    it.copy(errorMessage = err.localizedMessage ?: "Cultivated +30 Qi, but failed to save AP/XP.")
                }
            }
        }
    }

    fun selectSagaTownIndex(idx: Int) {
        sagaStore?.selectTownIndex(idx)
    }

    fun startNewRandomSaga(hero: HeroProfile) {
        val next = sagaStore?.startNewRandomSaga(hero.heroName.ifBlank { "Nomad" }) ?: return
        _transient.update {
            it.copy(bannerMessage = "New Random Story Rolled: ${next.title} (${next.theme.label})!")
        }
    }

    fun startSagaBossBattle(chapter: SagaChapter) {
        val boss = chapter.bossBattle ?: return
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = chapter.id,
                    foeName = boss.name,
                    foeTitle = boss.title,
                    foeMaxHp = boss.hp,
                    foeAtk = boss.atk,
                    foeDef = boss.def,
                    foeSpeed = boss.speed,
                    tacticsHint = boss.tacticsHint,
                    isStoryBoss = true
                )
            )
        }
    }

    fun completeSagaChapter(hero: HeroProfile, chapter: SagaChapter, choiceId: String?) {
        val cur = sagaProgress.value
        val saga = activeSaga.value
        if (cur.isCompleted(chapter.id) || !cur.isUnlocked(saga, chapter)) return
        if (chapter.bossBattle != null) {
            startSagaBossBattle(chapter)
            return
        }
        val choice = choiceId?.let { cid -> chapter.choices.firstOrNull { it.id == cid } }
        val extraQi = if (chapter.kind == com.example.model.SagaChapterKind.RESCUE && choiceId == "a") 55
            else if ((chapter.kind == com.example.model.SagaChapterKind.PLOT_TWIST || chapter.kind == com.example.model.SagaChapterKind.SURVIVAL) && choiceId == "a") 75
            else 0
        val totalGold = chapter.rewardGold + (choice?.bonusGold ?: 0L)
        val totalAp = chapter.rewardAp + (choice?.bonusAp ?: 0L)
        val totalElixirs = choice?.bonusElixirs ?: 0L
        val newXp = hero.xp + chapter.rewardXp
        val newLevel = computeLevelFromXp(hero.level, newXp)
        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)
        val updates = mutableMapOf<String, Any>(
            "gold" to (hero.gold + totalGold),
            "ap" to (hero.ap + totalAp),
            "xp" to newXp,
            "level" to newLevel,
            "sphereLevels" to (hero.sphereLevels + gainedSlv),
            "keySpheres" to (hero.keySpheres + chapter.rewardKeySpheres).coerceAtMost(999L),
            "powerSpheres" to (hero.powerSpheres + chapter.rewardPowerSpheres).coerceAtMost(9999L),
            "potionsCount" to (hero.potionsCount + totalElixirs).coerceAtMost(999L)
        )
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                sagaStore?.markChapterComplete(chapter, choiceId, extraQi)
                val moved = chapter.unlocksTownId?.let { id ->
                    " • Moving on to ${saga.townById(id).name}!"
                } ?: ""
                _transient.update {
                    it.copy(bannerMessage = "${chapter.title} Complete! +${totalGold}G, +${totalAp} AP, +${chapter.rewardQi + extraQi} Qi$moved")
                }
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
        run.rooms[run.currentRoomId]?.let { requestAiFlavorForRoom(run, it) }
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
        run.rooms[run.currentRoomId]?.let { requestAiFlavorForRoom(run, it) }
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
        run.rooms[run.currentRoomId]?.let { requestAiFlavorForRoom(run, it) }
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
        run.rooms[run.currentRoomId]?.let { requestAiFlavorForRoom(run, it) }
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
        val updatedTokens = HeroProfileTokenGuard.mergeTokens(
            hero.unlockedNodeIds,
            listOf(GuildQuestCatalog.activeToken(quest.id))
        )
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

        // Beginner Guild Initiation is 2 parts: Part 1 (Supply Match) -> Part 2 (Combat Test vs Guild Dummy)
        if (quest.category == QuestCategory.BEGINNER_TRIAL && !GuildQuestCatalog.isBeginnerSupplyDone(hero)) {
            val part1Tokens = HeroProfileTokenGuard.mergeTokens(
                hero.unlockedNodeIds,
                listOf(GuildQuestCatalog.activeToken(quest.id), GuildQuestCatalog.TOKEN_BEGINNER_SUPPLY_DONE)
            )
            val part1Gold = 20L + bonusGold
            val part1Ap = 8L + bonusAp
            val part1Xp = 15L
            val newXp = hero.xp + part1Xp
            val newLevel = computeLevelFromXp(hero.level, newXp)
            val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)
            viewModelScope.launch {
                repository.updateHeroFields(
                    mapOf(
                        "gold" to (hero.gold + part1Gold),
                        "ap" to (hero.ap + part1Ap),
                        "xp" to newXp,
                        "level" to newLevel,
                        "sphereLevels" to (hero.sphereLevels + gainedSlv),
                        "unlockedNodeIds" to part1Tokens
                    )
                ).onSuccess {
                    val updatedSnap = hero.copy(unlockedNodeIds = part1Tokens)
                    val clerkLine = GuildCastCatalog.opinionatedRegistrationLine(
                        GuildCharacterId.SERAPHINA_COLE,
                        updatedSnap,
                        creaturesState.value
                    )
                    repository.addJournalEntry(
                        LogCategory.TOWN,
                        "Initiation Part 1/2: Supply Match Cleared",
                        "Seraphina Cole: \"$clerkLine\" (+${part1Gold}G, +${part1Ap} AP)"
                    )
                    _transient.update {
                        it.copy(
                            lastGuildSpeech = GuildSpeechMessage(
                                speakerId = GuildCharacterId.SERAPHINA_COLE,
                                moodLabel = "TEST AUDIT • PART 1/2",
                                text = clerkLine,
                                eventId = "supply_${System.currentTimeMillis()}"
                            ),
                            bannerMessage = "Part 1/2 cleared (+${part1Gold}G)! Seraphina logged your score — beat the Guild Dummy next!"
                        )
                    }
                }.onFailure { err ->
                    _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Could not save initiation progress.") }
                }
            }
            return
        }

        val wasGuildMember = GuildQuestCatalog.isGuildMember(hero)
        val priorCompleted = GuildQuestCatalog.completedQuestCount(hero)

        val cleaned = hero.unlockedNodeIds.filterNot { it == GuildQuestCatalog.activeToken(quest.id) }
        val additions = buildList {
            add(GuildQuestCatalog.doneToken(quest.id))
            if (quest.category == QuestCategory.BEGINNER_TRIAL) {
                add(GuildQuestCatalog.TOKEN_GUILD_MEMBER)
            }
        }
        val updatedTokens = HeroProfileTokenGuard.mergeTokens(cleaned, additions)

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

                val speaker = if (newCompleted % 2 == 0) GuildCharacterId.EVELYN_MERCER else GuildCharacterId.SERAPHINA_COLE
                val reactionText = GuildCastCatalog.opinionatedRegistrationLine(speaker, updatedHero, creaturesState.value)
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Quest Completed: ${quest.title}",
                    "Earned +${totalGold}G, +${totalAp} AP, +${quest.rewardXp} XP.$milestoneUnlock"
                )
                _transient.update {
                    it.copy(
                        lastGuildSpeech = GuildSpeechMessage(
                            speakerId = speaker,
                            moodLabel = "CONTRACT STAMPED",
                            text = reactionText,
                            eventId = "quest_${quest.id}_${System.currentTimeMillis()}"
                        ),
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

    fun startBeginnerCombatTest(hero: HeroProfile) {
        val beginner = GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
        val isRetest = GuildQuestCatalog.isGuildMember(hero)
        val lvlOffset = (hero.level.toInt() - 1).coerceAtLeast(0)
        val scaledHp = if (isRetest) beginner.foeHp + lvlOffset * 32 else beginner.foeHp
        val scaledAtk = if (isRetest) beginner.foeAtk + lvlOffset * 2 else beginner.foeAtk
        val scaledDef = if (isRetest) beginner.foeDef + lvlOffset else beginner.foeDef
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = GuildQuestCatalog.BEGINNER_COMBAT_TRIAL_ID,
                    foeName = beginner.targetFoeName,
                    foeTitle = if (isRetest) "Guild Skill Re-Evaluation (Lv.${hero.level})" else beginner.targetFoeTitle,
                    foeMaxHp = scaledHp,
                    foeAtk = scaledAtk,
                    foeDef = scaledDef,
                    foeSpeed = beginner.foeSpeed,
                    tacticsHint = beginner.tacticsHint
                )
            )
        }
    }

    fun claimGuildSummon(hero: HeroProfile, summon: GuildSummonQuest) {
        if (GuildCastCatalog.isSummonClaimed(hero, summon.id)) return
        val caller = GuildCastCatalog.profileFor(summon.callerId)
        val updatedTokens = GuildCastCatalog.buildSummonDoneTokens(hero.unlockedNodeIds, summon.id)
        val updates = mapOf(
            "gold" to (hero.gold + summon.rewardGold),
            "ap" to (hero.ap + summon.rewardAp),
            "powerSpheres" to (hero.powerSpheres + summon.rewardPowerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + summon.rewardManaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + summon.rewardAbilitySpheres).coerceAtMost(9999L),
            "keySpheres" to (hero.keySpheres + summon.rewardKeySpheres).coerceAtMost(999L),
            "unlockedNodeIds" to updatedTokens
        )
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Summons Answered: ${summon.title}",
                    "${caller.name}: \"${summon.spokenLine}\""
                )
                _transient.update {
                    it.copy(
                        lastGuildSpeech = GuildSpeechMessage(
                            speakerId = summon.callerId,
                            moodLabel = summon.urgencyLabel,
                            text = summon.spokenLine,
                            eventId = "summon_${summon.id}_${System.currentTimeMillis()}"
                        ),
                        bannerMessage = "${caller.shortName}: Answered '${summon.title}'" +
                            if (summon.rewardGold > 0L) " (+${summon.rewardGold}G, +${summon.rewardAp} AP)" else ""
                    )
                }
                if (summon.actionType == GuildSummonAction.START_COMBAT_TEST) {
                    val updatedHero = hero.copy(unlockedNodeIds = updatedTokens)
                    startBeginnerCombatTest(updatedHero)
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Could not answer Guild summons.") }
            }
        }
    }

    fun startEquipmentQualityQuest(quest: EquipmentBreakthroughQuest) {
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = quest.id,
                    foeName = quest.foeName,
                    foeTitle = quest.foeTitle,
                    foeMaxHp = quest.foeHp,
                    foeAtk = quest.foeAtk,
                    foeDef = quest.foeDef,
                    foeSpeed = quest.foeSpeed,
                    tacticsHint = quest.tacticsHint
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
        val updatedTokens = HeroProfileTokenGuard.mergeTokens(
            hero.unlockedNodeIds,
            listOf(GuildQuestCatalog.eventDoneToken(event.id))
        )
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
                        level = run.floorNumber.toLong().coerceAtLeast(1L),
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
                    val newUnlocked = appendAcademyStepIfActive(
                        HeroProfileTokenGuard.mergeTokens(
                            baseUnlocked,
                            listOfNotNull(
                                roll.droppedClassSkill?.id,
                                roll.droppedBeastSkill?.id,
                                roll.grantedInsightTag
                            )
                        ),
                        hero,
                        AcademyTutorialStep.BEGINNER_DUNGEON
                    )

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
                    if (roll.weaponTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)) {
                        updates["weaponTier"] = hero.weaponTier + 1L
                    }
                    if (roll.charmTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)) {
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
                    val riftGain = if (session.isBoss) 28 else 18
                    townDefenseStore?.escalateRiftPressure(riftGain, newLevel.toInt())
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

                    val newUnlocked = appendAcademyStepIfActive(
                        HeroProfileTokenGuard.mergeTokens(
                            hero.unlockedNodeIds,
                            listOfNotNull(
                                roll.droppedClassSkill?.id,
                                roll.droppedBeastSkill?.id,
                                roll.grantedInsightTag
                            )
                        ),
                        hero,
                        AcademyTutorialStep.BEGINNER_ARENA
                    )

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
                    if (roll.weaponTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)) {
                        updates["weaponTier"] = hero.weaponTier + 1L
                    }
                    if (roll.charmTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)) {
                        updates["charmTier"] = hero.charmTier + 1L
                    }
                    heroUpdates = updates
                    syncTierHeroSnapshot = hero.copy(
                        level = newLevel,
                        arenaWins = hero.arenaWins + 1L
                    )
                } else {
                    val lossTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEGINNER_ARENA)
                    val lossUpdates = mutableMapOf<String, Any>(
                        "arenaRating" to (hero.arenaRating - 10L).coerceAtLeast(800L),
                        "potionsCount" to newPotions
                    )
                    if (lossTokens != hero.unlockedNodeIds) {
                        lossUpdates["unlockedNodeIds"] = lossTokens
                    }
                    heroUpdates = lossUpdates
                }
            }
            is ActiveCombatSession.TownBrawl -> {
                val isBeginnerCombatTest = session.questId == GuildQuestCatalog.BEGINNER_COMBAT_TRIAL_ID
                val breakthroughQuest = GameWorldCatalog.findBreakthroughQuest(session.questId)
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
                    if (isBeginnerCombatTest) {
                        val beginnerQuest = GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
                        val isFirstJoin = !GuildQuestCatalog.isGuildMember(hero)
                        val endState = endgameState.value
                        val guildRankNow = EndgameCatalog.computeGuildRank(
                            hero = hero,
                            claimedAchievementsCount = endState.claimedAchievementIds.size,
                            claimedStoriesCount = endState.claimedStoryChapterIds.size
                        )
                        val platformBefore = SphereGridCatalog.evaluateSkillPlatform(
                            profile = hero,
                            activeCreature = activeCreature,
                            equippedPerk = GearPerkId.fromId(endState.equippedPerkId),
                            guildRank = guildRankNow
                        )
                        val earnedRating = GuildQuestCatalog.computeCombatTestRating(
                            remainingHp = remainingHp,
                            maxHp = maxHp,
                            potionsUsed = potionsUsed,
                            heroLevel = hero.level.toInt(),
                            platformScore = platformBefore.totalScore
                        )
                        val prevRating = GuildQuestCatalog.recordedCombatRating(hero)
                        val bestRating = if (prevRating == null || earnedRating.rank > prevRating.rank) earnedRating else prevRating

                        val bonusGold = GuildQuestCatalog.combatTestBonusGold(earnedRating)
                        val bonusAp = GuildQuestCatalog.combatTestBonusAp(earnedRating)
                        totalGoldEarned = if (isFirstJoin) {
                            beginnerQuest.rewardGold + bonusGold + roll.bonusGold
                        } else {
                            25L + (bonusGold / 2L) + roll.bonusGold
                        }
                        totalApEarned = if (isFirstJoin) beginnerQuest.rewardAp + bonusAp else 12L + (bonusAp / 2L)
                        totalXpEarned = if (isFirstJoin) beginnerQuest.rewardXp else 20L

                        val newXp = hero.xp + totalXpEarned
                        val newLevel = computeLevelFromXp(hero.level, newXp)
                        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

                        val filteredTokens = hero.unlockedNodeIds.filterNot {
                            it == GuildQuestCatalog.activeToken(beginnerQuest.id) || it.startsWith("skill_eval_")
                        }
                        val newUnlocked = HeroProfileTokenGuard.mergeTokens(
                            filteredTokens,
                            listOfNotNull(
                                GuildQuestCatalog.doneToken(beginnerQuest.id),
                                GuildQuestCatalog.TOKEN_GUILD_MEMBER,
                                GuildQuestCatalog.TOKEN_BEGINNER_SUPPLY_DONE,
                                GuildQuestCatalog.skillEvalToken(bestRating),
                                roll.droppedClassSkill?.id,
                                roll.droppedBeastSkill?.id,
                                roll.grantedInsightTag
                            )
                        )

                        heroUpdates = mapOf(
                            "gold" to (hero.gold + totalGoldEarned),
                            "ap" to (hero.ap + totalApEarned),
                            "xp" to newXp,
                            "level" to newLevel,
                            "sphereLevels" to (hero.sphereLevels + gainedSlv),
                            "abilitySpheres" to (hero.abilitySpheres + (if (isFirstJoin) beginnerQuest.rewardAbilitySpheres else 0L) + roll.extraAbilitySpheres).coerceAtMost(9999L),
                            "powerSpheres" to (hero.powerSpheres + roll.extraPowerSpheres).coerceAtMost(9999L),
                            "manaSpheres" to (hero.manaSpheres + roll.extraManaSpheres).coerceAtMost(9999L),
                            "keySpheres" to (hero.keySpheres + roll.extraKeySpheres).coerceAtMost(999L),
                            "potionsCount" to (newPotions + roll.extraElixirs).coerceAtMost(999L),
                            "unlockedNodeIds" to newUnlocked
                        )
                        syncTierHeroSnapshot = hero.copy(level = newLevel, unlockedNodeIds = newUnlocked)
                    } else {
                        val isCaptainSpar = session.questId == "guard_spar_thorne"
                        val surgeBossTier = session.questId.removePrefix("surge_alpha_boss_").toIntOrNull()
                        val rescueQuestId = session.questId.removePrefix("npc_rescue_").takeIf { session.questId.startsWith("npc_rescue_") }

                        if (isCaptainSpar) {
                            townDefenseStore?.recordCaptainSparWin()
                        } else if (surgeBossTier != null) {
                            val t = SurgeIntensityTier.fromTier(surgeBossTier)
                            townDefenseStore?.recordSurgeOutcome(t, true, townDefenseState.value.wallCurrentHp)
                        } else if (rescueQuestId != null) {
                            townDefenseStore?.resolveRescueQuest(rescueQuestId, resolvedByNpcAutonomy = false, heroLevel = hero.level.toInt())
                        }

                        val surgeTierObj = surgeBossTier?.let { SurgeIntensityTier.fromTier(it) }
                        val rescueObj = rescueQuestId?.let { id -> townDefenseState.value.activeRescueQuests.firstOrNull { it.id == id } }
                        val storyChapter = NomadStoryCatalog.chapterById(session.questId)
                        val sagaChapter = activeSaga.value.chapterById(session.questId)
                        val questGold = rescueObj?.rewardGold ?: surgeTierObj?.rewardGold ?: sagaChapter?.rewardGold ?: storyChapter?.rewardGold ?: breakthroughQuest?.rewardGold ?: quest?.rewardGold ?: (if (isCaptainSpar) 55L else 65L)
                        val questAp = rescueObj?.rewardAp ?: surgeTierObj?.rewardAp ?: sagaChapter?.rewardAp ?: storyChapter?.rewardAp ?: breakthroughQuest?.rewardAp ?: quest?.rewardAp ?: (if (isCaptainSpar) 22L else 20L)
                        val questXp = surgeTierObj?.rewardXp ?: sagaChapter?.rewardXp ?: storyChapter?.rewardXp ?: breakthroughQuest?.rewardXp ?: quest?.rewardXp ?: 40L
                        if (storyChapter != null) {
                            storyStore?.markChapterComplete(storyChapter)
                        }
                        if (sagaChapter != null) {
                            sagaStore?.markChapterComplete(sagaChapter)
                        }
                        totalGoldEarned = questGold + roll.bonusGold
                        totalApEarned = questAp
                        totalXpEarned = questXp

                        val newXp = hero.xp + totalXpEarned
                        val newLevel = computeLevelFromXp(hero.level, newXp)
                        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

                        val filteredTokens = hero.unlockedNodeIds.filterNot {
                            quest != null && it == GuildQuestCatalog.activeToken(quest.id)
                        }
                        val breakthroughToken = breakthroughQuest?.id
                        val newUnlocked = HeroProfileTokenGuard.mergeTokens(
                            filteredTokens,
                            listOfNotNull(
                                quest?.let { GuildQuestCatalog.doneToken(it.id) },
                                breakthroughToken,
                                roll.droppedClassSkill?.id,
                                roll.droppedBeastSkill?.id,
                                roll.grantedInsightTag
                            )
                        )

                        val updates = mutableMapOf<String, Any>(
                            "gold" to (hero.gold + totalGoldEarned),
                            "ap" to (hero.ap + totalApEarned),
                            "xp" to newXp,
                            "level" to newLevel,
                            "sphereLevels" to (hero.sphereLevels + gainedSlv),
                            "powerSpheres" to (hero.powerSpheres + (sagaChapter?.rewardPowerSpheres ?: 0L) + (storyChapter?.rewardPowerSpheres ?: 0L) + (quest?.rewardPowerSpheres ?: 0L) + roll.extraPowerSpheres + if (breakthroughQuest?.slot == EquipmentSlot.WEAPON) 1L else 0L).coerceAtMost(9999L),
                            "manaSpheres" to (hero.manaSpheres + roll.extraManaSpheres + if (breakthroughQuest?.slot == EquipmentSlot.CHARM) 1L else 0L).coerceAtMost(9999L),
                            "abilitySpheres" to (hero.abilitySpheres + (storyChapter?.rewardAbilitySpheres ?: 0L) + (quest?.rewardAbilitySpheres ?: 0L) + roll.extraAbilitySpheres).coerceAtMost(9999L),
                            "keySpheres" to (hero.keySpheres + (sagaChapter?.rewardKeySpheres ?: 0L) + (storyChapter?.rewardKeySpheres ?: 0L) + (quest?.rewardKeySpheres ?: 0L) + roll.extraKeySpheres).coerceAtMost(999L),
                            "potionsCount" to (newPotions + roll.extraElixirs).coerceAtMost(999L),
                            "unlockedNodeIds" to newUnlocked
                        )
                        if (breakthroughQuest != null) {
                            val nextQualityTier = breakthroughQuest.toQuality.minTier.toLong()
                            if (breakthroughQuest.slot == EquipmentSlot.WEAPON && hero.weaponTier < nextQualityTier) {
                                updates["weaponTier"] = nextQualityTier
                            }
                            if (breakthroughQuest.slot == EquipmentSlot.CHARM && hero.charmTier < nextQualityTier) {
                                updates["charmTier"] = nextQualityTier
                            }
                        } else {
                            if (roll.weaponTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)) {
                                updates["weaponTier"] = hero.weaponTier + 1L
                            }
                            if (roll.charmTierUp && GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)) {
                                updates["charmTier"] = hero.charmTier + 1L
                            }
                        }
                        heroUpdates = updates
                        syncTierHeroSnapshot = hero.copy(level = newLevel, unlockedNodeIds = newUnlocked)
                    }
                }
            }
        }

        val capturedLoot = lootRoll
        val instantSummary = if (victory && capturedLoot != null) {
            val insightDungeon = capturedLoot.grantedInsightDungeon
            val unlockedNow = insightDungeon != null &&
                capturedLoot.grantedInsightNumber >= insightDungeon.requiredInsights
            val completedBreakthrough = if (session is ActiveCombatSession.TownBrawl) {
                GameWorldCatalog.findBreakthroughQuest(session.questId)
            } else null
            val completedDummyEval = session is ActiveCombatSession.TownBrawl &&
                session.questId == GuildQuestCatalog.BEGINNER_COMBAT_TRIAL_ID
            val earnedDummyRating = if (completedDummyEval) {
                val endState = endgameState.value
                val guildRankNow = EndgameCatalog.computeGuildRank(
                    hero = hero,
                    claimedAchievementsCount = endState.claimedAchievementIds.size,
                    claimedStoriesCount = endState.claimedStoryChapterIds.size
                )
                val platformBefore = SphereGridCatalog.evaluateSkillPlatform(
                    profile = hero,
                    activeCreature = activeCreature,
                    equippedPerk = GearPerkId.fromId(endState.equippedPerkId),
                    guildRank = guildRankNow
                )
                GuildQuestCatalog.computeCombatTestRating(
                    remainingHp = remainingHp,
                    maxHp = maxHp,
                    potionsUsed = potionsUsed,
                    heroLevel = hero.level.toInt(),
                    platformScore = platformBefore.totalScore
                )
            } else null
            val displayItems = buildList {
                if (completedDummyEval && earnedDummyRating != null) {
                    add("Guild Combat Appraisal: ${earnedDummyRating.fullLabel}")
                    if (!GuildQuestCatalog.isGuildMember(hero)) {
                        add("Official Guild Membership Unlocked! (+1 Ability Sphere)")
                    }
                }
                if (completedBreakthrough != null) {
                    add("${completedBreakthrough.slot.label} Ascended -> ${completedBreakthrough.toQuality.displayName} Tier 1/10!")
                }
                val completedStoryChapter = if (session is ActiveCombatSession.TownBrawl) {
                    NomadStoryCatalog.chapterById(session.questId)
                } else null
                if (completedStoryChapter != null) {
                    add("Story Ch.${completedStoryChapter.chapterNumber} Cleared: ${completedStoryChapter.title} (+${completedStoryChapter.prosperityGain}% Town Growth)")
                    completedStoryChapter.unlocksTownId?.let { unlockedTown ->
                        add("New Settlement Unlocked: ${NomadStoryCatalog.townSpec(unlockedTown).name}!")
                    }
                    if (completedStoryChapter.id == "story_ch_9") {
                        add("Campaign Complete — All Three Towns Liberated!")
                    }
                }
                val completedSagaChapter = if (session is ActiveCombatSession.TownBrawl) {
                    activeSaga.value.chapterById(session.questId)
                } else null
                if (completedSagaChapter != null) {
                    add("Saga Ch.${completedSagaChapter.chapterNumber} Cleared: ${completedSagaChapter.title} (+${completedSagaChapter.rewardQi} Qi)")
                    completedSagaChapter.unlocksTownId?.let { unlockedId ->
                        add("New Town Unlocked: ${activeSaga.value.townById(unlockedId).name}!")
                    }
                    if (completedSagaChapter.chapterNumber == activeSaga.value.chapters.size) {
                        add("Random Saga Complete — Roll a New Story Anytime!")
                    }
                }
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

        val dummyGuildSpeech: GuildSpeechMessage? = if (
            victory &&
            session is ActiveCombatSession.TownBrawl &&
            session.questId == GuildQuestCatalog.BEGINNER_COMBAT_TRIAL_ID
        ) {
            val snap = syncTierHeroSnapshot ?: hero
            val achieved = GuildQuestCatalog.recordedCombatRating(snap)
            val speaker = when {
                achieved != null && achieved.stage.ordinal >= com.example.model.MasteryStage.A.ordinal -> GuildCharacterId.ROWAN_VANCE
                achieved != null && achieved.stage.ordinal <= com.example.model.MasteryStage.D.ordinal -> GuildCharacterId.LYRA_KESTREL
                else -> GuildCharacterId.EVELYN_MERCER
            }
            val text = GuildCastCatalog.opinionatedRegistrationLine(speaker, snap, creaturesState.value)
            GuildSpeechMessage(
                speakerId = speaker,
                moodLabel = achieved?.let { "APPRAISAL: ${it.shortLabel}" } ?: "COMBAT TRIAL LOGGED",
                text = text,
                eventId = "dummy_eval_${System.currentTimeMillis()}"
            )
        } else null

        // Show battle results IMMEDIATELY without waiting for slow AI or network latency
        _transient.update { state ->
            state.copy(
                activeCombat = null,
                activeDungeon = updatedDungeonAfterWin ?: state.activeDungeon,
                lastBattleSummary = instantSummary,
                lastGuildSpeech = dummyGuildSpeech ?: state.lastGuildSpeech,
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
        val newLevel = creature.level + 1L
        viewModelScope.launch {
            val bondTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEAST_SANCTUARY_LESSON)
            val bondHeroUpdates = mutableMapOf<String, Any>(
                "gold" to (hero.gold - goldCost),
                "tamingXp" to (hero.tamingXp + 15L)
            )
            if (bondTokens != hero.unlockedNodeIds) {
                bondHeroUpdates["unlockedNodeIds"] = bondTokens
            }
            repository.updateHeroFields(bondHeroUpdates)
            repository.updateCreature(
                creature.id,
                mapOf(
                    "bond" to newBond,
                    "level" to newLevel,
                    "baseAtk" to (creature.baseAtk + 2L),
                    "baseDef" to (creature.baseDef + 2L),
                    "baseSpd" to (creature.baseSpd + 1L)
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
                        level = hero.level.coerceAtLeast(1L),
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
        val newLevel = creature.level + 2L

        viewModelScope.launch {
            val evoTokens = appendAcademyStepIfActive(hero.unlockedNodeIds, hero, AcademyTutorialStep.BEAST_SANCTUARY_LESSON)
            val evoHeroUpdates = mutableMapOf<String, Any>(
                "gold" to (hero.gold - nextTier.goldCost),
                "tamingXp" to (hero.tamingXp + 30L)
            )
            if (evoTokens != hero.unlockedNodeIds) {
                evoHeroUpdates["unlockedNodeIds"] = evoTokens
            }
            repository.updateHeroFields(evoHeroUpdates)
            repository.updateCreature(
                creature.id,
                mapOf(
                    "epithet" to evolvedEpithet,
                    "lore" to evolvedLore,
                    "level" to newLevel,
                    "baseAtk" to (creature.baseAtk + nextTier.atkGain),
                    "baseDef" to (creature.baseDef + nextTier.defGain),
                    "baseSpd" to (creature.baseSpd + nextTier.spdGain)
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

        val updatedTokens = appendAcademyStepIfActive(
            if (insightTag != null) {
                HeroProfileTokenGuard.mergeTokens(hero.unlockedNodeIds, listOf(insightTag))
            } else hero.unlockedNodeIds,
            hero,
            AcademyTutorialStep.BEAST_SANCTUARY_LESSON
        )

        val updates = mutableMapOf<String, Any>(
            "gold" to (hero.gold + template.rewardGold),
            "ap" to (hero.ap + template.rewardAp),
            "tamingXp" to (hero.tamingXp + 18L),
            "potionsCount" to (hero.potionsCount + template.rewardElixirs).coerceAtMost(999L),
            "powerSpheres" to (hero.powerSpheres + template.rewardPowerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + template.rewardManaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + template.rewardAbilitySpheres).coerceAtMost(9999L)
        )
        if (updatedTokens != hero.unlockedNodeIds) {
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

    fun dismissHint(hintId: String) {
        endgameStore?.dismissHint(hintId)
    }

    fun setHintsEnabled(enabled: Boolean) {
        endgameStore?.setHintsEnabled(enabled)
        _transient.update {
            it.copy(bannerMessage = if (enabled) "Helpful hints restored." else "Helpful hints hidden.")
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

    // --- Academy Sorting, Tutorial & Beast Merging ---
    private val academyStepStartMs = mutableMapOf<AcademyTutorialStep, Long>()

    fun markAcademyLabEntered(step: AcademyTutorialStep) {
        if (!academyStepStartMs.containsKey(step)) {
            academyStepStartMs[step] = System.currentTimeMillis()
        }
    }

    private fun recordAcademyStepReaction(step: AcademyTutorialStep): AcademyTeacherReaction {
        val now = System.currentTimeMillis()
        val fallbackElapsedMs = (step.fastMaxSec + 6) * 1000L
        val startedAt = academyStepStartMs[step] ?: (now - fallbackElapsedMs)
        val elapsedSec = ((now - startedAt) / 1000L).toInt().coerceAtLeast(1)
        val pace = AcademyCatalog.classifyStepPace(step, elapsedSec)
        val reaction = step.reactionFor(pace, elapsedSec)
        _transient.update { it.copy(lastTeacherReaction = reaction) }
        return reaction
    }

    private fun appendAcademyStepIfActive(
        existingTokens: List<String>,
        hero: HeroProfile,
        step: AcademyTutorialStep
    ): List<String> =
        if (AcademyCatalog.shouldShowAcademyTutorial(hero) && !existingTokens.contains(step.token)) {
            val reaction = recordAcademyStepReaction(step)
            AcademyCatalog.buildStepDoneTokens(existingTokens, step, reaction.pace)
        } else {
            existingTokens
        }

    fun enrollInAcademy(hero: HeroProfile, academy: AcademyHouse) {
        val updatedTokens = AcademyCatalog.buildEnrollTokens(hero.unlockedNodeIds, academy)
        val updates = mapOf(
            "unlockedNodeIds" to updatedTokens,
            "gold" to (hero.gold + academy.starterBonusGold),
            "powerSpheres" to (hero.powerSpheres + academy.starterPowerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + academy.starterManaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + academy.starterAbilitySpheres).coerceAtMost(9999L),
            "potionsCount" to (hero.potionsCount + academy.starterPotions).coerceAtMost(999L)
        )
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Enrolled at ${academy.displayName}",
                    "${academy.headmasterName}: ${academy.motto} Starter stipend received (+${academy.starterBonusGold}G, +${academy.starterPotions} Elixir)."
                )
                _transient.update {
                    it.copy(bannerMessage = academy.welcomeMessage)
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Academy enrollment failed.") }
            }
        }
    }

    fun markAcademyStepDone(hero: HeroProfile, step: AcademyTutorialStep) {
        if (!AcademyCatalog.shouldShowAcademyTutorial(hero)) return
        if (hero.unlockedNodeIds.contains(step.token)) return
        val reaction = recordAcademyStepReaction(step)
        val updatedTokens = AcademyCatalog.buildStepDoneTokens(hero.unlockedNodeIds, step, reaction.pace)
        val remaining = AcademyTutorialStep.entries.count { !updatedTokens.contains(it.token) }
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("unlockedNodeIds" to updatedTokens)).onSuccess {
                _transient.update {
                    it.copy(
                        bannerMessage = if (remaining == 0) {
                            "${reaction.pace.badgeLabel} (${reaction.elapsedSec}s)! All 6 quests cleared—claim your prize!"
                        } else {
                            "${reaction.pace.badgeLabel} (${reaction.elapsedSec}s)! ${step.shortLabel} cleared ($remaining left)."
                        }
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Could not save lesson progress.") }
            }
        }
    }

    fun grantAcademyEmergencyTreatStipend(hero: HeroProfile) {
        if (!AcademyCatalog.shouldShowAcademyTutorial(hero)) return
        if (hero.unlockedNodeIds.contains(AcademyTutorialStep.BEAST_SANCTUARY_LESSON.token)) return
        if (hero.gold >= 25L) return
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold + 30L))).onSuccess {
                _transient.update {
                    it.copy(bannerMessage = "Prof. Quibble tossed you 30G from the coffee jar. Go buy your beast a treat!")
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Could not grant stipend.") }
            }
        }
    }

    fun graduateFromAcademy(hero: HeroProfile) {
        if (AcademyCatalog.isGraduated(hero)) return
        val academy = AcademyCatalog.selectedAcademy(hero)
        val creatures = creaturesState.value
        val prize = AcademyCatalog.computeGraduationPrize(hero, creatures)
        val updatedTokens = AcademyCatalog.buildGraduationTokens(hero.unlockedNodeIds)
        val updates = mutableMapOf<String, Any>(
            "unlockedNodeIds" to updatedTokens,
            "gold" to (hero.gold + prize.gold),
            "ap" to (hero.ap + prize.ap),
            "powerSpheres" to (hero.powerSpheres + prize.powerSpheres).coerceAtMost(9999L),
            "manaSpheres" to (hero.manaSpheres + prize.manaSpheres).coerceAtMost(9999L),
            "abilitySpheres" to (hero.abilitySpheres + prize.abilitySpheres).coerceAtMost(9999L),
            "keySpheres" to (hero.keySpheres + prize.keySpheres).coerceAtMost(999L),
            "potionsCount" to (hero.potionsCount + prize.potions).coerceAtMost(999L),
            "tamingXp" to (hero.tamingXp + prize.tamingXp)
        )
        if (prize.weaponTierBoost > 0L && GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)) {
            updates["weaponTier"] = (hero.weaponTier + prize.weaponTierBoost).coerceAtMost(GameWorldCatalog.MAX_EQUIPMENT_TIER)
        }
        if (prize.charmTierBoost > 0L && GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)) {
            updates["charmTier"] = (hero.charmTier + prize.charmTierBoost).coerceAtMost(GameWorldCatalog.MAX_EQUIPMENT_TIER)
        }
        viewModelScope.launch {
            repository.updateHeroFields(updates).onSuccess {
                if (prize.activeCreatureBondBoost > 0L || prize.activeCreatureLevelBoost > 0L) {
                    val active = creatures.firstOrNull { it.id == hero.activeCreatureId } ?: creatures.firstOrNull()
                    if (active != null) {
                        repository.updateCreature(
                            active.id,
                            mapOf(
                                "level" to (active.level + prize.activeCreatureLevelBoost),
                                "bond" to (active.bond + prize.activeCreatureBondBoost).coerceAtMost(100L),
                                "baseAtk" to (active.baseAtk + 2L * prize.activeCreatureLevelBoost),
                                "baseDef" to (active.baseDef + 2L * prize.activeCreatureLevelBoost)
                            )
                        )
                    }
                }
                val houseName = academy?.displayName ?: "the Academy"
                val bulletsText = prize.rewardBullets().joinToString(", ")
                val overallPace = AcademyCatalog.tutorialStatus(hero).overallPace
                val finalSpeech = AcademyCatalog.overallGraduationSpeech(prize, overallPace)
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Graduated from $houseName — ${prize.title}",
                    "${AcademyTeacher.SHORT_NAME}: \"$finalSpeech\" Rewards: $bulletsText. Main world & Adventurer's Guild unlocked!"
                )
                _transient.update {
                    it.copy(
                        lastTeacherReaction = null,
                        bannerMessage = "Graduated! Claimed '${prize.title}' ($bulletsText) — World & Guild Unlocked!"
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Graduation failed.") }
            }
        }
    }

    fun startAcademyDungeonQuest(hero: HeroProfile) {
        val academy = AcademyCatalog.selectedAcademy(hero)
        val baseRun = MysteryDungeonGenerator.generateRun(floorNumber = 1)
        val themedRun = if (academy != null) {
            baseRun.copy(themeName = academy.starterDungeonTheme)
        } else {
            baseRun
        }
        _transient.update {
            it.copy(
                activeDungeon = themedRun,
                errorMessage = null,
                bannerMessage = "Entered Academy Quest: ${themedRun.themeName}! Explore rooms & win 1 battle."
            )
        }
        themedRun.rooms[themedRun.currentRoomId]?.let { startRoom ->
            requestAiFlavorForRoom(themedRun, startRoom)
        }
    }

    fun mergeCreatures(hero: HeroProfile, primary: AetherCreature, donor: AetherCreature) {
        if (primary.id == donor.id) {
            _transient.update { it.copy(errorMessage = "Select two different companions to merge.") }
            return
        }
        val errands = endgameState.value.activeErrands
        if (errands.containsKey(primary.id) || errands.containsKey(donor.id)) {
            _transient.update { it.copy(errorMessage = "Wait for scouting errands to return before merging.") }
            return
        }
        val preview = AcademyCatalog.computeBeastMerge(primary, donor)
        val mergedLore = (primary.lore + " Absorbed ${donor.customName}'s essence (${preview.synergyLabel}).").take(590)
        val updatedTokens = appendAcademyStepIfActive(
            hero.unlockedNodeIds,
            hero,
            AcademyTutorialStep.BEAST_SANCTUARY_LESSON
        )
        val heroUpdates = mutableMapOf<String, Any>(
            "tamingXp" to (hero.tamingXp + preview.tamingXpGain)
        )
        if (hero.activeCreatureId == donor.id || hero.activeCreatureId.isBlank()) {
            heroUpdates["activeCreatureId"] = primary.id
        }
        if (updatedTokens != hero.unlockedNodeIds) {
            heroUpdates["unlockedNodeIds"] = updatedTokens
        }

        viewModelScope.launch {
            repository.updateCreature(
                primary.id,
                mapOf(
                    "level" to preview.newLevel,
                    "bond" to preview.newBond,
                    "baseAtk" to preview.newAtk,
                    "baseDef" to preview.newDef,
                    "baseSpd" to preview.newSpd,
                    "epithet" to preview.newEpithet,
                    "lore" to mergedLore
                )
            ).onSuccess {
                repository.deleteCreature(donor.id).onFailure { delErr ->
                    Log.w(TAG, "Failed to delete donor creature after merge", delErr)
                }
                repository.updateHeroFields(heroUpdates)
                repository.addJournalEntry(
                    LogCategory.CREATURE,
                    "Merged ${donor.customName} -> ${primary.customName}",
                    "${preview.synergyLabel}: ${primary.customName} reached Lv.${preview.newLevel} (+${preview.atkGain} ATK, +${preview.defGain} DEF, +${preview.spdGain} SPD)!"
                )
                _transient.update {
                    it.copy(
                        bannerMessage = "${preview.synergyLabel} ${primary.customName} reached Lv.${preview.newLevel} (+${preview.atkGain} ATK, +${preview.defGain} DEF, +${preview.spdGain} SPD)!"
                    )
                }
            }.onFailure { err ->
                _transient.update { it.copy(errorMessage = err.localizedMessage ?: "Beast merge failed.") }
            }
        }
    }

    // ── Town Defense, Walls, Towers, Guards, National Defence & Rescues ─────
    fun upgradeTownWall(hero: HeroProfile) {
        val state = townDefenseState.value
        val nextWall = state.wallTierEnum().nextTier() ?: return
        val cost = TownDefenseCatalog.adjustedGoldCost(nextWall.upgradeGoldCost, state.nationalDefenceStance)
        if (hero.gold < cost) {
            _transient.update { it.copy(errorMessage = "Need ${cost}G to construct ${nextWall.title}.") }
            return
        }
        townDefenseStore?.upgradeWall()
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - cost))).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "Built ${nextWall.title}",
                    "Fortified Oakhaven perimeter to Wall Lv.${nextWall.level} (${nextWall.maxHp} HP)."
                )
                _transient.update { it.copy(bannerMessage = "Wall upgraded to Lv.${nextWall.level}: ${nextWall.title}!") }
            }
        }
    }

    fun repairTownWall(hero: HeroProfile) {
        val state = townDefenseState.value
        val missing = state.wallMissingHp()
        if (missing <= 0) return
        val cost = TownDefenseCatalog.wallRepairGoldCost(missing, state.wallLevel)
        if (hero.gold < cost) {
            _transient.update { it.copy(errorMessage = "Need ${cost}G for mason wall repairs.") }
            return
        }
        townDefenseStore?.repairWall()
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - cost))).onSuccess {
                _transient.update { it.copy(bannerMessage = "Oakhaven wall repaired to full integrity!") }
            }
        }
    }

    fun buildOrUpgradeTower(hero: HeroProfile, slot: DefenseTowerSlot) {
        val state = townDefenseState.value
        val current = state.towerFor(slot)
        if (current.level >= TownDefenseCatalog.MAX_TOWER_LEVEL) return
        val baseCost = TownDefenseCatalog.towerUpgradeGoldCost(current.level)
        val cost = TownDefenseCatalog.adjustedGoldCost(baseCost, state.nationalDefenceStance)
        if (hero.gold < cost) {
            _transient.update { it.copy(errorMessage = "Need ${cost}G to upgrade ${slot.label}.") }
            return
        }
        townDefenseStore?.buildOrUpgradeTower(slot)
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold - cost))).onSuccess {
                _transient.update { it.copy(bannerMessage = "${slot.label} upgraded to Lv.${current.level + 1}!") }
            }
        }
    }

    fun setTowerKind(hero: HeroProfile, slot: DefenseTowerSlot, newKind: DefenseTowerKind) {
        val current = townDefenseState.value.towerFor(slot)
        if (current.kind == newKind) return
        val cost = TownDefenseCatalog.towerReSpecGoldCost(current.level)
        if (hero.gold < cost) {
            _transient.update { it.copy(errorMessage = "Need ${cost}G to refit ${slot.label}.") }
            return
        }
        townDefenseStore?.changeTowerKind(slot, newKind)
        if (cost > 0L) {
            viewModelScope.launch {
                repository.updateHeroFields(mapOf("gold" to (hero.gold - cost)))
            }
        }
        _transient.update { it.copy(bannerMessage = "${slot.label} refitted with ${newKind.displayName}.") }
    }

    fun setGuardFormation(formation: GuardFormation) {
        townDefenseStore?.setGuardFormation(formation)
        _transient.update { it.copy(bannerMessage = "Guard Formation set to ${formation.displayName}.") }
    }

    fun trainWithGuards(hero: HeroProfile, paidDrill: Boolean) {
        if (paidDrill) {
            val cost = TownDefenseCatalog.PAID_DRILL_GOLD_COST
            if (hero.gold < cost) {
                _transient.update { it.copy(errorMessage = "Need ${cost}G for Regiment Live-Fire Drill (try the free Patrol Drill!).") }
                return
            }
            val (nextDefense, leveled) = townDefenseStore?.addGuardTrainingXp(65L) ?: return
            viewModelScope.launch {
                repository.updateHeroFields(
                    mapOf("gold" to (hero.gold - cost), "ap" to (hero.ap + 14L))
                ).onSuccess {
                    _transient.update {
                        it.copy(
                            bannerMessage = if (leveled) {
                                "Guard leveled up to Lv.${nextDefense.guardLevel} (+14 AP)!"
                            } else {
                                "Regiment Live-Fire Drill complete (+65 Guard XP, +14 AP)."
                            }
                        )
                    }
                }
            }
        } else {
            // Free patrol drill prevents gold dead-ends!
            val (nextDefense, leveled) = townDefenseStore?.addGuardTrainingXp(25L) ?: return
            viewModelScope.launch {
                repository.updateHeroFields(
                    mapOf("gold" to (hero.gold + 15L), "ap" to (hero.ap + 6L))
                ).onSuccess {
                    _transient.update {
                        it.copy(
                            bannerMessage = if (leveled) {
                                "Free Patrol Drill -> Guard Lv.${nextDefense.guardLevel} (+15G, +6 AP)!"
                            } else {
                                "Free Militia Patrol Drill (+25 Guard XP, +15G, +6 AP)."
                            }
                        )
                    }
                }
            }
        }
    }

    fun startCaptainThorneSpar(hero: HeroProfile) {
        val lvl = hero.level.toInt().coerceAtLeast(1)
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = "guard_spar_thorne",
                    foeName = TownDefenseCatalog.CAPTAIN_SHORT_NAME,
                    foeTitle = "Bastion Garrison Commander",
                    foeMaxHp = 135 + lvl * 28,
                    foeAtk = 14 + lvl * 3,
                    foeDef = 9 + lvl * 2,
                    foeSpeed = 140f,
                    tacticsHint = "Captain Thorne counter-strikes after guarding—time your dodge & heavy breaks!"
                )
            )
        }
    }

    fun startSurgeOverlordDuel(hero: HeroProfile, tier: SurgeIntensityTier) {
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = "surge_alpha_boss_${tier.tier}",
                    foeName = tier.bossName,
                    foeTitle = tier.bossTitle,
                    foeMaxHp = 160 + tier.tier * 85,
                    foeAtk = 15 + tier.tier * 6,
                    foeDef = 7 + tier.tier * 3,
                    foeSpeed = 136f + tier.tier * 5f,
                    tacticsHint = "Intercept the Surge Alpha! Evade its red surge telegraphs to break the wave."
                )
            )
        }
    }

    fun completeSurgeDefense(
        hero: HeroProfile,
        tier: SurgeIntensityTier,
        victory: Boolean,
        wallHpRemaining: Int,
        totalKills: Int
    ) {
        val stateBefore = townDefenseState.value
        val bonusMultiplier = if (stateBefore.isEnlisted()) 1.2f else 1.0f
        townDefenseStore?.recordSurgeOutcome(tier, victory, wallHpRemaining)

        val goldEarned = if (victory) (tier.rewardGold * bonusMultiplier).toLong() else (tier.rewardGold / 3L)
        val apEarned = if (victory) (tier.rewardAp * bonusMultiplier).toLong() else (tier.rewardAp / 3L)
        val xpEarned = if (victory) tier.rewardXp else (tier.rewardXp / 3L)
        val newXp = hero.xp + xpEarned
        val newLevel = computeLevelFromXp(hero.level, newXp)
        val gainedSlv = (newLevel - hero.level).coerceAtLeast(0L)

        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf(
                    "gold" to (hero.gold + goldEarned),
                    "ap" to (hero.ap + apEarned),
                    "xp" to newXp,
                    "level" to newLevel,
                    "sphereLevels" to (hero.sphereLevels + gainedSlv)
                )
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    if (victory) "Repelled ${tier.title}" else "Held Inner Keep vs ${tier.title}",
                    "Vanquished $totalKills surge monsters with $wallHpRemaining Wall HP (+${goldEarned}G, +${apEarned} AP)."
                )
                _transient.update {
                    it.copy(
                        bannerMessage = if (victory) {
                            "${tier.title} repelled! +${goldEarned}G, +${apEarned} AP, +${xpEarned} XP"
                        } else {
                            "Inner Keep barricade held! Earned +${goldEarned}G & +${apEarned} AP to fortify."
                        }
                    )
                }
            }
        }
    }

    fun setNationalDefenceStance(hero: HeroProfile, stance: NationalDefenceStance) {
        val updated = townDefenseStore?.setNationalDefenceStance(stance, hero.level.toInt()) ?: return
        refreshAiBastionCommand(hero, updated)
    }

    fun refreshAiBastionCommand(
        hero: HeroProfile,
        overrideState: TownDefenseState? = null
    ) {
        val snapshot = overrideState ?: townDefenseState.value
        _transient.update { it.copy(aiBusy = true) }
        viewModelScope.launch {
            val res = aiEngine.evaluateNationalDefenceAndRescue(
                hero = hero,
                defenseState = snapshot,
                seed = System.currentTimeMillis()
            )
            res.onSuccess { briefing ->
                townDefenseStore?.applyAiCommanderBriefing(
                    commander = briefing.commander,
                    directive = briefing.directive,
                    newRescueQuest = briefing.rescueQuest
                )
                _transient.update {
                    it.copy(
                        aiBusy = false,
                        bannerMessage = "${briefing.commander.fullName} updated Bastion Command & posted Rescue: ${briefing.rescueQuest.title}"
                    )
                }
            }.onFailure {
                val (cmd, dir) = TownDefenseCatalog.fallbackCommanderFor(
                    stance = snapshot.nationalDefenceStance,
                    riftPressure = snapshot.riftPressure,
                    wallLevel = snapshot.wallLevel
                )
                townDefenseStore?.applyAiCommanderBriefing(cmd, dir, null)
                _transient.update {
                    it.copy(
                        aiBusy = false,
                        bannerMessage = "${cmd.fullName} assumes Bastion Command (${snapshot.nationalDefenceStance.badgeTitle})."
                    )
                }
            }
        }
    }

    fun delegateSurgeToPowerfulNpc(hero: HeroProfile, tier: SurgeIntensityTier) {
        val cmd = townDefenseState.value.assignedCommander
        townDefenseStore?.delegateSurgeToPowerfulNpc(tier)
        val finderGold = 30L
        viewModelScope.launch {
            repository.updateHeroFields(mapOf("gold" to (hero.gold + finderGold), "ap" to (hero.ap + 10L))).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "${cmd.shortName} Repelled ${tier.title}",
                    "${cmd.fullName} led the town defense autonomously while ${hero.heroName} focused elsewhere (+30G, +10 AP)."
                )
                _transient.update {
                    it.copy(bannerMessage = "${cmd.fullName} held off ${tier.title}! (+${finderGold}G, +10 AP)")
                }
            }
        }
    }

    fun leadNpcRescueQuest(hero: HeroProfile, questId: String) {
        val q = townDefenseState.value.activeRescueQuests.firstOrNull { it.id == questId && !it.completed } ?: return
        _transient.update {
            it.copy(
                activeCombat = ActiveCombatSession.TownBrawl(
                    questId = "npc_rescue_${q.id}",
                    foeName = "Rift Ambush Pack (T${q.dangerTier})",
                    foeTitle = "${q.location} Blockade",
                    foeMaxHp = 115 + q.dangerTier * 48,
                    foeAtk = 12 + q.dangerTier * 4,
                    foeDef = 6 + q.dangerTier * 2,
                    foeSpeed = 136f,
                    tacticsHint = "Break through the blockade with ${q.assignedCommander.shortName} to rescue ${q.endangeredGroup}!"
                )
            )
        }
    }

    fun dispatchNpcRescueWing(hero: HeroProfile, questId: String) {
        val (_, resolved) = townDefenseStore?.resolveRescueQuest(
            questId = questId,
            resolvedByNpcAutonomy = true,
            heroLevel = hero.level.toInt()
        ) ?: return
        if (resolved == null) return
        val shareGold = (resolved.rewardGold * 65L) / 100L
        val shareAp = (resolved.rewardAp * 65L) / 100L
        viewModelScope.launch {
            repository.updateHeroFields(
                mapOf("gold" to (hero.gold + shareGold), "ap" to (hero.ap + shareAp))
            ).onSuccess {
                repository.addJournalEntry(
                    LogCategory.TOWN,
                    "NPC Wing Rescued: ${resolved.title}",
                    "${resolved.assignedCommander.fullName} evacuated ${resolved.endangeredGroup} at ${resolved.location} (+${shareGold}G, +${shareAp} AP)."
                )
                _transient.update {
                    it.copy(bannerMessage = "${resolved.assignedCommander.shortName} completed Rescue: ${resolved.title}! (+${shareGold}G)")
                }
            }
        }
    }

    fun markBastionTutorialDone() {
        townDefenseStore?.markTutorialDone()
    }

    private fun computeLevelFromXp(currentLevel: Long, totalXp: Long): Long {
        var lvl = currentLevel
        while (totalXp >= lvl * 100L) {
            lvl++
        }
        return lvl
    }

    private companion object {
        const val TAG = "RpgViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
