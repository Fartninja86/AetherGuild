package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold

enum class GearPerkId(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val unlockRequirementLabel: String,
    val hpBonus: Int = 0,
    val atkBonus: Int = 0,
    val magBonus: Int = 0,
    val defBonus: Int = 0,
    val spdBonus: Int = 0,
    val cooldownScale: Float = 1f,
    val lifestealOnHitPct: Float = 0f,
    val periodicRegenPct: Float = 0f,
    val dashShockwaveMultiplier: Float = 0f,
    val emberBurnDamageBonus: Int = 0,
    val beastBoostBonus: Float = 0f
) {
    CRIMSON_FANG(
        id = "perk_vampiric",
        title = "Crimson Fang",
        subtitle = "Weapon Lifesteal Sigil",
        description = "+4 ATK and every Strike restores 4% Max HP in combat.",
        unlockRequirementLabel = "Temper Weapon to Tier 2+",
        atkBonus = 4,
        lifestealOnHitPct = 0.04f
    ),
    CHRONO_GALVANIZER(
        id = "perk_haste",
        title = "Chrono Galvanizer",
        subtitle = "Haste Coil Charm",
        description = "+4 SPD and cuts Dash, Skill & Beast cooldowns by 25%.",
        unlockRequirementLabel = "Inscribe Aether Charm to Tier 2+",
        spdBonus = 4,
        cooldownScale = 0.75f
    ),
    THUNDERSTEP_COIL(
        id = "perk_shockwave",
        title = "Thunderstep Coil",
        subtitle = "Kinetic Dash Core",
        description = "+3 ATK, +3 SPD and Dodge Dash unleashes an AoE shockwave on nearby foes.",
        unlockRequirementLabel = "Clear at least 1 Dungeon Floor",
        atkBonus = 3,
        spdBonus = 3,
        dashShockwaveMultiplier = 0.85f
    ),
    SEARING_BRAND(
        id = "perk_emberburn",
        title = "Searing Brand",
        subtitle = "Ember Resonance Edge",
        description = "+6 ATK, +4 MAG and Strikes ignite enemies with Ember burn ticks.",
        unlockRequirementLabel = "Win 1 Arena Duel or Clear 2 Quests",
        atkBonus = 6,
        magBonus = 4,
        emberBurnDamageBonus = 8
    ),
    BASTION_WARD(
        id = "perk_aegis",
        title = "Bastion Ward",
        subtitle = "Sovereign Sentinel Crest",
        description = "+30 Max HP, +8 DEF and regenerates 3% Max HP every 4s in battle.",
        unlockRequirementLabel = "Complete 2 Guild Quests",
        hpBonus = 30,
        defBonus = 8,
        periodicRegenPct = 0.03f
    ),
    PACK_ALPHA(
        id = "perk_beastbond",
        title = "Pack Alpha Crest",
        subtitle = "Sanctuary Synergy Harness",
        description = "+24 Max HP and boosts Companion Assist damage & healing by +35%.",
        unlockRequirementLabel = "Evolve a Beast to Ascended or Own 2+ Beasts",
        hpBonus = 24,
        beastBoostBonus = 0.35f
    );

    companion object {
        fun fromId(id: String?): GearPerkId? = entries.firstOrNull { it.id == id }
    }
}

enum class BeastEvolutionTier(
    val tierNumber: Int,
    val label: String,
    val epithetTag: String,
    val requiredBond: Long,
    val atkGain: Long,
    val defGain: Long,
    val spdGain: Long,
    val goldCost: Long
) {
    BASELINE(
        tierNumber = 1,
        label = "Tier I • Kin",
        epithetTag = "",
        requiredBond = 0L,
        atkGain = 0L,
        defGain = 0L,
        spdGain = 0L,
        goldCost = 0L
    ),
    ASCENDED(
        tierNumber = 2,
        label = "Tier II • Ascended",
        epithetTag = "[Ascended]",
        requiredBond = 50L,
        atkGain = 6L,
        defGain = 5L,
        spdGain = 4L,
        goldCost = 60L
    ),
    MYTHIC_APEX(
        tierNumber = 3,
        label = "Tier III • Mythic Apex",
        epithetTag = "[Mythic]",
        requiredBond = 100L,
        atkGain = 10L,
        defGain = 8L,
        spdGain = 6L,
        goldCost = 120L
    );

    fun next(): BeastEvolutionTier? = when (this) {
        BASELINE -> ASCENDED
        ASCENDED -> MYTHIC_APEX
        MYTHIC_APEX -> null
    }
}

