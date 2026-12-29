package com.example.model

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONObject

/**
 * World-sourced crafting materials gathered directly from Oakhaven's living ecosystem
 * (mines, herbal gardens, starlight pools, wind-swept trees, forge embers, and moss shrines).
 */
enum class WorldMaterial(
    val id: String,
    val displayName: String,
    val shortName: String,
    val originLabel: String,
    val colorHex: Long
) {
    IRONBARK_ORE("ironbark_ore", "Ironbark Ore", "Ore", "Quarry Ridge", 0xFFB0BEC5),
    DEW_PETAL("dew_petal", "Dew-Petal Herb", "Herb", "Apothecary Garden", 0xFF5EE2A0),
    SUN_SHARD("sun_shard", "Sun-Shard Crystal", "Shard", "Plaza Obelisk", 0xFFE3B341),
    GALE_FEATHER("gale_feather", "Gale Feather", "Feather", "Windmill Roost", 0xFF4CC4E8),
    EMBER_COAL("ember_coal", "Ember Coal", "Coal", "Foundry Pit", 0xFFFF7043),
    STARLIGHT_MOSS("starlight_moss", "Starlight Moss", "Moss", "Sanctuary Brook", 0xFFA28CFF);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromId(id: String): WorldMaterial? = entries.firstOrNull { it.id == id }
    }
}

enum class WorldWeather(
    val displayName: String,
    val bonusMaterial: WorldMaterial,
    val ecosystemNote: String,
    val tintHex: Long,
    val particleCount: Int
) {
    SUNLIT_CLEAR(
        displayName = "Sunlit Clear",
        bonusMaterial = WorldMaterial.SUN_SHARD,
        ecosystemNote = "Merchants open briskly • +1 bonus Sun-Shard when harvesting!",
        tintHex = 0x33FFD54F,
        particleCount = 0
    ),
    BREEZY_MARKET(
        displayName = "Breezy Market",
        bonusMaterial = WorldMaterial.GALE_FEATHER,
        ecosystemNote = "Roamers gather around the Fountain • +1 bonus Gale Feather!",
        tintHex = 0x224CC4E8,
        particleCount = 12
    ),
    AMBER_DUSK(
        displayName = "Amber Dusk",
        bonusMaterial = WorldMaterial.EMBER_COAL,
        ecosystemNote = "Smithy embers roar bright • +1 bonus Ember Coal!",
        tintHex = 0x30FF7043,
        particleCount = 10
    ),
    ARCANE_DRIZZLE(
        displayName = "Arcane Drizzle",
        bonusMaterial = WorldMaterial.DEW_PETAL,
        ecosystemNote = "Gardens bloom faster • +1 bonus Dew-Petal Herb!",
        tintHex = 0x2A5EE2A0,
        particleCount = 18
    ),
    STARLIGHT_MIST(
        displayName = "Starlight Mist",
        bonusMaterial = WorldMaterial.STARLIGHT_MOSS,
        ecosystemNote = "Rare astral glow near the Sanctuary • +1 bonus Starlight Moss!",
        tintHex = 0x30A28CFF,
        particleCount = 16
    );

    val tint: Color get() = Color(tintHex)

    companion object {
        fun forPhaseAndTick(phase: TownDayPhase, cycleTick: Int): WorldWeather = when (phase) {
            TownDayPhase.MORNING -> if (cycleTick % 2 == 0) SUNLIT_CLEAR else BREEZY_MARKET
            TownDayPhase.AFTERNOON -> if (cycleTick % 2 == 0) BREEZY_MARKET else ARCANE_DRIZZLE
            TownDayPhase.EVENING -> if (cycleTick % 2 == 0) AMBER_DUSK else ARCANE_DRIZZLE
            TownDayPhase.NIGHT -> if (cycleTick % 2 == 0) STARLIGHT_MIST else AMBER_DUSK
        }
    }
}

data class TownMapLandmark(
    val id: String,
    val label: String,
    val xFrac: Float,
    val yFrac: Float,
    val widthFrac: Float,
    val heightFrac: Float,
    val roofColorHex: Long
)

data class TownGatherNode(
    val id: String,
    val material: WorldMaterial,
    val xFrac: Float,
    val yFrac: Float,
    val baseYield: Int,
    val regrowSeconds: Int
)

