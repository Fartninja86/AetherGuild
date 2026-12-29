package com.example.model

enum class SphereNodeType(val label: String, val sphereCostLabel: String) {
    START("Origin Node", "Awakened"),
    STRENGTH("Strength +4", "1 Power Sphere"),
    MAGIC("Magic +4", "1 Mana Sphere"),
    VITALITY("Vitality +22 HP", "1 Power Sphere"),
    AGILITY("Agility +3", "1 Mana Sphere"),
    SKILL("Skill Node", "1 Ability Sphere"),
    PARAGON("Paragon Masterwork Skill", "2 Ability + 1 Power/Mana"),
    LOCK_LV1("Lv.1 Key Lock", "1 Key Sphere"),
    LOCK_LV2("Lv.2 Key Lock", "2 Key Spheres"),
    NEXUS("Grand Aether Core", "1 Ability + 1 Key Sphere")
}

data class SphereNode(
    val id: String,
    val title: String,
    val type: SphereNodeType,
    val branch: String,
    val x: Float, // Normalized -1f..1f canvas space
    val y: Float, // Normalized -1f..1f canvas space
    val hpBonus: Int = 0,
    val atkBonus: Int = 0,
    val magBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val unlockedAbility: String? = null,
    val abilityDescription: String? = null,
    val neighbors: List<String> = emptyList(),
    val requiredLevel: Int = 1,
    val prerequisiteNodeIds: List<String> = emptyList(),
    val minWeaponTier: Int = 1,
    val minCharmTier: Int = 1,
    val requiredProfession: ProfessionType? = null,
    val minProfessionLevel: Int = 1
)

data class SkillUpgradeOption(
    val id: String,
    val parentNodeId: String,
    val tier: Int, // 2, 3, or 4
    val title: String,
    val description: String,
    val requiredLevel: Int,
    val prerequisiteIds: List<String>,
    val minWeaponTier: Int = 1,
    val minCharmTier: Int = 1,
    val requiredProfession: ProfessionType? = null,
    val minProfessionLevel: Int = 1,
    val powerSphereCost: Int = 0,
    val manaSphereCost: Int = 0,
    val abilitySphereCost: Int = 1,
    val keySphereCost: Int = 0,
    val hpBonus: Int = 0,
    val atkBonus: Int = 0,
    val magBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val combatPowerMultiplierBonus: Float = 0.25f,
    val healsPercentOnCast: Float = 0f
)

data class ComputedHeroStats(
    val maxHp: Int,
    val atk: Int,
    val mag: Int,
    val def: Int,
    val spd: Int,
    val unlockedAbilities: List<String>,
    val highestSkillTitle: String,
    val skillPowerMultiplier: Float,
    val skillHealPercent: Float,
    val hasBeastResonanceBoost: Boolean,
    val beastAssistMultiplierBonus: Float = 0f,
    val beastAssistHealBonus: Float = 0f,
    val cooldownScale: Float = 1f,
    val lifestealOnHitPct: Float = 0f,
    val periodicRegenPct: Float = 0f,
    val dashShockwaveMultiplier: Float = 0f,
    val emberBurnDamageBonus: Int = 0
)

data class BaseTreeCompletionStatus(
    val unlockedNodes: Int,
    val totalNodes: Int,
    val unlockedUpgrades: Int,
    val totalUpgrades: Int,
    val isMaxLevel99: Boolean,
    val isTreeComplete: Boolean,
    val canAscend: Boolean
)

enum class AscensionClass(
    val id: String,
    val displayName: String,
    val pathTitle: String,
    val pathFocus: String,
    val description: String,
    val originNodeId: String,
    val apexAbility: String,
    val recommendedFrom: HeroClass,
    val bonusHp: Int,
    val bonusAtk: Int,
    val bonusMag: Int,
    val bonusDef: Int,
    val bonusSpd: Int,
    val bonusSkillPower: Float,
    val cooldownScale: Float = 1f,
    val lifestealPct: Float = 0f,
    val periodicRegenPct: Float = 0f,
    val dashShockwaveMult: Float = 0f,
    val beastAssistBonus: Float = 0f
) {
    ASTRAL_VALKYRIE(
        id = "astral_valkyrie",
        displayName = "Astral Valkyrie",
        pathTitle = "Path of Radiant Blade & Skyward Precision",
        pathFocus = "High-Crit Bursts, Lifesteal Strikes & Dash Shockwaves",
        description = "Transcends mortal bladework into starlit aerial fury. Evolves your Sphere Grid into a high-tempo Precision & Lifesteal constellation.",
        originNodeId = "asc_av_origin",
        apexAbility = "Celestial Severance",
        recommendedFrom = HeroClass.AETHERBLADE,
        bonusHp = 120,
        bonusAtk = 22,
        bonusMag = 10,
        bonusDef = 12,
        bonusSpd = 16,
        bonusSkillPower = 0.25f,
        lifestealPct = 0.08f,
        dashShockwaveMult = 0.35f
    ),
    ETERNAL_ARCHON(
        id = "eternal_archon",
        displayName = "Eternal Archon",
        pathTitle = "Path of Cosmic Weaving & Time Mastery",
        pathFocus = "Overwhelming Arcane Power, Faster Cooldowns & Siphon",
        description = "Commands woven starlight and fractured time. Evolves your Sphere Grid into a Cooldown Acceleration & Cosmic Magic constellation.",
        originNodeId = "asc_ea_origin",
        apexAbility = "Infinity Singularity",
        recommendedFrom = HeroClass.CHRONOMANCER,
        bonusHp = 100,
        bonusAtk = 10,
        bonusMag = 26,
        bonusDef = 10,
        bonusSpd = 14,
        bonusSkillPower = 0.28f,
        cooldownScale = 0.84f
    ),
    SYLVAN_SOVEREIGN(
        id = "sylvan_sovereign",
        displayName = "Sylvan Sovereign",
        pathTitle = "Path of Primal Beasts & Living Renewal",
        pathFocus = "Spirit Companion Dominance, Continuous Regen & Hybrid Force",
        description = "Unites hero and Aetherkin as twin monarchs of the wild. Evolves your Sphere Grid into a Beast Resonance & Living Renewal constellation.",
        originNodeId = "asc_ss_origin",
        apexAbility = "Worldtree Convergence",
        recommendedFrom = HeroClass.VERDANT_WARDEN,
        bonusHp = 150,
        bonusAtk = 16,
        bonusMag = 18,
        bonusDef = 14,
        bonusSpd = 12,
        bonusSkillPower = 0.22f,
        periodicRegenPct = 0.03f,
        beastAssistBonus = 0.40f
    ),
    CELESTIAL_ARTIFICER(
        id = "celestial_artificer",
        displayName = "Celestial Artificer",
        pathTitle = "Path of Mythic Forge & Unbreakable Bulwark",
        pathFocus = "Fortress Defense, Seismic Dash Shockwaves & Titan Strikes",
        description = "Reforges mortal armor into living star-iron. Evolves your Sphere Grid into an Indomitable Bulwark & Runic Shockwave constellation.",
        originNodeId = "asc_ca_origin",
        apexAbility = "Starforge Cataclysm",
        recommendedFrom = HeroClass.RUNESMITH,
        bonusHp = 180,
        bonusAtk = 20,
        bonusMag = 12,
        bonusDef = 24,
        bonusSpd = 8,
        bonusSkillPower = 0.24f,
        dashShockwaveMult = 0.45f
    );

    val token: String get() = "asc_cls_$id"

    fun isRecommendedFor(heroClass: HeroClass): Boolean = when (this) {
        ASTRAL_VALKYRIE -> when (heroClass) {
            HeroClass.AETHERBLADE, HeroClass.SHADOW_ASSASSIN, HeroClass.DRAGOON, HeroClass.SPELLBLADE -> true
            else -> false
        }
        ETERNAL_ARCHON -> when (heroClass) {
            HeroClass.CHRONOMANCER, HeroClass.PYROMANCER, HeroClass.FROSTWEAVER, HeroClass.SOUL_REAVER, HeroClass.SPELLGUNNER -> true
            else -> false
        }
        SYLVAN_SOVEREIGN -> when (heroClass) {
            HeroClass.VERDANT_WARDEN, HeroClass.STARFALL_ARCHER, HeroClass.BEAST_CALLER, HeroClass.ALCHEMIST_TACTICIAN -> true
            else -> false
        }
        CELESTIAL_ARTIFICER -> when (heroClass) {
            HeroClass.RUNESMITH, HeroClass.BERSERKER, HeroClass.AEGIS_PALADIN, HeroClass.IRON_BASTION -> true
            else -> false
        }
    }

    companion object {
        private val byId: Map<String, AscensionClass> = entries.associateBy { it.id }
        fun fromId(id: String?): AscensionClass? = if (id == null) null else byId[id]
    }
}

