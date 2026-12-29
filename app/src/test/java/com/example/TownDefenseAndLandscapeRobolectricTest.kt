package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.GraphicsPerformanceState
import com.example.model.ActiveAreaRadarEngine
import com.example.model.AetherCreature
import com.example.model.DefenseTowerKind
import com.example.model.DefenseTowerSlot
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.HeroProfileTokenGuard
import com.example.model.MountAndTravelState
import com.example.model.NationalDefenceStance
import com.example.model.NomadStoryProgress
import com.example.model.PowerfulNpcCommander
import com.example.model.ProceduralSagaEngine
import com.example.model.RadarMarkerKind
import com.example.model.SagaRunProgress
import com.example.model.SurgeIntensityTier
import com.example.model.TownDefenseCatalog
import com.example.model.TownDefenseState
import com.example.model.TownDefenseStore
import com.example.model.WallTier
import com.example.ui.auth.GameTitleScreen
import com.example.ui.auth.HeroCreationScreen
import com.example.model.GameWorldCatalog
import com.example.model.GuildRank
import com.example.model.TownDayPhase
import com.example.ui.screens.ActionCombatOverlay
import com.example.ui.screens.ActionRpgWorldStage
import com.example.ui.screens.BastionDefenseTab
import com.example.ui.screens.MechanicsTutorialCatalog
import com.example.ui.screens.TownBastionDefenseDialog
import com.example.ui.screens.TownSurgeDefenseBattleDialog
import com.example.ui.theme.AetherguildTheme
import com.example.ui.viewmodel.ActiveCombatSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h400dp-land")
class TownDefenseAndLandscapeRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun freshContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun wallUpgradesTowersGuardsAndDiscountsWorkWithoutDeadEnds() {
        val ctx = freshContext()
        val store = TownDefenseStore(ctx, "defense_unit_${System.nanoTime()}")

        // Initial Timber Palisade Lv.1
        val initial = store.state.value
        assertEquals(1, initial.wallLevel)
        assertEquals(WallTier.TIMBER_PALISADE.maxHp, initial.wallCurrentHp)
        assertEquals(1, initial.builtTowerCount())

        // National Defence Enlistment grants 15% Wall & Tower gold discount
        val independentPrice = TownDefenseCatalog.adjustedGoldCost(140L, NationalDefenceStance.INDEPENDENT_DECLINED)
        val enlistedPrice = TownDefenseCatalog.adjustedGoldCost(140L, NationalDefenceStance.NATIONAL_DEFENCE)
        assertEquals(140L, independentPrice)
        assertTrue("Enlisted cost ($enlistedPrice) should be discounted below $independentPrice", enlistedPrice < independentPrice)

        // Upgrade wall Lv.1 -> Lv.5
        var upgraded = store.upgradeWall()
        assertEquals(2, upgraded.wallLevel)
        upgraded = store.upgradeWall()
        upgraded = store.upgradeWall()
        upgraded = store.upgradeWall()
        assertEquals(5, upgraded.wallLevel)
        assertEquals(WallTier.STARLIGHT_CITADEL, upgraded.wallTierEnum())
        assertEquals(WallTier.STARLIGHT_CITADEL.maxHp, upgraded.wallCurrentHp)

        // Build & refit all 4 towers
        DefenseTowerSlot.entries.forEach { slot ->
            store.buildOrUpgradeTower(slot)
        }
        assertEquals(4, store.state.value.builtTowerCount())
        val refitted = store.changeTowerKind(DefenseTowerSlot.NORTH_GATE, DefenseTowerKind.SUNFLARE_BEACON)
        assertEquals(DefenseTowerKind.SUNFLARE_BEACON, refitted.towerFor(DefenseTowerSlot.NORTH_GATE).kind)
        assertTrue(refitted.totalWallRegenPerWaveTick() > 0)

        // Guard training levels up cleanly
        val (trainedState, leveledUp) = store.addGuardTrainingXp(150L)
        assertTrue(leveledUp)
        assertTrue(trainedState.guardLevel >= 2)

        // Surge escalation triggers at 75%+ and defeat raises emergency barricade (zero dead end)
        val surged = store.escalateRiftPressure(delta = 65, heroLevel = 5)
        assertTrue(surged.riftPressure >= 75)
        assertTrue(surged.surgeActive)

