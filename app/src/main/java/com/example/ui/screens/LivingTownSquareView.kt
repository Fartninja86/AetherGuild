package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.HeroProfile
import com.example.model.LivingTownEcosystemCatalog
import com.example.model.TownDayPhase
import com.example.model.TownGatherNode
import com.example.model.TownNpcProfile
import com.example.model.WorldCraftRecipe
import com.example.model.WorldCraftRewardType
import com.example.model.WorldInventoryStore
import com.example.model.WorldMaterial
import com.example.model.WorldWeather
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
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Interactive Living Town Square Ecosystem:
 * - Animated top-down town map with landmarks, fountain, time-of-day lighting, & dynamic weather
 * - 8 living NPCs (5 shop owners/steward + 3 roaming NPC adventurers) you can tap for profiles & neural voices
 * - 6 tappable gatherable world resource nodes that regrow over time & gain weather bonus yields
 * - World-Material Crafting vs Store Purchase bench ("Buy from store, OR craft for BETTER quality & bonus!")
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LivingTownSquareCard(
    hero: HeroProfile,
    dayPhase: TownDayPhase,
    animationsEnabled: Boolean = true,
    onSpeakNpcVoice: (npc: TownNpcProfile, line: String) -> Unit = { _, _ -> },
    onCraftWorldItem: (recipe: WorldCraftRecipe, boughtFromStore: Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val store = remember(hero.userId) { WorldInventoryStore(context, hero.userId) }

    var inventory by remember(hero.userId) { mutableStateOf(store.loadInventory()) }
    var nodeCooldowns by remember(hero.userId) { mutableStateOf(store.loadCooldowns()) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var worldTick by remember { mutableIntStateOf(0) }
    var timeSec by remember { mutableFloatStateOf(0f) }
    var statusBanner by remember { mutableStateOf("Tap any glowing node on the map to gather materials, or tap any NPC to meet & hear their voice!") }
    var selectedNpc by remember { mutableStateOf<TownNpcProfile?>(null) }

    val weather = remember(dayPhase, worldTick) {
        WorldWeather.forPhaseAndTick(dayPhase, worldTick)
    }

    // Gentle ecosystem timer (updates regrow clocks, weather cycle, and wandering NPCs)
    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            var lastNanos = 0L
            var secAccum = 0f
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos != 0L) {
                        val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        timeSec += dt
                        secAccum += dt
                        if (secAccum >= 1f) {
                            secAccum = 0f
                            nowMs = System.currentTimeMillis()
                            if (timeSec.toInt() % 35 == 0) worldTick++
                        }
                    }
                    lastNanos = now
                }
            }
        } else {
            while (true) {
                delay(1200L)
                val cur = System.currentTimeMillis()
                val hasActiveCooldown = nodeCooldowns.values.any { it > cur }
                if (hasActiveCooldown || nowMs == 0L) {
                    nowMs = cur
                }
            }
        }
    }

    fun isNodeReady(node: TownGatherNode): Boolean =
        (nodeCooldowns[node.id] ?: 0L) <= nowMs

    fun harvestNode(node: TownGatherNode) {
        if (!isNodeReady(node)) {
            val leftSec = (((nodeCooldowns[node.id] ?: 0L) - nowMs) / 1000L).coerceAtLeast(1L)
            statusBanner = "${node.material.displayName} is regrowing (${leftSec}s left)."
            return
        }
        val weatherBonus = if (weather.bonusMaterial == node.material) 1 else 0
        val gained = node.baseYield + weatherBonus
        val nextInv = inventory.toMutableMap()
        nextInv[node.material] = (nextInv[node.material] ?: 0) + gained
        val nextCd = nodeCooldowns.toMutableMap()
        nextCd[node.id] = nowMs + node.regrowSeconds * 1000L
        inventory = nextInv
        nodeCooldowns = nextCd
        store.saveInventory(nextInv)
        store.saveCooldowns(nextCd)
        statusBanner = if (weatherBonus > 0) {
            "Gathered +$gained ${node.material.displayName} (+1 ${weather.displayName} Bonus!)"
        } else {
            "Gathered +$gained ${node.material.displayName} from ${node.material.originLabel}!"
        }
    }

    fun storeCostFor(recipe: WorldCraftRecipe): Long =
        LivingTownEcosystemCatalog.storeCostFor(recipe)

    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.5.dp, AetherCyan.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("living_town_square_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header + Live Weather Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Park, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(18.dp))
                        Text("Oakhaven Living Square", style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "${dayPhase.displayName} • ${weather.displayName} • 8 Active NPCs",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                }
                OutlinedButton(
                    onClick = { worldTick++ },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cycle_weather_button")
                ) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Shift Sky", style = MaterialTheme.typography.labelSmall)
                }
            }

            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, weather.bonusMaterial.color.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Eco, contentDescription = null, tint = weather.bonusMaterial.color, modifier = Modifier.size(16.dp))
                    Text(
                        text = weather.ecosystemNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Interactive Top-Down Living Town Map Canvas
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(nowMs, timeSec, animationsEnabled) {
                            detectTapGestures { offset ->
                                val tapX = offset.x / widthPx
                                val tapY = offset.y / heightPx

                                // Priority 1: Check Gather Nodes
                                val hitNode = LivingTownEcosystemCatalog.gatherNodes.minByOrNull { node ->
                                    hypot(node.xFrac - tapX, node.yFrac - tapY)
                                }
                                if (hitNode != null && hypot(hitNode.xFrac - tapX, hitNode.yFrac - tapY) < 0.085f) {
                                    harvestNode(hitNode)
                                    return@detectTapGestures
                                }

                                // Priority 2: Check Living NPCs
                                val hitNpc = LivingTownEcosystemCatalog.townNpcs.minByOrNull { npc ->
                                    val (nx, ny) = LivingTownEcosystemCatalog.npcPosition(npc, timeSec, animationsEnabled)
                                    hypot(nx - tapX, ny - tapY)
                                }
                                if (hitNpc != null) {
                                    val (nx, ny) = LivingTownEcosystemCatalog.npcPosition(hitNpc, timeSec, animationsEnabled)
                                    if (hypot(nx - tapX, ny - tapY) < 0.095f) {
                                        selectedNpc = hitNpc
                                    }
                                }
                            }
                        }
                        .testTag("living_town_map_canvas")
                ) {
                    val skyBase = when (dayPhase) {
                        TownDayPhase.MORNING -> listOf(Color(0xFF1F3834), Color(0xFF28483E))
                        TownDayPhase.AFTERNOON -> listOf(Color(0xFF1E3B2E), Color(0xFF2B4D36))
                        TownDayPhase.EVENING -> listOf(Color(0xFF2D2538), Color(0xFF3E2D36))
                        TownDayPhase.NIGHT -> listOf(Color(0xFF101528), Color(0xFF1A223D))
                    }
                    drawRect(brush = Brush.verticalGradient(skyBase))

                    // Cobblestone crossroads & plaza ring
                    val center = Offset(size.width * 0.5f, size.height * 0.50f)
                    drawRect(
                        color = Color(0xFF3B3F52).copy(alpha = 0.72f),
                        topLeft = Offset(size.width * 0.43f, size.height * 0.12f),
                        size = Size(size.width * 0.14f, size.height * 0.78f)
                    )
                    drawRect(
                        color = Color(0xFF3B3F52).copy(alpha = 0.72f),
                        topLeft = Offset(size.width * 0.12f, size.height * 0.44f),
                        size = Size(size.width * 0.76f, size.height * 0.13f)
                    )
                    drawCircle(
                        color = Color(0xFF474E68).copy(alpha = 0.85f),
                        radius = size.minDimension * 0.22f,
                        center = center
                    )
                    // Town Fountain
                    drawCircle(
                        color = AetherCyan.copy(alpha = 0.52f),
                        radius = size.minDimension * 0.085f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = size.minDimension * (0.04f + if (animationsEnabled) sin(timeSec * 2.5f) * 0.008f else 0f),
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Landmarks / Shops
                    LivingTownEcosystemCatalog.landmarks.forEach { lm ->
                        val lw = size.width * lm.widthFrac
                        val lh = size.height * lm.heightFrac
                        val left = size.width * lm.xFrac - lw / 2f
                        val top = size.height * lm.yFrac - lh / 2f
                        drawRoundRect(
                            color = Color(lm.roofColorHex),
                            topLeft = Offset(left, top),
                            size = Size(lw, lh),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.35f),
                            topLeft = Offset(left, top),
                            size = Size(lw, lh),
                            cornerRadius = CornerRadius(12f, 12f),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // Weather tint & subtle falling particles (skipped on Android Lite)
                    drawRect(color = weather.tint)
                    if (animationsEnabled && weather.particleCount > 0) {
                        for (i in 0 until weather.particleCount) {
                            val px = ((i * 73f + timeSec * 22f) % 100f) / 100f * size.width
                            val py = ((i * 41f + timeSec * 36f) % 100f) / 100f * size.height
                            drawCircle(
                                color = weather.bonusMaterial.color.copy(alpha = 0.45f),
                                radius = 2.4.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }
                    }

                    // Gatherable World Nodes
                    LivingTownEcosystemCatalog.gatherNodes.forEach { node ->
                        val ready = isNodeReady(node)
                        val pos = Offset(size.width * node.xFrac, size.height * node.yFrac)
                        if (ready && animationsEnabled) {
                            val pulse = 11f + sin(timeSec * 3.2f + node.xFrac * 10f) * 3f
                            drawCircle(
                                color = node.material.color.copy(alpha = 0.28f),
                                radius = pulse.dp.toPx(),
                                center = pos
                            )
                        }
                        drawCircle(
                            color = if (ready) node.material.color else Color(0xFF455A64),
                            radius = 7.5.dp.toPx(),
                            center = pos
                        )
                        drawCircle(
                            color = if (ready) Color.White else Color.DarkGray,
                            radius = 7.5.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // Living NPCs (Shop Owners + Roaming Adventurers)
                    LivingTownEcosystemCatalog.townNpcs.forEach { npc ->
                        val (nx, ny) = LivingTownEcosystemCatalog.npcPosition(npc, timeSec, animationsEnabled)
                        val pos = Offset(size.width * nx, size.height * ny)
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.42f),
                            radius = 8.dp.toPx(),
                            center = Offset(pos.x, pos.y + 3.dp.toPx())
                        )
                        drawCircle(
                            color = npc.accent,
                            radius = if (npc.isRoamingAdventurer) 6.5.dp.toPx() else 8.dp.toPx(),
                            center = pos
                        )
                        drawCircle(
                            color = if (npc.isRoamingAdventurer) Color.White else GuildGold,
                            radius = if (npc.isRoamingAdventurer) 6.5.dp.toPx() else 8.dp.toPx(),
                            center = pos,
                            style = Stroke(width = 1.8.dp.toPx())
                        )
                    }
                }

                Surface(
                    color = ObsidianBg.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "Gold Ring = Shop Owner • White Ring = Roaming NPC • Glowing Dot = Gather Node",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Live Gather / Ecosystem Status Feedback
            Surface(
                color = ObsidianSurfaceHigh,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldSage,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            // Quick NPC Strip (easy accessible tapping for profiles & neural voices)
            Text("Town Residents & Roaming NPC Players (Tap for Profile & Voice):", style = MaterialTheme.typography.labelSmall, color = GuildGold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LivingTownEcosystemCatalog.townNpcs.forEach { npc ->
                    OutlinedButton(
                        onClick = { selectedNpc = npc },
                        border = BorderStroke(1.dp, npc.accent.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("town_npc_chip_${npc.id}")
                    ) {
                        Text(
                            text = if (npc.isRoamingAdventurer) "${npc.shortName} (NPC)" else npc.shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = npc.accent
                        )
                    }
                }
            }

            // World Material Satchel
            Text("World Material Satchel (Gathered from Ecosystem):", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorldMaterial.entries.forEach { mat ->
                    val count = inventory[mat] ?: 0
                    val isBoosted = weather.bonusMaterial == mat
                    Surface(
                        color = mat.color.copy(alpha = if (count > 0) 0.16f else 0.06f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(if (isBoosted) 1.5.dp else 1.dp, if (isBoosted) GuildGold else mat.color.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "${mat.shortName}: $count${if (isBoosted) " ★" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = mat.color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // World Crafting Bench vs Store Purchase ("You can buy from stores, but it is BETTER to craft!")
            Surface(
                color = ObsidianBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GuildGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "World Crafting vs Store (Crafting Grants Superior Bonus!)",
                            style = MaterialTheme.typography.labelMedium,
                            color = GuildGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LivingTownEcosystemCatalog.craftRecipes.forEach { recipe ->
                        val canCraft = LivingTownEcosystemCatalog.canCraft(inventory, recipe)
                        val storePrice = storeCostFor(recipe)
                        val canBuy = storePrice > 0L && hero.gold >= storePrice
                        val ingLabel = recipe.ingredients.entries.joinToString(" • ") { (m, q) ->
                            val have = inventory[m] ?: 0
                            "${m.shortName} $have/$q"
                        }

                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (canCraft) EmeraldSage.copy(alpha = 0.7f) else ObsidianOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(recipe.title, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${recipe.rewardLabel} (+Craft Bonus!)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSage,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(ingLabel, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            val nextInv = inventory.toMutableMap()
                                            recipe.ingredients.forEach { (m, q) ->
                                                nextInv[m] = ((nextInv[m] ?: 0) - q).coerceAtLeast(0)
                                            }
                                            inventory = nextInv
                                            store.saveInventory(nextInv)
                                            statusBanner = "Master-Crafted ${recipe.title}! Got ${recipe.rewardLabel} + SUPERIOR Craft Bonus!"
                                            onCraftWorldItem(recipe, false)
                                        },
                                        enabled = canCraft,
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .weight(1.25f)
                                            .height(48.dp)
                                            .testTag("world_craft_${recipe.id}")
                                    ) {
                                        Icon(Icons.Rounded.Build, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Craft (Better!)", maxLines = 1)
                                    }
                                    if (storePrice > 0L) {
                                        OutlinedButton(
                                            onClick = {
                                                statusBanner = "Bought standard ${recipe.title} from store for ${storePrice}G (Crafting gives better yield!)."
                                                onCraftWorldItem(recipe, true)
                                            },
                                            enabled = canBuy,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("store_buy_${recipe.id}")
                                        ) {
                                            Icon(Icons.Rounded.ShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Buy ${storePrice}G", maxLines = 1)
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

    // Character Profile & Neural Voice Dialog for ANY Town Shop Owner or Roaming NPC Player
    selectedNpc?.let { npc ->
        BackHandler { selectedNpc = null }
        var showJoke by remember(npc.id) { mutableStateOf(false) }

        Dialog(onDismissRequest = { selectedNpc = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.8.dp, npc.accent),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("town_npc_profile_dialog_${npc.id}")
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(npc.name, style = MaterialTheme.typography.titleLarge, color = npc.accent, fontWeight = FontWeight.Bold)
                            Text("${npc.role} • ${npc.activityFor(dayPhase)}", style = MaterialTheme.typography.labelMedium, color = AetherCyan)
                            Text("Voice Actor: ${npc.prebuiltVoiceName} (Neural Studio Voice)", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                        }
                        IconButton(onClick = { selectedNpc = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close NPC profile")
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        npc.personalityTags.forEach { tag ->
                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, npc.accent.copy(alpha = 0.6f))
                            ) {
                                Text(tag, style = MaterialTheme.typography.labelSmall, color = npc.accent, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                            }
                        }
                    }

                    Text(npc.bio, style = MaterialTheme.typography.bodySmall, color = Color.White)

                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, npc.accent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "\"${if (showJoke) npc.unhingedJoke else npc.greetingLine}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = GuildGold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                showJoke = false
                                onSpeakNpcVoice(npc, npc.greetingLine)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = npc.accent, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("town_npc_speak_${npc.id}")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Speak", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                showJoke = true
                                onSpeakNpcVoice(npc, npc.unhingedJoke)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("town_npc_joke_${npc.id}")
                        ) {
                            Text("Unhinged Joke", maxLines = 1, color = npc.accent)
                        }
                    }
                }
            }
        }
    }
}
