package com.example.model

import kotlin.random.Random

enum class DungeonRoomType(val label: String) {
    ENTRANCE("Sanctum Threshold"),
    CLUE_SHRINE("Whispering Shrine"),
    PUZZLE_CHAMBER("Runic Mechanism"),
    SKIRMISH("Guardian Chamber"),
    TREASURE("Relic Vault"),
    CREATURE_DEN("Wild Spirit Hollow"),
    BOSS_STAIRS("Apex Sanctum Gate")
}

enum class DungeonBiome(val displayName: String) {
    FOREST_GROVE("Verdant Forest"),
    AMBER_CLOCKWORK("Amber Reliquary"),
    MIRROR_LABYRINTH("Mirror Sanctum"),
    FROST_CAVERN("Frost Hollow"),
    EMBER_CRUCIBLE("Ember Crucible"),
    ASTRAL_SPIRE("Astral Spire"),
    STONE_CATACOMBS("Stone Catacombs")
}

enum class PuzzleKind {
    RUNE_SUM,        // Toggle 4 runic plates (values) to hit exact target sum
    ELEMENT_PILLARS, // Rotate 3 pillars to match target elemental order
    CIPHER_LOCK      // Deduce 3-digit runic code from logic clues
}

data class DungeonPuzzle(
    val kind: PuzzleKind,
    val title: String,
    val rulesPrompt: String,
    val plateValues: List<Int> = emptyList(),       // For RUNE_SUM
    val targetSum: Int = 0,                         // For RUNE_SUM
    val selectedPlates: List<Boolean> = emptyList(),
    val targetElements: List<String> = emptyList(), // For ELEMENT_PILLARS
    val currentElements: List<String> = emptyList(),
    val targetCode: List<Int> = emptyList(),        // For CIPHER_LOCK
    val currentCode: List<Int> = emptyList(),
    val logicHints: List<String> = emptyList(),
    val solved: Boolean = false
) {
    fun checkSolved(): Boolean = when (kind) {
        PuzzleKind.RUNE_SUM -> {
            val sum = plateValues.zip(selectedPlates).sumOf { (value, on) -> if (on) value else 0 }
            sum == targetSum && selectedPlates.any { it }
        }
        PuzzleKind.ELEMENT_PILLARS -> currentElements == targetElements
        PuzzleKind.CIPHER_LOCK -> currentCode == targetCode
    }

    fun solutionSummaryForAi(): String = when (kind) {
        PuzzleKind.RUNE_SUM -> "Target sum is $targetSum using plates ${plateValues.joinToString(", ")}."
        PuzzleKind.ELEMENT_PILLARS -> "Pillar sequence is ${targetElements.joinToString(" -> ")}."
        PuzzleKind.CIPHER_LOCK -> "Set the 3 dials to satisfy all three equations: ${logicHints.joinToString("; ")}"
    }
}

data class DungeonRoom(
    val id: String,
    val row: Int,
    val col: Int,
    val type: DungeonRoomType,
    val visited: Boolean = false,
    val cleared: Boolean = false,
    val connectedTo: List<String> = emptyList(),
    val roomDescription: String = "",
    val aiClueText: String = "",
    val puzzle: DungeonPuzzle? = null,
    val enemyName: String = "",
    val enemyHp: Int = 0,
    val enemyAtk: Int = 0,
    val enemyDef: Int = 0,
    val wildSpeciesId: String? = null,
    val bossMechanic: BossPhaseMechanic = BossPhaseMechanic.NONE
)

data class DungeonRunState(
    val runId: String,
    val floorNumber: Int,
    val themeName: String,
    val gridSize: Int = 4,
    val currentRoomId: String,
    val rooms: Map<String, DungeonRoom>,
    val collectedClues: List<String> = emptyList(),
    val runGoldEarned: Int = 0,
    val runApEarned: Int = 0,
    val floorCompleted: Boolean = false,
    val isHiddenDungeon: Boolean = false,
    val hiddenDungeonId: String? = null,
    val goldMultiplier: Float = 1f,
    val floorModifier: DungeonFloorModifier = DungeonFloorModifier.NONE,
    val isEndlessSpire: Boolean = false,
    val spireFloor: Int = 0
) {
    fun biome(): DungeonBiome = MysteryDungeonGenerator.biomeForTheme(themeName)
}

