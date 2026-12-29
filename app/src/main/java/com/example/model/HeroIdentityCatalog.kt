package com.example.model

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

enum class HeroGender(
    val id: String,
    val displayName: String,
    val titlePrefix: String,
    val silhouetteNote: String
) {
    FEMALE(
        id = "female",
        displayName = "Female",
        titlePrefix = "Lady",
        silhouetteNote = "Valkyrie diadem trim & luminous rim silhouette"
    ),
    MALE(
        id = "male",
        displayName = "Male",
        titlePrefix = "Sir",
        silhouetteNote = "Vanguard pauldron crest & bold shadowed jawline frame"
    );

    companion object {
        private val byId: Map<String, HeroGender> = entries.associateBy { it.id }

        internal fun fromId(id: String): HeroGender? = byId[id]

        fun token(gender: HeroGender): String = "gender_${gender.id}"

        fun fromTokens(tokens: List<String>, fallbackSeed: String = ""): HeroGender {
            val found = tokens.firstOrNull { it.startsWith("gender_") }?.removePrefix("gender_")
            if (found != null) {
                return byId[found] ?: MALE
            }
            return if ((fallbackSeed.hashCode() and 0x7FFFFFFF) % 2 == 0) MALE else FEMALE
        }
    }
}

enum class HeroRace(
    val id: String,
    val displayName: String,
    val homeland: String,
    val description: String,
    val bonusSummary: String,
    val hpBonus: Int,
    val atkBonus: Int,
    val magBonus: Int,
    val defBonus: Int,
    val spdBonus: Int,
    @DrawableRes val portraitResId: Int
) {
    HUMAN(
        id = "human",
        displayName = "Human",
        homeland = "Oakhaven Hearthborn",
        description = "Resourceful pioneers equally adept with steel, lantern-lore, and forged charms.",
        bonusSummary = "+10 HP, +2 ATK, +2 DEF",
        hpBonus = 10,
        atkBonus = 2,
        magBonus = 0,
        defBonus = 2,
        spdBonus = 0,
        portraitResId = R.drawable.img_race_human_1797841010328
    ),
    SYLVAN_ELF(
        id = "elf",
        displayName = "Sylvan Elf",
        homeland = "Starleaf Eldarin",
        description = "Keen-eyed scholars attuned to spirit beasts, swift steps, and weaving starlight.",
        bonusSummary = "+3 MAG, +3 SPD",
        hpBonus = 0,
        atkBonus = 0,
        magBonus = 3,
        defBonus = 0,
        spdBonus = 3,
        portraitResId = R.drawable.img_race_elf_1797841012653
    ),
    IRONHEART_DWARF(
        id = "dwarf",
        displayName = "Ironheart Dwarf",
        homeland = "Deepforge Stout",
        description = "Unbreakable anvil-masters from the ember vaults who shrug off heavy blows.",
        bonusSummary = "+18 HP, +2 ATK, +3 DEF",
        hpBonus = 18,
        atkBonus = 2,
        magBonus = 0,
        defBonus = 3,
        spdBonus = 0,
        portraitResId = R.drawable.img_race_dwarf_1797841012248
    ),
    DRAKKIN(
        id = "drakkin",
        displayName = "Drakkin",
        homeland = "Emberscale Kin",
        description = "Horned dragon-blooded duelists whose radiant fury empowers every finishing strike.",
        bonusSummary = "+8 HP, +4 ATK, +1 MAG",
        hpBonus = 8,
        atkBonus = 4,
        magBonus = 1,
        defBonus = 0,
        spdBonus = 0,
        portraitResId = R.drawable.img_race_drakkin_1797841009519
    ),
    STARBOUND_ASTRALI(
        id = "astrali",
        displayName = "Starbound Astrali",
        homeland = "Nebula Wispborn",
        description = "Luminous celestial wanderers carrying floating rune halos and ancient astral resonance.",
        bonusSummary = "+5 MAG, +2 SPD",
        hpBonus = 0,
        atkBonus = 0,
        magBonus = 5,
        defBonus = 0,
        spdBonus = 2,
        portraitResId = R.drawable.img_race_astrali_1797841013531
    );

    companion object {
        private val byId: Map<String, HeroRace> = entries.associateBy { it.id }

        internal fun fromId(id: String): HeroRace? = byId[id]

        fun token(race: HeroRace): String = "race_${race.id}"

        fun fromTokens(tokens: List<String>, fallbackSeed: String = ""): HeroRace {
            val found = tokens.firstOrNull { it.startsWith("race_") }?.removePrefix("race_")
            if (found != null) {
                return byId[found] ?: HUMAN
            }
            val idx = (fallbackSeed.hashCode() and 0x7FFFFFFF) % entries.size
            return entries[idx]
        }
    }
}

