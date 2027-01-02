package com.example.model.survival

import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Data-driven weighted Frontier world event card.
 */
data class FrontierEventDefinition(
    val id: String,
    val title: String,
    val category: String,
    val baseWeight: Int,
    val cooldownDays: Int,
    val minPressureScore: Int = 0,
    val minUnrest: Int = 0,
    val requiredLaw: SurvivalLawId? = null,
    val scarMutation: SectorScar? = null,
    val outpostMutation: OutpostStatus? = null,
    val unrestDelta: Int = 0,
    val salvageDelta: Int = 0,
    val rationsDelta: Int = 0,
    val narrative: String
)

data class FrontierEventResolution(
    val event: FrontierEventDefinition,
    val affectedSectorId: String,
    val affectedSectorName: String,
    val pressureScore: Int,
    val summary: String
)

/**
 * Phase 2.1 Dynamic Frontier Events & Escalation Clock.
 * Weighted deck triggered by day, escalationIndex, sector unrest, active laws,
 * and composite pressureScore, with strict cooldowns and deduplication.
 */
object FrontierEventDeck {

    val catalog: List<FrontierEventDefinition> = listOf(
        FrontierEventDefinition(
            id = "evt_rift_surge",
            title = "Rift Surge",
            category = "RIFT",
            baseWeight = 34,
            cooldownDays = 3,
            minPressureScore = 18,
            scarMutation = SectorScar.RIFT_VEINS,
            outpostMutation = OutpostStatus.BESIEGED,
            unrestDelta = 16,
            narrative = "Violet fractures split the horizon; patrols thicken and salvage sparkles inside the scar."
        ),
        FrontierEventDefinition(
            id = "evt_convoy_fracture",
            title = "Convoy Fracture",
            category = "LOGISTICS",
            baseWeight = 30,
            cooldownDays = 3,
            minUnrest = 20,
            outpostMutation = OutpostStatus.RATIONED,
            unrestDelta = 10,
            salvageDelta = 18,
            narrative = "A guild supply wagon broke axle along the ridge. Unbanked salvage lies exposed."
        ),
        FrontierEventDefinition(
            id = "evt_charter_amendment",
            title = "Charter Amendment",
            category = "LAW",
            baseWeight = 26,
            cooldownDays = 4,
            minPressureScore = 24,
            unrestDelta = 8,
            rationsDelta = 1,
            narrative = "Sealed dispatches amend garrison quotas — +1 Ration issued alongside heightened patrol tension."
        ),
        FrontierEventDefinition(
            id = "evt_ash_squall",
            title = "Cinder Ashfall Squall",
            category = "WEATHER",
            baseWeight = 24,
            cooldownDays = 3,
            scarMutation = SectorScar.ASHFALL,
            unrestDelta = 12,
            narrative = "Glowing soot blankets the landmark; climbs and glides tax more AP until the wind turns."
        ),
        FrontierEventDefinition(
            id = "evt_flood_breach",
            title = "Aqueduct Flood Breach",
            category = "WEATHER",
            baseWeight = 20,
            cooldownDays = 4,
            scarMutation = SectorScar.FLOODED,
            outpostMutation = OutpostStatus.RATIONED,
            unrestDelta = 9,
            narrative = "Runoff breaches old stone channels, flooding the basin and driving scouts inland."
        ),
        FrontierEventDefinition(
            id = "evt_siege_horn",
            title = "Frontier Siege Horn",
            category = "WAR",
            baseWeight = 22,
            cooldownDays = 4,
            minPressureScore = 30,
            minUnrest = 40,
            scarMutation = SectorScar.SIEGED,
            outpostMutation = OutpostStatus.BESIEGED,
            unrestDelta = 18,
            salvageDelta = 24,
            narrative = "War horns echo across the contested pass — heavy defenders gather around rich crates."
        ),
        FrontierEventDefinition(
            id = "evt_relief_lanterns",
            title = "Hearth Relief Lanterns",
            category = "RELIEF",
            baseWeight = 18,
            cooldownDays = 4,
            outpostMutation = OutpostStatus.INTACT,
            unrestDelta = -14,
            rationsDelta = 1,
            narrative = "Exiles relight a roadside watchfire, calming sector unrest and dropping +1 Ration."
        )
    )

