package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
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
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffectKind
import com.example.model.AetherCreature
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.delay

/**
 * Roaming enemy entity used both in the open world outskirts and inside walkable dungeon zones.
 */
data class WalkableEnemy(
    val id: String,
    val name: String,
    val title: String,
    val level: Int,
    val homeX: Float,
    val homeY: Float,
    val x: Float,
    val y: Float,
    val patrolRadius: Float,
    val aggroRadius: Float,
    val hp: Int,
    val maxHp: Int,
    val damage: Int,
    val rewardGold: Long,
    val rewardXp: Long,
    val accentHex: Long,
    val isBoss: Boolean = false,
    val respawnTicksRemaining: Int = 0,
    val attackCooldownTicks: Int = 0,
    val hitFlashTicks: Int = 0
) {
    val isAlive: Boolean get() = hp > 0 && respawnTicksRemaining <= 0
}

data class WalkableDungeonChest(
    val id: String,
    val label: String,
    val x: Float,
    val y: Float,
    val rewardGold: Long,
    val rewardXp: Long,
    val opened: Boolean = false
)

data class DungeonPillar(
    val cx: Float,
    val cy: Float,
    val radius: Float
)

data class WalkableDungeonZone(
    val id: String,
    val name: String,
    val subtitle: String,
    val recommendedLevel: Int,
    val floorHexTop: Long,
    val floorHexBottom: Long,
    val accentHex: Long,
    val pillars: List<DungeonPillar>,
    val enemies: List<WalkableEnemy>,
    val chests: List<WalkableDungeonChest>
)

object WalkableWorldCatalog {

    fun defaultOpenWorldEnemies(heroLevel: Int): List<WalkableEnemy> {
        val lvlScale = (heroLevel - 1).coerceAtLeast(0)
        return listOf(
            WalkableEnemy(
                id = "ow_slime_1",
                name = "Rift Slime",
                title = "<Outskirt Pest>",
                level = 1 + (lvlScale / 3),
                homeX = 330f,
                homeY = 735f,
                x = 330f,
                y = 735f,
                patrolRadius = 52f,
                aggroRadius = 115f,
                hp = 60 + lvlScale * 12,
                maxHp = 60 + lvlScale * 12,
                damage = 8 + lvlScale * 2,
                rewardGold = 18L + lvlScale * 4L,
                rewardXp = 25L + lvlScale * 5L,
                accentHex = 0xFF7E57C2
            ),
            WalkableEnemy(
                id = "ow_marauder_1",
                name = "Briar Marauder",
                title = "<Road Raider>",
                level = 2 + (lvlScale / 3),
                homeX = 860f,
                homeY = 470f,
                x = 860f,
                y = 470f,
                patrolRadius = 56f,
                aggroRadius = 125f,
                hp = 85 + lvlScale * 15,
                maxHp = 85 + lvlScale * 15,
                damage = 11 + lvlScale * 2,
                rewardGold = 26L + lvlScale * 5L,
                rewardXp = 35L + lvlScale * 6L,
                accentHex = 0xFFFF7043
            ),
            WalkableEnemy(
                id = "ow_stalker_1",
                name = "Ashfang Stalker",
                title = "<Border Beast>",
                level = 2 + (lvlScale / 2),
                homeX = 165f,
                homeY = 260f,
                x = 165f,
                y = 260f,
                patrolRadius = 60f,
                aggroRadius = 135f,
                hp = 95 + lvlScale * 16,
                maxHp = 95 + lvlScale * 16,
                damage = 13 + lvlScale * 3,
                rewardGold = 30L + lvlScale * 6L,
                rewardXp = 40L + lvlScale * 7L,
                accentHex = 0xFFEF5350
            ),
            WalkableEnemy(
                id = "ow_pillager_1",
                name = "Crossroad Pillager",
                title = "<Rift Scavenger>",
                level = 3 + (lvlScale / 2),
                homeX = 605f,
                homeY = 825f,
                x = 605f,
                y = 825f,
                patrolRadius = 64f,
                aggroRadius = 135f,
                hp = 120 + lvlScale * 18,
                maxHp = 120 + lvlScale * 18,
                damage = 15 + lvlScale * 3,
                rewardGold = 40L + lvlScale * 7L,
                rewardXp = 55L + lvlScale * 8L,
                accentHex = 0xFFFFA726
            ),
            WalkableEnemy(
                id = "ow_wisp_1",
                name = "Void Wisp",
                title = "<Arcane Anomaly>",
                level = 3 + (lvlScale / 2),
                homeX = 895f,
                homeY = 175f,
                x = 895f,
                y = 175f,
                patrolRadius = 50f,
                aggroRadius = 120f,
                hp = 100 + lvlScale * 14,
                maxHp = 100 + lvlScale * 14,
                damage = 14 + lvlScale * 2,
                rewardGold = 35L + lvlScale * 6L,
                rewardXp = 50L + lvlScale * 7L,
                accentHex = 0xFF26C6DA
            )
        )
    }