object SphereGridCatalog {
    val nodes: List<SphereNode> = listOf(
        // Central Nexus
        SphereNode(
            id = "nx_core",
            title = "Aether Nexus",
            type = SphereNodeType.NEXUS,
            branch = "Nexus",
            x = 0f, y = 0f,
            hpBonus = 30, atkBonus = 4, magBonus = 4, defBonus = 4, spdBonus = 3,
            unlockedAbility = "Aether Surge",
            abilityDescription = "Unleash a golden shockwave boosting ATK & MAG briefly.",
            neighbors = listOf("ab_lock", "ch_lock", "vw_lock", "rs_lock", "apex_alchemist", "apex_tamer", "apex_forgemaster", "apex_arcanum"),
            requiredLevel = 4
        ),

        // Paragon Masterwork Nodes (Late-Tier Quality linked to Equipment & Professions)
        SphereNode(
            id = "apex_forgemaster",
            title = "Masterwork Forge Edge",
            type = SphereNodeType.PARAGON,
            branch = "Paragon",
            x = -0.52f, y = 0f,
            hpBonus = 30, atkBonus = 14,
            unlockedAbility = "Celestial Forge Cleave",
            abilityDescription = "Late-tier masterwork strike channeling tempered guild steel (1.95x power).",
            neighbors = listOf("vw_bridge_lock", "ab_skill_1", "vw_skill_1", "nx_core"),
            requiredLevel = 5,
            prerequisiteNodeIds = listOf("ab_skill_1"),
            minWeaponTier = 4,
            requiredProfession = ProfessionType.BLACKSMITHING,
            minProfessionLevel = 3
        ),
        SphereNode(
            id = "apex_arcanum",
            title = "Grand Arcanum Prism",
            type = SphereNodeType.PARAGON,
            branch = "Paragon",
            x = 0.52f, y = 0f,
            magBonus = 14, defBonus = 8,
            unlockedAbility = "Astral Cataclysm",
            abilityDescription = "High-tier inscribed prism detonation piercing rival defenses (1.95x power).",
            neighbors = listOf("ch_bridge_lock", "ch_skill_1", "rs_skill_1", "nx_core"),
            requiredLevel = 5,
            prerequisiteNodeIds = listOf("ch_skill_1"),
            minCharmTier = 4,
            requiredProfession = ProfessionType.RUNE_INSCRIPTION,
            minProfessionLevel = 3
        ),
        SphereNode(
            id = "apex_alchemist",
            title = "Alchemical Ascension",
            type = SphereNodeType.PARAGON,
            branch = "Paragon",
            x = 0f, y = -0.46f,
            hpBonus = 42, magBonus = 6, spdBonus = 6,
            unlockedAbility = "Transmutation Surge",
            abilityDescription = "Late-tier elixir mastery blasting foes while restoring 30% HP.",
            neighbors = listOf("ab_bridge_lock", "ab_agi_1", "ch_agi_1", "nx_core"),
            requiredLevel = 4,
            prerequisiteNodeIds = listOf("ch_agi_1"),
            requiredProfession = ProfessionType.ALCHEMY,
            minProfessionLevel = 3
        ),
        SphereNode(
            id = "apex_tamer",
            title = "Sovereign Beast Pact",
            type = SphereNodeType.PARAGON,
            branch = "Paragon",
            x = 0f, y = 0.46f,
            atkBonus = 9, defBonus = 9, spdBonus = 6,
            unlockedAbility = "Primal Resonance",
            abilityDescription = "Late-tier bond mastery empowering Companion Assists by +40%.",
            neighbors = listOf("vw_bridge_south", "vw_agi_1", "rs_str_1", "nx_core"),
            requiredLevel = 4,
            prerequisiteNodeIds = listOf("vw_skill_1"),
            requiredProfession = ProfessionType.BEAST_TAMING,
            minProfessionLevel = 3
        ),

        // Top-Left: Aetherblade Quadrant
        SphereNode(
            id = "ab_start",
            title = "Vanguard Origin",
            type = SphereNodeType.START,
            branch = "Aetherblade",
            x = -0.78f, y = -0.68f,
            unlockedAbility = "Aether Cleave",
            abilityDescription = "Wide sweeping blade arc dealing 1.7x ATK.",
            neighbors = listOf("ab_str_1", "ab_vit_1")
        ),
        SphereNode(
            id = "ab_str_1",
            title = "Edge Temper",
            type = SphereNodeType.STRENGTH,
            branch = "Aetherblade",
            x = -0.58f, y = -0.78f,
            atkBonus = 4,
            neighbors = listOf("ab_start", "ab_agi_1", "ab_skill_1")
        ),
        SphereNode(
            id = "ab_vit_1",
            title = "Iron Stance",
            type = SphereNodeType.VITALITY,
            branch = "Aetherblade",
            x = -0.80f, y = -0.44f,
            hpBonus = 22, defBonus = 2,
            neighbors = listOf("ab_start", "ab_skill_1", "vw_bridge_lock")
        ),
        SphereNode(
            id = "ab_agi_1",
            title = "Flash Step",
            type = SphereNodeType.AGILITY,
            branch = "Aetherblade",
            x = -0.34f, y = -0.78f,
            spdBonus = 3,
            neighbors = listOf("ab_str_1", "ab_bridge_lock", "apex_alchemist")
        ),
        SphereNode(
            id = "ab_skill_1",
            title = "Guard Breaker",
            type = SphereNodeType.SKILL,
            branch = "Aetherblade",
            x = -0.54f, y = -0.48f,
            atkBonus = 2,
            unlockedAbility = "Guard Breaker",
            abilityDescription = "Piercing lunge that shatters enemy armor (+50% crit).",
            neighbors = listOf("ab_str_1", "ab_vit_1", "ab_str_2", "apex_forgemaster"),
            requiredLevel = 2
        ),
        SphereNode(
            id = "ab_str_2",
            title = "Lionheart Might",
            type = SphereNodeType.STRENGTH,
            branch = "Aetherblade",
            x = -0.32f, y = -0.32f,
            atkBonus = 5,
            neighbors = listOf("ab_skill_1", "ab_lock")
        ),
        SphereNode(
            id = "ab_lock",
            title = "Vanguard Seal",
            type = SphereNodeType.LOCK_LV1,
            branch = "Aetherblade",
            x = -0.18f, y = -0.18f,
            defBonus = 2,
            neighbors = listOf("ab_str_2", "nx_core"),
            requiredLevel = 3
        ),
        SphereNode(
            id = "ab_bridge_lock",
            title = "North Gate Lock",
            type = SphereNodeType.LOCK_LV1,
            branch = "Crossroads",
            x = 0f, y = -0.78f,
            spdBonus = 2,
            neighbors = listOf("ab_agi_1", "ch_agi_1", "apex_alchemist"),
            requiredLevel = 3
        ),

        // Top-Right: Chronomancer Quadrant
        SphereNode(
            id = "ch_start",
            title = "Starlight Origin",
            type = SphereNodeType.START,
            branch = "Chronomancer",
            x = 0.78f, y = -0.68f,
            unlockedAbility = "Temporal Nova",
            abilityDescription = "Detonate an astral ring dealing 1.8x MAG damage.",
            neighbors = listOf("ch_mag_1", "ch_agi_1")
        ),
        SphereNode(
            id = "ch_agi_1",
            title = "Quicksilver",
            type = SphereNodeType.AGILITY,
            branch = "Chronomancer",
            x = 0.34f, y = -0.78f,
            spdBonus = 3,
            neighbors = listOf("ch_start", "ab_bridge_lock", "ch_skill_1", "apex_alchemist")
        ),
        SphereNode(
            id = "ch_mag_1",
            title = "Astral Focus",
            type = SphereNodeType.MAGIC,
            branch = "Chronomancer",
            x = 0.80f, y = -0.44f,
            magBonus = 4,
            neighbors = listOf("ch_start", "ch_skill_1", "ch_bridge_lock")
        ),
        SphereNode(
            id = "ch_skill_1",
            title = "Chrono Shift",
            type = SphereNodeType.SKILL,
            branch = "Chronomancer",
            x = 0.54f, y = -0.48f,
            magBonus = 2,
            unlockedAbility = "Chrono Shift",
            abilityDescription = "Instant blink blast that slows foes and heals 12% HP.",
            neighbors = listOf("ch_agi_1", "ch_mag_1", "ch_mag_2", "apex_arcanum"),
            requiredLevel = 2
        ),
        SphereNode(
            id = "ch_mag_2",
            title = "Celestial Conduit",
            type = SphereNodeType.MAGIC,
            branch = "Chronomancer",
            x = 0.32f, y = -0.32f,
            magBonus = 5,
            neighbors = listOf("ch_skill_1", "ch_lock")
        ),
        SphereNode(
            id = "ch_lock",
            title = "Astral Seal",
            type = SphereNodeType.LOCK_LV1,
            branch = "Chronomancer",
            x = 0.18f, y = -0.18f,
            magBonus = 2,
            neighbors = listOf("ch_mag_2", "nx_core"),
            requiredLevel = 3
        ),
        SphereNode(
            id = "ch_bridge_lock",
            title = "East Gate Lock",
            type = SphereNodeType.LOCK_LV2,
            branch = "Crossroads",
            x = 0.82f, y = 0f,
            magBonus = 3, atkBonus = 3,
            neighbors = listOf("ch_mag_1", "rs_vit_1", "apex_arcanum"),
            requiredLevel = 3
        ),

        // Bottom-Left: Verdant Warden Quadrant
        SphereNode(
            id = "vw_start",
            title = "Sanctuary Origin",
            type = SphereNodeType.START,
            branch = "Verdant Warden",
            x = -0.78f, y = 0.68f,
            unlockedAbility = "Briar Storm",
            abilityDescription = "Whirling gale of thorns dealing 1.5x ATK+MAG.",
            neighbors = listOf("vw_vit_1", "vw_agi_1")
        ),
        SphereNode(
            id = "vw_bridge_lock",
            title = "West Gate Lock",
            type = SphereNodeType.LOCK_LV1,
            branch = "Crossroads",
            x = -0.82f, y = 0f,
            hpBonus = 20,
            neighbors = listOf("ab_vit_1", "vw_vit_1", "apex_forgemaster"),
            requiredLevel = 3
        ),
        SphereNode(
            id = "vw_vit_1",
            title = "Barkskin Pulse",
            type = SphereNodeType.VITALITY,
            branch = "Verdant Warden",
            x = -0.80f, y = 0.44f,
            hpBonus = 24, defBonus = 2,
            neighbors = listOf("vw_start", "vw_bridge_lock", "vw_skill_1")
        ),
        SphereNode(
            id = "vw_agi_1",
            title = "Windstrider",
            type = SphereNodeType.AGILITY,
            branch = "Verdant Warden",
            x = -0.36f, y = 0.78f,
            spdBonus = 4,
            neighbors = listOf("vw_start", "vw_skill_1", "vw_bridge_south", "apex_tamer")
        ),
        SphereNode(
            id = "vw_skill_1",
            title = "Mending Bloom",
            type = SphereNodeType.SKILL,
            branch = "Verdant Warden",
            x = -0.54f, y = 0.48f,
            magBonus = 2,
            unlockedAbility = "Mending Bloom",
            abilityDescription = "Restore 28% HP and empower your companion strike.",
            neighbors = listOf("vw_vit_1", "vw_agi_1", "vw_mag_1", "apex_forgemaster"),
            requiredLevel = 2
        ),
        SphereNode(
            id = "vw_mag_1",
            title = "Spirit Resonance",
            type = SphereNodeType.MAGIC,
            branch = "Verdant Warden",
            x = -0.32f, y = 0.32f,
            magBonus = 4, spdBonus = 2,
            neighbors = listOf("vw_skill_1", "vw_lock")
        ),
        SphereNode(
            id = "vw_lock",
            title = "Verdant Seal",
            type = SphereNodeType.LOCK_LV1,
            branch = "Verdant Warden",
            x = -0.18f, y = 0.18f,
            hpBonus = 15,
            neighbors = listOf("vw_mag_1", "nx_core"),
            requiredLevel = 3
        ),
        SphereNode(
            id = "vw_bridge_south",
            title = "South Gate Lock",
            type = SphereNodeType.LOCK_LV2,
            branch = "Crossroads",
            x = 0f, y = 0.78f,
            defBonus = 4,
            neighbors = listOf("vw_agi_1", "rs_str_1", "apex_tamer"),
            requiredLevel = 3
        ),

        // Bottom-Right: Runesmith Quadrant
        SphereNode(
            id = "rs_start",
            title = "Forge Origin",
            type = SphereNodeType.START,
            branch = "Runesmith",
            x = 0.78f, y = 0.68f,
            unlockedAbility = "Overdrive Anvil",
            abilityDescription = "Seismic slam dealing 1.8x ATK and stunning foes.",
            neighbors = listOf("rs_vit_1", "rs_str_1")
        ),
        SphereNode(
            id = "rs_vit_1",
            title = "Obsidian Plating",
            type = SphereNodeType.VITALITY,
            branch = "Runesmith",
            x = 0.80f, y = 0.44f,
            hpBonus = 26, defBonus = 3,
            neighbors = listOf("rs_start", "ch_bridge_lock", "rs_skill_1")
        ),
        SphereNode(
            id = "rs_str_1",
            title = "Runic Hammer",
            type = SphereNodeType.STRENGTH,
            branch = "Runesmith",
            x = 0.36f, y = 0.78f,
            atkBonus = 4,
            neighbors = listOf("rs_start", "vw_bridge_south", "rs_skill_1", "apex_tamer")
        ),
        SphereNode(
            id = "rs_skill_1",
            title = "Aegis Bastion",
            type = SphereNodeType.SKILL,
            branch = "Runesmith",
            x = 0.54f, y = 0.48f,
            defBonus = 3,
            unlockedAbility = "Aegis Bastion",
            abilityDescription = "Project a runic barrier absorbing damage & countering.",
            neighbors = listOf("rs_vit_1", "rs_str_1", "rs_str_2", "apex_arcanum"),
            requiredLevel = 2
        ),
        SphereNode(
            id = "rs_str_2",
            title = "Titan Core",
            type = SphereNodeType.STRENGTH,
            branch = "Runesmith",
            x = 0.32f, y = 0.32f,
            atkBonus = 5, hpBonus = 15,
            neighbors = listOf("rs_skill_1", "rs_lock")
        ),
        SphereNode(
            id = "rs_lock",
            title = "Forge Seal",
            type = SphereNodeType.LOCK_LV1,
            branch = "Runesmith",
            x = 0.18f, y = 0.18f,
            defBonus = 3,
            neighbors = listOf("rs_str_2", "nx_core"),
            requiredLevel = 3
        )
    )

