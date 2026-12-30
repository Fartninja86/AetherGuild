package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.example.data.HdTextureFirestoreRepository
import com.example.data.SystemHealthAuditManager
import com.example.model.CinematicCutsceneCatalog
import com.example.model.GameWorldCatalog
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.LoadingTransitionContext
import com.example.model.ProceduralSagaEngine
import com.example.model.ProfessionType
import com.example.ui.auth.GameTitleScreen
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.ui.screens.AcademySortingScreen
import com.example.ui.screens.CharacterLoadingOverlay
import com.example.ui.screens.CinematicCutscenePlayer
import com.example.ui.screens.CreatureSanctuaryScreen
import com.example.ui.screens.GameMechanicsTutorialDialog
import com.example.ui.screens.MasterMiniGameDialog
import com.example.ui.screens.RivalArenaScreen
import com.example.ui.theme.AetherguildTheme
import kotlinx.coroutines.runBlocking
import java.io.File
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
class LiteModeFullPlaytestTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    private val liteHardware = DeviceHardwareSnapshot(
        totalRamMb = 1536L,
        availableRamMb = 620L,
        isLowRamFlag = true,
        cpuCores = 4,
        sdkInt = 31,
        systemAnimatorScale = 0f,
        modelLabel = "Android Lite Go",
        supportsVulkan = true,
        supportsGles30 = true,
        graphicsApi = GraphicsApiBackend.OPENGLES_3_0_FALLBACK
    )

    private val litePerfState = GraphicsPerformanceState(
        preference = GraphicsModePreference.LITE,
        animationResolution = AnimationResolutionPreference.P480,
        animationsEnabled = false,
        lowGraphicsMode = true,
        autoDetectedLite = true,
        aiEvaluated = true,
        advisorReason = "Lite Mode active: 480p Fast animation & low graphics engaged.",
        hardware = liteHardware
    )

    private val testHero = HeroProfile(
        userId = "lite_user_1",
        heroName = "Kaelen",
        heroClass = HeroClass.entries.first().name,
        level = 4,
        gold = 240,
        townTier = 2
    )

    @Before
    fun resetPrefs() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("aetherguild_perf_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("aetherguild_storage_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("aetherguild_audit_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun liteMode_graphicsApiFallbackResolutionLockAndStorageBudget() {
        assertEquals(
            GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(
                supportsVulkan = true,
                supportsGles30 = true,
                isLowRamFlag = true
            )
        )
        assertEquals(
            GraphicsApiBackend.SOFTWARE_LITE_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(
                supportsVulkan = false,
                supportsGles30 = false,
                isLowRamFlag = true
            )
        )

        val mgr = DevicePerformanceManager(context)
        mgr.setPreference(GraphicsModePreference.LITE)
        assertFalse(mgr.state.value.animationsEnabled)
        assertTrue(mgr.state.value.lowGraphicsMode)
        assertEquals(AnimationResolutionPreference.P480, mgr.state.value.animationResolution)

        // Switching resolution while explicitly in LITE must NOT silently re-enable animations/high gfx
        mgr.setAnimationResolutionPreference(AnimationResolutionPreference.P720)
        assertFalse(mgr.state.value.animationsEnabled)
        assertTrue(mgr.state.value.lowGraphicsMode)

        val reloaded = DevicePerformanceManager(context)
        assertEquals(GraphicsModePreference.LITE, reloaded.state.value.preference)
        assertFalse(reloaded.state.value.animationsEnabled)
        assertTrue(reloaded.state.value.lowGraphicsMode)

        // Storage manager uses tiered budgets: 64 MB Ultra-Lite / 128 MB Lite / 500 MB HD Textures
        val storage = ExternalStorageCacheManager(context)
        val ultraLiteSnap = storage.inspectStorage(lowGraphicsMode = true, isLowRamDevice = true)
        val liteSnap = storage.inspectStorage(lowGraphicsMode = true, isLowRamDevice = false)
        val highSnap = storage.inspectStorage(lowGraphicsMode = false, isLowRamDevice = false)
        assertEquals(ExternalStorageCacheManager.ULTRA_LITE_CACHE_BUDGET_MB, ultraLiteSnap.maxCacheBudgetMb)
        assertEquals(ExternalStorageCacheManager.LITE_CACHE_BUDGET_MB, liteSnap.maxCacheBudgetMb)
        assertEquals(ExternalStorageCacheManager.MAX_CACHE_BUDGET_MB, highSnap.maxCacheBudgetMb)
        assertTrue(liteSnap.volumes.isNotEmpty())
        val dir = storage.resolveCacheDir("audio_loops", lowGraphicsMode = true)
        assertTrue(dir.exists())
        val reclaimed = storage.trimCacheToBudget(lowGraphicsMode = true, isLowRamDevice = true)
        assertTrue(reclaimed >= 0L)
        storage.setPreferSdCardEnabled(false)
        assertFalse(storage.inspectStorage(lowGraphicsMode = true, isLowRamDevice = true).preferExternalSd)
    }

    @Test
    fun liteMode_openingMovieToTitleAndDeleteFlow() {
        var movieSkipped by mutableStateOf(false)
        var continued = false
        var deleted = false

        composeRule.setContent {
            AetherguildTheme {
                if (!movieSkipped) {
                    CinematicCutscenePlayer(
                        cutscene = CinematicCutsceneCatalog.forOpeningPrologue(testHero.heroName),
                        animationsEnabled = false,
                        lowGraphicsMode = true,
                        animationResolution = AnimationResolutionPreference.P480,
                        minimalOpeningMode = true,
                        showSubtitles = true,
                        onDismiss = { movieSkipped = true }
                    )
                } else {
                    GameTitleScreen(
                        savedHero = testHero,
                        currentSagaLabel = "Oakhaven Crossing",
                        isGuest = true,
                        accountDisplayName = "Guest",
                        checkingCloudAuth = false,
                        perfState = litePerfState,
                        musicMuted = false,
                        sfxMuted = false,
                        voiceMuted = false,
                        lyricsVisible = false,
                        onContinueGame = { continued = true },
                        onNewGame = {},
                        onSelectGraphicsMode = {},
                        onToggleMusicMuted = {},
                        onToggleSfxMuted = {},
                        onToggleVoiceMuted = {},
                        onWatchOpeningMovie = {},
                        onOpenHandbook = {},
                        onGoogleSignIn = {},
                        onSignOut = {},
                        onDeleteSavePermanently = { deleted = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("cutscene_skip_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(movieSkipped)

        composeRule.onNodeWithTag("game_title_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("title_continue_button").performScrollTo().performClick()
        assertTrue(continued)

        composeRule.onNodeWithTag("title_settings_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_delete_save_permanently").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirm_permanent_delete_save").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(deleted)
    }

    @Test
    fun liteMode_academySortingScreenRendersAndAdvances() {
        composeRule.setContent {
            AetherguildTheme {
                AcademySortingScreen(
                    hero = testHero,
                    animationsEnabled = false,
                    onEnrollAcademy = {}
                )
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("academy_option_door_force").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithTag("academy_option_door_force").performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun liteMode_loadingScreenCyclesTipsAndSkips() {
        var loadingDone = false
        composeRule.setContent {
            AetherguildTheme {
                CharacterLoadingOverlay(
                    context = LoadingTransitionContext.ACADEMY_TO_GUILD,
                    durationMillis = 8000,
                    animationsEnabled = false,
                    onFinished = { loadingDone = true }
                )
            }
        }
        composeRule.onNodeWithTag("loading_screen_next_tip").performScrollTo().performClick()
        composeRule.onNodeWithTag("loading_screen_skip_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(loadingDone)
    }

    @Test
    fun liteMode_tutorialHandbookDisplaysAndCloses() {
        var tutorialClosed = false
        composeRule.setContent {
            AetherguildTheme {
                GameMechanicsTutorialDialog(
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    onDismiss = { tutorialClosed = true }
                )
            }
        }
        composeRule.onNodeWithTag("mechanics_tutorial_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("close_mechanics_tutorial").performClick()
        assertTrue(tutorialClosed)
    }

    @Test
    fun liteMode_staticDepthStageRendersCleanly() {
        composeRule.setContent {
            AetherguildTheme {
                DepthParallaxStage(
                    imageResId = R.drawable.img_title_hero_vista_1798523166764,
                    contentDescription = "Lite static vista",
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    cameraPreset = DepthCameraPreset.CRANE_REVEAL,
                    showHorizonGrid = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun liteMode_blacksmithMiniGameSteppedTimerRenders() {
        composeRule.setContent {
            AetherguildTheme {
                MasterMiniGameDialog(
                    profession = ProfessionType.BLACKSMITHING,
                    heroLevel = 4,
                    animationsEnabled = false,
                    onDismiss = {},
                    onComplete = {}
                )
            }
        }
        composeRule.onNodeWithTag("master_reward_tier_guide").assertIsDisplayed()
    }

    @Test
    fun liteMode_beastTamingMiniGameSteppedTimerRenders() {
        composeRule.setContent {
            AetherguildTheme {
                MasterMiniGameDialog(
                    profession = ProfessionType.BEAST_TAMING,
                    heroLevel = 5,
                    animationsEnabled = false,
                    onDismiss = {},
                    onComplete = {}
                )
            }
        }
        composeRule.onNodeWithTag("master_reward_tier_guide").assertIsDisplayed()
    }

    @Test
    fun liteMode_arenaAndSagaStressTest() {
        composeRule.setContent {
            AetherguildTheme {
                RivalArenaScreen(
                    hero = testHero,
                    rivalIntros = emptyMap(),
                    aiBusy = false,
                    animationsEnabled = false,
                    onScoutRival = {},
                    onStartDuel = {}
                )
            }
        }
        composeRule.waitForIdle()

        for (gen in 1..6) {
            val saga = ProceduralSagaEngine.generate("lite_user_1", "Kaelen", runGeneration = gen)
            assertTrue(saga.title.isNotBlank())
            assertTrue(saga.chapters.isNotEmpty())
            assertTrue(saga.villains.all { it.epithet.isNotBlank() })
            assertTrue(GameWorldCatalog.villagers.isNotEmpty())
        }
    }

    @Test
    fun liteMode_sanctuaryRendersCleanly() {
        composeRule.setContent {
            AetherguildTheme {
                CreatureSanctuaryScreen(
                    hero = testHero,
                    creatures = emptyList(),
                    aiBusy = false,
                    animationsEnabled = false,
                    onSetActiveCreature = {},
                    onBondWithCreature = {},
                    onSummonCreature = {}
                )
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun liteMode_systemAuditHealsOrphanTmpCorruptHdAndRendersInSettings() {
        val storage = ExternalStorageCacheManager(context)
        val perf = DevicePerformanceManager(context)
        perf.setPreference(GraphicsModePreference.LITE)
        perf.setHdTexturesInstalled(true)

        val orphanTmp = File(context.cacheDir, "interrupted_pack.tmp").apply { writeText("partial") }
        val hdDir = storage.resolveCacheDir(HdTextureFirestoreRepository.HD_TEXTURE_SUBDIR, lowGraphicsMode = false)
        val corruptHd = File(hdDir, "img_title_hero_vista_1798523166764.jpg").apply {
            writeBytes(byteArrayOf(0x00, 0x11, 0x22, 0x33))
        }

        val auditManager = SystemHealthAuditManager(context)
        val report = runBlocking {
            auditManager.runDeterministicAuditAndRepair(
                perfManager = perf,
                storageManager = storage,
                savedHero = testHero,
                isGuest = true,
                voiceError = "Offline fallback active",
                musicMuted = false
            )
        }

        assertFalse("Orphan .tmp should be deleted", orphanTmp.exists())
        assertFalse("Corrupt JPEG should be deleted", corruptHd.exists())
        assertFalse("Stale HD installed flag should be reconciled to false", perf.state.value.hdTexturesInstalled)
        assertTrue("Expected at least 3 repairs (.tmp, corrupt .jpg, stale hd flag)", report.repairedCount >= 3)
        assertTrue(report.issues.any { it.subsystem == AuditSubsystem.AUDIO_VOICE && it.severity == AuditSeverity.WARNING })
        assertTrue(report.toShareableReportText().contains("=== Riftborn Exile System Audit Report ==="))
        assertTrue(auditManager.loadLocalAuditHistory().isNotEmpty())

        composeRule.setContent {
            AetherguildTheme {
                GameTitleScreen(
                    savedHero = testHero,
                    currentSagaLabel = "Oakhaven Crossing",
                    isGuest = true,
                    accountDisplayName = "Guest",
                    checkingCloudAuth = false,
                    perfState = litePerfState,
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
        composeRule.onNodeWithTag("settings_copy_audit_report_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_toggle_audit_log_button").performScrollTo().performClick()
        composeRule.waitForIdle()
    }
}
