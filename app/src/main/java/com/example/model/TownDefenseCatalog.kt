package com.example.model

enum class WallTier(
    val level: Int,
    val title: String,
    val maxHp: Int,
    val armorReduction: Int,
    val upgradeGoldCost: Long,
    val summary: String,
    val visualFeature: String
) {
    TIMBER_PALISADE(
        level = 1,
        title = "Timber Palisade",
        maxHp = 260,
        armorReduction = 2,
        upgradeGoldCost = 0L,
        summary = "Sturdy sharpened oak logs staked around Oakhaven's outer lane.",
        visualFeature = "Oak stakes & watch lanterns"
    ),
    QUARRIED_RAMPART(
        level = 2,
        title = "Quarried Stone Rampart",
        maxHp = 440,
        armorReduction = 6,
        upgradeGoldCost = 90L,
        summary = "Mortared granite walls with raised archer catwalks and iron gate hinges.",
        visualFeature = "Granite battlements & arrow slits"
    ),
    IRONCLAD_BASTION(
        level = 3,
        title = "Ironclad Bastion",
        maxHp = 680,
        armorReduction = 12,
        upgradeGoldCost = 180L,
        summary = "Steel-plated gatehouse reinforced with spiked chevrons and shock braces.",
        visualFeature = "Riveted iron plates & heavy portcullis"
    ),
    RUNIC_AETHER_WALL(
        level = 4,
        title = "Runic Aether-Shield Wall",
        maxHp = 980,
        armorReduction = 19,
        upgradeGoldCost = 320L,
        summary = "Vesper-inscribed leyline wards absorb rift magic surges before impact.",
        visualFeature = "Glowing cyan rune-pillars & barrier shimmer"
    ),
    STARLIGHT_CITADEL(
        level = 5,
        title = "Starlight Citadel Bulwark",
        maxHp = 1360,
        armorReduction = 28,
        upgradeGoldCost = 520L,
        summary = "Masterwork astral fortress wall woven from star-metal and sanctuary crystals.",
        visualFeature = "Golden spire crest & radiant dome field"
    );

    fun nextTier(): WallTier? = entries.firstOrNull { it.level == level + 1 }

    companion object {
        fun fromLevel(level: Int): WallTier =
            entries.firstOrNull { it.level == level } ?: entries.last().takeIf { level > 5 } ?: TIMBER_PALISADE
    }
}

enum class DefenseTowerSlot(
    val label: String,
    val laneHint: String,
    val defaultKind: DefenseTowerKind
) {
    NORTH_GATE("North Gate Bastion", "Covers Top Lane & Gate Approach", DefenseTowerKind.BALLISTA),
    EAST_WATCH("East Watchtower", "Covers Center Lane & Plaza Flank", DefenseTowerKind.ARCANE_PRISM),
    WEST_SPIRE("West Rampart Spire", "Covers Bottom Lane & Orchard Rim", DefenseTowerKind.FROST_MORTAR),
    COURTYARD_BEACON("Citadel Beacon", "Empowers All Lanes & Guards", DefenseTowerKind.SUNFLARE_BEACON)
}

enum class DefenseTowerKind(
    val displayName: String,
    val roleTag: String,
    val baseDamage: Int,
    val slowFactor: Float,
    val wallRegenPerTick: Int,
    val summary: String
) {
    BALLISTA(
        displayName = "Skybolt Ballista",
        roleTag = "Heavy Piercing",
        baseDamage = 24,
        slowFactor = 0.05f,
        wallRegenPerTick = 0,
        summary = "High single-target armor-piercing bolts against brutes & bosses."
    ),
    ARCANE_PRISM(
        displayName = "Arcane Prism Spire",
        roleTag = "Chain Magic",
        baseDamage = 20,
        slowFactor = 0.12f,
        wallRegenPerTick = 0,
        summary = "Zaps up to 2 rift fiends per volley with destabilizing starlight."
    ),
    FROST_MORTAR(
        displayName = "Frost-Ward Mortar",
        roleTag = "Chilling Slow",
        baseDamage = 15,
        slowFactor = 0.35f,
        wallRegenPerTick = 0,
        summary = "Launches rime canisters that slow advancing surge packs across lanes."
    ),
    SUNFLARE_BEACON(
        displayName = "Sunflare Beacon",
        roleTag = "Ward & Mend",
        baseDamage = 12,
        slowFactor = 0.10f,
        wallRegenPerTick = 4,
        summary = "Inspires guards (+ATK) and steadily mends wall integrity during surges."
    )
}

