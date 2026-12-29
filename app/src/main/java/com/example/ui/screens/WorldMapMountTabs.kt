package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.HeroProfile
import com.example.model.MountAndTravelState
import com.example.model.MountAndWorldMapCatalog
import com.example.model.MountCategory
import com.example.model.MountGearItem
import com.example.model.MountGearSlot
import com.example.model.MountRaceCup
import com.example.model.MountRaceEvent
import com.example.model.MountSpec
import com.example.model.MountUpgradeKind
import com.example.model.NomadStoryProgress
import com.example.model.WorldMapNode
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorldMapFastTravelTab(
    hero: HeroProfile,
    mountState: MountAndTravelState,
    storyProgress: NomadStoryProgress,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onFastTravel: (WorldMapNode) -> Unit
) {
    var selectedNodeId by remember(mountState.currentMapNodeId) {
        mutableStateOf(mountState.currentMapNodeId)
    }
    val selectedNode = remember(selectedNodeId) {
        MountAndWorldMapCatalog.nodeById(selectedNodeId)
    }
    val selectedUnlocked = mountState.isNodeUnlocked(selectedNode, storyProgress)
    val selectedVisited = mountState.hasVisited(selectedNode.id)
    val isCurrentStation = mountState.currentMapNodeId == selectedNode.id
    val canAfford = hero.gold >= selectedNode.fastTravelCostGold
    val canFastTravel = selectedUnlocked && selectedVisited && !isCurrentStation && canAfford
    val activeStats = mountState.activeMountStats()

    val pulse = if (animationsEnabled && !lowGraphicsMode) {
        val infinite = rememberInfiniteTransition(label = "map_beacon_pulse")
        val anim by infinite.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
            label = "map_beacon_scale"
        )
        anim
    } else {
        1.0f
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Interactive World Map Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0A1224))
                .border(1.5.dp, AetherCyan.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().testTag("world_map_canvas")) {
                // Contour lines in full mode
                if (!lowGraphicsMode) {
                    drawCircle(
                        color = AetherCyan.copy(alpha = 0.06f),
                        radius = size.minDimension * 0.48f,
                        center = Offset(size.width * 0.48f, size.height * 0.52f),
                        style = Stroke(width = 2f)
                    )
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.05f),
                        radius = size.minDimension * 0.30f,
                        center = Offset(size.width * 0.48f, size.height * 0.52f),
                        style = Stroke(width = 1.5f)
                    )
                }

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                MountAndWorldMapCatalog.roadEdges.forEach { edge ->
                    val a = MountAndWorldMapCatalog.nodeById(edge.fromId)
                    val b = MountAndWorldMapCatalog.nodeById(edge.toId)
                    val open = mountState.isNodeUnlocked(a, storyProgress) &&
                        mountState.isNodeUnlocked(b, storyProgress)
                    drawLine(
                        color = if (open) GuildGold.copy(alpha = 0.45f) else Color.Gray.copy(alpha = 0.25f),
                        start = Offset(a.xFraction * size.width, a.yFraction * size.height),
                        end = Offset(b.xFraction * size.width, b.yFraction * size.height),
                        strokeWidth = if (open) 3.5f else 2f,
                        pathEffect = if (open) null else dashEffect
                    )
                }

                MountAndWorldMapCatalog.mapNodes.forEach { node ->
                    val center = Offset(node.xFraction * size.width, node.yFraction * size.height)
                    val unlocked = mountState.isNodeUnlocked(node, storyProgress)
                    val visited = mountState.hasVisited(node.id)
                    val isHere = node.id == mountState.currentMapNodeId
                    val isSel = node.id == selectedNode.id
                    val accent = when {
                        !unlocked -> Color.Gray
                        visited -> Color(node.accentHex)
                        else -> Color(node.accentHex).copy(alpha = 0.45f)
                    }

                    if (isHere || isSel) {
                        drawCircle(
                            color = (if (isHere) EmeraldSage else if (visited) GuildGold else Color.Gray).copy(alpha = 0.28f),
                            radius = 19f * pulse,
                            center = center
                        )
                    }
                    drawCircle(
                        color = accent,
                        radius = if (isHere || isSel) 11f else 8.5f,
                        center = center
                    )
                    if (unlocked && !visited) {
                        drawCircle(
                            color = Color.LightGray.copy(alpha = 0.65f),
                            radius = 12f,
                            center = center,
                            style = Stroke(width = 1.5f, pathEffect = dashEffect)
                        )
                    }
                    drawCircle(
                        color = ObsidianBg,
                        radius = 4f,
                        center = center
                    )
                }
            }
            Text(
                text = "ACTIVE RIDE: ${activeStats.mount.name} (${activeStats.fastTravelSecondsSavedLabel})",
                style = MaterialTheme.typography.labelSmall,
                color = GuildGold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        // Town / Region Selector Pills (accessible 48.dp touch targets)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MountAndWorldMapCatalog.mapNodes.forEach { node ->
                val unlocked = mountState.isNodeUnlocked(node, storyProgress)
                val visited = mountState.hasVisited(node.id)
                val isHere = mountState.currentMapNodeId == node.id
                val selected = selectedNodeId == node.id
                FilterChip(
                    selected = selected,
                    onClick = { selectedNodeId = node.id },
                    label = {
                        Text(
                            text = when {
                                !unlocked -> "Uncharted ???"
                                isHere -> "${node.shortName} (Here)"
                                !visited -> "${node.shortName} (Unvisited)"
                                else -> "${node.shortName} • ${node.fastTravelCostGold}G"
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = when {
                                !unlocked || !visited -> Icons.Rounded.Lock
                                isHere -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Explore
                            },
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(node.accentHex),
                        selectedLabelColor = ObsidianBg,
                        selectedLeadingIconColor = ObsidianBg
                    ),
                    modifier = Modifier.testTag("world_map_node_${node.id}")
                )
            }
        }

        // Selected Destination Detail & Fast Travel Confirm
        Surface(
            color = ObsidianSurfaceHigh,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, Color(selectedNode.accentHex).copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (selectedUnlocked) "${selectedNode.name} • ${selectedNode.regionTag}" else "Uncharted Horizon • Mist-Shrouded Territory",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selectedUnlocked) GuildGold else Color(0xFF9FB2CE),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (selectedUnlocked) selectedNode.description else "Thick frontier mist hides what awaits beyond this ridge. Follow your current objectives to uncover new lands.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
                if (selectedUnlocked) {
                    Text(
                        text = "Facilities: ${selectedNode.facilities.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                    if (selectedVisited) {
                        Text(
                            text = "Fast Travel Fee: ${selectedNode.fastTravelCostGold}G (You have ${hero.gold}G) • +${selectedNode.travelMountXp} Mount XP • +${selectedNode.travelProfXp} Rider Proficiency",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canAfford || isCurrentStation) EmeraldSage else Color(0xFFFF8A65)
                        )
                    } else {
                        Text(
                            text = "Never Visited — Explore & visit ${selectedNode.shortName} on foot via the open-world road gate to unlock Fast Travel (${selectedNode.fastTravelCostGold}G).",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB74D)
                        )
                    }
                }

                Button(
                    onClick = { onFastTravel(selectedNode) },
                    enabled = canFastTravel,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canFastTravel) GuildGold else ObsidianSurface,
                        contentColor = if (canFastTravel) ObsidianBg else Color.Gray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("fast_travel_confirm_button")
                ) {
                    Icon(
                        imageVector = if (canFastTravel) Icons.Rounded.Bolt else Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            !selectedUnlocked -> "Uncharted Region (Progress Journey to Discover)"
                            isCurrentStation -> "Currently Stationed in ${selectedNode.shortName}"
                            !selectedVisited -> "Never Visited — Cannot Fast Travel"
                            !canAfford -> "Need ${selectedNode.fastTravelCostGold}G (Have ${hero.gold}G)"
                            else -> "Fast Travel to ${selectedNode.shortName} (-${selectedNode.fastTravelCostGold}G)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MountStablesTab(
    hero: HeroProfile,
    mountState: MountAndTravelState,
    onSelectOrUnlockMount: (MountSpec) -> Unit
) {
    var categoryFilter by remember { mutableStateOf<MountCategory?>(null) }
    val filteredMounts = remember(categoryFilter) {
        if (categoryFilter == null) MountAndWorldMapCatalog.mounts
        else MountAndWorldMapCatalog.mounts.filter { it.category == categoryFilter }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = categoryFilter == null,
                onClick = { categoryFilter = null },
                label = { Text("All (${MountAndWorldMapCatalog.mounts.size})") },
                modifier = Modifier.testTag("mount_filter_all")
            )
            MountCategory.entries.forEach { cat ->
                FilterChip(
                    selected = categoryFilter == cat,
                    onClick = { categoryFilter = cat },
                    label = { Text(cat.displayName) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (cat) {
                                MountCategory.VEHICLE -> Icons.Rounded.DirectionsCar
                                MountCategory.ANIMAL, MountCategory.MONSTER -> Icons.Rounded.Pets
                                MountCategory.SPIRIT -> Icons.Rounded.Bolt
                            },
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    modifier = Modifier.testTag("mount_filter_${cat.name.lowercase()}")
                )
            }
        }

        filteredMounts.forEach { spec ->
            val unlocked = mountState.unlockedMountIds.contains(spec.id)
            val equipped = mountState.equippedMountId == spec.id
            val stats = mountState.statsFor(spec.id)
            val uses = mountState.usesCountMap[spec.id] ?: 0
            val wins = mountState.racesWonMap[spec.id] ?: 0

            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(if (equipped) 1.8.dp else 1.dp, if (equipped) GuildGold else Color(spec.primaryHex).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mount_card_${spec.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${spec.name} • Lv.${stats.level}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (equipped) GuildGold else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${spec.category.displayName} • ${spec.title} • ${stats.profRank.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(spec.accentHex)
                            )
                        }
                        if (equipped) {
                            Surface(color = EmeraldSage, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ObsidianBg,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Text(spec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    LinearProgressIndicator(
                        progress = { (stats.currentLevelXp.toFloat() / stats.nextLevelXp.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                        color = Color(spec.primaryHex),
                        trackColor = ObsidianBg,
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                    )

                    Text(
                        text = "SPD ${stats.effectiveSpeed} • STA ${stats.effectiveStamina} • HND ${stats.effectiveHandling} • ARM ${stats.effectiveArmor} | Rides: $uses • Wins: $wins",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )

                    Button(
                        onClick = { onSelectOrUnlockMount(spec) },
                        enabled = !equipped && (unlocked || hero.gold >= spec.unlockCostGold),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> ObsidianSurface
                                unlocked -> EmeraldSage
                                else -> GuildGold
                            },
                            contentColor = if (equipped) Color.Gray else ObsidianBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mount_action_${spec.id}")
                    ) {
                        Text(
                            text = when {
                                equipped -> "Currently Equipped"
                                unlocked -> "Ride ${spec.name}"
                                else -> "Acquire ${spec.name} (${spec.unlockCostGold}G)"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MountGearAndTuneTab(
    hero: HeroProfile,
    mountState: MountAndTravelState,
    onUpgradeMountStat: (String, MountUpgradeKind) -> Unit,
    onBuyOrEquipGear: (MountGearItem) -> Unit
) {
    val activeStats = mountState.activeMountStats()
    val activeUpgrades = mountState.upgradesMap[activeStats.mount.id].orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = ObsidianSurfaceHigh,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Tune-Ups for ${activeStats.mount.name} (Gold: ${hero.gold}G)",
                    style = MaterialTheme.typography.titleSmall,
                    color = GuildGold,
                    fontWeight = FontWeight.Bold
                )
                MountUpgradeKind.entries.forEach { kind ->
                    val curRank = activeUpgrades[kind] ?: 0
                    val maxed = curRank >= kind.maxLevel
                    val cost = kind.costForNextLevel(curRank)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${kind.displayName} (Lv.$curRank/${kind.maxLevel})", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text(kind.shortEffect, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        }
                        Button(
                            onClick = { onUpgradeMountStat(activeStats.mount.id, kind) },
                            enabled = !maxed && hero.gold >= cost,
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier.height(48.dp).testTag("mount_upgrade_${kind.name.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (maxed) "MAX" else "${cost}G")
                        }
                    }
                }
            }
        }

        MountGearSlot.entries.forEach { slot ->
            val equippedId = mountState.equippedGear[slot]
            val items = MountAndWorldMapCatalog.mountGear.filter { it.slot == slot }
            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(16.dp))
                        Column {
                            Text(slot.displayName, style = MaterialTheme.typography.titleSmall, color = EmeraldSage, fontWeight = FontWeight.Bold)
                            Text(slot.slotDesc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items.forEach { gear ->
                        val owned = mountState.ownedGearIds.contains(gear.id)
                        val equipped = equippedId == gear.id
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${gear.name} [${gear.rarityLabel}]", style = MaterialTheme.typography.labelLarge, color = if (equipped) GuildGold else Color.White)
                                Text(gear.description, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                            }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { onBuyOrEquipGear(gear) },
                                enabled = !equipped && (owned || hero.gold >= gear.costGold),
                                border = BorderStroke(1.dp, if (equipped) EmeraldSage else GuildGold),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(48.dp).testTag("mount_gear_action_${gear.id}")
                            ) {
                                Text(
                                    text = when {
                                        equipped -> "Equipped"
                                        owned -> "Equip"
                                        else -> "${gear.costGold}G"
                                    },
                                    color = if (equipped) EmeraldSage else GuildGold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MountRacingCupsTab(
    mountState: MountAndTravelState,
    onLaunchCup: (MountRaceCup) -> Unit,
    onLaunchEvent: (MountRaceEvent) -> Unit
) {
    val activeStats = mountState.activeMountStats()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Championship Skill Cups vs NPCs (Ride: ${activeStats.mount.name} Lv.${activeStats.level})",
            style = MaterialTheme.typography.titleSmall,
            color = GuildGold,
            fontWeight = FontWeight.Bold
        )
        MountAndWorldMapCatalog.skillCups.forEach { cup ->
            val won = mountState.wonCupIds.contains(cup.id)
            val bestMs = mountState.bestRaceMs[cup.id]
            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.4.dp, if (won) GuildGold else Color(cup.trackThemeHex).copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cup.name, style = MaterialTheme.typography.titleSmall, color = GuildGold, fontWeight = FontWeight.Bold)
                            Text("${cup.rankLabel} • ${cup.locationName} • ${cup.distanceMeters}m", style = MaterialTheme.typography.labelSmall, color = Color(cup.trackThemeHex))
                        }
                        if (won) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = "Cup won", tint = GuildGold, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text(cup.description, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text(
                        text = "Rivals: ${cup.rivals.joinToString { it.name }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                    Text(
                        text = "1st Prize: +${cup.rewardGoldFirst}G, +${cup.rewardApFirst} AP, +${cup.rewardMountXp} Mount XP" +
                            (bestMs?.let { " • Best: ${String.format("%.1f", it / 1000f)}s" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSage
                    )
                    Button(
                        onClick = { onLaunchCup(cup) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(cup.trackThemeHex), contentColor = ObsidianBg),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("launch_race_${cup.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (won) "Defend Cup Title" else "Race ${cup.name}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text(
            text = "Circuit Skill Events & Time Trials",
            style = MaterialTheme.typography.titleSmall,
            color = AetherCyan,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
        MountAndWorldMapCatalog.racingEvents.forEach { evt ->
            val done = mountState.completedEventIds.contains(evt.id)
            val bestMs = mountState.bestRaceMs[evt.id]
            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, Color(evt.accentHex).copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(evt.name, style = MaterialTheme.typography.titleSmall, color = Color(evt.accentHex), fontWeight = FontWeight.Bold)
                            Text("${evt.scheduleTag} • ${evt.modifierLabel}", style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                        }
                        if (done) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Event podium", tint = EmeraldSage, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(evt.description, style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text(
                        text = "Rewards: +${evt.rewardGold}G, +${evt.rewardMountXp} Mount XP, +${evt.rewardProfXp} Rider XP" +
                            (bestMs?.let { " • Best: ${String.format("%.1f", it / 1000f)}s" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSage
                    )
                    OutlinedButton(
                        onClick = { onLaunchEvent(evt) },
                        border = BorderStroke(1.2.dp, Color(evt.accentHex)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("launch_race_${evt.id}")
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color(evt.accentHex), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Enter ${evt.name}", color = Color(evt.accentHex), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
