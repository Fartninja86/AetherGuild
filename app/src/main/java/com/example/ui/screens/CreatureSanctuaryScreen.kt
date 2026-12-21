package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveBeastErrand
import com.example.data.EndgameProgressionState
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import com.example.model.BeastEvolutionTier
import com.example.model.CreatureElement
import com.example.model.EndgameCatalog
import com.example.model.HeroProfile
import com.example.model.SanctuaryErrandTemplate
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatureSanctuaryScreen(
    hero: HeroProfile,
    creatures: List<AetherCreature>,
    aiBusy: Boolean,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    onSetActiveCreature: (String) -> Unit,
    onBondWithCreature: (AetherCreature) -> Unit,
    onSummonCreature: () -> Unit,
    onEvolveCreature: (AetherCreature) -> Unit = {},
    onStartErrand: (AetherCreature, SanctuaryErrandTemplate) -> Unit = { _, _ -> },
    onClaimErrand: (ActiveBeastErrand) -> Unit = {}
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(endgameState.activeErrands.size) {
        if (endgameState.activeErrands.isNotEmpty()) {
            while (true) {
                nowMs = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    val idleErrandCandidates = remember(creatures, endgameState.activeErrands, hero.activeCreatureId) {
        val notBusy = creatures.filterNot { endgameState.activeErrands.containsKey(it.id) }
        val nonActiveFirst = notBusy.sortedBy { if (it.id == hero.activeCreatureId) 1 else 0 }
        nonActiveFirst
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sanctuary_grove_1797824845029),
                    contentDescription = "Living Creature Sanctuary Grove",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f)))
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Pets, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(18.dp))
                        Text("SANCTUARY GROVE", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                    }
                    Text(
                        text = "Collected Aetherkin: ${creatures.size} • Bond, Evolve & Dispatch Companions on Errands",
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherCyan
                    )
                }
            }
        }

        item {
            Button(
                onClick = onSummonCreature,
                enabled = !aiBusy && hero.gold >= 85L,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("summon_creature_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Chime Sanctuary Grove (85G) — Summon Living Creature")
            }
        }

        // Sanctuary Companion Errands Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, AetherCyan)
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(18.dp))
                            Text("Sanctuary Companion Errands", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                        }
                        Text(
                            text = "${endgameState.activeErrands.size} Out",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSage
                        )
                    }
                    Text(
                        text = if (creatures.size <= 1) {
                            "Dispatch your companion for timed spoils—summon extra Aetherkin so idle beasts gather while you battle!"
                        } else {
                            "Send idle companions on timed expeditions for Gold, AP, Elixirs, Spheres & Hidden Sanctum Insights."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Ongoing or Ready Errands
                    endgameState.activeErrands.values.forEach { active ->
                        val template = EndgameCatalog.sanctuaryErrands.firstOrNull { it.id == active.errandId }
                        val ready = active.isReady(nowMs)
                        val remaining = active.remainingSec(nowMs)
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (ready) EmeraldSage else GuildGold)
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
                                            text = "${active.creatureName} • ${template?.title ?: "Errand"}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GuildGold
                                        )
                                        Text(
                                            text = if (ready) "Returned with spoils!" else "Returns in ${remaining}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ready) EmeraldSage else AetherCyan
                                        )
                                    }
                                    Icon(
                                        imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = if (ready) EmeraldSage else GuildGold
                                    )
                                }
                                Button(
                                    onClick = { onClaimErrand(active) },
                                    enabled = ready,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("claim_errand_${active.creatureId}")
                                ) {
                                    Text(if (ready) "Collect Spoils (+${template?.rewardGold ?: 0}G, +${template?.rewardAp ?: 0} AP)" else "In Progress (${remaining}s)")
                                }
                            }
                        }
                    }

                    // Dispatch Available Errands
                    val nextCandidate = idleErrandCandidates.firstOrNull()
                    EndgameCatalog.sanctuaryErrands.forEach { errand ->
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ObsidianOutline)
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
                                    Text(errand.title, style = MaterialTheme.typography.titleSmall, color = AetherCyan, modifier = Modifier.weight(1f))
                                    Text("${errand.durationSec}s", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                                }
                                Text(errand.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                val rewardSummary = buildList {
                                    add("+${errand.rewardGold}G")
                                    add("+${errand.rewardAp} AP")
                                    if (errand.rewardElixirs > 0) add("+${errand.rewardElixirs} Elixir")
                                    if (errand.rewardPowerSpheres > 0) add("+${errand.rewardPowerSpheres} Power Sph")
                                    if (errand.rewardManaSpheres > 0) add("+${errand.rewardManaSpheres} Mana Sph")
                                    if (errand.rewardAbilitySpheres > 0) add("+${errand.rewardAbilitySpheres} Ability Sph")
                                    if (errand.grantsInsight) add("+Hidden Insight")
                                }.joinToString(" • ")
                                Text(rewardSummary, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                OutlinedButton(
                                    onClick = { nextCandidate?.let { onStartErrand(it, errand) } },
                                    enabled = nextCandidate != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("start_${errand.id}")
                                ) {
                                    Text(
                                        text = if (nextCandidate != null) {
                                            "Dispatch ${nextCandidate.customName} (${errand.durationSec}s)"
                                        } else {
                                            "All Companions Currently on Errands"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val learnedBeastSkills = BattleLootCatalog.unlockedBeastSkills(hero)
        if (learnedBeastSkills.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, AmethystArcane)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Battle-Acquired Beast Techniques",
                            style = MaterialTheme.typography.titleSmall,
                            color = GuildGold
                        )
                        learnedBeastSkills.forEach { skill ->
                            Text(
                                text = "• ${skill.title}: ${skill.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherCyan
                            )
                        }
                    }
                }
            }
        }

        items(creatures, key = { it.id }) { creature ->
            val isEquipped = hero.activeCreatureId == creature.id
            val evoTier = EndgameCatalog.beastTierFor(creature)
            val nextTier = evoTier.next()
            val canEvolve = EndgameCatalog.canEvolveCreature(hero, creature)
            val onErrand = endgameState.activeErrands[creature.id]
            val elementColor = when (creature.elementEnum()) {
                CreatureElement.EMBER -> EmberCoral
                CreatureElement.TIDE -> AetherCyan
                CreatureElement.GALE -> EmeraldSage
                CreatureElement.STONE -> GuildGold
                CreatureElement.ASTRAL -> AmethystArcane
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(if (isEquipped) 2.dp else 1.dp, if (isEquipped) EmeraldSage else ObsidianOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${creature.customName}, ${creature.epithet}",
                                style = MaterialTheme.typography.titleMedium,
                                color = GuildGold
                            )
                            Text(
                                text = "Lv.${creature.level} • ${creature.elementEnum().displayName} • ${creature.personality}",
                                style = MaterialTheme.typography.bodySmall,
                                color = elementColor
                            )
                        }
                        if (isEquipped) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = EmeraldSage, modifier = Modifier.size(16.dp))
                                Text("Active", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                when (evoTier) {
                                    BeastEvolutionTier.MYTHIC_APEX -> AmethystArcane
                                    BeastEvolutionTier.ASCENDED -> GuildGold
                                    BeastEvolutionTier.BASELINE -> ObsidianOutline
                                }
                            )
                        ) {
                            Text(
                                text = evoTier.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (evoTier == BeastEvolutionTier.BASELINE) MaterialTheme.colorScheme.onSurfaceVariant else GuildGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (onErrand != null) {
                            Surface(
                                color = AetherCyan.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AetherCyan)
                            ) {
                                Text(
                                    text = if (onErrand.isReady(nowMs)) "Errand Ready!" else "On Errand (${onErrand.remainingSec(nowMs)}s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = creature.lore,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Text(
                        text = "ATK ${creature.baseAtk}  •  DEF ${creature.baseDef}  •  SPD ${creature.baseSpd}  •  Skill: ${creature.abilityName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AetherCyan
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Bond ${creature.bond}/100", style = MaterialTheme.typography.labelSmall, color = EmberCoral)
                        LinearProgressIndicator(
                            progress = { (creature.bond / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = EmberCoral,
                            trackColor = ObsidianSurfaceHigh
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onBondWithCreature(creature) },
                            enabled = hero.gold >= 25L,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("feed_creature_${creature.id}")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Treat (25G)")
                        }
                        if (!isEquipped) {
                            Button(
                                onClick = { onSetActiveCreature(creature.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("equip_creature_${creature.id}")
                            ) {
                                Text("Set Companion")
                            }
                        }
                    }

                    if (nextTier != null) {
                        Button(
                            onClick = { onEvolveCreature(creature) },
                            enabled = canEvolve,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmethystArcane,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("evolve_creature_${creature.id}")
                        ) {
                            Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when {
                                    creature.bond < nextTier.requiredBond ->
                                        "Evolve -> ${nextTier.label} (Needs ${nextTier.requiredBond}% Bond)"
                                    hero.gold < nextTier.goldCost ->
                                        "Evolve -> ${nextTier.label} (Needs ${nextTier.goldCost}G)"
                                    else ->
                                        "Evolve -> ${nextTier.label} (${nextTier.goldCost}G • +${nextTier.atkGain} ATK)"
                                }
                            )
                        }
                    } else {
                        Text(
                            text = "Mythic Apex Form Reached — Full Sanctuary Resonance!",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmethystArcane
                        )
                    }
                }
            }
        }
    }
}
