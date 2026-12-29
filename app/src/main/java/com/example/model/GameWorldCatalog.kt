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

enum class EquipmentSlot(val label: String) {
    WEAPON("Main Weapon"),
    CHARM("Aether Charm & Armor Ward")
}

enum class EquipmentQuality(
    val id: String,
    val displayName: String,
    val minTier: Int,
    val maxTier: Int,
    val bonusStatPerQuality: Int,
    val trialPowerScale: Float
) {
    COMMON("common", "Common", 1, 10, 0, 1.00f),
    UNCOMMON("uncommon", "Uncommon", 11, 20, 6, 1.28f),
    RARE("rare", "Rare", 21, 30, 14, 1.60f),
    EPIC("epic", "Epic", 31, 40, 24, 1.98f),
    LEGENDARY("legendary", "Legendary", 41, 50, 36, 2.40f),
    MYTHIC("mythic", "Mythic", 51, 60, 50, 2.88f),
    CELESTIAL("celestial", "Celestial", 61, 70, 68, 3.40f);

    fun next(): EquipmentQuality? = entries.getOrNull(ordinal + 1)
}

data class EquipmentBreakthroughQuest(
    val id: String,
    val slot: EquipmentSlot,
    val fromQuality: EquipmentQuality,
    val toQuality: EquipmentQuality,
    val title: String,
    val giver: String,
    val description: String,
    val foeName: String,
    val foeTitle: String,
    val foeHp: Int,
    val foeAtk: Int,
    val foeDef: Int,
    val foeSpeed: Float,
    val tacticsHint: String,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardXp: Long
)

