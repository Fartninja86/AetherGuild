package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Dynamic open-world instance categories that randomly spawn in the wilds.
 * Wild instances are live world events (never listed as quests).
 */
enum class WildEventKind(
    val label: String,
    val accentHex: Long
) {
    MONSTER_SKIRMISH("Monster Skirmish", 0xFFFF7043),
    FACTION_CLASH("Faction Clash", 0xFF4CC4E8),
    RESCUE_AMBUSH("Rescue Ambush", 0xFFFFD54F),
    SURVIVE_HORDE("Survive the Surge", 0xFFEF5350),
    BAD_WEATHER("Severe Weather", 0xFF90CAF9),
    SUPPLY_CONVOY("Salvage Convoy", 0xFF5EE2A0),
    TREASURE_DROP("Treasure Drop", 0xFFFFD54F),
    CULTIVATION_FRUIT("Spirit Fruit", 0xFF69F0AE),
    WELLSPRING_GUARDIAN("Wellspring Guardian", 0xFF40C4FF)
}

enum class WildWeatherType(
    val title: String,
    val tintHex: Long,
    val particleHex: Long,
    val windX: Float,
    val windY: Float,
    val hazardDamage: Int
) {
    NONE("Clear", 0x00000000, 0x00000000, 0f, 0f, 0),
    AETHER_TEMPEST("Aether Tempest", 0x2E1A237E, 0xFF4CC4E8, 0.9f, 0.35f, 12),
    BLINDING_BLIZZARD("Blinding Blizzard", 0x38CFD8DC, 0xFFE3F2FD, -1.1f, 0.45f, 9),
    EMBER_ASHSTORM("Ember Ashstorm", 0x364E1508, 0xFFFF7043, 0.7f, -0.25f, 14),
    VOID_FOG("Void Fog", 0x3A1B0A2E, 0xFFB388FF, 0.35f, 0.2f, 11)
}

enum class WildFaction(
    val attacksPlayer: Boolean,
    val label: String
) {
    ALLIED_GUARD(false, "Ally"),
    SURVIVOR(false, "Survivor"),
    MONSTER_ALPHA(true, "Pack A"),
    MONSTER_BETA(true, "Pack B"),
    HOSTILE_RAIDER(true, "Raider");

    fun isHostileTo(other: WildFaction): Boolean = when (this) {
        ALLIED_GUARD -> other == HOSTILE_RAIDER || other == MONSTER_ALPHA || other == MONSTER_BETA
        SURVIVOR -> false
        MONSTER_ALPHA -> other == MONSTER_BETA || other == ALLIED_GUARD || other == HOSTILE_RAIDER
        MONSTER_BETA -> other == MONSTER_ALPHA || other == ALLIED_GUARD || other == HOSTILE_RAIDER
        HOSTILE_RAIDER -> other == ALLIED_GUARD || other == MONSTER_ALPHA || other == MONSTER_BETA
    }
}

data class WildActor(
    val id: String,
    val name: String,
    val faction: WildFaction,
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val damage: Int,
    val accentHex: Long,
    val attackCooldownTicks: Int = 0,
    val hitFlashTicks: Int = 0,
    val rescued: Boolean = false,
    val isBoss: Boolean = false
) {
    val isAlive: Boolean get() = hp > 0
}

data class WildHazardZone(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float,
    val ticksUntilStrike: Int,
    val maxTicks: Int,
    val damage: Int
)

enum class WildNodeKind(
    val defaultLabel: String,
    val accentHex: Long
) {
    SUPPLY_CRATE("Supply Crate", 0xFFFFD54F),
    TREASURE_CHEST("Treasure Chest", 0xFFFFCA28),
    CULTIVATION_FRUIT("Cultivation Fruit", 0xFF69F0AE),
    WELLSPRING("Spirit Wellspring", 0xFF40C4FF)
}

data class WildSupplyCrate(
    val id: String,
    val x: Float,
    val y: Float,
    val gold: Long,
    val xp: Long,
    val claimed: Boolean = false,
    val label: String = "Supply Crate",
    val kind: WildNodeKind = WildNodeKind.SUPPLY_CRATE,
    val healsHero: Boolean = false,
    val requiresGuardianClear: Boolean = false
)

