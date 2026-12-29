package com.example.model

import com.example.R

object AcademyTeacher {
    const val NAME = "Professor Barnaby Quibble"
    const val SHORT_NAME = "Prof. Quibble"
    const val TITLE = "Grand Proctor • Cohort #4,812 (Send Coffee)"
    val PORTRAIT_RES: Int = R.drawable.img_academy_teacher_1798383593183

    const val EXAM_INTRO_MOOD = "CAFFEINATED • COHORT #4,812"
    const val EXAM_INTRO_LINE =
        "Oh good, ANOTHER 'Chosen One.' Pull up a chair that isn't actively smoldering. I've oriented 4,811 freshmen, three raccoons, and a suspiciously ambitious mime. Answer five tiny questions so the enchanted hat—fine, my clipboard—shoves you into the right Academy. No skipping!"

    const val PLACEMENT_MOOD = "MANIC APPROVAL"
    const val CAMPUS_INTRO_LINE =
        "Welcome to mandatory freshman suffering—I mean, orientation! The main kingdom, Town hub, and Adventurer's Guild stay bolted SHUT behind seven titanium locks until you finish all six practical quests. I am NOT getting audited by the Guild Council again."

    const val GRADUATION_READY_MOOD = "VISIBLY EMOTIONAL (OR DEHYDRATED)"
    const val GRADUATION_READY_LINE =
        "HOLD EVERYTHING—stop breathing! You actually survived all six lessons without setting the courtyard owl on fire! I dug through my suspiciously damp desk drawer and picked a graduation starter crate matched to how YOU played. Take it before I change my mind and assign homework!"

    fun unhingedJokeFor(
        house: AcademyHouse?,
        pace: AcademyPaceTier?,
        gold: Long,
        completedLessons: Int,
        variantSeed: Int = 0
    ): String {
        val candidates = buildList {
            when (house) {
                AcademyHouse.SOLARIS_VANGUARD ->
                    add("Classic Solaris joke! How many Vanguard freshmen does it take to open a locked door? Just one—and then six carpenters, two priests, and a very tired apology letter!")
                AcademyHouse.AETHER_LYCEUM ->
                    add("Aether Lyceum students never get lost! They just accidentally teleport into the faculty salad bar and insist it is a minor spatial hypothesis!")
                AcademyHouse.VERDANT_COLLEGIUM ->
                    add("Verdant kids swore their pet slime was vegetarian! Great news: it IS vegetarian! Bad news: it thinks my wool socks are artisanal kale!")
                null ->
                    add("Still haven't picked an Academy? Take your time! My chair has already filed for emotional separation from the floor!")
            }
            when (pace) {
                AcademyPaceTier.BLITZ ->
                    add("You finish quests so fast my espresso asked if YOU are the stimulant! Slow down before you graduate into a parallel dimension!")
                AcademyPaceTier.SLOW ->
                    add("Legend says Cohort #4,812 is still waiting for you to blink! Honestly, even the courtyard skeleton stopped checking his watch and started knitting!")
                else -> Unit
            }
            if (gold < 30L) {
                add("Your coin pouch echoes so loudly the campus bats moved in rent-free! Good thing my wisdom is free—and wildly uninsured!")
            }
            if (completedLessons >= 3) {
                add("Halfway through bootcamp without exploding a single owl! I framed your attendance sheet next to my emergency fire blanket!")
            }
            add("Fun Academy fact: the giant red lever in the courtyard does NOT summon snacks. Ask Cohort #3,019 why Tuesdays smell faintly of toast!")
            add("I told the Guild Council I was mentally stable enough to teach freshmen. We all laughed for twenty minutes, then they changed the locks!")
        }
        val idx = (if (variantSeed < 0) -variantSeed else variantSeed) % candidates.size
        return candidates[idx]
    }
}

data class AcademyUiTourCard(
    val id: String,
    val badge: String,
    val title: String,
    val summary: String,
    val teacherQuip: String
)

