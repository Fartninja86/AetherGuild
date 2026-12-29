package com.example.model

enum class MountCategory(
    val displayName: String,
    val tagline: String
) {
    ANIMAL("Animal", "Swift warhorses, forest stags & alpine predators"),
    MONSTER("Monster", "Winged drakes, sky griffins & shadow beasts"),
    VEHICLE("Vehicle", "Magitek walkers, hover-skiffs & armored rovers"),
    SPIRIT("Mythic Ride", "Astral lightning constructs of pure resonance")
}

enum class MountGearSlot(val displayName: String, val slotDesc: String) {
    SADDLE_COCKPIT("Saddle / Cockpit", "Improves top speed & boost surge efficiency"),
    HOOVES_THRUSTERS("Shoes / Thrusters", "Boosts acceleration & turbo stamina reserves"),
    BARDING_ARMOR("Barding / Plating", "Shields against track hazards & cuts slowdown")
}

enum class MountUpgradeKind(
    val displayName: String,
    val shortEffect: String,
    val maxLevel: Int = 8
) {
    STRIDE_ENGINE("Stride / Thruster Tuning", "+3 Speed per rank"),
    STAMINA_CORE("Stamina Conditioning", "+8 Max Stamina per rank"),
    GYRO_HANDLING("Gyro & Reflex Rig", "+4 Handling & Hazard Armor per rank");

    fun costForNextLevel(currentLevel: Int): Long = 55L + currentLevel * 35L
}

enum class MountProficiencyRank(
    val label: String,
    val minXp: Long,
    val speedBonus: Int,
    val staminaBonus: Int,
    val travelGoldBonus: Long,
    val heroSpdBonus: Int
) {
    NOVICE("D • Novice", 0L, 0, 0, 5L, 0),
    RIDER("C • Rider", 60L, 4, 8, 12L, 1),
    VETERAN("B • Outrider", 160L, 8, 16, 20L, 2),
    ACE("A • Circuit Ace", 320L, 13, 25, 30L, 4),
    GRANDMASTER("S • Champion", 550L, 19, 36, 44L, 6),
    MYTHIC_BOND("SSS • Mythic Bond", 900L, 26, 50, 62L, 9);

    fun nextRank(): MountProficiencyRank? = entries.getOrNull(ordinal + 1)
}

data class MountSpec(
    val id: String,
    val name: String,
    val title: String,
    val category: MountCategory,
    val description: String,
    val baseSpeed: Int,
    val baseStamina: Int,
    val baseHandling: Int,
    val hazardArmor: Int,
    val unlockCostGold: Long,
    val unlockedByDefault: Boolean = false,
    val unlockHint: String = "Purchase at Frontier Stables",
    val primaryHex: Long,
    val accentHex: Long,
    val preferredTerrain: String
)

data class MountGearItem(
    val id: String,
    val name: String,
    val slot: MountGearSlot,
    val rarityLabel: String,
    val costGold: Long,
    val speedBonus: Int,
    val staminaBonus: Int,
    val handlingBonus: Int,
    val hazardArmorBonus: Int,
    val description: String
)

data class WorldMapNode(
    val id: String,
    val name: String,
    val shortName: String,
    val regionTag: String,
    val description: String,
    val xFraction: Float,
    val yFraction: Float,
    val accentHex: Long,
    val linkedStoryTown: StoryTownId? = null,
    val unlockedByDefault: Boolean = false,
    val fastTravelCostGold: Long = 20L,
    val travelGoldReward: Long = 0L,
    val travelMountXp: Long = 22L,
    val travelProfXp: Long = 18L,
    val facilities: List<String> = emptyList()
)

data class WorldRoadEdge(
    val fromId: String,
    val toId: String,
    val distanceKm: Int
)

data class NpcRaceRival(
    val id: String,
    val name: String,
    val mountLabel: String,
    val baseSpeedScore: Float,
    val colorHex: Long
)