enum class GuardFormation(
    val displayName: String,
    val summary: String,
    val wallDefenseBonus: Int,
    val guardDpsMultiplier: Float,
    val heroSurgeStrikeBonus: Float
) {
    SHIELD_PHALANX(
        displayName = "Shield Phalanx",
        summary = "Interlocked tower shields cut incoming monster wall damage & steady the gate.",
        wallDefenseBonus = 10,
        guardDpsMultiplier = 0.90f,
        heroSurgeStrikeBonus = 1.00f
    ),
    VOLLEY_CROSSFIRE(
        displayName = "Volley Crossfire",
        summary = "Disciplined crossbow & lance volleys amplify Tower & Guard sustained fire.",
        wallDefenseBonus = 4,
        guardDpsMultiplier = 1.25f,
        heroSurgeStrikeBonus = 1.10f
    ),
    VANGUARD_CHARGE(
        displayName = "Vanguard Counter-Charge",
        summary = "Aggressive sortie posture boosting Guard strike force and Hero Surge Strikes.",
        wallDefenseBonus = 2,
        guardDpsMultiplier = 1.15f,
        heroSurgeStrikeBonus = 1.35f
    )
}

enum class SurgeIntensityTier(
    val tier: Int,
    val title: String,
    val subtitle: String,
    val waveCount: Int,
    val monstersPerWave: Int,
    val monsterBaseHp: Int,
    val monsterBaseDmg: Int,
    val recommendedPower: Int,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardXp: Long,
    val bossName: String,
    val bossTitle: String
) {
    SCOUT_SKIRMISH(
        tier = 1,
        title = "Tier 1: Outskirts Rift Spill",
        subtitle = "Stray dungeon hounds and gloom-stalkers testing the palisade.",
        waveCount = 3,
        monstersPerWave = 3,
        monsterBaseHp = 65,
        monsterBaseDmg = 10,
        recommendedPower = 90,
        rewardGold = 95L,
        rewardAp = 25L,
        rewardXp = 55L,
        bossName = "Rift-Hound Packleader",
        bossTitle = "Tier 1 Surge Alpha"
    ),
    HORDE_ASSAULT(
        tier = 2,
        title = "Tier 2: Mana-Storm Vanguard",
        subtitle = "Frenzied quarry golems & twilight wyverns charging Oakhaven.",
        waveCount = 4,
        monstersPerWave = 4,
        monsterBaseHp = 110,
        monsterBaseDmg = 16,
        recommendedPower = 180,
        rewardGold = 155L,
        rewardAp = 42L,
        rewardXp = 95L,
        bossName = "Quarry Siege-Breaker",
        bossTitle = "Tier 2 Surge Alpha"
    ),
    BREACH_SIEGE(
        tier = 3,
        title = "Tier 3: Arcane Siege Front",
        subtitle = "Runic constructs & spire stalkers hammering multiple lanes simultaneously.",
        waveCount = 4,
        monstersPerWave = 5,
        monsterBaseHp = 165,
        monsterBaseDmg = 24,
        recommendedPower = 290,
        rewardGold = 235L,
        rewardAp = 65L,
        rewardXp = 150L,
        bossName = "Crimson Rift-Reaver",
        bossTitle = "Tier 3 Surge Alpha"
    ),
    ABYSSAL_TIDAL_WAVE(
        tier = 4,
        title = "Tier 4: Abyssal Convergence",
        subtitle = "Dungeon magic overflows! Armored void-beasts press every bastion tower.",
        waveCount = 5,
        monstersPerWave = 5,
        monsterBaseHp = 240,
        monsterBaseDmg = 34,
        recommendedPower = 420,
        rewardGold = 340L,
        rewardAp = 95L,
        rewardXp = 225L,
        bossName = "Vortex Juggernaut",
        bossTitle = "Tier 4 Surge Alpha"
    ),
    CATACLYSM_SURGE(
        tier = 5,
        title = "Tier 5: Sovereign Rift Cataclysm",
        subtitle = "Full-scale dungeon overflow threatening Oakhaven's citadel heart.",
        waveCount = 5,
        monstersPerWave = 6,
        monsterBaseHp = 330,
        monsterBaseDmg = 45,
        recommendedPower = 580,
        rewardGold = 500L,
        rewardAp = 140L,
        rewardXp = 340L,
        bossName = "Arch-Rift Leviathan",
        bossTitle = "Tier 5 Cataclysm Overlord"
    );

    companion object {
        fun fromTier(tier: Int): SurgeIntensityTier =
            entries.firstOrNull { it.tier == tier } ?: entries.last().takeIf { tier > 5 } ?: SCOUT_SKIRMISH
    }
}

