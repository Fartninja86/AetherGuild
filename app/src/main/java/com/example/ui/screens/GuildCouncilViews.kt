package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AetherCreature
import com.example.model.GuildCastCatalog
import com.example.model.GuildCharacterId
import com.example.model.GuildCharacterProfile
import com.example.model.GuildSummonQuest
import com.example.model.HeroProfile
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun GuildCharacterPortrait(
    profile: GuildCharacterProfile,
    size: Dp,
    isSpeaking: Boolean,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = Color(profile.accentHex)
    val shouldPulse = animationsEnabled && (isSpeaking || profile.auraEnabled)
    val pulseAlpha = if (shouldPulse) {
        val transition = rememberInfiniteTransition(label = "guild_aura_${profile.id.id}")
        val animated by transition.animateFloat(
            initialValue = if (isSpeaking) 0.55f else 0.42f,
            targetValue = if (isSpeaking) 1.0f else 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (isSpeaking) 520 else 1600,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "guild_aura_alpha"
        )
        animated
    } else {
        if (isSpeaking) 0.95f else 0.7f
    }

    val auraSize = if (profile.auraEnabled) size + 12.dp else size + 6.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(auraSize)
    ) {
        if (profile.auraEnabled) {
            // Sovereign golden-indigo double aura for Grandmaster Rowan Vance
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GuildGold.copy(alpha = 0.58f * pulseAlpha),
                                AmethystArcane.copy(alpha = 0.40f * pulseAlpha),
                                Color.Transparent
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                GuildGold.copy(alpha = pulseAlpha),
                                AmethystArcane.copy(alpha = pulseAlpha)
                            )
                        ),
                        shape = CircleShape
                    )
            )
        } else if (isSpeaking) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(2.5.dp, accent.copy(alpha = pulseAlpha), CircleShape)
            )
        }

        Image(
            painter = painterResource(id = profile.portraitResId),
            contentDescription = "${profile.name}, ${profile.role}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(
                    width = if (profile.auraEnabled) 2.5.dp else 1.5.dp,
                    color = if (profile.auraEnabled) GuildGold else accent,
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun GuildSummonsBanner(
    summons: List<GuildSummonQuest>,
    activeSpeakerId: GuildCharacterId?,
    isSpeaking: Boolean,
    animationsEnabled: Boolean,
    onOpenGuild: () -> Unit,
    onSpeakSummons: (GuildCharacterId, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val lead = summons.firstOrNull() ?: return
    val caller = GuildCastCatalog.profileFor(lead.callerId)
    val accent = Color(caller.accentHex)
    val speakerActive = isSpeaking && activeSpeakerId == caller.id

    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (caller.auraEnabled) 2.dp else 1.5.dp, accent),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenGuild)
            .testTag("guild_summons_town_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GuildCharacterPortrait(
                profile = caller,
                size = 46.dp,
                isSpeaking = speakerActive,
                animationsEnabled = animationsEnabled
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${lead.urgencyLabel} • ${summons.size} Pending",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${caller.shortName}: ${lead.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tap to enter the Guild Hall and answer.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { onSpeakSummons(caller.id, lead.spokenLine) },
                modifier = Modifier.testTag("guild_summons_banner_speak")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = "Hear ${caller.shortName}'s summons",
                    tint = accent
                )
            }
        }
    }
}

@Composable
fun GuildCouncilVoiceBanner(
    profile: GuildCharacterProfile,
    moodLabel: String,
    spokenText: String,
    isSpeaking: Boolean,
    isVoiceMuted: Boolean,
    animationsEnabled: Boolean,
    onReplay: () -> Unit,
    onTellJoke: (() -> Unit)? = null,
    onToggleMute: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(profile.accentHex)
    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (profile.auraEnabled) 2.dp else 1.5.dp, accent),
        modifier = modifier
            .fillMaxWidth()
            .testTag("guild_voice_banner")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuildCharacterPortrait(
                    profile = profile,
                    size = 56.dp,
                    isSpeaking = isSpeaking,
                    animationsEnabled = animationsEnabled,
                    modifier = Modifier.clickable(onClick = onOpenProfile)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (profile.auraEnabled) GuildGold else accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSpeaking) {
                            Text(
                                text = "Speaking",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                        }
                    }
                    Text(
                        text = "${profile.role} • $moodLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "\"$spokenText\"",
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guild_voice_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Speak", maxLines = 1)
                }
                if (onTellJoke != null) {
                    OutlinedButton(
                        onClick = onTellJoke,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("guild_voice_joke_button")
                    ) {
                        Text("Joke", color = accent, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("guild_speaker_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = GuildGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Profile", maxLines = 1)
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("guild_voice_mute_button")
                ) {
                    Icon(
                        imageVector = if (isVoiceMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isVoiceMuted) "Unmute Guild voices" else "Mute Guild voices",
                        tint = if (isVoiceMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                    )
                }
            }
        }
    }
}