data class MountRaceCup(
    val id: String,
    val name: String,
    val rankLabel: String,
    val locationName: String,
    val description: String,
    val trackThemeHex: Long,
    val distanceMeters: Int,
    val recommendedLevel: Int,
    val rewardGoldFirst: Long,
    val rewardApFirst: Long,
    val rewardMountXp: Long,
    val rewardProfXp: Long,
    val rivals: List<NpcRaceRival>,
    val bonusGearUnlockId: String? = null
)

data class MountRaceEvent(
    val id: String,
    val name: String,
    val scheduleTag: String,
    val modifierLabel: String,
    val description: String,
    val accentHex: Long,
    val distanceMeters: Int,
    val hazardDensity: Float,
    val boostPadDensity: Float,
    val rewardGold: Long,
    val rewardMountXp: Long,
    val rewardProfXp: Long,
    val rivals: List<NpcRaceRival>
)

data class ComputedMountStats(
    val mount: MountSpec,
    val level: Int,
    val currentLevelXp: Long,
    val nextLevelXp: Long,
    val profXp: Long,
    val profRank: MountProficiencyRank,
    val effectiveSpeed: Int,
    val effectiveStamina: Int,
    val effectiveHandling: Int,
    val effectiveArmor: Int,
    val fastTravelSecondsSavedLabel: String
)

object MountAndWorldMapCatalog {

    val mapNodes: List<WorldMapNode> = listOf(
        WorldMapNode(
            id = "oakhaven",
            name = "Oakhaven Crossing",
            shortName = "Oakhaven",
            regionTag = "Act I • Guild Sanctuary",
            description = "Frontier hometown with cozy shops, blacksmiths & beginner stables.",
            xFraction = 0.18f,
            yFraction = 0.74f,
            accentHex = 0xFF5EE2A0,
            linkedStoryTown = StoryTownId.OAKHAVEN,
            unlockedByDefault = true,
            fastTravelCostGold = 15L,
            travelGoldReward = 0L,
            travelMountXp = 20L,
            travelProfXp = 18L,
            facilities = listOf("Guild Hall", "Town Forge", "Swiftfoot Stables")
        ),
        WorldMapNode(
            id = "timberwind_crossroads",
            name = "Timberwind Crossroads",
            shortName = "Timberwind",
            regionTag = "Open Trade Hub • Meadow Track",
            description = "Lush frontier junction linking northern ranches and host of the Meadow Skill Cup.",
            xFraction = 0.45f,
            yFraction = 0.56f,
            accentHex = 0xFF4CC4E8,
            unlockedByDefault = true,
            fastTravelCostGold = 30L,
            travelGoldReward = 0L,
            travelMountXp = 26L,
            travelProfXp = 24L,
            facilities = listOf("Meadow Cup Track", "Roadhouse Market", "Wild Grazing")
        ),
        WorldMapNode(
            id = "moonbrook_stables",
            name = "Moonbrook Highlands",
            shortName = "Moonbrook",
            regionTag = "Highland Ranch • Time Trials",
            description = "Misty alpine pastures where riders train drakes, stags, and air-skiffs.",
            xFraction = 0.25f,
            yFraction = 0.28f,
            accentHex = 0xFFA28CFF,
            unlockedByDefault = true,
            fastTravelCostGold = 45L,
            travelGoldReward = 0L,
            travelMountXp = 30L,
            travelProfXp = 26L,
            facilities = listOf("Skiff Hangar", "Saddle Outfitter", "Skyline Trials")
        ),
        WorldMapNode(
            id = "cinderwatch",
            name = "Cinderwatch Port",
            shortName = "Cinderwatch",
            regionTag = "Act II • Furnace Harbor",
            description = "Iron-clad port city housing Magitek shipyards and the Foundry Circuit.",
            xFraction = 0.72f,
            yFraction = 0.70f,
            accentHex = 0xFFFF7043,
            linkedStoryTown = StoryTownId.CINDERWATCH,
            unlockedByDefault = false,
            fastTravelCostGold = 70L,
            travelGoldReward = 0L,
            travelMountXp = 38L,
            travelProfXp = 32L,
            facilities = listOf("Foundry Cup", "Magitek Foundry", "Smuggler Wharf")
        ),
        WorldMapNode(
            id = "aurelia_capital",
            name = "Aurelia, Radiant Capital",
            shortName = "Aurelia",
            regionTag = "Act III • Imperial Seat",
            description = "Golden marble spires, Celestial Grand Prix circuit & Imperial Gateways.",
            xFraction = 0.79f,
            yFraction = 0.26f,
            accentHex = 0xFFE3B341,
            linkedStoryTown = StoryTownId.AURELIA_CAPITAL,
            unlockedByDefault = false,
            fastTravelCostGold = 110L,
            travelGoldReward = 0L,
            travelMountXp = 52L,
            travelProfXp = 42L,
            facilities = listOf("Grand Prix", "Celestial Saddlery", "Imperial Spire")
        )
    )

