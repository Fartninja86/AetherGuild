package com.example.model

import kotlin.random.Random

data class DroppedClassSkill(
    val id: String,
    val heroClass: HeroClass,
    val title: String,
    val description: String,
    val hpBonus: Int = 0,
    val atkBonus: Int = 0,
    val magBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val powerMultiplierBonus: Float = 0.20f,
    val healsPercentOnCast: Float = 0f
)

data class DroppedBeastSkill(
    val id: String,
    val title: String,
    val description: String,
    val preferredElement: CreatureElement?,
    val atkBoost: Long = 2L,
    val defBoost: Long = 2L,
    val spdBoost: Long = 1L,
    val assistMultiplierBonus: Float = 0.18f,
    val assistHealBonus: Float = 0.04f
)

data class HiddenDungeonTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val requiredInsights: Int,
    val insightPrefix: String,
    val minRecommendedLevel: Int,
    val bonusGoldMultiplier: Float,
    val exclusiveMonsters: List<String>,
    val rewardHighlight: String
)

enum class LootItemKind {
    POWER_SPHERE,
    MANA_SPHERE,
    ABILITY_SPHERE,
    KEY_SPHERE,
    ELIXIR,
    WEAPON_WHETSTONE,
    CHARM_PRISM
}

data class MonsterLootProfile(
    val foeKey: String,
    val bonusGoldRange: IntRange,
    val primaryDrop: LootItemKind,
    val secondaryDrop: LootItemKind,
    val primaryDropChance: Float,
    val secondaryDropChance: Float,
    val classSkillChance: Float,
    val beastSkillChance: Float,
    val insightDungeonId: String,
    val insightDropChance: Float
)

data class BattleLootRollResult(
    val bonusGold: Long,
    val itemLabels: List<String>,
    val droppedClassSkill: DroppedClassSkill?,
    val droppedBeastSkill: DroppedBeastSkill?,
    val empoweredCreatureName: String?,
    val empoweredCreatureId: String?,
    val grantedInsightDungeon: HiddenDungeonTemplate?,
    val grantedInsightNumber: Int,
    val grantedInsightTag: String?,
    val extraPowerSpheres: Long = 0L,
    val extraManaSpheres: Long = 0L,
    val extraAbilitySpheres: Long = 0L,
    val extraKeySpheres: Long = 0L,
    val extraElixirs: Long = 0L,
    val weaponTierUp: Boolean = false,
    val charmTierUp: Boolean = false
)

object BattleLootCatalog {

