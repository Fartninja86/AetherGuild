package com.example.model

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * The three living settlements of the Nomad's Reckoning main storyline.
 * Surviving and questing in each town visibly raises its prosperity and strength,
 * while plot twists drive you onward to Cinderwatch Port and finally Aurelia Capital.
 */
enum class StoryTownId(val id: String, val shortName: String) {
    OAKHAVEN("oakhaven", "Oakhaven"),
    CINDERWATCH("cinderwatch", "Cinderwatch"),
    AURELIA_CAPITAL("aurelia", "Aurelia Capital");

    companion object {
        fun fromId(raw: String?): StoryTownId =
            entries.firstOrNull { it.id == raw } ?: OAKHAVEN
    }
}

data class StoryTownSpec(
    val id: StoryTownId,
    val name: String,
    val regionLabel: String,
    val atmosphere: String,
    val unlockHint: String,
    val accentHex: Long,
    val prosperityStages: List<String> // [Lv.1, Lv.2, Lv.3] as chapters are completed
) {
    val accent: Color get() = Color(accentHex)

    fun stageLabelFor(prosperity: Int): String = when {
        prosperity >= 80 -> prosperityStages.getOrElse(2) { "Thriving Stronghold" }
        prosperity >= 40 -> prosperityStages.getOrElse(1) { "Fortified Outpost" }
        else -> prosperityStages.getOrElse(0) { "Struggling Refuge" }
    }

    fun stageNumberFor(prosperity: Int): Int = when {
        prosperity >= 80 -> 3
        prosperity >= 40 -> 2
        else -> 1
    }
}

data class StoryVillainProfile(
    val id: String,
    val name: String,
    val epithet: String,
    val townId: StoryTownId,
    val role: String,
    val prebuiltVoiceName: String,
    val actingDirection: String,
    val motive: String,
    val whyTheyPushYou: String,
    val tauntLine: String,
    val twistLine: String,
    val weaknessLabel: String,
    val signatureAttack: String,
    val accentHex: Long
) {
    val accent: Color get() = Color(accentHex)
}

data class StoryChoiceOption(
    val id: String, // "a" or "b"
    val label: String,
    val consequenceSummary: String,
    val bonusGold: Long = 0L,
    val bonusAp: Long = 0L,
    val bonusElixirs: Long = 0L
)

data class StoryBossSpec(
    val name: String,
    val title: String,
    val hp: Int,
    val atk: Int,
    val def: Int,
    val speed: Float,
    val tacticsHint: String
)

data class StoryChapter(
    val id: String,
    val actNumber: Int,
    val chapterNumber: Int,
    val townId: StoryTownId,
    val title: String,
    val isPlotTwist: Boolean,
    val twistBanner: String?,
    val summary: String,
    val narrativeBeats: List<String>,
    val speakerLabel: String,
    val spokenLine: String,
    val villainId: String?,
    val choices: List<StoryChoiceOption> = emptyList(),
    val bossBattle: StoryBossSpec? = null,
    val rewardGold: Long,
    val rewardAp: Long,
    val rewardXp: Long,
    val rewardPowerSpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val rewardKeySpheres: Long = 0L,
    val prosperityGain: Int = 34,
    val unlocksTownId: StoryTownId? = null
) {
    val rewardLabel: String
        get() = buildString {
            append("+${rewardGold}G • +${rewardAp} AP • +${rewardXp} XP")
            if (rewardPowerSpheres > 0L) append(" • +$rewardPowerSpheres Power Sphere")
            if (rewardAbilitySpheres > 0L) append(" • +$rewardAbilitySpheres Ability Sphere")
            if (rewardKeySpheres > 0L) append(" • +$rewardKeySpheres Key Sphere")
        }
}

