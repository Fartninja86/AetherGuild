package com.example.model

enum class RadarMarkerKind(
    val label: String,
    val accentHex: Long,
    val minHeroLevel: Int
) {
    MONSTER("Monster", 0xFFFF5252, 1),
    HERB("Herb & Flora", 0xFF5EE2A0, 1),
    NPC("Town NPC", 0xFF4CC4E8, 1),
    QUEST_OBJECTIVE("Quest Objective", 0xFFE3B341, 1),
    HIDDEN_AREA("Hidden Area", 0xFFA28CFF, 8),
    UNKNOWN_AREA("Unknown Fog", 0xFF78859E, 1)
}

data class AreaRadarMarker(
    val id: String,
    val label: String,
    val detail: String,
    val kind: RadarMarkerKind,
    val xFrac: Float, // 0.08f..0.92f inside radar
    val yFrac: Float,
    val requiredLevel: Int = 1,
    val entityLevel: Int? = null
)

data class ActiveRadarSnapshot(
    val areaTitle: String,
    val areaShortName: String,
    val actOrZoneLabel: String,
    val heroLevel: Int,
    val radarSenseLabel: String,
    val visibleMarkers: List<AreaRadarMarker>,
    val concealedByLevelCount: Int,
    val concealedUnmetObjectivesCount: Int,
    val nextSensorUnlockHint: String?
)

/**
 * Computes the real-time corner radar & expanded area map for the player's current location.
 * - Filters Monsters, Rare Herbs & Hidden Areas by the player's current Hero Level.
 * - Strictly conceals future Act / Chapter objectives & unreached Act locations until their
 *   quest/chapter objective has actually been unlocked/given.
 */
object ActiveAreaRadarEngine {

    private data class AreaEntitySpec(
        val id: String,
        val label: String,
        val detail: String,
        val kind: RadarMarkerKind,
        val xFrac: Float,
        val yFrac: Float,
        val requiredLevel: Int,
        val entityLevel: Int? = null
    )

