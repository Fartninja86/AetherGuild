package com.example.model

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/**
 * Supernatural, Cosmic, or Dimensional threat theme randomly rolled per new game / character.
 */
enum class SagaTheme(
    val id: String,
    val label: String,
    val tagline: String,
    val accentHex: Long
) {
    OTHERWORLD_RIFT(
        id = "otherworld",
        label = "Otherworldly Rift",
        tagline = "Spirits, mirror realms, and haunted relics bleed across town borders.",
        accentHex = 0xFFA28CFF
    ),
    SPACE_INVASION(
        id = "space",
        label = "Deep-Space Horizon",
        tagline = "Falling comets, stranded star-pilots, and orbital envoys reshape the skies.",
        accentHex = 0xFF4CC4E8
    ),
    ASTRAL_CONVERGENCE(
        id = "astral",
        label = "Astral Cultivation",
        tagline = "Ancient star-cultivators and living nebulae test who deserves to ascend.",
        accentHex = 0xFFE3B341
    );

    val accent: Color get() = Color(accentHex)

    companion object {
        fun fromId(raw: String?): SagaTheme = entries.firstOrNull { it.id == raw } ?: OTHERWORLD_RIFT
    }
}

enum class SagaChapterKind(val badgeLabel: String) {
    RESCUE("RESCUE QUEST"),
    SURVIVAL("SUPERNATURAL SURVIVAL"),
    PLOT_TWIST("PLOT TWIST • MOVE TOWN"),
    BOSS_DUEL("VILLAIN SHOWDOWN")
}

data class CultivationRealm(
    val tier: Int,
    val title: String,
    val minQi: Int,
    val bonusAtk: Int,
    val bonusDef: Int,
    val bonusMaxHp: Int,
    val colorHex: Long
) {
    val color: Color get() = Color(colorHex)
}

object CultivationCatalog {
    val realms: List<CultivationRealm> = listOf(
        CultivationRealm(1, "Mortal Wanderer", 0, 0, 0, 0, 0xFF90A4AE),
        CultivationRealm(2, "Mist Initiate", 90, 4, 2, 20, 0xFF5EE2A0),
        CultivationRealm(3, "Star-Vein Adept", 220, 9, 5, 45, 0xFF4CC4E8),
        CultivationRealm(4, "Spirit Core", 390, 15, 9, 80, 0xFFA28CFF),
        CultivationRealm(5, "Void-Walker", 610, 22, 13, 120, 0xFFFF7043),
        CultivationRealm(6, "Celestial Sovereign", 880, 31, 19, 175, 0xFFE3B341),
        CultivationRealm(7, "Astral Immortal", 1200, 42, 26, 240, 0xFFFFD54F)
    )

    fun realmForQi(qi: Int): CultivationRealm =
        realms.lastOrNull { qi >= it.minQi } ?: realms.first()

    fun nextRealmForQi(qi: Int): CultivationRealm? =
        realms.firstOrNull { it.minQi > qi }

    fun progressToNext(qi: Int): Float {
        val current = realmForQi(qi)
        val next = nextRealmForQi(qi) ?: return 1f
        val span = (next.minQi - current.minQi).coerceAtLeast(1)
        return ((qi - current.minQi).toFloat() / span).coerceIn(0f, 1f)
    }
}

data class SagaTownNode(
    val id: String,
    val name: String,
    val biomeLabel: String,
    val atmosphere: String,
    val accentHex: Long,
    val prosperityStages: List<String>
) {
    val accent: Color get() = Color(accentHex)

    fun stageLabelFor(prosperity: Int): String = when {
        prosperity >= 80 -> prosperityStages.getOrElse(2) { "Ascendant Stronghold" }
        prosperity >= 40 -> prosperityStages.getOrElse(1) { "Shielded Outpost" }
        else -> prosperityStages.getOrElse(0) { "Fragile Refuge" }
    }
}

