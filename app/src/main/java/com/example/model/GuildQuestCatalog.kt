package com.example.model

import kotlin.random.Random

enum class QuestCategory(val label: String) {
    BEGINNER_TRIAL("Guild Initiation"),
    TOWN_MATCH("Town Item Match"),
    TOWN_HIDDEN_OBJECTS("Hidden Object Hunt"),
    TOWN_PATROL_COMBAT("Town Troublemaker"),
    DUNGEON_EXPEDITION("Dungeon Contract")
}

data class GuildQuestTemplate(
    val id: String,
    val title: String,
    val giver: String,
    val description: String,
    val category: QuestCategory,
    val requiresGuildMember: Boolean = true,
    val requiredQuestsCompleted: Int = 0,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardXp: Long,
    val rewardSphereSummary: String = "",
    val rewardAbilitySpheres: Long = 0L,
    val rewardPowerSpheres: Long = 0L,
    val rewardKeySpheres: Long = 0L,
    val isAiGenerated: Boolean = false,
    val unlockHint: String = "",
    // Mini-game parameters
    val pairCount: Int = 6,
    val sceneTheme: String = "Oakhaven Market Plaza",
    // Town combat parameters
    val targetFoeName: String = "",
    val targetFoeTitle: String = "",
    val foeHp: Int = 120,
    val foeAtk: Int = 12,
    val foeDef: Int = 6,
    val foeSpeed: Float = 132f,
    val tacticsHint: String = ""
)

data class TownEventTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val locationLabel: String,
    val requiredQuestsCompleted: Int,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardManaSpheres: Long = 0L,
    val rewardKeySpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val isAiGenerated: Boolean = false
)

data class QuestDungeonTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val requiredQuestsCompleted: Int,
    val minRecommendedLevel: Int,
    val exclusiveMonsters: List<String>,
    val rewardHighlight: String,
    val bonusGoldMultiplier: Float
)

data class LodgingTierTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val requiredQuestsCompleted: Int,
    val hpBonus: Int,
    val atkBonus: Int,
    val magBonus: Int,
    val defBonus: Int,
    val restApReward: Long,
    val restElixirsReward: Long,
    val restSphereLevelReward: Long,
    val goldRestCost: Long
)

data class MasterSchoolTemplate(
    val id: String,
    val schoolName: String,
    val masterName: String,
    val specialty: String,
    val description: String,
    val linkedProfession: ProfessionType,
    val requiredQuestsCompleted: Int,
    val minHeroLevel: Int,
    val skillPowerBonus: Float,
    val beastAssistBonus: Float,
    val statBonusSummary: String,
    val tuitionGoldCost: Long,
    val rewardProfessionXp: Long,
    val rewardAp: Long
)

object GuildQuestCatalog {

    const val TOKEN_GUILD_MEMBER = "guild_member"
    const val TOKEN_BEGINNER_SUPPLY_DONE = "q_init_supply_done"
    const val BEGINNER_COMBAT_TRIAL_ID = "q_beginner_dummy_test"
    private const val PREFIX_ACTIVE = "q_act_"
    private const val PREFIX_DONE = "q_done_"
    private const val PREFIX_EVENT_DONE = "evt_done_"
    private const val PREFIX_LODGING = "lodging_"
    private const val PREFIX_SCHOOL = "school_"
    private const val PREFIX_SKILL_EVAL = "skill_eval_"
    private const val PREFIX_SKILL_EVAL_RANK = "skill_eval_r_"

