package com.example.data

import android.util.Log
import com.example.model.ArenaRivalTemplate
import com.example.model.CreatureSpecies
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.HeroProfile
import com.example.model.ProfessionType
import com.example.model.TownDayPhase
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
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun systemPrompt() = content {
        text(
            "You are the AI Game Master for Aetherguild, a cozy yet heroic fantasy action RPG. " +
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

    private val primaryDungeonModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, dungeonSchema) }
    private val fallbackDungeonModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, dungeonSchema) }

    private val primaryRivalModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, rivalSchema) }
    private val fallbackRivalModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, rivalSchema) }

    private val primaryCreatureModel by lazy { jsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, creatureSchema) }
    private val fallbackCreatureModel by lazy { jsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, creatureSchema) }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): JSONObject {
        val raw = runWithFallback(primary, fallback) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
            }
            sb.toString()
        }
        require(raw.isNotBlank()) { "AI returned an empty JSON response." }
        return JSONObject(raw)
    }

    private suspend fun streamText(prompt: String): String {
        val raw = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                sb.append(chunk.text.orEmpty())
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
        val json = streamJson(primaryDungeonModel, fallbackDungeonModel, prompt)
        Result.success(
            AiDungeonFlavor(
                roomDescription = json.getString("roomDescription"),
                clueText = json.getString("clueText")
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
        Result.success(streamText(prompt))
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
        companionName: String?
    ): Result<String> = try {
        val prompt = """
            AI Game Master Scene Narration:
            Hero: ${hero.heroName} (${hero.heroClassEnum().displayName})
            Companion: ${companionName ?: "None"}
            Foe: $enemyName
            Fixed Rule Outcome: ${if (victory) "VICTORY" else "DEFEAT"} (Hero HP: $remainingHp/$maxHp)
            Write 2 energetic sentences narrating the climax of this action battle and banter with ${companionName ?: "the crowd"}.
        """.trimIndent()
        Result.success(streamText(prompt))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "narrateActionCombatOutcome failed", e)
        Result.failure(e)
    }
}