object MysteryDungeonGenerator {
    fun biomeForTheme(themeName: String): DungeonBiome {
        val lower = themeName.lowercase()
        return when {
            lower.contains("verdant") || lower.contains("forest") || lower.contains("grove") || lower.contains("tree") || lower.contains("obelisk") ->
                DungeonBiome.FOREST_GROVE
            lower.contains("ember") || lower.contains("wyrm") || lower.contains("crucible") || lower.contains("magma") ->
                DungeonBiome.EMBER_CRUCIBLE
            lower.contains("frost") || lower.contains("ice") || lower.contains("glacial") ->
                DungeonBiome.FROST_CAVERN
            lower.contains("mirror") || lower.contains("refract") ->
                DungeonBiome.MIRROR_LABYRINTH
            lower.contains("amber") || lower.contains("clockwork") || lower.contains("reliquary") ->
                DungeonBiome.AMBER_CLOCKWORK
            lower.contains("spire") || lower.contains("eclipse") || lower.contains("starfall") || lower.contains("astral") ->
                DungeonBiome.ASTRAL_SPIRE
            else -> DungeonBiome.STONE_CATACOMBS
        }
    }

    data class ShrineClueSpot(
        val index: Int,
        val label: String,
        val hasClue: Boolean,
        val discoveryText: String
    )

    fun buildShrineClueSpots(
        roomId: String,
        floorNumber: Int,
        biome: DungeonBiome
    ): List<ShrineClueSpot> {
        val labels = when (biome) {
            DungeonBiome.FOREST_GROVE -> listOf("Hollow Oak", "Moss Basin", "Dew Lantern", "Fern Arch", "Root Shrine")
            DungeonBiome.FROST_CAVERN -> listOf("Ice Pillar", "Glacial Shelf", "Frost Urn", "Crystal Prism", "Snowy Niche")
            DungeonBiome.EMBER_CRUCIBLE -> listOf("Obsidian Forge", "Cinder Urn", "Magma Arch", "Basalt Altar", "Ember Brazier")
            DungeonBiome.MIRROR_LABYRINTH -> listOf("Prism Mirror", "Silver Pedestal", "Crystal Alcove", "Refracted Plinth", "Glass Mosaic")
            DungeonBiome.AMBER_CLOCKWORK -> listOf("Brass Gear", "Amber Plinth", "Pendulum Niche", "Clockwork Vault", "Riveted Urn")
            DungeonBiome.ASTRAL_SPIRE -> listOf("Star Altar", "Eclipse Sundial", "Void Alcove", "Comet Monolith", "Astral Basin")
            DungeonBiome.STONE_CATACOMBS -> listOf("Carved Pillar", "Dusty Urn", "Lantern Niche", "Stone Pedestal", "Cracked Mosaic")
        }
        val clueLore = listOf(
            "An etched directional glyph pulses faintly.",
            "Silver ink traces a hidden seal toward the Apex Gate.",
            "Resonant runes chime in answer to your guild crest!"
        )
        val decoyLore = listOf(
            "Only quiet dust & old echoes rest here.",
            "Nothing etched inside—the runes must be elsewhere."
        )
        val rng = Random(roomId.hashCode().toLong() * 131L + floorNumber.toLong() * 17L)
        val clueFlags = listOf(true, true, true, false, false).shuffled(rng)
        var clueIdx = 0
        var decoyIdx = 0
        return labels.mapIndexed { idx, label ->
            val hasClue = clueFlags[idx]
            val text = if (hasClue) clueLore[clueIdx++] else decoyLore[decoyIdx++]
            ShrineClueSpot(
                index = idx,
                label = label,
                hasClue = hasClue,
                discoveryText = text
            )
        }
    }

    private val themes = listOf(
        "Vault of Shifting Amber",
        "Moonwell Mirror Labyrinth",
        "Sunken Clockwork Reliquary",
        "Frost-Etched Prism Hollow",
        "Verdant Obelisk Depths"
    )

    private val elementChoices = listOf("Ember", "Tide", "Gale", "Stone")

    fun generateHiddenRun(
        template: HiddenDungeonTemplate,
        heroLevel: Int,
        seed: Long = System.currentTimeMillis()
    ): DungeonRunState {
        val floor = maxOf(template.minRecommendedLevel, heroLevel)
        return generateRun(
            floorNumber = floor,
            seed = seed,
            overrideTheme = template.name,
            customFoeNames = template.exclusiveMonsters,
            isHidden = true,
            hiddenId = template.id,
            goldMultiplier = template.bonusGoldMultiplier
        )
    }

