package com.example.model

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class MountAndTravelState(
    val currentMapNodeId: String = "oakhaven",
    val visitedNodeIds: Set<String> = setOf("oakhaven"),
    val equippedMountId: String = "oakhaven_steed",
    val unlockedMountIds: Set<String> = setOf("oakhaven_steed"),
    val mountXpMap: Map<String, Long> = mapOf("oakhaven_steed" to 0L),
    val profXpMap: Map<String, Long> = mapOf("oakhaven_steed" to 0L),
    val usesCountMap: Map<String, Int> = emptyMap(),
    val racesWonMap: Map<String, Int> = emptyMap(),
    val upgradesMap: Map<String, Map<MountUpgradeKind, Int>> = emptyMap(),
    val ownedGearIds: Set<String> = setOf("gear_saddle_leather", "gear_shoes_iron", "gear_barding_scout"),
    val equippedGear: Map<MountGearSlot, String> = mapOf(
        MountGearSlot.SADDLE_COCKPIT to "gear_saddle_leather",
        MountGearSlot.HOOVES_THRUSTERS to "gear_shoes_iron",
        MountGearSlot.BARDING_ARMOR to "gear_barding_scout"
    ),
    val wonCupIds: Set<String> = emptySet(),
    val completedEventIds: Set<String> = emptySet(),
    val bestRaceMs: Map<String, Long> = emptyMap(),
    val tutorialCompleted: Boolean = false
) {
    fun activeMountSpec(): MountSpec = MountAndWorldMapCatalog.mountById(equippedMountId)

    fun statsFor(mountId: String): ComputedMountStats {
        val spec = MountAndWorldMapCatalog.mountById(mountId)
        return MountAndWorldMapCatalog.computeEffectiveStats(
            mount = spec,
            mountXp = mountXpMap[mountId] ?: 0L,
            profXp = profXpMap[mountId] ?: 0L,
            upgrades = upgradesMap[mountId].orEmpty(),
            equippedGear = if (mountId == equippedMountId) equippedGear else emptyMap()
        )
    }

    fun activeMountStats(): ComputedMountStats = statsFor(equippedMountId)

    fun isNodeUnlocked(node: WorldMapNode, storyProgress: NomadStoryProgress): Boolean =
        node.unlockedByDefault ||
            (node.linkedStoryTown != null && storyProgress.unlockedTownIds.contains(node.linkedStoryTown))

    fun hasVisited(nodeId: String): Boolean = visitedNodeIds.contains(nodeId)

    fun canFastTravelTo(
        node: WorldMapNode,
        storyProgress: NomadStoryProgress,
        heroGold: Long
    ): Boolean =
        isNodeUnlocked(node, storyProgress) &&
            hasVisited(node.id) &&
            currentMapNodeId != node.id &&
            heroGold >= node.fastTravelCostGold
}

class MountAndTravelStore(context: Context, userId: String) {
    private val appContext = context.applicationContext
    private val key = "mount_travel_${userId.ifBlank { "guest" }}"
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<MountAndTravelState> = _state.asStateFlow()

