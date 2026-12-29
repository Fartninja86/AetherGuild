package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ClassRoleCategory(
    val displayName: String,
    val tagline: String
) {
    MELEE("Melee", "Close-quarters blades, axes & lances"),
    RANGED("Ranged", "Bows, spell-revolvers & long-range precision"),
    SHIELD("Shield", "Tower shields, bulwarks & heavy counter-strikes"),
    MAGIC("Magic", "Elemental devastation, frost wards & time weaving"),
    HYBRID("Hybrid", "Spell-infused swords & life-draining scythes"),
    SUPPORT("Support", "Tactical healing, elixirs & spirit-beast mastery")
}

enum class ClassDifficulty(
    val displayName: String,
    val stars: Int,
    val summary: String
) {
    EASY("Easy", 1, "Forgiving defenses, clear combos & dependable sustain"),
    MEDIUM("Medium", 2, "Tactical timing, elemental bursts & balanced versatility"),
    HARD("Hard", 3, "High-risk precision windows, stance mastery & explosive scaling")
}

data class ClassSkillPreviewOption(
    val skillName: String,
    val roleTag: String,
    val spCost: Int,
    val summary: String,
    val animationStyleName: String
) {
    private val cachedStyle: BattleAnimationStyle by lazy(LazyThreadSafetyMode.NONE) {
        BattleAnimationStyle.byName[animationStyleName] ?: BattleAnimationStyle.SLASH_ARC
    }
    fun animationStyle(): BattleAnimationStyle = cachedStyle
}