data class NomadStoryProgress(
    val currentTownId: StoryTownId = StoryTownId.OAKHAVEN,
    val unlockedTownIds: Set<StoryTownId> = setOf(StoryTownId.OAKHAVEN),
    val completedChapterIds: Set<String> = emptySet(),
    val choicesMade: Map<String, String> = emptyMap(),
    val townProsperity: Map<StoryTownId, Int> = mapOf(
        StoryTownId.OAKHAVEN to 15,
        StoryTownId.CINDERWATCH to 10,
        StoryTownId.AURELIA_CAPITAL to 10
    )
) {
    fun prosperityOf(townId: StoryTownId): Int =
        (townProsperity[townId] ?: 10).coerceIn(0, 100)

    fun isChapterCompleted(chapterId: String): Boolean =
        completedChapterIds.contains(chapterId)

    fun nextUncompletedChapter(): StoryChapter? =
        NomadStoryCatalog.chapters.firstOrNull { !completedChapterIds.contains(it.id) }

    fun isChapterUnlocked(chapter: StoryChapter): Boolean {
        val idx = NomadStoryCatalog.chapters.indexOfFirst { it.id == chapter.id }
        if (idx <= 0) return true
        val prev = NomadStoryCatalog.chapters[idx - 1]
        return completedChapterIds.contains(prev.id)
    }

    val isCampaignComplete: Boolean
        get() = completedChapterIds.size >= NomadStoryCatalog.chapters.size
}

object NomadStoryCatalog {
    const val STORY_CHAPTER_PREFIX = "story_ch_"

    val towns: List<StoryTownSpec> = listOf(
        StoryTownSpec(
            id = StoryTownId.OAKHAVEN,
            name = "Oakhaven Crossing",
            regionLabel = "Act I • Border Refuge",
            atmosphere = "A rain-soaked frontier town where a broke Nomad takes Guild scraps just to survive the night.",
            unlockHint = "Starting Settlement",
            accentHex = 0xFF5EE2A0,
            prosperityStages = listOf(
                "Struggling Hamlet (Low Walls)",
                "Fortified Border Outpost",
                "Thriving Free Citadel"
            )
        ),
        StoryTownSpec(
            id = StoryTownId.CINDERWATCH,
            name = "Cinderwatch Port",
            regionLabel = "Act II • Furnace Harbor",
            atmosphere = "A smoke-choked coastal town ruled by iron smugglers and black-market forge fleets.",
            unlockHint = "Unlocks after Act I Plot Twist (Ch. 3)",
            accentHex = 0xFFFF7043,
            prosperityStages = listOf(
                "Syndicate-Choked Docks",
                "Defiant Harbor Guild",
                "Iron-Strong Free Port"
            )
        ),
        StoryTownSpec(
            id = StoryTownId.AURELIA_CAPITAL,
            name = "Aurelia, Radiant Capital",
            regionLabel = "Act III • Imperial Seat",
            atmosphere = "Marble spires, gilded guilds, and ruthless nobles hiding the truth behind your Nomad exile.",
            unlockHint = "Unlocks after defeating Captain Maren Voss (Ch. 6)",
            accentHex = 0xFFE3B341,
            prosperityStages = listOf(
                "Suspicious Marble Court",
                "Fractured Senate",
                "Liberated Horizon Capital"
            )
        )
    )

