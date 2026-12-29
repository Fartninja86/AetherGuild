package com.example.model

import com.example.R

data class GuildVoiceProfile(
    val localeTag: String,
    val speechRate: Float,
    val pitch: Float,
    val prebuiltVoiceName: String = "Kore",
    val actingDirection: String = "Speak in character with natural expressive fantasy RPG timing."
)

enum class GuildCharacterId(val id: String) {
    EVELYN_MERCER("evelyn_mercer"),
    SERAPHINA_COLE("seraphina_cole"),
    LYRA_KESTREL("lyra_kestrel"),
    GARRUK_STONEHELM("garruk_stonehelm"),
    ROWAN_VANCE("rowan_vance");

    companion object {
        fun fromId(id: String?): GuildCharacterId? = entries.firstOrNull { it.id == id }
    }
}

enum class GuildSummonAction {
    ACK_AND_CLAIM,
    START_COMBAT_TEST,
    OPEN_PROFESSIONS,
    OPEN_ARENA,
    OPEN_DUNGEON
}

data class GuildCharacterProfile(
    val id: GuildCharacterId,
    val name: String,
    val shortName: String,
    val role: String,
    val title: String,
    val specialty: String,
    val portraitResId: Int,
    val accentHex: Long,
    val auraEnabled: Boolean = false,
    val bio: String,
    val personalityTags: List<String>,
    val rulesSummary: String,
    val voiceProfile: GuildVoiceProfile,
    val greetingLine: String
)

data class GuildSummonQuest(
    val id: String,
    val callerId: GuildCharacterId,
    val title: String,
    val urgencyLabel: String,
    val triggerReason: String,
    val spokenLine: String,
    val rewardGold: Long = 0L,
    val rewardAp: Long = 0L,
    val rewardSphereLabel: String = "",
    val rewardPowerSpheres: Long = 0L,
    val rewardManaSpheres: Long = 0L,
    val rewardAbilitySpheres: Long = 0L,
    val rewardKeySpheres: Long = 0L,
    val actionType: GuildSummonAction = GuildSummonAction.ACK_AND_CLAIM,
    val actionLabel: String = "Answer Summons & Claim"
)

data class GuildSpeechMessage(
    val speakerId: GuildCharacterId,
    val moodLabel: String,
    val text: String,
    val eventId: String
)

object GuildCastCatalog {
    const val PREFIX_SUMMON_DONE = "g_sum_"