        val afterDefeat = store.recordSurgeOutcome(
            tier = SurgeIntensityTier.HORDE_ASSAULT,
            victory = false,
            wallHpRemaining = 0
        )
        assertFalse(afterDefeat.surgeActive)
        assertTrue("Emergency barricade must keep Wall HP > 0 to prevent dead ends", afterDefeat.wallCurrentHp >= 45)
    }

    @Test
    fun nationalDefenceChoiceAssignsPowerfulNpcsAndResolvesRescueQuests() {
        val ctx = freshContext()
        val store = TownDefenseStore(ctx, "nd_npc_${System.nanoTime()}")

        // Enlist in National Defence -> Captain Thorne drills low-pressure watch, Valerius Vance commands high pressure
        val enlisted = store.setNationalDefenceStance(NationalDefenceStance.NATIONAL_DEFENCE, heroLevel = 4)
        assertEquals(NationalDefenceStance.NATIONAL_DEFENCE, enlisted.nationalDefenceStance)
        assertEquals(PowerfulNpcCommander.ALDWIN_THORNE, enlisted.assignedCommander)
        assertTrue(enlisted.openRescueCount() >= 2)

        // Decline National Defence -> Archmage Seraphina Vane takes independent charge when Wall Lv <= 2!
        val declined = store.setNationalDefenceStance(NationalDefenceStance.INDEPENDENT_DECLINED, heroLevel = 4)
        assertEquals(NationalDefenceStance.INDEPENDENT_DECLINED, declined.nationalDefenceStance)
        assertEquals(PowerfulNpcCommander.SERAPHINA_VANE, declined.assignedCommander)

        // When walls are fortified (Lv >= 3) & pressure calm, Ranger Lyris takes independent charge
        val (scoutCmd, _) = TownDefenseCatalog.fallbackCommanderFor(
            stance = NationalDefenceStance.INDEPENDENT_DECLINED,
            riftPressure = 30,
            wallLevel = 4
        )
        assertEquals(PowerfulNpcCommander.LYRIS_SILVERWIND, scoutCmd)

        // Autonomous Surge Delegation resolves active surge without player deadlocking
        store.escalateRiftPressure(delta = 70, heroLevel = 4)
        assertTrue(store.state.value.surgeActive)
        val delegated = store.delegateSurgeToPowerfulNpc(SurgeIntensityTier.HORDE_ASSAULT)
        assertFalse(delegated.surgeActive)
        assertEquals(1, delegated.surgesRepelled)

        // Dispatch NPC wing on first Rescue Quest and verify completion + auto-replenish
        val firstRescue = delegated.activeRescueQuests.first { !it.completed }
        val (afterRescue, resolved) = store.resolveRescueQuest(firstRescue.id, resolvedByNpcAutonomy = true, heroLevel = 4)
        assertNotNull(resolved)
        assertEquals(1, afterRescue.rescuesCompletedCount)
        assertTrue(afterRescue.activeRescueQuests.any { it.id == firstRescue.id && it.completed && it.resolvedByNpcAutonomy })
    }

    @Test
    fun heroProfileTokenGuardPreservesIdentityAndSkillTokensPast160() {
        val coreTokens = listOf(
            "ab_start",
            "id_race_drakkin",
            "id_gender_female",
            "id_seed_aurora7",
            "acad_house_lyceum",
            "acad_graduated",
            "guild_member_active",
            "init_stage_4",
            "init_affinity_steady",
            "drop_skill_ab_crimson_vow",
            "beast_skill_cinder_roar",
            "upg_breaker_titan",
            "asc_cls_astral_valkyrie"
        )
        val fillerNodes = (1..240).map { "filler_node_$it" }
        val merged = HeroProfileTokenGuard.mergeTokens(fillerNodes, coreTokens)

        coreTokens.forEach { expected ->
            assertTrue("Missing protected token: $expected", merged.contains(expected))
        }
        assertTrue("Merged tokens (${merged.size}) should exceed old 160 cap safely", merged.size > 160)
    }

    @Test
    fun activeAreaRadarSurfacesCommanderSurgeAndRescueWithoutFutureActSpoilers() {
        val hero = HeroProfile(userId = "radar_def_1", heroName = "Kael", level = 6L)
        val defenseState = TownDefenseState(
            wallLevel = 2,
            wallCurrentHp = 180,
            riftPressure = 82,
            surgeActive = true,
            pendingSurgeTier = 2,
            nationalDefenceStance = NationalDefenceStance.INDEPENDENT_DECLINED,
            assignedCommander = PowerfulNpcCommander.SERAPHINA_VANE
        )
        val saga = ProceduralSagaEngine.generate("radar_def_1", "Kael", 1)
        val snapshot = ActiveAreaRadarEngine.buildSnapshot(
            hero = hero,
            currentTabName = "TOWN",
            storyProgress = NomadStoryProgress(),
            activeSaga = saga,
            sagaProgress = SagaRunProgress(),
            mountState = MountAndTravelState(currentMapNodeId = "oakhaven"),
            activeQuests = emptyList(),
            activeDungeon = null,
            townDefenseState = defenseState
        )

        assertTrue(snapshot.visibleMarkers.any { it.id.startsWith("npc_commander_") && it.label.contains("Seraphina") })
        assertTrue(snapshot.visibleMarkers.any { it.id == "surge_front_oakhaven" && it.kind == RadarMarkerKind.MONSTER })
        assertTrue(snapshot.visibleMarkers.any { it.id.startsWith("rescue_") && it.kind == RadarMarkerKind.QUEST_OBJECTIVE })
        // Zero spoilers: Act 2 / Act 3 towns remain veiled as Unknown Fog
        assertTrue(snapshot.visibleMarkers.any { it.kind == RadarMarkerKind.UNKNOWN_AREA })
        assertFalse(snapshot.visibleMarkers.any { it.label.contains("Cinderwatch") || it.label.contains("Lord Julian") })
    }

    @Test
    fun mechanicsTutorialIncludesBastionDefenseChapter() {
        val bastionChapter = MechanicsTutorialCatalog.chapters.firstOrNull { it.id == "tut_town_bastion_defense" }
        assertNotNull("Expected Chapter 11 tut_town_bastion_defense", bastionChapter)
        assertTrue(bastionChapter!!.keySteps.size >= 3)
        assertTrue(bastionChapter.title.contains("Town Defense"))
    }

    @Test
    fun gameTitleScreenRendersInLandscapeWithContinueNewGameAndOptions() {
        val savedHero = HeroProfile(
            userId = "title_land",
            heroName = "Aria",
            heroClass = HeroClass.CHRONOMANCER.name,
            level = 7L,
            gold = 240L
        )
        composeRule.setContent {
            AetherguildTheme {
                GameTitleScreen(
                    savedHero = savedHero,
                    currentSagaLabel = "Shattered Crown • Oakhaven",
                    isGuest = true,
                    accountDisplayName = "Aria",
                    checkingCloudAuth = false,
                    perfState = GraphicsPerformanceState(),
                    musicMuted = false,
                    sfxMuted = false,
                    voiceMuted = false,
                    onContinueGame = {},
                    onNewGame = {},
                    onSelectGraphicsMode = {},
                    onSelectOrientationMode = {},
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

        composeRule.onNodeWithTag("game_title_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("title_continue_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("title_new_game_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("title_options_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun heroCreationScreenRendersTwoColumnLandscapeStudio() {
        composeRule.setContent {
            AetherguildTheme {
                HeroCreationScreen(
                    isBusy = false,
                    statusMessage = null,
                    errorMessage = null,
                    suggestedName = "Rowan",
                    isGuest = true,
                    lowGraphicsMode = true,
                    onBackToTitle = {},
                    onGoogleSignIn = null,
                    onCreateHero = { _, _, _, _, _, _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("hero_creation_studio").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_tab_destiny").performClick()
        composeRule.onNodeWithTag("hero_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("studio_tab_ready").performClick()
        composeRule.onNodeWithTag("create_hero_button").assertIsDisplayed()
    }

    @Test
    fun townBastionDialogSwitchesTabsAndNationalDefenceStanceInLandscape() {
        val hero = HeroProfile(userId = "bastion_ui", heroName = "Elena", level = 5L, gold = 500L)
        var lastStance = NationalDefenceStance.UNDECIDED

        composeRule.setContent {
            AetherguildTheme {
                TownBastionDefenseDialog(
                    hero = hero,
                    defenseState = TownDefenseState(riftPressure = 80, surgeActive = true),
                    initialTab = BastionDefenseTab.OVERVIEW,
                    onDismiss = {},
                    onUpgradeWall = {},
                    onRepairWall = {},
                    onUpgradeTower = {},
                    onChangeTowerKind = { _, _ -> },
                    onSelectFormation = {},
                    onTrainGuards = {},
                    onSparCaptainThorne = {},
                    onSelectNationalDefenceStance = { lastStance = it },
                    onRefreshAiCommand = {},
                    onDelegateSurgeToNpc = {},
                    onLeadRescueQuest = {},
                    onDispatchNpcRescue = {},
                    onStartWaveDefense = {},
                    onStartOverlordDuel = {},
                    onMarkTutorialDone = {}
                )
            }
        }

        composeRule.onNodeWithTag("town_bastion_defense_dialog").assertIsDisplayed()

        // Open Walls & Towers tab
        composeRule.onNodeWithTag("bastion_tab_walls_towers").performClick()
        composeRule.onNodeWithTag("upgrade_wall_button").performScrollTo().assertIsDisplayed()

        // Open Command & Rescues tab and decline National Defence
        composeRule.onNodeWithTag("bastion_tab_command_rescue").performClick()
        composeRule.onNodeWithTag("stance_decline_national_defence").performScrollTo().performClick()
        assertEquals(NationalDefenceStance.INDEPENDENT_DECLINED, lastStance)
        composeRule.onNodeWithTag("delegate_surge_to_npc_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun surgeWaveDefenseBattleDialogRendersCanvasAndActionControlsInLandscape() {
        val hero = HeroProfile(userId = "surge_battle_ui", heroName = "Elena", level = 5L, gold = 300L)
        composeRule.setContent {
            AetherguildTheme {
                TownSurgeDefenseBattleDialog(
                    hero = hero,
                    defenseState = TownDefenseState(wallLevel = 2, wallCurrentHp = 220),
                    surgeTier = SurgeIntensityTier.HORDE_ASSAULT,
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    onSelectFormation = {},
                    onPlaySfx = {},
                    onCompleteSurge = { _, _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("surge_lane_chip_0").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("surge_hero_strike_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("surge_cannon_overdrive_button").assertIsDisplayed()
    }

    @Test
    fun actionCombatOverlayRendersDualPaneLandscapeBattleControls() {
        val hero = HeroProfile(
            userId = "combat_land",
            heroName = "Kael",
            heroClass = HeroClass.AETHERBLADE.name,
            level = 4L,
            unlockedNodeIds = listOf("ab_start")
        )
        val companion = AetherCreature(id = "c1", customName = "Spark", element = "EMBER")
        val session = ActiveCombatSession.TownBrawl(
            questId = "surge_alpha_boss_1",
            foeName = "Rift Vanguard Alpha",
            foeTitle = "Surge Boss",
            foeMaxHp = 180,
            foeAtk = 18,
            foeDef = 6,
            foeSpeed = 12f,
            tacticsHint = "Break the Surge Alpha with timed guards and heavy skills.",
            isStoryBoss = true
        )

        composeRule.setContent {
            AetherguildTheme {
                ActionCombatOverlay(
                    session = session,
                    hero = hero,
                    activeCreature = companion,
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    onCancelRetreat = {},
                    onCombatFinished = { _, _, _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("battle_cmd_attack").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("battle_cmd_guard").assertIsDisplayed()
        composeRule.onNodeWithTag("battle_cmd_skills").assertIsDisplayed()
        composeRule.onNodeWithText("Kael Lv.4").assertIsDisplayed()
    }

    @Test
    fun actionRpgWalkableWorldRendersWithMovementMountAndNpcInteractions() {
        val hero = HeroProfile(
            userId = "arpg_hero_1",
            heroName = "Valen",
            heroClass = HeroClass.AETHERBLADE.name,
            level = 5L,
            gold = 350L,
            ap = 120L
        )
        val companion = AetherCreature(id = "comp_spark", customName = "Spark", element = "EMBER")
        val townInfo = GameWorldCatalog.townTiers.first()
        var openedBastion = false
        var openedWorldMap = false
        var switchedCodex = false

        composeRule.setContent {
            AetherguildTheme {
                ActionRpgWorldStage(
                    hero = hero,
                    villagers = emptyList(),
                    activeCreature = companion,
                    townDefenseState = TownDefenseState(wallLevel = 2, wallCurrentHp = 180),
                    dayPhase = TownDayPhase.AFTERNOON,
                    effectiveTier = 1,
                    townInfo = townInfo,
                    townActions = emptyList(),
                    activeQuests = emptyList(),
                    pendingGuildSummons = emptyList(),
                    isGuildUnlocked = true,
                    isGuildMember = true,
                    guildRank = GuildRank.INITIATE,
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    onOpenBastion = { openedBastion = true },
                    onOpenWorldMap = { openedWorldMap = true },
                    onOpenGuild = {},
                    onAdvanceDayPhase = {},
                    onOpenDungeon = {},
                    onOpenArtisanShop = {},
                    onOpenWatchMaster = {},
                    onOpenVillager = {},
                    onOpenTrilogy = {},
                    onOpenTutorial = {},
                    onOpenStory = {},
                    onLaunchSurge = {},
                    onStartBeginnerCombat = {},
                    onStartQuestCombat = {},
                    onRestAtLodgings = {},
                    onPlaySfx = {},
                    onSwitchToDirectoryCodex = { switchedCodex = true }
                )
            }
        }

        // 1. World canvas & stage presence
        composeRule.onNodeWithTag("action_rpg_world_stage").assertIsDisplayed()

        // 2. Interactive action controls: Mount toggle, Sprint button & Primary Action
        composeRule.onNodeWithTag("action_mount_toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("action_sprint_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("action_bar_primary_action").assertIsDisplayed().performClick()

        // 3. Switch to Codex button
        composeRule.onNodeWithTag("switch_to_directory_codex").assertIsDisplayed().performClick()
        assertTrue("Switch to Directory Codex callback should be invoked", switchedCodex)

        // 4. Tactical Drawer toggle
        composeRule.onNodeWithTag("action_toggle_tactical_drawer").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("action_open_bastion_overview").assertIsDisplayed().performClick()
        assertTrue("Bastion overview callback should be triggered", openedBastion)
    }
}
