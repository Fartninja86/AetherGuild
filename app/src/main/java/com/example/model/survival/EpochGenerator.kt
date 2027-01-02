package com.example.model.survival

import com.example.model.HeroRace
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Deterministic Epoch & Survival Law generator.
 * Uses the exact same base geography keyed by [baseMapSeed], mutating scars,
 * faction unrest, outpost health, and 2–3 written Survival Laws from
 * `(baseMapSeed, epochNumber, escalationIndex)` plus queued [pendingMutations].
 */
object EpochGenerator {

    private data class BaseSectorBlueprint(
        val id: String,
        val name: String,
        val landmark: String,
        val hasHearth: Boolean,
        val baseUnrest: Int,
        val foeName: String,
        val foeHp: Int,
        val foeAtk: Int,
        val foeDef: Int,
        val compassBearingDeg: Float
    )

    private val baseBlueprints = listOf(
        BaseSectorBlueprint(
            id = "hearth_ridge",
            name = "Hearth Ridge",
            landmark = "Lantern Watchtower",
            hasHearth = true,
            baseUnrest = 18,
            foeName = "Ashbrand Raider",
            foeHp = 95,
            foeAtk = 14,
            foeDef = 5,
            compassBearingDeg = 0f
        ),
        BaseSectorBlueprint(
            id = "sunken_causeway",
            name = "Sunken Causeway",
            landmark = "Broken Aqueduct",
            hasHearth = false,
            baseUnrest = 44,
            foeName = "Tideglass Stalker",
            foeHp = 115,
            foeAtk = 17,
            foeDef = 7,
            compassBearingDeg = 72f
        ),
        BaseSectorBlueprint(
            id = "cinder_quarry",
            name = "Cinder Quarry",
            landmark = "Slag Crane Arch",
            hasHearth = true,
            baseUnrest = 52,
            foeName = "Ember-Scarred Warden",
            foeHp = 132,
            foeAtk = 20,
            foeDef = 9,
            compassBearingDeg = 144f
        ),
        BaseSectorBlueprint(
            id = "gale_viaduct",
            name = "Gale Viaduct",
            landmark = "Highline Windmill",
            hasHearth = false,
            baseUnrest = 58,
            foeName = "Stormfront Duelist",
            foeHp = 128,
            foeAtk = 21,
            foeDef = 8,
            compassBearingDeg = 216f
        ),
        BaseSectorBlueprint(
            id = "rift_bastion",
            name = "Rift Bastion",
            landmark = "Fractured Obelisk",
            hasHearth = false,
            baseUnrest = 70,
            foeName = "Rift Sovereign Vanguard",
            foeHp = 165,
            foeAtk = 24,
            foeDef = 11,
            compassBearingDeg = 288f
        )
    )

    private fun seedFor(baseMapSeed: Long, epochNumber: Int, escalationIndex: Int): Long {
        var h = baseMapSeed xor 0x9E3779B97F4A7C15UL.toLong()
        h = (h xor (epochNumber.toLong() * 0xBF58476D1CE4E5B9UL.toLong()))
        h = (h * 0x94D049BB133111EBUL.toLong())
        h = h xor (escalationIndex.toLong() * 0x517CC1B727220A95UL.toLong())
        return h xor (h ushr 31)
    }