    val characters: List<GuildCharacterProfile> = listOf(
        GuildCharacterProfile(
            id = GuildCharacterId.EVELYN_MERCER,
            name = "Evelyn Mercer",
            shortName = "Evelyn",
            role = "Head Guild Secretary",
            title = "Keeper of the Crest Ledger",
            specialty = "Registration Intake & Conduct Audits",
            portraitResId = R.drawable.img_guild_secretary_1798384340594,
            accentHex = 0xFF4CC4E8,
            bio = "Evelyn has processed eleven thousand Guild hopefuls and forgotten not a single ink blot. Her dry wit spares neither reckless prodigies nor dawdling freshmen, yet she fiercely protects every adventurer who earns her stamp.",
            personalityTags = listOf("Sharp-Tongued", "Caffeine-Fueled", "Impeccable Memory"),
            rulesSummary = "Reviews your Academy pace, evaluates initiation conduct, and issues front-desk summons when new records require verification.",
            voiceProfile = GuildVoiceProfile(
                localeTag = "en-GB",
                speechRate = 1.04f,
                pitch = 1.14f,
                prebuiltVoiceName = "Kore",
                actingDirection = "A crisp, sharp-tongued, slightly sleep-deprived fantasy Guild head secretary with dry British bureaucratic wit. Sound poised, unimpressed, and wickedly funny without shouting."
            ),
            greetingLine = "Welcome to Oakhaven Guild, applicant. Stand on the chalk line, do not bleed on my Mahogany desk, and if you hand me a crumpled form I will personally staple your cape to the notice board."
        ),
        GuildCharacterProfile(
            id = GuildCharacterId.SERAPHINA_COLE,
            name = "Seraphina Cole",
            shortName = "Seraphina",
            role = "Deputy Registrar & Clerk",
            title = "Auditor of Trials & Contracts",
            specialty = "Test Scoring, Ratios & Supply Audits",
            portraitResId = R.drawable.img_race_astrali_1797841013531,
            accentHex = 0xFFA28CFF,
            bio = "An Astrali prodigy who calculates quest efficiency faster than a pendulum ticks. Seraphina cross-checks every Supply Match, Dummy Combat rating, and contract ratio with unapologetic honesty.",
            personalityTags = listOf("Fastidious", "Spreadsheet Cryptid", "Numbers-Obsessed"),
            rulesSummary = "Grades every test score from F Low to SSS Peak, logs contract completion streaks, and flags unbalanced skill development.",
            voiceProfile = GuildVoiceProfile(
                localeTag = "en-US",
                speechRate = 1.09f,
                pitch = 1.24f,
                prebuiltVoiceName = "Zephyr",
                actingDirection = "A bright, fastidious, gleefully sarcastic Astrali registrar who treats everything like a fascinating spreadsheet experiment. Brisk, articulate, cheeky comedic timing."
            ),
            greetingLine = "Clipboard calibrated, abacus humming with mild malice. According to my projection, you have a seventy-two percent chance of impressing me and a hundred percent chance of getting graphed."
        ),
        GuildCharacterProfile(
            id = GuildCharacterId.LYRA_KESTREL,
            name = "Elder Lyra Kestrel",
            shortName = "Elder Lyra",
            role = "Chief Combat Trainer",
            title = "Sage of Breath & Blade",
            specialty = "Combat Form, Arena Tactics & Skill Caps",
            portraitResId = R.drawable.img_guild_trainer_1798384341878,
            accentHex = 0xFF5EE2A0,
            bio = "Once the quiet shadow behind Oakhaven's greatest duelists, Elder Lyra teaches patience over panic. She reads a fighter's habits in a single exchange and summons both struggling initiates and rising prodigies alike.",
            personalityTags = listOf("Wise", "Deadpan Menace", "Unforgiving Eye"),
            rulesSummary = "Tracks your Dummy Combat rating, arena victories, and active skills; summons you for corrective drills or advanced trials.",
            voiceProfile = GuildVoiceProfile(
                localeTag = "en-GB",
                speechRate = 0.94f,
                pitch = 1.00f,
                prebuiltVoiceName = "Aoede",
                actingDirection = "A calm, wise, silver-haired martial arts master with serene composure and terrifyingly deadpan humor. Smooth, deliberate, reassuring yet quietly intimidating."
            ),
            greetingLine = "Breathe in peace, exhale your bad footwork. I have broken seven knees while humming a lullaby, and today is a very calm morning."
        ),
        GuildCharacterProfile(
            id = GuildCharacterId.GARRUK_STONEHELM,
            name = "Master Garruk Stonehelm",
            shortName = "Master Garruk",
            role = "Master of Crafts Trainer",
            title = "Warden of Forge & Hearth",
            specialty = "Professions, Gear Quality & Beast Gear",
            portraitResId = R.drawable.img_race_dwarf_1797841012248,
            accentHex = 0xFFFF9A4C,
            bio = "Four centuries at the anvil have given Garruk soot in his braid and calm thunder in his chest. He believes half of heroism happens before combat begins—in steady hands, sharp steel, and well-fed beasts.",
            personalityTags = listOf("Stoic", "Soot-Crazed", "Traditionalist"),
            rulesSummary = "Monitors weapon and charm quality caps plus profession XP relative to your hero level, calling you when craft foundations fall behind or peak.",
            voiceProfile = GuildVoiceProfile(
                localeTag = "en-US",
                speechRate = 0.90f,
                pitch = 0.78f,
                prebuiltVoiceName = "Fenrir",
                actingDirection = "A gruff, warm-hearted, soot-crazed dwarven master blacksmith who has worked the anvil for four centuries. Booming, gravelly, jovial, and delightfully unhinged when roasting bad gear."
            ),
            greetingLine = "Show me your blade and sniff less smoke, kid. Last idiot who swung an unsharpened toothpick in my yard owes me a new eyebrow and three soup spoons."
        ),
        GuildCharacterProfile(
            id = GuildCharacterId.ROWAN_VANCE,
            name = "Grandmaster Rowan Vance",
            shortName = "Rowan Vance",
            role = "Guildmaster",
            title = "Sovereign of the Gilded Fang",
            specialty = "High Council Summons & Realm Standing",
            portraitResId = R.drawable.img_guild_master_1798384340916,
            accentHex = 0xFFE3B341,
            auraEnabled = true,
            bio = "No treaty in Oakhaven is signed without Rowan's seal, and no warlord has dared raise steel inside his hall in thirty years. He rarely raises his voice—because when he speaks, the lanterns dim and the Guild listens.",
            personalityTags = listOf("Commanding", "Bone-Dry Chaos", "Untouchable Aura"),
            rulesSummary = "Observes your combined quests, dungeon clears, combat appraisal, and beast bonds. Summons only adventurers who warrant the Guildmaster's personal writ.",
            voiceProfile = GuildVoiceProfile(
                localeTag = "en-GB",
                speechRate = 0.85f,
                pitch = 0.68f,
                prebuiltVoiceName = "Charon",
                actingDirection = "A legendary Guildmaster with an overwhelming, calm, sovereign aura that silences entire halls. Deep, resonant, unhurried voice delivering bone-dry terrifying humor with absolute dignity."
            ),
            greetingLine = "Stand straight, mortal. The last dragon lord who smirked during my tax briefing is now a tasteful marble paperweight in the west wing."
        )
    )