enum class PortraitFrameStyle(val label: String) {
    CREST_SHIELD("Crest Shield"),
    ARCANE_OCTAGON("Arcane Octagon"),
    ROYAL_DIAMOND("Royal Diamond"),
    GUILD_CIRCLE("Hearth Circle")
}

enum class DistinguishingMark(val label: String) {
    NONE("Clean"),
    CHEEK_RUNE("Cheek Sigil"),
    BROW_STAR("Starlight Mark"),
    BATTLE_SCAR("Duelist Scar"),
    EMBER_FRECKLES("Ember Flecks"),
    AURA_HALO("Twin Halo")
}

enum class HeroCloakStyle(val label: String, val tagline: String) {
    NOMAD_CLOAK("Nomad Cloak", "Weathered rain scarf & compass clasp"),
    VANGUARD_MANTLE("Vanguard Mantle", "Winged shoulder guards & crest collar"),
    ASTRAL_VESTMENT("Astral Vestment", "Flowing starlight stole & celestial beads"),
    EMBER_PLATE("Ember Plate", "Forged brass gorget & glowing seams")
}

data class CharacterAppearanceCustom(
    val primaryAccentIndex: Int = 0,
    val secondaryAccentIndex: Int = 1,
    val frameStyle: PortraitFrameStyle = PortraitFrameStyle.CREST_SHIELD,
    val distinguishingMark: DistinguishingMark = DistinguishingMark.BROW_STAR,
    val cloakStyle: HeroCloakStyle = HeroCloakStyle.NOMAD_CLOAK,
    val hueShiftDegrees: Float = 0f,
    val brightnessShift: Float = 0f,
    val contrastFactor: Float = 1.02f,
    val constellationCount: Int = 5
)

data class CharacterAppearanceDna(
    val seedCode: String,
    val race: HeroRace,
    val gender: HeroGender,
    val heroClass: HeroClass,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val hueShiftDegrees: Float,
    val brightnessShift: Float,
    val contrastFactor: Float,
    val frameStyle: PortraitFrameStyle,
    val distinguishingMark: DistinguishingMark,
    val cloakStyle: HeroCloakStyle = HeroCloakStyle.NOMAD_CLOAK,
    val constellationCount: Int,
    val signatureFinisherTitle: String,
    val uniqueLookSummary: String
)

object HeroIdentityCatalog {

    val accentPalette = listOf(
        Color(0xFFF3C65F), // Guild Gold
        Color(0xFF4BE2EC), // Aether Cyan
        Color(0xFFB58BFF), // Amethyst Arcane
        Color(0xFFFF7A6B), // Ember Coral
        Color(0xFF5EE2A0), // Emerald Sage
        Color(0xFFFFB347), // Amber Sun
        Color(0xFF7BB8FF), // Cobalt Frost
        Color(0xFFF48FB1), // Rose Quartz
        Color(0xFFD4E157), // Verdant Lime
        Color(0xFFE0A96D)  // Bronze Relic
    )

    val secondaryPalette = listOf(
        Color(0xFF2CC2D5),
        Color(0xFFE5A93B),
        Color(0xFF9162F0),
        Color(0xFFE65C50),
        Color(0xFF3CB878),
        Color(0xFF5E96FF),
        Color(0xFFF06292),
        Color(0xFFFFD54F)
    )

    private val finisherAdjectives = listOf(
        "Solar", "Astral", "Obsidian", "Crimson", "Tempest", "Verdant",
        "Starlight", "Cobalt", "Ember", "Dawnbreak", "Lunar", "Chrono",
        "Radiant", "Phantom", "Iron", "Gilded"
    )