    val classSkillDrops: List<DroppedClassSkill> = listOf(
        DroppedClassSkill(
            id = "drop_skill_ab_phantom",
            heroClass = HeroClass.AETHERBLADE,
            title = "Phantom Riposte",
            description = "Monster-taught counter-slash (+7 ATK, +4 SPD, +0.25x Skill Power).",
            atkBonus = 7,
            spdBonus = 4,
            powerMultiplierBonus = 0.25f
        ),
        DroppedClassSkill(
            id = "drop_skill_ab_crimson_vow",
            heroClass = HeroClass.AETHERBLADE,
            title = "Crimson Drain Edge",
            description = "Siphoning vanguard cut (+6 ATK, +24 HP, heals 15% HP on skill cast).",
            hpBonus = 24,
            atkBonus = 6,
            powerMultiplierBonus = 0.22f,
            healsPercentOnCast = 0.15f
        ),
        DroppedClassSkill(
            id = "drop_skill_ch_refract",
            heroClass = HeroClass.CHRONOMANCER,
            title = "Prism Refraction",
            description = "Construct-inspired beam split (+8 MAG, +3 SPD, +0.28x Skill Power).",
            magBonus = 8,
            spdBonus = 3,
            powerMultiplierBonus = 0.28f
        ),
        DroppedClassSkill(
            id = "drop_skill_ch_hourglass",
            heroClass = HeroClass.CHRONOMANCER,
            title = "Hourglass Mend",
            description = "Rewinds battle wounds (+5 MAG, +20 HP, heals 20% HP on skill cast).",
            hpBonus = 20,
            magBonus = 5,
            powerMultiplierBonus = 0.20f,
            healsPercentOnCast = 0.20f
        ),
        DroppedClassSkill(
            id = "drop_skill_vw_bramble",
            heroClass = HeroClass.VERDANT_WARDEN,
            title = "Bramble Volley",
            description = "Wild thorn barrage (+6 ATK, +6 MAG, +0.25x Skill Power).",
            atkBonus = 6,
            magBonus = 6,
            powerMultiplierBonus = 0.25f
        ),
        DroppedClassSkill(
            id = "drop_skill_vw_sylvan",
            heroClass = HeroClass.VERDANT_WARDEN,
            title = "Sylvan Renewal",
            description = "Deep-grove chant (+5 DEF, +30 HP, heals 24% HP on skill cast).",
            hpBonus = 30,
            defBonus = 5,
            powerMultiplierBonus = 0.18f,
            healsPercentOnCast = 0.24f
        ),
        DroppedClassSkill(
            id = "drop_skill_rs_molten",
            heroClass = HeroClass.RUNESMITH,
            title = "Molten Anvilburst",
            description = "Gargoyle-forged shockwave (+8 ATK, +4 DEF, +0.26x Skill Power).",
            atkBonus = 8,
            defBonus = 4,
            powerMultiplierBonus = 0.26f
        ),
        DroppedClassSkill(
            id = "drop_skill_rs_ward",
            heroClass = HeroClass.RUNESMITH,
            title = "Bastion Counterplate",
            description = "Sentinel ward resonance (+8 DEF, +28 HP, heals 16% HP on skill cast).",
            hpBonus = 28,
            defBonus = 8,
            powerMultiplierBonus = 0.20f,
            healsPercentOnCast = 0.16f
        ),
        DroppedClassSkill(
            id = "drop_skill_sa_shadowstep",
            heroClass = HeroClass.SHADOW_ASSASSIN,
            title = "Shadowstep Sever",
            description = "Phantom ambush slash (+8 ATK, +6 SPD, +0.27x Skill Power).",
            atkBonus = 8,
            spdBonus = 6,
            powerMultiplierBonus = 0.27f
        ),
        DroppedClassSkill(
            id = "drop_skill_bz_frenzy",
            heroClass = HeroClass.BERSERKER,
            title = "Riftblood Roar",
            description = "Frenzied greataxe cleave (+10 ATK, +32 HP, +0.28x Skill Power, heals 10% HP).",
            hpBonus = 32,
            atkBonus = 10,
            powerMultiplierBonus = 0.28f,
            healsPercentOnCast = 0.10f
        ),
        DroppedClassSkill(
            id = "drop_skill_dg_skydive",
            heroClass = HeroClass.DRAGOON,
            title = "Wyrmcrest Plunge",
            description = "High-altitude lance strike (+8 ATK, +4 SPD, +0.26x Skill Power).",
            atkBonus = 8,
            spdBonus = 4,
            powerMultiplierBonus = 0.26f
        ),
        DroppedClassSkill(
            id = "drop_skill_sg_quickdraw",
            heroClass = HeroClass.SPELLGUNNER,
            title = "Arcane Quickdraw",
            description = "Split-second spell-cylinder barrage (+6 ATK, +6 MAG, +5 SPD, +0.26x Skill Power).",
            atkBonus = 6,
            magBonus = 6,
            spdBonus = 5,
            powerMultiplierBonus = 0.26f
        ),
        DroppedClassSkill(
            id = "drop_skill_ar_stararrow",
            heroClass = HeroClass.STARFALL_ARCHER,
            title = "Meteor Piercer",
            description = "Armor-splitting star arrow (+9 ATK, +4 SPD, +0.27x Skill Power).",
            atkBonus = 9,
            spdBonus = 4,
            powerMultiplierBonus = 0.27f
        ),
        DroppedClassSkill(
            id = "drop_skill_ap_dawnvow",
            heroClass = HeroClass.AEGIS_PALADIN,
            title = "Consecrated Bastion",
            description = "Sacred shield vow (+9 DEF, +34 HP, heals 22% HP on skill cast).",
            hpBonus = 34,
            defBonus = 9,
            powerMultiplierBonus = 0.21f,
            healsPercentOnCast = 0.22f
        ),
        DroppedClassSkill(
            id = "drop_skill_ib_juggernaut",
            heroClass = HeroClass.IRON_BASTION,
            title = "Colossus Shockwave",
            description = "Unbreakable tower-shield slam (+11 DEF, +40 HP, heals 14% HP on cast).",
            hpBonus = 40,
            defBonus = 11,
            powerMultiplierBonus = 0.24f,
            healsPercentOnCast = 0.14f
        ),
        DroppedClassSkill(
            id = "drop_skill_py_solar",
            heroClass = HeroClass.PYROMANCER,
            title = "Solar Corona",
            description = "Superheated twin-sun flare (+10 MAG, +3 SPD, +0.30x Skill Power).",
            magBonus = 10,
            spdBonus = 3,
            powerMultiplierBonus = 0.30f
        ),
        DroppedClassSkill(
            id = "drop_skill_fw_rime",
            heroClass = HeroClass.FROSTWEAVER,
            title = "Rime Mirror",
            description = "Glacial lotus ward (+8 MAG, +5 DEF, heals 18% HP on skill cast).",
            magBonus = 8,
            defBonus = 5,
            powerMultiplierBonus = 0.22f,
            healsPercentOnCast = 0.18f
        ),
        DroppedClassSkill(
            id = "drop_skill_sb_runewaltz",
            heroClass = HeroClass.SPELLBLADE,
            title = "Prismatic Riposte",
            description = "Spell-infused scimitar combo (+6 ATK, +7 MAG, +3 SPD, +0.26x Skill Power).",
            atkBonus = 6,
            magBonus = 7,
            spdBonus = 3,
            powerMultiplierBonus = 0.26f
        ),
        DroppedClassSkill(
            id = "drop_skill_sr_siphon",
            heroClass = HeroClass.SOUL_REAVER,
            title = "Soul Siphon Bloom",
            description = "Rift-scythe life drain (+7 ATK, +5 MAG, heals 22% HP on skill cast).",
            atkBonus = 7,
            magBonus = 5,
            powerMultiplierBonus = 0.23f,
            healsPercentOnCast = 0.22f
        ),
        DroppedClassSkill(
            id = "drop_skill_bc_resonance",
            heroClass = HeroClass.BEAST_CALLER,
            title = "Esper Chorus",
            description = "Amplified beast resonance (+7 MAG, +26 HP, heals 18% HP & boosts Esper synergy).",
            hpBonus = 26,
            magBonus = 7,
            powerMultiplierBonus = 0.24f,
            healsPercentOnCast = 0.18f
        ),
        DroppedClassSkill(
            id = "drop_skill_al_elixir",
            heroClass = HeroClass.ALCHEMIST_TACTICIAN,
            title = "Magnum Tonic",
            description = "Volatile healing elixir blast (+7 MAG, +4 SPD, heals 26% HP on skill cast).",
            magBonus = 7,
            spdBonus = 4,
            powerMultiplierBonus = 0.20f,
            healsPercentOnCast = 0.26f
        )
    )

