package com.example.model

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

/**
 * Real emotional states your Nomad and town found-family experience together
 * through hardship, fear, grief, anger, laughter, and hard-won belonging.
 */
enum class FamilyEmotion(
    val label: String,
    val colorHex: Long
) {
    SCARED("Afraid", 0xFF4CC4E8),
    GRIEVING("Grieving", 0xFFA28CFF),
    LONELY("Lonely", 0xFF90A4AE),
    ANGRY("Overwhelmed", 0xFFFF7043),
    HOPEFUL("Hopeful", 0xFF5EE2A0),
    RELIEVED("Relieved", 0xFF81C784),
    PROUD("Proud", 0xFFE3B341),
    BELONGING("Found Family", 0xFFFFB74D);

    val color: Color get() = Color(colorHex)
}

data class FamilyGuidanceChoice(
    val id: String,
    val label: String,
    val outcomeLine: String,
    val bondGain: Int,
    val rewardGold: Long = 0L,
    val rewardAp: Long = 0L,
    val rewardElixirs: Long = 0L
)

data class FamilyEmotionalEvent(
    val id: String,
    val title: String,
    val leadNpcId: String,
    val leadNpcName: String,
    val companionText: String,
    val fromEmotion: FamilyEmotion,
    val toEmotion: FamilyEmotion,
    val sceneBeats: List<String>,
    val emotionalQuote: String,
    val choices: List<FamilyGuidanceChoice>
)

data class FoundFamilyState(
    val completedEventIds: Set<String> = emptySet(),
    val chosenGuidanceByEvent: Map<String, String> = emptyMap(),
    val npcBondPoints: Map<String, Int> = emptyMap(),
    val npcCurrentEmotion: Map<String, FamilyEmotion> = emptyMap()
) {
    fun bondOf(npcId: String): Int = (npcBondPoints[npcId] ?: 15).coerceIn(0, 100)

    fun bondTitleFor(npcId: String): String = when (bondOf(npcId)) {
        in 0..24 -> "Wary Neighbor"
        in 25..49 -> "Warm Friend"
        in 50..74 -> "Trusted Ally"
        in 75..94 -> "Close Family"
        else -> "Soulbound Family"
    }

    fun emotionOf(npcId: String, default: FamilyEmotion = FamilyEmotion.LONELY): FamilyEmotion =
        npcCurrentEmotion[npcId] ?: default

    val familyHarmonyPercent: Int
        get() {
            if (FoundFamilyCatalog.events.isEmpty()) return 0
            return ((completedEventIds.size.toFloat() / FoundFamilyCatalog.events.size) * 100f).toInt()
        }
}