data class SagaVillainCast(
    val id: String,
    val baseVoiceActorName: String,
    val displayName: String,
    val epithet: String,
    val motive: String,
    val whyTheyPushYou: String,
    val tauntLine: String,
    val twistLine: String,
    val weakness: FfElement,
    val actingDirection: String,
    val accentHex: Long
) {
    val accent: Color get() = Color(accentHex)
}

data class SagaChapter(
    val id: String,
    val actNumber: Int,
    val chapterNumber: Int,
    val townId: String,
    val kind: SagaChapterKind,
    val title: String,
    val twistBanner: String?,
    val summary: String,
    val beats: List<String>,
    val speakerLabel: String,
    val spokenLine: String,
    val villainId: String?,
    val choices: List<StoryChoiceOption>,
    val bossBattle: StoryBossSpec?,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardXp: Long,
    val rewardQi: Int,
    val rewardKeySpheres: Long = 0L,
    val rewardPowerSpheres: Long = 0L,
    val prosperityGain: Int = 34,
    val unlocksTownId: String? = null
)

data class GeneratedSaga(
    val seed: Long,
    val runGeneration: Int,
    val title: String,
    val theme: SagaTheme,
    val openingHook: String,
    val towns: List<SagaTownNode>,
    val villains: List<SagaVillainCast>,
    val chapters: List<SagaChapter>
) {
    fun townById(id: String): SagaTownNode =
        towns.firstOrNull { it.id == id } ?: towns.first()

    fun villainById(id: String?): SagaVillainCast? =
        id?.let { key -> villains.firstOrNull { it.id == key } }

    fun chapterById(id: String?): SagaChapter? =
        id?.let { key -> chapters.firstOrNull { it.id == key } }
}

data class SagaRunProgress(
    val runGeneration: Int = 1,
    val cultivationQi: Int = 0,
    val currentTownIndex: Int = 0,
    val unlockedTownIds: Set<String> = emptySet(),
    val completedChapterIds: Set<String> = emptySet(),
    val choicesMade: Map<String, String> = emptyMap(),
    val townProsperity: Map<String, Int> = emptyMap()
) {
    fun prosperityOf(townId: String): Int = (townProsperity[townId] ?: 15).coerceIn(0, 100)
    fun isCompleted(chapterId: String): Boolean = completedChapterIds.contains(chapterId)
    fun isUnlocked(saga: GeneratedSaga, chapter: SagaChapter): Boolean {
        val idx = saga.chapters.indexOfFirst { it.id == chapter.id }
        if (idx <= 0) return true
        return completedChapterIds.contains(saga.chapters[idx - 1].id)
    }

    fun nextChapter(saga: GeneratedSaga): SagaChapter? =
        saga.chapters.firstOrNull { !completedChapterIds.contains(it.id) }
}

/**
 * Generates a brand-new, randomized, supernatural / deep-space / cultivation storyline
 * for every new character and every "New Storyline" run.
 */
object ProceduralSagaEngine {
    const val SAGA_CHAPTER_PREFIX = "saga_ch_"

    private val titlePrefixes = listOf(
        "Echoes of the", "Vow of the", "Ashes of the", "Tears of the",
        "Chronicle of the", "Oath Beneath the", "Requiem for the", "Dawn of the"
    )
    private val titleSubjects = mapOf(
        SagaTheme.OTHERWORLD_RIFT to listOf("Mirror Lantern", "Hollow Gate", "Shattered Veil", "Pale Sanctuary", "Whispering Bell"),
        SagaTheme.SPACE_INVASION to listOf("Crimson Comet", "Orbital Crown", "Silent Star-Ship", "Falling Horizon", "Nebula Beacon"),
        SagaTheme.ASTRAL_CONVERGENCE to listOf("Star-Vein Throne", "Immortal Tide", "Broken Constellation", "Celestial Furnace", "Jade Meteor")
    )

