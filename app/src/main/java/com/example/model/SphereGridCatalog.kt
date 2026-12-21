package com.example.model

enum class SphereNodeType(val label: String, val sphereCostLabel: String) {
    START("Origin Node", "Awakened"),
    STRENGTH("Strength +4", "1 Power Sphere"),
    MAGIC("Magic +4", "1 Mana Sphere"),
    VITALITY("Vitality +22 HP", "1 Power Sphere"),
    AGILITY("Agility +3", "1 Mana Sphere"),
    SKILL("Skill Node", "1 Ability Sphere"),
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
    val neighbors: List<String> = emptyList()
)

data class ComputedHeroStats(
    val maxHp: Int,
    val atk: Int,
    val mag: Int,
    val def: Int,
    val spd: Int,
    val unlockedAbilities: List<String>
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
            neighbors = listOf("ab_lock", "ch_lock", "vw_lock", "rs_lock")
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
            neighbors = listOf("ab_str_1", "ab_bridge_lock")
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
            neighbors = listOf("ab_str_1", "ab_vit_1", "ab_str_2")
        ),
        SphereNode(
            id = "ab_str_2",
            title = "Lionheart Might",
            type = SphereNodeType.STRENGTH,
            branch = "Aetherblade",
            x = -0.36f, y = -0.34f,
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
            neighbors = listOf("ab_str_2", "nx_core")
        ),
        SphereNode(
            id = "ab_bridge_lock",
            title = "North Gate Lock",
            type = SphereNodeType.LOCK_LV1,
            branch = "Crossroads",
            x = 0f, y = -0.78f,
            spdBonus = 2,
            neighbors = listOf("ab_agi_1", "ch_agi_1")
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
            neighbors = listOf("ch_start", "ab_bridge_lock", "ch_skill_1")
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
            neighbors = listOf("ch_agi_1", "ch_mag_1", "ch_mag_2")
        ),
        SphereNode(
            id = "ch_mag_2",
            title = "Celestial Conduit",
            type = SphereNodeType.MAGIC,
            branch = "Chronomancer",
            x = 0.36f, y = -0.34f,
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
            neighbors = listOf("ch_mag_2", "nx_core")
        ),
        SphereNode(
            id = "ch_bridge_lock",
            title = "East Gate Lock",
            type = SphereNodeType.LOCK_LV2,
            branch = "Crossroads",
            x = 0.82f, y = 0f,
            magBonus = 3, atkBonus = 3,
            neighbors = listOf("ch_mag_1", "rs_vit_1")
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
            neighbors = listOf("ab_vit_1", "vw_vit_1")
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
            neighbors = listOf("vw_start", "vw_skill_1", "vw_bridge_south")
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
            neighbors = listOf("vw_vit_1", "vw_agi_1", "vw_mag_1")
        ),
        SphereNode(
            id = "vw_mag_1",
            title = "Spirit Resonance",
            type = SphereNodeType.MAGIC,
            branch = "Verdant Warden",
            x = -0.36f, y = 0.34f,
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
            neighbors = listOf("vw_mag_1", "nx_core")
        ),
        SphereNode(
            id = "vw_bridge_south",
            title = "South Gate Lock",
            type = SphereNodeType.LOCK_LV2,
            branch = "Crossroads",
            x = 0f, y = 0.78f,
            defBonus = 4,
            neighbors = listOf("vw_agi_1", "rs_str_1")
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
            neighbors = listOf("rs_start", "vw_bridge_south", "rs_skill_1")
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
            neighbors = listOf("rs_vit_1", "rs_str_1", "rs_str_2")
        ),
        SphereNode(
            id = "rs_str_2",
            title = "Titan Core",
            type = SphereNodeType.STRENGTH,
            branch = "Runesmith",
            x = 0.36f, y = 0.34f,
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
            neighbors = listOf("rs_str_2", "nx_core")
        )
    )

    private val nodeMap = nodes.associateBy { it.id }

    fun findNode(id: String): SphereNode? = nodeMap[id]

    fun computeStats(profile: HeroProfile, activeCreature: AetherCreature?): ComputedHeroStats {
        val heroClass = profile.heroClassEnum()
        var hp = heroClass.baseHp + (profile.level.toInt() - 1) * 14
        var atk = heroClass.baseAtk + (profile.level.toInt() - 1) * 2 + (profile.weaponTier.toInt() - 1) * 4
        var mag = heroClass.baseMag + (profile.level.toInt() - 1) * 2 + (profile.charmTier.toInt() - 1) * 4
        var def = heroClass.baseDef + (profile.level.toInt() - 1) * 2 + (profile.charmTier.toInt() - 1) * 2
        var spd = heroClass.baseSpd + (profile.level.toInt() - 1)
        val abilities = linkedSetOf(heroClass.primaryAbility)

        profile.unlockedNodeIds.forEach { nodeId ->
            val node = nodeMap[nodeId] ?: return@forEach
            hp += node.hpBonus
            atk += node.atkBonus
            mag += node.magBonus
            def += node.defBonus
            spd += node.spdBonus
            node.unlockedAbility?.let { abilities.add(it) }
        }

        activeCreature?.let { creature ->
            val bondBonus = (creature.bond / 20).toInt()
            atk += (creature.baseAtk / 5).toInt() + bondBonus
            def += (creature.baseDef / 5).toInt()
            spd += (creature.baseSpd / 6).toInt()
        }

        return ComputedHeroStats(
            maxHp = hp,
            atk = atk,
            mag = mag,
            def = def,
            spd = spd,
            unlockedAbilities = abilities.toList()
        )
    }

    fun sphereCostFor(node: SphereNode): String = when (node.type) {
        SphereNodeType.START -> "Already Awakened"
        SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> "1 Power Sphere"
        SphereNodeType.MAGIC, SphereNodeType.AGILITY -> "1 Mana Sphere"
        SphereNodeType.SKILL -> "1 Ability Sphere"
        SphereNodeType.LOCK_LV1 -> "1 Key Sphere"
        SphereNodeType.LOCK_LV2 -> "2 Key Spheres"
        SphereNodeType.NEXUS -> "1 Ability + 1 Key Sphere"
    }

    fun canUnlockNode(profile: HeroProfile, node: SphereNode): Boolean {
        if (profile.unlockedNodeIds.contains(node.id)) return false
        return when (node.type) {
            SphereNodeType.START -> true
            SphereNodeType.STRENGTH, SphereNodeType.VITALITY -> profile.powerSpheres >= 1L
            SphereNodeType.MAGIC, SphereNodeType.AGILITY -> profile.manaSpheres >= 1L
            SphereNodeType.SKILL -> profile.abilitySpheres >= 1L
            SphereNodeType.LOCK_LV1 -> profile.keySpheres >= 1L
            SphereNodeType.LOCK_LV2 -> profile.keySpheres >= 2L
            SphereNodeType.NEXUS -> profile.abilitySpheres >= 1L && profile.keySpheres >= 1L
        }
    }
}
