package com.example.model

data class TownEvolutionInfo(
    val tier: Int,
    val townName: String,
    val tagline: String,
    val buildings: List<String>,
    val requirementLabel: String
)

data class VillagerBlueprint(
    val id: String,
    val name: String,
    val role: String,
    val profession: ProfessionType?,
    val morningLocation: String,
    val afternoonLocation: String,
    val eveningLocation: String,
    val nightLocation: String,
    val defaultGreeting: String,
    val sellingPhases: List<TownDayPhase> = emptyList()
) {
    fun routineFor(phase: TownDayPhase, townTier: Int): String {
        val base = when (phase) {
            TownDayPhase.MORNING -> morningLocation
            TownDayPhase.AFTERNOON -> afternoonLocation
            TownDayPhase.EVENING -> eveningLocation
            TownDayPhase.NIGHT -> nightLocation
        }
        return if (townTier >= 3) "$base (Grand District)" else base
    }

    fun isSellingIn(phase: TownDayPhase): Boolean = sellingPhases.contains(phase)

    fun sellingScheduleLabel(): String = if (sellingPhases.isEmpty()) {
        "Does not vend equipment"
    } else {
        "Sells during: ${sellingPhases.joinToString(", ") { it.displayName }}"
    }
}

enum class MasterShopEffect {
    UPGRADE_WEAPON,
    UPGRADE_CHARM,
    UPGRADE_COMPANION_GEAR,
    ELIXIR_PACK,
    POWER_SPHERE,
    MANA_SPHERE,
    KEY_SPHERE,
    ABILITY_SPHERE
}

data class MasterShopItem(
    val id: String,
    val masterId: String,
    val name: String,
    val categoryLabel: String,
    val description: String,
    val goldCost: Long,
    val effect: MasterShopEffect,
    val minTownTier: Int = 1
)

data class GearDisplayInfo(
    val name: String,
    val slot: String,
    val statLine: String,
    val upgradeHint: String
)

data class CraftRecipe(
    val id: String,
    val title: String,
    val profession: ProfessionType,
    val requiredProfLevel: Int,
    val goldCost: Int,
    val rewardSummary: String
)

data class CreatureSpecies(
    val id: String,
    val archetypeName: String,
    val element: CreatureElement,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpd: Int,
    val abilityName: String,
    val combatEffectSummary: String
)

data class ArenaRivalTemplate(
    val id: String,
    val name: String,
    val title: String,
    val recommendedPower: Int,
    val minRating: Int,
    val tacticsStyle: String,
    val hp: Int,
    val atk: Int,
    val def: Int,
    val speed: Float,
    val attackIntervalMs: Long,
    val rewardGold: Int,
    val rewardAp: Int
)

object GameWorldCatalog {
    val townTiers: List<TownEvolutionInfo> = listOf(
        TownEvolutionInfo(
            tier = 1,
            townName = "Oakhaven Outpost",
            tagline = "A quiet lantern-lit hamlet rebuilding around the Guild Hearth.",
            buildings = listOf("Iron Hearth Smithy", "Mossy Apothecary", "Notice Post"),
            requirementLabel = "Starting Settlement"
        ),
        TownEvolutionInfo(
            tier = 2,
            townName = "Oakhaven Crossing",
            tagline = "Merchants arrive as dungeon rumors spread through the valley.",
            buildings = listOf("Expanded Forge", "Rune Scriptorium", "Rival Sparring Ring", "Beast Pens"),
            requirementLabel = "Clear 1 Dungeon Floor or Reach Level 3"
        ),
        TownEvolutionInfo(
            tier = 3,
            townName = "Aetherhaven",
            tagline = "Crystalline streetlamps hum with crafted spheres and bustling guilds.",
            buildings = listOf("Masterworks Foundry", "Starlight Observatory", "Grand Arena Colosseum", "Sanctuary Grove"),
            requirementLabel = "Clear 3 Dungeon Floors & Earn 200+ Villager Affinity"
        ),
        TownEvolutionInfo(
            tier = 4,
            townName = "Grand Aethercitadel",
            tagline = "A radiant bastion of craft masters, star-scholars, and mythic companions.",
            buildings = listOf("Celestial Spire", "Sovereign Colosseum", "Hall of Masters", "Eternal Sanctuary"),
            requirementLabel = "Clear 6 Dungeon Floors & 5 Arena Wins"
        )
    )

