package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AmbientMusicZone
import com.example.audio.AmbientSynthEngine
import com.example.audio.EventMusicGenre
import com.example.data.DevicePerformanceManager
import com.example.data.GraphicsApiBackend
import com.example.model.AetherCreature
import com.example.model.ArmorTextureFinish
import com.example.model.LogCategory
import com.example.model.BodyBuildOption
import com.example.model.CharacterAppearanceCustom
import com.example.model.CharacterAppearanceStore
import com.example.model.DistinguishingMark
import com.example.model.GuildQuestCatalog
import com.example.model.HairStyleOption
import com.example.model.HeroAuraPreset
import com.example.model.HeroClass
import com.example.model.HeroCloakStyle
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroOrnamentStyle
import com.example.model.HeroProfile
import com.example.model.HeroProfileTokenGuard
import com.example.model.HeroRace
import com.example.model.HeroVoiceArchetype
import com.example.model.TownDayPhase
import com.example.model.MountAndTravelState
import com.example.model.MountAndWorldMapCatalog
import com.example.model.NomadStoryProgress
import com.example.model.PortraitFrameStyle
import com.example.model.StudioLightingMood
import com.example.ui.screens.WalkableWorldCatalog
import com.example.ui.screens.WildEventKind
import com.example.ui.screens.WildEventsEngine
import com.example.ui.auth.HeroCreationScreen
import com.example.ui.theme.AetherguildTheme
import org.junit.Rule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.sqrt