    val beastSkillDrops: List<DroppedBeastSkill> = listOf(
        DroppedBeastSkill(
            id = "beast_skill_shadow_pounce",
            title = "Shadow Pounce",
            description = "Stalker ambush strike (+3 Beast ATK, +2 SPD, +22% Companion Assist power).",
            preferredElement = CreatureElement.EMBER,
            atkBoost = 3L,
            defBoost = 1L,
            spdBoost = 2L,
            assistMultiplierBonus = 0.22f,
            assistHealBonus = 0f
        ),
        DroppedBeastSkill(
            id = "beast_skill_prism_refract",
            title = "Prism Scales",
            description = "Crystalline ward fur (+2 Beast ATK, +3 DEF, +18% Assist power & +5% heal).",
            preferredElement = CreatureElement.ASTRAL,
            atkBoost = 2L,
            defBoost = 3L,
            spdBoost = 1L,
            assistMultiplierBonus = 0.18f,
            assistHealBonus = 0.05f
        ),
        DroppedBeastSkill(
            id = "beast_skill_gale_cyclone",
            title = "Tempest Dash",
            description = "Wraith-taught wind burst (+2 Beast ATK, +4 SPD, +20% Companion Assist power).",
            preferredElement = CreatureElement.GALE,
            atkBoost = 2L,
            defBoost = 1L,
            spdBoost = 4L,
            assistMultiplierBonus = 0.20f,
            assistHealBonus = 0.03f
        ),
        DroppedBeastSkill(
            id = "beast_skill_cinder_roar",
            title = "Molten Roar",
            description = "Gargoyle ember fury (+4 Beast ATK, +2 DEF, +25% Companion Assist power).",
            preferredElement = CreatureElement.STONE,
            atkBoost = 4L,
            defBoost = 2L,
            spdBoost = 1L,
            assistMultiplierBonus = 0.25f,
            assistHealBonus = 0f
        ),
        DroppedBeastSkill(
            id = "beast_skill_astral_mend",
            title = "Lunar Dew Pulse",
            description = "Soothing spirit cadence (+2 Beast DEF, +2 SPD, +10% Hero HP heal on Assist).",
            preferredElement = CreatureElement.TIDE,
            atkBoost = 1L,
            defBoost = 2L,
            spdBoost = 2L,
            assistMultiplierBonus = 0.12f,
            assistHealBonus = 0.10f
        )
    )

