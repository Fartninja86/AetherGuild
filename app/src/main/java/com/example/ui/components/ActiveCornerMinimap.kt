package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ActiveRadarSnapshot
import com.example.model.AreaRadarMarker
import com.example.model.RadarMarkerKind
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact active corner minimap anchored in the top-right gameplay viewport.
 * Can be tapped to open the full Area Radar Legend & Filter Inspector, or collapsed to a tiny 48.dp radar badge.
 */
@Composable
fun ActiveCornerMinimapHud(
    snapshot: ActiveRadarSnapshot,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    collapsed: Boolean,
    onToggleCollapse: () -> Unit,
    onOpenInspector: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sweepAngleDeg = if (animationsEnabled && !lowGraphicsMode && !collapsed) {
        val infinite = rememberInfiniteTransition(label = "minimap_radar_sweep")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "sweep_deg"
        )
        deg
    } else {
        45f
    }

    if (collapsed) {
        Surface(
            color = Color(0xDD0A1122),
            shape = CircleShape,
            border = BorderStroke(1.5.dp, AetherCyan.copy(alpha = 0.85f)),
            onClick = onToggleCollapse,
            modifier = modifier
                .size(48.dp)
                .testTag("corner_minimap_collapsed_pill")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Explore,
                    contentDescription = "Expand active corner map",
                    tint = GuildGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        return
    }

    Surface(
        color = Color(0xDE091020),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.4.dp, AetherCyan.copy(alpha = 0.78f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .width(126.dp)
            .testTag("corner_minimap_hud")
    ) {
        Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = snapshot.areaShortName,
                        style = MaterialTheme.typography.labelSmall,
                        color = GuildGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lv.${snapshot.heroLevel} Radar",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan,
                        maxLines = 1
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleCollapse)
                        .testTag("corner_minimap_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = "Minimize corner map",
                        tint = Color(0xFF9FB2CE),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Interactive Radar Canvas (tap opens full Inspector!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF060B17))
                    .border(1.dp, ObsidianOutline, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenInspector)
                    .testTag("corner_minimap_canvas_button")
            ) {
                Canvas(modifier = Modifier.fillMaxSize().testTag("corner_minimap_canvas")) {
                    drawRadarCanvas(
                        markers = snapshot.visibleMarkers,
                        sweepAngleDeg = sweepAngleDeg,
                        showSweep = animationsEnabled && !lowGraphicsMode,
                        compact = true
                    )
                }
            }

            val mCount = snapshot.visibleMarkers.count { it.kind == RadarMarkerKind.MONSTER }
            val hCount = snapshot.visibleMarkers.count { it.kind == RadarMarkerKind.HERB }
            val qCount = snapshot.visibleMarkers.count { it.kind == RadarMarkerKind.QUEST_OBJECTIVE }
            Text(
                text = "M:$mCount H:$hCount Q:$qCount • Tap",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldSage,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveAreaRadarDialog(
    snapshot: ActiveRadarSnapshot,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onDismiss: () -> Unit,
    onOpenWorldMap: (() -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)
    var kindFilter by remember { mutableStateOf<RadarMarkerKind?>(null) }

    val filtered = remember(snapshot.visibleMarkers, kindFilter) {
        if (kindFilter == null) snapshot.visibleMarkers
        else snapshot.visibleMarkers.filter { it.kind == kindFilter }
    }

    val sweepAngle = if (animationsEnabled && !lowGraphicsMode) {
        val infinite = rememberInfiniteTransition(label = "dialog_radar_sweep")
        val deg by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "dialog_sweep_deg"
        )
        deg
    } else {
        45f
    }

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
                .testTag("active_radar_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = GuildGold, modifier = Modifier.size(22.dp))
                        Column {
                            Text(snapshot.areaTitle, style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                            Text("${snapshot.actOrZoneLabel} • ${snapshot.radarSenseLabel}", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_active_radar_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close area radar")
                    }
                }

                // Expanded Interactive Radar Field
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF060B17))
                        .border(1.5.dp, AetherCyan.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().testTag("expanded_radar_canvas")) {
                        drawRadarCanvas(
                            markers = filtered,
                            sweepAngleDeg = sweepAngle,
                            showSweep = animationsEnabled && !lowGraphicsMode,
                            compact = false
                        )
                    }
                    Text(
                        text = "YOU (Lv.${snapshot.heroLevel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center).padding(top = 24.dp)
                    )
                }

                // Atmospheric Horizon & Perception Strip (spoiler-free)
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = snapshot.nextSensorUnlockHint ?: "Senses Attuned to Surroundings",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSage
                        )
                        Text(
                            text = "Uncharted regions and unspoken leads remain veiled in fog until your journey reaches them.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9FB2CE)
                        )
                    }
                }

                // Marker Category Filters
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = kindFilter == null,
                        onClick = { kindFilter = null },
                        label = { Text("All (${snapshot.visibleMarkers.size})") },
                        modifier = Modifier.testTag("radar_filter_all")
                    )
                    RadarMarkerKind.entries.forEach { kind ->
                        val count = snapshot.visibleMarkers.count { it.kind == kind }
                        FilterChip(
                            selected = kindFilter == kind,
                            onClick = { kindFilter = if (kindFilter == kind) null else kind },
                            label = { Text("${kind.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(kind.accentHex),
                                selectedLabelColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("radar_filter_${kind.name.lowercase()}")
                        )
                    }
                }

                // Detailed Marker Legend List
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    filtered.forEach { marker ->
                        val accent = Color(marker.kind.accentHex)
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth().testTag("radar_marker_${marker.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${marker.label}" + (marker.entityLevel?.let { " • Lv.$it" } ?: ""),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${marker.kind.label} • ${marker.detail}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                if (onOpenWorldMap != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenWorldMap()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("radar_open_world_map_button")
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Full World Map & Stables", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRadarCanvas(
    markers: List<AreaRadarMarker>,
    sweepAngleDeg: Float,
    showSweep: Boolean,
    compact: Boolean
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val maxR = size.minDimension * 0.45f

    // Concentric radar rings & crosshairs
    drawCircle(AetherCyan.copy(alpha = 0.18f), radius = maxR, center = center, style = Stroke(1.2f))
    drawCircle(AetherCyan.copy(alpha = 0.14f), radius = maxR * 0.56f, center = center, style = Stroke(1f))
    drawLine(AetherCyan.copy(alpha = 0.12f), Offset(center.x - maxR, center.y), Offset(center.x + maxR, center.y), 1f)
    drawLine(AetherCyan.copy(alpha = 0.12f), Offset(center.x, center.y - maxR), Offset(center.x, center.y + maxR), 1f)

    if (showSweep) {
        val rad = Math.toRadians(sweepAngleDeg.toDouble())
        val end = Offset(
            center.x + (cos(rad) * maxR).toFloat(),
            center.y + (sin(rad) * maxR).toFloat()
        )
        drawLine(AetherCyan.copy(alpha = 0.35f), center, end, strokeWidth = if (compact) 2f else 3f)
    }

    val rScale = if (compact) 0.72f else 1.15f
    markers.forEach { m ->
        val px = m.xFrac * size.width
        val py = m.yFrac * size.height
        val color = Color(m.kind.accentHex)
        when (m.kind) {
            RadarMarkerKind.MONSTER -> {
                val r = 6.5f * rScale
                val tri = Path().apply {
                    moveTo(px, py - r)
                    lineTo(px + r, py + r * 0.85f)
                    lineTo(px - r, py + r * 0.85f)
                    close()
                }
                drawPath(tri, color)
            }
            RadarMarkerKind.QUEST_OBJECTIVE, RadarMarkerKind.HIDDEN_AREA -> {
                val r = 7f * rScale
                val diamond = Path().apply {
                    moveTo(px, py - r)
                    lineTo(px + r, py)
                    lineTo(px, py + r)
                    lineTo(px - r, py)
                    close()
                }
                drawPath(diamond, color)
            }
            RadarMarkerKind.UNKNOWN_AREA -> {
                drawCircle(color.copy(alpha = 0.32f), radius = 11f * rScale, center = Offset(px, py))
                drawCircle(color.copy(alpha = 0.7f), radius = 4f * rScale, center = Offset(px, py))
            }
            RadarMarkerKind.HERB, RadarMarkerKind.NPC -> {
                drawCircle(color, radius = 5.2f * rScale, center = Offset(px, py))
            }
        }
    }

    // Center Player marker
    drawCircle(Color.White, radius = 5.5f * rScale, center = center)
    drawCircle(EmeraldSage, radius = 3.2f * rScale, center = center)
}
