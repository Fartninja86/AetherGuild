package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.NationalDefenceStance
import com.example.model.SurgeIntensityTier
import com.example.model.TownDefenseState
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurfaceHigh

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TownNationalDefenceAndRescuePanel(
    defenseState: TownDefenseState,
    aiBusy: Boolean,
    selectedSurgeTier: SurgeIntensityTier,
    onSelectStance: (NationalDefenceStance) -> Unit,
    onRefreshAiDirective: () -> Unit,
    onDelegateSurgeToNpc: (SurgeIntensityTier) -> Unit,
    onLeadRescueQuest: (questId: String) -> Unit,
    onDispatchNpcRescue: (questId: String) -> Unit
) {
    val commander = defenseState.assignedCommander
    val stance = defenseState.nationalDefenceStance

    // 1. National Defence Allegiance Card
    Surface(
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "National Defence Commission & AI Command",
                style = MaterialTheme.typography.titleSmall,
                color = GuildGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                stance.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = stance == NationalDefenceStance.NATIONAL_DEFENCE,
                    onClick = { onSelectStance(NationalDefenceStance.NATIONAL_DEFENCE) },
                    label = { Text("Join National Defence") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold,
                        selectedLabelColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stance_join_national_defence")
                )
                FilterChip(
                    selected = stance == NationalDefenceStance.INDEPENDENT_DECLINED,
                    onClick = { onSelectStance(NationalDefenceStance.INDEPENDENT_DECLINED) },
                    label = { Text("Decline (Let NPCs Lead)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AetherCyan,
                        selectedLabelColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stance_decline_national_defence")
                )
            }
        }
    }

    // 2. Powerful NPC Commander in Charge (AI Directed)
    Surface(
        color = ObsidianBg,
        border = BorderStroke(1.dp, AmethystArcane.copy(alpha = 0.65f)),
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
                        text = "${commander.fullName} • Power ${commander.powerRating}",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmethystArcane,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${commander.title} (${commander.division}) • ${commander.specialty}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                }
            }
            Text(
                text = defenseState.aiCommandDirective,
                style = MaterialTheme.typography.bodySmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onRefreshAiDirective,
                    enabled = !aiBusy,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("refresh_ai_command_button")
                ) {
                    Text(if (aiBusy) "Consulting AI..." else "AI Command & Rescue Scan")
                }
                Button(
                    onClick = { onDelegateSurgeToNpc(selectedSurgeTier) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSage,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delegate_surge_to_npc_button")
                ) {
                    Text("Have ${commander.shortName} Hold Surge")
                }
            }
        }
    }

    // 3. Autonomous & Co-Op NPC Rescue Quests
    Text(
        "NPC Rescue Operations (${defenseState.openRescueCount()} Active • ${defenseState.rescuesCompletedCount} Completed)",
        style = MaterialTheme.typography.titleSmall,
        color = EmberCoral
    )
    defenseState.activeRescueQuests.filter { !it.completed }.forEach { quest ->
        Surface(
            color = ObsidianSurfaceHigh,
            border = BorderStroke(1.dp, ObsidianOutline),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rescue_quest_card_${quest.id}")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${quest.title} (Danger T${quest.dangerTier})",
                    style = MaterialTheme.typography.titleSmall,
                    color = GuildGold
                )
                Text(
                    text = "${quest.location} • Group: ${quest.endangeredGroup} • Lead: ${quest.assignedCommander.shortName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherCyan
                )
                Text(quest.briefing, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "Rewards: +${quest.rewardGold}G, +${quest.rewardAp} AP, +${quest.rewardGuardXp} Guard XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSage
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onLeadRescueQuest(quest.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("lead_rescue_${quest.id}")
                    ) {
                        Text("Lead Rescue")
                    }
                    OutlinedButton(
                        onClick = { onDispatchNpcRescue(quest.id) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("dispatch_npc_rescue_${quest.id}")
                    ) {
                        Text("Dispatch ${quest.assignedCommander.shortName}")
                    }
                }
            }
        }
    }
}
