package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExternalStorageCacheManager
import com.example.data.HdDownloadSummary
import com.example.data.HdTextureFirestoreRepository
import com.example.data.rememberHdPainter
import com.example.model.GuildCastCatalog
import com.example.model.HeroRace
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private data class RunnerHeroPick(
    val name: String,
    val roleLabel: String,
    val portraitResId: Int,
    val accentColor: Color
)

private data class SkyRunnerEntity(
    val x: Float, // 0..1.25 horizontal screen fraction
    val yHeight: Float, // 0 = ground, >0 = floating
    val isCoin: Boolean,
    val width: Float = 0.06f,
    val height: Float = 0.08f
)

/**
 * Interactive 2.5D/3D Mario-inspired Sky-Hop mini-game shown when HD-capable hardware
 * is detected at startup. While the player runs & jumps as a random character from
 * the game, the bottom panel prepares and installs the local HD texture & audio cache
 * pool (using removable SD card storage when available, up to 500 MB) and then
 * auto-switches the game to High Fidelity / 720p HD.
 */
@Composable
fun HdTextureLoaderMiniGame(
    animationsEnabled: Boolean = true,
    isLowRamDevice: Boolean = false,
    isGuest: Boolean = false,
    autoStartSync: Boolean = true,
    onGoogleSignIn: (() -> Unit)? = null,
    hdDownloader: (suspend (onProgress: (Float, String) -> Unit) -> Result<HdDownloadSummary>)? = null,
    onCompletedHdSetup: () -> Unit,
    onSkipHdSetup: () -> Unit
) {
    BackHandler(onBack = onSkipHdSetup)

    val context = LocalContext.current
    val density = LocalDensity.current.density.coerceAtLeast(1f)
    val storageManager = remember(context) { ExternalStorageCacheManager(context) }
    val storageSnap = remember {
        storageManager.inspectStorage(lowGraphicsMode = false, isLowRamDevice = isLowRamDevice)
    }

    // Pick a random playable character from the game's actual cast each launch
    val runner = remember {
        val pool = buildList {
            GuildCastCatalog.characters.forEach { member ->
                add(
                    RunnerHeroPick(
                        name = member.name,
                        roleLabel = member.role,
                        portraitResId = member.portraitResId,
                        accentColor = Color(member.accentHex)
                    )
                )
            }
            HeroRace.entries.forEach { race ->
                add(
                    RunnerHeroPick(
                        name = race.displayName,
                        roleLabel = "Wanderer",
                        portraitResId = race.portraitResId,
                        accentColor = GuildGold
                    )
                )
            }
        }
        pool.randomOrNull() ?: RunnerHeroPick(
            name = "Exile",
            roleLabel = "Sky Runner",
            portraitResId = HeroRace.HUMAN.portraitResId,
            accentColor = GuildGold
        )
    }

    // Real Firestore HD texture sync & local external/SD cache installation state
    var installProgress by remember { mutableFloatStateOf(0.02f) }
    var installStageLabel by remember {
        mutableStateOf(
            if (isGuest && hdDownloader == null) {
                "Sign in with Google to download HD textures via Firestore"
            } else {
                "Connecting to Firestore HD Texture Vault..."
            }
        )
    }
    var installReady by remember { mutableStateOf(false) }
    var downloadError by remember { mutableStateOf<String?>(null) }
    var retryToken by remember { mutableIntStateOf(0) }

    // 2.5D/3D platformer simulation state
    var playerY by remember { mutableFloatStateOf(0f) } // 0 = ground, max ~1.0
    var playerVy by remember { mutableFloatStateOf(0f) }
    var jumpsLeft by remember { mutableIntStateOf(2) } // Double-jump Mario feel!
    var scrollPhase by remember { mutableFloatStateOf(0f) }
    var coinsCollected by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var statusPop by remember { mutableStateOf("Tap JUMP to grab coins & hop blocks!") }
    var squashTimer by remember { mutableFloatStateOf(0f) }

    val entities = remember {
        mutableStateListOf(
            SkyRunnerEntity(x = 0.62f, yHeight = 0.34f, isCoin = true),
            SkyRunnerEntity(x = 0.72f, yHeight = 0.44f, isCoin = true),
            SkyRunnerEntity(x = 0.85f, yHeight = 0f, isCoin = false, width = 0.065f, height = 0.14f),
            SkyRunnerEntity(x = 1.05f, yHeight = 0.30f, isCoin = true)
        )
    }

    fun triggerJump() {
        if (jumpsLeft > 0) {
            playerVy = if (jumpsLeft == 2) 2.55f else 2.15f
            jumpsLeft -= 1
            squashTimer = 0.18f
            statusPop = if (jumpsLeft == 1) "HOP!" else "DOUBLE JUMP!"
        }
    }

    fun stepGame(dt: Float) {
        val safeDt = dt.coerceIn(0f, 0.05f)
        scrollPhase = (scrollPhase + safeDt * 0.58f) % 1000f
        if (squashTimer > 0f) squashTimer = (squashTimer - safeDt).coerceAtLeast(0f)

        // Gravity & ground landing
        playerVy -= 6.8f * safeDt
        playerY += playerVy * safeDt
        if (playerY <= 0f) {
            if (playerVy < -1.0f) squashTimer = 0.14f
            playerY = 0f
            playerVy = 0f
            jumpsLeft = 2
        }

        // Scroll entities & collisions
        val speed = 0.48f
        val playerX = 0.22f
        val iter = entities.listIterator()
        while (iter.hasNext()) {
            val e = iter.next()
            val nx = e.x - speed * safeDt
            if (nx < -0.15f) {
                val isCoin = Random.nextFloat() < 0.62f
                val spawnX = 1.05f + Random.nextFloat() * 0.28f
                val spawnY = if (isCoin) 0.14f + Random.nextFloat() * 0.42f else 0f
                iter.set(
                    SkyRunnerEntity(
                        x = spawnX,
                        yHeight = spawnY,
                        isCoin = isCoin,
                        width = if (isCoin) 0.05f else 0.065f,
                        height = if (isCoin) 0.07f else 0.14f
                    )
                )
            } else {
                val dx = kotlin.math.abs(nx - playerX)
                val hitCoin = e.isCoin && dx < 0.075f && kotlin.math.abs(e.yHeight - playerY) < 0.19f
                val hitBlock = !e.isCoin && dx < 0.065f && playerY < 0.12f
                when {
                    hitCoin -> {
                        coinsCollected += 1
                        comboCount += 1
                        statusPop = "★ Coin x$comboCount!"
                        iter.set(
                            e.copy(
                                x = 1.15f + Random.nextFloat() * 0.25f,
                                yHeight = 0.20f + Random.nextFloat() * 0.36f
                            )
                        )
                    }
                    hitBlock -> {
                        // Gentle Mario bounce-back — never a frustrating game over during loading
                        playerVy = 1.65f
                        comboCount = 0
                        statusPop = "Boing! Try jumping over blocks!"
                        iter.set(e.copy(x = 1.18f + Random.nextFloat() * 0.25f))
                    }
                    else -> iter.set(e.copy(x = nx))
                }
            }
        }
    }

    // Real Firestore HD pack download (and initial push if Firestore vault has missing catalog textures)
    LaunchedEffect(isGuest, autoStartSync, retryToken) {
        if (!autoStartSync) return@LaunchedEffect
        downloadError = null
        if (isGuest && hdDownloader == null) {
            installProgress = 0.05f
            installStageLabel = "Sign in with Google to download HD textures from Firestore"
            return@LaunchedEffect
        }

        val downloader: suspend ((Float, String) -> Unit) -> Result<HdDownloadSummary> = hdDownloader
            ?: { progressCb ->
                HdTextureFirestoreRepository(context).downloadHdTexturesFromFirestore(
                    storageManager = storageManager,
                    isLowRamDevice = isLowRamDevice,
                    autoPushMissing = true,
                    forceRedownload = false,
                    onProgress = progressCb
                )
            }

        val result = downloader { p, label ->
            installProgress = p.coerceIn(0.02f, 1f)
            installStageLabel = label
        }

        result.onSuccess { summary ->
            val mb = "%.1f".format(summary.totalBytesOnDisk / (1024.0 * 1024.0))
            installProgress = 1f
            installStageLabel = "Firestore HD Pack Ready (${summary.totalTextureCount} files • $mb MB)! Starting 720p HD..."
            installReady = true
            delay(850L)
            onCompletedHdSetup()
        }.onFailure { err ->
            downloadError = err.localizedMessage ?: "Unable to reach Firestore HD vault."
            installStageLabel = "Firestore download paused — tap Retry or Skip"
        }
    }

    // Smooth ~60fps runner loop on capable hardware; stepped fallback when animations disabled.
    // Uses delay() so Compose UI test mainClock control remains deterministic without frame starvation.
    LaunchedEffect(animationsEnabled) {
        if (animationsEnabled) {
            while (true) {
                delay(16L)
                stepGame(0.016f)
            }
        } else {
            while (true) {
                delay(80L)
                stepGame(0.08f)
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFF0A0F24),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0E1B42), Color(0xFF1D2B64), Color(0xFF0B0E1E))
                    )
                )
                .testTag("hd_texture_minigame_screen")
        ) {
            // Top bar: random character badge + coin counter + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = runner.portraitResId),
                        contentDescription = runner.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(2.dp, runner.accentColor, CircleShape)
                    )
                    Column {
                        Text(
                            text = "Aether Hop • ${runner.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = GuildGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = GuildGold, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Coins: $coinsCollected • $statusPop",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = onSkipHdSetup,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("hd_setup_skip_button")
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Skip", color = Color.White)
                }
            }

            // Center 2.5D/3D Mario-like Sky Platformer Stage (tap anywhere to JUMP!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { triggerJump() }
                    )
                    .testTag("hd_runner_playfield")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val groundY = h * 0.78f

                    // Sky moon / sunlit halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(GuildGold.copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(w * 0.78f, h * 0.22f),
                            radius = w * 0.26f
                        ),
                        center = Offset(w * 0.78f, h * 0.22f),
                        radius = w * 0.26f
                    )

                    // Far parallax clouds
                    for (i in 0 until 5) {
                        val cx = (((i * 0.28f) - scrollPhase * 0.14f) % 1.3f + 1.3f) % 1.3f - 0.15f
                        val cy = h * (0.14f + (i % 3) * 0.11f)
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.16f),
                            topLeft = Offset(cx * w, cy),
                            size = Size(w * 0.16f, h * 0.06f),
                            cornerRadius = CornerRadius(30f, 30f)
                        )
                    }

                    // Midground floating 3D hills
                    for (i in 0 until 4) {
                        val hx = (((i * 0.34f) - scrollPhase * 0.32f) % 1.4f + 1.4f) % 1.4f - 0.2f
                        val hillPath = Path().apply {
                            moveTo(hx * w, groundY)
                            lineTo((hx + 0.14f) * w, h * (0.48f + (i % 2) * 0.08f))
                            lineTo((hx + 0.28f) * w, groundY)
                            close()
                        }
                        drawPath(
                            path = hillPath,
                            color = if (i % 2 == 0) Color(0xFF1F3C6E) else Color(0xFF283A73)
                        )
                    }

                    // 3D perspective grass & tiled stone platform deck
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2E9C67), Color(0xFF1B5D41), Color(0xFF132531)),
                            startY = groundY,
                            endY = h
                        ),
                        topLeft = Offset(0f, groundY),
                        size = Size(w, h - groundY)
                    )
                    // Scrolling 3D perspective floor stripes
                    val stripeCount = 10
                    for (i in 0..stripeCount) {
                        val sx = (((i.toFloat() / stripeCount) - scrollPhase * 0.85f) % 1.1f + 1.1f) % 1.1f
                        drawLine(
                            color = AetherCyan.copy(alpha = 0.25f),
                            start = Offset(sx * w, groundY),
                            end = Offset((sx - 0.08f) * w, h),
                            strokeWidth = 3f
                        )
                    }
                    // Highlight edge lip
                    drawRect(
                        color = EmeraldSage,
                        topLeft = Offset(0f, groundY - 4f),
                        size = Size(w, 6f)
                    )

                    // Entities: Spinning golden coins & 3D rift blocks
                    entities.forEach { e ->
                        val ex = e.x * w
                        val ey = groundY - e.yHeight * (h * 0.56f)
                        if (e.isCoin) {
                            val spin = kotlin.math.abs(sin(scrollPhase * 9f + e.x * 5f)).coerceAtLeast(0.28f)
                            drawOval(
                                color = GuildGold.copy(alpha = 0.28f),
                                topLeft = Offset(ex - 20f, ey - 20f),
                                size = Size(40f, 40f)
                            )
                            drawOval(
                                color = GuildGold,
                                topLeft = Offset(ex - 13f * spin, ey - 14f),
                                size = Size(26f * spin, 28f)
                            )
                        } else {
                            val bw = w * e.width
                            val bh = h * e.height
                            // 3D extruded shadow side
                            drawRoundRect(
                                color = Color(0xFF3E1C47),
                                topLeft = Offset(ex - bw * 0.5f + 7f, groundY - bh + 5f),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            // Front crystal hazard block
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(EmberCoral, AmethystArcane)),
                                topLeft = Offset(ex - bw * 0.5f, groundY - bh),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    // Player ground shadow shrinks as hero leaps higher (strong 3D depth cue!)
                    val shadowScale = (1f - playerY * 0.65f).coerceIn(0.32f, 1f)
                    drawOval(
                        color = Color.Black.copy(alpha = 0.36f * shadowScale),
                        topLeft = Offset(w * 0.22f - 28f * shadowScale, groundY + 4f),
                        size = Size(56f * shadowScale, 12f)
                    )
                }

                // Real random game character portrait leaping in 2.5D/3D space
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 66.dp, bottom = 58.dp)
                        .graphicsLayer {
                            translationY = -playerY * 220f
                            val isSquash = squashTimer > 0f
                            scaleX = if (isSquash) 1.16f else 1f
                            scaleY = if (isSquash) 0.86f else 1f
                            cameraDistance = 12f * density
                            rotationZ = if (playerY > 0.05f) -playerVy * 5f else sin(scrollPhase * 24f) * 3f
                        }
                ) {
                    Image(
                        painter = painterResource(id = runner.portraitResId),
                        contentDescription = "${runner.name} runner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(3.dp, runner.accentColor, CircleShape)
                    )
                }

                // Large accessible Jump button on lower right
                Button(
                    onClick = { triggerJump() },
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(18.dp)
                        .heightIn(min = 56.dp)
                        .widthIn(min = 120.dp)
                        .testTag("hd_runner_jump_button")
                ) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("JUMP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Bottom pinned HD Texture Download & Install Status Panel
            Surface(
                color = ObsidianSurface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                border = BorderStroke(1.5.dp, if (installReady) EmeraldSage else AetherCyan.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hd_texture_install_panel")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (installReady) Icons.Rounded.CheckCircle else Icons.Rounded.Hd,
                                contentDescription = null,
                                tint = if (installReady) EmeraldSage else GuildGold,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (installReady) "HD Textures Installed • Starting..." else "Preparing HD Texture Pack (720p)",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (installReady) EmeraldSage else GuildGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${(installProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.titleSmall,
                            color = AetherCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { installProgress.coerceIn(0f, 1f) },
                        color = if (installReady) EmeraldSage else GuildGold,
                        trackColor = ObsidianBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${storageSnap.activeLocationLabel} • ${storageSnap.memoryTierLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = installStageLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (downloadError != null) EmberCoral else AetherCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isGuest && hdDownloader == null && onGoogleSignIn != null) {
                        Button(
                            onClick = onGoogleSignIn,
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hd_setup_google_signin_button")
                        ) {
                            Text("Sign in with Google to Download HD Pack")
                        }
                    } else if (downloadError != null) {
                        OutlinedButton(
                            onClick = { retryToken += 1 },
                            border = BorderStroke(1.dp, EmberCoral),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hd_setup_retry_button")
                        ) {
                            Text("Retry Firestore HD Download", color = EmberCoral)
                        }
                    }
                }
            }
        }
    }
}