enum class AcademyHouse(
    val id: String,
    val displayName: String,
    val shortName: String,
    val motto: String,
    val focusSummary: String,
    val recommendedProfession: ProfessionType,
    val accentHex: Long,
    val bonusHp: Int,
    val bonusAtk: Int,
    val bonusMag: Int,
    val bonusDef: Int,
    val bonusSpd: Int,
    val starterBonusGold: Long,
    val starterPowerSpheres: Long,
    val starterManaSpheres: Long,
    val starterAbilitySpheres: Long,
    val starterPotions: Long,
    val headmasterName: String,
    val welcomeMessage: String,
    val starterDungeonTheme: String,
    val teacherPlacementRoast: String
) {
    SOLARIS_VANGUARD(
        id = "solaris",
        displayName = "Solaris Vanguard Academy",
        shortName = "Solaris Vanguard",
        motto = "Steel tempered by discipline breaks every gate.",
        focusSummary = "Close-quarters tactics, blacksmithing, armor-breaking arts & arena duels.",
        recommendedProfession = ProfessionType.BLACKSMITHING,
        accentHex = 0xFFFF8A4C,
        bonusHp = 12,
        bonusAtk = 2,
        bonusMag = 0,
        bonusDef = 2,
        bonusSpd = 0,
        starterBonusGold = 30L,
        starterPowerSpheres = 1L,
        starterManaSpheres = 0L,
        starterAbilitySpheres = 0L,
        starterPotions = 1L,
        headmasterName = "Commander Cassian",
        welcomeMessage = "Prof. Quibble: Solaris Vanguard? Wonderful, another skull-shaped anvil enthusiast. Grab your sword and get to orientation!",
        starterDungeonTheme = "Solaris Courtyard Crypt",
        teacherPlacementRoast = "Aha! A certified doorknob-breaker! Solaris Vanguard it is. They love heavy steel, louder shouting, and smacking things until math stops happening."
    ),
    AETHER_LYCEUM(
        id = "lyceum",
        displayName = "Aether Lyceum Academy",
        shortName = "Aether Lyceum",
        motto = "Knowledge bends time; precision eclipses brute force.",
        focusSummary = "Arcane weaving, Rune-Inscription, Sphere Grid synergy & rapid stage climbing.",
        recommendedProfession = ProfessionType.RUNE_INSCRIPTION,
        accentHex = 0xFF8E7CFF,
        bonusHp = 8,
        bonusAtk = 0,
        bonusMag = 2,
        bonusDef = 0,
        bonusSpd = 2,
        starterBonusGold = 25L,
        starterPowerSpheres = 0L,
        starterManaSpheres = 1L,
        starterAbilitySpheres = 0L,
        starterPotions = 1L,
        headmasterName = "Dean Selene",
        welcomeMessage = "Prof. Quibble: Aether Lyceum! Please do not turn my coffee mug into a non-Euclidean frog during orientation.",
        starterDungeonTheme = "Lyceum Prism Cellar",
        teacherPlacementRoast = "Oh brilliant, a spreadsheet wizard! Off to Aether Lyceum with you. Try not to accidentally rewrite gravity before lunch—the janitor still hasn't forgiven Cohort #3,104."
    ),
    VERDANT_COLLEGIUM(
        id = "verdant",
        displayName = "Verdant Collegium Academy",
        shortName = "Verdant Collegium",
        motto = "Walk with the wild, brew with care, return wiser.",
        focusSummary = "Alchemy, Beast-Taming, dungeon clue scouting & restorative tactics.",
        recommendedProfession = ProfessionType.ALCHEMY,
        accentHex = 0xFF5EE2A0,
        bonusHp = 15,
        bonusAtk = 1,
        bonusMag = 1,
        bonusDef = 0,
        bonusSpd = 1,
        starterBonusGold = 25L,
        starterPowerSpheres = 0L,
        starterManaSpheres = 0L,
        starterAbilitySpheres = 1L,
        starterPotions = 2L,
        headmasterName = "Arch-Naturalist Orin",
        welcomeMessage = "Prof. Quibble: Verdant Collegium! Keep your companion beast off the chalk cabinet and let's start your mandatory quests.",
        starterDungeonTheme = "Collegium Root Vault",
        teacherPlacementRoast = "Verdant Collegium! Half herb-nerd, half feral Pokémon handler. Honestly? They're the only freshmen who survive long enough to return my borrowed textbooks."
    );

    val token: String get() = "${AcademyCatalog.PREFIX_ACADEMY}$id"

    companion object {
        fun fromId(id: String?): AcademyHouse? = entries.firstOrNull { it.id == id }
    }
}

data class AcademyQuizOption(
    val id: String,
    val label: String,
    val detail: String,
    val solarisScore: Int,
    val lyceumScore: Int,
    val verdantScore: Int
)

data class AcademyQuizQuestion(
    val id: String,
    val prompt: String,
    val teacherQuip: String,
    val options: List<AcademyQuizOption>
)

enum class AcademyPaceTier(
    val code: String,
    val badgeLabel: String,
    val moodLabel: String,
    val accentHex: Long
) {
    BLITZ("f", "BLITZ", "SPEED DEMON • TOUCH GRASS?", 0xFFFF8A4C),
    STEADY("m", "STEADY", "SUSPICIOUSLY COMPETENT", 0xFF5EE2A0),
    SLOW("s", "SLOW", "AGED LIKE A POTATO", 0xFF8E7CFF);

    companion object {
        fun fromCode(code: String?): AcademyPaceTier? = entries.firstOrNull { it.code == code }
    }
}

data class AcademyTeacherReaction(
    val step: AcademyTutorialStep,
    val pace: AcademyPaceTier,
    val elapsedSec: Int,
    val mood: String,
    val speech: String
)