    val roadEdges: List<WorldRoadEdge> = listOf(
        WorldRoadEdge("oakhaven", "timberwind_crossroads", 18),
        WorldRoadEdge("oakhaven", "moonbrook_stables", 24),
        WorldRoadEdge("timberwind_crossroads", "moonbrook_stables", 21),
        WorldRoadEdge("timberwind_crossroads", "cinderwatch", 32),
        WorldRoadEdge("moonbrook_stables", "aurelia_capital", 46),
        WorldRoadEdge("cinderwatch", "aurelia_capital", 38)
    )

    val mounts: List<MountSpec> = listOf(
        // ANIMALS
        MountSpec(
            id = "oakhaven_steed",
            name = "Oakhaven Swiftfoot",
            title = "Frontier Warhorse",
            category = MountCategory.ANIMAL,
            description = "Reliable chestnut charger raised beside Oakhaven's border scouts.",
            baseSpeed = 52,
            baseStamina = 70,
            baseHandling = 56,
            hazardArmor = 20,
            unlockCostGold = 0L,
            unlockedByDefault = true,
            unlockHint = "Starter Mount",
            primaryHex = 0xFFD99B52,
            accentHex = 0xFF5EE2A0,
            preferredTerrain = "Meadow Roads"
        ),
        MountSpec(
            id = "windcrest_stag",
            name = "Windcrest Gale-Stag",
            title = "Sylvan Crownrunner",
            category = MountCategory.ANIMAL,
            description = "Feather-light forest stag that clears obstacles cleanly and preserves stamina.",
            baseSpeed = 62,
            baseStamina = 78,
            baseHandling = 74,
            hazardArmor = 24,
            unlockCostGold = 180L,
            primaryHex = 0xFF69F0AE,
            accentHex = 0xFF4CC4E8,
            preferredTerrain = "Highland Trails"
        ),
        MountSpec(
            id = "rimefang_tiger",
            name = "Rimefang Sabertooth",
            title = "Alpine Blitz Predator",
            category = MountCategory.ANIMAL,
            description = "Explosive sprint bursts and razor-sharp lane reflexes.",
            baseSpeed = 70,
            baseStamina = 68,
            baseHandling = 72,
            hazardArmor = 28,
            unlockCostGold = 320L,
            primaryHex = 0xFF4FC3F7,
            accentHex = 0xFFE0F7FA,
            preferredTerrain = "Alpine Ridges"
        ),

        // MONSTERS
        MountSpec(
            id = "cinder_drake",
            name = "Cinderwyrm Drake",
            title = "Ember-Winged Beast",
            category = MountCategory.MONSTER,
            description = "Tamed winged drake whose thermal surges scorch straightaways.",
            baseSpeed = 74,
            baseStamina = 74,
            baseHandling = 58,
            hazardArmor = 36,
            unlockCostGold = 340L,
            primaryHex = 0xFFFF7043,
            accentHex = 0xFFFFD54F,
            preferredTerrain = "Volcanic Ports"
        ),
        MountSpec(
            id = "starwing_griffin",
            name = "Starwing Griffin",
            title = "Soaring Sky Sovereign",
            category = MountCategory.MONSTER,
            description = "Skims low above rough mud & spikes with effortless aerial glide.",
            baseSpeed = 78,
            baseStamina = 84,
            baseHandling = 78,
            hazardArmor = 34,
            unlockCostGold = 460L,
            primaryHex = 0xFFE3B341,
            accentHex = 0xFF4CC4E8,
            preferredTerrain = "Skyline Bridges"
        ),
        MountSpec(
            id = "voidstalker_coeurl",
            name = "Voidstalker Coeurl",
            title = "Phase-Blink Whiskerbeast",
            category = MountCategory.MONSTER,
            description = "Astral predator capable of micro-blink boosts through dense hazard fields.",
            baseSpeed = 84,
            baseStamina = 72,
            baseHandling = 88,
            hazardArmor = 32,
            unlockCostGold = 580L,
            primaryHex = 0xFFA28CFF,
            accentHex = 0xFF5CE1E6,
            preferredTerrain = "Rift Circuits"
        ),

        // VEHICLES
        MountSpec(
            id = "aether_walker",
            name = "Chocowalker Mk.II",
            title = "Magitek Bipedal Mech",
            category = MountCategory.VEHICLE,
            description = "Steam-hydraulic brass walker immune to rough cobblestone slowdowns.",
            baseSpeed = 66,
            baseStamina = 88,
            baseHandling = 64,
            hazardArmor = 46,
            unlockCostGold = 260L,
            primaryHex = 0xFFFFB74D,
            accentHex = 0xFF4CC4E8,
            preferredTerrain = "Foundry Roads"
        ),
        MountSpec(
            id = "cobalt_skiff",
            name = "Cobalt Air-Skiff",
            title = "Aether Turbine Speeder",
            category = MountCategory.VEHICLE,
            description = "Sleek floating hover-craft engineered for blinding top-end straightaway speed.",
            baseSpeed = 86,
            baseStamina = 76,
            baseHandling = 70,
            hazardArmor = 30,
            unlockCostGold = 520L,
            primaryHex = 0xFF2CC2D5,
            accentHex = 0xFFFFD54F,
            preferredTerrain = "Open Tradeways"
        ),
        MountSpec(
            id = "sunforge_rover",
            name = "Sunforge Ironclad",
            title = "Armored Runic Buggy",
            category = MountCategory.VEHICLE,
            description = "Heavy four-wheel magitek rover built to plow straight through rocky hazards.",
            baseSpeed = 72,
            baseStamina = 90,
            baseHandling = 60,
            hazardArmor = 62,
            unlockCostGold = 420L,
            primaryHex = 0xFFE65C50,
            accentHex = 0xFFE5A93B,
            preferredTerrain = "Gauntlet Tracks"
        ),

        // SPIRIT / MYTHIC
        MountSpec(
            id = "astral_kirin",
            name = "Celestial Star-Kirin",
            title = "Prismatic Rift Courier",
            category = MountCategory.SPIRIT,
            description = "Legendary lightning steed woven from pure starlight; unmatched balance and fast-travel yields.",
            baseSpeed = 90,
            baseStamina = 96,
            baseHandling = 88,
            hazardArmor = 48,
            unlockCostGold = 720L,
            primaryHex = 0xFFE3B341,
            accentHex = 0xFFB388FF,
            preferredTerrain = "All World Roads"
        )
    )

