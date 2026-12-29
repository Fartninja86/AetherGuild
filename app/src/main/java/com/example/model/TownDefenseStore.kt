package com.example.model

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class TownDefenseState(
    val wallLevel: Int = 1,
    val wallCurrentHp: Int = WallTier.TIMBER_PALISADE.maxHp,
    val towers: List<TowerInstallation> = DefenseTowerSlot.entries.mapIndexed { idx, slot ->
        TowerInstallation(slot = slot, kind = slot.defaultKind, level = if (idx == 0) 1 else 0)
    },
    val guardLevel: Int = 1,
    val guardXp: Long = 0L,
    val activeFormation: GuardFormation = GuardFormation.SHIELD_PHALANX,
    val riftPressure: Int = 18,
    val surgeActive: Boolean = false,
    val pendingSurgeTier: Int = 1,
    val surgesRepelled: Int = 0,
    val captainSparWins: Int = 0,
    val bastionTutorialDone: Boolean = false,
    val lastDefenseOutcomeNote: String = "",
    val nationalDefenceStance: NationalDefenceStance = NationalDefenceStance.UNDECIDED,
    val assignedCommander: PowerfulNpcCommander = PowerfulNpcCommander.VALERIUS_VANCE,
    val aiCommandDirective: String = "National Defence Marshal Valerius Vance currently monitors Oakhaven's perimeter. Enlist or remain independent—powerful NPCs adapt defense & rescue sorties either way.",
    val activeRescueQuests: List<NpcRescueQuest> = TownDefenseCatalog.defaultRescueQuests(
        stance = NationalDefenceStance.UNDECIDED,
        commander = PowerfulNpcCommander.VALERIUS_VANCE,
        heroLevel = 1
    ),
    val rescuesCompletedCount: Int = 0
) {
    fun wallTierEnum(): WallTier = WallTier.fromLevel(wallLevel)
    fun wallMaxHp(): Int = wallTierEnum().maxHp
    fun wallMissingHp(): Int = (wallMaxHp() - wallCurrentHp).coerceAtLeast(0)
    fun wallArmorTotal(): Int = wallTierEnum().armorReduction + activeFormation.wallDefenseBonus
    fun totalTowerDps(): Int = towers.sumOf { it.effectiveDamage(guardLevel) }
    fun totalWallRegenPerWaveTick(): Int = towers.sumOf { it.effectiveWallRegen() }
    fun guardDps(): Int {
        val base = 14 + (guardLevel - 1) * 7
        return (base * activeFormation.guardDpsMultiplier).toInt().coerceAtLeast(8)
    }
    fun builtTowerCount(): Int = towers.count { it.isBuilt }
    fun towerFor(slot: DefenseTowerSlot): TowerInstallation =
        towers.firstOrNull { it.slot == slot } ?: TowerInstallation(slot, slot.defaultKind, 0)
    fun isEnlisted(): Boolean = nationalDefenceStance == NationalDefenceStance.NATIONAL_DEFENCE
    fun openRescueCount(): Int = activeRescueQuests.count { !it.completed }
}

class TownDefenseStore(context: Context, userId: String) {
    private val appContext = context.applicationContext
    private val key = "town_defense_${userId.ifBlank { "guest" }}"
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<TownDefenseState> = _state.asStateFlow()

    private fun load(): TownDefenseState {
        val raw = prefs.getString(key, null) ?: return TownDefenseState()
        return runCatching {
            val obj = JSONObject(raw)
            val wallLvl = obj.optInt("wallLevel", 1).coerceIn(1, 5)
            val maxHp = WallTier.fromLevel(wallLvl).maxHp
            val wallHp = obj.optInt("wallCurrentHp", maxHp).coerceIn(1, maxHp)

            val parsedTowers = DefenseTowerSlot.entries.mapIndexed { idx, slot ->
                val defaultLevel = if (idx == 0) 1 else 0
                var foundKind = slot.defaultKind
                var foundLvl = defaultLevel
                obj.optJSONArray("towers")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val tObj = arr.optJSONObject(i) ?: continue
                        if (tObj.optString("slot") == slot.name) {
                            foundKind = DefenseTowerKind.entries.firstOrNull { it.name == tObj.optString("kind") } ?: slot.defaultKind
                            foundLvl = tObj.optInt("level", defaultLevel).coerceIn(0, TownDefenseCatalog.MAX_TOWER_LEVEL)
                        }
                    }
                }
                TowerInstallation(slot = slot, kind = foundKind, level = foundLvl)
            }