data class TownNpcProfile(
    val id: String,
    val name: String,
    val shortName: String,
    val role: String,
    val isRoamingAdventurer: Boolean,
    val linkedVillagerId: String?,
    val accentHex: Long,
    val prebuiltVoiceName: String,
    val actingDirection: String,
    val bio: String,
    val personalityTags: List<String>,
    val greetingLine: String,
    val unhingedJoke: String,
    val homeX: Float,
    val homeY: Float,
    val patrolRadiusX: Float,
    val patrolRadiusY: Float,
    val phaseActivities: Map<TownDayPhase, String>
) {
    val accent: Color get() = Color(accentHex)
    fun activityFor(phase: TownDayPhase): String =
        phaseActivities[phase] ?: "Wandering Oakhaven Plaza"
}

enum class WorldCraftRewardType {
    GOLD,
    ELIXIRS,
    AP,
    POWER_SPHERE,
    MANA_SPHERE,
    ABILITY_SPHERE,
    KEY_SPHERE,
    PROFESSION_XP
}

data class WorldCraftRecipe(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val description: String,
    val ingredients: Map<WorldMaterial, Int>,
    val rewardType: WorldCraftRewardType,
    val rewardAmount: Int,
    val rewardLabel: String,
    val linkedProfession: ProfessionType? = null
)

object LivingTownEcosystemCatalog {
    val landmarks: List<TownMapLandmark> = listOf(
        TownMapLandmark("guild", "Guild Hall", 0.50f, 0.14f, 0.30f, 0.15f, 0xFF3E4E88),
        TownMapLandmark("smithy", "Iron Smithy", 0.16f, 0.30f, 0.22f, 0.16f, 0xFF9C4B3B),
        TownMapLandmark("apothecary", "Apothecary", 0.84f, 0.30f, 0.22f, 0.16f, 0xFF2D7A5E),
        TownMapLandmark("scriptorium", "Scriptorium", 0.18f, 0.72f, 0.24f, 0.16f, 0xFF5D4696),
        TownMapLandmark("sanctuary", "Beast Grove", 0.82f, 0.72f, 0.24f, 0.16f, 0xFF2B6F7A),
        TownMapLandmark("arena", "Arena Gate", 0.50f, 0.89f, 0.28f, 0.11f, 0xFF8C3B4A)
    )

    val gatherNodes: List<TownGatherNode> = listOf(
        TownGatherNode("node_ore", WorldMaterial.IRONBARK_ORE, 0.08f, 0.50f, baseYield = 2, regrowSeconds = 18),
        TownGatherNode("node_coal", WorldMaterial.EMBER_COAL, 0.29f, 0.42f, baseYield = 2, regrowSeconds = 18),
        TownGatherNode("node_herb", WorldMaterial.DEW_PETAL, 0.91f, 0.48f, baseYield = 2, regrowSeconds = 16),
        TownGatherNode("node_moss", WorldMaterial.STARLIGHT_MOSS, 0.71f, 0.60f, baseYield = 2, regrowSeconds = 20),
        TownGatherNode("node_shard", WorldMaterial.SUN_SHARD, 0.50f, 0.46f, baseYield = 1, regrowSeconds = 22),
        TownGatherNode("node_feather", WorldMaterial.GALE_FEATHER, 0.36f, 0.24f, baseYield = 2, regrowSeconds = 17)
    )

