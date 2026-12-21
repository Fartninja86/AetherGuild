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
    val starterSpeciesId: String
) {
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
        starterSpeciesId = "ember_lynx"
    ),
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
        starterSpeciesId = "astral_owl"
    ),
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
        starterSpeciesId = "gale_fox"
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
        starterSpeciesId = "stone_turtle"
    );

    companion object {
        fun fromRaw(raw: String): HeroClass =
            entries.firstOrNull { it.name == raw } ?: AETHERBLADE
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
        fun fromRaw(raw: String): TownDayPhase =
            entries.firstOrNull { it.name == raw } ?: MORNING
    }
}

enum class CreatureElement(val displayName: String) {
    EMBER("Ember"),
    TIDE("Tide"),
    GALE("Gale"),
    STONE("Stone"),
    ASTRAL("Astral");

    companion object {
        fun fromRaw(raw: String): CreatureElement =
            entries.firstOrNull { it.name == raw } ?: EMBER
    }
}

enum class LogCategory {
    TOWN, DUNGEON, ARENA, PROFESSION, CREATURE;

    companion object {
        fun fromRaw(raw: String): LogCategory =
            entries.firstOrNull { it.name == raw } ?: TOWN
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