    val skillUpgrades: List<SkillUpgradeOption> = listOf(
        // Origin Tier II Branch Choices
        SkillUpgradeOption(
            id = "upg_cleave_crimson",
            parentNodeId = "ab_start",
            tier = 2,
            title = "Crimson Crescent (Tier II)",
            description = "+6 ATK, +18 HP. Sharpens Aether Cleave (+0.30x combat power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("ab_start"),
            minWeaponTier = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 18,
            atkBonus = 6,
            combatPowerMultiplierBonus = 0.30f
        ),
        SkillUpgradeOption(
            id = "upg_cleave_tempest",
            parentNodeId = "ab_start",
            tier = 2,
            title = "Gale Vanguard (Tier II)",
            description = "+4 ATK, +4 SPD. Swift blade flurry (+0.22x combat power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("ab_start"),
            manaSphereCost = 1,
            abilitySphereCost = 1,
            atkBonus = 4,
            spdBonus = 4,
            combatPowerMultiplierBonus = 0.22f
        ),
        SkillUpgradeOption(
            id = "upg_nova_void",
            parentNodeId = "ch_start",
            tier = 2,
            title = "Void Collapse (Tier II)",
            description = "+6 MAG, +15 HP. Amplifies Temporal Nova (+0.30x combat power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("ch_start"),
            minCharmTier = 2,
            manaSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 15,
            magBonus = 6,
            combatPowerMultiplierBonus = 0.30f
        ),
        SkillUpgradeOption(
            id = "upg_nova_echo",
            parentNodeId = "ch_start",
            tier = 2,
            title = "Chrono Echo (Tier II)",
            description = "+4 MAG, +4 SPD. Quickens arcane cadence (+0.22x power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("ch_start"),
            manaSphereCost = 1,
            abilitySphereCost = 1,
            magBonus = 4,
            spdBonus = 4,
            combatPowerMultiplierBonus = 0.22f
        ),
        SkillUpgradeOption(
            id = "upg_briar_razor",
            parentNodeId = "vw_start",
            tier = 2,
            title = "Razor Gale (Tier II)",
            description = "+5 ATK, +5 MAG. Piercing thorn storm (+0.28x power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("vw_start"),
            minWeaponTier = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            atkBonus = 5,
            magBonus = 5,
            combatPowerMultiplierBonus = 0.28f
        ),
        SkillUpgradeOption(
            id = "upg_briar_bloom",
            parentNodeId = "vw_start",
            tier = 2,
            title = "Grove Whisper (Tier II)",
            description = "+4 MAG, +22 HP. Restores 12% HP when unleashing skills.",
            requiredLevel = 2,
            prerequisiteIds = listOf("vw_start"),
            manaSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 22,
            magBonus = 4,
            combatPowerMultiplierBonus = 0.18f,
            healsPercentOnCast = 0.12f
        ),
        SkillUpgradeOption(
            id = "upg_anvil_seismic",
            parentNodeId = "rs_start",
            tier = 2,
            title = "Seismic Shatter (Tier II)",
            description = "+6 ATK, +4 DEF. Heavy forge impact (+0.28x power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("rs_start"),
            requiredProfession = ProfessionType.BLACKSMITHING,
            minProfessionLevel = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            atkBonus = 6,
            defBonus = 4,
            combatPowerMultiplierBonus = 0.28f
        ),
        SkillUpgradeOption(
            id = "upg_anvil_bulwark",
            parentNodeId = "rs_start",
            tier = 2,
            title = "Hearthplate Guard (Tier II)",
            description = "+6 DEF, +24 HP. Reinforced anvil ward (+0.20x power).",
            requiredLevel = 2,
            prerequisiteIds = listOf("rs_start"),
            minCharmTier = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 24,
            defBonus = 6,
            combatPowerMultiplierBonus = 0.20f
        ),

        // Tier III High-Tier Class Skill Evolutions
        SkillUpgradeOption(
            id = "upg_breaker_titan",
            parentNodeId = "ab_skill_1",
            tier = 3,
            title = "Titan Sundering (Tier III)",
            description = "+10 ATK, +28 HP. Late-tier armor break (+0.45x skill power).",
            requiredLevel = 4,
            prerequisiteIds = listOf("ab_skill_1", "ab_str_2"),
            minWeaponTier = 3,
            requiredProfession = ProfessionType.BLACKSMITHING,
            minProfessionLevel = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 28,
            atkBonus = 10,
            combatPowerMultiplierBonus = 0.45f
        ),
        SkillUpgradeOption(
            id = "upg_breaker_solar",
            parentNodeId = "ab_skill_1",
            tier = 3,
            title = "Solar Duelist (Tier III)",
            description = "+6 ATK, +6 DEF, +30 HP. Heals 18% HP on combat skill cast.",
            requiredLevel = 4,
            prerequisiteIds = listOf("ab_skill_1", "ab_vit_1"),
            minCharmTier = 3,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 30,
            atkBonus = 6,
            defBonus = 6,
            combatPowerMultiplierBonus = 0.30f,
            healsPercentOnCast = 0.18f
        ),
        SkillUpgradeOption(
            id = "upg_shift_singularity",
            parentNodeId = "ch_skill_1",
            tier = 3,
            title = "Singularity Rift (Tier III)",
            description = "+11 MAG, +4 SPD. Astral detonation (+0.45x skill power).",
            requiredLevel = 4,
            prerequisiteIds = listOf("ch_skill_1", "ch_mag_2"),
            minCharmTier = 3,
            requiredProfession = ProfessionType.RUNE_INSCRIPTION,
            minProfessionLevel = 2,
            manaSphereCost = 1,
            abilitySphereCost = 1,
            magBonus = 11,
            spdBonus = 4,
            combatPowerMultiplierBonus = 0.45f
        ),
        SkillUpgradeOption(
            id = "upg_shift_alkahest",
            parentNodeId = "ch_skill_1",
            tier = 3,
            title = "Temporal Alkahest (Tier III)",
            description = "+7 MAG, +32 HP. Distills time to restore 26% HP on skill cast.",
            requiredLevel = 4,
            prerequisiteIds = listOf("ch_skill_1"),
            requiredProfession = ProfessionType.ALCHEMY,
            minProfessionLevel = 2,
            manaSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 32,
            magBonus = 7,
            combatPowerMultiplierBonus = 0.30f,
            healsPercentOnCast = 0.26f
        ),
        SkillUpgradeOption(
            id = "upg_mending_sanctuary",
            parentNodeId = "vw_skill_1",
            tier = 3,
            title = "Eternal Sanctuary (Tier III)",
            description = "+8 MAG, +6 DEF, +36 HP. Restores 34% HP per skill burst.",
            requiredLevel = 4,
            prerequisiteIds = listOf("vw_skill_1"),
            requiredProfession = ProfessionType.BEAST_TAMING,
            minProfessionLevel = 2,
            manaSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 36,
            magBonus = 8,
            defBonus = 6,
            combatPowerMultiplierBonus = 0.28f,
            healsPercentOnCast = 0.34f
        ),
        SkillUpgradeOption(
            id = "upg_mending_tempest",
            parentNodeId = "vw_skill_1",
            tier = 3,
            title = "Verdant Stormcall (Tier III)",
            description = "+8 ATK, +8 MAG, +5 SPD. Twin storm strikes (+0.42x power).",
            requiredLevel = 4,
            prerequisiteIds = listOf("vw_skill_1", "vw_agi_1"),
            minWeaponTier = 3,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            atkBonus = 8,
            magBonus = 8,
            spdBonus = 5,
            combatPowerMultiplierBonus = 0.42f
        ),
        SkillUpgradeOption(
            id = "upg_bastion_citadel",
            parentNodeId = "rs_skill_1",
            tier = 3,
            title = "Obsidian Citadel (Tier III)",
            description = "+10 DEF, +45 HP, +5 ATK. Unbreakable guard + 24% HP heal.",
            requiredLevel = 4,
            prerequisiteIds = listOf("rs_skill_1", "rs_vit_1"),
            minCharmTier = 3,
            requiredProfession = ProfessionType.RUNE_INSCRIPTION,
            minProfessionLevel = 2,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            hpBonus = 45,
            atkBonus = 5,
            defBonus = 10,
            combatPowerMultiplierBonus = 0.28f,
            healsPercentOnCast = 0.24f
        ),
        SkillUpgradeOption(
            id = "upg_bastion_forgemaster",
            parentNodeId = "rs_skill_1",
            tier = 3,
            title = "Crucible Overdrive (Tier III)",
            description = "+11 ATK, +5 DEF. Masterwork anvil shockwave (+0.45x power).",
            requiredLevel = 4,
            prerequisiteIds = listOf("rs_skill_1", "rs_str_2"),
            minWeaponTier = 3,
            requiredProfession = ProfessionType.BLACKSMITHING,
            minProfessionLevel = 3,
            powerSphereCost = 1,
            abilitySphereCost = 1,
            atkBonus = 11,
            defBonus = 5,
            combatPowerMultiplierBonus = 0.45f
        ),

        // Tier IV Late-Game Sovereign Nexus Evolutions
        SkillUpgradeOption(
            id = "upg_nexus_sovereign_blade",
            parentNodeId = "nx_core",
            tier = 4,
            title = "Sovereign Aetherfall (Tier IV)",
            description = "+18 ATK, +12 MAG, +60 HP, +8 DEF. Ultimate late-tier physical mastery (+0.75x power).",
            requiredLevel = 6,
            prerequisiteIds = listOf("nx_core", "apex_forgemaster"),
            minWeaponTier = 5,
            minCharmTier = 4,
            powerSphereCost = 2,
            abilitySphereCost = 2,
            keySphereCost = 1,
            hpBonus = 60,
            atkBonus = 18,
            magBonus = 12,
            defBonus = 8,
            combatPowerMultiplierBonus = 0.75f
        ),
        SkillUpgradeOption(
            id = "upg_nexus_omni_catalyst",
            parentNodeId = "nx_core",
            tier = 4,
            title = "Astral Omni-Catalyst (Tier IV)",
            description = "+18 MAG, +12 ATK, +50 HP, +10 SPD. Ultimate late-tier arcane mastery (+0.75x power & 25% heal).",
            requiredLevel = 6,
            prerequisiteIds = listOf("nx_core", "apex_arcanum"),
            minWeaponTier = 4,
            minCharmTier = 5,
            manaSphereCost = 2,
            abilitySphereCost = 2,
            keySphereCost = 1,
            hpBonus = 50,
            atkBonus = 12,
            magBonus = 18,
            spdBonus = 10,
            combatPowerMultiplierBonus = 0.75f,
            healsPercentOnCast = 0.25f
        )
    )