data class SanctuaryErrandTemplate(
    val id: String,
    val title: String,
    val description: String,
    val durationSec: Int,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardElixirs: Long = 0L,
    val rewardPowerSpheres: Long = 0L,
    val rewardManaSpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val grantsInsight: Boolean = false
)

enum class DungeonFloorModifier(
    val id: String,
    val title: String,
    val summary: String,
    val goldMultiplierBonus: Float = 0f,
    val cooldownScale: Float = 1f,
    val playerDamageMultiplier: Float = 1f,
    val foeSpeedMultiplier: Float = 1f,
    val extraBossSphere: Boolean = false
) {
    NONE(
        id = "none",
        title = "Calm Sanctum",
        summary = "Standard dungeon resonance."
    ),
    AETHER_CONVERGENCE(
        id = "convergence",
        title = "Aether Convergence",
        summary = "+15% Skill Power & Bosses drop +1 Bonus Sphere.",
        playerDamageMultiplier = 1.15f,
        extraBossSphere = true
    ),
    MANA_TEMPEST(
        id = "tempest",
        title = "Mana Tempest",
        summary = "25% faster Skill, Dash & Companion cooldowns.",
        cooldownScale = 0.75f
    ),
    GILDED_ECHO(
        id = "gilded",
        title = "Gilded Echo",
        summary = "+35% Gold drops, foes move 10% brisker.",
        goldMultiplierBonus = 0.35f,
        foeSpeedMultiplier = 1.10f
    ),
    VIGOR_MIST(
        id = "vigor",
        title = "Sanctuary Mist",
        summary = "+15% Hero Strike damage in real-time combat.",
        playerDamageMultiplier = 1.15f
    );

    companion object {
        fun fromId(id: String?): DungeonFloorModifier =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class BossPhaseMechanic(
    val id: String,
    val label: String,
    val telegraphHint: String
) {
    NONE("none", "Standard", ""),
    ELEMENTAL_BARRIER(
        id = "barrier",
        label = "Prism Aegis Barrier",
        telegraphHint = "Boss raises a Phase II Prism Ward! Use Skill or Beast Assist to shatter it!"
    ),
    RADIAL_SHOCKWAVE(
        id = "shockwave",
        label = "Twin Sanctum Nova",
        telegraphHint = "Boss fires cross-arena shockwaves & astral bolts in Phase II—keep moving!"
    ),
    SUMMON_TOTEM(
        id = "totem",
        label = "Mending Obelisk",
        telegraphHint = "Boss summons a healing Obelisk in Phase II—destroy the glowing totem quickly!"
    )
}

enum class GuildRank(
    val id: String,
    val title: String,
    val minScore: Int,
    val hpBonus: Int,
    val atkBonus: Int,
    val magBonus: Int,
    val defBonus: Int,
    val spdBonus: Int,
    val goldPerRankReward: Long
) {
    INITIATE(
        id = "rank_initiate",
        title = "Guild Initiate",
        minScore = 0,
        hpBonus = 0, atkBonus = 0, magBonus = 0, defBonus = 0, spdBonus = 0,
        goldPerRankReward = 0L
    ),
    SILVER_CREST(
        id = "rank_silver",
        title = "Silver Crest",
        minScore = 3,
        hpBonus = 18, atkBonus = 3, magBonus = 3, defBonus = 2, spdBonus = 1,
        goldPerRankReward = 80L
    ),
    VANGUARD(
        id = "rank_vanguard",
        title = "Aether Vanguard",
        minScore = 7,
        hpBonus = 38, atkBonus = 6, magBonus = 6, defBonus = 4, spdBonus = 3,
        goldPerRankReward = 150L
    ),
    GRANDMASTER(
        id = "rank_grandmaster",
        title = "Grandmaster Champion",
        minScore = 13,
        hpBonus = 65, atkBonus = 10, magBonus = 10, defBonus = 7, spdBonus = 5,
        goldPerRankReward = 260L
    );

    fun next(): GuildRank? = when (this) {
        INITIATE -> SILVER_CREST
        SILVER_CREST -> VANGUARD
        VANGUARD -> GRANDMASTER
        GRANDMASTER -> null
    }
}

data class VillagerStoryChapter(
    val id: String,
    val villagerId: String,
    val actNumber: Int,
    val title: String,
    val requiredAffinity: Long,
    val storyBeat: String,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardPowerSpheres: Long = 0L,
    val rewardManaSpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val rewardKeySpheres: Long = 0L,
    val rewardTamingXp: Long = 0L
)

data class AchievementTemplate(
    val id: String,
    val title: String,
    val description: String,
    val categoryLabel: String,
    val rewardTitle: String,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardKeySpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val unlockedAuraId: String? = null
)

enum class FinisherAuraStyle(
    val id: String,
    val displayName: String,
    val primaryColor: Color?,
    val secondaryColor: Color?
) {
    HERO_DEFAULT("aura_default", "Lineage Crest (Default)", null, null),
    SOLAR_SOVEREIGN("aura_solar", "Solar Sovereign Gold", GuildGold, Color(0xFFFFE082)),
    VOID_AMETHYST("aura_void", "Eclipse Amethyst", AmethystArcane, Color(0xFFE0B0FF)),
    FROST_CYAN("aura_frost", "Astral Glaze Cyan", AetherCyan, Color(0xFFB2F5EA)),
    CRIMSON_EMBER("aura_crimson", "Crimson Ember", EmberCoral, Color(0xFFFFB74D)),
    VERDANT_SPIRE("aura_verdant", "Verdant Spire", EmeraldSage, GuildGold);

    companion object {
        fun fromId(id: String?): FinisherAuraStyle = entries.firstOrNull { it.id == id } ?: HERO_DEFAULT
    }
}

object EndgameCatalog {

    val sanctuaryErrands: List<SanctuaryErrandTemplate> = listOf(
        SanctuaryErrandTemplate(
            id = "errand_forage",
            title = "Moonmoss Herbal Forage",
            description = "Send an idle companion along Oakhaven Brook to gather elixir reagents & coins.",
            durationSec = 35,
            rewardGold = 45L,
            rewardAp = 10L,
            rewardElixirs = 1L
        ),
        SanctuaryErrandTemplate(
            id = "errand_runic_survey",
            title = "Runic Vein Survey",
            description = "Scout collapsed watchtowers for stray Power & Mana Spheres.",
            durationSec = 75,
            rewardGold = 65L,
            rewardAp = 18L,
            rewardPowerSpheres = 1L,
            rewardManaSpheres = 1L
        ),
        SanctuaryErrandTemplate(
            id = "errand_rift_recon",
            title = "Secret Sanctum Recon",
            description = "Track distant rift echoes to earn Ability Spheres & Hidden Dungeon Insights.",
            durationSec = 110,
            rewardGold = 95L,
            rewardAp = 28L,
            rewardAbilitySpheres = 1L,
            grantsInsight = true
        )
    )

    val villagerStories: List<VillagerStoryChapter> = listOf(
        // Master Bram
        VillagerStoryChapter(
            id = "bram_1", villagerId = "bram", actNumber = 1,
            title = "Act I: The Cracked Guild Anvil",
            requiredAffinity = 15L,
            storyBeat = "Bram reveals the Oakhaven forge was shattered during the last Astral Storm—and shows you his hidden alloy sketches.",
            rewardGold = 55L, rewardAp = 15L, rewardPowerSpheres = 1L
        ),
        VillagerStoryChapter(
            id = "bram_2", villagerId = "bram", actNumber = 2,
            title = "Act II: Starfall Ore Temperament",
            requiredAffinity = 35L,
            storyBeat = "Together you test star-metal filings from the Shifting Sanctum, reigniting the blue heart of Bram's bellows.",
            rewardGold = 90L, rewardAp = 25L, rewardPowerSpheres = 1L, rewardAbilitySpheres = 1L
        ),
        VillagerStoryChapter(
            id = "bram_3", villagerId = "bram", actNumber = 3,
            title = "Act III: Sovereign Masterwork Oath",
            requiredAffinity = 60L,
            storyBeat = "Bram names you co-heir of the Iron Hearth Foundry and inscribes his personal vanguard crest onto your weapon.",
            rewardGold = 150L, rewardAp = 40L, rewardKeySpheres = 1L, rewardPowerSpheres = 1L
        ),
        // Elder Lyra
        VillagerStoryChapter(
            id = "lyra_1", villagerId = "lyra", actNumber = 1,
            title = "Act I: Roots Beneath the Plaza",
            requiredAffinity = 15L,
            storyBeat = "Lyra uncovers dormant dew-bloom seeds beneath Oakhaven's fountain that respond to hero Sphere energy.",
            rewardGold = 50L, rewardAp = 15L, rewardManaSpheres = 1L
        ),
        VillagerStoryChapter(
            id = "lyra_2", villagerId = "lyra", actNumber = 2,
            title = "Act II: The Lost Apothecary Ledger",
            requiredAffinity = 35L,
            storyBeat = "You help Lyra decode an elder alchemist's distillation ratio, unlocking stronger restorative elixirs.",
            rewardGold = 85L, rewardAp = 25L, rewardManaSpheres = 2L
        ),
        VillagerStoryChapter(
            id = "lyra_3", villagerId = "lyra", actNumber = 3,
            title = "Act III: Bloom of the First Guild",
            requiredAffinity = 60L,
            storyBeat = "The lantern-herb blossoms in starlight, blessing the town and granting a rare Key Sphere distilled from morning dew.",
            rewardGold = 140L, rewardAp = 40L, rewardKeySpheres = 1L, rewardManaSpheres = 1L
        ),
        // Archivist Vesper
        VillagerStoryChapter(
            id = "vesper_1", villagerId = "vesper", actNumber = 1,
            title = "Act I: The Shifting Stone Cipher",
            requiredAffinity = 15L,
            storyBeat = "Vesper shares why the Sanctum rearranges its chambers—an ancient defense mechanism protecting trapped Aetherkin.",
            rewardGold = 60L, rewardAp = 20L, rewardManaSpheres = 1L
        ),
        VillagerStoryChapter(
            id = "vesper_2", villagerId = "vesper", actNumber = 2,
            title = "Act II: Prism Mirror Calibration",
            requiredAffinity = 35L,
            storyBeat = "You align twin starlight prisms atop the Scriptorium, revealing deeper echoes of the Endless Spire.",
            rewardGold = 95L, rewardAp = 28L, rewardAbilitySpheres = 1L
        ),
        VillagerStoryChapter(
            id = "vesper_3", villagerId = "vesper", actNumber = 3,
            title = "Act III: Vaultkeeper's Master Seal",
            requiredAffinity = 60L,
            storyBeat = "Vesper entrusts you with the Master Scriptorium Cipher Key for high-tier Sphere locks.",
            rewardGold = 160L, rewardAp = 45L, rewardKeySpheres = 1L, rewardAbilitySpheres = 1L
        ),
        // Keeper Pippa
        VillagerStoryChapter(
            id = "pippa_1", villagerId = "pippa", actNumber = 1,
            title = "Act I: Song of the Wild Hollow",
            requiredAffinity = 15L,
            storyBeat = "Pippa teaches you the soft whistle wild Aetherkin answer when they sense a kind heart.",
            rewardGold = 50L, rewardAp = 15L, rewardTamingXp = 25L, rewardAbilitySpheres = 1L
        ),
        VillagerStoryChapter(
            id = "pippa_2", villagerId = "pippa", actNumber = 2,
            title = "Act II: Echoes of Evolution",
            requiredAffinity = 35L,
            storyBeat = "Pippa reveals the Sanctuary ritual allowing companions at 50%+ Bond to ascend into radiant forms.",
            rewardGold = 90L, rewardAp = 25L, rewardTamingXp = 40L, rewardAbilitySpheres = 1L
        ),
        VillagerStoryChapter(
            id = "pippa_3", villagerId = "pippa", actNumber = 3,
            title = "Act III: Mythic Apex Pact",
            requiredAffinity = 60L,
            storyBeat = "Every companion in the Grove bows in harmony as Pippa crowns you Guardian of the Living Sanctuary.",
            rewardGold = 150L, rewardAp = 40L, rewardTamingXp = 60L, rewardKeySpheres = 1L
        ),
        // Herald Kael
        VillagerStoryChapter(
            id = "kael_1", villagerId = "kael", actNumber = 1,
            title = "Act I: Chalk & Arena Grit",
            requiredAffinity = 15L,
            storyBeat = "Kael tips you off on rival telegraph rhythms so you can dodge-counter cleanly inside the Arena.",
            rewardGold = 60L, rewardAp = 18L, rewardPowerSpheres = 1L
        ),
        VillagerStoryChapter(
            id = "kael_2", villagerId = "kael", actNumber = 2,
            title = "Act II: The Champion's Banner",
            requiredAffinity = 35L,
            storyBeat = "Kael pulls down the tattered banner of a past champion and asks you to carry Oakhaven's colors forward.",
            rewardGold = 100L, rewardAp = 30L, rewardPowerSpheres = 1L, rewardAbilitySpheres = 1L
        ),
        VillagerStoryChapter(
            id = "kael_3", villagerId = "kael", actNumber = 3,
            title = "Act III: Roar of the Sovereign Ring",
            requiredAffinity = 60L,
            storyBeat = "All of Oakhaven cheers as Herald Kael proclaims your name across the Sovereign Colosseum.",
            rewardGold = 175L, rewardAp = 50L, rewardKeySpheres = 1L
        )
    )

    val achievements: List<AchievementTemplate> = listOf(
        AchievementTemplate(
            id = "ach_first_dungeon",
            title = "Threshold Breaker",
            description = "Clear your first Mystery Dungeon floor.",
            categoryLabel = "Dungeon",
            rewardTitle = "Sanctum Delver",
            rewardGold = 80L,
            rewardAp = 25L,
            rewardAbilitySpheres = 1L,
            unlockedAuraId = FinisherAuraStyle.FROST_CYAN.id
        ),
        AchievementTemplate(
            id = "ach_quest_vanguard",
            title = "Sworn of the Guild",
            description = "Complete at least 3 Adventurer's Guild Quests.",
            categoryLabel = "Guild",
            rewardTitle = "Oakhaven Vanguard",
            rewardGold = 110L,
            rewardAp = 35L,
            rewardKeySpheres = 1L,
            unlockedAuraId = FinisherAuraStyle.SOLAR_SOVEREIGN.id
        ),
        AchievementTemplate(
            id = "ach_arena_contender",
            title = "Colosseum Victor",
            description = "Win 2 or more duels in the Rival Arena.",
            categoryLabel = "Arena",
            rewardTitle = "Blade of the Ring",
            rewardGold = 100L,
            rewardAp = 30L,
            rewardAbilitySpheres = 1L,
            unlockedAuraId = FinisherAuraStyle.CRIMSON_EMBER.id
        ),
        AchievementTemplate(
            id = "ach_beast_ascended",
            title = "Soulbound Evolution",
            description = "Evolve any Aetherkin companion to Ascended (Tier II) or Mythic Apex.",
            categoryLabel = "Sanctuary",
            rewardTitle = "Tamer of Legends",
            rewardGold = 120L,
            rewardAp = 35L,
            rewardKeySpheres = 1L,
            unlockedAuraId = FinisherAuraStyle.VERDANT_SPIRE.id
        ),
        AchievementTemplate(
            id = "ach_master_artisan",
            title = "Masterwork Artisan",
            description = "Reach Weapon Tier 3+ or Charm Tier 3+ through crafting or battle loot.",
            categoryLabel = "Workshop",
            rewardTitle = "Master Artificer",
            rewardGold = 95L,
            rewardAp = 30L,
            rewardAbilitySpheres = 1L
        ),
        AchievementTemplate(
            id = "ach_spire_3",
            title = "Endless Ascendant",
            description = "Reach Floor 3 or deeper in the Endless Challenge Spire.",
            categoryLabel = "Endless Spire",
            rewardTitle = "Spire Climber",
            rewardGold = 150L,
            rewardAp = 45L,
            rewardKeySpheres = 1L,
            unlockedAuraId = FinisherAuraStyle.VOID_AMETHYST.id
        ),
        AchievementTemplate(
            id = "ach_spire_6",
            title = "Sovereign of the Spire",
            description = "Reach Floor 6 or deeper in the Endless Challenge Spire.",
            categoryLabel = "Endless Spire",
            rewardTitle = "Apex Immortal",
            rewardGold = 250L,
            rewardAp = 75L,
            rewardKeySpheres = 2L
        ),
        AchievementTemplate(
            id = "ach_sanctum_sage",
            title = "Keeper of Oakhaven Tales",
            description = "Complete 3 or more Villager Story Chapters.",
            categoryLabel = "Cozy Town",
            rewardTitle = "Heart of Oakhaven",
            rewardGold = 115L,
            rewardAp = 35L,
            rewardAbilitySpheres = 1L
        )
    )

    fun beastTierFor(creature: AetherCreature): BeastEvolutionTier = when {
        creature.epithet.contains(BeastEvolutionTier.MYTHIC_APEX.epithetTag) -> BeastEvolutionTier.MYTHIC_APEX
        creature.epithet.contains(BeastEvolutionTier.ASCENDED.epithetTag) -> BeastEvolutionTier.ASCENDED
        else -> BeastEvolutionTier.BASELINE
    }

    fun canEvolveCreature(hero: HeroProfile, creature: AetherCreature): Boolean {
        val next = beastTierFor(creature).next() ?: return false
        return creature.bond >= next.requiredBond && hero.gold >= next.goldCost
    }

    fun buildEvolvedEpithet(currentEpithet: String, nextTier: BeastEvolutionTier): String {
        val clean = currentEpithet
            .replace(BeastEvolutionTier.ASCENDED.epithetTag, "")
            .replace(BeastEvolutionTier.MYTHIC_APEX.epithetTag, "")
            .trim()
            .ifBlank { "Guardian Spirit" }
        val tagged = "${nextTier.epithetTag} $clean".trim()
        return tagged.take(58)
    }

    fun isPerkUnlocked(
        perk: GearPerkId,
        hero: HeroProfile,
        creatures: List<AetherCreature>,
        spireBestFloor: Int
    ): Boolean = when (perk) {
        GearPerkId.CRIMSON_FANG -> hero.weaponTier >= 2L
        GearPerkId.CHRONO_GALVANIZER -> hero.charmTier >= 2L
        GearPerkId.THUNDERSTEP_COIL -> hero.dungeonsCleared >= 1L || spireBestFloor >= 2
        GearPerkId.SEARING_BRAND -> hero.arenaWins >= 1L || GuildQuestCatalog.completedQuestCount(hero) >= 2
        GearPerkId.BASTION_WARD -> GuildQuestCatalog.completedQuestCount(hero) >= 2
        GearPerkId.PACK_ALPHA -> creatures.size >= 2 || creatures.any { beastTierFor(it).tierNumber >= 2 }
    }

    fun guildRankScore(
        hero: HeroProfile,
        claimedAchievementsCount: Int,
        claimedStoriesCount: Int
    ): Int {
        val quests = GuildQuestCatalog.completedQuestCount(hero)
        return quests * 2 + hero.dungeonsCleared.toInt() + hero.arenaWins.toInt() + claimedAchievementsCount + claimedStoriesCount
    }

    fun computeGuildRank(
        hero: HeroProfile,
        claimedAchievementsCount: Int = 0,
        claimedStoriesCount: Int = 0
    ): GuildRank {
        val score = guildRankScore(hero, claimedAchievementsCount, claimedStoriesCount)
        return GuildRank.entries.lastOrNull { score >= it.minScore } ?: GuildRank.INITIATE
    }

    fun isAchievementEarned(
        template: AchievementTemplate,
        hero: HeroProfile,
        creatures: List<AetherCreature>,
        spireBestFloor: Int,
        claimedStoryCount: Int
    ): Boolean = when (template.id) {
        "ach_first_dungeon" -> hero.dungeonsCleared >= 1L
        "ach_quest_vanguard" -> GuildQuestCatalog.completedQuestCount(hero) >= 3
        "ach_arena_contender" -> hero.arenaWins >= 2L
        "ach_beast_ascended" -> creatures.any { beastTierFor(it).tierNumber >= 2 }
        "ach_master_artisan" -> hero.weaponTier >= 3L || hero.charmTier >= 3L
        "ach_spire_3" -> spireBestFloor >= 3
        "ach_spire_6" -> spireBestFloor >= 6
        "ach_sanctum_sage" -> claimedStoryCount >= 3
        else -> false
    }

    fun unlockedAuras(
        claimedAchievementIds: Set<String>
    ): List<FinisherAuraStyle> {
        val unlockedIds = achievements
            .filter { claimedAchievementIds.contains(it.id) }
            .mapNotNull { it.unlockedAuraId }
            .toSet()
        return FinisherAuraStyle.entries.filter {
            it == FinisherAuraStyle.HERO_DEFAULT || unlockedIds.contains(it.id)
        }
    }

    fun storiesForVillager(villagerId: String): List<VillagerStoryChapter> =
        villagerStories.filter { it.villagerId == villagerId }.sortedBy { it.actNumber }
}