    fun computeTownTier(profile: HeroProfile, villagers: List<VillagerMemory>): Int {
        val totalAffinity = villagers.sumOf { it.affinity }
        return when {
            profile.dungeonsCleared >= 6 && profile.arenaWins >= 5 -> 4
            profile.dungeonsCleared >= 3 && totalAffinity >= 140 -> 3
            profile.dungeonsCleared >= 1 || profile.level >= 3 -> 2
            else -> 1
        }
    }

    val villagers: List<VillagerBlueprint> = listOf(
        VillagerBlueprint(
            id = "bram",
            name = "Master Bram",
            role = "Master Blacksmith",
            profession = ProfessionType.BLACKSMITHING,
            morningLocation = "Stoking the Iron Hearth Anvil",
            afternoonLocation = "Inspecting Arena Blades at the Armory",
            eveningLocation = "Sharing Cider at the Ember Tavern",
            nightLocation = "Sketching Blueprints by Hearthlight",
            defaultGreeting = "Good steel sings when you listen before you strike.",
            sellingPhases = listOf(TownDayPhase.MORNING, TownDayPhase.AFTERNOON, TownDayPhase.EVENING)
        ),
        VillagerBlueprint(
            id = "lyra",
            name = "Elder Lyra",
            role = "Master Alchemist & Town Chronicler",
            profession = ProfessionType.ALCHEMY,
            morningLocation = "Gathering Dew-Herbs in the Garden",
            afternoonLocation = "Distilling Mana Draughts in the Apothecary",
            eveningLocation = "Reading Lantern Chronicles on the Plaza",
            nightLocation = "Charting Astral Tides in the Observatory",
            defaultGreeting = "Every herb remembers the soil it grew from—just as Oakhaven remembers you.",
            sellingPhases = listOf(TownDayPhase.MORNING, TownDayPhase.AFTERNOON)
        ),
        VillagerBlueprint(
            id = "vesper",
            name = "Archivist Vesper",
            role = "Master Rune-Inscriber",
            profession = ProfessionType.RUNE_INSCRIPTION,
            morningLocation = "Translating Sanctum Tablets at the Guildhall",
            afternoonLocation = "Carving Key Spheres in the Scriptorium",
            eveningLocation = "Comparing Clues with Dungeon Runners",
            nightLocation = "Aligning Prism Mirrors under Starlight",
            defaultGreeting = "A dungeon shifts its stones, yet its logic never lies.",
            sellingPhases = listOf(TownDayPhase.AFTERNOON, TownDayPhase.EVENING, TownDayPhase.NIGHT)
        ),
        VillagerBlueprint(
            id = "pippa",
            name = "Keeper Pippa",
            role = "Master Beast-Tamer",
            profession = ProfessionType.BEAST_TAMING,
            morningLocation = "Feeding Ember Lynxes in the Sanctuary Grove",
            afternoonLocation = "Training Companion Bonds by the Brook",
            eveningLocation = "Singing Lullabies to Hatchling Wisps",
            nightLocation = "Tending Bioluminescent Nests",
            defaultGreeting = "Creatures choose their partners by heartbeat, not by force.",
            sellingPhases = listOf(TownDayPhase.MORNING, TownDayPhase.EVENING)
        ),
        VillagerBlueprint(
            id = "kael",
            name = "Herald Kael",
            role = "Arena Steward & Rumor Broker",
            profession = null,
            morningLocation = "Chalking Duel Brackets at the Arena Gate",
            afternoonLocation = "Announcing Matches in the Sparring Ring",
            eveningLocation = "Trading Tall Tales at the Crossroads Lantern",
            nightLocation = "Polishing the Champion's Brazier",
            defaultGreeting = "Rivals talk loud, hero—let's see how your footwork answers them."
        )
    )