    private fun load(): MountAndTravelState {
        val raw = prefs.getString(key, null) ?: return MountAndTravelState()
        return runCatching {
            val obj = JSONObject(raw)
            val visited = mutableSetOf("oakhaven")
            obj.optJSONArray("visited")?.let { arr ->
                for (i in 0 until arr.length()) visited += arr.optString(i)
            }
            val unlocked = mutableSetOf("oakhaven_steed")
            obj.optJSONArray("unlockedMounts")?.let { arr ->
                for (i in 0 until arr.length()) unlocked += arr.optString(i)
            }
            val xpMap = mutableMapOf<String, Long>()
            obj.optJSONObject("mountXp")?.let { m -> m.keys().forEach { k -> xpMap[k] = m.optLong(k, 0L) } }
            val profMap = mutableMapOf<String, Long>()
            obj.optJSONObject("profXp")?.let { m -> m.keys().forEach { k -> profMap[k] = m.optLong(k, 0L) } }
            val usesMap = mutableMapOf<String, Int>()
            obj.optJSONObject("uses")?.let { m -> m.keys().forEach { k -> usesMap[k] = m.optInt(k, 0) } }
            val winsMap = mutableMapOf<String, Int>()
            obj.optJSONObject("wins")?.let { m -> m.keys().forEach { k -> winsMap[k] = m.optInt(k, 0) } }

            val upgMap = mutableMapOf<String, Map<MountUpgradeKind, Int>>()
            obj.optJSONObject("upgrades")?.let { root ->
                root.keys().forEach { mid ->
                    val inner = root.optJSONObject(mid) ?: return@forEach
                    val perMount = mutableMapOf<MountUpgradeKind, Int>()
                    MountUpgradeKind.entries.forEach { kind ->
                        val v = inner.optInt(kind.name, 0)
                        if (v > 0) perMount[kind] = v
                    }
                    upgMap[mid] = perMount
                }
            }

            val ownedGear = mutableSetOf("gear_saddle_leather", "gear_shoes_iron", "gear_barding_scout")
            obj.optJSONArray("ownedGear")?.let { arr ->
                for (i in 0 until arr.length()) ownedGear += arr.optString(i)
            }
            val eqGear = mutableMapOf(
                MountGearSlot.SADDLE_COCKPIT to "gear_saddle_leather",
                MountGearSlot.HOOVES_THRUSTERS to "gear_shoes_iron",
                MountGearSlot.BARDING_ARMOR to "gear_barding_scout"
            )
            obj.optJSONObject("equippedGear")?.let { gObj ->
                MountGearSlot.entries.forEach { slot ->
                    val gid = gObj.optString(slot.name, "")
                    if (gid.isNotBlank()) eqGear[slot] = gid
                }
            }

            val cups = mutableSetOf<String>()
            obj.optJSONArray("wonCups")?.let { arr -> for (i in 0 until arr.length()) cups += arr.optString(i) }
            val events = mutableSetOf<String>()
            obj.optJSONArray("doneEvents")?.let { arr -> for (i in 0 until arr.length()) events += arr.optString(i) }
            val bestMs = mutableMapOf<String, Long>()
            obj.optJSONObject("bestMs")?.let { m -> m.keys().forEach { k -> bestMs[k] = m.optLong(k, 0L) } }

            MountAndTravelState(
                currentMapNodeId = obj.optString("currentNode", "oakhaven").ifBlank { "oakhaven" },
                visitedNodeIds = visited,
                equippedMountId = obj.optString("equippedMount", "oakhaven_steed").ifBlank { "oakhaven_steed" },
                unlockedMountIds = unlocked,
                mountXpMap = xpMap,
                profXpMap = profMap,
                usesCountMap = usesMap,
                racesWonMap = winsMap,
                upgradesMap = upgMap,
                ownedGearIds = ownedGear,
                equippedGear = eqGear,
                wonCupIds = cups,
                completedEventIds = events,
                bestRaceMs = bestMs,
                tutorialCompleted = obj.optBoolean("tutorialDone", false)
            )
        }.getOrDefault(MountAndTravelState())
    }

