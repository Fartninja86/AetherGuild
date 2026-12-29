package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import com.example.R
import com.example.audio.AmbientAudioState
import com.example.audio.AmbientMusicZone
import com.example.audio.SoundEffectKind
import com.example.data.EndgameProgressionState
import com.example.model.AcademyCatalog
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.CinematicCutscene
import com.example.model.CinematicCutsceneCatalog
import com.example.model.CraftRecipe
import com.example.model.EndgameCatalog
import com.example.model.EquipmentBreakthroughQuest
import com.example.model.EquipmentSlot
import com.example.model.FamilyEmotionalEvent
import com.example.model.FamilyGuidanceChoice
import com.example.model.GameWorldCatalog
import com.example.model.GeneratedSaga
import com.example.model.GuildCastCatalog
import com.example.model.GuildCharacterId
import com.example.model.GuildSpeechMessage
import com.example.model.GuildSummonQuest
import com.example.model.LoadingTransitionContext
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.HeroProfile
import com.example.model.LodgingTierTemplate
import com.example.model.MasterSchoolTemplate
import com.example.model.MasterShopItem
import com.example.model.MountAndTravelState
import com.example.model.MountGearItem
import com.example.model.MountSpec
import com.example.model.MountUpgradeKind
import com.example.model.DefenseTowerKind
import com.example.model.DefenseTowerSlot
import com.example.model.GuardFormation
import com.example.model.NationalDefenceStance
import com.example.model.NomadStoryProgress
import com.example.model.ProceduralSagaEngine
import com.example.model.ProfessionType
import com.example.model.QuestCategory
import com.example.model.SagaChapter
import com.example.model.SagaRunProgress
import com.example.model.StageRatingCatalog
import com.example.model.StoryChapter
import com.example.model.StoryTownId
import com.example.model.SurgeIntensityTier
import com.example.model.TownActionItem
import com.example.model.TownActionKind
import com.example.model.TownActivityAdvisor
import com.example.model.TownDayPhase
import com.example.model.TownDefenseState
import com.example.model.TownEventTemplate
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.model.VillagerStoryChapter
import com.example.model.WorldCraftRecipe
import com.example.model.WorldMapNode
import com.example.ui.components.DismissibleHintBanner
import com.example.ui.components.GameHintIds
import com.example.ui.components.StageRatingBadge
import com.example.ui.components.StageSubLevelMeter
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