    val masterShopItems: List<MasterShopItem> = listOf(
        // Master Bram
        MasterShopItem(
            id = "bram_weapon_forge",
            masterId = "bram",
            name = "Forged Guild Weapon (+1 Tier)",
            categoryLabel = "Weapon Equipment",
            description = "Tempers your equipped weapon (+4 ATK).",
            goldCost = 105L,
            effect = MasterShopEffect.UPGRADE_WEAPON
        ),
        MasterShopItem(
            id = "bram_steel_ward",
            masterId = "bram",
            name = "Hearthsteel Ward Bracer (+1 Charm Tier)",
            categoryLabel = "Armor & Charm",
            description = "Reinforces ward gear (+4 MAG, +2 DEF).",
            goldCost = 120L,
            effect = MasterShopEffect.UPGRADE_CHARM,
            minTownTier = 2
        ),
        MasterShopItem(
            id = "bram_power_sphere",
            masterId = "bram",
            name = "Anvil-Pressed Power Sphere",
            categoryLabel = "Sphere Supply",
            description = "Grants +1 Power Sphere for the Sphere Grid.",
            goldCost = 55L,
            effect = MasterShopEffect.POWER_SPHERE
        ),
        // Elder Lyra
        MasterShopItem(
            id = "lyra_elixir_pack",
            masterId = "lyra",
            name = "Apothecary Satchel (+3 Elixirs)",
            categoryLabel = "Belt Equipment",
            description = "Stocks +3 Sunlit Elixirs for real-time combat.",
            goldCost = 45L,
            effect = MasterShopEffect.ELIXIR_PACK
        ),
        MasterShopItem(
            id = "lyra_dew_talisman",
            masterId = "lyra",
            name = "Dew-Crystal Talisman (+1 Charm Tier)",
            categoryLabel = "Armor & Charm",
            description = "Upgrades your Aether Charm (+4 MAG, +2 DEF).",
            goldCost = 115L,
            effect = MasterShopEffect.UPGRADE_CHARM
        ),
        MasterShopItem(
            id = "lyra_mana_sphere",
            masterId = "lyra",
            name = "Distilled Mana Sphere",
            categoryLabel = "Sphere Supply",
            description = "Grants +1 Mana Sphere for Magic & Agility nodes.",
            goldCost = 55L,
            effect = MasterShopEffect.MANA_SPHERE
        ),
        // Archivist Vesper
        MasterShopItem(
            id = "vesper_rune_charm",
            masterId = "vesper",
            name = "Archivist's Prism Charm (+1 Charm Tier)",
            categoryLabel = "Armor & Charm",
            description = "Etches higher ward sigils (+4 MAG, +2 DEF).",
            goldCost = 105L,
            effect = MasterShopEffect.UPGRADE_CHARM
        ),
        MasterShopItem(
            id = "vesper_sigil_edge",
            masterId = "vesper",
            name = "Runebound Weapon Etching (+1 Weapon Tier)",
            categoryLabel = "Weapon Equipment",
            description = "Inscribes luminous edge runes (+4 ATK).",
            goldCost = 120L,
            effect = MasterShopEffect.UPGRADE_WEAPON,
            minTownTier = 2
        ),
        MasterShopItem(
            id = "vesper_key_sphere",
            masterId = "vesper",
            name = "Carved Lv.1 Key Sphere",
            categoryLabel = "Sphere Supply",
            description = "Unlocks sealed class bridges on the Sphere Grid.",
            goldCost = 95L,
            effect = MasterShopEffect.KEY_SPHERE
        ),
        // Keeper Pippa
        MasterShopItem(
            id = "pippa_beast_harness",
            masterId = "pippa",
            name = "Sanctuary Beast Harness",
            categoryLabel = "Companion Gear",
            description = "Equips active companion (+3 ATK, +3 DEF, +2 SPD, +10% Bond).",
            goldCost = 90L,
            effect = MasterShopEffect.UPGRADE_COMPANION_GEAR
        ),
        MasterShopItem(
            id = "pippa_outrider_blade",
            masterId = "pippa",
            name = "Outrider's Hunting Arm (+1 Weapon Tier)",
            categoryLabel = "Weapon Equipment",
            description = "Upgrades equipped hero weapon (+4 ATK).",
            goldCost = 115L,
            effect = MasterShopEffect.UPGRADE_WEAPON
        ),
        MasterShopItem(
            id = "pippa_ability_sphere",
            masterId = "pippa",
            name = "Resonant Ability Sphere",
            categoryLabel = "Sphere Supply",
            description = "Grants +1 Ability Sphere for combat skills.",
            goldCost = 70L,
            effect = MasterShopEffect.ABILITY_SPHERE
        )
    )

    fun shopItemsForMaster(masterId: String, townTier: Int): List<MasterShopItem> =
        masterShopItems.filter { it.masterId == masterId && townTier >= it.minTownTier }