    private val finisherNouns = mapOf(
        HeroClass.AETHERBLADE to listOf("Cleaver", "Sovereign Slash", "Vanguard Edge", "Horizon Rend"),
        HeroClass.SHADOW_ASSASSIN to listOf("Phantom Fang", "Nightfall Blitz", "Umbral Edge", "Mirage Cut"),
        HeroClass.BERSERKER to listOf("Skullsplitter", "Bloodiron Cleave", "Riftbreaker", "Fury Maul"),
        HeroClass.DRAGOON to listOf("Wyrmdive", "Skypiercer", "Dragonspire", "Comet Lance"),
        HeroClass.VERDANT_WARDEN to listOf("Briar Tempest", "Gale Volley", "Emerald Surge", "Thornflare"),
        HeroClass.SPELLGUNNER to listOf("Hexfire Volley", "Aether Deadeye", "Magnum Flash", "Spark Barrage"),
        HeroClass.STARFALL_ARCHER to listOf("Comet Piercer", "Astral Snipe", "Starlight Arrow", "Dawnseeker"),
        HeroClass.AEGIS_PALADIN to listOf("Sanctum Aegis", "Dawnwall", "Sunmace Vow", "Radiant Guard"),
        HeroClass.RUNESMITH to listOf("Titan Anvil", "Forge Cataclysm", "Runebreaker", "Seismic Hammer"),
        HeroClass.IRON_BASTION to listOf("Citadel Ram", "Ironclad Slam", "Fortress Shock", "Juggernaut"),
        HeroClass.CHRONOMANCER to listOf("Singularity", "Eclipse Nova", "Chronos Rupture", "Starfall"),
        HeroClass.PYROMANCER to listOf("Solar Flare", "Ignis Corona", "Inferno Burst", "Cinderstorm"),
        HeroClass.FROSTWEAVER to listOf("Glacial Lance", "Zero Shatter", "Rime Lotus", "Tidal Frost"),
        HeroClass.SPELLBLADE to listOf("Runic Waltz", "Arcane Edge", "Prismatic Cut", "Ether Flash"),
        HeroClass.SOUL_REAVER to listOf("Dusk Harvest", "Crescent Reap", "Void Siphon", "Twilight Scythe"),
        HeroClass.BEAST_CALLER to listOf("Primal Surge", "Esper Roar", "Chimera Call", "Soul Bond"),
        HeroClass.ALCHEMIST_TACTICIAN to listOf("Alkahest", "Magnum Opus", "Elixir Nova", "Crucible Flash")
    )

    val sampleNames = listOf(
        "Aldric", "Lyra", "Kaelen", "Sera", "Rowan", "Tamsin", "Orion", "Vesper",
        "Aurelia", "Dorian", "Freya", "Riven", "Mireille", "Lucian", "Elowen", "Zarek"
    )

    private fun positiveHash(raw: String): Int = raw.hashCode() and 0x7FFFFFFF

    fun generateUniqueSeedCode(heroName: String = ""): String {
        val uuid = UUID.randomUUID()
        val rawMix = ("$uuid-$heroName-${System.nanoTime()}").hashCode().toLong()
        val combined = (uuid.mostSignificantBits xor uuid.leastSignificantBits xor (rawMix shl 16))
        return "seed_" + java.lang.Long.toHexString(combined).takeLast(8).padStart(8, '0')
    }

    fun extractOrCreateSeed(tokens: List<String>, hero: HeroProfile): String {
        val existing = tokens.firstOrNull { it.startsWith("seed_") }
        if (existing != null && existing.length >= 9) return existing
        val deterministic = positiveHash(hero.userId + ":" + hero.heroName + ":" + hero.heroClass)
            .toString(16)
            .padStart(8, '0')
            .take(8)
        return "seed_$deterministic"
    }

    fun buildTokens(
        existingTokens: List<String>,
        race: HeroRace,
        gender: HeroGender,
        seedToken: String
    ): List<String> {
        val cleaned = existingTokens.filterNot {
            it.startsWith("race_") || it.startsWith("gender_") || it.startsWith("seed_")
        }
        return HeroProfileTokenGuard.mergeTokens(
            existing = cleaned,
            additions = listOf(
                HeroRace.token(race),
                HeroGender.token(gender),
                seedToken
            )
        )
    }