    val quests: List<GuildQuestTemplate> = listOf(
        GuildQuestTemplate(
            id = "q_beginner_initiate",
            title = "Guild Initiation: Supply & Combat Trial",
            giver = "Guildmaster Rowan",
            description = "Part 1: Pair 4 sets of Adventurer supplies. Part 2: Defeat the Guild Training Dummy in real-time combat to prove your skill rating and claim your Guild Crest.",
            category = QuestCategory.BEGINNER_TRIAL,
            requiresGuildMember = false,
            requiredQuestsCompleted = 0,
            rewardGold = 60L,
            rewardAp = 20L,
            rewardXp = 30L,
            rewardSphereSummary = "+1 Ability Sphere, Skill Rating & Guild Crest",
            rewardAbilitySpheres = 1L,
            unlockHint = "Completes Guild Entry Combat Trial & Unlocks Guild Membership",
            pairCount = 4,
            targetFoeName = "Ironbound Training Dummy",
            targetFoeTitle = "Guild Yard Evaluation Construct",
            foeHp = 105,
            foeAtk = 8,
            foeDef = 4,
            foeSpeed = 95f,
            tacticsHint = "Show Guildmaster Rowan what you can do! Dodge the red ring, strike cleanly, and unleash your Class Skill."
        ),
        GuildQuestTemplate(
            id = "q_town_match_apothecary",
            title = "Alchemist's Parcel Match",
            giver = "Alchemist Pippa",
            description = "A cart of reagents overturned near the fountain! Match all 6 pairs of herbs, vials, and catalysts before dusk.",
            category = QuestCategory.TOWN_MATCH,
            requiresGuildMember = true,
            requiredQuestsCompleted = 0,
            rewardGold = 55L,
            rewardAp = 18L,
            rewardXp = 25L,
            pairCount = 6
        ),
        GuildQuestTemplate(
            id = "q_town_hidden_plaza",
            title = "Lost Relics on Oakhaven Square",
            giver = "Guildmaster Rowan",
            description = "Five Guild keepsakes vanished around the bustling town plaza. Search the scene carefully to recover every hidden item.",
            category = QuestCategory.TOWN_HIDDEN_OBJECTS,
            requiresGuildMember = true,
            requiredQuestsCompleted = 0,
            rewardGold = 65L,
            rewardAp = 20L,
            rewardXp = 30L,
            sceneTheme = "Oakhaven Market Plaza"
        ),
        GuildQuestTemplate(
            id = "q_town_patrol_cutpurse",
            title = "Corner the Market Cutpurse",
            giver = "Watch Captain Garret",
            description = "An unsavoury cutpurse has been harassing travelers near the market stalls. Confront and drive them out in Action Combat!",
            category = QuestCategory.TOWN_PATROL_COMBAT,
            requiresGuildMember = true,
            requiredQuestsCompleted = 0,
            rewardGold = 75L,
            rewardAp = 22L,
            rewardXp = 40L,
            targetFoeName = "Sly Vex",
            targetFoeTitle = "Rowdy Market Cutpurse",
            foeHp = 135,
            foeAtk = 13,
            foeDef = 7,
            foeSpeed = 136f,
            tacticsHint = "Vex lunges quickly after his red telegraph ring—dash sideways and strike!"
        ),
        GuildQuestTemplate(
            id = "q_dungeon_warden_sweep",
            title = "Sanctum Trailblazer Contract",
            giver = "Elder Lyra",
            description = "Venture into the Shifting Sanctum and defeat any dungeon guardian or floor warden while this contract is active.",
            category = QuestCategory.DUNGEON_EXPEDITION,
            requiresGuildMember = true,
            requiredQuestsCompleted = 0,
            rewardGold = 90L,
            rewardAp = 30L,
            rewardXp = 50L,
            rewardSphereSummary = "+1 Key Sphere",
            rewardKeySpheres = 1L
        ),
        GuildQuestTemplate(
            id = "q_town_patrol_syndicate",
            title = "Repel the Harbor Enforcer",
            giver = "Master Bram",
            description = "A heavy-handed syndicate bruiser is shaking down dockside apprentices. Step in and defeat him to unlock higher lodgings & schools.",
            category = QuestCategory.TOWN_PATROL_COMBAT,
            requiresGuildMember = true,
            requiredQuestsCompleted = 2,
            rewardGold = 120L,
            rewardAp = 35L,
            rewardXp = 65L,
            rewardSphereSummary = "+1 Power Sphere",
            rewardPowerSpheres = 1L,
            targetFoeName = "Brutus Greymantle",
            targetFoeTitle = "Shady Syndicate Bruiser",
            foeHp = 220,
            foeAtk = 19,
            foeDef = 11,
            foeSpeed = 128f,
            tacticsHint = "Heavy armor! Chain your class skill and companion assist right after dodging his slam."
        ),
        GuildQuestTemplate(
            id = "q_town_hidden_observatory",
            title = "Harbor Night-Watch Sweep",
            giver = "Watch Captain Garret",
            description = "Locate 5 concealed contraband caches hidden along Oakhaven Harbor before the smugglers slip away.",
            category = QuestCategory.TOWN_HIDDEN_OBJECTS,
            requiresGuildMember = true,
            requiredQuestsCompleted = 3,
            rewardGold = 115L,
            rewardAp = 32L,
            rewardXp = 60L,
            sceneTheme = "Oakhaven Lantern Harbor"
        ),
        GuildQuestTemplate(
            id = "q_town_match_vault",
            title = "Elder Vault Cipher Pairing",
            giver = "Elder Lyra",
            description = "Sort and match 6 pairs of ancient Vault Cipher Seals to unlock archived Guild expedition maps.",
            category = QuestCategory.TOWN_MATCH,
            requiresGuildMember = true,
            requiredQuestsCompleted = 4,
            rewardGold = 135L,
            rewardAp = 40L,
            rewardXp = 70L,
            rewardSphereSummary = "+1 Ability Sphere",
            rewardAbilitySpheres = 1L,
            pairCount = 6
        )
    )