    fun buildSnapshot(
        hero: HeroProfile,
        currentTabName: String,
        storyProgress: NomadStoryProgress,
        activeSaga: GeneratedSaga,
        sagaProgress: SagaRunProgress,
        mountState: MountAndTravelState,
        activeQuests: List<GuildQuestTemplate>,
        activeDungeon: DungeonRunState?,
        townDefenseState: TownDefenseState = TownDefenseState()
    ): ActiveRadarSnapshot {
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val senseLabel = when {
            lvl >= 8 -> "Deep Resonance"
            lvl >= 5 -> "Sharp Sight"
            lvl >= 3 -> "Keen Senses"
            else -> "Basic Sight"
        }
        val nextUnlockHint = "Your perception of wild flora, looming threats, and hidden paths deepens naturally as you grow stronger."

        if (activeDungeon != null && currentTabName == "DUNGEON") {
            return buildDungeonSnapshot(
                hero = hero,
                lvl = lvl,
                senseLabel = senseLabel,
                nextUnlockHint = nextUnlockHint,
                dungeon = activeDungeon
            )
        }

        val currentNode = MountAndWorldMapCatalog.nodeById(mountState.currentMapNodeId)
        val currentTownId = currentNode.linkedStoryTown ?: storyProgress.currentTownId

        val visible = mutableListOf<AreaRadarMarker>()
        var concealedByLevel = 0
        var concealedUnmetObjectives = 0

        // 1. Area baseline entities (NPCs, Level-gated Herbs, Level-gated Monsters, Hidden Areas)
        val areaSpecs = entitiesForArea(currentNode.id)
        areaSpecs.forEach { spec ->
            if (lvl >= spec.requiredLevel) {
                visible += AreaRadarMarker(
                    id = spec.id,
                    label = spec.label,
                    detail = spec.detail,
                    kind = spec.kind,
                    xFrac = spec.xFrac,
                    yFrac = spec.yFrac,
                    requiredLevel = spec.requiredLevel,
                    entityLevel = spec.entityLevel
                )
            } else {
                concealedByLevel++
            }
        }

        // 2. Main Storyline Chapter Objectives — ONLY if the objective has been GIVEN / unlocked!
        val nextStoryChapter = storyProgress.nextUncompletedChapter()
        NomadStoryCatalog.chapters.forEach { ch ->
            val unlocked = storyProgress.isChapterUnlocked(ch)
            val completed = storyProgress.isChapterCompleted(ch.id)
            if (!unlocked && !completed) {
                concealedUnmetObjectives++
            } else if (unlocked && !completed && ch.id == nextStoryChapter?.id) {
                if (ch.townId == currentTownId) {
                    visible += AreaRadarMarker(
                        id = "obj_story_${ch.id}",
                        label = "Act ${ch.actNumber} Ch.${ch.chapterNumber}: ${ch.title}",
                        detail = "Active Story Objective • Speak with locals / confront threat here.",
                        kind = RadarMarkerKind.QUEST_OBJECTIVE,
                        xFrac = 0.56f,
                        yFrac = 0.36f,
                        requiredLevel = 1
                    )
                } else {
                    visible += AreaRadarMarker(
                        id = "obj_story_compass_${ch.id}",
                        label = "Story Lead → ${NomadStoryCatalog.townSpec(ch.townId).name}",
                        detail = "Unlocked Objective in ${NomadStoryCatalog.townSpec(ch.townId).name}: ${ch.title}",
                        kind = RadarMarkerKind.QUEST_OBJECTIVE,
                        xFrac = 0.84f,
                        yFrac = 0.24f,
                        requiredLevel = 1
                    )
                }
            }
        }

        // 3. Random Procedural Saga Objective — ONLY show the currently unlocked chapter, NEVER future locked ones!
        val curSagaChapter = sagaProgress.nextChapter(activeSaga)?.takeIf { sagaProgress.isUnlocked(activeSaga, it) }
        val remainingLockedSaga = activeSaga.chapters.count { !sagaProgress.isUnlocked(activeSaga, it) && !sagaProgress.isCompleted(it.id) }
        concealedUnmetObjectives += remainingLockedSaga
        if (curSagaChapter != null) {
            visible += AreaRadarMarker(
                id = "obj_saga_${curSagaChapter.id}",
                label = "Saga Ch.${curSagaChapter.chapterNumber}: ${curSagaChapter.title}",
                detail = "Active Saga Objective (${curSagaChapter.kind.name.lowercase().replace('_', ' ')})",
                kind = RadarMarkerKind.QUEST_OBJECTIVE,
                xFrac = 0.36f,
                yFrac = 0.30f,
                requiredLevel = 1
            )
        }

        // 4. Active Guild Quests already accepted/given to player
        activeQuests.take(2).forEachIndexed { idx, q ->
            visible += AreaRadarMarker(
                id = "obj_guild_${q.id}",
                label = q.title,
                detail = "Active Guild Objective (+${q.rewardGold}G)",
                kind = RadarMarkerKind.QUEST_OBJECTIVE,
                xFrac = if (idx == 0) 0.28f else 0.72f,
                yFrac = if (idx == 0) 0.62f else 0.56f,
                requiredLevel = 1
            )
        }

        // 4b. Oakhaven Bastion Commander, Rift Surge Front & Active NPC Rescue Missions
        if (currentNode.id == "oakhaven") {
            val cmd = townDefenseState.assignedCommander
            visible += AreaRadarMarker(
                id = "npc_commander_${cmd.name}",
                label = "${cmd.shortName} (Bastion Cmd)",
                detail = "${cmd.title} • ${townDefenseState.nationalDefenceStance.badgeTitle}",
                kind = RadarMarkerKind.NPC,
                xFrac = 0.54f,
                yFrac = 0.24f,
                requiredLevel = 1
            )
            if (townDefenseState.surgeActive || townDefenseState.riftPressure >= 65) {
                visible += AreaRadarMarker(
                    id = "surge_front_oakhaven",
                    label = if (townDefenseState.surgeActive) "ACTIVE MONSTER SURGE!" else "Rising Rift Surge (${townDefenseState.riftPressure}%)",
                    detail = "Oakhaven Gate Perimeter • Wall ${townDefenseState.wallCurrentHp}/${townDefenseState.wallMaxHp()} HP",
                    kind = RadarMarkerKind.MONSTER,
                    xFrac = 0.86f,
                    yFrac = 0.34f,
                    requiredLevel = 1,
                    entityLevel = townDefenseState.pendingSurgeTier * 2
                )
            }
            townDefenseState.activeRescueQuests.firstOrNull { !it.completed }?.let { rescue ->
                visible += AreaRadarMarker(
                    id = "rescue_${rescue.id}",
                    label = "Rescue: ${rescue.endangeredGroup}",
                    detail = "${rescue.title} (${rescue.location}) • Cmd: ${rescue.assignedCommander.shortName}",
                    kind = RadarMarkerKind.QUEST_OBJECTIVE,
                    xFrac = 0.24f,
                    yFrac = 0.40f,
                    requiredLevel = 1
                )
            }
        }

        // 5. Unknown Fog Sectors — generic fog for unvisited outskirt zones & unmet Act towns (zero spoilers!)
        val lockedTownCount = MountAndWorldMapCatalog.mapNodes.count { !mountState.isNodeUnlocked(it, storyProgress) }
        visible += AreaRadarMarker(
            id = "unk_outskirts_${currentNode.id}",
            label = "Uncharted Wilds (???)",
            detail = "Fogged frontier sector. Explore & advance your level to chart.",
            kind = RadarMarkerKind.UNKNOWN_AREA,
            xFrac = 0.85f,
            yFrac = 0.78f,
            requiredLevel = 1
        )
        if (lockedTownCount > 0) {
            visible += AreaRadarMarker(
                id = "unk_future_acts",
                label = "Distant Mist-Shrouded Horizon (???)",
                detail = "Uncharted territory beyond your current path.",
                kind = RadarMarkerKind.UNKNOWN_AREA,
                xFrac = 0.14f,
                yFrac = 0.18f,
                requiredLevel = 1
            )
        }

        val actBanner = when (currentTabName) {
            "ARENA" -> "Arena Circuit • Lv.$lvl"
            "CREATURES" -> "Beast Sanctuary • Lv.$lvl"
            "SPHERE_GRID" -> "Sphere Nexus • Lv.$lvl"
            else -> currentNode.regionTag
        }

        return ActiveRadarSnapshot(
            areaTitle = currentNode.name,
            areaShortName = currentNode.shortName,
            actOrZoneLabel = actBanner,
            heroLevel = lvl,
            radarSenseLabel = senseLabel,
            visibleMarkers = visible,
            concealedByLevelCount = concealedByLevel,
            concealedUnmetObjectivesCount = concealedUnmetObjectives,
            nextSensorUnlockHint = nextUnlockHint
        )
    }