object FoundFamilyCatalog {
    val events: List<FamilyEmotionalEvent> = listOf(
        FamilyEmotionalEvent(
            id = "fam_rain_roof",
            title = "Rain Through the Roof",
            leadNpcId = "bram",
            leadNpcName = "Master Bram",
            companionText = "With Mina Swiftleaf",
            fromEmotion = FamilyEmotion.SCARED,
            toEmotion = FamilyEmotion.HOPEFUL,
            sceneBeats = listOf(
                "A freezing storm rips the tarp above the smithy. Water hisses across the forge coals while thunder rattles the shutters.",
                "You find Bram gripping his hammer until his knuckles turn white. Quietly, he admits he's terrified of failing this town the way he failed his brother years ago.",
                "Mina brings a battered tin pot of broth, waiting to see how you hold the group together."
            ),
            emotionalQuote = "I act loud so nobody notices my hands shake. What happens if I can't keep these folks warm?",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Hold the beams & repair the roof together",
                    outcomeLine = "Bram laughs through the rain for the first time in months. You aren't two strangers working—you're family protecting one home.",
                    bondGain = 35,
                    rewardAp = 30L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Pull everyone inside for warm soup & stories",
                    outcomeLine = "Huddled by the embers, fear melts into quiet jokes. Bram wipes his eyes and swears nobody sleeps hungry on his watch.",
                    bondGain = 35,
                    rewardGold = 45L,
                    rewardElixirs = 1L
                )
            )
        ),
        FamilyEmotionalEvent(
            id = "fam_empty_chair",
            title = "The Empty Chair at Dusk",
            leadNpcId = "lyra",
            leadNpcName = "Elder Lyra",
            companionText = "Evening in the Apothecary Garden",
            fromEmotion = FamilyEmotion.GRIEVING,
            toEmotion = FamilyEmotion.RELIEVED,
            sceneBeats = listOf(
                "The market lamps fade. You find Elder Lyra setting two herbal teacups on the bench—one for herself, and one for an apprentice who never returned from the Spire.",
                "Her smile usually shields everyone else from worry. Tonight, the mask finally drops and silence says everything."
            ),
            emotionalQuote = "You never stop setting the extra cup. You just learn how to breathe around the ache.",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Sit quietly beside her & share the grief",
                    outcomeLine = "For once, the elder doesn't have to be strong alone. She gently rests her hand over yours and breathes out a long sigh of relief.",
                    bondGain = 40,
                    rewardElixirs = 2L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Light a paper lantern together for the living",
                    outcomeLine = "A soft golden glow rises over the garden. Lyra smiles warmly: 'They'd love knowing you're keeping this town alive.'",
                    bondGain = 35,
                    rewardAp = 35L
                )
            )
        ),
        FamilyEmotionalEvent(
            id = "fam_almost_ran",
            title = "The One Who Almost Ran",
            leadNpcId = "npc_korr",
            leadNpcName = "Korr Ironstep",
            companionText = "Midnight at the North Gate",
            fromEmotion = FamilyEmotion.LONELY,
            toEmotion = FamilyEmotion.BELONGING,
            sceneBeats = listOf(
                "Bruised from sparring, Korr sits beside a tied travel pack. He whispers that he feels small and useless beside gifted fighters—and thinks the town is better off without him.",
                "He's waited his whole life for someone to say 'stay.'"
            ),
            emotionalQuote = "If I leave before dawn, nobody even notices one less shield by the wall... right?",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Name every time his shield saved someone",
                    outcomeLine = "Korr's jaw tightens as he tries not to cry. He unties his pack immediately: 'Alright... I'm staying. Family doesn't bail.'",
                    bondGain = 45,
                    rewardAp = 35L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Ask him to guard your blind side tomorrow",
                    outcomeLine = "Standing tall again, Korr slams his fist to his chest. 'You've got my shield as long as you want it.'",
                    bondGain = 40,
                    rewardGold = 60L
                )
            )
        ),
        FamilyEmotionalEvent(
            id = "fam_torn_pages",
            title = "Torn Pages & Midnight Fear",
            leadNpcId = "vesper",
            leadNpcName = "Archivist Vesper",
            companionText = "Inside the Scriptorium",
            fromEmotion = FamilyEmotion.ANGRY,
            toEmotion = FamilyEmotion.PROUD,
            sceneBeats = listOf(
                "Panicked townsfolk argued about incoming tax riders, and a table tumbled—scattering Vesper's only copies of months of ward maps into ink and mud.",
                "Exhausted from sleepless nights, Vesper finally snaps, shouting before slumping into a chair with his face in his hands."
            ),
            emotionalQuote = "I'm not angry about paper! I'm angry because if these wards fail, I can't bear losing one more person I care about!",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Kneel down & salvage every page with him",
                    outcomeLine = "One by one, smeared charts become readable again. Vesper laughs softly, proud of a town that never abandons its quiet keepers.",
                    bondGain = 38,
                    rewardAp = 40L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Walk outside & calm the frightened neighbors",
                    outcomeLine = "Honest words steady the trembling crowd. When they return holding fresh parchment for Vesper, he is speechless with pride.",
                    bondGain = 42,
                    rewardGold = 55L
                )
            )
        ),
        FamilyEmotionalEvent(
            id = "fam_scarf_wisp",
            title = "A Whistle for the Frightened",
            leadNpcId = "pippa",
            leadNpcName = "Keeper Pippa",
            companionText = "By the Sanctuary Brook",
            fromEmotion = FamilyEmotion.SCARED,
            toEmotion = FamilyEmotion.HOPEFUL,
            sceneBeats = listOf(
                "After hearing rumors of border raids, a young runaway hides behind Pippa's crate, refusing to speak or sleep.",
                "Even fearless Pippa looks rattled—she wants desperately to make the kid feel safe again."
            ),
            emotionalQuote = "I can calm a fire-breathing lynx, but how do you teach a scared kid that tomorrow won't hurt?",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Teach them to whistle for a tiny glowing wisp",
                    outcomeLine = "When the wisp floats gently into the kid's hands, they finally giggle. Pippa beams like the sun just broke through.",
                    bondGain = 40,
                    rewardElixirs = 2L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Tie your traveler's scarf on the kid as a promise",
                    outcomeLine = "'That means you're part of our pack now.' The kid holds the scarf tightly and falls safely asleep beside the brook.",
                    bondGain = 45,
                    rewardAp = 35L
                )
            )
        ),
        FamilyEmotionalEvent(
            id = "fam_lantern_dinner",
            title = "Dinner Under the Lanterns",
            leadNpcId = "kael",
            leadNpcName = "Herald Kael",
            companionText = "All 8 Town Residents & Roaming Friends",
            fromEmotion = FamilyEmotion.LONELY,
            toEmotion = FamilyEmotion.BELONGING,
            sceneBeats = listOf(
                "You walked into this town as an exhausted Nomad with no home, no coin, and no reason to trust anyone.",
                "Tonight, Kael bangs a wooden spoon against a kettle and clears the center fountain plaza. Bram grills skewers, Lyra pours warm cider, Zephyr strings bright lanterns, and every neighbor pulls out a chair just for you.",
                "You laugh, cry, remember the ones who struggled to get here—and finally stop running."
            ),
            emotionalQuote = "Listen up, Oakhaven! This stray walked in looking for a roof... and accidentally built us a family!",
            choices = listOf(
                FamilyGuidanceChoice(
                    id = "a",
                    label = "Raise a toast to everyone who survived together",
                    outcomeLine = "Cheers echo across the plaza beneath drifting stars. Wherever the road takes you next, this home beats in your chest.",
                    bondGain = 50,
                    rewardGold = 100L,
                    rewardAp = 50L
                ),
                FamilyGuidanceChoice(
                    id = "b",
                    label = "Promise to always come home after the Capital",
                    outcomeLine = "Tears gleam in every smile around the table. 'Go finish what you started, Nomad—we'll leave the porch lantern lit!'",
                    bondGain = 50,
                    rewardElixirs = 3L,
                    rewardAp = 45L
                )
            )
        )
    )

    fun eventById(id: String): FamilyEmotionalEvent? =
        events.firstOrNull { it.id == id }
}

