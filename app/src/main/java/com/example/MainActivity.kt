package com.example

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.AmbientMusicPlayer
import com.example.audio.AmbientMusicZone
import com.example.audio.CharacterVoiceEngine
import com.example.audio.EventMusicGenre
import com.example.audio.GuildVoicePlayer
import com.example.audio.NeuralVoiceSpec
import com.example.audio.SoundEffectKind
import com.example.audio.SoundEffectsPlayer
import com.example.audio.TeacherVoicePlayer
import androidx.compose.runtime.CompositionLocalProvider
import com.example.data.AetherAiEngine
import com.example.data.AnimationResolutionPreference
import com.example.data.DevicePerformanceManager
import com.example.data.EndgamePrefsStore
import com.example.data.ExternalStorageCacheManager
import com.example.data.GraphicsModePreference
import com.example.data.LocalGuestRpgRepository
import com.example.data.LocalUseDownloadedHdTextures
import com.example.data.RpgRepository
import com.example.data.ScreenOrientationPreference
import com.example.data.SystemAuditReport
import com.example.data.SystemHealthAuditManager
import com.example.data.configureAppCheck
import com.example.model.AcademyCatalog
import com.example.model.AcademyTutorialStep
import com.example.model.ActiveAreaRadarEngine
import com.example.model.CharacterAppearanceBus
import com.example.model.CharacterAppearanceStore
import com.example.model.CinematicCutsceneCatalog
import com.example.model.EndgameCatalog
import com.example.model.FinisherAuraStyle
import com.example.model.GearPerkId
import com.example.model.GuildQuestCatalog
import com.example.model.HeroIdentityCatalog
import com.example.model.LoadingTransitionContext
import com.example.model.MountAndTravelStore
import com.example.model.NomadStoryStore
import com.example.model.ProceduralSagaStore
import com.example.model.SphereGridCatalog
import com.example.model.TabActionCounts
import com.example.model.TownActivityAdvisor
import com.example.model.TownDefenseStore
import com.example.model.UiState
import com.example.ui.auth.GameTitleScreen
import com.example.ui.auth.HeroCreationScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOut
import com.example.ui.components.ActiveAreaRadarDialog
import com.example.ui.components.ActiveCornerMinimapHud
import com.example.ui.components.GameHintIds
import com.example.ui.components.HeroPortraitAvatar
import com.example.ui.components.NowPlayingLyricsBar
import com.example.ui.screens.AcademySortingScreen
import com.example.ui.screens.AcademyTutorialScreen
import com.example.ui.screens.ActionCombatOverlay
import com.example.ui.screens.CharacterHubDialog
import com.example.ui.screens.CharacterHubTab
import com.example.ui.screens.CinematicCutscenePlayer
import com.example.ui.screens.CreatureSanctuaryScreen
import com.example.ui.screens.GameMechanicsTutorialDialog
import com.example.ui.screens.HdTextureLoaderMiniGame
import com.example.ui.screens.MysteryDungeonScreen
import com.example.ui.screens.RivalArenaScreen
import com.example.ui.screens.SphereGridScreen
import com.example.ui.screens.TownAndProfessionsScreen
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AetherguildTheme
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.viewmodel.RpgViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class MainTab(val label: String, val icon: ImageVector) {
    TOWN("Town", Icons.Rounded.LocationCity),
    SPHERE_GRID("Grid", Icons.Rounded.Hub),
    DUNGEON("Dungeon", Icons.Rounded.Explore),
    ARENA("Arena", Icons.Rounded.EmojiEvents),
    CREATURES("Beasts", Icons.Rounded.Pets);

    fun badgeCount(counts: TabActionCounts): Int = when (this) {
        TOWN -> counts.townReadyCount
        SPHERE_GRID -> counts.gridReadyCount
        DUNGEON -> counts.dungeonReadyCount
        ARENA -> counts.arenaReadyCount
        CREATURES -> counts.beastsReadyCount
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AetherguildTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var checkingAutoSignIn by remember { mutableStateOf(Firebase.auth.currentUser == null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (checkingAutoSignIn) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    checkingAutoSignIn = false
                },
                onUnauthenticated = {
                    checkingAutoSignIn = false
                },
                scope = scope
            )
        }
    }

    // Always render GameTitleScreen immediately without a blocking auth spinner!
    val user = currentUser
    if (user != null) {
        key(user.uid) {
            AetherguildRoot(
                currentUserId = user.uid,
                detectedDisplayName = user.displayName.orEmpty(),
                isGuest = false,
                checkingCloudAuth = checkingAutoSignIn
            )
        }
    } else {
        key("guest") {
            AetherguildRoot(
                currentUserId = "guest_local",
                detectedDisplayName = "",
                isGuest = true,
                checkingCloudAuth = checkingAutoSignIn
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AetherguildRoot(
    currentUserId: String,
    detectedDisplayName: String,
    isGuest: Boolean,
    checkingCloudAuth: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val endgameStore = remember(currentUserId) { EndgamePrefsStore(context, currentUserId) }
    val storyStore = remember(currentUserId) { NomadStoryStore(context, currentUserId) }
    val sagaStore = remember(currentUserId) { ProceduralSagaStore(context, currentUserId) }
    val mountStore = remember(currentUserId) { MountAndTravelStore(context, currentUserId) }
    val townDefenseStore = remember(currentUserId) { TownDefenseStore(context, currentUserId) }

    val viewModel: RpgViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (isGuest) {
                    LocalGuestRpgRepository(app)
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    RpgRepository(db)
                }
                RpgViewModel(
                    repository = repo,
                    aiEngine = AetherAiEngine(),
                    currentUserId = currentUserId,
                    endgameStore = endgameStore,
                    storyStore = storyStore,
                    sagaStore = sagaStore,
                    mountStore = mountStore,
                    townDefenseStore = townDefenseStore
                )
            }
        }
    )

    val perfManager = remember(context) { DevicePerformanceManager(context) }
    val perfState by perfManager.state.collectAsStateWithLifecycle()
    LaunchedEffect(perfState.orientationPreference) {
        val activity = context as? Activity ?: return@LaunchedEffect
        val target = when (perfState.orientationPreference) {
            ScreenOrientationPreference.LANDSCAPE_FIRST -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            ScreenOrientationPreference.AUTO_ROTATE -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            ScreenOrientationPreference.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        if (activity.requestedOrientation != target) {
            runCatching { activity.requestedOrientation = target }
        }
    }
    val musicPlayer = remember(context) { AmbientMusicPlayer(context) }
    val audioState by musicPlayer.state.collectAsStateWithLifecycle()
    val sfxPlayer = remember(context) { SoundEffectsPlayer(context) }
    val sfxMuted by sfxPlayer.sfxMuted.collectAsStateWithLifecycle()
    val voiceEngine = remember(context) { CharacterVoiceEngine(context) }
    val teacherVoice = remember(context, voiceEngine) { TeacherVoicePlayer(context, engine = voiceEngine, ownsEngine = false) }
    val isTeacherSpeakingRaw by teacherVoice.isSpeaking.collectAsStateWithLifecycle()
    val isTeacherSynthesizing by teacherVoice.isSynthesizing.collectAsStateWithLifecycle()
    val isTeacherSpeaking = isTeacherSpeakingRaw || isTeacherSynthesizing
    val isTeacherVoiceMuted by teacherVoice.isMuted.collectAsStateWithLifecycle()
    val guildVoice = remember(context, voiceEngine) { GuildVoicePlayer(context, engine = voiceEngine, ownsEngine = false) }
    val isGuildVoiceSpeakingRaw by guildVoice.isSpeaking.collectAsStateWithLifecycle()
    val isGuildVoiceSynthesizing by guildVoice.isSynthesizing.collectAsStateWithLifecycle()
    val isGuildVoiceSpeaking = isGuildVoiceSpeakingRaw || isGuildVoiceSynthesizing
    val activeGuildSpeakerId by guildVoice.activeSpeakerId.collectAsStateWithLifecycle()
    val isGuildVoiceMuted by guildVoice.isMuted.collectAsStateWithLifecycle()
    val voiceEngineSpeaking by voiceEngine.isSpeaking.collectAsStateWithLifecycle()
    val voiceEngineSynthesizing by voiceEngine.isSynthesizing.collectAsStateWithLifecycle()
    val activeVoiceSpeakerTag by voiceEngine.activeSpeakerTag.collectAsStateWithLifecycle()
    val voiceError by voiceEngine.lastError.collectAsStateWithLifecycle()
    val isHeroStudioVoiceTag = activeVoiceSpeakerTag == "hero_studio_audition"
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, musicPlayer, sfxPlayer, voiceEngine, teacherVoice, guildVoice) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> musicPlayer.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    musicPlayer.setAppForeground(false)
                    voiceEngine.stop()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            musicPlayer.release()
            sfxPlayer.release()
            teacherVoice.release()
            guildVoice.release()
            voiceEngine.release()
        }
    }

    val aiPerfAdvisor = remember { AetherAiEngine() }
    LaunchedEffect(perfState.preference, perfState.aiEvaluated) {
        if (perfState.preference == GraphicsModePreference.AUTO && !perfState.aiEvaluated) {
            aiPerfAdvisor.recommendLiteGraphicsProfile(perfState.hardware).onSuccess { rec ->
                perfManager.applyAiRecommendation(
                    turnOffAnimations = rec.turnOffAnimations,
                    useLowGraphics = rec.useLowGraphics,
                    reason = rec.reason
                )
            }
        }
    }

    val auditManager = remember(context) { SystemHealthAuditManager(context) }
    val auditStorageManager = remember(context) { ExternalStorageCacheManager(context) }
    var latestAuditReport by remember { mutableStateOf(auditManager.loadLocalAuditHistory().firstOrNull()) }

    val heroState by viewModel.heroState.collectAsStateWithLifecycle()
    LaunchedEffect(currentUserId, heroState is UiState.Success) {
        val loadedHero = (heroState as? UiState.Success)?.data
        latestAuditReport = auditManager.runDeterministicAuditAndRepair(
            perfManager = perfManager,
            storageManager = auditStorageManager,
            savedHero = loadedHero,
            isGuest = isGuest,
            voiceError = voiceError,
            musicMuted = audioState.masterMuted
        )
    }
    val villagers by viewModel.villagersState.collectAsStateWithLifecycle()
    val creatures by viewModel.creaturesState.collectAsStateWithLifecycle()
    val journal by viewModel.journalState.collectAsStateWithLifecycle()
    val transient by viewModel.transient.collectAsStateWithLifecycle()
    val endgameState by viewModel.endgameState.collectAsStateWithLifecycle()
    val storyProgress by viewModel.storyProgress.collectAsStateWithLifecycle()
    val activeSaga by viewModel.activeSaga.collectAsStateWithLifecycle()
    val sagaProgress by viewModel.sagaProgress.collectAsStateWithLifecycle()
    val mountTravelState by viewModel.mountTravelState.collectAsStateWithLifecycle()
    val townDefenseState by viewModel.townDefenseState.collectAsStateWithLifecycle()

    LaunchedEffect(transient.lastBattleSummary) {
        if (transient.lastBattleSummary?.victory == true) {
            sfxPlayer.play(SoundEffectKind.REWARD, audioState.masterMuted)
        }
    }

    LaunchedEffect(transient.lastGuildSpeech?.eventId) {
        transient.lastGuildSpeech?.let { speech ->
            guildVoice.speak(speech.speakerId, speech.text, force = false)
        }
    }

    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    val triggerGoogleSignIn: () -> Unit = {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { authErrorMessage = null },
            onAuthError = { msg -> authErrorMessage = msg },
            scope = scope
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(transient.bannerMessage, transient.errorMessage, authErrorMessage, voiceError) {
        val msg = authErrorMessage ?: transient.errorMessage ?: voiceError ?: transient.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            authErrorMessage = null
            voiceEngine.clearError()
            viewModel.clearMessages()
        }
    }

    val canSupportHdTextures = !perfState.hardware.isLiteHardware && perfState.preference != GraphicsModePreference.LITE
    var hdSetupChoicePending by rememberSaveable {
        mutableStateOf(canSupportHdTextures && !perfState.hdTexturesInstalled)
    }
    var showHdTextureMiniGame by rememberSaveable { mutableStateOf(false) }
    var showTitleScreen by rememberSaveable { mutableStateOf(perfManager.state.value.autoSkipOpeningMovie) }
    var inNewGameCreator by rememberSaveable { mutableStateOf(false) }
    var showOpeningMovie by rememberSaveable { mutableStateOf(!perfManager.state.value.autoSkipOpeningMovie) }
    var showHandbookFromTitle by remember { mutableStateOf(false) }
    val appearanceRev by CharacterAppearanceBus.revision.collectAsStateWithLifecycle()

    val toggleAllVoices: () -> Unit = {
        teacherVoice.toggleMute()
        guildVoice.toggleMute()
    }

    val permanentlyDeleteSaveData: () -> Unit = {
        val clearLocal: () -> Unit = {
            CharacterAppearanceStore(context, currentUserId).clear()
            val prefId = currentUserId.take(24)
            runCatching { context.applicationContext.getSharedPreferences("found_family_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply() }
            runCatching { context.applicationContext.getSharedPreferences("world_ecosystem_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply() }
            runCatching { context.applicationContext.getSharedPreferences("ff_trilogy_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply() }
            if (isGuest) {
                runCatching { context.applicationContext.getSharedPreferences("aetherguild_guest_save", android.content.Context.MODE_PRIVATE).edit().clear().apply() }
            }
            showOpeningMovie = false
            showTitleScreen = false
            inNewGameCreator = true
        }
        viewModel.resetHeroSave(onComplete = clearLocal)
    }

    val useDownloadedHdTextures = perfState.hdTexturesInstalled && !perfState.lowGraphicsMode
    CompositionLocalProvider(LocalUseDownloadedHdTextures provides useDownloadedHdTextures) {
        when (val state = heroState) {
        UiState.Loading -> {
            Scaffold(containerColor = ObsidianBg) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = GuildGold)
                        Text("Loading Riftborn Exile...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        is UiState.Error -> {
            Scaffold(containerColor = ObsidianBg) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Unable to load chronicle", style = MaterialTheme.typography.titleLarge, color = EmberCoral)
                        val isPermissionError = state.message.contains("permission", ignoreCase = true)
                        Text(
                            text = if (isPermissionError) {
                                "Your saved chronicle hit a cloud permission or token mismatch. Tap Retry Load to refresh your Google session, Sign Out and back in, or Reset Save if needed."
                            } else {
                                state.message
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    viewModel.retryLoadSave {
                                        if (!isGuest) {
                                            runCatching {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    val task = com.google.firebase.auth.FirebaseAuth.getInstance()
                                                        .currentUser?.getIdToken(true)
                                                    if (task != null) {
                                                        com.google.android.gms.tasks.Tasks.await(task)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("error_retry_load_button")
                            ) {
                                Text("Retry Load")
                            }
                            Button(
                                onClick = { permanentlyDeleteSaveData() },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("error_reset_save_button")
                            ) {
                                Text("Reset Save")
                            }
                            Button(
                                onClick = { signOut(credentialManager, scope) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Sign Out")
                            }
                        }
                    }
                }
            }
        }

        is UiState.Success -> {
            val hero = state.data
            if (showHdTextureMiniGame) {
                HdTextureLoaderMiniGame(
                    animationsEnabled = perfState.animationsEnabled,
                    isLowRamDevice = perfState.hardware.isLowRamFlag,
                    isGuest = isGuest,
                    autoStartSync = true,
                    onGoogleSignIn = triggerGoogleSignIn,
                    onCompletedHdSetup = {
                        perfManager.setPreference(GraphicsModePreference.HIGH)
                        perfManager.setAnimationResolutionPreference(AnimationResolutionPreference.P720)
                        perfManager.setHdTexturesInstalled(true)
                        showHdTextureMiniGame = false
                        hdSetupChoicePending = false
                        sfxPlayer.play(SoundEffectKind.CINEMATIC_CHIME, audioState.masterMuted)
                        if (perfState.autoSkipOpeningMovie) {
                            showOpeningMovie = false
                            showTitleScreen = true
                        } else {
                            showOpeningMovie = true
                            showTitleScreen = false
                        }
                    },
                    onSkipHdSetup = {
                        showHdTextureMiniGame = false
                        hdSetupChoicePending = false
                    }
                )
            } else if (hdSetupChoicePending && canSupportHdTextures && !perfState.hdTexturesInstalled) {
                val storagePreview = remember(context) {
                    ExternalStorageCacheManager(context).inspectStorage(
                        lowGraphicsMode = false,
                        isLowRamDevice = perfState.hardware.isLowRamFlag
                    )
                }
                Scaffold(
                    containerColor = ObsidianBg,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AlertDialog(
                            onDismissRequest = { hdSetupChoicePending = false },
                            containerColor = ObsidianSurface,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Hd,
                                    contentDescription = null,
                                    tint = GuildGold,
                                    modifier = Modifier.size(34.dp)
                                )
                            },
                            title = {
                                Text("HD Hardware Detected", color = GuildGold)
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "${perfState.hardware.modelLabel} supports ${perfState.hardware.graphicsApi.label} and 720p HD textures.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Play a quick 2.5D/3D Sky-Hop mini-game as a random guild character while downloading the HD texture pack from Firestore (${storagePreview.activeLocationLabel}, up to ${storagePreview.maxCacheBudgetMb} MB), then auto-switch to HD and start!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AetherCyan
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        hdSetupChoicePending = false
                                        showHdTextureMiniGame = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("startup_hd_accept_button")
                                ) {
                                    Text("Play & Download HD")
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { hdSetupChoicePending = false },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("startup_hd_skip_button")
                                ) {
                                    Text("Continue Without HD")
                                }
                            }
                        )
                    }
                }
            } else if (showOpeningMovie) {
                CinematicCutscenePlayer(
                    cutscene = CinematicCutsceneCatalog.forOpeningPrologue(hero?.heroName ?: detectedDisplayName.ifBlank { "Exile" }),
                    animationsEnabled = perfState.animationsEnabled,
                    lowGraphicsMode = perfState.lowGraphicsMode,
                    animationResolution = perfState.animationResolution,
                    minimalOpeningMode = true,
                    showSubtitles = perfState.showOpeningSubtitles,
                    onPlaySfx = { kind -> sfxPlayer.play(kind, audioState.masterMuted) },
                    onShiftMusicZone = { zone -> musicPlayer.setZone(zone) },
                    onSpeakVoiceCue = { tag, voice, direction, line ->
                        voiceEngine.speak(
                            speakerTag = tag,
                            spec = NeuralVoiceSpec(tag, voice, direction),
                            rawLine = line,
                            force = false
                        )
                    },
                    onStopVoice = { voiceEngine.stop() },
                    onDismiss = {
                        sfxPlayer.play(SoundEffectKind.CINEMATIC_CHIME, audioState.masterMuted)
                        showOpeningMovie = false
                        showTitleScreen = true
                    }
                )
            } else if (showHandbookFromTitle) {
                GameMechanicsTutorialDialog(
                    animationsEnabled = perfState.animationsEnabled,
                    lowGraphicsMode = perfState.lowGraphicsMode,
                    onDismiss = { showHandbookFromTitle = false }
                )
            } else if (showTitleScreen) {
                GameTitleScreen(
                    savedHero = hero,
                    currentSagaLabel = hero?.let {
                        val safeTown = activeSaga.towns.getOrNull(sagaProgress.currentTownIndex)
                            ?: activeSaga.towns.firstOrNull()
                        val townName = safeTown?.let { t -> activeSaga.townById(t.id).name } ?: "Oakhaven"
                        "${activeSaga.title} • $townName"
                    },
                    isGuest = isGuest,
                    accountDisplayName = detectedDisplayName,
                    checkingCloudAuth = checkingCloudAuth,
                    perfState = perfState,
                    musicMuted = audioState.masterMuted,
                    sfxMuted = sfxMuted,
                    voiceMuted = isTeacherVoiceMuted && isGuildVoiceMuted,
                    lyricsVisible = audioState.lyricsVisible,
                    onContinueGame = {
                        showTitleScreen = false
                        inNewGameCreator = false
                        sfxPlayer.play(SoundEffectKind.CINEMATIC_CHIME, audioState.masterMuted)
                    },
                    onNewGame = {
                        showTitleScreen = false
                        inNewGameCreator = true
                        sfxPlayer.play(SoundEffectKind.PUZZLE_TAP, audioState.masterMuted)
                    },
                    onSelectGraphicsMode = { pref -> perfManager.setPreference(pref) },
                    onSelectOrientationMode = { mode -> perfManager.setOrientationPreference(mode) },
                    onSelectAnimationResolution = { res -> perfManager.setAnimationResolutionPreference(res) },
                    onToggleMusicMuted = { musicPlayer.toggleMasterMute() },
                    onToggleSfxMuted = { sfxPlayer.toggleSfxMute() },
                    onToggleVoiceMuted = toggleAllVoices,
                    onToggleLyricsVisible = { musicPlayer.setLyricsVisible(!audioState.lyricsVisible) },
                    onToggleAutoSkipOpening = { perfManager.setAutoSkipOpeningMovie(!perfState.autoSkipOpeningMovie) },
                    onToggleShowOpeningSubtitles = { perfManager.setShowOpeningSubtitles(!perfState.showOpeningSubtitles) },
                    onLaunchHdTextureSetup = if (!perfState.hardware.isLiteHardware) {
                        { showHdTextureMiniGame = true }
                    } else null,
                    onHdTexturesDownloaded = {
                        perfManager.setPreference(GraphicsModePreference.HIGH)
                        perfManager.setAnimationResolutionPreference(AnimationResolutionPreference.P720)
                        perfManager.setHdTexturesInstalled(true)
                    },
                    voiceError = voiceError,
                    latestAuditReport = latestAuditReport,
                    onAuditReportUpdated = { latestAuditReport = it },
                    onWatchOpeningMovie = { showOpeningMovie = true },
                    onOpenHandbook = { showHandbookFromTitle = true },
                    onGoogleSignIn = triggerGoogleSignIn,
                    onSignOut = { signOut(credentialManager, scope) },
                    onDeleteSavePermanently = permanentlyDeleteSaveData
                )
            } else if (hero == null || inNewGameCreator) {
                HeroCreationScreen(
                    isBusy = transient.aiBusy,
                    statusMessage = transient.aiStatusMessage,
                    errorMessage = authErrorMessage ?: transient.errorMessage,
                    suggestedName = detectedDisplayName,
                    isGuest = isGuest,
                    lowGraphicsMode = perfState.lowGraphicsMode,
                    isVoiceSynthesizing = voiceEngineSynthesizing && isHeroStudioVoiceTag,
                    isVoiceSpeaking = voiceEngineSpeaking && isHeroStudioVoiceTag,
                    voiceStatusError = voiceError,
                    onPreviewHeroVoice = { race, gender, archetype ->
                        val previewSpec = HeroIdentityCatalog.resolveHeroVoiceSpec(
                            race = race,
                            gender = gender,
                            archetype = archetype
                        )
                        voiceEngine.speak(
                            speakerTag = "hero_studio_audition",
                            spec = NeuralVoiceSpec(
                                voiceId = previewSpec.voiceId,
                                prebuiltVoiceName = previewSpec.prebuiltVoiceName,
                                actingDirection = previewSpec.actingDirection,
                                fallbackPitch = previewSpec.fallbackPitch,
                                fallbackRate = previewSpec.fallbackRate
                            ),
                            rawLine = previewSpec.sampleLine,
                            force = true
                        )
                    },
                    onStopHeroVoice = {
                        voiceEngine.stop()
                    },
                    onBackToTitle = {
                        voiceEngine.stop()
                        inNewGameCreator = false
                        showTitleScreen = true
                    },
                    onGoogleSignIn = if (isGuest) triggerGoogleSignIn else null,
                    onCreateHero = { name, heroClass, race, gender, seedCode, startRoll, customAppearance ->
                        val wasExistingHero = hero != null
                        viewModel.createHero(
                            heroName = name,
                            heroClass = heroClass,
                            race = race,
                            gender = gender,
                            seedCode = seedCode,
                            startingStageRoll = startRoll,
                            onHeroCreated = {
                                CharacterAppearanceStore(context, currentUserId).save(customAppearance)
                                if (wasExistingHero) {
                                    storyStore.resetForNewGame()
                                    mountStore.resetForNewGame()
                                    townDefenseStore.resetForNewGame()
                                    val prefId = currentUserId.take(24)
                                    context.applicationContext.getSharedPreferences("found_family_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                                    context.applicationContext.getSharedPreferences("world_ecosystem_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                                    context.applicationContext.getSharedPreferences("ff_trilogy_$prefId", android.content.Context.MODE_PRIVATE).edit().clear().apply()
                                }
                                sagaStore.resetForNewGame(name)
                                inNewGameCreator = false
                                showTitleScreen = false
                                showOpeningMovie = true
                            }
                        )
                    }
                )
            } else if (AcademyCatalog.needsAcademySorting(hero)) {
                AcademySortingScreen(
                    hero = hero,
                    animationsEnabled = perfState.animationsEnabled,
                    isTeacherSpeaking = isTeacherSpeaking,
                    isTeacherVoiceMuted = isTeacherVoiceMuted,
                    onSpeakTeacherLine = { line -> teacherVoice.speak(line) },
                    onReplayTeacherLine = { line -> teacherVoice.speak(line, force = true) },
                    onToggleTeacherVoiceMute = { line -> teacherVoice.toggleMute(line) },
                    onEnrollAcademy = { house -> viewModel.enrollInAcademy(hero, house) }
                )
            } else {
                val activeCreature = remember(creatures, hero.activeCreatureId) {
                    creatures.firstOrNull { it.id == hero.activeCreatureId }
                        ?: creatures.firstOrNull()
                }
                var selectedTab by rememberSaveable { mutableStateOf(MainTab.TOWN) }
                var characterHubTab by remember { mutableStateOf<CharacterHubTab?>(null) }
                var inGuildHallOverlay by remember { mutableStateOf(false) }
                var inMiniGameOverlay by remember { mutableStateOf(false) }
                var showAcademyToGuildLoading by remember { mutableStateOf(false) }
                var minimapCollapsed by rememberSaveable { mutableStateOf(false) }
                var showAreaRadarDialog by remember { mutableStateOf(false) }

                val activeRadarSnapshot = remember(
                    hero,
                    selectedTab,
                    storyProgress,
                    activeSaga,
                    sagaProgress,
                    mountTravelState,
                    townDefenseState,
                    transient.dynamicQuests,
                    transient.activeDungeon
                ) {
                    ActiveAreaRadarEngine.buildSnapshot(
                        hero = hero,
                        currentTabName = selectedTab.name,
                        storyProgress = storyProgress,
                        activeSaga = activeSaga,
                        sagaProgress = sagaProgress,
                        mountState = mountTravelState,
                        activeQuests = GuildQuestCatalog.activeQuests(hero, transient.dynamicQuests),
                        activeDungeon = transient.activeDungeon,
                        townDefenseState = townDefenseState
                    )
                }

                var activeWildGenre by remember { mutableStateOf<EventMusicGenre?>(null) }
                var balladBusy by remember { mutableStateOf(false) }
                var balladError by remember { mutableStateOf<String?>(null) }

                val currentMusicZone = when {
                    selectedTab == MainTab.TOWN && inMiniGameOverlay -> AmbientMusicZone.MINI_GAME
                    selectedTab == MainTab.TOWN && inGuildHallOverlay -> AmbientMusicZone.GUILD
                    selectedTab == MainTab.DUNGEON -> AmbientMusicZone.DUNGEON
                    else -> AmbientMusicZone.TOWN
                }
                LaunchedEffect(currentMusicZone, activeWildGenre) {
                    musicPlayer.setZone(currentMusicZone)
                    val wildGenre = activeWildGenre
                    if (wildGenre != null && selectedTab == MainTab.TOWN) {
                        musicPlayer.setEventGenre(wildGenre, forceLock = false)
                    } else if (!audioState.genreLocked) {
                        musicPlayer.setEventGenre(EventMusicGenre.forZone(currentMusicZone), forceLock = false)
                    }
                }
                LaunchedEffect(hero.heroName) {
                    viewModel.syncSagaHeroName(hero.heroName)
                }
                LaunchedEffect(hero.userId) {
                    viewModel.repairHeroSaveIfNeeded(hero)
                }

                val equippedPerk = remember(endgameState.equippedPerkId) {
                    GearPerkId.fromId(endgameState.equippedPerkId)
                }
                val auraStyle = remember(endgameState.equippedAuraId) {
                    FinisherAuraStyle.fromId(endgameState.equippedAuraId)
                }
                val guildRank = remember(hero, endgameState.claimedAchievementIds, endgameState.claimedStoryChapterIds) {
                    EndgameCatalog.computeGuildRank(
                        hero = hero,
                        claimedAchievementsCount = endgameState.claimedAchievementIds.size,
                        claimedStoriesCount = endgameState.claimedStoryChapterIds.size
                    )
                }

                val activeCombat = transient.activeCombat
                if (showAcademyToGuildLoading) {
                    com.example.ui.screens.CharacterLoadingOverlay(
                        context = LoadingTransitionContext.ACADEMY_TO_GUILD,
                        durationMillis = 2200,
                        animationsEnabled = perfState.animationsEnabled,
                        onSpeakQuip = { speakerId, line ->
                            if (speakerId != null) {
                                guildVoice.speak(speakerId, line, force = false)
                            } else {
                                teacherVoice.speak(line, force = false)
                            }
                        },
                        onFinished = {
                            showAcademyToGuildLoading = false
                        }
                    )
                } else if (activeCombat != null) {
                    ActionCombatOverlay(
                        session = activeCombat,
                        hero = hero,
                        activeCreature = activeCreature,
                        equippedPerk = equippedPerk,
                        guildRank = guildRank,
                        auraStyle = auraStyle,
                        onPlaySfx = { kind -> sfxPlayer.play(kind, audioState.masterMuted) },
                        animationsEnabled = perfState.animationsEnabled,
                        lowGraphicsMode = perfState.lowGraphicsMode,
                        showTacticsHint = endgameState.shouldShowHint(GameHintIds.COMBAT_TACTICS),
                        onDismissTacticsHint = { viewModel.dismissHint(GameHintIds.COMBAT_TACTICS) },
                        onCancelRetreat = { viewModel.cancelActiveCombat() },
                        onCombatFinished = { victory, remHp, maxHp, potionsUsed ->
                            viewModel.finishActiveCombat(hero, activeCreature, victory, remHp, maxHp, potionsUsed)
                        }
                    )
                } else if (AcademyCatalog.shouldShowAcademyTutorial(hero)) {
                    AcademyTutorialScreen(
                        hero = hero,
                        creatures = creatures,
                        activeCreature = activeCreature,
                        activeDungeon = transient.activeDungeon,
                        rivalIntros = transient.rivalIntros,
                        aiBusy = transient.aiBusy,
                        flavorLoadingRoomIds = transient.flavorLoadingRoomIds,
                        endgameState = endgameState,
                        audioState = audioState,
                        animationsEnabled = perfState.animationsEnabled,
                        lowGraphicsMode = perfState.lowGraphicsMode,
                        snackbarHostState = snackbarHostState,
                        onToggleZoneMute = { zone -> musicPlayer.toggleMuteForZoneOrMaster(zone) },
                        onPlayPuzzleSfx = { kind -> sfxPlayer.play(kind, audioState.masterMuted) },
                        lastTeacherReaction = transient.lastTeacherReaction,
                        isTeacherSpeaking = isTeacherSpeaking,
                        isTeacherVoiceMuted = isTeacherVoiceMuted,
                        onSpeakTeacherLine = { line, pace -> teacherVoice.speak(line, pace) },
                        onReplayTeacherLine = { line, pace -> teacherVoice.speak(line, pace, force = true) },
                        onToggleTeacherVoiceMute = { line, pace -> teacherVoice.toggleMute(line, pace) },
                        onLabEntered = { step -> viewModel.markAcademyLabEntered(step) },
                        onCompleteUiTour = { viewModel.markAcademyStepDone(hero, AcademyTutorialStep.EXPLORE_UI) },
                        onGrantEmergencyTreatStipend = { viewModel.grantAcademyEmergencyTreatStipend(hero) },
                        onClaimPrizeAndGraduate = { _ ->
                            teacherVoice.stop()
                            showAcademyToGuildLoading = true
                            viewModel.graduateFromAcademy(hero)
                        },
                        onCompleteWatchMaster = { result -> viewModel.completeWatchMaster(hero, result, activeCreature) },
                        onTrainWithTrainer = { prof -> viewModel.trainWithTrainer(hero, prof) },
                        onCraftRecipe = { recipe -> viewModel.craftRecipe(hero, recipe, activeCreature) },
                        onConvertAp = { viewModel.convertApToSphereLevel(hero) },
                        onSynthesizeSphere = { field -> viewModel.exchangeSphereLevelForCrystal(hero, field) },
                        onMoveToNode = { node -> viewModel.moveCursorToNode(hero, node) },
                        onUnlockActiveNode = { viewModel.unlockActiveNode(hero) },
                        onUnlockSkillUpgrade = { upg -> viewModel.unlockSkillUpgrade(hero, upg) },
                        onAscendClass = { chosen -> viewModel.ascendToHigherClass(hero, chosen) },
                        onStartAcademyDungeon = { viewModel.startAcademyDungeonQuest(hero) },
                        onEnterEndlessSpire = { startFresh -> viewModel.enterEndlessSpire(hero, startFresh) },
                        onEnterHiddenDungeon = { template -> viewModel.enterHiddenDungeon(hero, template) },
                        onEnterQuestDungeon = { template -> viewModel.enterQuestUnlockedDungeon(hero, template) },
                        onReturnToHub = { viewModel.clearActiveDungeon() },
                        onMoveToRoom = { roomId -> viewModel.moveToDungeonRoom(roomId) },
                        onUpdatePuzzle = { roomId, puzzle -> viewModel.updatePuzzleInteraction(hero, roomId, puzzle) },
                        onClaimTreasure = { roomId -> viewModel.claimDungeonTreasure(hero, roomId) },
                        onClearShrine = { roomId -> viewModel.clearClueShrine(roomId) },
                        onBondWildCreature = { roomId -> viewModel.bondWildDungeonCreature(hero, roomId) },
                        onStartDungeonCombat = { room -> viewModel.startDungeonCombat(room) },
                        onSetActiveCreature = { id -> viewModel.setActiveCreature(id) },
                        onBondWithCreature = { creature -> viewModel.bondWithCreature(hero, creature) },
                        onSummonCreature = { viewModel.summonSanctuaryCreature(hero) },
                        onEvolveCreature = { creature -> viewModel.evolveCreature(hero, creature) },
                        onStartErrand = { creature, errand -> viewModel.startCreatureErrand(creature, errand) },
                        onClaimErrand = { errand -> viewModel.claimCreatureErrand(hero, errand) },
                        onMergeCreatures = { primary, donor -> viewModel.mergeCreatures(hero, primary, donor) },
                        onScoutRival = { rival -> viewModel.prepareRivalIntro(hero, rival) },
                        onStartArenaDuel = { rival -> viewModel.startArenaDuel(rival) }
                    )
                } else {
                    val heroStats = remember(hero, activeCreature, equippedPerk, guildRank) {
                        SphereGridCatalog.computeStats(hero, activeCreature, equippedPerk, guildRank)
                    }
                    val tabCounts = remember(
                        hero,
                        villagers,
                        creatures,
                        transient.dynamicQuests,
                        transient.dynamicEvents,
                        endgameState,
                        townDefenseState
                    ) {
                        TownActivityAdvisor.computeTabCounts(
                            hero = hero,
                            villagers = villagers,
                            creatures = creatures,
                            dynamicQuests = transient.dynamicQuests,
                            dynamicEvents = transient.dynamicEvents,
                            endgameState = endgameState,
                            townDefenseState = townDefenseState
                        )
                    }
                    val canAscendNow = remember(hero.level, hero.unlockedNodeIds) {
                        SphereGridCatalog.baseTreeCompletion(hero).canAscend
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 680.dp
                        val isLandscapeHud = maxWidth > maxHeight && maxWidth >= 640.dp

                        Scaffold(
                            containerColor = ObsidianBg,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = {
                                SnackbarHost(hostState = snackbarHostState) { data ->
                                    Snackbar(
                                        snackbarData = data,
                                        containerColor = ObsidianSurface,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            },
                            bottomBar = {
                                if (!useRail) {
                                    NavigationBar(
                                        containerColor = ObsidianSurface,
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        MainTab.entries.forEach { tab ->
                                            val count = tab.badgeCount(tabCounts)
                                            NavigationBarItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = {
                                                    BadgedBox(
                                                        badge = {
                                                            if (count > 0) {
                                                                Badge(
                                                                    containerColor = if (tab == MainTab.SPHERE_GRID && canAscendNow) {
                                                                        AmethystArcane
                                                                    } else {
                                                                        GuildGold
                                                                    },
                                                                    contentColor = ObsidianBg
                                                                ) {
                                                                    Text(if (count > 9) "9+" else "$count")
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Icon(tab.icon, contentDescription = tab.label)
                                                    }
                                                },
                                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (useRail) {
                                    NavigationRail(
                                        containerColor = ObsidianSurface,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        Spacer(Modifier.height(12.dp))
                                        MainTab.entries.forEach { tab ->
                                            val count = tab.badgeCount(tabCounts)
                                            NavigationRailItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = {
                                                    BadgedBox(
                                                        badge = {
                                                            if (count > 0) {
                                                                Badge(
                                                                    containerColor = if (tab == MainTab.SPHERE_GRID && canAscendNow) {
                                                                        AmethystArcane
                                                                    } else {
                                                                        GuildGold
                                                                    },
                                                                    contentColor = ObsidianBg
                                                                ) {
                                                                    Text(if (count > 9) "9+" else "$count")
                                                                }
                                                            }
                                                        }
                                                    ) {
                                                        Icon(tab.icon, contentDescription = tab.label)
                                                    }
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    // Top Hero HUD Bar + Character Understanding & Quick Access
                                    Surface(
                                        color = ObsidianSurface,
                                        border = BorderStroke(1.dp, ObsidianOutline),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        val quickAccessItems = listOf(
                                            Triple(CharacterHubTab.SHEET, "Sheet", Icons.Rounded.Person),
                                            Triple(CharacterHubTab.SKILLS, "Skills", Icons.Rounded.AutoAwesome),
                                            Triple(CharacterHubTab.PROFESSIONS, "Professions", Icons.Rounded.School),
                                            Triple(CharacterHubTab.EQUIPMENT, "Equipment", Icons.Rounded.Shield)
                                        )
                                        val hudQuickChips: @Composable () -> Unit = {
                                            quickAccessItems.forEach { (hubTab, label, icon) ->
                                                AssistChip(
                                                    onClick = { characterHubTab = hubTab },
                                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                                    leadingIcon = {
                                                        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = GuildGold)
                                                    },
                                                    colors = AssistChipDefaults.assistChipColors(
                                                        containerColor = ObsidianBg,
                                                        labelColor = MaterialTheme.colorScheme.onSurface
                                                    ),
                                                    modifier = Modifier.testTag("hud_open_${hubTab.name.lowercase()}")
                                                )
                                            }
                                            AssistChip(
                                                onClick = {
                                                    val nextPref = when (perfState.preference) {
                                                        GraphicsModePreference.AUTO -> GraphicsModePreference.LITE
                                                        GraphicsModePreference.LITE -> GraphicsModePreference.HIGH
                                                        GraphicsModePreference.HIGH -> GraphicsModePreference.AUTO
                                                    }
                                                    perfManager.setPreference(nextPref)
                                                },
                                                label = {
                                                    Text(
                                                        text = if (perfState.lowGraphicsMode) "Lite" else "High",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Rounded.Speed,
                                                        contentDescription = "Toggle graphics performance mode",
                                                        modifier = Modifier.size(15.dp),
                                                        tint = if (perfState.lowGraphicsMode) EmeraldSage else AetherCyan
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = ObsidianBg,
                                                    labelColor = if (perfState.lowGraphicsMode) EmeraldSage else AetherCyan
                                                ),
                                                modifier = Modifier.testTag("hud_toggle_lite_mode")
                                            )
                                            val zoneAudible = audioState.isZoneAudible(currentMusicZone)
                                            AssistChip(
                                                onClick = { musicPlayer.toggleMuteForZoneOrMaster(currentMusicZone) },
                                                label = {
                                                    Text(
                                                        text = if (zoneAudible) "Music" else "Muted",
                                                        style = MaterialTheme.typography.labelSmall
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = if (zoneAudible) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                                        contentDescription = if (zoneAudible) "Mute ambient music" else "Unmute ambient music",
                                                        modifier = Modifier.size(15.dp),
                                                        tint = if (zoneAudible) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    containerColor = ObsidianBg,
                                                    labelColor = if (zoneAudible) GuildGold else MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                modifier = Modifier.testTag("hud_toggle_music_mute")
                                            )
                                        }

                                        val heroCustomLook = remember(hero.userId, appearanceRev) {
                                            CharacterAppearanceStore(context, hero.userId).load()
                                        }
                                        val heroDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds, heroCustomLook) {
                                            HeroIdentityCatalog.resolveDna(hero, heroCustomLook)
                                        }

                                        if (isLandscapeHud) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .clickable { characterHubTab = CharacterHubTab.SHEET }
                                                        .testTag("hero_hud_identity"),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    HeroPortraitAvatar(
                                                        hero = hero,
                                                        size = 38.dp,
                                                        lowGraphicsMode = perfState.lowGraphicsMode,
                                                        showBadges = false
                                                    )
                                                    Column {
                                                        Text(
                                                            text = "${hero.heroName} • Lv.${hero.level} ${SphereGridCatalog.displayClassTitle(hero)}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = GuildGold,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            text = "${hero.gold}G • HP ${heroStats.maxHp} • ATK ${heroStats.atk} • MAG ${heroStats.mag}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = AetherCyan,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    hudQuickChips()
                                                }
                                                if (transient.aiBusy) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp,
                                                        color = AetherCyan
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { showTitleScreen = true },
                                                    modifier = Modifier.testTag("return_to_title_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Home,
                                                        contentDescription = "Title screen menu",
                                                        tint = GuildGold
                                                    )
                                                }
                                                if (isGuest) {
                                                    TextButton(
                                                        onClick = triggerGoogleSignIn,
                                                        modifier = Modifier.testTag("google_sync_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.AccountCircle,
                                                            contentDescription = "Sign in with Google",
                                                            tint = GuildGold,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Sign in", color = GuildGold)
                                                    }
                                                } else {
                                                    IconButton(
                                                        onClick = { signOut(credentialManager, scope) },
                                                        modifier = Modifier.testTag("sign_out_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                                            contentDescription = "Sign out",
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { characterHubTab = CharacterHubTab.SHEET }
                                                            .testTag("hero_hud_identity"),
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        HeroPortraitAvatar(
                                                            hero = hero,
                                                            size = 44.dp,
                                                            lowGraphicsMode = perfState.lowGraphicsMode,
                                                            showBadges = false
                                                        )
                                                        Column {
                                                            Text(
                                                                text = "${hero.heroName} • Lv.${hero.level} ${heroDna.race.displayName} ${SphereGridCatalog.displayClassTitle(hero)}",
                                                                style = MaterialTheme.typography.titleSmall,
                                                                color = GuildGold
                                                            )
                                                            Text(
                                                                text = "${if (isGuest) "Local" else "Cloud"} • ${hero.gold}G • HP ${heroStats.maxHp} • ATK ${heroStats.atk} • MAG ${heroStats.mag}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = AetherCyan
                                                            )
                                                        }
                                                    }
                                                    if (transient.aiBusy) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                            modifier = Modifier.padding(end = 8.dp)
                                                        ) {
                                                            CircularProgressIndicator(
                                                                modifier = Modifier.size(16.dp),
                                                                strokeWidth = 2.dp,
                                                                color = AetherCyan
                                                            )
                                                            Text("AI", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { showTitleScreen = true },
                                                        modifier = Modifier.testTag("return_to_title_button")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Home,
                                                            contentDescription = "Title screen menu",
                                                            tint = GuildGold
                                                        )
                                                    }
                                                    if (isGuest) {
                                                        TextButton(
                                                            onClick = triggerGoogleSignIn,
                                                            modifier = Modifier.testTag("google_sync_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.AccountCircle,
                                                                contentDescription = "Sign in with Google",
                                                                tint = GuildGold,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Sign in", color = GuildGold)
                                                        }
                                                    } else {
                                                        IconButton(
                                                            onClick = { signOut(credentialManager, scope) },
                                                            modifier = Modifier.testTag("sign_out_button")
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                                                contentDescription = "Sign out",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }

                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    hudQuickChips()
                                                }
                                            }
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        when (selectedTab) {
                                            MainTab.TOWN -> TownAndProfessionsScreen(
                                                hero = hero,
                                                villagers = villagers,
                                                journal = journal,
                                                activeCreature = activeCreature,
                                                creatures = creatures,
                                                aiBusy = transient.aiBusy,
                                                lastMasterNarration = transient.lastMasterNarration,
                                                lastGuildSpeech = transient.lastGuildSpeech,
                                                activeGuildSpeakerId = activeGuildSpeakerId,
                                                isGuildVoiceSpeaking = isGuildVoiceSpeaking,
                                                isGuildVoiceMuted = isGuildVoiceMuted,
                                                dynamicQuests = transient.dynamicQuests,
                                                dynamicEvents = transient.dynamicEvents,
                                                endgameState = endgameState,
                                                audioState = audioState,
                                                animationsEnabled = perfState.animationsEnabled,
                                                lowGraphicsMode = perfState.lowGraphicsMode,
                                                showTownHint = endgameState.shouldShowHint(GameHintIds.TOWN_OVERVIEW),
                                                onDismissTownHint = { viewModel.dismissHint(GameHintIds.TOWN_OVERVIEW) },
                                                onToggleZoneMute = { zone -> musicPlayer.toggleMuteForZoneOrMaster(zone) },
                                                onActiveOverlayZoneChange = { inGuild, inMiniGame ->
                                                    inGuildHallOverlay = inGuild
                                                    inMiniGameOverlay = inMiniGame
                                                },
                                                onSpeakGuildLine = { speakerId, line, force ->
                                                    guildVoice.speak(speakerId, line, force)
                                                },
                                                onToggleGuildVoiceMute = { speakerId, line ->
                                                    guildVoice.toggleMute(speakerId, line)
                                                },
                                                onClaimGuildSummon = { summon ->
                                                    viewModel.claimGuildSummon(hero, summon)
                                                },
                                                onAdvanceDayPhase = { viewModel.advanceDayPhase(hero) },
                                                onTalkToVillager = { bp, mem, msg ->
                                                    viewModel.talkToVillager(hero, bp, mem, msg)
                                                },
                                                onClaimStoryChapter = { bp, mem, chapter ->
                                                    viewModel.claimVillagerStoryChapter(hero, bp, mem, chapter)
                                                },
                                                onCompleteWatchMaster = { result ->
                                                    viewModel.completeWatchMaster(hero, result, activeCreature)
                                                },
                                                onBuyFromMaster = { item, masterName ->
                                                    viewModel.buyFromMaster(hero, item, masterName, activeCreature)
                                                },
                                                onTrainWithTrainer = { prof ->
                                                    viewModel.trainWithTrainer(hero, prof)
                                                },
                                                onCraftRecipe = { recipe ->
                                                    viewModel.craftRecipe(hero, recipe, activeCreature)
                                                },
                                                onRefreshAiQuests = {
                                                    viewModel.refreshRandomizedQuestsAndEvents(hero)
                                                },
                                                onAcceptGuildQuest = { quest ->
                                                    viewModel.acceptGuildQuest(hero, quest)
                                                },
                                                onCompleteGuildQuest = { quest, bonusGold, bonusAp ->
                                                    viewModel.completeGuildQuest(hero, quest, bonusGold, bonusAp)
                                                },
                                                onStartTownQuestCombat = { quest ->
                                                    viewModel.startTownQuestCombat(quest)
                                                },
                                                onOpenDungeonTab = {
                                                    selectedTab = MainTab.DUNGEON
                                                },
                                                onTriggerTownEvent = { event ->
                                                    viewModel.triggerTownEvent(hero, event)
                                                },
                                                onRestAtLodgings = { lodging ->
                                                    musicPlayer.setEventGenre(EventMusicGenre.CAMP_LULLABY, forceLock = false)
                                                    viewModel.restAtLodgings(hero, lodging)
                                                },
                                                onTrainAtMasterSchool = { school ->
                                                    viewModel.trainAtMasterSchool(hero, school)
                                                },
                                                onStartQualityQuest = { qQuest ->
                                                    viewModel.startEquipmentQualityQuest(qQuest)
                                                },
                                                onStartBeginnerCombatTest = {
                                                    viewModel.startBeginnerCombatTest(hero)
                                                },
                                                onLockedGuildClick = {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            "Complete your Academy Tutorial & graduate to unlock the Adventurer's Guild!"
                                                        )
                                                    }
                                                },
                                                onSpeakCustomVoice = { speakerTag, voiceName, actingDirection, line ->
                                                    voiceEngine.speak(
                                                        speakerTag = speakerTag,
                                                        spec = NeuralVoiceSpec(
                                                            voiceId = speakerTag,
                                                            prebuiltVoiceName = voiceName,
                                                            actingDirection = actingDirection
                                                        ),
                                                        rawLine = line,
                                                        force = true
                                                    )
                                                },
                                                onWorldCraftOrBuy = { recipe, boughtFromStore ->
                                                    viewModel.applyWorldCraftOrStorePurchase(hero, recipe, boughtFromStore)
                                                },
                                                storyProgress = storyProgress,
                                                onSelectStoryTown = { townId ->
                                                    viewModel.travelToStoryTown(townId)
                                                },
                                                onCompleteStoryChapter = { chapter, choiceId ->
                                                    viewModel.completeStoryChapter(hero, chapter, choiceId)
                                                },
                                                onStartStoryBossBattle = { chapter ->
                                                    viewModel.startStoryBossBattle(chapter)
                                                },
                                                onFoundFamilyReward = { event, choice ->
                                                    viewModel.applyFoundFamilyChoiceReward(hero, event, choice)
                                                },
                                                activeSaga = activeSaga,
                                                sagaProgress = sagaProgress,
                                                onCultivateQi = { viewModel.cultivateQi(hero) },
                                                onSelectSagaTownIndex = { idx -> viewModel.selectSagaTownIndex(idx) },
                                                onCompleteSagaChapter = { ch, cid -> viewModel.completeSagaChapter(hero, ch, cid) },
                                                onStartSagaBossBattle = { ch -> viewModel.startSagaBossBattle(ch) },
                                                onStartNewRandomSaga = { viewModel.startNewRandomSaga(hero) },
                                                mountState = mountTravelState,
                                                onFastTravelMapNode = { node -> viewModel.fastTravelToMapNode(hero, node) },
                                                onSelectOrUnlockMount = { mount -> viewModel.selectOrUnlockMount(hero, mount) },
                                                onUpgradeMountStat = { mid, kind -> viewModel.upgradeMountStat(hero, mid, kind) },
                                                onBuyOrEquipMountGear = { gear -> viewModel.buyOrEquipMountGear(hero, gear) },
                                                onCompleteMountRace = { rId, rTitle, isCup, place, ms, g, ap, mxp, pxp, gUnlock ->
                                                    viewModel.completeMountRace(hero, rId, rTitle, isCup, place, ms, g, ap, mxp, pxp, gUnlock)
                                                },
                                                onMarkMountTutorialDone = { viewModel.markMountTutorialDone() },
                                                townDefenseState = townDefenseState,
                                                onUpgradeTownWall = { viewModel.upgradeTownWall(hero) },
                                                onRepairTownWall = { viewModel.repairTownWall(hero) },
                                                onBuildOrUpgradeTower = { slot -> viewModel.buildOrUpgradeTower(hero, slot) },
                                                onSetTowerKind = { slot, kind -> viewModel.setTowerKind(hero, slot, kind) },
                                                onSetGuardFormation = { formation -> viewModel.setGuardFormation(formation) },
                                                onTrainWithGuards = { paid -> viewModel.trainWithGuards(hero, paid) },
                                                onSparCaptainThorne = { viewModel.startCaptainThorneSpar(hero) },
                                                onStartSurgeOverlordDuel = { tier -> viewModel.startSurgeOverlordDuel(hero, tier) },
                                                onCompleteSurgeDefense = { tier, victory, wallHpRemaining, totalKills ->
                                                    viewModel.completeSurgeDefense(hero, tier, victory, wallHpRemaining, totalKills)
                                                },
                                                onSelectNationalDefenceStance = { stance ->
                                                    viewModel.setNationalDefenceStance(hero, stance)
                                                },
                                                onRefreshAiBastionCommand = {
                                                    viewModel.refreshAiBastionCommand(hero)
                                                },
                                                onDelegateSurgeToNpc = { tier ->
                                                    viewModel.delegateSurgeToPowerfulNpc(hero, tier)
                                                },
                                                onLeadNpcRescueQuest = { questId ->
                                                    viewModel.leadNpcRescueQuest(hero, questId)
                                                },
                                                onDispatchNpcRescueWing = { questId ->
                                                    viewModel.dispatchNpcRescueWing(hero, questId)
                                                },
                                                onMarkBastionTutorialDone = { viewModel.markBastionTutorialDone() },
                                                onPlaySfx = { kind -> sfxPlayer.play(kind, audioState.masterMuted) },
                                                onShiftMusicZone = { zone -> musicPlayer.setZone(zone) },
                                                onStopCustomVoice = { voiceEngine.stop() },
                                                onDiscoverMapNode = { node -> viewModel.discoverMapNodeOnFoot(node) },
                                                onGrantOpenWorldReward = { goldDelta, xpDelta, label ->
                                                    viewModel.grantOpenWorldReward(hero, goldDelta, xpDelta, label)
                                                },
                                                onEventGenreChange = { genre -> activeWildGenre = genre }
                                            )

                                            MainTab.SPHERE_GRID -> SphereGridScreen(
                                                hero = hero,
                                                activeCreature = activeCreature,
                                                showGridHint = endgameState.shouldShowHint(GameHintIds.GRID_NAV),
                                                animationsEnabled = perfState.animationsEnabled,
                                                onDismissGridHint = { viewModel.dismissHint(GameHintIds.GRID_NAV) },
                                                onConvertAp = { viewModel.convertApToSphereLevel(hero) },
                                                onSynthesizeSphere = { field -> viewModel.exchangeSphereLevelForCrystal(hero, field) },
                                                onMoveToNode = { node -> viewModel.moveCursorToNode(hero, node) },
                                                onUnlockActiveNode = { viewModel.unlockActiveNode(hero) },
                                                onUnlockSkillUpgrade = { upg -> viewModel.unlockSkillUpgrade(hero, upg) },
                                                onAscendClass = { chosen -> viewModel.ascendToHigherClass(hero, chosen) }
                                            )

                                            MainTab.DUNGEON -> MysteryDungeonScreen(
                                                hero = hero,
                                                dungeon = transient.activeDungeon,
                                                aiBusy = transient.aiBusy,
                                                flavorLoadingRoomIds = transient.flavorLoadingRoomIds,
                                                isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.DUNGEON),
                                                endgameState = endgameState,
                                                showDungeonHint = endgameState.shouldShowHint(GameHintIds.DUNGEON_EXPLORE),
                                                animationsEnabled = perfState.animationsEnabled,
                                                lowGraphicsMode = perfState.lowGraphicsMode,
                                                onDismissDungeonHint = { viewModel.dismissHint(GameHintIds.DUNGEON_EXPLORE) },
                                                onToggleMusicMute = { musicPlayer.toggleMuteForZoneOrMaster(AmbientMusicZone.DUNGEON) },
                                                onEnterNewDungeon = { viewModel.enterNewDungeon(hero) },
                                                onEnterEndlessSpire = { startFresh -> viewModel.enterEndlessSpire(hero, startFresh) },
                                                onEnterHiddenDungeon = { template -> viewModel.enterHiddenDungeon(hero, template) },
                                                onEnterQuestDungeon = { template -> viewModel.enterQuestUnlockedDungeon(hero, template) },
                                                onReturnToHub = { viewModel.clearActiveDungeon() },
                                                onMoveToRoom = { roomId -> viewModel.moveToDungeonRoom(roomId) },
                                                onUpdatePuzzle = { roomId, puzzle ->
                                                    viewModel.updatePuzzleInteraction(hero, roomId, puzzle)
                                                },
                                                onPlayPuzzleSfx = { kind -> sfxPlayer.play(kind, audioState.masterMuted) },
                                                onClaimTreasure = { roomId -> viewModel.claimDungeonTreasure(hero, roomId) },
                                                onClearShrine = { roomId -> viewModel.clearClueShrine(roomId) },
                                                onBondWildCreature = { roomId ->
                                                    viewModel.bondWildDungeonCreature(hero, roomId)
                                                },
                                                onStartCombat = { room -> viewModel.startDungeonCombat(room) }
                                            )

                                            MainTab.ARENA -> RivalArenaScreen(
                                                hero = hero,
                                                rivalIntros = transient.rivalIntros,
                                                aiBusy = transient.aiBusy,
                                                showArenaHint = endgameState.shouldShowHint(GameHintIds.ARENA_DUELS),
                                                animationsEnabled = perfState.animationsEnabled,
                                                onDismissArenaHint = { viewModel.dismissHint(GameHintIds.ARENA_DUELS) },
                                                onScoutRival = { rival -> viewModel.prepareRivalIntro(hero, rival) },
                                                onStartDuel = { rival -> viewModel.startArenaDuel(rival) },
                                                onSpeakCustomVoice = { speakerTag, voiceName, actingDirection, line ->
                                                    voiceEngine.speak(
                                                        speakerTag = speakerTag,
                                                        spec = NeuralVoiceSpec(
                                                            voiceId = speakerTag,
                                                            prebuiltVoiceName = voiceName,
                                                            actingDirection = actingDirection
                                                        ),
                                                        rawLine = line,
                                                        force = true
                                                    )
                                                }
                                            )

                                            MainTab.CREATURES -> CreatureSanctuaryScreen(
                                                hero = hero,
                                                creatures = creatures,
                                                aiBusy = transient.aiBusy,
                                                endgameState = endgameState,
                                                showBeastHint = endgameState.shouldShowHint(GameHintIds.BEAST_SANCTUARY),
                                                animationsEnabled = perfState.animationsEnabled,
                                                onDismissBeastHint = { viewModel.dismissHint(GameHintIds.BEAST_SANCTUARY) },
                                                onSetActiveCreature = { id -> viewModel.setActiveCreature(id) },
                                                onBondWithCreature = { creature -> viewModel.bondWithCreature(hero, creature) },
                                                onSummonCreature = { viewModel.summonSanctuaryCreature(hero) },
                                                onEvolveCreature = { creature -> viewModel.evolveCreature(hero, creature) },
                                                onStartErrand = { creature, errand -> viewModel.startCreatureErrand(creature, errand) },
                                                onClaimErrand = { errand -> viewModel.claimCreatureErrand(hero, errand) },
                                                onMergeCreatures = { primary, donor -> viewModel.mergeCreatures(hero, primary, donor) },
                                                onOpenBeastGearGuide = {
                                                    selectedTab = MainTab.TOWN
                                                    characterHubTab = CharacterHubTab.PROFESSIONS
                                                }
                                            )
                                        }

                                        ActiveCornerMinimapHud(
                                            snapshot = activeRadarSnapshot,
                                            animationsEnabled = perfState.animationsEnabled,
                                            lowGraphicsMode = perfState.lowGraphicsMode,
                                            collapsed = minimapCollapsed,
                                            onToggleCollapse = { minimapCollapsed = !minimapCollapsed },
                                            onOpenInspector = { showAreaRadarDialog = true },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 8.dp, end = 8.dp)
                                        )

                                        NowPlayingLyricsBar(
                                            audioState = audioState,
                                            animationsEnabled = perfState.animationsEnabled,
                                            lowGraphicsMode = perfState.lowGraphicsMode,
                                            balladBusy = balladBusy,
                                            balladError = balladError,
                                            onToggleMasterMute = { musicPlayer.toggleMasterMute() },
                                            onToggleLyricsVisible = { musicPlayer.setLyricsVisible(it) },
                                            onSelectGenre = { genre ->
                                                balladError = null
                                                musicPlayer.setEventGenre(genre, forceLock = true)
                                            },
                                            onToggleGenreLock = { musicPlayer.toggleGenreLock() },
                                            onComposeAiBallad = { genre ->
                                                if (!balladBusy) {
                                                    balladBusy = true
                                                    balladError = null
                                                    scope.launch {
                                                        val result = aiPerfAdvisor.composeEventBallad(
                                                            heroName = hero.heroName,
                                                            heroClassLabel = hero.heroClassEnum().displayName,
                                                            companionName = activeCreature?.customName,
                                                            genre = genre
                                                        )
                                                        result.onSuccess { ballad ->
                                                            musicPlayer.setCustomBallad(ballad)
                                                        }.onFailure {
                                                            balladError = "AI bard unavailable right now — enjoying built-in lyrics."
                                                        }
                                                        balladBusy = false
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(start = 10.dp, bottom = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (showAreaRadarDialog) {
                            ActiveAreaRadarDialog(
                                snapshot = activeRadarSnapshot,
                                animationsEnabled = perfState.animationsEnabled,
                                lowGraphicsMode = perfState.lowGraphicsMode,
                                onDismiss = { showAreaRadarDialog = false },
                                onOpenWorldMap = { selectedTab = MainTab.TOWN }
                            )
                        }

                        characterHubTab?.let { initialHubTab ->
                            CharacterHubDialog(
                                hero = hero,
                                activeCreature = activeCreature,
                                creatures = creatures,
                                initialTab = initialHubTab,
                                endgameState = endgameState,
                                performanceState = perfState,
                                onSetGraphicsPreference = { pref -> perfManager.setPreference(pref) },
                                audioState = audioState,
                                sfxMuted = sfxMuted,
                                onToggleMasterMute = { musicPlayer.toggleMasterMute() },
                                onToggleZoneMute = { zone -> musicPlayer.toggleZoneMute(zone) },
                                onToggleSfxMute = { sfxPlayer.toggleSfxMute() },
                                onSelectGearPerk = { perk -> viewModel.selectGearPerk(hero, perk) },
                                onSelectFinisherAura = { aura -> viewModel.selectFinisherAura(aura) },
                                onSelectHeroTitle = { title -> viewModel.selectHeroTitle(title) },
                                onClaimAchievement = { ach -> viewModel.claimAchievement(hero, ach) },
                                onUpdateAppearance = { race, gender, seedCode ->
                                    viewModel.updateHeroAppearance(hero, race, gender, seedCode)
                                },
                                onToggleHintsEnabled = { enabled -> viewModel.setHintsEnabled(enabled) },
                                onDismiss = { characterHubTab = null },
                                onOpenSphereGrid = { selectedTab = MainTab.SPHERE_GRID },
                                onOpenTownProfessions = { selectedTab = MainTab.TOWN },
                                onTrainWithTrainer = { prof -> viewModel.trainWithTrainer(hero, prof) },
                                onCraftRecipe = { recipe -> viewModel.craftRecipe(hero, recipe, activeCreature) },
                                onStartQualityQuest = { qQuest -> viewModel.startEquipmentQualityQuest(qQuest) },
                                onStartBeginnerCombatTest = { viewModel.startBeginnerCombatTest(hero) },
                                onDeleteSavePermanently = permanentlyDeleteSaveData
                            )
                        }

                        // Post-Combat Spoils, Skill Drops, Insights & AI Game Master Chronicle
                        transient.lastBattleSummary?.let { summary ->
                            AlertDialog(
                                onDismissRequest = { viewModel.clearLastBattleSummary() },
                                containerColor = ObsidianSurface,
                                shape = RoundedCornerShape(22.dp),
                                icon = {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (summary.victory) GuildGold else EmberCoral
                                    )
                                },
                                title = {
                                    Text(
                                        text = if (summary.victory) "Victory vs ${summary.foeName}!" else "Retreated from ${summary.foeName}",
                                        color = if (summary.victory) GuildGold else EmberCoral
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(summary.narration, style = MaterialTheme.typography.bodyMedium)
                                        if (summary.isAiNarrationPending) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (perfState.animationsEnabled) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(12.dp),
                                                        strokeWidth = 2.dp,
                                                        color = AetherCyan
                                                    )
                                                }
                                                Text(
                                                    text = "AI GM enriching finisher chronicle...",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = AetherCyan
                                                )
                                            }
                                        }
                                        if (summary.victory) {
                                            Text(
                                                text = "+${summary.goldEarned}G  •  +${summary.apEarned} AP  •  +${summary.xpEarned} XP",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = AetherCyan
                                            )
                                            if (summary.droppedItems.isNotEmpty()) {
                                                Text(
                                                    text = "Monster Spoils: ${summary.droppedItems.joinToString(", ")}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = EmeraldSage
                                                )
                                            }
                                            summary.droppedClassSkillTitle?.let { skillTitle ->
                                                Text(
                                                    text = "Class Skill Learned: $skillTitle — ${summary.droppedClassSkillDesc.orEmpty()}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = GuildGold
                                                )
                                            }
                                            summary.droppedBeastSkillTitle?.let { beastSkill ->
                                                Text(
                                                    text = "Beast Technique Learned: $beastSkill (${summary.empoweredBeastName ?: "Companion"} empowered!)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = EmeraldSage
                                                )
                                            }
                                            summary.discoveredInsightTitle?.let { dungeonName ->
                                                val prefix = if (summary.unlockedHiddenDungeonNow) "SECRET SANCTUM UNLOCKED!" else "Hidden Dungeon Insight Found!"
                                                Text(
                                                    text = "$prefix $dungeonName (${summary.discoveredInsightProgress})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = com.example.ui.theme.AmethystArcane
                                                )
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { viewModel.clearLastBattleSummary() },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                        modifier = Modifier.testTag("dismiss_battle_summary_button")
                                    ) {
                                        Text("Continue")
                                    }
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
