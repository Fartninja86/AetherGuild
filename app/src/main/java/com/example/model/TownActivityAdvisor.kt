package com.example.model

import com.example.data.EndgameProgressionState

enum class TownActionKind {
    GUILD_HALL,
    ACTIVE_QUEST,
    QUALITY_QUEST,
    VILLAGER_STORY,
    VILLAGER_CHAT,
    MASTER_SHOP,
    PROFESSION_WATCH,
    PROFESSION_TRAIN,
    WORKSHOP_CRAFT,
    LODGING_REST,
    TOWN_EVENT,
    MASTER_SCHOOL,
    BASTION_DEFENSE
}

data class TownActionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val kind: TownActionKind,
    val isReadyNow: Boolean,
    val categoryTag: String,
    val targetId: String = ""
)

data class TabActionCounts(
    val townReadyCount: Int,
    val gridReadyCount: Int,
    val dungeonReadyCount: Int,
    val arenaReadyCount: Int,
    val beastsReadyCount: Int
)

/**
 * Pure Kotlin advisor computing everything currently available to do in Town
 * and concise next-action counts across all five navigation tabs.
 */
object TownActivityAdvisor {

    fun buildTownDirectory(
        hero: HeroProfile,
        villagers: List<VillagerMemory>,
        activeCreature: AetherCreature?,
        dynamicQuests: List<GuildQuestTemplate>,
        dynamicEvents: List<TownEventTemplate>,
        endgameState: EndgameProgressionState,
        townDefenseState: TownDefenseState = TownDefenseState()
    ): List<TownActionItem> {
        val items = mutableListOf<TownActionItem>()
        val dayPhase = hero.dayPhaseEnum()
        val isGuildMember = GuildQuestCatalog.isGuildMember(hero)
        val activeQuests = GuildQuestCatalog.activeQuests(hero, dynamicQuests)

        // 0. Town Bastion Defense, National Defence & NPC Rescues
        val surgeUrgent = townDefenseState.surgeActive || townDefenseState.riftPressure >= 75
        items += TownActionItem(
            id = "town_bastion_defense",
            title = if (surgeUrgent) {
                "URGENT: Monster Surge Massing (${townDefenseState.riftPressure}% Rift Pressure)"
            } else {
                "Oakhaven Bastion • ${townDefenseState.assignedCommander.shortName} (${townDefenseState.openRescueCount()} Rescue)"
            },
            subtitle = "Wall Lv.${townDefenseState.wallLevel} • ${townDefenseState.builtTowerCount()}/4 Towers • Guard Lv.${townDefenseState.guardLevel} • ${townDefenseState.nationalDefenceStance.badgeTitle}",
            ctaLabel = if (surgeUrgent) "Defend" else "Bastion",
            kind = TownActionKind.BASTION_DEFENSE,
            isReadyNow = true,
            categoryTag = if (surgeUrgent) "SURGE!" else "Defense"
        )

        // 1. Guild Initiation or Board
        if (!isGuildMember) {
            val beginner = GuildQuestCatalog.quests.first { it.category == QuestCategory.BEGINNER_TRIAL }
            val beginnerActive = GuildQuestCatalog.isQuestActive(hero, beginner.id)
            val supplyDone = GuildQuestCatalog.isBeginnerSupplyDone(hero)
            items += TownActionItem(
                id = "town_guild_join",
                title = when {
                    beginnerActive && supplyDone -> "Initiation 2/2: Combat Test vs. Guild Dummy"
                    beginnerActive -> "Initiation 1/2: Supply Match & Combat Test"
                    else -> "Join the Adventurer's Guild"
                },
                subtitle = when {
                    beginnerActive && supplyDone -> "Face the Ironbound Training Dummy to earn your Guild Skill Rating & Crest!"
                    beginnerActive -> "Complete the Supply Match first, then pass the Guild Dummy Combat Test."
                    else -> "Sign up for the Beginner Quest (Supply Match + Combat Test) to earn your Skill Rating."
                },
                ctaLabel = when {
                    beginnerActive && supplyDone -> "Combat Test"
                    beginnerActive -> "Part 1/2"
                    else -> "Open Guild"
                },
                kind = if (beginnerActive) TownActionKind.ACTIVE_QUEST else TownActionKind.GUILD_HALL,
                isReadyNow = true,
                categoryTag = "Guild",
                targetId = beginner.id
            )
        } else {
            val availableContracts = GuildQuestCatalog.availableQuestsToAccept(hero, dynamicQuests)
            items += TownActionItem(
                id = "town_guild_board",
                title = "Adventurer's Guild (${activeQuests.size} Active • ${availableContracts.size} Open)",
                subtitle = "Accept new town or dungeon contracts, check Skill Rating & roll AI quests.",
                ctaLabel = "Open Guild",
                kind = TownActionKind.GUILD_HALL,
                isReadyNow = availableContracts.isNotEmpty(),
                categoryTag = "Guild"
            )
        }

        // 2. Active Quests ready to launch right now
        activeQuests.forEach { quest ->
            val beginnerSupplyDone = quest.category == QuestCategory.BEGINNER_TRIAL && GuildQuestCatalog.isBeginnerSupplyDone(hero)
            items += TownActionItem(
                id = "town_active_${quest.id}",
                title = if (quest.category == QuestCategory.BEGINNER_TRIAL) {
                    if (beginnerSupplyDone) "Initiation (2/2): Guild Dummy Combat Test"
                    else "Initiation (1/2): Supply Sorting Trial"
                } else {
                    "Active Quest: ${quest.title}"
                },
                subtitle = "+${quest.rewardGold}G • +${quest.rewardAp} AP • ${quest.category.label}",
                ctaLabel = when (quest.category) {
                    QuestCategory.BEGINNER_TRIAL -> if (beginnerSupplyDone) "Combat Test" else "Part 1/2"
                    QuestCategory.TOWN_MATCH, QuestCategory.TOWN_HIDDEN_OBJECTS -> "Play"
                    QuestCategory.TOWN_PATROL_COMBAT -> "Battle"
                    QuestCategory.DUNGEON_EXPEDITION -> "Dungeon"
                },
                kind = TownActionKind.ACTIVE_QUEST,
                isReadyNow = true,
                categoryTag = "Quest",
                targetId = quest.id
            )
        }

        // 2b. Triggered Equipment Quality Breakthrough Quests
        GameWorldCatalog.activeBreakthroughQuests(hero).forEach { qQuest ->
            items += TownActionItem(
                id = "town_quality_${qQuest.id}",
                title = qQuest.title,
                subtitle = "${qQuest.giver} • ${qQuest.fromQuality.displayName} Max -> ${qQuest.toQuality.displayName} Tier 1/10",
                ctaLabel = "Breakthrough",
                kind = TownActionKind.QUALITY_QUEST,
                isReadyNow = true,
                categoryTag = "Quality",
                targetId = qQuest.id
            )
        }

        // 3. Villager 3-Stage Story Chapters ready + Open Shops
        GameWorldCatalog.villagers.forEach { bp ->
            val memory = villagers.firstOrNull { it.id == bp.id }
            val affinity = memory?.affinity ?: 10L
            val readyChapter = EndgameCatalog.storiesForVillager(bp.id).firstOrNull {
                !endgameState.claimedStoryChapterIds.contains(it.id) && affinity >= it.requiredAffinity
            }
            if (readyChapter != null) {
                items += TownActionItem(
                    id = "town_story_${readyChapter.id}",
                    title = "${bp.name}: ${readyChapter.title}",
                    subtitle = "Story chapter ready at Affinity $affinity (+${readyChapter.rewardGold}G, +${readyChapter.rewardAp} AP).",
                    ctaLabel = "Read & Claim",
                    kind = TownActionKind.VILLAGER_STORY,
                    isReadyNow = true,
                    categoryTag = "Story",
                    targetId = bp.id
                )
            }
            if (bp.sellingPhases.isNotEmpty()) {
                val open = bp.isSellingIn(dayPhase)
                items += TownActionItem(
                    id = "town_shop_${bp.id}",
                    title = "${bp.name}'s Shop (${if (open) "Open Now" else bp.sellingScheduleLabel()})",
                    subtitle = if (open) "Selling gear upgrades, elixirs & companion treats." else "Use Pass Time when ready to visit this stall.",
                    ctaLabel = if (open) "Browse" else "Hours",
                    kind = TownActionKind.MASTER_SHOP,
                    isReadyNow = open,
                    categoryTag = "Shop",
                    targetId = bp.id
                )
            }
        }

        // 4. Town Events ready to celebrate
        val combinedEvents = (dynamicEvents + GuildQuestCatalog.townEvents).distinctBy { it.id }
        combinedEvents.forEach { evt ->
            val unlocked = GuildQuestCatalog.isTownEventUnlocked(hero, evt)
            val claimed = GuildQuestCatalog.isTownEventClaimed(hero, evt.id)
            if (unlocked && !claimed) {
                items += TownActionItem(
                    id = "town_event_${evt.id}",
                    title = "Town Event: ${evt.title}",
                    subtitle = "${evt.locationLabel} • +${evt.rewardGold}G, +${evt.rewardAp} AP",
                    ctaLabel = "Attend",
                    kind = TownActionKind.TOWN_EVENT,
                    isReadyNow = true,
                    categoryTag = "Event",
                    targetId = evt.id
                )
            }
        }

        // 5. Workshop Crafting & Profession Practice
        val craftable = GameWorldCatalog.craftRecipes.filter { recipe ->
            val profLv = GameWorldCatalog.professionLevel(GameWorldCatalog.professionXpFor(hero, recipe.profession))
            val canUpgrade = when (recipe.id) {
                "forge_weapon" -> GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)
                "inscribe_charm" -> GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)
                "upgrade_companion_crest" -> activeCreature != null
                else -> true
            }
            canUpgrade && profLv >= recipe.requiredProfLevel && hero.gold >= recipe.goldCost
        }
        craftable.forEach { recipe ->
            items += TownActionItem(
                id = "town_craft_${recipe.id}",
                title = "Craft: ${recipe.title}",
                subtitle = "${recipe.rewardSummary} (${recipe.goldCost}G)",
                ctaLabel = "Craft",
                kind = TownActionKind.WORKSHOP_CRAFT,
                isReadyNow = true,
                categoryTag = "Forge",
                targetId = recipe.id
            )
        }

        // Profession Watch Master mini-games (always free & always available!)
        ProfessionType.entries.forEach { prof ->
            val profXp = GameWorldCatalog.professionXpFor(hero, prof)
            val profLabel = GameWorldCatalog.professionRatingLabel(profXp)
            items += TownActionItem(
                id = "town_watch_${prof.name}",
                title = "Watch ${prof.masterName} (${prof.displayName} $profLabel)",
                subtitle = "Free mini-game to earn +Profession XP, +AP & Gold.",
                ctaLabel = "Practice",
                kind = TownActionKind.PROFESSION_WATCH,
                isReadyNow = true,
                categoryTag = "Skill",
                targetId = prof.name
            )
        }

        // 6. Lodging Rest & Master Schools
        val lodging = GuildQuestCatalog.highestUnlockedLodging(hero)
        if (lodging != null) {
            val affordable = hero.gold >= lodging.goldRestCost
            items += TownActionItem(
                id = "town_lodging_rest",
                title = "Rest at ${lodging.name}",
                subtitle = "${lodging.goldRestCost}G -> +${lodging.restApReward} AP, +${lodging.restElixirsReward} Elixir(s)",
                ctaLabel = "Rest",
                kind = TownActionKind.LODGING_REST,
                isReadyNow = affordable,
                categoryTag = "Inn",
                targetId = lodging.id
            )
        }

        GuildQuestCatalog.masterSchools.forEach { school ->
            if (GuildQuestCatalog.isSchoolUnlocked(hero, school) && hero.level >= school.minHeroLevel) {
                items += TownActionItem(
                    id = "town_school_${school.id}",
                    title = "Study at ${school.schoolName}",
                    subtitle = "${school.masterName} • ${school.statBonusSummary} (${school.tuitionGoldCost}G)",
                    ctaLabel = "Study",
                    kind = TownActionKind.MASTER_SCHOOL,
                    isReadyNow = hero.gold >= school.tuitionGoldCost,
                    categoryTag = "School",
                    targetId = school.id
                )
            }
        }

        // 7. Always allow speaking with villagers
        items += TownActionItem(
            id = "town_villager_chat",
            title = "Converse with Oakhaven Villagers",
            subtitle = "Build Affinity with Bram, Lyra, Vesper, Pippa & Kael to unlock Town Tiers & Story Acts.",
            ctaLabel = "Visit",
            kind = TownActionKind.VILLAGER_CHAT,
            isReadyNow = true,
            categoryTag = "Town",
            targetId = GameWorldCatalog.villagers.first().id
        )

        return items.sortedByDescending { it.isReadyNow }
    }

    fun computeTabCounts(
        hero: HeroProfile,
        villagers: List<VillagerMemory>,
        creatures: List<AetherCreature>,
        dynamicQuests: List<GuildQuestTemplate>,
        dynamicEvents: List<TownEventTemplate>,
        endgameState: EndgameProgressionState,
        townDefenseState: TownDefenseState = TownDefenseState()
    ): TabActionCounts {
        val activeCreature = creatures.firstOrNull { it.id == hero.activeCreatureId } ?: creatures.firstOrNull()
        val townItems = buildTownDirectory(hero, villagers, activeCreature, dynamicQuests, dynamicEvents, endgameState, townDefenseState)
        val townReady = townItems.count { it.isReadyNow && it.kind != TownActionKind.PROFESSION_WATCH && it.kind != TownActionKind.VILLAGER_CHAT }

        val activeNode = SphereGridCatalog.findNode(hero.activeNodeId)
        val canUnlockActive = activeNode != null &&
            !hero.unlockedNodeIds.contains(activeNode.id) &&
            SphereGridCatalog.canUnlockNode(hero, activeNode)
        val readyUpgrades = SphereGridCatalog.skillUpgrades.count {
            !hero.unlockedNodeIds.contains(it.id) && SphereGridCatalog.canUnlockUpgrade(hero, it)
        }
        val canAscendNow = if (SphereGridCatalog.baseTreeCompletion(hero).canAscend) 1 else 0
        val gridReady = (if (hero.ap >= 30L) 1 else 0) + (if (canUnlockActive) 1 else 0) + readyUpgrades + canAscendNow

        val unlockedHidden = BattleLootCatalog.hiddenDungeons.count { BattleLootCatalog.isHiddenDungeonUnlocked(hero, it) }
        val dungeonReady = 1 + unlockedHidden

        val arenaReady = GameWorldCatalog.arenaRivals.count { hero.level * 120L >= it.hp / 2L }.coerceAtLeast(1)

        val nowMs = System.currentTimeMillis()
        val readyErrands = endgameState.activeErrands.values.count { it.isReady(nowMs) }
        val readyEvolutions = creatures.count { EndgameCatalog.canEvolveCreature(hero, it) }
        val beastsReady = readyErrands + readyEvolutions

        return TabActionCounts(
            townReadyCount = townReady.coerceAtLeast(if (!GuildQuestCatalog.isGuildMember(hero)) 1 else 0),
            gridReadyCount = gridReady,
            dungeonReadyCount = dungeonReady,
            arenaReadyCount = arenaReady,
            beastsReadyCount = beastsReady
        )
    }
}