@Composable
fun GuildCouncilSection(
    summons: List<GuildSummonQuest>,
    activeSpeakerId: GuildCharacterId?,
    isSpeaking: Boolean,
    animationsEnabled: Boolean,
    onSelectCharacter: (GuildCharacterProfile) -> Unit,
    onSpeakLine: (GuildCharacterId, String) -> Unit,
    onClaimSummons: (GuildSummonQuest) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Guild Council & Officers",
            style = MaterialTheme.typography.titleSmall,
            color = GuildGold
        )
        Text(
            text = "Tap any secretary, trainer, or Grandmaster Rowan to view their profile and hear their voice.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(GuildCastCatalog.characters, key = { it.id.id }) { member ->
                val accent = Color(member.accentHex)
                val hasPending = summons.any { it.callerId == member.id }
                val memberSpeaking = isSpeaking && activeSpeakerId == member.id
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (member.auraEnabled || hasPending) 1.5.dp else 1.dp,
                        color = if (hasPending) accent else if (member.auraEnabled) GuildGold else ObsidianOutline
                    ),
                    modifier = Modifier
                        .width(106.dp)
                        .clickable { onSelectCharacter(member) }
                        .testTag("guild_cast_${member.id.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GuildCharacterPortrait(
                            profile = member,
                            size = 50.dp,
                            isSpeaking = memberSpeaking,
                            animationsEnabled = animationsEnabled
                        )
                        Text(
                            text = member.shortName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (member.auraEnabled) GuildGold else accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasPending) "Calling You!" else member.role.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasPending) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (summons.isNotEmpty()) {
            Text(
                text = "Guild Summons Requiring Attention (${summons.size})",
                style = MaterialTheme.typography.titleSmall,
                color = EmeraldSage
            )
            summons.forEach { summon ->
                val caller = GuildCastCatalog.profileFor(summon.callerId)
                val accent = Color(caller.accentHex)
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (caller.auraEnabled) 2.dp else 1.5.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("guild_summon_card_${summon.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GuildCharacterPortrait(
                                profile = caller,
                                size = 44.dp,
                                isSpeaking = isSpeaking && activeSpeakerId == caller.id,
                                animationsEnabled = animationsEnabled,
                                modifier = Modifier.clickable { onSelectCharacter(caller) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${summon.urgencyLabel} • ${caller.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = summon.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { onSpeakLine(caller.id, summon.spokenLine) },
                                modifier = Modifier.testTag("guild_summon_speak_${summon.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RecordVoiceOver,
                                    contentDescription = "Hear ${caller.shortName} speak",
                                    tint = accent
                                )
                            }
                        }
                        Text(
                            text = summon.triggerReason,
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                        Text(
                            text = "\"${summon.spokenLine}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val rewardSummary = buildList {
                            if (summon.rewardGold > 0L) add("+${summon.rewardGold}G")
                            if (summon.rewardAp > 0L) add("+${summon.rewardAp} AP")
                            if (summon.rewardSphereLabel.isNotBlank()) add(summon.rewardSphereLabel)
                        }.joinToString(" • ")
                        if (rewardSummary.isNotBlank()) {
                            Text(
                                text = "Summons Reward: $rewardSummary",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                        }
                        Button(
                            onClick = { onClaimSummons(summon) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guild_summon_action_${summon.id}")
                        ) {
                            Icon(
                                imageVector = if (caller.auraEnabled) Icons.Rounded.AutoAwesome else Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(summon.actionLabel)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuildCharacterProfileDialog(
    profile: GuildCharacterProfile,
    hero: HeroProfile,
    creatures: List<AetherCreature>,
    pendingSummons: List<GuildSummonQuest>,
    isSpeaking: Boolean,
    animationsEnabled: Boolean,
    onSpeakLine: (GuildCharacterId, String) -> Unit,
    onClaimSummons: (GuildSummonQuest) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val accent = Color(profile.accentHex)
    var jokeSeed by remember(profile.id) { mutableIntStateOf(0) }
    var activeJoke by remember(profile.id) { mutableStateOf<String?>(null) }
    val dynamicAssessment = GuildCastCatalog.performanceLine(profile.id, hero, creatures)
    val displayedQuote = activeJoke ?: dynamicAssessment
    val memberSummons = pendingSummons.filter { it.callerId == profile.id }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(if (profile.auraEnabled) 2.5.dp else 1.5.dp, accent),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("guild_profile_dialog_${profile.id.id}")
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
                    Text(
                        text = if (profile.auraEnabled) "Guildmaster Sovereign Dossier" else "Guild Officer Profile",
                        style = MaterialTheme.typography.titleSmall,
                        color = accent
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_guild_profile_dialog")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close character profile")
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GuildCharacterPortrait(
                        profile = profile,
                        size = if (profile.auraEnabled) 108.dp else 94.dp,
                        isSpeaking = isSpeaking,
                        animationsEnabled = animationsEnabled
                    )
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (profile.auraEnabled) GuildGold else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${profile.role} • ${profile.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Text(
                        text = profile.specialty,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Voice Actor: ${profile.voiceProfile.prebuiltVoiceName} (Neural Studio Voice)",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    profile.personalityTags.forEach { tag ->
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (activeJoke != null) "${profile.shortName}'s Unhinged Joke" else "Opinion of ${hero.heroName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent
                        )
                        Text(
                            text = "\"$displayedQuote\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    activeJoke = null
                                    onSpeakLine(profile.id, dynamicAssessment)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guild_profile_speak_assessment")
                            ) {
                                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Review", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextJoke = GuildCastCatalog.unhingedJoke(profile.id, hero, creatures, jokeSeed)
                                    jokeSeed += 1
                                    activeJoke = nextJoke
                                    onSpeakLine(profile.id, nextJoke)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guild_profile_speak_joke")
                            ) {
                                Text("Joke", color = accent, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    activeJoke = null
                                    onSpeakLine(profile.id, profile.greetingLine)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("guild_profile_speak_greeting")
                            ) {
                                Text("Greet", maxLines = 1)
                            }
                        }
                    }
                }

                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Guild Rules & Summons Triggers", style = MaterialTheme.typography.labelLarge, color = EmeraldSage)
                        Text(profile.rulesSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (memberSummons.isNotEmpty()) {
                    memberSummons.forEach { summon ->
                        Button(
                            onClick = {
                                onClaimSummons(summon)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("guild_profile_answer_summon_${summon.id}")
                        ) {
                            Text("${summon.title} — ${summon.actionLabel}")
                        }
                    }
                }
            }
        }
    }
}