    val townEvents: List<TownEventTemplate> = listOf(
        TownEventTemplate(
            id = "evt_guild_lantern_fair",
            title = "Oakhaven Lantern Fair",
            subtitle = "Town Square Celebration",
            description = "Your dependable Guild service brings neighbors together around glowing lanterns, street music, and merchant gifts.",
            locationLabel = "Around Oakhaven Fountain",
            requiredQuestsCompleted = 2,
            rewardGold = 80L,
            rewardAp = 25L,
            rewardManaSpheres = 1L
        ),
        TownEventTemplate(
            id = "evt_town_outskirts_rally",
            title = "Borderlands Watch Rally",
            subtitle = "Town & Outskirts Event",
            description = "Rangers and Guild initiates gather at the outer gate to honor defenders of Oakhaven and share vanguard supplies.",
            locationLabel = "Oakhaven Outer Gate",
            requiredQuestsCompleted = 4,
            rewardGold = 125L,
            rewardAp = 40L,
            rewardKeySpheres = 1L,
            rewardAbilitySpheres = 1L
        )
    )

    val questDungeons: List<QuestDungeonTemplate> = listOf(
        QuestDungeonTemplate(
            id = "guild_catacombs",
            name = "Smuggler's Under-Catacombs",
            subtitle = "Unlocked after 2 Guild Quests",
            requiredQuestsCompleted = 2,
            minRecommendedLevel = 2,
            exclusiveMonsters = listOf("Tunnel Cutpurse", "Contraband Golem", "Syndicate Quartermaster"),
            rewardHighlight = "1.45x Gold & Syndicate Spoils",
            bonusGoldMultiplier = 1.45f
        ),
        QuestDungeonTemplate(
            id = "guild_sky_bastion",
            name = "Starfall Guild Spire",
            subtitle = "Unlocked after 4 Guild Quests",
            requiredQuestsCompleted = 4,
            minRecommendedLevel = 4,
            exclusiveMonsters = listOf("Rogue Automaton", "Twilight Duelist", "Archon of the Spire"),
            rewardHighlight = "1.75x Gold & High-Tier Spheres",
            bonusGoldMultiplier = 1.75f
        )
    )

