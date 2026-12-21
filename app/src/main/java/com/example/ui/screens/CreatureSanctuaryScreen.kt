package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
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
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import com.example.model.CreatureElement
import com.example.model.HeroProfile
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
fun CreatureSanctuaryScreen(
    hero: HeroProfile,
    creatures: List<AetherCreature>,
    aiBusy: Boolean,
    onSetActiveCreature: (String) -> Unit,
    onBondWithCreature: (AetherCreature) -> Unit,
    onSummonCreature: () -> Unit
) {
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
                        text = "Collected Aetherkin: ${creatures.size} • AI-Named Companions with Deterministic Battle Stats",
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
                                .testTag("feed_creature_${creature.id}")
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Feed Treat (25G)")
                        }
                        if (!isEquipped) {
                            Button(
                                onClick = { onSetActiveCreature(creature.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("equip_creature_${creature.id}")
                            ) {
                                Text("Set Companion")
                            }
                        }
                    }
                }
            }
        }
    }
}
