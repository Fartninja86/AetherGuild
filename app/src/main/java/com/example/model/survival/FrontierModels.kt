package com.example.model.survival

import com.example.model.HeroRace

/**
 * Visible scar layered onto a base geographic sector across Epochs.
 * Keeps recognizable landmarks while mutating mood, hazards, and AP costs.
 */
enum class SectorScar(
    val displayName: String,
    val shortTag: String,
    val tintHex: Long,
    val apCostMultiplier: Float,
    val combatHazardNote: String
) {
    CLEAR("Clear Frontier", "CLEAR", 0xFF4CE0D2, 1.00f, "Steady footing"),
    FLOODED("Flooded Basin", "FLOOD", 0xFF4C9BE8, 1.15f, "Swim AP +15% • Tide surge"),
    ASHFALL("Ember Ashfall", "ASH", 0xFFF26B5B, 1.12f, "Visibility haze • Burn telegraph"),
    SIEGED("Rift-Sieged", "SIEGE", 0xFFE6B84D, 1.20f, "Reinforced patrol • Heavy loot"),
    RIFT_VEINS("Rift Veins", "RIFT", 0xFFB388FF, 1.18f, "Volatile AP arc • Bonus shards")
}

/**
 * Lightweight consequence-driven outpost state (no separate mini-game screen).
 */
enum class OutpostStatus(
    val displayName: String,
    val hearthApRestoreFraction: Float,
    val colorHex: Long
) {
    INTACT("Intact", 1.00f, 0xFF5CE08B),
    RATIONED("Rationed", 0.70f, 0xFFE6B84D),
    BESIEGED("Besieged", 0.45f, 0xFFF26B5B),
    RUINED("Ruined", 0.25f, 0xFF8B93A8)
}

/**
 * Written Survival Law surfaced on the top Epoch Stamp & Dispatch strip.
 */
enum class SurvivalLawId(
    val title: String,
    val summary: String,
    val apCostMultiplier: Float = 1.0f,
    val enemyAtkMultiplier: Float = 1.0f,
    val salvageMultiplier: Float = 1.0f,
    val hearthRecoveryMultiplier: Float = 1.0f,
    val charterSkillDiscount: Int = 0
) {
    THIN_RATIONS(
        title = "Thin Rations",
        summary = "Hearths restore 20% less AP; rations & tonics hold steady.",
        hearthRecoveryMultiplier = 0.80f
    ),
    HEAVY_SURGE(
        title = "Heavy Surge",
        summary = "Rift foes strike 18% harder, but contested salvage yields +25%.",
        enemyAtkMultiplier = 1.18f,
        salvageMultiplier = 1.25f
    ),
    CRISP_LEYLINES(
        title = "Crisp Leylines",
        summary = "Charter Skill costs 4 less AP while traversal taxes climb +10%.",
        apCostMultiplier = 1.10f,
        charterSkillDiscount = 4
    ),
    ASH_TAX(
        title = "Ash Tax",
        summary = "Climb & Glide cost +12% AP across mutated sectors.",
        apCostMultiplier = 1.12f
    ),
    SPARE_STEEL(
        title = "Spare Steel",
        summary = "Timed-guard parry refunds extra AP; enemies telegraph faster.",
        enemyAtkMultiplier = 1.08f
    ),
    SCAVENGER_AMNESTY(
        title = "Scavenger Amnesty",
        summary = "Unbanked salvage drops yield +30% bonus shards on clear.",
        salvageMultiplier = 1.30f
    ),
    LOCKED_HEARTHS(
        title = "Locked Hearths",
        summary = "Outposts ration embers tightly; AP costs -8% on combat openers.",
        hearthRecoveryMultiplier = 0.85f,
        apCostMultiplier = 0.92f
    )
}

/**
 * Immutable Era Charter Rule written onto the Epoch Stamp.
 */
data class EraCharterRule(
    val lawId: SurvivalLawId,
    val title: String,
    val writtenRule: String,
    val epochNumber: Int
)

/**
 * Deterministic queued mutation applied when computing the next snapshot.
 */
data class PendingSectorMutation(
    val sectorId: String,
    val scar: SectorScar? = null,
    val outpostStatus: OutpostStatus? = null,
    val unrestDelta: Int = 0,
    val reason: String,
    val dayIssued: Int
)

/**
 * Immutable single geographic sector mutated by Epoch, escalation, and queued events.
 */
data class SectorFrontierState(
    val sectorId: String,
    val name: String,
    val landmark: String,
    val isContested: Boolean,
    val hasHearth: Boolean,
    val scar: SectorScar,
    val outpostStatus: OutpostStatus,
    val factionUnrest: Int, // 0..100
    val apModifier: Float,
    val combatEnemyAtkMult: Float,
    val salvageYieldMult: Float,
    val foeName: String,
    val foeBaseHp: Int,
    val foeBaseAtk: Int,
    val foeBaseDef: Int,
    val compassBearingDeg: Float
) {
    val riskLabel: String
        get() = when {
            factionUnrest >= 75 || outpostStatus == OutpostStatus.BESIEGED -> "HIGH RISK"
            factionUnrest >= 45 || scar != SectorScar.CLEAR -> "CONTESTED"
            else -> "STABLE"
        }
}

/**
 * Compact Chronicle/Scar entry preserved across defeats and Epochs.
 */
data class ChronicleScarRecord(
    val id: String,
    val epochNumber: Int,
    val day: Int,
    val sectorId: String,
    val sectorName: String,
    val headline: String,
    val lostUnbankedSalvage: Int = 0
)

/**
 * Immutable snapshot of the entire Rift-Scarred Frontier run state.
 */
data class FrontierSnapshot(
    val baseMapSeed: Long,
    val epochNumber: Int,
    val escalationIndex: Int,
    val day: Int,
    val campsCleared: Int,
    val gearTier: Int,
    val currentSectorId: String,
    val heroRace: HeroRace,
    val heroAp: Int,
    val maxAp: Int,
    val heroHp: Int,
    val maxHp: Int,
    val rationsCount: Int,
    val unbankedSalvage: Int,
    val bankedSalvage: Int,
    val activeLaws: List<EraCharterRule>,
    val sectors: List<SectorFrontierState>,
    val pendingMutations: List<PendingSectorMutation> = emptyList(),
    val chronicleScars: List<ChronicleScarRecord> = emptyList(),
    val eventCooldowns: Map<String, Int> = emptyMap(),
    val seenEventIds: Set<String> = emptySet(),
    val lastDispatchNote: String = "Epoch charter sealed. Move carefully—AP never regens out of combat.",
    val globalApCostMultiplier: Float = 1.0f,
    val globalEnemyAtkMultiplier: Float = 1.0f,
    val globalSalvageMultiplier: Float = 1.0f,
    val globalHearthRecoveryMultiplier: Float = 1.0f,
    val charterSkillApDiscount: Int = 0
) {
    val currentSector: SectorFrontierState
        get() = sectors.firstOrNull { it.sectorId == currentSectorId } ?: sectors.first()

    val pressureScore: Int
        get() = computePressureScore(daysSurvived = day, campsCleared = campsCleared, gearTier = gearTier)

    companion object {
        const val DEFAULT_MAX_AP = 100
        const val DEFAULT_MAX_HP = 120
        const val DEFAULT_RATIONS = 3

        fun computePressureScore(daysSurvived: Int, campsCleared: Int, gearTier: Int): Int =
            (daysSurvived.coerceAtLeast(1) * 8) +
                (campsCleared.coerceAtLeast(0) * 14) +
                (gearTier.coerceAtLeast(1) * 10)
    }
}