    /**
     * 4 human story villains with 100% UNIQUE Gemini prebuilt neural voices
     * (zero collision with Academy 1, Guild 5, Town/NPCs 8, or Arena Rivals 4 = 22 unique voices total!).
     */
    val villains: List<StoryVillainProfile> = listOf(
        StoryVillainProfile(
            id = "villain_corvus",
            name = "Magistrate Corvus Thorn",
            epithet = "The Border Toll Collector",
            townId = StoryTownId.OAKHAVEN,
            role = "Act I Antagonist",
            prebuiltVoiceName = "Rasalgethi",
            actingDirection = "A cold, methodical, razor-dry bureaucratic villain who prices human lives like firewood and despises stubborn nomads.",
            motive = "Squeezes frontier towns into debt so his syndicate can seize Oakhaven's Aether Forge charter for pennies.",
            whyTheyPushYou = "He threatens to starve the only roof that took you in—forcing a wandering survivor to stop running and fight back.",
            tauntLine = "Sign the foreclosure ledger, stray. Nobody fights for a muddy border town with empty pockets.",
            twistLine = "You think I hunted you for a purse? Someone in a golden chair paid triple to keep you nameless.",
            weaknessLabel = "Stone / Earth (1.5x)",
            signatureAttack = "Charter Execution",
            accentHex = 0xFFFF7043
        ),
        StoryVillainProfile(
            id = "villain_anselm",
            name = "Brother Anselm",
            epithet = "The Whispering Ledger",
            townId = StoryTownId.OAKHAVEN,
            role = "Twist Turncoat & Smuggler",
            prebuiltVoiceName = "Achird",
            actingDirection = "A warm, disarming, friendly-sounding traveler whose voice hides chilling guilt and desperate betrayal.",
            motive = "Acted as your kind caravan guide in Oakhaven while secretly selling the town's Sun-Core route to erase his own debt to the Capital.",
            whyTheyPushYou = "His betrayal destroys your safe haven and forces you to chase him across the sea to Cinderwatch Port.",
            tauntLine = "I'm sorry, friend. Kindness doesn't pay off Capital blood-debts—and running always felt easier than dying.",
            twistLine = "The Sun-Core wasn't meant for Corvus. Take the ship east if you want to meet who bought your exile!",
            weaknessLabel = "Information / Leverage",
            signatureAttack = "Double-Cross Contract",
            accentHex = 0xFFA28CFF
        ),
        StoryVillainProfile(
            id = "villain_maren",
            name = "Captain Maren Voss",
            epithet = "Iron Tide Warlord",
            townId = StoryTownId.CINDERWATCH,
            role = "Act II Antagonist",
            prebuiltVoiceName = "Gacrux",
            actingDirection = "A stern, commanding, battle-hardened female harbor commander whose gravelly calm carries absolute authority.",
            motive = "Controls Cinderwatch's coal ships and smuggles cheap, fragile syndicate weapons to bankrupt honest crafters.",
            whyTheyPushYou = "She holds the Imperial seal linking Oakhaven's ruin straight to Aurelia—you have to out-craft and out-fight her fleet to earn passage to the Capital.",
            tauntLine = "Your little town forge makes cute toys, Nomad. Step onto my pier and see what real iron tide feels like.",
            twistLine = "Take the wax seal. When you reach Aurelia, remember I was only the lock—Julian Vire holds the key.",
            weaknessLabel = "Gale / Wind (1.5x)",
            signatureAttack = "Iron Tide Broadside",
            accentHex = 0xFF4CC4E8
        ),
        StoryVillainProfile(
            id = "villain_julian",
            name = "Lord Julian Vire",
            epithet = "The Gilded Exile",
            townId = StoryTownId.AURELIA_CAPITAL,
            role = "Act III Main Villain",
            prebuiltVoiceName = "Zubenelgenubi",
            actingDirection = "A relaxed, effortlessly charming, devastatingly cruel noble mastermind who smiles warmly while erasing entire towns from history.",
            motive = "Orchestrated your exile years ago to claim your family's frontier Aether Vein and keep border towns weak under Imperial monopoly.",
            whyTheyPushYou = "Every debt, every stolen relic, every ruined town traced back to his desk. Bringing him down finishes the Nomad's story once and for all.",
            tauntLine = "Welcome home, Nomad! Remarkable how far a stray climbs when you throw just enough wolves behind them.",
            twistLine = "I didn't exile you out of hatred. I needed a survivor desperate enough to clear my rivals in Cinderwatch for me!",
            weaknessLabel = "Astral / Holy (1.5x)",
            signatureAttack = "Gilded Exile Decree",
            accentHex = 0xFFE3B341
        )
    )

