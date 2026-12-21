package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.EndgameProgressionState
import com.example.model.EndgameCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.HeroProfile
import com.example.model.QuestCategory
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun GuildHallDialog(
    hero: HeroProfile,
    dynamicQuests: List<GuildQuestTemplate>,
    aiBusy: Boolean,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    isMusicMuted: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onDismiss: () -> Unit,
    onRefreshAiQuests: () -> Unit,
    onAcceptQuest: (GuildQuestTemplate) -> Unit,
    onLaunchQuestAction: (GuildQuestTemplate) -> Unit
) {
    BackHandler(onBack = onDismiss)

    val isMember = GuildQuestCatalog.isGuildMember(hero)
    val completedCount = GuildQuestCatalog.completedQuestCount(hero)
    val guildScore = EndgameCatalog.guildRankScore(
        hero = hero,
        claimedAchievementsCount = endgameState.claimedAchievementIds.size,
        claimedStoriesCount = endgameState.claimedStoryChapterIds.size
    )
    val guildRank = EndgameCatalog.computeGuildRank(
        hero = hero,
        claimedAchievementsCount = endgameState.claimedAchievementIds.size,
        claimedStoriesCount = endgameState.claimedStoryChapterIds.size
    )
    val nextRank = guildRank.next()
    val beginnerQuest = GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
    val beginnerActive = GuildQuestCatalog.isQuestActive(hero, beginnerQuest.id)
    val beginnerDone = GuildQuestCatalog.isQuestCompleted(hero, beginnerQuest.id)

    val activeQuests = GuildQuestCatalog.activeQuests(hero, dynamicQuests)
    val availableQuests = GuildQuestCatalog.availableQuestsToAccept(hero, dynamicQuests)
        .filterNot { it.id == beginnerQuest.id }
    val lockedQuests = GuildQuestCatalog.lockedPreviewQuests(hero)
        .filterNot { it.id == beginnerQuest.id }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, GuildGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isMember) Icons.Rounded.Verified else Icons.Rounded.Shield,
                            contentDescription = "Adventurer's Guild",
                            tint = if (isMember) EmeraldSage else GuildGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text("Oakhaven Adventurer's Guild", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                            Text(
                                text = if (isMember) "Official Member • $completedCount Quest(s) Completed"
                                else "Visitor • Complete Beginner Quest to Join",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMember) EmeraldSage else AetherCyan
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onToggleMusicMute, modifier = Modifier.testTag("guild_music_mute_button")) {
                            Icon(
                                imageVector = if (isMusicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isMusicMuted) "Unmute Guild music" else "Mute Guild music",
                                tint = if (isMusicMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_guild_dialog")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Guild Hall")
                        }
                    }
                }

                // Guild Rank Standing & Passive Stat Bonus Card
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AmethystArcane)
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
                            Text("Rank: ${guildRank.title}", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                            Text("Valor Score $guildScore", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        }
                        Text(
                            text = if (guildRank.hpBonus > 0) {
                                "Passive Standing: +${guildRank.hpBonus} HP, +${guildRank.atkBonus} ATK, +${guildRank.magBonus} MAG, +${guildRank.defBonus} DEF, +${guildRank.spdBonus} SPD"
                            } else {
                                "Complete quests, dungeons, duels, stories & milestones to rise to Silver Crest (+18 HP, +3 ATK/MAG)."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSage
                        )
                        if (nextRank != null) {
                            val progress = ((guildScore - guildRank.minScore).toFloat() /
                                (nextRank.minScore - guildRank.minScore).coerceAtLeast(1)).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = AmethystArcane,
                                trackColor = ObsidianBg
                            )
                            Text(
                                text = "Next Rank: ${nextRank.title} (${guildScore}/${nextRank.minScore} Valor Score)",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmethystArcane
                            )
                        } else {
                            Text("Highest Guild Standing Achieved!", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                        }
                    }
                }

                // AI Randomizer Button for Quests & Town Events
                OutlinedButton(
                    onClick = onRefreshAiQuests,
                    enabled = !aiBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("refresh_ai_quests_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (aiBusy) "AI Scripting Quests & Events..." else "AI Roll New Randomized Quests & Event")
                }

                // Beginner Guild Initiation Card
                if (!isMember && !beginnerDone) {
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, GuildGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("BEGINNER QUEST • JOIN THE GUILD", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                            Text(beginnerQuest.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${beginnerQuest.giver}: \"${beginnerQuest.description}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Rewards: +${beginnerQuest.rewardGold}G, +${beginnerQuest.rewardAp} AP, ${beginnerQuest.rewardSphereSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                            if (!beginnerActive) {
                                Button(
                                    onClick = { onAcceptQuest(beginnerQuest) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("signup_beginner_quest_button")
                                ) {
                                    Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sign Up for Beginner Quest")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onLaunchQuestAction(beginnerQuest)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("start_beginner_trial_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Start Initiation Supply Match")
                                }
                            }
                        }
                    }
                }

                // Active Quests Summary inside Guild
                if (activeQuests.isNotEmpty()) {
                    Text("Your Active Contracts", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                    activeQuests.forEach { quest ->
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                Text(quest.description, style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onLaunchQuestAction(quest)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("guild_launch_${quest.id}")
                                ) {
                                    Text(questActionButtonLabel(quest))
                                }
                            }
                        }
                    }
                }

                // Guild Quest Board (Town & Dungeon Quests)
                Text("Guild Quest Board (AI Randomized & Town Contracts)", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                if (!isMember) {
                    Text(
                        text = "Sign up and finish the Beginner Quest above to unlock the full Guild Quest Board.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (availableQuests.isEmpty()) {
                    Text(
                        text = "All listed contracts are active or complete—tap 'AI Roll New Randomized Quests' above!",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldSage
                    )
                } else {
                    availableQuests.forEach { quest ->
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (quest.isAiGenerated) AmethystArcane.copy(alpha = 0.6f) else ObsidianOutline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(quest.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Text(
                                        text = if (quest.isAiGenerated) "AI • ${quest.category.label}" else quest.category.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
                                Text("${quest.giver} • ${quest.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+${quest.rewardGold}G • +${quest.rewardAp} AP • +${quest.rewardXp} XP" +
                                        if (quest.rewardSphereSummary.isNotBlank()) " • ${quest.rewardSphereSummary}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                OutlinedButton(
                                    onClick = { onAcceptQuest(quest) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("accept_quest_${quest.id}")
                                ) {
                                    Icon(Icons.Rounded.AssignmentTurnedIn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Sign Up / Accept Quest")
                                }
                            }
                        }
                    }
                }

                // Upcoming Locked Quests Preview
                if (lockedQuests.isNotEmpty() && isMember) {
                    Text("Higher-Rank Guild Quests", style = MaterialTheme.typography.titleSmall, color = AmethystArcane)
                    lockedQuests.forEach { quest ->
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ObsidianOutline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(quest.title, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = "Requires ${quest.requiredQuestsCompleted} completed Guild Quests ($completedCount/${quest.requiredQuestsCompleted})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmberCoral
                                    )
                                }
                                Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = AmethystArcane, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Lodgings & Late-Game Master Schools Progression
                Text("Personal Lodgings & Late-Game Schools", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                GuildQuestCatalog.lodgings.forEach { lodging ->
                    val unlocked = GuildQuestCatalog.isLodgingUnlocked(hero, lodging)
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (unlocked) EmeraldSage else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Lodging: ${lodging.name}", style = MaterialTheme.typography.labelLarge, color = GuildGold)
                                Text(
                                    text = if (unlocked) "Unlocked! +${lodging.hpBonus} HP, +${lodging.atkBonus} ATK, +${lodging.magBonus} MAG"
                                    else "Complete ${lodging.requiredQuestsCompleted} quest(s) ($completedCount/${lodging.requiredQuestsCompleted})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.Bed else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) EmeraldSage else ObsidianOutline
                            )
                        }
                    }
                }

                GuildQuestCatalog.masterSchools.forEach { school ->
                    val unlocked = GuildQuestCatalog.isSchoolUnlocked(hero, school)
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (unlocked) AmethystArcane else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("School: ${school.schoolName}", style = MaterialTheme.typography.labelLarge, color = AmethystArcane)
                                Text(
                                    text = if (unlocked) "${school.masterName} • ${school.statBonusSummary}"
                                    else "Complete ${school.requiredQuestsCompleted} quest(s) ($completedCount/${school.requiredQuestsCompleted})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.School else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) AmethystArcane else ObsidianOutline
                            )
                        }
                    }
                }

                // Town Events & Guild Dungeons Tracker
                Text("Events & Guild Dungeons", style = MaterialTheme.typography.titleSmall, color = EmeraldSage)
                GuildQuestCatalog.townEvents.forEach { evt ->
                    val unlocked = completedCount >= evt.requiredQuestsCompleted
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (unlocked) EmeraldSage else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Town Event: ${evt.title}", style = MaterialTheme.typography.labelLarge, color = GuildGold)
                                Text(
                                    text = if (unlocked) "Unlocked! Check Active Quests tab in Town."
                                    else "Complete ${evt.requiredQuestsCompleted} quests ($completedCount/${evt.requiredQuestsCompleted})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) EmeraldSage else ObsidianOutline
                            )
                        }
                    }
                }
                GuildQuestCatalog.questDungeons.forEach { dng ->
                    val unlocked = completedCount >= dng.requiredQuestsCompleted
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (unlocked) AetherCyan else ObsidianOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Guild Dungeon: ${dng.name}", style = MaterialTheme.typography.labelLarge, color = AetherCyan)
                                Text(
                                    text = if (unlocked) "Unlocked in Dungeon tab! ${dng.rewardHighlight}"
                                    else "Complete ${dng.requiredQuestsCompleted} quests ($completedCount/${dng.requiredQuestsCompleted})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.Explore else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (unlocked) AetherCyan else ObsidianOutline
                            )
                        }
                    }
                }
            }
        }
    }
}

fun questActionButtonLabel(quest: GuildQuestTemplate): String = when (quest.category) {
    QuestCategory.BEGINNER_TRIAL -> "Play Initiation Supply Match"
    QuestCategory.TOWN_MATCH -> "Play Item Matching Mini-Game"
    QuestCategory.TOWN_HIDDEN_OBJECTS -> "Search Town Scene"
    QuestCategory.TOWN_PATROL_COMBAT -> "Confront ${quest.targetFoeName}"
    QuestCategory.DUNGEON_EXPEDITION -> "Enter Shifting Sanctum"
}