    fun dungeonZones(heroLevel: Int): List<WalkableDungeonZone> {
        val scale = (heroLevel - 1).coerceAtLeast(0)
        return listOf(
            WalkableDungeonZone(
                id = "crypt_of_embers",
                name = "Crypt of Embers",
                subtitle = "Ashen Catacombs • Walkable Zone",
                recommendedLevel = 1,
                floorHexTop = 0xFF231115,
                floorHexBottom = 0xFF140B10,
                accentHex = 0xFFFF7043,
                pillars = listOf(
                    DungeonPillar(310f, 360f, 34f),
                    DungeonPillar(690f, 360f, 34f),
                    DungeonPillar(310f, 640f, 34f),
                    DungeonPillar(690f, 640f, 34f)
                ),
                enemies = listOf(
                    WalkableEnemy("em_1", "Cinder Husk", "<Crypt Guard>", 1 + scale / 3, 270f, 500f, 270f, 500f, 55f, 150f, 70 + scale * 12, 70 + scale * 12, 10 + scale * 2, 22L, 30L, 0xFFFF8A65),
                    WalkableEnemy("em_2", "Flame Skeleton", "<Ash Archer>", 2 + scale / 3, 730f, 500f, 730f, 500f, 55f, 155f, 80 + scale * 14, 80 + scale * 14, 12 + scale * 2, 28L, 36L, 0xFFFF7043),
                    WalkableEnemy("em_3", "Brazier Imp", "<Pyre Scout>", 2 + scale / 2, 500f, 390f, 500f, 390f, 60f, 160f, 75 + scale * 12, 75 + scale * 12, 11 + scale * 2, 26L, 34L, 0xFFFFB74D),
                    WalkableEnemy("em_boss", "Ember Warden", "<Crypt Boss>", 3 + scale / 2, 500f, 215f, 500f, 215f, 45f, 210f, 210 + scale * 28, 210 + scale * 28, 20 + scale * 4, 110L, 140L, 0xFFFF5252, isBoss = true)
                ),
                chests = listOf(
                    WalkableDungeonChest("em_c1", "Ashen Reliquary", 150f, 250f, 45L, 35L),
                    WalkableDungeonChest("em_c2", "Warden's Coffer", 850f, 240f, 65L, 45L)
                )
            ),
            WalkableDungeonZone(
                id = "sunken_vault",
                name = "Sunken Aether Vault",
                subtitle = "Flooded Sanctum • Walkable Zone",
                recommendedLevel = 3,
                floorHexTop = 0xFF0A2230,
                floorHexBottom = 0xFF07131D,
                accentHex = 0xFF4CC4E8,
                pillars = listOf(
                    DungeonPillar(260f, 480f, 36f),
                    DungeonPillar(740f, 480f, 36f),
                    DungeonPillar(500f, 330f, 30f)
                ),
                enemies = listOf(
                    WalkableEnemy("sv_1", "Tidal Construct", "<Vault Sentry>", 3 + scale / 2, 260f, 320f, 260f, 320f, 50f, 160f, 115 + scale * 16, 115 + scale * 16, 15 + scale * 3, 36L, 48L, 0xFF4CC4E8),
                    WalkableEnemy("sv_2", "Brine Reaver", "<Flooded Stalker>", 3 + scale / 2, 740f, 320f, 740f, 320f, 55f, 165f, 120 + scale * 16, 120 + scale * 16, 16 + scale * 3, 38L, 50L, 0xFF26C6DA),
                    WalkableEnemy("sv_3", "Abyssal Eel", "<Arcane Swimmer>", 4 + scale / 2, 500f, 540f, 500f, 540f, 75f, 150f, 105 + scale * 14, 105 + scale * 14, 14 + scale * 3, 34L, 44L, 0xFF5EE2A0),
                    WalkableEnemy("sv_boss", "Tidecaller Leviathan", "<Vault Boss>", 5 + scale / 2, 500f, 195f, 500f, 195f, 50f, 220f, 285 + scale * 32, 285 + scale * 32, 24 + scale * 4, 160L, 195L, 0xFF00E5FF, isBoss = true)
                ),
                chests = listOf(
                    WalkableDungeonChest("sv_c1", "Pearl Strongbox", 145f, 640f, 60L, 50L),
                    WalkableDungeonChest("sv_c2", "Sanctum Vault", 855f, 210f, 95L, 70L)
                )
            ),
            WalkableDungeonZone(
                id = "obsidian_sanctum",
                name = "Obsidian Sanctum",
                subtitle = "Rift Citadel • Walkable Zone",
                recommendedLevel = 5,
                floorHexTop = 0xFF1D1030,
                floorHexBottom = 0xFF0D0818,
                accentHex = 0xFFB388FF,
                pillars = listOf(
                    DungeonPillar(330f, 440f, 32f),
                    DungeonPillar(670f, 440f, 32f),
                    DungeonPillar(500f, 610f, 32f)
                ),
                enemies = listOf(
                    WalkableEnemy("os_1", "Shadow Knight", "<Sanctum Blade>", 5 + scale / 2, 240f, 300f, 240f, 300f, 60f, 175f, 160 + scale * 20, 160 + scale * 20, 21 + scale * 4, 52L, 68L, 0xFFB388FF),
                    WalkableEnemy("os_2", "Void Acolyte", "<Rift Weaver>", 5 + scale / 2, 760f, 300f, 760f, 300f, 55f, 175f, 145 + scale * 18, 145 + scale * 18, 22 + scale * 4, 54L, 70L, 0xFFCE93D8),
                    WalkableEnemy("os_3", "Rift Hound", "<Void Pack>", 6 + scale / 2, 500f, 440f, 500f, 440f, 70f, 175f, 150 + scale * 18, 150 + scale * 18, 19 + scale * 3, 48L, 64L, 0xFF9575CD),
                    WalkableEnemy("os_boss", "Rift Dreadlord", "<Sanctum Boss>", 7 + scale / 2, 500f, 190f, 500f, 190f, 55f, 235f, 360 + scale * 38, 360 + scale * 38, 28 + scale * 5, 220L, 260L, 0xFFD500F9, isBoss = true)
                ),
                chests = listOf(
                    WalkableDungeonChest("os_c1", "Riftborn Cache", 145f, 215f, 95L, 75L),
                    WalkableDungeonChest("os_c2", "Dreadlord Hoard", 855f, 635f, 130L, 95L)
                )
            )
        )
    }
}