    val chapters: List<StoryChapter> = listOf(
        // ==================== ACT I: OAKHAVEN CROSSING ====================
        StoryChapter(
            id = "story_ch_1",
            actNumber = 1,
            chapterNumber = 1,
            townId = StoryTownId.OAKHAVEN,
            title = "Rain on Borrowed Roofs",
            isPlotTwist = false,
            twistBanner = null,
            summary = "You arrive in Oakhaven with torn boots, a sealed exile warrant, and zero gold. Master Bram offers you shelter—if you help keep the crumbling town alive.",
            narrativeBeats = listOf(
                "No caravan lets you ride past dusk. The border gate slams shut behind you as cold rain drowns the plaza lanterns.",
                "With no home left to return to, you pick up a battered guild contract: mend the north watch-gate and clear the supply path before dawn.",
                "Every coin you earn buys Oakhaven a stronger roof—and buys you one more day off the hunted list."
            ),
            speakerLabel = "Brother Anselm (Caravan Broker)",
            spokenLine = "Keep your head down, Nomad. Oakhaven is rough, but folks who bleed for these walls get fed and remembered.",
            villainId = "villain_anselm",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Reinforce the Watch-Gate",
                    consequenceSummary = "Town militia trusts you faster (+25 AP training insight).",
                    bonusAp = 25L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Deliver Food to Refugees",
                    consequenceSummary = "Locals repay kindness with hidden supplies (+2 Elixirs & +30G).",
                    bonusGold = 30L,
                    bonusElixirs = 2L
                )
            ),
            rewardGold = 65L,
            rewardAp = 30L,
            rewardXp = 45L,
            rewardPowerSpheres = 1L,
            prosperityGain = 30
        ),
        StoryChapter(
            id = "story_ch_2",
            actNumber = 1,
            chapterNumber = 2,
            townId = StoryTownId.OAKHAVEN,
            title = "The Toll Collector's Boot",
            isPlotTwist = false,
            twistBanner = null,
            summary = "Magistrate Corvus Thorn marches into Oakhaven demanding triple tax tribute—and threatens to lock the smithy forever. Stand your ground in a real boss duel!",
            narrativeBeats = listOf(
                "Steel boots echo across the cobblestone fountain. Corvus Thorn unrolls a red foreclosure charter and laughs at the patched town gate.",
                "The villagers hesitate, exhausted from seasons of debt. Someone has to draw a line before Oakhaven becomes another ghost map.",
                "Time to prove a wandering Nomad isn't easy prey. Break Corvus's guard with Stone/Earth attacks and Parry his Charter Execution!"
            ),
            speakerLabel = "Magistrate Corvus Thorn",
            spokenLine = "Sign the foreclosure ledger, stray. Nobody fights for a muddy border town with empty pockets.",
            villainId = "villain_corvus",
            bossBattle = StoryBossSpec(
                name = "Magistrate Corvus Thorn",
                title = "Border Toll Collector",
                hp = 290,
                atk = 22,
                def = 10,
                speed = 115f,
                tacticsHint = "Weak to Stone/Earth! Watch for the red Charter Execution telegraph and tap PARRY to shatter his poise."
            ),
            rewardGold = 120L,
            rewardAp = 55L,
            rewardXp = 85L,
            rewardPowerSpheres = 1L,
            rewardAbilitySpheres = 1L,
            prosperityGain = 35
        ),
        StoryChapter(
            id = "story_ch_3",
            actNumber = 1,
            chapterNumber = 3,
            townId = StoryTownId.OAKHAVEN,
            title = "Ashes in the Ledger",
            isPlotTwist = true,
            twistBanner = "PLOT TWIST #1 • BETRAYAL IN OAKHAVEN",
            summary = "During Oakhaven's victory feast, the town's Sun-Core vanishes—and you find Brother Anselm's coat soaked in harbor pitch. You must leave Oakhaven and chase him to Cinderwatch Port!",
            narrativeBeats = listOf(
                "Lanterns finally glow across Oakhaven's reinforced plaza. For the first time, people smile without checking the road for tax riders.",
                "Then the sanctuary bell screams. The Sun-Core that powers the town's protective wards is gone—along with the one friend who guided you here.",
                "A scorched note waits by the gate: 'The harbor ships sail at dawn. Find Anselm in Cinderwatch Port—or Oakhaven burns next.'"
            ),
            speakerLabel = "Brother Anselm (Revealed Turncoat)",
            spokenLine = "The Sun-Core wasn't meant for Corvus. Take the ship east if you want to meet who bought your exile!",
            villainId = "villain_anselm",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Leave Militia Supplies Behind",
                    consequenceSummary = "Oakhaven grows even stronger in your absence (+1 Key Sphere reward).",
                    bonusAp = 35L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Take the Express Harbor Skiff",
                    consequenceSummary = "Fast pursuit nets smuggler loot on arrival (+90G).",
                    bonusGold = 90L
                )
            ),
            rewardGold = 110L,
            rewardAp = 60L,
            rewardXp = 90L,
            rewardKeySpheres = 1L,
            prosperityGain = 35,
            unlocksTownId = StoryTownId.CINDERWATCH
        ),

        // ==================== ACT II: CINDERWATCH PORT ====================
        StoryChapter(
            id = "story_ch_4",
            actNumber = 2,
            chapterNumber = 4,
            townId = StoryTownId.CINDERWATCH,
            title = "Smoke Over Cinderwatch",
            isPlotTwist = false,
            twistBanner = null,
            summary = "Cinderwatch Port chokes under furnace smoke and black-market thugs. Honest crafters are pushed out by syndicate blades—prove your worth by crafting better gear and winning dock trust.",
            narrativeBeats = listOf(
                "Salt spray meets furnace ash as you step off the skiff. Nobody welcomes an outsider from the borderlands.",
                "Harbor workers whisper about Captain Maren Voss: her syndicate buys up cheap coal, floods shops with brittle steel, and crushes anyone who protests.",
                "You rebuild the dock's night watch and trade world-crafted supplies, winning your first allies inside Cinderwatch."
            ),
            speakerLabel = "Captain Maren Voss",
            spokenLine = "Your little town forge makes cute toys, Nomad. Step onto my pier and see what real iron tide feels like.",
            villainId = "villain_maren",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Equip Dockworkers with Crafted Steel",
                    consequenceSummary = "Better arms fortify Cinderwatch against syndicate raids (+35 AP).",
                    bonusAp = 35L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Raid a Black-Market Crate",
                    consequenceSummary = "Confiscated bullion funds your next upgrades (+100G & +2 Elixirs).",
                    bonusGold = 100L,
                    bonusElixirs = 2L
                )
            ),
            rewardGold = 135L,
            rewardAp = 65L,
            rewardXp = 105L,
            rewardPowerSpheres = 1L,
            prosperityGain = 32
        ),
        StoryChapter(
            id = "story_ch_5",
            actNumber = 2,
            chapterNumber = 5,
            townId = StoryTownId.CINDERWATCH,
            title = "The Smuggler's Choice",
            isPlotTwist = true,
            twistBanner = "PLOT TWIST #2 • THE IMPERIAL SEAL",
            summary = "You corner Brother Anselm inside the furnace warehouses. Trembling, he reveals that Oakhaven's Sun-Core was ordered directly by Aurelia Capital!",
            narrativeBeats = listOf(
                "Under iron rafters glowing red, Anselm finally drops his ledger. He never sold you out for greed—his sister was held hostage in the Capital debtors' tower.",
                "He slides a wax-stamped order across the crate: the crest of Lord Julian Vire, Chancellor of Aurelia.",
                "Your Nomad exile wasn't bad luck. It was engineered from the very top."
            ),
            speakerLabel = "Brother Anselm",
            spokenLine = "I'm sorry, friend. Kindness doesn't pay off Capital blood-debts—and running always felt easier than dying.",
            villainId = "villain_anselm",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Force Him to Testify Publicly",
                    consequenceSummary = "Harbor morale explodes; dockhands pledge their blades (+45 AP).",
                    bonusAp = 45L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Use Him as a Double Agent",
                    consequenceSummary = "His secret routes expose Imperial treasury gold (+120G).",
                    bonusGold = 120L
                )
            ),
            rewardGold = 150L,
            rewardAp = 75L,
            rewardXp = 115L,
            rewardAbilitySpheres = 1L,
            prosperityGain = 34
        ),
        StoryChapter(
            id = "story_ch_6",
            actNumber = 2,
            chapterNumber = 6,
            townId = StoryTownId.CINDERWATCH,
            title = "Break the Iron Tide",
            isPlotTwist = false,
            twistBanner = null,
            summary = "Confront Captain Maren Voss on the burning drydock pier! Defeat her to liberate Cinderwatch Port and seize the Imperial Summons granting entry to Aurelia Capital.",
            narrativeBeats = listOf(
                "Harbor cranes swing like gallows in the wind as Maren Voss draws a twin anchor-blade forged in stolen coal.",
                "Behind her sits the sealed gilded packet bound for Aurelia—the key to clearing your name and protecting both Oakhaven and Cinderwatch forever.",
                "Her steel shrugs off Tide strikes, so hammer her stance with Gale/Wind magic and Parry Iron Tide Broadside!"
            ),
            speakerLabel = "Captain Maren Voss",
            spokenLine = "Take the wax seal. When you reach Aurelia, remember I was only the lock—Julian Vire holds the key.",
            villainId = "villain_maren",
            bossBattle = StoryBossSpec(
                name = "Captain Maren Voss",
                title = "Iron Tide Warlord",
                hp = 470,
                atk = 30,
                def = 15,
                speed = 128f,
                tacticsHint = "Weak to Gale/Wind! Resists Tide. Parry her Iron Tide Broadside red flash to flood your Limit gauge."
            ),
            rewardGold = 210L,
            rewardAp = 95L,
            rewardXp = 160L,
            rewardKeySpheres = 1L,
            rewardPowerSpheres = 1L,
            prosperityGain = 38,
            unlocksTownId = StoryTownId.AURELIA_CAPITAL
        ),

        // ==================== ACT III: AURELIA, THE RADIANT CAPITAL ====================
        StoryChapter(
            id = "story_ch_7",
            actNumber = 3,
            chapterNumber = 7,
            townId = StoryTownId.AURELIA_CAPITAL,
            title = "Marble Lies in Aurelia",
            isPlotTwist = false,
            twistBanner = null,
            summary = "You enter the towering Capital of Aurelia on a seized summons. Every gilded guild contract hides political traps—gather proof from the Senate Vaults before the court realizes who you are.",
            narrativeBeats = listOf(
                "Gold statues tower over clean white avenues—paid for with taxes squeezed from muddy towns like Oakhaven and smoky piers like Cinderwatch.",
                "High Guild clerks smile politely while whispering about 'the borderland stray who broke Iron Tide.'",
                "You complete discreet Capital bounties to gain clearance straight into the Chancellor's private gallery."
            ),
            speakerLabel = "Lord Julian Vire",
            spokenLine = "Welcome home, Nomad! Remarkable how far a stray climbs when you throw just enough wolves behind them.",
            villainId = "villain_julian",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Ally with Reformist Senators",
                    consequenceSummary = "Insider intel sharpens your Limit combat edge (+55 AP).",
                    bonusAp = 55L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Bribe the Vault Archivist",
                    consequenceSummary = "Secure the hidden exile decree & royal stipend (+150G & +3 Elixirs).",
                    bonusGold = 150L,
                    bonusElixirs = 3L
                )
            ),
            rewardGold = 180L,
            rewardAp = 90L,
            rewardXp = 150L,
            rewardAbilitySpheres = 1L,
            prosperityGain = 32
        ),
        StoryChapter(
            id = "story_ch_8",
            actNumber = 3,
            chapterNumber = 8,
            townId = StoryTownId.AURELIA_CAPITAL,
            title = "The Gilded Exile",
            isPlotTwist = true,
            twistBanner = "PLOT TWIST #3 • THE MASTERMIND'S CONFESSION",
            summary = "Lord Julian Vire invites you to tea in the Sky Terrace—and cheerfully admits he ordered BOTH your original exile AND Corvus's siege of Oakhaven so you would eliminate his rivals for him!",
            narrativeBeats = listOf(
                "No guards draw swords when you enter the terrace. Julian simply pours honeyed tea and slides a yellowed map across the marble.",
                "Your family once guarded the richest frontier Aether Vein in the realm. Julian couldn't seize it openly—so he fabricated your exile and watched you claw your way up.",
                "He wanted a desperate Nomad strong enough to crush Maren Voss and bring the harbor seal straight to his doorstep."
            ),
            speakerLabel = "Lord Julian Vire",
            spokenLine = "I didn't exile you out of hatred. I needed a survivor desperate enough to clear my rivals in Cinderwatch for me!",
            villainId = "villain_julian",
            choices = listOf(
                StoryChoiceOption(
                    id = "a",
                    label = "Swear Oath to the Free Towns",
                    consequenceSummary = "You fight for Oakhaven & Cinderwatch—not vengeance (+1 Key Sphere energy: +60 AP).",
                    bonusAp = 60L
                ),
                StoryChoiceOption(
                    id = "b",
                    label = "Rally the Capital Guild Hall",
                    consequenceSummary = "Guild masters back your coup with war-chest funds (+180G).",
                    bonusGold = 180L
                )
            ),
            rewardGold = 200L,
            rewardAp = 100L,
            rewardXp = 165L,
            rewardKeySpheres = 1L,
            prosperityGain = 34
        ),
        StoryChapter(
            id = "story_ch_9",
            actNumber = 3,
            chapterNumber = 9,
            townId = StoryTownId.AURELIA_CAPITAL,
            title = "Reclaim the Horizon",
            isPlotTwist = false,
            twistBanner = "CAMPAIGN FINALE • THE RADIANT THRONE",
            summary = "Storm the Radiant Throne Hall and defeat Lord Julian Vire in the ultimate Final Fantasy-style boss showdown! Free Oakhaven, Cinderwatch, and Aurelia from the shadow court forever.",
            narrativeBeats = listOf(
                "Across the marble balcony, the banner of Oakhaven waves alongside Cinderwatch's harbor crest—brought by the people you refused to abandon.",
                "Lord Julian draws his gilded Astral rapier, laughing at the borderland Nomad standing beneath the royal dome.",
                "Unleash your Limit Break during Stagger Break, exploit Astral weakness, and end the exile decree once and for all!"
            ),
            speakerLabel = "Lord Julian Vire",
            spokenLine = "Show me, Nomad—was it survival that forged you, or are you finally ready to rewrite the crown's ledger?",
            villainId = "villain_julian",
            bossBattle = StoryBossSpec(
                name = "Lord Julian Vire",
                title = "Imperial Shadow Chancellor",
                hp = 680,
                atk = 36,
                def = 18,
                speed = 136f,
                tacticsHint = "Weak to Astral/Holy! Save 2 ATB bars & your Limit Break for his Stagger Break window, and Parry Gilded Exile Decree!"
            ),
            rewardGold = 380L,
            rewardAp = 160L,
            rewardXp = 280L,
            rewardKeySpheres = 2L,
            rewardPowerSpheres = 2L,
            rewardAbilitySpheres = 2L,
            prosperityGain = 40
        )
    )

    fun townSpec(id: StoryTownId): StoryTownSpec =
        towns.first { it.id == id }

    fun villainById(id: String?): StoryVillainProfile? =
        id?.let { key -> villains.firstOrNull { it.id == key } }

    fun chapterById(id: String?): StoryChapter? =
        id?.let { key -> chapters.firstOrNull { it.id == key } }

    fun isStoryChapterId(id: String?): Boolean =
        id?.startsWith(STORY_CHAPTER_PREFIX) == true
}

