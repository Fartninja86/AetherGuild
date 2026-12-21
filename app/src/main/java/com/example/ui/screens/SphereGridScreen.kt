package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AetherCreature
import com.example.model.GameWorldCatalog
import com.example.model.HeroProfile
import com.example.model.SkillUpgradeOption
import com.example.model.SphereGridCatalog
import com.example.model.SphereNode
import com.example.model.SphereNodeType
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.math.hypot

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SphereGridScreen(
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    onConvertAp: () -> Unit,
    onSynthesizeSphere: (String) -> Unit,
    onMoveToNode: (SphereNode) -> Unit,
    onUnlockActiveNode: () -> Unit,
    onUnlockSkillUpgrade: (SkillUpgradeOption) -> Unit
) {
    val stats = remember(hero, activeCreature) {
        SphereGridCatalog.computeStats(hero, activeCreature)
    }
    val activeNode = SphereGridCatalog.findNode(hero.activeNodeId) ?: SphereGridCatalog.nodes.first()
    var inspectedNode by remember(hero.activeNodeId) { mutableStateOf(activeNode) }

    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var zoom by remember { mutableFloatStateOf(1.05f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var isGridExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sphere Resources & Synthesis Bar (Spheres unlock abilities/tiers; movement is FREE)
        if (!isGridExpanded) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline)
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
                            Text(
                                text = "Sphere Grid • Free Travel • ${hero.sphereLevels} S.Lv • ${hero.ap} AP",
                                style = MaterialTheme.typography.titleSmall,
                                color = GuildGold
                            )
                            Text(
                                text = "HP ${stats.maxHp} • ATK ${stats.atk} • MAG ${stats.mag} • DEF ${stats.def} • Skill x${String.format("%.2f", stats.skillPowerMultiplier)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )
                        }
                        OutlinedButton(
                            onClick = onConvertAp,
                            enabled = hero.ap >= 30L,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("convert_ap_button")
                        ) {
                            Text("30 AP -> S.Lv", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SphereDistillChip(
                            label = if (hero.sphereLevels >= 1L) "Power ${hero.powerSpheres} (+1)" else "Power ${hero.powerSpheres}",
                            color = EmberCoral,
                            enabled = hero.sphereLevels >= 1L,
                            testTag = "distill_power_sphere",
                            onClick = { onSynthesizeSphere("powerSpheres") }
                        )
                        SphereDistillChip(
                            label = if (hero.sphereLevels >= 1L) "Mana ${hero.manaSpheres} (+1)" else "Mana ${hero.manaSpheres}",
                            color = AetherCyan,
                            enabled = hero.sphereLevels >= 1L,
                            testTag = "distill_mana_sphere",
                            onClick = { onSynthesizeSphere("manaSpheres") }
                        )
                        SphereDistillChip(
                            label = if (hero.sphereLevels >= 1L) "Ability ${hero.abilitySpheres} (+1)" else "Ability ${hero.abilitySpheres}",
                            color = EmeraldSage,
                            enabled = hero.sphereLevels >= 1L,
                            testTag = "distill_ability_sphere",
                            onClick = { onSynthesizeSphere("abilitySpheres") }
                        )
                        SphereDistillChip(
                            label = if (hero.sphereLevels >= 2L) "Key ${hero.keySpheres} (+1)" else "Key ${hero.keySpheres}",
                            color = GuildGold,
                            enabled = hero.sphereLevels >= 2L,
                            testTag = "distill_key_sphere",
                            onClick = { onSynthesizeSphere("keySpheres") }
                        )
                    }
                }
            }
        }

        // Larger Interactive Sphere Grid Canvas + Celestial Astrolabe Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .heightIn(min = if (isGridExpanded) 460.dp else 320.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ObsidianBg)
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panOffset = Offset(
                            x = (panOffset.x + dragAmount.x).coerceIn(-460f, 460f),
                            y = (panOffset.y + dragAmount.y).coerceIn(-460f, 460f)
                        )
                    }
                }
                .pointerInput(hero.activeNodeId, hero.unlockedNodeIds, zoom, panOffset) {
                    detectTapGestures { tapOffset ->
                        if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                        val cx = canvasSize.width / 2f + panOffset.x
                        val cy = canvasSize.height / 2f + panOffset.y
                        val radius = minOf(canvasSize.width, canvasSize.height) * 0.44f * zoom

                        val hit = SphereGridCatalog.nodes.minByOrNull { node ->
                            val nx = cx + node.x * radius
                            val ny = cy + node.y * radius
                            hypot(tapOffset.x - nx, tapOffset.y - ny)
                        }
                        if (hit != null) {
                            val hx = cx + hit.x * radius
                            val hy = cy + hit.y * radius
                            if (hypot(tapOffset.x - hx, tapOffset.y - hy) <= 72f) {
                                inspectedNode = hit
                                val canTravelFree = activeNode.neighbors.contains(hit.id) ||
                                    hero.unlockedNodeIds.contains(hit.id)
                                if (canTravelFree && hit.id != activeNode.id) {
                                    onMoveToNode(hit)
                                }
                            }
                        }
                    }
                }
        ) {
            // Enlarged high-detail celestial Sphere Grid artwork
            Image(
                painter = painterResource(id = R.drawable.img_sphere_grid_nexus_1797831323906),
                contentDescription = "Celestial Sphere Grid astrolabe background",
                contentScale = ContentScale.Crop,
                alpha = 0.56f,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val backdropScale = zoom.coerceIn(1f, 1.45f)
                        scaleX = backdropScale
                        scaleY = backdropScale
                        translationX = panOffset.x * 0.35f
                        translationY = panOffset.y * 0.35f
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.62f))
                        )
                    )
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f + panOffset.x
                val cy = size.height / 2f + panOffset.y
                val radius = minOf(size.width, size.height) * 0.44f * zoom

                fun pos(node: SphereNode) = Offset(cx + node.x * radius, cy + node.y * radius)

                // Draw connected edges
                val drawnEdges = mutableSetOf<String>()
                SphereGridCatalog.nodes.forEach { node ->
                    val p1 = pos(node)
                    node.neighbors.forEach { neighborId ->
                        val edgeKey = listOf(node.id, neighborId).sorted().joinToString("-")
                        if (drawnEdges.add(edgeKey)) {
                            val target = SphereGridCatalog.findNode(neighborId) ?: return@forEach
                            val p2 = pos(target)
                            val bothUnlocked = hero.unlockedNodeIds.contains(node.id) &&
                                hero.unlockedNodeIds.contains(target.id)
                            val reachableFromActive = (node.id == activeNode.id || target.id == activeNode.id)
                            drawLine(
                                color = when {
                                    bothUnlocked -> GuildGold.copy(alpha = 0.92f)
                                    reachableFromActive -> AetherCyan.copy(alpha = 0.85f)
                                    else -> ObsidianOutline.copy(alpha = 0.78f)
                                },
                                start = p1,
                                end = p2,
                                strokeWidth = if (bothUnlocked) 6f else if (reachableFromActive) 4.5f else 3f
                            )
                        }
                    }
                }

                // Draw enlarged nodes & tier upgrade halos
                SphereGridCatalog.nodes.forEach { node ->
                    val center = pos(node)
                    val isUnlocked = hero.unlockedNodeIds.contains(node.id)
                    val isCursor = hero.activeNodeId == node.id
                    val isInspected = inspectedNode.id == node.id
                    val isNeighbor = activeNode.neighbors.contains(node.id)
                    val hasUpgrades = SphereGridCatalog.upgradesForNode(node.id).isNotEmpty()
                    val hasReadyUpgrade = SphereGridCatalog.upgradesForNode(node.id).any {
                        SphereGridCatalog.canUnlockUpgrade(hero, it)
                    }

                    val nodeColor = when (node.type) {
                        SphereNodeType.START, SphereNodeType.NEXUS -> GuildGold
                        SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> EmberCoral
                        SphereNodeType.MAGIC, SphereNodeType.AGILITY -> AetherCyan
                        SphereNodeType.SKILL -> EmeraldSage
                        SphereNodeType.PARAGON -> AmethystArcane
                        SphereNodeType.LOCK_LV1, SphereNodeType.LOCK_LV2 -> Color(0xFF9C7CF8)
                    }

                    val nodeRadius = when (node.type) {
                        SphereNodeType.NEXUS -> 25.dp.toPx()
                        SphereNodeType.PARAGON -> 22.dp.toPx()
                        SphereNodeType.SKILL, SphereNodeType.START -> 19.dp.toPx()
                        else -> 14.dp.toPx()
                    } * zoom.coerceIn(0.85f, 1.25f)

                    if (node.type == SphereNodeType.PARAGON) {
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.30f),
                            radius = nodeRadius + 8.dp.toPx(),
                            center = center
                        )
                    }

                    if (isCursor) {
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.30f),
                            radius = nodeRadius + 11.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = GuildGold,
                            radius = nodeRadius + 6.dp.toPx(),
                            center = center,
                            style = Stroke(width = 3.5f)
                        )
                    } else if (isInspected || isNeighbor) {
                        drawCircle(
                            color = AetherCyan.copy(alpha = 0.72f),
                            radius = nodeRadius + 5.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2.5f)
                        )
                    }

                    drawCircle(
                        color = if (isUnlocked) nodeColor else ObsidianSurfaceHigh.copy(alpha = 0.92f),
                        radius = nodeRadius,
                        center = center
                    )
                    drawCircle(
                        color = if (hasReadyUpgrade) GuildGold else nodeColor,
                        radius = nodeRadius,
                        center = center,
                        style = Stroke(width = if (hasUpgrades) 4f else 3f)
                    )

                    if (hasUpgrades) {
                        drawCircle(
                            color = if (hasReadyUpgrade) GuildGold else AetherCyan,
                            radius = 4.dp.toPx(),
                            center = Offset(center.x + nodeRadius * 0.75f, center.y - nodeRadius * 0.75f)
                        )
                    }
                }
            }

            // Zoom, Reset & Expand controls
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.75f) }) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out", tint = AetherCyan)
                        }
                        IconButton(onClick = { zoom = (zoom + 0.15f).coerceAtMost(1.8f) }) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in", tint = AetherCyan)
                        }
                        IconButton(onClick = {
                            panOffset = Offset.Zero
                            zoom = 1.05f
                        }) {
                            Icon(Icons.Rounded.CenterFocusStrong, contentDescription = "Center grid", tint = GuildGold)
                        }
                        IconButton(
                            onClick = { isGridExpanded = !isGridExpanded },
                            modifier = Modifier.testTag("toggle_expand_grid_button")
                        ) {
                            Icon(
                                imageVector = if (isGridExpanded) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = if (isGridExpanded) "Collapse grid" else "Expand grid",
                                tint = GuildGold
                            )
                        }
                    }
                }
            }

            Surface(
                color = ObsidianBg.copy(alpha = 0.80f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Free Move • Tap neighbor or awakened node",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSage,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            if (isGridExpanded) {
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(10.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${inspectedNode.title} (${inspectedNode.branch})", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                            Text(
                                text = inspectedNode.unlockedAbility?.let { "Skill: $it" } ?: inspectedNode.type.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )
                        }
                        OutlinedButton(
                            onClick = { isGridExpanded = false },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Inspect & Evolve")
                        }
                    }
                }
            }
        }

        // Inspected / Active Node & Tiered Skill Evolutions Panel
        if (!isGridExpanded) {
            val inspectedUnlocked = hero.unlockedNodeIds.contains(inspectedNode.id)
            val cursorOnInspected = hero.activeNodeId == inspectedNode.id
            val canTravelToInspected = activeNode.neighbors.contains(inspectedNode.id) || inspectedUnlocked
            val missingNodeReqs = SphereGridCatalog.missingRequirementsForNode(hero, inspectedNode)
            val nodeUpgrades = SphereGridCatalog.upgradesForNode(inspectedNode.id)

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, if (cursorOnInspected) GuildGold else ObsidianOutline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 265.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${inspectedNode.title} (${inspectedNode.branch})",
                                style = MaterialTheme.typography.titleMedium,
                                color = GuildGold
                            )
                            Text(
                                text = buildString {
                                    append(inspectedNode.type.label)
                                    inspectedNode.unlockedAbility?.let { append(" • Skill: $it") }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherCyan
                            )
                        }
                        if (!inspectedUnlocked) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (inspectedNode.type == SphereNodeType.LOCK_LV1 ||
                                    inspectedNode.type == SphereNodeType.LOCK_LV2 ||
                                    inspectedNode.type == SphereNodeType.PARAGON
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = AmethystArcane,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = SphereGridCatalog.sphereCostFor(inspectedNode),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmethystArcane
                                )
                            }
                        } else {
                            Text("AWAKENED", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                        }
                    }

                    inspectedNode.abilityDescription?.let { desc ->
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    if (!inspectedUnlocked && missingNodeReqs.isNotEmpty()) {
                        Text(
                            text = "Requires: ${missingNodeReqs.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberCoral
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!cursorOnInspected && canTravelToInspected) {
                            OutlinedButton(
                                onClick = { onMoveToNode(inspectedNode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("step_node_button")
                            ) {
                                Text("Move Here (Free)")
                            }
                        }

                        if (cursorOnInspected && !inspectedUnlocked) {
                            Button(
                                onClick = onUnlockActiveNode,
                                enabled = SphereGridCatalog.canUnlockNode(hero, inspectedNode),
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("activate_node_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Activate (${SphereGridCatalog.sphereCostFor(inspectedNode)})")
                            }
                        }
                    }

                    if (nodeUpgrades.isNotEmpty()) {
                        HorizontalDivider(color = ObsidianOutline)
                        Text(
                            text = "High-Tier Skill Evolutions (Equipment & Profession Quality)",
                            style = MaterialTheme.typography.labelMedium,
                            color = GuildGold
                        )

                        nodeUpgrades.forEach { upgrade ->
                            val isUpgradeUnlocked = hero.unlockedNodeIds.contains(upgrade.id)
                            val missingUpgReqs = SphereGridCatalog.missingRequirementsForUpgrade(hero, upgrade)
                            val canEvolve = SphereGridCatalog.canUnlockUpgrade(hero, upgrade)
                            val costLabel = SphereGridCatalog.upgradeSphereCostLabel(upgrade)

                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isUpgradeUnlocked -> EmeraldSage
                                        canEvolve -> GuildGold
                                        else -> ObsidianOutline
                                    }
                                ),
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
                                        Text(
                                            text = upgrade.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isUpgradeUnlocked) EmeraldSage else GuildGold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isUpgradeUnlocked) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = "Evolved",
                                                    tint = EmeraldSage,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text("EVOLVED", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                            }
                                        } else {
                                            Text(costLabel, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                        }
                                    }

                                    Text(
                                        text = upgrade.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    // Requirement summary line
                                    val reqSummary = buildList {
                                        add("Hero Lv.${upgrade.requiredLevel}+")
                                        if (upgrade.minWeaponTier > 1) add("Weapon T${upgrade.minWeaponTier}+")
                                        if (upgrade.minCharmTier > 1) add("Charm T${upgrade.minCharmTier}+")
                                        upgrade.requiredProfession?.let { prof ->
                                            val profLv = GameWorldCatalog.professionLevel(
                                                GameWorldCatalog.professionXpFor(hero, prof)
                                            )
                                            add("${prof.displayName} Lv.${upgrade.minProfessionLevel}+ (yours Lv.$profLv)")
                                        }
                                    }.joinToString(" • ")

                                    Text(
                                        text = reqSummary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (missingUpgReqs.isEmpty()) EmeraldSage else AetherCyan
                                    )

                                    if (!isUpgradeUnlocked) {
                                        if (missingUpgReqs.isNotEmpty()) {
                                            Text(
                                                text = "Missing: ${missingUpgReqs.joinToString(", ")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmberCoral
                                            )
                                        }
                                        Button(
                                            onClick = { onUnlockSkillUpgrade(upgrade) },
                                            enabled = canEvolve,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = AmethystArcane,
                                                contentColor = ObsidianBg
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("upgrade_${upgrade.id}")
                                        ) {
                                            Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Evolve Tier ${upgrade.tier} ($costLabel)")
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
private fun SphereDistillChip(
    label: String,
    color: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.labelSmall, color = color) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = ObsidianSurfaceHigh,
            disabledContainerColor = ObsidianSurfaceHigh.copy(alpha = 0.72f)
        ),
        modifier = Modifier.testTag(testTag)
    )
}