    fun resolveDna(
        hero: HeroProfile,
        custom: CharacterAppearanceCustom? = null
    ): CharacterAppearanceDna {
        val fallbackSeed = "${hero.userId}:${hero.heroName}:${hero.heroClass}"
        var rawRace: String? = null
        var rawGender: String? = null
        var rawSeed: String? = null
        for (token in hero.unlockedNodeIds) {
            when {
                rawRace == null && token.startsWith("race_") -> rawRace = token.removePrefix("race_")
                rawGender == null && token.startsWith("gender_") -> rawGender = token.removePrefix("gender_")
                rawSeed == null && token.startsWith("seed_") && token.length >= 9 -> rawSeed = token
            }
            if (rawRace != null && rawGender != null && rawSeed != null) break
        }
        val race = if (rawRace != null) {
            HeroRace.fromId(rawRace) ?: HeroRace.HUMAN
        } else {
            HeroRace.entries[positiveHash(fallbackSeed) % HeroRace.entries.size]
        }
        val gender = if (rawGender != null) {
            HeroGender.fromId(rawGender) ?: HeroGender.MALE
        } else {
            if (positiveHash(fallbackSeed) % 2 == 0) HeroGender.MALE else HeroGender.FEMALE
        }
        val seedCode = rawSeed ?: ("seed_" + positiveHash(fallbackSeed).toString(16).padStart(8, '0').take(8))
        return resolveDnaFromParts(
            seedCode = seedCode,
            race = race,
            gender = gender,
            heroClass = hero.heroClassEnum(),
            heroName = hero.heroName,
            custom = custom
        )
    }

    fun customFromSeed(seedCode: String, race: HeroRace, gender: HeroGender, heroClass: HeroClass, heroName: String): CharacterAppearanceCustom {
        val mix1 = positiveHash("${seedCode}_${heroName}_${race.id}_${gender.id}_1")
        val mix2 = positiveHash("${seedCode}_${heroClass.name}_${gender.id}_2")
        val mix3 = positiveHash("${seedCode}_${race.id}_3")
        val pIdx = mix1 % accentPalette.size
        var sIdx = mix2 % secondaryPalette.size
        if (accentPalette[pIdx] == secondaryPalette[sIdx]) {
            sIdx = (sIdx + 3) % secondaryPalette.size
        }
        return CharacterAppearanceCustom(
            primaryAccentIndex = pIdx,
            secondaryAccentIndex = sIdx,
            frameStyle = PortraitFrameStyle.entries[mix1 % PortraitFrameStyle.entries.size],
            distinguishingMark = DistinguishingMark.entries[mix2 % DistinguishingMark.entries.size],
            cloakStyle = HeroCloakStyle.entries[mix3 % HeroCloakStyle.entries.size],
            hueShiftDegrees = ((mix1 % 53) - 26).toFloat(),
            brightnessShift = ((mix2 % 23) - 11).toFloat(),
            contrastFactor = 0.94f + ((mix3 % 18) / 100f),
            constellationCount = 3 + (mix3 % 5)
        )
    }

    fun resolveDnaFromParts(
        seedCode: String,
        race: HeroRace,
        gender: HeroGender,
        heroClass: HeroClass,
        heroName: String,
        custom: CharacterAppearanceCustom? = null
    ): CharacterAppearanceDna {
        val mix1 = positiveHash("${seedCode}_${heroName}_${race.id}_${gender.id}_1")
        val mix2 = positiveHash("${seedCode}_${heroClass.name}_${gender.id}_2")
        val mix3 = positiveHash("${seedCode}_${race.id}_3")

        val primary = if (custom != null) {
            accentPalette[custom.primaryAccentIndex.coerceIn(0, accentPalette.lastIndex)]
        } else {
            accentPalette[mix1 % accentPalette.size]
        }
        val secondary = if (custom != null) {
            secondaryPalette[custom.secondaryAccentIndex.coerceIn(0, secondaryPalette.lastIndex)]
        } else {
            var s = secondaryPalette[mix2 % secondaryPalette.size]
            if (s == primary) s = secondaryPalette[(mix2 + 3) % secondaryPalette.size]
            s
        }

        val hueShift = custom?.hueShiftDegrees?.coerceIn(-36f, 36f) ?: ((mix1 % 53) - 26).toFloat()
        val brightness = custom?.brightnessShift?.coerceIn(-20f, 20f) ?: ((mix2 % 23) - 11).toFloat()
        val contrast = custom?.contrastFactor?.coerceIn(0.86f, 1.24f) ?: (0.94f + ((mix3 % 18) / 100f))
        val frame = custom?.frameStyle ?: PortraitFrameStyle.entries[mix1 % PortraitFrameStyle.entries.size]
        val mark = custom?.distinguishingMark ?: DistinguishingMark.entries[mix2 % DistinguishingMark.entries.size]
        val cloak = custom?.cloakStyle ?: HeroCloakStyle.entries[mix3 % HeroCloakStyle.entries.size]
        val stars = custom?.constellationCount?.coerceIn(0, 7) ?: (3 + (mix3 % 5))

        val adj = finisherAdjectives[mix1 % finisherAdjectives.size]
        val nouns = finisherNouns[heroClass] ?: listOf("Aether Finisher")
        val noun = nouns[mix2 % nouns.size]
        val finisherTitle = "$adj $noun"

        val idDisplay = seedCode.removePrefix("seed_").uppercase()
        val markText = if (mark == DistinguishingMark.NONE) cloak.label else "${mark.label} • ${cloak.label}"
        val summary = "${gender.displayName} ${race.displayName} • $markText • #$idDisplay"

        return CharacterAppearanceDna(
            seedCode = seedCode,
            race = race,
            gender = gender,
            heroClass = heroClass,
            primaryAccent = primary,
            secondaryAccent = secondary,
            hueShiftDegrees = hueShift,
            brightnessShift = brightness,
            contrastFactor = contrast,
            frameStyle = frame,
            distinguishingMark = mark,
            cloakStyle = cloak,
            constellationCount = stars,
            signatureFinisherTitle = finisherTitle,
            uniqueLookSummary = summary
        )
    }
}