    val mountGear: List<MountGearItem> = listOf(
        // SADDLE / COCKPIT
        MountGearItem("gear_saddle_leather", "Scout's Leather Saddle", MountGearSlot.SADDLE_COCKPIT, "Common", 0L, 2, 4, 2, 0, "Sturdy starter rigging (+2 SPD, +4 STA, +2 HND)."),
        MountGearItem("gear_saddle_windweave", "Windweave Courier Harness", MountGearSlot.SADDLE_COCKPIT, "Rare", 140L, 7, 10, 8, 2, "Aerodynamic stirrups (+7 SPD, +10 STA, +8 HND)."),
        MountGearItem("gear_saddle_magitek", "Magitek Gyro-Cockpit", MountGearSlot.SADDLE_COCKPIT, "Epic", 290L, 12, 14, 12, 5, "Stabilized cockpit mount (+12 SPD, +14 STA, +12 HND, +5 ARM)."),
        MountGearItem("gear_saddle_celestial", "Celestial Star-Saddle", MountGearSlot.SADDLE_COCKPIT, "Celestial", 460L, 18, 20, 16, 8, "Astral championship saddle (+18 SPD, +20 STA, +16 HND, +8 ARM)."),

        // HOOVES / THRUSTERS
        MountGearItem("gear_shoes_iron", "Tempered Iron Shoes", MountGearSlot.HOOVES_THRUSTERS, "Common", 0L, 2, 4, 2, 2, "Reliable starter traction (+2 SPD, +4 STA, +2 HND, +2 ARM)."),
        MountGearItem("gear_shoes_galepiercer", "Galewing Spurs & Vanes", MountGearSlot.HOOVES_THRUSTERS, "Rare", 160L, 9, 12, 6, 0, "Boosts sprint impulse (+9 SPD, +12 STA, +6 HND)."),
        MountGearItem("gear_shoes_aetherjet", "Aether Jet-Thrusters", MountGearSlot.HOOVES_THRUSTERS, "Epic", 330L, 15, 18, 10, 4, "Magitek afterburners (+15 SPD, +18 STA, +10 HND, +4 ARM)."),

        // BARDING / PLATING
        MountGearItem("gear_barding_scout", "Traveler's Woven Blanket", MountGearSlot.BARDING_ARMOR, "Common", 0L, 0, 4, 2, 5, "Light dust cloak (+4 STA, +2 HND, +5 ARM)."),
        MountGearItem("gear_barding_cinderplate", "Cinderplate Barding", MountGearSlot.BARDING_ARMOR, "Rare", 170L, 4, 8, 6, 16, "Absorbs spike & mud jolts (+4 SPD, +8 STA, +6 HND, +16 ARM)."),
        MountGearItem("gear_barding_astralwall", "Astral Sovereign Shielding", MountGearSlot.BARDING_ARMOR, "Legendary", 390L, 8, 16, 12, 26, "Glancing hazard deflection (+8 SPD, +16 STA, +12 HND, +26 ARM).")
    )