/**
 * Per-user offline-safe persistence for the Nomad's Reckoning campaign.
 * Avoids hitting the 160-token Firestore limit on HeroProfile.unlockedNodeIds.
 */
class NomadStoryStore(context: Context, userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "nomad_story_${userId.take(24)}",
        Context.MODE_PRIVATE
    )

    private val _state = MutableStateFlow(load())
    val state: StateFlow<NomadStoryProgress> = _state.asStateFlow()

    private fun load(): NomadStoryProgress {
        val raw = prefs.getString(KEY_PROGRESS, null) ?: return NomadStoryProgress()
        return runCatching {
            val obj = JSONObject(raw)
            val currentTown = StoryTownId.fromId(obj.optString("currentTown", StoryTownId.OAKHAVEN.id))
            val unlocked = mutableSetOf(StoryTownId.OAKHAVEN)
            obj.optJSONArray("unlockedTowns")?.let { arr ->
                for (i in 0 until arr.length()) {
                    unlocked += StoryTownId.fromId(arr.optString(i))
                }
            }
            val completed = mutableSetOf<String>()
            obj.optJSONArray("completedChapters")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i)
                    if (v.isNotBlank()) completed += v
                }
            }
            val choices = mutableMapOf<String, String>()
            obj.optJSONObject("choices")?.let { cObj ->
                val keys = cObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    choices[k] = cObj.optString(k)
                }
            }
            val prosperity = mutableMapOf(
                StoryTownId.OAKHAVEN to 15,
                StoryTownId.CINDERWATCH to 10,
                StoryTownId.AURELIA_CAPITAL to 10
            )
            obj.optJSONObject("prosperity")?.let { pObj ->
                StoryTownId.entries.forEach { t ->
                    if (pObj.has(t.id)) {
                        prosperity[t] = pObj.optInt(t.id, prosperity[t] ?: 10).coerceIn(0, 100)
                    }
                }
            }
            NomadStoryProgress(
                currentTownId = currentTown,
                unlockedTownIds = unlocked,
                completedChapterIds = completed,
                choicesMade = choices,
                townProsperity = prosperity
            )
        }.getOrDefault(NomadStoryProgress())
    }

    private fun save(next: NomadStoryProgress) {
        val obj = JSONObject().apply {
            put("currentTown", next.currentTownId.id)
            put("unlockedTowns", JSONArray(next.unlockedTownIds.map { it.id }))
            put("completedChapters", JSONArray(next.completedChapterIds.toList()))
            put("choices", JSONObject().apply {
                next.choicesMade.forEach { (k, v) -> put(k, v) }
            })
            put("prosperity", JSONObject().apply {
                next.townProsperity.forEach { (t, v) -> put(t.id, v) }
            })
        }
        prefs.edit().putString(KEY_PROGRESS, obj.toString()).apply()
        _state.value = next
    }

    fun selectTown(townId: StoryTownId) {
        val cur = _state.value
        if (!cur.unlockedTownIds.contains(townId)) return
        save(cur.copy(currentTownId = townId))
    }

    fun markChapterComplete(chapter: StoryChapter, choiceId: String? = null): NomadStoryProgress {
        val cur = _state.value
        if (cur.completedChapterIds.contains(chapter.id)) return cur

        val nextCompleted = cur.completedChapterIds + chapter.id
        val nextChoices = if (choiceId != null) cur.choicesMade + (chapter.id to choiceId) else cur.choicesMade
        val nextUnlocked = cur.unlockedTownIds.toMutableSet()
        chapter.unlocksTownId?.let { nextUnlocked += it }
        val nextProsperity = cur.townProsperity.toMutableMap()
        val prevP = nextProsperity[chapter.townId] ?: 10
        nextProsperity[chapter.townId] = (prevP + chapter.prosperityGain).coerceIn(0, 100)
        // Automatically move player to the newly unlocked town on major plot twists!
        val nextTown = chapter.unlocksTownId ?: cur.currentTownId

        val updated = NomadStoryProgress(
            currentTownId = nextTown,
            unlockedTownIds = nextUnlocked,
            completedChapterIds = nextCompleted,
            choicesMade = nextChoices,
            townProsperity = nextProsperity
        )
        save(updated)
        return updated
    }

    fun resetForNewGame() {
        prefs.edit().clear().apply()
        _state.value = NomadStoryProgress()
    }

    companion object {
        private const val KEY_PROGRESS = "nomad_story_progress_json"
    }
}