    private val townPool: List<SagaTownNode> = listOf(
        SagaTownNode("t_oakhaven", "Oakhaven Crossing", "Border Timber Town", "A rain-swept haven clinging together under lanterns.", 0xFF5EE2A0, listOf("Struggling Refuge", "Fortified Outpost", "Radiant Sanctuary")),
        SagaTownNode("t_cinderwatch", "Cinderwatch Port", "Furnace Harbor", "Coal ships, iron smoke, and defiant dockside families.", 0xFFFF7043, listOf("Smoky Docks", "Iron Guild Port", "Unbroken Harbor")),
        SagaTownNode("t_aurelia", "Aurelia Capital", "Imperial Seat", "Marble towers hiding cosmic deals beneath gilded roofs.", 0xFFE3B341, listOf("Veiled Court", "Awakened Senate", "Free Horizon Capital")),
        SagaTownNode("t_starfall", "Starfall Crater", "Meteor Frontier", "A crater village mining glowing ore from fallen sky-ships.", 0xFF4CC4E8, listOf("Ash Camp", "Sky-Forge Town", "Beacon Bastion")),
        SagaTownNode("t_glassfen", "Glassfen Hollow", "Mist Marsh", "Floating boardwalks lit by spirit lanterns to ward off rifts.", 0xFFA28CFF, listOf("Haunted Hollow", "Warded Village", "Spirit Haven")),
        SagaTownNode("t_dawnspire", "Dawnspire Ridge", "Mountain Monastery", "High cliffs where wandering cultivators meditate beside clouds.", 0xFF81C784, listOf("Cold Ridge", "Qi Academy Town", "Celestial Peak")),
        SagaTownNode("t_driftwood", "Driftwood Relay", "Deserted Signal Post", "An old sky-relay station buzzing with signals from other worlds.", 0xFF4DD0E1, listOf("Static Outpost", "Relay Crossroads", "Starport Hub")),
        SagaTownNode("t_obsidian", "Obsidian Lantern", "Basalt Market", "Volcanic stone streets bustling with travelers from distant realms.", 0xFFFFB74D, listOf("Dim Alley", "Lantern Quarter", "Grand Bazaar"))
    )

    private val rescueTargets = listOf(
        "a trapped family sheltering beneath broken rafters",
        "stranded sky-farers pinned down inside a smoking wreck",
        "missing town healers caught inside a drifting spirit fog",
        "apprentice smiths locked behind a collapsing crystal wall",
        "young orphans huddled around a failing ward stone"
    )

    private val survivalHazards = mapOf(
        SagaTheme.OTHERWORLD_RIFT to listOf(
            "a bleeding mirror-rift spawning phantom echoes of the town",
            "a midnight lantern blackout as shadowy wanderers test the wall",
            "a cursed rainstorm turning puddles into swirling portals"
        ),
        SagaTheme.SPACE_INVASION to listOf(
            "a shower of glowing orbital shards hammering the rooftops",
            "a silent alien scout drone sweeping the plaza with cold blue light",
            "an atmospheric static storm scrambling every compass in town"
        ),
        SagaTheme.ASTRAL_CONVERGENCE to listOf(
            "a runaway Qi tide rattling every window and awakening old shrines",
            "a falling star-spirit demanding proof of the town's resolve",
            "a gravity tremor pulling stone lanterns skyward into the clouds"
        )
    )

    private val twistReasons = listOf(
        "a trusted messenger vanished holding the town's protective seal—leading straight toward %s!",
        "a glowing star-map burned itself onto the plaza fountain, warning the true threat strikes %s next!",
        "the defeated foe whispered that your exile started inside a secret chamber in %s!",
        "an emergency distress flare lit the sky over %s—families there need you before dawn!"
    )

    private val villainTemplates = listOf(
        // Always mapped to our 4 verified unique neural voices (zero collisions!)
        Triple("v_rasal", "Rasalgethi", 0xFFFF7043L),
        Triple("v_achird", "Achird", 0xFFA28CFFL),
        Triple("v_gacrux", "Gacrux", 0xFF4CC4E8L),
        Triple("v_zuben", "Zubenelgenubi", 0xFFE3B341L)
    )

    private val villainNames = listOf(
        "Arbiter Kaelen", "Envoy Mira Sol", "Dread Scribe Vorn", "Captain Nyx Vael",
        "High Cultivator Orin", "Collector Soren", "Warden Tessa Rift", "Chancellor Darius"
    )