    private fun save(next: MountAndTravelState) {
        _state.value = next
        val obj = JSONObject().apply {
            put("currentNode", next.currentMapNodeId)
            put("visited", JSONArray(next.visitedNodeIds.toList()))
            put("equippedMount", next.equippedMountId)
            put("unlockedMounts", JSONArray(next.unlockedMountIds.toList()))
            put("mountXp", JSONObject().apply { next.mountXpMap.forEach { (k, v) -> put(k, v) } })
            put("profXp", JSONObject().apply { next.profXpMap.forEach { (k, v) -> put(k, v) } })
            put("uses", JSONObject().apply { next.usesCountMap.forEach { (k, v) -> put(k, v) } })
            put("wins", JSONObject().apply { next.racesWonMap.forEach { (k, v) -> put(k, v) } })
            put("upgrades", JSONObject().apply {
                next.upgradesMap.forEach { (mid, m) ->
                    put(mid, JSONObject().apply { m.forEach { (k, v) -> put(k.name, v) } })
                }
            })
            put("ownedGear", JSONArray(next.ownedGearIds.toList()))
            put("equippedGear", JSONObject().apply { next.equippedGear.forEach { (k, v) -> put(k.name, v) } })
            put("wonCups", JSONArray(next.wonCupIds.toList()))
            put("doneEvents", JSONArray(next.completedEventIds.toList()))
            put("bestMs", JSONObject().apply { next.bestRaceMs.forEach { (k, v) -> put(k, v) } })
            put("tutorialDone", next.tutorialCompleted)
        }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    fun recordFastTravel(node: WorldMapNode): MountAndTravelState {
        val cur = _state.value
        val mid = cur.equippedMountId
        val nextXp = (cur.mountXpMap[mid] ?: 0L) + node.travelMountXp
        val nextProf = (cur.profXpMap[mid] ?: 0L) + node.travelProfXp
        val nextUses = (cur.usesCountMap[mid] ?: 0) + 1
        val next = cur.copy(
            currentMapNodeId = node.id,
            visitedNodeIds = cur.visitedNodeIds + node.id,
            mountXpMap = cur.mountXpMap + (mid to nextXp),
            profXpMap = cur.profXpMap + (mid to nextProf),
            usesCountMap = cur.usesCountMap + (mid to nextUses)
        )
        save(next)
        return next
    }

    fun markVisited(node: WorldMapNode): MountAndTravelState {
        val cur = _state.value
        val next = cur.copy(
            currentMapNodeId = node.id,
            visitedNodeIds = cur.visitedNodeIds + node.id
        )
        save(next)
        return next
    }

    fun syncCurrentTown(townId: StoryTownId) {
        val matchingNode = MountAndWorldMapCatalog.mapNodes.firstOrNull { it.linkedStoryTown == townId } ?: return
        val cur = _state.value
        if (cur.currentMapNodeId == matchingNode.id) return
        save(cur.copy(currentMapNodeId = matchingNode.id, visitedNodeIds = cur.visitedNodeIds + matchingNode.id))
    }

    fun equipMount(mountId: String) {
        val cur = _state.value
        if (!cur.unlockedMountIds.contains(mountId)) return
        save(cur.copy(equippedMountId = mountId))
    }

    fun unlockAndEquipMount(mountId: String) {
        val cur = _state.value
        save(
            cur.copy(
                unlockedMountIds = cur.unlockedMountIds + mountId,
                equippedMountId = mountId
            )
        )
    }

    fun applyMountUpgrade(mountId: String, kind: MountUpgradeKind): Int {
        val cur = _state.value
        val currentForMount = cur.upgradesMap[mountId].orEmpty()
        val nextLvl = ((currentForMount[kind] ?: 0) + 1).coerceAtMost(kind.maxLevel)
        val nextUpgrades = cur.upgradesMap + (mountId to (currentForMount + (kind to nextLvl)))
        save(cur.copy(upgradesMap = nextUpgrades))
        return nextLvl
    }

    fun acquireAndEquipGear(gear: MountGearItem) {
        val cur = _state.value
        save(
            cur.copy(
                ownedGearIds = cur.ownedGearIds + gear.id,
                equippedGear = cur.equippedGear + (gear.slot to gear.id)
            )
        )
    }

    fun equipOwnedGear(gear: MountGearItem) {
        val cur = _state.value
        if (!cur.ownedGearIds.contains(gear.id)) return
        save(cur.copy(equippedGear = cur.equippedGear + (gear.slot to gear.id)))
    }

    fun recordRaceOutcome(
        raceId: String,
        isCup: Boolean,
        placement: Int,
        elapsedMs: Long,
        gainedMountXp: Long,
        gainedProfXp: Long,
        unlockedGearId: String? = null
    ): MountAndTravelState {
        val cur = _state.value
        val mid = cur.equippedMountId
        val nextXp = (cur.mountXpMap[mid] ?: 0L) + gainedMountXp
        val nextProf = (cur.profXpMap[mid] ?: 0L) + gainedProfXp
        val nextUses = (cur.usesCountMap[mid] ?: 0) + 1
        val nextWins = (cur.racesWonMap[mid] ?: 0) + (if (placement == 1) 1 else 0)
        val prevBest = cur.bestRaceMs[raceId]
        val nextBest = if (prevBest == null || elapsedMs < prevBest) elapsedMs else prevBest
        val nextGear = if (unlockedGearId != null) cur.ownedGearIds + unlockedGearId else cur.ownedGearIds
        val next = cur.copy(
            mountXpMap = cur.mountXpMap + (mid to nextXp),
            profXpMap = cur.profXpMap + (mid to nextProf),
            usesCountMap = cur.usesCountMap + (mid to nextUses),
            racesWonMap = cur.racesWonMap + (mid to nextWins),
            ownedGearIds = nextGear,
            wonCupIds = if (isCup && placement == 1) cur.wonCupIds + raceId else cur.wonCupIds,
            completedEventIds = if (!isCup && placement <= 2) cur.completedEventIds + raceId else cur.completedEventIds,
            bestRaceMs = cur.bestRaceMs + (raceId to nextBest)
        )
        save(next)
        return next
    }

    fun markTutorialCompleted() {
        val cur = _state.value
        if (!cur.tutorialCompleted) save(cur.copy(tutorialCompleted = true))
    }

    fun resetForNewGame(): MountAndTravelState {
        val fresh = MountAndTravelState()
        save(fresh)
        return fresh
    }

    companion object {
        private const val PREFS_NAME = "riftborn_mount_travel_store"
    }
}
