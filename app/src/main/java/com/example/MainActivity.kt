package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.material.icons.rounded.Speed
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.audio.AmbientMusicPlayer
import com.example.audio.AmbientMusicZone
import com.example.audio.SoundEffectKind
import com.example.audio.SoundEffectsPlayer
import com.example.data.AetherAiEngine
import com.example.data.DevicePerformanceManager
import com.example.data.EndgamePrefsStore
import com.example.data.GraphicsModePreference
import com.example.data.LocalGuestRpgRepository
import com.example.data.RpgRepository
import com.example.data.configureAppCheck
import com.example.model.EndgameCatalog
import com.example.model.FinisherAuraStyle
import com.example.model.GearPerkId
import com.example.model.HeroIdentityCatalog
import com.example.model.SphereGridCatalog
import com.example.model.UiState
import com.example.ui.auth.HeroCreationScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOut
import com.example.ui.components.HeroPortraitAvatar
import com.example.ui.screens.ActionCombatOverlay
import com.example.ui.screens.CharacterHubDialog
import com.example.ui.screens.CharacterHubTab
import com.example.ui.screens.CreatureSanctuaryScreen
import com.example.ui.screens.MysteryDungeonScreen
import com.example.ui.screens.RivalArenaScreen
import com.example.ui.screens.SphereGridScreen
import com.example.ui.screens.TownAndProfessionsScreen
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AetherguildTheme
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

private enum class MainTab(val label: String, val icon: ImageVector) {
    TOWN("Town", Icons.Rounded.LocationCity),
    SPHERE_GRID("Grid", Icons.Rounded.Hub),
    DUNGEON("Dungeon", Icons.Rounded.Explore),
    ARENA("Arena", Icons.Rounded.EmojiEvents),
    CREATURES("Beasts", Icons.Rounded.Pets)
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