    private val villainEpithets = mapOf(
        SagaTheme.OTHERWORLD_RIFT to listOf("Mirror-Realm Inquisitor", "Pale Lantern Keeper", "Veil-Breaker", "Hollow Witness"),
        SagaTheme.SPACE_INVASION to listOf("Orbital Tax Envoy", "Star-Ship Raider", "Void Signal Captain", "Comet Harvester"),
        SagaTheme.ASTRAL_CONVERGENCE to listOf("Star-Vein Tyrant", "Broken Immortal", "Eclipse Cultivator", "Sky-Furnace Lord")
    )

    private val villainWeaknesses = listOf(FfElement.STONE, FfElement.GALE, FfElement.ASTRAL, FfElement.TIDE, FfElement.EMBER)

    fun seedFor(userId: String, heroName: String, runGeneration: Int): Long {
        val key = "$userId|$heroName|gen_$runGeneration"
        var h = 1125899906842597L
        key.forEach { ch -> h = 31L * h + ch.code.toLong() }
        return h
    }

    fun isSagaChapterId(id: String?): Boolean = id?.startsWith(SAGA_CHAPTER_PREFIX) == true

    fun generate(userId: String, heroName: String, runGeneration: Int = 1): GeneratedSaga {
        val seed = seedFor(userId, heroName, runGeneration)
        val rng = Random(seed)

        val theme = SagaTheme.entries[rng.nextInt(SagaTheme.entries.size)]
        val subjectPool = titleSubjects[theme].orEmpty().ifEmpty { listOf("Chronicle") }
        val title = "${titlePrefixes.random(rng)} ${subjectPool.random(rng)}"
        val chosenTowns = townPool.shuffled(rng).take(3)
        val pickedNames = villainNames.shuffled(rng).take(4)
        val epithets = villainEpithets[theme].orEmpty().ifEmpty { listOf("of the Shattered Gate") }.shuffled(rng)
        val weaknesses = villainWeaknesses.shuffled(rng)

        val villains = villainTemplates.mapIndexed { idx, (id, voiceName, colorHex) ->
            val vName = pickedNames[idx]
            val epithet = epithets[idx % epithets.size]
            val weak = weaknesses[idx % weaknesses.size]
            SagaVillainCast(
                id = id,
                baseVoiceActorName = voiceName,
                displayName = vName,
                epithet = epithet,
                motive = when (theme) {
                    SagaTheme.OTHERWORLD_RIFT -> "Harvests fear and broken seals from living towns to widen the rift."
                    SagaTheme.SPACE_INVASION -> "Seizes star-metal cores and rations to fuel an orbiting dread fleet."
                    SagaTheme.ASTRAL_CONVERGENCE -> "Drains mortal cultivation Qi so nobody else can ascend past them."
                },
                whyTheyPushYou = "Every time you protect a neighbor or cultivate higher, they raise the stakes—forcing you to grow stronger!",
                tauntLine = when (idx) {
                    0 -> "A struggling stray trying to save strangers? Cute. Let's see how fast you fold."
                    1 -> "I smiled while mapping your escape routes—survival always costs somebody else."
                    2 -> "Your little town barely stands upright. My arrival finishes the story."
                    else -> "You climbed across three towns just to face me? Then cultivate everything you have left, traveler!"
                },
                twistLine = "You think this ended at ${chosenTowns[idx.coerceAtMost(2)].name}? Look up—the real storm just opened!",
                weakness = weak,
                actingDirection = when (idx) {
                    0 -> "Cold, analytical supernatural antagonist mocking stubborn mortal hope."
                    1 -> "Disarming friendly tone hiding chilling cosmic betrayal."
                    2 -> "Commanding, battle-hardened alien/cultivator commander."
                    else -> "Charming, devastating mastermind greeting a worthy survivor."
                },
                accentHex = colorHex
            )
        }

        val rescues = rescueTargets.shuffled(rng)
        val hazards = survivalHazards[theme].orEmpty().ifEmpty { listOf("Rift Gale") }.shuffled(rng)
        val twists = twistReasons.shuffled(rng)

        val chapters = mutableListOf<SagaChapter>()
        var chNum = 1

        chosenTowns.forEachIndexed { actIdx, town ->
            val act = actIdx + 1
            val nextTown = chosenTowns.getOrNull(actIdx + 1)
            val actVillain = if (actIdx == 2) villains[3] else villains[actIdx]
            val hpScale = when (actIdx) {
                0 -> 280
                1 -> 440
                else -> 640
            }
            val atkScale = when (actIdx) {
                0 -> 21
                1 -> 29
                else -> 36
            }

            // Chapter A: Rescue Quest to save real people!
            val rescueTarget = rescues[actIdx % rescues.size]
            chapters += SagaChapter(
                id = "${SAGA_CHAPTER_PREFIX}${runGeneration}_$chNum",
                actNumber = act,
                chapterNumber = chNum++,
                townId = town.id,
                kind = SagaChapterKind.RESCUE,
                title = "Save the Stranded in ${town.name}",
                twistBanner = null,
                summary = "A ${theme.label.lowercase()} crisis traps $rescueTarget. Cultivate your focus, rush in, and bring them home alive.",
                beats = listOf(
                    "Alarms ring across ${town.name} as ${hazards[actIdx % hazards.size]}.",
                    "You refuse to leave $rescueTarget behind, fighting through chaos to open a safe path back to the plaza."
                ),
                speakerLabel = actVillain.displayName,
                spokenLine = "Waste your strength rescuing strays if you like—it only delays the inevitable.",
                villainId = actVillain.id,
                choices = listOf(
                    StoryChoiceOption("a", "Shield the group with raw Cultivation Qi", "Massive spirit breakthrough (+55 Qi, +30 AP).", bonusAp = 30L),
                    StoryChoiceOption("b", "Use a clever distraction & grab supplies", "Everybody escapes safely (+75G, +2 Elixirs).", bonusGold = 75L, bonusElixirs = 2L)
                ),
                bossBattle = null,
                rewardGold = 65L + actIdx * 35L,
                rewardAp = 30L + actIdx * 15L,
                rewardXp = 50L + actIdx * 25L,
                rewardQi = 60 + actIdx * 25,
                prosperityGain = 32
            )

            // Chapter B: Playable Boss Showdown vs Villain OR Cosmic/Supernatural Threat
            chapters += SagaChapter(
                id = "${SAGA_CHAPTER_PREFIX}${runGeneration}_$chNum",
                actNumber = act,
                chapterNumber = chNum++,
                townId = town.id,
                kind = SagaChapterKind.BOSS_DUEL,
                title = "Stand Against ${actVillain.displayName}",
                twistBanner = if (actIdx == 2) "FINAL SHOWDOWN • ${theme.label.uppercase()}" else null,
                summary = "${actVillain.displayName} (${actVillain.epithet}) attacks ${town.name} directly! Use SCAN, Parry, Warp-Strike & Cultivation power to win!",
                beats = listOf(
                    "The sky darkens above ${town.name}. ${actVillain.displayName} steps forward smiling.",
                    "Behind you stand the people you rescued. Exploit ${actVillain.weakness.displayName} weakness and unleash your Limit Break!"
                ),
                speakerLabel = "${actVillain.displayName} (${actVillain.epithet})",
                spokenLine = actVillain.tauntLine,
                villainId = actVillain.id,
                choices = emptyList(),
                bossBattle = StoryBossSpec(
                    name = actVillain.displayName,
                    title = actVillain.epithet,
                    hp = hpScale,
                    atk = atkScale,
                    def = 10 + actIdx * 4,
                    speed = 116f + actIdx * 10f,
                    tacticsHint = "Weak to ${actVillain.weakness.displayName}! Time PARRY on red warning rings and save Limit Break for Stagger Break."
                ),
                rewardGold = 120L + actIdx * 75L,
                rewardAp = 55L + actIdx * 30L,
                rewardXp = 90L + actIdx * 50L,
                rewardQi = 95 + actIdx * 45,
                rewardPowerSpheres = 1L,
                rewardKeySpheres = if (actIdx == 2) 2L else 0L,
                prosperityGain = 36
            )

            // Chapter C: Plot Twist pushing you to the NEXT random town (or Finale Cultivation Ascension!)
            val twistText = if (nextTown != null) {
                twists[actIdx % twists.size].format(nextTown.name)
            } else {
                "The skies part in brilliant calm—you survived three worlds of chaos and stand as a beacon for every town that calls you family!"
            }
            chapters += SagaChapter(
                id = "${SAGA_CHAPTER_PREFIX}${runGeneration}_$chNum",
                actNumber = act,
                chapterNumber = chNum++,
                townId = town.id,
                kind = if (nextTown != null) SagaChapterKind.PLOT_TWIST else SagaChapterKind.SURVIVAL,
                title = if (nextTown != null) "Twist: Road to ${nextTown.name}" else "Ascension Under New Stars",
                twistBanner = if (nextTown != null) "PLOT TWIST #${actIdx + 1} • MOVE TO ${nextTown.name.uppercase()}" else "SAGA COMPLETE • START A NEW STORY ANYTIME!",
                summary = if (nextTown != null) "Just as ${town.name} begins to heal, $twistText" else twistText,
                beats = listOf(
                    if (nextTown != null) "Shock ripples through ${town.name}: $twistText" else "Every neighbor gathers beneath clear skies to honor your cultivation and courage.",
                    if (nextTown != null) "You promise to return stronger, pack your gear, and set out for ${nextTown.name}!" else "Tap 'New Story' anytime to roll a completely fresh saga with new towns, villains, and twists!"
                ),
                speakerLabel = if (nextTown != null) actVillain.displayName else "Town Chorus",
                spokenLine = if (nextTown != null) actVillain.twistLine else "Whatever world calls next, you'll always have a home with us!",
                villainId = if (nextTown != null) actVillain.id else null,
                choices = listOf(
                    StoryChoiceOption("a", "Cultivate in stillness before moving on", "Deepens your Realm foundation (+75 bonus Qi, +35 AP).", bonusAp = 35L),
                    StoryChoiceOption("b", "Leave extra rations & gather travel coin", "Town grows proud & funds your road (+100G).", bonusGold = 100L)
                ),
                bossBattle = null,
                rewardGold = 110L + actIdx * 60L,
                rewardAp = 50L + actIdx * 25L,
                rewardXp = 85L + actIdx * 40L,
                rewardQi = 85 + actIdx * 35,
                rewardKeySpheres = 1L,
                prosperityGain = 34,
                unlocksTownId = nextTown?.id
            )
        }

        val openingHook = when (theme) {
            SagaTheme.OTHERWORLD_RIFT -> "A haunted rift spat you out beside ${chosenTowns.first().name} with nothing but your instincts—now you must cultivate, rescue strangers, and survive every twist."
            SagaTheme.SPACE_INVASION -> "After a burning star-ship fell near ${chosenTowns.first().name}, you awoke with zero map home—cultivate cosmic power and protect every town in the fallout."
            SagaTheme.ASTRAL_CONVERGENCE -> "A fractured constellation chose you outside ${chosenTowns.first().name}—cultivate through realms of Qi, defeat rogue celestials, and rewrite your own fate!"
        }

        return GeneratedSaga(
            seed = seed,
            runGeneration = runGeneration,
            title = title,
            theme = theme,
            openingHook = openingHook,
            towns = chosenTowns,
            villains = villains,
            chapters = chapters
        )
    }
}