enum class AcademyTutorialStep(
    val id: String,
    val order: Int,
    val title: String,
    val shortLabel: String,
    val description: String,
    val actionLabel: String,
    val teacherMood: String,
    val teacherQuip: String,
    val teacherLabBanner: String,
    val teacherCompleteQuip: String,
    val fastMaxSec: Int,
    val steadyMaxSec: Int,
    val teacherFastQuip: String,
    val teacherSteadyQuip: String,
    val teacherSlowQuip: String
) {
    EXPLORE_UI(
        id = "ui",
        order = 1,
        title = "Orientation Crash Course",
        shortLabel = "UI Tour",
        description = "Inspect all 3 interactive Academy briefing cards covering the 5 main tabs, Stage Rating caps, Lite/Music controls, and how the Guild works.",
        actionLabel = "Take the Crash Course",
        teacherMood = "AGGRESSIVELY POINTING AT CHALKBOARD",
        teacherQuip = "Before you press random shiny buttons and cry later, flip through my THREE sacred flashcards. Yes, ALL three. I can hear you skimming!",
        teacherLabBanner = "Tap each flashcard to prove your eyeballs function. Then we poke sharp things!",
        teacherCompleteQuip = "Miraculous! Literacy confirmed! Quest 2 is now unlocked.",
        fastMaxSec = 15,
        steadyMaxSec = 45,
        teacherFastQuip = "WHOA there, speed-reader! Did you even blink or did you just absorb my chalk dust directly into your frontal lobe? Fine, Quest 2 is open—don't blame me when you press the red button!",
        teacherSteadyQuip = "Normal reading speed! No drooling, no wild clicking, actual comprehension! I'm genuinely unsettled. Off to Quest 2 before I ruin the vibe!",
        teacherSlowQuip = "Oh thank the stars, you woke up! I finished two pots of sludge, knitted a sweater for the goblin, and aged three fiscal quarters while you read three cards. Quest 2 is unlocked—please jog!"
    ),
    BEGINNER_PROFESSION(
        id = "prof",
        order = 2,
        title = "Try Not to Blow Up the Forge",
        shortLabel = "Profession",
        description = "Run 1 free 'Watch Master' mini-game, train with a Trainer, or craft an item in the Academy Craft Lab to earn your first profession XP.",
        actionLabel = "Enter Craft Lab",
        teacherMood = "EYEBROWS MISSING",
        teacherQuip = "Adventuring on bare fists and optimism gets you eaten. Go watch a Master—it's FREE—or train with a Mentor. Keep all ten fingers if possible!",
        teacherLabBanner = "Do 1 FREE Watch Master drill, train once, or craft anything to pass this lab!",
        teacherCompleteQuip = "Not a single explosion! Barely any smoke! You're already ahead of Cohort #2,911.",
        fastMaxSec = 35,
        steadyMaxSec = 95,
        teacherFastQuip = "SWEET MOTHER OF ANVILS, did you just speedrun apprenticeship?! Most freshmen are still licking the glue pot! Zero fires too. I'm mildly terrified of your wrists.",
        teacherSteadyQuip = "Textbook craftsmanship! Barely any singed eyebrows and only one mildly illegal spark. Cohort #2,911 would weep with jealousy.",
        teacherSlowQuip = "At last! The iron cooled, rusted, discovered philosophy, and retired to the coast while you decided which button to press. Hey, you passed though—that counts!"
    ),
    SPHERE_GRID_LESSON(
        id = "grid",
        order = 3,
        title = "Connect the Glowy Dots",
        shortLabel = "Skill Grid",
        description = "Move along connected nodes on the Sphere Grid, unlock an ability, or crystallize AP into a Sphere Level. Notice each skill's Stage cap!",
        actionLabel = "Enter Sphere Lab",
        teacherMood = "SQUINTING THROUGH CYAN LENS",
        teacherQuip = "See that glowing cosmic spiderweb? That's your brain! Moving is FREE, unlocking eats Spheres, and every skill has a Stage ceiling from F•Low to SSS•Peak.",
        teacherLabBanner = "Move to a connected node (FREE!), awaken a node, or convert 30 AP to pass!",
        teacherCompleteQuip = "Look at those sparkly synapses firing! Remember: bigger tiers unlock higher Stage caps.",
        fastMaxSec = 25,
        steadyMaxSec = 80,
        teacherFastQuip = "BEEP BEEP, GALAXY BRAIN! You zipped across the cosmic spiderweb faster than my migraine! Hope you noticed those skill Stage caps before you sprint off a cliff!",
        teacherSteadyQuip = "Crisp, thoughtful, delightfully average speed! Your neurons are sparkling like moderately expensive festival fireworks.",
        teacherSlowQuip = "Still staring at the pretty glowing dots, huh? Listen, I love astronomy too, but I've seen tectonic plates pick a build faster! Anyway, you passed!"
    ),
    BEGINNER_DUNGEON(
        id = "dung",
        order = 4,
        title = "Go Poke a Goblin",
        shortLabel = "Dungeon",
        description = "Enter your Academy's Floor 1 practice dungeon, step between rooms, check any puzzle or clue shrine, and win 1 turn-based battle!",
        actionLabel = "Enter Practice Dungeon",
        teacherMood = "SIPPING SUSPICIOUS COFFEE",
        teacherQuip = "Time for field work! Our basement dungeon is 92% legally cleared for freshmen. Move through rooms, grab loot, and win ONE turn-based brawl!",
        teacherLabBanner = "Explore rooms and WIN 1 battle! Attack, use Skills, Guard, Beast Assist, or Elixirs!",
        teacherCompleteQuip = "You came back with ALL your limbs! Put that monster tooth on your résumé!",
        fastMaxSec = 60,
        steadyMaxSec = 150,
        teacherFastQuip = "WHAT DID YOU DO TO THAT GOBLIN?! I barely put down my mug and you came back covered in victory confetti! Someone call the Dungeon HR department, that was brutal!",
        teacherSteadyQuip = "Solid dungeon crawl! You brought back all your limbs, most of your lunch, and zero haunted curses. That's an A-minus in my deeply lowered grading curve!",
        teacherSlowQuip = "I literally filed a missing persons report AND started clearing out your locker! Did you stop to negotiate a mortgage with the goblin? Never mind, you survived—huge win!"
    ),
    BEAST_SANCTUARY_LESSON(
        id = "beasts",
        order = 5,
        title = "Don't Let the Fox Eat Your Shoes",
        shortLabel = "Beasts",
        description = "Open the Academy Beast Pen to bond/train your companion, dispatch or claim scouting errands, read about Companion Crests, and learn Same-Species Merging (2x boost!).",
        actionLabel = "Enter Beast Pen",
        teacherMood = "BITTEN ON THE ANKLE",
        teacherQuip = "Companions fight beside you, scout for loot while you nap, wear crafted Crests, and—if you catch duplicates—MERGE for a juicy 2x Same-Species Resonance!",
        teacherLabBanner = "Bond/train your beast, evolve, claim an errand, or merge duplicates to pass!",
        teacherCompleteQuip = "Awww, it only tried to chew my robes twice! Happy beast, terrified enemies.",
        fastMaxSec = 40,
        steadyMaxSec = 110,
        teacherFastQuip = "Instant beast whisperer! You tossed one snack and that chaos gremlin pledged its immortal soul to you! Teach me your secrets, my ankles are begging!",
        teacherSteadyQuip = "Lovely bonding pace! Only minor robe-nibbling and one happy tail thump. Remember to hoard duplicates for that juicy 2x Same-Species Merge!",
        teacherSlowQuip = "Did you host an entire three-hour therapy session with the fox? Wait—actually, it looks suspiciously emotionally stable now. Fine, pass!"
    ),
    BEGINNER_ARENA(
        id = "arena",
        order = 6,
        title = "Mildly Legal Gladiator Hour",
        shortLabel = "Arena",
        description = "Fight ONE turn-based match in the Academy Arena Pit. Win OR lose, surviving the bell proves you know combat tempo and unlocks your Graduation Prize!",
        actionLabel = "Enter Arena Pit",
        teacherMood = "SELLING POPCORN",
        teacherQuip = "Final exam! Step into the sand, throw your best animations, guard when they telegraph, and finish the bout. I already sold bets on round two—don't embarrass me!",
        teacherLabBanner = "Complete 1 Arena duel (win or lose!) to finish your Academy final exam!",
        teacherCompleteQuip = "DING DING DING! YOU GRADUATED! Return to Campus to claim your personalized prize!",
        fastMaxSec = 45,
        steadyMaxSec = 120,
        teacherFastQuip = "OH NO, MY POPCORN WASN'T EVEN BUTTERED! You obliterated the final exam before the announcer cleared his throat! Go claim your prize before I faint dramatically!",
        teacherSteadyQuip = "DING DING DING! What a gloriously respectable scrap! The crowd is mildly thrilled and my bookie is only slightly furious. Prize time, graduate!",
        teacherSlowQuip = "FINALLY! The sun set, rose, filed taxes, and got a haircut during that duel! Good news: you survived, I won my side bet, and your graduation crate is waiting!"
    );

    val token: String get() = "${AcademyCatalog.PREFIX_TUTORIAL}$id"

    fun reactionFor(pace: AcademyPaceTier, elapsedSec: Int): AcademyTeacherReaction =
        AcademyTeacherReaction(
            step = this,
            pace = pace,
            elapsedSec = elapsedSec,
            mood = pace.moodLabel,
            speech = when (pace) {
                AcademyPaceTier.BLITZ -> teacherFastQuip
                AcademyPaceTier.STEADY -> teacherSteadyQuip
                AcademyPaceTier.SLOW -> teacherSlowQuip
            }
        )
}

