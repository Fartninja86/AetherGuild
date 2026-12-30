package com.example.data

import android.util.Log
import com.example.audio.CustomBardBallad
import com.example.audio.EventMusicGenre
import com.example.model.ArenaRivalTemplate
import com.example.model.CreatureSpecies
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.GuildQuestTemplate
import com.example.model.HeroProfile
import com.example.model.NationalDefenceStance
import com.example.model.NpcRescueQuest
import com.example.model.PowerfulNpcCommander
import com.example.model.ProfessionType
import com.example.model.QuestCategory
import com.example.model.TownDayPhase
import com.example.model.TownDefenseState
import com.example.model.TownEventTemplate
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AetherAiEngine"
private const val PRIMARY_TIMEOUT_MS = 14_000L
private const val FALLBACK_TIMEOUT_MS = 18_000L
private const val FAST_TIMEOUT_MS = 7_500L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiVillagerReply(
    val dialogue: String,
    val memorySummary: String,
    val affinityDelta: Int
)

data class AiDungeonFlavor(
    val roomDescription: String,
    val clueText: String
)

data class AiRivalIntro(
    val taunt: String,
    val tacticalRead: String
)

data class AiCreatureBio(
    val customName: String,
    val epithet: String,
    val personality: String,
    val lore: String
)

data class AiLiteRecommendation(
    val turnOffAnimations: Boolean,
    val useLowGraphics: Boolean,
    val reason: String
)

data class AiBastionCommandBriefing(
    val commander: PowerfulNpcCommander,
    val directive: String,
    val rescueQuest: NpcRescueQuest
)

data class AiSystemAuditAnalysis(
    val headline: String,
    val recommendedAction: String,
    val suggestLiteMode: Boolean,
    val suggestHdRepair: Boolean
)

class AetherAiEngine {

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long = PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    private fun systemPrompt() = content {
        text(
            "You are the AI Game Master for Riftborn Exile, a cozy yet heroic fantasy action RPG. " +
                "Write concise, vivid, charming prose (never break character, never emit markdown code fences). " +
                "Keep all responses PG-13 and tightly aligned with the game state provided."
        )
    }

    private fun textModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt(),
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = com.google.firebase.ai.type.thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy { textModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackTextModel by lazy { textModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val fastTextModel by lazy { textModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val villagerSchema = Schema.obj(
        properties = mapOf(
            "dialogue" to Schema.string(description = "Villager spoken reply in 2-3 warm sentences referencing routine & memories"),
            "memorySummary" to Schema.string(description = "Short 1-sentence memory note of the player's choice/intent"),
            "affinityDelta" to Schema.integer(description = "Affinity change between 1 and 8")
        )
    )

    private val dungeonSchema = Schema.obj(
        properties = mapOf(
            "roomDescription" to Schema.string(description = "2-sentence atmospheric description of the dungeon chamber"),
            "clueText" to Schema.string(description = "Cryptic 1-2 sentence clue hinting at the puzzle or guardian ahead")
        )
    )

    private val rivalSchema = Schema.obj(
        properties = mapOf(
            "taunt" to Schema.string(description = "2-sentence pre-duel rival banter referencing hero's class or arena rank"),
            "tacticalRead" to Schema.string(description = "1-sentence tactical hint describing how the rival plans to fight")
        )
    )

    private val creatureSchema = Schema.obj(
        properties = mapOf(
            "customName" to Schema.string(description = "Memorable 1-2 word fantasy creature name"),
            "epithet" to Schema.string(description = "Short 2-3 word poetic title"),
            "personality" to Schema.string(description = "Short temperament phrase under 60 chars"),
            "lore" to Schema.string(description = "2-3 sentence living lore entry for this specific creature")
        )
    )

    private val randomizedQuestBoardSchema = Schema.obj(
        properties = mapOf(
            "quests" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "kind" to Schema.string(description = "One of: TOWN_MATCH, TOWN_HIDDEN_OBJECTS, TOWN_PATROL_COMBAT, DUNGEON_EXPEDITION"),
                        "title" to Schema.string(description = "Creative, memorable fantasy quest title under 45 chars"),
                        "giver" to Schema.string(description = "NPC or Master posting the quest (e.g., Guildmaster Rowan, Elder Lyra, Master Bram, Archivist Vesper, Keeper Pippa, Watch Captain Garret)"),
                        "description" to Schema.string(description = "2 engaging sentences describing the randomized incident in town or dungeon"),
                        "sceneTheme" to Schema.string(description = "Either 'Oakhaven Market Plaza' or 'Oakhaven Lantern Harbor'"),
                        "foeName" to Schema.string(description = "Colorful name of unsavoury town troublemaker if TOWN_PATROL_COMBAT, else empty"),
                        "foeTitle" to Schema.string(description = "Short troublemaker epithet if TOWN_PATROL_COMBAT, else empty"),
                        "tacticsHint" to Schema.string(description = "1-sentence combat hint if TOWN_PATROL_COMBAT, else short clue")
                    )
                )
            )
        )
    )

