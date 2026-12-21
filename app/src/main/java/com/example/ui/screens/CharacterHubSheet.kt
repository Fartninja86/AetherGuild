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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Switch
import com.example.audio.AmbientAudioState
import com.example.audio.AmbientMusicZone
import com.example.data.EndgameProgressionState
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.model.AchievementTemplate
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import com.example.model.CraftRecipe
import com.example.model.EndgameCatalog
import com.example.model.FinisherAuraStyle
import com.example.model.GameWorldCatalog
import com.example.model.GearPerkId
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.HeroRace
import com.example.model.ProfessionType
import com.example.model.SphereGridCatalog
import com.example.ui.components.HeroPortraitAvatar
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

enum class CharacterHubTab(val label: String) {
    SHEET("Sheet"),
    SKILLS("Skills"),
    PROFESSIONS("Professions"),
    EQUIPMENT("Equipment")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterHubDialog(
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    creatures: List<AetherCreature> = emptyList(),
    initialTab: CharacterHubTab = CharacterHubTab.SHEET,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    performanceState: GraphicsPerformanceState = GraphicsPerformanceState(),
    onSetGraphicsPreference: (GraphicsModePreference) -> Unit = {},
    audioState: AmbientAudioState = AmbientAudioState(),
    sfxMuted: Boolean = false,
    onToggleMasterMute: () -> Unit = {},
    onToggleZoneMute: (AmbientMusicZone) -> Unit = {},
    onToggleSfxMute: () -> Unit = {},
    onSelectGearPerk: (GearPerkId?) -> Unit = {},
    onSelectFinisherAura: (FinisherAuraStyle) -> Unit = {},
    onSelectHeroTitle: (String?) -> Unit = {},
    onClaimAchievement: (AchievementTemplate) -> Unit = {},
    onUpdateAppearance: (HeroRace, HeroGender, String) -> Unit = { _, _, _ -> },
    onDismiss: () -> Unit,
    onOpenSphereGrid: () -> Unit,
    onOpenTownProfessions: () -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit
) {
    BackHandler(onBack = onDismiss)
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    val equippedPerk = remember(endgameState.equippedPerkId) { GearPerkId.fromId(endgameState.equippedPerkId) }
    val guildRank = remember(hero, endgameState.claimedAchievementIds, endgameState.claimedStoryChapterIds) {
        EndgameCatalog.computeGuildRank(
            hero = hero,
            claimedAchievementsCount = endgameState.claimedAchievementIds.size,
            claimedStoriesCount = endgameState.claimedStoryChapterIds.size
        )
    }
    val stats = remember(hero, activeCreature, equippedPerk, guildRank) {
        SphereGridCatalog.computeStats(hero, activeCreature, equippedPerk, guildRank)
    }
    val heroClass = hero.heroClassEnum()
    val dna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        HeroIdentityCatalog.resolveDna(hero)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Header
                Surface(
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                HeroPortraitAvatar(
                                    hero = hero,
                                    size = 58.dp,
                                    lowGraphicsMode = performanceState.lowGraphicsMode,
                                    showBadges = true
                                )
                                Column {
                                    val titlePrefix = endgameState.equippedTitle?.takeIf { it.isNotBlank() }?.let { "$it • " }.orEmpty()
                                    Text(
                                        text = "${hero.heroName} • Lv.${hero.level}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = "${dna.gender.displayName} ${dna.race.displayName} ${heroClass.displayName} • ${hero.gold}G",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AetherCyan
                                    )
                                    Text(
                                        text = "${titlePrefix}${guildRank.title} • Finisher: ${dna.signatureFinisherTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_character_hub_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close character sheet")
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CharacterHubTab.entries.forEach { tab ->
                                FilterChip(
                                    selected = selectedTab == tab,
                                    onClick = { selectedTab = tab },
                                    label = { Text(tab.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GuildGold,
                                        selectedLabelColor = ObsidianBg
                                    ),
                                    modifier = Modifier.testTag("char_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        CharacterHubTab.SHEET -> {
                            item {
                                val nextLevelXp = hero.level * 100L
                                val xpRatio = (hero.xp.toFloat() / nextLevelXp.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Hero Chronicle & Vitals", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                        Text(heroClass.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Experience", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                            Text("${hero.xp} / $nextLevelXp XP", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                        }
                                        LinearProgressIndicator(
                                            progress = { xpRatio },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = AetherCyan,
                                            trackColor = ObsidianSurfaceHigh
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Combat Attributes", style = MaterialTheme.typography.titleMedium, color = AetherCyan)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("MAX HP", "${stats.maxHp}", EmeraldSage, Modifier.weight(1f))
                                            StatTile("ATK", "${stats.atk}", EmberCoral, Modifier.weight(1f))
                                            StatTile("MAG", "${stats.mag}", AmethystArcane, Modifier.weight(1f))
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatTile("DEF", "${stats.def}", GuildGold, Modifier.weight(1f))
                                            StatTile("SPD", "${stats.spd}", AetherCyan, Modifier.weight(1f))
                                            StatTile("ARENA", "${hero.arenaRating}", EmeraldSage, Modifier.weight(1f))
                                        }
                                        Text(
                                            text = "Includes Class Base + ${hero.unlockedNodeIds.size} Sphere Nodes + Tier ${hero.weaponTier} Weapon + Tier ${hero.charmTier} Charm" +
                                                if (activeCreature != null) " + ${activeCreature.customName}'s Bond" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Sphere Crystals & Progress", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            SpherePill("Sphere Lv: ${hero.sphereLevels}", GuildGold)
                                            SpherePill("Power: ${hero.powerSpheres}", EmberCoral)
                                            SpherePill("Mana: ${hero.manaSpheres}", AetherCyan)
                                            SpherePill("Ability: ${hero.abilitySpheres}", EmeraldSage)
                                            SpherePill("Key: ${hero.keySpheres}", AmethystArcane)
                                        }
                                        Text(
                                            text = "Dungeons Cleared: ${hero.dungeonsCleared} • Arena Wins: ${hero.arenaWins} • Town Tier: ${hero.townTier}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, dna.primaryAccent)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Lineage, Gender & Unique Portrait", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                        Text(
                                            text = "${dna.uniqueLookSummary} • Bonus: ${dna.race.bonusSummary}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AetherCyan
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HeroGender.entries.forEach { gender ->
                                                FilterChip(
                                                    selected = dna.gender == gender,
                                                    onClick = { onUpdateAppearance(dna.race, gender, dna.seedCode) },
                                                    label = { Text(gender.displayName) },
                                                    modifier = Modifier.testTag("hub_gender_${gender.id}")
                                                )
                                            }
                                            HeroRace.entries.forEach { race ->
                                                FilterChip(
                                                    selected = dna.race == race,
                                                    onClick = { onUpdateAppearance(race, dna.gender, dna.seedCode) },
                                                    label = { Text(race.displayName) },
                                                    modifier = Modifier.testTag("hub_race_${race.id}")
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onUpdateAppearance(
                                                    dna.race,
                                                    dna.gender,
                                                    HeroIdentityCatalog.generateUniqueSeedCode(hero.heroName + System.nanoTime())
                                                )
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hub_shuffle_look_button")
                                        ) {
                                            Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Reroll Unique Look & Finisher Crest")
                                        }
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, if (performanceState.lowGraphicsMode) EmeraldSage else ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(20.dp))
                                            Text("Android Lite & AI Graphics Optimizer", style = MaterialTheme.typography.titleMedium, color = AetherCyan)
                                        }
                                        Text(
                                            text = "Device: ${performanceState.hardware.modelLabel} • ${performanceState.hardware.totalRamMb}MB RAM • ${performanceState.hardware.cpuCores} CPU Cores",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GuildGold
                                        )
                                        Text(
                                            text = performanceState.advisorReason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            GraphicsModePreference.entries.forEach { pref ->
                                                FilterChip(
                                                    selected = performanceState.preference == pref,
                                                    onClick = { onSetGraphicsPreference(pref) },
                                                    label = { Text(pref.label) },
                                                    modifier = Modifier.testTag("perf_mode_${pref.name.lowercase()}")
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Active State: Animations ${if (performanceState.animationsEnabled) "ON" else "OFF"} • Graphics ${if (performanceState.lowGraphicsMode) "LOW (Lite)" else "HIGH"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (performanceState.lowGraphicsMode) EmeraldSage else AetherCyan
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                                    imageVector = if (audioState.masterMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = null,
                                                    tint = if (audioState.masterMuted) MaterialTheme.colorScheme.onSurfaceVariant else GuildGold,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column {
                                                    Text("Ambient Music & Zone Audio", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                                    Text(
                                                        text = if (audioState.masterMuted) "All ambient music muted" else "Custom synth soundtrack per zone",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Switch(
                                                checked = !audioState.masterMuted,
                                                onCheckedChange = { onToggleMasterMute() },
                                                modifier = Modifier.testTag("audio_master_switch")
                                            )
                                        }

                                        AmbientMusicZone.entries.forEach { zone ->
                                            val zoneUnmuted = !audioState.mutedZones.contains(zone)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = zone.label,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (!audioState.masterMuted && zoneUnmuted) AetherCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = zone.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Switch(
                                                    checked = zoneUnmuted,
                                                    enabled = !audioState.masterMuted,
                                                    onCheckedChange = { onToggleZoneMute(zone) },
                                                    modifier = Modifier.testTag("audio_zone_${zone.name.lowercase()}")
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Combat & Puzzle Sound Effects (SFX)",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = if (!audioState.masterMuted && !sfxMuted) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "Strikes, skills, finishers, puzzle chimes & spoils cues",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Switch(
                                                checked = !sfxMuted,
                                                enabled = !audioState.masterMuted,
                                                onCheckedChange = { onToggleSfxMute() },
                                                modifier = Modifier.testTag("audio_sfx_switch")
                                            )
                                        }
                                    }
                                }
                            }

                            // Guild Standing, Hero Titles & Finisher Auras
                            item {
                                val unlockedTitles = remember(endgameState.claimedAchievementIds) {
                                    EndgameCatalog.achievements
                                        .filter { endgameState.claimedAchievementIds.contains(it.id) }
                                        .map { it.rewardTitle }
                                }
                                val unlockedAuras = remember(endgameState.claimedAchievementIds) {
                                    EndgameCatalog.unlockedAuras(endgameState.claimedAchievementIds)
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, AmethystArcane)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = GuildGold, modifier = Modifier.size(20.dp))
                                            Text("Guild Standing, Titles & Finisher Auras", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                        }
                                        Text(
                                            text = "Standing: ${guildRank.title} • Spire Best: Floor ${endgameState.spireBestFloor}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AetherCyan
                                        )
                                        Text("Active Hero Title", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            FilterChip(
                                                selected = endgameState.equippedTitle == null,
                                                onClick = { onSelectHeroTitle(null) },
                                                label = { Text("No Title") },
                                                modifier = Modifier.testTag("title_chip_none")
                                            )
                                            unlockedTitles.forEach { title ->
                                                FilterChip(
                                                    selected = endgameState.equippedTitle == title,
                                                    onClick = { onSelectHeroTitle(title) },
                                                    label = { Text(title) },
                                                    modifier = Modifier.testTag("title_chip_${title.lowercase().replace(" ", "_")}")
                                                )
                                            }
                                        }
                                        Text("Victory Finisher Aura", style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            unlockedAuras.forEach { aura ->
                                                FilterChip(
                                                    selected = endgameState.equippedAuraId == aura.id,
                                                    onClick = { onSelectFinisherAura(aura) },
                                                    label = { Text(aura.displayName) },
                                                    modifier = Modifier.testTag("aura_chip_${aura.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Achievements & Milestones
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, GuildGold)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GuildGold, modifier = Modifier.size(20.dp))
                                                Text("Milestones & Auras", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                            }
                                            Text(
                                                text = "${endgameState.claimedAchievementIds.size}/${EndgameCatalog.achievements.size}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldSage
                                            )
                                        }
                                        EndgameCatalog.achievements.forEach { ach ->
                                            val claimed = endgameState.claimedAchievementIds.contains(ach.id)
                                            val earned = EndgameCatalog.isAchievementEarned(
                                                template = ach,
                                                hero = hero,
                                                creatures = creatures,
                                                spireBestFloor = endgameState.spireBestFloor,
                                                claimedStoryCount = endgameState.claimedStoryChapterIds.size
                                            )
                                            Surface(
                                                color = ObsidianSurfaceHigh,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, if (claimed) EmeraldSage else if (earned) GuildGold else ObsidianOutline)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(ach.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                            Text("${ach.categoryLabel} • ${ach.description}", style = MaterialTheme.typography.bodySmall)
                                                        }
                                                        Icon(
                                                            imageVector = if (claimed) Icons.Rounded.CheckCircle else if (earned) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                                            contentDescription = null,
                                                            tint = if (claimed) EmeraldSage else if (earned) GuildGold else ObsidianOutline
                                                        )
                                                    }
                                                    val auraNote = ach.unlockedAuraId?.let { id ->
                                                        " • Aura: ${FinisherAuraStyle.fromId(id).displayName}"
                                                    }.orEmpty()
                                                    Text(
                                                        text = "Title: '${ach.rewardTitle}' • +${ach.rewardGold}G, +${ach.rewardAp} AP$auraNote",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = AetherCyan
                                                    )
                                                    if (!claimed) {
                                                        Button(
                                                            onClick = { onClaimAchievement(ach) },
                                                            enabled = earned,
                                                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(48.dp)
                                                                .testTag("claim_ach_${ach.id}")
                                                        ) {
                                                            Text(if (earned) "Claim Milestone (+${ach.rewardGold}G, +${ach.rewardAp} AP)" else "Locked")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CharacterHubTab.SKILLS -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Awakened Combat Skills",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = "Signature Burst: ${stats.highestSkillTitle} • Combat Skill Power x${String.format("%.2f", stats.skillPowerMultiplier)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                            }
                            val unlockedSkillNodes = SphereGridCatalog.nodes.filter {
                                hero.unlockedNodeIds.contains(it.id) && it.unlockedAbility != null
                            }
                            if (unlockedSkillNodes.isEmpty()) {
                                item {
                                    Text(
                                        text = "Primary Skill: ${heroClass.primaryAbility}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            } else {
                                items(unlockedSkillNodes, key = { it.id }) { node ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, EmeraldSage)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(24.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(node.unlockedAbility.orEmpty(), style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = "${node.branch} • ${node.abilityDescription.orEmpty()}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val unlockedEvolutions = SphereGridCatalog.skillUpgrades.filter {
                                hero.unlockedNodeIds.contains(it.id)
                            }
                            if (unlockedEvolutions.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "High-Tier Skill Evolutions",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmethystArcane,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(unlockedEvolutions, key = { it.id }) { upg ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, AmethystArcane)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(upg.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = upg.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            val unlockedDrops = BattleLootCatalog.unlockedClassSkills(hero)
                            val unlockedBeastDrops = BattleLootCatalog.unlockedBeastSkills(hero)
                            if (unlockedDrops.isNotEmpty() || unlockedBeastDrops.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Battle-Acquired Class & Beast Skills",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AetherCyan,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(unlockedDrops, key = { it.id }) { drop ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, AetherCyan)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${drop.title} (Class Loot)", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(drop.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                                items(unlockedBeastDrops, key = { it.id }) { bSkill ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, EmeraldSage)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Pets, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${bSkill.title} (Beast Skill)", style = MaterialTheme.typography.titleSmall, color = EmeraldSage)
                                                Text(bSkill.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }

                            val lockedSkillNodes = SphereGridCatalog.nodes.filter {
                                !hero.unlockedNodeIds.contains(it.id) && it.unlockedAbility != null
                            }
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Locked Sphere Grid Skills", style = MaterialTheme.typography.titleMedium, color = AetherCyan)
                                    OutlinedButton(
                                        onClick = {
                                            onDismiss()
                                            onOpenSphereGrid()
                                        },
                                        modifier = Modifier.testTag("char_open_grid_button")
                                    ) {
                                        Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open Grid")
                                    }
                                }
                            }
                            items(lockedSkillNodes, key = { it.id }) { node ->
                                val reqs = SphereGridCatalog.missingRequirementsForNode(hero, node)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${node.unlockedAbility} (${node.branch})", style = MaterialTheme.typography.titleSmall)
                                            Text(node.abilityDescription.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (reqs.isNotEmpty()) {
                                                Text(
                                                    text = "Needs: ${reqs.joinToString(" • ")}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmberCoral
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CharacterHubTab.PROFESSIONS -> {
                            items(ProfessionType.entries, key = { it.name }) { profession ->
                                val xp = GameWorldCatalog.professionXpFor(hero, profession)
                                val profLv = GameWorldCatalog.professionLevel(xp)
                                val progress = (xp % 40L).toFloat() / 40f

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(profession.displayName, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                                Text(
                                                    text = "Master: ${profession.masterName} • Trainer: ${profession.trainerName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = AetherCyan
                                                )
                                            }
                                            Text("Lv.$profLv", style = MaterialTheme.typography.titleMedium, color = EmeraldSage)
                                        }
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            color = AetherCyan,
                                            trackColor = ObsidianSurfaceHigh
                                        )
                                        Text(profession.specialty, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onTrainWithTrainer(profession) },
                                                enabled = hero.gold >= 35L,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Train (35G)")
                                            }
                                            Button(
                                                onClick = {
                                                    onDismiss()
                                                    onOpenTownProfessions()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Watch Master")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CharacterHubTab.EQUIPMENT -> {
                            item {
                                Text(
                                    text = "Equipped Gear — Improve Directly Using Professions",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GuildGold
                                )
                            }

                            val weaponInfo = GameWorldCatalog.weaponGearInfo(heroClass, hero.weaponTier)
                            val weaponRecipe = GameWorldCatalog.craftRecipes.first { it.id == "forge_weapon" }
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.Build,
                                    title = weaponInfo.name,
                                    slotLabel = weaponInfo.slot,
                                    statLine = weaponInfo.statLine,
                                    professionHint = weaponInfo.upgradeHint,
                                    recipe = weaponRecipe,
                                    hero = hero,
                                    isMaxed = hero.weaponTier >= 10L,
                                    actionLabel = "Temper (${weaponRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_weapon",
                                    onUpgrade = { onCraftRecipe(weaponRecipe) }
                                )
                            }

                            val charmInfo = GameWorldCatalog.charmGearInfo(hero.charmTier)
                            val charmRecipe = GameWorldCatalog.craftRecipes.first { it.id == "inscribe_charm" }
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.Shield,
                                    title = charmInfo.name,
                                    slotLabel = charmInfo.slot,
                                    statLine = charmInfo.statLine,
                                    professionHint = charmInfo.upgradeHint,
                                    recipe = charmRecipe,
                                    hero = hero,
                                    isMaxed = hero.charmTier >= 10L,
                                    actionLabel = "Inscribe (${charmRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_charm",
                                    onUpgrade = { onCraftRecipe(charmRecipe) }
                                )
                            }

                            val elixirRecipe = GameWorldCatalog.craftRecipes.first { it.id == "brew_elixir" }
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.LocalHospital,
                                    title = "Alchemical Elixir Belt (${hero.potionsCount} Elixirs)",
                                    slotLabel = "Combat Belt",
                                    statLine = "Restores 38% Max HP in real-time combat",
                                    professionHint = "Alchemy: Brew Sunlit Elixir (+2 Elixirs)",
                                    recipe = elixirRecipe,
                                    hero = hero,
                                    isMaxed = false,
                                    actionLabel = "Brew (${elixirRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_elixirs",
                                    onUpgrade = { onCraftRecipe(elixirRecipe) }
                                )
                            }

                            val crestRecipe = GameWorldCatalog.craftRecipes.first { it.id == "upgrade_companion_crest" }
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.Pets,
                                    title = if (activeCreature != null) "${activeCreature.customName}'s Harness" else "No Active Companion",
                                    slotLabel = "Companion Gear",
                                    statLine = if (activeCreature != null) {
                                        "Lv.${activeCreature.level} • ATK ${activeCreature.baseAtk} • DEF ${activeCreature.baseDef} • Bond ${activeCreature.bond}%"
                                    } else {
                                        "Select a companion in the Beasts tab first"
                                    },
                                    professionHint = "Beast-Taming: Craft Companion Crest (+3 ATK, +3 DEF, +8% Bond)",
                                    recipe = crestRecipe,
                                    hero = hero,
                                    isMaxed = activeCreature == null,
                                    maxLabel = "No Beast",
                                    actionLabel = "Craft (${crestRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_companion",
                                    onUpgrade = { onCraftRecipe(crestRecipe) }
                                )
                            }

                            item {
                                Text(
                                    text = "Build Synergy Gear Perks (Equip 1 Active)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AmethystArcane,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }

                            items(GearPerkId.entries, key = { it.id }) { perk ->
                                val unlocked = EndgameCatalog.isPerkUnlocked(
                                    perk = perk,
                                    hero = hero,
                                    creatures = creatures,
                                    spireBestFloor = endgameState.spireBestFloor
                                )
                                val isEquipped = equippedPerk == perk
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) EmeraldSage else if (unlocked) AmethystArcane else ObsidianOutline)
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
                                                Text(perk.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(perk.subtitle, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                            }
                                            Icon(
                                                imageVector = if (isEquipped) Icons.Rounded.CheckCircle else if (unlocked) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (isEquipped) EmeraldSage else if (unlocked) AmethystArcane else ObsidianOutline
                                            )
                                        }
                                        Text(perk.description, style = MaterialTheme.typography.bodySmall)
                                        Button(
                                            onClick = { onSelectGearPerk(if (isEquipped) null else perk) },
                                            enabled = unlocked,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isEquipped) ObsidianSurfaceHigh else AmethystArcane,
                                                contentColor = if (isEquipped) EmeraldSage else ObsidianBg
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("equip_perk_${perk.id}")
                                        ) {
                                            Text(
                                                when {
                                                    !unlocked -> "Unlock: ${perk.unlockRequirementLabel}"
                                                    isEquipped -> "Equipped (Tap to Unequip)"
                                                    else -> "Equip Synergy Perk"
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
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = color)
        }
    }
}

@Composable
private fun SpherePill(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun EquipmentUpgradeCard(
    icon: ImageVector,
    title: String,
    slotLabel: String,
    statLine: String,
    professionHint: String,
    recipe: CraftRecipe,
    hero: HeroProfile,
    isMaxed: Boolean,
    maxLabel: String = "MAX",
    actionLabel: String,
    testTag: String,
    onUpgrade: () -> Unit
) {
    val profLv = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(hero, recipe.profession))
    val canCraft = !isMaxed && profLv >= recipe.requiredProfLevel && hero.gold >= recipe.goldCost

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = slotLabel, tint = GuildGold, modifier = Modifier.size(26.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(slotLabel, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                    Text(title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                    Text(statLine, style = MaterialTheme.typography.bodySmall, color = EmeraldSage)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$professionHint (Your ${recipe.profession.displayName} Lv.$profLv)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onUpgrade,
                    enabled = canCraft,
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(if (isMaxed) maxLabel else actionLabel)
                }
            }
        }
    }
}
