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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.CraftRecipe
import com.example.model.GameWorldCatalog
import com.example.model.HeroProfile
import com.example.model.ProfessionType
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.math.abs

private enum class TownSubTab(val label: String) {
    VILLAGERS("Cozy Town"),
    PROFESSIONS("Professions & Forge"),
    CHRONICLE("GM Chronicle")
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
    onAdvanceDayPhase: () -> Unit,
    onTalkToVillager: (VillagerBlueprint, VillagerMemory?, String) -> Unit,
    onCompleteWatchMaster: (ProfessionType, Int) -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit
) {
    var selectedSubTab by remember { mutableStateOf(TownSubTab.VILLAGERS) }
    var activeVillagerDialog by remember { mutableStateOf<VillagerBlueprint?>(null) }
    var activeWatchMaster by remember { mutableStateOf<ProfessionType?>(null) }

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
                                horizontalArrangement = Arrangement.End
                            ) {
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
                                Column {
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                    Spacer(Modifier.width(6.dp))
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
                                    Spacer(Modifier.width(6.dp))
                                    Text("Trainer (35G)", maxLines = 1)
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
            }

            TownSubTab.CHRONICLE -> {
                if (journal.isEmpty()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = ObsidianSurface)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.HistoryEdu, contentDescription = null, tint = GuildGold, modifier = Modifier.size(32.dp))
                                Text("Your Chronicle Awaits", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Converse with villagers, watch masters, clear dungeons, and duel rivals to record entries.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(journal, key = { it.id }) { entry ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(1.dp, ObsidianOutline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(entry.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text(entry.category, style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                                }
                                Text(entry.narration, style = MaterialTheme.typography.bodyMedium)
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
            aiBusy = aiBusy,
            onDismiss = { activeVillagerDialog = null },
            onSend = { msg -> onTalkToVillager(blueprint, memory, msg) }
        )
    }

    activeWatchMaster?.let { profession ->
        WatchMasterDialog(
            profession = profession,
            onDismiss = { activeWatchMaster = null },
            onComplete = { hits ->
                activeWatchMaster = null
                onCompleteWatchMaster(profession, hits)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VillagerChatDialog(
    blueprint: VillagerBlueprint,
    memory: VillagerMemory?,
    routine: String,
    aiBusy: Boolean,
    onDismiss: () -> Unit,
    onSend: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    var input by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, GuildGold),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(blueprint.name, style = MaterialTheme.typography.titleLarge, color = GuildGold)
                        Text(routine, style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close dialog")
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

@Composable
private fun WatchMasterDialog(
    profession: ProfessionType,
    onDismiss: () -> Unit,
    onComplete: (Int) -> Unit
) {
    BackHandler(onBack = onDismiss)
    var round by remember { mutableIntStateOf(1) }
    var hits by remember { mutableIntStateOf(0) }

    val transition = rememberInfiniteTransition(label = "master_focus")
    val cursor by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250),
            repeatMode = RepeatMode.Reverse
        ),
        label = "focus_cursor"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, AetherCyan),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Watching ${profession.masterName}", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                Text(
                    "Observe the Master's craft rhythm ($round / 3). Tap 'Observe Technique' when the cyan spark enters the golden center!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    drawRect(color = ObsidianSurfaceHigh)
                    val zoneStart = size.width * 0.38f
                    val zoneWidth = size.width * 0.24f
                    drawRect(
                        color = GuildGold.copy(alpha = 0.38f),
                        topLeft = Offset(zoneStart, 0f),
                        size = Size(zoneWidth, size.height)
                    )
                    val cx = cursor * size.width
                    drawCircle(
                        color = AetherCyan,
                        radius = 12.dp.toPx(),
                        center = Offset(cx, size.height / 2f)
                    )
                }

                Text("Focused Insights: $hits / 3", style = MaterialTheme.typography.labelMedium, color = EmeraldSage)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val inZone = abs(cursor - 0.5f) <= 0.14f
                            val nextHits = if (inZone) hits + 1 else hits
                            if (round >= 3) {
                                onComplete(nextHits.coerceAtLeast(1))
                            } else {
                                hits = nextHits
                                round++
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("observe_technique_button")
                    ) {
                        Text("Observe")
                    }
                }
            }
        }
    }
}
