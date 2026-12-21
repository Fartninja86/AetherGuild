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

    private val nodeMap = nodes.associateBy { it.id }
    private val upgradesByParent = skillUpgrades.groupBy { it.parentNodeId }

    fun findNode(id: String): SphereNode? = nodeMap[id]

    fun upgradesForNode(nodeId: String): List<SkillUpgradeOption> = upgradesByParent[nodeId].orEmpty()

    fun computeStats(
        profile: HeroProfile,
        activeCreature: AetherCreature?,
        equippedPerk: GearPerkId? = null,
        guildRank: GuildRank = GuildRank.INITIATE
    ): ComputedHeroStats {
        val heroClass = profile.heroClassEnum()
        val race = HeroRace.fromTokens(profile.unlockedNodeIds, "${profile.userId}:${profile.heroName}:${profile.heroClass}")
        var hp = heroClass.baseHp + race.hpBonus + (profile.level.toInt() - 1) * 14
        var atk = heroClass.baseAtk + race.atkBonus + (profile.level.toInt() - 1) * 2 + (profile.weaponTier.toInt() - 1) * 4
        var mag = heroClass.baseMag + race.magBonus + (profile.level.toInt() - 1) * 2 + (profile.charmTier.toInt() - 1) * 4
        var def = heroClass.baseDef + race.defBonus + (profile.level.toInt() - 1) * 2 + (profile.charmTier.toInt() - 1) * 2
        var spd = heroClass.baseSpd + race.spdBonus + (profile.level.toInt() - 1)
        val abilities = linkedSetOf(heroClass.primaryAbility)

        var multiplier = 1.15f
        var highestTier = 1
        var highestTitle = heroClass.primaryAbility
        var maxHealPct = 0f
        var beastMultBonus = 0f
        var beastHealBonus = 0f

        profile.unlockedNodeIds.forEach { entryId ->
            val node = nodeMap[entryId]
            if (node != null) {
                hp += node.hpBonus
                atk += node.atkBonus
                mag += node.magBonus
                def += node.defBonus
                spd += node.spdBonus
                node.unlockedAbility?.let {
                    abilities.add(it)
                    if (node.type == SphereNodeType.PARAGON) {
                        multiplier = maxOf(multiplier, 1.85f)
                        highestTitle = it
                        highestTier = maxOf(highestTier, 3)
                        if (node.id == "apex_alchemist") maxHealPct = maxOf(maxHealPct, 0.30f)
                    } else if (node.type == SphereNodeType.NEXUS) {
                        multiplier = maxOf(multiplier, 1.65f)
                        highestTitle = it
                        highestTier = maxOf(highestTier, 2)
                    } else {
                        highestTitle = it
                    }
                    if (it.contains("Mending") || it.contains("Aegis") || it.contains("Chrono")) {
                        maxHealPct = maxOf(maxHealPct, 0.20f)
                    }
                }
            } else {
                val upg = skillUpgrades.firstOrNull { it.id == entryId }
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
                    val droppedClass = BattleLootCatalog.classSkillDrops.firstOrNull { it.id == entryId }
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
                        val droppedBeast = BattleLootCatalog.beastSkillDrops.firstOrNull { it.id == entryId }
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
            multiplier += 0.08f
        }
        if (profile.charmTier >= 5L) {
            mag += ((profile.charmTier - 4L) * 2L).toInt()
            def += (profile.charmTier - 4L).toInt()
            multiplier += 0.08f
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

        // Equipped Gear Perk bonuses & combat passive modifiers
        var cooldownScale = 1f
        var lifestealPct = 0f
        var periodicRegenPct = 0f
        var dashShockwaveMult = 0f
        var emberBurnBonus = 0
        equippedPerk?.let { perk ->
            hp += perk.hpBonus
            atk += perk.atkBonus
            mag += perk.magBonus
            def += perk.defBonus
            spd += perk.spdBonus
            cooldownScale = perk.cooldownScale
            lifestealPct = perk.lifestealOnHitPct
            periodicRegenPct = perk.periodicRegenPct
            dashShockwaveMult = perk.dashShockwaveMultiplier
            emberBurnBonus = perk.emberBurnDamageBonus
            if (perk.beastBoostBonus > 0f) {
                beastMultBonus += perk.beastBoostBonus
                beastHealBonus += 0.08f
            }
        }

        return ComputedHeroStats(
            maxHp = hp,
            atk = atk,
            mag = mag,
            def = def,
            spd = spd,
            unlockedAbilities = abilities.toList(),
            highestSkillTitle = highestTitle,
            skillPowerMultiplier = multiplier.coerceAtMost(3.40f),
            skillHealPercent = maxHealPct,
            hasBeastResonanceBoost = profile.unlockedNodeIds.contains("apex_tamer"),
            beastAssistMultiplierBonus = beastMultBonus,
            beastAssistHealBonus = beastHealBonus,
            cooldownScale = cooldownScale,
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
            val currentProfLv = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(profile, prof))
            if (currentProfLv < node.minProfessionLevel) {
                add("${prof.displayName} Lv.${node.minProfessionLevel}+ (now Lv.$currentProfLv)")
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
                add("${prof.displayName} Lv.${upg.minProfessionLevel}+")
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
}