    /**
     * Builds the deterministic sector list and 2–3 written Survival Laws for an Epoch.
     * Guarantees that epochNumber 1 vs epochNumber 2 with the same [baseMapSeed] shifts
     * at least one sector scar, one faction unrest delta, and one AP/combat modifier.
     */
    fun generateSnapshot(
        baseMapSeed: Long,
        epochNumber: Int,
        escalationIndex: Int,
        day: Int = 1,
        campsCleared: Int = 0,
        gearTier: Int = 1,
        heroRace: HeroRace = HeroRace.HUMAN,
        currentSectorId: String = baseBlueprints.first().id,
        heroAp: Int = FrontierSnapshot.DEFAULT_MAX_AP,
        maxAp: Int = FrontierSnapshot.DEFAULT_MAX_AP,
        heroHp: Int = FrontierSnapshot.DEFAULT_MAX_HP,
        maxHp: Int = FrontierSnapshot.DEFAULT_MAX_HP,
        rationsCount: Int = FrontierSnapshot.DEFAULT_RATIONS,
        unbankedSalvage: Int = 0,
        bankedSalvage: Int = 0,
        pendingMutations: List<PendingSectorMutation> = emptyList(),
        chronicleScars: List<ChronicleScarRecord> = emptyList(),
        eventCooldowns: Map<String, Int> = emptyMap(),
        seenEventIds: Set<String> = emptySet(),
        dispatchNote: String? = null
    ): FrontierSnapshot {
        val safeEpoch = epochNumber.coerceAtLeast(1)
        val safeEsc = escalationIndex.coerceAtLeast(0)
        val rng = Random(seedFor(baseMapSeed, safeEpoch, safeEsc))

        // Select 2–3 distinct Survival Laws deterministically, guaranteed to shift across epochs
        val allLaws = SurvivalLawId.entries
        val lawCount = 2 + ((safeEpoch + rng.nextInt(2)) % 2) // always 2 or 3
        val startOffset = Math.floorMod((baseMapSeed.toInt() + safeEpoch * 2 + safeEsc), allLaws.size)
        val chosenLaws = mutableListOf<SurvivalLawId>()
        var cursor = startOffset
        while (chosenLaws.size < lawCount) {
            val candidate = allLaws[Math.floorMod(cursor, allLaws.size)]
            if (candidate !in chosenLaws) chosenLaws += candidate
            cursor += 1 + rng.nextInt(2)
        }
        val laws = chosenLaws.map { law ->
            EraCharterRule(
                lawId = law,
                title = law.title,
                writtenRule = law.summary,
                epochNumber = safeEpoch
            )
        }

        val globalApMult = laws.fold(1.0f) { acc, r -> acc * r.lawId.apCostMultiplier }
            .coerceIn(0.80f, 1.50f)
        val globalAtkMult = laws.fold(1.0f) { acc, r -> acc * r.lawId.enemyAtkMultiplier }
            .coerceIn(0.85f, 1.65f)
        val globalSalvageMult = laws.fold(1.0f) { acc, r -> acc * r.lawId.salvageMultiplier }
            .coerceIn(0.80f, 2.00f)
        val globalHearthMult = laws.fold(1.0f) { acc, r -> acc * r.lawId.hearthRecoveryMultiplier }
            .coerceIn(0.50f, 1.25f)
        val charterDiscount = laws.sumOf { it.lawId.charterSkillDiscount }.coerceAtMost(8)

        val mutatedScars = SectorScar.entries.filter { it != SectorScar.CLEAR }
        val guaranteedShiftIdx = Math.floorMod(safeEpoch, baseBlueprints.size)
        val mutationsBySector = pendingMutations.groupBy { it.sectorId }

        val sectors = baseBlueprints.mapIndexed { idx, bp ->
            val baseScar = when {
                idx == guaranteedShiftIdx -> {
                    // Rotate deterministically with epochNumber so Epoch 1 != Epoch 2
                    mutatedScars[Math.floorMod(idx + safeEpoch + safeEsc, mutatedScars.size)]
                }
                idx == 0 && safeEpoch == 1 && safeEsc == 0 -> SectorScar.CLEAR
                rng.nextFloat() < (0.35f + safeEpoch * 0.10f + safeEsc * 0.08f).coerceAtMost(0.85f) -> {
                    mutatedScars[rng.nextInt(mutatedScars.size)]
                }
                else -> SectorScar.CLEAR
            }

            val epochUnrestShift = (safeEpoch - 1) * 9 + safeEsc * 6 + rng.nextInt(-6, 11)
            val queued = mutationsBySector[bp.id].orEmpty()
            val finalScar = queued.lastOrNull { it.scar != null }?.scar ?: baseScar
            val unrest = (bp.baseUnrest + epochUnrestShift + queued.sumOf { it.unrestDelta }).coerceIn(5, 100)

            val defaultOutpost = when {
                unrest >= 82 -> OutpostStatus.RUINED
                unrest >= 64 || finalScar == SectorScar.SIEGED -> OutpostStatus.BESIEGED
                unrest >= 38 || finalScar != SectorScar.CLEAR -> OutpostStatus.RATIONED
                else -> OutpostStatus.INTACT
            }
            val finalOutpost = queued.lastOrNull { it.outpostStatus != null }?.outpostStatus ?: defaultOutpost

            val apMod = (globalApMult * finalScar.apCostMultiplier).coerceIn(0.80f, 1.75f)
            val enemyScale = 1f + (safeEpoch - 1) * 0.16f + safeEsc * 0.09f
            val foeHp = (bp.foeHp * enemyScale).roundToInt().coerceAtLeast(60)
            val foeAtk = (bp.foeAtk * enemyScale * globalAtkMult).roundToInt().coerceAtLeast(10)
            val foeDef = (bp.foeDef + (safeEpoch - 1) * 2 + safeEsc).coerceAtLeast(3)
            val salvageMult = globalSalvageMult * if (finalScar == SectorScar.SIEGED || finalScar == SectorScar.RIFT_VEINS) 1.25f else 1.0f

            SectorFrontierState(
                sectorId = bp.id,
                name = bp.name,
                landmark = bp.landmark,
                isContested = unrest >= 40 || finalScar != SectorScar.CLEAR || finalOutpost == OutpostStatus.BESIEGED,
                hasHearth = bp.hasHearth,
                scar = finalScar,
                outpostStatus = finalOutpost,
                factionUnrest = unrest,
                apModifier = apMod,
                combatEnemyAtkMult = globalAtkMult * enemyScale,
                salvageYieldMult = salvageMult,
                foeName = bp.foeName,
                foeBaseHp = foeHp,
                foeBaseAtk = foeAtk,
                foeBaseDef = foeDef,
                compassBearingDeg = bp.compassBearingDeg
            )
        }

        val resolvedSectorId = if (sectors.any { it.sectorId == currentSectorId }) {
            currentSectorId
        } else {
            sectors.first().sectorId
        }

        return FrontierSnapshot(
            baseMapSeed = baseMapSeed,
            epochNumber = safeEpoch,
            escalationIndex = safeEsc,
            day = day.coerceAtLeast(1),
            campsCleared = campsCleared.coerceAtLeast(0),
            gearTier = gearTier.coerceAtLeast(1),
            currentSectorId = resolvedSectorId,
            heroRace = heroRace,
            heroAp = heroAp.coerceIn(0, maxAp),
            maxAp = maxAp,
            heroHp = heroHp.coerceIn(1, maxHp),
            maxHp = maxHp,
            rationsCount = rationsCount.coerceAtLeast(0),
            unbankedSalvage = unbankedSalvage.coerceAtLeast(0),
            bankedSalvage = bankedSalvage.coerceAtLeast(0),
            activeLaws = laws,
            sectors = sectors,
            pendingMutations = pendingMutations,
            chronicleScars = chronicleScars,
            eventCooldowns = eventCooldowns,
            seenEventIds = seenEventIds,
            lastDispatchNote = dispatchNote
                ?: "Epoch $safeEpoch sealed • ${laws.size} Survival Laws active • Zero passive AP regen.",
            globalApCostMultiplier = globalApMult,
            globalEnemyAtkMultiplier = globalAtkMult,
            globalSalvageMultiplier = globalSalvageMult,
            globalHearthRecoveryMultiplier = globalHearthMult,
            charterSkillApDiscount = charterDiscount
        )
    }

