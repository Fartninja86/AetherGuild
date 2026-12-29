package com.example

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.ActiveAreaRadarEngine
import com.example.model.HeroProfile
import com.example.model.MountAndTravelStore
import com.example.model.MountAndWorldMapCatalog
import com.example.model.MountCategory
import com.example.model.MountGearSlot
import com.example.model.MountProficiencyRank
import com.example.model.MountUpgradeKind
import com.example.model.MysteryDungeonGenerator
import com.example.model.NomadStoryCatalog
import com.example.model.NomadStoryStore
import com.example.model.ProceduralSagaEngine
import com.example.model.RadarMarkerKind
import com.example.model.SagaRunProgress
import com.example.model.StoryTownId
import com.example.ui.auth.HeroCreationScreen
import com.example.ui.components.ActiveAreaRadarDialog
import com.example.ui.components.ActiveCornerMinimapHud
import com.example.ui.screens.MechanicsTutorialCatalog
import com.example.ui.screens.MountRaceLaunchConfig
import com.example.ui.screens.MountRaceMiniGameDialog
import com.example.ui.screens.WorldHubTab
import com.example.ui.screens.WorldMapAndMountsDialog
import com.example.ui.theme.AetherguildTheme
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
@Config(sdk = [36])
class MountAndClassesRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun freshContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun worldMapFastTravelAndMountProgressionWorkEndToEnd() {
        val ctx = freshContext()
        val uid = "mount_test_${System.nanoTime()}"
        val mountStore = MountAndTravelStore(ctx, uid)
        val storyStore = NomadStoryStore(ctx, uid)

        // 1. Validate catalog coverage: Animals, Monsters, Vehicles, Spirits + 3 Cups + 3 Events + 3 Gear Slots
        assertTrue(MountCategory.entries.all { cat -> MountAndWorldMapCatalog.mounts.any { it.category == cat } })
        assertTrue(MountGearSlot.entries.all { slot -> MountAndWorldMapCatalog.mountGear.any { it.slot == slot } })
        assertEquals(3, MountAndWorldMapCatalog.skillCups.size)
        assertEquals(3, MountAndWorldMapCatalog.racingEvents.size)
        assertEquals(5, MountAndWorldMapCatalog.mapNodes.size)

        // 2. Cinderwatch & Aurelia locked until storyline chapters unlock them
        val cinderNode = MountAndWorldMapCatalog.nodeById("cinderwatch")
        val aureliaNode = MountAndWorldMapCatalog.nodeById("aurelia_capital")
        val timberwind = MountAndWorldMapCatalog.nodeById("timberwind_crossroads")
        val moonbrook = MountAndWorldMapCatalog.nodeById("moonbrook_stables")

        assertTrue(mountStore.state.value.isNodeUnlocked(timberwind, storyStore.state.value))
        assertTrue(mountStore.state.value.isNodeUnlocked(moonbrook, storyStore.state.value))
        assertFalse(mountStore.state.value.isNodeUnlocked(cinderNode, storyStore.state.value))
        assertFalse(mountStore.state.value.isNodeUnlocked(aureliaNode, storyStore.state.value))

        // 3. Fast Travel between open towns & verify Mount XP, Leveling & Proficiency gains
        val afterTimber = mountStore.recordFastTravel(timberwind)
        assertEquals("timberwind_crossroads", afterTimber.currentMapNodeId)
        assertTrue(afterTimber.visitedNodeIds.contains("timberwind_crossroads"))
        assertEquals(1, afterTimber.usesCountMap["oakhaven_steed"])

        mountStore.recordFastTravel(moonbrook)
        val statsBeforeRace = mountStore.state.value.activeMountStats()
        assertTrue("Steed XP should advance after fast travel", statsBeforeRace.level >= 2 || statsBeforeRace.currentLevelXp > 0L)

        // 4. Advance Storyline Ch.1..Ch.3 -> Cinderwatch unlocks for Fast Travel!
        NomadStoryCatalog.chapters.take(3).forEach { ch ->
            storyStore.markChapterComplete(ch, ch.choices.firstOrNull()?.id)
        }
        assertTrue(mountStore.state.value.isNodeUnlocked(cinderNode, storyStore.state.value))
        mountStore.syncCurrentTown(StoryTownId.CINDERWATCH)
        assertEquals("cinderwatch", mountStore.state.value.currentMapNodeId)

