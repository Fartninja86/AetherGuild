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
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.data.ActiveBeastErrand
import com.example.data.EndgameProgressionState
import com.example.model.AcademyCatalog
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import com.example.model.BeastEvolutionTier
import com.example.model.BeastMergePreview
import com.example.model.CreatureElement
import com.example.model.EndgameCatalog
import com.example.model.HeroProfile
import com.example.model.SanctuaryErrandTemplate
import com.example.ui.components.DismissibleHintBanner
import com.example.ui.components.GameHintIds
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

private enum class SanctuaryViewFilter(val label: String) {
    ALL("All"),
    COMPANIONS("Companions"),
    ERRANDS("Errands")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatureSanctuaryScreen(
    hero: HeroProfile,
    creatures: List<AetherCreature>,
    aiBusy: Boolean,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    showBeastHint: Boolean = true,
    animationsEnabled: Boolean = true,
    onDismissBeastHint: () -> Unit = {},
    onSetActiveCreature: (String) -> Unit,
    onBondWithCreature: (AetherCreature) -> Unit,
    onSummonCreature: () -> Unit,
    onEvolveCreature: (AetherCreature) -> Unit = {},
    onStartErrand: (AetherCreature, SanctuaryErrandTemplate) -> Unit = { _, _ -> },
    onClaimErrand: (ActiveBeastErrand) -> Unit = {},
    onMergeCreatures: (primary: AetherCreature, donor: AetherCreature) -> Unit = { _, _ -> },
    onOpenBeastGearGuide: () -> Unit = {}
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var viewFilter by remember { mutableStateOf(SanctuaryViewFilter.ALL) }
    var showBeastGuide by remember { mutableStateOf(true) }
    var mergePrimaryId by remember { mutableStateOf<String?>(null) }
    var mergeDonorId by remember { mutableStateOf<String?>(null) }
    var confirmMergePair by remember { mutableStateOf<Pair<AetherCreature, AetherCreature>?>(null) }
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
    val readyErrandCount = endgameState.activeErrands.values.count { it.isReady(nowMs) }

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
                DepthParallaxStage(
                    imageResId = R.drawable.img_sanctuary_grove_1797824845029,
                    contentDescription = "Living Creature Sanctuary Grove",
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = !animationsEnabled,
                    accentColor = EmeraldSage,
                    secondaryAccent = GuildGold,
                    cameraPreset = DepthCameraPreset.ORBIT_DRIFT,
                    modifier = Modifier.fillMaxSize()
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

        // Beginner Beasts Introduction (Training, Scouting, Bonding, Equipment, Same-Type Merging)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(18.dp))
                            Text("Beginner Beast Guide", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                        }
                        TextButton(
                            onClick = { showBeastGuide = !showBeastGuide },
                            modifier = Modifier.testTag("toggle_beast_guide_button")
                        ) {
                            Text(if (showBeastGuide) "Hide" else "Show", color = AetherCyan)
                        }
                    }
                    if (showBeastGuide) {
                        Text(
                            text = "• Training & Bonding: Tap Treat (25G) to raise Lv., ATK/DEF/SPD & Bond (unlocks Ascended & Mythic Apex evolutions).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Scouting (Errands): Dispatch idle beasts on timed errands for Gold, AP, Spheres & Hidden Dungeon Insights.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Beast Equipment: Craft Companion Crests under Town -> Professions (Beast-Taming) to permanently boost your active beast's ATK, DEF & Bond.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Same-Type Merging: Fuse extra beasts into a main companion below — matching Species grants 2x Resonance stats & [Resonant] crest, same Element grants 1.5x!",
                            style = MaterialTheme.typography.bodySmall,
                            color = AetherCyan
                        )
                        OutlinedButton(
                            onClick = onOpenBeastGearGuide,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("beast_guide_open_crests_button")
                        ) {
                            Text("Open Town Professions (Companion Crests)")
                        }
                    }
                }
            }
        }

        // Beast Fusion / Same-Type Merging Chamber
        item {
            val mergeCandidates = creatures.filterNot { endgameState.activeErrands.containsKey(it.id) }
            val primary = mergeCandidates.firstOrNull { it.id == mergePrimaryId }
                ?: mergeCandidates.firstOrNull { it.id == hero.activeCreatureId }
                ?: mergeCandidates.firstOrNull()
            val donorChoices = if (primary != null) mergeCandidates.filterNot { it.id == primary.id } else emptyList()
            val donor = donorChoices.firstOrNull { it.id == mergeDonorId }
                ?: donorChoices.firstOrNull { primary != null && it.speciesId.equals(primary.speciesId, true) }
                ?: donorChoices.firstOrNull { primary != null && it.element.equals(primary.element, true) }
                ?: donorChoices.firstOrNull()
            val preview: BeastMergePreview? = if (primary != null && donor != null) {
                AcademyCatalog.computeBeastMerge(primary, donor)
            } else null

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.5.dp, AmethystArcane),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.MergeType, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(20.dp))
                        Text("Resonant Beast Merge Chamber", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                    }
                    if (primary == null || donor == null || preview == null) {
                        Text(
                            text = "Have at least 2 idle beasts to unlock Merging! Summon another Aetherkin — fusing two of the SAME species gives a 2x stat & bond resonance boost.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Choose Primary (keeps name & skill) and Donor (absorbed for growth):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            mergeCandidates.forEach { c ->
                                FilterChip(
                                    selected = c.id == primary.id,
                                    onClick = { mergePrimaryId = c.id },
                                    label = { Text("Main: ${c.customName}", style = MaterialTheme.typography.labelSmall) },
                                    modifier = Modifier.testTag("merge_primary_${c.id}")
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            donorChoices.forEach { c ->
                                val sameSp = c.speciesId.equals(primary.speciesId, true)
                                val sameEl = c.element.equals(primary.element, true)
                                val tag = if (sameSp) " [2x!]" else if (sameEl) " [1.5x]" else ""
                                FilterChip(
                                    selected = c.id == donor.id,
                                    onClick = { mergeDonorId = c.id },
                                    label = { Text("Fuse: ${c.customName}$tag", style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (sameSp) GuildGold else AmethystArcane,
                                        selectedLabelColor = ObsidianBg
                                    ),
                                    modifier = Modifier.testTag("merge_donor_${c.id}")
                                )
                            }
                        }
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (preview.sameSpecies) GuildGold else ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = preview.synergyLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (preview.sameSpecies) GuildGold else if (preview.sameElement) AetherCyan else EmeraldSage
                                )
                                Text(
                                    text = "${primary.customName}: Lv.${primary.level} -> Lv.${preview.newLevel} • ATK +${preview.atkGain} • DEF +${preview.defGain} • SPD +${preview.spdGain} • Bond +${preview.bondGain}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Button(
                            onClick = { confirmMergePair = primary to donor },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (preview.sameSpecies) GuildGold else AmethystArcane,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("merge_beasts_button")
                        ) {
                            Icon(Icons.Rounded.MergeType, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Merge ${donor.customName} -> ${primary.customName}")
                        }
                    }
                }
            }
        }

        item {
            DismissibleHintBanner(
                hintId = GameHintIds.BEAST_SANCTUARY,
                text = "Bond with companions to reach Ascended & Mythic Apex evolutions, or dispatch idle beasts on timed Errands for Gold, AP & Spheres.",
                visible = showBeastHint,
                animationsEnabled = animationsEnabled,
                accentColor = EmeraldSage,
                onDismiss = { _ -> onDismissBeastHint() }
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SanctuaryViewFilter.entries.forEach { filter ->
                    val labelText = when (filter) {
                        SanctuaryViewFilter.ALL -> "All (${creatures.size})"
                        SanctuaryViewFilter.COMPANIONS -> "Companions (${creatures.size})"
                        SanctuaryViewFilter.ERRANDS -> if (readyErrandCount > 0) {
                            "Errands ($readyErrandCount Ready)"
                        } else {
                            "Errands (${endgameState.activeErrands.size} Out)"
                        }
                    }
                    FilterChip(
                        selected = viewFilter == filter,
                        onClick = { viewFilter = filter },
                        label = { Text(labelText) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GuildGold,
                            selectedLabelColor = ObsidianBg
                        ),
                        modifier = Modifier.testTag("beast_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (viewFilter != SanctuaryViewFilter.ERRANDS) {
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
        }

        // Sanctuary Companion Errands Card
        if (viewFilter != SanctuaryViewFilter.COMPANIONS) {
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
        }

        if (viewFilter != SanctuaryViewFilter.ERRANDS) {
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

    confirmMergePair?.let { (primary, donor) ->
        val preview = AcademyCatalog.computeBeastMerge(primary, donor)
        AlertDialog(
            onDismissRequest = { confirmMergePair = null },
            containerColor = ObsidianSurface,
            title = { Text("Confirm Beast Merge", color = GuildGold) },
            text = {
                Text(
                    text = "Fuse ${donor.customName} (${donor.element}) into ${primary.customName}?\n\n" +
                        "${preview.synergyLabel}\n" +
                        "Lv.${primary.level} -> Lv.${preview.newLevel}, ATK +${preview.atkGain}, DEF +${preview.defGain}, SPD +${preview.spdGain}, Bond +${preview.bondGain}.\n\n" +
                        "${donor.customName} will be permanently absorbed into ${primary.customName}'s spirit.",
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmMergePair = null
                        mergeDonorId = null
                        onMergeCreatures(primary, donor)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("confirm_merge_beasts_button")
                ) {
                    Text("Merge Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmMergePair = null }) {
                    Text("Cancel", color = AetherCyan)
                }
            }
        )
    }
}