    val skillCups: List<MountRaceCup> = listOf(
        MountRaceCup(
            id = "cup_oakhaven_meadow",
            name = "Oakhaven Meadow Cup",
            rankLabel = "Novice Cup • Class C",
            locationName = "Timberwind & Oakhaven Road",
            description = "Friendly 3-rival sprint across rolling green border roads. Great for first-time leveling & gear.",
            trackThemeHex = 0xFF5EE2A0,
            distanceMeters = 900,
            recommendedLevel = 1,
            rewardGoldFirst = 110L,
            rewardApFirst = 35L,
            rewardMountXp = 55L,
            rewardProfXp = 45L,
            bonusGearUnlockId = "gear_saddle_windweave",
            rivals = listOf(
                NpcRaceRival("npc_barnaby", "Miller Barnaby", "Draft Pony", 0.72f, 0xFFD99B52),
                NpcRaceRival("npc_pippa", "Keeper Pippa", "Lynx Runner", 0.80f, 0xFFFFB74D),
                NpcRaceRival("npc_rowan", "Guard Rowan", "Outrider Steed", 0.87f, 0xFF4CC4E8)
            )
        ),
        MountRaceCup(
            id = "cup_cinderwatch_foundry",
            name = "Cinderwatch Foundry Cup",
            rankLabel = "Pro Cup • Class A",
            locationName = "Cinderwatch Iron Causeway",
            description = "High-speed industrial circuit packed with coal vents, turbo pads & tough syndicate pilots.",
            trackThemeHex = 0xFFFF7043,
            distanceMeters = 1250,
            recommendedLevel = 5,
            rewardGoldFirst = 220L,
            rewardApFirst = 65L,
            rewardMountXp = 95L,
            rewardProfXp = 75L,
            bonusGearUnlockId = "gear_barding_cinderplate",
            rivals = listOf(
                NpcRaceRival("npc_bram", "Tinker Bram", "Chocowalker Prototype", 0.94f, 0xFFFFB74D),
                NpcRaceRival("npc_nix", "Courier Nix", "Smuggler Skiff", 1.02f, 0xFFA28CFF),
                NpcRaceRival("npc_maren", "Captain Maren Voss", "Armored Magma Drake", 1.11f, 0xFFFF5252)
            )
        ),
        MountRaceCup(
            id = "cup_aurelia_grand_prix",
            name = "Aurelia Celestial Grand Prix",
            rankLabel = "Champion Cup • SSS",
            locationName = "Imperial Skyway Circuit",
            description = "The pinnacle championship against Riftborn Exile's fiercest riders and sky beasts.",
            trackThemeHex = 0xFFE3B341,
            distanceMeters = 1600,
            recommendedLevel = 10,
            rewardGoldFirst = 400L,
            rewardApFirst = 120L,
            rewardMountXp = 160L,
            rewardProfXp = 120L,
            bonusGearUnlockId = "gear_saddle_celestial",
            rivals = listOf(
                NpcRaceRival("npc_seraphina", "Seraphina Vale", "Eclipse Coeurl", 1.15f, 0xFFF48FB1),
                NpcRaceRival("npc_kaelen", "Magister Kaelen", "Arcane Air-Skiff", 1.24f, 0xFF4CC4E8),
                NpcRaceRival("npc_aurelia", "Grand Marshal Lyris", "Celestial Griffin", 1.34f, 0xFFE3B341)
            )
        )
    )