enum class HeroClass(
    val displayName: String,
    val title: String,
    val description: String,
    val startNodeId: String,
    val baseHp: Int,
    val baseAtk: Int,
    val baseMag: Int,
    val baseDef: Int,
    val baseSpd: Int,
    val primaryAbility: String,
    val starterSpeciesId: String,
    val roleCategory: ClassRoleCategory = ClassRoleCategory.MELEE,
    val difficulty: ClassDifficulty = ClassDifficulty.EASY,
    val weaponTypeLabel: String = "Aether Blade",
    val primaryUsesMagic: Boolean = false,
    val primaryHealPercent: Float = 0f,
    val beastSynergyBonus: Float = 0f,
    val skillPreviewOptions: List<ClassSkillPreviewOption> = emptyList()
) {
    // ── MELEE ───────────────────────────────────────────────────────────────
    AETHERBLADE(
        displayName = "Aetherblade",
        title = "Vanguard Duelist",
        description = "Swift sword combos, armored dashes, and heavy cleaving arcs.",
        startNodeId = "ab_start",
        baseHp = 140,
        baseAtk = 20,
        baseMag = 10,
        baseDef = 16,
        baseSpd = 15,
        primaryAbility = "Aether Cleave",
        starterSpeciesId = "ember_lynx",
        roleCategory = ClassRoleCategory.MELEE,
        difficulty = ClassDifficulty.EASY,
        weaponTypeLabel = "Aether Greatsword",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Aether Cleave", "Signature", 6, "Wide radiant blade arc for steady front-line pressure.", "SLASH_ARC"),
            ClassSkillPreviewOption("Vanguard Guard", "Defense", 4, "Raises an aether parrying barrier before counter-striking.", "GUARD_STANCE"),
            ClassSkillPreviewOption("Omnislash Veritas", "Limit Break", 0, "Multi-hit celestial sword barrage breaking boss poise.", "ASTRAL_NOVA")
        )
    ),
    SHADOW_ASSASSIN(
        displayName = "Shadow Assassin",
        title = "Phantom Striker",
        description = "Blinding twin-dagger flurries, shadow steps, and lethal precision strikes.",
        startNodeId = "ab_start",
        baseHp = 118,
        baseAtk = 22,
        baseMag = 10,
        baseDef = 11,
        baseSpd = 23,
        primaryAbility = "Umbral Flurry",
        starterSpeciesId = "gale_fox",
        roleCategory = ClassRoleCategory.MELEE,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Twin Astral Kris",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Umbral Flurry", "Signature", 6, "Blinding rapid-dash twin blade strikes with huge SPD scaling.", "SLASH_ARC"),
            ClassSkillPreviewOption("Nightfall Ambush", "Burst", 10, "Backstab execution strike from stealth shadow.", "BASIC_STRIKE"),
            ClassSkillPreviewOption("Phantom Eclipse", "Limit Break", 0, "Teleporting phantom mirage blitz that shreds high-DEF bosses.", "ASTRAL_NOVA")
        )
    ),
    BERSERKER(
        displayName = "Berserker",
        title = "Crimson Marauder",
        description = "Unstoppable greataxe slams and towering vitality built for relentless brawls.",
        startNodeId = "ab_start",
        baseHp = 162,
        baseAtk = 24,
        baseMag = 7,
        baseDef = 15,
        baseSpd = 12,
        primaryAbility = "Bloodiron Cleave",
        starterSpeciesId = "ember_lynx",
        roleCategory = ClassRoleCategory.MELEE,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Rift Greataxe",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Bloodiron Cleave", "Signature", 6, "Ground-splitting axe impact that staggers armored targets.", "HEAVY_SUNDER"),
            ClassSkillPreviewOption("Rift Rampage", "Overpower", 10, "Heated meteoric axe swing igniting battle rage.", "RUNE_METEOR"),
            ClassSkillPreviewOption("Cataclysmic Execution", "Limit Break", 0, "All-out crimson shockwave crushing boss shields.", "HEAVY_SUNDER")
        )
    ),
    DRAGOON(
        displayName = "Dragoon",
        title = "Skybound Lancer",
        description = "Meteor diving lances and piercing dragonfire thrusts from above.",
        startNodeId = "ab_start",
        baseHp = 136,
        baseAtk = 21,
        baseMag = 12,
        baseDef = 14,
        baseSpd = 19,
        primaryAbility = "Dragonfire Dive",
        starterSpeciesId = "gale_fox",
        roleCategory = ClassRoleCategory.MELEE,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Wyrmbone Lance",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Dragonfire Dive", "Signature", 6, "High-altitude plunging spear strike with impact shockwave.", "HEAVY_SUNDER"),
            ClassSkillPreviewOption("Gale Thrust", "Skirmish", 9, "Piercing wind-spiral lance combo at mid range.", "VERDANT_GALE"),
            ClassSkillPreviewOption("Heavenfall Wyrmdive", "Limit Break", 0, "Blazing comet descent that scorches the entire arena.", "RUNE_METEOR")
        )
    ),

    // ── RANGED ──────────────────────────────────────────────────────────────
    VERDANT_WARDEN(
        displayName = "Verdant Warden",
        title = "Sanctuary Ranger",
        description = "Piercing thorn shots, mending pulses, and deep spirit-beast synergy.",
        startNodeId = "vw_start",
        baseHp = 128,
        baseAtk = 16,
        baseMag = 16,
        baseDef = 14,
        baseSpd = 17,
        primaryAbility = "Briar Storm",
        starterSpeciesId = "gale_fox",
        roleCategory = ClassRoleCategory.RANGED,
        difficulty = ClassDifficulty.EASY,
        weaponTypeLabel = "Briar Longbow",
        primaryUsesMagic = true,
        primaryHealPercent = 0.12f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Briar Storm", "Signature", 6, "Whirling gale arrow volley that restores 12% HP on hit.", "VERDANT_GALE"),
            ClassSkillPreviewOption("Sanctuary Mend", "Sustain", 8, "Emerald bloom aura restoring hero vitality mid-fight.", "HEAL_BLOOM"),
            ClassSkillPreviewOption("Emerald Tempest", "Limit Break", 0, "Hurricane of verdant arrows paired with spirit resonance.", "VERDANT_GALE")
        )
    ),
    SPELLGUNNER(
        displayName = "Spellgunner",
        title = "Aether Gunslinger",
        description = "Rapid-fire elemental cartridges and acrobatic gun-fu bursts.",
        startNodeId = "vw_start",
        baseHp = 122,
        baseAtk = 18,
        baseMag = 17,
        baseDef = 12,
        baseSpd = 21,
        primaryAbility = "Ember Salvo",
        starterSpeciesId = "ember_lynx",
        roleCategory = ClassRoleCategory.RANGED,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Twin Spell-Revolvers",
        primaryUsesMagic = true,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Ember Salvo", "Signature", 6, "Twin explosive aether shots charged with burning sparks.", "RUNE_METEOR"),
            ClassSkillPreviewOption("Arcane Quickdraw", "Tempo", 9, "High-velocity temporal snap-shot firing between dodges.", "CHRONO_BOLT"),
            ClassSkillPreviewOption("Hellfire Trigger", "Limit Break", 0, "Overcharged six-chamber astral bombardment.", "ASTRAL_NOVA")
        )
    ),
    STARFALL_ARCHER(
        displayName = "Starfall Sniper",
        title = "Astral Marksman",
        description = "Long-range astral greatbow volleys that pierce enemy armor from afar.",
        startNodeId = "vw_start",
        baseHp = 120,
        baseAtk = 20,
        baseMag = 14,
        baseDef = 12,
        baseSpd = 20,
        primaryAbility = "Comet Arrow",
        starterSpeciesId = "astral_owl",
        roleCategory = ClassRoleCategory.RANGED,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Celestial Greatbow",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Comet Arrow", "Signature", 6, "Precision longbow beam that punctures boss armor.", "CHRONO_BOLT"),
            ClassSkillPreviewOption("Falcon Volley", "Assist", 9, "Coordinated aerial barrage alongside your spirit beast.", "BEAST_ASSIST"),
            ClassSkillPreviewOption("Celestial Meteor Arrow", "Limit Break", 0, "Star-splitting cosmic arrow raining down from orbit.", "ASTRAL_NOVA")
        )
    ),

    // ── SHIELD ──────────────────────────────────────────────────────────────
    AEGIS_PALADIN(
        displayName = "Aegis Paladin",
        title = "Dawnplate Sentinel",
        description = "Radiant tower shield slams paired with consecrated healing vows.",
        startNodeId = "rs_start",
        baseHp = 164,
        baseAtk = 16,
        baseMag = 14,
        baseDef = 23,
        baseSpd = 12,
        primaryAbility = "Sanctum Aegis",
        starterSpeciesId = "stone_turtle",
        roleCategory = ClassRoleCategory.SHIELD,
        difficulty = ClassDifficulty.EASY,
        weaponTypeLabel = "Tower Shield & Sunmace",
        primaryHealPercent = 0.16f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Sanctum Aegis", "Signature", 6, "Blessed shield bash that heals 16% HP while fortifying guard.", "GUARD_STANCE"),
            ClassSkillPreviewOption("Dawn Mend", "Recovery", 8, "Radiant light aura cleansing wounds in prolonged boss fights.", "HEAL_BLOOM"),
            ClassSkillPreviewOption("Radiant Bastion", "Limit Break", 0, "Colossal golden dome shockwave shattering enemy ranks.", "ASTRAL_NOVA")
        )
    ),
    RUNESMITH(
        displayName = "Runesmith",
        title = "Forge Artificer",
        description = "Seismic forge hammers, rune shields, and explosive overdrive blasts.",
        startNodeId = "rs_start",
        baseHp = 152,
        baseAtk = 18,
        baseMag = 14,
        baseDef = 20,
        baseSpd = 12,
        primaryAbility = "Overdrive Anvil",
        starterSpeciesId = "stone_turtle",
        roleCategory = ClassRoleCategory.SHIELD,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Runic Hammer & Buckler",
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Overdrive Anvil", "Signature", 6, "Superheated rune-hammer detonation cracking tough shells.", "RUNE_METEOR"),
            ClassSkillPreviewOption("Runic Bulwark", "Shield", 8, "Inscribes an arcane barrier absorbing heavy boss strikes.", "GUARD_STANCE"),
            ClassSkillPreviewOption("Vulcan Crucible", "Limit Break", 0, "Tectonic hammer drop erupting molten star-iron.", "HEAVY_SUNDER")
        )
    ),
    IRON_BASTION(
        displayName = "Iron Bastion",
        title = "Titan Juggernaut",
        description = "Colossal fortress shields that crush foes with armored shockwaves.",
        startNodeId = "rs_start",
        baseHp = 176,
        baseAtk = 17,
        baseMag = 9,
        baseDef = 25,
        baseSpd = 10,
        primaryAbility = "Fortress Slam",
        starterSpeciesId = "stone_turtle",
        roleCategory = ClassRoleCategory.SHIELD,
        difficulty = ClassDifficulty.EASY,
        weaponTypeLabel = "Colossus Greatshield",
        primaryHealPercent = 0.10f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Fortress Slam", "Signature", 6, "Earth-shaking greatshield ram with 10% braced recovery.", "GUARD_STANCE"),
            ClassSkillPreviewOption("Titan Breaker", "Crush", 10, "Heavy plated slam breaking enemy attack momentum.", "HEAVY_SUNDER"),
            ClassSkillPreviewOption("Unbreakable Citadel", "Limit Break", 0, "Impenetrable iron dome followed by seismic counter-blast.", "HEAVY_SUNDER")
        )
    ),

    // ── MAGIC ───────────────────────────────────────────────────────────────
    CHRONOMANCER(
        displayName = "Chronomancer",
        title = "Starlight Weaver",
        description = "Arcane bolt volleys, blink-steps, and shattering temporal novas.",
        startNodeId = "ch_start",
        baseHp = 110,
        baseAtk = 11,
        baseMag = 24,
        baseDef = 11,
        baseSpd = 18,
        primaryAbility = "Temporal Nova",
        starterSpeciesId = "astral_owl",
        roleCategory = ClassRoleCategory.MAGIC,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Astral Pendulum Staff",
        primaryUsesMagic = true,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Temporal Nova", "Signature", 6, "Clockwork time-lightning bolt striking with massive MAG scaling.", "CHRONO_BOLT"),
            ClassSkillPreviewOption("Astral Singularity", "Burst", 12, "Collapses a miniature star onto clustered rift foes.", "ASTRAL_NOVA"),
            ClassSkillPreviewOption("Chronosphere Collapse", "Limit Break", 0, "Stops battlefield time before detonating cosmic rings.", "ASTRAL_NOVA")
        )
    ),
    PYROMANCER(
        displayName = "Pyromancer",
        title = "Solar Cataclysm",
        description = "Devastating solar flares and superheated ember detonations.",
        startNodeId = "ch_start",
        baseHp = 112,
        baseAtk = 10,
        baseMag = 26,
        baseDef = 10,
        baseSpd = 17,
        primaryAbility = "Crimson Flare",
        starterSpeciesId = "ember_lynx",
        roleCategory = ClassRoleCategory.MAGIC,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Ignis Scepter",
        primaryUsesMagic = true,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Crimson Flare", "Signature", 6, "Calls down a blazing meteoric ember sphere onto the target.", "RUNE_METEOR"),
            ClassSkillPreviewOption("Solar Surge", "AoE", 11, "Ignites an astral solar corona pulsing pure fire damage.", "ASTRAL_NOVA"),
            ClassSkillPreviewOption("Supernova Corona", "Limit Break", 0, "Twin-sun detonation scorching bosses for extreme burst.", "RUNE_METEOR")
        )
    ),
    FROSTWEAVER(
        displayName = "Frostweaver",
        title = "Glacial Oracle",
        description = "Crystalline ice spears, frost armor wards, and restorative tide mists.",
        startNodeId = "ch_start",
        baseHp = 124,
        baseAtk = 10,
        baseMag = 23,
        baseDef = 15,
        baseSpd = 16,
        primaryAbility = "Glacial Shatter",
        starterSpeciesId = "tide_drake",
        roleCategory = ClassRoleCategory.MAGIC,
        difficulty = ClassDifficulty.EASY,
        weaponTypeLabel = "Frost Prism Rod",
        primaryUsesMagic = true,
        primaryHealPercent = 0.08f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Glacial Shatter", "Signature", 6, "Rime-crystal lance burst that mends 8% HP with mist.", "CHRONO_BOLT"),
            ClassSkillPreviewOption("Rime Aegis", "Ward", 7, "Surrounds the caster with shimmering ice-crystal armor.", "GUARD_STANCE"),
            ClassSkillPreviewOption("Absolute Zero Nova", "Limit Break", 0, "Freezes the rift sky into shattering diamond starlight.", "ASTRAL_NOVA")
        )
    ),

    // ── HYBRID ──────────────────────────────────────────────────────────────
    SPELLBLADE(
        displayName = "Spellblade",
        title = "Arcane Fencer",
        description = "Seamlessly weaves enchanted runes directly into rapid scimitar strikes.",
        startNodeId = "ab_start",
        baseHp = 134,
        baseAtk = 18,
        baseMag = 19,
        baseDef = 14,
        baseSpd = 18,
        primaryAbility = "Elemental Edge",
        starterSpeciesId = "astral_owl",
        roleCategory = ClassRoleCategory.HYBRID,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Runic Scimitar",
        primaryUsesMagic = true,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Elemental Edge", "Signature", 6, "Arcane-charged scimitar slash fusing blade speed & magic.", "SLASH_ARC"),
            ClassSkillPreviewOption("Runic Bolt Parry", "Counter", 9, "Threads lightning arcs from swordtip to target.", "CHRONO_BOLT"),
            ClassSkillPreviewOption("Prismatic Blade Waltz", "Limit Break", 0, "Blinding elemental sword dance ending in astral burst.", "ASTRAL_NOVA")
        )
    ),
    SOUL_REAVER(
        displayName = "Soul Reaver",
        title = "Dusk Harvester",
        description = "Sweeping rift-scythe slashes that siphon enemy vitality to sustain yourself.",
        startNodeId = "ch_start",
        baseHp = 138,
        baseAtk = 20,
        baseMag = 17,
        baseDef = 13,
        baseSpd = 17,
        primaryAbility = "Dusk Harvest",
        starterSpeciesId = "gale_fox",
        roleCategory = ClassRoleCategory.HYBRID,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Crescent Rift Scythe",
        primaryHealPercent = 0.14f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Dusk Harvest", "Signature", 6, "Sweeping crescent scythe cleave draining 14% HP back.", "SLASH_ARC"),
            ClassSkillPreviewOption("Soul Siphon Bloom", "Drain", 9, "Converts harvested void essence into rapid regeneration.", "HEAL_BLOOM"),
            ClassSkillPreviewOption("Abyssal Crescent", "Limit Break", 0, "Cleaves space itself with a massive dark astral arc.", "ASTRAL_NOVA")
        )
    ),

    // ── SUPPORT ─────────────────────────────────────────────────────────────
    BEAST_CALLER(
        displayName = "Beast Summoner",
        title = "Esper Bondmaster",
        description = "Awakens spirit beasts for massive assist strikes and shared battle surges.",
        startNodeId = "vw_start",
        baseHp = 130,
        baseAtk = 13,
        baseMag = 20,
        baseDef = 15,
        baseSpd = 16,
        primaryAbility = "Primal Convergence",
        starterSpeciesId = "astral_owl",
        roleCategory = ClassRoleCategory.SUPPORT,
        difficulty = ClassDifficulty.MEDIUM,
        weaponTypeLabel = "Chimera Bell-Staff",
        primaryUsesMagic = true,
        primaryHealPercent = 0.12f,
        beastSynergyBonus = 0.30f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Primal Convergence", "Signature", 6, "Calls your spirit beast into an amplified strike (+30% beast power).", "BEAST_ASSIST"),
            ClassSkillPreviewOption("Spirit Sanctuary", "Support", 8, "Harmonizes beast resonance to heal 12% HP & restore focus.", "HEAL_BLOOM"),
            ClassSkillPreviewOption("Astral Pack Awakening", "Limit Break", 0, "Hero and Esper unleash an overwhelming twin surge.", "BEAST_ASSIST")
        )
    ),
    ALCHEMIST_TACTICIAN(
        displayName = "Alchemist Tactician",
        title = "Elixir Savant",
        description = "Hurls volatile ether flasks while brewing instant restorative tonics mid-battle.",
        startNodeId = "vw_start",
        baseHp = 132,
        baseAtk = 14,
        baseMag = 19,
        baseDef = 15,
        baseSpd = 19,
        primaryAbility = "Alkahest Blast",
        starterSpeciesId = "tide_drake",
        roleCategory = ClassRoleCategory.SUPPORT,
        difficulty = ClassDifficulty.HARD,
        weaponTypeLabel = "Aether Flask-Cane",
        primaryUsesMagic = true,
        primaryHealPercent = 0.20f,
        skillPreviewOptions = listOf(
            ClassSkillPreviewOption("Alkahest Blast", "Signature", 6, "Alchemical vial detonation that simultaneously heals 20% HP.", "HEAL_BLOOM"),
            ClassSkillPreviewOption("Volatile Crucible", "Tactical", 9, "Throws pressurized ember catalyst flasks across the field.", "RUNE_METEOR"),
            ClassSkillPreviewOption("Philosopher's Magnum", "Limit Break", 0, "Transmutes the battlefield into golden restorative starlight.", "ASTRAL_NOVA")
        )
    );

    companion object {
        private val byName: Map<String, HeroClass> = entries.associateBy { it.name }
        fun fromRaw(raw: String): HeroClass = byName[raw] ?: AETHERBLADE
    }
}