data class AcademyTutorialStatus(
    val academy: AcademyHouse?,
    val completedSteps: Set<AcademyTutorialStep>,
    val stepPaces: Map<AcademyTutorialStep, AcademyPaceTier> = emptyMap(),
    val isGraduated: Boolean,
    val isGuildUnlocked: Boolean
) {
    val totalSteps: Int get() = AcademyTutorialStep.entries.size
    val completedCount: Int get() = completedSteps.size
    val allLessonsDone: Boolean get() = completedCount >= totalSteps
    val nextStep: AcademyTutorialStep?
        get() = AcademyTutorialStep.entries.firstOrNull { !completedSteps.contains(it) }
    val progressFraction: Float
        get() = if (totalSteps == 0) 1f else (completedCount.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)

    val overallPace: AcademyPaceTier?
        get() {
            if (stepPaces.isEmpty()) return null
            val avg = stepPaces.values.map {
                when (it) {
                    AcademyPaceTier.BLITZ -> 1.0
                    AcademyPaceTier.STEADY -> 2.0
                    AcademyPaceTier.SLOW -> 3.0
                }
            }.average()
            return when {
                avg <= 1.5 -> AcademyPaceTier.BLITZ
                avg <= 2.4 -> AcademyPaceTier.STEADY
                else -> AcademyPaceTier.SLOW
            }
        }

    /**
     * Sequential lock: a lesson is unlocked if it's already done, or it's the next required lesson.
     */
    fun isStepUnlocked(step: AcademyTutorialStep): Boolean =
        completedSteps.contains(step) || step == nextStep
}

enum class AcademyPrizeArchetype(val id: String) {
    FORGE_SPARK("forge_spark"),
    ALCHEMIST_SATCHEL("alchemist_satchel"),
    RUNE_CHEAT_SHEET("rune_cheat_sheet"),
    TAMER_CHAOS_KIT("tamer_chaos_kit"),
    GLADIATOR_BUNDLE("gladiator_bundle")
}