    private val randomizedEventSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Vivid town/outskirts event title under 42 chars"),
            "subtitle" to Schema.string(description = "Short 3-5 word event type tag"),
            "locationLabel" to Schema.string(description = "Location in or around Oakhaven (e.g., Town Fountain, Harbor Lantern Pier, Outer Watch Gate)"),
            "description" to Schema.string(description = "2-3 charming sentences describing what is happening and why the hero is invited")
        )
    )

    private fun jsonModel(modelName: String, level: ThinkingLevel, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = com.google.firebase.ai.type.thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryVillagerModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, villagerSchema) }
    private val fallbackVillagerModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, villagerSchema) }

    private val primaryDungeonModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, dungeonSchema) }
    private val fallbackDungeonModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, dungeonSchema) }

    private val primaryRivalModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, rivalSchema) }
    private val fallbackRivalModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, rivalSchema) }

    private val primaryCreatureModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, creatureSchema) }
    private val fallbackCreatureModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, creatureSchema) }

    private val liteAdvisorSchema = Schema.obj(
        properties = mapOf(
            "turnOffAnimations" to Schema.boolean(description = "True if device RAM <= 3072MB, lowRamFlag is true, or CPU cores <= 4"),
            "useLowGraphics" to Schema.boolean(description = "True if hardware benefits from simplified canvas graphics"),
            "reason" to Schema.string(description = "1 concise sentence explaining the graphics/animation setting for this Android device")
        )
    )

    private val primaryQuestBoardModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, randomizedQuestBoardSchema) }
    private val fallbackQuestBoardModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, randomizedQuestBoardSchema) }

    private val primaryEventModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, randomizedEventSchema) }
    private val fallbackEventModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, randomizedEventSchema) }

    private val bastionCommandSchema = Schema.obj(
        properties = mapOf(
            "commanderId" to Schema.string(description = "One of: VALERIUS_VANCE, SERAPHINA_VANE, ALDWIN_THORNE, LYRIS_SILVERWIND"),
            "directive" to Schema.string(description = "2-sentence command update describing how the powerful NPC takes charge of town defense depending on player's National Defence enlistment choice"),
            "rescueTitle" to Schema.string(description = "Urgent NPC rescue quest title under 48 chars"),
            "rescueLocation" to Schema.string(description = "Specific location near Oakhaven"),
            "endangeredGroup" to Schema.string(description = "Who needs rescuing (e.g. 'Stranded Caravan', '2 Apprentices & Herbalist')"),
            "rescueBriefing" to Schema.string(description = "2-sentence rescue quest briefing")
        )
    )

    private val primaryLiteAdvisorModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, liteAdvisorSchema) }
    private val fallbackLiteAdvisorModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, liteAdvisorSchema) }

    private val primaryBastionCommandModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, bastionCommandSchema) }
    private val fallbackBastionCommandModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, bastionCommandSchema) }

    private val bardBalladSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Poetic fantasy song title under 38 chars"),
            "mood" to Schema.string(description = "Short 2-3 word musical mood descriptor"),
            "verses" to Schema.array(
                items = Schema.string(description = "Single singable rhythmic lyric line under 64 chars")
            )
        )
    )
    private val primaryBalladModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, bardBalladSchema) }
    private val fallbackBalladModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, bardBalladSchema) }

    private val systemAuditSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "1-sentence intelligent diagnosis of hardware, graphics, storage, HD textures, and save health"),
            "recommendedAction" to Schema.string(description = "1-2 concise actionable recommendations or self-healing workarounds"),
            "suggestLiteMode" to Schema.boolean(description = "True if device specs or warnings indicate Android Lite / low-graphics protection is advisable"),
            "suggestHdRepair" to Schema.boolean(description = "True if HD texture sync counts or cache errors suggest repairing HD textures via Firestore")
        )
    )
    private val primarySystemAuditModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemAuditSchema) }
    private val fallbackSystemAuditModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemAuditSchema) }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        primaryTimeoutMs: Long = PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_TIMEOUT_MS
    ): JSONObject {
        val raw = runWithFallback(
            primary = primary,
            fallback = fallback,
            primaryTimeoutMs = primaryTimeoutMs,
            fallbackTimeoutMs = fallbackTimeoutMs
        ) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        require(raw.isNotBlank()) { "AI returned an empty JSON response." }
        return JSONObject(raw)
    }

    private suspend fun streamText(
        prompt: String,
        useFastModel: Boolean = false,
        onPartial: ((String) -> Unit)? = null
    ): String {
        val raw = runWithFallback(
            primary = if (useFastModel) fastTextModel else primaryTextModel,
            fallback = fallbackTextModel,
            primaryTimeoutMs = if (useFastModel) FAST_TIMEOUT_MS else PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = if (useFastModel) FAST_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
        ) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onPartial?.invoke(sb.toString().trim())
                }
            }
            sb.toString()
        }
        require(raw.isNotBlank()) { "AI returned an empty response." }
        return raw.trim()
    }

    suspend fun talkToVillager(
        hero: HeroProfile,
        blueprint: VillagerBlueprint,
        memory: VillagerMemory?,
        dayPhase: TownDayPhase,
        townTier: Int,
        playerActionOrMessage: String
    ): Result<AiVillagerReply> = try {
        val pastNotes = memory?.memoryNotes?.takeLast(4)?.joinToString(" | ").orEmpty()
        val prompt = """
            Villager: ${blueprint.name} (${blueprint.role})
            Current Routine (${dayPhase.displayName}, Town Tier $townTier): ${blueprint.routineFor(dayPhase, townTier)}
            Hero: ${hero.heroName}, Level ${hero.level} ${hero.heroClassEnum().displayName}, Dungeons Cleared: ${hero.dungeonsCleared}, Arena Wins: ${hero.arenaWins}
            Existing Affinity: ${memory?.affinity ?: 10}/100
            Remembered Past Choices: ${pastNotes.ifBlank { "First meeting in town." }}
            Player says/does: "$playerActionOrMessage"
            Respond in character, visibly acknowledging the villager's current routine and any past choices if present.
        """.trimIndent()
        val json = streamJson(primaryVillagerModel, fallbackVillagerModel, prompt)
        Result.success(
            AiVillagerReply(
                dialogue = json.getString("dialogue").take(580),
                memorySummary = json.getString("memorySummary").take(150),
                affinityDelta = json.optInt("affinityDelta", 4).coerceIn(1, 8)
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "talkToVillager failed", e)
        Result.failure(e)
    }

    suspend fun narrateDungeonRoomAndClue(
        themeName: String,
        floorNumber: Int,
        room: DungeonRoom,
        puzzle: DungeonPuzzle?
    ): Result<AiDungeonFlavor> = try {
        val puzzleContext = puzzle?.solutionSummaryForAi() ?: "Room type: ${room.type.label}"
        val prompt = """
            Mystery Dungeon: $themeName (Floor $floorNumber)
            Chamber Type: ${room.type.label}
            Enemy: ${room.enemyName.ifBlank { "None" }}
            Exact Puzzle Constraint (weave a subtle clue without breaking the rules): $puzzleContext
            Generate an atmospheric 2-sentence room description and a helpful, evocative 1-2 sentence clue.
        """.trimIndent()
        val json = streamJson(
            primary = primaryDungeonModel,
            fallback = fallbackDungeonModel,
            prompt = prompt,
            primaryTimeoutMs = FAST_TIMEOUT_MS,
            fallbackTimeoutMs = FAST_TIMEOUT_MS
        )
        Result.success(
            AiDungeonFlavor(
                roomDescription = json.optString("roomDescription", "The shifting chamber glows with arcane resonance and ancient stone pillars.").take(350),
                clueText = json.optString("clueText", "Observe the ward-stones carefully before taking action.").take(220)
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "narrateDungeonRoomAndClue failed", e)
        Result.failure(e)
    }

    suspend fun narrateMasterDemonstration(
        hero: HeroProfile,
        profession: ProfessionType,
        observationScore: Int,
        objectivesAchieved: List<String> = emptyList()
    ): Result<String> = try {
        val objectiveLine = if (objectivesAchieved.isEmpty()) {
            "Standard observation completed."
        } else {
            "Objectives Mastered: ${objectivesAchieved.joinToString("; ")}"
        }
        val prompt = """
            Profession: ${profession.displayName}
            Master: ${profession.masterName}
            Hero: ${hero.heroName} (${hero.heroClassEnum().displayName})
            Observation Focus Score: $observationScore/3
            $objectiveLine
            Write 2-3 vivid sentences where ${profession.masterName} demonstrates a secret ${profession.displayName} technique and comments on the valuable insights ${hero.heroName} gained.
        """.trimIndent()
        Result.success(streamText(prompt, useFastModel = true))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "narrateMasterDemonstration failed", e)
        Result.failure(e)
    }

    suspend fun generateRivalChallenge(
        hero: HeroProfile,
        rival: ArenaRivalTemplate
    ): Result<AiRivalIntro> = try {
        val prompt = """
            Arena Challenger: ${rival.name}, "${rival.title}"
            Combat Style: ${rival.tacticsStyle}
            Opponent Hero: ${hero.heroName}, Level ${hero.level} ${hero.heroClassEnum().displayName}, Arena Rating ${hero.arenaRating}
            Generate a spirited pre-battle taunt and a 1-sentence tactical read for the player.
        """.trimIndent()
        val json = streamJson(primaryRivalModel, fallbackRivalModel, prompt)
        Result.success(
            AiRivalIntro(
                taunt = json.getString("taunt"),
                tacticalRead = json.getString("tacticalRead")
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "generateRivalChallenge failed", e)
        Result.failure(e)
    }

    suspend fun generateCreatureLore(
        species: CreatureSpecies,
        hero: HeroProfile,
        originContext: String
    ): Result<AiCreatureBio> = try {
        val prompt = """
            Creature Archetype: ${species.archetypeName} (${species.element.displayName} element, ability: ${species.abilityName})
            Bonded Hero: ${hero.heroName} (${hero.heroClassEnum().displayName})
            Origin: $originContext
            Create a unique name, poetic epithet, short personality, and 2-3 sentence living lore for this companion.
        """.trimIndent()
        val json = streamJson(primaryCreatureModel, fallbackCreatureModel, prompt)
        Result.success(
            AiCreatureBio(
                customName = json.getString("customName").take(40),
                epithet = json.getString("epithet").take(60),
                personality = json.getString("personality").take(100),
                lore = json.getString("lore").take(580)
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "generateCreatureLore failed", e)
        Result.failure(e)
    }

    suspend fun narrateActionCombatOutcome(
        hero: HeroProfile,
        enemyName: String,
        victory: Boolean,
        remainingHp: Int,
        maxHp: Int,
        companionName: String?,
        onPartialNarration: ((String) -> Unit)? = null
    ): Result<String> = try {
        val prompt = """
            AI Game Master Scene Narration:
            Hero: ${hero.heroName} (${hero.heroClassEnum().displayName})
            Companion: ${companionName ?: "None"}
            Foe: $enemyName
            Fixed Rule Outcome: ${if (victory) "VICTORY" else "DEFEAT"} (Hero HP: $remainingHp/$maxHp)
            Write 2 energetic sentences narrating the climax of this action battle and banter with ${companionName ?: "the crowd"}.
        """.trimIndent()
        Result.success(streamText(prompt, useFastModel = true, onPartial = onPartialNarration))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "narrateActionCombatOutcome failed", e)
        Result.failure(e)
    }

    suspend fun generateRandomizedQuestBoard(
        hero: HeroProfile,
        townTier: Int,
        completedCount: Int,
        seed: Long
    ): Result<List<GuildQuestTemplate>> = try {
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val prompt = """
            Generate 3 randomized, interesting Adventurer's Guild quests for a fantasy RPG town.
            Hero: ${hero.heroName} (Lv.$lvl ${hero.heroClassEnum().displayName}), Town Tier $townTier, Day Phase: ${hero.dayPhaseEnum().displayName}, Completed Quests: $completedCount, Seed: $seed.
            Make quest 1 a TOWN_MATCH (sorting/pairing items), quest 2 a TOWN_HIDDEN_OBJECTS (finding hidden clues/objects in Oakhaven Market Plaza or Oakhaven Lantern Harbor), and quest 3 either a TOWN_PATROL_COMBAT (defeating an unsavoury troublemaker in town) or DUNGEON_EXPEDITION.
            Make every quest feel fresh, varied, and tied to unlocking lodgings or late-game schools/masters!
        """.trimIndent()
        val json = streamJson(primaryQuestBoardModel, fallbackQuestBoardModel, prompt)
        val arr = json.getJSONArray("quests")
        val uid = (seed % 100000L).toInt().coerceAtLeast(1)
        val parsed = buildList {
            for (i in 0 until arr.length().coerceAtMost(3)) {
                val obj = arr.getJSONObject(i)
                val kindStr = obj.optString("kind", "TOWN_MATCH").uppercase()
                val category = when {
                    kindStr.contains("HIDDEN") -> QuestCategory.TOWN_HIDDEN_OBJECTS
                    kindStr.contains("PATROL") || kindStr.contains("COMBAT") -> QuestCategory.TOWN_PATROL_COMBAT
                    kindStr.contains("DUNGEON") -> QuestCategory.DUNGEON_EXPEDITION
                    else -> QuestCategory.TOWN_MATCH
                }
                val isCombat = category == QuestCategory.TOWN_PATROL_COMBAT
                val isDungeon = category == QuestCategory.DUNGEON_EXPEDITION
                add(
                    GuildQuestTemplate(
                        id = "ai_q_${uid}_$i",
                        title = obj.optString("title", "Guild Dispatch #${i + 1}").take(52),
                        giver = obj.optString("giver", "Guildmaster Rowan").take(36),
                        description = obj.optString("description", "A fresh Guild notice awaits your skill.").take(240),
                        category = category,
                        requiresGuildMember = true,
                        requiredQuestsCompleted = 0,
                        rewardGold = 65L + lvl * 14L + i * 10L,
                        rewardAp = 22L + lvl * 4L + i * 4L,
                        rewardXp = 35L + lvl * 7L + i * 6L,
                        rewardSphereSummary = when {
                            isCombat -> "+1 Power Sphere"
                            isDungeon -> "+1 Key Sphere"
                            else -> ""
                        },
                        rewardPowerSpheres = if (isCombat) 1L else 0L,
                        rewardKeySpheres = if (isDungeon) 1L else 0L,
                        isAiGenerated = true,
                        unlockHint = "Completing Guild quests unlocks Lodgings & Late-Game Master Schools",
                        pairCount = if (i % 2 == 0) 6 else 5,
                        sceneTheme = obj.optString("sceneTheme", "Oakhaven Market Plaza")
                            .let { if (it.contains("Harbor", ignoreCase = true)) "Oakhaven Lantern Harbor" else "Oakhaven Market Plaza" },
                        targetFoeName = obj.optString("foeName", "Back-Alley Ruffian").ifBlank { "Back-Alley Ruffian" }.take(34),
                        targetFoeTitle = obj.optString("foeTitle", "Town Troublemaker").ifBlank { "Town Troublemaker" }.take(36),
                        foeHp = 130 + lvl * 28,
                        foeAtk = 12 + lvl * 3,
                        foeDef = 6 + lvl * 2,
                        foeSpeed = 134f + (i * 4f),
                        tacticsHint = obj.optString("tacticsHint", "Dash clear of the red ring and counterattack!").take(140)
                    )
                )
            }
        }
        require(parsed.isNotEmpty()) { "Empty AI quest array" }
        Result.success(parsed)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "generateRandomizedQuestBoard failed", e)
        Result.failure(e)
    }

    suspend fun generateRandomizedTownEvent(
        hero: HeroProfile,
        townTier: Int,
        completedCount: Int,
        seed: Long
    ): Result<TownEventTemplate> = try {
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val prompt = """
            Generate 1 randomized, lively town or outskirts event for Riftborn Exile.
            Hero: ${hero.heroName} (Lv.$lvl ${hero.heroClassEnum().displayName}), Town Tier: $townTier, Time of Day: ${hero.dayPhaseEnum().displayName}, Completed Quests: $completedCount, Seed: $seed.
            Make it feel cozy, unexpected, and rewarding (e.g., lantern markets, wandering troubadours, scholar fairs, frontier watch parades, creature gatherings).
        """.trimIndent()
        val json = streamJson(primaryEventModel, fallbackEventModel, prompt)
        val uid = (seed % 100000L).toInt().coerceAtLeast(1)
        Result.success(
            TownEventTemplate(
                id = "ai_evt_$uid",
                title = json.optString("title", "Oakhaven Twilight Gathering").take(50),
                subtitle = json.optString("subtitle", "AI Dynamic Town Event").take(40),
                description = json.optString("description", "Townsfolk gather for a spontaneous celebration.").take(240),
                locationLabel = json.optString("locationLabel", "Oakhaven Square").take(48),
                requiredQuestsCompleted = 0,
                rewardGold = 75L + lvl * 14L,
                rewardAp = 25L + lvl * 5L,
                rewardManaSpheres = 1L,
                rewardAbilitySpheres = if (completedCount >= 2) 1L else 0L,
                isAiGenerated = true
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "generateRandomizedTownEvent failed", e)
        Result.failure(e)
    }

    suspend fun recommendLiteGraphicsProfile(
        snapshot: DeviceHardwareSnapshot
    ): Result<AiLiteRecommendation> = try {
        val prompt = """
            Evaluate this Android device for a 2D/Canvas fantasy RPG with victory finisher animations and glowing shaders:
            Model: ${snapshot.modelLabel}
            Total RAM: ${snapshot.totalRamMb} MB (Available: ${snapshot.availableRamMb} MB)
            Android Low-RAM Flag: ${snapshot.isLowRamFlag}
            CPU Cores: ${snapshot.cpuCores}
            Android SDK: ${snapshot.sdkInt}
            System Animator Scale: ${snapshot.systemAnimatorScale}
            If the device is an Android Lite / Go / low-RAM (<= 3200 MB) / <= 4-core device, recommend turning off animations and using low graphics. Otherwise allow full finisher animations and high graphics.
        """.trimIndent()
        val json = streamJson(primaryLiteAdvisorModel, fallbackLiteAdvisorModel, prompt)
        val turnOff = json.optBoolean("turnOffAnimations", snapshot.isLiteHardware)
        val lowGfx = json.optBoolean("useLowGraphics", snapshot.isLiteHardware)
        val reason = json.optString(
            "reason",
            if (lowGfx) "Lite hardware detected (${snapshot.totalRamMb}MB RAM); animations disabled and low graphics engaged."
            else "Capable hardware detected (${snapshot.totalRamMb}MB RAM); full animations & high graphics enabled."
        )
        Result.success(AiLiteRecommendation(turnOffAnimations = turnOff, useLowGraphics = lowGfx, reason = reason))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "recommendLiteGraphicsProfile fallback to local heuristic", e)
        Result.failure(e)
    }

    suspend fun evaluateNationalDefenceAndRescue(
        hero: HeroProfile,
        defenseState: TownDefenseState,
        seed: Long
    ): Result<AiBastionCommandBriefing> = try {
        val lvl = hero.level.toInt().coerceAtLeast(1)
        val prompt = """
            Assess Oakhaven's Town Defense Command & Rescue Operations:
            Hero: ${hero.heroName} (Lv.$lvl ${hero.heroClassEnum().displayName}), Gold: ${hero.gold}, Dungeons Cleared: ${hero.dungeonsCleared}
            Player National Defence Stance: ${defenseState.nationalDefenceStance.label} (${defenseState.nationalDefenceStance.summary})
            Wall Level: ${defenseState.wallLevel}/5 (HP ${defenseState.wallCurrentHp}/${defenseState.wallMaxHp()}), Built Towers: ${defenseState.builtTowerCount()}/4, Guard Level: ${defenseState.guardLevel}
            Dungeon Rift Pressure: ${defenseState.riftPressure}%, Surge Active: ${defenseState.surgeActive}
            Choose which powerful NPC Commander takes charge (VALERIUS_VANCE, SERAPHINA_VANE, ALDWIN_THORNE, or LYRIS_SILVERWIND):
            - If player joined National Defence: coordinate jointly with the Crown National Defence Corps.
            - If player declined / remained independent: have the powerful NPC heroically take charge of Oakhaven's defense & post or launch an urgent Rescue Quest for endangered townsfolk!
            Generate a vivid directive and a new Rescue Quest matching the current Rift Pressure (seed $seed).
        """.trimIndent()
        val json = streamJson(primaryBastionCommandModel, fallbackBastionCommandModel, prompt)
        val commander = PowerfulNpcCommander.fromRaw(json.optString("commanderId", "VALERIUS_VANCE"))
        val tier = ((lvl + 1) / 3).coerceIn(1, 5)
        val uid = (seed % 100000L).toInt().coerceAtLeast(1)
        val rescue = NpcRescueQuest(
            id = "ai_rescue_$uid",
            title = json.optString("rescueTitle", "Evacuate Briar Road Travelers").take(54),
            location = json.optString("rescueLocation", "East Timber Trail").take(42),
            endangeredGroup = json.optString("endangeredGroup", "4 Town Refuges & Wagon").take(44),
            assignedCommander = commander,
            briefing = json.optString("rescueBriefing", "${commander.shortName} spotted rift fiends cornering travelers beyond the gate.").take(240),
            dangerTier = tier,
            rewardGold = 90L + tier * 24L,
            rewardAp = 26L + tier * 7L,
            rewardGuardXp = 42L
        )
        Result.success(
            AiBastionCommandBriefing(
                commander = commander,
                directive = json.optString("directive", "${commander.fullName} assumes Bastion Command over Oakhaven.").take(280),
                rescueQuest = rescue
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "evaluateNationalDefenceAndRescue failed; deterministic commander remains active", e)
        Result.failure(e)
    }

    suspend fun composeEventBallad(
        heroName: String,
        heroClassLabel: String,
        companionName: String?,
        genre: EventMusicGenre
    ): Result<CustomBardBallad> = try {
        val safeHero = heroName.trim().ifBlank { "Exile" }
        val compLine = companionName?.takeIf { it.isNotBlank() }?.let { "Companion: $it." } ?: "Traveling solo."
        val prompt = """
            Compose a short, evocative 4-line RPG bardic ballad for Riftborn Exile.
            Song Style / Genre: ${genre.genreLabel} (${genre.eventCue}, ${genre.bpm} BPM).
            Hero: $safeHero, a $heroClassLabel. $compLine
            Keep each verse under 58 characters, rhythmic, uplifting or atmospheric to match the genre, PG-13, with zero markdown.
        """.trimIndent()
        val json = streamJson(primaryBalladModel, fallbackBalladModel, prompt)
        val title = json.optString("title", genre.title).trim().ifBlank { genre.title }.take(40)
        val mood = json.optString("mood", genre.eventCue).trim().ifBlank { genre.eventCue }.take(32)
        val rawVerses = json.optJSONArray("verses")
        val verses = buildList {
            if (rawVerses != null) {
                for (i in 0 until rawVerses.length()) {
                    val line = rawVerses.optString(i).trim()
                    if (line.isNotEmpty()) add(line.take(72))
                }
            }
        }.ifEmpty { genre.lyrics }.take(6)
        Result.success(
            CustomBardBallad(
                genre = genre,
                title = title,
                mood = mood,
                verses = verses,
                isAiGenerated = true
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "composeEventBallad failed; keeping built-in lyrics", e)
        Result.failure(e)
    }

    suspend fun analyzeSystemDiagnostics(
        diagnosticSummary: String
    ): Result<AiSystemAuditAnalysis> = try {
        val prompt = """
            Analyze these Android RPG runtime diagnostics for hardware, Vulkan/OpenGL ES 3.0 fallback, Lite mode, 500 MB SD/external cache, Firestore HD texture pack integrity, save data, and voice/audio subsystems.
            Identify the root cause of any warnings or failures and advise practical self-healing workarounds in plain English.
            Diagnostics Snapshot:
            $diagnosticSummary
        """.trimIndent()
        val json = streamJson(primarySystemAuditModel, fallbackSystemAuditModel, prompt)
        Result.success(
            AiSystemAuditAnalysis(
                headline = json.optString("headline", "System diagnostics analyzed cleanly.").take(320),
                recommendedAction = json.optString("recommendedAction", "Keep current self-healing protections active.").take(600),
                suggestLiteMode = json.optBoolean("suggestLiteMode", false),
                suggestHdRepair = json.optBoolean("suggestHdRepair", false)
            )
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "analyzeSystemDiagnostics failed; local deterministic summary remains active", e)
        Result.failure(e)
    }
}
