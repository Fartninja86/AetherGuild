package com.example.model.survival

import android.content.Context
import com.example.model.HeroRace
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Explicit AP recovery beats allowed by the zero-passive-regen survival contract.
 */
enum class ApRecoveryBeat(val label: String) {
    HEARTH_REST("Hearth Rest"),
    RATION_TONIC("Ration Tonic"),
    EPOCH_TRANSITION("Epoch Transition"),
    COMBAT_FINISHER("Combo Finisher"),
    PARRY_REFUND("Timed Parry")
}

/**
 * Phase 2.2 Consequence-Driven Settlements, Salvage & AP Recovery + local JSON persistence.
 * Keeps zero Firestore dependency inside the active gameplay loop.
 */
object FrontierRules {

    const val RATION_AP_RESTORE = 36
    const val RATION_HP_RESTORE = 42

    /**
     * Explicit beat: rest at a Hearth outpost. Amount scales with outpost health and Survival Laws.
     * Also banks any unbanked salvage safely!
     */
    fun restAtHearth(snapshot: FrontierSnapshot): FrontierSnapshot {
        val sector = snapshot.currentSector
        if (!sector.hasHearth) {
            return snapshot.copy(
                lastDispatchNote = "No hearth in ${sector.name} — travel to Hearth Ridge or Cinder Quarry, or spend a Ration."
            )
        }
        val restoreFrac = sector.outpostStatus.hearthApRestoreFraction * snapshot.globalHearthRecoveryMultiplier
        val restoredAp = (snapshot.maxAp * restoreFrac).roundToInt().coerceAtLeast(15)
        val nextAp = (snapshot.heroAp + restoredAp).coerceAtMost(snapshot.maxAp)
        val nextHp = (snapshot.heroHp + (snapshot.maxHp * restoreFrac).roundToInt()).coerceAtMost(snapshot.maxHp)
        val bankedNow = snapshot.unbankedSalvage
        val note = if (bankedNow > 0) {
            "Hearth (${sector.outpostStatus.displayName}): +$restoredAp AP & banked +$bankedNow salvage."
        } else {
            "Hearth (${sector.outpostStatus.displayName}): +$restoredAp AP recovered."
        }
        return snapshot.copy(
            heroAp = nextAp,
            heroHp = nextHp,
            bankedSalvage = snapshot.bankedSalvage + bankedNow,
            unbankedSalvage = 0,
            lastDispatchNote = note
        )
    }

    /**
     * Explicit beat: consume 1 Ration/Tonic anywhere on the Frontier to recover AP & HP.
     */
    fun useRationTonic(snapshot: FrontierSnapshot): FrontierSnapshot {
        if (snapshot.rationsCount <= 0) {
            return snapshot.copy(lastDispatchNote = "No Rations remaining — bank salvage at a hearth or push an Epoch.")
        }
        val nextAp = (snapshot.heroAp + RATION_AP_RESTORE).coerceAtMost(snapshot.maxAp)
        val nextHp = (snapshot.heroHp + RATION_HP_RESTORE).coerceAtMost(snapshot.maxHp)
        return snapshot.copy(
            rationsCount = snapshot.rationsCount - 1,
            heroAp = nextAp,
            heroHp = nextHp,
            lastDispatchNote = "Ration consumed: +$RATION_AP_RESTORE AP, +$RATION_HP_RESTORE HP (${snapshot.rationsCount - 1} left)."
        )
    }

    /**
     * Resolves a won Frontier encounter: adds unbanked salvage (subject to sector/law multiplier),
     * increments campsCleared, preserves combat HP/AP (zero free full refill!).
     */
    fun resolveCombatVictory(
        snapshot: FrontierSnapshot,
        combat: FrontierCombatState
    ): FrontierSnapshot {
        val sector = snapshot.currentSector
        val rawSalvage = (28 + snapshot.epochNumber * 6 + if (sector.isContested) 12 else 0)
        val earnedSalvage = (rawSalvage * sector.salvageYieldMult).roundToInt()
        val scar = ChronicleScarRecord(
            id = "win_${sector.sectorId}_d${snapshot.day}_c${snapshot.campsCleared + 1}",
            epochNumber = snapshot.epochNumber,
            day = snapshot.day,
            sectorId = sector.sectorId,
            sectorName = sector.name,
            headline = "Cleared ${combat.foeName} (+$earnedSalvage unbanked salvage)"
        )
        return snapshot.copy(
            heroHp = combat.heroHp.coerceIn(1, snapshot.maxHp),
            heroAp = combat.heroAp.coerceIn(0, snapshot.maxAp),
            campsCleared = snapshot.campsCleared + 1,
            unbankedSalvage = snapshot.unbankedSalvage + earnedSalvage,
            chronicleScars = (listOf(scar) + snapshot.chronicleScars).take(16),
            lastDispatchNote = "Victory! +$earnedSalvage unbanked salvage. Reach a hearth to bank it safely."
        )
    }