    /**
     * Advances the same geography into the next Epoch (explicit AP beat + new laws + new scars).
     */
    fun rollNextEpoch(current: FrontierSnapshot): FrontierSnapshot {
        val nextEpoch = current.epochNumber + 1
        val nextEsc = current.escalationIndex + 1
        val hearthBonus = (current.maxAp * 0.65f * current.globalHearthRecoveryMultiplier).roundToInt()
        val recoveredAp = (current.heroAp + hearthBonus).coerceAtMost(current.maxAp)
        val scarEntry = ChronicleScarRecord(
            id = "epoch_${nextEpoch}_d${current.day}",
            epochNumber = nextEpoch,
            day = current.day,
            sectorId = current.currentSectorId,
            sectorName = current.currentSector.name,
            headline = "Epoch $nextEpoch dawned — frontier scars rotated (+$hearthBonus AP)"
        )
        return generateSnapshot(
            baseMapSeed = current.baseMapSeed,
            epochNumber = nextEpoch,
            escalationIndex = nextEsc,
            day = current.day + 1,
            campsCleared = current.campsCleared,
            gearTier = current.gearTier,
            heroRace = current.heroRace,
            currentSectorId = current.currentSectorId,
            heroAp = recoveredAp,
            maxAp = current.maxAp,
            heroHp = current.maxHp,
            maxHp = current.maxHp,
            rationsCount = current.rationsCount + 1,
            unbankedSalvage = current.unbankedSalvage,
            bankedSalvage = current.bankedSalvage,
            pendingMutations = current.pendingMutations.takeLast(6),
            chronicleScars = (listOf(scarEntry) + current.chronicleScars).take(16),
            eventCooldowns = current.eventCooldowns,
            seenEventIds = current.seenEventIds,
            dispatchNote = "Epoch $nextEpoch turned! +1 Ration, +$hearthBonus AP recovery, new Survival Laws sealed."
        )
    }
}