/**
 * Offline-safe per-user persistence for Found-Family Bonds & Emotional Event choices.
 */
class FoundFamilyStore(context: Context, userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "found_family_${userId.take(24)}",
        Context.MODE_PRIVATE
    )

    fun load(): FoundFamilyState {
        val raw = prefs.getString(KEY_FAMILY, null) ?: return FoundFamilyState()
        return runCatching {
            val obj = JSONObject(raw)
            val completed = mutableSetOf<String>()
            obj.optJSONArray("completed")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id.isNotBlank()) completed += id
                }
            }
            val choices = mutableMapOf<String, String>()
            obj.optJSONObject("choices")?.let { c ->
                val keys = c.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    choices[k] = c.optString(k)
                }
            }
            val bonds = mutableMapOf<String, Int>()
            obj.optJSONObject("bonds")?.let { b ->
                val keys = b.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    bonds[k] = b.optInt(k, 15).coerceIn(0, 100)
                }
            }
            val emotions = mutableMapOf<String, FamilyEmotion>()
            obj.optJSONObject("emotions")?.let { e ->
                val keys = e.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val name = e.optString(k)
                    FamilyEmotion.entries.firstOrNull { it.name == name }?.let { emotions[k] = it }
                }
            }
            FoundFamilyState(completed, choices, bonds, emotions)
        }.getOrDefault(FoundFamilyState())
    }

    fun recordChoice(
        event: FamilyEmotionalEvent,
        choice: FamilyGuidanceChoice
    ): FoundFamilyState {
        val cur = load()
        if (cur.completedEventIds.contains(event.id)) return cur

        val nextBonds = cur.npcBondPoints.toMutableMap()
        if (event.id == "fam_lantern_dinner") {
            // Finale dinner lifts every resident's family bond!
            LivingTownEcosystemCatalog.townNpcs.forEach { npc ->
                nextBonds[npc.id] = ((nextBonds[npc.id] ?: 15) + 25).coerceIn(0, 100)
            }
        } else {
            nextBonds[event.leadNpcId] = ((nextBonds[event.leadNpcId] ?: 15) + choice.bondGain).coerceIn(0, 100)
        }
        val nextEmotions = cur.npcCurrentEmotion.toMutableMap()
        nextEmotions[event.leadNpcId] = event.toEmotion

        val updated = FoundFamilyState(
            completedEventIds = cur.completedEventIds + event.id,
            chosenGuidanceByEvent = cur.chosenGuidanceByEvent + (event.id to choice.id),
            npcBondPoints = nextBonds,
            npcCurrentEmotion = nextEmotions
        )
        save(updated)
        return updated
    }

    private fun save(state: FoundFamilyState) {
        val obj = JSONObject().apply {
            put("completed", JSONArray(state.completedEventIds.toList()))
            put("choices", JSONObject().apply { state.chosenGuidanceByEvent.forEach { (k, v) -> put(k, v) } })
            put("bonds", JSONObject().apply { state.npcBondPoints.forEach { (k, v) -> put(k, v) } })
            put("emotions", JSONObject().apply { state.npcCurrentEmotion.forEach { (k, v) -> put(k, v.name) } })
        }
        prefs.edit().putString(KEY_FAMILY, obj.toString()).apply()
    }

    companion object {
        private const val KEY_FAMILY = "found_family_state_json"
    }
}