private enum class TownSubTab(val label: String) {
    VILLAGERS("Cozy Town"),
    PROFESSIONS("Professions & Forge"),
    ACTIVE_QUESTS("Active Quests")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TownAndProfessionsScreen(
    hero: HeroProfile,
    villagers: List<VillagerMemory>,
    journal: List<AdventureLogEntry>,
    activeCreature: AetherCreature?,
    creatures: List<AetherCreature> = emptyList(),
    aiBusy: Boolean,
    lastMasterNarration: String?,
    lastGuildSpeech: GuildSpeechMessage? = null,
    activeGuildSpeakerId: GuildCharacterId? = null,
    isGuildVoiceSpeaking: Boolean = false,
    isGuildVoiceMuted: Boolean = false,
    dynamicQuests: List<GuildQuestTemplate>,
    dynamicEvents: List<TownEventTemplate>,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    audioState: AmbientAudioState = AmbientAudioState(),
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    showTownHint: Boolean = true,
    onDismissTownHint: () -> Unit = {},
    onToggleZoneMute: (AmbientMusicZone) -> Unit = {},
    onActiveOverlayZoneChange: (inGuildHall: Boolean, inMiniGame: Boolean) -> Unit = { _, _ -> },
    onSpeakGuildLine: (GuildCharacterId, String, Boolean) -> Unit = { _, _, _ -> },
    onToggleGuildVoiceMute: (GuildCharacterId, String) -> Unit = { _, _ -> },
    onClaimGuildSummon: (GuildSummonQuest) -> Unit = {},
    onAdvanceDayPhase: () -> Unit,
    onTalkToVillager: (VillagerBlueprint, VillagerMemory?, String) -> Unit,
    onClaimStoryChapter: (VillagerBlueprint, VillagerMemory?, VillagerStoryChapter) -> Unit = { _, _, _ -> },
    onCompleteWatchMaster: (MasterMiniGameResult) -> Unit,
    onBuyFromMaster: (MasterShopItem, String) -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit,
    onRefreshAiQuests: () -> Unit,
    onAcceptGuildQuest: (GuildQuestTemplate) -> Unit,
    onCompleteGuildQuest: (GuildQuestTemplate, Long, Long) -> Unit,
    onStartTownQuestCombat: (GuildQuestTemplate) -> Unit,
    onOpenDungeonTab: () -> Unit,
    onTriggerTownEvent: (TownEventTemplate) -> Unit,
    onRestAtLodgings: (LodgingTierTemplate) -> Unit,
    onTrainAtMasterSchool: (MasterSchoolTemplate) -> Unit,
    onStartQualityQuest: (EquipmentBreakthroughQuest) -> Unit = {},
    onStartBeginnerCombatTest: () -> Unit = {},
    onLockedGuildClick: () -> Unit = {},
    onSpeakCustomVoice: (speakerTag: String, voiceName: String, actingDirection: String, line: String) -> Unit = { _, _, _, _ -> },
    onWorldCraftOrBuy: (recipe: WorldCraftRecipe, boughtFromStore: Boolean) -> Unit = { _, _ -> },
    storyProgress: NomadStoryProgress = NomadStoryProgress(),
    onSelectStoryTown: (StoryTownId) -> Unit = {},
    onCompleteStoryChapter: (StoryChapter, String?) -> Unit = { _, _ -> },
    onStartStoryBossBattle: (StoryChapter) -> Unit = {},
    onFoundFamilyReward: (FamilyEmotionalEvent, FamilyGuidanceChoice) -> Unit = { _, _ -> },
    activeSaga: GeneratedSaga = remember { ProceduralSagaEngine.generate("default", "Nomad", 1) },
    sagaProgress: SagaRunProgress = SagaRunProgress(),
    onCultivateQi: () -> Unit = {},
    onSelectSagaTownIndex: (Int) -> Unit = {},
    onCompleteSagaChapter: (SagaChapter, String?) -> Unit = { _, _ -> },
    onStartSagaBossBattle: (SagaChapter) -> Unit = {},
    onStartNewRandomSaga: () -> Unit = {},
    mountState: MountAndTravelState = MountAndTravelState(),
    onFastTravelMapNode: (WorldMapNode) -> Unit = {},
    onSelectOrUnlockMount: (MountSpec) -> Unit = {},
    onUpgradeMountStat: (String, MountUpgradeKind) -> Unit = { _, _ -> },
    onBuyOrEquipMountGear: (MountGearItem) -> Unit = {},
    onCompleteMountRace: (raceId: String, title: String, isCup: Boolean, placement: Int, elapsedMs: Long, gold: Long, ap: Long, mountXp: Long, profXp: Long, bonusGearId: String?) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onMarkMountTutorialDone: () -> Unit = {},
    townDefenseState: TownDefenseState = TownDefenseState(),
    onUpgradeTownWall: () -> Unit = {},
    onRepairTownWall: () -> Unit = {},
    onBuildOrUpgradeTower: (DefenseTowerSlot) -> Unit = {},
    onSetTowerKind: (DefenseTowerSlot, DefenseTowerKind) -> Unit = { _, _ -> },
    onSetGuardFormation: (GuardFormation) -> Unit = {},
    onTrainWithGuards: (paidDrill: Boolean) -> Unit = {},
    onSparCaptainThorne: () -> Unit = {},
    onSelectNationalDefenceStance: (NationalDefenceStance) -> Unit = {},
    onRefreshAiBastionCommand: () -> Unit = {},
    onDelegateSurgeToNpc: (SurgeIntensityTier) -> Unit = {},
    onLeadNpcRescueQuest: (String) -> Unit = {},
    onDispatchNpcRescueWing: (String) -> Unit = {},
    onStartSurgeOverlordDuel: (SurgeIntensityTier) -> Unit = {},
    onCompleteSurgeDefense: (tier: SurgeIntensityTier, victory: Boolean, wallHpRemaining: Int, totalKills: Int) -> Unit = { _, _, _, _ -> },
    onMarkBastionTutorialDone: () -> Unit = {},
    onPlaySfx: (SoundEffectKind) -> Unit = {},
    onShiftMusicZone: (AmbientMusicZone) -> Unit = {},
    onStopCustomVoice: () -> Unit = {}
) {
    var selectedSubTab by remember { mutableStateOf(TownSubTab.VILLAGERS) }
    var showMechanicsTutorial by remember { mutableStateOf(false) }
    var showStoryDialog by remember { mutableStateOf(false) }
    var showTrilogyDialog by remember { mutableStateOf(false) }
    var showFamilyDialog by remember { mutableStateOf(false) }
    var showSagaDialog by remember { mutableStateOf(false) }
    var showWorldMapDialog by remember { mutableStateOf(false) }
    var worldMapInitialTab by remember { mutableStateOf(WorldHubTab.WORLD_MAP) }
    var activeMountRace by remember { mutableStateOf<MountRaceLaunchConfig?>(null) }
    var showBastionDialog by remember { mutableStateOf(false) }
    var bastionInitialTab by remember { mutableStateOf(BastionDefenseTab.OVERVIEW) }
    var activeSurgeTier by remember { mutableStateOf<SurgeIntensityTier?>(null) }
    var activeCutscene by remember { mutableStateOf<CinematicCutscene?>(null) }
    var activeVillagerDialog by remember { mutableStateOf<VillagerBlueprint?>(null) }
    var activeMasterShop by remember { mutableStateOf<VillagerBlueprint?>(null) }
    var activeWatchMaster by remember { mutableStateOf<ProfessionType?>(null) }
    var showGuildHall by remember { mutableStateOf(false) }
    var showGuildLoading by remember { mutableStateOf(false) }
    var activeMiniGameQuest by remember { mutableStateOf<GuildQuestTemplate?>(null) }
    var directoryExpanded by remember { mutableStateOf(true) }
    var showReadyOnly by remember { mutableStateOf(false) }

    val inMiniGameNow = activeWatchMaster != null || activeMiniGameQuest != null || activeMountRace != null || activeSurgeTier != null
    LaunchedEffect(showGuildHall, showGuildLoading, inMiniGameNow) {
        onActiveOverlayZoneChange(showGuildHall || showGuildLoading, inMiniGameNow)
    }

    val isGuildMember = remember(hero.unlockedNodeIds) { GuildQuestCatalog.isGuildMember(hero) }
    val isGuildUnlocked = remember(hero.unlockedNodeIds) { AcademyCatalog.isGuildUnlocked(hero) }
    val pendingGuildSummons = remember(hero, creatures) {
        GuildCastCatalog.evaluateGuildSummons(hero, creatures)
    }
    val activeQuests = remember(hero.unlockedNodeIds, dynamicQuests) {
        GuildQuestCatalog.activeQuests(hero, dynamicQuests)
    }
    val completedQuestsCount = remember(hero.unlockedNodeIds) {
        GuildQuestCatalog.completedQuestCount(hero)
    }
    val guildRank = remember(hero, endgameState.claimedAchievementIds, endgameState.claimedStoryChapterIds) {
        EndgameCatalog.computeGuildRank(
            hero = hero,
            claimedAchievementsCount = endgameState.claimedAchievementIds.size,
            claimedStoriesCount = endgameState.claimedStoryChapterIds.size
        )
    }
    val beginnerQuest = remember {
        GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
    }

    fun openGuildWithLoading() {
        if (isGuildUnlocked) {
            showGuildLoading = true
        } else {
            onLockedGuildClick()
        }
    }

    fun launchQuest(quest: GuildQuestTemplate) {
        when (quest.category) {
            QuestCategory.BEGINNER_TRIAL -> {
                if (GuildQuestCatalog.isBeginnerSupplyDone(hero)) {
                    onStartBeginnerCombatTest()
                } else {
                    activeMiniGameQuest = quest
                }
            }
            QuestCategory.TOWN_MATCH, QuestCategory.TOWN_HIDDEN_OBJECTS -> {
                activeMiniGameQuest = quest
            }
            QuestCategory.TOWN_PATROL_COMBAT -> onStartTownQuestCombat(quest)
            QuestCategory.DUNGEON_EXPEDITION -> onOpenDungeonTab()
        }
    }

    val dayPhase = hero.dayPhaseEnum()
    val effectiveTier = remember(hero, villagers) {
        GameWorldCatalog.computeTownTier(hero, villagers).coerceAtLeast(hero.townTier.toInt())
    }
    val townInfo = remember(effectiveTier) {
        GameWorldCatalog.townTiers.firstOrNull { it.tier == effectiveTier } ?: GameWorldCatalog.townTiers.first()
    }
    val townActions = remember(hero, villagers, activeCreature, dynamicQuests, dynamicEvents, endgameState, townDefenseState) {
        TownActivityAdvisor.buildTownDirectory(
            hero = hero,
            villagers = villagers,
            activeCreature = activeCreature,
            dynamicQuests = dynamicQuests,
            dynamicEvents = dynamicEvents,
            endgameState = endgameState,
            townDefenseState = townDefenseState
        )
    }

    fun handleTownAction(item: TownActionItem) {
        when (item.kind) {
            TownActionKind.GUILD_HALL -> openGuildWithLoading()
            TownActionKind.ACTIVE_QUEST -> {
                val quest = activeQuests.firstOrNull { it.id == item.targetId } ?: beginnerQuest
                launchQuest(quest)
            }
            TownActionKind.VILLAGER_STORY, TownActionKind.VILLAGER_CHAT -> {
                activeVillagerDialog = GameWorldCatalog.villagers.firstOrNull { it.id == item.targetId }
                    ?: GameWorldCatalog.villagers.first()
            }
            TownActionKind.MASTER_SHOP -> {
                activeMasterShop = GameWorldCatalog.villagers.firstOrNull { it.id == item.targetId }
            }
            TownActionKind.PROFESSION_WATCH -> {
                activeWatchMaster = ProfessionType.entries.firstOrNull { it.name == item.targetId }
            }
            TownActionKind.PROFESSION_TRAIN -> {
                ProfessionType.entries.firstOrNull { it.name == item.targetId }?.let(onTrainWithTrainer)
            }
            TownActionKind.WORKSHOP_CRAFT -> {
                GameWorldCatalog.craftRecipes.firstOrNull { it.id == item.targetId }?.let(onCraftRecipe)
            }
            TownActionKind.LODGING_REST -> {
                GuildQuestCatalog.lodgings.firstOrNull { it.id == item.targetId }?.let(onRestAtLodgings)
            }
            TownActionKind.TOWN_EVENT -> {
                (dynamicEvents + GuildQuestCatalog.townEvents).firstOrNull { it.id == item.targetId }
                    ?.let(onTriggerTownEvent)
            }
            TownActionKind.MASTER_SCHOOL -> {
                GuildQuestCatalog.masterSchools.firstOrNull { it.id == item.targetId }?.let(onTrainAtMasterSchool)
            }
            TownActionKind.QUALITY_QUEST -> {
                GameWorldCatalog.findBreakthroughQuest(item.targetId)?.let(onStartQualityQuest)
            }
            TownActionKind.BASTION_DEFENSE -> {
                bastionInitialTab = BastionDefenseTab.OVERVIEW
                showBastionDialog = true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_town_evolving_1797824842905),
                    contentDescription = "Evolving Guild Town",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = "Town Tier",
                            tint = GuildGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "TIER $effectiveTier • ${townInfo.townName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold
                        )
                    }
                    Text(
                        text = townInfo.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (isGuildUnlocked && pendingGuildSummons.isNotEmpty()) {
            item(key = "guild_summons_banner_item") {
                GuildSummonsBanner(
                    summons = pendingGuildSummons,
                    activeSpeakerId = activeGuildSpeakerId,
                    isSpeaking = isGuildVoiceSpeaking,
                    animationsEnabled = animationsEnabled,
                    onOpenGuild = { openGuildWithLoading() },
                    onSpeakSummons = { speakerId, line -> onSpeakGuildLine(speakerId, line, true) }
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Town Time: ${dayPhase.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = AetherCyan
                            )
                            Text(
                                text = dayPhase.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onAdvanceDayPhase,
                            modifier = Modifier.testTag("advance_time_button")
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pass Time")
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        townInfo.buildings.forEach { building ->
                            AssistChip(
                                onClick = {},
                                label = { Text(building, style = MaterialTheme.typography.labelSmall) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = ObsidianSurfaceHigh,
                                    labelColor = GuildGold
                                )
                            )
                        }
                    }

                    Button(
                        onClick = { openGuildWithLoading() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                !isGuildUnlocked -> ObsidianSurfaceHigh
                                isGuildMember -> ObsidianSurfaceHigh
                                else -> GuildGold
                            },
                            contentColor = when {
                                !isGuildUnlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                isGuildMember -> GuildGold
                                else -> ObsidianBg
                            }
                        ),
                        border = when {
                            !isGuildUnlocked -> BorderStroke(1.dp, ObsidianOutline)
                            isGuildMember -> BorderStroke(1.dp, GuildGold)
                            else -> null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("visit_guild_button")
                    ) {
                        Icon(
                            imageVector = when {
                                !isGuildUnlocked -> Icons.Rounded.Lock
                                isGuildMember -> Icons.Rounded.Verified
                                else -> Icons.Rounded.Shield
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            when {
                                !isGuildUnlocked -> "Adventurer's Guild (Graduate Academy to Unlock)"
                                isGuildMember -> "Guild: ${guildRank.title} (${activeQuests.size} Active • $completedQuestsCount Done)"
                                else -> "Go to Adventurer's Guild (Sign Up for Beginner Quest)"
                            }
                        )
                    }
                }
            }
        }

        item {
            DismissibleHintBanner(
                hintId = GameHintIds.TOWN_OVERVIEW,
                text = "Everything you can do in Town is gathered right below—open shops, active quests, villager stories, crafting & practice.",
                visible = showTownHint,
                animationsEnabled = animationsEnabled,
                accentColor = GuildGold,
                onDismiss = { onDismissTownHint() }
            )
        }

        item {
            val readyCount = townActions.count { it.isReadyNow }
            val displayedActions = if (showReadyOnly) townActions.filter { it.isReadyNow } else townActions
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("town_actions_directory_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "What You Can Do in Town",
                                style = MaterialTheme.typography.titleMedium,
                                color = GuildGold
                            )
                            Text(
                                text = "$readyCount ready now • ${townActions.size} total town activities",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                        }
                        IconButton(
                            onClick = { directoryExpanded = !directoryExpanded },
                            modifier = Modifier.testTag("toggle_town_directory_button")
                        ) {
                            Icon(
                                imageVector = if (directoryExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (directoryExpanded) "Collapse town directory" else "Expand town directory",
                                tint = GuildGold
                            )
                        }
                    }

                    if (directoryExpanded) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !showReadyOnly,
                                onClick = { showReadyOnly = false },
                                label = { Text("All (${townActions.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GuildGold,
                                    selectedLabelColor = ObsidianBg
                                ),
                                modifier = Modifier.testTag("town_dir_filter_all")
                            )
                            FilterChip(
                                selected = showReadyOnly,
                                onClick = { showReadyOnly = true },
                                label = { Text("Ready Now ($readyCount)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldSage,
                                    selectedLabelColor = ObsidianBg
                                ),
                                modifier = Modifier.testTag("town_dir_filter_ready")
                            )
                        }

                        displayedActions.forEachIndexed { idx, action ->
                            if (idx > 0) {
                                HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.55f))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (action.isReadyNow) AetherCyan.copy(alpha = 0.16f) else ObsidianSurfaceHigh,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (action.isReadyNow) EmeraldSage.copy(alpha = 0.7f) else ObsidianOutline
                                    )
                                ) {
                                    Text(
                                        text = action.categoryTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (action.isReadyNow) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = action.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (action.isReadyNow) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = action.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { handleTownAction(action) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("town_action_${action.id}")
                                ) {
                                    Text(
                                        text = action.ctaLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (action.isReadyNow) GuildGold else AetherCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TownSubTab.entries.forEach { subTab ->
                    FilterChip(
                        selected = selectedSubTab == subTab,
                        onClick = { selectedSubTab = subTab },
                        label = { Text(subTab.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GuildGold,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.testTag("town_subtab_${subTab.name.lowercase()}")
                    )
                }
                OutlinedButton(
                    onClick = { showMechanicsTutorial = true },
                    border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.75f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_mechanics_tutorial_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "How to Play",
                        tint = AetherCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("How to Play", color = AetherCyan, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showTrilogyDialog = true },
                    border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.75f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_ff_trilogy_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Materia and Camp",
                        tint = EmeraldSage,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Materia & Camp", color = EmeraldSage, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showFamilyDialog = true },
                    border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.8f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_found_family_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Family Bonds",
                        tint = EmberCoral,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Family Bonds", color = EmberCoral, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { showSagaDialog = true },
                    border = BorderStroke(1.dp, activeSaga.theme.accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_procedural_saga_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Random Saga",
                        tint = activeSaga.theme.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Random Saga", color = activeSaga.theme.accent, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        worldMapInitialTab = WorldHubTab.WORLD_MAP
                        showWorldMapDialog = true
                    },
                    border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.85f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_world_map_mounts_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = "World Map and Mounts",
                        tint = AetherCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Map & Mounts", color = AetherCyan, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        bastionInitialTab = BastionDefenseTab.OVERVIEW
                        showBastionDialog = true
                    },
                    border = BorderStroke(
                        1.dp,
                        if (townDefenseState.surgeActive || townDefenseState.riftPressure >= 75) EmberCoral else GuildGold.copy(alpha = 0.85f)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_bastion_defense_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Bastion Defense",
                        tint = if (townDefenseState.surgeActive || townDefenseState.riftPressure >= 75) EmberCoral else GuildGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (townDefenseState.surgeActive) "Surge Alert!" else "Bastion Defense",
                        color = if (townDefenseState.surgeActive || townDefenseState.riftPressure >= 75) EmberCoral else GuildGold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        when (selectedSubTab) {
            TownSubTab.VILLAGERS -> {
                item(key = "town_bastion_banner") {
                    TownBastionBannerCard(
                        hero = hero,
                        defenseState = townDefenseState,
                        onOpenBastion = { tab ->
                            bastionInitialTab = tab
                            showBastionDialog = true
                        },
                        onLaunchRecommendedSurge = { tier ->
                            activeSurgeTier = tier
                        }
                    )
                }
                item(key = "world_map_mount_banner") {
                    WorldMapMountBannerCard(
                        mountState = mountState,
                        onOpenMapTab = {
                            worldMapInitialTab = WorldHubTab.WORLD_MAP
                            showWorldMapDialog = true
                        },
                        onOpenStablesOrRace = { tab ->
                            worldMapInitialTab = tab
                            showWorldMapDialog = true
                        }
                    )
                }
                item(key = "nomad_story_banner") {
                    NomadStoryBannerCard(
                        progress = storyProgress,
                        onOpenStoryline = { showStoryDialog = true },
                        onWatchIntroMovie = {
                            activeCutscene = CinematicCutsceneCatalog.forOpeningPrologue(hero.heroName)
                        }
                    )
                }
                item(key = "living_town_square_map") {
                    LivingTownSquareCard(
                        hero = hero,
                        dayPhase = dayPhase,
                        animationsEnabled = animationsEnabled,
                        onSpeakNpcVoice = { npc, line ->
                            onSpeakCustomVoice(
                                "town:${npc.id}",
                                npc.prebuiltVoiceName,
                                npc.actingDirection,
                                line
                            )
                        },
                        onCraftWorldItem = onWorldCraftOrBuy
                    )
                }
                items(GameWorldCatalog.villagers, key = { it.id }) { blueprint ->
                    val memory = villagers.firstOrNull { it.id == blueprint.id }
                    val affinity = memory?.affinity ?: 10L
                    val routine = blueprint.routineFor(dayPhase, effectiveTier)
                    val isMasterMerchant = blueprint.sellingPhases.isNotEmpty()
                    val isSellingNow = blueprint.isSellingIn(dayPhase)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = blueprint.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = "${blueprint.role} • $routine",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AetherCyan
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Affinity",
                                        tint = EmberCoral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$affinity",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmberCoral
                                    )
                                }
                            }

                            if (isMasterMerchant) {
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSellingNow) EmeraldSage else ObsidianOutline)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isSellingNow) "Selling Equipment Now" else blueprint.sellingScheduleLabel(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSellingNow) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isSellingNow) "OPEN" else "CLOSED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSellingNow) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            val stories = EndgameCatalog.storiesForVillager(blueprint.id)
                            val claimedStories = stories.count { endgameState.claimedStoryChapterIds.contains(it.id) }
                            val readyStory = stories.firstOrNull {
                                !endgameState.claimedStoryChapterIds.contains(it.id) && affinity >= it.requiredAffinity
                            }
                            if (stories.isNotEmpty()) {
                                Text(
                                    text = if (readyStory != null) {
                                        "Story Arc $claimedStories/${stories.size} • Ready: ${readyStory.title}!"
                                    } else {
                                        val next = stories.firstOrNull { !endgameState.claimedStoryChapterIds.contains(it.id) }
                                        if (next != null) {
                                            "Story Arc $claimedStories/${stories.size} • Next Act unlocks at ${next.requiredAffinity} Affinity"
                                        } else {
                                            "Story Arc Complete (${stories.size}/${stories.size} Acts)"
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (readyStory != null) EmeraldSage else AmethystArcane
                                )
                            }

                            Text(
                                text = memory?.lastDialogue?.ifBlank { blueprint.defaultGreeting } ?: blueprint.defaultGreeting,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (!memory?.lastChoiceSummary.isNullOrBlank()) {
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Remembers: ${memory.lastChoiceSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldSage,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                            ) {
                                if (isMasterMerchant) {
                                    OutlinedButton(
                                        onClick = { activeMasterShop = blueprint },
                                        modifier = Modifier.testTag("visit_master_shop_${blueprint.id}")
                                    ) {
                                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isSellingNow) "Buy Gear" else "Shop Hours")
                                    }
                                }
                                Button(
                                    onClick = { activeVillagerDialog = blueprint },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ObsidianSurfaceHigh,
                                        contentColor = GuildGold
                                    ),
                                    modifier = Modifier.testTag("talk_villager_${blueprint.id}")
                                ) {
                                    Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Converse")
                                }
                            }
                        }
                    }
                }
            }

            TownSubTab.PROFESSIONS -> {
                if (!lastMasterNarration.isNullOrBlank()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
                            border = BorderStroke(1.dp, AetherCyan)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Latest Master Insight", style = MaterialTheme.typography.labelMedium, color = AetherCyan)
                                Text(lastMasterNarration, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                items(ProfessionType.entries, key = { it.name }) { profession ->
                    val xp = GameWorldCatalog.professionXpFor(hero, profession)
                    val profRating = StageRatingCatalog.forProfessionXp(xp)
                    val levelProgress = StageRatingCatalog.professionProgressFraction(xp)
                    val xpIntoStep = StageRatingCatalog.professionXpIntoStep(xp)
                    val masterBlueprint = GameWorldCatalog.villagers.firstOrNull { it.profession == profession }
                    val isSellingNow = masterBlueprint?.isSellingIn(dayPhase) == true

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, Color(profRating.stage.colorHex).copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(profession.displayName, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                    Text(profession.specialty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StageRatingBadge(rating = profRating)
                            }

                            StageSubLevelMeter(
                                rating = profRating,
                                stepProgress = levelProgress,
                                progressDetail = "$xpIntoStep/${StageRatingCatalog.XP_PER_PROFESSION_STEP} XP"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { activeWatchMaster = profession },
                                    enabled = !aiBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("watch_master_${profession.name.lowercase()}")
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Watch ${profession.masterName.substringAfter(" ")}", maxLines = 1)
                                }

                                OutlinedButton(
                                    onClick = { onTrainWithTrainer(profession) },
                                    enabled = hero.gold >= 35L,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("train_trainer_${profession.name.lowercase()}")
                                ) {
                                    Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Trainer (35G)", maxLines = 1)
                                }
                            }

                            if (masterBlueprint != null) {
                                OutlinedButton(
                                    onClick = { activeMasterShop = masterBlueprint },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("prof_shop_${masterBlueprint.id}")
                                ) {
                                    Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isSellingNow) "Browse ${masterBlueprint.name}'s Equipment Shop (Open)"
                                        else "${masterBlueprint.name}'s Shop (${masterBlueprint.sellingScheduleLabel()})"
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Guild Workshop & Crafting",
                        style = MaterialTheme.typography.titleLarge,
                        color = GuildGold,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(GameWorldCatalog.craftRecipes, key = { it.id }) { recipe ->
                    val currentProfLevel = GameWorldCatalog.professionLevel(
                        GameWorldCatalog.professionXpFor(hero, recipe.profession)
                    )
                    val gearSlot = when (recipe.id) {
                        "forge_weapon" -> EquipmentSlot.WEAPON
                        "inscribe_charm" -> EquipmentSlot.CHARM
                        else -> null
                    }
                    val currentGearTier = when (gearSlot) {
                        EquipmentSlot.WEAPON -> hero.weaponTier
                        EquipmentSlot.CHARM -> hero.charmTier
                        null -> 0L
                    }
                    val isGearRecipe = gearSlot != null
                    val atQualityCap = isGearRecipe && GameWorldCatalog.isAtQualityCap(currentGearTier)
                    val atCeiling = isGearRecipe && GameWorldCatalog.isMaxEquipmentTier(currentGearTier)
                    val pendingQualityQuest = gearSlot?.let { GameWorldCatalog.breakthroughQuestFor(it, currentGearTier) }
                    val gearBlocked = atQualityCap || atCeiling
                    val meetsReq = currentProfLevel >= recipe.requiredProfLevel && hero.gold >= recipe.goldCost && !gearBlocked

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (atQualityCap) GuildGold else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(recipe.title, style = MaterialTheme.typography.titleSmall)
                                val reqStageLabel = GameWorldCatalog.professionReqLabel(recipe.requiredProfLevel)
                                Text(
                                    text = "${recipe.profession.displayName} $reqStageLabel • ${recipe.rewardSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSage
                                )
                                if (pendingQualityQuest != null) {
                                    Text(
                                        text = "Max ${pendingQualityQuest.fromQuality.displayName} reached — complete \"${pendingQualityQuest.title}\" for ${pendingQualityQuest.toQuality.displayName}!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GuildGold
                                    )
                                } else if (atCeiling) {
                                    Text(
                                        text = "Celestial Tier 10/10 ceiling reached!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onCraftRecipe(recipe) },
                                enabled = meetsReq,
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier.testTag("craft_${recipe.id}")
                            ) {
                                Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    when {
                                        atQualityCap -> "Quest"
                                        atCeiling -> "MAX"
                                        else -> "${recipe.goldCost}G"
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Late-Game Schools & Grandmasters (Quest Unlocks)",
                        style = MaterialTheme.typography.titleLarge,
                        color = AmethystArcane,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(GuildQuestCatalog.masterSchools, key = { it.id }) { school ->
                    val unlocked = GuildQuestCatalog.isSchoolUnlocked(hero, school)
                    val levelMet = hero.level >= school.minHeroLevel
                    val canTrain = unlocked && levelMet && hero.gold >= school.tuitionGoldCost
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (unlocked) AmethystArcane else ObsidianOutline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(school.schoolName, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text("${school.masterName} • ${school.specialty}", style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                                }
                                Icon(
                                    imageVector = if (unlocked) Icons.Rounded.School else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (unlocked) AmethystArcane else ObsidianOutline
                                )
                            }
                            Text(school.description, style = MaterialTheme.typography.bodySmall)
                            Text(school.statBonusSummary, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            Button(
                                onClick = { onTrainAtMasterSchool(school) },
                                enabled = canTrain,
                                colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("train_school_${school.id}")
                            ) {
                                Text(
                                    when {
                                        !unlocked -> "Complete ${school.requiredQuestsCompleted - completedQuestsCount} More Quest(s) to Unlock"
                                        !levelMet -> "Requires Hero Lv.${school.minHeroLevel} (Now Lv.${hero.level})"
                                        else -> "Study at School (${school.tuitionGoldCost}G)"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            TownSubTab.ACTIVE_QUESTS -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, GuildGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            !isGuildUnlocked -> "Guild Locked — Academy Student"
                                            isGuildMember -> "Adventurer's Guild Member"
                                            else -> "Not Yet a Guild Member"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = when {
                                            !isGuildUnlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                            isGuildMember -> EmeraldSage
                                            else -> GuildGold
                                        }
                                    )
                                    Text(
                                        text = when {
                                            !isGuildUnlocked -> "Complete the Academy tutorial banner above & graduate to unlock the Adventurer's Guild."
                                            isGuildMember -> "$completedQuestsCount Guild Quest(s) completed • Town & Dungeon contracts open"
                                            else -> "Visit the Guild or sign up for the Beginner Quest to join and unlock Town & Dungeon quests."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = when {
                                        !isGuildUnlocked -> Icons.Rounded.Lock
                                        isGuildMember -> Icons.Rounded.Verified
                                        else -> Icons.Rounded.Shield
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        !isGuildUnlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                        isGuildMember -> EmeraldSage
                                        else -> GuildGold
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (isGuildUnlocked) openGuildWithLoading() else onLockedGuildClick()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isGuildUnlocked) GuildGold else ObsidianSurfaceHigh,
                                        contentColor = if (isGuildUnlocked) ObsidianBg else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = if (!isGuildUnlocked) BorderStroke(1.dp, ObsidianOutline) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("active_quests_open_guild_button")
                                ) {
                                    Icon(
                                        if (isGuildUnlocked) Icons.Rounded.AssignmentTurnedIn else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isGuildUnlocked) "Guild Hall" else "Guild Locked")
                                }
                                if (isGuildUnlocked && !isGuildMember && !GuildQuestCatalog.isQuestActive(hero, beginnerQuest.id) && !GuildQuestCatalog.isQuestCompleted(hero, beginnerQuest.id)) {
                                    OutlinedButton(
                                        onClick = { onAcceptGuildQuest(beginnerQuest) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("quick_signup_beginner_button")
                                    ) {
                                        Text("Join Beginner Quest", maxLines = 1)
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onRefreshAiQuests,
                                enabled = !aiBusy,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("active_quests_roll_ai_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (aiBusy) "AI Scripting Randomized Quests..." else "AI Roll Randomized Quests & Town Event")
                            }
                        }
                    }
                }

                // Personal Lodgings Card (Unlocked via Quests)
                item {
                    val currentLodging = GuildQuestCatalog.highestUnlockedLodging(hero)
                    val nextLodging = GuildQuestCatalog.lodgings.firstOrNull { !GuildQuestCatalog.isLodgingUnlocked(hero, it) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (currentLodging != null) EmeraldSage else ObsidianOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentLodging?.name ?: "No Personal Lodgings Yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = currentLodging?.subtitle ?: "Complete 1 Guild Quest to secure Guild Initiate Bunkhouse",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                                Icon(
                                    imageVector = if (currentLodging != null) Icons.Rounded.Bed else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (currentLodging != null) EmeraldSage else ObsidianOutline
                                )
                            }
                            if (currentLodging != null) {
                                Text(currentLodging.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Passive Estate Bonus: +${currentLodging.hpBonus} HP, +${currentLodging.atkBonus} ATK, +${currentLodging.magBonus} MAG, +${currentLodging.defBonus} DEF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                Button(
                                    onClick = { onRestAtLodgings(currentLodging) },
                                    enabled = hero.gold >= currentLodging.goldRestCost,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("rest_lodging_button")
                                ) {
                                    Text(
                                        "Rest at Lodgings (${currentLodging.goldRestCost}G -> +${currentLodging.restApReward} AP, +${currentLodging.restElixirsReward} Elixir)"
                                    )
                                }
                            }
                            if (nextLodging != null) {
                                Text(
                                    text = "Next Upgrade: ${nextLodging.name} (${completedQuestsCount}/${nextLodging.requiredQuestsCompleted} Quests)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystArcane
                                )
                            }
                        }
                    }
                }

                val qualityBreakthroughQuests = GameWorldCatalog.activeBreakthroughQuests(hero)
                if (qualityBreakthroughQuests.isNotEmpty()) {
                    item {
                        Text(
                            text = "Equipment Quality Quests (${qualityBreakthroughQuests.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = GuildGold
                        )
                    }
                    items(qualityBreakthroughQuests, key = { it.id }) { qQuest ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.5.dp, GuildGold)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(qQuest.title, style = MaterialTheme.typography.titleSmall, color = GuildGold, modifier = Modifier.weight(1f))
                                    Text(
                                        text = "${qQuest.fromQuality.displayName} -> ${qQuest.toQuality.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
                                Text("${qQuest.giver}: ${qQuest.description}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Rewards: Ascends ${qQuest.slot.label} to ${qQuest.toQuality.displayName} Tier 1/10 • +${qQuest.rewardGold}G • +${qQuest.rewardXp} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                Button(
                                    onClick = { onStartQualityQuest(qQuest) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("town_launch_${qQuest.id}")
                                ) {
                                    Text("Start Breakthrough Trial -> ${qQuest.toQuality.displayName}")
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Active Quests (${activeQuests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AetherCyan
                    )
                }

                if (activeQuests.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianOutline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("No Active Quests Accepted", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                Text(
                                    text = "Open the Adventurer's Guild above to sign up for the Beginner Quest, AI randomized town mini-games, troublemaker patrols, or dungeon contracts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(activeQuests, key = { it.id }) { quest ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, AetherCyan)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(quest.title, style = MaterialTheme.typography.titleSmall, color = GuildGold, modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (quest.isAiGenerated) "AI • ${quest.category.label}" else quest.category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (quest.isAiGenerated) AmethystArcane else AetherCyan
                                    )
                                }
                                Text("${quest.giver}: ${quest.description}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Rewards: +${quest.rewardGold}G • +${quest.rewardAp} AP • +${quest.rewardXp} XP" +
                                        if (quest.rewardSphereSummary.isNotBlank()) " • ${quest.rewardSphereSummary}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                Button(
                                    onClick = { launchQuest(quest) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("run_active_quest_${quest.id}")
                                ) {
                                    Text(questActionButtonLabel(quest, hero))
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Town & Around-Town Events (AI & Milestone)",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldSage,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                val combinedEvents = (dynamicEvents + GuildQuestCatalog.townEvents).distinctBy { it.id }
                items(combinedEvents, key = { it.id }) { event ->
                    val unlocked = GuildQuestCatalog.isTownEventUnlocked(hero, event)
                    val claimed = GuildQuestCatalog.isTownEventClaimed(hero, event.id)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (claimed) EmeraldSage else if (event.isAiGenerated) AmethystArcane else if (unlocked) GuildGold else ObsidianOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(event.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text("${event.subtitle} • ${event.locationLabel}", style = MaterialTheme.typography.labelSmall, color = if (event.isAiGenerated) AmethystArcane else AetherCyan)
                                }
                                Icon(
                                    imageVector = when {
                                        claimed -> Icons.Rounded.CheckCircle
                                        unlocked -> Icons.Rounded.Celebration
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (claimed) EmeraldSage else if (unlocked) GuildGold else AmethystArcane
                                )
                            }
                            Text(event.description, style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { onTriggerTownEvent(event) },
                                enabled = unlocked && !claimed,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("town_event_${event.id}")
                            ) {
                                Text(
                                    when {
                                        claimed -> "Event Celebrated"
                                        unlocked -> "Attend Event (+${event.rewardGold}G, +${event.rewardAp} AP)"
                                        else -> "Complete ${event.requiredQuestsCompleted - completedQuestsCount} More Quest(s) to Unlock"
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Recent Adventure Log",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmethystArcane,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (journal.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = ObsidianSurface)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = GuildGold)
                                Text(
                                    "Your guild deeds, town events, and battle victories will appear here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(journal.take(10), key = { it.id }) { entry ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianOutline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text(entry.category, style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                                }
                                Text(entry.narration, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    activeVillagerDialog?.let { blueprint ->
        val memory = villagers.firstOrNull { it.id == blueprint.id }
        VillagerChatDialog(
            blueprint = blueprint,
            memory = memory,
            routine = blueprint.routineFor(dayPhase, effectiveTier),
            isSellingNow = blueprint.isSellingIn(dayPhase),
            aiBusy = aiBusy,
            claimedStoryIds = endgameState.claimedStoryChapterIds,
            onDismiss = { activeVillagerDialog = null },
            onOpenShop = {
                activeVillagerDialog = null
                activeMasterShop = blueprint
            },
            onClaimStoryChapter = { chapter -> onClaimStoryChapter(blueprint, memory, chapter) },
            onSend = { msg -> onTalkToVillager(blueprint, memory, msg) }
        )
    }

    activeMasterShop?.let { master ->
        MasterShopDialog(
            master = master,
            hero = hero,
            activeCreature = activeCreature,
            dayPhase = dayPhase,
            townTier = effectiveTier,
            onDismiss = { activeMasterShop = null },
            onBuyItem = { item -> onBuyFromMaster(item, master.name) }
        )
    }

    activeWatchMaster?.let { profession ->
        MasterMiniGameDialog(
            profession = profession,
            heroLevel = hero.level.toInt(),
            isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.MINI_GAME),
            onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.MINI_GAME) },
            onDismiss = { activeWatchMaster = null },
            onComplete = { result ->
                activeWatchMaster = null
                onCompleteWatchMaster(result)
            }
        )
    }

    if (showGuildLoading) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            CharacterLoadingOverlay(
                context = LoadingTransitionContext.OPENING_GUILD,
                durationMillis = 1050,
                animationsEnabled = animationsEnabled,
                onSpeakQuip = { speakerId, line ->
                    if (speakerId != null) {
                        onSpeakGuildLine(speakerId, line, false)
                    }
                },
                onFinished = {
                    showGuildLoading = false
                    showGuildHall = true
                }
            )
        }
    }

    if (showGuildHall) {
        GuildHallDialog(
            hero = hero,
            creatures = creatures,
            dynamicQuests = dynamicQuests,
            aiBusy = aiBusy,
            endgameState = endgameState,
            isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.GUILD),
            animationsEnabled = animationsEnabled,
            lastGuildSpeech = lastGuildSpeech,
            activeSpeakerId = activeGuildSpeakerId,
            isGuildVoiceSpeaking = isGuildVoiceSpeaking,
            isGuildVoiceMuted = isGuildVoiceMuted,
            onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.GUILD) },
            onSpeakGuildLine = onSpeakGuildLine,
            onToggleGuildVoiceMute = onToggleGuildVoiceMute,
            onClaimGuildSummon = onClaimGuildSummon,
            onDismiss = { showGuildHall = false },
            onRefreshAiQuests = onRefreshAiQuests,
            onAcceptQuest = { quest ->
                onAcceptGuildQuest(quest)
                selectedSubTab = TownSubTab.ACTIVE_QUESTS
            },
            onLaunchQuestAction = { quest ->
                launchQuest(quest)
            },
            onStartQualityQuest = onStartQualityQuest,
            onStartBeginnerCombatTest = onStartBeginnerCombatTest
        )
    }

    activeMiniGameQuest?.let { quest ->
        when (quest.category) {
            QuestCategory.BEGINNER_TRIAL, QuestCategory.TOWN_MATCH -> {
                MatchingItemsMiniGameDialog(
                    quest = quest,
                    heroLevel = hero.level.toInt(),
                    isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.MINI_GAME),
                    onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.MINI_GAME) },
                    onDismiss = { activeMiniGameQuest = null },
                    onCompleteQuest = { bonusGold, bonusAp ->
                        activeMiniGameQuest = null
                        onCompleteGuildQuest(quest, bonusGold, bonusAp)
                    }
                )
            }
            QuestCategory.TOWN_HIDDEN_OBJECTS -> {
                HiddenObjectsMiniGameDialog(
                    quest = quest,
                    heroLevel = hero.level.toInt(),
                    isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.MINI_GAME),
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = lowGraphicsMode,
                    onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.MINI_GAME) },
                    onDismiss = { activeMiniGameQuest = null },
                    onCompleteQuest = { bonusGold, bonusAp ->
                        activeMiniGameQuest = null
                        onCompleteGuildQuest(quest, bonusGold, bonusAp)
                    }
                )
            }
            else -> activeMiniGameQuest = null
        }
    }

    if (showMechanicsTutorial) {
        GameMechanicsTutorialDialog(
            onDismiss = { showMechanicsTutorial = false }
        )
    }

    if (showStoryDialog) {
        NomadStoryDialog(
            hero = hero,
            progress = storyProgress,
            onDismiss = { showStoryDialog = false },
            onSelectTown = onSelectStoryTown,
            onCompleteChapter = onCompleteStoryChapter,
            onStartBossBattle = onStartStoryBossBattle,
            onSpeakVillainLine = { villain, line ->
                onSpeakCustomVoice(
                    "villain:${villain.id}",
                    villain.prebuiltVoiceName,
                    villain.actingDirection,
                    line
                )
            },
            onWatchScene = { chapter, villain ->
                activeCutscene = CinematicCutsceneCatalog.forNomadChapter(chapter, villain)
            }
        )
    }

    if (showTrilogyDialog) {
        FfTrilogyLoadoutDialog(
            userId = hero.userId,
            onDismiss = { showTrilogyDialog = false }
        )
    }

    if (showFamilyDialog) {
        FoundFamilyBondDialog(
            userId = hero.userId,
            onDismiss = { showFamilyDialog = false },
            onSpeakNpcVoice = { npc, line ->
                onSpeakCustomVoice(
                    "town:${npc.id}",
                    npc.prebuiltVoiceName,
                    npc.actingDirection,
                    line
                )
            },
            onApplyChoiceReward = onFoundFamilyReward,
            onWatchHeartScene = { event, leadNpc ->
                activeCutscene = CinematicCutsceneCatalog.forFamilyEvent(event, leadNpc)
            }
        )
    }

    if (showSagaDialog) {
        ProceduralSagaDialog(
            hero = hero,
            saga = activeSaga,
            progress = sagaProgress,
            onDismiss = { showSagaDialog = false },
            onCultivateQi = onCultivateQi,
            onSelectTownIndex = onSelectSagaTownIndex,
            onCompleteChapter = onCompleteSagaChapter,
            onStartBossBattle = onStartSagaBossBattle,
            onStartNewRandomSaga = onStartNewRandomSaga,
            onSpeakVillain = { villain, line ->
                onSpeakCustomVoice(
                    "saga:${villain.id}",
                    villain.baseVoiceActorName,
                    villain.actingDirection,
                    line
                )
            },
            onWatchScene = { chapter, villain ->
                activeCutscene = CinematicCutsceneCatalog.forSagaChapter(activeSaga, chapter, villain)
            }
        )
    }

    if (showWorldMapDialog) {
        WorldMapAndMountsDialog(
            hero = hero,
            mountState = mountState,
            storyProgress = storyProgress,
            initialTab = worldMapInitialTab,
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = lowGraphicsMode,
            onDismiss = { showWorldMapDialog = false },
            onFastTravel = onFastTravelMapNode,
            onSelectOrUnlockMount = onSelectOrUnlockMount,
            onUpgradeMountStat = onUpgradeMountStat,
            onBuyOrEquipGear = onBuyOrEquipMountGear,
            onLaunchCup = { cup ->
                activeMountRace = MountRaceLaunchConfig(
                    raceId = cup.id,
                    title = cup.name,
                    subtitle = cup.rankLabel,
                    isCup = true,
                    themeHex = cup.trackThemeHex,
                    distanceMeters = cup.distanceMeters,
                    hazardDensity = 0.38f,
                    boostDensity = 0.45f,
                    rewardGold = cup.rewardGoldFirst,
                    rewardAp = cup.rewardApFirst,
                    rewardMountXp = cup.rewardMountXp,
                    rewardProfXp = cup.rewardProfXp,
                    bonusGearId = cup.bonusGearUnlockId,
                    rivals = cup.rivals
                )
            },
            onLaunchEvent = { evt ->
                activeMountRace = MountRaceLaunchConfig(
                    raceId = evt.id,
                    title = evt.name,
                    subtitle = evt.scheduleTag,
                    isCup = false,
                    themeHex = evt.accentHex,
                    distanceMeters = evt.distanceMeters,
                    hazardDensity = evt.hazardDensity,
                    boostDensity = evt.boostPadDensity,
                    rewardGold = evt.rewardGold,
                    rewardAp = 30L,
                    rewardMountXp = evt.rewardMountXp,
                    rewardProfXp = evt.rewardProfXp,
                    bonusGearId = null,
                    rivals = evt.rivals
                )
            },
            onMarkTutorialDone = onMarkMountTutorialDone
        )
    }

    activeMountRace?.let { raceConfig ->
        MountRaceMiniGameDialog(
            config = raceConfig,
            mountStats = mountState.activeMountStats(),
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = lowGraphicsMode,
            onDismiss = { activeMountRace = null },
            onRaceFinished = { placement, elapsedMs ->
                onPlaySfx(SoundEffectKind.REWARD)
                onCompleteMountRace(
                    raceConfig.raceId,
                    raceConfig.title,
                    raceConfig.isCup,
                    placement,
                    elapsedMs,
                    raceConfig.rewardGold,
                    raceConfig.rewardAp,
                    raceConfig.rewardMountXp,
                    raceConfig.rewardProfXp,
                    raceConfig.bonusGearId
                )
            }
        )
    }

    if (showBastionDialog) {
        TownBastionDefenseDialog(
            hero = hero,
            defenseState = townDefenseState,
            aiBusy = aiBusy,
            initialTab = bastionInitialTab,
            onDismiss = { showBastionDialog = false },
            onUpgradeWall = onUpgradeTownWall,
            onRepairWall = onRepairTownWall,
            onUpgradeTower = onBuildOrUpgradeTower,
            onChangeTowerKind = onSetTowerKind,
            onSelectFormation = onSetGuardFormation,
            onTrainGuards = onTrainWithGuards,
            onSparCaptainThorne = {
                showBastionDialog = false
                onSparCaptainThorne()
            },
            onSelectNationalDefenceStance = onSelectNationalDefenceStance,
            onRefreshAiCommand = onRefreshAiBastionCommand,
            onDelegateSurgeToNpc = onDelegateSurgeToNpc,
            onLeadRescueQuest = { qid ->
                showBastionDialog = false
                onLeadNpcRescueQuest(qid)
            },
            onDispatchNpcRescue = onDispatchNpcRescueWing,
            onStartWaveDefense = { tier ->
                showBastionDialog = false
                activeSurgeTier = tier
            },
            onStartOverlordDuel = { tier ->
                showBastionDialog = false
                onStartSurgeOverlordDuel(tier)
            },
            onMarkTutorialDone = onMarkBastionTutorialDone
        )
    }

    activeSurgeTier?.let { surgeTier ->
        TownSurgeDefenseBattleDialog(
            hero = hero,
            defenseState = townDefenseState,
            surgeTier = surgeTier,
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = lowGraphicsMode,
            onSelectFormation = onSetGuardFormation,
            onPlaySfx = onPlaySfx,
            onCompleteSurge = { victory, wallHpRemaining, totalKills ->
                activeSurgeTier = null
                onCompleteSurgeDefense(surgeTier, victory, wallHpRemaining, totalKills)
            },
            onDismiss = { activeSurgeTier = null }
        )
    }

    activeCutscene?.let { cutscene ->
        CinematicCutscenePlayer(
            cutscene = cutscene,
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = lowGraphicsMode,
            onPlaySfx = onPlaySfx,
            onShiftMusicZone = onShiftMusicZone,
            onSpeakVoiceCue = onSpeakCustomVoice,
            onStopVoice = onStopCustomVoice,
            onDismiss = {
                activeCutscene = null
                onShiftMusicZone(AmbientMusicZone.TOWN)
            }
        )
    }
}

@Composable
private fun MasterShopDialog(
    master: VillagerBlueprint,
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    dayPhase: TownDayPhase,
    townTier: Int,
    onDismiss: () -> Unit,
    onBuyItem: (MasterShopItem) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val isSellingNow = master.isSellingIn(dayPhase)
    val wares = GameWorldCatalog.shopItemsForMaster(master.id, townTier)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, if (isSellingNow) GuildGold else ObsidianOutline),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${master.name}'s Wares", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                        Text(
                            text = "Your Gold: ${hero.gold}G • ${dayPhase.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AetherCyan
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close shop")
                    }
                }

                if (!isSellingNow) {
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmberCoral)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${master.name} is not vending right now.", style = MaterialTheme.typography.titleSmall, color = EmberCoral)
                            Text(
                                text = "${master.sellingScheduleLabel()}. Use Pass Time in Town to visit when their stall is open.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    wares.forEach { item ->
                        val affordable = hero.gold >= item.goldCost
                        val needsCompanion = item.effect == com.example.model.MasterShopEffect.UPGRADE_COMPANION_GEAR && activeCreature == null
                        val isWeaponItem = item.effect == com.example.model.MasterShopEffect.UPGRADE_WEAPON
                        val isCharmItem = item.effect == com.example.model.MasterShopEffect.UPGRADE_CHARM
                        val currentGearTier = when {
                            isWeaponItem -> hero.weaponTier
                            isCharmItem -> hero.charmTier
                            else -> 0L
                        }
                        val gearMaxed = (isWeaponItem || isCharmItem) && GameWorldCatalog.isMaxEquipmentTier(currentGearTier)
                        val qualityQuestPending = when {
                            isWeaponItem -> GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
                            isCharmItem -> GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)
                            else -> null
                        }
                        val canBuy = affordable && !needsCompanion && !gearMaxed && qualityQuestPending == null

                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (qualityQuestPending != null) GuildGold else ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(item.categoryLabel, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                    Text(item.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (qualityQuestPending != null) {
                                        Text(
                                            text = "Quality cap (${qualityQuestPending.fromQuality.displayName} 10/10) — complete \"${qualityQuestPending.title}\" to unlock ${qualityQuestPending.toQuality.displayName}.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GuildGold
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { onBuyItem(item) },
                                    enabled = canBuy,
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier.testTag("buy_master_item_${item.id}")
                                ) {
                                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        when {
                                            qualityQuestPending != null -> "QUEST"
                                            gearMaxed -> "MAX"
                                            else -> "${item.goldCost}G"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VillagerChatDialog(
    blueprint: VillagerBlueprint,
    memory: VillagerMemory?,
    routine: String,
    isSellingNow: Boolean,
    aiBusy: Boolean,
    claimedStoryIds: Set<String> = emptySet(),
    onDismiss: () -> Unit,
    onOpenShop: () -> Unit,
    onClaimStoryChapter: (VillagerStoryChapter) -> Unit = {},
    onSend: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    var input by remember { mutableStateOf("") }
    val affinity = memory?.affinity ?: 10L
    val stories = EndgameCatalog.storiesForVillager(blueprint.id)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, GuildGold),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(blueprint.name, style = MaterialTheme.typography.titleLarge, color = GuildGold)
                        Text("$routine • Affinity $affinity", style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
                    }
                }

                if (blueprint.sellingPhases.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onOpenShop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dialog_open_master_shop")
                    ) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSellingNow) "Browse Equipment for Sale (Open)" else "Check Shop Hours")
                    }
                }

                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = memory?.lastDialogue?.ifBlank { blueprint.defaultGreeting } ?: blueprint.defaultGreeting,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                if (stories.isNotEmpty()) {
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmethystArcane.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Personal Story Arc (3 Acts)", style = MaterialTheme.typography.titleSmall, color = AmethystArcane)
                            stories.forEach { chapter ->
                                val claimed = claimedStoryIds.contains(chapter.id)
                                val unlocked = affinity >= chapter.requiredAffinity
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (claimed) EmeraldSage else if (unlocked) GuildGold else ObsidianOutline)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(chapter.title, style = MaterialTheme.typography.labelLarge, color = GuildGold, modifier = Modifier.weight(1f))
                                            Icon(
                                                imageVector = if (claimed) Icons.Rounded.CheckCircle else if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (claimed) EmeraldSage else if (unlocked) GuildGold else ObsidianOutline,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (claimed || unlocked) {
                                            Text(chapter.storyBeat, style = MaterialTheme.typography.bodySmall)
                                        } else {
                                            Text(
                                                text = "Raise Affinity to ${chapter.requiredAffinity} with ${blueprint.name} to unlock Act ${chapter.actNumber}.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!claimed && unlocked) {
                                            Button(
                                                onClick = { onClaimStoryChapter(chapter) },
                                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("claim_story_${chapter.id}")
                                            ) {
                                                Text("Complete Act ${chapter.actNumber} (+${chapter.rewardGold}G, +${chapter.rewardAp} AP)")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = memory?.memoryNotes?.isNotEmpty() == true) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Shared Memories:", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                        memory?.memoryNotes?.takeLast(3)?.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                val quickChoices = listOf(
                    "Offer to help with their current task",
                    "Ask for town rumors & dungeon tips",
                    "Share a warm guild story"
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickChoices.forEach { choice ->
                        AssistChip(
                            onClick = { if (!aiBusy) onSend(choice) },
                            label = { Text(choice, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 160) input = it },
                    label = { Text("Speak to ${blueprint.name}") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("villager_chat_input")
                )

                Button(
                    onClick = {
                        val msg = input.trim()
                        if (msg.isNotEmpty()) {
                            input = ""
                            onSend(msg)
                        }
                    },
                    enabled = !aiBusy && input.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("villager_send_button")
                ) {
                    if (aiBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianBg, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Speak with ${blueprint.name}")
                    }
                }
            }
        }
    }
}