/**
 * Live Quest Tracker overlay: displays COMPLETED quests ONLY, nowhere else.
 * Respects 48.dp touch targets and Android Lite rendering flags.
 */
@Composable
fun LiveQuestTrackerOverlay(
    completedQuestTitles: List<String>,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
    ) {
        Surface(
            color = ObsidianBg.copy(alpha = 0.92f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.2.dp, EmeraldSage.copy(alpha = 0.85f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clickable(onClick = onToggleExpanded)
                .testTag("live_quest_tracker_toggle")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TaskAlt,
                    contentDescription = "Live Quest Tracker",
                    tint = EmeraldSage,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Quest Tracker (${completedQuestTitles.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldSage,
                    maxLines = 1
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse Quest Tracker" else "Expand Quest Tracker",
                    tint = GuildGold,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (expanded) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.94f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.65f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .widthIn(min = 176.dp, max = 236.dp)
                    .testTag("live_quest_tracker_panel")
            ) {
                Column(
                    modifier = Modifier
                        .padding(10.dp)
                        .heightIn(max = 160.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "COMPLETED QUESTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        ),
                        color = GuildGold
                    )
                    if (completedQuestTitles.isEmpty()) {
                        Text(
                            text = "No completed quests yet.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        completedQuestTitles.forEachIndexed { idx, title ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.testTag("completed_quest_row_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = EmeraldSage,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen walkable dungeon chamber with joystick/tap-to-move/WASD controls,
 * stone pillar collision, patrolling mobs, floor boss, loot chests, live quest tracker,
 * and an exit portal returning directly to the town world.
 */
@Composable
fun WalkableDungeonStage(
    zone: WalkableDungeonZone,
    hero: HeroProfile,
    activeCreature: AetherCreature?,
    completedQuestTitles: List<String>,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    onGrantReward: (goldDelta: Long, xpDelta: Long, label: String) -> Unit,
    onPlaySfx: (SoundEffectKind) -> Unit,
    onSelectZone: (WalkableDungeonZone) -> Unit,
    allZones: List<WalkableDungeonZone>,
    onExitDungeon: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitDungeon)

    var playerX by remember(zone.id) { mutableFloatStateOf(500f) }
    var playerY by remember(zone.id) { mutableFloatStateOf(835f) }
    var companionX by remember(zone.id) { mutableFloatStateOf(460f) }
    var companionY by remember(zone.id) { mutableFloatStateOf(855f) }
    var facingAngle by remember(zone.id) { mutableFloatStateOf(270f) }
    var isSprinting by remember(zone.id) { mutableStateOf(false) }
    var isAttacking by remember(zone.id) { mutableStateOf(false) }
    var targetWaypoint by remember(zone.id) { mutableStateOf<Offset?>(null) }
    var joystickDx by remember(zone.id) { mutableFloatStateOf(0f) }
    var joystickDy by remember(zone.id) { mutableFloatStateOf(0f) }
    var stepCycle by remember(zone.id) { mutableFloatStateOf(0f) }

    val heroMaxHp = remember(hero.level) { (hero.level.toInt() * 45 + 110).coerceAtLeast(150) }
    var heroHp by remember(zone.id) { mutableIntStateOf(heroMaxHp) }
    var playerDamageFlash by remember(zone.id) { mutableIntStateOf(0) }
    var floatingText by remember(zone.id) { mutableStateOf<String?>(null) }
    var trackerExpanded by remember { mutableStateOf(false) }
    var bossDefeated by remember(zone.id) { mutableStateOf(false) }
    var tickCount by remember(zone.id) { mutableIntStateOf(0) }

    val enemies = remember(zone.id) {
        mutableStateListOf<WalkableEnemy>().apply { addAll(zone.enemies) }
    }
    val chests = remember(zone.id) {
        mutableStateListOf<WalkableDungeonChest>().apply { addAll(zone.chests) }
    }

    var targetedEnemyId by remember(zone.id) { mutableStateOf<String?>(null) }
    val targetedEnemy = enemies.firstOrNull { it.id == targetedEnemyId && it.isAlive }
    val heroDna = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        HeroIdentityCatalog.resolveDna(hero)
    }
    val focusRequester = remember { FocusRequester() }
    val exitPortalPos = Offset(500f, 890f)
    val accentColor = Color(zone.accentHex)

    fun resolvePillarCollision(nx: Float, ny: Float): Pair<Float, Float> {
        var rx = nx.coerceIn(70f, 930f)
        var ry = ny.coerceIn(115f, 915f)
        for (p in zone.pillars) {
            val dx = rx - p.cx
            val dy = ry - p.cy
            val dist = sqrt(dx * dx + dy * dy)
            val minDist = p.radius + 26f
            if (dist < minDist && dist > 0.01f) {
                val push = minDist / dist
                rx = p.cx + dx * push
                ry = p.cy + dy * push
            }
        }
        return rx to ry
    }

    fun tryOpenNearbyChest(): Boolean {
        for (i in chests.indices) {
            val chest = chests[i]
            if (chest.opened) continue
            val dx = chest.x - playerX
            val dy = chest.y - playerY
            if (sqrt(dx * dx + dy * dy) <= 85f) {
                chests[i] = chest.copy(opened = true)
                onPlaySfx(SoundEffectKind.REWARD)
                onGrantReward(chest.rewardGold, chest.rewardXp, chest.label)
                floatingText = "${chest.label}: +${chest.rewardGold}G, +${chest.rewardXp} XP!"
                return true
            }
        }
        return false
    }

    fun performStrike() {
        isAttacking = true
        onPlaySfx(SoundEffectKind.HIT)
        val dmg = 26 + hero.level.toInt() * 7
        var hitAny = false
        for (i in enemies.indices) {
            val foe = enemies[i]
            if (!foe.isAlive) continue
            val dx = foe.x - playerX
            val dy = foe.y - playerY
            val dist = sqrt(dx * dx + dy * dy)
            val reach = if (foe.isBoss) 118f else 98f
            if (dist <= reach) {
                hitAny = true
                val nextHp = (foe.hp - dmg).coerceAtLeast(0)
                if (nextHp <= 0) {
                    enemies[i] = foe.copy(hp = 0, respawnTicksRemaining = if (foe.isBoss) 99999 else 0, hitFlashTicks = 0)
                    onPlaySfx(SoundEffectKind.REWARD)
                    onGrantReward(foe.rewardGold, foe.rewardXp, "Slayed ${foe.name}")
                    floatingText = "Slayed ${foe.name}! +${foe.rewardGold}G +${foe.rewardXp} XP"
                    if (foe.isBoss) {
                        bossDefeated = true
                    }
                    if (targetedEnemyId == foe.id) targetedEnemyId = null
                } else {
                    enemies[i] = foe.copy(hp = nextHp, hitFlashTicks = 6)
                    targetedEnemyId = foe.id
                    floatingText = "-$dmg ${foe.name}"
                }
            }
        }
        if (!hitAny) {
            tryOpenNearbyChest()
        }
    }

    fun performPrimaryAction() {
        val distToExit = sqrt((exitPortalPos.x - playerX) * (exitPortalPos.x - playerX) + (exitPortalPos.y - playerY) * (exitPortalPos.y - playerY))
        if (distToExit <= 72f && targetedEnemy == null) {
            onExitDungeon()
            return
        }
        if (tryOpenNearbyChest()) return
        performStrike()
    }

    // Continuous 30fps-ish dungeon simulation tick (lighter on Android Lite!)
    val tickDelayMs = if (lowGraphicsMode) 33L else 20L
    LaunchedEffect(zone.id, lowGraphicsMode) {
        while (true) {
            delay(tickDelayMs)
            tickCount += 1
            val speed = if (isSprinting) 9.5f else 5.8f
            if (lowGraphicsMode) {
                // Keep movement pace equalized on 30fps lite tick
            }
            val moveScale = if (lowGraphicsMode) 1.5f else 1.0f

            var moveDx = 0f
            var moveDy = 0f
            var moved = false
            val currentWp = targetWaypoint
            if (joystickDx != 0f || joystickDy != 0f) {
                moveDx = joystickDx * speed * moveScale
                moveDy = joystickDy * speed * moveScale
                moved = true
                targetWaypoint = null
            } else if (currentWp != null) {
                val dx = currentWp.x - playerX
                val dy = currentWp.y - playerY
                val dist = sqrt(dx * dx + dy * dy)
                if (dist > 10f) {
                    val norm = (speed * moveScale) / dist
                    moveDx = dx * norm
                    moveDy = dy * norm
                    moved = true
                } else {
                    targetWaypoint = null
                }
            }

            if (moved) {
                val (nx, ny) = resolvePillarCollision(playerX + moveDx, playerY + moveDy)
                playerX = nx
                playerY = ny
                facingAngle = (atan2(moveDy, moveDx) * 180f / PI.toFloat() + 360f) % 360f
                stepCycle = (stepCycle + 0.35f) % (2f * PI.toFloat())
                val followX = playerX - cos(facingAngle * PI.toFloat() / 180f) * 42f
                val followY = playerY - sin(facingAngle * PI.toFloat() / 180f) * 42f
                companionX += (followX - companionX) * 0.16f
                companionY += (followY - companionY) * 0.16f
            }

            if (playerDamageFlash > 0) playerDamageFlash -= 1

            // Enemy patrol, chase & attack
            var nearestAliveId: String? = null
            var minDist = 115f
            for (i in enemies.indices) {
                val foe = enemies[i]
                if (!foe.isAlive) continue
                val dxToPlayer = playerX - foe.x
                val dyToPlayer = playerY - foe.y
                val distToPlayer = sqrt(dxToPlayer * dxToPlayer + dyToPlayer * dyToPlayer)
                if (distToPlayer < minDist) {
                    minDist = distToPlayer
                    nearestAliveId = foe.id
                }
                val enemySpeed = (if (foe.isBoss) 2.2f else 2.5f) * moveScale
                var nextX = foe.x
                var nextY = foe.y
                var cd = (foe.attackCooldownTicks - 1).coerceAtLeast(0)
                val flash = (foe.hitFlashTicks - 1).coerceAtLeast(0)

                if (distToPlayer <= foe.aggroRadius && distToPlayer > 48f) {
                    nextX += (dxToPlayer / distToPlayer) * enemySpeed
                    nextY += (dyToPlayer / distToPlayer) * enemySpeed
                } else if (distToPlayer > foe.aggroRadius && animationsEnabled) {
                    val angle = tickCount * 0.04f + i * 1.7f
                    val tx = foe.homeX + cos(angle) * foe.patrolRadius
                    val ty = foe.homeY + sin(angle * 0.8f) * (foe.patrolRadius * 0.55f)
                    nextX += (tx - foe.x) * 0.04f
                    nextY += (ty - foe.y) * 0.04f
                }

                if (distToPlayer <= (if (foe.isBoss) 68f else 54f) && cd == 0) {
                    cd = if (lowGraphicsMode) 36 else 52
                    val nextHp = heroHp - foe.damage
                    playerDamageFlash = 8
                    if (nextHp <= 0) {
                        heroHp = heroMaxHp
                        playerX = 500f
                        playerY = 825f
                        targetWaypoint = null
                        floatingText = "Defeated — Respawned at Entrance!"
                    } else {
                        heroHp = nextHp
                        floatingText = "${foe.name} hit you (-${foe.damage} HP)"
                    }
                }

                val (rx, ry) = resolvePillarCollision(nextX, nextY)
                enemies[i] = foe.copy(x = rx, y = ry, attackCooldownTicks = cd, hitFlashTicks = flash)
            }
            if (targetedEnemyId == null || enemies.none { it.id == targetedEnemyId && it.isAlive }) {
                targetedEnemyId = nearestAliveId
            }
        }
    }

    LaunchedEffect(isAttacking) {
        if (isAttacking) {
            delay(240)
            isAttacking = false
        }
    }
    LaunchedEffect(floatingText) {
        if (floatingText != null) {
            delay(2000)
            floatingText = null
        }
    }
    LaunchedEffect(Unit) {
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }

    val floorBrush = remember(zone.id) {
        Brush.verticalGradient(listOf(Color(zone.floorHexTop), Color(zone.floorHexBottom)))
    }
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(floorBrush)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.W, Key.DirectionUp -> { joystickDy = -1f; true }
                        Key.S, Key.DirectionDown -> { joystickDy = 1f; true }
                        Key.A, Key.DirectionLeft -> { joystickDx = -1f; true }
                        Key.D, Key.DirectionRight -> { joystickDx = 1f; true }
                        Key.Spacebar, Key.Enter -> { performPrimaryAction(); true }
                        Key.ShiftLeft, Key.ShiftRight -> { isSprinting = !isSprinting; true }
                        Key.Escape -> { onExitDungeon(); true }
                        else -> false
                    }
                } else if (event.type == KeyEventType.KeyUp) {
                    when (event.key) {
                        Key.W, Key.DirectionUp, Key.S, Key.DirectionDown -> { joystickDy = 0f; true }
                        Key.A, Key.DirectionLeft, Key.D, Key.DirectionRight -> { joystickDx = 0f; true }
                        else -> false
                    }
                } else false
            }
            .testTag("walkable_dungeon_stage")
    ) {
        val screenW = maxWidth
        val screenH = maxHeight
        val isShortLandscape = screenW > screenH && screenH < 420.dp
        val screenWidthPx = constraints.maxWidth.toFloat()
        val screenHeightPx = constraints.maxHeight.toFloat()
        val joystickSize = if (isShortLandscape) 86.dp else 104.dp
        val joystickKnobSize = if (isShortLandscape) 34.dp else 40.dp
        val primarySize = if (isShortLandscape) 62.dp else 72.dp

        // Interactive Dungeon Field
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(zone.id) {
                    detectTapGestures { tap ->
                        targetWaypoint = Offset(
                            x = ((tap.x / size.width) * 1000f).coerceIn(70f, 930f),
                            y = ((tap.y / size.height) * 1000f).coerceIn(115f, 915f)
                        )
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                fun tx(wx: Float) = (wx / 1000f) * size.width
                fun ty(wy: Float) = (wy / 1000f) * size.height

                // Dungeon stone walls border
                drawRect(
                    color = accentColor.copy(alpha = if (lowGraphicsMode) 0.45f else 0.7f),
                    topLeft = Offset(tx(45f), ty(90f)),
                    size = Size(tx(910f), ty(850f)),
                    style = Stroke(width = 4.dp.toPx())
                )

                // Subtle flagstone grid (skipped in low graphics mode)
                if (!lowGraphicsMode) {
                    for (gx in 150..850 step 140) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(tx(gx.toFloat()), ty(95f)),
                            end = Offset(tx(gx.toFloat()), ty(935f)),
                            strokeWidth = 1f
                        )
                    }
                    for (gy in 200..840 step 128) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(tx(50f), ty(gy.toFloat())),
                            end = Offset(tx(950f), ty(gy.toFloat())),
                            strokeWidth = 1f
                        )
                    }
                }

                // Exit portal ring
                drawCircle(
                    color = EmeraldSage.copy(alpha = 0.35f),
                    radius = 28.dp.toPx(),
                    center = Offset(tx(exitPortalPos.x), ty(exitPortalPos.y))
                )
                drawCircle(
                    color = EmeraldSage,
                    radius = 20.dp.toPx(),
                    center = Offset(tx(exitPortalPos.x), ty(exitPortalPos.y)),
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Pillars
                zone.pillars.forEach { p ->
                    val px = tx(p.cx)
                    val py = ty(p.cy)
                    val r = (p.radius / 1000f) * size.minDimension * 1.1f
                    drawRoundRect(
                        color = Color(0xFF282433),
                        topLeft = Offset(px - r, py - r),
                        size = Size(r * 2f, r * 2f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.55f),
                        topLeft = Offset(px - r, py - r),
                        size = Size(r * 2f, r * 2f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Tap waypoint ring
                targetWaypoint?.let { wp ->
                    drawCircle(
                        color = AetherCyan.copy(alpha = 0.7f),
                        radius = 12.dp.toPx(),
                        center = Offset(tx(wp.x), ty(wp.y)),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Weapon slash arc
                if (isAttacking) {
                    val px = tx(playerX)
                    val py = ty(playerY)
                    val rad = facingAngle * PI.toFloat() / 180f
                    val sr = 42.dp.toPx()
                    val arc = Path().apply {
                        moveTo(px, py)
                        arcTo(
                            Rect(px - sr, py - sr, px + sr, py + sr),
                            startAngleDegrees = ((rad - 0.75f) * 180f / PI.toFloat()),
                            sweepAngleDegrees = 85f,
                            forceMoveTo = false
                        )
                        close()
                    }
                    drawPath(
                        path = arc,
                        color = if (lowGraphicsMode) GuildGold.copy(alpha = 0.6f) else AetherCyan.copy(alpha = 0.65f)
                    )
                }
            }

            // Loot Chests
            chests.filter { !it.opened }.forEach { chest ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = ((chest.x / 1000f) * screenWidthPx).roundToInt() - 20.dp.roundToPx(),
                                y = ((chest.y / 1000f) * screenHeightPx).roundToInt() - 20.dp.roundToPx()
                            )
                        }
                        .clickable {
                            targetWaypoint = Offset(chest.x, chest.y)
                            tryOpenNearbyChest()
                        }
                        .testTag("dungeon_chest_${chest.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, GuildGold),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = chest.label, tint = GuildGold, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(chest.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = GuildGold)
                    }
                }
            }

            // Dungeon Enemies & Boss
            enemies.filter { it.isAlive }.forEach { foe ->
                val isTarget = foe.id == targetedEnemyId
                val foeColor = if (foe.hitFlashTicks > 0) Color.White else Color(foe.accentHex)
                val badgeSize = if (foe.isBoss) 46.dp else 34.dp
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = ((foe.x / 1000f) * screenWidthPx).roundToInt() - (badgeSize / 2).roundToPx(),
                                y = ((foe.y / 1000f) * screenHeightPx).roundToInt() - (badgeSize / 2).roundToPx()
                            )
                        }
                        .clickable {
                            targetedEnemyId = foe.id
                            targetWaypoint = Offset(foe.x, foe.y)
                            val dist = sqrt((foe.x - playerX) * (foe.x - playerX) + (foe.y - playerY) * (foe.y - playerY))
                            if (dist <= if (foe.isBoss) 118f else 98f) performStrike()
                        }
                        .testTag("dungeon_enemy_${foe.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LinearProgressIndicator(
                            progress = { (foe.hp.toFloat() / foe.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .width(if (foe.isBoss) 52.dp else 38.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = if (foe.isBoss) EmberCoral else foeColor,
                            trackColor = ObsidianBg
                        )
                        Surface(
                            color = if (isTarget) foeColor.copy(alpha = 0.35f) else ObsidianBg.copy(alpha = 0.9f),
                            shape = CircleShape,
                            border = BorderStroke(if (isTarget || foe.isBoss) 2.dp else 1.dp, if (isTarget) GuildGold else foeColor),
                            modifier = Modifier.size(badgeSize)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (foe.isBoss) Icons.Rounded.Warning else Icons.Rounded.Shield,
                                    contentDescription = foe.name,
                                    tint = foeColor,
                                    modifier = Modifier.size(if (foe.isBoss) 24.dp else 18.dp)
                                )
                            }
                        }
                        Text(
                            text = if (foe.isBoss) "BOSS: ${foe.name}" else foe.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (foe.isBoss) 9.sp else 8.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (foe.isBoss) GuildGold else foeColor
                        )
                    }
                }
            }

            // Companion
            if (activeCreature != null) {
                Box(
                    modifier = Modifier.offset {
                        IntOffset(
                            x = ((companionX / 1000f) * screenWidthPx).roundToInt() - 12.dp.roundToPx(),
                            y = ((companionY / 1000f) * screenHeightPx).roundToInt() - 12.dp.roundToPx()
                        )
                    }
                ) {
                    Surface(
                        color = EmeraldSage.copy(alpha = 0.3f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldSage),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("P", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = EmeraldSage)
                        }
                    }
                }
            }

            // Player Avatar
            Box(
                modifier = Modifier.offset {
                    IntOffset(
                        x = ((playerX / 1000f) * screenWidthPx).roundToInt() - 22.dp.roundToPx(),
                        y = ((playerY / 1000f) * screenHeightPx).roundToInt() - 22.dp.roundToPx()
                    )
                }
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(
                        2.dp,
                        if (playerDamageFlash > 0) EmberCoral else if (isSprinting) AetherCyan else GuildGold
                    ),
                    color = ObsidianBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    HeroPortraitAvatarFromDna(
                        dna = heroDna,
                        size = 42.dp,
                        lowGraphicsMode = lowGraphicsMode,
                        showBadges = false
                    )
                }
            }

            // Exit Portal Label
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = ((exitPortalPos.x / 1000f) * screenWidthPx).roundToInt() - 40.dp.roundToPx(),
                            y = ((exitPortalPos.y / 1000f) * screenHeightPx).roundToInt() - 34.dp.roundToPx()
                        )
                    }
                    .clickable { onExitDungeon() }
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, EmeraldSage)
                ) {
                    Text(
                        text = "EXIT PORTAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = EmeraldSage,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Floating Combat / Loot Text
            floatingText?.let { msg ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 70.dp)
                ) {
                    Surface(
                        color = GuildGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (bossDefeated) {
                Surface(
                    color = ObsidianSurfaceHigh.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, GuildGold),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("${zone.name} Cleared!", style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text("Boss defeated. Collect any remaining chests or exit to town.", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onExitDungeon,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Return to Town")
                            }
                            val nextZone = allZones.firstOrNull { it.id != zone.id }
                            if (nextZone != null) {
                                OutlinedButton(
                                    onClick = { onSelectZone(nextZone) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Next: ${nextZone.name.substringBefore(" ")}")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top HUD Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.92f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, accentColor)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(zone.name, style = MaterialTheme.typography.labelLarge, color = accentColor, fontWeight = FontWeight.Bold)
                    Text("HP $heroHp/$heroMaxHp • ${hero.gold}G", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                    LinearProgressIndicator(
                        progress = { (heroHp.toFloat() / heroMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .width(120.dp)
                            .height(5.dp)
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (heroHp < heroMaxHp * 0.3f) EmberCoral else EmeraldSage,
                        trackColor = ObsidianSurface
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldSage),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = onExitDungeon)
                            .testTag("exit_walkable_dungeon_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Exit Dungeon", tint = EmeraldSage, modifier = Modifier.size(16.dp))
                            Text("Exit", style = MaterialTheme.typography.labelSmall, color = EmeraldSage, fontWeight = FontWeight.Bold)
                        }
                    }
                    LiveQuestTrackerOverlay(
                        completedQuestTitles = completedQuestTitles,
                        expanded = trackerExpanded,
                        onToggleExpanded = { trackerExpanded = !trackerExpanded }
                    )
                }
                // Quick zone switcher pills
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    allZones.forEach { z ->
                        val active = z.id == zone.id
                        Surface(
                            color = if (active) Color(z.accentHex) else ObsidianBg.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(z.accentHex)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onSelectZone(z) }
                                .testTag("dungeon_zone_chip_${z.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = z.name.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = if (active) ObsidianBg else Color(z.accentHex)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(joystickSize)
                    .clip(CircleShape)
                    .background(ObsidianBg.copy(alpha = 0.82f))
                    .border(BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)), CircleShape)
                    .pointerInput(zone.id) {
                        detectDragGestures(
                            onDragStart = { off ->
                                val r = size.width / 2f
                                val dx = (off.x - r) / r
                                val dy = (off.y - r) / r
                                val len = sqrt(dx * dx + dy * dy)
                                if (len > 0.05f) {
                                    val n = if (len > 1f) 1f / len else 1f
                                    joystickDx = dx * n
                                    joystickDy = dy * n
                                }
                            },
                            onDrag = { change, amt ->
                                change.consume()
                                val r = size.width / 2f
                                val dx = (joystickDx * r + amt.x) / r
                                val dy = (joystickDy * r + amt.y) / r
                                val len = sqrt(dx * dx + dy * dy)
                                val n = if (len > 1f) 1f / len else 1f
                                joystickDx = dx * n
                                joystickDy = dy * n
                            },
                            onDragEnd = { joystickDx = 0f; joystickDy = 0f },
                            onDragCancel = { joystickDx = 0f; joystickDy = 0f }
                        )
                    }
            ) {
                Surface(
                    color = accentColor,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(joystickKnobSize)
                        .offset(
                            x = (joystickDx * (joystickSize.value * 0.28f)).dp,
                            y = (joystickDy * (joystickSize.value * 0.28f)).dp
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = "Move", tint = ObsidianBg, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Surface(
                    color = if (isSprinting) EmberCoral else ObsidianBg.copy(alpha = 0.88f),
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, EmberCoral),
                    modifier = Modifier
                        .size(50.dp)
                        .clickable { isSprinting = !isSprinting }
                        .testTag("dungeon_sprint_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.FlashOn, contentDescription = "Sprint", tint = if (isSprinting) ObsidianBg else EmberCoral)
                    }
                }
                Surface(
                    color = if (targetedEnemy != null) EmberCoral else GuildGold,
                    shape = CircleShape,
                    border = BorderStroke(2.dp, ObsidianBg),
                    modifier = Modifier
                        .size(primarySize)
                        .clickable { performPrimaryAction() }
                        .testTag("dungeon_strike_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Strike", tint = ObsidianBg, modifier = Modifier.size(22.dp))
                        Text(
                            text = if (targetedEnemy != null) "STRIKE" else "ACT",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                            color = ObsidianBg
                        )
                    }
                }
            }
        }
    }
}
