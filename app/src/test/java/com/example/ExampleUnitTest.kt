package com.example

import com.example.data.DeviceHardwareSnapshot
import com.example.model.AetherCreature
import com.example.model.BattleLootCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.HeroRace
import com.example.model.MysteryDungeonGenerator
import com.example.model.SphereGridCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun tier3AndParagonUpgradesRequireLevelPrecursorsEquipmentAndProfessions() {
    val upgrade = SphereGridCatalog.skillUpgrades.first { it.id == "upg_breaker_titan" }
    val lowHero = HeroProfile(
      userId = "u1",
      heroName = "Kael",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 2L,
      weaponTier = 1L,
      blacksmithXp = 0L,
      unlockedNodeIds = listOf("ab_start"),
      powerSpheres = 5L,
      abilitySpheres = 5L
    )
    val missing = SphereGridCatalog.missingRequirementsForUpgrade(lowHero, upgrade)
    assertFalse(SphereGridCatalog.canUnlockUpgrade(lowHero, upgrade))
    assertTrue(missing.any { it.contains("Lv.4") })
    assertTrue(missing.any { it.contains("Weapon Tier 3") })
    assertTrue(missing.any { it.contains("Blacksmithing Lv.2") })

    val readyHero = lowHero.copy(
      level = 5L,
      weaponTier = 5L,
      blacksmithXp = 80L,
      unlockedNodeIds = listOf("ab_start", "ab_str_1", "ab_skill_1", "ab_str_2", "upg_breaker_titan")
    )
    val stats = SphereGridCatalog.computeStats(readyHero, null)
    assertEquals("Titan Sundering (Tier III)", stats.highestSkillTitle)
    assertTrue("Expected late-tier power multiplier > 1.6", stats.skillPowerMultiplier > 1.6f)
  }

  @Test
  fun paragonNodeRequiresMasterworkGearAndProfessionMastery() {
    val paragon = SphereGridCatalog.findNode("apex_forgemaster")!!
    val baseHero = HeroProfile(
      userId = "u2",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 5L,
      weaponTier = 3L,
      blacksmithXp = 20L,
      unlockedNodeIds = listOf("ab_start", "ab_skill_1"),
      powerSpheres = 2L,
      manaSpheres = 2L,
      abilitySpheres = 3L
    )
    assertFalse(SphereGridCatalog.canUnlockNode(baseHero, paragon))

    val masterHero = baseHero.copy(weaponTier = 4L, blacksmithXp = 80L)
    assertTrue(SphereGridCatalog.canUnlockNode(masterHero, paragon))
  }

  @Test
  fun monsterLootUnlocksHiddenDungeonAndScalesDroppedClassAndBeastSkills() {
    val hidden = BattleLootCatalog.hiddenDungeons.first { it.id == "hidden_mirrors" }
    val heroBefore = HeroProfile(
      userId = "u3",
      heroClass = HeroClass.CHRONOMANCER.name,
      unlockedNodeIds = listOf("ch_start", "insight_mirrors_1")
    )
    assertFalse(BattleLootCatalog.isHiddenDungeonUnlocked(heroBefore, hidden))
    assertEquals(1, BattleLootCatalog.insightCountFor(heroBefore, hidden))

    val heroAfter = heroBefore.copy(
      unlockedNodeIds = listOf(
        "ch_start",
        "insight_mirrors_1",
        "insight_mirrors_2",
        "drop_skill_ch_refract",
        "beast_skill_prism_refract"
      )
    )
    assertTrue(BattleLootCatalog.isHiddenDungeonUnlocked(heroAfter, hidden))

    val hiddenRun = MysteryDungeonGenerator.generateHiddenRun(hidden, heroLevel = 3, seed = 42L)
    assertTrue(hiddenRun.isHiddenDungeon)
    assertEquals(hidden.name, hiddenRun.themeName)
    assertTrue(hiddenRun.goldMultiplier > 1.2f)

    val beast = AetherCreature(id = "c1", customName = "Lumi", element = "ASTRAL")
    val stats = SphereGridCatalog.computeStats(heroAfter, beast)
    assertTrue(stats.unlockedAbilities.contains("Prism Refraction"))
    assertTrue(stats.beastAssistMultiplierBonus > 0f)
    assertTrue(stats.beastAssistHealBonus > 0f)

    val roll = BattleLootCatalog.rollMonsterLoot(
      hero = heroBefore,
      foeName = "Prism Construct",
      isBoss = true,
      isArena = false,
      creatures = listOf(beast),
      rng = Random(7)
    )
    assertTrue(roll.bonusGold > 0L)
  }

  @Test
  fun guildQuestsUnlockLodgingsMasterSchoolsTownEventsAndDungeons() {
    val visitor = HeroProfile(userId = "u4", unlockedNodeIds = listOf("ab_start"))
    assertFalse(GuildQuestCatalog.isGuildMember(visitor))
    assertEquals(0, GuildQuestCatalog.completedQuestCount(visitor))
    assertEquals(null, GuildQuestCatalog.highestUnlockedLodging(visitor))
    assertTrue(GuildQuestCatalog.unlockedSchools(visitor).isEmpty())

    val seasonedHero = visitor.copy(
      unlockedNodeIds = listOf(
        "ab_start",
        GuildQuestCatalog.TOKEN_GUILD_MEMBER,
        GuildQuestCatalog.doneToken("q_beginner_initiate"),
        GuildQuestCatalog.doneToken("q_town_match_apothecary"),
        GuildQuestCatalog.doneToken("q_town_hidden_plaza"),
        GuildQuestCatalog.doneToken("ai_q_99_0")
      )
    )
    assertTrue(GuildQuestCatalog.isGuildMember(seasonedHero))
    assertEquals(4, GuildQuestCatalog.completedQuestCount(seasonedHero))
    assertEquals("Oakhaven Private Quarters", GuildQuestCatalog.highestUnlockedLodging(seasonedHero)?.name)
    assertEquals(2, GuildQuestCatalog.unlockedSchools(seasonedHero).size)
    assertTrue(GuildQuestCatalog.isTownEventUnlocked(seasonedHero, GuildQuestCatalog.townEvents.last()))
    assertTrue(GuildQuestCatalog.isQuestDungeonUnlocked(seasonedHero, GuildQuestCatalog.questDungeons.last()))

    val baseStats = SphereGridCatalog.computeStats(visitor, null)
    val seasonedStats = SphereGridCatalog.computeStats(seasonedHero, null)
    assertTrue(seasonedStats.maxHp > baseStats.maxHp)
    assertTrue(seasonedStats.skillPowerMultiplier > baseStats.skillPowerMultiplier)

    val dynamicQuests = GuildQuestCatalog.buildRandomizedFallbackQuests(seasonedHero, seed = 12345L)
    assertEquals(3, dynamicQuests.size)
    val dynamicEvent = GuildQuestCatalog.buildRandomizedFallbackEvent(seasonedHero, seed = 12345L)
    assertTrue(dynamicEvent.isAiGenerated)

    val guildRun = MysteryDungeonGenerator.generateQuestRun(GuildQuestCatalog.questDungeons.first(), heroLevel = 3, seed = 9L)
    assertNotNull(guildRun)
    assertEquals("Smuggler's Under-Catacombs", guildRun.themeName)
  }

  @Test
  fun characterRaceGenderAndUniqueDnaNeverCollide() {
    val seed1 = HeroIdentityCatalog.generateUniqueSeedCode("Lyra")
    val seed2 = HeroIdentityCatalog.generateUniqueSeedCode("Lyra")
    assertNotEquals(seed1, seed2)

    val hero1Tokens = HeroIdentityCatalog.buildTokens(
      existingTokens = listOf("ab_start"),
      race = HeroRace.SYLVAN_ELF,
      gender = HeroGender.FEMALE,
      seedToken = seed1
    )
    val hero2Tokens = HeroIdentityCatalog.buildTokens(
      existingTokens = listOf("ab_start"),
      race = HeroRace.DRAKKIN,
      gender = HeroGender.MALE,
      seedToken = seed2
    )

    val hero1 = HeroProfile(userId = "u5", heroName = "Lyra", heroClass = HeroClass.AETHERBLADE.name, unlockedNodeIds = hero1Tokens)
    val hero2 = HeroProfile(userId = "u6", heroName = "Lyra", heroClass = HeroClass.AETHERBLADE.name, unlockedNodeIds = hero2Tokens)

    val dna1 = HeroIdentityCatalog.resolveDna(hero1)
    val dna2 = HeroIdentityCatalog.resolveDna(hero2)

    assertEquals(HeroRace.SYLVAN_ELF, dna1.race)
    assertEquals(HeroGender.FEMALE, dna1.gender)
    assertEquals(HeroRace.DRAKKIN, dna2.race)
    assertEquals(HeroGender.MALE, dna2.gender)
    assertNotEquals(dna1.uniqueLookSummary, dna2.uniqueLookSummary)

    val elfStats = SphereGridCatalog.computeStats(hero1, null)
    val drakkinStats = SphereGridCatalog.computeStats(hero2, null)
    assertTrue(drakkinStats.atk > elfStats.atk)
    assertTrue(elfStats.spd > drakkinStats.spd)
  }

  @Test
  fun androidLiteHardwareSnapshotDetectsLowRamAndLowCoreDevices() {
    val liteDevice = DeviceHardwareSnapshot(
      totalRamMb = 2048L,
      availableRamMb = 620L,
      isLowRamFlag = true,
      cpuCores = 4,
      sdkInt = 30,
      systemAnimatorScale = 1f,
      modelLabel = "Android Go Lite"
    )
    assertTrue(liteDevice.isLiteHardware)

    val flagshipDevice = DeviceHardwareSnapshot(
      totalRamMb = 8192L,
      availableRamMb = 4100L,
      isLowRamFlag = false,
      cpuCores = 8,
      sdkInt = 34,
      systemAnimatorScale = 1f,
      modelLabel = "Flagship Phone"
    )
    assertFalse(flagshipDevice.isLiteHardware)
  }

  @Test
  fun runicMechanismPuzzlesAreAlwaysSolvableAndNeverPreSolved() {
    for (seed in 1L..50L) {
      val run = MysteryDungeonGenerator.generateRun(floorNumber = 2, seed = seed)
      val puzzles = run.rooms.values.mapNotNull { it.puzzle }
      assertTrue(puzzles.isNotEmpty())
      for (puzzle in puzzles) {
        assertFalse("Puzzle ${puzzle.kind} on seed $seed started pre-solved", puzzle.checkSolved())
        when (puzzle.kind) {
          com.example.model.PuzzleKind.CIPHER_LOCK -> {
            assertEquals(3, puzzle.targetCode.size)
            assertEquals(3, puzzle.currentCode.size)
            assertFalse(puzzle.solutionSummaryForAi().contains("Code digits sum to"))
            val solvedPuzzle = puzzle.copy(currentCode = puzzle.targetCode)
            assertTrue(solvedPuzzle.checkSolved())
          }
          com.example.model.PuzzleKind.ELEMENT_PILLARS -> {
            val solvedPuzzle = puzzle.copy(currentElements = puzzle.targetElements)
            assertTrue(solvedPuzzle.checkSolved())
          }
          com.example.model.PuzzleKind.RUNE_SUM -> {
            assertTrue(puzzle.targetSum > 0)
            // Verify there exists at least one non-empty subset summing to targetSum
            val n = puzzle.plateValues.size
            var foundSubset = false
            for (mask in 1 until (1 shl n)) {
              var s = 0
              for (i in 0 until n) {
                if ((mask and (1 shl i)) != 0) s += puzzle.plateValues[i]
              }
              if (s == puzzle.targetSum) {
                foundSubset = true
                val selection = List(n) { idx -> (mask and (1 shl idx)) != 0 }
                assertTrue(puzzle.copy(selectedPlates = selection).checkSolved())
                break
              }
            }
            assertTrue("RUNE_SUM on seed $seed had no valid subset", foundSubset)
          }
        }
      }
    }
  }

  @Test
  fun ambientMusicSynthGeneratesDistinctNonSilentLoopsAndHonorsMuteState() {
    val pcmByZone = com.example.audio.AmbientMusicZone.entries.associateWith { zone ->
      com.example.audio.AmbientSynthEngine.generateLoopPcm(zone, durationSec = 1.0f)
    }
    pcmByZone.forEach { (zone, pcm) ->
      assertEquals(com.example.audio.AmbientSynthEngine.SAMPLE_RATE, pcm.size)
      val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
      assertTrue("Zone $zone waveform should be audible (peak > 500)", peak > 500)
      assertTrue("Zone $zone waveform should not hard-clip", peak < 32760)
    }
    assertFalse(pcmByZone[com.example.audio.AmbientMusicZone.TOWN]!!.contentEquals(pcmByZone[com.example.audio.AmbientMusicZone.DUNGEON]!!))
    assertFalse(pcmByZone[com.example.audio.AmbientMusicZone.GUILD]!!.contentEquals(pcmByZone[com.example.audio.AmbientMusicZone.MINI_GAME]!!))

    val state = com.example.audio.AmbientAudioState(
      masterMuted = false,
      mutedZones = setOf(com.example.audio.AmbientMusicZone.MINI_GAME),
      currentZone = com.example.audio.AmbientMusicZone.MINI_GAME
    )
    assertFalse(state.isCurrentZoneAudible)
    assertTrue(state.isZoneAudible(com.example.audio.AmbientMusicZone.TOWN))
    assertTrue(state.isZoneAudible(com.example.audio.AmbientMusicZone.GUILD))
    assertTrue(state.isZoneAudible(com.example.audio.AmbientMusicZone.DUNGEON))

    val masterMutedState = state.copy(masterMuted = true)
    assertFalse(masterMutedState.isZoneAudible(com.example.audio.AmbientMusicZone.TOWN))
  }

  @Test
  fun gearPerksGuildRankAndBeastEvolutionScaleCombatStats() {
    val baseHero = HeroProfile(
      userId = "u7",
      heroName = "Sera",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 4L,
      weaponTier = 3L,
      charmTier = 2L,
      dungeonsCleared = 2L,
      arenaWins = 2L,
      gold = 500L,
      unlockedNodeIds = listOf(
        "ab_start",
        GuildQuestCatalog.TOKEN_GUILD_MEMBER,
        GuildQuestCatalog.doneToken("q_beginner_initiate"),
        GuildQuestCatalog.doneToken("q_town_match_apothecary"),
        GuildQuestCatalog.doneToken("q_town_hidden_plaza")
      )
    )
    val creature = AetherCreature(
      id = "c_evo",
      customName = "Ignis",
      epithet = "Flame Cub of the Eternal Ridge of Oakhaven",
      element = "EMBER",
      bond = 60L,
      baseAtk = 14L,
      baseDef = 10L,
      baseSpd = 12L
    )

    assertEquals(com.example.model.BeastEvolutionTier.BASELINE, com.example.model.EndgameCatalog.beastTierFor(creature))
    assertTrue(com.example.model.EndgameCatalog.canEvolveCreature(baseHero, creature))

    val evolvedEpithet = com.example.model.EndgameCatalog.buildEvolvedEpithet(
      creature.epithet,
      com.example.model.BeastEvolutionTier.ASCENDED
    )
    assertTrue("Evolved epithet must respect Firestore length limits", evolvedEpithet.length <= 58)
    assertTrue(evolvedEpithet.contains("[Ascended]"))

    val evolvedCreature = creature.copy(epithet = evolvedEpithet, bond = 100L)
    assertEquals(com.example.model.BeastEvolutionTier.ASCENDED, com.example.model.EndgameCatalog.beastTierFor(evolvedCreature))
    assertTrue(com.example.model.EndgameCatalog.isPerkUnlocked(
      com.example.model.GearPerkId.CRIMSON_FANG,
      baseHero,
      listOf(evolvedCreature),
      spireBestFloor = 1
    ))

    val rank = com.example.model.EndgameCatalog.computeGuildRank(
      hero = baseHero,
      claimedAchievementsCount = 2,
      claimedStoriesCount = 2
    )
    assertTrue(rank.ordinal >= com.example.model.GuildRank.VANGUARD.ordinal)

    val baselineStats = SphereGridCatalog.computeStats(baseHero, evolvedCreature)
    val perkStats = SphereGridCatalog.computeStats(
      profile = baseHero,
      activeCreature = evolvedCreature,
      equippedPerk = com.example.model.GearPerkId.CHRONO_GALVANIZER,
      guildRank = rank
    )
    assertTrue(perkStats.maxHp > baselineStats.maxHp)
    assertTrue(perkStats.spd > baselineStats.spd)
    assertEquals(0.75f, perkStats.cooldownScale, 0.001f)
  }

  @Test
  fun endlessSpireFloorModifiersBossMechanicsAchievementsAndSfxWork() {
    val spire1 = MysteryDungeonGenerator.generateEndlessSpireRun(spireFloor = 1, heroLevel = 3, seed = 10L)
    val spire5 = MysteryDungeonGenerator.generateEndlessSpireRun(spireFloor = 5, heroLevel = 3, seed = 10L)
    assertTrue(spire1.isEndlessSpire)
    assertEquals(5, spire5.spireFloor)
    assertTrue(spire5.goldMultiplier > spire1.goldMultiplier)

    val boss1 = spire1.rooms.values.first { it.type == com.example.model.DungeonRoomType.BOSS_STAIRS }
    val boss5 = spire5.rooms.values.first { it.type == com.example.model.DungeonRoomType.BOSS_STAIRS }
    assertTrue(boss5.enemyHp > boss1.enemyHp)
    assertNotEquals(com.example.model.BossPhaseMechanic.NONE, boss1.bossMechanic)
    assertNotEquals(com.example.model.DungeonFloorModifier.NONE, spire1.floorModifier)

    // Achievements & Finisher Auras
    val hero = HeroProfile(userId = "u8", dungeonsCleared = 1L, arenaWins = 2L, weaponTier = 3L)
    val firstDungeonAch = com.example.model.EndgameCatalog.achievements.first { it.id == "ach_first_dungeon" }
    assertTrue(
      com.example.model.EndgameCatalog.isAchievementEarned(
        template = firstDungeonAch,
        hero = hero,
        creatures = emptyList(),
        spireBestFloor = 3,
        claimedStoryCount = 0
      )
    )
    val auras = com.example.model.EndgameCatalog.unlockedAuras(setOf("ach_first_dungeon", "ach_spire_3"))
    assertTrue(auras.contains(com.example.model.FinisherAuraStyle.FROST_CYAN))
    assertTrue(auras.contains(com.example.model.FinisherAuraStyle.VOID_AMETHYST))

    // Villager 3-Stage Story Arcs
    val bramStories = com.example.model.EndgameCatalog.storiesForVillager("bram")
    assertEquals(3, bramStories.size)
    assertEquals(listOf(1, 2, 3), bramStories.map { it.actNumber })

    // Sound Effects PCM synthesis
    com.example.audio.SoundEffectKind.entries.forEach { kind ->
      val pcm = com.example.audio.SoundEffectsSynth.synthesizePcm(kind)
      assertTrue("SFX $kind buffer should not be empty", pcm.isNotEmpty())
      val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
      assertTrue("SFX $kind should be audible (peak > 400)", peak > 400)
      assertTrue("SFX $kind should not hard-clip", peak < 32760)
    }
  }
}