/**
 * Automated weekly playtest suite verifying core Riftborn Exile journeys:
 * 1. All 17 HeroClass creations & HD Character Studio DNA resolution
 * 2. Local CharacterAppearanceStore round-trip of all HD customization fields
 * 3. Visited-only priced fast travel gating
 * 4. Strict quest hiding rule (uncompleted hidden; completed only in tracker)
 * 5. All 3 walkable dungeon zones and all 9 wild event types
 * 6. Non-silent, bounded, finite PCM16 synthesis + lyrics for all 10 EventMusicGenre tracks
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WeeklyPlaytestSuiteTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun all17HeroClasses_resolveValidDnaAndFinisher() {
        assertEquals("Expected all 17 hero classes", 17, HeroClass.entries.size)
        HeroClass.entries.forEachIndexed { idx, heroClass ->
            val race = HeroRace.entries[idx % HeroRace.entries.size]
            val gender = HeroGender.entries[idx % HeroGender.entries.size]
            val seed = "seed_wk${idx.toString().padStart(6, '0')}"
            val custom = HeroIdentityCatalog.customFromSeed(seed, race, gender, heroClass, "Tester$idx")
            val dna = HeroIdentityCatalog.resolveDnaFromParts(seed, race, gender, heroClass, "Tester$idx", custom)
            assertEquals(heroClass, dna.heroClass)
            assertEquals(race, dna.race)
            assertEquals(gender, dna.gender)
            assertTrue("Finisher title should not be blank for $heroClass", dna.signatureFinisherTitle.isNotBlank())
            assertTrue("Look summary should include armor finish for $heroClass", dna.uniqueLookSummary.contains(custom.armorFinish.label))
            assertTrue("Stature must be within bounds", dna.statureScale in 0.88f..1.14f)
        }
    }

    @Test
    fun hdAppearanceStore_roundTripsAllCustomizationFields() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = CharacterAppearanceStore(context, "weekly_playtest_user")
        store.clear()

        val expected = CharacterAppearanceCustom(
            primaryAccentIndex = 3,
            secondaryAccentIndex = 5,
            frameStyle = PortraitFrameStyle.ROYAL_DIAMOND,
            distinguishingMark = DistinguishingMark.AURA_HALO,
            cloakStyle = HeroCloakStyle.EMBER_PLATE,
            hueShiftDegrees = 18f,
            brightnessShift = -6f,
            contrastFactor = 1.12f,
            constellationCount = 7,
            hairStyle = HairStyleOption.CROWN_BRAID,
            hairColorIndex = 4,
            eyeGlowIndex = 2,
            bodyBuild = BodyBuildOption.STALWART,
            statureScale = 1.08f,
            voiceArchetype = HeroVoiceArchetype.FIERCE,
            armorFinish = ArmorTextureFinish.MOLTEN_BRASS,
            lightingMood = StudioLightingMood.EMBER_FORGE,
            ornamentStyle = HeroOrnamentStyle.STAR_HALO,
            auraPreset = HeroAuraPreset.GOLDEN_EMBERS,
            hdTexturesEnabled = false
        )

        store.save(expected)
        val loaded = store.load()
        assertNotNull(loaded)
        assertEquals(expected, loaded)
        store.clear()
    }

    @Test
    fun fastTravel_blocksUnvisitedAndPricesVisitedNodes() {
        val origin = MountAndWorldMapCatalog.mapNodes.first()
        val target = MountAndWorldMapCatalog.mapNodes.first { it.id != origin.id && it.unlockedByDefault }
        val story = NomadStoryProgress()

        val unvisitedState = MountAndTravelState(
            currentMapNodeId = origin.id,
            visitedNodeIds = setOf(origin.id)
        )
        assertFalse(
            "Unvisited node must not be fast-travelable",
            unvisitedState.canFastTravelTo(target, story, heroGold = 9999L)
        )
        assertTrue("Fast travel cost must be positive", target.fastTravelCostGold > 0L)

        val visitedState = unvisitedState.copy(visitedNodeIds = setOf(origin.id, target.id))
        assertTrue(
            "Visited node should be fast-travelable with enough gold",
            visitedState.canFastTravelTo(target, story, heroGold = target.fastTravelCostGold)
        )
        assertFalse(
            "Visited node must be blocked if player lacks gold",
            visitedState.canFastTravelTo(target, story, heroGold = target.fastTravelCostGold - 1L)
        )
    }

    @Test
    fun strictQuestVisibility_uncompletedNeverAppearInActiveTracker() {
        val freshHero = HeroProfile(
            userId = "weekly_q_user",
            heroName = "Lyra",
            heroClass = HeroClass.AETHERBLADE.name,
            level = 5L,
            gold = 250L
        )
        val activeBefore = GuildQuestCatalog.activeQuests(freshHero, emptyList())
        assertTrue("Fresh hero should have zero uncompleted quests forced into tracker", activeBefore.isEmpty())
    }

    @Test
    fun walkableDungeons_allThreeZonesExistAndHaveContent() {
        val zones = WalkableWorldCatalog.dungeonZones(heroLevel = 6)
        assertEquals("Expected 3 walkable dungeon zones", 3, zones.size)
        zones.forEach { zone ->
            assertTrue("Zone name should be non-blank", zone.name.isNotBlank())
            assertTrue("Zone must contain enemies", zone.enemies.isNotEmpty())
            assertTrue("Zone must contain chests", zone.chests.isNotEmpty())
        }
    }

    @Test
    fun wildEvents_spawnAllNineKindsCleanly() {
        val seenKinds = mutableSetOf<WildEventKind>()
        for (seed in 1..200) {
            val event = WildEventsEngine.spawnRandom(heroLevel = 12, seed = seed)
            assertTrue("Wild event title must not be blank", event.title.isNotBlank())
            assertTrue("Wild event reward gold must be non-negative", event.rewardGold >= 0L)
            assertTrue("Wild event reward XP must be non-negative", event.rewardXp >= 0L)
            seenKinds += event.kind
        }
        assertEquals("Expected all 9 wild event kinds reachable", WildEventKind.entries.size, seenKinds.size)
    }

    @Test
    fun soundtrack_all10GenresSynthesizeValidNonSilentPcmAndHaveLyrics() {
        assertEquals("Expected 10 distinct event music genres", 10, EventMusicGenre.entries.size)
        val sampleRate = AmbientSynthEngine.SAMPLE_RATE
        val durationSec = 2.0f

        EventMusicGenre.entries.forEach { genre ->
            assertTrue("Genre $genre must have at least 4 lyric lines", genre.lyrics.size >= 4)
            assertTrue("Genre $genre lyric lines must be non-blank", genre.lyrics.all { it.isNotBlank() })
            assertTrue("Genre $genre BPM must be valid", genre.bpm in 50..200)

            val pcm = AmbientSynthEngine.generateGenreLoopPcm(genre, sampleRate, durationSec)
            assertEquals((sampleRate * durationSec).toInt(), pcm.size)

            var sumSquares = 0.0
            var maxAbs = 0
            for (sample in pcm) {
                val v = sample.toInt()
                val abs = if (v < 0) -v else v
                if (abs > maxAbs) maxAbs = abs
                val norm = v / 32767.0
                sumSquares += norm * norm
            }
            val rms = sqrt(sumSquares / pcm.size)
            assertTrue("Genre $genre must not be silent (RMS=$rms)", rms > 0.01)
            assertTrue("Genre $genre must remain bounded without clipping (maxAbs=$maxAbs)", maxAbs in 500..32767)
        }

        AmbientMusicZone.entries.forEach { zone ->
            val mapped = EventMusicGenre.forZone(zone)
            assertNotNull(mapped)
        }
    }

    @Test
    fun tokenGuard_sanitizesInvalidFieldsAndCapsTokens() {
        val oversizedTokens = listOf("race_human", "gender_male", "academy_graduated") +
            (1..750).map { "node_$it" }

        val dirtyPayload = mapOf<String, Any>(
            "userId" to "should_be_dropped",
            "createdAt" to 12345L,
            "unknownLegacyField" to "boom",
            "heroName" to "   ",
            "heroClass" to "NOT_A_REAL_CLASS",
            "townDayPhase" to "INVALID_PHASE",
            "activeNodeId" to "   ",
            "level" to -5L,
            "xp" to 9_999_999_999L,
            "gold" to -100L,
            "potionsCount" to 5000L,
            "weaponTier" to 999L,
            "charmTier" to 0L,
            "townTier" to 9L,
            "keySpheres" to 50_000L,
            "unlockedNodeIds" to oversizedTokens
        )

        val clean = HeroProfileTokenGuard.sanitizeHeroUpdates(dirtyPayload, fallbackStartNodeId = "ab_start")

        assertFalse(clean.containsKey("userId"))
        assertFalse(clean.containsKey("createdAt"))
        assertFalse(clean.containsKey("unknownLegacyField"))
        assertFalse(clean.containsKey("heroName"))
        assertEquals(HeroClass.AETHERBLADE.name, clean["heroClass"])
        assertEquals(TownDayPhase.MORNING.name, clean["townDayPhase"])
        assertEquals("ab_start", clean["activeNodeId"])
        assertEquals(1L, clean["level"])
        assertEquals(1_000_000_000L, clean["xp"])
        assertEquals(0L, clean["gold"])
        assertEquals(999L, clean["potionsCount"])
        assertEquals(70L, clean["weaponTier"])
        assertEquals(1L, clean["charmTier"])
        assertEquals(4L, clean["townTier"])
        assertEquals(9_999L, clean["keySpheres"])

        @Suppress("UNCHECKED_CAST")
        val trimmed = clean["unlockedNodeIds"] as List<String>
        assertTrue("Token list must be capped at SAFE_MAX_TOKENS", trimmed.size <= HeroProfileTokenGuard.SAFE_MAX_TOKENS)
        assertTrue("Protected race token must be preserved", trimmed.contains("race_human"))
        assertTrue("Protected gender token must be preserved", trimmed.contains("gender_male"))
        assertTrue("Protected academy token must be preserved", trimmed.contains("academy_graduated"))
    }

    @Test
    fun ruleParitySanitizers_protectAllSubcollectionsAndRepairLegacyHero() {
        assertEquals("master_bram_1", HeroProfileTokenGuard.sanitizeDocId(" master bram.1 "))
        assertEquals("villager", HeroProfileTokenGuard.sanitizeDocId("   ", "villager"))

        val legacyHeroDoc = mapOf<String, Any?>(
            "userId" to "u123",
            "heroName" to "",
            "heroClass" to "LEGACY_BROKEN",
            "gold" to 500.75,
            "potionsCount" to 2500.0,
            "unlockedNodeIds" to (1..650).map { "tok_$it" } + listOf("race_elf")
        )
        val repaired = HeroProfileTokenGuard.buildRepairedHeroMutableFields(
            existingDoc = legacyHeroDoc,
            pendingUpdates = mapOf("gold" to 600L)
        )
        assertEquals("Exile", repaired["heroName"])
        assertEquals(HeroClass.AETHERBLADE.name, repaired["heroClass"])
        assertEquals(600L, repaired["gold"])
        assertEquals(999L, repaired["potionsCount"])
        assertEquals(1L, repaired["weaponTier"])
        assertEquals(1L, repaired["charmTier"])
        assertEquals(1L, repaired["townTier"])
        assertEquals(TownDayPhase.MORNING.name, repaired["townDayPhase"])
        @Suppress("UNCHECKED_CAST")
        val repairedTokens = repaired["unlockedNodeIds"] as List<String>
        assertTrue(repairedTokens.size <= HeroProfileTokenGuard.SAFE_MAX_TOKENS)
        assertTrue(repairedTokens.contains("race_elf"))

        val villager = HeroProfileTokenGuard.sanitizeVillagerFields(
            villagerName = "   ",
            role = "",
            affinity = 150L,
            lastChoiceSummary = "x".repeat(400),
            memoryNotes = (1..25).map { "note_$it" } + listOf("   "),
            lastDialogue = "y".repeat(700)
        )
        assertEquals("Villager", villager["villagerName"])
        assertEquals("Townsfolk", villager["role"])
        assertEquals(100L, villager["affinity"])
        assertEquals(300, (villager["lastChoiceSummary"] as String).length)
        assertEquals(600, (villager["lastDialogue"] as String).length)
        @Suppress("UNCHECKED_CAST")
        assertEquals(20, (villager["memoryNotes"] as List<String>).size)

        val badCreature = AetherCreature(
            speciesId = "  ",
            customName = "",
            epithet = "  ",
            element = "PLASMA",
            lore = "",
            personality = "",
            level = 0L,
            bond = 999L,
            baseAtk = -5L,
            baseDef = 5_000_000L,
            baseSpd = 0L,
            abilityName = ""
        )
        val creatureCreate = HeroProfileTokenGuard.sanitizeCreatureCreate(badCreature)
        assertEquals("EMBER", creatureCreate["element"])
        assertEquals(1L, creatureCreate["level"])
        assertEquals(100L, creatureCreate["bond"])
        assertEquals(1L, creatureCreate["baseAtk"])
        assertEquals(1_000_000L, creatureCreate["baseDef"])
        assertEquals(1L, creatureCreate["baseSpd"])
        assertTrue((creatureCreate["customName"] as String).isNotBlank())
        assertTrue((creatureCreate["abilityName"] as String).isNotBlank())

        val creatureUpdate = HeroProfileTokenGuard.sanitizeCreatureUpdates(
            mapOf(
                "userId" to "nope",
                "speciesId" to "nope",
                "element" to "nope",
                "customName" to "   ",
                "bond" to -10L,
                "baseAtk" to 2_000_000L,
                "level" to 0L
            )
        )
        assertFalse(creatureUpdate.containsKey("userId"))
        assertFalse(creatureUpdate.containsKey("speciesId"))
        assertFalse(creatureUpdate.containsKey("element"))
        assertFalse(creatureUpdate.containsKey("customName"))
        assertEquals(0L, creatureUpdate["bond"])
        assertEquals(1_000_000L, creatureUpdate["baseAtk"])
        assertEquals(1L, creatureUpdate["level"])

        val journal = HeroProfileTokenGuard.sanitizeJournalFields(LogCategory.TOWN, "  ", "z".repeat(900))
        assertEquals("Chronicle Entry", journal["title"])
        assertEquals(800, (journal["narration"] as String).length)
    }

    @Test
    fun graphicsApi_prefersVulkanWithGles30AndLiteFallback() {
        assertEquals(
            GraphicsApiBackend.VULKAN_PRIMARY,
            DevicePerformanceManager.resolveGraphicsApi(supportsVulkan = true, supportsGles30 = true, isLowRamFlag = false)
        )
        assertEquals(
            GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(supportsVulkan = false, supportsGles30 = true, isLowRamFlag = false)
        )
        assertEquals(
            GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(supportsVulkan = true, supportsGles30 = true, isLowRamFlag = true)
        )
        assertEquals(
            GraphicsApiBackend.SOFTWARE_LITE_FALLBACK,
            DevicePerformanceManager.resolveGraphicsApi(supportsVulkan = false, supportsGles30 = false, isLowRamFlag = true)
        )
    }

    @Test
    fun characterStudio_livePreviewTogglesAndCreatesHero() {
        var createdGender: HeroGender? = null
        var createdRace: HeroRace? = null
        var createdName: String? = null

        composeRule.setContent {
            AetherguildTheme {
                HeroCreationScreen(
                    isBusy = false,
                    statusMessage = null,
                    errorMessage = null,
                    suggestedName = "Aldric",
                    isGuest = true,
                    lowGraphicsMode = true,
                    onCreateHero = { name, _, race, gender, _, _, _ ->
                        createdName = name
                        createdRace = race
                        createdGender = gender
                    }
                )
            }
        }

        // Live full-body preview renders immediately on load
        composeRule.onNodeWithTag("hero_live_preview_canvas").assertIsDisplayed()

        // Toggle Live -> Art -> Live
        composeRule.onNodeWithTag("preview_mode_toggle").performClick()
        composeRule.onNodeWithTag("preview_mode_toggle").performClick()
        composeRule.onNodeWithTag("hero_live_preview_canvas").assertIsDisplayed()

        // Switch Gender Female -> Male & walk through all 4 studio steps
        composeRule.onNodeWithTag("gender_option_female").performClick()
        composeRule.onNodeWithTag("gender_option_male").performClick()
        composeRule.onNodeWithTag("studio_tab_class").performClick()
        composeRule.onNodeWithTag("studio_tab_destiny").performClick()
        composeRule.onNodeWithTag("studio_tab_ready").performClick()
        composeRule.onNodeWithTag("create_hero_button").performClick()

        assertEquals("Aldric", createdName)
        assertEquals(HeroRace.HUMAN, createdRace)
        assertEquals(HeroGender.MALE, createdGender)
    }

    @Test
    fun professionMiniGames_allExtraInsightsAreReachableAndHaveFallbacks() {
        val rules = com.example.ui.screens.MasterMiniGameRules

        // Blacksmithing heat zone is reachable & forgiving
        assertTrue(rules.isBlacksmithHeatInZone(0.55f))
        assertTrue(rules.isBlacksmithHeatInZone(0.76f))
        assertTrue(rules.isBlacksmithHeatInZone(0.92f))
        assertFalse(rules.isBlacksmithHeatInZone(0.40f))
        assertTrue(rules.blacksmithRequiredSweetHits(10) <= 4)
        assertTrue(rules.blacksmithRequiredHeatedStrikes(10) <= 3)

        // Alchemy forgives 1 mistake for bonus XP/AP and accepts 70%+ purity for the Sphere
        assertTrue(rules.alchemyEarnedBonus(mistakes = 0))
        assertTrue(rules.alchemyEarnedBonus(mistakes = 1))
        assertFalse(rules.alchemyEarnedBonus(mistakes = 2))
        assertTrue(rules.alchemyEarnedMasterSphere(purity = 70))
        assertFalse(rules.alchemyEarnedMasterSphere(purity = 69))

        // Rune Resonance no longer locks out players who solved Outer early if they solve near-optimal
        assertTrue(rules.runeEarnedResonance(ringJustAligned = "outer", rotationsUsed = 12, minMoves = 7))
        assertTrue(rules.runeEarnedResonance(ringJustAligned = "inner", rotationsUsed = 7, minMoves = 7))
        assertTrue(rules.runeEarnedResonance(ringJustAligned = "inner", rotationsUsed = 8, minMoves = 7))
        assertFalse(rules.runeEarnedResonance(ringJustAligned = "inner", rotationsUsed = 10, minMoves = 7))

        // Beast Taming forgives 1 mood slip and keeps heartbeat pulse targets achievable
        assertEquals(2, rules.beastRequiredMoods(totalCues = 3))
        assertEquals(4, rules.beastRequiredMoods(totalCues = 5))
        assertEquals(2, rules.beastRequiredPulses(heroLevel = 5))
        assertEquals(3, rules.beastRequiredPulses(heroLevel = 10))
        assertTrue(rules.isInHeartbeatBand(0.40f))
        assertTrue(rules.isInHeartbeatBand(0.84f))

        // Every profession exposes a clear insight summary & offline/fallback narration text
        com.example.model.ProfessionType.entries.forEach { prof ->
            assertTrue(rules.masterInsightSummary(prof).isNotBlank())
            assertTrue(rules.fallbackMasterInsight(prof, 3, "+1 Sphere").isNotBlank())
        }
    }

    @Test
    fun legacyHeroSave_parseAndCleanMigrationPreserveStatsWithoutCrash() {
        val dirtyLegacyMap = mapOf<String, Any?>(
            "userId" to "uid_legacy_01",
            "heroName" to "  Kaelen  ",
            "heroClass" to "REMOVED_OLD_CLASS",
            "level" to "14",
            "xp" to 12500.5,
            "ap" to "45",
            "sphereLevels" to 9.0,
            "gold" to "2340",
            "powerSpheres" to 8,
            "manaSpheres" to "5",
            "abilitySpheres" to 3,
            "keySpheres" to 2,
            "activeNodeId" to "  ab_str_2  ",
            "unlockedNodeIds" to listOf("ab_start", 123, null, "", "race_human", "gender_male"),
            "townTier" to 3,
            "townDayPhase" to "INVALID_PHASE",
            "dungeonsCleared" to 6,
            "arenaRating" to 1180,
            "arenaWins" to 4,
            "activeCreatureId" to "pet_99",
            "blacksmithXp" to 250,
            "alchemyXp" to "120",
            "runeXp" to 80,
            "tamingXp" to 60,
            "potionsCount" to 12,
            "weaponTier" to 19,
            "charmTier" to 14,
            "legacyGhostField" to "should_be_stripped",
            "oldSchemaVersion" to 2
        )

        val parsed = com.example.model.HeroProfileTokenGuard.parseHeroFromMap("uid_legacy_01", dirtyLegacyMap)
        assertEquals("Kaelen", parsed.heroName)
        assertEquals(14L, parsed.level)
        assertEquals(12500L, parsed.xp)
        assertEquals(2340L, parsed.gold)
        assertEquals(45L, parsed.ap)
        assertEquals("pet_99", parsed.activeCreatureId)
        assertEquals("ab_str_2", parsed.activeNodeId)
        assertTrue(parsed.unlockedNodeIds.contains("race_human"))
        assertTrue(parsed.unlockedNodeIds.contains("gender_male"))
        assertEquals(com.example.model.HeroClass.AETHERBLADE.name, parsed.heroClass)
        assertEquals(com.example.model.TownDayPhase.MORNING.name, parsed.townDayPhase)

        val cleanCreate = com.example.model.HeroProfileTokenGuard.buildCleanHeroCreateData(
            uid = "uid_legacy_01",
            existingDoc = dirtyLegacyMap,
            pendingUpdates = mapOf("gold" to 2400L)
        )
        assertEquals(27, cleanCreate.size)
        assertEquals(2400L, cleanCreate["gold"])
        assertEquals(14L, cleanCreate["level"])
        assertEquals("pet_99", cleanCreate["activeCreatureId"])
        assertFalse(cleanCreate.containsKey("legacyGhostField"))
        assertFalse(cleanCreate.containsKey("oldSchemaVersion"))
        assertEquals(
            com.example.model.HeroProfileTokenGuard.ALLOWED_HERO_DOC_KEYS - setOf("createdAt", "updatedAt"),
            cleanCreate.keys
        )
    }

    @Test
    fun corruptedPrefs_appearanceAndEndgameStoresRecoverSafely() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val testUid = "corrupt_prefs_user"

        // Inject wrong-typed entries that previously threw ClassCastException on load
        context.getSharedPreferences("hero_appearance_$testUid", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("has_custom", "not_a_boolean")
            .putString("hue_shift", "bad_float")
            .commit()
        val appearance = com.example.model.CharacterAppearanceStore(context, testUid).load()
        assertNull(appearance)

        val safeId = testUid.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        context.getSharedPreferences("aetherguild_endgame_$safeId", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("spire_best_floor", "not_an_int")
            .putInt("hints_enabled", 99)
            .commit()
        val endgameStore = com.example.data.EndgamePrefsStore(context, testUid)
        assertEquals(0, endgameStore.state.value.spireBestFloor)
        assertTrue(endgameStore.state.value.hintsEnabled)
    }

    @Test
    fun characterVoiceCatalog_everyRaceHasDistinctFemaleAndMaleVoicesAcrossAllArchetypes() {
        val allBaseActorPairs = mutableSetOf<String>()
        HeroRace.entries.forEach { race ->
            val femaleSpec = HeroIdentityCatalog.resolveHeroVoiceSpec(race, HeroGender.FEMALE, HeroVoiceArchetype.RESOLUTE)
            val maleSpec = HeroIdentityCatalog.resolveHeroVoiceSpec(race, HeroGender.MALE, HeroVoiceArchetype.RESOLUTE)
            assertNotEquals(
                "Female and Male voices for ${race.displayName} must use distinct prebuilt voice actors",
                femaleSpec.prebuiltVoiceName,
                maleSpec.prebuiltVoiceName
            )
            assertTrue(
                "Female pitch should be higher than Male pitch for ${race.displayName}",
                femaleSpec.fallbackPitch > maleSpec.fallbackPitch
            )
            allBaseActorPairs += femaleSpec.prebuiltVoiceName
            allBaseActorPairs += maleSpec.prebuiltVoiceName

            HeroGender.entries.forEach { gender ->
                HeroVoiceArchetype.entries.forEach { archetype ->
                    val spec = HeroIdentityCatalog.resolveHeroVoiceSpec(race, gender, archetype)
                    assertTrue(spec.voiceId.isNotBlank())
                    assertTrue(spec.prebuiltVoiceName.isNotBlank())
                    assertTrue(spec.actorLabel.contains(gender.displayName))
                    assertTrue(spec.actorLabel.contains(race.displayName))
                    assertTrue(spec.actingDirection.isNotBlank())
                    assertTrue(spec.sampleLine.contains(archetype.battleCry))
                    assertTrue(spec.fallbackPitch in 0.62f..1.45f)
                    assertTrue(spec.fallbackRate in 0.82f..1.18f)
                }
            }
        }
        assertEquals("Expected 10 distinct voice actors across all 5 races x 2 genders", 10, allBaseActorPairs.size)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun characterStudio_selectingEveryRaceGenderAndVoiceTriggersAudition() {
        val heardPreviews = mutableListOf<Triple<HeroRace, HeroGender, HeroVoiceArchetype>>()
        var stopCount = 0
        var isSpeakingState by androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            AetherguildTheme {
                HeroCreationScreen(
                    isBusy = false,
                    statusMessage = null,
                    errorMessage = null,
                    suggestedName = "Lyra",
                    isGuest = true,
                    lowGraphicsMode = true,
                    isVoiceSpeaking = isSpeakingState,
                    onPreviewHeroVoice = { race, gender, archetype ->
                        heardPreviews += Triple(race, gender, archetype)
                    },
                    onStopHeroVoice = {
                        stopCount++
                        isSpeakingState = false
                    },
                    onCreateHero = { _, _, _, _, _, _, _ -> }
                )
            }
        }

        // Audition both Male and Female across every single race
        HeroRace.entries.forEach { race ->
            composeRule.onNodeWithTag("race_card_${race.id}").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("gender_option_female").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("gender_option_male").performScrollTo().performClick()
            composeRule.waitForIdle()

            assertTrue(
                "Expected Female audition for ${race.displayName}, got=$heardPreviews",
                heardPreviews.any { it.first == race && it.second == HeroGender.FEMALE }
            )
            assertTrue(
                "Expected Male audition for ${race.displayName}, got=$heardPreviews",
                heardPreviews.any { it.first == race && it.second == HeroGender.MALE }
            )
        }

        // Audition via quick Hear Voice button at top
        val beforeQuick = heardPreviews.size
        composeRule.onNodeWithTag("gender_voice_preview_button").performScrollTo().performClick()
        assertEquals(beforeQuick + 1, heardPreviews.size)

        // Audition Voice Archetype chip & bottom Hear Voice card button
        composeRule.onNodeWithTag("voice_archetype_fierce").performScrollTo().performClick()
        assertTrue(heardPreviews.last().third == HeroVoiceArchetype.FIERCE)

        composeRule.onNodeWithTag("hero_voice_audition_button").performScrollTo().performClick()
        assertTrue(heardPreviews.size >= beforeQuick + 3)

        // When voice is actively speaking, clicking audition button invokes onStopHeroVoice
        isSpeakingState = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_voice_audition_button").performScrollTo().performClick()
        assertEquals(1, stopCount)
    }
}
