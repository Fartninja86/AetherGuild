package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.EventMusicGenre
import com.example.audio.SoundEffectKind
import com.example.model.AetherCreature
import com.example.model.GameWorldCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.GuildQuestTemplate
import com.example.model.GuildRank
import com.example.model.GuildSummonQuest
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.MountAndTravelState
import com.example.model.MountAndWorldMapCatalog
import com.example.model.NomadStoryProgress
import com.example.model.QuestCategory
import com.example.model.SurgeIntensityTier
import com.example.model.TownActionItem
import com.example.model.TownDayPhase
import com.example.model.TownDefenseState
import com.example.model.TownEvolutionInfo
import com.example.model.VillagerBlueprint
import com.example.model.VillagerMemory
import com.example.model.WorldMapNode
import com.example.ui.components.HeroPortraitAvatarFromDna
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Visual Action RPG Town Districts representing distinct gameplay hubs.
 */
enum class ActionRpgDistrict(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val testTagId: String
) {
    CITADEL_BASTION(
        title = "Citadel Bastion",
        subtitle = "Perimeter Walls, Defense Towers & Surge Front",
        icon = Icons.Rounded.Security,
        accentColor = EmberCoral,
        testTagId = "district_citadel_bastion"
    ),
    ADVENTURERS_GUILD(
        title = "Adventurer's Guild",
        subtitle = "Bounties, Quest Board & Ally Summons",
        icon = Icons.Rounded.Shield,
        accentColor = GuildGold,
        testTagId = "district_adventurers_guild"
    ),
    ARTISAN_FORGE(
        title = "Master Forge & Alchemy",
        subtitle = "Blacksmithing, Potions, Runes & Taming",
        icon = Icons.Rounded.Build,
        accentColor = AetherCyan,
        testTagId = "district_artisan_forge"
    ),
    WAYPOINT_STABLES(
        title = "Waypoint & Stables",
        subtitle = "Fast Travel World Map, Mounts & Racing Cups",
        icon = Icons.Rounded.Map,
        accentColor = EmeraldSage,
        testTagId = "district_waypoint_stables"
    ),
    TOWN_PLAZA(
        title = "Town Square & Haven",
        subtitle = "Townsfolk, Lodgings, Story & Day-Cycle",
        icon = Icons.Rounded.LocationCity,
        accentColor = Color(0xFFFFB74D),
        testTagId = "district_town_plaza"
    ),
    RIFT_EXPEDITIONS(
        title = "Rift Breach & Outskirts",
        subtitle = "Mystery Dungeons, Patrol Combat & Rescues",
        icon = Icons.Rounded.Explore,
        accentColor = AmethystArcane,
        testTagId = "district_rift_expeditions"
    )
}

data class WorldRpgNpc(
    val id: String,
    val name: String,
    val subtitle: String,
    val x: Float,
    val y: Float,
    val icon: ImageVector,
    val accentColor: Color,
    val hasQuest: Boolean,
    val actionLabel: String,
    val district: ActionRpgDistrict,
    val testTagId: String
)

data class WorldGatherNode(
    val id: String,
    val name: String,
    val x: Float,
    val y: Float,
    val icon: ImageVector,
    val accentColor: Color,
    val rewardGold: Long,
    val rewardAp: Long,
    val actionText: String
)