    private fun buildDungeonSnapshot(
        hero: HeroProfile,
        lvl: Int,
        senseLabel: String,
        nextUnlockHint: String?,
        dungeon: DungeonRunState
    ): ActiveRadarSnapshot {
        val visible = mutableListOf<AreaRadarMarker>()
        var concealedByLevel = 0
        val currentRoom = dungeon.rooms[dungeon.currentRoomId]
        val maxSpan = (dungeon.gridSize - 1).coerceAtLeast(1).toFloat()

        dungeon.rooms.values.forEach { room ->
            val x = 0.14f + (room.col / maxSpan) * 0.72f
            val y = 0.16f + (room.row / maxSpan) * 0.68f
            val isAdjacent = currentRoom?.connectedTo?.contains(room.id) == true
            val isKnown = room.visited || isAdjacent || room.id == dungeon.currentRoomId

            when {
                !isKnown -> {
                    // Secret/treasure rooms can be pinged early if hero is Lv.8+, else Unknown Fog
                    if ((room.type == DungeonRoomType.TREASURE || room.type == DungeonRoomType.CLUE_SHRINE) && lvl >= 8) {
                        visible += AreaRadarMarker(
                            id = "d_hid_${room.id}",
                            label = "Hidden ${room.type.label}",
                            detail = "Detected by Lv.8+ Hidden Resonance!",
                            kind = RadarMarkerKind.HIDDEN_AREA,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 8
                        )
                    } else {
                        if (room.type == DungeonRoomType.TREASURE) concealedByLevel++
                        visible += AreaRadarMarker(
                            id = "d_unk_${room.id}",
                            label = "Unexplored Room ???",
                            detail = "Beyond current dungeon sightline.",
                            kind = RadarMarkerKind.UNKNOWN_AREA,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 1
                        )
                    }
                }
                room.type == DungeonRoomType.BOSS_STAIRS -> {
                    val hasClues = dungeon.collectedClues.size >= 2 || room.visited
                    if (hasClues) {
                        visible += AreaRadarMarker(
                            id = "d_boss_${room.id}",
                            label = "Floor ${dungeon.floorNumber} Boss Gate",
                            detail = "Objective: Defeat ${room.enemyName.ifBlank { "Floor Guardian" }}",
                            kind = RadarMarkerKind.QUEST_OBJECTIVE,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 1,
                            entityLevel = (dungeon.floorNumber * 3 + 2)
                        )
                    } else {
                        visible += AreaRadarMarker(
                            id = "d_boss_fog_${room.id}",
                            label = "Sealed Gate (Need Shrine Clues)",
                            detail = "Collect Shrine clues first to reveal Guardian objective.",
                            kind = RadarMarkerKind.UNKNOWN_AREA,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 1
                        )
                    }
                }
                room.type == DungeonRoomType.SKIRMISH && !room.cleared -> {
                    visible += AreaRadarMarker(
                        id = "d_mon_${room.id}",
                        label = room.enemyName.ifBlank { "Dungeon Fiend" },
                        detail = "Active threat (Lv.${dungeon.floorNumber * 2 + 1})",
                        kind = RadarMarkerKind.MONSTER,
                        xFrac = x,
                        yFrac = y,
                        requiredLevel = 1,
                        entityLevel = dungeon.floorNumber * 2 + 1
                    )
                }
                room.type == DungeonRoomType.CREATURE_DEN && !room.cleared -> {
                    if (lvl >= 3) {
                        visible += AreaRadarMarker(
                            id = "d_herb_${room.id}",
                            label = "Wild Spirit & Moss",
                            detail = "Bond creature & gather cave flora (Lv.3+ Radar)",
                            kind = RadarMarkerKind.HERB,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 3
                        )
                    } else {
                        concealedByLevel++
                    }
                }
                room.type == DungeonRoomType.TREASURE && !room.cleared -> {
                    if (lvl >= 8 || dungeon.collectedClues.isNotEmpty()) {
                        visible += AreaRadarMarker(
                            id = "d_tr_${room.id}",
                            label = "Hidden Relic Cache",
                            detail = "Treasure chest waiting in chamber.",
                            kind = RadarMarkerKind.HIDDEN_AREA,
                            xFrac = x,
                            yFrac = y,
                            requiredLevel = 8
                        )
                    } else {
                        concealedByLevel++
                    }
                }
                room.type == DungeonRoomType.CLUE_SHRINE && !room.cleared -> {
                    visible += AreaRadarMarker(
                        id = "d_shrine_${room.id}",
                        label = "Whispering Shrine",
                        detail = "Objective: Inspect Shrine to unlock Floor Gate.",
                        kind = RadarMarkerKind.QUEST_OBJECTIVE,
                        xFrac = x,
                        yFrac = y,
                        requiredLevel = 1
                    )
                }
            }
        }

        return ActiveRadarSnapshot(
            areaTitle = "Floor ${dungeon.floorNumber} • ${dungeon.themeName}",
            areaShortName = "Dungeon F${dungeon.floorNumber}",
            actOrZoneLabel = "Active Expedition • ${dungeon.collectedClues.size} Clues",
            heroLevel = lvl,
            radarSenseLabel = senseLabel,
            visibleMarkers = visible,
            concealedByLevelCount = concealedByLevel,
            concealedUnmetObjectivesCount = if (dungeon.collectedClues.size < 2) 1 else 0,
            nextSensorUnlockHint = nextUnlockHint
        )
    }