    val lodgings: List<LodgingTierTemplate> = listOf(
        LodgingTierTemplate(
            id = "lodging_bunk",
            name = "Guild Initiate Bunkhouse",
            subtitle = "Tier I Personal Lodgings",
            description = "A warm bunk and gear chest inside the Guild Hall. Restoring here replenishes combat elixirs and sharpens your focus.",
            requiredQuestsCompleted = 1,
            hpBonus = 15,
            atkBonus = 1,
            magBonus = 1,
            defBonus = 1,
            restApReward = 15L,
            restElixirsReward = 1L,
            restSphereLevelReward = 0L,
            goldRestCost = 15L
        ),
        LodgingTierTemplate(
            id = "lodging_cottage",
            name = "Oakhaven Private Quarters",
            subtitle = "Tier II Personal Lodgings",
            description = "Your own timber-framed stone quarters overlooking the square with a private anvil bench and alchemy desk.",
            requiredQuestsCompleted = 3,
            hpBonus = 32,
            atkBonus = 4,
            magBonus = 4,
            defBonus = 3,
            restApReward = 28L,
            restElixirsReward = 2L,
            restSphereLevelReward = 0L,
            goldRestCost = 25L
        ),
        LodgingTierTemplate(
            id = "lodging_manor",
            name = "Riftborn Exile Manor & Study",
            subtitle = "Tier III Late-Game Estate",
            description = "A crystalline hillside manor reserved for renowned champions. Deep rest here distills a full Sphere Level for late-game grids!",
            requiredQuestsCompleted = 5,
            hpBonus = 60,
            atkBonus = 8,
            magBonus = 8,
            defBonus = 6,
            restApReward = 45L,
            restElixirsReward = 3L,
            restSphereLevelReward = 1L,
            goldRestCost = 40L
        )
    )

    val masterSchools: List<MasterSchoolTemplate> = listOf(
        MasterSchoolTemplate(
            id = "school_sovereign_steel",
            schoolName = "School of Sovereign Steel",
            masterName = "Grandmaster Thorne",
            specialty = "Late-Game Weapon & Vanguard Mastery",
            description = "An elite martial academy unlocked through proven Guild contracts. Teaches late-game strike cadence and heavy edge tempering.",
            linkedProfession = ProfessionType.BLACKSMITHING,
            requiredQuestsCompleted = 3,
            minHeroLevel = 3,
            skillPowerBonus = 0.16f,
            beastAssistBonus = 0f,
            statBonusSummary = "+16% Skill Power & +45 Blacksmithing XP per session",
            tuitionGoldCost = 65L,
            rewardProfessionXp = 45L,
            rewardAp = 25L
        ),
        MasterSchoolTemplate(
            id = "school_astral_academy",
            schoolName = "Academy of Astral Time",
            masterName = "Archmage Selene",
            specialty = "Late-Game Rune & Sphere Grid Resonance",
            description = "A starlit conservatory whose tutors unlock high-efficiency Sphere channeling and elemental ward weaves.",
            linkedProfession = ProfessionType.RUNE_INSCRIPTION,
            requiredQuestsCompleted = 4,
            minHeroLevel = 4,
            skillPowerBonus = 0.20f,
            beastAssistBonus = 0f,
            statBonusSummary = "+20% Skill Power & +45 Rune-Inscription XP per session",
            tuitionGoldCost = 80L,
            rewardProfessionXp = 45L,
            rewardAp = 32L
        ),
        MasterSchoolTemplate(
            id = "school_beast_sanctuary",
            schoolName = "Sanctuary Order of Beasts",
            masterName = "High Warden Orion",
            specialty = "Apex Companion Synergy & Alchemy",
            description = "A hidden mountain sanctuary training champions and bonded Aetherkin together for endgame sanctum bosses.",
            linkedProfession = ProfessionType.BEAST_TAMING,
            requiredQuestsCompleted = 5,
            minHeroLevel = 5,
            skillPowerBonus = 0.12f,
            beastAssistBonus = 0.28f,
            statBonusSummary = "+28% Beast Assist Power, +12% Skill Power & +45 Taming XP",
            tuitionGoldCost = 90L,
            rewardProfessionXp = 45L,
            rewardAp = 36L
        )
    )

    fun activeToken(questId: String): String = "$PREFIX_ACTIVE$questId"
    fun doneToken(questId: String): String = "$PREFIX_DONE$questId"
    fun eventDoneToken(eventId: String): String = "$PREFIX_EVENT_DONE$eventId"
    fun lodgingToken(lodgingId: String): String = lodgingId // already prefixed with lodging_
    fun schoolToken(schoolId: String): String = schoolId // already prefixed with school_

    fun skillEvalToken(rating: StageRating): String = "$PREFIX_SKILL_EVAL_RANK${rating.rank}"

    fun combatTestBonusGold(rating: StageRating): Long = 8L + rating.rank * 3L

    fun combatTestBonusAp(rating: StageRating): Long = 4L + rating.rank.toLong()