    val racingEvents: List<MountRaceEvent> = listOf(
        MountRaceEvent(
            id = "evt_gale_timetrial",
            name = "Tailwind Ridge Time Trial",
            scheduleTag = "Wind Boost Event",
            modifierLabel = "+35% Turbo Pad Spawn • High Tempo",
            description = "Chain boost pads along Moonbrook's wind currents to outpace swift highland scouts.",
            accentHex = 0xFF4CC4E8,
            distanceMeters = 1000,
            hazardDensity = 0.25f,
            boostPadDensity = 0.62f,
            rewardGold = 95L,
            rewardMountXp = 65L,
            rewardProfXp = 55L,
            rivals = listOf(
                NpcRaceRival("npc_sylvi", "Ranger Sylvi", "Gale-Stag", 0.84f, 0xFF69F0AE),
                NpcRaceRival("npc_orion", "Courier Orion", "Wind Skiff", 0.92f, 0xFF4CC4E8),
                NpcRaceRival("npc_lyra_ev", "Ace Kira", "Rimefang Tiger", 0.99f, 0xFFB388FF)
            )
        ),
        MountRaceEvent(
            id = "evt_hurdle_sprint",
            name = "Cobblestone Hurdle Relay",
            scheduleTag = "Handling Skill Event",
            modifierLabel = "Dense Lane Hazards • Tests Handling",
            description = "Weave between timber barricades and potholes for bonus Riding Proficiency mastery.",
            accentHex = 0xFF5EE2A0,
            distanceMeters = 1100,
            hazardDensity = 0.56f,
            boostPadDensity = 0.36f,
            rewardGold = 135L,
            rewardMountXp = 75L,
            rewardProfXp = 85L,
            rivals = listOf(
                NpcRaceRival("npc_tamsin", "Stablehand Tamsin", "Swiftfoot", 0.86f, 0xFFD99B52),
                NpcRaceRival("npc_torin_ev", "Ironclad Torin", "Ironclad Buggy", 0.96f, 0xFFE65C50),
                NpcRaceRival("npc_vesper_ev", "Nomad Vesper", "Shadow Coeurl", 1.05f, 0xFFA28CFF)
            )
        ),
        MountRaceEvent(
            id = "evt_meteor_gauntlet",
            name = "Starfall Rift Gauntlet",
            scheduleTag = "Elite Hazard Challenge",
            modifierLabel = "2x Mount XP & Proficiency",
            description = "Meteorite craters and arcane turbo strips challenge your strongest geared-up ride!",
            accentHex = 0xFFE3B341,
            distanceMeters = 1350,
            hazardDensity = 0.52f,
            boostPadDensity = 0.50f,
            rewardGold = 190L,
            rewardMountXp = 130L,
            rewardProfXp = 110L,
            rivals = listOf(
                NpcRaceRival("npc_vance_ev", "Vance the Spark", "Cinder Drake", 1.04f, 0xFFFF7043),
                NpcRaceRival("npc_kass_ev", "Kassandra", "Astral Skiff", 1.14f, 0xFF2CC2D5),
                NpcRaceRival("npc_kirin_ev", "Archon Rider Sol", "Star-Kirin", 1.24f, 0xFFE3B341)
            )
        )
    )