data class AcademyGraduationPrize(
    val archetype: AcademyPrizeArchetype,
    val title: String,
    val reasonTag: String,
    val teacherSpeech: String,
    val gold: Long,
    val ap: Long,
    val powerSpheres: Long = 0L,
    val manaSpheres: Long = 0L,
    val abilitySpheres: Long = 0L,
    val keySpheres: Long = 1L,
    val potions: Long = 0L,
    val weaponTierBoost: Long = 0L,
    val charmTierBoost: Long = 0L,
    val tamingXp: Long = 0L,
    val activeCreatureBondBoost: Long = 0L,
    val activeCreatureLevelBoost: Long = 0L
) {
    fun rewardBullets(): List<String> = buildList {
        if (gold > 0) add("+$gold Gold")
        if (ap > 0) add("+$ap AP")
        if (powerSpheres > 0) add("+$powerSpheres Power Sphere${if (powerSpheres > 1) "s" else ""}")
        if (manaSpheres > 0) add("+$manaSpheres Mana Sphere${if (manaSpheres > 1) "s" else ""}")
        if (abilitySpheres > 0) add("+$abilitySpheres Ability Sphere${if (abilitySpheres > 1) "s" else ""}")
        if (keySpheres > 0) add("+$keySpheres Key Sphere${if (keySpheres > 1) "s" else ""}")
        if (potions > 0) add("+$potions Healing Elixir${if (potions > 1) "s" else ""}")
        if (weaponTierBoost > 0) add("+$weaponTierBoost Weapon Tier (Head Start!)")
        if (charmTierBoost > 0) add("+$charmTierBoost Charm Tier (Head Start!)")
        if (tamingXp > 0) add("+$tamingXp Beast-Taming XP")
        if (activeCreatureLevelBoost > 0) add("Active Beast +$activeCreatureLevelBoost Lv & +$activeCreatureBondBoost% Bond")
    }
}

object AcademyCatalog {
    const val PREFIX_ACADEMY = "acad_h_"
    const val PREFIX_TUTORIAL = "acad_t_"
    const val TOKEN_GRADUATED = "acad_grad"

    const val GRADUATION_GOLD = 80L
    const val GRADUATION_AP = 25L
    const val GRADUATION_KEY_SPHERES = 1L
    const val GRADUATION_ABILITY_SPHERES = 1L

    val uiTourCards: List<AcademyUiTourCard> = listOf(
        AcademyUiTourCard(
            id = "tour_tabs",
            badge = "1/3 • THE 5 TABS",
            title = "Where Everything Actually Lives",
            summary = "Once you graduate, the bottom bar (or side rail on tablets) unlocks 5 hubs: Town (NPCs, Professions & Guild), Grid (skills & Stage caps), Dungeon (rooms, puzzles & loot), Arena (turn-based duels), and Beasts (training, scouting, crests & merging).",
            teacherQuip = "Memorize it! If you ever ask me 'where is my horse' I am legally allowed to throw chalk at your forehead."
        ),
        AcademyUiTourCard(
            id = "tour_progression",
            badge = "2/3 • STAGES & CAPS",
            title = "How Power Actually Scales",
            summary = "No level cap! Every profession and skill progresses from F to SSS with 4 sub-levels (Low -> Mid -> Late -> Peak). Each skill has its own max Stage cap—unlock evolved Sphere Grid nodes and break through Equipment Qualities (Common 10/10 -> Uncommon -> Celestial) to push higher!",
            teacherQuip = "Yes, I rolled your starting Stage randomly. No, I won't reroll it because you begged. Go earn those SSS stars!"
        ),
        AcademyUiTourCard(
            id = "tour_controls",
            badge = "3/3 • HUD & LITE MODE",
            title = "Top Chips, Audio & Android Lite",
            summary = "The top bar holds quick shortcuts (Sheet, Skills, Professions, Equipment), a Mute/Music toggle for each zone, and the Lite/High graphics chip that lets low-hardware devices cut heavy animations automatically while keeping battles crisp.",
            teacherQuip = "Even a haunted potato phone from 2016 deserves smooth turn-based crits. Now click the button—orientation is officially over!"
        )
    )