    /**
     * All 8 living residents of Oakhaven Square: 5 named Shop Owners/Stewards + 3 roaming NPC Adventurers.
     * Each uses a unique Gemini prebuilt neural voice actor (zero overlap with Academy or Guild Council!).
     */
    val townNpcs: List<TownNpcProfile> = listOf(
        TownNpcProfile(
            id = "bram",
            name = "Master Bram",
            shortName = "Bram",
            role = "Blacksmith Shop Owner",
            isRoamingAdventurer = false,
            linkedVillagerId = "bram",
            accentHex = 0xFFFF7043,
            prebuiltVoiceName = "Algenib",
            actingDirection = "A gravelly, booming, warm-hearted master blacksmith who laughs while hammering red-hot iron and affectionately roasts cheap swords.",
            bio = "Runs the Iron Hearth Smithy from dawn until tavern hour. Converts Ironbark Ore and Ember Coal into guild weapons and insists every loose rivet is a personal insult.",
            personalityTags = listOf("Gravelly", "Forge Veteran", "Blunt Honesty"),
            greetingLine = "Bring me decent Ironbark Ore and stop swinging damp spoons at monsters. Steel has feelings too!",
            unhingedJoke = "My apprentice tried quenching a greatsword in tavern ale. Now it deals +5 Fire damage and refuses to swing straight on Mondays.",
            homeX = 0.20f, homeY = 0.40f, patrolRadiusX = 0.05f, patrolRadiusY = 0.04f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Stoking the forge anvil",
                TownDayPhase.AFTERNOON to "Appraising Arena blades",
                TownDayPhase.EVENING to "Trading cider tales",
                TownDayPhase.NIGHT to "Drafting mythic blueprints"
            )
        ),
        TownNpcProfile(
            id = "lyra",
            name = "Elder Lyra",
            shortName = "Lyra",
            role = "Apothecary Shop Owner",
            isRoamingAdventurer = false,
            linkedVillagerId = "lyra",
            accentHex = 0xFF5EE2A0,
            prebuiltVoiceName = "Sulafat",
            actingDirection = "A warm, clever elder herbalist with gentle cadence and mischievous dry humor about adventurers drinking questionable potions.",
            bio = "Tends the Mossy Apothecary Garden. Turns Dew-Petals and Starlight Moss into potent Elixirs, Mana Spheres, and tea strong enough to wake stone golems.",
            personalityTags = listOf("Warm", "Herbal Genius", "Mildly Chaotic"),
            greetingLine = "Fresh Dew-Petals today! Try not to chew them raw—your eyebrows will smell like mint for a week.",
            unhingedJoke = "Half of my Elixirs taste like sunlit peaches. The other half taste like wet regret, because apparently you people only dodge AFTER getting bitten.",
            homeX = 0.80f, homeY = 0.40f, patrolRadiusX = 0.05f, patrolRadiusY = 0.04f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Picking fresh Dew-Petals",
                TownDayPhase.AFTERNOON to "Simmering Mana elixirs",
                TownDayPhase.EVENING to "Chronicle reading on plaza",
                TownDayPhase.NIGHT to "Charting starlight tides"
            )
        ),
        TownNpcProfile(
            id = "vesper",
            name = "Archivist Vesper",
            shortName = "Vesper",
            role = "Scriptorium Shop Owner",
            isRoamingAdventurer = false,
            linkedVillagerId = "vesper",
            accentHex = 0xFFA28CFF,
            prebuiltVoiceName = "Sadaltager",
            actingDirection = "A knowledgeable, slightly sleep-deprived rune archivist speaking with measured fascination and eerie deadpan academic humor.",
            bio = "Etches Sun-Shards and Starlight Moss into Key Spheres and ward charms. Claims the dungeon rearranges its walls just to annoy cartographers.",
            personalityTags = listOf("Knowledgeable", "Insomniac", "Rune Perfectionist"),
            greetingLine = "Ah, another adventurer tracking mud across seven centuries of sacred geometry. Do you at least have Sun-Shards?",
            unhingedJoke = "If you rotate a rune ring backwards three times, it does not summon treasure. It summons my accountant. Nobody survives my accountant.",
            homeX = 0.24f, homeY = 0.63f, patrolRadiusX = 0.05f, patrolRadiusY = 0.04f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Decoding sanctum tablets",
                TownDayPhase.AFTERNOON to "Carving Key Spheres",
                TownDayPhase.EVENING to "Interviewing delvers",
                TownDayPhase.NIGHT to "Aligning prism mirrors"
            )
        ),
        TownNpcProfile(
            id = "pippa",
            name = "Keeper Pippa",
            shortName = "Pippa",
            role = "Beast Sanctuary Owner",
            isRoamingAdventurer = false,
            linkedVillagerId = "pippa",
            accentHex = 0xFF4CC4E8,
            prebuiltVoiceName = "Leda",
            actingDirection = "A bright, youthful, wildly affectionate beast-tamer who treats fire-breathing monsters like adorable oversized housepets.",
            bio = "Raises Aether Beasts and sells Sanctuary Harnesses. Crafts treats from Gale Feathers and Dew-Petals that accelerate companion bond growth.",
            personalityTags = listOf("Youthful", "Beast Whisperer", "Zero Fear"),
            greetingLine = "Psst! Don't tell the Guild, but I taught the Ember Lynx to fetch dropped wallets. Only slightly singed!",
            unhingedJoke = "My Basalt Tortoise eats granite for breakfast and still judges your posture. Honestly? Same.",
            homeX = 0.76f, homeY = 0.63f, patrolRadiusX = 0.05f, patrolRadiusY = 0.04f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Feeding Ember Lynxes",
                TownDayPhase.AFTERNOON to "Bonding drills by brook",
                TownDayPhase.EVENING to "Lullabies for wisps",
                TownDayPhase.NIGHT to "Checking glowing nests"
            )
        ),
        TownNpcProfile(
            id = "kael",
            name = "Herald Kael",
            shortName = "Kael",
            role = "Arena Steward & Gossip Broker",
            isRoamingAdventurer = false,
            linkedVillagerId = "kael",
            accentHex = 0xFFE3B341,
            prebuiltVoiceName = "Sadachbia",
            actingDirection = "A lively, fast-talking ringside announcer and shameless rumor broker bursting with theatrical hype and wicked arena gossip.",
            bio = "Chalks every duel bracket and keeps files on every malicious challenger in the Colosseum—especially who hides fire-oil or cheats blind spots.",
            personalityTags = listOf("Lively", "Hype Announcer", "Gossip King"),
            greetingLine = "Step right up! Use SCAN in the Arena to expose those malicious duelists before they expose your kneecaps!",
            unhingedJoke = "I put ten gold on a training dummy beating Vance the Spark. The dummy took two rounds to win, mostly because Vance tripped over his own cape.",
            homeX = 0.50f, homeY = 0.78f, patrolRadiusX = 0.07f, patrolRadiusY = 0.03f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Chalking duel brackets",
                TownDayPhase.AFTERNOON to "Calling ringside bouts",
                TownDayPhase.EVENING to "Spreading plaza rumors",
                TownDayPhase.NIGHT to "Polishing champion brazier"
            )
        ),
        // --- 3 Roaming NPC Adventurer Players moving around the living ecosystem ---
        TownNpcProfile(
            id = "npc_korr",
            name = "Korr Ironstep",
            shortName = "Korr",
            role = "NPC Adventurer (Tank)",
            isRoamingAdventurer = true,
            linkedVillagerId = null,
            accentHex = 0xFF90A4AE,
            prebuiltVoiceName = "Iapetus",
            actingDirection = "A clear, friendly, slightly exhausted fellow RPG adventurer joking about grinding dungeon loot and carrying too many ores.",
            bio = "A roaming Shield-Bearer who farms Ironbark Ore before hitting Endless Spire floors. Always shares practical Parry tips if you tap him in town.",
            personalityTags = listOf("NPC Player", "Parry Specialist", "Ore Hoarder"),
            greetingLine = "Oh hey! Just finished grinding Floor 2. Pro tip: save your 2nd ATB bar for Stagger Break—melts bosses in half the time!",
            unhingedJoke = "I tried dodging with a tower shield strapped to my back. Technically I rolled like a cheese wheel and scared a wyrmling straight out of the room.",
            homeX = 0.40f, homeY = 0.36f, patrolRadiusX = 0.14f, patrolRadiusY = 0.10f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Mining Ironbark near West Gate",
                TownDayPhase.AFTERNOON to "Sparring by Arena Gate",
                TownDayPhase.EVENING to "Comparing gear at Smithy",
                TownDayPhase.NIGHT to "Patrolling Plaza Lanterns"
            )
        ),
        TownNpcProfile(
            id = "npc_mina",
            name = "Mina Swiftleaf",
            shortName = "Mina",
            role = "NPC Adventurer (Alchemist)",
            isRoamingAdventurer = true,
            linkedVillagerId = null,
            accentHex = 0xFF81C784,
            prebuiltVoiceName = "Callirrhoe",
            actingDirection = "An easy-going, upbeat fellow adventurer who loves crafting potions from gathered herbs and gossiping about town weather bonuses.",
            bio = "A cheerful speed-runner who tracks weather shifts across Oakhaven because Arcane Drizzle spawns bonus Dew-Petals right outside the Apothecary.",
            personalityTags = listOf("NPC Player", "Weather Hunter", "Crafter"),
            greetingLine = "Catch the weather bonuses! Every time the sky changes, gather nodes drop +1 extra matching material.",
            unhingedJoke = "I crafted twelve Elixirs at once during a storm. Half glowed green, half buzzed like bees, and one aggressively apologized to me.",
            homeX = 0.62f, homeY = 0.50f, patrolRadiusX = 0.12f, patrolRadiusY = 0.11f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Checking Dew-Petal blooms",
                TownDayPhase.AFTERNOON to "Trading herbs at Fountain",
                TownDayPhase.EVENING to "Brewing run-prep Elixirs",
                TownDayPhase.NIGHT to "Hunting Starlight Moss"
            )
        ),
        TownNpcProfile(
            id = "npc_zephyr",
            name = "Zephyr Gale",
            shortName = "Zephyr",
            role = "NPC Adventurer (Scout)",
            isRoamingAdventurer = true,
            linkedVillagerId = null,
            accentHex = 0xFF4DD0E1,
            prebuiltVoiceName = "Umbriel",
            actingDirection = "A relaxed, witty relic-scout adventurer who treats dungeon puzzles and Limit Breaks with cool confidence.",
            bio = "Roams between the Guild Hall, Scriptorium, and Arena Gate hunting hidden Sun-Shards and testing new Limit Break rotations.",
            personalityTags = listOf("NPC Player", "Limit Hunter", "Scout"),
            greetingLine = "Always tap SCAN on malicious Arena rivals. Once you reveal their weakness, Magic attacks hit 1.5x harder AND shred their Stagger bar!",
            unhingedJoke = "I timed a Perfect Parry so well the announcer forgot my name and awarded the trophy to my left elbow.",
            homeX = 0.50f, homeY = 0.60f, patrolRadiusX = 0.15f, patrolRadiusY = 0.09f,
            phaseActivities = mapOf(
                TownDayPhase.MORNING to "Scouting Windmill feathers",
                TownDayPhase.AFTERNOON to "Reading Quest Board at Guild",
                TownDayPhase.EVENING to "Watching Arena duels",
                TownDayPhase.NIGHT to "Studying runes at Scriptorium"
            )
        )
    )

    val craftRecipes: List<WorldCraftRecipe> = listOf(
        WorldCraftRecipe(
            id = "wc_elixir",
            title = "Sunlit Field Elixir",
            categoryLabel = "Consumable",
            description = "Brew a fresh combat Elixir directly from gathered herbs and moss.",
            ingredients = mapOf(WorldMaterial.DEW_PETAL to 2, WorldMaterial.STARLIGHT_MOSS to 1),
            rewardType = WorldCraftRewardType.ELIXIRS,
            rewardAmount = 2,
            rewardLabel = "+2 Elixirs",
            linkedProfession = ProfessionType.ALCHEMY
        ),
        WorldCraftRecipe(
            id = "wc_whetstone",
            title = "Ember-Forged Whetstone Bundle",
            categoryLabel = "Trade Craft",
            description = "Smelt Ironbark Ore & Ember Coal into high-demand guild whetstones sold for Gold.",
            ingredients = mapOf(WorldMaterial.IRONBARK_ORE to 2, WorldMaterial.EMBER_COAL to 2),
            rewardType = WorldCraftRewardType.GOLD,
            rewardAmount = 85,
            rewardLabel = "+85 Gold",
            linkedProfession = ProfessionType.BLACKSMITHING
        ),
        WorldCraftRecipe(
            id = "wc_power_sphere",
            title = "Forged Power Sphere",
            categoryLabel = "Sphere Craft",
            description = "Compress molten coal & ore into a real Power Sphere for the Sphere Grid.",
            ingredients = mapOf(WorldMaterial.IRONBARK_ORE to 3, WorldMaterial.EMBER_COAL to 2, WorldMaterial.SUN_SHARD to 1),
            rewardType = WorldCraftRewardType.POWER_SPHERE,
            rewardAmount = 1,
            rewardLabel = "+1 Power Sphere",
            linkedProfession = ProfessionType.BLACKSMITHING
        ),
        WorldCraftRecipe(
            id = "wc_mana_sphere",
            title = "Distilled Mana Sphere",
            categoryLabel = "Sphere Craft",
            description = "Condense Dew-Petals & Starlight Moss into a pure Mana Sphere.",
            ingredients = mapOf(WorldMaterial.DEW_PETAL to 3, WorldMaterial.STARLIGHT_MOSS to 2, WorldMaterial.SUN_SHARD to 1),
            rewardType = WorldCraftRewardType.MANA_SPHERE,
            rewardAmount = 1,
            rewardLabel = "+1 Mana Sphere",
            linkedProfession = ProfessionType.ALCHEMY
        ),
        WorldCraftRecipe(
            id = "wc_ability_sphere",
            title = "Wind-Spun Ability Sphere",
            categoryLabel = "Sphere Craft",
            description = "Weave Gale Feathers & Sun-Shards into an Ability Sphere.",
            ingredients = mapOf(WorldMaterial.GALE_FEATHER to 3, WorldMaterial.SUN_SHARD to 1),
            rewardType = WorldCraftRewardType.ABILITY_SPHERE,
            rewardAmount = 1,
            rewardLabel = "+1 Ability Sphere",
            linkedProfession = ProfessionType.BEAST_TAMING
        ),
        WorldCraftRecipe(
            id = "wc_key_sphere",
            title = "Carved Key Sphere",
            categoryLabel = "Rare Sphere",
            description = "Unite rare Starlight Moss, Sun-Shards & Ore to break sealed Sphere Grid locks.",
            ingredients = mapOf(WorldMaterial.SUN_SHARD to 2, WorldMaterial.STARLIGHT_MOSS to 2, WorldMaterial.IRONBARK_ORE to 2),
            rewardType = WorldCraftRewardType.KEY_SPHERE,
            rewardAmount = 1,
            rewardLabel = "+1 Key Sphere",
            linkedProfession = ProfessionType.RUNE_INSCRIPTION
        ),
        WorldCraftRecipe(
            id = "wc_training_scroll",
            title = "Scout's Tactical Manual",
            categoryLabel = "Progression",
            description = "Combine feathers & moss into notes worth immediate Ability Points (AP).",
            ingredients = mapOf(WorldMaterial.GALE_FEATHER to 2, WorldMaterial.STARLIGHT_MOSS to 1),
            rewardType = WorldCraftRewardType.AP,
            rewardAmount = 35,
            rewardLabel = "+35 AP",
            linkedProfession = ProfessionType.RUNE_INSCRIPTION
        ),
        WorldCraftRecipe(
            id = "wc_guild_parcel",
            title = "Oakhaven Supply Parcel",
            categoryLabel = "Ecosystem Order",
            description = "Fulfill a mixed town merchant parcel for a hefty Gold + Craft XP payout.",
            ingredients = mapOf(WorldMaterial.DEW_PETAL to 1, WorldMaterial.GALE_FEATHER to 1, WorldMaterial.IRONBARK_ORE to 1, WorldMaterial.EMBER_COAL to 1),
            rewardType = WorldCraftRewardType.GOLD,
            rewardAmount = 110,
            rewardLabel = "+110 Gold",
            linkedProfession = ProfessionType.BLACKSMITHING
        )
    )

    /**
     * Unique neural voice actor specs for the 4 Malicious Arena Warriors so Scan/Insight & taunts
     * sound unmistakably menacing and distinct from every other character in the game.
     */
    data class ArenaRivalVoiceProfile(
        val rivalId: String,
        val prebuiltVoiceName: String,
        val actingDirection: String,
        val maliciousTauntLine: String
    )

    val arenaRivalVoices: Map<String, ArenaRivalVoiceProfile> = mapOf(
        "rival_cinder" to ArenaRivalVoiceProfile(
            rivalId = "rival_cinder",
            prebuiltVoiceName = "Orus",
            actingDirection = "A sharp, arrogant, arson-happy young arena duelist mocking opponents with cocky malicious sneer.",
            maliciousTauntLine = "Hope you brought fire-proof boots, rookie. My blade runs hot, my temper runs hotter, and the referee is blinking right now."
        ),
        "rival_frost" to ArenaRivalVoiceProfile(
            rivalId = "rival_frost",
            prebuiltVoiceName = "Erinome",
            actingDirection = "A crisp, icy, condescending arcane aristocrat delivering cruel polished insults with chilling poise.",
            maliciousTauntLine = "Oh, how quaint—another peasant flailing into my prism ring. Stand still so I can end this cleanly before tea."
        ),
        "rival_bastion" to ArenaRivalVoiceProfile(
            rivalId = "rival_bastion",
            prebuiltVoiceName = "Alnilam",
            actingDirection = "A heavy, imposing, ruthless arena brute who gloats calmly about breaking shields and bones.",
            maliciousTauntLine = "I don't fight to win rounds, kid. I fight to hear armor crack. Show me your knees."
        ),
        "rival_sovereign" to ArenaRivalVoiceProfile(
            rivalId = "rival_sovereign",
            prebuiltVoiceName = "Despina",
            actingDirection = "A silky, terrifyingly polite apex champion whose calm courtesy feels far more dangerous than shouting.",
            maliciousTauntLine = "Do relax, challenger. Every previous prodigy lasted nearly twelve seconds. I sincerely hope you beat their record."
        )
    )

    fun npcPosition(
        npc: TownNpcProfile,
        timeSec: Float,
        animationsEnabled: Boolean
    ): Pair<Float, Float> {
        if (!animationsEnabled) return npc.homeX to npc.homeY
        val seedPhase = (npc.id.hashCode() % 100) * 0.06f
        val speed = if (npc.isRoamingAdventurer) 0.42f else 0.24f
        val x = (npc.homeX + kotlin.math.sin(timeSec * speed + seedPhase) * npc.patrolRadiusX).coerceIn(0.06f, 0.94f)
        val y = (npc.homeY + kotlin.math.cos(timeSec * speed * 0.85f + seedPhase) * npc.patrolRadiusY).coerceIn(0.18f, 0.86f)
        return x to y
    }

    fun canCraft(inventory: Map<WorldMaterial, Int>, recipe: WorldCraftRecipe): Boolean =
        recipe.ingredients.all { (mat, needed) -> (inventory[mat] ?: 0) >= needed }

    fun storeCostFor(recipe: WorldCraftRecipe): Long = when (recipe.rewardType) {
        WorldCraftRewardType.GOLD -> 0L // Gold parcel can only be crafted/delivered
        WorldCraftRewardType.ELIXIRS -> 70L
        WorldCraftRewardType.AP -> 95L
        WorldCraftRewardType.POWER_SPHERE -> 85L
        WorldCraftRewardType.MANA_SPHERE -> 85L
        WorldCraftRewardType.ABILITY_SPHERE -> 95L
        WorldCraftRewardType.KEY_SPHERE -> 130L
        WorldCraftRewardType.PROFESSION_XP -> 65L
    }
}

