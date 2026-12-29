package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import com.example.R
import com.example.model.AetherCreature
import com.example.model.GameWorldCatalog
import com.example.model.HeroProfile
import com.example.model.SkillUpgradeOption
import com.example.model.SphereGridCatalog
import com.example.model.SphereNode
import com.example.model.SphereNodeType
import com.example.ui.components.DismissibleHintBanner
import com.example.ui.components.GameHintIds
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AscensionClass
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
    showGridHint: Boolean = true,
    animationsEnabled: Boolean = true,
    onDismissGridHint: () -> Unit = {},
    onConvertAp: () -> Unit,
    onSynthesizeSphere: (String) -> Unit,
    onMoveToNode: (SphereNode) -> Unit,
    onUnlockActiveNode: () -> Unit,
    onUnlockSkillUpgrade: (SkillUpgradeOption) -> Unit,
    onAscendClass: (AscensionClass) -> Unit = {}
) {
    val stats = remember(hero, activeCreature) {
        SphereGridCatalog.computeStats(hero, activeCreature)
    }
    val ascensionClass = remember(hero.unlockedNodeIds) {
        SphereGridCatalog.ascensionClassFor(hero)
    }
    val treeStatus = remember(hero.level, hero.unlockedNodeIds) {
        SphereGridCatalog.baseTreeCompletion(hero)
    }
    var viewingEvolvedTree by remember(ascensionClass?.id) {
        mutableStateOf(ascensionClass != null)
    }
    val displayedNodes = remember(viewingEvolvedTree, ascensionClass) {
        if (viewingEvolvedTree && ascensionClass != null) {
            SphereGridCatalog.evolvedNodesFor(ascensionClass)
        } else {
            SphereGridCatalog.nodes
        }
    }
    val activeNode = SphereGridCatalog.findNode(hero.activeNodeId) ?: displayedNodes.first()
    var inspectedNode by remember(hero.activeNodeId) { mutableStateOf(activeNode) }
    var showSkillDetails by remember { mutableStateOf(true) }
    var showAscensionDialog by remember { mutableStateOf(false) }

    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var zoom by remember { mutableFloatStateOf(1.05f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var isGridExpanded by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 680.dp

        val resourceBarBlock: @Composable () -> Unit = {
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

                        HorizontalDivider(color = ObsidianOutline.copy(alpha = 0.55f))

                        if (ascensionClass != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = viewingEvolvedTree,
                                    onClick = {
                                        viewingEvolvedTree = true
                                        panOffset = Offset.Zero
                                        val targetOrigin = SphereGridCatalog.findNode(ascensionClass.originNodeId)
                                        if (targetOrigin != null) {
                                            inspectedNode = targetOrigin
                                            showSkillDetails = true
                                            if (!hero.activeNodeId.startsWith("asc_")) {
                                                onMoveToNode(targetOrigin)
                                            }
                                        }
                                    },
                                    label = { Text("Evolved: ${ascensionClass.displayName}", maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmethystArcane,
                                        selectedLabelColor = ObsidianBg
                                    ),
                                    modifier = Modifier.testTag("toggle_evolved_tree_chip")
                                )
                                FilterChip(
                                    selected = !viewingEvolvedTree,
                                    onClick = {
                                        viewingEvolvedTree = false
                                        panOffset = Offset.Zero
                                        val origin = SphereGridCatalog.findNode(hero.heroClassEnum().startNodeId)
                                            ?: SphereGridCatalog.nodes.first()
                                        inspectedNode = origin
                                        showSkillDetails = true
                                        if (hero.activeNodeId.startsWith("asc_")) {
                                            onMoveToNode(origin)
                                        }
                                    },
                                    label = { Text("Origin Grid", maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GuildGold,
                                        selectedLabelColor = ObsidianBg
                                    ),
                                    modifier = Modifier.testTag("toggle_origin_tree_chip")
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (treeStatus.canAscend) {
                                            "Lv.99+ & Origin Tree Complete — Ready to Ascend!"
                                        } else {
                                            "Ascension Milestone: Lv.${hero.level}/99+ • Nodes ${treeStatus.unlockedNodes}/${treeStatus.totalNodes} • Evo ${treeStatus.unlockedUpgrades}/${treeStatus.totalUpgrades}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (treeStatus.canAscend) EmeraldSage else AmethystArcane
                                    )
                                }
                                if (treeStatus.canAscend) {
                                    Button(
                                        onClick = { showAscensionDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("open_ascension_dialog_button")
                                    ) {
                                        Text("Ascend!", style = MaterialTheme.typography.labelMedium)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { showAscensionDialog = true },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("open_ascension_dialog_button")
                                    ) {
                                        Text("Lv.99+ Paths", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isGridExpanded) {
                DismissibleHintBanner(
                    hintId = GameHintIds.GRID_NAV,
                    text = "Tap any neighbor or awakened node to move for free, or tap any distant node to preview its skill.",
                    visible = showGridHint,
                    animationsEnabled = animationsEnabled,
                    accentColor = EmeraldSage,
                    onDismiss = { onDismissGridHint() }
                )
            }
        }

        val gridCanvasBlock: @Composable (Modifier) -> Unit = { canvasMod ->
            Box(
                modifier = canvasMod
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
                .pointerInput(hero.activeNodeId, hero.unlockedNodeIds, zoom, panOffset, displayedNodes) {
                    detectTapGestures { tapOffset ->
                        if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                        val cx = canvasSize.width / 2f + panOffset.x
                        val cy = canvasSize.height / 2f + panOffset.y
                        val radius = minOf(canvasSize.width, canvasSize.height) * 0.44f * zoom

                        val hit = displayedNodes.minByOrNull { node ->
                            val nx = cx + node.x * radius
                            val ny = cy + node.y * radius
                            hypot(tapOffset.x - nx, tapOffset.y - ny)
                        }
                        if (hit != null) {
                            val hx = cx + hit.x * radius
                            val hy = cy + hit.y * radius
                            if (hypot(tapOffset.x - hx, tapOffset.y - hy) <= 72f) {
                                inspectedNode = hit
                                showSkillDetails = true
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
                val visibleIds = displayedNodes.map { it.id }.toSet()
                displayedNodes.forEach { node ->
                    val p1 = pos(node)
                    node.neighbors.forEach { neighborId ->
                        if (!visibleIds.contains(neighborId)) return@forEach
                        val edgeKey = listOf(node.id, neighborId).sorted().joinToString("-")
                        if (drawnEdges.add(edgeKey)) {
                            val target = SphereGridCatalog.findNode(neighborId) ?: return@forEach
                            val p2 = pos(target)
                            val bothUnlocked = hero.unlockedNodeIds.contains(node.id) &&
                                hero.unlockedNodeIds.contains(target.id)
                            val reachableFromActive = (node.id == activeNode.id || target.id == activeNode.id)
                            drawLine(
                                color = when {
                                    bothUnlocked -> if (viewingEvolvedTree) AmethystArcane.copy(alpha = 0.94f) else GuildGold.copy(alpha = 0.92f)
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
                displayedNodes.forEach { node ->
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

        }
        }

        val inspectorBlock: @Composable (Modifier) -> Unit = { cardMod ->
            val inspectedUnlocked = hero.unlockedNodeIds.contains(inspectedNode.id)
            val cursorOnInspected = hero.activeNodeId == inspectedNode.id
            val canTravelToInspected = activeNode.neighbors.contains(inspectedNode.id) || inspectedUnlocked
            val missingNodeReqs = SphereGridCatalog.missingRequirementsForNode(hero, inspectedNode)
            val nodeUpgrades = SphereGridCatalog.upgradesForNode(inspectedNode.id)

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, if (cursorOnInspected) GuildGold else AetherCyan.copy(alpha = 0.7f)),
                modifier = cardMod.testTag("sphere_node_inspector_card")
            ) {
            if (!showSkillDetails) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${inspectedNode.title} (${inspectedNode.branch})",
                            style = MaterialTheme.typography.titleSmall,
                            color = GuildGold
                        )
                        Text(
                            text = inspectedNode.unlockedAbility?.let { "Skill: $it" } ?: inspectedNode.type.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    IconButton(
                        onClick = { showSkillDetails = true },
                        modifier = Modifier.testTag("toggle_skill_details_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ExpandLess,
                            contentDescription = "Show skill details",
                            tint = GuildGold
                        )
                    }
                }
            } else {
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
                        IconButton(
                            onClick = { showSkillDetails = false },
                            modifier = Modifier.testTag("toggle_skill_details_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = "Minimize skill details",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    inspectedNode.abilityDescription?.let { desc ->
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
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
                                            val profXp = GameWorldCatalog.professionXpFor(hero, prof)
                                            val reqLabel = GameWorldCatalog.professionReqLabel(upgrade.minProfessionLevel)
                                            val nowLabel = GameWorldCatalog.professionRatingLabel(profXp)
                                            add("${prof.displayName} $reqLabel+ (yours $nowLabel)")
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

        if (isLandscape && !isGridExpanded) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridCanvasBlock(
                    Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .heightIn(min = 240.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    resourceBarBlock()
                    inspectorBlock(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                resourceBarBlock()
                gridCanvasBlock(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = if (isGridExpanded) 300.dp else 230.dp)
                )
                inspectorBlock(
                    Modifier
                        .fillMaxWidth()
                        .then(if (showSkillDetails) Modifier.heightIn(max = 310.dp) else Modifier)
                )
            }
        }
    }

    if (showAscensionDialog) {
        ClassAscensionDialog(
            hero = hero,
            treeStatus = treeStatus,
            onDismiss = { showAscensionDialog = false },
            onSelectAscension = { chosen ->
                showAscensionDialog = false
                viewingEvolvedTree = true
                onAscendClass(chosen)
            }
        )
    }
}

@Composable
private fun ClassAscensionDialog(
    hero: HeroProfile,
    treeStatus: com.example.model.BaseTreeCompletionStatus,
    onDismiss: () -> Unit,
    onSelectAscension: (AscensionClass) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val baseClass = hero.heroClassEnum()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, AmethystArcane),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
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
                        Text(
                            text = "Lv.99+ Higher Class Ascension",
                            style = MaterialTheme.typography.titleLarge,
                            color = GuildGold
                        )
                        Text(
                            text = "Reach Lv.99+ (no level cap!) and complete the Origin Skill Tree to evolve into a Higher Class & unlock a brand-new Evolved Skill Tree.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close ascension dialog")
                    }
                }

                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (treeStatus.canAscend) EmeraldSage else ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Ascension Requirements", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                        Text(
                            text = "• Hero Level 99+: Lv.${hero.level} ${if (treeStatus.isMaxLevel99) "(Met)" else ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (treeStatus.isMaxLevel99) EmeraldSage else EmberCoral
                        )
                        Text(
                            text = "• Origin Grid Nodes: ${treeStatus.unlockedNodes}/${treeStatus.totalNodes}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (treeStatus.unlockedNodes == treeStatus.totalNodes) EmeraldSage else GuildGold
                        )
                        Text(
                            text = "• Origin Skill Evolutions: ${treeStatus.unlockedUpgrades}/${treeStatus.totalUpgrades}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (treeStatus.unlockedUpgrades == treeStatus.totalUpgrades) EmeraldSage else GuildGold
                        )
                    }
                }

                AscensionClass.entries.forEach { asc ->
                    val isRecommended = asc.isRecommendedFor(baseClass)
                    Surface(
                        color = ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (isRecommended) GuildGold else AmethystArcane.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(asc.displayName, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                                    Text(asc.pathTitle, style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                }
                                if (isRecommended) {
                                    Text("LINEAGE MATCH", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                }
                            }
                            Text(asc.description, style = MaterialTheme.typography.bodySmall)
                            Text("Focus: ${asc.pathFocus}", style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                            Text(
                                text = "Base Boost: +${asc.bonusHp} HP, +${asc.bonusAtk} ATK, +${asc.bonusMag} MAG, +${asc.bonusDef} DEF, +${asc.bonusSpd} SPD • Apex: ${asc.apexAbility}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                            Button(
                                onClick = { onSelectAscension(asc) },
                                enabled = treeStatus.canAscend,
                                colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("confirm_ascend_${asc.id}")
                            ) {
                                Text(
                                    if (treeStatus.canAscend) {
                                        "Ascend to ${asc.displayName} & Evolve Skill Tree"
                                    } else {
                                        "Reach Lv.99 & Complete Origin Tree First"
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