    val quizQuestions: List<AcademyQuizQuestion> = listOf(
        AcademyQuizQuestion(
            id = "q_door",
            prompt = "A sealed ancient door blocks your squad inside a ruin. What is your first instinct?",
            teacherQuip = "Quickly! Don't overthink it—my coffee is entering its sentient phase.",
            options = listOf(
                AcademyQuizOption(
                    id = "door_force",
                    label = "Brace my shield and test the hinges",
                    detail = "Direct strength and frontline grit open most paths.",
                    solarisScore = 3, lyceumScore = 0, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "door_glyphs",
                    label = "Trace the carved runes and timing lock",
                    detail = "Every barrier follows a hidden pattern.",
                    solarisScore = 0, lyceumScore = 3, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "door_nature",
                    label = "Scan the moss and let my beast sniff drafts",
                    detail = "Living clues and side passages beat brute force.",
                    solarisScore = 0, lyceumScore = 1, verdantScore = 3
                )
            )
        ),
        AcademyQuizQuestion(
            id = "q_evening",
            prompt = "Where would instructors find you after evening classes?",
            teacherQuip = "Be honest. I already know who broke the library chandelier.",
            options = listOf(
                AcademyQuizOption(
                    id = "eve_forge",
                    label = "At the training yard & forge anvil",
                    detail = "Sharpening steel and perfecting footwork.",
                    solarisScore = 3, lyceumScore = 1, verdantScore = 0
                ),
                AcademyQuizOption(
                    id = "eve_observatory",
                    label = "In the starlight observatory & library",
                    detail = "Mapping constellations across the Sphere Grid.",
                    solarisScore = 0, lyceumScore = 3, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "eve_greenhouse",
                    label = "In the herbarium with my spirit companion",
                    detail = "Brewing elixirs and deepening beast bonds.",
                    solarisScore = 0, lyceumScore = 0, verdantScore = 3
                )
            )
        ),
        AcademyQuizQuestion(
            id = "q_rival",
            prompt = "An arena rival mocks your stance before the bell rings. How do you answer?",
            teacherQuip = "Ooh, drama! Please say something dramatic enough to justify my salary.",
            options = listOf(
                AcademyQuizOption(
                    id = "rival_charge",
                    label = "Break their guard with a bold opening strike",
                    detail = "Dominate tempo from Turn 1.",
                    solarisScore = 3, lyceumScore = 0, verdantScore = 0
                ),
                AcademyQuizOption(
                    id = "rival_read",
                    label = "Guard calmly, charge SP, and counter-burst",
                    detail = "Win the mental chess match first.",
                    solarisScore = 1, lyceumScore = 3, verdantScore = 0
                ),
                AcademyQuizOption(
                    id = "rival_team",
                    label = "Coordinate a combo with my companion beast",
                    detail = "Outlast and overwhelm together.",
                    solarisScore = 0, lyceumScore = 1, verdantScore = 3
                )
            )
        ),
        AcademyQuizQuestion(
            id = "q_relic",
            prompt = "You uncover a glowing vial beside a monster chest. What do you do?",
            teacherQuip = "Important note: 'taste it' is NOT a legal answer since Cohort #1,202.",
            options = listOf(
                AcademyQuizOption(
                    id = "relic_weapon",
                    label = "Test if it tempers my blade's edge",
                    detail = "Always upgrade combat readiness.",
                    solarisScore = 3, lyceumScore = 1, verdantScore = 0
                ),
                AcademyQuizOption(
                    id = "relic_inscribe",
                    label = "Study its mana flow for rune inscription",
                    detail = "Extract its hidden arcane formula.",
                    solarisScore = 0, lyceumScore = 3, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "relic_brew",
                    label = "Analyze its herbs to craft safer elixirs",
                    detail = "Turn rare finds into lasting survival.",
                    solarisScore = 0, lyceumScore = 1, verdantScore = 3
                )
            )
        ),
        AcademyQuizQuestion(
            id = "q_legacy",
            prompt = "When you finally earn your Adventurer's Guild crest, what title fits you best?",
            teacherQuip = "Last one! Pick your future statue pose so the pigeons can prepare.",
            options = listOf(
                AcademyQuizOption(
                    id = "leg_champion",
                    label = "Undefeated Arena Champion",
                    detail = "Known across Oakhaven for unstoppable strikes.",
                    solarisScore = 3, lyceumScore = 0, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "leg_sage",
                    label = "Sovereign of the Sphere Grid",
                    detail = "Master of high-tier SSS evolutions and spells.",
                    solarisScore = 0, lyceumScore = 3, verdantScore = 1
                ),
                AcademyQuizOption(
                    id = "leg_warden",
                    label = "Keeper of Deep Sanctums & Beasts",
                    detail = "Guide who uncovers every hidden dungeon clue.",
                    solarisScore = 1, lyceumScore = 0, verdantScore = 3
                )
            )
        )
    )

    fun scoreQuiz(selectedOptionIds: Map<String, String>): AcademyHouse {
        var solaris = 0
        var lyceum = 0
        var verdant = 0
        quizQuestions.forEach { q ->
            val pickedId = selectedOptionIds[q.id]
            val opt = q.options.firstOrNull { it.id == pickedId } ?: return@forEach
            solaris += opt.solarisScore
            lyceum += opt.lyceumScore
            verdant += opt.verdantScore
        }
        return when {
            lyceum >= solaris && lyceum >= verdant && lyceum > 0 -> {
                if (solaris > verdant && solaris == lyceum) AcademyHouse.SOLARIS_VANGUARD
                else AcademyHouse.AETHER_LYCEUM
            }
            verdant >= solaris && verdant >= lyceum && verdant > 0 -> AcademyHouse.VERDANT_COLLEGIUM
            else -> AcademyHouse.SOLARIS_VANGUARD
        }
    }

