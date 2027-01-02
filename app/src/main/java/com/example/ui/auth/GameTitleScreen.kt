package com.example.ui.auth

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import com.example.R
import com.example.data.AnimationResolutionPreference
import com.example.data.ExternalStorageCacheManager
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.data.HdTextureFirestoreRepository
import com.example.data.HdTextureRuntimeCache
import com.example.data.ScreenOrientationPreference
import com.example.data.SystemAuditReport
import com.example.data.rememberHdPainter
import com.example.model.HeroProfile
import com.example.ui.frontier.FrontierJuiceBus
import com.example.ui.frontier.FrontierVerticalSliceDialog
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.ui.components.HeroPortraitAvatar
import com.example.ui.components.Tilt3DPortraitFrame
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
 * Full-bleed Final Fantasy-style Game Title Screen replacing the old login wall.
 * Provides Continue (when a save exists), New Game, Options, Settings, and custom logo artwork.
 */
@Composable
fun GameTitleScreen(
    savedHero: HeroProfile?,
    currentSagaLabel: String?,
    isGuest: Boolean,
    accountDisplayName: String,
    checkingCloudAuth: Boolean,
    perfState: GraphicsPerformanceState,
    musicMuted: Boolean,
    sfxMuted: Boolean,
    voiceMuted: Boolean,
    lyricsVisible: Boolean = true,
    onContinueGame: () -> Unit,
    onNewGame: () -> Unit,
    onSelectGraphicsMode: (GraphicsModePreference) -> Unit,
    onSelectOrientationMode: (ScreenOrientationPreference) -> Unit = {},
    onSelectAnimationResolution: (AnimationResolutionPreference) -> Unit = {},
    onToggleMusicMuted: () -> Unit,
    onToggleSfxMuted: () -> Unit,
    onToggleVoiceMuted: () -> Unit,
    onToggleLyricsVisible: () -> Unit = {},
    onToggleAutoSkipOpening: () -> Unit = {},
    onToggleShowOpeningSubtitles: () -> Unit = {},
    onLaunchHdTextureSetup: (() -> Unit)? = null,
    onHdTexturesDownloaded: (() -> Unit)? = null,
    voiceError: String? = null,
    latestAuditReport: SystemAuditReport? = null,
    onAuditReportUpdated: ((SystemAuditReport) -> Unit)? = null,
    onWatchOpeningMovie: () -> Unit,
    onOpenHandbook: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteSavePermanently: () -> Unit = {}
) {
    var showOptionsDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showFrontierSlice by remember { mutableStateOf(false) }
    var confirmOverwriteSave by remember { mutableStateOf(false) }
    val frontierJuiceBus = remember(perfState.animationsEnabled, sfxMuted) {
        FrontierJuiceBus(
            masterMutedProvider = { sfxMuted || musicMuted },
            animationsEnabledProvider = { perfState.animationsEnabled }
        )
    }

    val scrimBrush = remember {
        Brush.verticalGradient(
            0.0f to Color(0x88080A19),
            0.28f to Color(0x22080A19),
            0.55f to Color(0x99080A19),
            0.80f to Color(0xE8080A19),
            1.0f to Color(0xFF080A19)
        )
    }

    val logoGlowBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color(0x55F3C65F), Color(0x224BE2EC), Color.Transparent)
        )
    }

    Scaffold(
        containerColor = Color(0xFF080A19),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF080A19))
                .padding(padding)
                .testTag("game_title_screen")
        ) {
            // Full-bleed 2.5D/3D parallax twilight key art vista
            DepthParallaxStage(
                imageResId = R.drawable.img_title_hero_vista_1798523166764,
                contentDescription = "Riftborn Exile key art vista",
                animationsEnabled = perfState.animationsEnabled,
                lowGraphicsMode = perfState.lowGraphicsMode,
                accentColor = GuildGold,
                secondaryAccent = AetherCyan,
                cameraPreset = DepthCameraPreset.ORBIT_DRIFT,
                tiltDegrees = 7.5f,
                showHorizonGrid = false,
                showVolumetricRays = true,
                showDepthParticles = true,
                cycleDurationMs = 16000,
                modifier = Modifier.fillMaxSize()
            )

            // Atmospheric dark vignette for crisp logo & menu readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimBrush)
            )

            // Responsive Portrait / Widescreen Landscape Layout
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isLandscapeWide = maxWidth >= 640.dp && maxWidth > maxHeight
                val statusRow: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xAA0D1021),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, if (isGuest) ObsidianOutline else EmeraldSage.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (checkingCloudAuth) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        color = AetherCyan,
                                        strokeWidth = 2.dp
                                    )
                                    Text("Checking Save...", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                } else if (!isGuest) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = accountDisplayName.ifBlank { "Cloud Linked" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSage,
                                        maxLines = 1
                                    )
                                } else {
                                    Text("Local Save • Ready", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                }
                            }
                        }

                        if (perfState.lowGraphicsMode) {
                            Surface(
                                color = Color(0xAA0D1021),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = GuildGold, modifier = Modifier.size(14.dp))
                                    Text("Lite Mode", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                                }
                            }
                        }
                    }
                }

                val logoBlock: @Composable (Modifier) -> Unit = { mod ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = mod
                    ) {
                        val badgeSize = if (isLandscapeWide) 118.dp else 144.dp
                        val imgSize = if (isLandscapeWide) 102.dp else 124.dp
                        Box(
                            modifier = Modifier.size(badgeSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(logoGlowBrush, CircleShape)
                            )
                            Tilt3DPortraitFrame(
                                animationsEnabled = perfState.animationsEnabled,
                                lowGraphicsMode = perfState.lowGraphicsMode,
                                sheenColor = GuildGold,
                                maxTiltDegrees = 9f,
                                cycleDurationMs = 10000,
                                modifier = Modifier
                                    .size(imgSize)
                                    .clip(CircleShape)
                            ) {
                                Image(
                                    painter = rememberHdPainter(imageResId = R.drawable.img_riftborn_logo_1798523166982),
                                    contentDescription = "Riftborn Exile emblem logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Text(
                            text = "RIFTBORN",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = if (isLandscapeWide) 30.sp else 36.sp,
                                letterSpacing = 6.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GuildGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "E X I L E",
                            style = MaterialTheme.typography.titleLarge.copy(
                                letterSpacing = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = AetherCyan,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Found Family • Starlight • Living World",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Color(0xFFD7DCF0),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                val menuStack: @Composable (Modifier) -> Unit = { mod ->
                    Column(
                        modifier = mod,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (savedHero != null) {
                            Surface(
                                color = Color(0xCC0E1226),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.2.dp, GuildGold.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("title_save_slot_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HeroPortraitAvatar(
                                        hero = savedHero,
                                        size = 50.dp,
                                        lowGraphicsMode = perfState.lowGraphicsMode,
                                        showBadges = true
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = savedHero.heroName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GuildGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Lv.${savedHero.level} ${savedHero.heroClassEnum().displayName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AetherCyan,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = currentSagaLabel?.takeIf { it.isNotBlank() } ?: "Town Tier ${savedHero.townTier} • ${savedHero.gold}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFBFC7E0),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onContinueGame,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GuildGold,
                                    contentColor = Color(0xFF080A19)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("title_continue_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "CONTINUE",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        letterSpacing = 2.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        if (savedHero == null) {
                            Button(
                                onClick = onNewGame,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GuildGold,
                                    contentColor = Color(0xFF080A19)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("title_new_game_button")
                            ) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "NEW GAME",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        letterSpacing = 2.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { confirmOverwriteSave = true },
                                border = BorderStroke(1.3.dp, AetherCyan.copy(alpha = 0.75f)),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0x990D1124),
                                    contentColor = AetherCyan
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("title_new_game_button")
                            ) {
                                Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "NEW GAME",
                                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.6.sp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { showFrontierSlice = true },
                            border = BorderStroke(1.3.dp, AmethystArcane.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xBB14112B),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("title_frontier_slice_button")
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmethystArcane)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "RIFT-SCARRED FRONTIER",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AmethystArcane
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showOptionsDialog = true },
                                border = BorderStroke(1.dp, ObsidianOutline),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xAA0D1124),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("title_options_button")
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp), tint = GuildGold)
                                Spacer(Modifier.width(6.dp))
                                Text("OPTIONS", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp))
                            }

                            OutlinedButton(
                                onClick = { showSettingsDialog = true },
                                border = BorderStroke(1.dp, ObsidianOutline),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color(0xAA0D1124),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("title_settings_button")
                            ) {
                                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp), tint = AmethystArcane)
                                Spacer(Modifier.width(6.dp))
                                Text("SETTINGS", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp))
                            }
                        }

                        TextButton(
                            onClick = onWatchOpeningMovie,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("title_watch_opening_movie")
                        ) {
                            Icon(Icons.Rounded.Movie, contentDescription = null, tint = GuildGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch Opening Movie", color = GuildGold, style = MaterialTheme.typography.labelMedium)
                        }

                        Text(
                            text = "v1.0 • Riftborn Exile",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7D86A8),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (isLandscapeWide) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statusRow()
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 960.dp)
                                .align(Alignment.CenterHorizontally),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            logoBlock(Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .weight(1.05f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                contentAlignment = Alignment.Center
                            ) {
                                menuStack(Modifier.fillMaxWidth().widthIn(max = 440.dp))
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 500.dp)
                            .align(Alignment.Center)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        statusRow()
                        logoBlock(Modifier.padding(top = 18.dp, bottom = 12.dp))
                        menuStack(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    if (confirmOverwriteSave && savedHero != null) {
        AlertDialog(
            onDismissRequest = { confirmOverwriteSave = false },
            containerColor = ObsidianSurface,
            title = { Text("Start a New Journey?", color = GuildGold) },
            text = {
                Text(
                    "Starting a new game will replace your active save (${savedHero.heroName}, Lv.${savedHero.level} ${savedHero.heroClassEnum().displayName}) when you confirm your new character.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmOverwriteSave = false
                        onNewGame()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("confirm_new_game_overwrite")
                ) {
                    Text("Create New Hero")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmOverwriteSave = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showFrontierSlice) {
        FrontierVerticalSliceDialog(
            perfState = perfState,
            juiceBus = frontierJuiceBus,
            onDismiss = { showFrontierSlice = false }
        )
    }

    if (showOptionsDialog) {
        GameOptionsDialog(
            perfState = perfState,
            musicMuted = musicMuted,
            sfxMuted = sfxMuted,
            voiceMuted = voiceMuted,
            lyricsVisible = lyricsVisible,
            onSelectGraphicsMode = onSelectGraphicsMode,
            onSelectOrientationMode = onSelectOrientationMode,
            onSelectAnimationResolution = onSelectAnimationResolution,
            onToggleMusicMuted = onToggleMusicMuted,
            onToggleSfxMuted = onToggleSfxMuted,
            onToggleVoiceMuted = onToggleVoiceMuted,
            onToggleLyricsVisible = onToggleLyricsVisible,
            onToggleAutoSkipOpening = onToggleAutoSkipOpening,
            onToggleShowOpeningSubtitles = onToggleShowOpeningSubtitles,
            onLaunchHdTextureSetup = onLaunchHdTextureSetup?.let { cb ->
                {
                    showOptionsDialog = false
                    cb()
                }
            },
            onWatchOpeningMovie = {
                showOptionsDialog = false
                onWatchOpeningMovie()
            },
            onDismiss = { showOptionsDialog = false }
        )
    }

    if (showSettingsDialog) {
        GameSettingsDialog(
            savedHero = savedHero,
            isGuest = isGuest,
            accountDisplayName = accountDisplayName,
            perfState = perfState,
            musicMuted = musicMuted,
            voiceError = voiceError,
            latestAuditReport = latestAuditReport,
            onAuditReportUpdated = onAuditReportUpdated,
            onHdTexturesDownloaded = onHdTexturesDownloaded,
            onGoogleSignIn = {
                showSettingsDialog = false
                onGoogleSignIn()
            },
            onSignOut = {
                showSettingsDialog = false
                onSignOut()
            },
            onOpenHandbook = {
                showSettingsDialog = false
                onOpenHandbook()
            },
            onDeleteSavePermanently = {
                showSettingsDialog = false
                onDeleteSavePermanently()
            },
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
private fun TitleStarlightCanvas(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val gold = remember { Color(0xAAF3C65F) }
    val cyan = remember { Color(0x994BE2EC) }
    val violet = remember { Color(0x88B58BFF) }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until 22) {
            val seed = (i * 0.6180339f) % 1f
            val baseX = ((seed * 1.13f + 0.08f) % 1f) * w
            val sway = cos((progress * 6.283f) + i * 1.3f) * 14f
            val baseY = (1f - ((progress * (0.28f + (i % 3) * 0.14f) + i * 0.087f) % 1f)) * h * 0.85f
            val color = when (i % 3) {
                0 -> gold
                1 -> cyan
                else -> violet
            }
            val r = 1.6f + (i % 3) * 1.1f
            drawCircle(color = color, radius = r, center = Offset(baseX + sway, baseY))
        }
    }
}

@Composable
private fun GameOptionsDialog(
    perfState: GraphicsPerformanceState,
    musicMuted: Boolean,
    sfxMuted: Boolean,
    voiceMuted: Boolean,
    lyricsVisible: Boolean,
    onSelectGraphicsMode: (GraphicsModePreference) -> Unit,
    onSelectOrientationMode: (ScreenOrientationPreference) -> Unit,
    onSelectAnimationResolution: (AnimationResolutionPreference) -> Unit,
    onToggleMusicMuted: () -> Unit,
    onToggleSfxMuted: () -> Unit,
    onToggleVoiceMuted: () -> Unit,
    onToggleLyricsVisible: () -> Unit,
    onToggleAutoSkipOpening: () -> Unit,
    onToggleShowOpeningSubtitles: () -> Unit,
    onLaunchHdTextureSetup: (() -> Unit)? = null,
    onWatchOpeningMovie: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, GuildGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 620.dp)
                .heightIn(max = 560.dp)
                .testTag("game_options_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = GuildGold)
                        Text("Game Options", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_options_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close options")
                    }
                }

                Text("Screen Orientation", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                ScreenOrientationPreference.entries.forEach { orient ->
                    val selected = perfState.orientationPreference == orient
                    Surface(
                        color = if (selected) ObsidianSurfaceHigh else ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) AetherCyan else ObsidianOutline),
                        onClick = { onSelectOrientationMode(orient) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("options_orient_${orient.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = orient.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) AetherCyan else Color.White
                            )
                            Text(
                                text = orient.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text("Animation Resolution (480p / 720p)", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                AnimationResolutionPreference.entries.forEach { res ->
                    val selected = perfState.animationResolution == res
                    Surface(
                        color = if (selected) ObsidianSurfaceHigh else ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) AetherCyan else ObsidianOutline),
                        onClick = { onSelectAnimationResolution(res) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("options_anim_res_${res.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = res.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) AetherCyan else Color.White
                            )
                            Text(
                                text = res.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text("Graphics & Android Lite AI", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                GraphicsModePreference.entries.forEach { mode ->
                    val selected = perfState.preference == mode
                    Surface(
                        color = if (selected) ObsidianSurfaceHigh else ObsidianBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 1.8.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                        onClick = { onSelectGraphicsMode(mode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("options_gfx_${mode.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) GuildGold else Color.White
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Text(
                    text = perfState.advisorReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSage
                )
                Text(
                    text = "Graphics API: ${perfState.hardware.graphicsApi.label} — ${perfState.hardware.graphicsApi.detail}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherCyan
                )

                Text("Audio & Voices", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                AudioToggleRow(
                    icon = if (musicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "Ambient Music",
                    enabled = !musicMuted,
                    onToggle = onToggleMusicMuted,
                    tag = "options_toggle_music"
                )
                AudioToggleRow(
                    icon = Icons.Rounded.GraphicEq,
                    label = "Combat & Movie SFX",
                    enabled = !sfxMuted,
                    onToggle = onToggleSfxMuted,
                    tag = "options_toggle_sfx"
                )
                AudioToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    label = "Character Neural Voices",
                    enabled = !voiceMuted,
                    onToggle = onToggleVoiceMuted,
                    tag = "options_toggle_voice"
                )

                Text("Story, Movie & Lyrics", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                AudioToggleRow(
                    icon = Icons.Rounded.Movie,
                    label = "Skip Opening Movie on Launch",
                    enabled = perfState.autoSkipOpeningMovie,
                    onToggle = onToggleAutoSkipOpening,
                    tag = "options_toggle_auto_skip_opening"
                )
                AudioToggleRow(
                    icon = Icons.Rounded.Subtitles,
                    label = "Opening Movie Subtitles",
                    enabled = perfState.showOpeningSubtitles,
                    onToggle = onToggleShowOpeningSubtitles,
                    tag = "options_toggle_opening_subtitles"
                )
                AudioToggleRow(
                    icon = Icons.Rounded.GraphicEq,
                    label = "Live Song Lyrics Ticker",
                    enabled = lyricsVisible,
                    onToggle = onToggleLyricsVisible,
                    tag = "options_toggle_lyrics_visible"
                )

                if (onLaunchHdTextureSetup != null) {
                    OutlinedButton(
                        onClick = onLaunchHdTextureSetup,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("options_hd_texture_setup_button")
                    ) {
                        Text(
                            text = if (perfState.hdTexturesInstalled) "Replay HD Texture Mini-Game (720p)" else "Install HD Texture Pack (500 MB Pool)",
                            color = AetherCyan
                        )
                    }
                }

                OutlinedButton(
                    onClick = onWatchOpeningMovie,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("options_watch_movie_button")
                ) {
                    Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(18.dp), tint = GuildGold)
                    Spacer(Modifier.width(8.dp))
                    Text("Replay Opening Movie", color = GuildGold)
                }
            }
        }
    }
}

@Composable
private fun GameSettingsDialog(
    savedHero: HeroProfile?,
    isGuest: Boolean,
    accountDisplayName: String,
    perfState: GraphicsPerformanceState,
    musicMuted: Boolean = false,
    voiceError: String? = null,
    latestAuditReport: SystemAuditReport? = null,
    onAuditReportUpdated: ((SystemAuditReport) -> Unit)? = null,
    onHdTexturesDownloaded: (() -> Unit)? = null,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onOpenHandbook: () -> Unit,
    onDeleteSavePermanently: () -> Unit = {},
    onDismiss: () -> Unit
) {
    var confirmDeleteSave by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.5.dp, AmethystArcane),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("game_settings_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = AmethystArcane)
                        Text("Settings & Account", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close settings")
                    }
                }

                // Cloud Save / Account Card
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isGuest) ObsidianOutline else EmeraldSage.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isGuest) "Local Device Save (Guest)" else "Cloud Chronicle Linked",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isGuest) AetherCyan else EmeraldSage
                        )
                        Text(
                            text = if (isGuest) {
                                "Your adventure is saved safely on this device. Link Google anytime to back up your hero across devices."
                            } else {
                                "Signed in as ${accountDisplayName.ifBlank { "Adventurer" }}. Progress syncs automatically to the cloud."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isGuest) {
                            Button(
                                onClick = onGoogleSignIn,
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_google_sign_in")
                            ) {
                                Text("Sign in with Google")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("settings_sign_out")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmberCoral)
                                Spacer(Modifier.width(8.dp))
                                Text("Sign Out", color = EmberCoral)
                            }
                        }
                    }
                }

                // Active Save Overview
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Active Save Slot", style = MaterialTheme.typography.titleSmall, color = GuildGold)
                        Text(
                            text = if (savedHero != null) {
                                "${savedHero.heroName} • Lv.${savedHero.level} ${savedHero.heroClassEnum().displayName} • ${savedHero.gold}g"
                            } else {
                                "No hero created yet — choose New Game to begin."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (savedHero != null) {
                            Spacer(Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = { confirmDeleteSave = true },
                                border = BorderStroke(1.2.dp, EmberCoral.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_delete_save_permanently")
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmberCoral)
                                Spacer(Modifier.width(8.dp))
                                Text("Permanently Delete Save Data", color = EmberCoral)
                            }
                            Text(
                                text = "Meets Google Play data deletion controls: permanently erases your cloud save, companions, villagers, journal, and on-device save cache.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Device Hardware Diagnostics
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Device Diagnostics", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                        Text(
                            text = "${perfState.hardware.modelLabel} • ${perfState.hardware.totalRamMb}MB RAM • ${perfState.hardware.cpuCores} CPU cores",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Animations: ${if (perfState.animationsEnabled) "On" else "Off (Lite)"} • Graphics: ${if (perfState.lowGraphicsMode) "Low (Fast)" else "High"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSage
                        )
                    }
                }

                SettingsSystemAuditSection(
                    savedHero = savedHero,
                    isGuest = isGuest,
                    perfState = perfState,
                    voiceError = voiceError,
                    musicMuted = musicMuted,
                    externalReport = latestAuditReport,
                    onAuditReportUpdated = onAuditReportUpdated,
                    onHdTexturesRepaired = onHdTexturesDownloaded
                )

                // SD Card, External Storage Cache & Firestore HD Textures (up to 500 MB)
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val settingsScope = rememberCoroutineScope()
                val storageManager = remember(ctx) { ExternalStorageCacheManager(ctx) }
                var storageTick by remember { mutableStateOf(0) }
                var cacheMessage by remember { mutableStateOf<String?>(null) }
                var hdSyncBusy by remember { mutableStateOf(false) }
                var hdSyncProgress by remember { mutableFloatStateOf(0f) }
                var hdSyncStatus by remember { mutableStateOf<String?>(null) }
                val storageSnap = remember(storageTick, perfState.lowGraphicsMode, perfState.hardware.isLowRamFlag) {
                    storageManager.inspectStorage(
                        lowGraphicsMode = perfState.lowGraphicsMode,
                        isLowRamDevice = perfState.hardware.isLowRamFlag
                    )
                }
                val hdPackSnap = remember(storageTick, perfState.hardware.isLowRamFlag) {
                    HdTextureRuntimeCache.inspectCachedPack(ctx, perfState.hardware.isLowRamFlag)
                }
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (storageSnap.isUsingSdCard) EmeraldSage.copy(alpha = 0.7f) else ObsidianOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_storage_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(18.dp))
                            Text("Storage, SD Card & Firestore HD Pack", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                        }
                        Text(
                            text = "Active: ${storageSnap.activeLocationLabel} • ${storageSnap.memoryTierLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (storageSnap.isUsingSdCard) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val activeVol = storageSnap.volumes.firstOrNull { it.path == storageSnap.activePath }
                        if (activeVol != null) {
                            Text(
                                text = "Free: ${activeVol.freeMb} MB • Cached: ${"%.1f".format(storageSnap.activeCacheUsedMb)} MB • ${if (storageSnap.hasRemovableSdCard) "SD card detected" else "No removable SD card detected"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Firestore HD Pack: ${hdPackSnap.syncedFileCount}/${hdPackSnap.totalCatalogCount} textures synced (${"%.1f".format(hdPackSnap.totalBytesOnDisk / (1024.0 * 1024.0))} MB)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hdPackSnap.syncedFileCount >= hdPackSnap.totalCatalogCount) EmeraldSage else GuildGold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Prefer SD card when available",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = storageSnap.preferExternalSd,
                                onCheckedChange = { enabled ->
                                    storageManager.setPreferSdCardEnabled(enabled)
                                    storageTick += 1
                                },
                                modifier = Modifier.testTag("settings_prefer_sd_toggle")
                            )
                        }
                        if (!isGuest) {
                            OutlinedButton(
                                enabled = !hdSyncBusy,
                                onClick = {
                                    hdSyncBusy = true
                                    hdSyncProgress = 0.03f
                                    hdSyncStatus = "Pushing HD textures to Firestore..."
                                    settingsScope.launch {
                                        val repo = HdTextureFirestoreRepository(ctx)
                                        val res = repo.pushBundledHdTexturesToFirestore { p, msg ->
                                            hdSyncProgress = p
                                            hdSyncStatus = msg
                                        }
                                        res.onSuccess { summary ->
                                            val mb = "%.1f".format(summary.totalBytesUploaded / (1024.0 * 1024.0))
                                            hdSyncStatus = "Firestore synced: pushed ${summary.uploadedCount} (${mb} MB), verified ${summary.skippedExistingCount}."
                                        }.onFailure { err ->
                                            hdSyncStatus = "Push failed: ${err.localizedMessage ?: "Check network & sign-in"}"
                                        }
                                        hdSyncBusy = false
                                        storageTick += 1
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_push_hd_textures_button")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp), tint = GuildGold)
                                Spacer(Modifier.width(8.dp))
                                Text("Push HD Textures to Firestore", color = GuildGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            if (!perfState.hardware.isLiteHardware) {
                                OutlinedButton(
                                    enabled = !hdSyncBusy,
                                    onClick = {
                                        hdSyncBusy = true
                                        hdSyncProgress = 0.03f
                                        hdSyncStatus = "Downloading HD pack from Firestore..."
                                        settingsScope.launch {
                                            val repo = HdTextureFirestoreRepository(ctx)
                                            val res = repo.downloadHdTexturesFromFirestore(
                                                storageManager = storageManager,
                                                isLowRamDevice = perfState.hardware.isLowRamFlag,
                                                autoPushMissing = true,
                                                forceRedownload = false
                                            ) { p, msg ->
                                                hdSyncProgress = p
                                                hdSyncStatus = msg
                                            }
                                            res.onSuccess { summary ->
                                                val mb = "%.1f".format(summary.totalBytesOnDisk / (1024.0 * 1024.0))
                                                hdSyncStatus = "Downloaded ${summary.totalTextureCount} HD textures ($mb MB) to ${summary.activeStorageLabel}."
                                                onHdTexturesDownloaded?.invoke()
                                            }.onFailure { err ->
                                                hdSyncStatus = "Download failed: ${err.localizedMessage ?: "Check network & sign-in"}"
                                            }
                                            hdSyncBusy = false
                                            storageTick += 1
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_download_hd_textures_button")
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmeraldSage)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Download HD Pack from Firestore", color = EmeraldSage, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        } else {
                            Text(
                                text = "Sign in with Google above to push or download HD textures via Firestore.",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )
                        }

                        if (hdSyncBusy) {
                            LinearProgressIndicator(
                                progress = { hdSyncProgress.coerceIn(0f, 1f) },
                                color = GuildGold,
                                trackColor = ObsidianSurface,
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }
                        if (hdSyncStatus != null) {
                            Text(
                                text = hdSyncStatus.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hdSyncStatus!!.contains("failed", ignoreCase = true)) EmberCoral else EmeraldSage
                            )
                        }

                        OutlinedButton(
                            enabled = !hdSyncBusy,
                            onClick = {
                                val bytes = storageManager.clearGameCaches()
                                HdTextureRuntimeCache.invalidate()
                                cacheMessage = "Cleared ${"%.1f".format(bytes / (1024.0 * 1024.0))} MB of cache."
                                storageTick += 1
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_clear_cache_button")
                        ) {
                            Text("Clear Audio & Asset Cache", color = AetherCyan)
                        }
                        if (cacheMessage != null) {
                            Text(
                                text = cacheMessage.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenHandbook,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_handbook")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, modifier = Modifier.size(18.dp), tint = AetherCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Complete How-to-Play Handbook", color = AetherCyan)
                }
            }
        }
    }

    if (confirmDeleteSave) {
        AlertDialog(
            onDismissRequest = { confirmDeleteSave = false },
            containerColor = ObsidianSurface,
            title = { Text("Permanently Delete Save Data?", color = EmberCoral) },
            text = {
                Text(
                    "This cannot be undone. It will permanently delete your hero, companions, villager memories, adventure journal, and local device save data from ${if (isGuest) "this device" else "both Google Cloud (Firestore) and this device"}.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteSave = false
                        onDeleteSavePermanently()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_permanent_delete_save")
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmDeleteSave = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AudioToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    tag: String
) {
    Surface(
        color = ObsidianBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, tint = if (enabled) GuildGold else EmberCoral, modifier = Modifier.size(20.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag(tag)
            )
        }
    }
}