    fun weaponGearInfo(heroClass: HeroClass, tier: Long): GearDisplayInfo {
        val t = tier.toInt().coerceIn(1, 10)
        val bonusAtk = (t - 1) * 4
        val name = when (heroClass) {
            HeroClass.AETHERBLADE -> when {
                t >= 9 -> "Sovereign Aetherblade"
                t >= 7 -> "Sunsteel Greatsaber"
                t >= 5 -> "Vanguard Runeblade"
                t >= 3 -> "Tempered Guild Saber"
                else -> "Iron Guildblade"
            }
            HeroClass.CHRONOMANCER -> when {
                t >= 9 -> "Eternity Astrolabe"
                t >= 7 -> "Celestial Pendulum"
                t >= 5 -> "Prism Star-Staff"
                t >= 3 -> "Runed Chrono Rod"
                else -> "Brass Astrolabe Staff"
            }
            HeroClass.VERDANT_WARDEN -> when {
                t >= 9 -> "Worldtree Recurve"
                t >= 7 -> "Galeheart Longbow"
                t >= 5 -> "Briarwood Warbow"
                t >= 3 -> "Sylvan Hunter Bow"
                else -> "Ashwood Scout Bow"
            }
            HeroClass.RUNESMITH -> when {
                t >= 9 -> "Titanforge Starhammer"
                t >= 7 -> "Obsidian Maul"
                t >= 5 -> "Runecore Warhammer"
                t >= 3 -> "Heavy Hearth Maul"
                else -> "Iron Foundry Hammer"
            }
        }
        return GearDisplayInfo(
            name = "$name (Tier $t/10)",
            slot = "Main Weapon",
            statLine = if (bonusAtk > 0) "+$bonusAtk ATK in Combat" else "Base Guild Forging (+0 bonus ATK)",
            upgradeHint = "Blacksmithing: Temper Guild Weapon (+4 ATK/tier)"
        )
    }

    fun charmGearInfo(tier: Long): GearDisplayInfo {
        val t = tier.toInt().coerceIn(1, 10)
        val bonusMag = (t - 1) * 4
        val bonusDef = (t - 1) * 2
        val name = when {
            t >= 9 -> "Celestial Sovereign Aegis"
            t >= 7 -> "Astral Prism Mantle"
            t >= 5 -> "Archivist's Ward Seal"
            t >= 3 -> "Runed Amber Talisman"
            else -> "Woven Ward Charm"
        }
        return GearDisplayInfo(
            name = "$name (Tier $t/10)",
            slot = "Aether Charm & Armor Ward",
            statLine = if (bonusMag > 0) "+$bonusMag MAG, +$bonusDef DEF" else "Base Protection (+0 bonus MAG/DEF)",
            upgradeHint = "Rune-Inscription: Inscribe Aether Charm (+4 MAG, +2 DEF/tier)"
        )
    }

    fun professionLevel(xp: Long): Int = (xp / 40L).toInt() + 1

    fun professionXpFor(profile: HeroProfile, prof: ProfessionType): Long = when (prof) {
        ProfessionType.BLACKSMITHING -> profile.blacksmithXp
        ProfessionType.ALCHEMY -> profile.alchemyXp
        ProfessionType.RUNE_INSCRIPTION -> profile.runeXp
        ProfessionType.BEAST_TAMING -> profile.tamingXp
    }

    val craftRecipes: List<CraftRecipe> = listOf(
        CraftRecipe(
            id = "forge_weapon",
            title = "Temper Guild Weapon (+4 ATK)",
            profession = ProfessionType.BLACKSMITHING,
            requiredProfLevel = 1,
            goldCost = 70,
            rewardSummary = "+1 Weapon Tier & +1 Power Sphere"
        ),
        CraftRecipe(
            id = "craft_power_sphere",
            title = "Press Power Sphere",
            profession = ProfessionType.BLACKSMITHING,
            requiredProfLevel = 2,
            goldCost = 45,
            rewardSummary = "+2 Power Spheres"
        ),
        CraftRecipe(
            id = "brew_elixir",
            title = "Brew Sunlit Elixir",
            profession = ProfessionType.ALCHEMY,
            requiredProfLevel = 1,
            goldCost = 35,
            rewardSummary = "+2 Combat Elixirs"
        ),
        CraftRecipe(
            id = "distill_mana_sphere",
            title = "Distill Mana Sphere",
            profession = ProfessionType.ALCHEMY,
            requiredProfLevel = 2,
            goldCost = 45,
            rewardSummary = "+2 Mana Spheres"
        ),
        CraftRecipe(
            id = "inscribe_charm",
            title = "Inscribe Aether Charm (+4 MAG, +2 DEF)",
            profession = ProfessionType.RUNE_INSCRIPTION,
            requiredProfLevel = 1,
            goldCost = 75,
            rewardSummary = "+1 Charm Tier"
        ),
        CraftRecipe(
            id = "etch_key_sphere",
            title = "Etch Lv.1 Key Sphere",
            profession = ProfessionType.RUNE_INSCRIPTION,
            requiredProfLevel = 2,
            goldCost = 90,
            rewardSummary = "+1 Key Sphere for Sphere Grid Locks"
        ),
        CraftRecipe(
            id = "upgrade_companion_crest",
            title = "Craft Companion Crest (+3 ATK, +3 DEF)",
            profession = ProfessionType.BEAST_TAMING,
            requiredProfLevel = 1,
            goldCost = 60,
            rewardSummary = "Upgrades active companion gear & +8% Bond"
        ),
        CraftRecipe(
            id = "carve_ability_sphere",
            title = "Resonate Ability Sphere",
            profession = ProfessionType.BEAST_TAMING,
            requiredProfLevel = 2,
            goldCost = 55,
            rewardSummary = "+1 Ability Sphere & +5 Companion Bond"
        )
    )