    /**
     * Computes a tailored starter prize at Academy graduation based on how the player
     * actually developed during the 6 tutorial quests (strongest profession, class,
     * gear tiers, and beast companion progress).
     */
    fun computeGraduationPrize(
        hero: HeroProfile,
        creatures: List<AetherCreature> = emptyList()
    ): AcademyGraduationPrize {
        val profScores = mapOf(
            ProfessionType.BLACKSMITHING to hero.blacksmithXp,
            ProfessionType.ALCHEMY to hero.alchemyXp,
            ProfessionType.RUNE_INSCRIPTION to hero.runeXp,
            ProfessionType.BEAST_TAMING to hero.tamingXp
        )
        val topEntry = profScores.maxByOrNull { it.value }
        val topProf = if (topEntry != null && topEntry.value > 0L) topEntry.key else null
        val heroClass = runCatching { HeroClass.valueOf(hero.heroClass) }.getOrNull()
        val academy = selectedAcademy(hero)
        val maxBond = creatures.maxOfOrNull { it.bond } ?: 0L
        val canBoostWeapon = GameWorldCatalog.canDirectUpgradeGear(hero.weaponTier)
        val canBoostCharm = GameWorldCatalog.canDirectUpgradeGear(hero.charmTier)

        return when {
            topProf == ProfessionType.BEAST_TAMING || maxBond >= 45L || creatures.size >= 2 -> {
                AcademyGraduationPrize(
                    archetype = AcademyPrizeArchetype.TAMER_CHAOS_KIT,
                    title = "Tamer's Chaos Starter Kit",
                    reasonTag = "Because you bonded deeply with your Beasts",
                    teacherSpeech = "Look at you, whispering sweet nothings to feral glow-foxes! Take these Ability Spheres and gourmet jerky—go hatch a duplicate and test that 2x Same-Species Merge!",
                    gold = 95L,
                    ap = 25L,
                    abilitySpheres = 2L,
                    keySpheres = 1L,
                    tamingXp = 30L,
                    activeCreatureBondBoost = 15L,
                    activeCreatureLevelBoost = 1L
                )
            }
            topProf == ProfessionType.BLACKSMITHING -> {
                AcademyGraduationPrize(
                    archetype = AcademyPrizeArchetype.FORGE_SPARK,
                    title = "Forge-Spark Starter Crate",
                    reasonTag = "Because you favored Blacksmithing & steel",
                    teacherSpeech = "You swung that hammer like it owed you lunch money! Here's a real kick-start toward Common 10/10 and your first Equipment Quality Breakthrough Quest!",
                    gold = 100L,
                    ap = 20L,
                    powerSpheres = 3L,
                    keySpheres = 1L,
                    weaponTierBoost = if (canBoostWeapon) 1L else 0L
                )
            }
            topProf == ProfessionType.ALCHEMY -> {
                AcademyGraduationPrize(
                    archetype = AcademyPrizeArchetype.ALCHEMIST_SATCHEL,
                    title = "Alchemist's Oops-Proof Satchel",
                    reasonTag = "Because you leaned into Alchemy & survival",
                    teacherSpeech = "Smart! Nothing says 'living past Tuesday' like hoarding glowing juice! Take this emergency potion stash before you poke anything bigger than a breadbox.",
                    gold = 90L,
                    ap = 25L,
                    manaSpheres = 2L,
                    abilitySpheres = 1L,
                    keySpheres = 1L,
                    potions = 4L
                )
            }
            topProf == ProfessionType.RUNE_INSCRIPTION ||
                (topProf == null && academy == AcademyHouse.AETHER_LYCEUM) ||
                (topProf == null && heroClass?.primaryUsesMagic == true) -> {
                AcademyGraduationPrize(
                    archetype = AcademyPrizeArchetype.RUNE_CHEAT_SHEET,
                    title = "Rune-Weaver's Cheat Sheet",
                    reasonTag = "Because your build leans Arcane & Sphere Grid",
                    teacherSpeech = "I totally did NOT steal these Mana Spheres from Dean Selene's desk. Push your Sphere Grid further and break those Stage caps wide open!",
                    gold = 85L,
                    ap = 35L,
                    manaSpheres = 3L,
                    keySpheres = 1L,
                    charmTierBoost = if (canBoostCharm) 1L else 0L
                )
            }
            else -> {
                AcademyGraduationPrize(
                    archetype = AcademyPrizeArchetype.GLADIATOR_BUNDLE,
                    title = "Gladiator's \"Please Don't Die\" Bundle",
                    reasonTag = "Tailored for an all-round combatant",
                    teacherSpeech = "Balanced, reckless, and mildly shiny—my favorite kind of problem! Take extra Gold, Power Spheres, and Elixirs to stomp your first Guild quests!",
                    gold = 110L,
                    ap = 30L,
                    powerSpheres = 2L,
                    keySpheres = 1L,
                    potions = 2L
                )
            }
        }
    }

    fun selectedAcademy(hero: HeroProfile): AcademyHouse? {
        val id = hero.unlockedNodeIds
            .firstOrNull { it.startsWith(PREFIX_ACADEMY) }
            ?.removePrefix(PREFIX_ACADEMY)
        return AcademyHouse.fromId(id)
    }

    fun isGraduated(hero: HeroProfile): Boolean =
        hero.unlockedNodeIds.contains(TOKEN_GRADUATED)

    /**
     * Existing Guild members (legacy saves) automatically keep full Guild access.
     * New heroes must graduate from their chosen Academy first.
     */
    fun isGuildUnlocked(hero: HeroProfile): Boolean =
        isGraduated(hero) || GuildQuestCatalog.isGuildMember(hero)

    fun needsAcademySorting(hero: HeroProfile): Boolean =
        selectedAcademy(hero) == null && !GuildQuestCatalog.isGuildMember(hero)

    fun shouldShowAcademyTutorial(hero: HeroProfile): Boolean =
        selectedAcademy(hero) != null && !isGuildUnlocked(hero)

    const val PREFIX_PACE = "acad_p_"

    fun paceToken(step: AcademyTutorialStep, pace: AcademyPaceTier): String =
        "$PREFIX_PACE${step.id}_${pace.code}"

    fun classifyStepPace(step: AcademyTutorialStep, elapsedSec: Int): AcademyPaceTier = when {
        elapsedSec <= step.fastMaxSec -> AcademyPaceTier.BLITZ
        elapsedSec <= step.steadyMaxSec -> AcademyPaceTier.STEADY
        else -> AcademyPaceTier.SLOW
    }