            val formName = obj.optString("activeFormation", GuardFormation.SHIELD_PHALANX.name)
            val formation = GuardFormation.entries.firstOrNull { it.name == formName } ?: GuardFormation.SHIELD_PHALANX
            val stanceName = obj.optString("stance", NationalDefenceStance.UNDECIDED.name)
            val stance = NationalDefenceStance.entries.firstOrNull { it.name == stanceName } ?: NationalDefenceStance.UNDECIDED
            val commander = PowerfulNpcCommander.fromRaw(obj.optString("commander", PowerfulNpcCommander.VALERIUS_VANCE.name))

            val rescues = mutableListOf<NpcRescueQuest>()
            obj.optJSONArray("rescues")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val r = arr.optJSONObject(i) ?: continue
                    rescues += NpcRescueQuest(
                        id = r.optString("id", "rescue_$i"),
                        title = r.optString("title", "Frontier Evacuation"),
                        location = r.optString("location", "Oakhaven Outskirts"),
                        endangeredGroup = r.optString("group", "Townsfolk"),
                        assignedCommander = PowerfulNpcCommander.fromRaw(r.optString("commander", commander.name)),
                        briefing = r.optString("briefing", "Rift beasts cut off the trail."),
                        dangerTier = r.optInt("tier", 1).coerceIn(1, 5),
                        rewardGold = r.optLong("gold", 80L),
                        rewardAp = r.optLong("ap", 22L),
                        rewardGuardXp = r.optLong("gxp", 35L),
                        completed = r.optBoolean("done", false),
                        resolvedByNpcAutonomy = r.optBoolean("npcDone", false)
                    )
                }
            }

            TownDefenseState(
                wallLevel = wallLvl,
                wallCurrentHp = wallHp,
                towers = parsedTowers,
                guardLevel = obj.optInt("guardLevel", 1).coerceIn(1, TownDefenseCatalog.MAX_GUARD_LEVEL),
                guardXp = obj.optLong("guardXp", 0L).coerceAtLeast(0L),
                activeFormation = formation,
                riftPressure = obj.optInt("riftPressure", 18).coerceIn(0, 100),
                surgeActive = obj.optBoolean("surgeActive", false),
                pendingSurgeTier = obj.optInt("pendingSurgeTier", 1).coerceIn(1, 5),
                surgesRepelled = obj.optInt("surgesRepelled", 0).coerceAtLeast(0),
                captainSparWins = obj.optInt("captainSparWins", 0).coerceAtLeast(0),
                bastionTutorialDone = obj.optBoolean("bastionTutorialDone", false),
                lastDefenseOutcomeNote = obj.optString("lastNote", ""),
                nationalDefenceStance = stance,
                assignedCommander = commander,
                aiCommandDirective = obj.optString("aiDirective", TownDefenseCatalog.fallbackCommanderFor(stance, 18, wallLvl).second),
                activeRescueQuests = if (rescues.isNotEmpty()) rescues else TownDefenseCatalog.defaultRescueQuests(stance, commander, 1),
                rescuesCompletedCount = obj.optInt("rescuesDone", 0).coerceAtLeast(0)
            )
        }.getOrDefault(TownDefenseState())
    }

    private fun save(next: TownDefenseState) {
        _state.value = next
        val obj = JSONObject().apply {
            put("wallLevel", next.wallLevel)
            put("wallCurrentHp", next.wallCurrentHp)
            put("towers", JSONArray().apply {
                next.towers.forEach { t ->
                    put(JSONObject().apply {
                        put("slot", t.slot.name)
                        put("kind", t.kind.name)
                        put("level", t.level)
                    })
                }
            })
            put("guardLevel", next.guardLevel)
            put("guardXp", next.guardXp)
            put("activeFormation", next.activeFormation.name)
            put("riftPressure", next.riftPressure)
            put("surgeActive", next.surgeActive)
            put("pendingSurgeTier", next.pendingSurgeTier)
            put("surgesRepelled", next.surgesRepelled)
            put("captainSparWins", next.captainSparWins)
            put("bastionTutorialDone", next.bastionTutorialDone)
            put("lastNote", next.lastDefenseOutcomeNote)
            put("stance", next.nationalDefenceStance.name)
            put("commander", next.assignedCommander.name)
            put("aiDirective", next.aiCommandDirective)
            put("rescuesDone", next.rescuesCompletedCount)
            put("rescues", JSONArray().apply {
                next.activeRescueQuests.forEach { q ->
                    put(JSONObject().apply {
                        put("id", q.id)
                        put("title", q.title)
                        put("location", q.location)
                        put("group", q.endangeredGroup)
                        put("commander", q.assignedCommander.name)
                        put("briefing", q.briefing)
                        put("tier", q.dangerTier)
                        put("gold", q.rewardGold)
                        put("ap", q.rewardAp)
                        put("gxp", q.rewardGuardXp)
                        put("done", q.completed)
                        put("npcDone", q.resolvedByNpcAutonomy)
                    })
                }
            })
        }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    fun setNationalDefenceStance(stance: NationalDefenceStance, heroLevel: Int): TownDefenseState {
        val cur = _state.value
        val (fallbackCmd, fallbackDirective) = TownDefenseCatalog.fallbackCommanderFor(stance, cur.riftPressure, cur.wallLevel)
        val refreshedRescues = if (cur.activeRescueQuests.all { it.completed }) {
            TownDefenseCatalog.defaultRescueQuests(stance, fallbackCmd, heroLevel)
        } else {
            cur.activeRescueQuests
        }
        val next = cur.copy(
            nationalDefenceStance = stance,
            assignedCommander = fallbackCmd,
            aiCommandDirective = fallbackDirective,
            activeRescueQuests = refreshedRescues,
            lastDefenseOutcomeNote = when (stance) {
                NationalDefenceStance.NATIONAL_DEFENCE ->
                    "Enlisted in the National Defence Corps! ${fallbackCmd.fullName} shares perimeter command with you."
                NationalDefenceStance.INDEPENDENT_DECLINED ->
                    "Declined National Defence enlistment. ${fallbackCmd.fullName} immediately assumed command of town defense & rescue sorties."
                NationalDefenceStance.UNDECIDED ->
                    "Allegiance set to Undecided. Powerful NPCs remain on standby."
            }
        )
        save(next)
        return next
    }

    fun applyAiCommanderBriefing(
        commander: PowerfulNpcCommander,
        directive: String,
        newRescueQuest: NpcRescueQuest?
    ): TownDefenseState {
        val cur = _state.value
        val updatedRescues = if (newRescueQuest != null) {
            val openExisting = cur.activeRescueQuests.filterNot { it.completed || it.id == newRescueQuest.id }
            (listOf(newRescueQuest) + openExisting).take(4)
        } else {
            cur.activeRescueQuests
        }
        val next = cur.copy(
            assignedCommander = commander,
            aiCommandDirective = directive.ifBlank { cur.aiCommandDirective },
            activeRescueQuests = updatedRescues
        )
        save(next)
        return next
    }

    fun delegateSurgeToPowerfulNpc(tier: SurgeIntensityTier): TownDefenseState {
        val cur = _state.value
        val cmd = cur.assignedCommander
        val nextHp = (cur.wallCurrentHp - (12 + tier.tier * 6)).coerceAtLeast((cur.wallMaxHp() * 0.40f).toInt().coerceAtLeast(35))
        val next = cur.copy(
            wallCurrentHp = nextHp,
            riftPressure = (cur.riftPressure - 50).coerceIn(10, 45),
            surgeActive = false,
            surgesRepelled = cur.surgesRepelled + 1,
            lastDefenseOutcomeNote = "${cmd.fullName} led the Bastion Garrison & repelled ${tier.title} autonomously while you continued your journey!"
        )
        save(next)
        return next
    }

    fun resolveRescueQuest(
        questId: String,
        resolvedByNpcAutonomy: Boolean,
        heroLevel: Int
    ): Pair<TownDefenseState, NpcRescueQuest?> {
        val cur = _state.value
        val target = cur.activeRescueQuests.firstOrNull { it.id == questId && !it.completed } ?: return cur to null
        val (_, upgradedGuard) = addGuardTrainingXpInternal(cur, if (resolvedByNpcAutonomy) target.rewardGuardXp / 2 else target.rewardGuardXp)
        var updatedList = upgradedGuard.activeRescueQuests.map {
            if (it.id == questId) it.copy(completed = true, resolvedByNpcAutonomy = resolvedByNpcAutonomy) else it
        }
        // Replenish a fresh rescue mission automatically if all are resolved so town stays alive!
        if (updatedList.all { it.completed }) {
            updatedList = TownDefenseCatalog.defaultRescueQuests(cur.nationalDefenceStance, cur.assignedCommander, heroLevel)
        }
        val next = upgradedGuard.copy(
            activeRescueQuests = updatedList,
            rescuesCompletedCount = cur.rescuesCompletedCount + 1,
            lastDefenseOutcomeNote = if (resolvedByNpcAutonomy) {
                "${target.assignedCommander.fullName} dispatched an NPC rescue wing and safely evacuated ${target.endangeredGroup}!"
            } else {
                "You and ${target.assignedCommander.shortName} rescued ${target.endangeredGroup} at ${target.location}!"
            }
        )
        save(next)
        return next to target
    }

    fun upgradeWall(): TownDefenseState {
        val cur = _state.value
        val nextTier = cur.wallTierEnum().nextTier() ?: return cur
        val next = cur.copy(
            wallLevel = nextTier.level,
            wallCurrentHp = nextTier.maxHp,
            lastDefenseOutcomeNote = "Fortified Oakhaven's perimeter to ${nextTier.title} (Lv.${nextTier.level})."
        )
        save(next)
        return next
    }

    fun repairWall(): TownDefenseState {
        val cur = _state.value
        val maxHp = cur.wallMaxHp()
        if (cur.wallCurrentHp >= maxHp) return cur
        val next = cur.copy(
            wallCurrentHp = maxHp,
            lastDefenseOutcomeNote = "Mason crew restored ${cur.wallTierEnum().title} to $maxHp/$maxHp HP."
        )
        save(next)
        return next
    }

    fun buildOrUpgradeTower(slot: DefenseTowerSlot): TownDefenseState {
        val cur = _state.value
        val nextTowers = cur.towers.map { t ->
            if (t.slot == slot && t.level < TownDefenseCatalog.MAX_TOWER_LEVEL) {
                t.copy(level = t.level + 1)
            } else {
                t
            }
        }
        val updated = nextTowers.first { it.slot == slot }
        val next = cur.copy(
            towers = nextTowers,
            lastDefenseOutcomeNote = "${slot.label} upgraded to Lv.${updated.level} ${updated.kind.displayName}."
        )
        save(next)
        return next
    }

    fun changeTowerKind(slot: DefenseTowerSlot, newKind: DefenseTowerKind): TownDefenseState {
        val cur = _state.value
        val nextTowers = cur.towers.map { t ->
            if (t.slot == slot) t.copy(kind = newKind) else t
        }
        val next = cur.copy(
            towers = nextTowers,
            lastDefenseOutcomeNote = "${slot.label} refitted with ${newKind.displayName}."
        )
        save(next)
        return next
    }

    fun setGuardFormation(formation: GuardFormation): TownDefenseState {
        val cur = _state.value
        val next = cur.copy(
            activeFormation = formation,
            lastDefenseOutcomeNote = "Garrison shifted to ${formation.displayName} formation."
        )
        save(next)
        return next
    }

    private fun addGuardTrainingXpInternal(baseState: TownDefenseState, xpGained: Long): Pair<Boolean, TownDefenseState> {
        var lvl = baseState.guardLevel
        var xp = baseState.guardXp + xpGained.coerceAtLeast(0L)
        var leveledUp = false
        while (lvl < TownDefenseCatalog.MAX_GUARD_LEVEL) {
            val needed = TownDefenseCatalog.guardXpForNextLevel(lvl)
            if (xp >= needed) {
                xp -= needed
                lvl++
                leveledUp = true
            } else {
                break
            }
        }
        if (lvl >= TownDefenseCatalog.MAX_GUARD_LEVEL) xp = 0L
        return leveledUp to baseState.copy(guardLevel = lvl, guardXp = xp)
    }

    fun addGuardTrainingXp(xpGained: Long): Pair<TownDefenseState, Boolean> {
        val cur = _state.value
        val (leveledUp, trained) = addGuardTrainingXpInternal(cur, xpGained)
        val next = trained.copy(
            lastDefenseOutcomeNote = if (leveledUp) {
                "Town Watch drilled to Guard Lv.${trained.guardLevel} (${TownDefenseCatalog.guardRankTitle(trained.guardLevel)})!"
            } else {
                "Town Watch gained +$xpGained Drill XP toward Lv.${(trained.guardLevel + 1).coerceAtMost(TownDefenseCatalog.MAX_GUARD_LEVEL)}."
            }
        )
        save(next)
        return next to leveledUp
    }

    fun recordCaptainSparWin(): TownDefenseState {
        val (trained, _) = addGuardTrainingXp(45L)
        val next = trained.copy(
            captainSparWins = trained.captainSparWins + 1,
            lastDefenseOutcomeNote = "Bastion-Captain Thorne commended your tactics (+45 Guard XP)!"
        )
        save(next)
        return next
    }

    fun escalateRiftPressure(delta: Int, heroLevel: Int): TownDefenseState {
        val cur = _state.value
        val nextPressure = (cur.riftPressure + delta).coerceIn(0, 100)
        val shouldTrigger = nextPressure >= 75
        val recommended = TownDefenseCatalog.recommendedSurgeTierForState(cur, heroLevel).tier
        val next = cur.copy(
            riftPressure = nextPressure,
            surgeActive = cur.surgeActive || shouldTrigger,
            pendingSurgeTier = if (shouldTrigger) recommended.coerceAtLeast(cur.pendingSurgeTier) else cur.pendingSurgeTier,
            lastDefenseOutcomeNote = if (shouldTrigger && !cur.surgeActive) {
                "ALERT: Dungeon Rift Pressure reached $nextPressure%! ${cur.assignedCommander.shortName} alerts Oakhaven!"
            } else {
                cur.lastDefenseOutcomeNote
            }
        )
        save(next)
        return next
    }

    fun recordSurgeOutcome(
        tier: SurgeIntensityTier,
        victory: Boolean,
        wallHpRemaining: Int
    ): TownDefenseState {
        val cur = _state.value
        val maxHp = cur.wallMaxHp()
        return if (victory) {
            val safeWallHp = wallHpRemaining.coerceIn((maxHp * 0.25f).toInt().coerceAtLeast(25), maxHp)
            val next = cur.copy(
                wallCurrentHp = safeWallHp,
                riftPressure = (cur.riftPressure - 55).coerceIn(10, 45),
                surgeActive = false,
                pendingSurgeTier = (tier.tier + 1).coerceAtMost(5),
                surgesRepelled = cur.surgesRepelled + 1,
                lastDefenseOutcomeNote = "Victory! ${tier.title} repelled (${safeWallHp}/$maxHp Wall HP held)."
            )
            save(next)
            next
        } else {
            val emergencyHp = (maxHp * 0.35f).toInt().coerceAtLeast(45)
            val next = cur.copy(
                wallCurrentHp = emergencyHp,
                riftPressure = (cur.riftPressure - 30).coerceIn(15, 65),
                surgeActive = false,
                lastDefenseOutcomeNote = "${cur.assignedCommander.shortName} rallied the Inner Keep & raised an emergency $emergencyHp/$maxHp barricade."
            )
            save(next)
            next
        }
    }

    fun markTutorialDone() {
        val cur = _state.value
        if (!cur.bastionTutorialDone) {
            save(cur.copy(bastionTutorialDone = true))
        }
    }

    fun resetForNewGame(): TownDefenseState {
        val fresh = TownDefenseState()
        save(fresh)
        return fresh
    }

    companion object {
        private const val PREFS_NAME = "riftborn_town_defense_store"
    }
}
