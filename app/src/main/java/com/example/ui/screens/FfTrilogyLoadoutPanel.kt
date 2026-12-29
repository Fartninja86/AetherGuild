package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Restaurant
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AetherMateria
import com.example.model.CampMealRecipe
import com.example.model.FfTrilogyCatalog
import com.example.model.FfTrilogyStore
import com.example.model.OverdriveStyle
import com.example.model.WorldInventoryStore
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

/**
 * Unified FF7 / FF10 / FF15 Loadout & Campfire Dialog:
 * - FF7: Equip up to 3 Aether Materia orbs (live combat stats!)
 * - FF10: Pick your Overdrive / Limit Charge Style (Warrior / Stoic / Tactician / Lone Wolf)
 * - FF15: Cook Campfire Meals from gathered World Materials for battle buffs!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FfTrilogyLoadoutDialog(
    userId: String,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val trilogyStore = remember(userId) { FfTrilogyStore(context, userId) }
    val invStore = remember(userId) { WorldInventoryStore(context, userId) }

    var loadout by remember(userId) { mutableStateOf(trilogyStore.load()) }
    var inventory by remember(userId) { mutableStateOf(invStore.loadInventory()) }
    var banner by remember { mutableStateOf("Equip up to 3 Materia orbs (FF7), pick an Overdrive style (FF10), or cook a Camp Meal (FF15)!") }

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
                .widthIn(max = 580.dp)
                .testTag("ff_trilogy_dialog")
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
                        Text("Materia, Overdrive & Camp", style = MaterialTheme.typography.titleLarge, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text("Inspired by Final Fantasy VII, X & XV", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_ff_trilogy_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close loadout")
                    }
                }

                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = banner,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSage,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // 1. FF7 Aether Materia Slots (3 max)
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(16.dp))
                            Text("FF7 • Aether Materia Slots (${loadout.equippedMateria.size}/${AetherMateria.MAX_EQUIPPED})", style = MaterialTheme.typography.titleSmall, color = EmeraldSage, fontWeight = FontWeight.Bold)
                        }
                        AetherMateria.entries.forEach { orb ->
                            val equipped = loadout.hasMateria(orb)
                            OutlinedButton(
                                onClick = {
                                    val next = loadout.toggleMateria(orb)
                                    loadout = next
                                    trilogyStore.save(next)
                                    banner = if (next.hasMateria(orb)) {
                                        "Slotted ${orb.displayName} (${orb.perkSummary})!"
                                    } else {
                                        "Removed ${orb.displayName}."
                                    }
                                },
                                border = BorderStroke(if (equipped) 2.dp else 1.dp, if (equipped) orb.color else ObsidianOutline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (equipped) orb.color.copy(alpha = 0.16f) else Color.Transparent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("materia_toggle_${orb.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${orb.shortCode} • ${orb.displayName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (equipped) orb.color else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (equipped) "SLOTTED" else orb.perkSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (equipped) GuildGold else Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. FF10 Overdrive / Limit Charge Mode
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AmethystArcane.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(16.dp))
                            Text("FF10 • Overdrive Charge Style", style = MaterialTheme.typography.titleSmall, color = AmethystArcane, fontWeight = FontWeight.Bold)
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OverdriveStyle.entries.forEach { style ->
                                val selected = loadout.overdriveStyle == style
                                OutlinedButton(
                                    onClick = {
                                        val next = loadout.copy(overdriveStyle = style)
                                        loadout = next
                                        trilogyStore.save(next)
                                        banner = "Overdrive set to ${style.displayName}: ${style.tagline}"
                                    },
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) style.accent else ObsidianOutline),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selected) style.accent.copy(alpha = 0.16f) else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("overdrive_style_${style.id}")
                                ) {
                                    Text(style.displayName, color = if (selected) style.accent else Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = "Active: ${loadout.overdriveStyle.tagline}",
                            style = MaterialTheme.typography.labelSmall,
                            color = loadout.overdriveStyle.accent
                        )
                    }
                }

                // 3. FF15 Campfire Cookout Meals
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(16.dp))
                            Text("FF15 • Campfire Cookout Meals", style = MaterialTheme.typography.titleSmall, color = EmberCoral, fontWeight = FontWeight.Bold)
                        }
                        loadout.activeCampMeal?.let { meal ->
                            Surface(
                                color = meal.accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, meal.accent)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = meal.accent, modifier = Modifier.size(16.dp))
                                    Text("Active Buff: ${meal.title} (${meal.buffLabel})", style = MaterialTheme.typography.labelSmall, color = meal.accent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        CampMealRecipe.entries.forEach { meal ->
                            val canCook = FfTrilogyCatalog.canCookMeal(inventory, meal)
                            val ingText = meal.ingredients.entries.joinToString(" • ") { (m, q) ->
                                "${m.shortName} ${inventory[m] ?: 0}/$q"
                            }
                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (loadout.activeCampMeal == meal) meal.accent else ObsidianOutline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(meal.title, style = MaterialTheme.typography.labelLarge, color = meal.accent, fontWeight = FontWeight.Bold)
                                        Text(meal.buffLabel, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                        Text(ingText, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            val nextInv = inventory.toMutableMap()
                                            meal.ingredients.forEach { (m, q) ->
                                                nextInv[m] = ((nextInv[m] ?: 0) - q).coerceAtLeast(0)
                                            }
                                            inventory = nextInv
                                            invStore.saveInventory(nextInv)
                                            val nextLoadout = loadout.copy(activeCampMeal = meal)
                                            loadout = nextLoadout
                                            trilogyStore.save(nextLoadout)
                                            banner = "Cooked ${meal.title}! Active: ${meal.buffLabel}"
                                        },
                                        enabled = canCook,
                                        colors = ButtonDefaults.buttonColors(containerColor = meal.accent, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("cook_meal_${meal.id}")
                                    ) {
                                        Text(if (loadout.activeCampMeal == meal) "Re-Cook" else "Cook")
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