    fun mountById(id: String): MountSpec = mounts.firstOrNull { it.id == id } ?: mounts.first()
    fun nodeById(id: String): WorldMapNode = mapNodes.firstOrNull { it.id == id } ?: mapNodes.first()
    fun gearById(id: String?): MountGearItem? = id?.let { gid -> mountGear.firstOrNull { it.id == gid } }

    fun xpNeededForLevel(level: Int): Long = (35L + (level - 1) * 24L).coerceAtLeast(35L)

    fun levelAndRemainderFromXp(totalXp: Long): Triple<Int, Long, Long> {
        var lvl = 1
        var rem = totalXp.coerceAtLeast(0L)
        while (lvl < 50) {
            val need = xpNeededForLevel(lvl)
            if (rem < need) return Triple(lvl, rem, need)
            rem -= need
            lvl++
        }
        val capNeed = xpNeededForLevel(50)
        return Triple(50, rem.coerceAtMost(capNeed), capNeed)
    }

    fun proficiencyForXp(profXp: Long): MountProficiencyRank =
        MountProficiencyRank.entries.lastOrNull { profXp >= it.minXp } ?: MountProficiencyRank.NOVICE

    fun computeEffectiveStats(
        mount: MountSpec,
        mountXp: Long,
        profXp: Long,
        upgrades: Map<MountUpgradeKind, Int>,
        equippedGear: Map<MountGearSlot, String>
    ): ComputedMountStats {
        val (lvl, curXp, nextXp) = levelAndRemainderFromXp(mountXp)
        val prof = proficiencyForXp(profXp)
        val strideRank = upgrades[MountUpgradeKind.STRIDE_ENGINE] ?: 0
        val stamRank = upgrades[MountUpgradeKind.STAMINA_CORE] ?: 0
        val gyroRank = upgrades[MountUpgradeKind.GYRO_HANDLING] ?: 0

        val gearItems = MountGearSlot.entries.mapNotNull { slot -> gearById(equippedGear[slot]) }
        val gSpd = gearItems.sumOf { it.speedBonus }
        val gSta = gearItems.sumOf { it.staminaBonus }
        val gHnd = gearItems.sumOf { it.handlingBonus }
        val gArm = gearItems.sumOf { it.hazardArmorBonus }

        val effSpd = mount.baseSpeed + (lvl - 1) * 2 + prof.speedBonus + strideRank * 3 + gSpd
        val effSta = mount.baseStamina + (lvl - 1) * 3 + prof.staminaBonus + stamRank * 8 + gSta
        val effHnd = mount.baseHandling + (lvl - 1) + gyroRank * 4 + gHnd
        val effArm = mount.hazardArmor + (lvl / 2) + gyroRank * 4 + gArm

        val travelTimeSec = (18f * (60f / effSpd.coerceAtLeast(35).toFloat())).coerceIn(1.5f, 18f)
        return ComputedMountStats(
            mount = mount,
            level = lvl,
            currentLevelXp = curXp,
            nextLevelXp = nextXp,
            profXp = profXp,
            profRank = prof,
            effectiveSpeed = effSpd,
            effectiveStamina = effSta,
            effectiveHandling = effHnd,
            effectiveArmor = effArm,
            fastTravelSecondsSavedLabel = "${String.format("%.1f", travelTimeSec)}s Instant Warp"
        )
    }
}
