package com.example.ui.frontier

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FrontierSyncBridge
import com.example.data.GraphicsPerformanceState
import com.example.data.LocalGuestRpgRepository
import com.example.data.SyncStatus
import com.example.model.HeroRace
import com.example.model.survival.EpochGenerator
import com.example.model.survival.FrontierApTraversal
import com.example.model.survival.FrontierCombatAction
import com.example.model.survival.FrontierCombatEngine
import com.example.model.survival.FrontierCombatOutcome
import com.example.model.survival.FrontierCombatState
import com.example.model.survival.FrontierEventDeck
import com.example.model.survival.FrontierPersistenceStore
import com.example.model.survival.FrontierRules
import com.example.model.survival.FrontierSnapshot
import com.example.model.survival.FrontierTraversalVerb
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SlateMutedText
import com.example.BuildConfig
import com.example.data.GraphicsApiBackend
import com.example.frontier.render.Frontier3DRenderer
import com.example.frontier.render.FrontierPlayable3DShell
import com.example.frontier.render.FrontierRenderBridge
import com.example.frontier.render.FrontierSceneFrame
import com.example.frontier.render.PbrAssetResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen Rift-Scarred Frontier Vertical Slice (Phase 1 + Phase 2).
 * Completely decoupled from frozen monolithic screens; uses LocalGuestRpgRepository
 * via [FrontierSyncBridge] as the single source of truth during a run.
 */