    /**
     * Expedition-loss stakes (Phase 2.2):
     * - Drops ONLY unbanked salvage.
     * - Preserves baseMapSeed, epochNumber, activeLaws, bankedSalvage.
     * - Appends a compact ChronicleScarRecord and pulls the hero back to the nearest hearth sector
     *   with critical HP/AP so they can recover via an explicit hearth beat.
     */
    fun resolveCombatDefeat(
        snapshot: FrontierSnapshot,
        combat: FrontierCombatState
    ): FrontierSnapshot {
        val sector = snapshot.currentSector
        val lostSalvage = snapshot.unbankedSalvage
        val safeHearthSector = snapshot.sectors.firstOrNull { it.hasHearth } ?: snapshot.sectors.first()
        val scar = ChronicleScarRecord(
            id = "defeat_${sector.sectorId}_d${snapshot.day}_e${snapshot.epochNumber}",
            epochNumber = snapshot.epochNumber,
            day = snapshot.day,
            sectorId = sector.sectorId,
            sectorName = sector.name,
            headline = "Felled by ${combat.foeName} — dropped $lostSalvage unbanked salvage",
            lostUnbankedSalvage = lostSalvage
        )
        return snapshot.copy(
            currentSectorId = safeHearthSector.sectorId,
            heroHp = (snapshot.maxHp * 0.25f).roundToInt().coerceAtLeast(15),
            heroAp = (snapshot.heroAp.coerceAtMost(12)), // low AP; recover explicitly at hearth!
            unbankedSalvage = 0,
            chronicleScars = (listOf(scar) + snapshot.chronicleScars).take(16),
            lastDispatchNote = "Defeated in ${sector.name}! Dropped $lostSalvage unbanked salvage. Recovered at ${safeHearthSector.name} — rest at the hearth."
        )
    }

    /**
     * Spend banked salvage to upgrade frontier gearTier (+1 ATK/DEF tier & higher pressureScore).
     */
    fun upgradeGearAtHearth(snapshot: FrontierSnapshot): FrontierSnapshot {
        val cost = 45 + (snapshot.gearTier - 1) * 35
        if (snapshot.bankedSalvage < cost) {
            return snapshot.copy(
                lastDispatchNote = "Need $cost banked salvage to reinforce gear (have ${snapshot.bankedSalvage})."
            )
        }
        return snapshot.copy(
            bankedSalvage = snapshot.bankedSalvage - cost,
            gearTier = snapshot.gearTier + 1,
            lastDispatchNote = "Gear reinforced to Tier ${snapshot.gearTier + 1}! (-$cost banked salvage)."
        )
    }

    fun travelToSector(snapshot: FrontierSnapshot, targetSectorId: String): FrontierSnapshot {
        if (targetSectorId == snapshot.currentSectorId) return snapshot
        val target = snapshot.sectors.firstOrNull { it.sectorId == targetSectorId } ?: return snapshot
        val (moved, res) = FrontierApTraversal.execute(snapshot, FrontierTraversalVerb.RUN)
        return moved.copy(
            currentSectorId = target.sectorId,
            lastDispatchNote = "Moved to ${target.name} (${target.scar.shortTag} • ${target.outpostStatus.displayName}) — ${res.feedbackText}"
        )
    }
}

/**
 * Pure local SharedPreferences JSON store for [FrontierSnapshot].
 */
class FrontierPersistenceStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun save(snapshot: FrontierSnapshot) {
        val json = encode(snapshot).toString()
        prefs.edit().putString(KEY_SNAPSHOT, json).commit()
    }

    fun load(): FrontierSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { decode(JSONObject(raw)) }.getOrNull()
    }

    fun clear() {
        prefs.edit().remove(KEY_SNAPSHOT).commit()
    }

    internal fun encode(snapshot: FrontierSnapshot): JSONObject = JSONObject().apply {
        put("baseMapSeed", snapshot.baseMapSeed)
        put("epochNumber", snapshot.epochNumber)
        put("escalationIndex", snapshot.escalationIndex)
        put("day", snapshot.day)
        put("campsCleared", snapshot.campsCleared)
        put("gearTier", snapshot.gearTier)
        put("currentSectorId", snapshot.currentSectorId)
        put("heroRace", snapshot.heroRace.id)
        put("heroAp", snapshot.heroAp)
        put("maxAp", snapshot.maxAp)
        put("heroHp", snapshot.heroHp)
        put("maxHp", snapshot.maxHp)
        put("rationsCount", snapshot.rationsCount)
        put("unbankedSalvage", snapshot.unbankedSalvage)
        put("bankedSalvage", snapshot.bankedSalvage)
        put("lastDispatchNote", snapshot.lastDispatchNote)

        val muts = JSONArray()
        snapshot.pendingMutations.forEach { m ->
            muts.put(JSONObject().apply {
                put("sectorId", m.sectorId)
                put("scar", m.scar?.name ?: "")
                put("outpostStatus", m.outpostStatus?.name ?: "")
                put("unrestDelta", m.unrestDelta)
                put("reason", m.reason)
                put("dayIssued", m.dayIssued)
            })
        }
        put("pendingMutations", muts)

        val scars = JSONArray()
        snapshot.chronicleScars.forEach { s ->
            scars.put(JSONObject().apply {
                put("id", s.id)
                put("epochNumber", s.epochNumber)
                put("day", s.day)
                put("sectorId", s.sectorId)
                put("sectorName", s.sectorName)
                put("headline", s.headline)
                put("lostUnbankedSalvage", s.lostUnbankedSalvage)
            })
        }
        put("chronicleScars", scars)

        val cds = JSONObject()
        snapshot.eventCooldowns.forEach { (k, v) -> cds.put(k, v) }
        put("eventCooldowns", cds)

        put("seenEventIds", JSONArray(snapshot.seenEventIds.toList()))
    }

    internal fun decode(obj: JSONObject): FrontierSnapshot {
        val muts = buildList {
            val arr = obj.optJSONArray("pendingMutations") ?: return@buildList
            for (i in 0 until arr.length()) {
                val m = arr.optJSONObject(i) ?: continue
                add(
                    PendingSectorMutation(
                        sectorId = m.getString("sectorId"),
                        scar = m.optString("scar").takeIf { it.isNotBlank() }?.let { raw ->
                            SectorScar.entries.firstOrNull { it.name == raw }
                        },
                        outpostStatus = m.optString("outpostStatus").takeIf { it.isNotBlank() }?.let { raw ->
                            OutpostStatus.entries.firstOrNull { it.name == raw }
                        },
                        unrestDelta = m.optInt("unrestDelta", 0),
                        reason = m.optString("reason"),
                        dayIssued = m.optInt("dayIssued", 1)
                    )
                )
            }
        }
        val scars = buildList {
            val arr = obj.optJSONArray("chronicleScars") ?: return@buildList
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                add(
                    ChronicleScarRecord(
                        id = s.optString("id"),
                        epochNumber = s.optInt("epochNumber", 1),
                        day = s.optInt("day", 1),
                        sectorId = s.optString("sectorId"),
                        sectorName = s.optString("sectorName"),
                        headline = s.optString("headline"),
                        lostUnbankedSalvage = s.optInt("lostUnbankedSalvage", 0)
                    )
                )
            }
        }
        val cds = buildMap {
            val c = obj.optJSONObject("eventCooldowns") ?: return@buildMap
            val keys = c.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                put(k, c.optInt(k, 0))
            }
        }
        val seen = buildSet {
            val arr = obj.optJSONArray("seenEventIds") ?: return@buildSet
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotBlank()) add(id)
            }
        }
        val raceId = obj.optString("heroRace", HeroRace.HUMAN.id)
        val race = HeroRace.entries.firstOrNull { it.id == raceId } ?: HeroRace.HUMAN

        return EpochGenerator.generateSnapshot(
            baseMapSeed = obj.getLong("baseMapSeed"),
            epochNumber = obj.optInt("epochNumber", 1),
            escalationIndex = obj.optInt("escalationIndex", 0),
            day = obj.optInt("day", 1),
            campsCleared = obj.optInt("campsCleared", 0),
            gearTier = obj.optInt("gearTier", 1),
            heroRace = race,
            currentSectorId = obj.optString("currentSectorId", "hearth_ridge"),
            heroAp = obj.optInt("heroAp", FrontierSnapshot.DEFAULT_MAX_AP),
            maxAp = obj.optInt("maxAp", FrontierSnapshot.DEFAULT_MAX_AP),
            heroHp = obj.optInt("heroHp", FrontierSnapshot.DEFAULT_MAX_HP),
            maxHp = obj.optInt("maxHp", FrontierSnapshot.DEFAULT_MAX_HP),
            rationsCount = obj.optInt("rationsCount", FrontierSnapshot.DEFAULT_RATIONS),
            unbankedSalvage = obj.optInt("unbankedSalvage", 0),
            bankedSalvage = obj.optInt("bankedSalvage", 0),
            pendingMutations = muts,
            chronicleScars = scars,
            eventCooldowns = cds,
            seenEventIds = seen,
            dispatchNote = obj.optString("lastDispatchNote").takeIf { it.isNotBlank() }
        )
    }

    companion object {
        private const val PREFS_NAME = "rift_frontier_slice_prefs"
        private const val KEY_SNAPSHOT = "active_frontier_snapshot_json"
    }
}
