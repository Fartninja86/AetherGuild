package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.DefenseTowerKind
import com.example.model.DefenseTowerSlot
import com.example.model.GuardFormation
import com.example.model.HeroProfile
import com.example.model.SurgeIntensityTier
import com.example.model.TownDefenseCatalog
import com.example.model.TownDefenseState
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

enum class BastionDefenseTab(val label: String) {
    OVERVIEW("Overview & Surge"),
    WALLS_TOWERS("Walls & Towers"),
    GUARDS("Train Guards"),
    COMMAND_RESCUE("Command & Rescues")
}

@Composable
fun TownBastionBannerCard(
    hero: HeroProfile,
    defenseState: TownDefenseState,
    onOpenBastion: (BastionDefenseTab) -> Unit,
    onLaunchRecommendedSurge: (SurgeIntensityTier) -> Unit
) {
    val wallTier = defenseState.wallTierEnum()
    val recommendedTier = remember(defenseState, hero.level) {
        if (defenseState.surgeActive) {
            SurgeIntensityTier.fromTier(defenseState.pendingSurgeTier)
        } else {
            TownDefenseCatalog.recommendedSurgeTierForState(defenseState, hero.level.toInt())
        }
    }
    val surgeAlert = defenseState.surgeActive || defenseState.riftPressure >= 75

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
        border = BorderStroke(
            width = if (surgeAlert) 1.5.dp else 1.dp,
            color = if (surgeAlert) EmberCoral else GuildGold.copy(alpha = 0.55f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("town_bastion_banner_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (surgeAlert) Icons.Rounded.Warning else Icons.Rounded.Shield,
                        contentDescription = "Town Bastion Defense",
                        tint = if (surgeAlert) EmberCoral else GuildGold
                    )
                    Column {
                        Text(
                            text = if (surgeAlert) {
                                "SURGE ALERT • ${recommendedTier.title}"
                            } else {
                                "Oakhaven Bastion • ${wallTier.title} (Lv.${wallTier.level})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (surgeAlert) EmberCoral else GuildGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Wall ${defenseState.wallCurrentHp}/${wallTier.maxHp} HP • ${defenseState.builtTowerCount()}/4 Towers (${defenseState.totalTowerDps()} DPS) • Guard Lv.${defenseState.guardLevel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${defenseState.nationalDefenceStance.badgeTitle} • In Charge: ${defenseState.assignedCommander.fullName} • ${defenseState.openRescueCount()} Rescue(s)",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Dungeon Rift Magic Pressure",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (surgeAlert) EmberCoral else AetherCyan
                    )
                    Text(
                        text = "${defenseState.riftPressure}%${if (surgeAlert) " (SURGE MASSING!)" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (surgeAlert) EmberCoral else GuildGold
                    )
                }
                LinearProgressIndicator(
                    progress = { (defenseState.riftPressure / 100f).coerceIn(0f, 1f) },
                    color = if (surgeAlert) EmberCoral else AetherCyan,
                    trackColor = ObsidianBg,
                    modifier = Modifier.fillMaxWidth().height(7.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onOpenBastion(BastionDefenseTab.WALLS_TOWERS) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("banner_open_bastion_button")
                ) {
                    Text("Walls, Towers & Guards", maxLines = 1)
                }
                Button(
                    onClick = { onLaunchRecommendedSurge(recommendedTier) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (surgeAlert) EmberCoral else GuildGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("banner_defend_surge_button")
                ) {
                    Text(if (surgeAlert) "Defend Surge Now!" else "Intercept Surge", maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TownBastionDefenseDialog(
    hero: HeroProfile,
    defenseState: TownDefenseState,
    aiBusy: Boolean = false,
    initialTab: BastionDefenseTab = BastionDefenseTab.OVERVIEW,
    onDismiss: () -> Unit,
    onUpgradeWall: () -> Unit,
    onRepairWall: () -> Unit,
    onUpgradeTower: (DefenseTowerSlot) -> Unit,
    onChangeTowerKind: (DefenseTowerSlot, DefenseTowerKind) -> Unit,
    onSelectFormation: (GuardFormation) -> Unit,
    onTrainGuards: (paidDrill: Boolean) -> Unit,
    onSparCaptainThorne: () -> Unit,
    onSelectNationalDefenceStance: (com.example.model.NationalDefenceStance) -> Unit = {},
    onRefreshAiCommand: () -> Unit = {},
    onDelegateSurgeToNpc: (SurgeIntensityTier) -> Unit = {},
    onLeadRescueQuest: (String) -> Unit = {},
    onDispatchNpcRescue: (String) -> Unit = {},
    onStartWaveDefense: (SurgeIntensityTier) -> Unit,
    onStartOverlordDuel: (SurgeIntensityTier) -> Unit,
    onMarkTutorialDone: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var selectedTierNumber by remember(defenseState.pendingSurgeTier) {
        mutableIntStateOf(defenseState.pendingSurgeTier.coerceIn(1, 5))
    }
    val selectedTier = SurgeIntensityTier.fromTier(selectedTierNumber)
    val wallTier = defenseState.wallTierEnum()
    val nextWallTier = wallTier.nextTier()
    val defensePower = remember(defenseState) { TownDefenseCatalog.computeDefensePower(defenseState) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscapeWide = maxWidth >= 660.dp && maxWidth > maxHeight

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.5.dp, GuildGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 980.dp)
                    .fillMaxHeight(0.95f)
                    .testTag("town_bastion_defense_dialog")
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(
                        color = ObsidianSurfaceHigh,
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Oakhaven Bastion & Monster Surge Defense",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GuildGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${TownDefenseCatalog.CAPTAIN_NAME} • Defense Power $defensePower • Hero Gold ${hero.gold}G • Repelled ${defenseState.surgesRepelled}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("close_bastion_dialog_button")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close Bastion")
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BastionDefenseTab.entries.forEach { tab ->
                                    FilterChip(
                                        selected = selectedTab == tab,
                                        onClick = { selectedTab = tab },
                                        label = { Text(tab.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GuildGold,
                                            selectedLabelColor = ObsidianBg
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("bastion_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    // Body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!defenseState.bastionTutorialDone) {
                            Surface(
                                color = ObsidianBg,
                                border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            "Commander Briefing",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = AetherCyan
                                        )
                                        Text(
                                            "Dungeon expeditions build Rift Magic Pressure. Upgrade Oakhaven's Walls (Lv.1-5), build 4 Defense Towers, drill the Town Watch (free patrol drill or regiment drill), and repel Monster Surges before the gate falls!",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = onMarkTutorialDone,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("bastion_dismiss_briefing_button")
                                    ) {
                                        Text("Got it")
                                    }
                                }
                            }
                        }

                        if (defenseState.lastDefenseOutcomeNote.isNotBlank()) {
                            Surface(
                                color = ObsidianSurfaceHigh,
                                border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = defenseState.lastDefenseOutcomeNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSage,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        when (selectedTab) {
                            BastionDefenseTab.OVERVIEW -> {
                                if (isLandscapeWide) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        BastionStatusColumn(
                                            defenseState = defenseState,
                                            defensePower = defensePower,
                                            modifier = Modifier.weight(1f),
                                            onRepairWall = onRepairWall,
                                            onGotoWalls = { selectedTab = BastionDefenseTab.WALLS_TOWERS },
                                            onGotoGuards = { selectedTab = BastionDefenseTab.GUARDS }
                                        )
                                        SurgeSelectorColumn(
                                            selectedTier = selectedTier,
                                            defensePower = defensePower,
                                            heroLevel = hero.level.toInt(),
                                            surgeActive = defenseState.surgeActive,
                                            onSelectTier = { selectedTierNumber = it },
                                            onStartWaveDefense = { onStartWaveDefense(selectedTier) },
                                            onStartOverlordDuel = { onStartOverlordDuel(selectedTier) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    BastionStatusColumn(
                                        defenseState = defenseState,
                                        defensePower = defensePower,
                                        modifier = Modifier.fillMaxWidth(),
                                        onRepairWall = onRepairWall,
                                        onGotoWalls = { selectedTab = BastionDefenseTab.WALLS_TOWERS },
                                        onGotoGuards = { selectedTab = BastionDefenseTab.GUARDS }
                                    )
                                    SurgeSelectorColumn(
                                        selectedTier = selectedTier,
                                        defensePower = defensePower,
                                        heroLevel = hero.level.toInt(),
                                        surgeActive = defenseState.surgeActive,
                                        onSelectTier = { selectedTierNumber = it },
                                        onStartWaveDefense = { onStartWaveDefense(selectedTier) },
                                        onStartOverlordDuel = { onStartOverlordDuel(selectedTier) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            BastionDefenseTab.WALLS_TOWERS -> {
                                // Wall Upgrade Card
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "Wall Lv.${wallTier.level}: ${wallTier.title}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = GuildGold
                                                )
                                                Text(
                                                    "${wallTier.summary} Armor ${defenseState.wallArmorTotal()} • HP ${defenseState.wallCurrentHp}/${wallTier.maxHp}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                        val missing = defenseState.wallMissingHp()
                                        val repairCost = TownDefenseCatalog.wallRepairGoldCost(missing, wallTier.level)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = onRepairWall,
                                                enabled = missing > 0 && hero.gold >= repairCost,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("repair_wall_button")
                                            ) {
                                                Text(if (missing == 0) "Wall Full HP" else "Repair Wall (${repairCost}G)")
                                            }
                                            if (nextWallTier != null) {
                                                val wallCost = TownDefenseCatalog.adjustedGoldCost(
                                                    nextWallTier.upgradeGoldCost,
                                                    defenseState.nationalDefenceStance
                                                )
                                                Button(
                                                    onClick = onUpgradeWall,
                                                    enabled = hero.gold >= wallCost,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = GuildGold,
                                                        contentColor = ObsidianBg
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("upgrade_wall_button")
                                                ) {
                                                    Text("Build Lv.${nextWallTier.level} (${wallCost}G)")
                                                }
                                            } else {
                                                Surface(
                                                    color = EmeraldSage.copy(alpha = 0.18f),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                                        Text("Citadel Wall Maxed!", color = EmeraldSage, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    "Perimeter Defense Towers (4 Bastion Emplacements)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AetherCyan
                                )

                                defenseState.towers.forEach { tower ->
                                    val upgCost = TownDefenseCatalog.adjustedGoldCost(
                                        TownDefenseCatalog.towerUpgradeGoldCost(tower.level),
                                        defenseState.nationalDefenceStance
                                    )
                                    val respecCost = TownDefenseCatalog.towerReSpecGoldCost(tower.level)
                                    Surface(
                                        color = ObsidianBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (tower.isBuilt) AetherCyan.copy(alpha = 0.45f) else ObsidianOutline
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "${tower.slot.label} • ${if (tower.isBuilt) "Lv.${tower.level} ${tower.kind.displayName}" else "Empty Foundation"}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = if (tower.isBuilt) GuildGold else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        "${tower.slot.laneHint} • ${tower.kind.summary} (DPS ${tower.effectiveDamage(defenseState.guardLevel)})",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = { onUpgradeTower(tower.slot) },
                                                    enabled = tower.level < TownDefenseCatalog.MAX_TOWER_LEVEL && hero.gold >= upgCost,
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("upgrade_tower_${tower.slot.name.lowercase()}")
                                                ) {
                                                    Text(
                                                        when {
                                                            tower.level >= TownDefenseCatalog.MAX_TOWER_LEVEL -> "Max Lv.5"
                                                            tower.level == 0 -> "Build (${upgCost}G)"
                                                            else -> "Lv.${tower.level + 1} (${upgCost}G)"
                                                        }
                                                    )
                                                }
                                            }

                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                DefenseTowerKind.entries.forEach { kind ->
                                                    val selected = tower.kind == kind
                                                    FilterChip(
                                                        selected = selected,
                                                        enabled = selected || !tower.isBuilt || hero.gold >= respecCost,
                                                        onClick = { if (!selected) onChangeTowerKind(tower.slot, kind) },
                                                        label = {
                                                            Text(
                                                                if (selected || !tower.isBuilt) kind.displayName
                                                                else "${kind.displayName} (${respecCost}G)"
                                                            )
                                                        },
                                                        modifier = Modifier
                                                            .heightIn(min = 48.dp)
                                                            .testTag("tower_kind_${tower.slot.name.lowercase()}_${kind.name.lowercase()}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            BastionDefenseTab.GUARDS -> {
                                val nextGuardXp = TownDefenseCatalog.guardXpForNextLevel(defenseState.guardLevel)
                                Surface(
                                    color = ObsidianSurfaceHigh,
                                    border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "Oakhaven Garrison • Lv.${defenseState.guardLevel} ${TownDefenseCatalog.guardRankTitle(defenseState.guardLevel)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EmeraldSage
                                        )
                                        Text(
                                            "Squad DPS: ${defenseState.guardDps()} • Active Formation: ${defenseState.activeFormation.displayName} (+${defenseState.activeFormation.wallDefenseBonus} Wall Armor)",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        LinearProgressIndicator(
                                            progress = { (defenseState.guardXp.toFloat() / nextGuardXp.toFloat()).coerceIn(0f, 1f) },
                                            color = EmeraldSage,
                                            trackColor = ObsidianBg,
                                            modifier = Modifier.fillMaxWidth().height(7.dp)
                                        )
                                        Text(
                                            "Guard Drill XP: ${defenseState.guardXp}/$nextGuardXp • Spar Wins vs Captain Thorne: ${defenseState.captainSparWins}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onTrainGuards(false) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("free_militia_drill_button")
                                            ) {
                                                Text("Patrol Drill (Free +25 Guard XP, +15G)")
                                            }
                                            Button(
                                                onClick = { onTrainGuards(true) },
                                                enabled = hero.gold >= TownDefenseCatalog.PAID_DRILL_GOLD_COST,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = EmeraldSage,
                                                    contentColor = ObsidianBg
                                                ),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("paid_regiment_drill_button")
                                            ) {
                                                Text("Regiment Live-Fire (${TownDefenseCatalog.PAID_DRILL_GOLD_COST}G -> +65 Guard XP)")
                                            }
                                            Button(
                                                onClick = onSparCaptainThorne,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = AmethystArcane,
                                                    contentColor = ObsidianBg
                                                ),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("spar_captain_thorne_button")
                                            ) {
                                                Text("Spar ${TownDefenseCatalog.CAPTAIN_SHORT_NAME} (Action Duel)")
                                            }
                                        }
                                    }
                                }

                                Text(
                                    "Tactical Guard Formations",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuildGold
                                )
                                GuardFormation.entries.forEach { formation ->
                                    val active = defenseState.activeFormation == formation
                                    Surface(
                                        color = if (active) GuildGold.copy(alpha = 0.14f) else ObsidianBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) GuildGold else ObsidianOutline
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        onClick = { onSelectFormation(formation) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("formation_${formation.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    formation.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (active) GuildGold else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    formation.summary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (active) {
                                                Icon(Icons.Rounded.Verified, contentDescription = "Active Formation", tint = GuildGold)
                                            }
                                        }
                                    }
                                }
                            }

                            BastionDefenseTab.COMMAND_RESCUE -> {
                                TownNationalDefenceAndRescuePanel(
                                    defenseState = defenseState,
                                    aiBusy = aiBusy,
                                    selectedSurgeTier = selectedTier,
                                    onSelectStance = onSelectNationalDefenceStance,
                                    onRefreshAiDirective = onRefreshAiCommand,
                                    onDelegateSurgeToNpc = onDelegateSurgeToNpc,
                                    onLeadRescueQuest = onLeadRescueQuest,
                                    onDispatchNpcRescue = onDispatchNpcRescue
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
private fun BastionStatusColumn(
    defenseState: TownDefenseState,
    defensePower: Int,
    modifier: Modifier = Modifier,
    onRepairWall: () -> Unit,
    onGotoWalls: () -> Unit,
    onGotoGuards: () -> Unit
) {
    val wall = defenseState.wallTierEnum()
    Surface(
        color = ObsidianBg,
        border = BorderStroke(1.dp, ObsidianOutline),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Perimeter Readiness", style = MaterialTheme.typography.titleSmall, color = GuildGold)
            Text(
                "Wall: Lv.${wall.level} ${wall.title} (${defenseState.wallCurrentHp}/${wall.maxHp} HP, ${wall.visualFeature})",
                style = MaterialTheme.typography.bodySmall
            )
            LinearProgressIndicator(
                progress = { (defenseState.wallCurrentHp.toFloat() / wall.maxHp.toFloat()).coerceIn(0f, 1f) },
                color = EmeraldSage,
                trackColor = ObsidianSurface,
                modifier = Modifier.fillMaxWidth().height(7.dp)
            )
            Text(
                "Defense Power: $defensePower • Towers: ${defenseState.builtTowerCount()}/4 (${defenseState.totalTowerDps()} DPS)",
                style = MaterialTheme.typography.bodySmall,
                color = AetherCyan
            )
            Text(
                "Garrison: Guard Lv.${defenseState.guardLevel} (${defenseState.guardDps()} DPS) • ${defenseState.activeFormation.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldSage
            )
            HorizontalDivider(color = ObsidianOutline)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onGotoWalls,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Build Walls/Towers") }
                OutlinedButton(
                    onClick = onGotoGuards,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Drill Guards") }
            }
            if (defenseState.wallMissingHp() > 0) {
                Button(
                    onClick = onRepairWall,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Quick Repair Wall (${TownDefenseCatalog.wallRepairGoldCost(defenseState.wallMissingHp(), wall.level)}G)")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurgeSelectorColumn(
    selectedTier: SurgeIntensityTier,
    defensePower: Int,
    heroLevel: Int,
    surgeActive: Boolean,
    onSelectTier: (Int) -> Unit,
    onStartWaveDefense: () -> Unit,
    onStartOverlordDuel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val combinedPower = defensePower + heroLevel * 14
    Surface(
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, if (surgeActive) EmberCoral else AmethystArcane.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (surgeActive) "Active Rift Surge Approaching!" else "Launch or Intercept Monster Surge",
                style = MaterialTheme.typography.titleSmall,
                color = if (surgeActive) EmberCoral else AmethystArcane
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SurgeIntensityTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { onSelectTier(tier.tier) },
                        label = { Text("Tier ${tier.tier}") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("surge_tier_chip_${tier.tier}")
                    )
                }
            }
            Text(selectedTier.title, style = MaterialTheme.typography.titleSmall, color = GuildGold)
            Text(selectedTier.subtitle, style = MaterialTheme.typography.bodySmall)
            Text(
                "Waves: ${selectedTier.waveCount} • Reward: +${selectedTier.rewardGold}G, +${selectedTier.rewardAp} AP, +${selectedTier.rewardXp} XP • Your Readiness $combinedPower vs Rec. ${selectedTier.recommendedPower}",
                style = MaterialTheme.typography.labelSmall,
                color = AetherCyan
            )
            Button(
                onClick = onStartWaveDefense,
                colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("launch_surge_wave_defense_button")
            ) {
                Text("Defend 3-Lane Monster Surge (${selectedTier.waveCount} Waves)")
            }
            OutlinedButton(
                onClick = onStartOverlordDuel,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("duel_surge_overlord_button")
            ) {
                Text("Challenge ${selectedTier.bossName} (1v1 Boss Duel)")
            }
        }
    }
}
