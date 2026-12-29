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
    assertTrue(missing.any { it.contains("Blacksmithing F • Mid+") })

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

  @Test
  fun townActivityAdvisorAndTabCountsSurfaceNextSteps() {
    val beginner = HeroProfile(
      userId = "u_adv_1",
      heroName = "Rook",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 1L,
      gold = 120L,
      ap = 40L,
      unlockedNodeIds = listOf("ab_start")
    )
    val beginnerItems = com.example.model.TownActivityAdvisor.buildTownDirectory(
      hero = beginner,
      villagers = emptyList(),
      activeCreature = null,
      dynamicQuests = emptyList(),
      dynamicEvents = emptyList(),
      endgameState = com.example.data.EndgameProgressionState()
    )
    assertTrue(beginnerItems.any { it.id == "town_guild_join" && it.isReadyNow })
    assertTrue(beginnerItems.any { it.kind == com.example.model.TownActionKind.PROFESSION_WATCH })

    val counts = com.example.model.TownActivityAdvisor.computeTabCounts(
      hero = beginner,
      villagers = emptyList(),
      creatures = emptyList(),
      dynamicQuests = emptyList(),
      dynamicEvents = emptyList(),
      endgameState = com.example.data.EndgameProgressionState()
    )
    assertTrue(counts.townReadyCount >= 1)
    assertTrue(counts.gridReadyCount >= 1)
    assertTrue(counts.dungeonReadyCount >= 1)
  }

  @Test
  fun dismissibleHintStateRespectsGlobalToggleAndIndividualDismissals() {
    val initial = com.example.data.EndgameProgressionState()
    assertTrue(initial.shouldShowHint("hint_grid_nav"))
    assertTrue(initial.shouldShowHint("hint_town_overview"))

    val singleDismissed = initial.copy(dismissedHintIds = setOf("hint_grid_nav"))
    assertFalse(singleDismissed.shouldShowHint("hint_grid_nav"))
    assertTrue(singleDismissed.shouldShowHint("hint_town_overview"))

    val allMuted = initial.copy(hintsEnabled = false)
    assertFalse(allMuted.shouldShowHint("hint_town_overview"))
  }

  @Test
  fun maxLevel99CompleteSkillTreeUnlocksHigherClassAndEvolvedSkillGrid() {
    val allOriginIds = SphereGridCatalog.nodes.map { it.id } + SphereGridCatalog.skillUpgrades.map { it.id }

    // Lv.98 with complete grid still cannot ascend
    val lv98Hero = HeroProfile(
      userId = "u_asc_1",
      heroName = "Aria",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 98L,
      weaponTier = 5L,
      charmTier = 5L,
      unlockedNodeIds = allOriginIds
    )
    val status98 = SphereGridCatalog.baseTreeCompletion(lv98Hero)
    assertTrue(status98.isTreeComplete)
    assertFalse(status98.canAscend)

    // Lv.99 with incomplete grid also cannot ascend
    val lv99Incomplete = lv98Hero.copy(
      level = 99L,
      unlockedNodeIds = SphereGridCatalog.nodes.map { it.id }
    )
    assertFalse(SphereGridCatalog.baseTreeCompletion(lv99Incomplete).canAscend)

    // Lv.99 + all Origin nodes + all Evolutions -> eligible to ascend!
    val lv99Ready = lv98Hero.copy(level = 99L)
    val status99 = SphereGridCatalog.baseTreeCompletion(lv99Ready)
    assertTrue(status99.isMaxLevel99)
    assertTrue(status99.isTreeComplete)
    assertTrue(status99.canAscend)

    val chosenAscension = com.example.model.AscensionClass.ASTRAL_VALKYRIE
    val ascendedHero = lv99Ready.copy(
      unlockedNodeIds = lv99Ready.unlockedNodeIds + listOf(
        "asc_cls_${chosenAscension.id}",
        chosenAscension.originNodeId
      ),
      activeNodeId = chosenAscension.originNodeId
    )
    assertEquals(chosenAscension, SphereGridCatalog.ascensionClassFor(ascendedHero))
    assertEquals("Astral Valkyrie", SphereGridCatalog.displayClassTitle(ascendedHero))

    val evolvedNodes = SphereGridCatalog.evolvedNodesFor(chosenAscension)
    assertEquals(9, evolvedNodes.size)

    val preEvolveStats = SphereGridCatalog.computeStats(lv99Ready, null)
    val originEvolvedStats = SphereGridCatalog.computeStats(ascendedHero, null)
    assertTrue(originEvolvedStats.maxHp > preEvolveStats.maxHp)
    assertTrue(originEvolvedStats.atk > preEvolveStats.atk)

    // Unlocking the full evolved grid pushes power even further
    val maxedAscended = ascendedHero.copy(
      unlockedNodeIds = ascendedHero.unlockedNodeIds + evolvedNodes.map { it.id }
    )
    val fullEvolvedStats = SphereGridCatalog.computeStats(maxedAscended, null)
    assertTrue(fullEvolvedStats.skillPowerMultiplier > originEvolvedStats.skillPowerMultiplier)
    assertTrue(fullEvolvedStats.atk > originEvolvedStats.atk)
    assertTrue(fullEvolvedStats.maxHp > originEvolvedStats.maxHp)
    assertTrue(fullEvolvedStats.unlockedAbilities.contains("Celestial Severance"))
  }

  @Test
  fun dungeonBiomesDifferentiateForestAndStoneFloorplans() {
    assertEquals(
      com.example.model.DungeonBiome.FOREST_GROVE,
      MysteryDungeonGenerator.biomeForTheme("Verdant Obelisk Depths")
    )
    assertEquals(
      com.example.model.DungeonBiome.AMBER_CLOCKWORK,
      MysteryDungeonGenerator.biomeForTheme("Vault of Shifting Amber")
    )
    assertEquals(
      com.example.model.DungeonBiome.FROST_CAVERN,
      MysteryDungeonGenerator.biomeForTheme("Frost-Etched Prism Hollow")
    )
    assertEquals(
      com.example.model.DungeonBiome.EMBER_CRUCIBLE,
      MysteryDungeonGenerator.biomeForTheme("Crucible of the Emberwyrm")
    )
    assertEquals(
      com.example.model.DungeonBiome.MIRROR_LABYRINTH,
      MysteryDungeonGenerator.biomeForTheme("Moonwell Mirror Labyrinth")
    )
    assertEquals(
      com.example.model.DungeonBiome.ASTRAL_SPIRE,
      MysteryDungeonGenerator.biomeForTheme("Obsidian Endless Spire")
    )
    assertEquals(
      com.example.model.DungeonBiome.STONE_CATACOMBS,
      MysteryDungeonGenerator.biomeForTheme("Smuggler's Under-Catacombs")
    )

    val forestSpots = MysteryDungeonGenerator.buildShrineClueSpots("r_1_2", 2, com.example.model.DungeonBiome.FOREST_GROVE)
    val stoneSpots = MysteryDungeonGenerator.buildShrineClueSpots("r_1_2", 2, com.example.model.DungeonBiome.STONE_CATACOMBS)
    assertEquals(5, forestSpots.size)
    assertEquals(3, forestSpots.count { it.hasClue })
    assertEquals(5, stoneSpots.size)
    assertEquals(3, stoneSpots.count { it.hasClue })
    assertNotEquals(forestSpots.map { it.label }, stoneSpots.map { it.label })
  }

  @Test
  fun uncappedLevelsBeyond99ScaleStatsAndPreserveAscension() {
    val allOriginIds = SphereGridCatalog.nodes.map { it.id } + SphereGridCatalog.skillUpgrades.map { it.id }
    val lv99Hero = HeroProfile(
      userId = "u_uncap_99",
      heroName = "Vex",
      heroClass = HeroClass.CHRONOMANCER.name,
      level = 99L,
      unlockedNodeIds = allOriginIds
    )
    val lv150Hero = lv99Hero.copy(level = 150L)

    val status150 = SphereGridCatalog.baseTreeCompletion(lv150Hero)
    assertTrue(status150.isMaxLevel99)
    assertTrue(status150.isTreeComplete)
    assertTrue(status150.canAscend)

    val stats99 = SphereGridCatalog.computeStats(lv99Hero, null)
    val stats150 = SphereGridCatalog.computeStats(lv150Hero, null)
    assertTrue("Expected uncapped Lv.150 HP > Lv.99 HP", stats150.maxHp > stats99.maxHp)
    assertTrue("Expected uncapped Lv.150 MAG > Lv.99 MAG", stats150.mag > stats99.mag)
  }

  @Test
  fun equipmentStartsAtCommonAndTriggersBreakthroughQuestsAcross70Tiers() {
    val starter = HeroProfile(userId = "u_eq_1", weaponTier = 1L, charmTier = 1L)
    val starterWeapon = com.example.model.GameWorldCatalog.weaponGearInfo(HeroClass.AETHERBLADE, starter.weaponTier)
    assertEquals(com.example.model.EquipmentQuality.COMMON, starterWeapon.quality)
    assertEquals(1, starterWeapon.subTier)
    assertEquals(70, starterWeapon.maxTotalTier)
    assertFalse(starterWeapon.awaitingQualityQuest)
    assertTrue(com.example.model.GameWorldCatalog.canDirectUpgradeGear(starter.weaponTier))
    assertEquals(null, com.example.model.GameWorldCatalog.breakthroughQuestFor(com.example.model.EquipmentSlot.WEAPON, starter.weaponTier))

    // Reaching Common Tier 10/10 blocks direct upgrades and triggers the Uncommon breakthrough quest
    val cappedCommon = starter.copy(weaponTier = 10L, charmTier = 20L)
    assertTrue(com.example.model.GameWorldCatalog.isAtQualityCap(cappedCommon.weaponTier))
    assertFalse(com.example.model.GameWorldCatalog.canDirectUpgradeGear(cappedCommon.weaponTier))
    val weaponQuest = com.example.model.GameWorldCatalog.breakthroughQuestFor(
      com.example.model.EquipmentSlot.WEAPON,
      cappedCommon.weaponTier
    )
    assertNotNull(weaponQuest)
    assertEquals(com.example.model.EquipmentQuality.COMMON, weaponQuest!!.fromQuality)
    assertEquals(com.example.model.EquipmentQuality.UNCOMMON, weaponQuest.toQuality)

    val charmQuest = com.example.model.GameWorldCatalog.breakthroughQuestFor(
      com.example.model.EquipmentSlot.CHARM,
      cappedCommon.charmTier
    )
    assertNotNull(charmQuest)
    assertEquals(com.example.model.EquipmentQuality.UNCOMMON, charmQuest!!.fromQuality)
    assertEquals(com.example.model.EquipmentQuality.RARE, charmQuest.toQuality)

    // TownActivityAdvisor hides uncompleted Quality Breakthrough Quests (only completed quests show in Live Quest Tracker)
    val directory = com.example.model.TownActivityAdvisor.buildTownDirectory(
      hero = cappedCommon,
      villagers = emptyList(),
      activeCreature = null,
      dynamicQuests = emptyList(),
      dynamicEvents = emptyList(),
      endgameState = com.example.data.EndgameProgressionState()
    )
    val qActions = directory.filter { it.kind == com.example.model.TownActionKind.QUALITY_QUEST }
    assertEquals(0, qActions.size)

    // Completing quest enters Uncommon Tier 1/10 (rank 11), and ceiling is Celestial Tier 10/10 (rank 70)
    val uncommonWeapon = com.example.model.GameWorldCatalog.weaponGearInfo(HeroClass.AETHERBLADE, 11L)
    assertEquals(com.example.model.EquipmentQuality.UNCOMMON, uncommonWeapon.quality)
    assertEquals(1, uncommonWeapon.subTier)
    assertTrue(com.example.model.GameWorldCatalog.canDirectUpgradeGear(11L))

    val celestialWeapon = com.example.model.GameWorldCatalog.weaponGearInfo(HeroClass.AETHERBLADE, 70L)
    assertEquals(com.example.model.EquipmentQuality.CELESTIAL, celestialWeapon.quality)
    assertEquals(10, celestialWeapon.subTier)
    assertTrue(com.example.model.GameWorldCatalog.isMaxEquipmentTier(70L))
    assertFalse(com.example.model.GameWorldCatalog.isAtQualityCap(70L))
    assertFalse(com.example.model.GameWorldCatalog.canDirectUpgradeGear(70L))
  }

  @Test
  fun hiddenObjectCatalogBuildsDetailedLeveledScenesWithDecoysAndDistinctShapes() {
    val themes = listOf(
      "Oakhaven Lantern Harbor" to com.example.model.HiddenSceneTheme.HARBOR,
      "Oakhaven Market Plaza" to com.example.model.HiddenSceneTheme.MARKET_PLAZA,
      "Scriptorium Archive" to com.example.model.HiddenSceneTheme.ARCHIVE
    )
    themes.forEach { (title, expectedTheme) ->
      val boardLv1 = com.example.model.HiddenObjectCatalog.buildBoard("q_$title", title, heroLevel = 1)
      val boardLv5 = com.example.model.HiddenObjectCatalog.buildBoard("q_$title", title, heroLevel = 5)
      val boardLv12 = com.example.model.HiddenObjectCatalog.buildBoard("q_$title", title, heroLevel = 12)

      assertEquals(expectedTheme, boardLv1.theme)
      assertEquals(6, boardLv1.targets.size)
      assertEquals(7, boardLv5.targets.size)
      assertEquals(8, boardLv12.targets.size)
      assertEquals(5, boardLv1.maxFocus)
      assertEquals(4, boardLv12.maxFocus)

      // Targets must have distinct shapes so silhouette & clue identification is unambiguous
      assertEquals(boardLv12.targets.size, boardLv12.targets.map { it.shape }.toSet().size)

      // Every scene has plenty of decoy props cleanly separated from target hitzones
      assertTrue("Expected >= 10 decoys for $title, found ${boardLv12.decoys.size}", boardLv12.decoys.size >= 10)
      boardLv12.decoys.forEach { decoy ->
        assertFalse(decoy.isTarget)
        boardLv12.targets.forEach { target ->
          val dist = kotlin.math.hypot(
            (target.xFraction - decoy.xFraction).toDouble(),
            (target.yFraction - decoy.yFraction).toDouble()
          )
          assertTrue("Decoy ${decoy.id} too close ($dist) to target ${target.id}", dist >= 0.095)
        }
      }
    }
  }

  @Test
  fun beginnerGuildQuestSplitIntoSupplyAndCombatTestWithSkillPlatformRating() {
    val starter = HeroProfile(
      userId = "u_skill_1",
      heroName = "Kael",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 1L,
      weaponTier = 1L,
      charmTier = 1L,
      unlockedNodeIds = listOf("ab_start")
    )
    assertFalse(GuildQuestCatalog.isBeginnerSupplyDone(starter))
    assertEquals(null, GuildQuestCatalog.recordedCombatRating(starter))

    val starterRating = SphereGridCatalog.evaluateSkillPlatform(starter, null)
    assertEquals(null, starterRating.dummyTrialRating)
    assertEquals(1, starterRating.unlockedSkillCount)
    assertEquals(com.example.model.MasteryStage.F, starterRating.overallRating.stage)

    // Combat Test StageRating progression (clean win boosts sub-levels above base score)
    val flawlessTrial = GuildQuestCatalog.computeCombatTestRating(
      remainingHp = 95,
      maxHp = 100,
      potionsUsed = 0,
      heroLevel = 1,
      platformScore = starterRating.totalScore
    )
    val bruisedTrial = GuildQuestCatalog.computeCombatTestRating(
      remainingHp = 20,
      maxHp = 100,
      potionsUsed = 2,
      heroLevel = 1,
      platformScore = starterRating.totalScore
    )
    assertTrue(flawlessTrial.rank > bruisedTrial.rank)
    assertEquals(com.example.model.MasterySubLevel.PEAK, flawlessTrial.subLevel)

    // Completing Part 1 keeps membership false until Part 2 (Dummy Combat Test) is passed
    val supplyDoneHero = starter.copy(
      unlockedNodeIds = starter.unlockedNodeIds + listOf(
        GuildQuestCatalog.activeToken("q_beginner_initiate"),
        GuildQuestCatalog.TOKEN_BEGINNER_SUPPLY_DONE
      )
    )
    assertTrue(GuildQuestCatalog.isBeginnerSupplyDone(supplyDoneHero))
    assertFalse(GuildQuestCatalog.isGuildMember(supplyDoneHero))

    val peakSss = com.example.model.StageRatingCatalog.fromStage(
      com.example.model.MasteryStage.SSS,
      com.example.model.MasterySubLevel.PEAK
    )
    // Advanced hero with Sphere Grid evolutions, drops, Epic gear, and SSS Peak Dummy appraisal
    val veteranHero = supplyDoneHero.copy(
      level = 8L,
      weaponTier = 35L,
      charmTier = 32L,
      blacksmithXp = 180L,
      unlockedNodeIds = listOf(
        "ab_start", "ab_str_1", "ab_skill_1", "ab_str_2", "apex_forgemaster",
        "upg_breaker_titan", "drop_skill_ab_phantom", "drop_skill_ab_crimson_vow", "beast_skill_cinder_roar",
        GuildQuestCatalog.TOKEN_GUILD_MEMBER,
        GuildQuestCatalog.doneToken("q_beginner_initiate"),
        GuildQuestCatalog.skillEvalToken(peakSss)
      )
    )
    assertEquals(peakSss, GuildQuestCatalog.recordedCombatRating(veteranHero))
    val veteranRating = SphereGridCatalog.evaluateSkillPlatform(
      profile = veteranHero,
      activeCreature = AetherCreature(id = "c_vet", customName = "Sol", bond = 80L),
      equippedPerk = com.example.model.GearPerkId.CHRONO_GALVANIZER,
      guildRank = com.example.model.GuildRank.VANGUARD
    )
    assertTrue(veteranRating.totalScore > starterRating.totalScore)
    assertTrue(veteranRating.unlockedSkillCount >= 6)
    assertTrue(veteranRating.overallRating.rank > starterRating.overallRating.rank)
  }

  @Test
  fun stageRatingLadderMapsFToSSSWithFourSubLevelsPerStage() {
    val all = com.example.model.StageRatingCatalog.allRatings
    assertEquals(36, all.size) // 9 stages (F, E, D, C, B, A, S, SS, SSS) x 4 sub-levels
    assertEquals("F • Low", all.first().shortLabel)
    assertEquals("SSS • Peak", all.last().shortLabel)

    // Verify F • Low -> Mid -> Late -> Peak -> E • Low progression
    assertEquals("F • Low", com.example.model.StageRatingCatalog.forProfessionXp(0L).shortLabel)
    assertEquals("F • Mid", com.example.model.StageRatingCatalog.forProfessionXp(40L).shortLabel)
    assertEquals("F • Late", com.example.model.StageRatingCatalog.forProfessionXp(80L).shortLabel)
    assertEquals("F • Peak", com.example.model.StageRatingCatalog.forProfessionXp(120L).shortLabel)
    assertEquals("E • Low", com.example.model.StageRatingCatalog.forProfessionXp(160L).shortLabel)

    // Peak sub-level summary explicitly indicates advancing to next letter stage
    val fPeak = com.example.model.StageRatingCatalog.fromStage(
      com.example.model.MasteryStage.F,
      com.example.model.MasterySubLevel.PEAK
    )
    assertEquals("E • Low", fPeak.nextRating()?.shortLabel)
    assertTrue(fPeak.nextAdvanceSummary().contains("Stage E"))

    // Legacy token compatibility maps cleanly into the new ladder
    val legacyHero = HeroProfile(
      userId = "u_legacy",
      unlockedNodeIds = listOf("skill_eval_S")
    )
    assertEquals("S • Low", GuildQuestCatalog.recordedCombatRating(legacyHero)?.shortLabel)
  }

  @Test
  fun randomStartingStageRollsVaryAndPersistSafely() {
    val rolls = (1L..30L).map { seed -> com.example.model.StageRatingCatalog.rollStartingStage(seed) }
    assertTrue("Expected rolls to stay within F..E stage range", rolls.all { it.rating.rank in 1..8 })
    assertTrue("Expected variety across starting stage ranks", rolls.map { it.rating.rank }.toSet().size >= 3)
    assertTrue("Expected variety across starting affinities", rolls.map { it.affinity }.toSet().size >= 3)

    val chosenRoll = com.example.model.StartingStageRoll(
      rating = com.example.model.StageRatingCatalog.fromStage(
        com.example.model.MasteryStage.E,
        com.example.model.MasterySubLevel.MID
      ),
      affinity = com.example.model.StartingStageAffinity.HIDDEN_PRODIGY
    )
    val tokens = com.example.model.StageRatingCatalog.buildStartingStageTokens(listOf("ab_start"), chosenRoll)
    val hero = HeroProfile(userId = "u_roll", heroName = "Finn", unlockedNodeIds = tokens)
    val resolved = com.example.model.StageRatingCatalog.resolveStartingStage(hero)
    assertEquals(chosenRoll.rating, resolved.rating)
    assertEquals(chosenRoll.affinity, resolved.affinity)

    // Legacy hero with no tokens resolves deterministically inside Stage F
    val legacy = HeroProfile(userId = "u_old", heroName = "Bram", unlockedNodeIds = listOf("ab_start"))
    val legA = com.example.model.StageRatingCatalog.resolveStartingStage(legacy)
    val legB = com.example.model.StageRatingCatalog.resolveStartingStage(legacy)
    assertEquals(legA, legB)
    assertEquals(com.example.model.MasteryStage.F, legA.rating.stage)
  }

  @Test
  fun skillsRespectMaximumStageCapsAndMapToDistinctBattleAnimations() {
    val maxedHero = HeroProfile(
      userId = "u_cap_test",
      heroName = "Sera",
      heroClass = HeroClass.AETHERBLADE.name,
      level = 99L,
      weaponTier = 55L,
      charmTier = 55L,
      blacksmithXp = 600L,
      unlockedNodeIds = listOf(
        "ab_start", "ab_str_1", "ab_skill_1", "ab_str_2", "nx_core", "apex_forgemaster",
        "upg_breaker_titan", "asc_cls_astral_valkyrie", "asc_av_apex",
        com.example.model.StageRatingCatalog.PREFIX_INIT_STAGE + "4",
        com.example.model.StageRatingCatalog.PREFIX_INIT_AFFINITY + "steady"
      )
    )
    val starterCap = SphereGridCatalog.evaluateIndividualSkill(maxedHero, baseRank = 1, maxStageRank = 16)
    assertTrue("Starter skill should hit its C • Peak ceiling at Lv.99", starterCap.isAtMaxCap)
    assertEquals(16, starterCap.currentRating.rank)
    assertEquals("C • Peak", starterCap.maxRating.shortLabel)

    val apexNode = SphereGridCatalog.findNode("asc_av_apex")!!
    val apexMax = SphereGridCatalog.maxStageRankForNode(apexNode)
    assertEquals(36, apexMax) // SSS • Peak ceiling for ascended apex arts
    assertTrue(apexMax > SphereGridCatalog.maxStageRankForNode(SphereGridCatalog.findNode("ab_start")!!))

    val beast = AetherCreature(id = "c_b", customName = "Spark", element = "EMBER", abilityName = "Ember Dash", bond = 60L)
    val battleSkills = SphereGridCatalog.buildBattleSkills(maxedHero, beast)
    assertTrue(battleSkills.size >= 5)
    assertTrue(battleSkills.any { it.isBeastCommand && it.animationStyle == com.example.model.BattleAnimationStyle.BEAST_ASSIST })
    assertTrue("Expected at least 3 distinct battle animation styles", battleSkills.map { it.animationStyle }.toSet().size >= 3)
  }

  @Test
  fun academyQuizMatchesAllHousesAndGatesGuildUntilGraduation() {
    val solarisAnswers = mapOf(
      "q_door" to "door_force",
      "q_evening" to "eve_forge",
      "q_rival" to "rival_charge",
      "q_relic" to "relic_weapon",
      "q_legacy" to "leg_champion"
    )
    val lyceumAnswers = mapOf(
      "q_door" to "door_glyphs",
      "q_evening" to "eve_observatory",
      "q_rival" to "rival_read",
      "q_relic" to "relic_inscribe",
      "q_legacy" to "leg_sage"
    )
    val verdantAnswers = mapOf(
      "q_door" to "door_nature",
      "q_evening" to "eve_greenhouse",
      "q_rival" to "rival_team",
      "q_relic" to "relic_brew",
      "q_legacy" to "leg_warden"
    )
    assertEquals(com.example.model.AcademyHouse.SOLARIS_VANGUARD, com.example.model.AcademyCatalog.scoreQuiz(solarisAnswers))
    assertEquals(com.example.model.AcademyHouse.AETHER_LYCEUM, com.example.model.AcademyCatalog.scoreQuiz(lyceumAnswers))
    assertEquals(com.example.model.AcademyHouse.VERDANT_COLLEGIUM, com.example.model.AcademyCatalog.scoreQuiz(verdantAnswers))

    val freshHero = HeroProfile(userId = "u_acad_1", heroName = "Mira", unlockedNodeIds = listOf("ab_start"))
    assertTrue(com.example.model.AcademyCatalog.needsAcademySorting(freshHero))
    assertFalse(com.example.model.AcademyCatalog.shouldShowAcademyTutorial(freshHero))
    assertFalse(com.example.model.AcademyCatalog.isGuildUnlocked(freshHero))

    val enrolledTokens = com.example.model.AcademyCatalog.buildEnrollTokens(
      freshHero.unlockedNodeIds,
      com.example.model.AcademyHouse.SOLARIS_VANGUARD
    )
    val enrolledHero = freshHero.copy(unlockedNodeIds = enrolledTokens)
    assertFalse(com.example.model.AcademyCatalog.needsAcademySorting(enrolledHero))
    assertTrue(com.example.model.AcademyCatalog.shouldShowAcademyTutorial(enrolledHero))
    assertFalse(com.example.model.AcademyCatalog.isGuildUnlocked(enrolledHero))

    // Academy passive stat bonuses are reflected in SphereGridCatalog.computeStats
    val baseStats = SphereGridCatalog.computeStats(freshHero, null)
    val enrolledStats = SphereGridCatalog.computeStats(enrolledHero, null)
    assertTrue(enrolledStats.maxHp > baseStats.maxHp)
    assertTrue(enrolledStats.atk > baseStats.atk)

    // Complete all 6 lessons and graduate -> Guild unlocked!
    var stepTokens = enrolledHero.unlockedNodeIds
    com.example.model.AcademyTutorialStep.entries.forEach { step ->
      stepTokens = com.example.model.AcademyCatalog.buildStepDoneTokens(stepTokens, step)
    }
    val allDoneStatus = com.example.model.AcademyCatalog.tutorialStatus(enrolledHero.copy(unlockedNodeIds = stepTokens))
    assertTrue(allDoneStatus.allLessonsDone)
    assertEquals(6, allDoneStatus.totalSteps)

    val graduatedHero = enrolledHero.copy(
      unlockedNodeIds = com.example.model.AcademyCatalog.buildGraduationTokens(stepTokens)
    )
    assertTrue(com.example.model.AcademyCatalog.isGraduated(graduatedHero))
    assertTrue(com.example.model.AcademyCatalog.isGuildUnlocked(graduatedHero))
    assertFalse(com.example.model.AcademyCatalog.shouldShowAcademyTutorial(graduatedHero))

    // Legacy Guild members keep full Guild access and skip Academy sorting
    val legacyMember = HeroProfile(
      userId = "u_legacy_guild",
      unlockedNodeIds = listOf("ab_start", GuildQuestCatalog.TOKEN_GUILD_MEMBER)
    )
    assertFalse(com.example.model.AcademyCatalog.needsAcademySorting(legacyMember))
    assertTrue(com.example.model.AcademyCatalog.isGuildUnlocked(legacyMember))
  }

  @Test
  fun beastMergeGrantsDoubleResonanceForSameSpeciesAndScalesCrossTypes() {
    val primaryEmber = AetherCreature(
      id = "b1", speciesId = "ember_fox", customName = "Cinder", epithet = "Wild Spark",
      element = "EMBER", level = 3L, bond = 40L, baseAtk = 14L, baseDef = 10L, baseSpd = 12L
    )
    val sameSpeciesDonor = AetherCreature(
      id = "b2", speciesId = "ember_fox", customName = "Flare", epithet = "Wild Spark",
      element = "EMBER", level = 3L, bond = 20L, baseAtk = 14L, baseDef = 10L, baseSpd = 12L
    )
    val sameElementDonor = AetherCreature(
      id = "b3", speciesId = "lava_drake", customName = "Pyre", epithet = "Scale Pup",
      element = "EMBER", level = 3L, bond = 20L, baseAtk = 14L, baseDef = 10L, baseSpd = 12L
    )
    val crossTypeDonor = AetherCreature(
      id = "b4", speciesId = "tide_otter", customName = "Ripple", epithet = "Stream Scout",
      element = "TIDE", level = 3L, bond = 20L, baseAtk = 14L, baseDef = 10L, baseSpd = 12L
    )

    val sameSpeciesPreview = com.example.model.AcademyCatalog.computeBeastMerge(primaryEmber, sameSpeciesDonor)
    val sameElementPreview = com.example.model.AcademyCatalog.computeBeastMerge(primaryEmber, sameElementDonor)
    val crossTypePreview = com.example.model.AcademyCatalog.computeBeastMerge(primaryEmber, crossTypeDonor)

    assertTrue(sameSpeciesPreview.sameSpecies)
    assertTrue(sameSpeciesPreview.newEpithet.contains("[Resonant]"))
    assertTrue(sameSpeciesPreview.atkGain > sameElementPreview.atkGain)
    assertTrue(sameElementPreview.atkGain > crossTypePreview.atkGain)
    assertTrue(sameSpeciesPreview.bondGain > sameElementPreview.bondGain)
    assertTrue(sameElementPreview.bondGain > crossTypePreview.bondGain)
    assertTrue(sameSpeciesPreview.tamingXpGain > crossTypePreview.tamingXpGain)
  }

  @Test
  fun academyEnforcesSequentialQuestsAndTailorsGraduationPrizeToDevelopment() {
    val enrolledHero = HeroProfile(
      userId = "u_seq_1",
      heroName = "Pip",
      unlockedNodeIds = com.example.model.AcademyCatalog.buildEnrollTokens(
        listOf("ab_start"),
        com.example.model.AcademyHouse.SOLARIS_VANGUARD
      )
    )
    assertEquals(3, com.example.model.AcademyCatalog.uiTourCards.size)
    assertTrue(com.example.model.AcademyTeacher.NAME.contains("Barnaby Quibble"))

    val initialStatus = com.example.model.AcademyCatalog.tutorialStatus(enrolledHero)
    assertTrue(initialStatus.isStepUnlocked(com.example.model.AcademyTutorialStep.EXPLORE_UI))
    assertFalse(initialStatus.isStepUnlocked(com.example.model.AcademyTutorialStep.BEGINNER_PROFESSION))
    assertFalse(initialStatus.isStepUnlocked(com.example.model.AcademyTutorialStep.BEGINNER_ARENA))

    val afterUiHero = enrolledHero.copy(
      unlockedNodeIds = com.example.model.AcademyCatalog.buildStepDoneTokens(
        enrolledHero.unlockedNodeIds,
        com.example.model.AcademyTutorialStep.EXPLORE_UI
      )
    )
    val step2Status = com.example.model.AcademyCatalog.tutorialStatus(afterUiHero)
    assertTrue(step2Status.isStepUnlocked(com.example.model.AcademyTutorialStep.BEGINNER_PROFESSION))
    assertFalse(step2Status.isStepUnlocked(com.example.model.AcademyTutorialStep.SPHERE_GRID_LESSON))

    // Tailored graduation prize adapts to each hero's development path
    val smithHero = afterUiHero.copy(blacksmithXp = 40L, weaponTier = 1L)
    val smithPrize = com.example.model.AcademyCatalog.computeGraduationPrize(smithHero)
    assertEquals(com.example.model.AcademyPrizeArchetype.FORGE_SPARK, smithPrize.archetype)
    assertEquals(1L, smithPrize.weaponTierBoost)

    val alchHero = afterUiHero.copy(alchemyXp = 45L)
    val alchPrize = com.example.model.AcademyCatalog.computeGraduationPrize(alchHero)
    assertEquals(com.example.model.AcademyPrizeArchetype.ALCHEMIST_SATCHEL, alchPrize.archetype)
    assertTrue(alchPrize.potions >= 4L)

    val runeHero = afterUiHero.copy(runeXp = 50L, charmTier = 1L)
    val runePrize = com.example.model.AcademyCatalog.computeGraduationPrize(runeHero)
    assertEquals(com.example.model.AcademyPrizeArchetype.RUNE_CHEAT_SHEET, runePrize.archetype)
    assertEquals(1L, runePrize.charmTierBoost)

    val tamerHero = afterUiHero.copy(tamingXp = 30L)
    val bondedBeast = AetherCreature(id = "cb", customName = "Moss", bond = 60L)
    val tamerPrize = com.example.model.AcademyCatalog.computeGraduationPrize(tamerHero, listOf(bondedBeast))
    assertEquals(com.example.model.AcademyPrizeArchetype.TAMER_CHAOS_KIT, tamerPrize.archetype)
    assertTrue(tamerPrize.activeCreatureBondBoost > 0L)
  }

  @Test
  fun academyTeacherReactsDifferentlyByCompletionSpeedAndPersistsPaceTokens() {
    val uiStep = com.example.model.AcademyTutorialStep.EXPLORE_UI
    assertEquals(com.example.model.AcademyPaceTier.BLITZ, com.example.model.AcademyCatalog.classifyStepPace(uiStep, 8))
    assertEquals(com.example.model.AcademyPaceTier.STEADY, com.example.model.AcademyCatalog.classifyStepPace(uiStep, 30))
    assertEquals(com.example.model.AcademyPaceTier.SLOW, com.example.model.AcademyCatalog.classifyStepPace(uiStep, 90))

    // Every tutorial step has 3 distinct funny lines across BLITZ / STEADY / SLOW
    com.example.model.AcademyTutorialStep.entries.forEach { step ->
      val fast = step.reactionFor(com.example.model.AcademyPaceTier.BLITZ, 5).speech
      val steady = step.reactionFor(com.example.model.AcademyPaceTier.STEADY, step.fastMaxSec + 5).speech
      val slow = step.reactionFor(com.example.model.AcademyPaceTier.SLOW, step.steadyMaxSec + 30).speech
      assertNotEquals("Step $step fast vs steady should differ", fast, steady)
      assertNotEquals("Step $step steady vs slow should differ", steady, slow)
      assertNotEquals("Step $step fast vs slow should differ", fast, slow)
    }

    // Pace tokens persist cleanly inside HeroProfile.unlockedNodeIds and feed overallPace
    var tokens = com.example.model.AcademyCatalog.buildEnrollTokens(
      listOf("ab_start"),
      com.example.model.AcademyHouse.AETHER_LYCEUM
    )
    tokens = com.example.model.AcademyCatalog.buildStepDoneTokens(
      tokens,
      com.example.model.AcademyTutorialStep.EXPLORE_UI,
      com.example.model.AcademyPaceTier.BLITZ
    )
    tokens = com.example.model.AcademyCatalog.buildStepDoneTokens(
      tokens,
      com.example.model.AcademyTutorialStep.BEGINNER_PROFESSION,
      com.example.model.AcademyPaceTier.BLITZ
    )
    val fastHero = HeroProfile(userId = "u_fast", unlockedNodeIds = tokens)
    val fastStatus = com.example.model.AcademyCatalog.tutorialStatus(fastHero)
    assertEquals(com.example.model.AcademyPaceTier.BLITZ, fastStatus.stepPaces[com.example.model.AcademyTutorialStep.EXPLORE_UI])
    assertEquals(com.example.model.AcademyPaceTier.BLITZ, fastStatus.overallPace)

    val prize = com.example.model.AcademyCatalog.computeGraduationPrize(fastHero)
    val blitzSpeech = com.example.model.AcademyCatalog.overallGraduationSpeech(prize, com.example.model.AcademyPaceTier.BLITZ)
    val slowSpeech = com.example.model.AcademyCatalog.overallGraduationSpeech(prize, com.example.model.AcademyPaceTier.SLOW)
    assertNotEquals(blitzSpeech, slowSpeech)
  }

  @Test
  fun guildCastHasDistinctVoicesOpinionatedResponsesAndRuleBasedSummons() {
    val cast = com.example.model.GuildCastCatalog.characters
    assertEquals(5, cast.size)

    // Every character must have a distinct voice profile (rate + pitch combo)
    val voiceKeys = cast.map { "${it.voiceProfile.speechRate}:${it.voiceProfile.pitch}" }.toSet()
    assertEquals("Every Guild character must have a unique voice profile", 5, voiceKeys.size)

    // Grandmaster Rowan Vance carries the sovereign aura
    val rowan = com.example.model.GuildCastCatalog.profileFor(com.example.model.GuildCharacterId.ROWAN_VANCE)
    assertTrue(rowan.auraEnabled)
    assertTrue(cast.filterNot { it.id == rowan.id }.none { it.auraEnabled })

    // Opinionated registration line differs between BLITZ and SLOW Academy arrivals
    val blitzTokens = com.example.model.AcademyCatalog.buildStepDoneTokens(
      com.example.model.AcademyCatalog.buildEnrollTokens(listOf("ab_start"), com.example.model.AcademyHouse.SOLARIS_VANGUARD),
      com.example.model.AcademyTutorialStep.EXPLORE_UI,
      com.example.model.AcademyPaceTier.BLITZ
    )
    val slowTokens = com.example.model.AcademyCatalog.buildStepDoneTokens(
      com.example.model.AcademyCatalog.buildEnrollTokens(listOf("ab_start"), com.example.model.AcademyHouse.SOLARIS_VANGUARD),
      com.example.model.AcademyTutorialStep.EXPLORE_UI,
      com.example.model.AcademyPaceTier.SLOW
    )
    val blitzArriver = HeroProfile(userId = "g1", heroName = "Kai", unlockedNodeIds = blitzTokens)
    val slowArriver = HeroProfile(userId = "g2", heroName = "Kai", unlockedNodeIds = slowTokens)

    val evelynBlitz = com.example.model.GuildCastCatalog.opinionatedRegistrationLine(
      com.example.model.GuildCharacterId.EVELYN_MERCER,
      blitzArriver
    )
    val evelynSlow = com.example.model.GuildCastCatalog.opinionatedRegistrationLine(
      com.example.model.GuildCharacterId.EVELYN_MERCER,
      slowArriver
    )
    assertNotEquals(evelynBlitz, evelynSlow)

    // Intake summons fires for unregistered arrivals and clears once claimed
    val intakeSummons = com.example.model.GuildCastCatalog.evaluateGuildSummons(blitzArriver, emptyList())
    assertTrue(intakeSummons.any { it.id == "evelyn_intake" })
    val afterIntake = blitzArriver.copy(
      unlockedNodeIds = com.example.model.GuildCastCatalog.buildSummonDoneTokens(blitzArriver.unlockedNodeIds, "evelyn_intake")
    )
    assertFalse(com.example.model.GuildCastCatalog.evaluateGuildSummons(afterIntake, emptyList()).any { it.id == "evelyn_intake" })

    // Stage S combat rating vs Stage F produces different opinionated remarks
    val stageS = com.example.model.StageRatingCatalog.fromStage(com.example.model.MasteryStage.S, com.example.model.MasterySubLevel.MID)
    val stageF = com.example.model.StageRatingCatalog.fromStage(com.example.model.MasteryStage.F, com.example.model.MasterySubLevel.LOW)
    val prodigy = HeroProfile(
      userId = "g3",
      heroName = "Nova",
      level = 4L,
      weaponTier = 10L, // at Common quality cap -> triggers Garruk!
      blacksmithXp = 0L,
      dungeonsCleared = 1L,
      unlockedNodeIds = listOf(
        "ab_start",
        GuildQuestCatalog.TOKEN_GUILD_MEMBER,
        GuildQuestCatalog.TOKEN_BEGINNER_SUPPLY_DONE,
        GuildQuestCatalog.doneToken("q_beginner_initiate"),
        GuildQuestCatalog.doneToken("q_town_match_apothecary"),
        GuildQuestCatalog.skillEvalToken(stageS)
      )
    )
    val rookie = prodigy.copy(
      dungeonsCleared = 0L,
      unlockedNodeIds = listOf(
        "ab_start",
        GuildQuestCatalog.TOKEN_GUILD_MEMBER,
        GuildQuestCatalog.TOKEN_BEGINNER_SUPPLY_DONE,
        GuildQuestCatalog.skillEvalToken(stageF)
      )
    )
    assertNotEquals(
      com.example.model.GuildCastCatalog.opinionatedRegistrationLine(com.example.model.GuildCharacterId.EVELYN_MERCER, prodigy),
      com.example.model.GuildCastCatalog.opinionatedRegistrationLine(com.example.model.GuildCharacterId.EVELYN_MERCER, rookie)
    )

    // Prodigy triggers Seraphina test audit, Lyra honors summons, Garruk cap warning, and Rowan Sovereign Audience
    val prodigySummons = com.example.model.GuildCastCatalog.evaluateGuildSummons(prodigy, emptyList()).map { it.id }.toSet()
    assertTrue(prodigySummons.contains("seraphina_audit"))
    assertTrue(prodigySummons.contains("lyra_combat_summons"))
    assertTrue(prodigySummons.contains("garruk_forge_call"))
    assertTrue(prodigySummons.contains("rowan_sovereign_audience"))

    // All 5 Guild characters + Professor Quibble produce distinct, circumstance-aware unhinged jokes
    val guildJokes = cast.map {
      com.example.model.GuildCastCatalog.unhingedJoke(it.id, prodigy, emptyList(), variantSeed = 0)
    }
    assertEquals(5, guildJokes.toSet().size)
    assertTrue(guildJokes.all { it.isNotBlank() })

    val brokeHero = rookie.copy(gold = 10L)
    assertNotEquals(
      com.example.model.GuildCastCatalog.unhingedJoke(com.example.model.GuildCharacterId.EVELYN_MERCER, prodigy, emptyList(), 0),
      com.example.model.GuildCastCatalog.unhingedJoke(com.example.model.GuildCharacterId.EVELYN_MERCER, brokeHero, emptyList(), 0)
    )

    val quibbleSolaris = com.example.model.AcademyTeacher.unhingedJokeFor(
      house = com.example.model.AcademyHouse.SOLARIS_VANGUARD,
      pace = com.example.model.AcademyPaceTier.BLITZ,
      gold = 50L,
      completedLessons = 2,
      variantSeed = 0
    )
    val quibbleLyceum = com.example.model.AcademyTeacher.unhingedJokeFor(
      house = com.example.model.AcademyHouse.AETHER_LYCEUM,
      pace = com.example.model.AcademyPaceTier.SLOW,
      gold = 50L,
      completedLessons = 2,
      variantSeed = 0
    )
    assertNotEquals(quibbleSolaris, quibbleLyceum)
    assertTrue(quibbleSolaris.isNotBlank() && quibbleLyceum.isNotBlank())
  }

  @Test
  fun loadingTipsCatalogProvidesDistinctQuipsAndTipsForTransitions() {
    val academySlide0 = com.example.model.LoadingTipsCatalog.slideFor(
      com.example.model.LoadingTransitionContext.ACADEMY_TO_GUILD,
      seed = 0
    )
    val academySlide1 = com.example.model.LoadingTipsCatalog.slideFor(
      com.example.model.LoadingTransitionContext.ACADEMY_TO_GUILD,
      seed = 1
    )
    val guildSlide0 = com.example.model.LoadingTipsCatalog.slideFor(
      com.example.model.LoadingTransitionContext.OPENING_GUILD,
      seed = 0
    )
    assertNotEquals(academySlide0.quip.id, academySlide1.quip.id)
    assertNotEquals(academySlide0.tip.id, academySlide1.tip.id)
    assertTrue(academySlide0.quip.line.isNotBlank() && academySlide0.tip.tip.isNotBlank())
    assertTrue(guildSlide0.quip.line.isNotBlank() && guildSlide0.tip.tip.isNotBlank())
    assertTrue(com.example.model.LoadingTipsCatalog.tips.size >= 6)
    assertTrue(com.example.model.LoadingTipsCatalog.quips.any { it.auraEnabled })
  }

  @Test
  fun neuralCharacterVoicesHaveUniqueActorsAndDecodePcmAndWavCleanly() {
    // 6 distinct Gemini prebuilt voice actors across Professor Quibble + 5 Guild characters
    val guildVoices = com.example.model.GuildCastCatalog.characters.map { it.voiceProfile.prebuiltVoiceName }
    val allVoices = guildVoices + com.example.audio.TeacherVoicePlayer.VOICE_NAME
    assertEquals(6, allVoices.toSet().size)
    assertTrue(com.example.model.GuildCastCatalog.characters.all { it.voiceProfile.actingDirection.isNotBlank() })

    // Inline prompt structure uses #### TRANSCRIPT so directions aren't read aloud
    val prompt = com.example.audio.NeuralVoiceCodec.buildTtsPrompt(
      "Dry British wit",
      "Stand on the chalk line — no blinking!"
    )
    assertTrue(prompt.contains("#### TRANSCRIPT"))
    assertTrue(prompt.contains("Stand on the chalk line"))
    assertFalse(prompt.contains("—"))

    // Raw LINEAR16 PCM decoding respects sample rate from mimeType
    val rawPcm = ByteArray(100) { (it % 120).toByte() }
    val decodedRaw = com.example.audio.NeuralVoiceCodec.decodeToPcm(rawPcm, "audio/L16;codec=pcm;rate=24000")
    assertNotNull(decodedRaw)
    assertEquals(24_000, decodedRaw!!.sampleRateHz)
    assertEquals(100, decodedRaw.pcmBytes.size)

    // RIFF/WAV decoding extracts header sample rate and skips header bytes
    val wavBytes = ByteArray(44 + 64)
    val wavBuf = java.nio.ByteBuffer.wrap(wavBytes).order(java.nio.ByteOrder.LITTLE_ENDIAN)
    "RIFF".toByteArray().copyInto(wavBytes, 0)
    wavBuf.putInt(4, 36 + 64)
    "WAVE".toByteArray().copyInto(wavBytes, 8)
    "fmt ".toByteArray().copyInto(wavBytes, 12)
    wavBuf.putInt(16, 16)
    wavBuf.putShort(20, 1)
    wavBuf.putShort(22, 1)
    wavBuf.putInt(24, 16_000)
    wavBuf.putInt(28, 32_000)
    wavBuf.putShort(32, 2)
    wavBuf.putShort(34, 16)
    "data".toByteArray().copyInto(wavBytes, 36)
    wavBuf.putInt(40, 64)
    val decodedWav = com.example.audio.NeuralVoiceCodec.decodeToPcm(wavBytes, "audio/wav")
    assertNotNull(decodedWav)
    assertEquals(16_000, decodedWav!!.sampleRateHz)
    assertEquals(64, decodedWav.pcmBytes.size)

    // Cache keys differentiate speakers and lines deterministically
    val k1 = com.example.audio.NeuralVoiceCodec.cacheKey("Kore", "Dry wit", "Hello")
    val k2 = com.example.audio.NeuralVoiceCodec.cacheKey("Charon", "Sovereign", "Hello")
    val k3 = com.example.audio.NeuralVoiceCodec.cacheKey("Kore", "Dry wit", "Hello")
    assertEquals(k1, k3)
    assertNotEquals(k1, k2)
  }

  @Test
  fun watchMasterMiniGamesHaveCalmPacingSolvableRunesAndRewardGuides() {
    val rules = com.example.ui.screens.MasterMiniGameRules

    // Hammer sweep & heartbeat pulse stay readable even at Lv.20 and slow further in Slow Mo
    for (lvl in listOf(1, 5, 10, 20)) {
      val hammerNormal = rules.blacksmithHammerSweepMs(lvl, slowMotion = false)
      val hammerSlow = rules.blacksmithHammerSweepMs(lvl, slowMotion = true)
      assertTrue("Hammer sweep should stay >= 1650ms at Lv.$lvl", hammerNormal >= 1650)
      assertTrue("Slow Mo hammer must be slower than normal", hammerSlow > hammerNormal)

      val pulseNormal = rules.beastPulseDurationMs(lvl, slowMotion = false)
      val pulseSlow = rules.beastPulseDurationMs(lvl, slowMotion = true)
      assertTrue("Heartbeat pulse should stay >= 1800ms at Lv.$lvl", pulseNormal >= 1800)
      assertTrue("Slow Mo pulse must be slower than normal", pulseSlow > pulseNormal)

      val decayNormal = rules.blacksmithHeatDecayPerTick(lvl, slowMotion = false)
      val decaySlow = rules.blacksmithHeatDecayPerTick(lvl, slowMotion = true)
      assertTrue("Heat decay should stay gentle", decayNormal <= 0.015f)
      assertTrue("Slow Mo heat decay should be gentler", decaySlow < decayNormal)

      // Rune rotation limit must ALWAYS be >= exact mathematical minimum moves
      val minMoves = rules.runeMinMoves(startInner = 2, startMiddle = 1, startOuter = 3)
      assertEquals(7, minMoves)
      val parLimit = rules.runeRotationLimit(lvl, startInner = 2, startMiddle = 1, startOuter = 3)
      assertTrue("Rune par limit ($parLimit) must be solvable (>= $minMoves) at Lv.$lvl", parLimit >= minMoves)
    }

    // Sweet spot & heartbeat band checks match exact documented windows
    assertTrue(rules.isBlacksmithSweetSpot(0.50f))
    assertFalse(rules.isBlacksmithSweetSpot(0.10f))
    assertTrue(rules.isInHeartbeatBand(0.62f))
    assertFalse(rules.isInHeartbeatBand(0.25f))

    // Every profession exposes a clear 3-tier reward guide (1/3, 2/3, 3/3) and pro tip
    com.example.model.ProfessionType.entries.forEach { prof ->
      val tiers = rules.rewardTiersFor(prof)
      assertEquals(listOf("1/3", "2/3", "3/3"), tiers.map { it.tierLabel })
      assertTrue(tiers.all { it.requirement.isNotBlank() && it.rewardSummary.isNotBlank() })
      assertTrue(rules.masterTipFor(prof).isNotBlank())
    }
  }

  @Test
  fun finalFantasyActionCombatEngineSupportsAtbStaggerParryAndLimitBreaks() {
    val engine = com.example.model.FfActionCombatEngine

    // Dual ATB bar tracking (2 segments of 50)
    assertEquals(0, engine.availableAtbBars(0f))
    assertEquals(0, engine.availableAtbBars(49.9f))
    assertEquals(1, engine.availableAtbBars(50f))
    assertEquals(2, engine.availableAtbBars(100f))
    assertTrue(engine.atbFillPerSec(20) > engine.atbFillPerSec(8))

    // All 4 hero classes have bespoke Limit Breaks
    com.example.model.HeroClass.entries.forEach { hc ->
      val lb = engine.limitBreakFor(hc)
      assertTrue(lb.name.isNotBlank())
      assertTrue(lb.hitCount >= 2)
      assertTrue(lb.staggerGain >= 30f)
    }

    // All 4 Arena rivals expose malicious warrior insight profiles with distinct weaknesses
    val arenaProfiles = com.example.model.GameWorldCatalog.arenaRivals.map { rival ->
      engine.resolveFoeTactics(rival.name, isArena = true, isBoss = false)
    }
    assertTrue(arenaProfiles.all { it.isMaliciousArenaWarrior })
    assertTrue(arenaProfiles.all { it.insightSummary.isNotBlank() && it.parryTip.isNotBlank() })
    assertTrue(arenaProfiles.all { it.weakness != it.resistance })

    // Stagger Break triggers at 100 and increases damage cleanly
    val vance = engine.resolveFoeTactics("Vance the Spark", isArena = true, isBoss = false)
    val notBroken = engine.advanceStagger(current = 60f, delta = 25f, alreadyStaggered = false)
    assertFalse(notBroken.triggeredBreak)
    assertEquals(85f, notBroken.newValue, 0.01f)
    val broken = engine.advanceStagger(current = 85f, delta = 30f, alreadyStaggered = false)
    assertTrue(broken.triggeredBreak)
    assertEquals(100f, broken.newValue, 0.01f)

    // Elemental weakness deals more damage and stagger than resistance
    val rng1 = kotlin.random.Random(42)
    val rng2 = kotlin.random.Random(42)
    val weakHit = engine.computeSkillHit(
      offensiveStat = 40,
      powerMultiplier = 1.4f,
      skillElement = vance.weakness,
      isAtMaxCap = false,
      foeDef = 10,
      tactics = vance,
      isStaggered = false,
      isScanned = true,
      rng = rng1
    )
    val resistHit = engine.computeSkillHit(
      offensiveStat = 40,
      powerMultiplier = 1.4f,
      skillElement = vance.resistance,
      isAtMaxCap = false,
      foeDef = 10,
      tactics = vance,
      isStaggered = false,
      isScanned = true,
      rng = rng2
    )
    assertTrue(weakHit.isWeakness && resistHit.isResisted)
    assertTrue(weakHit.damage > resistHit.damage)
    assertTrue(weakHit.staggerGain > resistHit.staggerGain)

    // Perfect Parry sharply negates incoming damage compared to unguarded hit
    val unguardedDmg = engine.computeIncomingEnemyDamage(
      foeAtk = 40, heroDef = 10, phaseTwo = false, isTrainingDummy = false,
      perfectParry = false, dodging = false, rng = kotlin.random.Random(7)
    )
    val parryDmg = engine.computeIncomingEnemyDamage(
      foeAtk = 40, heroDef = 10, phaseTwo = false, isTrainingDummy = false,
      perfectParry = true, dodging = false, rng = kotlin.random.Random(7)
    )
    assertTrue("Parry ($parryDmg) must massively reduce damage vs unguarded ($unguardedDmg)", parryDmg < unguardedDmg / 4)

    // Multi-hit Limit Break returns expected hit count & escalates damage on staggered foes
    val lbSpec = engine.limitBreakFor(com.example.model.HeroClass.AETHERBLADE)
    val lbNormal = engine.computeLimitHitDamages(lbSpec, 45, 30, 10, vance, isStaggered = false, rng = kotlin.random.Random(11))
    val lbBreak = engine.computeLimitHitDamages(lbSpec, 45, 30, 10, vance, isStaggered = true, rng = kotlin.random.Random(11))
    assertEquals(lbSpec.hitCount, lbNormal.size)
    assertTrue(lbBreak.sum() > lbNormal.sum())

    // Battle Rank scaling rewards combo, parries, and breaks
    assertTrue(engine.battleRankFor(maxCombo = 12, perfectParries = 2, breaksTriggered = 2).startsWith("S"))
    assertTrue(engine.battleRankFor(maxCombo = 2, perfectParries = 0, breaksTriggered = 0).startsWith("C"))
  }

  @Test
  fun livingTownEcosystemHasUniqueVoicesGatherNodesCraftingAndTutorialChapters() {
    // 1. Verify all 18 Gemini prebuilt neural voices are 100% unique (zero collisions!)
    val academyVoice = listOf("Puck")
    val guildVoices = com.example.model.GuildCastCatalog.characters.map { it.voiceProfile.prebuiltVoiceName }
    val townNpcVoices = com.example.model.LivingTownEcosystemCatalog.townNpcs.map { it.prebuiltVoiceName }
    val rivalVoices = com.example.model.LivingTownEcosystemCatalog.arenaRivalVoices.values.map { it.prebuiltVoiceName }

    val allVoices = academyVoice + guildVoices + townNpcVoices + rivalVoices
    assertEquals(1, academyVoice.size)
    assertEquals(5, guildVoices.size)
    assertEquals(8, townNpcVoices.size)
    assertEquals(4, rivalVoices.size)
    assertEquals(
      "Expected all 18 neural voices across Academy, Guild, Town & Arena to be unique: $allVoices",
      18,
      allVoices.toSet().size
    )

    // 2. Gather nodes & weather bonus cycle cover every day phase
    assertEquals(6, com.example.model.LivingTownEcosystemCatalog.gatherNodes.size)
    com.example.model.TownDayPhase.entries.forEach { phase ->
      val w0 = com.example.model.WorldWeather.forPhaseAndTick(phase, 0)
      val w1 = com.example.model.WorldWeather.forPhaseAndTick(phase, 1)
      assertNotEquals("Each day phase should rotate weather", w0, w1)
    }

    // 3. Crafting check accurately distinguishes affordable vs depleted inventories + store pricing
    val elixirRecipe = com.example.model.LivingTownEcosystemCatalog.craftRecipes.first { it.id == "wc_elixir" }
    val starterInv = mapOf(
      com.example.model.WorldMaterial.DEW_PETAL to 2,
      com.example.model.WorldMaterial.STARLIGHT_MOSS to 1
    )
    assertTrue(com.example.model.LivingTownEcosystemCatalog.canCraft(starterInv, elixirRecipe))
    assertFalse(com.example.model.LivingTownEcosystemCatalog.canCraft(emptyMap(), elixirRecipe))
    assertTrue(com.example.model.LivingTownEcosystemCatalog.storeCostFor(elixirRecipe) > 0L)

    // Gold parcel can only be crafted from world materials, not purchased with gold
    val parcelRecipe = com.example.model.LivingTownEcosystemCatalog.craftRecipes.first { it.id == "wc_guild_parcel" }
    assertEquals(0L, com.example.model.LivingTownEcosystemCatalog.storeCostFor(parcelRecipe))

    // 4. All-aspects mechanics tutorial handbook contains 11 non-empty lessons
    val chapters = com.example.ui.screens.MechanicsTutorialCatalog.chapters
    assertEquals(11, chapters.size)
    chapters.forEach { ch ->
      assertTrue(ch.title.isNotBlank())
      assertTrue(ch.keySteps.isNotEmpty())
      assertTrue(ch.proTip.isNotBlank())
      assertTrue(ch.teacherQuip.isNotBlank())
    }
  }

  @Test
  fun nomadStoryCampaignHasUniqueVoicesPlotTwistsThreeTownsAndBossTactics() {
    // 1. Verify ALL 22 neural voices across the entire game are 100% unique (zero collisions!)
    val academyVoice = listOf("Puck")
    val guildVoices = com.example.model.GuildCastCatalog.characters.map { it.voiceProfile.prebuiltVoiceName }
    val townNpcVoices = com.example.model.LivingTownEcosystemCatalog.townNpcs.map { it.prebuiltVoiceName }
    val rivalVoices = com.example.model.LivingTownEcosystemCatalog.arenaRivalVoices.values.map { it.prebuiltVoiceName }
    val villainVoices = com.example.model.NomadStoryCatalog.villains.map { it.prebuiltVoiceName }

    val allVoices = academyVoice + guildVoices + townNpcVoices + rivalVoices + villainVoices
    assertEquals(4, villainVoices.size)
    assertEquals(
      "Expected all 22 neural voices across Academy, Guild, Town, Arena & Story Villains to be unique: $allVoices",
      22,
      allVoices.toSet().size
    )

    // 2. Verify 3 distinct settlements and 9 chapters spanning all 3 acts
    assertEquals(3, com.example.model.NomadStoryCatalog.towns.size)
    val chapters = com.example.model.NomadStoryCatalog.chapters
    assertEquals(9, chapters.size)
    assertEquals(3, chapters.count { it.isPlotTwist })
    assertEquals(3, chapters.count { it.bossBattle != null })

    // 3. Plot twist unlocks transition cleanly: Oakhaven -> Cinderwatch -> Aurelia Capital
    val ch3 = chapters.first { it.id == "story_ch_3" }
    val ch6 = chapters.first { it.id == "story_ch_6" }
    assertEquals(com.example.model.StoryTownId.CINDERWATCH, ch3.unlocksTownId)
    assertEquals(com.example.model.StoryTownId.AURELIA_CAPITAL, ch6.unlocksTownId)

    // 4. All 3 Story Villain Bosses resolve cleanly in FfActionCombatEngine without colliding with Seraphina Vale
    val corvus = com.example.model.FfActionCombatEngine.resolveFoeTactics("Magistrate Corvus Thorn", isArena = false, isBoss = true)
    val maren = com.example.model.FfActionCombatEngine.resolveFoeTactics("Captain Maren Voss", isArena = false, isBoss = true)
    val julian = com.example.model.FfActionCombatEngine.resolveFoeTactics("Lord Julian Vire", isArena = false, isBoss = true)
    assertEquals(com.example.model.FfElement.STONE, corvus.weakness)
    assertEquals("Charter Execution", corvus.signatureAttackName)
    assertEquals(com.example.model.FfElement.GALE, maren.weakness)
    assertEquals("Iron Tide Broadside", maren.signatureAttackName)
    assertEquals(com.example.model.FfElement.ASTRAL, julian.weakness)
    assertEquals("Gilded Exile Decree", julian.signatureAttackName)

    // 5. Settlement growth stages escalate from struggling refuge to thriving stronghold
    val oakhaven = com.example.model.NomadStoryCatalog.townSpec(com.example.model.StoryTownId.OAKHAVEN)
    assertEquals(1, oakhaven.stageNumberFor(15))
    assertEquals(2, oakhaven.stageNumberFor(50))
    assertEquals(3, oakhaven.stageNumberFor(95))
  }

  @Test
  fun ffTrilogySystemsMateriaOverdriveCampMealsAndWarpStrikeWork() {
    // 1. Default FF7 Materia loadout has 3 orbs & rotates cleanly when equipping a 4th
    val starter = com.example.model.FfTrilogyLoadout()
    assertEquals(3, starter.equippedMateria.size)
    val rotated = starter.toggleMateria(com.example.model.AetherMateria.GLACIER_ORB)
    assertEquals(3, rotated.equippedMateria.size)
    assertTrue(rotated.hasMateria(com.example.model.AetherMateria.GLACIER_ORB))
    assertEquals(0.22f, rotated.bonusParryWindowSec(), 0.001f)

    // 2. FF7 Tempest Orb + FF15 Gale Roast stack ATB speed & Stagger pressure
    val speedBuild = com.example.model.FfTrilogyLoadout(
      equippedMateria = listOf(com.example.model.AetherMateria.TEMPEST_ORB, com.example.model.AetherMateria.TERRA_ORB),
      overdriveStyle = com.example.model.OverdriveStyle.TACTICIAN,
      activeCampMeal = com.example.model.CampMealRecipe.GALE_ROAST
    )
    assertTrue(speedBuild.atbMultiplier() > 1.4f)
    assertTrue(speedBuild.staggerMultiplier() > 1.4f)

    // 3. FF10 Overdrive styles apply distinct charge scaling
    val warrior = com.example.model.FfTrilogyLoadout(overdriveStyle = com.example.model.OverdriveStyle.WARRIOR)
    val stoic = com.example.model.FfTrilogyLoadout(overdriveStyle = com.example.model.OverdriveStyle.STOIC)
    val loneWolf = com.example.model.FfTrilogyLoadout(overdriveStyle = com.example.model.OverdriveStyle.LONE_WOLF)
    assertTrue(warrior.limitGainForStrike(10f) > stoic.limitGainForStrike(10f))
    assertTrue(stoic.limitGainForParryOrDamage(10f) > warrior.limitGainForParryOrDamage(10f))
    assertTrue(loneWolf.passiveLimitPerSec() > 0f)
    assertEquals(0f, warrior.passiveLimitPerSec(), 0.001f)

    // 4. FF15 Camp Meal boosts Warp-Strike damage & checks world material costs
    val baseWarp = com.example.model.FfTrilogyLoadout(equippedMateria = emptyList(), activeCampMeal = null)
      .warpStrikeDamage(heroAtk = 40, foeDef = 10, isStaggered = false)
    val buffedWarp = com.example.model.FfTrilogyLoadout(
      equippedMateria = listOf(com.example.model.AetherMateria.EMBER_ORB),
      activeCampMeal = com.example.model.CampMealRecipe.HUNTERS_SKEWERS
    ).warpStrikeDamage(heroAtk = 40, foeDef = 10, isStaggered = false)
    assertTrue("Expected buffed Warp-Strike ($buffedWarp) > base ($baseWarp)", buffedWarp > baseWarp)

    val meal = com.example.model.CampMealRecipe.HUNTERS_SKEWERS
    assertTrue(
      com.example.model.FfTrilogyCatalog.canCookMeal(
        mapOf(com.example.model.WorldMaterial.EMBER_COAL to 1, com.example.model.WorldMaterial.DEW_PETAL to 1),
        meal
      )
    )
    assertFalse(com.example.model.FfTrilogyCatalog.canCookMeal(emptyMap(), meal))
  }

  @Test
  fun foundFamilyEmotionalEventsCoverAllMoodsAndValidVoicedNpcs() {
    val events = com.example.model.FoundFamilyCatalog.events
    assertEquals(6, events.size)

    val validNpcIds = com.example.model.LivingTownEcosystemCatalog.townNpcs.map { it.id }.toSet()
    events.forEach { ev ->
      assertTrue("Event ${ev.id} lead NPC '${ev.leadNpcId}' must exist in TownNpcProfile list", validNpcIds.contains(ev.leadNpcId))
      assertEquals("Event ${ev.id} should offer 2 meaningful guidance choices", 2, ev.choices.size)
      assertTrue(ev.sceneBeats.isNotEmpty())
      assertTrue(ev.emotionalQuote.isNotBlank())
    }

    val state = com.example.model.FoundFamilyState(
      completedEventIds = setOf("fam_rain_roof", "fam_empty_chair", "fam_lantern_dinner"),
      npcBondPoints = mapOf("bram" to 85, "lyra" to 55, "npc_korr" to 100)
    )
    assertEquals(50, state.familyHarmonyPercent)
    assertEquals("Close Family", state.bondTitleFor("bram"))
    assertEquals("Trusted Ally", state.bondTitleFor("lyra"))
    assertEquals("Soulbound Family", state.bondTitleFor("npc_korr"))
  }

  @Test
  fun proceduralSagaGeneratesDifferentStorylinesPerCharacterAndTracksCultivation() {
    val sagaA = com.example.model.ProceduralSagaEngine.generate("user_a", "Nova", runGeneration = 1)
    val sagaAReplay = com.example.model.ProceduralSagaEngine.generate("user_a", "Nova", runGeneration = 1)
    val sagaB = com.example.model.ProceduralSagaEngine.generate("user_b", "Kai", runGeneration = 1)
    val sagaANewGame = com.example.model.ProceduralSagaEngine.generate("user_a", "Nova", runGeneration = 2)

    // Deterministic for same character & run
    assertEquals(sagaA.seed, sagaAReplay.seed)
    assertEquals(sagaA.title, sagaAReplay.title)
    assertEquals(sagaA.towns.map { it.id }, sagaAReplay.towns.map { it.id })

    // Truly different for different characters and new runs!
    assertNotEquals(sagaA.seed, sagaB.seed)
    assertNotEquals(sagaA.seed, sagaANewGame.seed)
    val differsFromB = sagaA.title != sagaB.title || sagaA.towns.map { it.id } != sagaB.towns.map { it.id } || sagaA.theme != sagaB.theme
    val differsFromNew = sagaA.title != sagaANewGame.title || sagaA.towns.map { it.id } != sagaANewGame.towns.map { it.id } || sagaA.theme != sagaANewGame.theme
    assertTrue("Expected different character to roll a fresh saga", differsFromB)
    assertTrue("Expected new game reroll to generate a fresh saga", differsFromNew)

    // Structure check: 3 towns, 9 chapters, 3 rescue quests, 3 boss duels, 2 town-moving plot twists
    assertEquals(3, sagaA.towns.size)
    assertEquals(9, sagaA.chapters.size)
    assertEquals(3, sagaA.chapters.count { it.kind == com.example.model.SagaChapterKind.RESCUE })
    assertEquals(3, sagaA.chapters.count { it.bossBattle != null })
    assertEquals(2, sagaA.chapters.count { it.unlocksTownId != null })

    // Cultivation realm progression from Mortal Wanderer up to Astral Immortal
    assertEquals("Mortal Wanderer", com.example.model.CultivationCatalog.realmForQi(0).title)
    assertEquals("Mist Initiate", com.example.model.CultivationCatalog.realmForQi(100).title)
    assertEquals("Astral Immortal", com.example.model.CultivationCatalog.realmForQi(1500).title)
    assertTrue(com.example.model.CultivationCatalog.realmForQi(1500).bonusAtk > com.example.model.CultivationCatalog.realmForQi(0).bonusAtk)
  }

  @Test
  fun racesClassesAndDestiniesAuditInvariantsHold() {
    // 1. All races resolve cleanly via O(1) tokens and stat caps fit every Race+Class combo
    HeroRace.entries.forEach { race ->
      assertEquals(race, HeroRace.fromTokens(listOf(HeroRace.token(race))))
      assertTrue(race.portraitResId != 0)
    }

    // 2. All 17 HeroClasses have valid startNodeId, starterSpeciesId, previews, and ascension match
    HeroClass.entries.forEach { hc ->
      assertEquals(hc, HeroClass.fromRaw(hc.name))
      assertNotNull("startNodeId missing for $hc", SphereGridCatalog.findNode(hc.startNodeId))
      assertEquals(hc.starterSpeciesId, com.example.model.GameWorldCatalog.speciesById(hc.starterSpeciesId).id)
      assertTrue("Expected 3 preview skills for $hc", hc.skillPreviewOptions.size == 3)
      hc.skillPreviewOptions.forEach { opt ->
        assertNotNull(opt.animationStyle())
      }
      val recommendedCount = com.example.model.AscensionClass.entries.count { it.isRecommendedFor(hc) }
      assertEquals("Expected exactly 1 recommended ascension path for $hc", 1, recommendedCount)
    }

    // 3. Max combined base stats fit inside Studio stat bar ceilings (200 / 30 / 32 / 30 / 28)
    val maxHp = HeroClass.entries.maxOf { hc -> HeroRace.entries.maxOf { hc.baseHp + it.hpBonus } }
    val maxAtk = HeroClass.entries.maxOf { hc -> HeroRace.entries.maxOf { hc.baseAtk + it.atkBonus } }
    val maxMag = HeroClass.entries.maxOf { hc -> HeroRace.entries.maxOf { hc.baseMag + it.magBonus } }
    val maxDef = HeroClass.entries.maxOf { hc -> HeroRace.entries.maxOf { hc.baseDef + it.defBonus } }
    val maxSpd = HeroClass.entries.maxOf { hc -> HeroRace.entries.maxOf { hc.baseSpd + it.spdBonus } }
    assertTrue("maxHp=$maxHp exceeds 200", maxHp <= 200)
    assertTrue("maxAtk=$maxAtk exceeds 30", maxAtk <= 30)
    assertTrue("maxMag=$maxMag exceeds 32", maxMag <= 32)
    assertTrue("maxDef=$maxDef exceeds 30", maxDef <= 30)
    assertTrue("maxSpd=$maxSpd exceeds 28", maxSpd <= 28)

    // 4. Destiny tokens (init_stage_r_* AND init_aff_*) are strictly protected under overflow
    com.example.model.StartingStageAffinity.entries.forEach { aff ->
      val roll = com.example.model.StartingStageRoll(
        rating = com.example.model.StageRatingCatalog.fromRank(8),
        affinity = aff
      )
      val tokens = com.example.model.StageRatingCatalog.buildStartingStageTokens(emptyList(), roll)
      tokens.forEach { tok ->
        assertTrue(
          "Destiny token '$tok' must be protected by HeroProfileTokenGuard",
          com.example.model.HeroProfileTokenGuard.isProtectedToken(tok)
        )
      }
      val fillers = (1..650).map { "filler_log_$it" }
      val merged = com.example.model.HeroProfileTokenGuard.mergeTokens(fillers, tokens)
      val resolved = com.example.model.StageRatingCatalog.resolveStartingStage(
        HeroProfile(userId = "audit", unlockedNodeIds = merged)
      )
      assertEquals(8, resolved.rating.rank)
      assertEquals(aff, resolved.affinity)
    }

    // 5. Higher-tier Paragon/Nexus highestTitle is never overwritten by a starter node appearing later
    val heroWithOrder = HeroProfile(
      userId = "audit",
      heroClass = HeroClass.AETHERBLADE.name,
      unlockedNodeIds = listOf("apex_forgemaster", "nx_core", "ab_start")
    )
    val computed = SphereGridCatalog.computeStats(heroWithOrder, null)
    assertEquals("Celestial Forge Cleave", computed.highestSkillTitle)
  }

  @Test
  fun fastTravelPricingAndVisitedOnlyGating() {
    val nodes = com.example.model.MountAndWorldMapCatalog.mapNodes
    val oakhaven = nodes.first { it.id == "oakhaven" }
    val timberwind = nodes.first { it.id == "timberwind_crossroads" }
    val moonbrook = nodes.first { it.id == "moonbrook_stables" }
    val cinderwatch = nodes.first { it.id == "cinderwatch" }
    val aurelia = nodes.first { it.id == "aurelia_capital" }

    // Distinct per-town travel prices, ascending by remoteness
    val distinctPrices = nodes.map { it.fastTravelCostGold }.distinct()
    assertEquals(nodes.size, distinctPrices.size)
    assertTrue(oakhaven.fastTravelCostGold < timberwind.fastTravelCostGold)
    assertTrue(timberwind.fastTravelCostGold < moonbrook.fastTravelCostGold)
    assertTrue(moonbrook.fastTravelCostGold < cinderwatch.fastTravelCostGold)
    assertTrue(cinderwatch.fastTravelCostGold < aurelia.fastTravelCostGold)

    val story = com.example.model.NomadStoryProgress()
    val freshState = com.example.model.MountAndTravelState(
      currentMapNodeId = oakhaven.id,
      visitedNodeIds = setOf(oakhaven.id)
    )
    // Unlocked but unvisited cannot be fast-traveled to
    assertTrue(freshState.isNodeUnlocked(timberwind, story))
    assertFalse(freshState.hasVisited(timberwind.id))
    assertFalse(freshState.canFastTravelTo(timberwind, story, heroGold = 500L))

    // Once visited, requires sufficient gold and must not be current node
    val visitedState = freshState.copy(
      currentMapNodeId = oakhaven.id,
      visitedNodeIds = setOf(oakhaven.id, timberwind.id)
    )
    assertFalse(visitedState.canFastTravelTo(timberwind, story, heroGold = timberwind.fastTravelCostGold - 1))
    assertTrue(visitedState.canFastTravelTo(timberwind, story, heroGold = timberwind.fastTravelCostGold))
    assertFalse(visitedState.canFastTravelTo(oakhaven, story, heroGold = 500L))
  }

  @Test
  fun completedQuestTrackerExcludesActiveQuests() {
    val hero = HeroProfile(
      userId = "quest_audit",
      unlockedNodeIds = listOf(
        "q_act_iron_bounty",
        "q_done_slime_cleanup",
        "q_act_lost_relic",
        "q_done_ash_watch"
      )
    )
    val titles = com.example.model.GuildQuestCatalog.completedQuestTitles(hero)
    assertEquals(2, titles.size)
    assertTrue(titles.any { it.contains("Slime", ignoreCase = true) })
    assertTrue(titles.any { it.contains("Ash", ignoreCase = true) })
    assertFalse(titles.any { it.contains("Iron", ignoreCase = true) })
    assertFalse(titles.any { it.contains("Relic", ignoreCase = true) })
  }

  @Test
  fun walkableWorldEnemiesAndDungeonZonesAreValid() {
    val foes = com.example.ui.screens.WalkableWorldCatalog.defaultOpenWorldEnemies(heroLevel = 5)
    assertTrue(foes.size >= 5)
    foes.forEach { foe ->
      assertTrue(foe.hp > 0 && foe.hp == foe.maxHp)
      assertTrue(foe.rewardGold > 0L && foe.rewardXp > 0L)
    }

    val zones = com.example.ui.screens.WalkableWorldCatalog.dungeonZones(heroLevel = 5)
    assertTrue(zones.size >= 3)
    zones.forEach { zone ->
      assertTrue("Zone ${zone.id} must have a boss", zone.enemies.any { it.isBoss })
      assertTrue("Zone ${zone.id} must have chests", zone.chests.isNotEmpty())
      assertTrue("Zone ${zone.id} must have pillars", zone.pillars.isNotEmpty())
    }
  }

  @Test
  fun wildEventsEngineSpawnsAllKindsIncludingTreasureFruitAndWellspring() {
    com.example.ui.screens.WildEventKind.entries.forEach { kind ->
      val event = com.example.ui.screens.WildEventsEngine.spawnRandom(
        heroLevel = 4,
        seed = 42,
        preferredKind = kind
      )
      assertEquals(kind, event.kind)
      assertTrue(event.rewardGold > 0L && event.rewardXp > 0L)
      assertTrue(event.remainingTicks > 0)
      if (kind == com.example.ui.screens.WildEventKind.BAD_WEATHER) {
        assertTrue(event.weather != com.example.ui.screens.WildWeatherType.NONE)
        assertTrue(event.hazards.isNotEmpty())
      }
      if (kind == com.example.ui.screens.WildEventKind.TREASURE_DROP) {
        assertTrue(event.crates.any { it.kind == com.example.ui.screens.WildNodeKind.TREASURE_CHEST })
      }
      if (kind == com.example.ui.screens.WildEventKind.CULTIVATION_FRUIT) {
        assertTrue(event.crates.any { it.kind == com.example.ui.screens.WildNodeKind.CULTIVATION_FRUIT && it.healsHero })
      }
      if (kind == com.example.ui.screens.WildEventKind.WELLSPRING_GUARDIAN) {
        assertTrue(event.actors.any { it.isBoss })
        assertTrue(event.crates.any { it.kind == com.example.ui.screens.WildNodeKind.WELLSPRING && it.requiresGuardianClear && it.healsHero })
      }
    }

    // Faction hostility rules
    val guard = com.example.ui.screens.WildFaction.ALLIED_GUARD
    val survivor = com.example.ui.screens.WildFaction.SURVIVOR
    val alpha = com.example.ui.screens.WildFaction.MONSTER_ALPHA
    val beta = com.example.ui.screens.WildFaction.MONSTER_BETA
    val raider = com.example.ui.screens.WildFaction.HOSTILE_RAIDER
    assertFalse(guard.attacksPlayer)
    assertFalse(survivor.attacksPlayer)
    assertTrue(alpha.isHostileTo(beta))
    assertTrue(beta.isHostileTo(alpha))
    assertTrue(guard.isHostileTo(raider))
    assertFalse(survivor.isHostileTo(raider))
  }
}