    /**
     * Advances the Frontier clock by 1 day, decrements cooldowns, draws at most one eligible
     * deduplicated event based on weighted pressureScore / unrest / laws, and applies its
     * deterministic mutation via [EpochGenerator.generateSnapshot].
     */
    fun advanceDayAndTrigger(
        current: FrontierSnapshot,
        rng: Random = Random(current.baseMapSeed xor (current.day * 7919L) xor (current.epochNumber * 313L))
    ): Pair<FrontierSnapshot, FrontierEventResolution?> {
        val nextDay = current.day + 1
        val decrementedCooldowns = current.eventCooldowns
            .mapValues { (_, cd) -> (cd - 1).coerceAtLeast(0) }
            .filterValues { it > 0 }

        val pressure = FrontierSnapshot.computePressureScore(
            daysSurvived = nextDay,
            campsCleared = current.campsCleared,
            gearTier = current.gearTier
        )
        val maxUnrest = current.sectors.maxOfOrNull { it.factionUnrest } ?: 0
        val activeLawIds = current.activeLaws.map { it.lawId }.toSet()

        val eligible = catalog.filter { evt ->
            val onCooldown = (decrementedCooldowns[evt.id] ?: 0) > 0
            val alreadySeenThisWindow = evt.id in current.seenEventIds && evt.cooldownDays > 0
            val lawOk = evt.requiredLaw == null || evt.requiredLaw in activeLawIds
            !onCooldown &&
                !alreadySeenThisWindow &&
                pressure >= evt.minPressureScore &&
                maxUnrest >= evt.minUnrest &&
                lawOk
        }

        // If every event has fired once, gracefully reset dedupe set while keeping cooldowns enforced
        val pool = if (eligible.isNotEmpty()) {
            eligible
        } else {
            catalog.filter { (decrementedCooldowns[it.id] ?: 0) == 0 }
        }
        val nextSeenBase = if (eligible.isNotEmpty()) current.seenEventIds else emptySet()

        if (pool.isEmpty()) {
            val quiet = current.copy(
                day = nextDay,
                eventCooldowns = decrementedCooldowns,
                seenEventIds = nextSeenBase,
                lastDispatchNote = "Day $nextDay: Quiet frontier watch (Pressure $pressure)."
            )
            return quiet to null
        }

        val weightedPool = pool.map { evt ->
            val pressureBoost = (pressure / 20) * 3
            val unrestBoost = if (evt.unrestDelta > 0 && maxUnrest >= 50) 8 else 0
            val weight = (evt.baseWeight + pressureBoost + unrestBoost).coerceAtLeast(1)
            evt to weight
        }
        val totalWeight = weightedPool.sumOf { it.second }
        var roll = rng.nextInt(totalWeight)
        var picked = weightedPool.first().first
        for ((evt, w) in weightedPool) {
            roll -= w
            if (roll < 0) {
                picked = evt
                break
            }
        }

        // Prefer a contested sector for hazards, or a struggling sector for relief
        val targetSector = if (picked.unrestDelta < 0) {
            current.sectors.maxByOrNull { it.factionUnrest } ?: current.currentSector
        } else {
            val candidates = current.sectors.filter { it.sectorId != "hearth_ridge" || nextDay >= 4 }
            val chosenList = if (candidates.isNotEmpty()) candidates else current.sectors
            chosenList[Math.floorMod(rng.nextInt(), chosenList.size)]
        }

        val nextEscalation = current.escalationIndex + if (pressure >= 48 && picked.id == "evt_rift_surge") 1 else 0
        val newMutation = PendingSectorMutation(
            sectorId = targetSector.sectorId,
            scar = picked.scarMutation,
            outpostStatus = picked.outpostMutation,
            unrestDelta = picked.unrestDelta,
            reason = picked.title,
            dayIssued = nextDay
        )
        val updatedCooldowns = decrementedCooldowns + (picked.id to picked.cooldownDays)
        val updatedSeen = nextSeenBase + picked.id
        val salvageGain = (picked.salvageDelta * current.globalSalvageMultiplier).roundToInt()
        val scarRecord = ChronicleScarRecord(
            id = "${picked.id}_d${nextDay}_e${current.epochNumber}",
            epochNumber = current.epochNumber,
            day = nextDay,
            sectorId = targetSector.sectorId,
            sectorName = targetSector.name,
            headline = "${picked.title} struck ${targetSector.name}"
        )

        val rebuilt = EpochGenerator.generateSnapshot(
            baseMapSeed = current.baseMapSeed,
            epochNumber = current.epochNumber,
            escalationIndex = nextEscalation,
            day = nextDay,
            campsCleared = current.campsCleared,
            gearTier = current.gearTier,
            heroRace = current.heroRace,
            currentSectorId = current.currentSectorId,
            heroAp = current.heroAp, // ZERO passive AP regen on day turn!
            maxAp = current.maxAp,
            heroHp = current.heroHp,
            maxHp = current.maxHp,
            rationsCount = (current.rationsCount + picked.rationsDelta).coerceAtLeast(0),
            unbankedSalvage = (current.unbankedSalvage + salvageGain).coerceAtLeast(0),
            bankedSalvage = current.bankedSalvage,
            pendingMutations = (current.pendingMutations + newMutation).takeLast(12),
            chronicleScars = (listOf(scarRecord) + current.chronicleScars).take(16),
            eventCooldowns = updatedCooldowns,
            seenEventIds = updatedSeen,
            dispatchNote = "Day $nextDay • ${picked.title} (${targetSector.name}): ${picked.narrative}"
        )

        val resolution = FrontierEventResolution(
            event = picked,
            affectedSectorId = targetSector.sectorId,
            affectedSectorName = targetSector.name,
            pressureScore = pressure,
            summary = "Day $nextDay • ${picked.title} in ${targetSector.name} (Pressure $pressure)"
        )
        return rebuilt to resolution
    }
}