    val evolvedNodes: List<SphereNode> = listOf(
        // 1. Astral Valkyrie Evolved Skill Tree
        SphereNode("asc_av_origin", "Valkyrie Dawn", SphereNodeType.START, "Astral Valkyrie", 0f, 0.72f, hpBonus = 30, atkBonus = 8, spdBonus = 4, unlockedAbility = "Skyward Lunge", abilityDescription = "Ascended dash-slash dealing 2.1x ATK + 8% lifesteal.", neighbors = listOf("asc_av_str_1", "asc_av_agi_1"), requiredLevel = 99),
        SphereNode("asc_av_str_1", "Starsteel Edge", SphereNodeType.STRENGTH, "Astral Valkyrie", -0.45f, 0.45f, atkBonus = 10, neighbors = listOf("asc_av_origin", "asc_av_skill_1", "asc_av_crit"), requiredLevel = 99),
        SphereNode("asc_av_agi_1", "Zephyr Wing", SphereNodeType.AGILITY, "Astral Valkyrie", 0.45f, 0.45f, spdBonus = 8, atkBonus = 4, neighbors = listOf("asc_av_origin", "asc_av_skill_1", "asc_av_vit"), requiredLevel = 99),
        SphereNode("asc_av_skill_1", "Radiant Flurry", SphereNodeType.SKILL, "Astral Valkyrie", 0f, 0.28f, atkBonus = 8, spdBonus = 6, unlockedAbility = "Radiant Flurry", abilityDescription = "Five-fold starlight blade combo healing 14% HP on strike.", neighbors = listOf("asc_av_str_1", "asc_av_agi_1", "asc_av_lock"), requiredLevel = 99),
        SphereNode("asc_av_crit", "Comet Fang", SphereNodeType.STRENGTH, "Astral Valkyrie", -0.62f, -0.02f, atkBonus = 12, magBonus = 6, neighbors = listOf("asc_av_str_1", "asc_av_paragon"), requiredLevel = 99),
        SphereNode("asc_av_vit", "Skyward Aegis", SphereNodeType.VITALITY, "Astral Valkyrie", 0.62f, -0.02f, hpBonus = 55, defBonus = 8, neighbors = listOf("asc_av_agi_1", "asc_av_paragon"), requiredLevel = 99),
        SphereNode("asc_av_lock", "Celestial Gate", SphereNodeType.LOCK_LV2, "Astral Valkyrie", 0f, -0.08f, atkBonus = 6, spdBonus = 4, neighbors = listOf("asc_av_skill_1", "asc_av_paragon", "asc_av_apex"), requiredLevel = 99),
        SphereNode("asc_av_paragon", "Valkyrie Crest", SphereNodeType.PARAGON, "Astral Valkyrie", 0f, -0.42f, hpBonus = 45, atkBonus = 16, spdBonus = 8, unlockedAbility = "Seraphic Dive", abilityDescription = "High-altitude astral dive dealing 2.3x ATK & shockwave.", neighbors = listOf("asc_av_crit", "asc_av_vit", "asc_av_lock", "asc_av_apex"), requiredLevel = 99),
        SphereNode("asc_av_apex", "Apex: Severance", SphereNodeType.NEXUS, "Astral Valkyrie", 0f, -0.76f, hpBonus = 70, atkBonus = 22, magBonus = 12, spdBonus = 10, unlockedAbility = "Celestial Severance", abilityDescription = "Ultimate Ascended Valkyrie burst (2.5x ATK+MAG + 15% Lifesteal).", neighbors = listOf("asc_av_lock", "asc_av_paragon"), requiredLevel = 99),

        // 2. Eternal Archon Evolved Skill Tree
        SphereNode("asc_ea_origin", "Archon Awakening", SphereNodeType.START, "Eternal Archon", 0f, 0.72f, hpBonus = 25, magBonus = 10, spdBonus = 4, unlockedAbility = "Chrono Prism", abilityDescription = "Refracted starlight beam dealing 2.1x MAG & reducing cooldowns.", neighbors = listOf("asc_ea_mag_1", "asc_ea_agi_1"), requiredLevel = 99),
        SphereNode("asc_ea_mag_1", "Astral Wellspring", SphereNodeType.MAGIC, "Eternal Archon", -0.45f, 0.45f, magBonus = 12, neighbors = listOf("asc_ea_origin", "asc_ea_skill_1", "asc_ea_pulse"), requiredLevel = 99),
        SphereNode("asc_ea_agi_1", "Haste Continuum", SphereNodeType.AGILITY, "Eternal Archon", 0.45f, 0.45f, spdBonus = 9, magBonus = 4, neighbors = listOf("asc_ea_origin", "asc_ea_skill_1", "asc_ea_ward"), requiredLevel = 99),
        SphereNode("asc_ea_skill_1", "Starfall Cascade", SphereNodeType.SKILL, "Eternal Archon", 0f, 0.28f, magBonus = 10, spdBonus = 5, unlockedAbility = "Starfall Cascade", abilityDescription = "Rain cosmic bolts restoring 22% HP while shattering guard.", neighbors = listOf("asc_ea_mag_1", "asc_ea_agi_1", "asc_ea_lock"), requiredLevel = 99),
        SphereNode("asc_ea_pulse", "Void Resonance", SphereNodeType.MAGIC, "Eternal Archon", -0.62f, -0.02f, magBonus = 14, atkBonus = 5, neighbors = listOf("asc_ea_mag_1", "asc_ea_paragon"), requiredLevel = 99),
        SphereNode("asc_ea_ward", "Timeless Ward", SphereNodeType.VITALITY, "Eternal Archon", 0.62f, -0.02f, hpBonus = 50, defBonus = 9, neighbors = listOf("asc_ea_agi_1", "asc_ea_paragon"), requiredLevel = 99),
        SphereNode("asc_ea_lock", "Infinity Seal", SphereNodeType.LOCK_LV2, "Eternal Archon", 0f, -0.08f, magBonus = 8, spdBonus = 4, neighbors = listOf("asc_ea_skill_1", "asc_ea_paragon", "asc_ea_apex"), requiredLevel = 99),
        SphereNode("asc_ea_paragon", "Archon Crown", SphereNodeType.PARAGON, "Eternal Archon", 0f, -0.42f, hpBonus = 40, magBonus = 18, spdBonus = 8, unlockedAbility = "Astral Overclock", abilityDescription = "Surges arcane tempo (+2.35x MAG + rapid skill cadence).", neighbors = listOf("asc_ea_pulse", "asc_ea_ward", "asc_ea_lock", "asc_ea_apex"), requiredLevel = 99),
        SphereNode("asc_ea_apex", "Apex: Singularity", SphereNodeType.NEXUS, "Eternal Archon", 0f, -0.76f, hpBonus = 60, magBonus = 26, defBonus = 10, spdBonus = 10, unlockedAbility = "Infinity Singularity", abilityDescription = "Ultimate Ascended Archon cataclysm (2.6x MAG + 28% HP recovery).", neighbors = listOf("asc_ea_lock", "asc_ea_paragon"), requiredLevel = 99),

        // 3. Sylvan Sovereign Evolved Skill Tree
        SphereNode("asc_ss_origin", "Sovereign Bloom", SphereNodeType.START, "Sylvan Sovereign", 0f, 0.72f, hpBonus = 40, atkBonus = 6, magBonus = 6, unlockedAbility = "Verdant Crown", abilityDescription = "Living pulse restoring 18% HP and rallying your companion.", neighbors = listOf("asc_ss_vit_1", "asc_ss_mag_1"), requiredLevel = 99),
        SphereNode("asc_ss_vit_1", "Ancient Heartwood", SphereNodeType.VITALITY, "Sylvan Sovereign", -0.45f, 0.45f, hpBonus = 65, defBonus = 6, neighbors = listOf("asc_ss_origin", "asc_ss_skill_1", "asc_ss_fang"), requiredLevel = 99),
        SphereNode("asc_ss_mag_1", "Spirit Tide", SphereNodeType.MAGIC, "Sylvan Sovereign", 0.45f, 0.45f, magBonus = 10, spdBonus = 5, neighbors = listOf("asc_ss_origin", "asc_ss_skill_1", "asc_ss_gale"), requiredLevel = 99),
        SphereNode("asc_ss_skill_1", "Primal Chorus", SphereNodeType.SKILL, "Sylvan Sovereign", 0f, 0.28f, atkBonus = 8, magBonus = 8, unlockedAbility = "Primal Chorus", abilityDescription = "Twin hero-and-beast tempest boosting Companion Assist power.", neighbors = listOf("asc_ss_vit_1", "asc_ss_mag_1", "asc_ss_lock"), requiredLevel = 99),
        SphereNode("asc_ss_fang", "Apex Pack Bond", SphereNodeType.STRENGTH, "Sylvan Sovereign", -0.62f, -0.02f, atkBonus = 12, hpBonus = 30, neighbors = listOf("asc_ss_vit_1", "asc_ss_paragon"), requiredLevel = 99),
        SphereNode("asc_ss_gale", "Sanctuary Gale", SphereNodeType.AGILITY, "Sylvan Sovereign", 0.62f, -0.02f, spdBonus = 9, magBonus = 7, neighbors = listOf("asc_ss_mag_1", "asc_ss_paragon"), requiredLevel = 99),
        SphereNode("asc_ss_lock", "Worldroot Seal", SphereNodeType.LOCK_LV2, "Sylvan Sovereign", 0f, -0.08f, hpBonus = 40, defBonus = 6, neighbors = listOf("asc_ss_skill_1", "asc_ss_paragon", "asc_ss_apex"), requiredLevel = 99),
        SphereNode("asc_ss_paragon", "Grove Monarch", SphereNodeType.PARAGON, "Sylvan Sovereign", 0f, -0.42f, hpBonus = 70, atkBonus = 12, magBonus = 12, unlockedAbility = "Mythic Beast Surge", abilityDescription = "Commands sovereign Aetherkin harmony (+35% HP heal & burst).", neighbors = listOf("asc_ss_fang", "asc_ss_gale", "asc_ss_lock", "asc_ss_apex"), requiredLevel = 99),
        SphereNode("asc_ss_apex", "Apex: Worldtree", SphereNodeType.NEXUS, "Sylvan Sovereign", 0f, -0.76f, hpBonus = 95, atkBonus = 16, magBonus = 18, defBonus = 12, unlockedAbility = "Worldtree Convergence", abilityDescription = "Ultimate Sovereign convergence (2.4x ATK+MAG + +65% Companion Surge).", neighbors = listOf("asc_ss_lock", "asc_ss_paragon"), requiredLevel = 99),

        // 4. Celestial Artificer Evolved Skill Tree
        SphereNode("asc_ca_origin", "Starforge Ignition", SphereNodeType.START, "Celestial Artificer", 0f, 0.72f, hpBonus = 45, atkBonus = 7, defBonus = 8, unlockedAbility = "Mythic Bastion", abilityDescription = "Ignites astral armor & unleashes a shockwave counter.", neighbors = listOf("asc_ca_str_1", "asc_ca_vit_1"), requiredLevel = 99),
        SphereNode("asc_ca_str_1", "Titan Anvil", SphereNodeType.STRENGTH, "Celestial Artificer", -0.45f, 0.45f, atkBonus = 12, neighbors = listOf("asc_ca_origin", "asc_ca_skill_1", "asc_ca_rune"), requiredLevel = 99),
        SphereNode("asc_ca_vit_1", "Astral Bulwark", SphereNodeType.VITALITY, "Celestial Artificer", 0.45f, 0.45f, hpBonus = 70, defBonus = 10, neighbors = listOf("asc_ca_origin", "asc_ca_skill_1", "asc_ca_core"), requiredLevel = 99),
        SphereNode("asc_ca_skill_1", "Runic Overdrive", SphereNodeType.SKILL, "Celestial Artificer", 0f, 0.28f, atkBonus = 8, defBonus = 8, unlockedAbility = "Runic Overdrive", abilityDescription = "Explosive hammer ring dealing 2.1x ATK & restoring 20% HP.", neighbors = listOf("asc_ca_str_1", "asc_ca_vit_1", "asc_ca_lock"), requiredLevel = 99),
        SphereNode("asc_ca_rune", "Solar Hammer", SphereNodeType.STRENGTH, "Celestial Artificer", -0.62f, -0.02f, atkBonus = 14, magBonus = 6, neighbors = listOf("asc_ca_str_1", "asc_ca_paragon"), requiredLevel = 99),
        SphereNode("asc_ca_core", "Star-Iron Plate", SphereNodeType.VITALITY, "Celestial Artificer", 0.62f, -0.02f, hpBonus = 80, defBonus = 12, neighbors = listOf("asc_ca_vit_1", "asc_ca_paragon"), requiredLevel = 99),
        SphereNode("asc_ca_lock", "Crucible Seal", SphereNodeType.LOCK_LV2, "Celestial Artificer", 0f, -0.08f, defBonus = 10, atkBonus = 6, neighbors = listOf("asc_ca_skill_1", "asc_ca_paragon", "asc_ca_apex"), requiredLevel = 99),
        SphereNode("asc_ca_paragon", "Grand Forgewarden", SphereNodeType.PARAGON, "Celestial Artificer", 0f, -0.42f, hpBonus = 85, atkBonus = 15, defBonus = 14, unlockedAbility = "Astral Crucible", abilityDescription = "Forges radiant shockwaves across the arena (2.3x ATK+DEF).", neighbors = listOf("asc_ca_rune", "asc_ca_core", "asc_ca_lock", "asc_ca_apex"), requiredLevel = 99),
        SphereNode("asc_ca_apex", "Apex: Starforge", SphereNodeType.NEXUS, "Celestial Artificer", 0f, -0.76f, hpBonus = 120, atkBonus = 20, defBonus = 20, magBonus = 10, unlockedAbility = "Starforge Cataclysm", abilityDescription = "Ultimate Artificer detonation (2.5x ATK+DEF + unbreakable ward).", neighbors = listOf("asc_ca_lock", "asc_ca_paragon"), requiredLevel = 99)
    )