enum class TownDayPhase(val displayName: String, val subtitle: String) {
    MORNING("Morning", "Fresh hearth smoke & market chatter"),
    AFTERNOON("Afternoon", "Sunlit training & bustling guild plaza"),
    EVENING("Evening", "Lantern-lit tavern tales & forge embers"),
    NIGHT("Night", "Starlit observatory & quiet patrols");

    fun next(): TownDayPhase = when (this) {
        MORNING -> AFTERNOON
        AFTERNOON -> EVENING
        EVENING -> NIGHT
        NIGHT -> MORNING
    }

    companion object {
        private val byName: Map<String, TownDayPhase> = entries.associateBy { it.name }
        fun fromRaw(raw: String): TownDayPhase = byName[raw] ?: MORNING
    }
}

enum class CreatureElement(val displayName: String) {
    EMBER("Ember"),
    TIDE("Tide"),
    GALE("Gale"),
    STONE("Stone"),
    ASTRAL("Astral");

    companion object {
        private val byName: Map<String, CreatureElement> = entries.associateBy { it.name }
        fun fromRaw(raw: String): CreatureElement = byName[raw] ?: EMBER
    }
}

enum class LogCategory {
    TOWN, DUNGEON, ARENA, PROFESSION, CREATURE;

    companion object {
        private val byName: Map<String, LogCategory> = entries.associateBy { it.name }
        fun fromRaw(raw: String): LogCategory = byName[raw] ?: TOWN
    }
}