data class ActiveWildInstance(
    val id: String,
    val kind: WildEventKind,
    val title: String,
    val objective: String,
    val centerX: Float,
    val centerY: Float,
    val weather: WildWeatherType = WildWeatherType.NONE,
    val remainingTicks: Int,
    val maxTicks: Int,
    val rewardGold: Long,
    val rewardXp: Long,
    val actors: List<WildActor> = emptyList(),
    val hazards: List<WildHazardZone> = emptyList(),
    val crates: List<WildSupplyCrate> = emptyList(),
    val completed: Boolean = false
)

object WildEventsEngine {

    private val anchorSpots = listOf(
        520f to 360f,
        740f to 420f,
        290f to 410f,
        620f to 690f,
        340f to 660f,
        760f to 610f
    )

    fun spawnRandom(
        heroLevel: Int,
        seed: Int = Random.nextInt(1, 1_000_000),
        preferredKind: WildEventKind? = null
    ): ActiveWildInstance {
        val rng = Random(seed)
        val kind = preferredKind ?: WildEventKind.entries[rng.nextInt(WildEventKind.entries.size)]
        val (cx, cy) = anchorSpots[rng.nextInt(anchorSpots.size)]
        val scale = (heroLevel - 1).coerceAtLeast(0)
        val id = "wild_${kind.name.lowercase()}_$seed"

        return when (kind) {
            WildEventKind.MONSTER_SKIRMISH -> {
                val actors = listOf(
                    WildActor("${id}_a1", "Ashfang Alpha", WildFaction.MONSTER_ALPHA, cx - 80f, cy - 20f, 95 + scale * 14, 95 + scale * 14, 10 + scale * 2, 0xFFFF7043),
                    WildActor("${id}_a2", "Ashfang Pup", WildFaction.MONSTER_ALPHA, cx - 65f, cy + 35f, 70 + scale * 10, 70 + scale * 10, 8 + scale, 0xFFFF8A65),
                    WildActor("${id}_b1", "Rift Brute", WildFaction.MONSTER_BETA, cx + 80f, cy - 15f, 105 + scale * 15, 105 + scale * 15, 11 + scale * 2, 0xFFB388FF),
                    WildActor("${id}_b2", "Rift Spitter", WildFaction.MONSTER_BETA, cx + 65f, cy + 35f, 65 + scale * 10, 65 + scale * 10, 9 + scale, 0xFF9575CD)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Ashfang Pack vs. Rift Swarm",
                    objective = "Two monster packs are clashing! Slay the survivors for loot.",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 2400,
                    maxTicks = 2400,
                    rewardGold = 55L + scale * 8L,
                    rewardXp = 65L + scale * 10L,
                    actors = actors
                )
            }

            WildEventKind.FACTION_CLASH -> {
                val actors = listOf(
                    WildActor("${id}_g1", "Vanguard Halberdier", WildFaction.ALLIED_GUARD, cx - 70f, cy - 25f, 125 + scale * 16, 125 + scale * 16, 11 + scale * 2, 0xFF4CC4E8),
                    WildActor("${id}_g2", "Vanguard Crossbow", WildFaction.ALLIED_GUARD, cx - 95f, cy + 25f, 95 + scale * 12, 95 + scale * 12, 10 + scale * 2, 0xFF5EE2A0),
                    WildActor("${id}_r1", "Obsidian Reaver", WildFaction.HOSTILE_RAIDER, cx + 70f, cy - 20f, 100 + scale * 15, 100 + scale * 15, 11 + scale * 2, 0xFFEF5350),
                    WildActor("${id}_r2", "Obsidian Cutthroat", WildFaction.HOSTILE_RAIDER, cx + 85f, cy + 30f, 80 + scale * 12, 80 + scale * 12, 9 + scale * 2, 0xFFFF7043),
                    WildActor("${id}_r3", "Obsidian Hexer", WildFaction.HOSTILE_RAIDER, cx + 105f, cy, 70 + scale * 10, 70 + scale * 10, 12 + scale * 2, 0xFFD500F9)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Vanguard vs. Obsidian Syndicate",
                    objective = "Aid the allied Vanguard guards and defeat the raiders!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 2400,
                    maxTicks = 2400,
                    rewardGold = 68L + scale * 9L,
                    rewardXp = 80L + scale * 11L,
                    actors = actors
                )
            }

            WildEventKind.RESCUE_AMBUSH -> {
                val victimNames = listOf("Stranded Apothecary", "Wounded Courier", "Lost Cartographer")
                val victim = victimNames[rng.nextInt(victimNames.size)]
                val actors = listOf(
                    WildActor("${id}_vic", victim, WildFaction.SURVIVOR, cx, cy, 999, 999, 0, 0xFFFFD54F),
                    WildActor("${id}_e1", "Briar Ambusher", WildFaction.HOSTILE_RAIDER, cx - 55f, cy - 40f, 80 + scale * 13, 80 + scale * 13, 10 + scale * 2, 0xFFFF7043),
                    WildActor("${id}_e2", "Dusk Stalker", WildFaction.HOSTILE_RAIDER, cx + 55f, cy + 35f, 85 + scale * 13, 85 + scale * 13, 11 + scale * 2, 0xFFEF5350)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Rescue: $victim",
                    objective = "Clear the ambushers and reach the survivor!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 2200,
                    maxTicks = 2200,
                    rewardGold = 75L + scale * 10L,
                    rewardXp = 90L + scale * 12L,
                    actors = actors
                )
            }

            WildEventKind.SURVIVE_HORDE -> {
                val actors = listOf(
                    WildActor("${id}_h1", "Surge Fiend", WildFaction.HOSTILE_RAIDER, cx - 105f, cy - 55f, 75 + scale * 12, 75 + scale * 12, 10 + scale * 2, 0xFFEF5350),
                    WildActor("${id}_h2", "Surge Hound", WildFaction.HOSTILE_RAIDER, cx + 105f, cy - 40f, 65 + scale * 10, 65 + scale * 10, 9 + scale * 2, 0xFFFFA726),
                    WildActor("${id}_h3", "Surge Ravager", WildFaction.HOSTILE_RAIDER, cx, cy + 105f, 90 + scale * 14, 90 + scale * 14, 12 + scale * 2, 0xFFFF5252)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Hold the Line!",
                    objective = "Survive the wild ambush until the timer runs out!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 1080, // ~18s at 60Hz tick
                    maxTicks = 1080,
                    rewardGold = 80L + scale * 11L,
                    rewardXp = 95L + scale * 12L,
                    actors = actors
                )
            }

            WildEventKind.BAD_WEATHER -> {
                val weatherOptions = listOf(
                    WildWeatherType.AETHER_TEMPEST,
                    WildWeatherType.BLINDING_BLIZZARD,
                    WildWeatherType.EMBER_ASHSTORM,
                    WildWeatherType.VOID_FOG
                )
                val weather = weatherOptions[rng.nextInt(weatherOptions.size)]
                val hazards = (0..2).map { h ->
                    WildHazardZone(
                        id = "${id}_hz_$h",
                        x = (200f + rng.nextFloat() * 600f),
                        y = (220f + rng.nextFloat() * 580f),
                        radius = 58f,
                        ticksUntilStrike = 90 + h * 45,
                        maxTicks = 90 + h * 45,
                        damage = weather.hazardDamage + scale * 2
                    )
                }
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = weather.title,
                    objective = "Dodge hazard rings & weather the storm!",
                    centerX = cx,
                    centerY = cy,
                    weather = weather,
                    remainingTicks = 1050,
                    maxTicks = 1050,
                    rewardGold = 65L + scale * 9L,
                    rewardXp = 75L + scale * 10L,
                    hazards = hazards
                )
            }

            WildEventKind.SUPPLY_CONVOY -> {
                val crates = listOf(
                    WildSupplyCrate("${id}_c1", (cx - 75f).coerceIn(110f, 890f), (cy - 30f).coerceIn(160f, 860f), 28L + scale * 4L, 25L),
                    WildSupplyCrate("${id}_c2", (cx + 75f).coerceIn(110f, 890f), (cy - 20f).coerceIn(160f, 860f), 32L + scale * 5L, 25L),
                    WildSupplyCrate("${id}_c3", cx.coerceIn(110f, 890f), (cy + 65f).coerceIn(160f, 860f), 40L + scale * 6L, 35L)
                )
                val guards = listOf(
                    WildActor("${id}_sc1", "Loot Scavenger", WildFaction.HOSTILE_RAIDER, cx - 50f, cy + 45f, 75 + scale * 12, 75 + scale * 12, 9 + scale * 2, 0xFFFFB74D)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Overturned Supply Convoy",
                    objective = "Grab the scattered gold crates before time expires!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 1400,
                    maxTicks = 1400,
                    rewardGold = 50L + scale * 7L,
                    rewardXp = 60L + scale * 8L,
                    actors = guards,
                    crates = crates
                )
            }

            WildEventKind.TREASURE_DROP -> {
                val chestNames = listOf("Gilded Reliquary", "Sunken Strongbox", "Starforged Coffer")
                val chestTitle = chestNames[rng.nextInt(chestNames.size)]
                val chests = listOf(
                    WildSupplyCrate(
                        id = "${id}_t1",
                        x = cx.coerceIn(120f, 880f),
                        y = cy.coerceIn(170f, 850f),
                        gold = 95L + scale * 18L,
                        xp = 55L + scale * 8L,
                        label = chestTitle,
                        kind = WildNodeKind.TREASURE_CHEST,
                        requiresGuardianClear = false
                    ),
                    WildSupplyCrate(
                        id = "${id}_t2",
                        x = (cx + 68f).coerceIn(120f, 880f),
                        y = (cy + 42f).coerceIn(170f, 850f),
                        gold = 60L + scale * 11L,
                        xp = 40L + scale * 6L,
                        label = "Gem Pouch",
                        kind = WildNodeKind.TREASURE_CHEST,
                        requiresGuardianClear = false
                    )
                )
                val guards = listOf(
                    WildActor("${id}_tg1", "Coffer Mimic", WildFaction.HOSTILE_RAIDER, cx - 52f, cy + 32f, 90 + scale * 14, 90 + scale * 14, 10 + scale * 2, 0xFFFFCA28),
                    WildActor("${id}_tg2", "Tomb Pilferer", WildFaction.HOSTILE_RAIDER, cx + 48f, cy - 38f, 75 + scale * 12, 75 + scale * 12, 9 + scale * 2, 0xFFFFA726)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Treasure Drop: $chestTitle",
                    objective = "Claim the fallen treasure chests before they vanish!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 1500,
                    maxTicks = 1500,
                    rewardGold = 60L + scale * 10L,
                    rewardXp = 65L + scale * 10L,
                    actors = guards,
                    crates = chests
                )
            }

            WildEventKind.CULTIVATION_FRUIT -> {
                val fruitNames = listOf("Crimson Meridian Peach", "Jade Soul Berry", "Astral Lotus Fig")
                val fruitName = fruitNames[rng.nextInt(fruitNames.size)]
                val fruits = listOf(
                    WildSupplyCrate(
                        id = "${id}_f1",
                        x = cx.coerceIn(120f, 880f),
                        y = cy.coerceIn(170f, 850f),
                        gold = 45L + scale * 8L,
                        xp = 135L + scale * 22L,
                        label = fruitName,
                        kind = WildNodeKind.CULTIVATION_FRUIT,
                        healsHero = true,
                        requiresGuardianClear = false
                    ),
                    WildSupplyCrate(
                        id = "${id}_f2",
                        x = (cx - 64f).coerceIn(120f, 880f),
                        y = (cy + 36f).coerceIn(170f, 850f),
                        gold = 25L + scale * 5L,
                        xp = 75L + scale * 12L,
                        label = "Dew Bud",
                        kind = WildNodeKind.CULTIVATION_FRUIT,
                        healsHero = true,
                        requiresGuardianClear = false
                    )
                )
                val beast = listOf(
                    WildActor("${id}_fb1", "Bramble Spirit Beast", WildFaction.MONSTER_ALPHA, cx + 56f, cy - 28f, 110 + scale * 16, 110 + scale * 16, 11 + scale * 2, 0xFF69F0AE)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = "Spirit Bloom: $fruitName",
                    objective = "Harvest the cultivation fruit for huge XP and full vitality!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 1550,
                    maxTicks = 1550,
                    rewardGold = 55L + scale * 9L,
                    rewardXp = 120L + scale * 18L,
                    actors = beast,
                    crates = fruits
                )
            }

            WildEventKind.WELLSPRING_GUARDIAN -> {
                val wellspringNames = listOf("Moonveil Wellspring", "Aetherheart Spring", "Starlit Font")
                val springName = wellspringNames[rng.nextInt(wellspringNames.size)]
                val springs = listOf(
                    WildSupplyCrate(
                        id = "${id}_ws",
                        x = cx.coerceIn(140f, 860f),
                        y = cy.coerceIn(190f, 830f),
                        gold = 120L + scale * 20L,
                        xp = 150L + scale * 24L,
                        label = springName,
                        kind = WildNodeKind.WELLSPRING,
                        healsHero = true,
                        requiresGuardianClear = true
                    )
                )
                val guardians = listOf(
                    WildActor("${id}_wg_boss", "Wellspring Warden", WildFaction.HOSTILE_RAIDER, cx, cy - 58f, 195 + scale * 28, 195 + scale * 28, 14 + scale * 3, 0xFF40C4FF, isBoss = true),
                    WildActor("${id}_wg_s1", "Tide Sentinel", WildFaction.HOSTILE_RAIDER, cx - 72f, cy + 28f, 85 + scale * 13, 85 + scale * 13, 10 + scale * 2, 0xFF80D8FF),
                    WildActor("${id}_wg_s2", "Tide Sentinel", WildFaction.HOSTILE_RAIDER, cx + 72f, cy + 28f, 85 + scale * 13, 85 + scale * 13, 10 + scale * 2, 0xFF80D8FF)
                )
                ActiveWildInstance(
                    id = id,
                    kind = kind,
                    title = springName,
                    objective = "Defeat the Wellspring Guardian & sentinels, then claim the spring!",
                    centerX = cx,
                    centerY = cy,
                    remainingTicks = 2600,
                    maxTicks = 2600,
                    rewardGold = 110L + scale * 16L,
                    rewardXp = 140L + scale * 20L,
                    actors = guardians,
                    crates = springs
                )
            }
        }
    }

    fun kindIcon(kind: WildEventKind): ImageVector = when (kind) {
        WildEventKind.MONSTER_SKIRMISH -> Icons.Rounded.Warning
        WildEventKind.FACTION_CLASH -> Icons.Rounded.Groups
        WildEventKind.RESCUE_AMBUSH -> Icons.Rounded.Favorite
        WildEventKind.SURVIVE_HORDE -> Icons.Rounded.Shield
        WildEventKind.BAD_WEATHER -> Icons.Rounded.Thunderstorm
        WildEventKind.SUPPLY_CONVOY -> Icons.Rounded.Inventory2
        WildEventKind.TREASURE_DROP -> Icons.Rounded.Diamond
        WildEventKind.CULTIVATION_FRUIT -> Icons.Rounded.Eco
        WildEventKind.WELLSPRING_GUARDIAN -> Icons.Rounded.WaterDrop
    }
}