/**
 * Authentic Action RPG Gameplay Interface replacing static text-based menu walls:
 * - Intelligent responsive scaling across Android Phone (Portrait & Landscape), Tablets, and Android PC / ChromeOS
 * - Touch Virtual Joystick + Tap-to-Move + Full Keyboard (WASD/Arrows/Space) & Mouse controls for Android PC
 * - WindowInsets handling (displayCutout, statusBars, navigationBars) to prevent screen edge clipping on phones
 * - Real-time walkable player avatar moving across the town grounds with velocity & facing direction
 * - Active creature companion following the hero
 * - World of Warcraft style player unit frame, target unit frame, minimap radar, and action bar
 * - Interactive NPCs placed physically on the world field with overhead exclamation marks & nameplates
 * - Interactive gatherable resource nodes with casting progress
 * - Dynamic context action button [A] (Talk, Gather, Craft, Defend, Ride, Dungeon, Strike)
 * - Mount riding (+80% speed) and Dash sprint bursts
 * - District Tactical Drawer for comprehensive ledger parity
 * - Top toggle button allowing instant switch to classic Directory Codex
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActionRpgWorldStage(
    hero: HeroProfile,
    villagers: List<VillagerMemory>,
    activeCreature: AetherCreature?,
    townDefenseState: TownDefenseState,
    dayPhase: TownDayPhase,
    effectiveTier: Int,
    townInfo: TownEvolutionInfo,
    townActions: List<TownActionItem>,
    activeQuests: List<GuildQuestTemplate>,
    pendingGuildSummons: List<GuildSummonQuest>,
    isGuildUnlocked: Boolean,
    isGuildMember: Boolean,
    guildRank: GuildRank,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onOpenBastion: (BastionDefenseTab) -> Unit,
    onOpenWorldMap: (WorldHubTab) -> Unit,
    onOpenGuild: () -> Unit,
    onAdvanceDayPhase: () -> Unit,
    onOpenDungeon: () -> Unit,
    onOpenArtisanShop: (VillagerBlueprint?) -> Unit,
    onOpenWatchMaster: () -> Unit,
    onOpenVillager: (VillagerBlueprint) -> Unit,
    onOpenTrilogy: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenStory: () -> Unit,
    onLaunchSurge: (SurgeIntensityTier) -> Unit,
    onStartBeginnerCombat: () -> Unit,
    onStartQuestCombat: (GuildQuestTemplate) -> Unit,
    onRestAtLodgings: () -> Unit,
    onPlaySfx: (SoundEffectKind) -> Unit,
    onSwitchToDirectoryCodex: () -> Unit = {},
    completedQuestTitles: List<String> = emptyList(),
    mountState: MountAndTravelState = MountAndTravelState(),
    storyProgress: NomadStoryProgress = NomadStoryProgress(),
    onDiscoverMapNode: (WorldMapNode) -> Unit = {},
    onGrantOpenWorldReward: (goldDelta: Long, xpDelta: Long, label: String) -> Unit = { _, _, _ -> },
    onEventGenreChange: (EventMusicGenre?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // ── Player Walkable Position & Kinematics ─────────────────────────────────
    var playerX by remember { mutableFloatStateOf(500f) }
    var playerY by remember { mutableFloatStateOf(520f) }
    var companionX by remember { mutableFloatStateOf(470f) }
    var companionY by remember { mutableFloatStateOf(540f) }
    var facingAngle by remember { mutableFloatStateOf(90f) }
    var isMoving by remember { mutableStateOf(false) }
    var isMounted by remember { mutableStateOf(false) }
    var isSprinting by remember { mutableStateOf(false) }
    var stepCycle by remember { mutableFloatStateOf(0f) }
    var isAttacking by remember { mutableStateOf(false) }
    var targetWaypoint by remember { mutableStateOf<Offset?>(null) }
    var activeGatheringNodeId by remember { mutableStateOf<String?>(null) }
    var gatheringProgress by remember { mutableFloatStateOf(0f) }
    var floatingRewardText by remember { mutableStateOf<String?>(null) }

    // Joystick Touch Offsets (-1f..1f)
    var joystickDx by remember { mutableFloatStateOf(0f) }
    var joystickDy by remember { mutableFloatStateOf(0f) }

    // District selection & targeted NPC
    var selectedDistrict by remember { mutableStateOf(ActionRpgDistrict.CITADEL_BASTION) }
    var targetedNpc by remember { mutableStateOf<WorldRpgNpc?>(null) }
    var targetedNode by remember { mutableStateOf<WorldGatherNode?>(null) }
    var showTacticalDrawer by remember { mutableStateOf(false) }

    // ── Open-World Enemies, Walkable Dungeon & Live Quest Tracker ────────────
    val dungeonZones = remember(hero.level) { WalkableWorldCatalog.dungeonZones(hero.level.toInt()) }
    var activeWalkableDungeon by remember { mutableStateOf<WalkableDungeonZone?>(null) }
    var trackerExpanded by remember { mutableStateOf(false) }
    val openWorldEnemies = remember {
        mutableStateListOf<WalkableEnemy>().apply {
            addAll(WalkableWorldCatalog.defaultOpenWorldEnemies(hero.level.toInt()))
        }
    }
    var targetedEnemyId by remember { mutableStateOf<String?>(null) }
    val targetedEnemy = openWorldEnemies.firstOrNull { it.id == targetedEnemyId && it.isAlive }
    val heroMaxHp = remember(hero.level) { (hero.level.toInt() * 45 + 110).coerceAtLeast(150) }
    var heroWorldHp by remember { mutableIntStateOf(heroMaxHp) }
    var worldTick by remember { mutableIntStateOf(0) }

    // ── Random Wilds Instances (live events, never listed as quests) ──────────
    var activeWildInstance by remember { mutableStateOf<ActiveWildInstance?>(null) }
    var targetedWildActorId by remember { mutableStateOf<String?>(null) }
    var nextWildSpawnTick by remember { mutableIntStateOf(650) }
    var wildEventSeed by remember { mutableIntStateOf(1) }

    fun spawnRandomWildEvent() {
        wildEventSeed += 1
        val spawned = WildEventsEngine.spawnRandom(hero.level.toInt(), seed = wildEventSeed)
        activeWildInstance = spawned
        targetedWildActorId = null
        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
        floatingRewardText = "Wild Event: ${spawned.title}!"
    }

    fun finishWildInstance(inst: ActiveWildInstance, success: Boolean, message: String) {
        if (success) {
            onPlaySfx(SoundEffectKind.REWARD)
            onGrantOpenWorldReward(inst.rewardGold, inst.rewardXp, inst.title)
        }
        floatingRewardText = message
        activeWildInstance = null
        targetedWildActorId = null
        nextWildSpawnTick = worldTick + 1600
    }

    LaunchedEffect(activeWalkableDungeon, activeWildInstance?.kind) {
        val genre = when {
            activeWalkableDungeon != null -> EventMusicGenre.DUNGEON_SYNTH
            activeWildInstance != null -> when (activeWildInstance?.kind) {
                WildEventKind.MONSTER_SKIRMISH,
                WildEventKind.FACTION_CLASH,
                WildEventKind.RESCUE_AMBUSH,
                WildEventKind.SURVIVE_HORDE -> EventMusicGenre.BATTLE_ROCK
                WildEventKind.BAD_WEATHER -> EventMusicGenre.STORM_STRINGS
                WildEventKind.CULTIVATION_FRUIT -> EventMusicGenre.MYSTICAL_LOFI
                WildEventKind.TREASURE_DROP,
                WildEventKind.SUPPLY_CONVOY -> EventMusicGenre.HEROIC_FANFARE
                WildEventKind.WELLSPRING_GUARDIAN -> EventMusicGenre.SACRED_CHOIR
                null -> null
            }
            else -> null
        }
        onEventGenreChange(genre)
    }

    // If inside a walkable dungeon zone, render the dedicated full-screen dungeon stage
    activeWalkableDungeon?.let { currentZone ->
        WalkableDungeonStage(
            zone = currentZone,
            hero = hero,
            activeCreature = activeCreature,
            completedQuestTitles = completedQuestTitles,
            animationsEnabled = animationsEnabled,
            lowGraphicsMode = lowGraphicsMode,
            onGrantReward = onGrantOpenWorldReward,
            onPlaySfx = onPlaySfx,
            onSelectZone = { next -> activeWalkableDungeon = next },
            allZones = dungeonZones,
            onExitDungeon = { activeWalkableDungeon = null },
            modifier = modifier
        )
        return
    }

    // Focus requester for Android PC Keyboard controls
    val focusRequester = remember { FocusRequester() }

    // Ambient day/night pulse
    val ambientPulse by if (animationsEnabled && !lowGraphicsMode) {
        val transition = rememberInfiniteTransition(label = "arpg_pulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse_t"
        )
    } else {
        remember { mutableFloatStateOf(0.4f) }
    }

    val surgeAlert = townDefenseState.surgeActive || townDefenseState.riftPressure >= 75
    val heroDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        HeroIdentityCatalog.resolveDna(hero)
    }

    // Sky & Lighting Gradient according to DayPhase
    val skyGradient = remember(dayPhase) {
        when (dayPhase) {
            TownDayPhase.MORNING -> Brush.verticalGradient(
                listOf(Color(0xFF1B2A4A), Color(0xFF2C436D), Color(0xFFD48B47).copy(alpha = 0.45f))
            )
            TownDayPhase.AFTERNOON -> Brush.verticalGradient(
                listOf(Color(0xFF0F2042), Color(0xFF1E3A6C), Color(0xFF4C82AF).copy(alpha = 0.35f))
            )
            TownDayPhase.EVENING -> Brush.verticalGradient(
                listOf(Color(0xFF22112C), Color(0xFF4A1E3E), Color(0xFFB85338).copy(alpha = 0.55f))
            )
            TownDayPhase.NIGHT -> Brush.verticalGradient(
                listOf(Color(0xFF060914), Color(0xFF0C142A), Color(0xFF161F38))
            )
        }
    }

    // Interactive NPCs on the field (all quest ! markers intentionally hidden per Live Quest Tracker rule)
    val worldNpcs = remember(surgeAlert, isGuildUnlocked, guildRank) {
        listOf(
            WorldRpgNpc(
                id = "npc_captain_thorne",
                name = "Captain Aldwin Thorne",
                subtitle = "<Bastion High Commander>",
                x = 500f,
                y = 190f,
                icon = Icons.Rounded.Security,
                accentColor = EmberCoral,
                hasQuest = false,
                actionLabel = if (surgeAlert) "SURGE COMMAND" else "BASTION DEFENSES",
                district = ActionRpgDistrict.CITADEL_BASTION,
                testTagId = "world_npc_captain_thorne"
            ),
            WorldRpgNpc(
                id = "npc_guild_liora",
                name = "Guild Secretary Liora",
                subtitle = "<Adventurers' Guild>",
                x = 810f,
                y = 240f,
                icon = Icons.Rounded.Shield,
                accentColor = GuildGold,
                hasQuest = false,
                actionLabel = "GUILDHALL",
                district = ActionRpgDistrict.ADVENTURERS_GUILD,
                testTagId = "world_npc_guild_liora"
            ),
            WorldRpgNpc(
                id = "npc_blacksmith_thorne",
                name = "Master Thorne",
                subtitle = "<Grand Weaponsmith>",
                x = 180f,
                y = 430f,
                icon = Icons.Rounded.Build,
                accentColor = AetherCyan,
                hasQuest = false,
                actionLabel = "MASTER FORGE",
                district = ActionRpgDistrict.ARTISAN_FORGE,
                testTagId = "world_npc_blacksmith_thorne"
            ),
            WorldRpgNpc(
                id = "npc_alchemist_corin",
                name = "Corin",
                subtitle = "<Grand Alchemist>",
                x = 170f,
                y = 560f,
                icon = Icons.Rounded.AutoAwesome,
                accentColor = EmeraldSage,
                hasQuest = false,
                actionLabel = "ALCHEMY LAB",
                district = ActionRpgDistrict.ARTISAN_FORGE,
                testTagId = "world_npc_alchemist_corin"
            ),
            WorldRpgNpc(
                id = "npc_herbalist_lyra",
                name = "Lyra Thornwood",
                subtitle = "<Herbalist & Storyteller>",
                x = 580f,
                y = 490f,
                icon = Icons.Rounded.ChatBubbleOutline,
                accentColor = Color(0xFFFFB74D),
                hasQuest = false,
                actionLabel = "TALK TO LYRA",
                district = ActionRpgDistrict.TOWN_PLAZA,
                testTagId = "world_npc_herbalist_lyra"
            ),
            WorldRpgNpc(
                id = "npc_haven_inn",
                name = "The Traveler's Rest",
                subtitle = "<Lodgings & Innkeeper>",
                x = 420f,
                y = 540f,
                icon = Icons.Rounded.Bed,
                accentColor = Color(0xFF81C784),
                hasQuest = false,
                actionLabel = "REST AT INN",
                district = ActionRpgDistrict.TOWN_PLAZA,
                testTagId = "world_npc_haven_inn"
            ),
            WorldRpgNpc(
                id = "npc_stable_sylas",
                name = "Sylas Greenfield",
                subtitle = "<Stable Master>",
                x = 790f,
                y = 670f,
                icon = Icons.Rounded.Pets,
                accentColor = EmeraldSage,
                hasQuest = false,
                actionLabel = "MOUNT STABLES",
                district = ActionRpgDistrict.WAYPOINT_STABLES,
                testTagId = "world_npc_stable_sylas"
            ),
            WorldRpgNpc(
                id = "npc_waypoint_monolith",
                name = "Ancient Waypoint",
                subtitle = "<Fast Travel Nexus>",
                x = 880f,
                y = 750f,
                icon = Icons.Rounded.Map,
                accentColor = AetherCyan,
                hasQuest = false,
                actionLabel = "WORLD MAP",
                district = ActionRpgDistrict.WAYPOINT_STABLES,
                testTagId = "world_npc_waypoint_monolith"
            ),
            WorldRpgNpc(
                id = "npc_rift_portal",
                name = "Aether Rift Breach",
                subtitle = "<Walkable Dungeon>",
                x = 220f,
                y = 800f,
                icon = Icons.Rounded.Explore,
                accentColor = AmethystArcane,
                hasQuest = false,
                actionLabel = "ENTER DUNGEON",
                district = ActionRpgDistrict.RIFT_EXPEDITIONS,
                testTagId = "world_npc_rift_portal"
            )
        )
    }

    // Resource Gathering Nodes
    val gatherNodes = remember {
        listOf(
            WorldGatherNode(
                id = "node_aether_bloom",
                name = "Aether Bloom",
                x = 360f,
                y = 350f,
                icon = Icons.Rounded.AutoAwesome,
                accentColor = AetherCyan,
                rewardGold = 15L,
                rewardAp = 25L,
                actionText = "GATHER HERB"
            ),
            WorldGatherNode(
                id = "node_star_iron",
                name = "Star-Iron Vein",
                x = 660f,
                y = 360f,
                icon = Icons.Rounded.Build,
                accentColor = GuildGold,
                rewardGold = 35L,
                rewardAp = 10L,
                actionText = "MINE ORE"
            ),
            WorldGatherNode(
                id = "node_celestial_lotus",
                name = "Celestial Lotus",
                x = 360f,
                y = 680f,
                icon = Icons.Rounded.Whatshot,
                accentColor = EmberCoral,
                rewardGold = 20L,
                rewardAp = 40L,
                actionText = "HARVEST LOTUS"
            )
        )
    }

    // Trigger NPC interaction
    fun interactWithNpc(npc: WorldRpgNpc) {
        when (npc.id) {
            "npc_captain_thorne" -> {
                if (surgeAlert) {
                    onPlaySfx(SoundEffectKind.HIT)
                    onLaunchSurge(SurgeIntensityTier.fromTier(townDefenseState.pendingSurgeTier))
                } else {
                    onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                    onOpenBastion(BastionDefenseTab.OVERVIEW)
                }
            }
            "npc_guild_liora" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onOpenGuild()
            }
            "npc_blacksmith_thorne" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onOpenArtisanShop(GameWorldCatalog.villagers.firstOrNull { it.id == "blacksmith_thorne" })
            }
            "npc_alchemist_corin" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onOpenArtisanShop(GameWorldCatalog.villagers.firstOrNull { it.id == "alchemist_corin" })
            }
            "npc_herbalist_lyra" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                val lyra = GameWorldCatalog.villagers.firstOrNull { it.id == "herbalist_lyra" }
                    ?: GameWorldCatalog.villagers.firstOrNull()
                    ?: return
                onOpenVillager(lyra)
            }
            "npc_haven_inn" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onRestAtLodgings()
            }
            "npc_stable_sylas" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onOpenWorldMap(WorldHubTab.STABLES)
            }
            "npc_waypoint_monolith" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                onOpenWorldMap(WorldHubTab.WORLD_MAP)
            }
            "npc_rift_portal" -> {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                activeWalkableDungeon = dungeonZones.firstOrNull()
            }
        }
    }

    fun performOpenWorldStrike() {
        onPlaySfx(SoundEffectKind.HIT)
        isAttacking = true
        val dmg = 24 + hero.level.toInt() * 6
        for (i in openWorldEnemies.indices) {
            val foe = openWorldEnemies[i]
            if (!foe.isAlive) continue
            val dx = foe.x - playerX
            val dy = foe.y - playerY
            val dist = sqrt(dx * dx + dy * dy)
            if (dist <= 105f) {
                val nextHp = (foe.hp - dmg).coerceAtLeast(0)
                if (nextHp <= 0) {
                    openWorldEnemies[i] = foe.copy(hp = 0, respawnTicksRemaining = if (lowGraphicsMode) 420 else 720, hitFlashTicks = 0)
                    onPlaySfx(SoundEffectKind.REWARD)
                    onGrantOpenWorldReward(foe.rewardGold, foe.rewardXp, "Defeated ${foe.name}")
                    floatingRewardText = "Slayed ${foe.name}! +${foe.rewardGold}G +${foe.rewardXp} XP"
                    if (targetedEnemyId == foe.id) targetedEnemyId = null
                } else {
                    openWorldEnemies[i] = foe.copy(hp = nextHp, hitFlashTicks = 6)
                    targetedEnemyId = foe.id
                    floatingRewardText = "-$dmg ${foe.name} (${nextHp}/${foe.maxHp})"
                }
            }
        }

        // Also strike hostile / monster actors in any active wild instance
        activeWildInstance?.let { inst ->
            var struckAny = false
            val updatedActors = inst.actors.map { actor ->
                if (!actor.isAlive || actor.rescued || !actor.faction.attacksPlayer) {
                    actor
                } else {
                    val dx = actor.x - playerX
                    val dy = actor.y - playerY
                    val dist = sqrt(dx * dx + dy * dy)
                    if (dist <= 108f) {
                        struckAny = true
                        val nextHp = (actor.hp - dmg).coerceAtLeast(0)
                        if (nextHp <= 0) {
                            onPlaySfx(SoundEffectKind.REWARD)
                            onGrantOpenWorldReward(12L, 14L, "Defeated ${actor.name}")
                            floatingRewardText = "Slayed ${actor.name}! +12G +14 XP"
                            if (targetedWildActorId == actor.id) targetedWildActorId = null
                            actor.copy(hp = 0, hitFlashTicks = 0)
                        } else {
                            targetedWildActorId = actor.id
                            floatingRewardText = "-$dmg ${actor.name} (${nextHp}/${actor.maxHp})"
                            actor.copy(hp = nextHp, hitFlashTicks = 6)
                        }
                    } else {
                        actor
                    }
                }
            }
            if (struckAny) {
                val updated = inst.copy(actors = updatedActors)
                val hostilesAlive = updated.actors.any { it.isAlive && it.faction.attacksPlayer }
                if (!hostilesAlive) {
                    when (updated.kind) {
                        WildEventKind.MONSTER_SKIRMISH,
                        WildEventKind.FACTION_CLASH -> {
                            finishWildInstance(
                                updated,
                                success = true,
                                message = "${updated.title} cleared! +${updated.rewardGold}G +${updated.rewardXp} XP"
                            )
                        }
                        WildEventKind.RESCUE_AMBUSH -> {
                            activeWildInstance = updated
                            floatingRewardText = "Ambush cleared! Reach the survivor!"
                        }
                        WildEventKind.WELLSPRING_GUARDIAN -> {
                            activeWildInstance = updated
                            floatingRewardText = "Guardians defeated! Claim the sacred wellspring!"
                        }
                        else -> activeWildInstance = updated
                    }
                } else {
                    activeWildInstance = updated
                }
            }
        }
    }

    // Primary Action Trigger (A button / Space / Enter)
    fun performPrimaryAction() {
        val activeNpc = targetedNpc
        val activeNode = targetedNode
        if (targetedEnemy != null) {
            performOpenWorldStrike()
        } else if (activeNpc != null) {
            interactWithNpc(activeNpc)
        } else if (activeNode != null) {
            if (activeGatheringNodeId == null) {
                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                activeGatheringNodeId = activeNode.id
            }
        } else {
            // Weapon Strike in Open Ground
            performOpenWorldStrike()
        }
    }

    // ── Continuous Walkable Physics & Game Loop ──────────────────────────────
    LaunchedEffect(joystickDx, joystickDy, targetWaypoint, isMounted, isSprinting, lowGraphicsMode) {
        val liteScale = if (lowGraphicsMode) 1.85f else 1.0f
        val baseSpeed = when {
            isSprinting -> 9.5f
            isMounted -> 8.0f
            else -> 5.0f
        } * liteScale
        val frameDelayMs = if (lowGraphicsMode) 33L else 16L

        while (true) {
            delay(frameDelayMs) // ~60fps standard, ~30fps on Android Lite
            var moved = false
            var moveDx = 0f
            var moveDy = 0f

            val currentWp = targetWaypoint
            if (joystickDx != 0f || joystickDy != 0f) {
                moveDx = joystickDx * baseSpeed
                moveDy = joystickDy * baseSpeed
                moved = true
                targetWaypoint = null
            } else if (currentWp != null) {
                val diffX = currentWp.x - playerX
                val diffY = currentWp.y - playerY
                val dist = sqrt(diffX * diffX + diffY * diffY)
                if (dist > 8f) {
                    val norm = baseSpeed / dist
                    moveDx = diffX * norm
                    moveDy = diffY * norm
                    moved = true
                } else {
                    targetWaypoint = null
                }
            }

            if (moved) {
                playerX = (playerX + moveDx).coerceIn(60f, 940f)
                playerY = (playerY + moveDy).coerceIn(120f, 920f)
                facingAngle = (atan2(moveDy, moveDx) * 180f / PI.toFloat() + 360f) % 360f
                stepCycle = (stepCycle + 0.35f) % (2f * PI.toFloat())
                isMoving = true

                // Companion follows smoothly behind
                val targetFollowX = playerX - cos(facingAngle * PI.toFloat() / 180f) * 45f
                val targetFollowY = playerY - sin(facingAngle * PI.toFloat() / 180f) * 45f
                companionX += (targetFollowX - companionX) * 0.14f
                companionY += (targetFollowY - companionY) * 0.14f
            } else {
                isMoving = false
            }

            // Proximity check for nearest NPC
            var nearestNpc: WorldRpgNpc? = null
            var minNpcDist = 88f
            for (npc in worldNpcs) {
                val dx = npc.x - playerX
                val dy = npc.y - playerY
                val d = sqrt(dx * dx + dy * dy)
                if (d < minNpcDist) {
                    minNpcDist = d
                    nearestNpc = npc
                }
            }
            targetedNpc = nearestNpc
            if (moved && nearestNpc != null) {
                selectedDistrict = nearestNpc.district
            }

            // Proximity check for nearest Gather Node
            var nearestNode: WorldGatherNode? = null
            var minNodeDist = 75f
            for (node in gatherNodes) {
                val dx = node.x - playerX
                val dy = node.y - playerY
                val d = sqrt(dx * dx + dy * dy)
                if (d < minNodeDist) {
                    minNodeDist = d
                    nearestNode = node
                }
            }
            targetedNode = nearestNode

            // Open-world enemy patrol, respawn, aggro & target proximity
            worldTick += 1
            var nearestEnemyId: String? = null
            var minEnemyDist = 110f
            for (i in openWorldEnemies.indices) {
                val foe = openWorldEnemies[i]
                if (foe.respawnTicksRemaining > 0) {
                    val rem = foe.respawnTicksRemaining - 1
                    openWorldEnemies[i] = if (rem <= 0) {
                        foe.copy(hp = foe.maxHp, x = foe.homeX, y = foe.homeY, respawnTicksRemaining = 0, attackCooldownTicks = 0, hitFlashTicks = 0)
                    } else {
                        foe.copy(respawnTicksRemaining = rem)
                    }
                    continue
                }
                val dx = playerX - foe.x
                val dy = playerY - foe.y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < minEnemyDist) {
                    minEnemyDist = dist
                    nearestEnemyId = foe.id
                }
                var nx = foe.x
                var ny = foe.y
                var cd = (foe.attackCooldownTicks - 1).coerceAtLeast(0)
                val flash = (foe.hitFlashTicks - 1).coerceAtLeast(0)
                val eSpeed = if (lowGraphicsMode) 2.2f else 1.5f
                if (dist <= foe.aggroRadius && dist > 46f) {
                    nx += (dx / dist) * eSpeed
                    ny += (dy / dist) * eSpeed
                } else if (animationsEnabled && dist > foe.aggroRadius) {
                    val ang = worldTick * 0.03f + i * 1.4f
                    val tx = foe.homeX + cos(ang) * foe.patrolRadius
                    val ty = foe.homeY + sin(ang * 0.7f) * (foe.patrolRadius * 0.5f)
                    nx += (tx - foe.x) * 0.03f
                    ny += (ty - foe.y) * 0.03f
                }
                if (dist <= 50f && cd == 0) {
                    cd = if (lowGraphicsMode) 55 else 85
                    val nextHp = heroWorldHp - foe.damage
                    if (nextHp <= 0) {
                        heroWorldHp = heroMaxHp
                        playerX = 500f
                        playerY = 520f
                        floatingRewardText = "Felled by ${foe.name}! Returned to Plaza."
                    } else {
                        heroWorldHp = nextHp
                        floatingRewardText = "${foe.name} struck you (-${foe.damage} HP)"
                    }
                }
                openWorldEnemies[i] = foe.copy(
                    x = nx.coerceIn(60f, 940f),
                    y = ny.coerceIn(130f, 920f),
                    attackCooldownTicks = cd,
                    hitFlashTicks = flash
                )
            }
            if (targetedEnemyId == null || openWorldEnemies.none { it.id == targetedEnemyId && it.isAlive }) {
                targetedEnemyId = nearestEnemyId
            }

            // ── Random Wilds Instances simulation (factions, rescues, weather, crates) ──
            val currentWild = activeWildInstance
            if (currentWild == null) {
                if (worldTick >= nextWildSpawnTick) {
                    spawnRandomWildEvent()
                }
            } else {
                // Mild wind push during severe weather
                if (currentWild.weather != WildWeatherType.NONE) {
                    playerX = (playerX + currentWild.weather.windX * 0.25f).coerceIn(60f, 940f)
                    playerY = (playerY + currentWild.weather.windY * 0.25f).coerceIn(120f, 920f)
                }

                // Faction-vs-faction / monster-vs-monster combat
                val pendingDamage = IntArray(currentWild.actors.size)
                val nextActors = currentWild.actors.mapIndexed { idx, actor ->
                    if (!actor.isAlive || actor.rescued || actor.faction == WildFaction.SURVIVOR) {
                        actor
                    } else {
                        var bestOtherIdx = -1
                        var bestOtherDist = Float.MAX_VALUE
                        for (j in currentWild.actors.indices) {
                            if (j == idx) continue
                            val other = currentWild.actors[j]
                            if (!other.isAlive || other.rescued) continue
                            if (!actor.faction.isHostileTo(other.faction)) continue
                            val ox = other.x - actor.x
                            val oy = other.y - actor.y
                            val od = sqrt(ox * ox + oy * oy)
                            if (od < bestOtherDist) {
                                bestOtherDist = od
                                bestOtherIdx = j
                            }
                        }

                        val pdx = playerX - actor.x
                        val pdy = playerY - actor.y
                        val pDist = sqrt(pdx * pdx + pdy * pdy)
                        val chasePlayer = actor.faction.attacksPlayer && (bestOtherIdx == -1 || pDist < bestOtherDist * 0.85f) && pDist <= 260f

                        var nx = actor.x
                        var ny = actor.y
                        var cd = (actor.attackCooldownTicks - 1).coerceAtLeast(0)
                        val flash = (actor.hitFlashTicks - 1).coerceAtLeast(0)
                        val speed = if (lowGraphicsMode) 1.6f else 1.15f

                        if (chasePlayer) {
                            if (pDist > 44f) {
                                nx += (pdx / pDist) * speed
                                ny += (pdy / pDist) * speed
                            }
                            if (pDist <= 48f && cd == 0) {
                                cd = if (lowGraphicsMode) 55 else 85
                                val nextHp = heroWorldHp - actor.damage
                                if (nextHp <= 0) {
                                    heroWorldHp = heroMaxHp
                                    playerX = 500f
                                    playerY = 520f
                                    floatingRewardText = "Felled by ${actor.name}! Returned to Plaza."
                                } else {
                                    heroWorldHp = nextHp
                                    floatingRewardText = "${actor.name} struck you (-${actor.damage} HP)"
                                }
                            }
                        } else if (bestOtherIdx != -1) {
                            val foe = currentWild.actors[bestOtherIdx]
                            val ox = foe.x - actor.x
                            val oy = foe.y - actor.y
                            if (bestOtherDist > 34f) {
                                nx += (ox / bestOtherDist) * speed
                                ny += (oy / bestOtherDist) * speed
                            } else if (cd == 0) {
                                cd = if (lowGraphicsMode) 50 else 75
                                pendingDamage[bestOtherIdx] += actor.damage
                            }
                        }

                        actor.copy(
                            x = nx.coerceIn(70f, 930f),
                            y = ny.coerceIn(135f, 910f),
                            attackCooldownTicks = cd,
                            hitFlashTicks = flash
                        )
                    }
                }.mapIndexed { idx, actor ->
                    val dmgTaken = pendingDamage[idx]
                    if (dmgTaken > 0 && actor.isAlive) {
                        actor.copy(hp = (actor.hp - dmgTaken).coerceAtLeast(0), hitFlashTicks = 4)
                    } else {
                        actor
                    }
                }

                // Auto-claim supply crates, treasure chests, cultivation fruit & unlocked wellsprings
                val anyHostileRemaining = nextActors.any { it.isAlive && it.faction.attacksPlayer }
                var crateGoldBonus = false
                val nextCrates = currentWild.crates.map { crate ->
                    if (crate.claimed) {
                        crate
                    } else if (crate.requiresGuardianClear && anyHostileRemaining) {
                        crate
                    } else {
                        val cdx = crate.x - playerX
                        val cdy = crate.y - playerY
                        if (sqrt(cdx * cdx + cdy * cdy) <= 72f) {
                            crateGoldBonus = true
                            onPlaySfx(SoundEffectKind.REWARD)
                            onGrantOpenWorldReward(crate.gold, crate.xp, crate.label)
                            if (crate.healsHero) {
                                heroWorldHp = heroMaxHp
                                floatingRewardText = "${crate.label}! Full HP +${crate.gold}G +${crate.xp} XP"
                            } else {
                                floatingRewardText = "Claimed ${crate.label}! +${crate.gold}G +${crate.xp} XP"
                            }
                            crate.copy(claimed = true)
                        } else {
                            crate
                        }
                    }
                }

                // Tick weather strike hazard rings
                var hazardTriggered = false
                val nextHazards = currentWild.hazards.mapIndexed { hIdx, hz ->
                    val rem = hz.ticksUntilStrike - 1
                    if (rem <= 0) {
                        hazardTriggered = true
                        val hdx = hz.x - playerX
                        val hdy = hz.y - playerY
                        if (sqrt(hdx * hdx + hdy * hdy) <= hz.radius) {
                            val nextHp = heroWorldHp - hz.damage
                            if (nextHp <= 0) {
                                heroWorldHp = heroMaxHp
                                playerX = 500f
                                playerY = 520f
                                floatingRewardText = "Struck by ${currentWild.weather.title}! Returned to Plaza."
                            } else {
                                heroWorldHp = nextHp
                                floatingRewardText = "${currentWild.weather.title} hazard (-${hz.damage} HP)"
                            }
                        }
                        if (currentWild.weather != WildWeatherType.NONE) {
                            val rx = 180f + ((worldTick * 73 + hIdx * 191 + wildEventSeed * 41) % 640)
                            val ry = 210f + ((worldTick * 59 + hIdx * 149 + wildEventSeed * 37) % 580)
                            hz.copy(x = rx, y = ry, ticksUntilStrike = hz.maxTicks)
                        } else {
                            hz.copy(ticksUntilStrike = hz.maxTicks)
                        }
                    } else {
                        hz.copy(ticksUntilStrike = rem)
                    }
                }

                val nextTicks = currentWild.remainingTicks - 1
                val updatedWild = currentWild.copy(
                    remainingTicks = nextTicks.coerceAtLeast(0),
                    actors = nextActors,
                    crates = nextCrates,
                    hazards = nextHazards
                )

                val hostilesAlive = updatedWild.actors.any { it.isAlive && it.faction.attacksPlayer }
                val survivor = updatedWild.actors.firstOrNull { it.faction == WildFaction.SURVIVOR && !it.rescued }
                val survivorNear = survivor != null && run {
                    val sdx = survivor.x - playerX
                    val sdy = survivor.y - playerY
                    sqrt(sdx * sdx + sdy * sdy) <= 85f
                }

                when {
                    updatedWild.kind == WildEventKind.RESCUE_AMBUSH && !hostilesAlive && survivorNear -> {
                        finishWildInstance(
                            updatedWild,
                            success = true,
                            message = "Rescued ${survivor.name}! +${updatedWild.rewardGold}G +${updatedWild.rewardXp} XP"
                        )
                    }
                    (updatedWild.kind == WildEventKind.SUPPLY_CONVOY ||
                        updatedWild.kind == WildEventKind.TREASURE_DROP ||
                        updatedWild.kind == WildEventKind.CULTIVATION_FRUIT ||
                        updatedWild.kind == WildEventKind.WELLSPRING_GUARDIAN) &&
                        updatedWild.crates.isNotEmpty() && updatedWild.crates.all { it.claimed } -> {
                        val completeLabel = when (updatedWild.kind) {
                            WildEventKind.TREASURE_DROP -> "Treasure claimed!"
                            WildEventKind.CULTIVATION_FRUIT -> "Cultivation fruit harvested!"
                            WildEventKind.WELLSPRING_GUARDIAN -> "Wellspring purified!"
                            else -> "Convoy salvaged!"
                        }
                        finishWildInstance(
                            updatedWild,
                            success = true,
                            message = "$completeLabel +${updatedWild.rewardGold}G +${updatedWild.rewardXp} XP"
                        )
                    }
                    (updatedWild.kind == WildEventKind.MONSTER_SKIRMISH || updatedWild.kind == WildEventKind.FACTION_CLASH) && !hostilesAlive -> {
                        finishWildInstance(
                            updatedWild,
                            success = true,
                            message = "${updatedWild.title} resolved! +${updatedWild.rewardGold}G +${updatedWild.rewardXp} XP"
                        )
                    }
                    nextTicks <= 0 -> {
                        val survivedWin = updatedWild.kind == WildEventKind.SURVIVE_HORDE || updatedWild.kind == WildEventKind.BAD_WEATHER
                        finishWildInstance(
                            updatedWild,
                            success = survivedWin,
                            message = if (survivedWin) {
                                "Survived ${updatedWild.title}! +${updatedWild.rewardGold}G +${updatedWild.rewardXp} XP"
                            } else {
                                "${updatedWild.title} faded away."
                            }
                        )
                    }
                    else -> {
                        if (!lowGraphicsMode || crateGoldBonus || hazardTriggered || worldTick % 2 == 0) {
                            activeWildInstance = updatedWild
                        }
                    }
                }
            }
        }
    }

    // Gathering Cast Bar Timer
    LaunchedEffect(activeGatheringNodeId) {
        if (activeGatheringNodeId != null) {
            gatheringProgress = 0f
            while (gatheringProgress < 1f) {
                delay(30)
                gatheringProgress += 0.04f
            }
            // Gather Completed
            val gatheredNode = gatherNodes.firstOrNull { it.id == activeGatheringNodeId }
            if (gatheredNode != null) {
                onPlaySfx(SoundEffectKind.REWARD)
                onGrantOpenWorldReward(gatheredNode.rewardGold, 10L, "Harvested ${gatheredNode.name}")
                floatingRewardText = "+${gatheredNode.rewardGold}G  +${gatheredNode.rewardAp}AP (${gatheredNode.name})!"
            }
            activeGatheringNodeId = null
            gatheringProgress = 0f
        }
    }

    // Clear floating text after delay
    LaunchedEffect(floatingRewardText) {
        if (floatingRewardText != null) {
            delay(2400)
            floatingRewardText = null
        }
    }

    LaunchedEffect(isAttacking) {
        if (isAttacking) {
            delay(280)
            isAttacking = false
        }
    }

    // Auto-focus keyboard for Android PC / ChromeOS
    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    // ── Responsive Layout & Scale Measurements ────────────────────────────────
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("action_rpg_world_stage")
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { keyEvent ->
                // Support keyboard on Android PC / ChromeOS (WASD, Arrows, Space)
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.W, Key.DirectionUp -> { joystickDy = -1f; true }
                        Key.S, Key.DirectionDown -> { joystickDy = 1f; true }
                        Key.A, Key.DirectionLeft -> { joystickDx = -1f; true }
                        Key.D, Key.DirectionRight -> { joystickDx = 1f; true }
                        Key.Spacebar, Key.Enter -> { performPrimaryAction(); true }
                        Key.ShiftLeft, Key.ShiftRight -> { isSprinting = !isSprinting; true }
                        Key.M -> { onOpenWorldMap(WorldHubTab.WORLD_MAP); true }
                        Key.B -> { onOpenBastion(BastionDefenseTab.OVERVIEW); true }
                        Key.G -> { onOpenGuild(); true }
                        else -> false
                    }
                } else if (keyEvent.type == KeyEventType.KeyUp) {
                    when (keyEvent.key) {
                        Key.W, Key.DirectionUp, Key.S, Key.DirectionDown -> { joystickDy = 0f; true }
                        Key.A, Key.DirectionLeft, Key.D, Key.DirectionRight -> { joystickDx = 0f; true }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        val screenW = maxWidth
        val screenH = maxHeight
        val screenWidthPx = constraints.maxWidth.toFloat()
        val screenHeightPx = constraints.maxHeight.toFloat()
        val isLandscape = screenW > screenH
        val isNarrowPhone = screenW < 420.dp && !isLandscape
        val isShortLandscapePhone = isLandscape && screenH < 420.dp
        val isTabletOrPc = (screenW >= 600.dp && screenH >= 600.dp) || (isLandscape && screenW >= 840.dp)

        // Dynamic element sizes matching screen form factors
        val joystickSize = when {
            isShortLandscapePhone -> 94.dp
            isNarrowPhone -> 100.dp
            isTabletOrPc -> 130.dp
            else -> 112.dp
        }
        val joystickKnobSize = when {
            isShortLandscapePhone -> 38.dp
            isNarrowPhone -> 40.dp
            isTabletOrPc -> 50.dp
            else -> 44.dp
        }
        val primaryActionSize = when {
            isShortLandscapePhone -> 54.dp
            isNarrowPhone -> 58.dp
            isTabletOrPc -> 72.dp
            else -> 64.dp
        }
        val auxButtonSize = when {
            isShortLandscapePhone -> 42.dp
            isNarrowPhone -> 44.dp
            isTabletOrPc -> 52.dp
            else -> 48.dp
        }
        val playerAvatarSize = when {
            isShortLandscapePhone -> 36.dp
            isNarrowPhone -> 38.dp
            isTabletOrPc -> 50.dp
            else -> 44.dp
        }
        val minimapSize = when {
            isShortLandscapePhone -> 44.dp
            isNarrowPhone -> 48.dp
            isTabletOrPc -> 62.dp
            else -> 52.dp
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // ── 1. The Walkable World Map Canvas ───────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(skyGradient)
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->
                            // Set waypoint in normalized coordinates (0..1000)
                            val canvasW = size.width.toFloat()
                            val canvasH = size.height.toFloat()
                            if (canvasW > 0 && canvasH > 0) {
                                val destX = (tapOffset.x / canvasW) * 1000f
                                val destY = (tapOffset.y / canvasH) * 1000f
                                targetWaypoint = Offset(destX, destY)
                            }
                        }
                    }
            ) {
                // Background Painted Town Vista
                Image(
                    painter = painterResource(id = R.drawable.img_town_evolving_1797824842905),
                    contentDescription = "Oakhaven Action RPG World Ground",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Living Town Map Drawing Layer (Paths, Fountain, Walls, NPCs, Nodes, Player, Companion)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cw = size.width
                    val ch = size.height
                    fun toScreenX(mapX: Float) = (mapX / 1000f) * cw
                    fun toScreenY(mapY: Float) = (mapY / 1000f) * ch

                    // 1. Cobblestone Roads & Crossroads
                    val pathRoad = Path().apply {
                        // North-South thoroughfare
                        moveTo(toScreenX(500f), toScreenY(120f))
                        lineTo(toScreenX(500f), toScreenY(900f))
                        // East-West thoroughfare
                        moveTo(toScreenX(160f), toScreenY(520f))
                        lineTo(toScreenX(860f), toScreenY(520f))
                        // Diagonal road to Stables
                        moveTo(toScreenX(500f), toScreenY(520f))
                        lineTo(toScreenX(840f), toScreenY(720f))
                        // Diagonal road to Guildhall
                        moveTo(toScreenX(500f), toScreenY(350f))
                        lineTo(toScreenX(800f), toScreenY(240f))
                        // Diagonal road to Rift Breach
                        moveTo(toScreenX(500f), toScreenY(520f))
                        lineTo(toScreenX(220f), toScreenY(800f))
                    }
                    drawPath(
                        path = pathRoad,
                        color = Color(0xFF4A3E36).copy(alpha = 0.55f),
                        style = Stroke(width = 34.dp.toPx())
                    )
                    drawPath(
                        path = pathRoad,
                        color = GuildGold.copy(alpha = 0.20f),
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // 2. Central Plaza Cobblestone Ring & Fountain
                    val plazaCenterX = toScreenX(500f)
                    val plazaCenterY = toScreenY(520f)
                    drawCircle(
                        color = Color(0xFF2E2620).copy(alpha = 0.65f),
                        radius = 48.dp.toPx(),
                        center = Offset(plazaCenterX, plazaCenterY)
                    )
                    drawCircle(
                        color = GuildGold.copy(alpha = 0.40f),
                        radius = 48.dp.toPx(),
                        center = Offset(plazaCenterX, plazaCenterY),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Fountain Water
                    drawCircle(
                        color = AetherCyan.copy(alpha = 0.45f + ambientPulse * 0.15f),
                        radius = 22.dp.toPx(),
                        center = Offset(plazaCenterX, plazaCenterY)
                    )

                    // 3. North Citadel Bastion Wall Ramparts
                    val wallLeft = toScreenX(240f)
                    val wallRight = toScreenX(760f)
                    val wallY = toScreenY(150f)
                    drawLine(
                        color = if (surgeAlert) EmberCoral else Color(0xFF6B6560),
                        start = Offset(wallLeft, wallY),
                        end = Offset(wallRight, wallY),
                        strokeWidth = 14.dp.toPx()
                    )
                    // Defense Towers
                    listOf(wallLeft, toScreenX(420f), toScreenX(580f), wallRight).forEach { towerX ->
                        drawCircle(
                            color = if (surgeAlert) EmberCoral.copy(alpha = 0.85f) else GuildGold.copy(alpha = 0.85f),
                            radius = 9.dp.toPx(),
                            center = Offset(towerX, wallY)
                        )
                    }

                    // 4. Aether Rift Swirl (South-West)
                    val riftX = toScreenX(220f)
                    val riftY = toScreenY(800f)
                    drawCircle(
                        color = AmethystArcane.copy(alpha = 0.35f + ambientPulse * 0.2f),
                        radius = 32.dp.toPx(),
                        center = Offset(riftX, riftY)
                    )
                    drawCircle(
                        color = Color(0xFFB388FF),
                        radius = (22f + ambientPulse * 8f).dp.toPx(),
                        center = Offset(riftX, riftY),
                        style = Stroke(width = 3.dp.toPx())
                    )

                    // 5. Waypoint Beacon Glowing Ring (South-East)
                    val wpX = toScreenX(880f)
                    val wpY = toScreenY(750f)
                    drawCircle(
                        color = AetherCyan.copy(alpha = 0.25f + ambientPulse * 0.15f),
                        radius = 26.dp.toPx(),
                        center = Offset(wpX, wpY)
                    )

                    // 6. Target Waypoint Tap Ring
                    targetWaypoint?.let { wp ->
                        val twX = toScreenX(wp.x)
                        val twY = toScreenY(wp.y)
                        drawCircle(
                            color = EmeraldSage.copy(alpha = 0.35f + ambientPulse * 0.2f),
                            radius = 18.dp.toPx(),
                            center = Offset(twX, twY)
                        )
                        drawCircle(
                            color = EmeraldSage,
                            radius = 18.dp.toPx(),
                            center = Offset(twX, twY),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // 7. Weapon Slash Arc Effect
                    if (isAttacking) {
                        val px = toScreenX(playerX)
                        val py = toScreenY(playerY)
                        val rad = facingAngle * PI.toFloat() / 180f
                        val slashRadius = 38.dp.toPx()
                        val arcPath = Path().apply {
                            val startAngle = rad - 0.7f
                            val endAngle = rad + 0.7f
                            moveTo(px, py)
                            arcTo(
                                androidx.compose.ui.geometry.Rect(
                                    px - slashRadius, py - slashRadius,
                                    px + slashRadius, py + slashRadius
                                ),
                                startAngleDegrees = (startAngle * 180f / PI.toFloat()),
                                sweepAngleDegrees = 80f,
                                forceMoveTo = false
                            )
                            close()
                        }
                        drawPath(
                            path = arcPath,
                            brush = Brush.radialGradient(
                                colors = listOf(GuildGold, AetherCyan, Color.Transparent),
                                center = Offset(px, py),
                                radius = slashRadius
                            )
                        )
                    }
                }

                // ── 2. Interactive Gatherable Nodes Placed in World ────────────
                gatherNodes.forEach { node ->
                    val isTargeted = targetedNode?.id == node.id

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((node.x / 1000f) * screenWidthPx).roundToInt() - 18.dp.roundToPx(),
                                    y = ((node.y / 1000f) * screenHeightPx).roundToInt() - 18.dp.roundToPx()
                                )
                            }
                            .clickable {
                                targetWaypoint = Offset(node.x, node.y)
                                if (targetedNode?.id == node.id && activeGatheringNodeId == null) {
                                    activeGatheringNodeId = node.id
                                    onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                }
                            }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                color = if (isTargeted) node.accentColor.copy(alpha = 0.35f) else ObsidianBg.copy(alpha = 0.85f),
                                shape = CircleShape,
                                border = BorderStroke(
                                    if (isTargeted) 2.dp else 1.dp,
                                    if (isTargeted) node.accentColor else ObsidianOutline
                                ),
                                modifier = Modifier.size(if (isShortLandscapePhone) 30.dp else 34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = node.icon,
                                        contentDescription = node.name,
                                        tint = node.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (!isShortLandscapePhone) {
                                Surface(
                                    color = ObsidianBg.copy(alpha = 0.90f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(0.5.dp, node.accentColor.copy(alpha = 0.5f)),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Text(
                                        text = node.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = if (isTargeted) GuildGold else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ── 3. Live NPCs Placed on the World Map ───────────────────────
                worldNpcs.forEach { npc ->
                    val isTargeted = targetedNpc?.id == npc.id

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((npc.x / 1000f) * screenWidthPx).roundToInt() - 28.dp.roundToPx(),
                                    y = ((npc.y / 1000f) * screenHeightPx).roundToInt() - (if (isShortLandscapePhone) 36.dp else 46.dp).roundToPx()
                                )
                            }
                            .clickable {
                                targetWaypoint = Offset(npc.x, npc.y)
                                interactWithNpc(npc)
                            }
                            .testTag(npc.testTagId)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (npc.hasQuest) {
                                Surface(
                                    color = if (npc.id == "npc_captain_thorne" && surgeAlert) EmberCoral else GuildGold,
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier
                                        .padding(bottom = 2.dp)
                                        .shadow(4.dp, CircleShape)
                                ) {
                                    Text(
                                        text = "!",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp
                                        ),
                                        color = ObsidianBg,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }

                            // NPC Avatar Frame with Target Ring
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(if (isShortLandscapePhone) 38.dp else 44.dp)
                            ) {
                                if (isTargeted) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            color = GuildGold.copy(alpha = 0.35f + ambientPulse * 0.25f),
                                            radius = size.minDimension / 2f
                                        )
                                        drawCircle(
                                            color = GuildGold,
                                            radius = size.minDimension / 2f,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                    }
                                }

                                Surface(
                                    color = ObsidianBg,
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        if (isTargeted) 2.dp else 1.dp,
                                        if (isTargeted) npc.accentColor else ObsidianOutline
                                    ),
                                    modifier = Modifier.size(if (isShortLandscapePhone) 32.dp else 38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = npc.icon,
                                            contentDescription = npc.name,
                                            tint = npc.accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            // Overhead Nameplate & Title
                            Surface(
                                color = ObsidianBg.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.5.dp, if (isTargeted) GuildGold else ObsidianOutline),
                                modifier = Modifier.padding(top = 1.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = npc.name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = if (isShortLandscapePhone) 8.sp else 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isTargeted) GuildGold else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    if (!isShortLandscapePhone) {
                                        Text(
                                            text = npc.subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                            color = npc.accentColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 3b. Open-World Roaming Enemies ─────────────────────────────
                openWorldEnemies.filter { it.isAlive }.forEach { foe ->
                    val isEnemyTarget = foe.id == targetedEnemyId
                    val enemyColor = if (foe.hitFlashTicks > 0) Color.White else Color(foe.accentHex)
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((foe.x / 1000f) * screenWidthPx).roundToInt() - 20.dp.roundToPx(),
                                    y = ((foe.y / 1000f) * screenHeightPx).roundToInt() - 24.dp.roundToPx()
                                )
                            }
                            .clickable {
                                targetedEnemyId = foe.id
                                targetWaypoint = Offset(foe.x, foe.y)
                                val d = sqrt((foe.x - playerX) * (foe.x - playerX) + (foe.y - playerY) * (foe.y - playerY))
                                if (d <= 105f) performOpenWorldStrike()
                            }
                            .testTag("open_world_enemy_${foe.id}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LinearProgressIndicator(
                                progress = { (foe.hp.toFloat() / foe.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .width(36.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = EmberCoral,
                                trackColor = ObsidianBg
                            )
                            Surface(
                                color = if (isEnemyTarget) enemyColor.copy(alpha = 0.35f) else ObsidianBg.copy(alpha = 0.90f),
                                shape = CircleShape,
                                border = BorderStroke(if (isEnemyTarget) 2.dp else 1.2.dp, if (isEnemyTarget) GuildGold else enemyColor),
                                modifier = Modifier.size(if (isShortLandscapePhone) 28.dp else 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = foe.name,
                                        tint = enemyColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            if (!isShortLandscapePhone) {
                                Surface(
                                    color = ObsidianBg.copy(alpha = 0.90f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.padding(top = 1.dp)
                                ) {
                                    Text(
                                        text = "${foe.name} Lv.${foe.level}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                        color = enemyColor,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ── 3c. Random Wild Instance Weather, Hazards & Actors ──────────
                WildWeatherAndHazardsLayer(
                    instance = activeWildInstance,
                    worldTick = worldTick,
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = lowGraphicsMode
                )
                WildInstanceEntitiesLayer(
                    instance = activeWildInstance,
                    screenWidthPx = screenWidthPx,
                    screenHeightPx = screenHeightPx,
                    isShortLandscapePhone = isShortLandscapePhone,
                    targetedActorId = targetedWildActorId,
                    onTapActor = { actor ->
                        targetWaypoint = Offset(actor.x, actor.y)
                        val dist = sqrt((actor.x - playerX) * (actor.x - playerX) + (actor.y - playerY) * (actor.y - playerY))
                        when (actor.faction) {
                            WildFaction.SURVIVOR -> {
                                val inst = activeWildInstance
                                if (inst != null && inst.actors.none { it.isAlive && it.faction.attacksPlayer } && dist <= 115f) {
                                    finishWildInstance(
                                        inst,
                                        success = true,
                                        message = "Rescued ${actor.name}! +${inst.rewardGold}G +${inst.rewardXp} XP"
                                    )
                                } else {
                                    floatingRewardText = "Clear ambushers to rescue ${actor.name}!"
                                }
                            }
                            WildFaction.ALLIED_GUARD -> {
                                floatingRewardText = "Ally: ${actor.name} (${actor.hp}/${actor.maxHp})"
                            }
                            else -> {
                                targetedWildActorId = actor.id
                                if (dist <= 115f) performOpenWorldStrike()
                            }
                        }
                    },
                    onTapCrate = { crate ->
                        targetWaypoint = Offset(crate.x, crate.y)
                        val inst = activeWildInstance ?: return@WildInstanceEntitiesLayer
                        if (crate.requiresGuardianClear && inst.actors.any { it.isAlive && it.faction.attacksPlayer }) {
                            floatingRewardText = "Defeat the guardian to unlock ${crate.label}!"
                            return@WildInstanceEntitiesLayer
                        }
                        val dist = sqrt((crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY))
                        if (dist <= 105f && !crate.claimed) {
                            onPlaySfx(SoundEffectKind.REWARD)
                            onGrantOpenWorldReward(crate.gold, crate.xp, crate.label)
                            if (crate.healsHero) heroWorldHp = heroMaxHp
                            val updated = inst.copy(crates = inst.crates.map { if (it.id == crate.id) it.copy(claimed = true) else it })
                            if (updated.crates.all { it.claimed }) {
                                val doneText = when (updated.kind) {
                                    WildEventKind.TREASURE_DROP -> "Treasure claimed!"
                                    WildEventKind.CULTIVATION_FRUIT -> "Spirit fruit harvested! Full HP"
                                    WildEventKind.WELLSPRING_GUARDIAN -> "Wellspring purified! Full HP"
                                    else -> "Convoy salvaged!"
                                }
                                finishWildInstance(updated, true, "$doneText +${updated.rewardGold}G +${updated.rewardXp} XP")
                            } else {
                                activeWildInstance = updated
                                floatingRewardText = if (crate.healsHero) {
                                    "${crate.label}! Full HP +${crate.gold}G +${crate.xp} XP"
                                } else {
                                    "Claimed ${crate.label}! +${crate.gold}G +${crate.xp} XP"
                                }
                            }
                        }
                    }
                )

                // ── 4. Active Companion Follower (Pet) ─────────────────────────
                if (activeCreature != null) {
                    val compBob = if (isMoving) sin(stepCycle * 1.5f) * 3f else sin(ambientPulse * 6.28f) * 2f
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = ((companionX / 1000f) * screenWidthPx).roundToInt() - 14.dp.roundToPx(),
                                    y = ((companionY / 1000f) * screenHeightPx).roundToInt() - 14.dp.roundToPx() + compBob.dp.roundToPx()
                                )
                            }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = EmeraldSage.copy(alpha = 0.25f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, EmeraldSage),
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = activeCreature.customName,
                                        tint = EmeraldSage,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = activeCreature.customName,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                color = EmeraldSage,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // ── 5. The Player Hero Avatar (Walkable Character) ─────────────
                val heroBob = if (isMoving) sin(stepCycle) * 3f else 0f
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = ((playerX / 1000f) * screenWidthPx).roundToInt() - 28.dp.roundToPx(),
                                y = ((playerY / 1000f) * screenHeightPx).roundToInt() - 32.dp.roundToPx() + heroBob.dp.roundToPx()
                            )
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.90f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, GuildGold.copy(alpha = 0.8f)),
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                if (isMounted) {
                                    Icon(
                                        imageVector = Icons.Rounded.Pets,
                                        contentDescription = "Mounted",
                                        tint = EmeraldSage,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Text(
                                    text = hero.heroName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (isShortLandscapePhone) 8.sp else 9.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = GuildGold
                                )
                                Text(
                                    text = "Lv.${hero.level}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = AetherCyan
                                )
                            }
                        }

                        // Avatar Portrait with Leyline Aura
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(if (isShortLandscapePhone) 48.dp else 56.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = if (isSprinting) EmberCoral else if (isMounted) EmeraldSage else GuildGold.copy(alpha = 0.35f + ambientPulse * 0.15f),
                                    radius = size.minDimension / 2f
                                )
                                drawCircle(
                                    color = if (isSprinting) EmberCoral else if (isMounted) EmeraldSage else GuildGold,
                                    radius = size.minDimension / 2f,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }

                            HeroPortraitAvatarFromDna(
                                dna = heroDna,
                                size = if (isShortLandscapePhone) 40.dp else 46.dp,
                                lowGraphicsMode = lowGraphicsMode,
                                showBadges = false
                            )
                        }
                    }
                }

                // ── 6. Gathering Cast Bar Floating Overlay ─────────────────────
                if (activeGatheringNodeId != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 50.dp)
                    ) {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GuildGold),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Harvesting Resource...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                                LinearProgressIndicator(
                                    progress = { gatheringProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = GuildGold,
                                    trackColor = ObsidianSurface
                                )
                            }
                        }
                    }
                }

                // Floating Reward Text
                if (floatingRewardText != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(bottom = 90.dp)
                    ) {
                        Surface(
                            color = GuildGold,
                            shape = RoundedCornerShape(8.dp),
                            shadowElevation = 8.dp
                        ) {
                            Text(
                                text = floatingRewardText.orEmpty(),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianBg,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // ── 7. Top HUD: WoW Player Unit Frame, Target Unit Frame & Minimap ───
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // WoW Style Player Unit Frame (Top-Left)
                Surface(
                    color = ObsidianBg.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, GuildGold.copy(alpha = 0.8f)),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HeroPortraitAvatarFromDna(
                            dna = heroDna,
                            size = playerAvatarSize,
                            lowGraphicsMode = lowGraphicsMode,
                            showBadges = false
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = hero.heroName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GuildGold
                                )
                                Surface(
                                    color = GuildGold.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(3.dp)
                                ) {
                                    Text(
                                        text = "Lv.${hero.level} ${hero.heroClassEnum().displayName}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                        color = GuildGold,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            // HP & AP
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "HP $heroWorldHp/$heroMaxHp",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = EmberCoral,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "AP ${hero.ap}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = AetherCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${hero.gold}G",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = GuildGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (isMounted || isSprinting) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (isMounted) {
                                        Text("🐎 Mounted", style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp), color = EmeraldSage)
                                    }
                                    if (isSprinting) {
                                        Text("💨 Dash", style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp), color = EmberCoral)
                                    }
                                }
                            }
                        }
                    }
                }

                // WoW Style Target Unit Frame (Top-Center)
                val frameNpc = targetedNpc
                if (frameNpc != null && !isNarrowPhone) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, frameNpc.accentColor),
                        shadowElevation = 5.dp,
                        modifier = Modifier.clickable { interactWithNpc(frameNpc) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(frameNpc.accentColor.copy(alpha = 0.25f))
                            ) {
                                Icon(
                                    imageVector = frameNpc.icon,
                                    contentDescription = frameNpc.name,
                                    tint = frameNpc.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = frameNpc.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GuildGold,
                                    maxLines = 1
                                )
                                Text(
                                    text = frameNpc.subtitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = frameNpc.accentColor,
                                    maxLines = 1
                                )
                            }
                            Button(
                                onClick = { interactWithNpc(frameNpc) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = frameNpc.accentColor,
                                    contentColor = ObsidianBg
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    text = frameNpc.actionLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                // Top-Right Minimap, Codex View Switcher & Time Clock
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Switch to Classic Codex Directory Button
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clickable {
                                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                onSwitchToDirectoryCodex()
                            }
                            .testTag("switch_to_directory_codex")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ViewList, contentDescription = "Codex", tint = AetherCyan, modifier = Modifier.size(14.dp))
                            Text("Codex", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = AetherCyan)
                        }
                    }

                    // Pass Time Dial
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier
                            .clickable {
                                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                onAdvanceDayPhase()
                            }
                            .testTag("advance_time_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = "Pass Time", tint = GuildGold, modifier = Modifier.size(13.dp))
                            Text(dayPhase.displayName, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GuildGold)
                        }
                    }

                    // Minimap Radar Pip Widget
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.90f),
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, GuildGold),
                        modifier = Modifier
                            .size(minimapSize)
                            .clickable { showTacticalDrawer = !showTacticalDrawer }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            if (r <= 1f || size.width <= 1f || size.height <= 1f) return@Canvas
                            drawCircle(color = ObsidianSurfaceHigh, radius = r)
                            drawCircle(color = GuildGold.copy(alpha = 0.4f), radius = r * 0.6f, style = Stroke(1.dp.toPx()))

                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            drawCircle(color = GuildGold, radius = 2.5.dp.toPx(), center = Offset(cx, cy))

                            val pad = 3.dp.toPx().coerceAtMost(r * 0.5f)
                            val minX = cx - r + pad
                            val maxX = cx + r - pad
                            val minY = cy - r + pad
                            val maxY = cy + r - pad
                            if (minX > maxX || minY > maxY) return@Canvas
                            fun clampBlip(x: Float, y: Float): Offset = Offset(
                                x.takeIf { it.isFinite() }?.coerceIn(minX, maxX) ?: cx,
                                y.takeIf { it.isFinite() }?.coerceIn(minY, maxY) ?: cy
                            )

                            worldNpcs.forEach { npc ->
                                val blipX = cx + ((npc.x - playerX) / 1000f) * (r * 1.5f)
                                val blipY = cy + ((npc.y - playerY) / 1000f) * (r * 1.5f)
                                drawCircle(
                                    color = npc.accentColor,
                                    radius = 2.dp.toPx(),
                                    center = clampBlip(blipX, blipY)
                                )
                            }
                            openWorldEnemies.filter { it.isAlive }.forEach { foe ->
                                val bx = cx + ((foe.x - playerX) / 1000f) * (r * 1.5f)
                                val by = cy + ((foe.y - playerY) / 1000f) * (r * 1.5f)
                                drawCircle(
                                    color = EmberCoral,
                                    radius = 2.2.dp.toPx(),
                                    center = clampBlip(bx, by)
                                )
                            }
                            activeWildInstance?.let { wild ->
                                wild.crates.filter { !it.claimed }.forEach { crate ->
                                    val bx = cx + ((crate.x - playerX) / 1000f) * (r * 1.5f)
                                    val by = cy + ((crate.y - playerY) / 1000f) * (r * 1.5f)
                                    val nodeBlip = when (crate.kind) {
                                        WildNodeKind.CULTIVATION_FRUIT -> EmeraldSage
                                        WildNodeKind.WELLSPRING -> AetherCyan
                                        else -> GuildGold
                                    }
                                    drawCircle(
                                        color = nodeBlip,
                                        radius = if (crate.kind == WildNodeKind.WELLSPRING) 3.dp.toPx() else 2.2.dp.toPx(),
                                        center = clampBlip(bx, by)
                                    )
                                }
                                wild.actors.filter { it.isAlive && !it.rescued }.forEach { actor ->
                                    val bx = cx + ((actor.x - playerX) / 1000f) * (r * 1.5f)
                                    val by = cy + ((actor.y - playerY) / 1000f) * (r * 1.5f)
                                    val blipColor = when (actor.faction) {
                                        WildFaction.ALLIED_GUARD -> AetherCyan
                                        WildFaction.SURVIVOR -> GuildGold
                                        else -> EmberCoral
                                    }
                                    drawCircle(
                                        color = blipColor,
                                        radius = 2.4.dp.toPx(),
                                        center = clampBlip(bx, by)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 7b. Live Quest Tracker (Completed Quests ONLY, Nowhere Else) ────
            LiveQuestTrackerOverlay(
                completedQuestTitles = completedQuestTitles,
                expanded = trackerExpanded,
                onToggleExpanded = { trackerExpanded = !trackerExpanded },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(top = if (isShortLandscapePhone) 54.dp else 66.dp, end = 10.dp)
            )

            // ── 7c. Random Wild Instance Banner / Trigger Button ────────────────
            WildInstanceHudCard(
                instance = activeWildInstance,
                onTriggerRandomEvent = { spawnRandomWildEvent() },
                onDismissEvent = {
                    activeWildInstance = null
                    targetedWildActorId = null
                    nextWildSpawnTick = worldTick + 1600
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(top = if (isShortLandscapePhone) 54.dp else 66.dp, start = 10.dp)
            )

            // ── 8. Bottom Virtual Joystick (Left) & Action Bar (Right) ───────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // On-Screen Virtual Analog Thumbstick (Touch & Move)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(joystickSize)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.82f))
                        .border(BorderStroke(1.5.dp, GuildGold.copy(alpha = 0.6f)), CircleShape)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val rad = size.width / 2f
                                    val dx = (offset.x - rad) / rad
                                    val dy = (offset.y - rad) / rad
                                    val len = sqrt(dx * dx + dy * dy)
                                    if (len > 0.05f) {
                                        val norm = if (len > 1f) 1f / len else 1f
                                        joystickDx = dx * norm
                                        joystickDy = dy * norm
                                    }
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val rad = size.width / 2f
                                    val curX = (joystickDx * rad) + dragAmount.x
                                    val curY = (joystickDy * rad) + dragAmount.y
                                    val dx = curX / rad
                                    val dy = curY / rad
                                    val len = sqrt(dx * dx + dy * dy)
                                    val norm = if (len > 1f) 1f / len else 1f
                                    joystickDx = dx * norm
                                    joystickDy = dy * norm
                                },
                                onDragEnd = {
                                    joystickDx = 0f
                                    joystickDy = 0f
                                },
                                onDragCancel = {
                                    joystickDx = 0f
                                    joystickDy = 0f
                                }
                            )
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NearMe,
                        contentDescription = "Joystick",
                        tint = GuildGold.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )

                    // Movable Joystick Thumb Knob
                    val knobOffsetXDp = (joystickDx * (joystickSize.value * 0.28f)).dp
                    val knobOffsetYDp = (joystickDy * (joystickSize.value * 0.28f)).dp
                    Surface(
                        color = GuildGold,
                        shape = CircleShape,
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, ObsidianBg),
                        modifier = Modifier
                            .size(joystickKnobSize)
                            .offset(x = knobOffsetXDp, y = knobOffsetYDp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.DirectionsRun,
                                contentDescription = "Run",
                                tint = ObsidianBg,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // WoW Style Action Buttons (Right)
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mount Toggle Button [🐎]
                    Surface(
                        color = if (isMounted) EmeraldSage else ObsidianBg.copy(alpha = 0.88f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, EmeraldSage),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(auxButtonSize)
                            .clickable {
                                onPlaySfx(SoundEffectKind.BEAST)
                                isMounted = !isMounted
                            }
                            .testTag("action_mount_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pets,
                                contentDescription = "Toggle Mount",
                                tint = if (isMounted) ObsidianBg else EmeraldSage,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Dash / Sprint Button [💨]
                    Surface(
                        color = if (isSprinting) EmberCoral else ObsidianBg.copy(alpha = 0.88f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, EmberCoral),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(auxButtonSize)
                            .clickable {
                                onPlaySfx(SoundEffectKind.DASH)
                                isSprinting = !isSprinting
                            }
                            .testTag("action_sprint_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.FlashOn,
                                contentDescription = "Sprint Dash",
                                tint = if (isSprinting) ObsidianBg else EmberCoral,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Tactical Drawer Toggle [📋]
                    Surface(
                        color = if (showTacticalDrawer) GuildGold else ObsidianBg.copy(alpha = 0.88f),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, GuildGold),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(auxButtonSize)
                            .clickable {
                                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                showTacticalDrawer = !showTacticalDrawer
                            }
                            .testTag("action_toggle_tactical_drawer")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = "Town Directory Drawer",
                                tint = if (showTacticalDrawer) ObsidianBg else GuildGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // ── Primary Context Action Button [A] ───────────────────────────
                    val barNpc = targetedNpc
                    val barNode = targetedNode
                    val actionIcon = when {
                        barNpc != null -> barNpc.icon
                        barNode != null -> barNode.icon
                        surgeAlert -> Icons.Rounded.FlashOn
                        else -> Icons.Rounded.PlayArrow
                    }
                    val actionColor = when {
                        barNpc != null -> barNpc.accentColor
                        barNode != null -> barNode.accentColor
                        surgeAlert -> EmberCoral
                        else -> GuildGold
                    }
                    val actionLabel = when {
                        barNpc != null -> barNpc.actionLabel
                        barNode != null -> barNode.actionText
                        surgeAlert -> "INTERCEPT"
                        else -> "STRIKE"
                    }

                    Surface(
                        color = actionColor,
                        shape = CircleShape,
                        shadowElevation = 10.dp,
                        border = BorderStroke(2.5.dp, ObsidianBg),
                        modifier = Modifier
                            .size(primaryActionSize)
                            .clickable { performPrimaryAction() }
                            .testTag("action_bar_primary_action")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = actionIcon,
                                contentDescription = actionLabel,
                                tint = ObsidianBg,
                                modifier = Modifier.size(if (isShortLandscapePhone) 22.dp else 26.dp)
                            )
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (isShortLandscapePhone) 7.sp else 8.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = ObsidianBg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // ── 9. Slide-in Tactical Action Drawer (for direct fast access) ─────
            if (showTacticalDrawer) {
                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    Surface(
                    color = ObsidianSurfaceHigh.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, GuildGold),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = if (isLandscape) 420.dp else 340.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Town Operations & Codex",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GuildGold
                            )
                            IconButton(onClick = { showTacticalDrawer = false }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GuildGold)
                            }
                        }

                        // District Filter Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ActionRpgDistrict.entries.forEach { dist ->
                                Surface(
                                    color = if (selectedDistrict == dist) dist.accentColor.copy(alpha = 0.25f) else ObsidianBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (selectedDistrict == dist) dist.accentColor else ObsidianOutline),
                                    modifier = Modifier
                                        .clickable {
                                            selectedDistrict = dist
                                            when (dist) {
                                                ActionRpgDistrict.CITADEL_BASTION -> { playerX = 500f; playerY = 220f }
                                                ActionRpgDistrict.ADVENTURERS_GUILD -> { playerX = 780f; playerY = 280f }
                                                ActionRpgDistrict.ARTISAN_FORGE -> { playerX = 220f; playerY = 460f }
                                                ActionRpgDistrict.WAYPOINT_STABLES -> { playerX = 780f; playerY = 660f }
                                                ActionRpgDistrict.TOWN_PLAZA -> { playerX = 500f; playerY = 520f }
                                                ActionRpgDistrict.RIFT_EXPEDITIONS -> { playerX = 260f; playerY = 780f }
                                            }
                                        }
                                        .testTag(dist.testTagId)
                                ) {
                                    Text(
                                        text = dist.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedDistrict == dist) dist.accentColor else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        DistrictActionPanel(
                            district = selectedDistrict,
                            hero = hero,
                            villagers = villagers,
                            townDefenseState = townDefenseState,
                            townActions = townActions,
                            activeQuests = activeQuests,
                            pendingGuildSummons = pendingGuildSummons,
                            isGuildUnlocked = isGuildUnlocked,
                            isGuildMember = isGuildMember,
                            guildRank = guildRank,
                            onOpenBastion = onOpenBastion,
                            onOpenWorldMap = onOpenWorldMap,
                            onOpenGuild = onOpenGuild,
                            onOpenDungeon = onOpenDungeon,
                            onOpenArtisanShop = onOpenArtisanShop,
                            onOpenWatchMaster = onOpenWatchMaster,
                            onOpenVillager = onOpenVillager,
                            onOpenTrilogy = onOpenTrilogy,
                            onOpenTutorial = onOpenTutorial,
                            onOpenStory = onOpenStory,
                            onLaunchSurge = onLaunchSurge,
                            onStartBeginnerCombat = onStartBeginnerCombat,
                            onStartQuestCombat = onStartQuestCombat,
                            onRestAtLodgings = onRestAtLodgings,
                            onPlaySfx = onPlaySfx,
                            mountState = mountState,
                            storyProgress = storyProgress,
                            onDiscoverMapNode = onDiscoverMapNode,
                            onEnterWalkableDungeon = { zone ->
                                showTacticalDrawer = false
                                activeWalkableDungeon = zone
                            },
                            dungeonZones = dungeonZones,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                }
            }
        }
    }
}

/**
 * Tactical Action RPG Drawer presenting direct actions, NPCs, and activities for the selected district.
 */
