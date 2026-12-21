package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.SoundEffectKind
import com.example.data.EndgameProgressionState
import com.example.model.BattleLootCatalog
import com.example.model.DungeonFloorModifier
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.DungeonRoomType
import com.example.model.DungeonRunState
import com.example.model.GameWorldCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.HeroProfile
import com.example.model.HiddenDungeonTemplate
import com.example.model.PuzzleKind
import com.example.model.QuestDungeonTemplate
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MysteryDungeonScreen(
    hero: HeroProfile,
    dungeon: DungeonRunState?,
    aiBusy: Boolean,
    flavorLoadingRoomIds: Set<String> = emptySet(),
    isMusicMuted: Boolean = false,
    endgameState: EndgameProgressionState = EndgameProgressionState(),
    onToggleMusicMute: () -> Unit = {},
    onEnterNewDungeon: () -> Unit,
    onEnterEndlessSpire: (startFresh: Boolean) -> Unit = {},
    onEnterHiddenDungeon: (HiddenDungeonTemplate) -> Unit,
    onEnterQuestDungeon: (QuestDungeonTemplate) -> Unit,
    onReturnToHub: () -> Unit,
    onMoveToRoom: (String) -> Unit,
    onUpdatePuzzle: (String, DungeonPuzzle) -> Unit,
    onPlayPuzzleSfx: (SoundEffectKind) -> Unit = {},
    onClaimTreasure: (String) -> Unit,
    onClearShrine: (String) -> Unit,
    onBondWildCreature: (String) -> Unit,
    onStartCombat: (DungeonRoom) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dungeon_sanctum_1797824845367),
                    contentDescription = "Shifting Mystery Dungeon",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f)))
                        )
                )
                Surface(
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    IconButton(
                        onClick = onToggleMusicMute,
                        modifier = Modifier.testTag("dungeon_music_mute_button")
                    ) {
                        Icon(
                            imageVector = if (isMusicMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isMusicMuted) "Unmute Dungeon music" else "Mute Dungeon music",
                            tint = if (isMusicMuted) MaterialTheme.colorScheme.onSurfaceVariant else AetherCyan
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = dungeon?.themeName ?: "THE SHIFTING SANCTUM",
                        style = MaterialTheme.typography.titleLarge,
                        color = GuildGold
                    )
                    Text(
                        text = if (dungeon == null) {
                            "Cleared Floors: ${hero.dungeonsCleared} • Spire Best: Floor ${endgameState.spireBestFloor}"
                        } else {
                            val tag = when {
                                dungeon.isEndlessSpire -> "ENDLESS SPIRE • "
                                dungeon.isHiddenDungeon -> "SECRET SANCTUM • "
                                else -> ""
                            }
                            "${tag}Floor ${dungeon.floorNumber} • Gold +${dungeon.runGoldEarned} • AP +${dungeon.runApEarned}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dungeon?.isEndlessSpire == true) EmberCoral else if (dungeon?.isHiddenDungeon == true) AmethystArcane else AetherCyan
                    )
                }
            }
        }

        if (dungeon == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Procedural Mystery Expedition", style = MaterialTheme.typography.titleMedium, color = GuildGold)
                        Text(
                            "Every expedition reshapes the sanctum's corridors, floor modifiers, wild creature dens, and hand-designed puzzles while the AI Game Master weaves custom clues.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = onEnterNewDungeon,
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("enter_dungeon_button")
                        ) {
                            Icon(Icons.Rounded.Explore, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Enter New Dungeon Instance (Floor ${hero.dungeonsCleared + 1})")
                        }
                    }
                }
            }

            item {
                val hasActiveClimb = endgameState.spireCurrentFloor > 0 && endgameState.spireCarryHp > 0
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.5.dp, EmberCoral)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Whatshot, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(20.dp))
                                Text("Endless Challenge Spire", style = MaterialTheme.typography.titleMedium, color = EmberCoral)
                            }
                            Text(
                                text = "Best: Floor ${endgameState.spireBestFloor}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GuildGold
                            )
                        }
                        Text(
                            text = if (hasActiveClimb) {
                                "Ongoing climb at Floor ${endgameState.spireCurrentFloor} (Carried HP: ${endgameState.spireCarryHp}). Hero HP carries across floors until you fall!"
                            } else {
                                "Endless escalating floors with random floor modifiers & Phase II bosses. Carry your remaining HP between floors—defeat resets your run!"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = { onEnterEndlessSpire(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("enter_endless_spire_button")
                        ) {
                            Icon(Icons.Rounded.Whatshot, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (hasActiveClimb) {
                                    "Continue Spire Climb (Floor ${endgameState.spireCurrentFloor + 1})"
                                } else {
                                    "Enter Endless Spire (Floor 1)"
                                }
                            )
                        }
                        if (hasActiveClimb) {
                            OutlinedButton(
                                onClick = { onEnterEndlessSpire(true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("restart_endless_spire_button")
                            ) {
                                Text("Restart Spire from Floor 1 (Full HP)")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Secret Sanctums (Unlocked via Battle Insights)",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmethystArcane
                )
            }

            BattleLootCatalog.hiddenDungeons.forEach { hidden ->
                item(key = hidden.id) {
                    val collected = BattleLootCatalog.insightCountFor(hero, hidden)
                    val isUnlocked = collected >= hidden.requiredInsights
                    val progress = (collected.toFloat() / hidden.requiredInsights.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (isUnlocked) AmethystArcane else ObsidianOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(hidden.name, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text(hidden.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isUnlocked) {
                                    Text("DISCOVERED", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Hidden", tint = AmethystArcane, modifier = Modifier.size(15.dp))
                                        Text("$collected/${hidden.requiredInsights}", style = MaterialTheme.typography.labelSmall, color = AmethystArcane)
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isUnlocked) EmeraldSage else AmethystArcane,
                                trackColor = ObsidianSurfaceHigh
                            )

                            Text(
                                text = "Exclusive Foes: ${hidden.exclusiveMonsters.joinToString(", ")} • ${hidden.rewardHighlight}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )

                            Button(
                                onClick = { onEnterHiddenDungeon(hidden) },
                                enabled = isUnlocked,
                                colors = ButtonDefaults.buttonColors(containerColor = AmethystArcane, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("enter_hidden_${hidden.id}")
                            ) {
                                Icon(if (isUnlocked) Icons.Rounded.Explore else Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isUnlocked) "Enter Secret Sanctum (Lv.${hidden.minRecommendedLevel}+)"
                                    else "Gather ${hidden.requiredInsights - collected} More Battle Insight(s)"
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Guild Expeditions (Unlocked via Guild Quests)",
                    style = MaterialTheme.typography.titleMedium,
                    color = GuildGold
                )
            }

            val completedQuests = GuildQuestCatalog.completedQuestCount(hero)
            GuildQuestCatalog.questDungeons.forEach { questDungeon ->
                item(key = questDungeon.id) {
                    val isUnlocked = GuildQuestCatalog.isQuestDungeonUnlocked(hero, questDungeon)
                    val progress = (completedQuests.toFloat() / questDungeon.requiredQuestsCompleted.coerceAtLeast(1)).coerceIn(0f, 1f)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                        border = BorderStroke(1.dp, if (isUnlocked) GuildGold else ObsidianOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(questDungeon.name, style = MaterialTheme.typography.titleSmall, color = GuildGold)
                                    Text(questDungeon.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isUnlocked) {
                                    Text("SANCTIONED", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = GuildGold, modifier = Modifier.size(15.dp))
                                        Text("$completedQuests/${questDungeon.requiredQuestsCompleted}", style = MaterialTheme.typography.labelSmall, color = GuildGold)
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isUnlocked) EmeraldSage else GuildGold,
                                trackColor = ObsidianSurfaceHigh
                            )

                            Text(
                                text = "Exclusive Foes: ${questDungeon.exclusiveMonsters.joinToString(", ")} • ${questDungeon.rewardHighlight}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )

                            Button(
                                onClick = { onEnterQuestDungeon(questDungeon) },
                                enabled = isUnlocked,
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("enter_quest_dungeon_${questDungeon.id}")
                            ) {
                                Icon(if (isUnlocked) Icons.Rounded.Explore else Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (isUnlocked) "Enter Guild Dungeon (Lv.${questDungeon.minRecommendedLevel}+)"
                                    else "Complete ${questDungeon.requiredQuestsCompleted - completedQuests} More Guild Quest(s)"
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val currentRoom = dungeon.rooms[dungeon.currentRoomId]!!

            // 4x4 Interactive Dungeon Map
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sanctum Map", style = MaterialTheme.typography.titleSmall, color = AetherCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = onReturnToHub,
                                    modifier = Modifier.testTag("dungeon_gate_hub_button")
                                ) {
                                    Text("Gate Hub", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { if (dungeon.isEndlessSpire) onEnterEndlessSpire(true) else onEnterNewDungeon() },
                                    modifier = Modifier.testTag("regenerate_dungeon_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("New", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (dungeon.floorModifier != DungeonFloorModifier.NONE || dungeon.isEndlessSpire) {
                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (dungeon.isEndlessSpire) EmberCoral else AmethystArcane)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Floor Modifier: ${dungeon.floorModifier.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (dungeon.isEndlessSpire) EmberCoral else GuildGold
                                    )
                                    Text(
                                        text = dungeon.floorModifier.summary +
                                            if (dungeon.isEndlessSpire && endgameState.spireCarryHp > 0) {
                                                " • Spire Carried HP: ${endgameState.spireCarryHp}"
                                            } else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (r in 0 until dungeon.gridSize) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    for (c in 0 until dungeon.gridSize) {
                                        val room = dungeon.rooms["r_${r}_${c}"]!!
                                        val isCurrent = room.id == currentRoom.id
                                        val isReachable = currentRoom.connectedTo.contains(room.id)
                                        val symbol = when {
                                            isCurrent -> "HERO"
                                            !room.visited && !isReachable -> "?"
                                            room.type == DungeonRoomType.BOSS_STAIRS -> "BOSS"
                                            room.type == DungeonRoomType.PUZZLE_CHAMBER -> "PUZ"
                                            room.type == DungeonRoomType.CLUE_SHRINE -> "CLUE"
                                            room.type == DungeonRoomType.TREASURE -> "LOOT"
                                            room.type == DungeonRoomType.CREATURE_DEN -> "BEAST"
                                            room.type == DungeonRoomType.SKIRMISH -> "FOE"
                                            else -> "START"
                                        }
                                        Surface(
                                            color = when {
                                                isCurrent -> GuildGold
                                                room.cleared -> ObsidianSurfaceHigh
                                                isReachable -> AetherCyan.copy(alpha = 0.22f)
                                                else -> ObsidianBg
                                            },
                                            border = BorderStroke(
                                                width = if (isReachable || isCurrent) 1.5.dp else 1.dp,
                                                color = when {
                                                    isCurrent -> GuildGold
                                                    isReachable -> AetherCyan
                                                    room.cleared -> EmeraldSage.copy(alpha = 0.5f)
                                                    else -> ObsidianOutline
                                                }
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1.35f)
                                                .clickable(enabled = isReachable) { onMoveToRoom(room.id) }
                                                .testTag("dungeon_cell_${r}_${c}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = symbol,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isCurrent) ObsidianBg else if (room.cleared) EmeraldSage else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Current Room Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, GuildGold)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currentRoom.type.label, style = MaterialTheme.typography.titleLarge, color = GuildGold)
                            if (currentRoom.cleared) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Cleared", tint = EmeraldSage, modifier = Modifier.size(16.dp))
                                    Text("Cleared", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                                }
                            }
                        }

                        Text(currentRoom.roomDescription, style = MaterialTheme.typography.bodyMedium)

                        val isRoomFlavorLoading = flavorLoadingRoomIds.contains(currentRoom.id)
                        if (isRoomFlavorLoading && currentRoom.aiClueText.isBlank()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AetherCyan)
                                Text("AI Game Master inscribing room clue...", style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                            }
                        } else if (currentRoom.aiClueText.isNotBlank()) {
                            Surface(
                                color = ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "GM Clue: ${currentRoom.aiClueText}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AmethystArcane
                                    )
                                }
                            }
                        }

                        // Room-Specific Interaction
                        when (currentRoom.type) {
                            DungeonRoomType.PUZZLE_CHAMBER -> {
                                val puzzle = currentRoom.puzzle
                                if (puzzle != null) {
                                    HandDesignedPuzzlePanel(
                                        puzzle = puzzle,
                                        onUpdate = { updated ->
                                            val solvedNow = updated.checkSolved()
                                            onPlayPuzzleSfx(if (solvedNow && !puzzle.solved) SoundEffectKind.PUZZLE_SOLVE else SoundEffectKind.PUZZLE_TAP)
                                            onUpdatePuzzle(currentRoom.id, updated)
                                        }
                                    )
                                }
                            }

                            DungeonRoomType.CLUE_SHRINE -> {
                                if (!currentRoom.cleared) {
                                    Button(
                                        onClick = { onClearShrine(currentRoom.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AetherCyan, contentColor = ObsidianBg),
                                        modifier = Modifier.fillMaxWidth().testTag("claim_shrine_button")
                                    ) {
                                        Text("Record Shrine Clue (+12 AP)")
                                    }
                                }
                            }

                            DungeonRoomType.TREASURE -> {
                                if (!currentRoom.cleared) {
                                    Button(
                                        onClick = { onClaimTreasure(currentRoom.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                        modifier = Modifier.fillMaxWidth().testTag("open_treasure_button")
                                    ) {
                                        Text("Open Relic Vault (+65G, +2 Spheres)")
                                    }
                                }
                            }

                            DungeonRoomType.CREATURE_DEN -> {
                                val species = GameWorldCatalog.speciesById(currentRoom.wildSpeciesId ?: "ember_lynx")
                                Text(
                                    text = "Wild ${species.archetypeName} (${species.element.displayName}) • ${species.combatEffectSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSage
                                )
                                if (!currentRoom.cleared) {
                                    Button(
                                        onClick = { onBondWildCreature(currentRoom.id) },
                                        enabled = !aiBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                        modifier = Modifier.fillMaxWidth().testTag("bond_wild_creature_button")
                                    ) {
                                        Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Bond & Generate AI Creature Lore")
                                    }
                                }
                            }

                            DungeonRoomType.SKIRMISH, DungeonRoomType.BOSS_STAIRS -> {
                                Text(
                                    text = "${currentRoom.enemyName} • HP ${currentRoom.enemyHp} • ATK ${currentRoom.enemyAtk}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmberCoral
                                )
                                if (!currentRoom.cleared) {
                                    Button(
                                        onClick = { onStartCombat(currentRoom) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmberCoral, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("start_dungeon_combat_button")
                                    ) {
                                        Icon(Icons.Rounded.Security, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Engage in Action Combat!")
                                    }
                                } else if (currentRoom.type == DungeonRoomType.BOSS_STAIRS) {
                                    Button(
                                        onClick = {
                                            if (dungeon.isEndlessSpire) {
                                                onEnterEndlessSpire(false)
                                            } else {
                                                onEnterNewDungeon()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (dungeon.isEndlessSpire) EmberCoral else GuildGold,
                                            contentColor = ObsidianBg
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("descend_next_floor_button")
                                    ) {
                                        Text(
                                            if (dungeon.isEndlessSpire) {
                                                "Descend to Spire Floor ${dungeon.spireFloor + 1} (Carry ${endgameState.spireCarryHp} HP)"
                                            } else {
                                                "Descend to Floor ${dungeon.floorNumber + 1}"
                                            }
                                        )
                                    }
                                }
                            }

                            DungeonRoomType.ENTRANCE -> {
                                Text("Select a highlighted adjacent room on the map above to explore.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HandDesignedPuzzlePanel(
    puzzle: DungeonPuzzle,
    onUpdate: (DungeonPuzzle) -> Unit
) {
    val elements = listOf("Ember", "Tide", "Gale", "Stone")

    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (puzzle.solved) EmeraldSage else AetherCyan)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(puzzle.title, style = MaterialTheme.typography.titleMedium, color = AetherCyan)
            Text(puzzle.rulesPrompt, style = MaterialTheme.typography.bodySmall)

            if (puzzle.kind != PuzzleKind.CIPHER_LOCK || puzzle.targetCode.size != 3) {
                puzzle.logicHints.forEach { hint ->
                    Text("• $hint", style = MaterialTheme.typography.bodySmall, color = GuildGold)
                }
            }

            when (puzzle.kind) {
                PuzzleKind.RUNE_SUM -> {
                    val currentSum = puzzle.plateValues.zip(puzzle.selectedPlates).sumOf { (v, on) -> if (on) v else 0 }
                    Text(
                        text = "Current Sum: $currentSum / ${puzzle.targetSum}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (puzzle.solved) EmeraldSage else GuildGold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        puzzle.plateValues.forEachIndexed { idx, value ->
                            val active = puzzle.selectedPlates.getOrElse(idx) { false }
                            Button(
                                onClick = {
                                    if (!puzzle.solved) {
                                        val nextSelected = puzzle.selectedPlates.toMutableList()
                                        while (nextSelected.size <= idx) nextSelected.add(false)
                                        nextSelected[idx] = !active
                                        onUpdate(puzzle.copy(selectedPlates = nextSelected))
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) GuildGold else ObsidianSurface,
                                    contentColor = if (active) ObsidianBg else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("puzzle_plate_$idx")
                            ) {
                                Text("$value", maxLines = 1)
                            }
                        }
                    }
                }

                PuzzleKind.ELEMENT_PILLARS -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        puzzle.currentElements.forEachIndexed { idx, el ->
                            OutlinedButton(
                                onClick = {
                                    if (!puzzle.solved) {
                                        val nextIdx = (elements.indexOf(el) + 1) % elements.size
                                        val updated = puzzle.currentElements.toMutableList()
                                        updated[idx] = elements[nextIdx]
                                        onUpdate(puzzle.copy(currentElements = updated))
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("puzzle_pillar_$idx")
                            ) {
                                Text(el, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }

                PuzzleKind.CIPHER_LOCK -> {
                    val code = if (puzzle.currentCode.size == 3) puzzle.currentCode else listOf(1, 1, 1)
                    val target = puzzle.targetCode
                    if (target.size == 3) {
                        val eq1Current = code[0] + code[1]
                        val eq1Target = target[0] + target[1]
                        val eq1Ok = eq1Current == eq1Target

                        val eq2Current = code[1] + code[2]
                        val eq2Target = target[1] + target[2]
                        val eq2Ok = eq2Current == eq2Target

                        val eq3Ok = code[2] == target[2]

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${if (eq1Ok) "✓" else "•"} Dial 1 + Dial 2 = $eq1Current (Target: $eq1Target)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (eq1Ok) EmeraldSage else GuildGold
                            )
                            Text(
                                text = "${if (eq2Ok) "✓" else "•"} Dial 2 + Dial 3 = $eq2Current (Target: $eq2Target)",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (eq2Ok) EmeraldSage else GuildGold
                            )
                            Text(
                                text = "${if (eq3Ok) "✓" else "•"} Dial 3 = ${code[2]} (Target: ${target[2]}, ${if (target[2] % 2 == 0) "even" else "odd"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (eq3Ok) EmeraldSage else GuildGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        code.forEachIndexed { idx, digit ->
                            Surface(
                                color = ObsidianSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (puzzle.solved) EmeraldSage else ObsidianOutline),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Dial ${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            if (!puzzle.solved) {
                                                val updated = code.toMutableList()
                                                updated[idx] = (digit % 6) + 1
                                                onUpdate(puzzle.copy(currentCode = updated))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("puzzle_dial_$idx")
                                    ) {
                                        Text(
                                            text = "$digit",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (puzzle.solved) EmeraldSage else GuildGold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                if (!puzzle.solved) {
                                                    val updated = code.toMutableList()
                                                    updated[idx] = if (digit <= 1) 6 else digit - 1
                                                    onUpdate(puzzle.copy(currentCode = updated))
                                                }
                                            },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("puzzle_dial_dec_$idx")
                                        ) {
                                            Text("-", style = MaterialTheme.typography.titleMedium)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (!puzzle.solved) {
                                                    val updated = code.toMutableList()
                                                    updated[idx] = (digit % 6) + 1
                                                    onUpdate(puzzle.copy(currentCode = updated))
                                                }
                                            },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("puzzle_dial_inc_$idx")
                                        ) {
                                            Text("+", style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (puzzle.solved) {
                Text("Mechanism Unlocked! (+55G, +20 AP, +1 Mana Sphere)", style = MaterialTheme.typography.labelLarge, color = EmeraldSage)
            }
        }
    }
}