    fun isGuildMember(hero: HeroProfile): Boolean =
        hero.unlockedNodeIds.contains(TOKEN_GUILD_MEMBER)

    fun isBeginnerSupplyDone(hero: HeroProfile): Boolean =
        hero.unlockedNodeIds.contains(TOKEN_BEGINNER_SUPPLY_DONE) || isQuestCompleted(hero, "q_beginner_initiate")

    fun recordedCombatRating(hero: HeroProfile): StageRating? {
        val bestNumericRank = hero.unlockedNodeIds
            .filter { it.startsWith(PREFIX_SKILL_EVAL_RANK) }
            .mapNotNull { it.removePrefix(PREFIX_SKILL_EVAL_RANK).toIntOrNull() }
            .maxOrNull()
        val legacyRank = hero.unlockedNodeIds
            .filter { it.startsWith(PREFIX_SKILL_EVAL) && !it.startsWith(PREFIX_SKILL_EVAL_RANK) }
            .mapNotNull { code ->
                when (code.removePrefix(PREFIX_SKILL_EVAL)) {
                    "C" -> StageRatingCatalog.fromStage(MasteryStage.C, MasterySubLevel.LOW).rank
                    "B" -> StageRatingCatalog.fromStage(MasteryStage.B, MasterySubLevel.LOW).rank
                    "A" -> StageRatingCatalog.fromStage(MasteryStage.A, MasterySubLevel.LOW).rank
                    "S" -> StageRatingCatalog.fromStage(MasteryStage.S, MasterySubLevel.LOW).rank
                    "S_PLUS" -> StageRatingCatalog.fromStage(MasteryStage.SS, MasterySubLevel.PEAK).rank
                    else -> null
                }
            }
            .maxOrNull()
        val maxRank = listOfNotNull(bestNumericRank, legacyRank).maxOrNull() ?: return null
        return StageRatingCatalog.fromRank(maxRank)
    }

    fun computeCombatTestRating(
        remainingHp: Int,
        maxHp: Int,
        potionsUsed: Int,
        heroLevel: Int,
        platformScore: Int = 0
    ): StageRating {
        val hpRatio = remainingHp.toFloat() / maxHp.coerceAtLeast(1).toFloat()
        val baseRank = if (platformScore > 0) {
            StageRatingCatalog.forPlatformScore(platformScore).rank
        } else {
            ((heroLevel - 1) * 2 + 1).coerceIn(1, 24)
        }
        val executionBonus = when {
            hpRatio >= 0.90f && potionsUsed == 0 -> 3
            hpRatio >= 0.78f && potionsUsed == 0 -> 2
            hpRatio >= 0.55f && potionsUsed <= 1 -> 1
            hpRatio >= 0.28f -> 0
            else -> -1
        }
        return StageRatingCatalog.fromRank(baseRank + executionBonus)
    }

    fun isQuestActive(hero: HeroProfile, questId: String): Boolean =
        hero.unlockedNodeIds.contains(activeToken(questId)) && !isQuestCompleted(hero, questId)

    fun isQuestCompleted(hero: HeroProfile, questId: String): Boolean =
        hero.unlockedNodeIds.contains(doneToken(questId))

    fun completedQuestCount(hero: HeroProfile): Int =
        hero.unlockedNodeIds.count { it.startsWith(PREFIX_DONE) }

    fun completedQuestTitles(
        hero: HeroProfile,
        dynamicPool: List<GuildQuestTemplate> = emptyList()
    ): List<String> {
        val byId = (quests + dynamicPool).associateBy { it.id }
        return hero.unlockedNodeIds
            .asSequence()
            .filter { it.startsWith(PREFIX_DONE) }
            .map { token ->
                val questId = token.removePrefix(PREFIX_DONE)
                byId[questId]?.title
                    ?: questId.removePrefix("q_")
                        .split("_")
                        .filter { it.isNotBlank() }
                        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
            }
            .distinct()
            .toList()
    }

    fun activeQuests(hero: HeroProfile, dynamicPool: List<GuildQuestTemplate> = emptyList()): List<GuildQuestTemplate> {
        val combined = (quests + dynamicPool).distinctBy { it.id }
        return combined.filter { isQuestActive(hero, it.id) }
    }