@Composable
fun DistrictActionPanel(
    district: ActionRpgDistrict,
    hero: HeroProfile,
    villagers: List<VillagerMemory>,
    townDefenseState: TownDefenseState,
    townActions: List<TownActionItem>,
    activeQuests: List<GuildQuestTemplate>,
    pendingGuildSummons: List<GuildSummonQuest>,
    isGuildUnlocked: Boolean,
    isGuildMember: Boolean,
    guildRank: GuildRank,
    onOpenBastion: (BastionDefenseTab) -> Unit,
    onOpenWorldMap: (WorldHubTab) -> Unit,
    onOpenGuild: () -> Unit,
    onOpenDungeon: () -> Unit,
    onOpenArtisanShop: (VillagerBlueprint?) -> Unit,
    onOpenWatchMaster: () -> Unit,
    onOpenVillager: (VillagerBlueprint) -> Unit,
    onOpenTrilogy: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenStory: () -> Unit,
    onLaunchSurge: (SurgeIntensityTier) -> Unit,
    onStartBeginnerCombat: () -> Unit,
    onStartQuestCombat: (GuildQuestTemplate) -> Unit,
    onRestAtLodgings: () -> Unit,
    onPlaySfx: (SoundEffectKind) -> Unit,
    mountState: MountAndTravelState = MountAndTravelState(),
    storyProgress: NomadStoryProgress = NomadStoryProgress(),
    onDiscoverMapNode: (WorldMapNode) -> Unit = {},
    onEnterWalkableDungeon: (WalkableDungeonZone) -> Unit = {},
    dungeonZones: List<WalkableDungeonZone> = emptyList(),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(district.icon, contentDescription = null, tint = district.accentColor, modifier = Modifier.size(20.dp))
                Column {
                    Text(
                        text = district.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GuildGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = district.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (district) {
            ActionRpgDistrict.CITADEL_BASTION -> {
                val surgeAlert = townDefenseState.surgeActive || townDefenseState.riftPressure >= 75
                if (surgeAlert) {
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.HIT)
                            onLaunchSurge(SurgeIntensityTier.fromTier(townDefenseState.pendingSurgeTier))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("action_intercept_surge")
                    ) {
                        Icon(Icons.Rounded.FlashOn, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("INTERCEPT MONSTER SURGE (TIER ${townDefenseState.pendingSurgeTier})", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenBastion(BastionDefenseTab.OVERVIEW)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_open_bastion_overview")
                    ) {
                        Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bastion Defenses")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenBastion(BastionDefenseTab.WALLS_TOWERS)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_open_walls_towers")
                    ) {
                        Text("Towers & Walls")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenBastion(BastionDefenseTab.GUARDS)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_train_guards")
                    ) {
                        Text("Train Guards")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenBastion(BastionDefenseTab.COMMAND_RESCUE)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_national_defence_rescues")
                    ) {
                        Text("National Defence")
                    }
                }
            }

            ActionRpgDistrict.ADVENTURERS_GUILD -> {
                Button(
                    onClick = {
                        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                        onOpenGuild()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGuildUnlocked) GuildGold else ObsidianSurfaceHigh,
                        contentColor = if (isGuildUnlocked) ObsidianBg else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("visit_guild_button")
                ) {
                    Icon(if (isGuildUnlocked) Icons.Rounded.Shield else Icons.Rounded.Lock, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isGuildUnlocked) "ENTER GUILDHALL (${guildRank.title})"
                        else "Guildhall (Locked: Graduate Academy)",
                        fontWeight = FontWeight.Bold
                    )
                }

                // Uncompleted quests are hidden outside the Live Quest Tracker.
            }

            ActionRpgDistrict.ARTISAN_FORGE -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenArtisanShop(GameWorldCatalog.villagers.firstOrNull { it.id == "blacksmith_thorne" })
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_blacksmith_shop")
                    ) {
                        Text("Blacksmith Thorne")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenArtisanShop(GameWorldCatalog.villagers.firstOrNull { it.id == "alchemist_corin" })
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_alchemist_shop")
                    ) {
                        Text("Alchemist Corin")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenArtisanShop(GameWorldCatalog.villagers.firstOrNull { it.id == "inscriber_selene" })
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_inscriber_shop")
                    ) {
                        Text("Inscriber Selene")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenWatchMaster()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_watch_artisan")
                    ) {
                        Text("Watch Artisan Drill")
                    }
                }
            }

            ActionRpgDistrict.WAYPOINT_STABLES -> {
                Button(
                    onClick = {
                        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                        onOpenWorldMap(WorldHubTab.WORLD_MAP)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("action_open_world_map")
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("FAST TRAVEL WORLD MAP", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenWorldMap(WorldHubTab.STABLES)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_mount_stables")
                    ) {
                        Text("Mount Stables")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenWorldMap(WorldHubTab.RACE_CUPS)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_race_cups")
                    ) {
                        Text("Racing Cups")
                    }
                }

                // Travel on foot to discover unvisited towns and unlock priced Fast Travel
                val discoverable = MountAndWorldMapCatalog.mapNodes.filter {
                    mountState.isNodeUnlocked(it, storyProgress) && !mountState.hasVisited(it.id)
                }
                if (discoverable.isNotEmpty()) {
                    Text(
                        text = "Frontier Roads (Visit on Foot to Unlock Fast Travel)",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                    discoverable.forEach { node ->
                        OutlinedButton(
                            onClick = {
                                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                onDiscoverMapNode(node)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("discover_node_${node.id}")
                        ) {
                            Text("Travel Road to ${node.shortName} (Unlocks ${node.fastTravelCostGold}G Fast Travel)")
                        }
                    }
                }
            }

            ActionRpgDistrict.TOWN_PLAZA -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            val lyra = GameWorldCatalog.villagers.firstOrNull { it.id == "herbalist_lyra" }
                                ?: GameWorldCatalog.villagers.firstOrNull()
                            if (lyra != null) onOpenVillager(lyra)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_talk_lyra")
                    ) {
                        Text("Talk to Lyra")
                    }
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onRestAtLodgings()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_lodging_rest")
                    ) {
                        Text("Lodging Rest")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenStory()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("action_story_saga")
                    ) {
                        Text("Nomad Story & Saga")
                    }
                    OutlinedButton(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onOpenTrilogy()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("open_ff_trilogy_button")
                    ) {
                        Text("Materia & Camp")
                    }
                }

                OutlinedButton(
                    onClick = {
                        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                        onOpenTutorial()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_mechanics_tutorial_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("How to Play Handbook")
                }
            }

            ActionRpgDistrict.RIFT_EXPEDITIONS -> {
                val primaryDungeon = dungeonZones.firstOrNull()
                if (primaryDungeon != null) {
                    Button(
                        onClick = {
                            onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                            onEnterWalkableDungeon(primaryDungeon)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("action_enter_walkable_dungeon")
                    ) {
                        Icon(Icons.Rounded.Explore, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("WALKABLE DUNGEON ZONES", fontWeight = FontWeight.Bold)
                    }
                    dungeonZones.forEach { z ->
                        OutlinedButton(
                            onClick = {
                                onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                onEnterWalkableDungeon(z)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("drawer_dungeon_zone_${z.id}")
                        ) {
                            Text("${z.name} (Lv.${z.recommendedLevel}+)")
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                        onOpenDungeon()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("action_enter_mystery_dungeon")
                ) {
                    Text("Mystery Dungeon Codex")
                }
            }
        }
    }
}