        // 5. Unlock & equip Vehicle + Monster + Tune-ups + Gear + Win NPC Race Cup
        mountStore.unlockAndEquipMount("aether_walker")
        assertEquals("aether_walker", mountStore.state.value.equippedMountId)
        val tunedLvl = mountStore.applyMountUpgrade("aether_walker", MountUpgradeKind.STRIDE_ENGINE)
        assertEquals(1, tunedLvl)

        val jetShoes = MountAndWorldMapCatalog.gearById("gear_shoes_aetherjet")!!
        mountStore.acquireAndEquipGear(jetShoes)
        assertEquals("gear_shoes_aetherjet", mountStore.state.value.equippedGear[MountGearSlot.HOOVES_THRUSTERS])

        val cup = MountAndWorldMapCatalog.skillCups.first()
        val afterCup = mountStore.recordRaceOutcome(
            raceId = cup.id,
            isCup = true,
            placement = 1,
            elapsedMs = 18400L,
            gainedMountXp = 180L,
            gainedProfXp = 180L,
            unlockedGearId = cup.bonusGearUnlockId
        )
        assertTrue(afterCup.wonCupIds.contains(cup.id))
        assertEquals(18400L, afterCup.bestRaceMs[cup.id])
        assertTrue(afterCup.ownedGearIds.contains(cup.bonusGearUnlockId))
        val aceStats = afterCup.activeMountStats()
        assertTrue("Proficiency rank should climb from NOVICE", aceStats.profRank.ordinal >= MountProficiencyRank.VETERAN.ordinal)
        assertTrue("Level should rise after cup XP", aceStats.level >= 4)

        // 6. Reload persistence & test resetForNewGame
        val reloaded = MountAndTravelStore(ctx, uid)
        assertEquals("aether_walker", reloaded.state.value.equippedMountId)
        assertTrue(reloaded.state.value.wonCupIds.contains(cup.id))