/**
 * Persists the player's explicit visual Character Creation choices (accent palette, cloak trim,
 * distinguishing mark, frame shape, lighting sliders, orbit stars) per account/guest.
 */
object CharacterAppearanceBus {
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    fun notifyChanged() {
        _revision.value += 1
    }
}

class CharacterAppearanceStore(context: Context, private val userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "riftborn_appearance_${userId.ifBlank { "guest" }}",
        Context.MODE_PRIVATE
    )

    fun save(custom: CharacterAppearanceCustom) {
        prefs.edit()
            .putBoolean(KEY_HAS_CUSTOM, true)
            .putInt(KEY_PRIMARY, custom.primaryAccentIndex)
            .putInt(KEY_SECONDARY, custom.secondaryAccentIndex)
            .putString(KEY_FRAME, custom.frameStyle.name)
            .putString(KEY_MARK, custom.distinguishingMark.name)
            .putString(KEY_CLOAK, custom.cloakStyle.name)
            .putFloat(KEY_HUE, custom.hueShiftDegrees)
            .putFloat(KEY_BRIGHTNESS, custom.brightnessShift)
            .putFloat(KEY_CONTRAST, custom.contrastFactor)
            .putInt(KEY_STARS, custom.constellationCount)
            .apply()
        CharacterAppearanceBus.notifyChanged()
    }

    fun load(): CharacterAppearanceCustom? {
        if (!prefs.getBoolean(KEY_HAS_CUSTOM, false)) return null
        return CharacterAppearanceCustom(
            primaryAccentIndex = prefs.getInt(KEY_PRIMARY, 0).coerceIn(0, HeroIdentityCatalog.accentPalette.lastIndex),
            secondaryAccentIndex = prefs.getInt(KEY_SECONDARY, 1).coerceIn(0, HeroIdentityCatalog.secondaryPalette.lastIndex),
            frameStyle = PortraitFrameStyle.entries.firstOrNull { it.name == prefs.getString(KEY_FRAME, null) }
                ?: PortraitFrameStyle.CREST_SHIELD,
            distinguishingMark = DistinguishingMark.entries.firstOrNull { it.name == prefs.getString(KEY_MARK, null) }
                ?: DistinguishingMark.NONE,
            cloakStyle = HeroCloakStyle.entries.firstOrNull { it.name == prefs.getString(KEY_CLOAK, null) }
                ?: HeroCloakStyle.NOMAD_CLOAK,
            hueShiftDegrees = prefs.getFloat(KEY_HUE, 0f).coerceIn(-36f, 36f),
            brightnessShift = prefs.getFloat(KEY_BRIGHTNESS, 0f).coerceIn(-20f, 20f),
            contrastFactor = prefs.getFloat(KEY_CONTRAST, 1.02f).coerceIn(0.86f, 1.24f),
            constellationCount = prefs.getInt(KEY_STARS, 5).coerceIn(0, 7)
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
        CharacterAppearanceBus.notifyChanged()
    }

    companion object {
        private const val KEY_HAS_CUSTOM = "has_custom"
        private const val KEY_PRIMARY = "primary_idx"
        private const val KEY_SECONDARY = "secondary_idx"
        private const val KEY_FRAME = "frame_style"
        private const val KEY_MARK = "mark_style"
        private const val KEY_CLOAK = "cloak_style"
        private const val KEY_HUE = "hue_shift"
        private const val KEY_BRIGHTNESS = "brightness_shift"
        private const val KEY_CONTRAST = "contrast_factor"
        private const val KEY_STARS = "constellation_count"
    }
}