data class GearDisplayInfo(
    val name: String,
    val slot: String,
    val statLine: String,
    val upgradeHint: String,
    val quality: EquipmentQuality = EquipmentQuality.COMMON,
    val subTier: Int = 1,
    val tiersPerQuality: Int = 10,
    val totalTier: Int = 1,
    val maxTotalTier: Int = 70,
    val awaitingQualityQuest: Boolean = false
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

    const val TIERS_PER_QUALITY = 10
    const val MAX_EQUIPMENT_TIER = 70L
    const val QUALITY_QUEST_PREFIX = "eq_quest_"

    fun qualityForTier(tier: Long): EquipmentQuality {
        val clamped = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val index = ((clamped - 1) / TIERS_PER_QUALITY).coerceIn(0, EquipmentQuality.entries.lastIndex)
        return EquipmentQuality.entries[index]
    }

    fun subTierInQuality(tier: Long): Int {
        val clamped = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        return ((clamped - 1) % TIERS_PER_QUALITY) + 1
    }

    fun isMaxEquipmentTier(tier: Long): Boolean = tier >= MAX_EQUIPMENT_TIER

    fun isAtQualityCap(tier: Long): Boolean =
        tier in TIERS_PER_QUALITY.toLong() until MAX_EQUIPMENT_TIER && tier % TIERS_PER_QUALITY.toLong() == 0L

    fun canDirectUpgradeGear(tier: Long): Boolean =
        tier < MAX_EQUIPMENT_TIER && !isAtQualityCap(tier)

    fun weaponBonusAtk(tier: Long): Int {
        val t = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val quality = qualityForTier(t.toLong())
        return (t - 1) * 4 + quality.bonusStatPerQuality
    }

    fun charmBonusMag(tier: Long): Int {
        val t = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val quality = qualityForTier(t.toLong())
        return (t - 1) * 4 + quality.bonusStatPerQuality
    }

    fun charmBonusDef(tier: Long): Int {
        val t = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val quality = qualityForTier(t.toLong())
        return (t - 1) * 2 + (quality.bonusStatPerQuality / 2)
    }

    val breakthroughQuests: List<EquipmentBreakthroughQuest> = buildList {
        val pairs = EquipmentQuality.entries.zipWithNext()
        pairs.forEachIndexed { idx, (fromQ, toQ) ->
            val scale = 1f + idx * 0.55f
            add(
                EquipmentBreakthroughQuest(
                    id = "${QUALITY_QUEST_PREFIX}weapon_${toQ.id}",
                    slot = EquipmentSlot.WEAPON,
                    fromQuality = fromQ,
                    toQuality = toQ,
                    title = "Weapon Quality Quest: Ascend to ${toQ.displayName}",
                    giver = "Master Bram",
                    description = "Your ${fromQ.displayName} weapon has reached Tier 10/10. Defeat Master Bram's ${toQ.displayName} Anvil Trial to reforge it into ${toQ.displayName} Tier 1/10!",
                    foeName = "${toQ.displayName} Anvil Automaton",
                    foeTitle = "Master Bram's Forge Guardian",
                    foeHp = (180 * scale).toInt(),
                    foeAtk = (16 * scale).toInt(),
                    foeDef = (9 + idx * 4),
                    foeSpeed = 134f + idx * 6f,
                    tacticsHint = "Master Bram's construct heats up before heavy slams—dash clear of the red ring and unleash your skill!",
                    rewardGold = 80L + idx * 45L,
                    rewardAp = 30L + idx * 15L,
                    rewardXp = 55L + idx * 30L
                )
            )
            add(
                EquipmentBreakthroughQuest(
                    id = "${QUALITY_QUEST_PREFIX}charm_${toQ.id}",
                    slot = EquipmentSlot.CHARM,
                    fromQuality = fromQ,
                    toQuality = toQ,
                    title = "Charm Quality Quest: Ascend to ${toQ.displayName}",
                    giver = "Archivist Vesper",
                    description = "Your ${fromQ.displayName} Aether Charm has reached Tier 10/10. Pass Vesper's ${toQ.displayName} Scriptorium Rite to elevate it into ${toQ.displayName} Tier 1/10!",
                    foeName = "${toQ.displayName} Ward Sentinel",
                    foeTitle = "Vesper's Runic Proctor",
                    foeHp = (175 * scale).toInt(),
                    foeAtk = (15 * scale).toInt(),
                    foeDef = (10 + idx * 4),
                    foeSpeed = 140f + idx * 6f,
                    tacticsHint = "Time your dodges through the sentinel's arcane pulse rings, then strike with your companion!",
                    rewardGold = 80L + idx * 45L,
                    rewardAp = 30L + idx * 15L,
                    rewardXp = 55L + idx * 30L
                )
            )
        }
    }

    fun breakthroughQuestFor(slot: EquipmentSlot, currentTier: Long): EquipmentBreakthroughQuest? {
        if (!isAtQualityCap(currentTier)) return null
        val currentQuality = qualityForTier(currentTier)
        val nextQuality = currentQuality.next() ?: return null
        return breakthroughQuests.firstOrNull {
            it.slot == slot && it.fromQuality == currentQuality && it.toQuality == nextQuality
        }
    }

    fun findBreakthroughQuest(questId: String): EquipmentBreakthroughQuest? =
        breakthroughQuests.firstOrNull { it.id == questId }

    fun activeBreakthroughQuests(hero: HeroProfile): List<EquipmentBreakthroughQuest> = listOfNotNull(
        breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier),
        breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)
    )

    fun weaponGearInfo(heroClass: HeroClass, tier: Long): GearDisplayInfo {
        val total = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val quality = qualityForTier(total.toLong())
        val subTier = subTierInQuality(total.toLong())
        val bonusAtk = weaponBonusAtk(total.toLong())
        val awaitingQuest = isAtQualityCap(total.toLong())

        val baseClassBlade = when (heroClass) {
            HeroClass.AETHERBLADE -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Tempered Guild Saber" else "Iron Guildblade"
                EquipmentQuality.UNCOMMON -> "Vanguard Runeblade"
                EquipmentQuality.RARE -> "Sunsteel Greatsaber"
                EquipmentQuality.EPIC -> "Astral Sovereign Edge"
                EquipmentQuality.LEGENDARY -> "Starforged Valkyrie Blade"
                EquipmentQuality.MYTHIC -> "Infinity Riftblade"
                EquipmentQuality.CELESTIAL -> "Celestial Zenith Claymore"
            }
            HeroClass.SHADOW_ASSASSIN -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Obsidian Twin Dirks" else "Steel Shadow Knives"
                EquipmentQuality.UNCOMMON -> "Nightstalker Stilettos"
                EquipmentQuality.RARE -> "Umbral Astral Kris"
                EquipmentQuality.EPIC -> "Eclipse Phantom Fangs"
                EquipmentQuality.LEGENDARY -> "Voidwalker Twin Daggers"
                EquipmentQuality.MYTHIC -> "Starless Mirage Blades"
                EquipmentQuality.CELESTIAL -> "Celestial Twin Nightfangs"
            }
            HeroClass.BERSERKER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Cleaving Broadaxe" else "Iron Marauder Axe"
                EquipmentQuality.UNCOMMON -> "Crimson Split-Axe"
                EquipmentQuality.RARE -> "Riftblood Greataxe"
                EquipmentQuality.EPIC -> "Titan Fury Cleaver"
                EquipmentQuality.LEGENDARY -> "Worldrend Berserk Axe"
                EquipmentQuality.MYTHIC -> "Cataclysm Executioner"
                EquipmentQuality.CELESTIAL -> "Celestial Bloodstar Axe"
            }
            HeroClass.DRAGOON -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Tempered Wing Pike" else "Ashshaft Spear"
                EquipmentQuality.UNCOMMON -> "Skyguard Partisan"
                EquipmentQuality.RARE -> "Wyrmbone Dragonlance"
                EquipmentQuality.EPIC -> "Galespire Halberd"
                EquipmentQuality.LEGENDARY -> "Sovereign Wyrmlance"
                EquipmentQuality.MYTHIC -> "Meteor Heavenpiercer"
                EquipmentQuality.CELESTIAL -> "Celestial Dragonspire"
            }
            HeroClass.VERDANT_WARDEN -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Sylvan Hunter Bow" else "Ashwood Scout Bow"
                EquipmentQuality.UNCOMMON -> "Briarwood Warbow"
                EquipmentQuality.RARE -> "Galeheart Longbow"
                EquipmentQuality.EPIC -> "Worldtree Recurve"
                EquipmentQuality.LEGENDARY -> "Sovereign Canopy Bow"
                EquipmentQuality.MYTHIC -> "Tempest Spiritbow"
                EquipmentQuality.CELESTIAL -> "Celestial Astralbow"
            }
            HeroClass.SPELLGUNNER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Runelock Pistols" else "Brass Flintlocks"
                EquipmentQuality.UNCOMMON -> "Aether Twin-Revolvers"
                EquipmentQuality.RARE -> "Cinderbore Magnums"
                EquipmentQuality.EPIC -> "Hexfire Peacekeepers"
                EquipmentQuality.LEGENDARY -> "Starshot Sovereign Guns"
                EquipmentQuality.MYTHIC -> "Riftbreaker Duel-Cannons"
                EquipmentQuality.CELESTIAL -> "Celestial Astral Revolvers"
            }
            HeroClass.STARFALL_ARCHER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Reinforced Ranger Bow" else "Yew Shortbow"
                EquipmentQuality.UNCOMMON -> "Silverstring Greatbow"
                EquipmentQuality.RARE -> "Cometseeker Bow"
                EquipmentQuality.EPIC -> "Starlight Arbalest"
                EquipmentQuality.LEGENDARY -> "Horizon Astral Greatbow"
                EquipmentQuality.MYTHIC -> "Supernova Stringbow"
                EquipmentQuality.CELESTIAL -> "Celestial Starfall Bow"
            }
            HeroClass.AEGIS_PALADIN -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Tower Kite & Iron Mace" else "Oak Buckler & Club"
                EquipmentQuality.UNCOMMON -> "Dawnplate Shield & Flail"
                EquipmentQuality.RARE -> "Sanctum Bulwark & Sunmace"
                EquipmentQuality.EPIC -> "Seraphic Greatshield"
                EquipmentQuality.LEGENDARY -> "Aegis of Dawn & Star-Mace"
                EquipmentQuality.MYTHIC -> "Immortal Bastion Ward"
                EquipmentQuality.CELESTIAL -> "Celestial Sovereign Aegis"
            }
            HeroClass.RUNESMITH -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Heavy Hearth Maul" else "Iron Foundry Hammer"
                EquipmentQuality.UNCOMMON -> "Runecore Warhammer"
                EquipmentQuality.RARE -> "Obsidian Maul"
                EquipmentQuality.EPIC -> "Titanforge Starhammer"
                EquipmentQuality.LEGENDARY -> "Crucible Sovereign Maul"
                EquipmentQuality.MYTHIC -> "Worldanvil Destroyer"
                EquipmentQuality.CELESTIAL -> "Celestial Starforge Hammer"
            }
            HeroClass.IRON_BASTION -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Riveted Iron Pavise" else "Heavy Plank Shield"
                EquipmentQuality.UNCOMMON -> "Fortress Ironshield"
                EquipmentQuality.RARE -> "Bastion Siege-Wall"
                EquipmentQuality.EPIC -> "Colossus Granite Bulwark"
                EquipmentQuality.LEGENDARY -> "Titanplate Rampart"
                EquipmentQuality.MYTHIC -> "Worldwall Juggernaut"
                EquipmentQuality.CELESTIAL -> "Celestial Unbreakable Wall"
            }
            HeroClass.CHRONOMANCER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Runed Chrono Rod" else "Brass Astrolabe Staff"
                EquipmentQuality.UNCOMMON -> "Prism Star-Staff"
                EquipmentQuality.RARE -> "Celestial Pendulum"
                EquipmentQuality.EPIC -> "Eternity Astrolabe"
                EquipmentQuality.LEGENDARY -> "Archon Horizon Scepter"
                EquipmentQuality.MYTHIC -> "Voidweaver Spire"
                EquipmentQuality.CELESTIAL -> "Celestial Singularity Staff"
            }
            HeroClass.PYROMANCER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Ember Brass Wand" else "Charred Ash Rod"
                EquipmentQuality.UNCOMMON -> "Kindled Ignis Scepter"
                EquipmentQuality.RARE -> "Solaris Torch-Staff"
                EquipmentQuality.EPIC -> "Inferno Phoenix Spire"
                EquipmentQuality.LEGENDARY -> "Corona Sunflare Staff"
                EquipmentQuality.MYTHIC -> "Supernova Ignis Scepter"
                EquipmentQuality.CELESTIAL -> "Celestial Solar Cataclysm"
            }
            HeroClass.FROSTWEAVER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Glazed Tide Rod" else "Driftwood Frost Wand"
                EquipmentQuality.UNCOMMON -> "Rimecrystal Cane"
                EquipmentQuality.RARE -> "Frost Prism Scepter"
                EquipmentQuality.EPIC -> "Glacial Aurora Spire"
                EquipmentQuality.LEGENDARY -> "Absolute Zero Rod"
                EquipmentQuality.MYTHIC -> "Eternal Permafrost Staff"
                EquipmentQuality.CELESTIAL -> "Celestial Icecrown Scepter"
            }
            HeroClass.SPELLBLADE -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Etched Duelist Scimitar" else "Copper Fencer Blade"
                EquipmentQuality.UNCOMMON -> "Runic Arc Scimitar"
                EquipmentQuality.RARE -> "Spellwoven Estoc"
                EquipmentQuality.EPIC -> "Prismatic Etherblade"
                EquipmentQuality.LEGENDARY -> "Astral Archon Saber"
                EquipmentQuality.MYTHIC -> "Mirage Spellreaver"
                EquipmentQuality.CELESTIAL -> "Celestial Prismatic Blade"
            }
            HeroClass.SOUL_REAVER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Wicked Hook Scythe" else "Iron Harvester"
                EquipmentQuality.UNCOMMON -> "Duskfang War-Scythe"
                EquipmentQuality.RARE -> "Crescent Rift Scythe"
                EquipmentQuality.EPIC -> "Voidreap Crescent"
                EquipmentQuality.LEGENDARY -> "Soulrender Greatscythe"
                EquipmentQuality.MYTHIC -> "Abyssal Eclipse Scythe"
                EquipmentQuality.CELESTIAL -> "Celestial Astral Harvester"
            }
            HeroClass.BEAST_CALLER -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Chime-Bound Crozier" else "Carved Totem Staff"
                EquipmentQuality.UNCOMMON -> "Esper Spirit Rod"
                EquipmentQuality.RARE -> "Chimera Bell-Staff"
                EquipmentQuality.EPIC -> "Astral Pack Crozier"
                EquipmentQuality.LEGENDARY -> "Sovereign Summoner Spire"
                EquipmentQuality.MYTHIC -> "Worldbeast Conduit"
                EquipmentQuality.CELESTIAL -> "Celestial Esper Crownstaff"
            }
            HeroClass.ALCHEMIST_TACTICIAN -> when (quality) {
                EquipmentQuality.COMMON -> if (subTier >= 6) "Vial-Capped Cane" else "Copper Mortar Rod"
                EquipmentQuality.UNCOMMON -> "Alkahest Distiller"
                EquipmentQuality.RARE -> "Aether Flask-Cane"
                EquipmentQuality.EPIC -> "Philosopher's Catalyst"
                EquipmentQuality.LEGENDARY -> "Elixir Sovereign Scepter"
                EquipmentQuality.MYTHIC -> "Grand Transmuter Spire"
                EquipmentQuality.CELESTIAL -> "Celestial Magnum Crucible"
            }
        }
        val nextQ = quality.next()
        val hint = when {
            awaitingQuest && nextQ != null ->
                "Max Tier 10/10 of ${quality.displayName} reached! Complete Quality Quest to ascend to ${nextQ.displayName}."
            isMaxEquipmentTier(total.toLong()) ->
                "Pinnacle Celestial Tier 10/10 achieved!"
            else ->
                "Blacksmithing: Temper ${quality.displayName} Weapon (+4 ATK/tier, +${quality.next()?.let { "bonus on Quality Up" } ?: "max"})"
        }
        return GearDisplayInfo(
            name = "${quality.displayName} $baseClassBlade (Tier $subTier/$TIERS_PER_QUALITY)",
            slot = "Main Weapon • Rank $total/$MAX_EQUIPMENT_TIER",
            statLine = if (bonusAtk > 0) "+$bonusAtk ATK in Combat" else "Base ${quality.displayName} Forging (+0 bonus ATK)",
            upgradeHint = hint,
            quality = quality,
            subTier = subTier,
            tiersPerQuality = TIERS_PER_QUALITY,
            totalTier = total,
            maxTotalTier = MAX_EQUIPMENT_TIER.toInt(),
            awaitingQualityQuest = awaitingQuest
        )
    }

    fun charmGearInfo(tier: Long): GearDisplayInfo {
        val total = tier.toInt().coerceIn(1, MAX_EQUIPMENT_TIER.toInt())
        val quality = qualityForTier(total.toLong())
        val subTier = subTierInQuality(total.toLong())
        val bonusMag = charmBonusMag(total.toLong())
        val bonusDef = charmBonusDef(total.toLong())
        val awaitingQuest = isAtQualityCap(total.toLong())

        val charmTitle = when (quality) {
            EquipmentQuality.COMMON -> if (subTier >= 6) "Runed Amber Talisman" else "Woven Ward Charm"
            EquipmentQuality.UNCOMMON -> "Archivist's Ward Seal"
            EquipmentQuality.RARE -> "Astral Prism Mantle"
            EquipmentQuality.EPIC -> "Sovereign Aegis Crest"
            EquipmentQuality.LEGENDARY -> "Chrono-Valkyrie Medallion"
            EquipmentQuality.MYTHIC -> "Eternity Starward Mantle"
            EquipmentQuality.CELESTIAL -> "Celestial Omniguard Relic"
        }
        val nextQ = quality.next()
        val hint = when {
            awaitingQuest && nextQ != null ->
                "Max Tier 10/10 of ${quality.displayName} reached! Complete Quality Quest to ascend to ${nextQ.displayName}."
            isMaxEquipmentTier(total.toLong()) ->
                "Pinnacle Celestial Tier 10/10 achieved!"
            else ->
                "Rune-Inscription: Inscribe ${quality.displayName} Charm (+4 MAG, +2 DEF/tier)"
        }
        return GearDisplayInfo(
            name = "${quality.displayName} $charmTitle (Tier $subTier/$TIERS_PER_QUALITY)",
            slot = "Aether Charm • Rank $total/$MAX_EQUIPMENT_TIER",
            statLine = if (bonusMag > 0) "+$bonusMag MAG, +$bonusDef DEF" else "Base ${quality.displayName} Protection (+0 bonus MAG/DEF)",
            upgradeHint = hint,
            quality = quality,
            subTier = subTier,
            tiersPerQuality = TIERS_PER_QUALITY,
            totalTier = total,
            maxTotalTier = MAX_EQUIPMENT_TIER.toInt(),
            awaitingQualityQuest = awaitingQuest
        )
    }

    fun professionLevel(xp: Long): Int =
        ((xp.coerceAtLeast(0L) / StageRatingCatalog.XP_PER_PROFESSION_STEP).toInt() + 1)
            .coerceIn(1, StageRatingCatalog.MAX_STAGE_RANK)

    fun professionRating(xp: Long): StageRating = StageRatingCatalog.forProfessionXp(xp)

    fun professionRatingLabel(xp: Long): String = professionRating(xp).shortLabel

    fun professionReqLabel(requiredLevel: Int): String = StageRatingCatalog.fromRank(requiredLevel).shortLabel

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

    private val speciesMap: Map<String, CreatureSpecies> by lazy(LazyThreadSafetyMode.NONE) {
        creatureSpecies.associateBy { it.id }
    }

    fun speciesById(id: String): CreatureSpecies =
        speciesMap[id] ?: creatureSpecies.first()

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