data class TowerInstallation(
    val slot: DefenseTowerSlot,
    val kind: DefenseTowerKind,
    val level: Int = 0 // 0 = unbuilt foundation, 1..5 = active
) {
    val isBuilt: Boolean get() = level > 0

    fun effectiveDamage(guardLevel: Int): Int {
        if (level <= 0) return 0
        val levelScale = 1f + (level - 1) * 0.42f
        val guardAssist = 1f + (guardLevel - 1) * 0.04f
        return (kind.baseDamage * levelScale * guardAssist).toInt().coerceAtLeast(1)
    }

    fun effectiveWallRegen(): Int = if (level <= 0) 0 else kind.wallRegenPerTick * level
}

object TownDefenseCatalog {
    const val MAX_TOWER_LEVEL = 5
    const val MAX_GUARD_LEVEL = 15
    const val PAID_DRILL_GOLD_COST = 45L
    const val CAPTAIN_NAME = "Bastion-Captain Aldwin Thorne"
    const val CAPTAIN_SHORT_NAME = "Captain Thorne"

    fun adjustedGoldCost(baseCost: Long, stance: NationalDefenceStance): Long =
        if (stance == NationalDefenceStance.NATIONAL_DEFENCE) (baseCost * 85L) / 100L else baseCost

    fun towerUpgradeGoldCost(currentLevel: Int): Long = when (currentLevel) {
        0 -> 55L
        1 -> 85L
        2 -> 130L
        3 -> 195L
        4 -> 285L
        else -> 0L
    }

    fun towerReSpecGoldCost(currentLevel: Int): Long = if (currentLevel <= 0) 0L else 25L

    fun wallRepairGoldCost(missingHp: Int, wallLevel: Int): Long {
        if (missingHp <= 0) return 0L
        // Always affordable & capped reasonably so a player is never trapped
        return ((missingHp / 18L) + wallLevel * 4L).coerceIn(5L, 75L)
    }

    fun guardXpForNextLevel(level: Int): Long = 60L + (level.coerceAtLeast(1) - 1) * 45L

    fun computeDefensePower(state: TownDefenseState): Int {
        val wallScore = state.wallTierEnum().level * 45 + (state.wallArmorTotal() * 3)
        val towerScore = state.towers.sumOf { t ->
            if (t.level <= 0) 0 else 28 + t.level * 24 + t.effectiveDamage(state.guardLevel)
        }
        val guardScore = state.guardLevel * 22 + if (state.captainSparWins > 0) 25 else 0
        return wallScore + towerScore + guardScore
    }

    fun recommendedSurgeTierForState(state: TownDefenseState, heroLevel: Int): SurgeIntensityTier {
        val power = computeDefensePower(state) + heroLevel * 14
        return when {
            power >= 540 -> SurgeIntensityTier.CATACLYSM_SURGE
            power >= 390 -> SurgeIntensityTier.ABYSSAL_TIDAL_WAVE
            power >= 260 -> SurgeIntensityTier.BREACH_SIEGE
            power >= 150 -> SurgeIntensityTier.HORDE_ASSAULT
            else -> SurgeIntensityTier.SCOUT_SKIRMISH
        }
    }

    fun guardRankTitle(guardLevel: Int): String = when {
        guardLevel >= 12 -> "Aetherwall Phalanx"
        guardLevel >= 8 -> "Ironshield Sentinels"
        guardLevel >= 5 -> "Oakhaven Halberdiers"
        guardLevel >= 3 -> "Trained Town Watch"
        else -> "Village Militia"
    }

    fun defaultRescueQuests(
        stance: NationalDefenceStance,
        commander: PowerfulNpcCommander,
        heroLevel: Int
    ): List<NpcRescueQuest> {
        val tier = ((heroLevel + 1) / 3).coerceIn(1, 5)
        val suffix = if (stance == NationalDefenceStance.INDEPENDENT_DECLINED) {
            "Organized independently by ${commander.shortName} while you roam free."
        } else {
            "Sanctioned jointly under ${commander.shortName}'s Bastion Command."
        }
        return listOf(
            NpcRescueQuest(
                id = "rescue_briar_herbalists",
                title = "Rescue Trapped Herbalists in Briar Hollow",
                location = "Briar Hollow Ridge",
                endangeredGroup = "3 Guild Herbalists & Pack Mule",
                assignedCommander = PowerfulNpcCommander.LYRIS_SILVERWIND,
                briefing = "Rift vines sealed the eastern ridge path as stray beasts closed in. $suffix",
                dangerTier = tier,
                rewardGold = 80L + tier * 20L,
                rewardAp = 22L + tier * 6L,
                rewardGuardXp = 35L
            ),
            NpcRescueQuest(
                id = "rescue_quarry_miners",
                title = "Evacuate Runic Quarry Masons",
                location = "North Granite Quarry",
                endangeredGroup = "6 Stonecutters & Rampart Wagons",
                assignedCommander = commander,
                briefing = "Overcharged ley-crystals lured a pack of Rift Golems onto the supply road. $suffix",
                dangerTier = (tier + 1).coerceAtMost(5),
                rewardGold = 110L + tier * 25L,
                rewardAp = 28L + tier * 7L,
                rewardGuardXp = 50L
            )
        )
    }