    val hiddenDungeons: List<HiddenDungeonTemplate> = listOf(
        HiddenDungeonTemplate(
            id = "hidden_mirrors",
            name = "Sunken Vault of Mirrors",
            subtitle = "A refracted sanctuary hidden beneath cracked prism ruins.",
            requiredInsights = 2,
            insightPrefix = "insight_mirrors_",
            minRecommendedLevel = 2,
            bonusGoldMultiplier = 1.55f,
            exclusiveMonsters = listOf("Mirrorbound Sovereign", "Refracted Sentinel", "Crystal Chimera"),
            rewardHighlight = "Rich in Mana & Key Spheres + Prism Charm drops"
        ),
        HiddenDungeonTemplate(
            id = "hidden_emberwyrm",
            name = "Crucible of the Emberwyrm",
            subtitle = "Sealed volcanic forge where ancient gargoyles guard molten relics.",
            requiredInsights = 2,
            insightPrefix = "insight_emberwyrm_",
            minRecommendedLevel = 3,
            bonusGoldMultiplier = 1.75f,
            exclusiveMonsters = listOf("Cinderwyrm Drake", "Obsidian Forgemaster", "Magma Colossal"),
            rewardHighlight = "High Gold, Power Spheres & Weapon Whetstone drops"
        ),
        HiddenDungeonTemplate(
            id = "hidden_eclipse",
            name = "Echoing Eclipse Abyss",
            subtitle = "A twilight rift outside normal charts, whispered only by fallen wraiths.",
            requiredInsights = 3,
            insightPrefix = "insight_eclipse_",
            minRecommendedLevel = 4,
            bonusGoldMultiplier = 2.15f,
            exclusiveMonsters = listOf("Eclipse Specter", "Void Herald", "Star-Eater Chimera"),
            rewardHighlight = "Double AP, Ability/Key Spheres & Master Class Skill drops"
        )
    )

