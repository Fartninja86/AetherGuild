package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.AnimationResolutionPreference
import com.example.data.AuditSeverity
import com.example.data.AuditSubsystem
import com.example.data.DeviceHardwareSnapshot
import com.example.data.DevicePerformanceManager
import com.example.data.ExternalStorageCacheManager
import com.example.data.GraphicsApiBackend
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.data.HdDownloadSummary
import com.example.data.HdTextureCatalog
import com.example.data.SystemHealthAuditManager
import com.example.model.CinematicCutsceneCatalog
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.LoadingTransitionContext
import com.example.model.ProfessionType
import com.example.ui.auth.GameTitleScreen
import com.example.ui.screens.AcademySortingScreen
import com.example.ui.screens.CharacterLoadingOverlay
import com.example.ui.screens.CinematicCutscenePlayer
import com.example.ui.screens.CreatureSanctuaryScreen
import com.example.ui.screens.GameMechanicsTutorialDialog
import com.example.ui.screens.HdTextureLoaderMiniGame
import com.example.ui.screens.MasterMiniGameDialog
import com.example.ui.screens.RivalArenaScreen
import com.example.ui.theme.AetherguildTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HighPerformanceFullPlaytestTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    private val highHardware = DeviceHardwareSnapshot(
        totalRamMb = 12288L,
        availableRamMb = 7200L,
        isLowRamFlag = false,
        cpuCores = 8,
        sdkInt = 36,
        systemAnimatorScale = 1f,
        modelLabel = "Flagship Vulkan Phone",
        supportsVulkan = true,
        supportsGles30 = true,
        graphicsApi = GraphicsApiBackend.VULKAN_PRIMARY
    )

    private val highPerfState = GraphicsPerformanceState(
        preference = GraphicsModePreference.HIGH,
        animationResolution = AnimationResolutionPreference.P720,
        animationsEnabled = true,
        lowGraphicsMode = false,
        autoDetectedLite = false,
        aiEvaluated = true,
        advisorReason = "Manual High Fidelity enabled: 720p HD animation scale & glowing effects active.",
        hardware = highHardware
    )

    private val testHero = HeroProfile(
        userId = "high_user_1",
        heroName = "Lyra",
        heroClass = HeroClass.SPELLGUNNER.name,
        level = 12,
        gold = 1850,
        townTier = 4
    )

    @Before
    fun resetPrefs() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("aetherguild_perf_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("aetherguild_storage_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("aetherguild_audit_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun highPerf_vulkanPrimaryAndPersistentPlayerChoiceOptions() {
        assertEquals(
            GraphicsApiBackend.VULKAN_PRIMARY,
            DevicePerformanceManager.resolveGraphicsApi(
                supportsVulkan = true,
                supportsGles30 = true,
                isLowRamFlag = false
            )
        )
        assertEquals(
            GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(
                supportsVulkan = false,
                supportsGles30 = true,
                isLowRamFlag = false
            )
        )

        val mgr = DevicePerformanceManager(context)
        mgr.setPreference(GraphicsModePreference.HIGH)
        assertTrue(mgr.state.value.animationsEnabled)
        assertFalse(mgr.state.value.lowGraphicsMode)
        assertEquals(AnimationResolutionPreference.P720, mgr.state.value.animationResolution)

        mgr.setAutoSkipOpeningMovie(true)
        mgr.setShowOpeningSubtitles(false)

        val reloaded = DevicePerformanceManager(context)
        assertEquals(GraphicsModePreference.HIGH, reloaded.state.value.preference)
        assertTrue(reloaded.state.value.autoSkipOpeningMovie)
        assertFalse(reloaded.state.value.showOpeningSubtitles)
    }

    @Test
    fun highPerf_minimalOpeningMovieNoSubtitlesHidesCaptionAndSkips() {
        var watchedMovie = false
        composeRule.setContent {
            AetherguildTheme {
                CinematicCutscenePlayer(
                    cutscene = CinematicCutsceneCatalog.forOpeningPrologue(testHero.heroName),
                    animationsEnabled = true,
                    lowGraphicsMode = false,
                    animationResolution = AnimationResolutionPreference.P720,
                    minimalOpeningMode = true,
                    showSubtitles = false,
                    onDismiss = { watchedMovie = true }
                )
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("cutscene_caption_text").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("cutscene_skip_button").assertIsDisplayed().performClick()
        assertTrue(watchedMovie)
    }

    @Test
    fun highPerf_titleOptionsTogglesFireCallbacks() {
        var autoSkipToggled = false
        var subtitlesToggled = false
        var lyricsToggled = false
        var hdSetupLaunched = false

        composeRule.setContent {
            AetherguildTheme {
                GameTitleScreen(
                    savedHero = testHero,
                    currentSagaLabel = "Aurelia Spire",
                    isGuest = false,
                    accountDisplayName = "Lyra Cloud",
                    checkingCloudAuth = false,
                    perfState = highPerfState,
                    musicMuted = false,
                    sfxMuted = false,
                    voiceMuted = false,
                    lyricsVisible = true,
                    onContinueGame = {},
                    onNewGame = {},
                    onSelectGraphicsMode = {},
                    onToggleMusicMuted = {},
                    onToggleSfxMuted = {},
                    onToggleVoiceMuted = {},
                    onToggleLyricsVisible = { lyricsToggled = true },
                    onToggleAutoSkipOpening = { autoSkipToggled = true },
                    onToggleShowOpeningSubtitles = { subtitlesToggled = true },
                    onLaunchHdTextureSetup = { hdSetupLaunched = true },
                    onWatchOpeningMovie = {},
                    onOpenHandbook = {},
                    onGoogleSignIn = {},
                    onSignOut = {}
                )
            }
        }
        composeRule.onNodeWithTag("title_options_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("options_toggle_auto_skip_opening").performScrollTo().performClick()
        composeRule.onNodeWithTag("options_toggle_opening_subtitles").performScrollTo().performClick()
        composeRule.onNodeWithTag("options_toggle_lyrics_visible").performScrollTo().performClick()
        composeRule.onNodeWithTag("options_hd_texture_setup_button").performScrollTo().performClick()

        assertTrue(autoSkipToggled)
        assertTrue(subtitlesToggled)
        assertTrue(lyricsToggled)
        assertTrue(hdSetupLaunched)
    }

    @Test
    fun highPerf_fullStoryCutsceneCinemaControlsWork() {
        var cutsceneFinished = false
        composeRule.setContent {
            AetherguildTheme {
                CinematicCutscenePlayer(
                    cutscene = CinematicCutsceneCatalog.forOpeningPrologue(testHero.heroName),
                    animationsEnabled = true,
                    lowGraphicsMode = false,
                    animationResolution = AnimationResolutionPreference.P720,
                    minimalOpeningMode = false,
                    onDismiss = { cutsceneFinished = true }
                )
            }
        }
        composeRule.onNodeWithTag("cutscene_toggle_autoplay").assertIsDisplayed()
        composeRule.onNodeWithTag("cutscene_next_button").performClick()
        composeRule.onNodeWithTag("cutscene_skip_button").performClick()
        assertTrue(cutsceneFinished)
    }

    @Test
    fun highPerf_loadingOverlay25DRendersAndSkips() {
        var loadingFinished = false
        composeRule.setContent {
            AetherguildTheme {
                CharacterLoadingOverlay(
                    context = LoadingTransitionContext.OPENING_GUILD,
                    durationMillis = 8000,
                    animationsEnabled = true,
                    onFinished = { loadingFinished = true }
                )
            }
        }
        composeRule.onNodeWithTag("loading_screen_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(loadingFinished)
    }

    @Test
    fun highPerf_academySorting25DRendersAndAdvances() {
        composeRule.setContent {
            AetherguildTheme {
                AcademySortingScreen(
                    hero = testHero,
                    animationsEnabled = true,
                    onEnrollAcademy = {}
                )
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("academy_option_door_force").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("academy_option_door_force").performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun highPerf_tutorialHandbook25DRendersAndCloses() {
        var tutorialClosed = false
        composeRule.setContent {
            AetherguildTheme {
                GameMechanicsTutorialDialog(
                    animationsEnabled = true,
                    lowGraphicsMode = false,
                    onDismiss = { tutorialClosed = true }
                )
            }
        }
        composeRule.onNodeWithTag("mechanics_tutorial_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("close_mechanics_tutorial").performClick()
        assertTrue(tutorialClosed)
    }

    @Test
    fun highPerf_blacksmithMiniGameRenders() {
        composeRule.setContent {
            AetherguildTheme {
                MasterMiniGameDialog(
                    profession = ProfessionType.BLACKSMITHING,
                    heroLevel = testHero.level.toInt(),
                    animationsEnabled = true,
                    onDismiss = {},
                    onComplete = {}
                )
            }
        }
        composeRule.onNodeWithTag("master_reward_tier_guide").assertIsDisplayed()
    }

    @Test
    fun highPerf_beastTamingMiniGameRenders() {
        composeRule.setContent {
            AetherguildTheme {
                MasterMiniGameDialog(
                    profession = ProfessionType.BEAST_TAMING,
                    heroLevel = testHero.level.toInt(),
                    animationsEnabled = true,
                    onDismiss = {},
                    onComplete = {}
                )
            }
        }
        composeRule.onNodeWithTag("master_reward_tier_guide").assertIsDisplayed()
    }

    @Test
    fun highPerf_arena25DRenders() {
        composeRule.setContent {
            AetherguildTheme {
                RivalArenaScreen(
                    hero = testHero,
                    rivalIntros = emptyMap(),
                    aiBusy = false,
                    animationsEnabled = true,
                    onScoutRival = {},
                    onStartDuel = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun highPerf_sanctuary25DRenders() {
        composeRule.setContent {
            AetherguildTheme {
                CreatureSanctuaryScreen(
                    hero = testHero,
                    creatures = emptyList(),
                    aiBusy = false,
                    animationsEnabled = true,
                    onSetActiveCreature = {},
                    onBondWithCreature = {},
                    onSummonCreature = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun highPerf_hdTextureLoaderMiniGameRunsJumpAndSkips() {
        var skipped = false
        val storage = ExternalStorageCacheManager(context)
        val snap = storage.inspectStorage(lowGraphicsMode = false, isLowRamDevice = false)
        assertEquals(ExternalStorageCacheManager.MAX_CACHE_BUDGET_MB, snap.maxCacheBudgetMb)

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AetherguildTheme {
                HdTextureLoaderMiniGame(
                    animationsEnabled = true,
                    isLowRamDevice = false,
                    autoStartSync = false,
                    onCompletedHdSetup = {},
                    onSkipHdSetup = { skipped = true }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.onNodeWithTag("hd_texture_minigame_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("hd_runner_playfield").assertIsDisplayed()
        composeRule.onNodeWithTag("hd_texture_install_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("hd_runner_jump_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(200L)
        composeRule.onNodeWithTag("hd_setup_skip_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(skipped)
    }

    @Test
    fun highPerf_hdTextureCatalogChunksAndReassemblesWithSha256Integrity() {
        assertEquals(18, HdTextureCatalog.entries.size)
        HdTextureCatalog.entries.forEach { entry ->
            val rawBytes = context.resources.openRawResource(entry.drawableResId).use { it.readBytes() }
            assertTrue("Expected non-empty bytes for ${entry.textureId}", rawBytes.isNotEmpty())
            val expectedSha = HdTextureCatalog.sha256Hex(rawBytes)
            assertEquals(64, expectedSha.length)

            val chunks = HdTextureCatalog.chunkBytes(rawBytes, HdTextureCatalog.DEFAULT_CHUNK_SIZE_BYTES)
            assertTrue("Expected 1..128 chunks for ${entry.textureId}", chunks.size in 1..128)
            val encodedPairs = chunks.mapIndexed { idx, slice ->
                val b64 = HdTextureCatalog.encodeChunkBase64(slice)
                assertTrue("Chunk base64 exceeded Firestore limit for ${entry.textureId}", b64.length <= 360_000)
                idx to b64
            }

            val reassembled = HdTextureCatalog.reassembleAndVerify(
                indexedBase64Chunks = encodedPairs.shuffled(),
                expectedSha256 = expectedSha,
                expectedTotalBytes = rawBytes.size
            )
            assertTrue("Reassembly failed for ${entry.textureId}", reassembled != null && reassembled.contentEquals(rawBytes))
        }
    }

    @Test
    fun highPerf_hdTextureMiniGameAutoCompletesAfterFirestoreDownloaderSucceeds() {
        var completed = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            AetherguildTheme {
                HdTextureLoaderMiniGame(
                    animationsEnabled = false,
                    isLowRamDevice = false,
                    isGuest = false,
                    autoStartSync = true,
                    hdDownloader = { onProgress ->
                        onProgress(0.5f, "Downloading Title Hero Vista HD...")
                        onProgress(1.0f, "Downloaded 18 HD textures")
                        Result.success(
                            HdDownloadSummary(
                                totalTextureCount = 18,
                                downloadedFromFirestoreCount = 18,
                                alreadyCachedCount = 0,
                                pushedMissingToFirestoreCount = 18,
                                totalBytesOnDisk = 10_600_000L,
                                activeStorageLabel = "SD Card (External)"
                            )
                        )
                    },
                    onCompletedHdSetup = { completed = true },
                    onSkipHdSetup = {}
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(1200L)
        composeRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun highPerf_hdAuditVerifiesHealthAndDisplaysCloudRepairControlsInSettings() {
        val perf = DevicePerformanceManager(context)
        perf.setPreference(GraphicsModePreference.HIGH)
        val storage = ExternalStorageCacheManager(context)
        val auditManager = SystemHealthAuditManager(context)
        val report = runBlocking {
            auditManager.runDeterministicAuditAndRepair(
                perfManager = perf,
                storageManager = storage,
                savedHero = testHero,
                isGuest = false,
                voiceError = null,
                musicMuted = false
            )
        }
        assertEquals(AuditSubsystem.entries.toSet(), report.issues.map { it.subsystem }.toSet())
        assertTrue(report.issues.none { it.severity == AuditSeverity.ERROR })

        composeRule.setContent {
            AetherguildTheme {
                GameTitleScreen(
                    savedHero = testHero,
                    currentSagaLabel = "Aurelia Spire",
                    isGuest = false,
                    accountDisplayName = "Lyra Cloud",
                    checkingCloudAuth = false,
                    perfState = highPerfState,
                    musicMuted = false,
                    sfxMuted = false,
                    voiceMuted = false,
                    latestAuditReport = report,
                    onContinueGame = {},
                    onNewGame = {},
                    onSelectGraphicsMode = {},
                    onToggleMusicMuted = {},
                    onToggleSfxMuted = {},
                    onToggleVoiceMuted = {},
                    onWatchOpeningMovie = {},
                    onOpenHandbook = {},
                    onGoogleSignIn = {},
                    onSignOut = {}
                )
            }
        }
        composeRule.onNodeWithTag("title_settings_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_system_audit_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_run_ai_audit_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_send_repair_firestore_button").performScrollTo().assertIsDisplayed()
    }
}
