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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.EndgameProgressionState
import com.example.model.AetherCreature
import com.example.model.EndgameCatalog
import com.example.model.EquipmentBreakthroughQuest
import com.example.model.GameWorldCatalog
import com.example.model.GearPerkId
import com.example.model.GuildCastCatalog
import com.example.model.GuildCharacterId
import com.example.model.GuildCharacterProfile
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.GuildSpeechMessage
import com.example.model.GuildSummonQuest
import com.example.model.HeroProfile
import com.example.model.QuestCategory
import com.example.model.SphereGridCatalog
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

@Composable
fun GuildHallDialog(
    hero: HeroProfile,
    creatures: List<AetherCreature> = emptyList(),
    dynamicQuests: List<GuildQuestTemplate>,
    aiBusy: Boolean,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    isMusicMuted: Boolean = false,
    animationsEnabled: Boolean = true,
    lastGuildSpeech: GuildSpeechMessage? = null,
    activeSpeakerId: GuildCharacterId? = null,
    isGuildVoiceSpeaking: Boolean = false,
    isGuildVoiceMuted: Boolean = false,
    onToggleMusicMute: () -> Unit = {},
    onSpeakGuildLine: (GuildCharacterId, String, Boolean) -> Unit = { _, _, _ -> },
    onToggleGuildVoiceMute: (GuildCharacterId, String) -> Unit = { _, _ -> },
    onClaimGuildSummon: (GuildSummonQuest) -> Unit = {},
    onDismiss: () -> Unit,
    onRefreshAiQuests: () -> Unit,
    onAcceptQuest: (GuildQuestTemplate) -> Unit,
    onLaunchQuestAction: (GuildQuestTemplate) -> Unit,
    onStartQualityQuest: (EquipmentBreakthroughQuest) -> Unit = {},
    onStartBeginnerCombatTest: () -> Unit = {}
) {
    BackHandler(onBack = onDismiss)

    var selectedProfile by remember { mutableStateOf<GuildCharacterProfile?>(null) }
    var bannerJokeSeed by remember { mutableStateOf(0) }
    var bannerJokeOverride by remember { mutableStateOf<String?>(null) }
    val pendingSummons = remember(hero, creatures) {
        GuildCastCatalog.evaluateGuildSummons(hero, creatures)
    }
    val bannerSpeakerId = lastGuildSpeech?.speakerId
        ?: pendingSummons.firstOrNull()?.callerId
        ?: GuildCharacterId.EVELYN_MERCER
    val bannerSpeaker = remember(bannerSpeakerId) { GuildCastCatalog.profileFor(bannerSpeakerId) }
    val bannerMood = if (bannerJokeOverride != null) {
        "UNHINGED JOKE"
    } else {
        lastGuildSpeech?.moodLabel
            ?: pendingSummons.firstOrNull()?.urgencyLabel
            ?: if (GuildQuestCatalog.isGuildMember(hero)) "FRONT DESK • ON DUTY" else "REGISTRATION DESK"
    }
    val bannerLine = bannerJokeOverride
        ?: lastGuildSpeech?.text
        ?: pendingSummons.firstOrNull()?.spokenLine
        ?: GuildCastCatalog.opinionatedRegistrationLine(bannerSpeakerId, hero, creatures)

    LaunchedEffect(bannerSpeakerId, bannerLine) {
        if (bannerJokeOverride == null) {
            onSpeakGuildLine(bannerSpeakerId, bannerLine, false)
        }
    }

    val isMember = remember(hero.unlockedNodeIds) { GuildQuestCatalog.isGuildMember(hero) }
    val beginnerSupplyDone = remember(hero.unlockedNodeIds) { GuildQuestCatalog.isBeginnerSupplyDone(hero) }
    val completedCount = remember(hero.unlockedNodeIds) { GuildQuestCatalog.completedQuestCount(hero) }
    val guildScore = remember(hero, endgameState.claimedAchievementIds, endgameState.claimedStoryChapterIds) {
        EndgameCatalog.guildRankScore(
            hero = hero,
            claimedAchievementsCount = endgameState.claimedAchievementIds.size,
            claimedStoriesCount = endgameState.claimedStoryChapterIds.size
        )
    }
    val guildRank = remember(hero, endgameState.claimedAchievementIds, endgameState.claimedStoryChapterIds) {
        EndgameCatalog.computeGuildRank(
            hero = hero,
            claimedAchievementsCount = endgameState.claimedAchievementIds.size,
            claimedStoriesCount = endgameState.claimedStoryChapterIds.size
        )
    }
    val equippedPerk = remember(endgameState.equippedPerkId) { GearPerkId.fromId(endgameState.equippedPerkId) }
    val skillRating = remember(hero, equippedPerk, guildRank) {
        SphereGridCatalog.evaluateSkillPlatform(
            profile = hero,
            activeCreature = null,
            equippedPerk = equippedPerk,
            guildRank = guildRank
        )
    }
    val nextRank = guildRank.next()
    val beginnerQuest = remember {
        GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
    }
    val beginnerActive = remember(hero.unlockedNodeIds) { GuildQuestCatalog.isQuestActive(hero, beginnerQuest.id) }
    val beginnerDone = remember(hero.unlockedNodeIds) { GuildQuestCatalog.isQuestCompleted(hero, beginnerQuest.id) }

    val activeQuests = remember(hero.unlockedNodeIds, dynamicQuests) {
        GuildQuestCatalog.activeQuests(hero, dynamicQuests)
    }
    val availableQuests = remember(hero.unlockedNodeIds, dynamicQuests) {
        GuildQuestCatalog.availableQuestsToAccept(hero, dynamicQuests)
            .filterNot { it.id == beginnerQuest.id }
    }
    val lockedQuests = remember(hero.unlockedNodeIds) {
        GuildQuestCatalog.lockedPreviewQuests(hero)
            .filterNot { it.id == beginnerQuest.id }
    }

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

                // Active Speaking Secretary / Trainer / Guildmaster Voice Banner
                GuildCouncilVoiceBanner(
                    profile = bannerSpeaker,
                    moodLabel = bannerMood,
                    spokenText = bannerLine,
                    isSpeaking = isGuildVoiceSpeaking && activeSpeakerId == bannerSpeaker.id,
                    isVoiceMuted = isGuildVoiceMuted,
                    animationsEnabled = animationsEnabled,
                    onReplay = { onSpeakGuildLine(bannerSpeaker.id, bannerLine, true) },
                    onTellJoke = {
                        val joke = GuildCastCatalog.unhingedJoke(bannerSpeaker.id, hero, creatures, bannerJokeSeed)
                        bannerJokeSeed += 1
                        bannerJokeOverride = joke
                        onSpeakGuildLine(bannerSpeaker.id, joke, true)
                    },
                    onToggleMute = { onToggleGuildVoiceMute(bannerSpeaker.id, bannerLine) },
                    onOpenProfile = { selectedProfile = bannerSpeaker }
                )

                // Guild Council Roster & Rule-Driven Summons Quests
                GuildCouncilSection(
                    summons = pendingSummons,
                    activeSpeakerId = activeSpeakerId,
                    isSpeaking = isGuildVoiceSpeaking,
                    animationsEnabled = animationsEnabled,
                    onSelectCharacter = { member ->
                        selectedProfile = member
                        onSpeakGuildLine(member.id, member.greetingLine, true)
                    },
                    onSpeakLine = { id, line -> onSpeakGuildLine(id, line, true) },
                    onClaimSummons = { summon ->
                        onClaimGuildSummon(summon)
                        if (summon.actionType == com.example.model.GuildSummonAction.START_COMBAT_TEST) {
                            onDismiss()
                        }
                    }
                )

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
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f))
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
                                    Text(
                                        text = "Skill Platform: ${skillRating.overallRating.fullLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GuildGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StageRatingBadge(rating = skillRating.overallRating)
                                }
                                StageSubLevelMeter(
                                    rating = skillRating.overallRating,
                                    stepProgress = skillRating.stepProgress,
                                    progressDetail = "Score ${skillRating.totalScore} • ${skillRating.unlockedSkillCount} Active Skills"
                                )
                                Text(
                                    text = "Dummy Trial: ${skillRating.dummyTrialRating?.fullLabel ?: "Unassessed (Trial Pending)"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                Text(
                                    text = skillRating.guildAppraisalNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isMember) {
                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onStartBeginnerCombatTest()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .padding(top = 4.dp)
                                            .testTag("guild_retest_dummy_button")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = AetherCyan)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Spar Guild Dummy (Re-Test Skills)")
                                    }
                                }
                            }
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
                            Text("BEGINNER QUEST • 2-PART GUILD INITIATION", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                            Text(beginnerQuest.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${beginnerQuest.giver}: \"${beginnerQuest.description}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = ObsidianBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ObsidianOutline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (beginnerSupplyDone) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (beginnerSupplyDone) "Part 1: Supply Sorting Match (Completed)" else "Part 1: Supply Sorting Match (Pending)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (beginnerSupplyDone) EmeraldSage else AetherCyan
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = if (beginnerSupplyDone) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Part 2: Combat Test vs. Guild Training Dummy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (beginnerSupplyDone) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Skill Platform Preview: ${skillRating.overallRating.fullLabel} • Score ${skillRating.totalScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
                            }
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
                            } else if (!beginnerSupplyDone) {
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
                                    Text("Part 1/2: Play Supply Sorting Match")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onStartBeginnerCombatTest()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("start_beginner_combat_test_button")
                                ) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Part 2/2: Combat Test vs. Guild Dummy")
                                }
                            }
                        }
                    }
                }

                // Triggered Equipment Quality Breakthrough Quests
                val qualityQuests = GameWorldCatalog.activeBreakthroughQuests(hero)
                if (qualityQuests.isNotEmpty()) {
                    Text("Triggered Equipment Quality Quests", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                    qualityQuests.forEach { qQuest ->
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, GuildGold)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(qQuest.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                Text(
                                    text = "${qQuest.giver}: ${qQuest.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Rewards: Ascends ${qQuest.slot.label} to ${qQuest.toQuality.displayName} (Tier 1/10) • +${qQuest.rewardGold}G • +${qQuest.rewardAp} AP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage
                                )
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onStartQualityQuest(qQuest)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("guild_launch_${qQuest.id}")
                                ) {
                                    Text("Start Breakthrough Trial -> ${qQuest.toQuality.displayName}")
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
                                    Text(questActionButtonLabel(quest, hero))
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

    selectedProfile?.let { profile ->
        GuildCharacterProfileDialog(
            profile = profile,
            hero = hero,
            creatures = creatures,
            pendingSummons = pendingSummons,
            isSpeaking = isGuildVoiceSpeaking && activeSpeakerId == profile.id,
            animationsEnabled = animationsEnabled,
            onSpeakLine = { id, line -> onSpeakGuildLine(id, line, true) },
            onClaimSummons = { summon ->
                onClaimGuildSummon(summon)
                if (summon.actionType == com.example.model.GuildSummonAction.START_COMBAT_TEST) {
                    onDismiss()
                }
            },
            onDismiss = { selectedProfile = null }
        )
    }
}

fun questActionButtonLabel(quest: GuildQuestTemplate, hero: HeroProfile? = null): String = when (quest.category) {
    QuestCategory.BEGINNER_TRIAL -> {
        if (hero != null && GuildQuestCatalog.isBeginnerSupplyDone(hero)) {
            "Part 2/2: Combat Test vs. Guild Dummy"
        } else {
            "Part 1/2: Supply Sorting Match"
        }
    }
    QuestCategory.TOWN_MATCH -> "Play Item Matching Mini-Game"
    QuestCategory.TOWN_HIDDEN_OBJECTS -> "Search Town Scene"
    QuestCategory.TOWN_PATROL_COMBAT -> "Confront ${quest.targetFoeName}"
    QuestCategory.DUNGEON_EXPEDITION -> "Enter Shifting Sanctum"
}
