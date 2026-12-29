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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.HeroProfile
import com.example.model.MountAndTravelState
import com.example.model.MountAndWorldMapCatalog
import com.example.model.MountGearItem
import com.example.model.MountRaceCup
import com.example.model.MountRaceEvent
import com.example.model.MountSpec
import com.example.model.MountUpgradeKind
import com.example.model.NomadStoryProgress
import com.example.model.WorldMapNode
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

enum class WorldHubTab(val label: String) {
    WORLD_MAP("World Map"),
    STABLES("Mounts & Rides"),
    GEAR_TUNE("Gear & Tune"),
    RACE_CUPS("Race Cups")
}

private data class MountTutorialStep(
    val title: String,
    val body: String,
    val recommendedTab: WorldHubTab
)

private val mountTutorialSteps = listOf(
    MountTutorialStep(
        title = "1/5 • Fast Travel Between Towns",
        body = "Tap any unlocked town on the World Map Canvas (Oakhaven, Timberwind, Moonbrook, and story-unlocked cities) then press Fast Travel Now to warp instantly with bonus Gold and Mount XP.",
        recommendedTab = WorldHubTab.WORLD_MAP
    ),
    MountTutorialStep(
        title = "2/5 • Animals, Monsters, Vehicles & Mythic Rides",
        body = "Switch between horses, stags, sabertooth tigers, winged drakes, griffins, magitek walkers, hover-skiffs, armored buggies, and the Celestial Star-Kirin in Mounts & Rides.",
        recommendedTab = WorldHubTab.STABLES
    ),
    MountTutorialStep(
        title = "3/5 • Levels & Rider Proficiency",
        body = "Every Fast Travel and NPC Race grants Mount XP + Rider Proficiency XP. As your Proficiency advances (D Novice → SSS Mythic Bond), your mount gets faster and pays extra Travel Gold.",
        recommendedTab = WorldHubTab.STABLES
    ),
    MountTutorialStep(
        title = "4/5 • Equipment Slots & Mechanical Tune-Ups",
        body = "Equip Saddle/Cockpit, Shoes/Thrusters, and Barding/Plating in Gear & Tune, and invest Gold into Stride, Stamina Core, and Gyro Handling upgrades.",
        recommendedTab = WorldHubTab.GEAR_TUNE
    ),
    MountTutorialStep(
        title = "5/5 • NPC Skill Cups & Circuit Events",
        body = "Enter 3-lane races against named NPC riders! Shift lanes to hit ⚡ Boost Pads, dodge ▲ Hazards, tap TURBO! with stamina, and win Cups for Trophy Gear.",
        recommendedTab = WorldHubTab.RACE_CUPS
    )
)

/**
 * Compact Town Square banner showing active location, equipped ride, proficiency & quick launch buttons.
 */