    val creatureSpecies: List<CreatureSpecies> = listOf(
        CreatureSpecies(
            id = "ember_lynx",
            archetypeName = "Ember Lynx",
            element = CreatureElement.EMBER,
            baseAtk = 20, baseDef = 12, baseSpd = 22,
            abilityName = "Cinder Pounce",
            combatEffectSummary = "Deals scorching Ember damage around target."
        ),
        CreatureSpecies(
            id = "astral_owl",
            archetypeName = "Astral Owl",
            element = CreatureElement.ASTRAL,
            baseAtk = 22, baseDef = 13, baseSpd = 20,
            abilityName = "Starlight Screech",
            combatEffectSummary = "Pierces enemy defenses with Astral pulses."
        ),
        CreatureSpecies(
            id = "gale_fox",
            archetypeName = "Gale Fox",
            element = CreatureElement.GALE,
            baseAtk = 17, baseDef = 14, baseSpd = 25,
            abilityName = "Zephyr Rush",
            combatEffectSummary = "Strikes swiftly and boosts hero agility."
        ),
        CreatureSpecies(
            id = "stone_turtle",
            archetypeName = "Basalt Tortoise",
            element = CreatureElement.STONE,
            baseAtk = 14, baseDef = 24, baseSpd = 12,
            abilityName = "Aegis Shell",
            combatEffectSummary = "Slams the floor and heals 12% hero HP."
        ),
        CreatureSpecies(
            id = "tide_drake",
            archetypeName = "Tide Wyrmling",
            element = CreatureElement.TIDE,
            baseAtk = 19, baseDef = 17, baseSpd = 18,
            abilityName = "Mist Surge",
            combatEffectSummary = "Sweeps foes with tidal pressure and restores vigor."
        )
    )

    fun speciesById(id: String): CreatureSpecies =
        creatureSpecies.firstOrNull { it.id == id } ?: creatureSpecies.first()

    val arenaRivals: List<ArenaRivalTemplate> = listOf(
        ArenaRivalTemplate(
            id = "rival_cinder",
            name = "Vance the Spark",
            title = "Initiate Blade",
            recommendedPower = 85,
            minRating = 950,
            tacticsStyle = "Aggressive Rush — lunges with telegraphed flame slashes.",
            hp = 170, atk = 15, def = 8, speed = 135f, attackIntervalMs = 1550L,
            rewardGold = 90, rewardAp = 25
        ),
        ArenaRivalTemplate(
            id = "rival_frost",
            name = "Seraphina Vale",
            title = "Prism Duelist",
            recommendedPower = 120,
            minRating = 1050,
            tacticsStyle = "Arcane Zoning — fires timed starlight rings between dashes.",
            hp = 230, atk = 19, def = 11, speed = 155f, attackIntervalMs = 1350L,
            rewardGold = 140, rewardAp = 40
        ),
        ArenaRivalTemplate(
            id = "rival_bastion",
            name = "Ironclad Torin",
            title = "Arena Bulwark",
            recommendedPower = 165,
            minRating = 1150,
            tacticsStyle = "Counter Sentinel — heavy shockwaves after brief guard stances.",
            hp = 310, atk = 23, def = 16, speed = 125f, attackIntervalMs = 1600L,
            rewardGold = 210, rewardAp = 60
        ),
        ArenaRivalTemplate(
            id = "rival_sovereign",
            name = "Kassandra Aether",
            title = "Grand Guild Champion",
            recommendedPower = 220,
            minRating = 1300,
            tacticsStyle = "Adaptive Overdrive — combines rapid blinks with sweeping novas.",
            hp = 410, atk = 28, def = 18, speed = 175f, attackIntervalMs = 1150L,
            rewardGold = 320, rewardAp = 95
        )
    )
}