    fun isQuestEligible(hero: HeroProfile, quest: GuildQuestTemplate): Boolean {
        if (isQuestCompleted(hero, quest.id)) return false
        if (quest.requiresGuildMember && !isGuildMember(hero)) return false
        return completedQuestCount(hero) >= quest.requiredQuestsCompleted
    }

    fun availableQuestsToAccept(hero: HeroProfile, dynamicPool: List<GuildQuestTemplate> = emptyList()): List<GuildQuestTemplate> {
        val combined = (quests + dynamicPool).distinctBy { it.id }
        return combined.filter { !isQuestActive(hero, it.id) && isQuestEligible(hero, it) }
    }

    fun lockedPreviewQuests(hero: HeroProfile): List<GuildQuestTemplate> =
        quests.filter { !isQuestCompleted(hero, it.id) && !isQuestActive(hero, it.id) && !isQuestEligible(hero, it) }

    fun isTownEventUnlocked(hero: HeroProfile, event: TownEventTemplate): Boolean =
        completedQuestCount(hero) >= event.requiredQuestsCompleted

    fun isTownEventClaimed(hero: HeroProfile, eventId: String): Boolean =
        hero.unlockedNodeIds.contains(eventDoneToken(eventId))

    fun isQuestDungeonUnlocked(hero: HeroProfile, dungeon: QuestDungeonTemplate): Boolean =
        completedQuestCount(hero) >= dungeon.requiredQuestsCompleted

    fun isLodgingUnlocked(hero: HeroProfile, lodging: LodgingTierTemplate): Boolean =
        completedQuestCount(hero) >= lodging.requiredQuestsCompleted || hero.unlockedNodeIds.contains(lodgingToken(lodging.id))

    fun highestUnlockedLodging(hero: HeroProfile): LodgingTierTemplate? =
        lodgings.lastOrNull { isLodgingUnlocked(hero, it) }

    fun isSchoolUnlocked(hero: HeroProfile, school: MasterSchoolTemplate): Boolean =
        completedQuestCount(hero) >= school.requiredQuestsCompleted || hero.unlockedNodeIds.contains(schoolToken(school.id))

    fun unlockedSchools(hero: HeroProfile): List<MasterSchoolTemplate> =
        masterSchools.filter { isSchoolUnlocked(hero, it) }

