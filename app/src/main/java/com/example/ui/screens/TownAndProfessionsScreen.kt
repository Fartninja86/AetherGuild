package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import com.example.R
import com.example.audio.AmbientAudioState
import com.example.audio.AmbientMusicZone
import com.example.data.EndgameProgressionState
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.CraftRecipe
import com.example.model.EndgameCatalog
import com.example.model.GameWorldCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.HeroProfile
import com.example.model.LodgingTierTemplate
import com.example.model.MasterSchoolTemplate
import com.example.model.MasterShopItem
import com.example.model.ProfessionType
import com.example.model.QuestCategory
import com.example.model.TownDayPhase
import com.example.model.TownEventTemplate
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.model.VillagerStoryChapter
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
    aiBusy: Boolean,
    lastMasterNarration: String?,
    dynamicQuests: List<GuildQuestTemplate>,
    dynamicEvents: List<TownEventTemplate>,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    audioState: AmbientAudioState = AmbientAudioState(),
    onToggleZoneMute: (AmbientMusicZone) -> Unit = {},
    onActiveOverlayZoneChange: (inGuildHall: Boolean, inMiniGame: Boolean) -> Unit = { _, _ -> },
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
    onTrainAtMasterSchool: (MasterSchoolTemplate) -> Unit
) {
    var selectedSubTab by remember { mutableStateOf(TownSubTab.VILLAGERS) }
    var activeVillagerDialog by remember { mutableStateOf<VillagerBlueprint?>(null) }
    var activeMasterShop by remember { mutableStateOf<VillagerBlueprint?>(null) }
    var activeWatchMaster by remember { mutableStateOf<ProfessionType?>(null) }
    var showGuildHall by remember { mutableStateOf(false) }
    var activeMiniGameQuest by remember { mutableStateOf<GuildQuestTemplate?>(null) }

    val inMiniGameNow = activeWatchMaster != null || activeMiniGameQuest != null
    LaunchedEffect(showGuildHall, inMiniGameNow) {
        onActiveOverlayZoneChange(showGuildHall, inMiniGameNow)
    }

    val isGuildMember = GuildQuestCatalog.isGuildMember(hero)
    val activeQuests = GuildQuestCatalog.activeQuests(hero, dynamicQuests)
    val completedQuestsCount = GuildQuestCatalog.completedQuestCount(hero)
    val guildRank = EndgameCatalog.computeGuildRank(
        hero = hero,
        claimedAchievementsCount = endgameState.claimedAchievementIds.size,
        claimedStoriesCount = endgameState.claimedStoryChapterIds.size
    )
    val beginnerQuest = GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }

    fun launchQuest(quest: GuildQuestTemplate) {
        when (quest.category) {
            QuestCategory.BEGINNER_TRIAL, QuestCategory.TOWN_MATCH, QuestCategory.TOWN_HIDDEN_OBJECTS -> {
                activeMiniGameQuest = quest
            }
            QuestCategory.TOWN_PATROL_COMBAT -> onStartTownQuestCombat(quest)
            QuestCategory.DUNGEON_EXPEDITION -> onOpenDungeonTab()
        }
    }

    val dayPhase = hero.dayPhaseEnum()
    val effectiveTier = GameWorldCatalog.computeTownTier(hero, villagers).coerceAtLeast(hero.townTier.toInt())
    val townInfo = GameWorldCatalog.townTiers.firstOrNull { it.tier == effectiveTier } ?: GameWorldCatalog.townTiers.first()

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
                        onClick = { showGuildHall = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isGuildMember) ObsidianSurfaceHigh else GuildGold,
                            contentColor = if (isGuildMember) GuildGold else ObsidianBg
                        ),
                        border = if (isGuildMember) BorderStroke(1.dp, GuildGold) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("visit_guild_button")
                    ) {
                        Icon(
                            imageVector = if (isGuildMember) Icons.Rounded.Verified else Icons.Rounded.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isGuildMember) {
                                "Guild: ${guildRank.title} (${activeQuests.size} Active • $completedQuestsCount Done)"
                            } else {
                                "Go to Adventurer's Guild (Sign Up for Beginner Quest)"
                            }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
            }
        }

        when (selectedSubTab) {
            TownSubTab.VILLAGERS -> {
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
                                        text = "Remembers: ${memory?.lastChoiceSummary}",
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
                    val profLevel = GameWorldCatalog.professionLevel(xp)
                    val levelProgress = (xp % 40L).toFloat() / 40f
                    val masterBlueprint = GameWorldCatalog.villagers.firstOrNull { it.profession == profession }
                    val isSellingNow = masterBlueprint?.isSellingIn(dayPhase) == true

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
                                    Text(profession.displayName, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                    Text(profession.specialty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Lv.$profLevel", style = MaterialTheme.typography.labelLarge, color = AetherCyan)
                            }

                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = AetherCyan,
                                trackColor = ObsidianSurfaceHigh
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
                    val meetsReq = currentProfLevel >= recipe.requiredProfLevel && hero.gold >= recipe.goldCost

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recipe.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${recipe.profession.displayName} Lv.${recipe.requiredProfLevel} • ${recipe.rewardSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSage
                                )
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
                                Text("${recipe.goldCost}G")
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
                                        text = if (isGuildMember) "Adventurer's Guild Member" else "Not Yet a Guild Member",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isGuildMember) EmeraldSage else GuildGold
                                    )
                                    Text(
                                        text = if (isGuildMember) {
                                            "$completedQuestsCount Guild Quest(s) completed • Town & Dungeon contracts open"
                                        } else {
                                            "Visit the Guild or sign up for the Beginner Quest to join and unlock Town & Dungeon quests."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (isGuildMember) Icons.Rounded.Verified else Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = if (isGuildMember) EmeraldSage else GuildGold
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showGuildHall = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("active_quests_open_guild_button")
                                ) {
                                    Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Guild Hall")
                                }
                                if (!isGuildMember && !GuildQuestCatalog.isQuestActive(hero, beginnerQuest.id) && !GuildQuestCatalog.isQuestCompleted(hero, beginnerQuest.id)) {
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
                                    Text(questActionButtonLabel(quest))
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

    if (showGuildHall) {
        GuildHallDialog(
            hero = hero,
            dynamicQuests = dynamicQuests,
            aiBusy = aiBusy,
            endgameState = endgameState,
            isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.GUILD),
            onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.GUILD) },
            onDismiss = { showGuildHall = false },
            onRefreshAiQuests = onRefreshAiQuests,
            onAcceptQuest = { quest ->
                onAcceptGuildQuest(quest)
                selectedSubTab = TownSubTab.ACTIVE_QUESTS
            },
            onLaunchQuestAction = { quest ->
                launchQuest(quest)
            }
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
                        val maxWeapon = item.effect == com.example.model.MasterShopEffect.UPGRADE_WEAPON && hero.weaponTier >= 10L
                        val maxCharm = item.effect == com.example.model.MasterShopEffect.UPGRADE_CHARM && hero.charmTier >= 10L
                        val canBuy = affordable && !needsCompanion && !maxWeapon && !maxCharm

                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ObsidianOutline),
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
                                    Text(if (maxWeapon || maxCharm) "MAX" else "${item.goldCost}G")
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
