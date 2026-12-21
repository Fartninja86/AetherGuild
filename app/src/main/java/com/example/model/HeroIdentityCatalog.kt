package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import java.util.UUID
import kotlin.math.abs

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
        fun token(gender: HeroGender): String = "gender_${gender.id}"

        fun fromTokens(tokens: List<String>, fallbackSeed: String = ""): HeroGender {
            val found = tokens.firstOrNull { it.startsWith("gender_") }?.removePrefix("gender_")
            if (found != null) {
                return entries.firstOrNull { it.id == found } ?: MALE
            }
            return if (abs(fallbackSeed.hashCode()) % 2 == 0) MALE else FEMALE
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
        description = "Resourceful guild pioneers equally adept with steel, lantern-lore, and forged charms.",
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
        description = "Keen-eyed forest scholars attuned to spirit beasts, swift steps, and weaving starlight.",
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
        fun token(race: HeroRace): String = "race_${race.id}"

        fun fromTokens(tokens: List<String>, fallbackSeed: String = ""): HeroRace {
            val found = tokens.firstOrNull { it.startsWith("race_") }?.removePrefix("race_")
            if (found != null) {
                return entries.firstOrNull { it.id == found } ?: HUMAN
            }
            val idx = abs(fallbackSeed.hashCode()) % entries.size
            return entries[idx]
        }
    }
}

enum class PortraitFrameStyle {
    CREST_SHIELD,
    ARCANE_OCTAGON,
    ROYAL_DIAMOND,
    GUILD_CIRCLE
}

enum class DistinguishingMark(val label: String) {
    CHEEK_RUNE("Cheek Sigil"),
    BROW_STAR("Starlight Mark"),
    BATTLE_SCAR("Duelist Scar"),
    EMBER_FRECKLES("Ember Flecks"),
    AURA_HALO("Twin Halo Orbit")
}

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
    val constellationCount: Int,
    val signatureFinisherTitle: String,
    val uniqueLookSummary: String
)

object HeroIdentityCatalog {

    private val accentPalette = listOf(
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

    private val secondaryPalette = listOf(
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
        HeroClass.CHRONOMANCER to listOf("Singularity", "Eclipse Nova", "Chronos Rupture", "Starfall"),
        HeroClass.VERDANT_WARDEN to listOf("Briar Tempest", "Gale Volley", "Emerald Surge", "Thornflare"),
        HeroClass.RUNESMITH to listOf("Titan Anvil", "Forge Cataclysm", "Runebreaker", "Seismic Hammer")
    )

    fun generateUniqueSeedCode(heroName: String = ""): String {
        val raw = "${UUID.randomUUID()}-$heroName-${System.nanoTime()}"
        val h1 = raw.hashCode()
        val h2 = UUID.randomUUID().toString().hashCode()
        val combined = ((h1.toLong() shl 32) xor (h2.toLong() and 0xFFFFFFFFL))
        return "seed_" + java.lang.Long.toHexString(combined).takeLast(8).padStart(8, '0')
    }

    fun extractOrCreateSeed(tokens: List<String>, hero: HeroProfile): String {
        val existing = tokens.firstOrNull { it.startsWith("seed_") }
        if (existing != null && existing.length >= 9) return existing
        val deterministic = abs((hero.userId + ":" + hero.heroName + ":" + hero.heroClass).hashCode())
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
        return (cleaned + listOf(
            HeroRace.token(race),
            HeroGender.token(gender),
            seedToken
        )).distinct().take(120)
    }

    fun resolveDna(
        hero: HeroProfile
    ): CharacterAppearanceDna {
        val fallbackSeed = "${hero.userId}:${hero.heroName}:${hero.heroClass}"
        val race = HeroRace.fromTokens(hero.unlockedNodeIds, fallbackSeed)
        val gender = HeroGender.fromTokens(hero.unlockedNodeIds, fallbackSeed)
        val seedCode = extractOrCreateSeed(hero.unlockedNodeIds, hero)
        return resolveDnaFromParts(
            seedCode = seedCode,
            race = race,
            gender = gender,
            heroClass = hero.heroClassEnum(),
            heroName = hero.heroName
        )
    }

    fun resolveDnaFromParts(
        seedCode: String,
        race: HeroRace,
        gender: HeroGender,
        heroClass: HeroClass,
        heroName: String
    ): CharacterAppearanceDna {
        // Multi-round mixing so even tiny seed changes yield completely distinct visuals
        val mix1 = abs("${seedCode}_${heroName}_${race.id}_${gender.id}_1".hashCode())
        val mix2 = abs("${seedCode}_${heroClass.name}_${gender.id}_2".hashCode())
        val mix3 = abs("${seedCode}_${race.id}_3".hashCode())

        val primary = accentPalette[mix1 % accentPalette.size]
        var secondary = secondaryPalette[mix2 % secondaryPalette.size]
        if (secondary == primary) {
            secondary = secondaryPalette[(mix2 + 3) % secondaryPalette.size]
        }

        // Shift hue up to +-26 deg, brightness +-12, subtle contrast variation so no 2 characters share exact palette
        val hueShift = ((mix1 % 53) - 26).toFloat()
        val brightness = ((mix2 % 23) - 11).toFloat()
        val contrast = 0.94f + ((mix3 % 18) / 100f)

        val frame = PortraitFrameStyle.entries[mix1 % PortraitFrameStyle.entries.size]
        val mark = DistinguishingMark.entries[mix2 % DistinguishingMark.entries.size]
        val stars = 3 + (mix3 % 5)

        val adj = finisherAdjectives[mix1 % finisherAdjectives.size]
        val nouns = finisherNouns[heroClass] ?: listOf("Aether Finisher")
        val noun = nouns[mix2 % nouns.size]
        val finisherTitle = "$adj $noun"

        val idDisplay = seedCode.removePrefix("seed_").uppercase()
        val summary = "${gender.displayName} ${race.displayName} • ${mark.label} • Crest #$idDisplay"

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
            constellationCount = stars,
            signatureFinisherTitle = finisherTitle,
            uniqueLookSummary = summary
        )
    }
}
