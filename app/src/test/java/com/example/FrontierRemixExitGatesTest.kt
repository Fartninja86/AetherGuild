package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.EventMusicGenre
import com.example.audio.SoundEffectKind
import com.example.data.AnimationResolutionPreference
import com.example.data.AppCheckHealth
import com.example.data.DeviceHardwareSnapshot
import com.example.data.FrontierSyncBridge
import com.example.data.GraphicsApiBackend
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.data.LocalGuestRpgRepository
import com.example.data.SyncStatus
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroRace
import com.example.model.survival.EpochGenerator
import com.example.model.survival.FrontierApTraversal
import com.example.model.survival.FrontierCombatAction
import com.example.model.survival.FrontierCombatEngine
import com.example.model.survival.FrontierCombatOutcome
import com.example.model.survival.FrontierEnemyAiState
import com.example.model.survival.FrontierEventDeck
import com.example.model.survival.FrontierPersistenceStore
import com.example.model.survival.FrontierRules
import com.example.model.survival.FrontierSnapshot
import com.example.model.survival.FrontierTraversalVerb
import com.example.model.survival.SectorScar
import com.example.model.survival.TraversalFailSafe
import com.example.ui.frontier.FrontierDrawableScaler
import com.example.ui.frontier.FrontierJuiceBus
import com.example.ui.frontier.FrontierJuiceEvent
import com.example.ui.frontier.FrontierVerticalSliceScreen
import com.example.ui.theme.AetherguildTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * Verifies every Phase 1 and Phase 2 exit gate from the Rift-Scarred Frontier Remix Guide:
 * - Phase 1.1: Local-first auth/Firestore isolation + non-fatal SyncStatus.Degraded banner
 * - Phase 1.2: Seeded Epoch & Survival Law determinism (epoch 1 vs 2)
 * - Phase 1.3: Zero passive AP regen, 5 traversal verbs, Human 1.0x, 0-AP fail-safes, 3-action combat & 4-state AI
 * - Phase 2.1: 10-day headless event simulation with cooldowns, deduplication & pressureScore
 * - Phase 2.2: Unbanked salvage defeat rule, Chronicle Scar record, explicit Hearth recovery
 * - Phase 2.3: Unified JuiceBus routing + Lite/High drawable budget scaler + minimal Compose UI smoke test
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FrontierRemixExitGatesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    private val litePerf = GraphicsPerformanceState(
        preference = GraphicsModePreference.LITE,
        animationResolution = AnimationResolutionPreference.P480,
        animationsEnabled = false,
        lowGraphicsMode = true,
        autoDetectedLite = true,
        aiEvaluated = true,
        hardware = DeviceHardwareSnapshot(
            totalRamMb = 1536L,
            availableRamMb = 580L,
            isLowRamFlag = true,
            cpuCores = 4,
            sdkInt = 31,
            systemAnimatorScale = 0f,
            modelLabel = "Android Lite Test",
            supportsVulkan = false,
            supportsGles30 = true,
            graphicsApi = GraphicsApiBackend.OPENGLES_3_0_FALLBACK
        )
    )

    private val highPerf = GraphicsPerformanceState(
        preference = GraphicsModePreference.HIGH,
        animationResolution = AnimationResolutionPreference.P720,
        animationsEnabled = true,
        lowGraphicsMode = false,
        autoDetectedLite = false,
        aiEvaluated = true,
        hardware = DeviceHardwareSnapshot(
            totalRamMb = 12288L,
            availableRamMb = 6400L,
            isLowRamFlag = false,
            cpuCores = 8,
            sdkInt = 36,
            systemAnimatorScale = 1f,
            modelLabel = "Vulkan Flagship Test",
            supportsVulkan = true,
            supportsGles30 = true,
            graphicsApi = GraphicsApiBackend.VULKAN_PRIMARY
        )
    )

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("rift_frontier_slice_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("aetherguild_guest_save", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun phase1_1_guestRunSurvivesInvalidAuthTokenAndReloadsLocally() = runBlocking {
        val localRepo = LocalGuestRpgRepository(context)
        val bridge = FrontierSyncBridge(
            localSource = localRepo,
            cloudPusher = { Result.failure(IllegalStateException("PERMISSION_DENIED: invalid App Check")) },
            authTokenProvider = { "" }, // force missing/invalid auth token
            appCheckHealthProvider = { AppCheckHealth.DEGRADED }
        )

        val created = bridge.createInitialHero(
            heroName = "Exile",
            heroClass = HeroClass.AETHERBLADE,
            starterCreature = AetherCreature(
                speciesId = "ember_fox",
                customName = "Cinder",
                element = "EMBER"
            )
        )
        assertTrue(created.isSuccess)

        val loadedHero = bridge.observeHeroProfile("guest_local").first()
        assertNotNull(loadedHero)

        // Force degraded sync state — must NEVER throw or block local play
        bridge.scheduleBackgroundSnapshotPush(loadedHero!!)
        assertTrue(bridge.syncStatus.value is SyncStatus.Degraded)

        // Complete a Frontier skirmish and persist locally
        val start = EpochGenerator.generateSnapshot(baseMapSeed = 1337L, epochNumber = 1, escalationIndex = 0)
        var combat = FrontierCombatEngine.startEncounter(start)
        val rng = Random(99)
        var guard = 0
        while (combat.outcome == FrontierCombatOutcome.ONGOING && guard < 40) {
            val act = if (combat.enemyState == FrontierEnemyAiState.TELEGRAPH) {
                FrontierCombatAction.GUARD_DODGE
            } else {
                FrontierCombatAction.STRIKE_FINISHER
            }
            combat = FrontierCombatEngine.performAction(combat, start, act, rng = rng)
            if (combat.outcome == FrontierCombatOutcome.ONGOING) {
                combat = FrontierCombatEngine.tickEnemyAi(combat, dtSec = 0.25f, rng = rng)
            }
            guard++
        }
        val after = if (combat.outcome == FrontierCombatOutcome.VICTORY) {
            FrontierRules.resolveCombatVictory(start, combat)
        } else {
            start.copy(heroAp = 42, unbankedSalvage = 15)
        }
        val store = FrontierPersistenceStore(context)
        store.save(after)

        val reloaded = store.load()
        assertNotNull(reloaded)
        assertEquals(after.baseMapSeed, reloaded!!.baseMapSeed)
        assertEquals(after.heroAp, reloaded.heroAp)
        assertEquals(after.unbankedSalvage, reloaded.unbankedSalvage)
        assertTrue(bridge.syncStatus.value is SyncStatus.Degraded)
    }

    @Test
    fun phase1_2_sameSeedEpochOneVsEpochTwoShiftsSectorUnrestAndModifier() {
        val e1 = EpochGenerator.generateSnapshot(baseMapSeed = 77742L, epochNumber = 1, escalationIndex = 0)
        val e2 = EpochGenerator.generateSnapshot(baseMapSeed = 77742L, epochNumber = 2, escalationIndex = 0)

        assertTrue("Epoch 1 must surface 2-3 written laws", e1.activeLaws.size in 2..3)
        assertTrue("Epoch 2 must surface 2-3 written laws", e2.activeLaws.size in 2..3)
        assertEquals(e1.sectors.map { it.sectorId }, e2.sectors.map { it.sectorId })

        val scarDiffs = e1.sectors.zip(e2.sectors).count { (a, b) -> a.scar != b.scar }
        val unrestDiffs = e1.sectors.zip(e2.sectors).count { (a, b) -> a.factionUnrest != b.factionUnrest }
        val apModDiffs = e1.sectors.zip(e2.sectors).count { (a, b) -> a.apModifier != b.apModifier }
        assertTrue("Expected at least one sector scar shift between Epoch 1 and 2", scarDiffs >= 1)
        assertTrue("Expected at least one unrest delta between Epoch 1 and 2", unrestDiffs >= 1)
        assertTrue("Expected at least one AP/combat modifier delta between Epoch 1 and 2", apModDiffs >= 1)

        // Determinism check: identical inputs produce identical output
        val e2Repeat = EpochGenerator.generateSnapshot(baseMapSeed = 77742L, epochNumber = 2, escalationIndex = 0)
        assertEquals(e2.activeLaws, e2Repeat.activeLaws)
        assertEquals(e2.sectors, e2Repeat.sectors)
    }

    @Test
    fun phase1_3_apTraversalZeroRegenAllFiveVerbsFailSafesAndCombatAi() {
        assertEquals(0, FrontierApTraversal.passiveOutOfCombatApRegen(elapsedSeconds = 600f))
        assertEquals(1.00f, FrontierApTraversal.raceCostMultiplier(HeroRace.HUMAN), 0.0001f)

        var snap = EpochGenerator.generateSnapshot(baseMapSeed = 505L, epochNumber = 1, escalationIndex = 0, heroRace = HeroRace.HUMAN)
        // Exercise all 5 traversal verbs while AP is available
        FrontierTraversalVerb.entries.forEach { verb ->
            val (next, result) = FrontierApTraversal.execute(snap, verb)
            assertTrue("${verb.name} should succeed with sufficient AP", result.succeededFullAction)
            assertEquals(TraversalFailSafe.NONE, result.failSafeTriggered)
            assertTrue(result.apSpent > 0)
            snap = next
        }

        // Drain to 0 AP and verify deterministic fail-safes never soft-lock
        val dry = snap.copy(heroAp = 0, heroHp = 80)
        val (_, climbRes) = FrontierApTraversal.execute(dry, FrontierTraversalVerb.CLIMB)
        assertFalse(climbRes.succeededFullAction)
        assertEquals(TraversalFailSafe.LEDGE_SLIP, climbRes.failSafeTriggered)
        assertEquals("BASE_LEDGE", climbRes.safePositionTag)

        val (_, swimRes) = FrontierApTraversal.execute(dry, FrontierTraversalVerb.SWIM)
        assertEquals(TraversalFailSafe.SHORE_DRIFT, swimRes.failSafeTriggered)
        assertEquals("NEAREST_SHORE", swimRes.safePositionTag)

        val (_, glideRes) = FrontierApTraversal.execute(dry, FrontierTraversalVerb.GLIDE)
        assertEquals(TraversalFailSafe.SAFE_DESCENT, glideRes.failSafeTriggered)
        assertEquals("SOFT_LANDING", glideRes.safePositionTag)

        // Verify 4-state AI + timed-guard AP refund + Leash (start below max AP to observe refund)
        val fresh = EpochGenerator.generateSnapshot(baseMapSeed = 999L, epochNumber = 1, escalationIndex = 0, heroAp = 50)
        var combat = FrontierCombatEngine.startEncounter(fresh)
        assertEquals(FrontierEnemyAiState.PATROL, combat.enemyState)

        // Advance until enemy telegraphs
        var ticks = 0
        while (combat.enemyState != FrontierEnemyAiState.TELEGRAPH && ticks < 15) {
            combat = FrontierCombatEngine.tickEnemyAi(combat, 0.25f)
            ticks++
        }
        assertEquals(FrontierEnemyAiState.TELEGRAPH, combat.enemyState)

        // Timed parry refunds AP and shifts AI to STRIKE_RECOVER
        val apBeforeParry = combat.heroAp
        combat = FrontierCombatEngine.performAction(combat, fresh, FrontierCombatAction.GUARD_DODGE)
        assertEquals(1, combat.perfectParries)
        assertTrue("Timed parry must refund AP", combat.heroAp > apBeforeParry)
        assertEquals(FrontierEnemyAiState.STRIKE_RECOVER, combat.enemyState)

        // Pull back to trigger LEASH, then tick multiple clamped 0.25s frames past 1.1s timer
        combat = FrontierCombatEngine.tickEnemyAi(combat, 0.1f, heroPulledBackMeters = 25f)
        assertEquals(FrontierEnemyAiState.LEASH, combat.enemyState)
        repeat(6) {
            combat = FrontierCombatEngine.tickEnemyAi(combat, 0.25f)
        }
        assertEquals(FrontierCombatOutcome.LEASHED_ESCAPE, combat.outcome)

        // Charter Skill hits enemy and respects AP cost
        val charterState = FrontierCombatEngine.performAction(
            FrontierCombatEngine.startEncounter(fresh),
            fresh,
            FrontierCombatAction.CHARTER_SKILL
        )
        assertTrue(charterState.foeHp < charterState.foeMaxHp)
    }

    @Test
    fun phase2_1_tenDaySimulationVerifiesEventDeduplicationCooldownsAndMutations() {
        var snap = EpochGenerator.generateSnapshot(baseMapSeed = 2027L, epochNumber = 1, escalationIndex = 0)
        val firedIds = mutableListOf<String>()
        val lastFiredDay = mutableMapOf<String, Int>()
        var mutationObserved = false

        repeat(10) {
            val (next, resolution) = FrontierEventDeck.advanceDayAndTrigger(snap)
            assertEquals(snap.heroAp, next.heroAp) // zero passive AP regen on day turn
            if (resolution != null) {
                val prevDay = lastFiredDay[resolution.event.id]
                if (prevDay != null) {
                    val gap = next.day - prevDay
                    assertTrue(
                        "Cooldown violated for ${resolution.event.id}: gap=$gap < ${resolution.event.cooldownDays}",
                        gap >= resolution.event.cooldownDays
                    )
                }
                firedIds += resolution.event.id
                lastFiredDay[resolution.event.id] = next.day
                if (resolution.event.scarMutation != null || resolution.event.unrestDelta != 0) {
                    mutationObserved = true
                }
            }
            snap = next
        }

        assertEquals(11, snap.day)
        assertTrue("Expected dynamic events during 10-day sim", firedIds.size >= 5)
        assertTrue("Expected event variety via deduplication", firedIds.toSet().size >= 4)
        assertTrue("Expected valid sector mutation from event deck", mutationObserved)
        assertTrue(
            "Pressure score should scale with days, camps, and gear",
            FrontierSnapshot.computePressureScore(11, 2, 2) > FrontierSnapshot.computePressureScore(1, 0, 1)
        )
    }

    @Test
    fun phase2_2_contestedDefeatDropsOnlyUnbankedSalvageAndRecoversAtHearth() {
        val start = EpochGenerator.generateSnapshot(
            baseMapSeed = 8888L,
            epochNumber = 2,
            escalationIndex = 1,
            currentSectorId = "rift_bastion",
            bankedSalvage = 120,
            unbankedSalvage = 65,
            heroAp = 28
        )
        val lawsBefore = start.activeLaws
        val combat = FrontierCombatEngine.startEncounter(start).copy(heroHp = 0, outcome = FrontierCombatOutcome.DEFEAT)
        val afterDefeat = FrontierRules.resolveCombatDefeat(start, combat)

        assertEquals("Only unbanked salvage drops", 0, afterDefeat.unbankedSalvage)
        assertEquals("Banked salvage preserved", 120, afterDefeat.bankedSalvage)
        assertEquals(start.baseMapSeed, afterDefeat.baseMapSeed)
        assertEquals(start.epochNumber, afterDefeat.epochNumber)
        assertEquals(lawsBefore, afterDefeat.activeLaws)
        assertTrue(afterDefeat.chronicleScars.any { it.lostUnbankedSalvage == 65 })
        assertTrue("Returned to a hearth outpost", afterDefeat.currentSector.hasHearth)

        val apBeforeHearth = afterDefeat.heroAp
        val afterHearth = FrontierRules.restAtHearth(afterDefeat)
        assertTrue("Hearth recovers AP explicitly", afterHearth.heroAp > apBeforeHearth)
        assertEquals("Hearth keeps banked salvage intact", 120, afterHearth.bankedSalvage)
    }

    @Test
    fun phase2_3_juiceBusDrawableScalerAndMinimalFrontierUiRenderInLiteAndHigh() {
        val bus = FrontierJuiceBus(animationsEnabledProvider = { true })
        bus.emit(FrontierJuiceEvent.TimedParryRefund(16))
        assertEquals(SoundEffectKind.SKILL, bus.state.value.lastSfxDispatched)
        assertEquals(85L, bus.state.value.activeHitstopMs)
        bus.syncGenreForContext(inCombat = true, scar = SectorScar.RIFT_VEINS)
        assertEquals(EventMusicGenre.BATTLE_ROCK, bus.state.value.activeMusicGenre)

        val liteBus = FrontierJuiceBus(animationsEnabledProvider = { false })
        liteBus.emit(FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 12f))
        assertEquals("Lite mode suppresses hitstop", 0L, liteBus.state.value.activeHitstopMs)
        assertEquals("Lite mode suppresses shake", 0f, liteBus.state.value.activeShake, 0.001f)

        assertTrue(
            FrontierDrawableScaler.targetMaxDimensionPx(litePerf) <
                FrontierDrawableScaler.targetMaxDimensionPx(highPerf)
        )
        assertTrue(
            FrontierDrawableScaler.targetCacheByteBudget(litePerf) <
                FrontierDrawableScaler.targetCacheByteBudget(highPerf)
        )
        assertEquals(4, FrontierDrawableScaler.computeInSampleSize(2048, 1024, 512))
        assertNotEquals(
            FrontierDrawableScaler.anchorForSector(SectorScar.RIFT_VEINS, hasHearth = false),
            FrontierDrawableScaler.anchorForSector(SectorScar.CLEAR, hasHearth = true)
        )

        // Compose UI smoke test with forced degraded sync banner (must remain playable!)
        val degradedBridge = FrontierSyncBridge(
            localSource = LocalGuestRpgRepository(context),
            cloudPusher = { Result.failure(IllegalStateException("offline")) },
            authTokenProvider = { null }
        ).apply {
            markDegraded("Missing auth token (test)")
        }

        composeRule.setContent {
            AetherguildTheme {
                FrontierVerticalSliceScreen(
                    perfState = litePerf,
                    juiceBus = liteBus,
                    syncBridgeOverride = degradedBridge,
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_epoch_law_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("frontier_sync_degraded_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("frontier_engage_skirmish_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_combat_arena").assertIsDisplayed()
        composeRule.onNodeWithTag("frontier_combat_strike_finisher").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_combat_leash_button").performScrollTo().assertIsDisplayed()
    }
}