    private fun entitiesForArea(nodeId: String): List<AreaEntitySpec> = when (nodeId) {
        "oakhaven" -> listOf(
            AreaEntitySpec("npc_elara", "Elara (Apothecary)", "Merchant & Healer", RadarMarkerKind.NPC, 0.34f, 0.48f, 1),
            AreaEntitySpec("npc_garrick", "Blacksmith Garrick", "Weapon Forge", RadarMarkerKind.NPC, 0.62f, 0.44f, 1),
            AreaEntitySpec("npc_lyra", "Scout Lyra", "Frontier Guide", RadarMarkerKind.NPC, 0.48f, 0.66f, 1),
            AreaEntitySpec("herb_dew", "Dew-Petal Herb", "Common Herb (+1 in Drizzle)", RadarMarkerKind.HERB, 0.22f, 0.56f, 1),
            AreaEntitySpec("herb_sun", "Sun-Shard Bloom", "Common Plaza Flora", RadarMarkerKind.HERB, 0.52f, 0.78f, 1),
            AreaEntitySpec("herb_star_moss", "Starlight Moss", "Lv.3+ Arcane Herb", RadarMarkerKind.HERB, 0.76f, 0.62f, 3),
            AreaEntitySpec("mon_slime", "Meadow Slime", "Field Monster Lv.1", RadarMarkerKind.MONSTER, 0.18f, 0.74f, 1, 1),
            AreaEntitySpec("mon_wolf", "Briar Direwolf", "Border Stalker Lv.3", RadarMarkerKind.MONSTER, 0.74f, 0.26f, 1, 3),
            AreaEntitySpec("mon_alpha_golem", "Runic Quarry Golem", "Lv.5+ Elite Threat", RadarMarkerKind.MONSTER, 0.84f, 0.46f, 5, 6),
            AreaEntitySpec("hid_oak_vault", "Hidden: Forgotten Root-Cellar", "Lv.8+ Secret Sanctum beneath Old Oak", RadarMarkerKind.HIDDEN_AREA, 0.20f, 0.26f, 8)
        )
        "timberwind_crossroads" -> listOf(
            AreaEntitySpec("npc_barnaby", "Miller Barnaby", "Cup Host & Feed Merchant", RadarMarkerKind.NPC, 0.46f, 0.52f, 1),
            AreaEntitySpec("herb_clover", "Windleaf Clover", "Common Meadow Herb", RadarMarkerKind.HERB, 0.30f, 0.68f, 1),
            AreaEntitySpec("herb_gale_fern", "Gale-Crest Fern", "Lv.3+ High-Tempo Herb", RadarMarkerKind.HERB, 0.66f, 0.34f, 3),
            AreaEntitySpec("mon_boar", "Tusked Charger", "Road Monster Lv.2", RadarMarkerKind.MONSTER, 0.26f, 0.38f, 1, 2),
            AreaEntitySpec("mon_harpy", "Ridge Wind-Talon", "Lv.5+ Aerial Elite", RadarMarkerKind.MONSTER, 0.78f, 0.52f, 5, 5),
            AreaEntitySpec("hid_windmill", "Hidden: Windmill Smuggler Loft", "Lv.8+ Secret Stash", RadarMarkerKind.HIDDEN_AREA, 0.62f, 0.76f, 8)
        )
        "moonbrook_stables" -> listOf(
            AreaEntitySpec("npc_sylvi", "Ranger Sylvi", "Highland Rider Trainer", RadarMarkerKind.NPC, 0.44f, 0.48f, 1),
            AreaEntitySpec("herb_frostcap", "Frostcap Herb", "Common Alpine Herb", RadarMarkerKind.HERB, 0.24f, 0.62f, 1),
            AreaEntitySpec("herb_moonpetal", "Moonpetal Lotus", "Lv.3+ Rare Night Herb", RadarMarkerKind.HERB, 0.72f, 0.28f, 3),
            AreaEntitySpec("mon_lynx", "Alpine Prowler", "Wild Cat Lv.3", RadarMarkerKind.MONSTER, 0.30f, 0.26f, 1, 3),
            AreaEntitySpec("mon_griffin_rogue", "Feral Sky-Griffin", "Lv.5+ Elite Beast", RadarMarkerKind.MONSTER, 0.76f, 0.66f, 5, 6),
            AreaEntitySpec("hid_crystal_grotto", "Hidden: Moonbrook Crystal Grotto", "Lv.8+ Resonance Cave", RadarMarkerKind.HIDDEN_AREA, 0.16f, 0.44f, 8)
        )
        "cinderwatch" -> listOf(
            AreaEntitySpec("npc_bram", "Tinker Bram", "Magitek Pilot & Engineer", RadarMarkerKind.NPC, 0.48f, 0.50f, 1),
            AreaEntitySpec("npc_maren", "Captain Maren Voss", "Harbor Commander", RadarMarkerKind.NPC, 0.62f, 0.36f, 1),
            AreaEntitySpec("herb_ashroot", "Cinder-Ash Root", "Common Scorched Herb", RadarMarkerKind.HERB, 0.28f, 0.70f, 1),
            AreaEntitySpec("herb_emberbloom", "Ember-Lotus", "Lv.3+ Magma Herb", RadarMarkerKind.HERB, 0.74f, 0.64f, 3),
            AreaEntitySpec("mon_mech_crab", "Scrap-Claw Crab", "Port Monster Lv.4", RadarMarkerKind.MONSTER, 0.22f, 0.42f, 1, 4),
            AreaEntitySpec("mon_magma_drake", "Vent Magma-Drake", "Lv.5+ Elite Wyrm", RadarMarkerKind.MONSTER, 0.80f, 0.32f, 5, 7),
            AreaEntitySpec("hid_smuggler_cove", "Hidden: Smuggler's Tidal Cove", "Lv.8+ Secret Harbor Cache", RadarMarkerKind.HIDDEN_AREA, 0.18f, 0.80f, 8)
        )
        else -> listOf(
            // aurelia_capital
            AreaEntitySpec("npc_lyris", "Grand Marshal Lyris", "Imperial Champion", RadarMarkerKind.NPC, 0.50f, 0.46f, 1),
            AreaEntitySpec("herb_sungrass", "Imperial Sungrass", "Common Royal Herb", RadarMarkerKind.HERB, 0.32f, 0.66f, 1),
            AreaEntitySpec("herb_astral_iris", "Astral Sovereign Iris", "Lv.3+ Celestial Herb", RadarMarkerKind.HERB, 0.68f, 0.30f, 3),
            AreaEntitySpec("mon_sentinel", "Rift-Touched Gargoyle", "Spire Guard Lv.5", RadarMarkerKind.MONSTER, 0.24f, 0.32f, 5, 8),
            AreaEntitySpec("mon_void_knight", "Eclipse Vanguard", "Lv.5+ Boss-Tier Elite", RadarMarkerKind.MONSTER, 0.78f, 0.64f, 5, 10),
            AreaEntitySpec("hid_star_vault", "Hidden: Aurelia Star-Vault", "Lv.8+ Imperial Secret", RadarMarkerKind.HIDDEN_AREA, 0.44f, 0.80f, 8)
        )
    }
}