@Composable
fun FrontierVerticalSliceDialog(
    perfState: GraphicsPerformanceState,
    juiceBus: FrontierJuiceBus,
    allowDebug3DToggle: Boolean = BuildConfig.DEBUG,
    initial3DStageEnabled: Boolean = true,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        FrontierVerticalSliceScreen(
            perfState = perfState,
            juiceBus = juiceBus,
            allowDebug3DToggle = allowDebug3DToggle,
            initial3DStageEnabled = initial3DStageEnabled,
            onBack = onDismiss
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FrontierVerticalSliceScreen(
    perfState: GraphicsPerformanceState,
    juiceBus: FrontierJuiceBus,
    initialSnapshot: FrontierSnapshot? = null,
    syncBridgeOverride: FrontierSyncBridge? = null,
    rendererOverride: Frontier3DRenderer? = null,
    allowDebug3DToggle: Boolean = BuildConfig.DEBUG,
    initial3DStageEnabled: Boolean = true,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { FrontierPersistenceStore(context) }
    val syncBridge = remember(context, syncBridgeOverride) {
        syncBridgeOverride ?: FrontierSyncBridge(
            localSource = LocalGuestRpgRepository(context)
        ).also { it.evaluateCloudReadiness() }
    }
    val renderBridge = remember(
        context,
        perfState.preference,
        perfState.lowGraphicsMode,
        perfState.animationsEnabled,
        perfState.hardware.graphicsApi,
        rendererOverride
    ) {
        rendererOverride ?: FrontierRenderBridge(
            perfState = perfState,
            assetResolver = PbrAssetResolver.fromAssetManager(context.assets)
        )
    }
    val syncStatus by syncBridge.syncStatus.collectAsStateWithLifecycle()
    val juiceState by juiceBus.state.collectAsStateWithLifecycle()
    val renderState by renderBridge.renderState.collectAsStateWithLifecycle()

    var snapshot by remember {
        mutableStateOf(
            initialSnapshot ?: store.load() ?: EpochGenerator.generateSnapshot(
                baseMapSeed = 42077L,
                epochNumber = 1,
                escalationIndex = 0,
                heroRace = HeroRace.HUMAN
            )
        )
    }
    var combat by remember { mutableStateOf<FrontierCombatState?>(null) }
    var lawsExpanded by remember { mutableStateOf(false) }
    var showScarsDialog by remember { mutableStateOf(false) }
    var use3DStage by remember(initial3DStageEnabled) { mutableStateOf(initial3DStageEnabled) }

    fun commitSnapshot(next: FrontierSnapshot) {
        snapshot = next
        store.save(next)
        scope.launch {
            syncBridge.updateHeroFields(
                mapOf(
                    "ap" to next.heroAp.toLong(),
                    "gold" to (next.bankedSalvage + next.unbankedSalvage).toLong()
                )
            )
        }
    }

    LaunchedEffect(combat != null, snapshot.currentSector.scar) {
        juiceBus.syncGenreForContext(inCombat = combat != null, scar = snapshot.currentSector.scar)
    }

    // Real-time 4-state AI ticker when in active skirmish
    LaunchedEffect(combat?.sectorId, combat?.outcome) {
        val active = combat ?: return@LaunchedEffect
        if (active.outcome != FrontierCombatOutcome.ONGOING) return@LaunchedEffect
        while (true) {
            delay(if (perfState.animationsEnabled) 120L else 220L)
            val current = combat ?: break
            if (current.outcome != FrontierCombatOutcome.ONGOING) break
            val ticked = FrontierCombatEngine.tickEnemyAi(
                state = current,
                dtSec = if (perfState.animationsEnabled) 0.12f else 0.22f
            )
            when (ticked.outcome) {
                FrontierCombatOutcome.DEFEAT -> {
                    val afterDefeat = FrontierRules.resolveCombatDefeat(snapshot, ticked)
                    commitSnapshot(afterDefeat)
                    combat = null
                    juiceBus.emit(FrontierJuiceEvent.DefeatDrop)
                    break
                }
                FrontierCombatOutcome.LEASHED_ESCAPE -> {
                    commitSnapshot(
                        snapshot.copy(
                            heroHp = ticked.heroHp.coerceAtLeast(1),
                            heroAp = ticked.heroAp,
                            lastDispatchNote = "Leashed away safely from ${ticked.foeName}."
                        )
                    )
                    combat = null
                    break
                }
                else -> combat = ticked
            }
        }
    }

    // Auto-clear AP flash / micro-shake after brief juice beat
    LaunchedEffect(juiceState.eventCount) {
        if (juiceState.eventCount > 0) {
            delay(180L)
            juiceBus.clearFlash()
        }
    }

    // Forward every feedback event to the thin 3D render bridge alongside HUD flash
    LaunchedEffect(juiceBus, renderBridge) {
        juiceBus.events.collect { evt ->
            renderBridge.applyFeedback(evt)
        }
    }

    // Release owned GPU backend cleanly when leaving Frontier screen
    DisposableEffect(renderBridge, rendererOverride) {
        onDispose {
            if (rendererOverride == null) {
                renderBridge.release()
            }
        }
    }

    BackHandler {
        if (combat != null) {
            combat = null
        } else {
            onBack()
        }
    }

    val sector = snapshot.currentSector
    val scarColor = Color(sector.scar.tintHex)
    val heroApFraction = (snapshot.heroAp.toFloat() / snapshot.maxAp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val heroApBucket = (heroApFraction * 20f).roundToInt()

    val sceneFrame = remember(
        sector.sectorId,
        sector.scar,
        sector.outpostStatus,
        sector.factionUnrest,
        heroApBucket,
        combat != null,
        sector.compassBearingDeg
    ) {
        FrontierSceneFrame(
            sectorId = sector.sectorId,
            scar = sector.scar,
            outpostStatus = sector.outpostStatus,
            unrest = sector.factionUnrest,
            heroApFraction = heroApFraction,
            inCombat = combat != null,
            compassBearingDeg = sector.compassBearingDeg
        )
    }

    // Sync 3D render bridge ONLY when active sector, scar, outpost, unrest, combat mode, or AP bucket changes
    LaunchedEffect(renderBridge, sceneFrame.deduplicationKey) {
        renderBridge.syncFrame(sceneFrame)
    }

    val scaledBackdrop = remember(sector.scar, sector.hasHearth, perfState.lowGraphicsMode, perfState.animationsEnabled) {
        val anchor = FrontierDrawableScaler.anchorForSector(sector.scar, sector.hasHearth)
        FrontierDrawableScaler.loadScaledBitmap(context, anchor, perfState)
    }
    val gradeFilter = remember(sector.scar) {
        ColorFilter.colorMatrix(FrontierDrawableScaler.frontierColorGradeMatrix(sector.scar))
    }

    FrontierPlayable3DShell(
        sceneFrame = sceneFrame,
        feedbackBus = juiceBus,
        qualityTier = renderState.tier,
        preferredBackend = renderState.backend,
        enable3DStage = use3DStage
    ) {
            if (allowDebug3DToggle) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frontier_stage_toggle_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "STAGE:",
                        color = SlateMutedText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    StageModeChip(
                        label = if (use3DStage) "3D (FILAMENT)" else "FLAT FALLBACK",
                        active = use3DStage,
                        onClick = { use3DStage = !use3DStage }
                    )
                }
            }

            // 1. Slim Top Epoch Stamp & Survival Law Pill (translucent over 3D stage)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, scarColor.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { lawsExpanded = !lawsExpanded }
                    .testTag("frontier_epoch_law_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("frontier_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to title",
                            tint = GuildGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EPOCH ${snapshot.epochNumber} • DAY ${snapshot.day} • ${snapshot.activeLaws.size} LAWS",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = GuildGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Seed #${snapshot.baseMapSeed} • Pressure ${snapshot.pressureScore} • Tap for laws",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ObsidianOutline)
                    ) {
                        Text(
                            text = "T${snapshot.gearTier}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldSage,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Expandable written Survival Laws strip
            AnimatedVisibility(visible = lawsExpanded) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurfaceHigh),
                    border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "ACTIVE SURVIVAL LAWS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GuildGold
                        )
                        snapshot.activeLaws.forEach { law ->
                            Text(
                                text = "• ${law.title}: ${law.writtenRule}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentText
                            )
                        }
                    }
                }
            }

            // 2. Non-fatal SyncStatus.Degraded warning banner (Phase 1.1)
            if (syncStatus is SyncStatus.Degraded) {
                val degraded = syncStatus as SyncStatus.Degraded
                Surface(
                    color = EmberCoral.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frontier_sync_degraded_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(18.dp))
                        Text(
                            text = degraded.bannerText,
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentText,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { syncBridge.dismissDegradedToLocal() }) {
                            Text("OK", color = GuildGold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 3. Color-Graded Mood Anchor Vista + Directional Rift Cue & AP Arc
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(
                    width = if (juiceState.activeApFlashHex != null) 2.dp else 1.dp,
                    color = juiceState.activeApFlashHex?.let { Color(it) } ?: scarColor.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (scaledBackdrop != null) {
                        Image(
                            bitmap = scaledBackdrop.asImageBitmap(),
                            contentDescription = sector.name,
                            contentScale = ContentScale.Crop,
                            colorFilter = gradeFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    val fogOverlayColor = renderState.atmosphere?.let { Color(it.fogColorHex) } ?: ObsidianBg
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        fogOverlayColor.copy(alpha = 0.90f),
                                        scarColor.copy(alpha = if (renderState.atmosphere != null) 0.22f else 0.18f),
                                        fogOverlayColor.copy(alpha = 0.85f)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Slim Contextual AP Arc (zero passive regen)
                        Box(
                            modifier = Modifier.size(86.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val apFrac = (snapshot.heroAp.toFloat() / snapshot.maxAp.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val arcColor = juiceState.activeApFlashHex?.let { Color(it) }
                                ?: if (snapshot.heroAp == 0) EmberCoral else GuildGold
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pad = 6f
                                drawArc(
                                    color = ObsidianOutline.copy(alpha = 0.8f),
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = Size(size.width - pad * 2, size.height - pad * 2),
                                    style = Stroke(width = 9f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = arcColor,
                                    startAngle = 135f,
                                    sweepAngle = 270f * apFrac,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = Size(size.width - pad * 2, size.height - pad * 2),
                                    style = Stroke(width = 9f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${snapshot.heroAp}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (snapshot.heroAp == 0) EmberCoral else GuildGold
                                )
                                Text(
                                    text = "AP • 0/s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMutedText
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = sector.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ParchmentText,
                                maxLines = 1
                            )
                            Text(
                                text = "${sector.scar.displayName} • ${sector.outpostStatus.displayName} Outpost",
                                style = MaterialTheme.typography.labelSmall,
                                color = scarColor,
                                maxLines = 1
                            )
                            Text(
                                text = "HP ${snapshot.heroHp}/${snapshot.maxHp} • Rations ${snapshot.rationsCount} • Unrest ${sector.factionUnrest}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentText.copy(alpha = 0.9f),
                                maxLines = 1
                            )
                            Text(
                                text = "Banked ${snapshot.bankedSalvage} • Unbanked ${snapshot.unbankedSalvage}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (snapshot.unbankedSalvage > 0) GuildGold else SlateMutedText,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Dispatch Strip
            Text(
                text = snapshot.lastDispatchNote,
                style = MaterialTheme.typography.bodySmall,
                color = AetherCyan,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            // Active Combat OR Frontier Exploration Hub
            val activeCombat = combat
            if (activeCombat != null) {
                FrontierCombatArena(
                    snapshot = snapshot,
                    combat = activeCombat,
                    shakePx = juiceState.activeShake,
                    animationsEnabled = perfState.animationsEnabled,
                    onAction = { action ->
                        val nextCombat = FrontierCombatEngine.performAction(activeCombat, snapshot, action)
                        when (nextCombat.outcome) {
                            FrontierCombatOutcome.VICTORY -> {
                                commitSnapshot(FrontierRules.resolveCombatVictory(snapshot, nextCombat))
                                combat = null
                                juiceBus.emit(FrontierJuiceEvent.VictoryClear)
                            }
                            FrontierCombatOutcome.DEFEAT -> {
                                commitSnapshot(FrontierRules.resolveCombatDefeat(snapshot, nextCombat))
                                combat = null
                                juiceBus.emit(FrontierJuiceEvent.DefeatDrop)
                            }
                            else -> {
                                if (action == FrontierCombatAction.GUARD_DODGE && nextCombat.perfectParries > activeCombat.perfectParries) {
                                    juiceBus.emit(FrontierJuiceEvent.TimedParryRefund(FrontierCombatEngine.TIMED_PARRY_AP_REFUND))
                                } else if (action != FrontierCombatAction.GUARD_DODGE) {
                                    juiceBus.emit(
                                        FrontierJuiceEvent.CombatHit(
                                            isFinisherOrBreak = nextCombat.comboStep == 3 || nextCombat.isStaggered,
                                            intensity = nextCombat.shakeIntensity
                                        )
                                    )
                                }
                                combat = nextCombat
                            }
                        }
                    },
                    onPullBackLeash = {
                        val leashed = FrontierCombatEngine.tickEnemyAi(
                            state = activeCombat,
                            dtSec = 0.1f,
                            heroPulledBackMeters = 20f
                        )
                        combat = leashed
                    }
                )
            } else {
                // 4. Sector Selector Strip (lightweight consequence-driven outposts)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    snapshot.sectors.forEach { s ->
                        val selected = s.sectorId == snapshot.currentSectorId
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    commitSnapshot(FrontierRules.travelToSector(snapshot, s.sectorId))
                                    juiceBus.emit(FrontierJuiceEvent.ApSpent(6, triggeredFailSafe = snapshot.heroAp < 6))
                                }
                            },
                            label = {
                                Text(
                                    text = "${s.name} (${s.scar.shortTag})",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("frontier_sector_${s.sectorId}")
                        )
                    }
                }

                // 5. Primary Action: Engage 3-Action Skirmish
                Button(
                    onClick = {
                        combat = FrontierCombatEngine.startEncounter(snapshot)
                        juiceBus.emit(FrontierJuiceEvent.EraOrEventShift(sector.foeName, sector.scar))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("frontier_engage_skirmish_button")
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ENGAGE ${sector.foeName.uppercase()} (${sector.riskLabel})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 6. The 5 Unified AP Traversal Verbs (Human 1.0x baseline + 0-AP fail-safes)
                Text(
                    text = "AP TRAVERSAL (ZERO PASSIVE REGEN • ${snapshot.heroRace.displayName.uppercase()} ${"%.2f".format(FrontierApTraversal.raceCostMultiplier(snapshot.heroRace))}x)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateMutedText
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FrontierTraversalVerb.entries.forEach { verb ->
                        val cost = FrontierApTraversal.computeApCost(verb, snapshot.heroRace, sector.apModifier)
                        val lowAp = snapshot.heroAp < cost
                        OutlinedButton(
                            onClick = {
                                val (next, result) = FrontierApTraversal.execute(snapshot, verb)
                                commitSnapshot(next)
                                juiceBus.emit(
                                    FrontierJuiceEvent.ApSpent(
                                        amount = result.apSpent,
                                        triggeredFailSafe = !result.succeededFullAction
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, if (lowAp) EmberCoral else AetherCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("frontier_verb_${verb.name.lowercase()}")
                        ) {
                            Text(
                                text = "${verb.label} ${if (lowAp) "(0-AP!)" else "-$cost AP"}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (lowAp) EmberCoral else ParchmentText,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 7. Explicit AP Recovery Beats, Event Clock & Epoch Roll
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val next = FrontierRules.restAtHearth(snapshot)
                            val delta = next.heroAp - snapshot.heroAp
                            commitSnapshot(next)
                            if (delta > 0) juiceBus.emit(FrontierJuiceEvent.HearthOrRationRecovery(delta))
                        },
                        border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_hearth_button")
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (sector.hasHearth) "Hearth" else "No Hearth", color = EmeraldSage, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            val next = FrontierRules.useRationTonic(snapshot)
                            val delta = next.heroAp - snapshot.heroAp
                            commitSnapshot(next)
                            if (delta > 0) juiceBus.emit(FrontierJuiceEvent.HearthOrRationRecovery(delta))
                        },
                        border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_ration_button")
                    ) {
                        Icon(Icons.Rounded.LunchDining, contentDescription = null, tint = GuildGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ration (${snapshot.rationsCount})", color = GuildGold, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            val (next, evt) = FrontierEventDeck.advanceDayAndTrigger(snapshot)
                            commitSnapshot(next)
                            juiceBus.emit(
                                FrontierJuiceEvent.EraOrEventShift(
                                    title = evt?.event?.title ?: "Quiet Day",
                                    scar = evt?.event?.scarMutation
                                )
                            )
                        },
                        border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_next_day_button")
                    ) {
                        Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Next Day", color = AetherCyan, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            val next = EpochGenerator.rollNextEpoch(snapshot)
                            commitSnapshot(next)
                            juiceBus.emit(FrontierJuiceEvent.EraOrEventShift("Epoch ${next.epochNumber}", next.currentSector.scar))
                        },
                        border = BorderStroke(1.dp, AmethystArcane.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_next_epoch_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Next Epoch", color = AmethystArcane, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            commitSnapshot(FrontierRules.upgradeGearAtHearth(snapshot))
                        },
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_upgrade_gear_button")
                    ) {
                        Icon(Icons.Rounded.Upgrade, contentDescription = null, tint = ParchmentText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gear +1", color = ParchmentText, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = { showScarsDialog = true },
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("frontier_scars_button")
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = ParchmentText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Scars (${snapshot.chronicleScars.size})", color = ParchmentText, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Compact footer showing active 3D render bridge tier, backend & KTX2 budget
            val backendShort = when (renderState.backend) {
                GraphicsApiBackend.VULKAN_PRIMARY -> "Vulkan"
                GraphicsApiBackend.OPENGLES_3_0_FALLBACK -> "GLES 3.0"
                GraphicsApiBackend.SOFTWARE_LITE_FALLBACK -> "Lite SW"
            }
            val fallbackHint = if (renderState.activeMaterial?.usedBaseFallback == true) " • base KTX2" else ""
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .testTag("frontier_render_budget_footer"),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, tint = SlateMutedText, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${renderState.tier.displayLabel} • $backendShort • ${renderState.tier.mapSummaryLabel} ≤${renderState.tier.targetSceneTextureMemoryMb}MB$fallbackHint",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = juiceState.activeMusicGenre.genreLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSage,
                    maxLines = 1
                )
            }
    }

    if (showScarsDialog) {
        AlertDialog(
            onDismissRequest = { showScarsDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Frontier Chronicle Scars", color = GuildGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (snapshot.chronicleScars.isEmpty()) {
                        Text(
                            text = "No scars recorded yet. Events, victories, and defeats leave permanent marks here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMutedText
                        )
                    } else {
                        snapshot.chronicleScars.take(8).forEach { scar ->
                            Text(
                                text = "E${scar.epochNumber} D${scar.day} • ${scar.headline}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (scar.lostUnbankedSalvage > 0) EmberCoral else ParchmentText
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showScarsDialog = false }) {
                    Text("Close", color = GuildGold)
                }
            }
        )
    }
}

@Composable
private fun StageModeChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag("frontier_stage_mode_chip")
    ) {
        Surface(
            color = if (active) AetherCyan.copy(alpha = 0.20f) else ObsidianSurface,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (active) AetherCyan else ObsidianOutline
            )
        ) {
            Text(
                text = label,
                color = if (active) ParchmentText else SlateMutedText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}
