package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HeroProfile
import com.example.model.NomadStoryCatalog
import com.example.model.NomadStoryProgress
import com.example.model.StoryChapter
import com.example.model.StoryTownId
import com.example.model.StoryVillainProfile
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

/**
 * Compact live banner shown inside Town so players always see their current settlement,
 * how strong the town has grown, and the next Nomad Story chapter or plot twist.
 */
@Composable
fun NomadStoryBannerCard(
    progress: NomadStoryProgress,
    onOpenStoryline: () -> Unit,
    onWatchIntroMovie: (() -> Unit)? = null
) {
    val activeTown = remember(progress.currentTownId) {
        NomadStoryCatalog.townSpec(progress.currentTownId)
    }
    val prosperity = progress.prosperityOf(progress.currentTownId)
    val stageLabel = activeTown.stageLabelFor(prosperity)
    val stageNum = activeTown.stageNumberFor(prosperity)
    val nextChapter = progress.nextUncompletedChapter()

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.5.dp, activeTown.accent.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nomad_story_banner_card")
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = GuildGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "The Nomad's Reckoning",
                            style = MaterialTheme.typography.titleSmall,
                            color = GuildGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${activeTown.name} • Lv.$stageNum $stageLabel ($prosperity%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = activeTown.accent
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onWatchIntroMovie != null) {
                        OutlinedButton(
                            onClick = onWatchIntroMovie,
                            border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.8f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("watch_intro_movie_button")
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = "Watch opening movie", tint = AetherCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Movie", color = AetherCyan, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Button(
                        onClick = onOpenStoryline,
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("open_nomad_story_button")
                    ) {
                        Text(if (progress.isCampaignComplete) "Chronicle" else "Storyline", fontWeight = FontWeight.Bold)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { prosperity / 100f },
                color = activeTown.accent,
                trackColor = ObsidianSurfaceHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Text(
                text = if (nextChapter != null) {
                    "Current Lead: Ch.${nextChapter.chapterNumber} • ${nextChapter.title}"
                } else {
                    "Campaign Complete! All 3 settlements liberated from Lord Julian Vire (${progress.completedChapterIds.size}/${NomadStoryCatalog.chapters.size})."
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (nextChapter?.isPlotTwist == true) EmberCoral else AetherCyan
            )
        }
    }
}

private enum class StoryDialogTab(val label: String) {
    CHAPTERS("Story Arc"),
    VILLAINS("Villains (4)")
}

/**
 * Full Interactive Storyline, World Travel Map (Oakhaven → Cinderwatch → Aurelia Capital),
 * Plot Twist Choice Reader, Boss Duel Launcher, and Voiced Villain Dossier.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NomadStoryDialog(
    hero: HeroProfile,
    progress: NomadStoryProgress,
    onDismiss: () -> Unit,
    onSelectTown: (StoryTownId) -> Unit,
    onCompleteChapter: (chapter: StoryChapter, choiceId: String?) -> Unit,
    onStartBossBattle: (chapter: StoryChapter) -> Unit,
    onSpeakVillainLine: (villain: StoryVillainProfile, line: String) -> Unit,
    onWatchScene: ((chapter: StoryChapter, villain: StoryVillainProfile?) -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)
    var activeTab by remember { mutableStateOf(StoryDialogTab.CHAPTERS) }
    val defaultChapterId = remember(progress.completedChapterIds) {
        progress.nextUncompletedChapter()?.id ?: NomadStoryCatalog.chapters.last().id
    }
    var selectedChapterId by remember(defaultChapterId) { mutableStateOf(defaultChapterId) }
    val activeChapter = remember(selectedChapterId) {
        NomadStoryCatalog.chapterById(selectedChapterId) ?: NomadStoryCatalog.chapters.first()
    }
    val activeTown = NomadStoryCatalog.townSpec(progress.currentTownId)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.8.dp, GuildGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .testTag("nomad_story_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "The Nomad's Reckoning",
                            style = MaterialTheme.typography.titleLarge,
                            color = GuildGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${progress.completedChapterIds.size} Chronicles Recorded • ${activeTown.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_nomad_story_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close storyline")
                    }
                }

                // World Travel Bar (Oakhaven -> Cinderwatch -> Aurelia Capital)
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, activeTown.accent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(16.dp))
                            Text("World Travel & Settlement Growth", style = MaterialTheme.typography.labelMedium, color = AetherCyan, fontWeight = FontWeight.Bold)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NomadStoryCatalog.towns.forEach { town ->
                                val unlocked = progress.unlockedTownIds.contains(town.id)
                                val selected = progress.currentTownId == town.id
                                val townP = progress.prosperityOf(town.id)
                                OutlinedButton(
                                    onClick = {
                                        if (unlocked) {
                                            onSelectTown(town.id)
                                            NomadStoryCatalog.chapters.firstOrNull {
                                                it.townId == town.id && !progress.isChapterCompleted(it.id)
                                            }?.let { selectedChapterId = it.id }
                                                ?: NomadStoryCatalog.chapters.firstOrNull { it.townId == town.id }?.let { selectedChapterId = it.id }
                                        }
                                    },
                                    enabled = unlocked,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) town.accent else if (unlocked) town.accent.copy(alpha = 0.55f) else ObsidianOutline
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) town.accent.copy(alpha = 0.16f) else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("story_travel_${town.id.id}")
                                ) {
                                    if (!unlocked) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = if (unlocked) "${town.id.shortName} ($townP%)" else "Uncharted ???",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) town.accent else if (unlocked) Color.White else Color.Gray
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${activeTown.name}: Lv.${activeTown.stageNumberFor(progress.prosperityOf(activeTown.id))} ${activeTown.stageLabelFor(progress.prosperityOf(activeTown.id))} — ${activeTown.atmosphere}",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeTown.accent
                        )
                    }
                }

                // Sub-tabs: Story Arc vs Villain Dossier
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StoryDialogTab.entries.forEach { tab ->
                        val isSelected = activeTab == tab
                        OutlinedButton(
                            onClick = { activeTab = tab },
                            border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) GuildGold else ObsidianOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) GuildGold.copy(alpha = 0.16f) else Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("story_tab_${tab.name.lowercase()}")
                        ) {
                            Text(tab.label, color = if (isSelected) GuildGold else Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                when (activeTab) {
                    StoryDialogTab.CHAPTERS -> {
                        // Only reveal chapters already reached or currently unlocked — keep future chapters hidden!
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NomadStoryCatalog.chapters.filter { ch ->
                                progress.isChapterUnlocked(ch) || progress.isChapterCompleted(ch.id)
                            }.forEach { ch ->
                                val done = progress.isChapterCompleted(ch.id)
                                val unlocked = progress.isChapterUnlocked(ch)
                                val selected = ch.id == activeChapter.id
                                OutlinedButton(
                                    onClick = { if (unlocked) selectedChapterId = ch.id },
                                    enabled = unlocked,
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        when {
                                            selected -> if (ch.isPlotTwist) EmberCoral else GuildGold
                                            done -> EmeraldSage
                                            ch.isPlotTwist && unlocked -> EmberCoral.copy(alpha = 0.7f)
                                            else -> ObsidianOutline
                                        }
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("story_chip_${ch.id}")
                                ) {
                                    if (done) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                    } else if (ch.isPlotTwist) {
                                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Text("Ch.${ch.chapterNumber}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (!progress.isCampaignComplete) {
                                OutlinedButton(
                                    onClick = {},
                                    enabled = false,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(48.dp).testTag("story_chip_fog_unknown")
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("???", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Active Chapter Story Card
                        val isDone = progress.isChapterCompleted(activeChapter.id)
                        val isUnlocked = progress.isChapterUnlocked(activeChapter)
                        val featuredVillain = NomadStoryCatalog.villainById(activeChapter.villainId)
                        val savedChoice = progress.choicesMade[activeChapter.id]
                        val townOfChapter = NomadStoryCatalog.townSpec(activeChapter.townId)

                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (activeChapter.isPlotTwist) EmberCoral else townOfChapter.accent
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                activeChapter.twistBanner?.let { banner ->
                                    Surface(
                                        color = if (activeChapter.isPlotTwist) EmberCoral.copy(alpha = 0.22f) else GuildGold.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (activeChapter.isPlotTwist) EmberCoral else GuildGold)
                                    ) {
                                        Text(
                                            text = banner,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (activeChapter.isPlotTwist) EmberCoral else GuildGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Act ${activeChapter.actNumber} • Ch.${activeChapter.chapterNumber}: ${activeChapter.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${townOfChapter.name} • Rewards: ${activeChapter.rewardLabel} • +${activeChapter.prosperityGain}% Town Growth",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                activeChapter.unlocksTownId?.let { nextT ->
                                    Text(
                                        text = "Unlocks New Settlement: ${NomadStoryCatalog.townSpec(nextT).name}!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(activeChapter.summary, style = MaterialTheme.typography.bodySmall, color = Color.White)

                                activeChapter.narrativeBeats.forEachIndexed { idx, beat ->
                                    Text(
                                        text = "${idx + 1}. $beat",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // Spoken Villain / Character Line + Neural Voice Button
                                Surface(
                                    color = ObsidianBg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, (featuredVillain?.accent ?: AetherCyan).copy(alpha = 0.6f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${activeChapter.speakerLabel}${featuredVillain?.let { " • Voice: ${it.prebuiltVoiceName}" } ?: ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = featuredVillain?.accent ?: AetherCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("\"${activeChapter.spokenLine}\"", style = MaterialTheme.typography.bodyMedium, color = GuildGold)
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (featuredVillain != null) {
                                                OutlinedButton(
                                                    onClick = { onSpeakVillainLine(featuredVillain, activeChapter.spokenLine) },
                                                    border = BorderStroke(1.dp, featuredVillain.accent.copy(alpha = 0.7f)),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("story_speak_${activeChapter.id}")
                                                ) {
                                                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = featuredVillain.accent, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Hear Scene (${featuredVillain.prebuiltVoiceName})", color = featuredVillain.accent)
                                                }
                                            }
                                            if (onWatchScene != null) {
                                                Button(
                                                    onClick = { onWatchScene(activeChapter, featuredVillain) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("story_watch_movie_${activeChapter.id}")
                                                ) {
                                                    Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("Watch Movie Scene", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Action area: Completed badge vs Choice buttons vs Boss Duel
                                when {
                                    isDone -> {
                                        Surface(
                                            color = EmeraldSage.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, EmeraldSage),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            val choiceNote = savedChoice?.let { cid ->
                                                activeChapter.choices.firstOrNull { it.id == cid }?.let { " • Chose: ${it.label}" }
                                            } ?: ""
                                            Text(
                                                text = "Chapter Completed$choiceNote",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldSage,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                    !isUnlocked -> {
                                        Text(
                                            text = "Complete the previous chapter to unlock this storyline event.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    activeChapter.bossBattle != null -> {
                                        val boss = activeChapter.bossBattle
                                        Surface(
                                            color = EmberCoral.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.7f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(16.dp))
                                                    Text("Villain Boss Duel: ${boss.name} (HP ${boss.hp} • ATK ${boss.atk})", style = MaterialTheme.typography.labelLarge, color = EmberCoral, fontWeight = FontWeight.Bold)
                                                }
                                                Text(boss.tacticsHint, style = MaterialTheme.typography.labelSmall, color = Color.White)
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                onDismiss()
                                                onStartBossBattle(activeChapter)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("story_boss_duel_${activeChapter.id}")
                                        ) {
                                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Confront ${boss.name} (Lv.${hero.level})", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    activeChapter.choices.isNotEmpty() -> {
                                        Text("Decide the Nomad's Action:", style = MaterialTheme.typography.labelMedium, color = AetherCyan, fontWeight = FontWeight.Bold)
                                        activeChapter.choices.forEach { choice ->
                                            Button(
                                                onClick = { onCompleteChapter(activeChapter, choice.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("story_choice_${activeChapter.id}_${choice.id}")
                                            ) {
                                                Text(choice.label, fontWeight = FontWeight.Bold)
                                            }
                                            Text(
                                                text = choice.consequenceSummary,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSage,
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                        }
                                    }
                                    else -> {
                                        Button(
                                            onClick = { onCompleteChapter(activeChapter, null) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("story_complete_${activeChapter.id}")
                                        ) {
                                            Text("Complete Chapter & Grow Town", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    StoryDialogTab.VILLAINS -> {
                        val encounteredVillains = NomadStoryCatalog.villains.filter { villain ->
                            NomadStoryCatalog.chapters.any { ch ->
                                ch.villainId == villain.id && (progress.isChapterUnlocked(ch) || progress.isChapterCompleted(ch.id))
                            }
                        }
                        if (encounteredVillains.isEmpty()) {
                            Text("No major adversaries encountered yet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        encounteredVillains.forEach { villain ->
                            var showTwist by remember(villain.id) { mutableStateOf(false) }
                            val vTown = NomadStoryCatalog.townSpec(villain.townId)
                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.2.dp, villain.accent.copy(alpha = 0.75f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Rounded.PersonOff, contentDescription = null, tint = villain.accent, modifier = Modifier.size(16.dp))
                                                Text(villain.name, style = MaterialTheme.typography.titleSmall, color = villain.accent, fontWeight = FontWeight.Bold)
                                            }
                                            Text("${villain.epithet} • ${villain.role} (${vTown.id.shortName})", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                            Text("Weakness: ${villain.weaknessLabel} • Voice: ${villain.prebuiltVoiceName}", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                                        }
                                    }
                                    Text("Motive: ${villain.motive}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    Text("Why You Must Grow: ${villain.whyTheyPushYou}", style = MaterialTheme.typography.bodySmall, color = EmeraldSage)

                                    Surface(
                                        color = ObsidianBg,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "\"${if (showTwist) villain.twistLine else villain.tauntLine}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GuildGold,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = {
                                                showTwist = false
                                                onSpeakVillainLine(villain, villain.tauntLine)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = villain.accent, contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("villain_speak_taunt_${villain.id}")
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Taunt", maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                showTwist = true
                                                onSpeakVillainLine(villain, villain.twistLine)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("villain_speak_twist_${villain.id}")
                                        ) {
                                            Text("Twist Quote", maxLines = 1, color = villain.accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
