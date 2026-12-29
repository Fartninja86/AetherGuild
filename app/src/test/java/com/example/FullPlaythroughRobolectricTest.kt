package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.AetherMateria
import com.example.model.CampMealRecipe
import com.example.model.CultivationCatalog
import com.example.model.FfActionCombatEngine
import com.example.model.FfElement
import com.example.model.FfTrilogyCatalog
import com.example.model.FfTrilogyLoadout
import com.example.model.FfTrilogyStore
import com.example.model.FoundFamilyCatalog
import com.example.model.FoundFamilyStore
import com.example.model.HeroClass
import com.example.model.LivingTownEcosystemCatalog
import com.example.model.NomadStoryCatalog
import com.example.model.NomadStoryStore
import com.example.model.OverdriveStyle
import com.example.model.ProceduralSagaEngine
import com.example.model.ProceduralSagaStore
import com.example.model.SagaChapterKind
import com.example.model.StoryTownId
import com.example.model.WorldInventoryStore
import com.example.model.WorldMaterial
import com.example.ui.screens.MasterMiniGameRules
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.flow.firstOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * End-to-end automated playthrough suite verifying every major game loop,
 * persistence store, combat simulation, story twist, and mini-game invariant.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FullPlaythroughRobolectricTest {

    private fun freshContext(): Context = ApplicationProvider.getApplicationContext()

    @Test
    fun playthroughFullNomadStoryCampaignAndVerifyPersistence() {
        val ctx = freshContext()
        val userId = "playtest_nomad_${System.nanoTime()}"
        val store = NomadStoryStore(ctx, userId)

        assertEquals(StoryTownId.OAKHAVEN, store.state.value.currentTownId)
        assertTrue(store.state.value.isChapterUnlocked(NomadStoryCatalog.chapters.first()))
        assertFalse(store.state.value.isChapterUnlocked(NomadStoryCatalog.chapters[1]))

        var totalGold = 0L
        var totalAp = 0L
        var totalPowerSpheres = 0L
        var totalKeySpheres = 0L

        NomadStoryCatalog.chapters.forEachIndexed { idx, chapter ->
            val current = store.state.value
            assertTrue("Chapter ${chapter.chapterNumber} should be unlocked in sequence", current.isChapterUnlocked(chapter))

            // Verify every villain boss matches its intended weakness in the real combat engine
            chapter.bossBattle?.let { boss ->
                val tactics = FfActionCombatEngine.resolveFoeTactics(
                    foeName = boss.name,
                    isArena = false,
                    isBoss = true,
                    tacticsHintOverride = boss.tacticsHint
                )
                assertTrue("Boss ${boss.name} tactics hint must match resolved weakness ${tactics.weakness}",
                    boss.tacticsHint.contains(tactics.weakness.displayName, ignoreCase = true) ||
                        (tactics.weakness == FfElement.GALE && boss.tacticsHint.contains("wind", ignoreCase = true)) ||
                        (tactics.weakness == FfElement.STONE && boss.tacticsHint.contains("earth", ignoreCase = true)) ||
                        (tactics.weakness == FfElement.ASTRAL && boss.tacticsHint.contains("holy", ignoreCase = true))
                )
            }

            val choiceId = chapter.choices.firstOrNull()?.id
            val beforeProsperity = store.state.value.prosperityOf(chapter.townId)
            val after = store.markChapterComplete(chapter, choiceId)
            assertTrue(after.isChapterCompleted(chapter.id))
            assertTrue("Town prosperity should increase after Ch.${chapter.chapterNumber}",
                after.prosperityOf(chapter.townId) >= beforeProsperity)

            // Idempotent re-completion must not double-grant prosperity
            val repeated = store.markChapterComplete(chapter, choiceId)
            assertEquals(after.prosperityOf(chapter.townId), repeated.prosperityOf(chapter.townId))

            totalGold += chapter.rewardGold
            totalAp += chapter.rewardAp
            totalPowerSpheres += chapter.rewardPowerSpheres
            totalKeySpheres += chapter.rewardKeySpheres

            if (idx == 2) {
                assertTrue(after.unlockedTownIds.contains(StoryTownId.CINDERWATCH))
                assertEquals(StoryTownId.CINDERWATCH, after.currentTownId)
            }
            if (idx == 5) {
                assertTrue(after.unlockedTownIds.contains(StoryTownId.AURELIA_CAPITAL))
                assertEquals(StoryTownId.AURELIA_CAPITAL, after.currentTownId)
            }
        }

        assertTrue(store.state.value.isCampaignComplete)
        assertTrue(totalGold >= 1000L && totalAp >= 600L && totalPowerSpheres >= 5L && totalKeySpheres >= 4L)

        // Reload fresh store instance from SharedPreferences
        val reloaded = NomadStoryStore(ctx, userId)
        assertTrue(reloaded.state.value.isCampaignComplete)
        assertEquals(3, reloaded.state.value.unlockedTownIds.size)
        assertEquals(9, reloaded.state.value.completedChapterIds.size)
    }

    @Test
    fun playthroughRandomSagaCharacterLiteralNomadRerollAndHeroSwitchIsolation() {
        val ctx = freshContext()
        val userId = "playtest_saga_${System.nanoTime()}"
        val store = ProceduralSagaStore(ctx, userId)

        // Regression test: Hero literally named "Nomad" must still unlock Town 0 immediately!
        store.syncHeroName("Nomad")
        assertTrue("Town 0 must unlock even when hero is literally named 'Nomad'",
            store.progress.value.unlockedTownIds.contains(store.saga.value.towns.first().id))

        val gen1Saga = store.saga.value
        assertEquals(9, gen1Saga.chapters.size)

        // Verify villain voice continuity & exact random weakness resolution on every chapter
        gen1Saga.chapters.forEach { ch ->
            if (ch.kind == SagaChapterKind.PLOT_TWIST) {
                val speakerVillain = gen1Saga.villainById(ch.villainId)
                assertTrue("Plot twist speaker should resolve to a valid villain", speakerVillain != null)
                assertEquals(
                    "Twist speaker label must match the villain ID delivering the line",
                    speakerVillain!!.displayName,
                    ch.speakerLabel
                )
            }
            ch.bossBattle?.let { boss ->
                val villain = gen1Saga.villainById(ch.villainId)!!
                val tactics = FfActionCombatEngine.resolveFoeTactics(
                    foeName = boss.name,
                    isArena = false,
                    isBoss = true,
                    tacticsHintOverride = boss.tacticsHint
                )
                assertEquals(
                    "Random Saga Boss ${boss.name} weakness must match rolled villain weakness!",
                    villain.weakness,
                    tactics.weakness
                )
            }

            val extraQi = when {
                ch.kind == SagaChapterKind.RESCUE -> 55
                ch.kind == SagaChapterKind.PLOT_TWIST || ch.kind == SagaChapterKind.SURVIVAL -> 75
                else -> 0
            }
            store.markChapterComplete(ch, ch.choices.firstOrNull()?.id, extraQi)
        }

        val finishedQi = store.progress.value.cultivationQi
        assertTrue("Expected full saga run + choices to exceed 900 Qi (got $finishedQi)", finishedQi >= 900)
        assertTrue("Expected at least Celestial Sovereign realm after full run",
            CultivationCatalog.realmForQi(finishedQi).tier >= 6)
        assertEquals(3, store.progress.value.unlockedTownIds.size)
        assertEquals(9, store.progress.value.completedChapterIds.size)

        // Reroll a brand-new random storyline: resets chapters, keeps Cultivation Qi!
        val gen2Saga = store.startNewRandomSaga("Nomad")
        assertNotEquals(gen1Saga.seed, gen2Saga.seed)
        assertEquals(0, store.progress.value.completedChapterIds.size)
        assertEquals(finishedQi, store.progress.value.cultivationQi)
        assertEquals(1, store.progress.value.unlockedTownIds.size)

        // Switch to a different character on same account: cleanly resets to Ch.1 of new unique saga
        store.syncHeroName("Celeste")
        val celesteSaga = store.saga.value
        assertNotEquals(gen1Saga.seed, celesteSaga.seed)
        assertEquals(1, celesteSaga.runGeneration)
        assertEquals(0, store.progress.value.completedChapterIds.size)
        assertEquals(0, store.progress.value.cultivationQi)
        assertEquals(setOf(celesteSaga.towns.first().id), store.progress.value.unlockedTownIds)

        // Reload from SharedPreferences preserves Celeste's fresh state
        val reloaded = ProceduralSagaStore(ctx, userId)
        assertEquals(celesteSaga.seed, reloaded.saga.value.seed)
        assertEquals(setOf(celesteSaga.towns.first().id), reloaded.progress.value.unlockedTownIds)
    }

    @Test
    fun playthroughLivingTownCraftingTrilogyLoadoutAndFoundFamilyEvents() {
        val ctx = freshContext()
        val userId = "playtest_life_${System.nanoTime()}"

        // 1. Living Town Ecosystem starter satchel + crafting
        val invStore = WorldInventoryStore(ctx, userId)
        val inv = invStore.loadInventory().toMutableMap()
        val elixirRecipe = LivingTownEcosystemCatalog.craftRecipes.first { it.id == "wc_elixir" }
        assertTrue("Starter satchel must let player craft at least 1 recipe right away",
            LivingTownEcosystemCatalog.canCraft(inv, elixirRecipe))
        elixirRecipe.ingredients.forEach { (mat, qty) ->
            inv[mat] = (inv[mat] ?: 0) - qty
        }
        invStore.saveInventory(inv)
        assertEquals(0, invStore.loadInventory()[WorldMaterial.DEW_PETAL])

        // 2. FF7 Materia + FF10 Overdrive + FF15 Camp Meal persistence
        val trilogyStore = FfTrilogyStore(ctx, userId)
        val built = FfTrilogyLoadout()
            .toggleMateria(AetherMateria.GLACIER_ORB)
            .copy(
                overdriveStyle = OverdriveStyle.STOIC,
                activeCampMeal = CampMealRecipe.HUNTERS_SKEWERS
            )
        trilogyStore.save(built)
        val reloadedBuild = trilogyStore.load()
        assertEquals(3, reloadedBuild.equippedMateria.size)
        assertTrue(reloadedBuild.hasMateria(AetherMateria.GLACIER_ORB))
        assertEquals(OverdriveStyle.STOIC, reloadedBuild.overdriveStyle)
        assertEquals(CampMealRecipe.HUNTERS_SKEWERS, reloadedBuild.activeCampMeal)

        // Verify Warp-Strike scales with Cultivation ATK + Camp Meal
        val baseWarp = reloadedBuild.warpStrikeDamage(heroAtk = 35, foeDef = 12, isStaggered = false)
        val cultivatedWarp = reloadedBuild.warpStrikeDamage(heroAtk = 35 + 22, foeDef = 12, isStaggered = false)
        assertTrue("Cultivation Realm ATK must boost Warp-Strike ($cultivatedWarp > $baseWarp)", cultivatedWarp > baseWarp)

        // 3. Found-Family Heart Events full playthrough & double-tap idempotency
        val familyStore = FoundFamilyStore(ctx, userId)
        FoundFamilyCatalog.events.forEach { ev ->
            val firstChoice = ev.choices.first()
            val after = familyStore.recordChoice(ev, firstChoice)
            val afterDuplicate = familyStore.recordChoice(ev, firstChoice)
            assertEquals("Duplicate event completion must not double-add bond!",
                after.bondOf(ev.leadNpcId), afterDuplicate.bondOf(ev.leadNpcId))
        }
        val reloadedFamily = familyStore.load()
        assertEquals(100, reloadedFamily.familyHarmonyPercent)
        LivingTownEcosystemCatalog.townNpcs.forEach { npc ->
            assertTrue("Expected finale dinner to raise ${npc.name}'s bond >= 40%",
                reloadedFamily.bondOf(npc.id) >= 40)
        }
    }

    @Test
    fun simulatedFullBossBattleLoopAcrossAllElementsReachesCleanVictory() {
        val rng = Random(42L)
        val saga = ProceduralSagaEngine.generate("sim_user", "Vanguard", runGeneration = 1)
        val finaleChapter = saga.chapters.last { it.bossBattle != null }
        val boss = finaleChapter.bossBattle!!
        val tactics = FfActionCombatEngine.resolveFoeTactics(
            foeName = boss.name,
            isArena = false,
            isBoss = true,
            tacticsHintOverride = boss.tacticsHint
        )

        val realm = CultivationCatalog.realmForQi(650) // Void-Walker mid-endgame realm
        val loadout = FfTrilogyLoadout(
            equippedMateria = listOf(AetherMateria.EMBER_ORB, AetherMateria.TEMPEST_ORB, AetherMateria.TERRA_ORB),
            overdriveStyle = OverdriveStyle.TACTICIAN,
            activeCampMeal = CampMealRecipe.HUNTERS_SKEWERS
        )

        val heroAtk = ((46 + realm.bonusAtk) * loadout.atkMultiplier()).roundToInt()
        val heroDef = 22 + realm.bonusDef
        val maxHp = ((260 + realm.bonusMaxHp) * loadout.maxHpMultiplier()).roundToInt()
        var heroHp = maxHp
        var foeHp = boss.hp
        var atb = 50f
        var stagger = 0f
        var staggeredSec = 0f
        var limit = 0f
        var combo = 0
        var maxCombo = 0
        var parries = 0
        var breaks = 0

        for (turn in 1..60) {
            if (foeHp <= 0 || heroHp <= 0) break

            if (limit >= FfActionCombatEngine.LIMIT_MAX) {
                val hits = FfActionCombatEngine.computeLimitHitDamages(
                    spec = FfActionCombatEngine.limitBreakFor(HeroClass.AETHERBLADE),
                    heroAtk = heroAtk,
                    heroMag = 35,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    rng = rng
                )
                foeHp = (foeHp - hits.sum()).coerceAtLeast(0)
                limit = 0f
                combo += hits.size
                maxCombo = maxOf(maxCombo, combo)
                continue
            }

            if (atb >= FfActionCombatEngine.ATB_BAR_COST) {
                val skill = FfActionCombatEngine.computeSkillHit(
                    offensiveStat = heroAtk,
                    powerMultiplier = 1.45f,
                    skillElement = tactics.weakness,
                    isAtMaxCap = false,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    isScanned = true,
                    rng = rng
                )
                foeHp = (foeHp - skill.damage).coerceAtLeast(0)
                atb -= FfActionCombatEngine.ATB_BAR_COST
                limit = (limit + loadout.limitGainForWeaknessOrBreak(skill.limitGain)).coerceAtMost(100f)
                val up = FfActionCombatEngine.advanceStagger(stagger, skill.staggerGain * loadout.staggerMultiplier(), staggeredSec > 0f)
                stagger = up.newValue
                if (up.triggeredBreak) {
                    breaks += 1
                    staggeredSec = FfActionCombatEngine.STAGGER_DURATION_SEC
                }
                combo += 1
                maxCombo = maxOf(maxCombo, combo)
            } else {
                val hit = FfActionCombatEngine.computeComboHit(
                    comboStep = (turn % 3) + 1,
                    heroAtk = heroAtk,
                    heroSpd = 24,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    isScanned = true,
                    heroClass = HeroClass.AETHERBLADE,
                    rng = rng
                )
                foeHp = (foeHp - hit.damage).coerceAtLeast(0)
                atb = (atb + hit.atbGain * loadout.atbMultiplier()).coerceAtMost(100f)
                limit = (limit + loadout.limitGainForStrike(hit.limitGain)).coerceAtMost(100f)
                val up = FfActionCombatEngine.advanceStagger(stagger, hit.staggerGain * loadout.staggerMultiplier(), staggeredSec > 0f)
                stagger = up.newValue
                if (up.triggeredBreak) {
                    breaks += 1
                    staggeredSec = FfActionCombatEngine.STAGGER_DURATION_SEC
                }
                combo += 1
                maxCombo = maxOf(maxCombo, combo)
            }

            if (turn % 4 == 0 && foeHp > 0 && staggeredSec <= 0f) {
                val isParry = turn % 8 == 0
                if (isParry) parries += 1
                val incoming = FfActionCombatEngine.computeIncomingEnemyDamage(
                    foeAtk = boss.atk,
                    heroDef = heroDef,
                    phaseTwo = foeHp <= boss.hp / 2,
                    isTrainingDummy = false,
                    perfectParry = isParry,
                    dodging = !isParry,
                    rng = rng
                )
                heroHp = (heroHp - incoming).coerceAtLeast(0)
            }
            if (staggeredSec > 0f) staggeredSec = (staggeredSec - 1f).coerceAtLeast(0f)
        }

        assertEquals("Cultivated + geared hero playing weaknesses & parries should defeat Act III Saga Boss", 0, foeHp)
        assertTrue("Hero should survive with HP remaining (hp=$heroHp)", heroHp > 0)
        assertTrue("Player should trigger at least one Stagger Break", breaks >= 1)
        val rank = FfActionCombatEngine.battleRankFor(maxCombo, parries, breaks)
        assertTrue("Expected S or A rank for skilled boss fight, got $rank",
            rank.startsWith("S") || rank.startsWith("A"))
    }

    @Test
    fun all64RuneMiniGameStartStatesAreMathematicallySolvableWithinLimit() {
        for (level in listOf(1, 5, 10)) {
            for (inner in 0..3) {
                for (middle in 0..3) {
                    for (outer in 0..3) {
                        val minMoves = MasterMiniGameRules.runeMinMoves(inner, middle, outer)
                        val limit = MasterMiniGameRules.runeRotationLimit(level, inner, middle, outer)
                        assertTrue(
                            "Rune puzzle (Lv.$level, $inner,$middle,$outer) impossible: min=$minMoves > limit=$limit",
                            limit >= minMoves
                        )
                        // Simulate applying the exact optimal sequence and verify final state == (0,0,0)
                        val mMoves = (4 - middle) % 4
                        val innerAfterM = (inner + mMoves) % 4
                        val iMoves = (4 - innerAfterM) % 4
                        val oMoves = (4 - outer) % 4
                        assertEquals(0, (middle + mMoves) % 4)
                        assertEquals(0, (inner + mMoves + iMoves) % 4)
                        assertEquals(0, (outer + oMoves) % 4)
                        assertEquals(minMoves, mMoves + iMoves + oMoves)
                    }
                }
            }
        }
    }

    @Test
    fun cinematicCutscenesAndAudioSfxValidateCleanly() {
        val prologue = com.example.model.CinematicCutsceneCatalog.forOpeningPrologue("Nova")
        assertTrue(prologue.slides.size >= 3)
        assertTrue(prologue.slides.all { it.backdropResId != 0 && it.caption.isNotBlank() && it.speakerLabel.isNotBlank() && it.moodBadge.isNotBlank() && it.autoAdvanceMs >= 3000L })

        // Every Nomad Story chapter builds a playable voiced movie scene with varied Oakhaven backdrops
        val oakhavenBackdrops = mutableSetOf<Int>()
        com.example.model.NomadStoryCatalog.chapters.forEach { ch ->
            val v = com.example.model.NomadStoryCatalog.villainById(ch.villainId)
            val scene = com.example.model.CinematicCutsceneCatalog.forNomadChapter(ch, v)
            assertTrue("Nomad chapter ${ch.id} cutscene must have >= 2 shots", scene.slides.size >= 2)
            assertTrue(scene.slides.any { it.voiceCue != null })
            assertTrue("All Nomad slides must be readable & >= 3s auto-advance",
                scene.slides.all { it.backdropResId != 0 && it.caption.isNotBlank() && it.speakerLabel.isNotBlank() && it.moodBadge.isNotBlank() && it.autoAdvanceMs >= 3000L })
            if (ch.townId == StoryTownId.OAKHAVEN) {
                oakhavenBackdrops += scene.slides.first().backdropResId
            }
        }
        assertTrue("Oakhaven intro, boss duel, and plot twist should use distinct backdrops (found ${oakhavenBackdrops.size})",
            oakhavenBackdrops.size >= 3)

        // Every Found-Family Heart Event builds a warm movie scene
        com.example.model.FoundFamilyCatalog.events.forEach { ev ->
            val npc = com.example.model.LivingTownEcosystemCatalog.townNpcs.firstOrNull { it.id == ev.leadNpcId }
            val scene = com.example.model.CinematicCutsceneCatalog.forFamilyEvent(ev, npc)
            assertTrue("Family event ${ev.id} scene must have >= 2 shots", scene.slides.size >= 2)
            assertTrue(scene.slides.any { it.voiceCue != null })
            assertTrue("All Found-Family slides must be readable & >= 3s auto-advance",
                scene.slides.all { it.backdropResId != 0 && it.caption.isNotBlank() && it.speakerLabel.isNotBlank() && it.moodBadge.isNotBlank() && it.autoAdvanceMs >= 3000L })
        }

        // Every Random Saga chapter builds a cosmic/supernatural movie scene
        val saga = ProceduralSagaEngine.generate("cine_user", "Nova", runGeneration = 1)
        saga.chapters.forEach { ch ->
            val v = saga.villainById(ch.villainId)
            val scene = com.example.model.CinematicCutsceneCatalog.forSagaChapter(saga, ch, v)
            assertTrue("Saga chapter ${ch.id} scene must have >= 2 shots", scene.slides.size >= 2)
            assertTrue("All Saga slides must be readable & >= 3s auto-advance",
                scene.slides.all { it.backdropResId != 0 && it.caption.isNotBlank() && it.speakerLabel.isNotBlank() && it.moodBadge.isNotBlank() && it.autoAdvanceMs >= 3000L })
        }

        // Verify SPACE_INVASION rescue chapters cut to the cosmic rift painting on shot 2+
        var foundSpaceRescue = false
        for (gen in 1..25) {
            val candidate = ProceduralSagaEngine.generate("space_check_$gen", "Aria", runGeneration = gen)
            if (candidate.theme == com.example.model.SagaTheme.SPACE_INVASION) {
                val rescue = candidate.chapters.first { it.kind == SagaChapterKind.RESCUE }
                val scene = com.example.model.CinematicCutsceneCatalog.forSagaChapter(candidate, rescue, candidate.villainById(rescue.villainId))
                if (scene.slides.size >= 3) {
                    assertEquals(
                        "SPACE_INVASION rescue shot 2 should reveal the cosmic rift backdrop",
                        R.drawable.img_scene_cosmic_rift_1798522414188,
                        scene.slides[1].backdropResId
                    )
                    foundSpaceRescue = true
                    break
                }
            }
        }
        assertTrue("Should generate a SPACE_INVASION saga within 25 seeds", foundSpaceRescue)

        // New cinematic PCM16 SFX cues must be audible & non-clipping
        listOf(
            com.example.audio.SoundEffectKind.CINEMATIC_CHIME,
            com.example.audio.SoundEffectKind.DRAMATIC_BOOM,
            com.example.audio.SoundEffectKind.HEARTWARMING_SWELL
        ).forEach { kind ->
            val pcm = com.example.audio.SoundEffectsSynth.synthesizePcm(kind)
            assertTrue("Cinematic SFX $kind buffer must not be empty", pcm.isNotEmpty())
            val peak = pcm.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Cinematic SFX $kind peak ($peak) should be audible", peak > 500)
            assertTrue("Cinematic SFX $kind peak ($peak) should not hard-clip", peak < 32760)
        }
    }

    @Test
    fun lv1StarterHeroCanSurviveAndDefeatActOneCorvusWithParryAndMeal() {
        val corvusChapter = NomadStoryCatalog.chapters.first { it.bossBattle != null }
        val boss = corvusChapter.bossBattle!!
        val tactics = FfActionCombatEngine.resolveFoeTactics(
            foeName = boss.name,
            isArena = false,
            isBoss = true,
            tacticsHintOverride = boss.tacticsHint
        )
        assertEquals(FfElement.STONE, tactics.weakness)

        // Starter Lv.1 Aetherblade with a single crafted/cooked camp meal and no cultivation bonus yet
        val loadout = FfTrilogyLoadout(activeCampMeal = CampMealRecipe.HUNTERS_SKEWERS)
        val rng = Random(101L)
        val heroAtk = ((HeroClass.AETHERBLADE.baseAtk + 4) * loadout.atkMultiplier()).roundToInt()
        val heroDef = HeroClass.AETHERBLADE.baseDef + 2
        var heroHp = (HeroClass.AETHERBLADE.baseHp * loadout.maxHpMultiplier()).roundToInt()
        var foeHp = boss.hp
        var atb = 40f
        var stagger = 0f
        var staggeredSec = 0f
        var limit = 0f
        var parries = 0
        var breaks = 0

        for (turn in 1..45) {
            if (foeHp <= 0 || heroHp <= 0) break

            if (limit >= FfActionCombatEngine.LIMIT_MAX) {
                val hits = FfActionCombatEngine.computeLimitHitDamages(
                    spec = FfActionCombatEngine.limitBreakFor(HeroClass.AETHERBLADE),
                    heroAtk = heroAtk,
                    heroMag = 18,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    rng = rng
                )
                foeHp = (foeHp - hits.sum()).coerceAtLeast(0)
                limit = 0f
                continue
            }

            if (atb >= FfActionCombatEngine.ATB_BAR_COST) {
                val skill = FfActionCombatEngine.computeSkillHit(
                    offensiveStat = heroAtk,
                    powerMultiplier = 1.35f,
                    skillElement = FfElement.STONE,
                    isAtMaxCap = false,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    isScanned = true,
                    rng = rng
                )
                foeHp = (foeHp - skill.damage).coerceAtLeast(0)
                atb -= FfActionCombatEngine.ATB_BAR_COST
                limit = (limit + loadout.limitGainForWeaknessOrBreak(skill.limitGain)).coerceAtMost(100f)
                val up = FfActionCombatEngine.advanceStagger(stagger, skill.staggerGain * loadout.staggerMultiplier(), staggeredSec > 0f)
                stagger = up.newValue
                if (up.triggeredBreak) {
                    breaks += 1
                    staggeredSec = FfActionCombatEngine.STAGGER_DURATION_SEC
                }
            } else {
                val hit = FfActionCombatEngine.computeComboHit(
                    comboStep = (turn % 3) + 1,
                    heroAtk = heroAtk,
                    heroSpd = 16,
                    foeDef = boss.def,
                    tactics = tactics,
                    isStaggered = staggeredSec > 0f,
                    isScanned = true,
                    heroClass = HeroClass.AETHERBLADE,
                    rng = rng
                )
                foeHp = (foeHp - hit.damage).coerceAtLeast(0)
                atb = (atb + hit.atbGain * loadout.atbMultiplier()).coerceAtMost(100f)
                limit = (limit + loadout.limitGainForStrike(hit.limitGain)).coerceAtMost(100f)
                val up = FfActionCombatEngine.advanceStagger(stagger, hit.staggerGain * loadout.staggerMultiplier(), staggeredSec > 0f)
                stagger = up.newValue
                if (up.triggeredBreak) {
                    breaks += 1
                    staggeredSec = FfActionCombatEngine.STAGGER_DURATION_SEC
                }
            }

            if (turn % 4 == 0 && foeHp > 0 && staggeredSec <= 0f) {
                val perfectParry = turn % 8 == 0
                if (perfectParry) parries += 1
                val incoming = FfActionCombatEngine.computeIncomingEnemyDamage(
                    foeAtk = boss.atk,
                    heroDef = heroDef,
                    phaseTwo = foeHp <= boss.hp / 2,
                    isTrainingDummy = false,
                    perfectParry = perfectParry,
                    dodging = !perfectParry,
                    rng = rng
                )
                heroHp = (heroHp - incoming).coerceAtLeast(0)
            }
            if (staggeredSec > 0f) staggeredSec = (staggeredSec - 1f).coerceAtLeast(0f)
        }

        assertEquals("Lv.1 starter hero with camp meal & parry timing should defeat Act I Corvus", 0, foeHp)
        assertTrue("Lv.1 hero should survive Act I boss with healthy margin (hp=$heroHp)", heroHp > 20)
        assertTrue("Expected at least 1 Stagger Break or Parry in Act I fight", breaks >= 1 || parries >= 1)
    }

    @Test
    fun chosenCustomCharacterFullPlaythroughFromStudioToFinaleAndNewGameReset() = kotlinx.coroutines.runBlocking {
        val ctx = freshContext()
        val uid = "guest_local"
        val appearanceStore = com.example.model.CharacterAppearanceStore(ctx, uid)
        val revBefore = com.example.model.CharacterAppearanceBus.revision.value

        // 1. Customize hero look in Character Studio (Lady Lyra, Sylvan Elf Chronomancer)
        val chosenLook = com.example.model.CharacterAppearanceCustom(
            primaryAccentIndex = 2, // Amethyst Arcane
            secondaryAccentIndex = 0, // Cyan glow
            frameStyle = com.example.model.PortraitFrameStyle.ROYAL_DIAMOND,
            distinguishingMark = com.example.model.DistinguishingMark.AURA_HALO,
            cloakStyle = com.example.model.HeroCloakStyle.ASTRAL_VESTMENT,
            hueShiftDegrees = -12f,
            brightnessShift = 6f,
            contrastFactor = 1.12f,
            constellationCount = 7
        )
        appearanceStore.save(chosenLook)
        assertTrue("CharacterAppearanceBus must notify listeners after save",
            com.example.model.CharacterAppearanceBus.revision.value > revBefore)

        val reloadedLook = com.example.model.CharacterAppearanceStore(ctx, uid).load()!!
        assertEquals(com.example.model.HeroCloakStyle.ASTRAL_VESTMENT, reloadedLook.cloakStyle)
        assertEquals(com.example.model.DistinguishingMark.AURA_HALO, reloadedLook.distinguishingMark)
        assertEquals(com.example.model.PortraitFrameStyle.ROYAL_DIAMOND, reloadedLook.frameStyle)
        assertEquals(7, reloadedLook.constellationCount)
        assertEquals(2, reloadedLook.primaryAccentIndex)

        // 2. Create hero in LocalGuestRpgRepository (enables Continue button on Title Screen)
        val repo = com.example.data.LocalGuestRpgRepository(ctx)
        val seed = com.example.model.HeroIdentityCatalog.generateUniqueSeedCode("Lyra")
        val stageRoll = com.example.model.StageRatingCatalog.rollStartingStage(77L)
        val tokens = com.example.model.StageRatingCatalog.buildStartingStageTokens(
            existing = com.example.model.HeroIdentityCatalog.buildTokens(
                existingTokens = listOf(HeroClass.CHRONOMANCER.startNodeId),
                race = com.example.model.HeroRace.SYLVAN_ELF,
                gender = com.example.model.HeroGender.FEMALE,
                seedToken = seed
            ),
            roll = stageRoll
        )
        val starter = com.example.model.AetherCreature(
            userId = uid,
            speciesId = HeroClass.CHRONOMANCER.starterSpeciesId,
            customName = "Vespera",
            epithet = "Astral Partner",
            element = com.example.model.CreatureElement.ASTRAL.name,
            lore = "Met at the rain-swept Oakhaven gate.",
            personality = "Loyal and bright",
            level = 1L,
            bond = 30L
        )
        assertTrue(repo.createInitialHero("Lyra", HeroClass.CHRONOMANCER, starter, tokens).isSuccess)

        // Reload fresh repository instance simulating app relaunch -> Continue slot exists!
        val reloadedRepo = com.example.data.LocalGuestRpgRepository(ctx)
        val savedHero = com.example.model.HeroProfile(
            id = uid,
            userId = uid,
            heroName = "Lyra",
            heroClass = HeroClass.CHRONOMANCER.name,
            unlockedNodeIds = tokens
        )
        val dna = com.example.model.HeroIdentityCatalog.resolveDna(savedHero, reloadedLook)
        assertEquals(com.example.model.HeroRace.SYLVAN_ELF, dna.race)
        assertEquals(com.example.model.HeroGender.FEMALE, dna.gender)
        assertEquals(com.example.model.HeroCloakStyle.ASTRAL_VESTMENT, dna.cloakStyle)
        assertEquals(com.example.model.DistinguishingMark.AURA_HALO, dna.distinguishingMark)
        assertEquals(com.example.model.PortraitFrameStyle.ROYAL_DIAMOND, dna.frameStyle)
        assertEquals(com.example.model.HeroIdentityCatalog.accentPalette[2], dna.primaryAccent)
        assertTrue(dna.uniqueLookSummary.contains("Astral Vestment"))

        // 3. Play Opening Movie + Graphics Options persistence
        val opening = com.example.model.CinematicCutsceneCatalog.forOpeningPrologue(savedHero.heroName)
        assertTrue(opening.slides.any { it.caption.contains("Lyra") })
        val perf = com.example.data.DevicePerformanceManager(ctx)
        perf.setPreference(com.example.data.GraphicsModePreference.LITE)
        assertTrue(perf.state.value.lowGraphicsMode)
        assertFalse(perf.state.value.animationsEnabled)
        perf.setPreference(com.example.data.GraphicsModePreference.HIGH)
        assertFalse(perf.state.value.lowGraphicsMode)
        assertTrue(perf.state.value.animationsEnabled)

        // 4. Play Lady Lyra through ALL 9 Nomad Story chapters + ALL 9 Random Saga chapters
        val storyStore = NomadStoryStore(ctx, uid)
        storyStore.resetForNewGame()
        val sagaStore = ProceduralSagaStore(ctx, uid)
        val lyraSaga = sagaStore.resetForNewGame("Lyra")
        assertEquals(0, sagaStore.progress.value.cultivationQi)

        NomadStoryCatalog.chapters.forEach { ch ->
            storyStore.markChapterComplete(ch, ch.choices.firstOrNull()?.id)
        }
        assertTrue(storyStore.state.value.isCampaignComplete)

        lyraSaga.chapters.forEach { ch ->
            val extra = if (ch.kind == SagaChapterKind.RESCUE) 55 else 75
            sagaStore.markChapterComplete(ch, ch.choices.firstOrNull()?.id, extra)
        }
        assertTrue(sagaStore.progress.value.cultivationQi >= 900)
        assertEquals(9, sagaStore.progress.value.completedChapterIds.size)

        // 5. Simulate New Game battle with Sylvan Elf Chronomancer base stats + Astral spell vs Corvus!
        val corvus = NomadStoryCatalog.chapters.first { it.bossBattle != null }.bossBattle!!
        val tactics = FfActionCombatEngine.resolveFoeTactics(corvus.name, false, true, corvus.tacticsHint)
        val lyraMag = HeroClass.CHRONOMANCER.baseMag + com.example.model.HeroRace.SYLVAN_ELF.magBonus + 4
        val spellHit = FfActionCombatEngine.computeSkillHit(
            offensiveStat = lyraMag,
            powerMultiplier = 1.5f,
            skillElement = tactics.weakness,
            isAtMaxCap = false,
            foeDef = corvus.def,
            tactics = tactics,
            isStaggered = false,
            isScanned = true,
            rng = Random(7L)
        )
        assertTrue("Sylvan Elf Chronomancer weakness spell must hit hard (dmg=${spellHit.damage})", spellHit.damage >= 28)

        // 6. Trigger deliberate NEW GAME reset -> Story & Saga start cleanly at Ch.1, 0 Qi, new seed!
        storyStore.resetForNewGame()
        assertEquals(0, storyStore.state.value.completedChapterIds.size)
        assertEquals(StoryTownId.OAKHAVEN, storyStore.state.value.currentTownId)
        val nextSaga = sagaStore.resetForNewGame("Riven")
        assertNotEquals(lyraSaga.seed, nextSaga.seed)
        assertEquals(0, sagaStore.progress.value.cultivationQi)
        assertEquals(0, sagaStore.progress.value.completedChapterIds.size)
        assertEquals(1, sagaStore.progress.value.unlockedTownIds.size)

        // Confirm reloadedRepo itself persisted Lyra's exact save slot for Continue
        val loaded = reloadedRepo.observeHeroProfile(uid).firstOrNull()
        assertTrue("Reloaded repository must contain saved hero for Continue button", loaded != null)
        assertEquals("Lyra", loaded!!.heroName)
        assertEquals(HeroClass.CHRONOMANCER.name, loaded.heroClass)
        assertTrue(loaded.unlockedNodeIds.contains("race_elf"))
        assertTrue(loaded.unlockedNodeIds.contains("gender_female"))
    }

    @Test
    fun allSeventeenClassesAcrossRolesAndDifficultiesAreValidAndCombatReady() {
        val allClasses = HeroClass.entries
        assertEquals("Expected 17 rich classes", 17, allClasses.size)

        // All 6 combat roles & all 3 difficulty tiers (Easy / Medium / Hard) must be represented
        com.example.model.ClassRoleCategory.entries.forEach { role ->
            assertTrue("Role ${role.displayName} must have at least 2 classes", allClasses.count { it.roleCategory == role } >= 2)
        }
        com.example.model.ClassDifficulty.entries.forEach { diff ->
            assertTrue("Difficulty ${diff.displayName} must have at least 4 classes", allClasses.count { it.difficulty == diff } >= 4)
        }

        val tactics = FfActionCombatEngine.resolveFoeTactics("Vaelor's Enforcer", isArena = false, isBoss = true)

        allClasses.forEach { hc ->
            // Start node & starter companion & weapon progression & Limit Break & Drops
            assertTrue("Start node ${hc.startNodeId} missing for $hc", com.example.model.SphereGridCatalog.findNode(hc.startNodeId) != null)
            val beastSpec = com.example.model.GameWorldCatalog.speciesById(hc.starterSpeciesId)
            assertEquals(hc.starterSpeciesId, beastSpec.id)
            assertTrue("${hc.displayName} must offer 3 skill preview options", hc.skillPreviewOptions.size == 3)
            hc.skillPreviewOptions.forEach { opt ->
                val anim = opt.animationStyle()
                assertTrue(opt.skillName.isNotBlank())
                assertTrue(anim.displayName.isNotBlank())
            }

            val tier1Weapon = com.example.model.GameWorldCatalog.weaponGearInfo(hc, 1L)
            val tier70Weapon = com.example.model.GameWorldCatalog.weaponGearInfo(hc, 70L)
            assertTrue(tier1Weapon.name.isNotBlank() && tier70Weapon.name.contains("Celestial"))

            val limit = FfActionCombatEngine.limitBreakFor(hc)
            assertTrue(limit.hitCount >= 2 && limit.perHitMultiplier > 0f)

            val drops = com.example.model.BattleLootCatalog.classSkillDrops.filter { it.heroClass == hc }
            assertTrue("${hc.displayName} must have class skill drops", drops.isNotEmpty())

            assertTrue(
                "${hc.displayName} must have a recommended Ascension lineage",
                com.example.model.AscensionClass.entries.any { it.isRecommendedFor(hc) }
            )

            // Build profile & simulate starter skills + combo + primary skill strike
            val hero = com.example.model.HeroProfile(
                userId = "u_${hc.name.lowercase()}",
                heroName = "Tester",
                heroClass = hc.name,
                level = 5L,
                unlockedNodeIds = listOf(hc.startNodeId, "race_human", "gender_male")
            )
            val dna = com.example.model.HeroIdentityCatalog.resolveDna(hero)
            assertEquals(hc, dna.heroClass)

            val stats = com.example.model.SphereGridCatalog.computeStats(hero, null)
            val skills = com.example.model.SphereGridCatalog.buildBattleSkills(hero, null)
            assertTrue("${hc.displayName} should start with signature + tactical skill", skills.size >= 2)

            val offStat = if (skills.first().usesMagicStat) stats.mag else stats.atk
            val hit = FfActionCombatEngine.computeSkillHit(
                offensiveStat = offStat,
                powerMultiplier = skills.first().powerMultiplier,
                skillElement = FfElement.fromAnimationStyle(skills.first().animationStyle, skills.first().usesMagicStat),
                isAtMaxCap = false,
                foeDef = 10,
                tactics = tactics,
                isStaggered = false,
                isScanned = false,
                rng = Random(11L)
            )
            assertTrue("${hc.displayName} primary skill hit should deal solid damage", hit.damage >= 10)
        }
    }
}