    private val lootProfiles: List<MonsterLootProfile> = listOf(
        MonsterLootProfile(
            foeKey = "sentinel",
            bonusGoldRange = 12..34,
            primaryDrop = LootItemKind.POWER_SPHERE,
            secondaryDrop = LootItemKind.KEY_SPHERE,
            primaryDropChance = 0.65f,
            secondaryDropChance = 0.30f,
            classSkillChance = 0.28f,
            beastSkillChance = 0.22f,
            insightDungeonId = "hidden_mirrors",
            insightDropChance = 0.42f
        ),
        MonsterLootProfile(
            foeKey = "stalker",
            bonusGoldRange = 15..38,
            primaryDrop = LootItemKind.ABILITY_SPHERE,
            secondaryDrop = LootItemKind.ELIXIR,
            primaryDropChance = 0.60f,
            secondaryDropChance = 0.45f,
            classSkillChance = 0.30f,
            beastSkillChance = 0.30f,
            insightDungeonId = "hidden_eclipse",
            insightDropChance = 0.44f
        ),
        MonsterLootProfile(
            foeKey = "construct",
            bonusGoldRange = 18..42,
            primaryDrop = LootItemKind.MANA_SPHERE,
            secondaryDrop = LootItemKind.CHARM_PRISM,
            primaryDropChance = 0.65f,
            secondaryDropChance = 0.26f,
            classSkillChance = 0.30f,
            beastSkillChance = 0.24f,
            insightDungeonId = "hidden_mirrors",
            insightDropChance = 0.46f
        ),
        MonsterLootProfile(
            foeKey = "gargoyle",
            bonusGoldRange = 20..46,
            primaryDrop = LootItemKind.POWER_SPHERE,
            secondaryDrop = LootItemKind.WEAPON_WHETSTONE,
            primaryDropChance = 0.68f,
            secondaryDropChance = 0.28f,
            classSkillChance = 0.32f,
            beastSkillChance = 0.26f,
            insightDungeonId = "hidden_emberwyrm",
            insightDropChance = 0.46f
        ),
        MonsterLootProfile(
            foeKey = "wraith",
            bonusGoldRange = 22..50,
            primaryDrop = LootItemKind.MANA_SPHERE,
            secondaryDrop = LootItemKind.ABILITY_SPHERE,
            primaryDropChance = 0.70f,
            secondaryDropChance = 0.42f,
            classSkillChance = 0.35f,
            beastSkillChance = 0.32f,
            insightDungeonId = "hidden_eclipse",
            insightDropChance = 0.50f
        ),
        MonsterLootProfile(
            foeKey = "warden",
            bonusGoldRange = 35..85,
            primaryDrop = LootItemKind.ELIXIR,
            secondaryDrop = LootItemKind.KEY_SPHERE,
            primaryDropChance = 0.85f,
            secondaryDropChance = 0.55f,
            classSkillChance = 0.52f,
            beastSkillChance = 0.45f,
            insightDungeonId = "hidden_emberwyrm",
            insightDropChance = 0.72f
        )
    )

    internal val classSkillDropMap: Map<String, DroppedClassSkill> by lazy(LazyThreadSafetyMode.NONE) {
        classSkillDrops.associateBy { it.id }
    }

    internal val beastSkillDropMap: Map<String, DroppedBeastSkill> by lazy(LazyThreadSafetyMode.NONE) {
        beastSkillDrops.associateBy { it.id }
    }

    fun unlockedClassSkills(profile: HeroProfile): List<DroppedClassSkill> {
        val unlockedSet = profile.unlockedNodeIds.toHashSet()
        return classSkillDrops.filter { unlockedSet.contains(it.id) }
    }

    fun unlockedBeastSkills(profile: HeroProfile): List<DroppedBeastSkill> {
        val unlockedSet = profile.unlockedNodeIds.toHashSet()
        return beastSkillDrops.filter { unlockedSet.contains(it.id) }
    }