        val reset = reloaded.resetForNewGame()
        assertEquals("oakhaven", reset.currentMapNodeId)
        assertEquals("oakhaven_steed", reset.equippedMountId)
        assertTrue(reset.wonCupIds.isEmpty())
    }

    @Test
    fun tutorialHandbookIncludesWorldMapAndMountRacingChapters() {
        val ids = MechanicsTutorialCatalog.chapters.map { it.id }.toSet()
        assertTrue(ids.contains("tut_world_fast_travel"))
        assertTrue(ids.contains("tut_mounts_racing"))
        val worldCh = MechanicsTutorialCatalog.chapters.first { it.id == "tut_world_fast_travel" }
        val mountCh = MechanicsTutorialCatalog.chapters.first { it.id == "tut_mounts_racing" }
        assertTrue(worldCh.keySteps.size >= 3)
        assertTrue(mountCh.keySteps.size >= 3)
    }

    @Test
    fun classStudioUiShowsRoleDifficultyFiltersAndSkillPreviewInLiteMode() {
        composeRule.setContent {
            AetherguildTheme {
                HeroCreationScreen(
                    isBusy = false,
                    statusMessage = null,
                    errorMessage = null,
                    suggestedName = "Lyra",
                    isGuest = true,
                    lowGraphicsMode = true,
                    onBackToTitle = null,
                    onGoogleSignIn = null,
                    onCreateHero = { _, _, _, _, _, _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("studio_tab_class").performClick()
        composeRule.onNodeWithTag("class_skill_preview_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("class_skill_preview_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Lite Static Preview").assertIsDisplayed()

        // Switch skill preview option and filter by Ranged + Hard difficulty
        composeRule.onNodeWithTag("skill_preview_option_1").performScrollTo().performClick()
        composeRule.onNodeWithTag("role_filter_ranged").performScrollTo().performClick()
        composeRule.onNodeWithTag("difficulty_filter_hard").performScrollTo().performClick()
        composeRule.onNodeWithTag("class_card_spellgunner").performScrollTo().performClick()
        composeRule.onNodeWithText("Spellgunner • Twin Spell-Revolvers").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun worldMapDialogTutorialFastTravelStablesAndNpcRaceWorkInComposeUi() {
        val ctx = freshContext()
        val uid = "ui_mount_${System.nanoTime()}"
        val mountStore = MountAndTravelStore(ctx, uid)
        val storyStore = NomadStoryStore(ctx, uid)
        val hero = HeroProfile(userId = uid, heroName = "Rowan", gold = 2500L)

        var activeRaceConfig by mutableStateOf<MountRaceLaunchConfig?>(null)
        var completedTutorial by mutableStateOf(false)

        composeRule.setContent {
            val mountState by mountStore.state.collectAsState()
            val storyProgress by storyStore.state.collectAsState()
            AetherguildTheme {
                WorldMapAndMountsDialog(
                    hero = hero,
                    mountState = mountState,
                    storyProgress = storyProgress,
                    initialTab = WorldHubTab.WORLD_MAP,
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    onDismiss = {},
                    onFastTravel = { node -> mountStore.recordFastTravel(node) },
                    onSelectOrUnlockMount = { mount -> mountStore.unlockAndEquipMount(mount.id) },
                    onUpgradeMountStat = { mid, kind -> mountStore.applyMountUpgrade(mid, kind) },
                    onBuyOrEquipGear = { gear -> mountStore.acquireAndEquipGear(gear) },
                    onLaunchCup = { cup ->
                        activeRaceConfig = MountRaceLaunchConfig(
                            raceId = cup.id,
                            title = cup.name,
                            subtitle = cup.rankLabel,
                            isCup = true,
                            themeHex = cup.trackThemeHex,
                            distanceMeters = cup.distanceMeters,
                            hazardDensity = 0.3f,
                            boostDensity = 0.4f,
                            rewardGold = cup.rewardGoldFirst,
                            rewardAp = cup.rewardApFirst,
                            rewardMountXp = cup.rewardMountXp,
                            rewardProfXp = cup.rewardProfXp,
                            bonusGearId = cup.bonusGearUnlockId,
                            rivals = cup.rivals
                        )
                    },
                    onLaunchEvent = {},
                    onMarkTutorialDone = {
                        completedTutorial = true
                        mountStore.markTutorialCompleted()
                    }
                )

                activeRaceConfig?.let { cfg ->
                    MountRaceMiniGameDialog(
                        config = cfg,
                        mountStats = mountState.activeMountStats(),
                        animationsEnabled = false,
                        lowGraphicsMode = true,
                        onDismiss = { activeRaceConfig = null },
                        onRaceFinished = { _, _ -> }
                    )
                }
            }
        }

        // Verify guided tutorial card & complete all 5 steps
        composeRule.onNodeWithTag("mount_world_tutorial_card").performScrollTo().assertIsDisplayed()
        repeat(5) {
            composeRule.onNodeWithTag("mount_tutorial_next_button").performScrollTo().performClick()
        }
        assertTrue(completedTutorial)

        // Go back to World Map & confirm unvisited Timberwind is blocked from fast travel
        composeRule.onNodeWithTag("world_hub_tab_world_map").performScrollTo().performClick()
        composeRule.onNodeWithTag("world_map_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("world_map_node_timberwind_crossroads").performScrollTo().performClick()
        composeRule.onNodeWithTag("fast_travel_confirm_button").performScrollTo().assertIsNotEnabled()
        assertEquals("oakhaven", mountStore.state.value.currentMapNodeId)

        // Once discovered on foot, fast travel to Timberwind succeeds
        val timberwind = MountAndWorldMapCatalog.mapNodes.first { it.id == "timberwind_crossroads" }
        val oakhaven = MountAndWorldMapCatalog.mapNodes.first { it.id == "oakhaven" }
        mountStore.markVisited(timberwind)
        mountStore.markVisited(oakhaven)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("world_map_node_timberwind_crossroads").performScrollTo().performClick()
        composeRule.onNodeWithTag("fast_travel_confirm_button").performScrollTo().assertIsEnabled().performClick()
        assertEquals("timberwind_crossroads", mountStore.state.value.currentMapNodeId)

        // Switch to Stables, filter Vehicle & equip Chocowalker Mk.II
        composeRule.onNodeWithTag("world_hub_tab_stables").performScrollTo().performClick()
        composeRule.onNodeWithTag("mount_filter_vehicle").performScrollTo().performClick()
        composeRule.onNodeWithTag("mount_action_aether_walker").performScrollTo().performClick()
        assertEquals("aether_walker", mountStore.state.value.equippedMountId)

        // Switch to Gear & Tune, apply Stride Engine upgrade
        composeRule.onNodeWithTag("world_hub_tab_gear_tune").performScrollTo().performClick()
        composeRule.onNodeWithTag("mount_upgrade_stride_engine").performScrollTo().performClick()
        assertEquals(1, mountStore.state.value.upgradesMap["aether_walker"]?.get(MountUpgradeKind.STRIDE_ENGINE))

        // Switch to Race Cups, launch Oakhaven Meadow Cup, verify race dialog & controls
        composeRule.onNodeWithTag("world_hub_tab_race_cups").performScrollTo().performClick()
        composeRule.onNodeWithTag("launch_race_cup_oakhaven_meadow").performScrollTo().performClick()
        assertNotNull(activeRaceConfig)

        composeRule.onNodeWithTag("mount_race_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("start_mount_race_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("race_lane_up").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("race_turbo_boost").performScrollTo().assertIsDisplayed().performClick()
    }

    @Test
    fun activeAreaRadarRespectsHeroLevelAndConcealsUnmetActObjectives() {
        val ctx = freshContext()
        val uid = "radar_test_${System.nanoTime()}"
        val mountStore = MountAndTravelStore(ctx, uid)
        val storyStore = NomadStoryStore(ctx, uid)
        val saga = ProceduralSagaEngine.generate(uid, "Rowan", 1)
        val sagaProgress = SagaRunProgress()

        // 1. Lv.1 hero: sees basic herbs/monsters/NPCs/current Ch.1 only — hides Lv.3+ herbs, Lv.5+ elites, Lv.8+ hidden areas & future chapters
        val lv1Hero = HeroProfile(userId = uid, heroName = "Rowan", level = 1L)
        val snapLv1 = ActiveAreaRadarEngine.buildSnapshot(
            hero = lv1Hero,
            currentTabName = "TOWN",
            storyProgress = storyStore.state.value,
            activeSaga = saga,
            sagaProgress = sagaProgress,
            mountState = mountStore.state.value,
            activeQuests = emptyList(),
            activeDungeon = null
        )
        val idsLv1 = snapLv1.visibleMarkers.map { it.id }.toSet()
        assertTrue(idsLv1.contains("herb_dew"))
        assertTrue(idsLv1.contains("mon_slime"))
        assertTrue(idsLv1.contains("npc_elara"))
        assertTrue(idsLv1.contains("obj_story_story_ch_1"))
        assertTrue(idsLv1.contains("unk_future_acts"))
        assertFalse(idsLv1.contains("herb_star_moss"))
        assertFalse(idsLv1.contains("mon_alpha_golem"))
        assertFalse(idsLv1.contains("hid_oak_vault"))
        assertFalse(idsLv1.any { it.contains("story_ch_2") || it.contains("story_ch_4") })
        assertTrue("Future unmet chapter objectives must remain concealed", snapLv1.concealedUnmetObjectivesCount >= 8)

        // 2. Lv.3 hero reveals arcane herbs; Lv.5 reveals elite monsters; Lv.8 reveals hidden areas
        val snapLv3 = ActiveAreaRadarEngine.buildSnapshot(lv1Hero.copy(level = 3L), "TOWN", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), null)
        assertTrue(snapLv3.visibleMarkers.any { it.id == "herb_star_moss" })
        assertFalse(snapLv3.visibleMarkers.any { it.id == "mon_alpha_golem" })

        val snapLv5 = ActiveAreaRadarEngine.buildSnapshot(lv1Hero.copy(level = 5L), "TOWN", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), null)
        assertTrue(snapLv5.visibleMarkers.any { it.id == "mon_alpha_golem" })
        assertFalse(snapLv5.visibleMarkers.any { it.id == "hid_oak_vault" })

        val snapLv8 = ActiveAreaRadarEngine.buildSnapshot(lv1Hero.copy(level = 8L), "TOWN", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), null)
        assertTrue(snapLv8.visibleMarkers.any { it.id == "hid_oak_vault" && it.kind == RadarMarkerKind.HIDDEN_AREA })

        // 3. Completing Act I (Ch.1..3) unlocks Act II Cinderwatch & reveals Ch.4 objective while Act III stays concealed
        NomadStoryCatalog.chapters.take(3).forEach { ch ->
            storyStore.markChapterComplete(ch, ch.choices.firstOrNull()?.id)
        }
        mountStore.syncCurrentTown(StoryTownId.CINDERWATCH)
        val snapAct2 = ActiveAreaRadarEngine.buildSnapshot(lv1Hero.copy(level = 8L), "TOWN", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), null)
        assertEquals("Cinderwatch Port", snapAct2.areaTitle)
        assertTrue(snapAct2.visibleMarkers.any { it.id == "obj_story_story_ch_4" })
        assertFalse(snapAct2.visibleMarkers.any { it.id.contains("story_ch_7") })

        // 4. Inside active dungeon: unvisited rooms are Unknown Fog unless Lv.8 Hidden Resonance pings Treasure
        val dungeon = MysteryDungeonGenerator.generateRun(floorNumber = 1, seed = 42L)
        val snapDungLv1 = ActiveAreaRadarEngine.buildSnapshot(lv1Hero, "DUNGEON", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), dungeon)
        assertTrue(snapDungLv1.visibleMarkers.any { it.kind == RadarMarkerKind.UNKNOWN_AREA })

        val dungeonWithClues = dungeon.copy(collectedClues = listOf("clue_1", "clue_2"))
        val snapDungClues = ActiveAreaRadarEngine.buildSnapshot(lv1Hero.copy(level = 8L), "DUNGEON", storyStore.state.value, saga, sagaProgress, mountStore.state.value, emptyList(), dungeonWithClues)
        assertTrue(snapDungClues.visibleMarkers.any { it.kind == RadarMarkerKind.HIDDEN_AREA || it.kind == RadarMarkerKind.QUEST_OBJECTIVE })
    }

    @Test
    fun cornerMinimapHudExpandsInspectorFiltersMarkersAndCollapsesCleanly() {
        val ctx = freshContext()
        val uid = "radar_ui_${System.nanoTime()}"
        val mountStore = MountAndTravelStore(ctx, uid)
        val storyStore = NomadStoryStore(ctx, uid)
        val saga = ProceduralSagaEngine.generate(uid, "Lyra", 1)
        val snapshot = ActiveAreaRadarEngine.buildSnapshot(
            hero = HeroProfile(userId = uid, heroName = "Lyra", level = 8L),
            currentTabName = "TOWN",
            storyProgress = storyStore.state.value,
            activeSaga = saga,
            sagaProgress = SagaRunProgress(),
            mountState = mountStore.state.value,
            activeQuests = emptyList(),
            activeDungeon = null
        )

        var collapsed by mutableStateOf(false)
        var showInspector by mutableStateOf(false)

        composeRule.setContent {
            AetherguildTheme {
                ActiveCornerMinimapHud(
                    snapshot = snapshot,
                    animationsEnabled = false,
                    lowGraphicsMode = true,
                    collapsed = collapsed,
                    onToggleCollapse = { collapsed = !collapsed },
                    onOpenInspector = { showInspector = true }
                )
                if (showInspector) {
                    ActiveAreaRadarDialog(
                        snapshot = snapshot,
                        animationsEnabled = false,
                        lowGraphicsMode = true,
                        onDismiss = { showInspector = false }
                    )
                }
            }
        }

        // Corner minimap renders, opens inspector, filters Monsters, closes, and collapses into 48dp badge
        composeRule.onNodeWithTag("corner_minimap_hud").assertIsDisplayed()
        composeRule.onNodeWithTag("corner_minimap_canvas_button").performClick()
        composeRule.onNodeWithTag("active_radar_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("expanded_radar_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("radar_filter_hidden_area").performScrollTo().performClick()
        composeRule.onNodeWithTag("radar_marker_hid_oak_vault").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("close_active_radar_dialog").performClick()

        composeRule.onNodeWithTag("corner_minimap_collapse_button").performClick()
        composeRule.onNodeWithTag("corner_minimap_collapsed_pill").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("corner_minimap_hud").assertIsDisplayed()
    }
}