/**
 * Full-screen weather overlay + ground strike hazard rings.
 * Android Lite safe: skips animated particle streaks when [lowGraphicsMode] or ![animationsEnabled].
 */
@Composable
fun WildWeatherAndHazardsLayer(
    instance: ActiveWildInstance?,
    worldTick: Int,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (instance == null) return
    val weather = instance.weather
    val drawParticles = weather != WildWeatherType.NONE && animationsEnabled && !lowGraphicsMode

    Canvas(modifier = modifier.fillMaxSize()) {
        val cw = size.width
        val ch = size.height

        if (weather != WildWeatherType.NONE) {
            drawRect(color = Color(weather.tintHex))
            if (drawParticles) {
                val pColor = Color(weather.particleHex).copy(alpha = 0.55f)
                val count = 26
                for (i in 0 until count) {
                    val baseX = ((i * 97 + worldTick * (if (weather.windX >= 0f) 4 else -4)) % 1000 + 1000) % 1000
                    val baseY = ((i * 151 + worldTick * 9) % 1000)
                    val sx = (baseX / 1000f) * cw
                    val sy = (baseY / 1000f) * ch
                    when (weather) {
                        WildWeatherType.BLINDING_BLIZZARD -> {
                            drawCircle(color = pColor, radius = 3.dp.toPx(), center = Offset(sx, sy))
                        }
                        WildWeatherType.AETHER_TEMPEST -> {
                            drawLine(
                                color = pColor,
                                start = Offset(sx, sy),
                                end = Offset(sx + 10.dp.toPx(), sy + 20.dp.toPx()),
                                strokeWidth = 1.6.dp.toPx()
                            )
                        }
                        WildWeatherType.EMBER_ASHSTORM -> {
                            drawCircle(color = pColor, radius = 2.5.dp.toPx(), center = Offset(sx, sy))
                        }
                        WildWeatherType.VOID_FOG -> {
                            drawCircle(color = pColor.copy(alpha = 0.14f), radius = 34.dp.toPx(), center = Offset(sx, sy))
                        }
                        WildWeatherType.NONE -> Unit
                    }
                }
            }
        }

        // Ground strike telegraph rings (clear & lightweight on all devices)
        instance.hazards.forEach { hz ->
            val hx = (hz.x / 1000f) * cw
            val hy = (hz.y / 1000f) * ch
            val rPx = (hz.radius / 1000f) * size.minDimension * 1.15f
            val urgency = (1f - hz.ticksUntilStrike.toFloat() / hz.maxTicks.coerceAtLeast(1)).coerceIn(0f, 1f)
            val hzColor = if (weather == WildWeatherType.BLINDING_BLIZZARD) AetherCyan else EmberCoral
            drawCircle(
                color = hzColor.copy(alpha = 0.14f + urgency * 0.25f),
                radius = rPx * (0.4f + urgency * 0.6f),
                center = Offset(hx, hy)
            )
            drawCircle(
                color = hzColor.copy(alpha = 0.85f),
                radius = rPx,
                center = Offset(hx, hy),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Renders live opposing faction actors, survivors, and supply crates on the open-world field.
 */
@Composable
fun WildInstanceEntitiesLayer(
    instance: ActiveWildInstance?,
    screenWidthPx: Float,
    screenHeightPx: Float,
    isShortLandscapePhone: Boolean,
    targetedActorId: String?,
    onTapActor: (WildActor) -> Unit,
    onTapCrate: (WildSupplyCrate) -> Unit
) {
    if (instance == null) return

    // Supply crates, treasure chests, cultivation fruit & sacred wellsprings
    val hostilesStillAlive = instance.actors.any { it.isAlive && it.faction.attacksPlayer }
    instance.crates.filter { !it.claimed }.forEach { crate ->
        val locked = crate.requiresGuardianClear && hostilesStillAlive
        val baseAccent = Color(crate.kind.accentHex)
        val nodeColor = if (locked) Color.LightGray else baseAccent
        val nodeIcon = when (crate.kind) {
            WildNodeKind.SUPPLY_CRATE -> Icons.Rounded.Inventory2
            WildNodeKind.TREASURE_CHEST -> Icons.Rounded.Diamond
            WildNodeKind.CULTIVATION_FRUIT -> Icons.Rounded.Eco
            WildNodeKind.WELLSPRING -> Icons.Rounded.WaterDrop
        }
        val boxDp = if (crate.kind == WildNodeKind.WELLSPRING) 40.dp else 34.dp
        val shape = if (crate.kind == WildNodeKind.WELLSPRING || crate.kind == WildNodeKind.CULTIVATION_FRUIT) {
            CircleShape
        } else {
            RoundedCornerShape(8.dp)
        }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = ((crate.x / 1000f) * screenWidthPx).roundToInt() - (boxDp / 2).roundToPx(),
                        y = ((crate.y / 1000f) * screenHeightPx).roundToInt() - (boxDp / 2).roundToPx()
                    )
                }
                .clickable { onTapCrate(crate) }
                .testTag("wild_crate_${crate.id}")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = if (crate.kind == WildNodeKind.WELLSPRING && !locked) baseAccent.copy(alpha = 0.25f) else ObsidianBg.copy(alpha = 0.92f),
                    shape = shape,
                    border = BorderStroke(if (crate.kind == WildNodeKind.WELLSPRING) 2.dp else 1.5.dp, nodeColor),
                    modifier = Modifier.size(boxDp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (locked) Icons.Rounded.Shield else nodeIcon,
                            contentDescription = crate.label,
                            tint = nodeColor,
                            modifier = Modifier.size(if (crate.kind == WildNodeKind.WELLSPRING) 20.dp else 17.dp)
                        )
                    }
                }
                if (!isShortLandscapePhone) {
                    val caption = if (locked) "Guarded" else when (crate.kind) {
                        WildNodeKind.CULTIVATION_FRUIT -> "+${crate.xp}XP Heal"
                        WildNodeKind.WELLSPRING -> "Claim Spring"
                        else -> "${crate.gold}G"
                    }
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, fontWeight = FontWeight.Bold),
                            color = nodeColor,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }

    // Faction & Monster Actors
    instance.actors.filter { it.isAlive && !it.rescued }.forEach { actor ->
        val isTarget = actor.id == targetedActorId
        val actorColor = if (actor.hitFlashTicks > 0) Color.White else Color(actor.accentHex)
        val icon = when (actor.faction) {
            WildFaction.ALLIED_GUARD -> Icons.Rounded.Shield
            WildFaction.SURVIVOR -> Icons.Rounded.Favorite
            else -> Icons.Rounded.Warning
        }
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = ((actor.x / 1000f) * screenWidthPx).roundToInt() - 19.dp.roundToPx(),
                        y = ((actor.y / 1000f) * screenHeightPx).roundToInt() - 24.dp.roundToPx()
                    )
                }
                .clickable { onTapActor(actor) }
                .testTag("wild_actor_${actor.id}")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (actor.faction != WildFaction.SURVIVOR) {
                    LinearProgressIndicator(
                        progress = { (actor.hp.toFloat() / actor.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(if (actor.isBoss) 46.dp else 34.dp)
                            .height(if (actor.isBoss) 4.5.dp else 3.5.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (actor.faction == WildFaction.ALLIED_GUARD) EmeraldSage else if (actor.isBoss) GuildGold else EmberCoral,
                        trackColor = ObsidianBg
                    )
                }
                val avatarSize = when {
                    actor.isBoss && isShortLandscapePhone -> 34.dp
                    actor.isBoss -> 40.dp
                    isShortLandscapePhone -> 28.dp
                    else -> 32.dp
                }
                Surface(
                    color = if (isTarget) actorColor.copy(alpha = 0.35f) else ObsidianBg.copy(alpha = 0.90f),
                    shape = CircleShape,
                    border = BorderStroke(if (isTarget || actor.isBoss) 2.dp else 1.2.dp, if (isTarget) GuildGold else actorColor),
                    modifier = Modifier.size(avatarSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (actor.isBoss) Icons.Rounded.AutoAwesome else icon,
                            contentDescription = actor.name,
                            tint = actorColor,
                            modifier = Modifier.size(if (actor.isBoss) 20.dp else 16.dp)
                        )
                    }
                }
                if (!isShortLandscapePhone) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(top = 1.dp)
                    ) {
                        val tag = if (actor.isBoss) "BOSS" else actor.faction.label
                        Text(
                            text = "${actor.name} [$tag]",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, fontWeight = FontWeight.Bold),
                            color = actorColor,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact HUD banner for active wild instances (or button to spawn one on demand).
 */
@Composable
fun WildInstanceHudCard(
    instance: ActiveWildInstance?,
    onTriggerRandomEvent: () -> Unit,
    onDismissEvent: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (instance == null) {
        Surface(
            color = ObsidianBg.copy(alpha = 0.90f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.75f)),
            modifier = modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onTriggerRandomEvent)
                .testTag("trigger_random_wild_event_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.FlashOn, contentDescription = "Spawn Wild Event", tint = EmberCoral, modifier = Modifier.size(16.dp))
                Text(
                    text = "Wild Event",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmberCoral
                )
            }
        }
    } else {
        val accent = Color(instance.kind.accentHex)
        val secondsLeft = (instance.remainingTicks / 60).coerceAtLeast(0)
        Surface(
            color = ObsidianBg.copy(alpha = 0.94f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.4.dp, accent),
            shadowElevation = 6.dp,
            modifier = modifier
                .widthIn(min = 190.dp, max = 280.dp)
                .testTag("active_wild_instance_banner")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(WildEventsEngine.kindIcon(instance.kind), contentDescription = instance.kind.label, tint = accent, modifier = Modifier.size(15.dp))
                        Text(
                            text = instance.kind.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                            color = accent,
                            maxLines = 1
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = GuildGold, modifier = Modifier.size(12.dp))
                        Text("${secondsLeft}s", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = GuildGold)
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss wild event",
                            tint = Color.LightGray,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismissEvent)
                                .padding(4.dp)
                                .testTag("dismiss_wild_event_button")
                        )
                    }
                }
                Text(
                    text = instance.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = instance.objective,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                if (instance.weather != WildWeatherType.NONE) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Air, contentDescription = null, tint = AetherCyan, modifier = Modifier.size(12.dp))
                        Text(
                            text = "Wind & Hazards Active",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = AetherCyan
                        )
                    }
                }
            }
        }
    }
}