    private val baseNodeMap = nodes.associateBy { it.id }
    private val evolvedNodeMap = evolvedNodes.associateBy { it.id }
    private val nodeMap = baseNodeMap + evolvedNodeMap
    private val skillUpgradeMap = skillUpgrades.associateBy { it.id }
    private val allAbilityNodes: List<SphereNode> = (nodes + evolvedNodes).filter { it.unlockedAbility != null }
    private val upgradesByParent = skillUpgrades.groupBy { it.parentNodeId }

    fun findNode(id: String): SphereNode? = nodeMap[id]

    fun upgradesForNode(nodeId: String): List<SkillUpgradeOption> = upgradesByParent[nodeId].orEmpty()

    fun evolvedNodesFor(ascensionClass: AscensionClass): List<SphereNode> =
        evolvedNodes.filter { it.branch == ascensionClass.displayName }

    fun ascensionClassFor(profile: HeroProfile): AscensionClass? {
        val raw = profile.unlockedNodeIds
            .firstOrNull { it.startsWith("asc_cls_") }
            ?.removePrefix("asc_cls_")
        return AscensionClass.fromId(raw)
    }

    fun displayClassTitle(profile: HeroProfile): String =
        ascensionClassFor(profile)?.displayName ?: profile.heroClassEnum().displayName

    fun baseTreeCompletion(profile: HeroProfile): BaseTreeCompletionStatus {
        val unlockedSet = profile.unlockedNodeIds.toHashSet()
        val unlockedNodes = nodes.count { unlockedSet.contains(it.id) }
        val unlockedUpgrades = skillUpgrades.count { unlockedSet.contains(it.id) }
        val isMaxLevel = profile.level >= 99L
        val isComplete = unlockedNodes == nodes.size && unlockedUpgrades == skillUpgrades.size
        val alreadyAscended = ascensionClassFor(profile) != null
        return BaseTreeCompletionStatus(
            unlockedNodes = unlockedNodes,
            totalNodes = nodes.size,
            unlockedUpgrades = unlockedUpgrades,
            totalUpgrades = skillUpgrades.size,
            isMaxLevel99 = isMaxLevel,
            isTreeComplete = isComplete,
            canAscend = isMaxLevel && isComplete && !alreadyAscended
        )
    }

    fun isBaseTreeComplete(profile: HeroProfile): Boolean = baseTreeCompletion(profile).isTreeComplete