    fun stepPacesFor(hero: HeroProfile): Map<AcademyTutorialStep, AcademyPaceTier> {
        val map = mutableMapOf<AcademyTutorialStep, AcademyPaceTier>()
        AcademyTutorialStep.entries.forEach { step ->
            val prefix = "$PREFIX_PACE${step.id}_"
            val match = hero.unlockedNodeIds.firstOrNull { it.startsWith(prefix) }
            val pace = AcademyPaceTier.fromCode(match?.removePrefix(prefix))
            if (pace != null) {
                map[step] = pace
            }
        }
        return map
    }

    fun overallGraduationSpeech(prize: AcademyGraduationPrize, pace: AcademyPaceTier?): String {
        val speedLine = when (pace) {
            AcademyPaceTier.BLITZ -> "You blazed through orientation so fast the carpet is still smoking! "
            AcademyPaceTier.STEADY -> "Clean, steady pace—zero panic, mildly impressive! "
            AcademyPaceTier.SLOW -> "Took your sweet glacial time, which honestly takes confidence! "
            null -> ""
        }
        return "$speedLine${prize.teacherSpeech}"
    }

    fun completedTutorialSteps(hero: HeroProfile): Set<AcademyTutorialStep> =
        AcademyTutorialStep.entries
            .filter { hero.unlockedNodeIds.contains(it.token) }
            .toSet()

    fun tutorialStatus(hero: HeroProfile): AcademyTutorialStatus = AcademyTutorialStatus(
        academy = selectedAcademy(hero),
        completedSteps = completedTutorialSteps(hero),
        stepPaces = stepPacesFor(hero),
        isGraduated = isGraduated(hero),
        isGuildUnlocked = isGuildUnlocked(hero)
    )

    fun buildEnrollTokens(existing: List<String>, academy: AcademyHouse): List<String> {
        val filtered = existing.filterNot { it.startsWith(PREFIX_ACADEMY) }
        return HeroProfileTokenGuard.mergeTokens(filtered, listOf(academy.token))
    }

    fun buildStepDoneTokens(
        existing: List<String>,
        step: AcademyTutorialStep,
        pace: AcademyPaceTier? = null
    ): List<String> {
        val cleaned = if (pace != null) {
            existing.filterNot { it.startsWith("$PREFIX_PACE${step.id}_") } + paceToken(step, pace)
        } else {
            existing
        }
        return HeroProfileTokenGuard.mergeTokens(cleaned, listOf(step.token))
    }

    fun buildGraduationTokens(existing: List<String>): List<String> {
        val allStepTokens = AcademyTutorialStep.entries.map { it.token }
        return HeroProfileTokenGuard.mergeTokens(existing, allStepTokens + TOKEN_GRADUATED)
    }

    fun computeBeastMerge(primary: AetherCreature, donor: AetherCreature): BeastMergePreview {
        val sameSpecies = primary.speciesId.equals(donor.speciesId, ignoreCase = true)
        val sameElement = primary.element.equals(donor.element, ignoreCase = true)
        val multiplier = when {
            sameSpecies -> 2.0f
            sameElement -> 1.5f
            else -> 1.0f
        }
        val synergyLabel = when {
            sameSpecies -> "2x Same-Species Resonance!"
            sameElement -> "1.5x Same-Element Harmony"
            else -> "1x Cross-Type Fusion"
        }
        val levelGain = ((donor.level.toInt().coerceAtLeast(1) + 1) / 2 * multiplier).toInt().coerceAtLeast(1)
        val atkGain = ((2 + (donor.baseAtk / 6L).toInt()) * multiplier).toInt().coerceAtLeast(2)
        val defGain = ((2 + (donor.baseDef / 6L).toInt()) * multiplier).toInt().coerceAtLeast(2)
        val spdGain = ((1 + (donor.baseSpd / 7L).toInt()) * multiplier).toInt().coerceAtLeast(1)
        val bondGain = when {
            sameSpecies -> 25L
            sameElement -> 18L
            else -> 12L
        }
        val newEpithet = if (sameSpecies && !primary.epithet.contains("[Resonant]")) {
            "${primary.epithet.take(48)} [Resonant]".take(58)
        } else {
            primary.epithet.take(58)
        }
        return BeastMergePreview(
            sameSpecies = sameSpecies,
            sameElement = sameElement,
            synergyLabel = synergyLabel,
            levelGain = levelGain,
            atkGain = atkGain,
            defGain = defGain,
            spdGain = spdGain,
            bondGain = bondGain,
            newLevel = primary.level + levelGain,
            newBond = (primary.bond + bondGain).coerceAtMost(100L),
            newAtk = primary.baseAtk + atkGain,
            newDef = primary.baseDef + defGain,
            newSpd = primary.baseSpd + spdGain,
            newEpithet = newEpithet,
            tamingXpGain = if (sameSpecies) 45L else if (sameElement) 32L else 22L
        )
    }
}

data class BeastMergePreview(
    val sameSpecies: Boolean,
    val sameElement: Boolean,
    val synergyLabel: String,
    val levelGain: Int,
    val atkGain: Int,
    val defGain: Int,
    val spdGain: Int,
    val bondGain: Long,
    val newLevel: Long,
    val newBond: Long,
    val newAtk: Long,
    val newDef: Long,
    val newSpd: Long,
    val newEpithet: String,
    val tamingXpGain: Long
)