    /**
     * Generates a randomized local fallback quest batch with varied troublemakers, items, and themes
     * whenever the AI board is refreshed or offline.
     */
    fun buildRandomizedFallbackQuests(hero: HeroProfile, seed: Long = System.currentTimeMillis()): List<GuildQuestTemplate> {
        val rng = Random(seed)
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val uid = (seed % 100000L).toInt().coerceAtLeast(1)

        val matchGivers = listOf("Elder Lyra", "Alchemist Pippa", "Archivist Vesper", "Master Bram")
        val matchTitles = listOf(
            "Lantern Caravan Parcel Sort",
            "Starlight Apothecary Stocktake",
            "Runesmith Supply Pairing",
            "Moonwell Satchel Dispatch"
        )
        val hiddenScenes = listOf("Oakhaven Market Plaza", "Oakhaven Lantern Harbor")
        val hiddenTitles = listOf(
            "Missing Guild Ledgers in Town",
            "Shadowed Smuggler Stashes",
            "Misplaced Festival Relics",
            "Lost Astral Instruments"
        )
        val foes = listOf(
            Triple("Varek the Pickpocket", "Back-Alley Sneak", "Strikes fast after feints—dash laterally on his red ring!"),
            Triple("Mirella Cross", "Rogue Debt Collector", "Uses wide lunges—bait her swing and counter with your Class Skill!"),
            Triple("Garrick Slate", "Brawler of the Docks", "Hits hard at close range—keep moving and use companion bursts!"),
            Triple("Nyx Shadowcloak", "Twilight Saboteur", "Agile ambush rogue—time your dash invulnerability carefully!")
        )
        val foe = foes[rng.nextInt(foes.size)]
        val chosenScene = hiddenScenes[rng.nextInt(hiddenScenes.size)]

        return listOf(
            GuildQuestTemplate(
                id = "ai_q_${uid}_match",
                title = matchTitles[rng.nextInt(matchTitles.size)],
                giver = matchGivers[rng.nextInt(matchGivers.size)],
                description = "A randomized merchant shipment arrived in chaos. Pair all matching Guild crates before evening!",
                category = QuestCategory.TOWN_MATCH,
                requiresGuildMember = true,
                requiredQuestsCompleted = 0,
                rewardGold = 65L + lvl * 12L,
                rewardAp = 22L + lvl * 4L,
                rewardXp = 35L + lvl * 6L,
                isAiGenerated = true,
                unlockHint = "Advances progress toward Private Lodgings & Grandmaster Schools",
                pairCount = if (rng.nextBoolean()) 6 else 5
            ),
            GuildQuestTemplate(
                id = "ai_q_${uid}_hidden",
                title = hiddenTitles[rng.nextInt(hiddenTitles.size)],
                giver = "Watch Captain Garret",
                description = "Suspicious clues were spotted around $chosenScene. Sweep the area to recover 5 hidden objects!",
                category = QuestCategory.TOWN_HIDDEN_OBJECTS,
                requiresGuildMember = true,
                requiredQuestsCompleted = 0,
                rewardGold = 75L + lvl * 12L,
                rewardAp = 24L + lvl * 4L,
                rewardXp = 40L + lvl * 7L,
                isAiGenerated = true,
                unlockHint = "Advances progress toward Guild Dungeons & Master Schools",
                sceneTheme = chosenScene
            ),
            GuildQuestTemplate(
                id = "ai_q_${uid}_brawl",
                title = "Confront ${foe.first}",
                giver = "Guildmaster Rowan",
                description = "${foe.first} (${foe.second}) is causing trouble in town! Track them down and defeat them in combat.",
                category = QuestCategory.TOWN_PATROL_COMBAT,
                requiresGuildMember = true,
                requiredQuestsCompleted = 0,
                rewardGold = 90L + lvl * 15L,
                rewardAp = 28L + lvl * 5L,
                rewardXp = 50L + lvl * 8L,
                rewardSphereSummary = "+1 Power Sphere",
                rewardPowerSpheres = 1L,
                isAiGenerated = true,
                unlockHint = "Defending Oakhaven unlocks Town Events & Secret Schools",
                targetFoeName = foe.first,
                targetFoeTitle = foe.second,
                foeHp = 125 + lvl * 28,
                foeAtk = 12 + lvl * 3,
                foeDef = 6 + lvl * 2,
                foeSpeed = 132f + rng.nextInt(16),
                tacticsHint = foe.third
            )
        )
    }

    fun buildRandomizedFallbackEvent(hero: HeroProfile, seed: Long = System.currentTimeMillis()): TownEventTemplate {
        val rng = Random(seed)
        val uid = (seed % 100000L).toInt().coerceAtLeast(1)
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val templates = listOf(
            Triple(
                "Starfall Night Market",
                "Around Oakhaven Square",
                "Traveling caravan peddlers hang glowing prisms around town, sharing rare spheres and festive treats with active Guild heroes."
            ),
            Triple(
                "Sanctuary Harvest Festival",
                "Oakhaven Grove & Plaza",
                "Tamed wisps and villagers gather with musicians and honey-cakes to celebrate town prosperity."
            ),
            Triple(
                "Torchlight Skirmisher Watch",
                "Oakhaven Outer Ramparts",
                "Veterans from nearby schools lead an evening flare drill around the town walls, rewarding vigilant defenders."
            )
        )
        val picked = templates[rng.nextInt(templates.size)]
        return TownEventTemplate(
            id = "ai_evt_$uid",
            title = picked.first,
            subtitle = "AI Dynamic Town Event",
            description = picked.third,
            locationLabel = picked.second,
            requiredQuestsCompleted = 0,
            rewardGold = 70L + lvl * 14L,
            rewardAp = 25L + lvl * 5L,
            rewardManaSpheres = if (rng.nextBoolean()) 1L else 0L,
            rewardAbilitySpheres = 1L,
            isAiGenerated = true
        )
    }
}