    fun computeStats(
        profile: HeroProfile,
        activeCreature: AetherCreature?,
        equippedPerk: GearPerkId? = null,
        guildRank: GuildRank = GuildRank.INITIATE
    ): ComputedHeroStats {
        val heroClass = profile.heroClassEnum()
        val race = HeroRace.fromTokens(profile.unlockedNodeIds, "${profile.userId}:${profile.heroName}:${profile.heroClass}")
        var hp = heroClass.baseHp + race.hpBonus + (profile.level.toInt() - 1) * 14
        var atk = heroClass.baseAtk + race.atkBonus + (profile.level.toInt() - 1) * 2 + GameWorldCatalog.weaponBonusAtk(profile.weaponTier)
        var mag = heroClass.baseMag + race.magBonus + (profile.level.toInt() - 1) * 2 + GameWorldCatalog.charmBonusMag(profile.charmTier)
        var def = heroClass.baseDef + race.defBonus + (profile.level.toInt() - 1) * 2 + GameWorldCatalog.charmBonusDef(profile.charmTier)
        var spd = heroClass.baseSpd + race.spdBonus + (profile.level.toInt() - 1)
        val abilities = linkedSetOf(heroClass.primaryAbility)

        var multiplier = 1.15f
        var evolvedMultiplierBonus = 0f
        var highestTier = 1
        var highestTitle = heroClass.primaryAbility
        var maxHealPct = heroClass.primaryHealPercent
        var beastMultBonus = heroClass.beastSynergyBonus
        var beastHealBonus = if (heroClass.beastSynergyBonus > 0f) 0.06f else 0f

        var hasApexTamer = false
        for (entryId in profile.unlockedNodeIds) {
            if (entryId == "apex_tamer") hasApexTamer = true
            val node = nodeMap[entryId]
            if (node != null) {
                hp += node.hpBonus
                atk += node.atkBonus
                mag += node.magBonus
                def += node.defBonus
                spd += node.spdBonus
                node.unlockedAbility?.let {
                    abilities.add(it)
                    val isEvolved = node.id.startsWith("asc_")
                    if (isEvolved) {
                        val evolvedAdd = when (node.type) {
                            SphereNodeType.NEXUS -> 0.30f
                            SphereNodeType.PARAGON -> 0.20f
                            SphereNodeType.SKILL -> 0.12f
                            else -> 0.08f
                        }
                        evolvedMultiplierBonus += evolvedAdd
                        highestTitle = it
                        highestTier = maxOf(highestTier, 5)
                    } else if (node.type == SphereNodeType.PARAGON) {
                        multiplier = maxOf(multiplier, 1.85f)
                        if (highestTier <= 3) {
                            highestTitle = it
                            highestTier = 3
                        }
                        if (node.id == "apex_alchemist") maxHealPct = maxOf(maxHealPct, 0.30f)
                    } else if (node.type == SphereNodeType.NEXUS) {
                        multiplier = maxOf(multiplier, 1.65f)
                        if (highestTier <= 2) {
                            highestTitle = it
                            highestTier = 2
                        }
                    } else if (highestTier <= 1) {
                        highestTitle = it
                    }
                    if (it.contains("Mending") || it.contains("Aegis") || it.contains("Chrono") ||
                        it.contains("Radiant Flurry") || it.contains("Starfall") || it.contains("Verdant") ||
                        it.contains("Runic Overdrive") || it.contains("Mythic Beast")
                    ) {
                        maxHealPct = maxOf(maxHealPct, 0.22f)
                    }
                }
            } else {
                val upg = skillUpgradeMap[entryId]
                if (upg != null) {
                    hp += upg.hpBonus
                    atk += upg.atkBonus
                    mag += upg.magBonus
                    def += upg.defBonus
                    spd += upg.spdBonus
                    abilities.add(upg.title)
                    multiplier += upg.combatPowerMultiplierBonus
                    maxHealPct = maxOf(maxHealPct, upg.healsPercentOnCast)
                    if (upg.tier >= highestTier) {
                        highestTier = upg.tier
                        highestTitle = upg.title
                    }
                } else {
                    val droppedClass = BattleLootCatalog.classSkillDropMap[entryId]
                    if (droppedClass != null) {
                        hp += droppedClass.hpBonus
                        atk += droppedClass.atkBonus
                        mag += droppedClass.magBonus
                        def += droppedClass.defBonus
                        spd += droppedClass.spdBonus
                        abilities.add(droppedClass.title)
                        multiplier += droppedClass.powerMultiplierBonus
                        maxHealPct = maxOf(maxHealPct, droppedClass.healsPercentOnCast)
                        if (highestTier <= 1) {
                            highestTitle = droppedClass.title
                        }
                    } else {
                        val droppedBeast = BattleLootCatalog.beastSkillDropMap[entryId]
                        if (droppedBeast != null) {
                            beastMultBonus += droppedBeast.assistMultiplierBonus
                            beastHealBonus += droppedBeast.assistHealBonus
                        }
                    }
                }
            }
        }

        // Late-tier Equipment Quality Synergy bonus when forging/inscribing reaches high tiers (5+)
        if (profile.weaponTier >= 5L) {
            atk += ((profile.weaponTier - 4L) * 2L).toInt()
            multiplier += 0.08f + GameWorldCatalog.qualityForTier(profile.weaponTier).ordinal * 0.06f
        }
        if (profile.charmTier >= 5L) {
            mag += ((profile.charmTier - 4L) * 2L).toInt()
            def += (profile.charmTier - 4L).toInt()
            multiplier += 0.08f + GameWorldCatalog.qualityForTier(profile.charmTier).ordinal * 0.06f
        }

        // Personal Guild Lodgings & Late-Game Master School bonuses (unlocked via Quests)
        GuildQuestCatalog.highestUnlockedLodging(profile)?.let { lodging ->
            hp += lodging.hpBonus
            atk += lodging.atkBonus
            mag += lodging.magBonus
            def += lodging.defBonus
        }
        GuildQuestCatalog.unlockedSchools(profile).forEach { school ->
            multiplier += school.skillPowerBonus
            beastMultBonus += school.beastAssistBonus
            if (school.beastAssistBonus > 0f) {
                beastHealBonus += 0.05f
            }
        }

        activeCreature?.let { creature ->
            val bondBonus = (creature.bond / 20).toInt()
            atk += (creature.baseAtk / 5).toInt() + bondBonus
            def += (creature.baseDef / 5).toInt()
            spd += (creature.baseSpd / 6).toInt()
        }

        // Guild Rank passive crest bonuses
        hp += guildRank.hpBonus
        atk += guildRank.atkBonus
        mag += guildRank.magBonus
        def += guildRank.defBonus
        spd += guildRank.spdBonus

        // Enrolled Academy house bonuses
        AcademyCatalog.selectedAcademy(profile)?.let { house ->
            hp += house.bonusHp
            atk += house.bonusAtk
            mag += house.bonusMag
            def += house.bonusDef
            spd += house.bonusSpd
        }

        // Ascension Higher Class passive bonuses & Evolved Skill Tree modifiers
        var cooldownScale = 1f
        var lifestealPct = 0f
        var periodicRegenPct = 0f
        var dashShockwaveMult = 0f
        var emberBurnBonus = 0
        val ascension = ascensionClassFor(profile)
        if (ascension != null) {
            hp += ascension.bonusHp
            atk += ascension.bonusAtk
            mag += ascension.bonusMag
            def += ascension.bonusDef
            spd += ascension.bonusSpd
            evolvedMultiplierBonus += ascension.bonusSkillPower
            beastMultBonus += ascension.beastAssistBonus
            cooldownScale = minOf(cooldownScale, ascension.cooldownScale)
            lifestealPct += ascension.lifestealPct
            periodicRegenPct += ascension.periodicRegenPct
            dashShockwaveMult += ascension.dashShockwaveMult
        }

        // Equipped Gear Perk bonuses & combat passive modifiers
        equippedPerk?.let { perk ->
            hp += perk.hpBonus
            atk += perk.atkBonus
            mag += perk.magBonus
            def += perk.defBonus
            spd += perk.spdBonus
            cooldownScale *= perk.cooldownScale
            lifestealPct += perk.lifestealOnHitPct
            periodicRegenPct += perk.periodicRegenPct
            dashShockwaveMult += perk.dashShockwaveMultiplier
            emberBurnBonus += perk.emberBurnDamageBonus
            if (perk.beastBoostBonus > 0f) {
                beastMultBonus += perk.beastBoostBonus
                beastHealBonus += 0.08f
            }
        }

        val cappedBaseMultiplier = multiplier.coerceAtMost(3.40f)
        val totalSkillPowerMultiplier = (cappedBaseMultiplier + evolvedMultiplierBonus).coerceAtMost(4.50f)

        return ComputedHeroStats(
            maxHp = hp,
            atk = atk,
            mag = mag,
            def = def,
            spd = spd,
            unlockedAbilities = abilities.toList(),
            highestSkillTitle = highestTitle,
            skillPowerMultiplier = totalSkillPowerMultiplier,
            skillHealPercent = maxHealPct,
            hasBeastResonanceBoost = hasApexTamer || ascension == AscensionClass.SYLVAN_SOVEREIGN,
            beastAssistMultiplierBonus = beastMultBonus,
            beastAssistHealBonus = beastHealBonus,
            cooldownScale = cooldownScale.coerceIn(0.60f, 1.0f),
            lifestealOnHitPct = lifestealPct,
            periodicRegenPct = periodicRegenPct,
            dashShockwaveMultiplier = dashShockwaveMult,
            emberBurnDamageBonus = emberBurnBonus
        )
    }

    fun sphereCostFor(node: SphereNode): String = when (node.type) {
        SphereNodeType.START -> "Already Awakened"
        SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> "1 Power Sphere"
        SphereNodeType.MAGIC, SphereNodeType.AGILITY -> "1 Mana Sphere"
        SphereNodeType.SKILL -> "1 Ability Sphere"
        SphereNodeType.PARAGON -> "2 Ability + 1 Power + 1 Mana"
        SphereNodeType.LOCK_LV1 -> "1 Key Sphere"
        SphereNodeType.LOCK_LV2 -> "2 Key Spheres"
        SphereNodeType.NEXUS -> "1 Ability + 1 Key Sphere"
    }

    fun missingRequirementsForNode(profile: HeroProfile, node: SphereNode): List<String> = buildList {
        if (profile.level < node.requiredLevel) {
            add("Hero Lv.${node.requiredLevel} (now Lv.${profile.level})")
        }
        val missingPrecursors = node.prerequisiteNodeIds.filterNot { profile.unlockedNodeIds.contains(it) }
        if (missingPrecursors.isNotEmpty()) {
            val names = missingPrecursors.mapNotNull { findNode(it)?.title ?: it }
            add("Precursor: ${names.joinToString(" & ")}")
        }
        if (profile.weaponTier < node.minWeaponTier) {
            add("Weapon Tier ${node.minWeaponTier}+ (now Tier ${profile.weaponTier})")
        }
        if (profile.charmTier < node.minCharmTier) {
            add("Charm Tier ${node.minCharmTier}+ (now Tier ${profile.charmTier})")
        }
        node.requiredProfession?.let { prof ->
            val currentXp = GameWorldCatalog.professionXpFor(profile, prof)
            val currentProfLv = GameWorldCatalog.professionLevel(currentXp)
            if (currentProfLv < node.minProfessionLevel) {
                val reqLabel = GameWorldCatalog.professionReqLabel(node.minProfessionLevel)
                val nowLabel = GameWorldCatalog.professionRatingLabel(currentXp)
                add("${prof.displayName} $reqLabel+ (now $nowLabel)")
            }
        }
    }

    fun hasSpheresForNode(profile: HeroProfile, node: SphereNode): Boolean = when (node.type) {
        SphereNodeType.START -> true
        SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> profile.powerSpheres >= 1L
        SphereNodeType.MAGIC, SphereNodeType.AGILITY -> profile.manaSpheres >= 1L
        SphereNodeType.SKILL -> profile.abilitySpheres >= 1L
        SphereNodeType.PARAGON -> profile.abilitySpheres >= 2L && profile.powerSpheres >= 1L && profile.manaSpheres >= 1L
        SphereNodeType.LOCK_LV1 -> profile.keySpheres >= 1L
        SphereNodeType.LOCK_LV2 -> profile.keySpheres >= 2L
        SphereNodeType.NEXUS -> profile.abilitySpheres >= 1L && profile.keySpheres >= 1L
    }

    fun canUnlockNode(profile: HeroProfile, node: SphereNode): Boolean {
        if (profile.unlockedNodeIds.contains(node.id)) return false
        if (missingRequirementsForNode(profile, node).isNotEmpty()) return false
        return hasSpheresForNode(profile, node)
    }

