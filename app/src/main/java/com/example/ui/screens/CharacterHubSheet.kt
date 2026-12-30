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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import com.example.audio.AmbientAudioState
import com.example.audio.AmbientMusicZone
import com.example.data.EndgameProgressionState
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.model.AchievementTemplate
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import androidx.compose.foundation.layout.heightIn
import com.example.model.CraftRecipe
import com.example.model.EndgameCatalog
import com.example.model.EquipmentBreakthroughQuest
import com.example.model.EquipmentQuality
import com.example.model.EquipmentSlot
import com.example.model.FinisherAuraStyle
import com.example.model.GameWorldCatalog
import com.example.model.GearDisplayInfo
import com.example.model.GearPerkId
import com.example.model.CharacterAppearanceBus
import com.example.model.CharacterAppearanceStore
import com.example.model.GuildQuestCatalog
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.HeroRace
import com.example.model.ProfessionType
import com.example.model.SphereGridCatalog
import com.example.model.StageRatingCatalog
import com.example.ui.components.HeroPortraitAvatar
import com.example.ui.components.SkillCapBadge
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
    onToggleHintsEnabled: (Boolean) -> Unit = {},
    onDismiss: () -> Unit,
    onOpenSphereGrid: () -> Unit,
    onOpenTownProfessions: () -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit,
    onStartQualityQuest: (EquipmentBreakthroughQuest) -> Unit = {},
    onStartBeginnerCombatTest: () -> Unit = {},
    onDeleteSavePermanently: () -> Unit = {}
) {
    BackHandler(onBack = onDismiss)
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var confirmDeleteSave by remember { mutableStateOf(false) }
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
    val context = LocalContext.current
    val appearanceRev by CharacterAppearanceBus.revision.collectAsState()
    val appearanceStore = remember(context, hero.userId) {
        CharacterAppearanceStore(context, hero.userId)
    }
    val customLook = remember(appearanceStore, appearanceRev) {
        appearanceStore.load()
    }
    val heroClass = hero.heroClassEnum()
    val dna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds, customLook) {
        HeroIdentityCatalog.resolveDna(hero, customLook)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        if (confirmDeleteSave) {
            AlertDialog(
                onDismissRequest = { confirmDeleteSave = false },
                containerColor = ObsidianSurface,
                title = { Text("Permanently Delete Save Data?", color = EmberCoral) },
                text = {
                    Text(
                        "This permanently deletes ${hero.heroName} and all linked cloud and on-device save data (companions, villagers, journal, and local caches). This action cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            confirmDeleteSave = false
                            onDismiss()
                            onDeleteSavePermanently()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hub_confirm_permanent_delete_save")
                    ) {
                        Text("Delete Permanently")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { confirmDeleteSave = false },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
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
                                        text = "${dna.gender.displayName} ${dna.race.displayName} ${SphereGridCatalog.displayClassTitle(hero)} • ${hero.gold}G",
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
                                        val originRoll = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
                                            StageRatingCatalog.resolveStartingStage(hero)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Origin Roll: ${originRoll.affinity.label}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GuildGold
                                                )
                                                Text(
                                                    text = originRoll.affinity.summary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            StageRatingBadge(rating = originRoll.rating)
                                        }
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
                                        val wq = GameWorldCatalog.qualityForTier(hero.weaponTier)
                                        val ws = GameWorldCatalog.subTierInQuality(hero.weaponTier)
                                        val cq = GameWorldCatalog.qualityForTier(hero.charmTier)
                                        val cs = GameWorldCatalog.subTierInQuality(hero.charmTier)
                                        Text(
                                            text = "Includes Class Base + ${hero.unlockedNodeIds.size} Sphere Nodes + ${wq.displayName} T$ws Weapon + ${cq.displayName} T$cs Charm" +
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
                                            text = "Active State: Animations ${if (performanceState.animationsEnabled) "ON" else "OFF"} • Graphics ${if (performanceState.lowGraphicsMode) "LOW (Lite)" else "HIGH"} • API: ${performanceState.hardware.graphicsApi.label}",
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

                            item {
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
                                            Text(
                                                text = "Show Helpful Screen Hints",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = AetherCyan
                                            )
                                            Text(
                                                text = if (endgameState.hintsEnabled) {
                                                    "Tips appear across tabs until dismissed with ×"
                                                } else {
                                                    "All screen hints hidden for a clean HUD"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Switch(
                                            checked = endgameState.hintsEnabled,
                                            onCheckedChange = onToggleHintsEnabled,
                                            modifier = Modifier.testTag("hints_enabled_switch")
                                        )
                                    }
                                }
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.65f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Save Data & Account Deletion",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EmberCoral
                                        )
                                        Text(
                                            text = "Permanently erase your hero, companions, villager memories, journal, and on-device save cache (Google Play Data Deletion control).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = { confirmDeleteSave = true },
                                            border = BorderStroke(1.2.dp, EmberCoral),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("hub_delete_save_permanently")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteForever,
                                                contentDescription = null,
                                                tint = EmberCoral,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Permanently Delete Save Data", color = EmberCoral)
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
                                val skillRating = remember(hero, activeCreature, equippedPerk, guildRank) {
                                    SphereGridCatalog.evaluateSkillPlatform(
                                        profile = hero,
                                        activeCreature = activeCreature,
                                        equippedPerk = equippedPerk,
                                        guildRank = guildRank
                                    )
                                }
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
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = null,
                                                    tint = GuildGold,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "Guild Skill Platform Rating",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = GuildGold
                                                )
                                            }
                                            StageRatingBadge(rating = skillRating.overallRating)
                                        }
                                        StageSubLevelMeter(
                                            rating = skillRating.overallRating,
                                            stepProgress = skillRating.stepProgress,
                                            progressDetail = "Score ${skillRating.totalScore} pts • ${skillRating.unlockedSkillCount} Active Skills"
                                        )
                                        Text(
                                            text = "F -> E -> D -> C -> B -> A -> S -> SS -> SSS (Low • Mid • Late • Peak)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Origin Roll: ${skillRating.startingStageRoll.summaryLine}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AetherCyan
                                        )
                                        Text(
                                            text = "Dummy Trial: ${skillRating.dummyTrialRating?.fullLabel ?: "Unassessed (Trial Pending)"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSage
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Combat Output", style = MaterialTheme.typography.labelSmall)
                                                Text("${skillRating.combatPowerScore}", style = MaterialTheme.typography.labelSmall, color = EmberCoral)
                                            }
                                            LinearProgressIndicator(
                                                progress = { (skillRating.combatPowerScore / 350f).coerceIn(0.08f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = EmberCoral,
                                                trackColor = ObsidianBg
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Skill Repertoire", style = MaterialTheme.typography.labelSmall)
                                                Text("${skillRating.skillRepertoireScore}", style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                                            }
                                            LinearProgressIndicator(
                                                progress = { (skillRating.skillRepertoireScore / 350f).coerceIn(0.08f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = AmethystArcane,
                                                trackColor = ObsidianBg
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Tactical Readiness", style = MaterialTheme.typography.labelSmall)
                                                Text("${skillRating.tacticalReadinessScore}", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                            }
                                            LinearProgressIndicator(
                                                progress = { (skillRating.tacticalReadinessScore / 350f).coerceIn(0.08f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = AetherCyan,
                                                trackColor = ObsidianBg
                                            )
                                        }
                                        Text(
                                            text = skillRating.guildAppraisalNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Next Milestone: ${skillRating.nextMilestoneTip}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GuildGold
                                        )
                                        Button(
                                            onClick = {
                                                onDismiss()
                                                onStartBeginnerCombatTest()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("skills_test_dummy_button")
                                        ) {
                                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (skillRating.dummyTrialRating == null) {
                                                    "Take Guild Dummy Combat Test"
                                                } else {
                                                    "Spar Guild Dummy (Re-Rate Skills)"
                                                }
                                            )
                                        }
                                    }
                                }
                            }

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
                                    val starterEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = 1,
                                        maxStageRank = 16
                                    )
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
                                                Text(heroClass.primaryAbility, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = starterEval.efficiencyNote,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (starterEval.isAtMaxCap) EmberCoral else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            SkillCapBadge(eval = starterEval)
                                        }
                                    }
                                }
                            } else {
                                items(unlockedSkillNodes, key = { it.id }) { node ->
                                    val nodeBaseRank = when (node.type) {
                                        com.example.model.SphereNodeType.PARAGON -> 14
                                        com.example.model.SphereNodeType.NEXUS -> 10
                                        com.example.model.SphereNodeType.SKILL -> 5
                                        else -> 1
                                    }
                                    val nodeEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = nodeBaseRank,
                                        maxStageRank = SphereGridCatalog.maxStageRankForNode(node),
                                        linkedProfession = node.requiredProfession
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, if (nodeEval.isAtMaxCap) EmberCoral else EmeraldSage)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(24.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(node.unlockedAbility.orEmpty(), style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = "${node.branch} • ${node.abilityDescription.orEmpty()}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = nodeEval.efficiencyNote,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (nodeEval.isAtMaxCap) EmberCoral else AetherCyan
                                                )
                                            }
                                            SkillCapBadge(eval = nodeEval)
                                        }
                                    }
                                }
                            }

                            val activeAscension = SphereGridCatalog.ascensionClassFor(hero)
                            val unlockedEvolvedSkills = if (activeAscension != null) {
                                SphereGridCatalog.evolvedNodesFor(activeAscension).filter {
                                    hero.unlockedNodeIds.contains(it.id) && it.unlockedAbility != null
                                }
                            } else {
                                emptyList()
                            }
                            if (unlockedEvolvedSkills.isNotEmpty() && activeAscension != null) {
                                item {
                                    Text(
                                        text = "${activeAscension.displayName} Evolved Arts",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmethystArcane,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(unlockedEvolvedSkills, key = { it.id }) { node ->
                                    val evoNodeEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = when (node.type) {
                                            com.example.model.SphereNodeType.NEXUS -> 24
                                            com.example.model.SphereNodeType.PARAGON -> 20
                                            else -> 16
                                        },
                                        maxStageRank = SphereGridCatalog.maxStageRankForNode(node)
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, GuildGold)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(node.unlockedAbility.orEmpty(), style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = "${node.branch} • ${node.abilityDescription.orEmpty()}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = evoNodeEval.efficiencyNote,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AetherCyan
                                                )
                                            }
                                            SkillCapBadge(eval = evoNodeEval)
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
                                    val evoEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = when {
                                            upg.tier >= 4 -> 18
                                            upg.tier == 3 -> 12
                                            else -> 7
                                        },
                                        maxStageRank = SphereGridCatalog.maxStageRankForUpgrade(upg),
                                        linkedProfession = upg.requiredProfession
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, if (evoEval.isAtMaxCap) EmberCoral else AmethystArcane)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(upg.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(
                                                    text = upg.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = evoEval.efficiencyNote,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (evoEval.isAtMaxCap) EmberCoral else AetherCyan
                                                )
                                            }
                                            SkillCapBadge(eval = evoEval)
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
                                    val dropEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = 10,
                                        maxStageRank = 30
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, if (dropEval.isAtMaxCap) EmberCoral else AetherCyan)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("${drop.title} (Class Loot)", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                                Text(drop.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(dropEval.efficiencyNote, style = MaterialTheme.typography.labelSmall, color = if (dropEval.isAtMaxCap) EmberCoral else AetherCyan)
                                            }
                                            SkillCapBadge(eval = dropEval)
                                        }
                                    }
                                }
                                items(unlockedBeastDrops, key = { it.id }) { bSkill ->
                                    val beastEval = SphereGridCatalog.evaluateIndividualSkill(
                                        profile = hero,
                                        baseRank = 8,
                                        maxStageRank = 26,
                                        linkedProfession = ProfessionType.BEAST_TAMING
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                        border = BorderStroke(1.dp, if (beastEval.isAtMaxCap) EmberCoral else EmeraldSage)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Pets, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(22.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("${bSkill.title} (Beast Skill)", style = MaterialTheme.typography.titleSmall, color = EmeraldSage)
                                                Text(bSkill.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(beastEval.efficiencyNote, style = MaterialTheme.typography.labelSmall, color = if (beastEval.isAtMaxCap) EmberCoral else AetherCyan)
                                            }
                                            SkillCapBadge(eval = beastEval)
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
                                val profRating = StageRatingCatalog.forProfessionXp(xp)
                                val stepProgress = StageRatingCatalog.professionProgressFraction(xp)
                                val xpIntoStep = StageRatingCatalog.professionXpIntoStep(xp)

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, Color(profRating.stage.colorHex).copy(alpha = 0.65f))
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
                                            StageRatingBadge(rating = profRating)
                                        }
                                        StageSubLevelMeter(
                                            rating = profRating,
                                            stepProgress = stepProgress,
                                            progressDetail = "$xpIntoStep/${StageRatingCatalog.XP_PER_PROFESSION_STEP} XP"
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
                                    text = "Equipped Gear & Quality Ladder",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GuildGold
                                )
                            }

                            item {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
                                    border = BorderStroke(1.dp, ObsidianOutline)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Quality Tiers: Common -> Celestial (10 Tiers per Quality • Ceiling Rank 70)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AetherCyan
                                        )
                                        Text(
                                            text = "Reach Tier 10/10 of a Quality to trigger its Breakthrough Quest and unlock the next Quality tier.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val wQuality = GameWorldCatalog.qualityForTier(hero.weaponTier)
                                            val cQuality = GameWorldCatalog.qualityForTier(hero.charmTier)
                                            EquipmentQuality.entries.forEach { q ->
                                                val isActive = q == wQuality || q == cQuality
                                                val qColor = qualityColor(q)
                                                Surface(
                                                    color = if (isActive) qColor.copy(alpha = 0.22f) else ObsidianBg,
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (isActive) qColor else ObsidianOutline
                                                    )
                                                ) {
                                                    Text(
                                                        text = q.displayName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isActive) qColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val weaponInfo = GameWorldCatalog.weaponGearInfo(heroClass, hero.weaponTier)
                            val weaponRecipe = GameWorldCatalog.craftRecipes.first { it.id == "forge_weapon" }
                            val weaponQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.Build,
                                    title = weaponInfo.name,
                                    slotLabel = weaponInfo.slot,
                                    statLine = weaponInfo.statLine,
                                    professionHint = weaponInfo.upgradeHint,
                                    recipe = weaponRecipe,
                                    hero = hero,
                                    isMaxed = GameWorldCatalog.isMaxEquipmentTier(hero.weaponTier) || weaponQuest != null,
                                    maxLabel = if (weaponQuest != null) "Quest Ready" else "CELESTIAL MAX",
                                    actionLabel = "Temper (${weaponRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_weapon",
                                    gearInfo = weaponInfo,
                                    breakthroughQuest = weaponQuest,
                                    onStartBreakthroughQuest = { quest ->
                                        onDismiss()
                                        onStartQualityQuest(quest)
                                    },
                                    questTestTag = "quality_quest_weapon",
                                    onUpgrade = { onCraftRecipe(weaponRecipe) }
                                )
                            }

                            val charmInfo = GameWorldCatalog.charmGearInfo(hero.charmTier)
                            val charmRecipe = GameWorldCatalog.craftRecipes.first { it.id == "inscribe_charm" }
                            val charmQuest = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)
                            item {
                                EquipmentUpgradeCard(
                                    icon = Icons.Rounded.Shield,
                                    title = charmInfo.name,
                                    slotLabel = charmInfo.slot,
                                    statLine = charmInfo.statLine,
                                    professionHint = charmInfo.upgradeHint,
                                    recipe = charmRecipe,
                                    hero = hero,
                                    isMaxed = GameWorldCatalog.isMaxEquipmentTier(hero.charmTier) || charmQuest != null,
                                    maxLabel = if (charmQuest != null) "Quest Ready" else "CELESTIAL MAX",
                                    actionLabel = "Inscribe (${charmRecipe.goldCost}G)",
                                    testTag = "equip_upgrade_charm",
                                    gearInfo = charmInfo,
                                    breakthroughQuest = charmQuest,
                                    onStartBreakthroughQuest = { quest ->
                                        onDismiss()
                                        onStartQualityQuest(quest)
                                    },
                                    questTestTag = "quality_quest_charm",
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
    gearInfo: GearDisplayInfo? = null,
    breakthroughQuest: EquipmentBreakthroughQuest? = null,
    onStartBreakthroughQuest: (EquipmentBreakthroughQuest) -> Unit = {},
    questTestTag: String = "",
    onUpgrade: () -> Unit
) {
    val profLv = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(hero, recipe.profession))
    val canCraft = !isMaxed && profLv >= recipe.requiredProfLevel && hero.gold >= recipe.goldCost
    val qColor = gearInfo?.let { qualityColor(it.quality) } ?: GuildGold

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(if (breakthroughQuest != null) 1.5.dp else 1.dp, if (breakthroughQuest != null) qColor else ObsidianOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = slotLabel, tint = qColor, modifier = Modifier.size(26.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(slotLabel, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        if (gearInfo != null) {
                            Surface(
                                color = qColor.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, qColor)
                            ) {
                                Text(
                                    text = "${gearInfo.quality.displayName.uppercase()} • ${gearInfo.subTier}/${gearInfo.tiersPerQuality}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = qColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(title, style = MaterialTheme.typography.titleSmall, color = qColor)
                    Text(statLine, style = MaterialTheme.typography.bodySmall, color = EmeraldSage)
                }
            }
            if (gearInfo != null) {
                LinearProgressIndicator(
                    progress = { gearInfo.subTier.toFloat() / gearInfo.tiersPerQuality.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = qColor,
                    trackColor = ObsidianSurfaceHigh
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$professionHint (${recipe.profession.displayName} Lv.$profLv)",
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
            // Uncompleted quests are intentionally hidden outside the Live Quest Tracker.
        }
    }
}

private fun qualityColor(quality: EquipmentQuality): Color = when (quality) {
    EquipmentQuality.COMMON -> Color(0xFFB8C2D1)
    EquipmentQuality.UNCOMMON -> EmeraldSage
    EquipmentQuality.RARE -> AetherCyan
    EquipmentQuality.EPIC -> AmethystArcane
    EquipmentQuality.LEGENDARY -> GuildGold
    EquipmentQuality.MYTHIC -> EmberCoral
    EquipmentQuality.CELESTIAL -> Color(0xFFFFD875)
}