    fun profileFor(id: GuildCharacterId): GuildCharacterProfile =
        characters.first { it.id == id }

    fun summonDoneToken(summonId: String): String = "$PREFIX_SUMMON_DONE$summonId"

    fun isSummonClaimed(hero: HeroProfile, summonId: String): Boolean =
        hero.unlockedNodeIds.contains(summonDoneToken(summonId))

    fun buildSummonDoneTokens(existing: List<String>, summonId: String): List<String> =
        HeroProfileTokenGuard.mergeTokens(existing, listOf(summonDoneToken(summonId)))

    /**
     * Generates a wildly unhinged, in-character joke tailored to both the speaker's personality
     * and the adventurer's actual live circumstances (gold, test rating, gear caps, beasts, pace).
     */
    fun unhingedJoke(
        characterId: GuildCharacterId,
        hero: HeroProfile,
        creatures: List<AetherCreature> = emptyList(),
        variantSeed: Int = 0
    ): String {
        val status = AcademyCatalog.tutorialStatus(hero)
        val dummyRating = GuildQuestCatalog.recordedCombatRating(hero)
        val isMember = GuildQuestCatalog.isGuildMember(hero)
        val totalProfXp = hero.blacksmithXp + hero.alchemyXp + hero.runeXp + hero.tamingXp
        val weaponCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
        val charmCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)