enum class ProfessionType(
    val displayName: String,
    val masterName: String,
    val trainerName: String,
    val specialty: String
) {
    BLACKSMITHING(
        displayName = "Blacksmithing",
        masterName = "Master Bram",
        trainerName = "Guild Apprentice Tor",
        specialty = "Forge stronger weapons & Power Spheres"
    ),
    ALCHEMY(
        displayName = "Alchemy",
        masterName = "Elder Lyra",
        trainerName = "Herbalist Miri",
        specialty = "Brew healing Elixirs & Mana Spheres"
    ),
    RUNE_INSCRIPTION(
        displayName = "Rune-Inscription",
        masterName = "Archivist Vesper",
        trainerName = "Scribe Fenn",
        specialty = "Inscribe Charms & Key Spheres"
    ),
    BEAST_TAMING(
        displayName = "Beast-Taming",
        masterName = "Keeper Pippa",
        trainerName = "Outrider Zane",
        specialty = "Deepen companion bonds & Ability Spheres"
    )
}

@Keep
@IgnoreExtraProperties
data class HeroProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val heroName: String = "Adventurer",
    val heroClass: String = HeroClass.AETHERBLADE.name,
    val level: Long = 1L,
    val xp: Long = 0L,
    val ap: Long = 0L,
    val sphereLevels: Long = 2L,
    val gold: Long = 120L,
    val powerSpheres: Long = 3L,
    val manaSpheres: Long = 2L,
    val abilitySpheres: Long = 1L,
    val keySpheres: Long = 1L,
    val activeNodeId: String = "ab_start",
    val unlockedNodeIds: List<String> = listOf("ab_start"),
    val townTier: Long = 1L,
    val townDayPhase: String = TownDayPhase.MORNING.name,
    val dungeonsCleared: Long = 0L,
    val arenaRating: Long = 1000L,
    val arenaWins: Long = 0L,
    val activeCreatureId: String = "",
    val blacksmithXp: Long = 0L,
    val alchemyXp: Long = 0L,
    val runeXp: Long = 0L,
    val tamingXp: Long = 0L,
    val potionsCount: Long = 2L,
    val weaponTier: Long = 1L,
    val charmTier: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun heroClassEnum(): HeroClass = HeroClass.fromRaw(heroClass)
    fun dayPhaseEnum(): TownDayPhase = TownDayPhase.fromRaw(townDayPhase)
}

@Keep
@IgnoreExtraProperties
data class VillagerMemory(
    @DocumentId val id: String = "",
    val userId: String = "",
    val villagerName: String = "",
    val role: String = "",
    val affinity: Long = 10L,
    val lastChoiceSummary: String = "",
    val memoryNotes: List<String> = emptyList(),
    val lastDialogue: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AetherCreature(
    @DocumentId val id: String = "",
    val userId: String = "",
    val speciesId: String = "",
    val customName: String = "",
    val epithet: String = "",
    val element: String = CreatureElement.EMBER.name,
    val lore: String = "",
    val personality: String = "",
    val level: Long = 1L,
    val bond: Long = 20L,
    val baseAtk: Long = 15L,
    val baseDef: Long = 12L,
    val baseSpd: Long = 14L,
    val abilityName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun elementEnum(): CreatureElement = CreatureElement.fromRaw(element)
}

@Keep
@IgnoreExtraProperties
data class AdventureLogEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = LogCategory.TOWN.name,
    val title: String = "",
    val narration: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): LogCategory = LogCategory.fromRaw(category)
}