/**
 * Offline-safe per-user persistence for the player's currently rolled procedural saga run
 * and Cultivation Qi progress.
 */
class ProceduralSagaStore(
    context: Context,
    private val userId: String,
    private val heroNameProvider: () -> String = { "Nomad" }
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "procedural_saga_${userId.take(24)}",
        Context.MODE_PRIVATE
    )

    private val _progress = MutableStateFlow(loadProgress())
    val progress: StateFlow<SagaRunProgress> = _progress.asStateFlow()

    private val initialHeroName = runCatching {
        prefs.getString(KEY_HERO_NAME, null)
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: heroNameProvider()

    private val _saga = MutableStateFlow(
        ProceduralSagaEngine.generate(userId, initialHeroName, _progress.value.runGeneration)
    )
    val saga: StateFlow<GeneratedSaga> = _saga.asStateFlow()

    private fun loadProgress(): SagaRunProgress {
        val raw = runCatching { prefs.getString(KEY_PROGRESS, null) }.getOrNull() ?: return SagaRunProgress()
        return runCatching {
            val obj = JSONObject(raw)
            val gen = obj.optInt("gen", 1).coerceAtLeast(1)
            val qi = obj.optInt("qi", 0).coerceAtLeast(0)
            val townIdx = obj.optInt("townIdx", 0).coerceIn(0, 2)
            val unlocked = mutableSetOf<String>()
            obj.optJSONArray("unlocked")?.let { arr ->
                for (i in 0 until arr.length()) unlocked += arr.optString(i)
            }
            val completed = mutableSetOf<String>()
            obj.optJSONArray("completed")?.let { arr ->
                for (i in 0 until arr.length()) completed += arr.optString(i)
            }
            val choices = mutableMapOf<String, String>()
            obj.optJSONObject("choices")?.let { c ->
                val keys = c.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    choices[k] = c.optString(k)
                }
            }
            val prosperity = mutableMapOf<String, Int>()
            obj.optJSONObject("prosperity")?.let { p ->
                val keys = p.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    prosperity[k] = p.optInt(k, 15).coerceIn(0, 100)
                }
            }
            SagaRunProgress(gen, qi, townIdx, unlocked, completed, choices, prosperity)
        }.getOrDefault(SagaRunProgress())
    }

    private fun saveProgress(next: SagaRunProgress, heroName: String? = null) {
        val obj = JSONObject().apply {
            put("gen", next.runGeneration)
            put("qi", next.cultivationQi)
            put("townIdx", next.currentTownIndex)
            put("unlocked", JSONArray(next.unlockedTownIds.toList()))
            put("completed", JSONArray(next.completedChapterIds.toList()))
            put("choices", JSONObject().apply { next.choicesMade.forEach { (k, v) -> put(k, v) } })
            put("prosperity", JSONObject().apply { next.townProsperity.forEach { (k, v) -> put(k, v) } })
        }
        prefs.edit().apply {
            putString(KEY_PROGRESS, obj.toString())
            if (!heroName.isNullOrBlank()) putString(KEY_HERO_NAME, heroName)
        }.apply()
        _progress.value = next
    }

    fun syncHeroName(heroName: String) {
        val trimmed = heroName.trim()
        if (trimmed.isBlank()) return
        val savedName = runCatching { prefs.getString(KEY_HERO_NAME, null) }.getOrNull()
        val isDifferentCharacter = !savedName.isNullOrBlank() && savedName != trimmed
        if (isDifferentCharacter) {
            val freshSaga = ProceduralSagaEngine.generate(userId, trimmed, 1)
            _saga.value = freshSaga
            val firstFreshId = freshSaga.towns.firstOrNull()?.id
            saveProgress(
                SagaRunProgress(
                    runGeneration = 1,
                    cultivationQi = 0,
                    currentTownIndex = 0,
                    unlockedTownIds = if (firstFreshId != null) setOf(firstFreshId) else emptySet(),
                    townProsperity = freshSaga.towns.associate { it.id to 15 }
                ),
                heroName = trimmed
            )
            return
        }
        val expected = ProceduralSagaEngine.generate(userId, trimmed, _progress.value.runGeneration)
        if (expected.seed != _saga.value.seed) {
            _saga.value = expected
        }
        val firstTownId = _saga.value.towns.firstOrNull()?.id
        if (firstTownId != null && (_progress.value.unlockedTownIds.isEmpty() || savedName == null)) {
            val nextUnlocked = _progress.value.unlockedTownIds + firstTownId
            saveProgress(_progress.value.copy(unlockedTownIds = nextUnlocked), heroName = trimmed)
        }
    }

    fun addCultivationQi(delta: Int): SagaRunProgress {
        val next = _progress.value.copy(cultivationQi = (_progress.value.cultivationQi + delta).coerceAtLeast(0))
        saveProgress(next)
        return next
    }

    fun selectTownIndex(idx: Int) {
        val saga = _saga.value
        val town = saga.towns.getOrNull(idx) ?: return
        if (idx > 0 && !_progress.value.unlockedTownIds.contains(town.id)) return
        saveProgress(_progress.value.copy(currentTownIndex = idx))
    }

    fun markChapterComplete(chapter: SagaChapter, choiceId: String? = null, extraQi: Int = 0): SagaRunProgress {
        val cur = _progress.value
        if (cur.completedChapterIds.contains(chapter.id)) return cur
        val saga = _saga.value
        val nextUnlocked = cur.unlockedTownIds.toMutableSet()
        saga.towns.firstOrNull()?.id?.let { nextUnlocked += it }
        chapter.unlocksTownId?.let { nextUnlocked += it }
        val nextProsperity = cur.townProsperity.toMutableMap()
        nextProsperity[chapter.townId] = ((nextProsperity[chapter.townId] ?: 15) + chapter.prosperityGain).coerceIn(0, 100)
        val nextTownIdx = chapter.unlocksTownId?.let { unlockedId ->
            saga.towns.indexOfFirst { it.id == unlockedId }.takeIf { it >= 0 }
        } ?: cur.currentTownIndex

        val updated = cur.copy(
            cultivationQi = cur.cultivationQi + chapter.rewardQi + extraQi,
            currentTownIndex = nextTownIdx,
            unlockedTownIds = nextUnlocked,
            completedChapterIds = cur.completedChapterIds + chapter.id,
            choicesMade = if (choiceId != null) cur.choicesMade + (chapter.id to choiceId) else cur.choicesMade,
            townProsperity = nextProsperity
        )
        saveProgress(updated)
        return updated
    }

    /**
     * Rolls a completely fresh, random new storyline (keeps Cultivation Qi momentum so new runs feel rewarding!).
     */
    fun startNewRandomSaga(heroName: String): GeneratedSaga {
        val nextGen = _progress.value.runGeneration + 1
        val nextSaga = ProceduralSagaEngine.generate(userId, heroName, nextGen)
        _saga.value = nextSaga
        val fresh = SagaRunProgress(
            runGeneration = nextGen,
            cultivationQi = _progress.value.cultivationQi,
            currentTownIndex = 0,
            unlockedTownIds = setOfNotNull(nextSaga.towns.firstOrNull()?.id),
            completedChapterIds = emptySet(),
            choicesMade = emptyMap(),
            townProsperity = nextSaga.towns.associate { it.id to 15 }
        )
        saveProgress(fresh)
        return nextSaga
    }

    fun resetForNewGame(heroName: String): GeneratedSaga {
        val nextGen = _progress.value.runGeneration + 1
        val freshSaga = ProceduralSagaEngine.generate(userId, heroName, nextGen)
        _saga.value = freshSaga
        val freshProgress = SagaRunProgress(
            runGeneration = nextGen,
            cultivationQi = 0,
            currentTownIndex = 0,
            unlockedTownIds = setOfNotNull(freshSaga.towns.firstOrNull()?.id),
            completedChapterIds = emptySet(),
            choicesMade = emptyMap(),
            townProsperity = freshSaga.towns.associate { it.id to 15 }
        )
        prefs.edit().putString(KEY_HERO_NAME, heroName.trim().ifBlank { "Nomad" }).apply()
        saveProgress(freshProgress)
        return freshSaga
    }

    companion object {
        private const val KEY_PROGRESS = "procedural_saga_progress_json"
        private const val KEY_HERO_NAME = "procedural_saga_hero_name"
    }
}