        val candidates: List<String> = when (characterId) {
            GuildCharacterId.EVELYN_MERCER -> buildList {
                if (!isMember) {
                    add("Fun Guild policy: until I stamp your crest, you are legally classified as decorative furniture with a backpack. Do try not to get dusted before passing the dummy test.")
                }
                if (hero.gold < 40L) {
                    add("I looked at your treasury balance and my quill burst into tears. Honestly, even the notice board pigeons are chipping in bread crumbs for you.")
                } else if (hero.gold >= 300L) {
                    add("Look at ${hero.gold} gold rattling in your pocket. If you forget to pay filing fees I will hire three polite raccoons to audit your socks.")
                }
                if (status.overallPace == AcademyPaceTier.BLITZ) {
                    add("Professor Quibble claims you sprint-studied so fast the chairs caught whiplash. I keep a fire extinguisher under my chair exclusively for recruits like you.")
                } else if (status.overallPace == AcademyPaceTier.SLOW) {
                    add("They carved your Academy transcript on a glacier, didn't they? Next time I will mail your summons by enchanted snail so it matches your cruising speed.")
                }
                add("People ask why my desk stays spotless. Simple: every annoying warlord who dropped a crumb became Section Four of the lost-and-found binder.")
                add("I drank four cups of espresso to survive Monday morning intake. I can now hear your bad decisions echoing three hallways away.")
            }

            GuildCharacterId.SERAPHINA_COLE -> buildList {
                if (dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.S.ordinal) {
                    add("Your Stage ${dummyRating.stage.code} graph broke my ruler and sent my star-chart into an existential crisis. Please calm down before the moon tries to tax your biceps.")
                } else if (dummyRating != null && dummyRating.stage.ordinal <= MasteryStage.E.ordinal) {
                    add("I graphed your dummy fight as a pie chart. Ninety percent was dramatic cardio and ten percent was the dummy feeling mildly embarrassed for you.")
                }
                if (hero.arenaWins == 0L) {
                    add("Zero Arena wins means your win-loss ratio is currently a philosophical riddle. Mathematicians everywhere are lightly weeping into their chalk.")
                }
                if (hero.dungeonsCleared >= 2L) {
                    add("You cleared ${hero.dungeonsCleared} dungeons and returned with all your lungs. That beats last quarter's average by roughly half a goblin.")
                }
                add("Statistically speaking, sixty percent of adventurers claim they are totally fine while actively standing on a cursed rug. You look suspiciously confident today.")
                add("I invented a brand new decimal just to measure how hard my boss stares when someone misplaces a Supply Match crate.")
            }

            GuildCharacterId.LYRA_KESTREL -> buildList {
                if (dummyRating != null && dummyRating.stage.ordinal <= MasteryStage.D.ordinal) {
                    add("Inner peace teaches forgiveness. Fortunately for you, the Training Dummy is wood, so it cannot gossip about how often you swung at empty air.")
                } else if (dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.A.ordinal) {
                    add("Lovely form, ${hero.heroName}. Truly graceful. Almost made me forget the time I gently folded a bandit captain into an origami crane for interrupting my tea.")
                }
                if (hero.arenaWins >= 2L) {
                    add("With ${hero.arenaWins} Arena wins, rumor says the crowd loves you. Ignore them—crowds also cheer when a duck drops a radish on a knight.")
                }
                add("A master once asked me the sound of one hand clapping. I smacked his nose politely and asked if it sounded like his guard was too low.")
                add("Meditation clears the mind. A flying wooden sandal clears the ego. I keep both options warm beside my cushion.")
            }

            GuildCharacterId.GARRUK_STONEHELM -> buildList {
                if (weaponCap != null || charmCap != null) {
                    add("Your gear hit a quality cap and you are still polishing it like a nervous goblin. That is like putting fancy frosting on a brick and asking the oven to clap!")
                }
                if (totalProfXp < hero.level * 25L) {
                    add("Lv.${hero.level} hero with baby-soft craft hands! I have seen marshmallow elves with more callus than you, and I do NOT hand out compliments to marshmallows!")
                }
                if (creatures.any { it.bond >= 40L }) {
                    add("Your beast actually listens to you! Last apprentice tried feeding my forge-hound a jalapeño ingot. We still hear whistling when the dog sneezes.")
                }
                add("Dwarven safety rule number one: if the anvil starts humming a polka tune, step back two paces and blame the nearest wizard.")
                add("Why did I melt down the duke's golden sword? Because it swung like wet celery and looked fantastic as six soup ladles!")
            }

            GuildCharacterId.ROWAN_VANCE -> buildList {
                if (isMember && GuildQuestCatalog.completedQuestCount(hero) >= 2) {
                    add("The shadows bow when I clear my throat, yet somehow the Guild kitchen still forgets extra pickles on my sandwich. This is how ancient empires actually fall.")
                }
                if (dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.S.ordinal) {
                    add("They whisper that an aura of kings surrounds you now. Delightful. That means you can take out the Guild recycling while the demons tremble.")
                }
                if (!isMember) {
                    add("You dare approach my throne before earning your crest? Bold. I respect boldness almost as much as I respect not vaporizing new applicants before lunch.")
                }
                add("A pirate king once swore he would never kneel to me. True to his word, he now hovers three inches above the courtyard floor apologizing to a shrub.")
                add("People ask how I keep the realm terrified without raising my voice. Easy—I smile politely and whisper their exact dungeon browser history.")
            }
        }
        val index = (if (variantSeed < 0) -variantSeed else variantSeed) % candidates.size
        return candidates[index]
    }

    /**
     * Generates a sharply opinionated intake / test-day remark for registration and trials.
     * Primarily tailored for Evelyn & Seraphina, with grounded wisdom for trainers & Guildmaster.
     */
    fun opinionatedRegistrationLine(
        characterId: GuildCharacterId,
        hero: HeroProfile,
        creatures: List<AetherCreature> = emptyList()
    ): String {
        val status = AcademyCatalog.tutorialStatus(hero)
        val pace = status.overallPace
        val isMember = GuildQuestCatalog.isGuildMember(hero)
        val supplyDone = GuildQuestCatalog.isBeginnerSupplyDone(hero)
        val dummyRating = GuildQuestCatalog.recordedCombatRating(hero)
        val dummyRank = dummyRating?.rank ?: 0
        val completed = GuildQuestCatalog.completedQuestCount(hero)

        return when (characterId) {
            GuildCharacterId.EVELYN_MERCER -> when {
                !isMember && !supplyDone -> when (pace) {
                    AcademyPaceTier.BLITZ ->
                        "Professor Quibble actually stamped your file in record time. Either you are brilliant or you set the orientation wing on fire. Start the Supply Match before I call security."
                    AcademyPaceTier.SLOW ->
                        "Ah, ${hero.heroName}. You arrived at last—the hourglass nearly retired waiting for your Academy papers. No more stalling. Sign the initiation sheet and sort the supplies."
                    else ->
                        "Acceptable Academy transcripts, ${hero.heroName}. Refreshing, really—most freshmen arrive smelling faintly of panic. Take Part One, match the supplies, then face the Training Dummy."
                }
                !isMember && supplyDone ->
                    "Supply Match logged and surprisingly tidy. Do not celebrate yet—paperwork never stopped a dungeon blade. Step into the yard and let our Training Dummy grade your nerve."
                dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.S.ordinal ->
                    "Stage ${dummyRating.stage.code} ${dummyRating.subLevel.label} on the Guild yard appraisal? Hm. I owe Seraphina two silver crowns. Welcome to the Guild properly, prodigy—try not to let it swell your helmet."
                dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.A.ordinal ->
                    "Clean work on every test, ${hero.heroName}. Stage ${dummyRating.stage.code} ${dummyRating.subLevel.label} puts you well above the usual bruised rookies I stamp every morning. Keep that discipline."
                dummyRating != null && dummyRating.stage.ordinal <= MasteryStage.E.ordinal ->
                    "Well. You survived the dummy with Stage ${dummyRating.stage.code} ${dummyRating.subLevel.label}. I have stamped worse—barely—and at least you still hold your weapon upright. Re-test once you train harder."
                completed >= 2 ->
                    "$completed Guild contracts stamped without a single complaint filed against you. That alone earns you fresh ink and my respect."
                else ->
                    "Registered with a ${dummyRating?.fullLabel ?: "pending"} evaluation. Solid starting stamp, ${hero.heroName}. Now clear contracts and prove that ink was well spent."
            }

            GuildCharacterId.SERAPHINA_COLE -> when {
                !supplyDone ->
                    "Baseline audit: Academy pace ${pace?.badgeLabel ?: "UNLOGGED"}, zero Guild trials recorded. Complete the Supply Match cleanly so I can actually calculate a respectable ratio."
                !isMember ->
                    "Part One cleared—data point logged. Still missing the most critical metric: your live combat rating against the Ironbound Training Dummy. Do not keep my columns empty."
                dummyRank >= StageRatingCatalog.fromStage(MasteryStage.S, MasterySubLevel.LOW).rank ->
                    "Statistical anomaly confirmed! ${dummyRating?.fullLabel} places you in the top tier of incoming recruits. Keep scaling your unlocked nodes—I expect SS next audit."
                dummyRank >= StageRatingCatalog.fromStage(MasteryStage.B, MasterySubLevel.LOW).rank ->
                    "Satisfactory spread across both tests. ${dummyRating?.fullLabel} with $completed quest(s) closed yields a balanced efficiency curve. Keep those ratios climbing."
                dummyRank > 0 ->
                    "Honest ledger check: ${dummyRating?.fullLabel} leaves generous room for upward correction. Upgrade your gear, awaken one more skill node, and come back to beat your numbers."
                else ->
                    "Supply audit looks sharp, though I still need a fresh Dummy Combat score to finalize your percentile."
            }

            GuildCharacterId.LYRA_KESTREL -> when {
                dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.S.ordinal ->
                    "Rare calm under pressure. Your ${dummyRating.fullLabel} mark was not luck—your footwork answered before doubt arrived. Do not grow careless."
                hero.arenaWins >= 2L ->
                    "Arena whispers carry farther than bragging. ${hero.arenaWins} victories already show sharpening instincts. Remember: every opponent exposes a flaw you hid from yourself."
                dummyRating != null && dummyRating.stage.ordinal <= MasteryStage.D.ordinal ->
                    "Your spirit is willing, yet your guard opens wide when tired. Spar the Guild Dummy again after studying your class skill caps. Patience wins longer fights."
                else ->
                    "A fighter's true rating hides inside the second round, not the first flourish. Train steadily, respect the dodge window, and I will test you again."
            }

            GuildCharacterId.GARRUK_STONEHELM -> {
                val totalProfXp = hero.blacksmithXp + hero.alchemyXp + hero.runeXp + hero.tamingXp
                val weaponAtCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier) != null
                val charmAtCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier) != null
                when {
                    weaponAtCap || charmAtCap ->
                        "Hear that ringing in your gear, ${hero.heroName}? You have hit a quality ceiling! A stubborn smith ignores the cap—a smart one clears the Breakthrough Trial right away."
                    totalProfXp < hero.level * 25L ->
                        "Your hero level outran your craft hands, kid. Spend an hour at the forge, cauldron, or rune table before a cheap edge costs you a dungeon."
                    creatures.any { it.bond >= 40L } ->
                        "A well-bonded beast and honest steel—that is the mark of someone who prepares instead of gambling. Proud to call you one of Oakhaven's own."
                    else ->
                        "Good bones in your kit, steady room to grow. Keep feeding your professions; every tier of steel feels heavier until the day it saves your life."
                }
            }

            GuildCharacterId.ROWAN_VANCE -> when {
                !isMember ->
                    "Step closer, recruit. The hall remembers those who treat their first trial like a joke. Clear Evelyn's desk and defeat my yard construct—then we speak as Guild."
                dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.S.ordinal ->
                    "Quiet yourself, hall. ${hero.heroName} earned ${dummyRating.fullLabel}. Power of that caliber attracts eyes beyond Oakhaven—walk lightly, and never bow to small threats."
                hero.dungeonsCleared >= 2L || completed >= 3 ->
                    "Three shadows test an adventurer: steel, greed, and pride. You have handled all three so far without flinching. Keep your name clean, and the Guild stands behind your back."
                else ->
                    "You carry the Gilded Crest now. That means every road watches how you walk. Earn stronger ratings, protect the weak, and summon my attention only when you mean it."
            }
        }
    }

    /**
     * Evaluates dynamic standing/performance commentary shown inside a character's profile dialog.
     */
    fun performanceLine(
        characterId: GuildCharacterId,
        hero: HeroProfile,
        creatures: List<AetherCreature>
    ): String {
        val completed = GuildQuestCatalog.completedQuestCount(hero)
        val totalProfXp = hero.blacksmithXp + hero.alchemyXp + hero.runeXp + hero.tamingXp
        val maxBond = creatures.maxOfOrNull { it.bond } ?: 0L
        val dummyRating = GuildQuestCatalog.recordedCombatRating(hero)

        return when (characterId) {
            GuildCharacterId.EVELYN_MERCER ->
                "Ledger snapshot: $completed quest(s) closed, Lv.${hero.level}, ${hero.gold}G in pouch. " +
                    opinionatedRegistrationLine(characterId, hero, creatures)

            GuildCharacterId.SERAPHINA_COLE ->
                "Metrics: Dummy ${dummyRating?.shortLabel ?: "Unrated"} • Arena ${hero.arenaRating} (${hero.arenaWins}W) • Dungeons ${hero.dungeonsCleared}. " +
                    opinionatedRegistrationLine(characterId, hero, creatures)

            GuildCharacterId.LYRA_KESTREL ->
                "Combat dossier: ${hero.unlockedNodeIds.size} grid marks, ${hero.arenaWins} Arena win(s). " +
                    opinionatedRegistrationLine(characterId, hero, creatures)

            GuildCharacterId.GARRUK_STONEHELM ->
                "Forge tally: Weapon Tier ${hero.weaponTier} • Charm Tier ${hero.charmTier} • Craft XP $totalProfXp • Top Beast Bond $maxBond. " +
                    opinionatedRegistrationLine(characterId, hero, creatures)

            GuildCharacterId.ROWAN_VANCE ->
                "Council decree: ${if (GuildQuestCatalog.isGuildMember(hero)) "Sworn Crest Holder" else "Unproven Applicant"} • $completed contract(s) • ${hero.dungeonsCleared} dungeon clear(s). " +
                    opinionatedRegistrationLine(characterId, hero, creatures)
        }
    }

    /**
     * Returns triggered rule-based Guild Summons quests requiring the player's attention.
     * Once answered/claimed, their `g_sum_<id>` token prevents repeating.
     */
    fun evaluateGuildSummons(
        hero: HeroProfile,
        creatures: List<AetherCreature>
    ): List<GuildSummonQuest> {
        val summons = mutableListOf<GuildSummonQuest>()
        val status = AcademyCatalog.tutorialStatus(hero)
        val isMember = GuildQuestCatalog.isGuildMember(hero)
        val supplyDone = GuildQuestCatalog.isBeginnerSupplyDone(hero)
        val dummyRating = GuildQuestCatalog.recordedCombatRating(hero)
        val completed = GuildQuestCatalog.completedQuestCount(hero)
        val totalProfXp = hero.blacksmithXp + hero.alchemyXp + hero.runeXp + hero.tamingXp
        val weaponCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.WEAPON, hero.weaponTier)
        val charmCap = GameWorldCatalog.breakthroughQuestFor(EquipmentSlot.CHARM, hero.charmTier)

        // 1. Head Secretary Evelyn Mercer — Intake Registration Audit (unregistered arrivals)
        if (!isMember && !isSummonClaimed(hero, "evelyn_intake")) {
            val paceText = when (status.overallPace) {
                AcademyPaceTier.BLITZ -> "suspiciously fast Academy pace"
                AcademyPaceTier.SLOW -> "leisurely Academy arrival"
                else -> "fresh Academy graduation papers"
            }
            summons.add(
                GuildSummonQuest(
                    id = "evelyn_intake",
                    callerId = GuildCharacterId.EVELYN_MERCER,
                    title = "Secretary's Desk: Registration Check-In",
                    urgencyLabel = "REQUIRED INTAKE",
                    triggerReason = "Triggered by your $paceText before your Guild Crest is stamped.",
                    spokenLine = opinionatedRegistrationLine(GuildCharacterId.EVELYN_MERCER, hero, creatures),
                    rewardGold = 25L,
                    rewardAp = 10L,
                    actionType = GuildSummonAction.ACK_AND_CLAIM,
                    actionLabel = "Sign Ledger (+25G, +10 AP)"
                )
            )
        }

        // 2. Deputy Registrar Seraphina Cole — Test & Rating Audit (after Supply Match or Combat Test)
        if ((supplyDone || dummyRating != null) && !isSummonClaimed(hero, "seraphina_audit")) {
            summons.add(
                GuildSummonQuest(
                    id = "seraphina_audit",
                    callerId = GuildCharacterId.SERAPHINA_COLE,
                    title = "Registrar's Audit: Score Sheet Review",
                    urgencyLabel = "TEST REVIEW",
                    triggerReason = "Triggered after finishing a Guild Initiation test (${dummyRating?.fullLabel ?: "Supply Match Cleared"}).",
                    spokenLine = opinionatedRegistrationLine(GuildCharacterId.SERAPHINA_COLE, hero, creatures),
                    rewardGold = 30L,
                    rewardAp = 12L,
                    rewardAbilitySpheres = 1L,
                    rewardSphereLabel = "+1 Ability Sphere",
                    actionType = GuildSummonAction.ACK_AND_CLAIM,
                    actionLabel = "Accept Audit (+30G, +1 Ability Sphere)"
                )
            )
        }

        // 3. Chief Combat Trainer Elder Lyra Kestrel — Combat Form Summons (Member + rating/arena rule)
        if (isMember && !isSummonClaimed(hero, "lyra_combat_summons")) {
            val isHighPerformer = (dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.B.ordinal) || hero.arenaWins >= 1L
            summons.add(
                GuildSummonQuest(
                    id = "lyra_combat_summons",
                    callerId = GuildCharacterId.LYRA_KESTREL,
                    title = if (isHighPerformer) "Elder Lyra: Vanguard Mastery Summons" else "Elder Lyra: Stance Discipline Drill",
                    urgencyLabel = if (isHighPerformer) "TRAINER HONORS" else "COACHING SUMMONS",
                    triggerReason = if (isHighPerformer) {
                        "Your ${dummyRating?.fullLabel ?: "Arena victory"} caught Elder Lyra's attention."
                    } else {
                        "Your current appraisal (${dummyRating?.fullLabel ?: "Early Form"}) warrants a focused combat clinic."
                    },
                    spokenLine = if (isHighPerformer) {
                        "Your blade moved cleanly in the yard, ${hero.heroName}. I do not summon many rookies—take this token and test your poise against stronger foes."
                    } else {
                        "Sit with me a moment, ${hero.heroName}. A low test mark is not shame; staying careless is. Spar the Guild Dummy again once your guard steadies."
                    },
                    rewardGold = if (isHighPerformer) 45L else 30L,
                    rewardAp = if (isHighPerformer) 20L else 15L,
                    rewardPowerSpheres = 1L,
                    rewardSphereLabel = "+1 Power Sphere",
                    actionType = if (isHighPerformer) GuildSummonAction.ACK_AND_CLAIM else GuildSummonAction.START_COMBAT_TEST,
                    actionLabel = if (isHighPerformer) "Receive Lyra's Writ (+45G, +1 Power)" else "Accept Drill & Spar Dummy"
                )
            )
        }

        // 4. Master Garruk Stonehelm — Forge & Profession Summons
        val craftLagging = isMember && (hero.level >= 2L && totalProfXp < hero.level * 25L)
        val hasQualityCap = weaponCap != null || charmCap != null
        if ((hasQualityCap || craftLagging) && !isSummonClaimed(hero, "garruk_forge_call")) {
            summons.add(
                GuildSummonQuest(
                    id = "garruk_forge_call",
                    callerId = GuildCharacterId.GARRUK_STONEHELM,
                    title = if (hasQualityCap) "Master Garruk: Quality Cap Warning" else "Master Garruk: Forge Check-In",
                    urgencyLabel = if (hasQualityCap) "GEAR BREAKTHROUGH" else "CRAFT SUMMONS",
                    triggerReason = if (hasQualityCap) {
                        "Your ${(weaponCap ?: charmCap)?.slot?.label ?: "gear"} reached its current quality ceiling."
                    } else {
                        "Your hero level (Lv.${hero.level}) is pulling ahead of your craft XP ($totalProfXp)."
                    },
                    spokenLine = opinionatedRegistrationLine(GuildCharacterId.GARRUK_STONEHELM, hero, creatures),
                    rewardGold = 35L,
                    rewardAp = 14L,
                    rewardManaSpheres = 1L,
                    rewardSphereLabel = "+1 Mana Sphere",
                    actionType = GuildSummonAction.ACK_AND_CLAIM,
                    actionLabel = "Answer Garruk (+35G, +1 Mana Sphere)"
                )
            )
        }

        // 5. Grandmaster Rowan Vance — Sovereign Audience Summons
        val earnedAudience = isMember && (
            completed >= 2 ||
                hero.dungeonsCleared >= 1L ||
                (dummyRating != null && dummyRating.stage.ordinal >= MasteryStage.A.ordinal)
            )
        if (earnedAudience && !isSummonClaimed(hero, "rowan_sovereign_audience")) {
            summons.add(
                GuildSummonQuest(
                    id = "rowan_sovereign_audience",
                    callerId = GuildCharacterId.ROWAN_VANCE,
                    title = "Guildmaster's Sovereign Audience",
                    urgencyLabel = "HIGH COUNCIL SUMMONS",
                    triggerReason = "Triggered by standout Guild standing ($completed quests • ${hero.dungeonsCleared} dungeon clear(s) • ${dummyRating?.shortLabel ?: "Member"}).",
                    spokenLine = "You have been noticed, ${hero.heroName}. Not by rumor, but by result. Step forward and accept my Sovereign Writ—few earn a direct summons this early, and fewer keep it.",
                    rewardGold = 80L,
                    rewardAp = 35L,
                    rewardKeySpheres = 1L,
                    rewardPowerSpheres = 1L,
                    rewardSphereLabel = "+1 Key & +1 Power Sphere",
                    actionType = GuildSummonAction.ACK_AND_CLAIM,
                    actionLabel = "Accept Sovereign Writ (+80G, +2 Spheres)"
                )
            )
        }

        return summons
    }
}
