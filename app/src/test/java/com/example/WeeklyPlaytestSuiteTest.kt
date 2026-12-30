package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AmbientMusicZone
import com.example.audio.AmbientSynthEngine
import com.example.audio.EventMusicGenre
import com.example.model.ArmorTextureFinish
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
