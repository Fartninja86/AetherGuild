package com.example.model

import com.example.R

enum class LoadingTransitionContext {
    ACADEMY_TO_GUILD,
    OPENING_GUILD
}

data class LoadingQuip(
    val id: String,
    val speakerName: String,
    val speakerRole: String,
    val portraitResId: Int,
    val accentHex: Long,
    val auraEnabled: Boolean = false,
    val guildCharacterId: GuildCharacterId? = null,
    val line: String,
    val context: LoadingTransitionContext
)

data class GameplayLoadingTip(
    val id: String,
    val category: String,
    val tip: String
)

data class LoadingScreenSlide(
    val quip: LoadingQuip,
    val tip: GameplayLoadingTip
)

object LoadingTipsCatalog {

    val quips: List<LoadingQuip> = listOf(
        // Academy -> Guild graduation transition
        LoadingQuip(
            id = "lq_quibble_freedom",
            speakerName = AcademyTeacher.NAME,
            speakerRole = "Grand Proctor • Barely Certified",
            portraitResId = AcademyTeacher.PORTRAIT_RES,
            accentHex = 0xFFE3B341,
            line = "Packing your lunch, your stolen chalk, and seven titanium locks! Tell Evelyn at the Guild I am TOTALLY mentally stable and definitely not hiding under my desk!",
            context = LoadingTransitionContext.ACADEMY_TO_GUILD
        ),
        LoadingQuip(
            id = "lq_evelyn_warning",
            speakerName = "Evelyn Mercer",
            speakerRole = "Head Guild Secretary",
            portraitResId = R.drawable.img_guild_secretary_1798384340594,
            accentHex = 0xFF4CC4E8,
            guildCharacterId = GuildCharacterId.EVELYN_MERCER,
            line = "Fresh Academy graduate inbound. Preparing the red stamp, extra espresso, and the 'No Setting The Notice Board On Fire' waiver.",
            context = LoadingTransitionContext.ACADEMY_TO_GUILD
        ),
        LoadingQuip(
            id = "lq_rowan_door",
            speakerName = "Grandmaster Rowan Vance",
            speakerRole = "Guildmaster • Sovereign Aura",
            portraitResId = R.drawable.img_guild_master_1798384340916,
            accentHex = 0xFFE3B341,
            auraEnabled = true,
            guildCharacterId = GuildCharacterId.ROWAN_VANCE,
            line = "Opening the Guild gates. Wipe your boots, silence your inner panic, and remember—my lanterns dim automatically when someone tells a bad excuse.",
            context = LoadingTransitionContext.ACADEMY_TO_GUILD
        ),
        LoadingQuip(
            id = "lq_seraphina_calc",
            speakerName = "Seraphina Cole",
            speakerRole = "Deputy Registrar & Clerk",
            portraitResId = R.drawable.img_race_astrali_1797841013531,
            accentHex = 0xFFA28CFF,
            guildCharacterId = GuildCharacterId.SERAPHINA_COLE,
            line = "Importing your Academy mistakes into my spreadsheet! Relax—only the funny ones are highlighted in neon purple.",
            context = LoadingTransitionContext.ACADEMY_TO_GUILD
        ),
        // Opening Guild Hall inside Town
        LoadingQuip(
            id = "lq_evelyn_desk",
            speakerName = "Evelyn Mercer",
            speakerRole = "Head Guild Secretary",
            portraitResId = R.drawable.img_guild_secretary_1798384340594,
            accentHex = 0xFF4CC4E8,
            guildCharacterId = GuildCharacterId.EVELYN_MERCER,
            line = "Dusting off the Guild ledger! If you drop a crumb on my desk I will assign you forty crates of turnip sorting.",
            context = LoadingTransitionContext.OPENING_GUILD
        ),
        LoadingQuip(
            id = "lq_lyra_sandal",
            speakerName = "Elder Lyra Kestrel",
            speakerRole = "Chief Combat Trainer",
            portraitResId = R.drawable.img_guild_trainer_1798384341878,
            accentHex = 0xFF5EE2A0,
            guildCharacterId = GuildCharacterId.LYRA_KESTREL,
            line = "Warming up the Training Dummy and adjusting my meditation sandal. Breathe softly—panic makes you a noisier target.",
            context = LoadingTransitionContext.OPENING_GUILD
        ),
        LoadingQuip(
            id = "lq_garruk_anvil",
            speakerName = "Master Garruk Stonehelm",
            speakerRole = "Master of Crafts Trainer",
            portraitResId = R.drawable.img_race_dwarf_1797841012248,
            accentHex = 0xFFFF9A4C,
            guildCharacterId = GuildCharacterId.GARRUK_STONEHELM,
            line = "Hiding the fancy swords before you trip over 'em! Remember kid: if the anvil starts humming polka, run left!",
            context = LoadingTransitionContext.OPENING_GUILD
        ),
        LoadingQuip(
            id = "lq_rowan_pickles",
            speakerName = "Grandmaster Rowan Vance",
            speakerRole = "Guildmaster • Sovereign Aura",
            portraitResId = R.drawable.img_guild_master_1798384340916,
            accentHex = 0xFFE3B341,
            auraEnabled = true,
            guildCharacterId = GuildCharacterId.ROWAN_VANCE,
            line = "Summoning the Guild Council. The warlords trembled when I cleared my throat—mostly because the kitchen forgot my pickles again.",
            context = LoadingTransitionContext.OPENING_GUILD
        )
    )