    if (checkingAutoSignIn) {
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
                    Text(
                        text = "Detecting Play account...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    } else {
        val user = currentUser
        if (user != null) {
            key(user.uid) {
                AetherguildRoot(
                    currentUserId = user.uid,
                    detectedDisplayName = user.displayName.orEmpty(),
                    isGuest = false
                )
            }
        } else {
            key("guest") {
                AetherguildRoot(
                    currentUserId = "guest_local",
                    detectedDisplayName = "",
                    isGuest = true
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AetherguildRoot(
    currentUserId: String,
    detectedDisplayName: String,
    isGuest: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val endgameStore = remember(currentUserId) { EndgamePrefsStore(context, currentUserId) }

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
                    endgameStore = endgameStore
                )
            }
        }
    )

    val perfManager = remember(context) { DevicePerformanceManager(context) }
    val perfState by perfManager.state.collectAsStateWithLifecycle()
    val musicPlayer = remember(context) { AmbientMusicPlayer(context) }
    val audioState by musicPlayer.state.collectAsStateWithLifecycle()
    val sfxPlayer = remember(context) { SoundEffectsPlayer(context) }
    val sfxMuted by sfxPlayer.sfxMuted.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, musicPlayer, sfxPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> musicPlayer.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> musicPlayer.setAppForeground(false)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            musicPlayer.release()
            sfxPlayer.release()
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

    val heroState by viewModel.heroState.collectAsStateWithLifecycle()
    val villagers by viewModel.villagersState.collectAsStateWithLifecycle()
    val creatures by viewModel.creaturesState.collectAsStateWithLifecycle()
    val journal by viewModel.journalState.collectAsStateWithLifecycle()
    val transient by viewModel.transient.collectAsStateWithLifecycle()
    val endgameState by viewModel.endgameState.collectAsStateWithLifecycle()

    LaunchedEffect(transient.lastBattleSummary) {
        if (transient.lastBattleSummary?.victory == true) {
            sfxPlayer.play(SoundEffectKind.REWARD, audioState.masterMuted)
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
    LaunchedEffect(transient.bannerMessage, transient.errorMessage, authErrorMessage) {
        val msg = authErrorMessage ?: transient.errorMessage ?: transient.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            authErrorMessage = null
            viewModel.clearMessages()
        }
    }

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
                        Text("Loading Aetherguild Chronicle...", style = MaterialTheme.typography.bodyMedium)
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
                        Text(state.message, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { signOut(credentialManager, scope) }) {
                            Text("Sign Out")
                        }
                    }
                }
            }
        }

        is UiState.Success -> {
            val hero = state.data
            if (hero == null) {
                HeroCreationScreen(
                    isBusy = transient.aiBusy,
                    statusMessage = transient.aiStatusMessage,
                    errorMessage = authErrorMessage ?: transient.errorMessage,
                    suggestedName = detectedDisplayName,
                    isGuest = isGuest,
                    lowGraphicsMode = perfState.lowGraphicsMode,
                    onGoogleSignIn = if (isGuest) triggerGoogleSignIn else null,
                    onCreateHero = { name, heroClass, race, gender, seedCode ->
                        viewModel.createHero(name, heroClass, race, gender, seedCode)
                    }
                )
            } else {
                val activeCreature = creatures.firstOrNull { it.id == hero.activeCreatureId }
                    ?: creatures.firstOrNull()
                var selectedTab by rememberSaveable { mutableStateOf(MainTab.TOWN) }
                var characterHubTab by remember { mutableStateOf<CharacterHubTab?>(null) }
                var inGuildHallOverlay by remember { mutableStateOf(false) }
                var inMiniGameOverlay by remember { mutableStateOf(false) }

                val currentMusicZone = when {
                    selectedTab == MainTab.TOWN && inMiniGameOverlay -> AmbientMusicZone.MINI_GAME
                    selectedTab == MainTab.TOWN && inGuildHallOverlay -> AmbientMusicZone.GUILD
                    selectedTab == MainTab.DUNGEON -> AmbientMusicZone.DUNGEON
                    else -> AmbientMusicZone.TOWN
                }
                LaunchedEffect(currentMusicZone) {
                    musicPlayer.setZone(currentMusicZone)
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
                if (activeCombat != null) {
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
                        onCancelRetreat = { viewModel.cancelActiveCombat() },
                        onCombatFinished = { victory, remHp, maxHp, potionsUsed ->
                            viewModel.finishActiveCombat(hero, activeCreature, victory, remHp, maxHp, potionsUsed)
                        }
                    )
                } else {
                    val heroStats = remember(hero, activeCreature, equippedPerk, guildRank) {
                        SphereGridCatalog.computeStats(hero, activeCreature, equippedPerk, guildRank)
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 680.dp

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
                                            NavigationBarItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = { Icon(tab.icon, contentDescription = tab.label) },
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
                                            NavigationRailItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = { Icon(tab.icon, contentDescription = tab.label) },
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
                                                    val heroDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
                                                        HeroIdentityCatalog.resolveDna(hero)
                                                    }
                                                    Column {
                                                        Text(
                                                            text = "${hero.heroName} • Lv.${hero.level} ${heroDna.race.displayName} ${hero.heroClassEnum().displayName}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = GuildGold
                                                        )
                                                        Text(
                                                            text = "${if (isGuest) "Guest" else "Cloud"} • ${hero.gold}G • HP ${heroStats.maxHp} • ATK ${heroStats.atk} • MAG ${heroStats.mag}",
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
                                                val quickAccessItems = listOf(
                                                    Triple(CharacterHubTab.SHEET, "Sheet", Icons.Rounded.Person),
                                                    Triple(CharacterHubTab.SKILLS, "Skills", Icons.Rounded.AutoAwesome),
                                                    Triple(CharacterHubTab.PROFESSIONS, "Professions", Icons.Rounded.School),
                                                    Triple(CharacterHubTab.EQUIPMENT, "Equipment", Icons.Rounded.Shield)
                                                )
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
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        when (selectedTab) {
                                            MainTab.TOWN -> TownAndProfessionsScreen(
                                                hero = hero,
                                                villagers = villagers,
                                                journal = journal,
                                                activeCreature = activeCreature,
                                                aiBusy = transient.aiBusy,
                                                lastMasterNarration = transient.lastMasterNarration,
                                                dynamicQuests = transient.dynamicQuests,
                                                dynamicEvents = transient.dynamicEvents,
                                                endgameState = endgameState,
                                                audioState = audioState,
                                                onToggleZoneMute = { zone -> musicPlayer.toggleMuteForZoneOrMaster(zone) },
                                                onActiveOverlayZoneChange = { inGuild, inMiniGame ->
                                                    inGuildHallOverlay = inGuild
                                                    inMiniGameOverlay = inMiniGame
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
                                                    viewModel.restAtLodgings(hero, lodging)
                                                },
                                                onTrainAtMasterSchool = { school ->
                                                    viewModel.trainAtMasterSchool(hero, school)
                                                }
                                            )

                                            MainTab.SPHERE_GRID -> SphereGridScreen(
                                                hero = hero,
                                                activeCreature = activeCreature,
                                                onConvertAp = { viewModel.convertApToSphereLevel(hero) },
                                                onSynthesizeSphere = { field -> viewModel.exchangeSphereLevelForCrystal(hero, field) },
                                                onMoveToNode = { node -> viewModel.moveCursorToNode(hero, node) },
                                                onUnlockActiveNode = { viewModel.unlockActiveNode(hero) },
                                                onUnlockSkillUpgrade = { upg -> viewModel.unlockSkillUpgrade(hero, upg) }
                                            )

                                            MainTab.DUNGEON -> MysteryDungeonScreen(
                                                hero = hero,
                                                dungeon = transient.activeDungeon,
                                                aiBusy = transient.aiBusy,
                                                flavorLoadingRoomIds = transient.flavorLoadingRoomIds,
                                                isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.DUNGEON),
                                                endgameState = endgameState,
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
                                                onScoutRival = { rival -> viewModel.prepareRivalIntro(hero, rival) },
                                                onStartDuel = { rival -> viewModel.startArenaDuel(rival) }
                                            )

                                            MainTab.CREATURES -> CreatureSanctuaryScreen(
                                                hero = hero,
                                                creatures = creatures,
                                                aiBusy = transient.aiBusy,
                                                endgameState = endgameState,
                                                onSetActiveCreature = { id -> viewModel.setActiveCreature(id) },
                                                onBondWithCreature = { creature -> viewModel.bondWithCreature(hero, creature) },
                                                onSummonCreature = { viewModel.summonSanctuaryCreature(hero) },
                                                onEvolveCreature = { creature -> viewModel.evolveCreature(hero, creature) },
                                                onStartErrand = { creature, errand -> viewModel.startCreatureErrand(creature, errand) },
                                                onClaimErrand = { errand -> viewModel.claimCreatureErrand(hero, errand) }
                                            )
                                        }
                                    }
                                }
                            }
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
                                onDismiss = { characterHubTab = null },
                                onOpenSphereGrid = { selectedTab = MainTab.SPHERE_GRID },
                                onOpenTownProfessions = { selectedTab = MainTab.TOWN },
                                onTrainWithTrainer = { prof -> viewModel.trainWithTrainer(hero, prof) },
                                onCraftRecipe = { recipe -> viewModel.craftRecipe(hero, recipe, activeCreature) }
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