@Composable
fun WorldMapMountBannerCard(
    mountState: MountAndTravelState,
    onOpenMapTab: () -> Unit,
    onOpenStablesOrRace: (WorldHubTab) -> Unit
) {
    val activeNode = remember(mountState.currentMapNodeId) {
        MountAndWorldMapCatalog.nodeById(mountState.currentMapNodeId)
    }
    val activeStats = mountState.activeMountStats()

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.5.dp, AetherCyan.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_map_mount_banner_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Map, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(18.dp))
                        Text(
                            text = "World Map & Stables",
                            style = MaterialTheme.typography.titleSmall,
                            color = AetherCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Stationed: ${activeNode.name} • Cups Won: ${mountState.wonCupIds.size}/3",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(activeNode.accentHex)
                    )
                    Text(
                        text = "Ride: ${activeStats.mount.name} (${activeStats.mount.category.displayName} Lv.${activeStats.level}) • ${activeStats.profRank.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GuildGold
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenMapTab,
                    colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("banner_open_world_map")
                ) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Fast Travel", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onOpenStablesOrRace(WorldHubTab.RACE_CUPS) },
                    border = BorderStroke(1.2.dp, GuildGold),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("banner_open_mount_racing")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GuildGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Mounts & Cups", color = GuildGold, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorldMapAndMountsDialog(
    hero: HeroProfile,
    mountState: MountAndTravelState,
    storyProgress: NomadStoryProgress,
    initialTab: WorldHubTab = WorldHubTab.WORLD_MAP,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onDismiss: () -> Unit,
    onFastTravel: (WorldMapNode) -> Unit,
    onSelectOrUnlockMount: (MountSpec) -> Unit,
    onUpgradeMountStat: (String, MountUpgradeKind) -> Unit,
    onBuyOrEquipGear: (MountGearItem) -> Unit,
    onLaunchCup: (MountRaceCup) -> Unit,
    onLaunchEvent: (MountRaceEvent) -> Unit,
    onMarkTutorialDone: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showTutorial by remember(mountState.tutorialCompleted) { mutableStateOf(!mountState.tutorialCompleted) }
    var tutStepIdx by remember { mutableIntStateOf(0) }
    val activeStats = mountState.activeMountStats()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.8.dp, AetherCyan),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .testTag("world_map_mounts_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("World Travel & Mount Guild", style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${activeStats.mount.name} Lv.${activeStats.level} • ${activeStats.profRank.label} • ${hero.gold}G",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    OutlinedButton(
                        onClick = { showTutorial = !showTutorial },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(48.dp).testTag("toggle_mount_tutorial_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = "Toggle travel guide", tint = EmeraldSage, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Guide", color = EmeraldSage, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_world_map_mounts")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close World Map & Mounts")
                    }
                }

                // Interactive Step-by-Step Guided Tutorial Card
                if (showTutorial) {
                    val step = mountTutorialSteps[tutStepIdx]
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.3.dp, EmeraldSage),
                        modifier = Modifier.fillMaxWidth().testTag("mount_world_tutorial_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(16.dp))
                                Text(step.title, style = MaterialTheme.typography.labelLarge, color = EmeraldSage, fontWeight = FontWeight.Bold)
                            }
                            Text(step.body, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        selectedTab = step.recommendedTab
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Open ${step.recommendedTab.label}", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = {
                                        if (tutStepIdx < mountTutorialSteps.lastIndex) {
                                            tutStepIdx++
                                            selectedTab = mountTutorialSteps[tutStepIdx].recommendedTab
                                        } else {
                                            onMarkTutorialDone()
                                            showTutorial = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("mount_tutorial_next_button")
                                ) {
                                    Text(if (tutStepIdx < mountTutorialSteps.lastIndex) "Next Step" else "Got It!", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Hub Navigation Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorldHubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            leadingIcon = {
                                Icon(
                                    imageVector = when (tab) {
                                        WorldHubTab.WORLD_MAP -> Icons.Rounded.Map
                                        WorldHubTab.STABLES -> Icons.Rounded.Pets
                                        WorldHubTab.GEAR_TUNE -> Icons.Rounded.Build
                                        WorldHubTab.RACE_CUPS -> Icons.Rounded.EmojiEvents
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GuildGold,
                                selectedLabelColor = ObsidianBg,
                                selectedLeadingIconColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("world_hub_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                when (selectedTab) {
                    WorldHubTab.WORLD_MAP -> WorldMapFastTravelTab(
                        hero = hero,
                        mountState = mountState,
                        storyProgress = storyProgress,
                        animationsEnabled = animationsEnabled,
                        lowGraphicsMode = lowGraphicsMode,
                        onFastTravel = onFastTravel
                    )
                    WorldHubTab.STABLES -> MountStablesTab(
                        hero = hero,
                        mountState = mountState,
                        onSelectOrUnlockMount = onSelectOrUnlockMount
                    )
                    WorldHubTab.GEAR_TUNE -> MountGearAndTuneTab(
                        hero = hero,
                        mountState = mountState,
                        onUpgradeMountStat = onUpgradeMountStat,
                        onBuyOrEquipGear = onBuyOrEquipGear
                    )
                    WorldHubTab.RACE_CUPS -> MountRacingCupsTab(
                        mountState = mountState,
                        onLaunchCup = onLaunchCup,
                        onLaunchEvent = onLaunchEvent
                    )
                }
            }
        }
    }
}