    fun insightCountFor(profile: HeroProfile, dungeon: HiddenDungeonTemplate): Int =
        (1..dungeon.requiredInsights).count { idx ->
            profile.unlockedNodeIds.contains("${dungeon.insightPrefix}$idx")
        }

    fun isHiddenDungeonUnlocked(profile: HeroProfile, dungeon: HiddenDungeonTemplate): Boolean =
        insightCountFor(profile, dungeon) >= dungeon.requiredInsights

    fun rollMonsterLoot(
        hero: HeroProfile,
        foeName: String,
        isBoss: Boolean,
        isArena: Boolean,
        creatures: List<AetherCreature>,
        rng: Random = Random.Default
    ): BattleLootRollResult {
        val lower = foeName.lowercase()
        val profile = when {
            isBoss || "warden" in lower || "sovereign" in lower || "colossal" in lower || "herald" in lower ->
                lootProfiles.first { it.foeKey == "warden" }
            "stalker" in lower || "specter" in lower -> lootProfiles.first { it.foeKey == "stalker" }
            "construct" in lower || "mirror" in lower || "seraphina" in lower -> lootProfiles.first { it.foeKey == "construct" }
            "gargoyle" in lower || "drake" in lower || "vance" in lower || "torin" in lower -> lootProfiles.first { it.foeKey == "gargoyle" }
            "wraith" in lower || "chimera" in lower || "kassandra" in lower -> lootProfiles.first { it.foeKey == "wraith" }
            else -> lootProfiles.first { it.foeKey == "sentinel" }
        }

        val bonusGold = rng.nextInt(profile.bonusGoldRange.first, profile.bonusGoldRange.last + 1).toLong() +
            if (isArena) 18L else 0L

        val items = mutableListOf<String>()
        var extraPower = 0L
        var extraMana = 0L
        var extraAbility = 0L
        var extraKey = 0L
        var extraElixirs = 0L
        var weaponUp = false
        var charmUp = false

        fun applyItemDrop(kind: LootItemKind) {
            when (kind) {
                LootItemKind.POWER_SPHERE -> {
                    extraPower++
                    items.add("Power Sphere (+1)")
                }
                LootItemKind.MANA_SPHERE -> {
                    extraMana++
                    items.add("Mana Sphere (+1)")
                }
                LootItemKind.ABILITY_SPHERE -> {
                    extraAbility++
                    items.add("Ability Sphere (+1)")
                }
                LootItemKind.KEY_SPHERE -> {
                    extraKey++
                    items.add("Key Sphere (+1)")
                }
                LootItemKind.ELIXIR -> {
                    extraElixirs++
                    items.add("Sunlit Elixir (+1)")
                }
                LootItemKind.WEAPON_WHETSTONE -> {
                    if (GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)) {
                        weaponUp = true
                        val nextTier = hero.weaponTier + 1L
                        val q = GameWorldCatalog.qualityForTier(nextTier)
                        val sub = GameWorldCatalog.subTierInQuality(nextTier)
                        items.add("Monster Whetstone (Weapon -> ${q.displayName} Tier $sub/10)")
                    } else if (GameWorldCatalog.isAtQualityCap(hero.weaponTier)) {
                        extraPower++
                        val q = GameWorldCatalog.qualityForTier(hero.weaponTier)
                        items.add("Breakthrough Core (+1 Power Sphere • Complete ${q.displayName} Weapon Quest)")
                    } else {
                        extraPower++
                        items.add("Tempered Core (+1 Power Sphere)")
                    }
                }
                LootItemKind.CHARM_PRISM -> {
                    if (GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)) {
                        charmUp = true
                        val nextTier = hero.charmTier + 1L
                        val q = GameWorldCatalog.qualityForTier(nextTier)
                        val sub = GameWorldCatalog.subTierInQuality(nextTier)
                        items.add("Prism Ward Shard (Charm -> ${q.displayName} Tier $sub/10)")
                    } else if (GameWorldCatalog.isAtQualityCap(hero.charmTier)) {
                        extraMana++
                        val q = GameWorldCatalog.qualityForTier(hero.charmTier)
                        items.add("Breakthrough Prism (+1 Mana Sphere • Complete ${q.displayName} Charm Quest)")
                    } else {
                        extraMana++
                        items.add("Astral Core (+1 Mana Sphere)")
                    }
                }
            }
        }

        if (rng.nextFloat() <= profile.primaryDropChance) {
            applyItemDrop(profile.primaryDrop)
        }
        if (rng.nextFloat() <= profile.secondaryDropChance) {
            applyItemDrop(profile.secondaryDrop)
        }

        // Class Skill Drop for hero's class
        val heroClass = hero.heroClassEnum()
        val unlearnedClassSkills = classSkillDrops.filter {
            it.heroClass == heroClass && !hero.unlockedNodeIds.contains(it.id)
        }
        val droppedClassSkill = if (unlearnedClassSkills.isNotEmpty() && rng.nextFloat() <= profile.classSkillChance) {
            unlearnedClassSkills[rng.nextInt(unlearnedClassSkills.size)]
        } else null

        // Beast Skill Drop for any of the player's beasts
        val unlearnedBeastSkills = beastSkillDrops.filter { !hero.unlockedNodeIds.contains(it.id) }
        val droppedBeastSkill = if (
            creatures.isNotEmpty() &&
            unlearnedBeastSkills.isNotEmpty() &&
            rng.nextFloat() <= profile.beastSkillChance
        ) {
            unlearnedBeastSkills[rng.nextInt(unlearnedBeastSkills.size)]
        } else null

        val targetCreature = if (droppedBeastSkill != null && creatures.isNotEmpty()) {
            val matching = creatures.filter { it.elementEnum() == droppedBeastSkill.preferredElement }
            if (matching.isNotEmpty()) matching[rng.nextInt(matching.size)]
            else creatures[rng.nextInt(creatures.size)]
        } else null

        // Hidden Dungeon Insight Drop
        val incompleteDungeons = hiddenDungeons.filter { !isHiddenDungeonUnlocked(hero, it) }
        val preferredHidden = incompleteDungeons.firstOrNull { it.id == profile.insightDungeonId }
            ?: incompleteDungeons.firstOrNull()
        var grantedDungeon: HiddenDungeonTemplate? = null
        var grantedInsightNumber = 0
        var grantedInsightTag: String? = null

        if (preferredHidden != null && rng.nextFloat() <= profile.insightDropChance) {
            val nextIdx = (1..preferredHidden.requiredInsights).firstOrNull { idx ->
                !hero.unlockedNodeIds.contains("${preferredHidden.insightPrefix}$idx")
            }
            if (nextIdx != null) {
                grantedDungeon = preferredHidden
                grantedInsightNumber = nextIdx
                grantedInsightTag = "${preferredHidden.insightPrefix}$nextIdx"
            }
        }

        return BattleLootRollResult(
            bonusGold = bonusGold,
            itemLabels = items,
            droppedClassSkill = droppedClassSkill,
            droppedBeastSkill = droppedBeastSkill,
            empoweredCreatureName = targetCreature?.customName,
            empoweredCreatureId = targetCreature?.id,
            grantedInsightDungeon = grantedDungeon,
            grantedInsightNumber = grantedInsightNumber,
            grantedInsightTag = grantedInsightTag,
            extraPowerSpheres = extraPower,
            extraManaSpheres = extraMana,
            extraAbilitySpheres = extraAbility,
            extraKeySpheres = extraKey,
            extraElixirs = extraElixirs,
            weaponTierUp = weaponUp,
            charmTierUp = charmUp
        )
    }
}