/**
 * Lightweight SharedPreferences persistence for gathered world materials & node cooldown timestamps.
 * Offline-safe and zero Firestore rules impact.
 */
class WorldInventoryStore(context: Context, userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "world_ecosystem_${userId.take(24)}",
        Context.MODE_PRIVATE
    )

    fun loadInventory(): Map<WorldMaterial, Int> {
        val raw = prefs.getString(KEY_INVENTORY, null)
        if (raw.isNullOrBlank()) {
            // Starter field satchel so players can test crafting right away!
            return mapOf(
                WorldMaterial.IRONBARK_ORE to 2,
                WorldMaterial.DEW_PETAL to 2,
                WorldMaterial.SUN_SHARD to 1,
                WorldMaterial.GALE_FEATHER to 1,
                WorldMaterial.EMBER_COAL to 2,
                WorldMaterial.STARLIGHT_MOSS to 1
            )
        }
        return runCatching {
            val obj = JSONObject(raw)
            WorldMaterial.entries.associateWith { mat -> obj.optInt(mat.id, 0).coerceAtLeast(0) }
        }.getOrDefault(emptyMap())
    }

    fun saveInventory(inv: Map<WorldMaterial, Int>) {
        val obj = JSONObject()
        WorldMaterial.entries.forEach { mat -> obj.put(mat.id, (inv[mat] ?: 0).coerceAtLeast(0)) }
        prefs.edit().putString(KEY_INVENTORY, obj.toString()).apply()
    }

    fun loadCooldowns(): Map<String, Long> {
        val raw = prefs.getString(KEY_COOLDOWNS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, Long>()
            LivingTownEcosystemCatalog.gatherNodes.forEach { node ->
                val ts = obj.optLong(node.id, 0L)
                if (ts > 0L) map[node.id] = ts
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun saveCooldowns(cooldowns: Map<String, Long>) {
        val obj = JSONObject()
        cooldowns.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString(KEY_COOLDOWNS, obj.toString()).apply()
    }

    companion object {
        private const val KEY_INVENTORY = "materials_json"
        private const val KEY_COOLDOWNS = "node_cooldowns_json"
    }
}
