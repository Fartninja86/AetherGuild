package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.AetherCreature
import com.example.model.HeroProfile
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
    onMoveToNode: (SphereNode) -> Unit,
    onUnlockActiveNode: () -> Unit
) {
    val stats = remember(hero, activeCreature) {
        SphereGridCatalog.computeStats(hero, activeCreature)
    }
    val activeNode = SphereGridCatalog.findNode(hero.activeNodeId) ?: SphereGridCatalog.nodes.first()
    var inspectedNode by remember(hero.activeNodeId) { mutableStateOf(activeNode) }

    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sphere Resources & Stats Bar
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianOutline)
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
                    Text(
                        text = "Sphere Grid • S.Lv ${hero.sphereLevels} • AP ${hero.ap}",
                        style = MaterialTheme.typography.titleMedium,
                        color = GuildGold
                    )
                    OutlinedButton(
                        onClick = onConvertAp,
                        enabled = hero.ap >= 30L,
                        modifier = Modifier.testTag("convert_ap_button")
                    ) {
                        Text("30 AP -> +1 S.Lv", style = MaterialTheme.typography.labelSmall)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatChip("Power: ${hero.powerSpheres}", EmberCoral)
                    StatChip("Mana: ${hero.manaSpheres}", AetherCyan)
                    StatChip("Ability: ${hero.abilitySpheres}", EmeraldSage)
                    StatChip("Key: ${hero.keySpheres}", GuildGold)
                }

                Text(
                    text = "HP ${stats.maxHp}  •  ATK ${stats.atk}  •  MAG ${stats.mag}  •  DEF ${stats.def}  •  SPD ${stats.spd}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Interactive Pannable/Zoomable FFX Sphere Grid Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF1A2238), ObsidianBg)
                    )
                )
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        panOffset = Offset(
                            x = (panOffset.x + dragAmount.x).coerceIn(-350f, 350f),
                            y = (panOffset.y + dragAmount.y).coerceIn(-350f, 350f)
                        )
                    }
                }
                .pointerInput(hero.activeNodeId, zoom, panOffset) {
                    detectTapGestures { tapOffset ->
                        if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                        val cx = canvasSize.width / 2f + panOffset.x
                        val cy = canvasSize.height / 2f + panOffset.y
                        val radius = minOf(canvasSize.width, canvasSize.height) * 0.42f * zoom

                        val hit = SphereGridCatalog.nodes.minByOrNull { node ->
                            val nx = cx + node.x * radius
                            val ny = cy + node.y * radius
                            hypot(tapOffset.x - nx, tapOffset.y - ny)
                        }
                        if (hit != null) {
                            val hx = cx + hit.x * radius
                            val hy = cy + hit.y * radius
                            if (hypot(tapOffset.x - hx, tapOffset.y - hy) <= 64f) {
                                inspectedNode = hit
                                if (activeNode.neighbors.contains(hit.id)) {
                                    onMoveToNode(hit)
                                }
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f + panOffset.x
                val cy = size.height / 2f + panOffset.y
                val radius = minOf(size.width, size.height) * 0.42f * zoom

                fun pos(node: SphereNode) = Offset(cx + node.x * radius, cy + node.y * radius)

                // Draw edges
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
                                    bothUnlocked -> GuildGold.copy(alpha = 0.85f)
                                    reachableFromActive -> AetherCyan.copy(alpha = 0.7f)
                                    else -> ObsidianOutline.copy(alpha = 0.75f)
                                },
                                start = p1,
                                end = p2,
                                strokeWidth = if (bothUnlocked) 5f else 3f
                            )
                        }
                    }
                }

                // Draw nodes
                SphereGridCatalog.nodes.forEach { node ->
                    val center = pos(node)
                    val isUnlocked = hero.unlockedNodeIds.contains(node.id)
                    val isCursor = hero.activeNodeId == node.id
                    val isInspected = inspectedNode.id == node.id
                    val isNeighbor = activeNode.neighbors.contains(node.id)

                    val nodeColor = when (node.type) {
                        SphereNodeType.START, SphereNodeType.NEXUS -> GuildGold
                        SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> EmberCoral
                        SphereNodeType.MAGIC, SphereNodeType.AGILITY -> AetherCyan
                        SphereNodeType.SKILL -> EmeraldSage
                        SphereNodeType.LOCK_LV1, SphereNodeType.LOCK_LV2 -> AmethystArcane
                    }

                    val nodeRadius = when {
                        node.type == SphereNodeType.NEXUS -> 20.dp.toPx()
                        node.type == SphereNodeType.SKILL || node.type == SphereNodeType.START -> 16.dp.toPx()
                        else -> 13.dp.toPx()
                    } * zoom.coerceIn(0.85f, 1.25f)

                    if (isCursor) {
                        drawCircle(
                            color = GuildGold.copy(alpha = 0.28f),
                            radius = nodeRadius + 10.dp.toPx(),
                            center = center
                        )
                        drawCircle(
                            color = GuildGold,
                            radius = nodeRadius + 5.dp.toPx(),
                            center = center,
                            style = Stroke(width = 3f)
                        )
                    } else if (isInspected || isNeighbor) {
                        drawCircle(
                            color = AetherCyan.copy(alpha = 0.65f),
                            radius = nodeRadius + 4.dp.toPx(),
                            center = center,
                            style = Stroke(width = 2f)
                        )
                    }

                    drawCircle(
                        color = if (isUnlocked) nodeColor else ObsidianSurfaceHigh,
                        radius = nodeRadius,
                        center = center
                    )
                    drawCircle(
                        color = nodeColor,
                        radius = nodeRadius,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }
            }

            // Zoom controls
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                IconButton(onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.75f) }) {
                    Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom out", tint = AetherCyan)
                }
                IconButton(onClick = { zoom = (zoom + 0.15f).coerceAtMost(1.6f) }) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom in", tint = AetherCyan)
                }
            }

            Surface(
                color = ObsidianBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Drag to pan • Tap glowing adjacent nodes to step",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Inspected / Active Node Action Card
        val inspectedUnlocked = hero.unlockedNodeIds.contains(inspectedNode.id)
        val cursorOnInspected = hero.activeNodeId == inspectedNode.id
        val canStepToInspected = activeNode.neighbors.contains(inspectedNode.id)

        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, if (cursorOnInspected) GuildGold else ObsidianOutline)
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (inspectedNode.type == SphereNodeType.LOCK_LV1 || inspectedNode.type == SphereNodeType.LOCK_LV2) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = AmethystArcane, modifier = Modifier.size(16.dp))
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!cursorOnInspected && canStepToInspected) {
                        OutlinedButton(
                            onClick = { onMoveToNode(inspectedNode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("step_node_button")
                        ) {
                            Text(if (inspectedUnlocked) "Move Here (Free)" else "Move Here (1 S.Lv)")
                        }
                    }

                    if (cursorOnInspected && !inspectedUnlocked) {
                        Button(
                            onClick = onUnlockActiveNode,
                            enabled = SphereGridCatalog.canUnlockNode(hero, inspectedNode),
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("activate_node_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Activate Node")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(text: String, color: Color) {
    AssistChip(
        onClick = {},
        label = { Text(text, style = MaterialTheme.typography.labelSmall, color = color) },
        colors = AssistChipDefaults.assistChipColors(containerColor = ObsidianSurfaceHigh)
    )
}
