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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.model.CultivationCatalog
import com.example.model.GeneratedSaga
import com.example.model.HeroProfile
import com.example.model.SagaChapter
import com.example.model.SagaChapterKind
import com.example.model.SagaRunProgress
import com.example.model.SagaVillainCast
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
 * Interactive Random Cosmic / Supernatural / Cultivation Saga dialog:
 * Every new character and every "New Story" reroll generates a brand-new 3-town, 9-chapter
 * saga with rescue quests, plot twists, voiced cosmic/supernatural villains, and Qi Cultivation!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProceduralSagaDialog(
    hero: HeroProfile,
    saga: GeneratedSaga,
    progress: SagaRunProgress,
    onDismiss: () -> Unit,
    onCultivateQi: () -> Unit,
    onSelectTownIndex: (Int) -> Unit,
    onCompleteChapter: (chapter: SagaChapter, choiceId: String?) -> Unit,
    onStartBossBattle: (chapter: SagaChapter) -> Unit,
    onStartNewRandomSaga: () -> Unit,
    onSpeakVillain: (villain: SagaVillainCast, line: String) -> Unit,
    onWatchScene: ((chapter: SagaChapter, villain: SagaVillainCast?) -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)
    var showConfirmReroll by remember { mutableStateOf(false) }
    var selectedChapterId by remember(saga.seed, progress.completedChapterIds) {
        mutableStateOf(progress.nextChapter(saga)?.id ?: saga.chapters.last().id)
    }
    val activeChapter = saga.chapterById(selectedChapterId) ?: saga.chapters.first()
    val realm = CultivationCatalog.realmForQi(progress.cultivationQi)
    val nextRealm = CultivationCatalog.nextRealmForQi(progress.cultivationQi)
    val realmProgress = CultivationCatalog.progressToNext(progress.cultivationQi)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.8.dp, saga.theme.accent),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .testTag("procedural_saga_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header + New Random Story Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(saga.title, style = MaterialTheme.typography.titleLarge, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${saga.theme.label} • Run #${saga.runGeneration} • ${progress.completedChapterIds.size} Chronicles Recorded",
                            style = MaterialTheme.typography.labelSmall,
                            color = saga.theme.accent
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_procedural_saga")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close saga")
                    }
                }

                Text(saga.openingHook, style = MaterialTheme.typography.bodySmall, color = Color.White)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onCultivateQi,
                        colors = ButtonDefaults.buttonColors(containerColor = realm.color, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("cultivate_qi_button")
                    ) {
                        Icon(Icons.Rounded.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Cultivate (+30 Qi)", maxLines = 1, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showConfirmReroll = true },
                        border = BorderStroke(1.dp, AmethystArcane),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("new_random_saga_button")
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Story", color = AmethystArcane, maxLines = 1)
                    }
                }

                // Cultivation Realm Progress Card
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, realm.color.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Realm: ${realm.title} (Tier ${realm.tier}/7)", style = MaterialTheme.typography.labelMedium, color = realm.color, fontWeight = FontWeight.Bold)
                            Text("${progress.cultivationQi}${nextRealm?.let { "/${it.minQi}" } ?: ""} Qi", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        }
                        LinearProgressIndicator(
                            progress = { realmProgress },
                            color = realm.color,
                            trackColor = ObsidianSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                        Text(
                            text = "Cultivation Bonus: +${realm.bonusATK()} ATK • +${realm.bonusDef} DEF • +${realm.bonusMaxHp} Max HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSage
                        )
                    }
                }

                // 3 Randomly Rolled Towns Bar
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    saga.towns.forEachIndexed { idx, town ->
                        val unlocked = idx == 0 || progress.unlockedTownIds.contains(town.id)
                        val active = progress.currentTownIndex == idx
                        OutlinedButton(
                            onClick = {
                                if (unlocked) {
                                    onSelectTownIndex(idx)
                                    saga.chapters.firstOrNull { it.townId == town.id && !progress.isCompleted(it.id) }
                                        ?.let { selectedChapterId = it.id }
                                        ?: saga.chapters.firstOrNull { it.townId == town.id }?.let { selectedChapterId = it.id }
                                }
                            },
                            enabled = unlocked,
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) town.accent else if (unlocked) town.accent.copy(alpha = 0.5f) else ObsidianOutline),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("saga_town_btn_$idx")
                        ) {
                            Icon(if (unlocked) Icons.Rounded.Explore else Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (unlocked) "${town.name.substringBefore(" ")} (${progress.prosperityOf(town.id)}%)" else "Uncharted ???",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // Only reveal Saga chapters unlocked or already completed so plot twists remain surprises!
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    saga.chapters.filter { ch ->
                        progress.isUnlocked(saga, ch) || progress.isCompleted(ch.id)
                    }.forEach { ch ->
                        val done = progress.isCompleted(ch.id)
                        val unlocked = progress.isUnlocked(saga, ch)
                        val selected = ch.id == activeChapter.id
                        OutlinedButton(
                            onClick = { if (unlocked) selectedChapterId = ch.id },
                            enabled = unlocked,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                when {
                                    selected -> if (ch.kind == SagaChapterKind.PLOT_TWIST) EmberCoral else GuildGold
                                    done -> EmeraldSage
                                    else -> ObsidianOutline
                                }
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("saga_ch_chip_${ch.chapterNumber}")
                        ) {
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                            } else if (ch.kind == SagaChapterKind.PLOT_TWIST && unlocked) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                            }
                            Text("Ch.${ch.chapterNumber}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (progress.completedChapterIds.size < saga.chapters.size) {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("???", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Active Chapter Detail Card
                val town = saga.townById(activeChapter.townId)
                val villain = saga.villainById(activeChapter.villainId)
                val isDone = progress.isCompleted(activeChapter.id)
                val isUnlocked = progress.isUnlocked(saga, activeChapter)

                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (activeChapter.kind == SagaChapterKind.PLOT_TWIST) EmberCoral else town.accent)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = (if (activeChapter.kind == SagaChapterKind.PLOT_TWIST) EmberCoral else saga.theme.accent).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = activeChapter.twistBanner ?: activeChapter.kind.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (activeChapter.kind == SagaChapterKind.PLOT_TWIST) EmberCoral else saga.theme.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text("Act ${activeChapter.actNumber} • ${activeChapter.title}", style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text("${town.name} • +${activeChapter.rewardGold}G • +${activeChapter.rewardAp} AP • +${activeChapter.rewardQi} Qi", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                        Text(activeChapter.summary, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        activeChapter.beats.forEachIndexed { idx, beat ->
                            Text("${idx + 1}. $beat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, (villain?.accent ?: AetherCyan).copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(activeChapter.speakerLabel, style = MaterialTheme.typography.labelSmall, color = villain?.accent ?: AetherCyan, fontWeight = FontWeight.Bold)
                                Text("\"${activeChapter.spokenLine}\"", style = MaterialTheme.typography.bodyMedium, color = GuildGold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (villain != null) {
                                        OutlinedButton(
                                            onClick = { onSpeakVillain(villain, activeChapter.spokenLine) },
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("saga_speak_${activeChapter.id}")
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = villain.accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Hear ${villain.displayName} (${villain.baseVoiceActorName})", color = villain.accent)
                                        }
                                    }
                                    if (onWatchScene != null) {
                                        Button(
                                            onClick = { onWatchScene(activeChapter, villain) },
                                            colors = ButtonDefaults.buttonColors(containerColor = saga.theme.accent, contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("saga_watch_movie_${activeChapter.id}")
                                        ) {
                                            Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text("Watch Movie Scene", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        when {
                            isDone -> {
                                Text("Chapter Completed!", style = MaterialTheme.typography.labelMedium, color = EmeraldSage, fontWeight = FontWeight.Bold)
                            }
                            !isUnlocked -> {
                                Text("Complete the previous chapter to unlock this event.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            activeChapter.bossBattle != null -> {
                                val boss = activeChapter.bossBattle
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onStartBossBattle(activeChapter)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("saga_boss_btn_${activeChapter.id}")
                                ) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Confront ${boss.name} (Lv.${hero.level})", fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                activeChapter.choices.forEach { choice ->
                                    Button(
                                        onClick = { onCompleteChapter(activeChapter, choice.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("saga_choice_${activeChapter.id}_${choice.id}")
                                    ) {
                                        Text(choice.label, fontWeight = FontWeight.Bold)
                                    }
                                    Text(choice.consequenceSummary, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmReroll) {
        AlertDialog(
            onDismissRequest = { showConfirmReroll = false },
            containerColor = ObsidianSurface,
            title = { Text("Start a New Random Storyline?", color = GuildGold) },
            text = {
                Text(
                    "This rolls a brand-new Cosmic/Supernatural saga with 3 random towns, fresh villains, rescue quests, and plot twists. You KEEP your hero level, gear, Gold, and Cultivation Qi!",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmReroll = false
                        onStartNewRandomSaga()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("confirm_new_random_saga")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Roll New Story")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmReroll = false }) {
                    Text("Keep Current")
                }
            }
        )
    }
}

private fun com.example.model.CultivationRealm.bonusATK(): Int = this.bonusAtk