    fun generateQuestRun(
        template: QuestDungeonTemplate,
        heroLevel: Int,
        seed: Long = System.currentTimeMillis()
    ): DungeonRunState {
        val floor = maxOf(template.minRecommendedLevel, heroLevel)
        return generateRun(
            floorNumber = floor,
            seed = seed,
            overrideTheme = template.name,
            customFoeNames = template.exclusiveMonsters,
            isHidden = true,
            hiddenId = template.id,
            goldMultiplier = template.bonusGoldMultiplier
        )
    }

    fun generateEndlessSpireRun(
        spireFloor: Int,
        heroLevel: Int,
        seed: Long = System.currentTimeMillis()
    ): DungeonRunState {
        val scaledFloor = maxOf(spireFloor + 1, heroLevel + spireFloor - 1)
        return generateRun(
            floorNumber = scaledFloor,
            seed = seed,
            overrideTheme = "Obsidian Endless Spire",
            customFoeNames = listOf(
                "Spire Chronos Guard",
                "Astral Voidstalker",
                "Apex Rune-Titan",
                "Sovereign Prism Drake"
            ),
            isHidden = false,
            hiddenId = null,
            goldMultiplier = 1.25f + spireFloor * 0.12f,
            isEndlessSpire = true,
            spireFloor = spireFloor
        )
    }