    fun missingRequirementsForUpgrade(profile: HeroProfile, upg: SkillUpgradeOption): List<String> = buildList {
        if (profile.level < upg.requiredLevel) {
            add("Hero Lv.${upg.requiredLevel}")
        }
        val missingPrecursors = upg.prerequisiteIds.filterNot { profile.unlockedNodeIds.contains(it) }
        if (missingPrecursors.isNotEmpty()) {
            val names = missingPrecursors.mapNotNull { id ->
                findNode(id)?.title ?: skillUpgrades.firstOrNull { it.id == id }?.title ?: id
            }
            add("Requires ${names.joinToString(" + ")}")
        }
        if (profile.weaponTier < upg.minWeaponTier) {
            add("Weapon Tier ${upg.minWeaponTier}+")
        }
        if (profile.charmTier < upg.minCharmTier) {
            add("Charm Tier ${upg.minCharmTier}+")
        }
        upg.requiredProfession?.let { prof ->
            val currentProfLv = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(profile, prof))
            if (currentProfLv < upg.minProfessionLevel) {
                val reqLabel = GameWorldCatalog.professionReqLabel(upg.minProfessionLevel)
                add("${prof.displayName} $reqLabel+")
            }
        }
    }

    fun hasSpheresForUpgrade(profile: HeroProfile, upg: SkillUpgradeOption): Boolean =
        profile.powerSpheres >= upg.powerSphereCost &&
            profile.manaSpheres >= upg.manaSphereCost &&
            profile.abilitySpheres >= upg.abilitySphereCost &&
            profile.keySpheres >= upg.keySphereCost

    fun canUnlockUpgrade(profile: HeroProfile, upg: SkillUpgradeOption): Boolean {
        if (profile.unlockedNodeIds.contains(upg.id)) return false
        if (missingRequirementsForUpgrade(profile, upg).isNotEmpty()) return false
        return hasSpheresForUpgrade(profile, upg)
    }

    fun upgradeSphereCostLabel(upg: SkillUpgradeOption): String = buildList {
        if (upg.powerSphereCost > 0) add("${upg.powerSphereCost} Power")
        if (upg.manaSphereCost > 0) add("${upg.manaSphereCost} Mana")
        if (upg.abilitySphereCost > 0) add("${upg.abilitySphereCost} Ability")
        if (upg.keySphereCost > 0) add("${upg.keySphereCost} Key")
    }.joinToString(" + ")

    data class SkillPlatformRating(
        val totalScore: Int,
        val overallRating: StageRating,
        val dummyTrialRating: StageRating?,
        val startingStageRoll: StartingStageRoll,
        val nextRating: StageRating?,
        val stepProgress: Float,
        val pointsToNextStep: Int,
        val combatPowerScore: Int,
        val skillRepertoireScore: Int,
        val tacticalReadinessScore: Int,
        val unlockedSkillCount: Int,
        val guildAppraisalNote: String,
        val nextMilestoneTip: String
    )

    data class BattleSkillEntry(
        val id: String,
        val name: String,
        val description: String,
        val spCost: Int,
        val powerMultiplier: Float,
        val healPercent: Float,
        val usesMagicStat: Boolean,
        val ratingEval: SkillStageEvaluation,
        val animationStyle: BattleAnimationStyle,
        val isBasicAttack: Boolean = false,
        val isBeastCommand: Boolean = false
    )

    fun evaluateSkillPlatform(
        profile: HeroProfile,
        activeCreature: AetherCreature?,
        equippedPerk: GearPerkId? = null,
        guildRank: GuildRank = GuildRank.INITIATE
    ): SkillPlatformRating {
        val stats = computeStats(profile, activeCreature, equippedPerk, guildRank)
        val dummyRating = GuildQuestCatalog.recordedCombatRating(profile)
        val startRoll = StageRatingCatalog.resolveStartingStage(profile)

        val combatPowerScore = (
            (stats.atk + stats.mag) * 2 +
                stats.def +
                (stats.maxHp / 8) +
                (stats.skillPowerMultiplier * 45f).toInt()
            ).coerceAtLeast(20)

        val unlockedSet = profile.unlockedNodeIds.toHashSet()
        val gridSkills = nodes.count { unlockedSet.contains(it.id) && it.unlockedAbility != null }
        val evolutions = skillUpgrades.count { unlockedSet.contains(it.id) }
        val evolvedArts = evolvedNodes.count { unlockedSet.contains(it.id) && it.unlockedAbility != null }
        val classDrops = BattleLootCatalog.classSkillDrops.count { unlockedSet.contains(it.id) }
        val beastDrops = BattleLootCatalog.beastSkillDrops.count { unlockedSet.contains(it.id) }
        val profAdvancementRanks = ProfessionType.entries.sumOf { prof ->
            (GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(profile, prof)) - 1).coerceAtLeast(0)
        }
        val unlockedSkillCount = stats.unlockedAbilities.size.coerceAtLeast(1)

        val startRankBonus = ((startRoll.rating.rank - 1) * 8).coerceIn(0, 56)
        val skillRepertoireScore = (
            gridSkills * 26 +
                evolutions * 42 +
                evolvedArts * 52 +
                classDrops * 38 +
                beastDrops * 30 +
                profAdvancementRanks * 10 +
                startRankBonus
            ).coerceAtLeast(15)

        val equipQualityScore = GameWorldCatalog.qualityForTier(profile.weaponTier).ordinal * 32 +
            GameWorldCatalog.qualityForTier(profile.charmTier).ordinal * 32 +
            profile.weaponTier.toInt() * 4 +
            profile.charmTier.toInt() * 4
        val companionScore = activeCreature?.let { 25 + (it.bond.toInt() / 4) } ?: 0
        val perkScore = if (equippedPerk != null) 30 else 0
        val trialBonus = dummyRating?.let { 18 + it.rank * 6 } ?: 0
        val tacticalReadinessScore = (equipQualityScore + companionScore + perkScore + trialBonus).coerceAtLeast(10)

        val totalScore = combatPowerScore + skillRepertoireScore + tacticalReadinessScore
        val overallRating = StageRatingCatalog.forPlatformScore(totalScore)
        val nextRating = overallRating.nextRating()
        val stepProgress = StageRatingCatalog.platformStepProgress(totalScore, overallRating.rank)
        val pointsToNextStep = StageRatingCatalog.pointsToNextPlatformStep(totalScore, overallRating.rank)

        val appraisalNote = when {
            !GuildQuestCatalog.isGuildMember(profile) && !GuildQuestCatalog.isBeginnerSupplyDone(profile) ->
                "Guildmaster Rowan: Complete Supply Sorting & the Training Dummy Combat Test to certify your Stage rating."
            !GuildQuestCatalog.isGuildMember(profile) ->
                "Guildmaster Rowan: Supplies sorted! Defeat the Training Dummy to certify your ${overallRating.fullLabel} rating."
            overallRating.stage == MasteryStage.SSS ->
                "Guildmaster Rowan: Mythic ${overallRating.fullLabel} mastery across $unlockedSkillCount skills — pinnacle of the Guild."
            overallRating.stage == MasteryStage.SS || overallRating.stage == MasteryStage.S ->
                "Guildmaster Rowan: Champion ${overallRating.fullLabel} form ($unlockedSkillCount active skills) — cleared for Celestial & Spire runs."
            overallRating.stage == MasteryStage.A || overallRating.stage == MasteryStage.B ->
                "Guildmaster Rowan: Vanguard ${overallRating.fullLabel} combatant — reliable for Arena Rivals and Deep Sanctums."
            overallRating.stage == MasteryStage.C || overallRating.stage == MasteryStage.D ->
                "Guildmaster Rowan: Steadily climbing at ${overallRating.fullLabel} — awaken more evolutions and temper gear to reach B."
            else ->
                "Guildmaster Rowan: Promising recruit at ${overallRating.fullLabel} — train on the Sphere Grid, raise professions, and spar the Dummy."
        }

        val nextMilestoneTip = when {
            dummyRating == null ->
                "Take the Guild Training Dummy Combat Test to certify your combat evaluation."
            nextRating == null ->
                "SSS • Peak achieved! Continue uncapped leveling and Celestial forging."
            overallRating.subLevel == MasterySubLevel.PEAK ->
                "Earn +$pointsToNextStep rating pts to break through Peak into ${nextRating.fullLabel}!"
            else ->
                "Earn +$pointsToNextStep rating pts to advance from ${overallRating.subLevel.label} to ${nextRating.shortLabel}."
        }

        return SkillPlatformRating(
            totalScore = totalScore,
            overallRating = overallRating,
            dummyTrialRating = dummyRating,
            startingStageRoll = startRoll,
            nextRating = nextRating,
            stepProgress = stepProgress,
            pointsToNextStep = pointsToNextStep,
            combatPowerScore = combatPowerScore,
            skillRepertoireScore = skillRepertoireScore,
            tacticalReadinessScore = tacticalReadinessScore,
            unlockedSkillCount = unlockedSkillCount,
            guildAppraisalNote = appraisalNote,
            nextMilestoneTip = nextMilestoneTip
        )
    }

    fun maxStageRankForNode(node: SphereNode): Int {
        if (node.id.startsWith("asc_")) return StageRatingCatalog.MAX_STAGE_RANK // SSS • Peak
        return when (node.type) {
            SphereNodeType.START -> 16    // C • Peak (starter arts hit a ceiling mid-game)
            SphereNodeType.SKILL -> 22    // A • Mid
            SphereNodeType.NEXUS -> 28    // S • Peak
            SphereNodeType.PARAGON -> 32  // SS • Peak
            else -> 18                    // B • Mid
        }
    }

    fun maxStageRankForUpgrade(upg: SkillUpgradeOption): Int = when {
        upg.tier >= 4 -> 36 // SSS • Peak
        upg.tier == 3 -> 28 // S • Peak
        else -> 24          // A • Peak
    }

    fun evaluateIndividualSkill(
        profile: HeroProfile,
        baseRank: Int,
        maxStageRank: Int = 20,
        linkedProfession: ProfessionType? = null,
        resolvedStartRoll: StartingStageRoll? = null
    ): SkillStageEvaluation {
        val startRoll = resolvedStartRoll ?: StageRatingCatalog.resolveStartingStage(profile)
        val effectiveMaxRank = (maxStageRank + startRoll.affinity.bonusSkillCapSteps)
            .coerceIn(baseRank.coerceAtLeast(1), StageRatingCatalog.MAX_STAGE_RANK)

        val levelGain = ((profile.level.toInt() - 1) / 3).coerceIn(0, 18)
        val gearGain = GameWorldCatalog.qualityForTier(profile.weaponTier).ordinal +
            GameWorldCatalog.qualityForTier(profile.charmTier).ordinal
        val profGain = linkedProfession?.let {
            (GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(profile, it)) - 1) / 2
        } ?: 0
        val dummyGain = (GuildQuestCatalog.recordedCombatRating(profile)?.rank ?: 0) / 6
        val startOffset = (startRoll.rating.rank - 1) / 2

        val rawGrowth = levelGain + gearGain + profGain + dummyGain + startOffset
        val scaledGrowth = (rawGrowth * startRoll.affinity.growthMultiplier).toInt()
        val rawRank = (baseRank + scaledGrowth).coerceAtLeast(1)
        val clampedRank = rawRank.coerceAtMost(effectiveMaxRank)

        val currentRating = StageRatingCatalog.fromRank(clampedRank)
        val maxRating = StageRatingCatalog.fromRank(effectiveMaxRank)
        val isAtMax = clampedRank >= effectiveMaxRank

        val note = if (isAtMax) {
            if (effectiveMaxRank >= StageRatingCatalog.MAX_STAGE_RANK) {
                "Pinnacle SSS • Peak reached."
            } else {
                "Skill limit reached — evolve or learn higher-tier arts to break past ${maxRating.shortLabel}."
            }
        } else {
            "Cap ${maxRating.shortLabel} (${effectiveMaxRank - clampedRank} step(s) left)"
        }

        return SkillStageEvaluation(
            currentRating = currentRating,
            maxRating = maxRating,
            isAtMaxCap = isAtMax,
            efficiencyNote = note
        )
    }

    fun rateIndividualSkill(
        profile: HeroProfile,
        baseRank: Int,
        linkedProfession: ProfessionType? = null
    ): StageRating = evaluateIndividualSkill(
        profile = profile,
        baseRank = baseRank,
        maxStageRank = StageRatingCatalog.MAX_STAGE_RANK,
        linkedProfession = linkedProfession
    ).currentRating

    fun animationStyleForSkill(title: String, heroClass: HeroClass): BattleAnimationStyle {
        val lower = title.lowercase()
        return when {
            lower.contains("basic strike") || lower.contains("ambush") -> BattleAnimationStyle.BASIC_STRIKE
            lower.contains("heal") || lower.contains("mend") || lower.contains("sanctuary") ||
                lower.contains("bloom") || lower.contains("alkahest") || lower.contains("transmut") ||
                lower.contains("tonic") || lower.contains("siphon") -> BattleAnimationStyle.HEAL_BLOOM
            lower.contains("bastion") || lower.contains("aegis") || lower.contains("guard") ||
                lower.contains("bulwark") || lower.contains("citadel") || lower.contains("fortress") -> BattleAnimationStyle.GUARD_STANCE
            lower.contains("nova") || lower.contains("cataclysm") || lower.contains("singularity") ||
                lower.contains("surge") || lower.contains("omni") || lower.contains("severance") ||
                lower.contains("eclipse") -> BattleAnimationStyle.ASTRAL_NOVA
            lower.contains("chrono") || lower.contains("prism") || lower.contains("echo") ||
                lower.contains("starfall") || lower.contains("refract") || lower.contains("rift") ||
                lower.contains("glacial") || lower.contains("comet") || lower.contains("quickdraw") -> BattleAnimationStyle.CHRONO_BOLT
            lower.contains("briar") || lower.contains("gale") || lower.contains("tempest") ||
                lower.contains("storm") || lower.contains("chorus") || lower.contains("worldtree") -> BattleAnimationStyle.VERDANT_GALE
            lower.contains("anvil") || lower.contains("seismic") || lower.contains("crucible") ||
                lower.contains("forge") || lower.contains("hammer") || lower.contains("overdrive") ||
                lower.contains("flare") || lower.contains("salvo") || lower.contains("solar") ||
                lower.contains("rampage") -> BattleAnimationStyle.RUNE_METEOR
            lower.contains("breaker") || lower.contains("sunder") || lower.contains("titan") ||
                lower.contains("dive") || lower.contains("lunge") || lower.contains("bloodiron") ||
                lower.contains("plunge") || lower.contains("roar") -> BattleAnimationStyle.HEAVY_SUNDER
            lower.contains("beast") || lower.contains("pack") || lower.contains("convergence") ||
                lower.contains("falcon") || lower.contains("esper") -> BattleAnimationStyle.BEAST_ASSIST
            heroClass == HeroClass.PYROMANCER || heroClass == HeroClass.RUNESMITH || heroClass == HeroClass.SPELLGUNNER -> BattleAnimationStyle.RUNE_METEOR
            heroClass == HeroClass.CHRONOMANCER || heroClass == HeroClass.FROSTWEAVER || heroClass == HeroClass.STARFALL_ARCHER -> BattleAnimationStyle.CHRONO_BOLT
            heroClass == HeroClass.VERDANT_WARDEN -> BattleAnimationStyle.VERDANT_GALE
            heroClass == HeroClass.AEGIS_PALADIN || heroClass == HeroClass.IRON_BASTION -> BattleAnimationStyle.GUARD_STANCE
            heroClass == HeroClass.BERSERKER || heroClass == HeroClass.DRAGOON -> BattleAnimationStyle.HEAVY_SUNDER
            heroClass == HeroClass.BEAST_CALLER -> BattleAnimationStyle.BEAST_ASSIST
            heroClass == HeroClass.ALCHEMIST_TACTICIAN -> BattleAnimationStyle.HEAL_BLOOM
            else -> BattleAnimationStyle.SLASH_ARC
        }
    }

    fun buildBattleSkills(
        profile: HeroProfile,
        activeCreature: AetherCreature? = null
    ): List<BattleSkillEntry> {
        val heroClass = profile.heroClassEnum()
        val unlockedSet = profile.unlockedNodeIds.toHashSet()
        val startRoll = StageRatingCatalog.resolveStartingStage(profile)
        val entries = mutableListOf<BattleSkillEntry>()
        val usedNames = mutableSetOf<String>()

        // Always include the hero's primary class skill
        val primaryName = heroClass.primaryAbility
        val primaryEval = evaluateIndividualSkill(
            profile = profile,
            baseRank = 1,
            maxStageRank = 16, // C • Peak cap for starter skill
            resolvedStartRoll = startRoll
        )
        entries.add(
            BattleSkillEntry(
                id = "primary_${heroClass.name.lowercase()}",
                name = primaryName,
                description = "Signature ${heroClass.displayName} (${heroClass.roleCategory.displayName}) technique.",
                spCost = 6,
                powerMultiplier = 1.45f + (primaryEval.currentRating.rank * 0.03f),
                healPercent = heroClass.primaryHealPercent,
                usesMagicStat = heroClass.primaryUsesMagic,
                ratingEval = primaryEval,
                animationStyle = animationStyleForSkill(primaryName, heroClass)
            )
        )
        usedNames.add(primaryName.lowercase())

        // Signature tactical option (2nd kit art from the hero's chosen class)
        heroClass.skillPreviewOptions.getOrNull(1)?.let { tactical ->
            if (usedNames.add(tactical.skillName.lowercase())) {
                val style = tactical.animationStyle()
                val tacticalHeal = when {
                    style == BattleAnimationStyle.HEAL_BLOOM -> maxOf(heroClass.primaryHealPercent, 0.18f)
                    style == BattleAnimationStyle.GUARD_STANCE -> 0.10f
                    else -> 0f
                }
                entries.add(
                    BattleSkillEntry(
                        id = "tactical_${heroClass.name.lowercase()}",
                        name = tactical.skillName,
                        description = tactical.summary,
                        spCost = tactical.spCost.coerceAtLeast(4),
                        powerMultiplier = (if (style == BattleAnimationStyle.HEAL_BLOOM) 1.28f else 1.56f) + (primaryEval.currentRating.rank * 0.025f),
                        healPercent = tacticalHeal,
                        usesMagicStat = heroClass.primaryUsesMagic || style == BattleAnimationStyle.CHRONO_BOLT || style == BattleAnimationStyle.ASTRAL_NOVA || style == BattleAnimationStyle.HEAL_BLOOM,
                        ratingEval = primaryEval,
                        animationStyle = style
                    )
                )
            }
        }

        // Unlocked Sphere Grid nodes with abilities (base + evolved ascension arts)
        allAbilityNodes.forEach { node ->
            if (!unlockedSet.contains(node.id)) return@forEach
            val name = node.unlockedAbility ?: return@forEach
            if (!usedNames.add(name.lowercase())) return@forEach
            val isEvolved = node.id.startsWith("asc_")
            val baseRank = when {
                isEvolved && node.type == SphereNodeType.NEXUS -> 24
                isEvolved && node.type == SphereNodeType.PARAGON -> 20
                isEvolved -> 16
                node.type == SphereNodeType.PARAGON -> 14
                node.type == SphereNodeType.NEXUS -> 10
                node.type == SphereNodeType.SKILL -> 5
                else -> 1
            }
            val maxRank = maxStageRankForNode(node)
            val eval = evaluateIndividualSkill(profile, baseRank, maxRank, node.requiredProfession, startRoll)
            val spCost = when {
                isEvolved && node.type == SphereNodeType.NEXUS -> 22
                isEvolved -> 16
                node.type == SphereNodeType.PARAGON -> 18
                node.type == SphereNodeType.NEXUS -> 14
                node.type == SphereNodeType.SKILL -> 9
                else -> 6
            }
            val baseMult = when {
                isEvolved && node.type == SphereNodeType.NEXUS -> 2.55f
                isEvolved && node.type == SphereNodeType.PARAGON -> 2.25f
                isEvolved -> 1.95f
                node.type == SphereNodeType.PARAGON -> 2.05f
                node.type == SphereNodeType.NEXUS -> 1.85f
                node.type == SphereNodeType.SKILL -> 1.65f
                else -> 1.45f
            }
            val healPct = when {
                name.contains("Alchemical", true) || name.contains("Transmutation", true) -> 0.30f
                name.contains("Mending", true) || name.contains("Convergence", true) -> 0.28f
                name.contains("Starfall", true) || name.contains("Mythic", true) -> 0.22f
                name.contains("Chrono", true) || name.contains("Radiant", true) || name.contains("Runic Overdrive", true) -> 0.14f
                else -> 0f
            }
            entries.add(
                BattleSkillEntry(
                    id = node.id,
                    name = name,
                    description = node.abilityDescription ?: node.title,
                    spCost = spCost,
                    powerMultiplier = baseMult + (eval.currentRating.rank * 0.025f),
                    healPercent = healPct,
                    usesMagicStat = node.magBonus >= node.atkBonus && (heroClass.primaryUsesMagic || name.contains("Astral", true) || name.contains("Chrono", true) || name.contains("Bloom", true) || name.contains("Starfall", true) || name.contains("Singularity", true)),
                    ratingEval = eval,
                    animationStyle = animationStyleForSkill(name, heroClass)
                )
            )
        }

        // High-tier skill evolutions (Tier II / III / IV)
        skillUpgrades.forEach { upg ->
            if (!unlockedSet.contains(upg.id)) return@forEach
            if (!usedNames.add(upg.title.lowercase())) return@forEach
            val baseRank = when {
                upg.tier >= 4 -> 18
                upg.tier == 3 -> 12
                else -> 7
            }
            val eval = evaluateIndividualSkill(profile, baseRank, maxStageRankForUpgrade(upg), upg.requiredProfession, startRoll)
            entries.add(
                BattleSkillEntry(
                    id = upg.id,
                    name = upg.title,
                    description = upg.description,
                    spCost = 8 + upg.tier * 3,
                    powerMultiplier = 1.55f + upg.combatPowerMultiplierBonus + (eval.currentRating.rank * 0.025f),
                    healPercent = upg.healsPercentOnCast,
                    usesMagicStat = upg.magBonus > upg.atkBonus,
                    ratingEval = eval,
                    animationStyle = animationStyleForSkill(upg.title, heroClass)
                )
            )
        }

        // Battle-acquired class skill drops
        BattleLootCatalog.classSkillDrops.forEach { drop ->
            if (!unlockedSet.contains(drop.id)) return@forEach
            if (!usedNames.add(drop.title.lowercase())) return@forEach
            val eval = evaluateIndividualSkill(profile, baseRank = 10, maxStageRank = 30, resolvedStartRoll = startRoll)
            entries.add(
                BattleSkillEntry(
                    id = drop.id,
                    name = drop.title,
                    description = drop.description,
                    spCost = 11,
                    powerMultiplier = 1.65f + drop.powerMultiplierBonus + (eval.currentRating.rank * 0.02f),
                    healPercent = drop.healsPercentOnCast,
                    usesMagicStat = drop.magBonus > drop.atkBonus,
                    ratingEval = eval,
                    animationStyle = animationStyleForSkill(drop.title, heroClass)
                )
            )
        }

        // Companion beast technique (if active beast)
        activeCreature?.let { beast ->
            val eval = evaluateIndividualSkill(
                profile = profile,
                baseRank = 3 + (beast.bond.toInt() / 20),
                maxStageRank = 26,
                linkedProfession = ProfessionType.BEAST_TAMING,
                resolvedStartRoll = startRoll
            )
            entries.add(
                BattleSkillEntry(
                    id = "beast_${beast.id}",
                    name = "${beast.customName}: ${beast.abilityName}",
                    description = "${beast.element.lowercase().replaceFirstChar { it.uppercase() }} spirit assist & healing surge.",
                    spCost = 0,
                    powerMultiplier = 1.50f + (beast.bond / 120f) + (eval.currentRating.rank * 0.02f),
                    healPercent = 0.14f,
                    usesMagicStat = true,
                    ratingEval = eval,
                    animationStyle = BattleAnimationStyle.BEAST_ASSIST,
                    isBeastCommand = true
                )
            )
        }

        return entries.sortedByDescending { it.ratingEval.currentRating.rank }
    }
}