    fun fallbackCommanderFor(
        stance: NationalDefenceStance,
        riftPressure: Int,
        wallLevel: Int
    ): Pair<PowerfulNpcCommander, String> = when (stance) {
        NationalDefenceStance.NATIONAL_DEFENCE -> {
            if (riftPressure >= 65) {
                PowerfulNpcCommander.VALERIUS_VANCE to
                    "Lord-Commander Valerius Vance coordinates alongside your National Defence commission, fortifying Oakhaven's gates and dispatching rescue wings to nearby roads."
            } else {
                PowerfulNpcCommander.ALDWIN_THORNE to
                    "Captain Aldwin Thorne drills the enlisted National Defence garrison under your banner while scouts monitor the outer rift."
            }
        }
        NationalDefenceStance.INDEPENDENT_DECLINED -> {
            if (riftPressure >= 65 || wallLevel <= 2) {
                PowerfulNpcCommander.SERAPHINA_VANE to
                    "Since you declined National Defence enlistment, Archmage Seraphina Vane assumed command of Oakhaven's arcane perimeter and launched autonomous rescue sorties."
            } else {
                PowerfulNpcCommander.LYRIS_SILVERWIND to
                    "Respecting your choice to remain an independent adventurer, Grand Ranger Lyris took command of town defense and regional rescue patrols."
            }
        }
        NationalDefenceStance.UNDECIDED -> {
            PowerfulNpcCommander.VALERIUS_VANCE to
                "National Defence Marshal Valerius Vance currently holds Oakhaven's perimeter. Enlist for Crown command bonuses or decline to remain free while NPC commanders guard town & lead rescues."
        }
    }
}

enum class NationalDefenceStance(
    val label: String,
    val badgeTitle: String,
    val summary: String
) {
    UNDECIDED(
        label = "Undecided",
        badgeTitle = "Civilian Defender",
        summary = "Decide whether to enlist in the National Defence Corps or remain an independent guild nomad."
    ),
    NATIONAL_DEFENCE(
        label = "Enlisted in National Defence",
        badgeTitle = "Crown Shield-Officer",
        summary = "Commissioned officer! +20% Surge rewards, lower Wall/Tower gold costs, and joint National Defence command."
    ),
    INDEPENDENT_DECLINED(
        label = "Independent (Declined)",
        badgeTitle = "Free Guild Nomad",
        summary = "You walk your own path! Powerful NPC Commanders automatically govern town defense, hold off surges, and lead rescue quests."
    )
}

enum class PowerfulNpcCommander(
    val fullName: String,
    val shortName: String,
    val title: String,
    val division: String,
    val specialty: String,
    val powerRating: Int
) {
    VALERIUS_VANCE(
        fullName = "Lord-Commander Valerius Vance",
        shortName = "Valerius Vance",
        title = "High Marshal of the National Defence",
        division = "Crown Aegis Legion",
        specialty = "Fortress Shield-Walls & Heavy Surge Containment",
        powerRating = 96
    ),
    SERAPHINA_VANE(
        fullName = "Archmage Seraphina Vane",
        shortName = "Seraphina Vane",
        title = "Sovereign of Prism Wards",
        division = "Royal Arcane Conclave",
        specialty = "Rift Pressure Suppression & Runic Spire Overdrive",
        powerRating = 94
    ),
    ALDWIN_THORNE(
        fullName = "Bastion-Captain Aldwin Thorne",
        shortName = "Captain Thorne",
        title = "Ironwall Garrison Commander",
        division = "Oakhaven Sentinel Watch",
        specialty = "Phalanx Drills & Gate Counter-Attacks",
        powerRating = 88
    ),
    LYRIS_SILVERWIND(
        fullName = "Grand Ranger Lyris Silverwind",
        shortName = "Ranger Lyris",
        title = "Marshal of the Outskirts",
        division = "Silverwind Rescue Rangers",
        specialty = "Field Evacuation & Caravan Rescue Quests",
        powerRating = 91
    );

    companion object {
        fun fromRaw(raw: String): PowerfulNpcCommander =
            entries.firstOrNull { it.name == raw || it.fullName.equals(raw, ignoreCase = true) || it.shortName.equals(raw, ignoreCase = true) }
                ?: VALERIUS_VANCE
    }
}

data class NpcRescueQuest(
    val id: String,
    val title: String,
    val location: String,
    val endangeredGroup: String,
    val assignedCommander: PowerfulNpcCommander,
    val briefing: String,
    val dangerTier: Int,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardGuardXp: Long,
    val completed: Boolean = false,
    val resolvedByNpcAutonomy: Boolean = false
)