    fun generateRun(
        floorNumber: Int,
        seed: Long = System.currentTimeMillis(),
        overrideTheme: String? = null,
        customFoeNames: List<String>? = null,
        isHidden: Boolean = false,
        hiddenId: String? = null,
        goldMultiplier: Float = 1f,
        isEndlessSpire: Boolean = false,
        spireFloor: Int = 0
    ): DungeonRunState {
        val rng = Random(seed)
        val gridSize = 4
        val theme = overrideTheme ?: themes[rng.nextInt(themes.size)]
        val activeModifiers = DungeonFloorModifier.entries.filter { it != DungeonFloorModifier.NONE }
        val floorModifier = activeModifiers[rng.nextInt(activeModifiers.size)]
        val bossMechanics = BossPhaseMechanic.entries.filter { it != BossPhaseMechanic.NONE }
        val chosenBossMechanic = bossMechanics[rng.nextInt(bossMechanics.size)]

        // Build a randomized spanning tree + 2 extra loops on a 4x4 grid so every run has a new layout
        fun idOf(r: Int, c: Int) = "r_${r}_${c}"

        val adjacency = mutableMapOf<String, MutableSet<String>>()
        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                adjacency[idOf(r, c)] = mutableSetOf()
            }
        }

        val visited = mutableSetOf<Pair<Int, Int>>()
        val stack = ArrayDeque<Pair<Int, Int>>()
        val start = 0 to 0
        visited.add(start)
        stack.addLast(start)

        while (stack.isNotEmpty()) {
            val (r, c) = stack.last()
            val neighbors = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
                .filter { (nr, nc) -> nr in 0 until gridSize && nc in 0 until gridSize && (nr to nc) !in visited }
            if (neighbors.isEmpty()) {
                stack.removeLast()
            } else {
                val next = neighbors[rng.nextInt(neighbors.size)]
                adjacency[idOf(r, c)]?.add(idOf(next.first, next.second))
                adjacency[idOf(next.first, next.second)]?.add(idOf(r, c))
                visited.add(next)
                stack.addLast(next)
            }
        }

        // Add 2 extra random corridors for exploration choices
        repeat(2) {
            val r = rng.nextInt(gridSize - 1)
            val c = rng.nextInt(gridSize - 1)
            val target = if (rng.nextBoolean()) r + 1 to c else r to c + 1
            adjacency[idOf(r, c)]?.add(idOf(target.first, target.second))
            adjacency[idOf(target.first, target.second)]?.add(idOf(r, c))
        }

        // Assign room types dynamically on every entry
        val allCoords = (0 until gridSize).flatMap { r -> (0 until gridSize).map { c -> r to c } }
        val bossCoord = allCoords.filter { it != 0 to 0 && (it.first + it.second) >= 4 }.random(rng)
        val remaining = allCoords.filter { it != 0 to 0 && it != bossCoord }.shuffled(rng)

        val typeByCoord = mutableMapOf<Pair<Int, Int>, DungeonRoomType>()
        typeByCoord[0 to 0] = DungeonRoomType.ENTRANCE
        typeByCoord[bossCoord] = DungeonRoomType.BOSS_STAIRS

        val pool = listOf(
            DungeonRoomType.PUZZLE_CHAMBER,
            DungeonRoomType.PUZZLE_CHAMBER,
            DungeonRoomType.CLUE_SHRINE,
            DungeonRoomType.CLUE_SHRINE,
            DungeonRoomType.SKIRMISH,
            DungeonRoomType.SKIRMISH,
            DungeonRoomType.SKIRMISH,
            DungeonRoomType.TREASURE,
            DungeonRoomType.TREASURE,
            DungeonRoomType.CREATURE_DEN
        )
        remaining.forEachIndexed { idx, coord ->
            typeByCoord[coord] = pool.getOrElse(idx) {
                if (idx % 2 == 0) DungeonRoomType.SKIRMISH else DungeonRoomType.CLUE_SHRINE
            }
        }

        val speciesPool = GameWorldCatalog.creatureSpecies
        val rooms = allCoords.associate { coord ->
            val id = idOf(coord.first, coord.second)
            val type = typeByCoord[coord] ?: DungeonRoomType.CLUE_SHRINE
            val scaleHp = 110 + floorNumber * 35
            val scaleAtk = 11 + floorNumber * 3
            val room = when (type) {
                DungeonRoomType.ENTRANCE -> DungeonRoom(
                    id = id, row = coord.first, col = coord.second, type = type,
                    visited = true, cleared = true,
                    connectedTo = adjacency[id]?.toList().orEmpty(),
                    roomDescription = "You step through the shifting threshold of the $theme (Floor $floorNumber)."
                )
                DungeonRoomType.PUZZLE_CHAMBER -> DungeonRoom(
                    id = id, row = coord.first, col = coord.second, type = type,
                    connectedTo = adjacency[id]?.toList().orEmpty(),
                    puzzle = buildPuzzle(rng, floorNumber),
                    roomDescription = "Ancient mechanisms hum across the flagstones, awaiting a keen mind."
                )
                DungeonRoomType.CLUE_SHRINE -> DungeonRoom(
                    id = id, row = coord.first, col = coord.second, type = type,
                    connectedTo = adjacency[id]?.toList().orEmpty(),
                    roomDescription = "A glowing pedestal holds carved fragments left by earlier Guild explorers."
                )
                DungeonRoomType.SKIRMISH -> {
                    val foeNames = customFoeNames ?: listOf(
                        "Runebound Sentinel",
                        "Hollow Stalker",
                        "Prism Construct",
                        "Ember Gargoyle",
                        "Astral Wraith",
                        "Sylvan Chimera"
                    )
                    DungeonRoom(
                        id = id, row = coord.first, col = coord.second, type = type,
                        connectedTo = adjacency[id]?.toList().orEmpty(),
                        enemyName = foeNames[rng.nextInt(foeNames.size)],
                        enemyHp = if (isHidden) (scaleHp * 1.25f).toInt() else scaleHp,
                        enemyAtk = if (isHidden) scaleAtk + 4 else scaleAtk,
                        enemyDef = (if (isHidden) 8 else 6) + floorNumber * 2,
                        roomDescription = if (isHidden) {
                            "A secret sanctum guardian materializes from shimmering rift-light."
                        } else {
                            "A sanctum guardian awakens as your lantern cuts through the mist."
                        }
                    )
                }
                DungeonRoomType.TREASURE -> DungeonRoom(
                    id = id, row = coord.first, col = coord.second, type = type,
                    connectedTo = adjacency[id]?.toList().orEmpty(),
                    roomDescription = "A gilded coffer rests inside a ring of dormant ward-stones."
                )
                DungeonRoomType.CREATURE_DEN -> {
                    val wild = speciesPool[rng.nextInt(speciesPool.size)]
                    DungeonRoom(
                        id = id, row = coord.first, col = coord.second, type = type,
                        connectedTo = adjacency[id]?.toList().orEmpty(),
                        wildSpeciesId = wild.id,
                        roomDescription = "A curious wild ${wild.archetypeName} peers at you from luminous moss."
                    )
                }
                DungeonRoomType.BOSS_STAIRS -> DungeonRoom(
                    id = id, row = coord.first, col = coord.second, type = type,
                    connectedTo = adjacency[id]?.toList().orEmpty(),
                    enemyName = when {
                        isEndlessSpire -> "Apex Archon of Spire Floor $spireFloor"
                        isHidden -> "Sovereign of $theme"
                        else -> "Warden of Floor $floorNumber"
                    },
                    enemyHp = if (isHidden || isEndlessSpire) (scaleHp + 115 + spireFloor * 18) else (scaleHp + 80),
                    enemyAtk = if (isHidden || isEndlessSpire) (scaleAtk + 7 + spireFloor * 2) else (scaleAtk + 5),
                    enemyDef = (if (isHidden || isEndlessSpire) 12 else 10) + floorNumber * 2,
                    bossMechanic = chosenBossMechanic,
                    roomDescription = if (isEndlessSpire) {
                        "Spire Floor $spireFloor surges with ${floorModifier.title}. Vanquish the Apex Archon to ascend!"
                    } else if (isHidden) {
                        "The hidden heart of $theme pulses with ancient treasure—vanquish its Sovereign!"
                    } else {
                        "The Apex Sanctum Gate towers ahead—defeat its Warden to claim Key Spheres and advance!"
                    }
                )
            }
            id to room
        }

        return DungeonRunState(
            runId = "run_${seed}",
            floorNumber = floorNumber,
            themeName = theme,
            gridSize = gridSize,
            currentRoomId = "r_0_0",
            rooms = rooms,
            isHiddenDungeon = isHidden,
            hiddenDungeonId = hiddenId,
            goldMultiplier = goldMultiplier + floorModifier.goldMultiplierBonus,
            floorModifier = floorModifier,
            isEndlessSpire = isEndlessSpire,
            spireFloor = spireFloor
        )
    }

    private fun buildPuzzle(rng: Random, floor: Int): DungeonPuzzle {
        return when (rng.nextInt(3)) {
            0 -> {
                // Guaranteed solvable subset sum
                val values = List(4) { rng.nextInt(2, 10 + floor * 2) }
                val chosenIndices = listOf(0, 1, 2, 3).shuffled(rng).take(rng.nextInt(2, 4))
                val target = chosenIndices.sumOf { values[it] }
                DungeonPuzzle(
                    kind = PuzzleKind.RUNE_SUM,
                    title = "Runic Pressure Plates",
                    rulesPrompt = "Activate a combination of pressure plates whose values total exactly $target.",
                    plateValues = values,
                    targetSum = target,
                    selectedPlates = List(4) { false }
                )
            }
            1 -> {
                val target = List(3) { elementChoices[rng.nextInt(elementChoices.size)] }
                val initial = List(3) { idx ->
                    val targetIdx = elementChoices.indexOf(target[idx])
                    elementChoices[(targetIdx + 1 + rng.nextInt(3)) % elementChoices.size]
                }
                DungeonPuzzle(
                    kind = PuzzleKind.ELEMENT_PILLARS,
                    title = "Elemental Conduit Alignment",
                    rulesPrompt = "Rotate the three pillars to match the sanctum's elemental harmony.",
                    targetElements = target,
                    currentElements = initial,
                    logicHints = listOf(
                        "Pillar I resonates with ${target[0]}.",
                        "Pillar II echoes ${target[1]}, while Pillar III anchors ${target[2]}."
                    )
                )
            }
            else -> {
                val a = rng.nextInt(1, 7)
                val b = rng.nextInt(1, 7)
                var c = rng.nextInt(1, 7)
                if (a == 1 && b == 1 && c == 1) {
                    c = 2
                }
                DungeonPuzzle(
                    kind = PuzzleKind.CIPHER_LOCK,
                    title = "Aether Cipher Dial",
                    rulesPrompt = "Set the 3 dials (digits 1–6) so all three seal equations match.",
                    targetCode = listOf(a, b, c),
                    currentCode = listOf(1, 1, 1),
                    logicHints = listOf(
                        "First digit + Second digit equals ${a + b}.",
                        "Second digit + Third digit equals ${b + c}.",
                        "Third digit is ${if (c % 2 == 0) "even" else "odd"} and equals $c."
                    )
                )
            }
        }
    }
}