    val tips: List<GameplayLoadingTip> = listOf(
        GameplayLoadingTip(
            id = "tip_stage_caps",
            category = "SKILL STAGES",
            tip = "Every skill climbs from F to SSS with Low, Mid, Late, and Peak steps. Starter skills cap earlier—unlock higher Sphere Grid tiers for SSS ceilings!"
        ),
        GameplayLoadingTip(
            id = "tip_dummy_retest",
            category = "GUILD TRIALS",
            tip = "You can re-spar the Guild Training Dummy anytime to raise your official Skill Platform rating and impress (or horrify) Evelyn and Grandmaster Rowan."
        ),
        GameplayLoadingTip(
            id = "tip_beast_merge",
            category = "BEAST SANCTUARY",
            tip = "Merging two beasts of the exact same species grants 2x Resonant stats, bigger Bond gains, and extra Taming XP!"
        ),
        GameplayLoadingTip(
            id = "tip_watch_master",
            category = "PROFESSIONS",
            tip = "Short on Gold? Watch Master mini-games are completely FREE and grant real profession XP toward gear upgrades and Master Schools."
        ),
        GameplayLoadingTip(
            id = "tip_quality_caps",
            category = "EQUIPMENT",
            tip = "When a weapon or charm hits Tier 10/10 inside a quality band, clear its triggered Breakthrough Quest in Town or the Guild Hall to ascend it!"
        ),
        GameplayLoadingTip(
            id = "tip_dodge_ring",
            category = "COMBAT",
            tip = "Watch for the red telegraph ring during Action Combat—dodge laterally right before the strike lands, then answer with a Class Skill or Beast Assist."
        ),
        GameplayLoadingTip(
            id = "tip_lite_mode",
            category = "PERFORMANCE",
            tip = "Playing on an older phone? Auto Lite mode disables pulsing animations and trims heavy visuals automatically, and you can toggle it anytime from the top HUD."
        ),
        GameplayLoadingTip(
            id = "tip_guild_summons",
            category = "GUILD SUMMONS",
            tip = "Check the Guild Summons banner in Town whenever your rating, quests, gear, or dungeons hit milestones—answering summons rewards Gold, AP, and Spheres."
        ),
        GameplayLoadingTip(
            id = "tip_jokes",
            category = "CHARACTERS",
            tip = "Tap any Guild officer's portrait or the Joke button on Professor Quibble to hear unhinged, voice-acted lines reacting to your current stats and gear."
        )
    )

    fun slideFor(
        context: LoadingTransitionContext,
        seed: Int
    ): LoadingScreenSlide {
        val pool = quips.filter { it.context == context }.ifEmpty { quips }
        val safeSeed = if (seed < 0) -seed else seed
        return LoadingScreenSlide(
            quip = pool[safeSeed % pool.size],
            tip = tips[safeSeed % tips.size]
        )
    }

    fun nextSlide(
        context: LoadingTransitionContext,
        currentQuipId: String?,
        step: Int
    ): LoadingScreenSlide {
        val pool = quips.filter { it.context == context }.ifEmpty { quips }
        val startIndex = pool.indexOfFirst { it.id == currentQuipId }.let { if (it < 0) 0 else it }
        val nextQuip = pool[(startIndex + step.coerceAtLeast(1)) % pool.size]
        val nextTip = tips[(startIndex + step.coerceAtLeast(1)) % tips.size]
        return LoadingScreenSlide(quip = nextQuip, tip = nextTip)
    }
}
