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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.audio.SoundEffectKind
import com.example.data.EndgameProgressionState
import com.example.model.BattleLootCatalog
import com.example.model.DungeonBiome
import com.example.model.DungeonFloorModifier
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.DungeonRoomType
import com.example.model.DungeonRunState
import com.example.model.GameWorldCatalog
import com.example.model.GuildQuestCatalog
import com.example.model.HeroProfile
import com.example.model.HiddenDungeonTemplate
import com.example.model.MysteryDungeonGenerator
import com.example.model.PuzzleKind
import com.example.model.QuestDungeonTemplate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.components.DismissibleHintBanner
import com.example.ui.components.GameHintIds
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
    showDungeonHint: Boolean = true,
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    onDismissDungeonHint: () -> Unit = {},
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
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight && maxWidth >= 680.dp
        val dungeonMapCardBlock: @Composable (DungeonRunState, DungeonRoom) -> Unit = { activeDungeon, activeRoom ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val biome = activeDungeon.biome()
                    val biomeIcon = when (biome) {
                        DungeonBiome.FOREST_GROVE -> Icons.Rounded.Park
                        DungeonBiome.AMBER_CLOCKWORK -> Icons.Rounded.Build
                        DungeonBiome.MIRROR_LABYRINTH -> Icons.Rounded.Diamond
                        DungeonBiome.FROST_CAVERN -> Icons.Rounded.AcUnit
                        DungeonBiome.EMBER_CRUCIBLE -> Icons.Rounded.Whatshot
                        DungeonBiome.ASTRAL_SPIRE -> Icons.Rounded.AutoAwesome
                        DungeonBiome.STONE_CATACOMBS -> Icons.Rounded.Castle
                    }
                    val biomeAccent = when (biome) {
                        DungeonBiome.FOREST_GROVE -> EmeraldSage
                        DungeonBiome.AMBER_CLOCKWORK -> GuildGold
                        DungeonBiome.MIRROR_LABYRINTH -> AetherCyan
                        DungeonBiome.FROST_CAVERN -> Color(0xFF8BE9FD)
                        DungeonBiome.EMBER_CRUCIBLE -> EmberCoral
                        DungeonBiome.ASTRAL_SPIRE -> AmethystArcane
                        DungeonBiome.STONE_CATACOMBS -> AetherCyan
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f).testTag("dungeon_biome_badge")
                        ) {
                            Icon(biomeIcon, contentDescription = biome.displayName, tint = biomeAccent, modifier = Modifier.size(18.dp))
                            Text("${biome.displayName} Map", style = MaterialTheme.typography.titleSmall, color = biomeAccent)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = onReturnToHub,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("dungeon_gate_hub_button")
                            ) {
                                Text("Gate Hub", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { if (activeDungeon.isEndlessSpire) onEnterEndlessSpire(true) else onEnterNewDungeon() },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("regenerate_dungeon_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    if (activeDungeon.floorModifier != DungeonFloorModifier.NONE || activeDungeon.isEndlessSpire) {
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeDungeon.isEndlessSpire) EmberCoral else AmethystArcane)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Floor Modifier: ${activeDungeon.floorModifier.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (activeDungeon.isEndlessSpire) EmberCoral else GuildGold
                                )
                                Text(
                                    text = activeDungeon.floorModifier.summary +
                                        if (activeDungeon.isEndlessSpire && endgameState.spireCarryHp > 0) {
                                            " • Spire Carried HP: ${endgameState.spireCarryHp}"
                                        } else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan
                                )
                            }
                        }
                    }

                    DungeonFloorplanMap(
                        dungeon = activeDungeon,
                        currentRoom = activeRoom,
                        lowGraphicsMode = lowGraphicsMode || !animationsEnabled,
                        onMoveToRoom = onMoveToRoom
                    )
                }
            }
        }

        val currentRoomCardBlock: @Composable (DungeonRunState, DungeonRoom) -> Unit = { activeDungeon, activeRoom ->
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
                        Text(activeRoom.type.label, style = MaterialTheme.typography.titleLarge, color = GuildGold)
                        if (activeRoom.cleared) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Cleared", tint = EmeraldSage, modifier = Modifier.size(16.dp))
                                Text("Cleared", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            }
                        }
                    }

                    Text(activeRoom.roomDescription, style = MaterialTheme.typography.bodyMedium)

                    val isRoomFlavorLoading = flavorLoadingRoomIds.contains(activeRoom.id)
                    if (isRoomFlavorLoading && activeRoom.aiClueText.isBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AetherCyan)
                            Text("AI Game Master inscribing room clue...", style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                        }
                    } else if (activeRoom.aiClueText.isNotBlank()) {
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
                                    text = "GM Clue: ${activeRoom.aiClueText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AmethystArcane
                                )
                            }
                        }
                    }

                    when (activeRoom.type) {
                        DungeonRoomType.PUZZLE_CHAMBER -> {
                            val puzzle = activeRoom.puzzle
                            if (puzzle != null) {
                                HandDesignedPuzzlePanel(
                                    puzzle = puzzle,
                                    onUpdate = { updated ->
                                        val solvedNow = updated.checkSolved()
                                        onPlayPuzzleSfx(if (solvedNow && !puzzle.solved) SoundEffectKind.PUZZLE_SOLVE else SoundEffectKind.PUZZLE_TAP)
                                        onUpdatePuzzle(activeRoom.id, updated)
                                    }
                                )
                            }
                        }

                        DungeonRoomType.CLUE_SHRINE -> {
                            ShrineClueSearchMiniGame(
                                room = activeRoom,
                                biome = activeDungeon.biome(),
                                floorNumber = activeDungeon.floorNumber,
                                lowGraphicsMode = lowGraphicsMode || !animationsEnabled,
                                onPlaySfx = onPlayPuzzleSfx,
                                onCompleted = { onClearShrine(activeRoom.id) }
                            )
                        }

                        DungeonRoomType.TREASURE -> {
                            if (!activeRoom.cleared) {
                                Button(
                                    onClick = { onClaimTreasure(activeRoom.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_treasure_button")
                                ) {
                                    Text("Open Relic Vault (+65G, +2 Spheres)")
                                }
                            }
                        }

                        DungeonRoomType.CREATURE_DEN -> {
                            val species = GameWorldCatalog.speciesById(activeRoom.wildSpeciesId ?: "ember_lynx")
                            Text(
                                text = "Wild ${species.archetypeName} (${species.element.displayName}) • ${species.combatEffectSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldSage
                            )
                            if (!activeRoom.cleared) {
                                Button(
                                    onClick = { onBondWildCreature(activeRoom.id) },
                                    enabled = !aiBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSage, contentColor = ObsidianBg),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("bond_wild_creature_button")
                                ) {
                                    Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Bond & Generate AI Creature Lore")
                                }
                            }
                        }

                        DungeonRoomType.SKIRMISH, DungeonRoomType.BOSS_STAIRS -> {
                            Text(
                                text = "${activeRoom.enemyName} • HP ${activeRoom.enemyHp} • ATK ${activeRoom.enemyAtk}",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmberCoral
                            )
                            if (!activeRoom.cleared) {
                                Button(
                                    onClick = { onStartCombat(activeRoom) },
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
                            } else if (activeRoom.type == DungeonRoomType.BOSS_STAIRS) {
                                Button(
                                    onClick = {
                                        if (activeDungeon.isEndlessSpire) {
                                            onEnterEndlessSpire(false)
                                        } else {
                                            onEnterNewDungeon()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (activeDungeon.isEndlessSpire) EmberCoral else GuildGold,
                                        contentColor = ObsidianBg
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("descend_next_floor_button")
                                ) {
                                    Text(
                                        if (activeDungeon.isEndlessSpire) {
                                            "Descend to Spire Floor ${activeDungeon.spireFloor + 1} (Carry ${endgameState.spireCarryHp} HP)"
                                        } else {
                                            "Descend to Floor ${activeDungeon.floorNumber + 1}"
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isLandscape) 108.dp else 155.dp)
                        .clip(RoundedCornerShape(20.dp))
            ) {
                DepthParallaxStage(
                    imageResId = R.drawable.img_dungeon_sanctum_1797824845367,
                    contentDescription = "Shifting Mystery Dungeon",
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = lowGraphicsMode,
                    accentColor = AmethystArcane,
                    secondaryAccent = AetherCyan,
                    cameraPreset = DepthCameraPreset.DOLLY_PUSH,
                    showHorizonGrid = false,
                    modifier = Modifier.fillMaxSize()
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

        item {
            DismissibleHintBanner(
                hintId = GameHintIds.DUNGEON_EXPLORE,
                text = if (dungeon == null) {
                    "Pick an expedition below—Endless Spire tests how far you climb on one HP bar, while Secret Sanctums unlock from battle drops."
                } else {
                    "Tap any glowing cyan chamber connected by a stone corridor to move, solve mechanisms, open chests, or engage foes."
                },
                visible = showDungeonHint,
                animationsEnabled = animationsEnabled,
                accentColor = AetherCyan,
                onDismiss = { onDismissDungeonHint() }
            )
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
                                    text = if (isUnlocked) "Enter Guild Dungeon (Lv.${questDungeon.minRecommendedLevel}+)"
                                    else "Locked Expedition",
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val currentRoom = dungeon.rooms[dungeon.currentRoomId] ?: dungeon.rooms.values.firstOrNull()
            if (currentRoom == null) {
                item {
                    Text(
                        text = "Dungeon chamber data could not be loaded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EmberCoral,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (isLandscape) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(0.95f)) {
                            dungeonMapCardBlock(dungeon, currentRoom)
                        }
                        Box(modifier = Modifier.weight(1.05f)) {
                            currentRoomCardBlock(dungeon, currentRoom)
                        }
                    }
                }
            } else {
                item { dungeonMapCardBlock(dungeon, currentRoom) }
                item { currentRoomCardBlock(dungeon, currentRoom) }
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

private data class BiomeFloorPalette(
    val bedrock: Color,
    val corridorTrim: Color,
    val corridorLit: Color,
    val corridorDim: Color,
    val wallVisited: Color,
    val wallUnexplored: Color,
    val floorRevealed: Color,
    val floorFog: Color,
    val floorAccent: Color,
    val accentColor: Color,
    val cornerDp: Float,
    val corridorWidthDp: Float
)

private fun paletteForBiome(biome: DungeonBiome): BiomeFloorPalette = when (biome) {
    DungeonBiome.FOREST_GROVE -> BiomeFloorPalette(
        bedrock = Color(0xFF0A140E),
        corridorTrim = Color(0xFF3E3122),      // Timber root border
        corridorLit = Color(0xFF6B5335),       // Wooden plank / mossy trail
        corridorDim = Color(0xFF1F2B20),
        wallVisited = Color(0xFF2E5C3E),       // Leafy canopy hedge
        wallUnexplored = Color(0xFF1B3323),
        floorRevealed = Color(0xFF15261B),     // Mossy forest clearing
        floorFog = Color(0xFF0E1A12),
        floorAccent = Color(0xFF376E4A),
        accentColor = EmeraldSage,
        cornerDp = 15f,
        corridorWidthDp = 10f
    )
    DungeonBiome.FROST_CAVERN -> BiomeFloorPalette(
        bedrock = Color(0xFF08121B),
        corridorTrim = Color(0xFF2B4F6E),
        corridorLit = Color(0xFF538BB3),
        corridorDim = Color(0xFF162838),
        wallVisited = Color(0xFF47789E),
        wallUnexplored = Color(0xFF1E374D),
        floorRevealed = Color(0xFF102436),
        floorFog = Color(0xFF0C1824),
        floorAccent = Color(0xFF6ED8FA),
        accentColor = Color(0xFF8BE9FD),
        cornerDp = 4f,
        corridorWidthDp = 8f
    )
    DungeonBiome.EMBER_CRUCIBLE -> BiomeFloorPalette(
        bedrock = Color(0xFF170B0B),
        corridorTrim = Color(0xFF4E231C),
        corridorLit = Color(0xFF8F3822),
        corridorDim = Color(0xFF2A1412),
        wallVisited = Color(0xFF6E352A),
        wallUnexplored = Color(0xFF361A16),
        floorRevealed = Color(0xFF241313),
        floorFog = Color(0xFF160B0B),
        floorAccent = EmberCoral,
        accentColor = EmberCoral,
        cornerDp = 5f,
        corridorWidthDp = 9f
    )
    DungeonBiome.MIRROR_LABYRINTH -> BiomeFloorPalette(
        bedrock = Color(0xFF090D1C),
        corridorTrim = Color(0xFF2B4268),
        corridorLit = Color(0xFF4376A3),
        corridorDim = Color(0xFF172238),
        wallVisited = Color(0xFF426A9C),
        wallUnexplored = Color(0xFF21314F),
        floorRevealed = Color(0xFF121C30),
        floorFog = Color(0xFF0C1120),
        floorAccent = AetherCyan,
        accentColor = AetherCyan,
        cornerDp = 2f,
        corridorWidthDp = 7f
    )
    DungeonBiome.AMBER_CLOCKWORK -> BiomeFloorPalette(
        bedrock = Color(0xFF15100A),
        corridorTrim = Color(0xFF5A4322),
        corridorLit = Color(0xFF8A6732),
        corridorDim = Color(0xFF2B2114),
        wallVisited = Color(0xFF7D5D2E),
        wallUnexplored = Color(0xFF3E2F1A),
        floorRevealed = Color(0xFF241C12),
        floorFog = Color(0xFF16110B),
        floorAccent = GuildGold,
        accentColor = GuildGold,
        cornerDp = 8f,
        corridorWidthDp = 9f
    )
    DungeonBiome.ASTRAL_SPIRE -> BiomeFloorPalette(
        bedrock = Color(0xFF100A1B),
        corridorTrim = Color(0xFF482E6B),
        corridorLit = Color(0xFF704BA6),
        corridorDim = Color(0xFF221736),
        wallVisited = Color(0xFF664499),
        wallUnexplored = Color(0xFF31204C),
        floorRevealed = Color(0xFF1D1330),
        floorFog = Color(0xFF120C1F),
        floorAccent = AmethystArcane,
        accentColor = AmethystArcane,
        cornerDp = 10f,
        corridorWidthDp = 8f
    )
    DungeonBiome.STONE_CATACOMBS -> BiomeFloorPalette(
        bedrock = Color(0xFF0E0D15),
        corridorTrim = Color(0xFF3A364B),
        corridorLit = Color(0xFF534E6A),
        corridorDim = Color(0xFF232130),
        wallVisited = Color(0xFF4F4A66),
        wallUnexplored = Color(0xFF2B283A),
        floorRevealed = Color(0xFF211F2E),
        floorFog = Color(0xFF14131D),
        floorAccent = Color(0xFF4D4866),
        accentColor = AetherCyan,
        cornerDp = 6f,
        corridorWidthDp = 8f
    )
}

@Composable
private fun DungeonFloorplanMap(
    dungeon: DungeonRunState,
    currentRoom: DungeonRoom,
    lowGraphicsMode: Boolean,
    onMoveToRoom: (String) -> Unit
) {
    val biome = dungeon.biome()
    val palette = paletteForBiome(biome)
    val gridSize = dungeon.gridSize
    val gapDp = 8.dp

    Surface(
        color = palette.bedrock,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            val gapPx = with(androidx.compose.ui.platform.LocalDensity.current) { gapDp.toPx() }
            val drawnEdges = mutableSetOf<String>()

            // Background Canvas drawing biome-adapted walkways/bridges between connected areas
            Canvas(modifier = Modifier.matchParentSize()) {
                val cellW = (size.width - gapPx * (gridSize - 1)) / gridSize.toFloat()
                val cellH = (size.height - gapPx * (gridSize - 1)) / gridSize.toFloat()

                fun centerOf(r: Int, c: Int): Offset = Offset(
                    x = c * (cellW + gapPx) + cellW / 2f,
                    y = r * (cellH + gapPx) + cellH / 2f
                )

                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val roomA = dungeon.rooms["r_${r}_${c}"] ?: continue
                        val pA = centerOf(r, c)
                        roomA.connectedTo.forEach { targetId ->
                            val edgeKey = listOf(roomA.id, targetId).sorted().joinToString("-")
                            if (drawnEdges.add(edgeKey)) {
                                val roomB = dungeon.rooms[targetId] ?: return@forEach
                                val pB = centerOf(roomB.row, roomB.col)
                                val isCurrentEdge = roomA.id == currentRoom.id || roomB.id == currentRoom.id
                                val isVisitedEdge = roomA.visited || roomB.visited

                                val outerW = (palette.corridorWidthDp + 6f).dp.toPx()
                                val innerW = palette.corridorWidthDp.dp.toPx()
                                val capStyle = if (biome == DungeonBiome.FOREST_GROVE) StrokeCap.Round else StrokeCap.Butt

                                // Outer border (root edge / mortar / brass flange)
                                drawLine(
                                    color = palette.corridorTrim,
                                    start = pA,
                                    end = pB,
                                    strokeWidth = outerW,
                                    cap = capStyle
                                )
                                // Inner walkway
                                drawLine(
                                    color = when {
                                        isCurrentEdge -> palette.accentColor.copy(alpha = 0.62f)
                                        isVisitedEdge -> palette.corridorLit
                                        else -> palette.corridorDim
                                    },
                                    start = pA,
                                    end = pB,
                                    strokeWidth = innerW,
                                    cap = capStyle
                                )
                                // Center path highlight (moss path / frost beam / lava vein / guild rail)
                                if (!lowGraphicsMode && (isCurrentEdge || isVisitedEdge)) {
                                    drawLine(
                                        color = if (isCurrentEdge) palette.accentColor else palette.floorAccent.copy(alpha = 0.5f),
                                        start = pA,
                                        end = pB,
                                        strokeWidth = 2.dp.toPx(),
                                        cap = capStyle
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gapDp)
            ) {
                for (r in 0 until gridSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gapDp)
                    ) {
                        for (c in 0 until gridSize) {
                            val room = dungeon.rooms["r_${r}_${c}"] ?: continue
                            val isCurrent = room.id == currentRoom.id
                            val isReachable = currentRoom.connectedTo.contains(room.id)
                            DungeonChamberTile(
                                room = room,
                                biome = biome,
                                palette = palette,
                                isCurrent = isCurrent,
                                isReachable = isReachable,
                                lowGraphicsMode = lowGraphicsMode,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.12f)
                                    .minimumInteractiveComponentSize()
                                    .clickable(enabled = isReachable) { onMoveToRoom(room.id) }
                                    .testTag("dungeon_cell_${r}_${c}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DungeonChamberTile(
    room: DungeonRoom,
    biome: DungeonBiome,
    palette: BiomeFloorPalette,
    isCurrent: Boolean,
    isReachable: Boolean,
    lowGraphicsMode: Boolean,
    modifier: Modifier = Modifier
) {
    val isRevealed = isCurrent || room.visited || isReachable
    val symbol = when {
        isCurrent -> "HERO"
        !isRevealed -> "?"
        biome == DungeonBiome.FOREST_GROVE -> when (room.type) {
            DungeonRoomType.BOSS_STAIRS -> "ELDER"
            DungeonRoomType.PUZZLE_CHAMBER -> "RUNES"
            DungeonRoomType.CLUE_SHRINE -> "TREE"
            DungeonRoomType.TREASURE -> "CACHE"
            DungeonRoomType.CREATURE_DEN -> "DEN"
            DungeonRoomType.SKIRMISH -> "AMBUSH"
            DungeonRoomType.ENTRANCE -> "TRAIL"
        }
        else -> when (room.type) {
            DungeonRoomType.BOSS_STAIRS -> "BOSS"
            DungeonRoomType.PUZZLE_CHAMBER -> "PUZ"
            DungeonRoomType.CLUE_SHRINE -> "CLUE"
            DungeonRoomType.TREASURE -> "LOOT"
            DungeonRoomType.CREATURE_DEN -> "BEAST"
            DungeonRoomType.SKIRMISH -> "FOE"
            DungeonRoomType.ENTRANCE -> "START"
        }
    }

    val hasNorth = room.connectedTo.contains("r_${room.row - 1}_${room.col}")
    val hasSouth = room.connectedTo.contains("r_${room.row + 1}_${room.col}")
    val hasWest = room.connectedTo.contains("r_${room.row}_${room.col - 1}")
    val hasEast = room.connectedTo.contains("r_${room.row}_${room.col + 1}")

    val wallColor = when {
        isCurrent -> GuildGold
        isReachable -> palette.accentColor
        room.cleared -> EmeraldSage.copy(alpha = 0.65f)
        room.visited -> palette.wallVisited
        else -> palette.wallUnexplored
    }
    val floorColor = when {
        !isRevealed -> palette.floorFog
        isCurrent -> palette.floorRevealed.copy(alpha = 0.98f)
        isReachable -> palette.floorRevealed
        room.cleared -> palette.floorRevealed
        else -> palette.floorRevealed
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val wallT = if (biome == DungeonBiome.FOREST_GROVE) 4.5.dp.toPx() else 4.dp.toPx()
            val cornerR = palette.cornerDp.dp.toPx()

            // Outer biome boundary (canopy hedge / stone wall / ice ridge / brass frame)
            drawRoundRect(
                color = wallColor,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(cornerR, cornerR)
            )
            // Inner biome floor
            drawRoundRect(
                color = floorColor,
                topLeft = Offset(wallT, wallT),
                size = Size(w - wallT * 2f, h - wallT * 2f),
                cornerRadius = CornerRadius((cornerR - 2f).coerceAtLeast(2f), (cornerR - 2f).coerceAtLeast(2f))
            )

            // Cut open architectural doorways / forest clearings on connected edges
            val doorW = w * 0.36f
            val doorH = h * 0.36f
            val doorwayColor = if (isRevealed) floorColor else palette.corridorDim
            if (hasNorth) {
                drawRect(color = doorwayColor, topLeft = Offset((w - doorW) / 2f, 0f), size = Size(doorW, wallT + 2f))
            }
            if (hasSouth) {
                drawRect(color = doorwayColor, topLeft = Offset((w - doorW) / 2f, h - wallT - 2f), size = Size(doorW, wallT + 2f))
            }
            if (hasWest) {
                drawRect(color = doorwayColor, topLeft = Offset(0f, (h - doorH) / 2f), size = Size(wallT + 2f, doorH))
            }
            if (hasEast) {
                drawRect(color = doorwayColor, topLeft = Offset(w - wallT - 2f, (h - doorH) / 2f), size = Size(wallT + 2f, doorH))
            }

            // Biome-specific ground surface texture (tree canopy & roots vs stone tiles vs ice cracks vs gears!)
            if (!lowGraphicsMode && isRevealed) {
                val texColor = palette.floorAccent.copy(alpha = 0.42f)
                when (biome) {
                    DungeonBiome.FOREST_GROVE -> {
                        // Corner foliage canopy tufts + mossy grass arcs
                        drawCircle(color = wallColor.copy(alpha = 0.55f), radius = 5.dp.toPx(), center = Offset(wallT + 4.dp.toPx(), wallT + 4.dp.toPx()))
                        drawCircle(color = wallColor.copy(alpha = 0.55f), radius = 5.dp.toPx(), center = Offset(w - wallT - 4.dp.toPx(), wallT + 4.dp.toPx()))
                        drawCircle(color = texColor, radius = minOf(w, h) * 0.30f, center = Offset(w / 2f, h * 0.45f), style = Stroke(width = 1.dp.toPx()))
                    }
                    DungeonBiome.FROST_CAVERN -> {
                        // Jagged glacial fractures across the ice floor
                        drawLine(color = texColor, start = Offset(wallT + 3f, wallT + 3f), end = Offset(w * 0.42f, h * 0.56f), strokeWidth = 1.dp.toPx())
                        drawLine(color = texColor, start = Offset(w * 0.42f, h * 0.56f), end = Offset(w - wallT - 3f, h * 0.35f), strokeWidth = 1.dp.toPx())
                    }
                    DungeonBiome.EMBER_CRUCIBLE -> {
                        // Magma floor fissures
                        drawLine(color = texColor, start = Offset(wallT + 4f, h * 0.72f), end = Offset(w * 0.55f, h * 0.58f), strokeWidth = 1.4.dp.toPx())
                        drawLine(color = texColor, start = Offset(w * 0.55f, h * 0.58f), end = Offset(w - wallT - 4f, h * 0.25f), strokeWidth = 1.2.dp.toPx())
                    }
                    DungeonBiome.MIRROR_LABYRINTH -> {
                        // Reflective prism diamond floor border
                        val inset = wallT + 4.dp.toPx()
                        val mirrorPath = Path().apply {
                            moveTo(w / 2f, inset)
                            lineTo(w - inset, h / 2f)
                            lineTo(w / 2f, h - inset)
                            lineTo(inset, h / 2f)
                            close()
                        }
                        drawPath(path = mirrorPath, color = texColor, style = Stroke(width = 1.dp.toPx()))
                    }
                    DungeonBiome.AMBER_CLOCKWORK -> {
                        // Brass floorplate gear ring & corner rivets
                        drawCircle(color = texColor, radius = minOf(w, h) * 0.33f, center = Offset(w / 2f, h * 0.46f), style = Stroke(width = 1.2.dp.toPx()))
                        drawCircle(color = texColor, radius = 1.8.dp.toPx(), center = Offset(wallT + 4.dp.toPx(), wallT + 4.dp.toPx()))
                        drawCircle(color = texColor, radius = 1.8.dp.toPx(), center = Offset(w - wallT - 4.dp.toPx(), wallT + 4.dp.toPx()))
                    }
                    DungeonBiome.ASTRAL_SPIRE -> {
                        // Celestial orbit ring
                        drawCircle(color = texColor, radius = minOf(w, h) * 0.34f, center = Offset(w / 2f, h * 0.45f), style = Stroke(width = 1.dp.toPx()))
                    }
                    DungeonBiome.STONE_CATACOMBS -> {
                        // Carved rectangular stone masonry grout
                        drawLine(color = texColor, start = Offset(wallT + 2f, h * 0.5f), end = Offset(w - wallT - 2f, h * 0.5f), strokeWidth = 1.dp.toPx())
                        drawLine(color = texColor, start = Offset(w * 0.5f, wallT + 2f), end = Offset(w * 0.5f, h - wallT - 2f), strokeWidth = 1.dp.toPx())
                    }
                }
            }

            val cx = w / 2f
            val cy = h * 0.43f
            val propRadius = minOf(w, h) * 0.22f

            if (!isRevealed) {
                if (biome == DungeonBiome.FOREST_GROVE) {
                    // Unexplored misty grove canopy silhouette
                    drawCircle(color = EmeraldSage.copy(alpha = 0.28f), radius = propRadius * 0.95f, center = Offset(cx, cy))
                } else {
                    drawCircle(
                        color = ObsidianOutline.copy(alpha = 0.55f),
                        radius = propRadius * 0.9f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            } else {
                // Biome-specific custom area icon per DungeonRoomType!
                when (room.type) {
                    DungeonRoomType.ENTRANCE -> {
                        if (biome == DungeonBiome.FOREST_GROVE) {
                            // Forest trailhead arch with dual canopy leaves
                            drawCircle(color = EmeraldSage.copy(alpha = 0.7f), radius = propRadius * 0.5f, center = Offset(cx - propRadius * 0.5f, cy))
                            drawCircle(color = EmeraldSage.copy(alpha = 0.7f), radius = propRadius * 0.5f, center = Offset(cx + propRadius * 0.5f, cy))
                            drawLine(
                                color = Color(0xFFA67C52),
                                start = Offset(cx, cy - propRadius * 0.6f),
                                end = Offset(cx, cy + propRadius * 0.9f),
                                strokeWidth = 2.dp.toPx()
                            )
                        } else {
                            val stepColor = palette.accentColor.copy(alpha = 0.8f)
                            for (i in -1..1) {
                                drawLine(
                                    color = stepColor,
                                    start = Offset(cx - propRadius, cy + i * propRadius * 0.42f),
                                    end = Offset(cx + propRadius, cy + i * propRadius * 0.42f),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }

                    DungeonRoomType.CLUE_SHRINE -> {
                        when (biome) {
                            DungeonBiome.FOREST_GROVE -> {
                                // Sacred Spirit Tree (trunk + lush emerald canopy + glowing dew core)
                                drawRect(
                                    color = Color(0xFF9C7248),
                                    topLeft = Offset(cx - propRadius * 0.22f, cy + propRadius * 0.1f),
                                    size = Size(propRadius * 0.44f, propRadius * 0.9f)
                                )
                                drawCircle(color = if (room.cleared) EmeraldSage.copy(alpha = 0.55f) else EmeraldSage, radius = propRadius * 0.82f, center = Offset(cx, cy - propRadius * 0.25f))
                                drawCircle(color = AetherCyan, radius = propRadius * 0.25f, center = Offset(cx, cy - propRadius * 0.25f))
                            }
                            DungeonBiome.FROST_CAVERN -> {
                                // Six-pointed Ice Crystal Spire
                                val iceColor = if (room.cleared) EmeraldSage.copy(alpha = 0.6f) else Color(0xFF8BE9FD)
                                drawLine(color = iceColor, start = Offset(cx, cy - propRadius * 1.1f), end = Offset(cx, cy + propRadius * 1.1f), strokeWidth = 2.2.dp.toPx())
                                drawLine(color = iceColor, start = Offset(cx - propRadius, cy - propRadius * 0.5f), end = Offset(cx + propRadius, cy + propRadius * 0.5f), strokeWidth = 2.dp.toPx())
                                drawLine(color = iceColor, start = Offset(cx + propRadius, cy - propRadius * 0.5f), end = Offset(cx - propRadius, cy + propRadius * 0.5f), strokeWidth = 2.dp.toPx())
                            }
                            DungeonBiome.EMBER_CRUCIBLE -> {
                                // Molten Flame Brazier
                                val flame = Path().apply {
                                    moveTo(cx, cy - propRadius * 1.15f)
                                    lineTo(cx + propRadius * 0.85f, cy + propRadius * 0.45f)
                                    lineTo(cx, cy + propRadius * 0.95f)
                                    lineTo(cx - propRadius * 0.85f, cy + propRadius * 0.45f)
                                    close()
                                }
                                drawPath(flame, color = if (room.cleared) EmeraldSage.copy(alpha = 0.6f) else EmberCoral)
                                drawCircle(color = GuildGold, radius = propRadius * 0.32f, center = Offset(cx, cy + propRadius * 0.2f))
                            }
                            else -> {
                                // Crystal Obelisk Diamond
                                val path = Path().apply {
                                    moveTo(cx, cy - propRadius * 1.15f)
                                    lineTo(cx + propRadius * 0.78f, cy)
                                    lineTo(cx, cy + propRadius * 1.15f)
                                    lineTo(cx - propRadius * 0.78f, cy)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    color = if (room.cleared) EmeraldSage.copy(alpha = 0.55f) else palette.accentColor.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    DungeonRoomType.PUZZLE_CHAMBER -> {
                        val dialColor = if (room.cleared) EmeraldSage else palette.accentColor
                        drawCircle(color = dialColor.copy(alpha = 0.22f), radius = propRadius * 1.15f, center = Offset(cx, cy))
                        drawCircle(color = dialColor, radius = propRadius * 0.95f, center = Offset(cx, cy), style = Stroke(width = 2.dp.toPx()))
                        if (biome == DungeonBiome.AMBER_CLOCKWORK) {
                            // Brass gear spokes
                            drawLine(color = GuildGold, start = Offset(cx - propRadius * 1.25f, cy), end = Offset(cx + propRadius * 1.25f, cy), strokeWidth = 2.dp.toPx())
                            drawLine(color = GuildGold, start = Offset(cx, cy - propRadius * 1.25f), end = Offset(cx, cy + propRadius * 1.25f), strokeWidth = 2.dp.toPx())
                        } else if (biome == DungeonBiome.FOREST_GROVE) {
                            // Druidic Triangle inside Rune Ring
                            val tri = Path().apply {
                                moveTo(cx, cy - propRadius * 0.78f)
                                lineTo(cx + propRadius * 0.7f, cy + propRadius * 0.55f)
                                lineTo(cx - propRadius * 0.7f, cy + propRadius * 0.55f)
                                close()
                            }
                            drawPath(tri, color = GuildGold, style = Stroke(width = 1.6.dp.toPx()))
                        } else {
                            drawCircle(color = GuildGold, radius = propRadius * 0.30f, center = Offset(cx, cy))
                        }
                    }

                    DungeonRoomType.TREASURE -> {
                        val chestW = propRadius * 1.9f
                        val chestH = propRadius * 1.3f
                        val chestColor = when {
                            room.cleared -> Color(0xFF565269)
                            biome == DungeonBiome.MIRROR_LABYRINTH -> AetherCyan
                            biome == DungeonBiome.FOREST_GROVE -> Color(0xFFC59B43)
                            else -> GuildGold
                        }
                        drawRoundRect(
                            color = chestColor,
                            topLeft = Offset(cx - chestW / 2f, cy - chestH / 2f),
                            size = Size(chestW, chestH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawLine(
                            color = if (biome == DungeonBiome.FOREST_GROVE) EmeraldSage else ObsidianBg,
                            start = Offset(cx - chestW / 2f, cy),
                            end = Offset(cx + chestW / 2f, cy),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    DungeonRoomType.CREATURE_DEN -> {
                        val denColor = if (room.cleared) EmeraldSage.copy(alpha = 0.5f) else palette.accentColor
                        drawCircle(color = denColor.copy(alpha = 0.25f), radius = propRadius * 1.15f, center = Offset(cx, cy))
                        drawCircle(color = denColor, radius = propRadius * 0.42f, center = Offset(cx, cy + propRadius * 0.2f))
                        drawCircle(color = denColor, radius = propRadius * 0.2f, center = Offset(cx - propRadius * 0.55f, cy - propRadius * 0.3f))
                        drawCircle(color = denColor, radius = propRadius * 0.2f, center = Offset(cx, cy - propRadius * 0.5f))
                        drawCircle(color = denColor, radius = propRadius * 0.2f, center = Offset(cx + propRadius * 0.55f, cy - propRadius * 0.3f))
                    }

                    DungeonRoomType.SKIRMISH -> {
                        val foeColor = when {
                            room.cleared -> EmeraldSage.copy(alpha = 0.5f)
                            biome == DungeonBiome.FOREST_GROVE -> Color(0xFFE07A5F) // Bramble thorn red-amber
                            else -> EmberCoral
                        }
                        drawLine(
                            color = foeColor,
                            start = Offset(cx - propRadius, cy - propRadius * 0.85f),
                            end = Offset(cx + propRadius, cy + propRadius * 0.85f),
                            strokeWidth = 2.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = foeColor,
                            start = Offset(cx + propRadius, cy - propRadius * 0.85f),
                            end = Offset(cx - propRadius, cy + propRadius * 0.85f),
                            strokeWidth = 2.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    DungeonRoomType.BOSS_STAIRS -> {
                        val bossColor = if (room.cleared) EmeraldSage else EmberCoral
                        drawCircle(color = bossColor.copy(alpha = 0.26f), radius = propRadius * 1.35f, center = Offset(cx, cy))
                        drawCircle(
                            color = if (biome == DungeonBiome.FOREST_GROVE && !room.cleared) EmeraldSage else bossColor,
                            radius = propRadius * 1.15f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        drawCircle(color = GuildGold, radius = propRadius * 0.48f, center = Offset(cx, cy))
                    }
                }
            }

            // Hero Crest token overlay in current chamber
            if (isCurrent) {
                drawCircle(color = GuildGold, radius = propRadius * 1.1f, center = Offset(cx, cy))
                drawCircle(color = ObsidianBg, radius = propRadius * 0.58f, center = Offset(cx, cy))
                drawCircle(color = palette.accentColor, radius = propRadius * 0.28f, center = Offset(cx, cy))
            }
        }

        // Crisp high-contrast micro label at chamber bottom
        Surface(
            color = ObsidianBg.copy(alpha = 0.86f),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = when {
                    isCurrent -> GuildGold
                    isReachable -> palette.accentColor
                    room.cleared -> EmeraldSage
                    !isRevealed -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.onSurface
                },
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShrineClueSearchMiniGame(
    room: DungeonRoom,
    biome: DungeonBiome,
    floorNumber: Int,
    lowGraphicsMode: Boolean,
    onPlaySfx: (SoundEffectKind) -> Unit,
    onCompleted: () -> Unit
) {
    val palette = remember(biome) { paletteForBiome(biome) }
    val spots = remember(room.id, floorNumber, biome) {
        MysteryDungeonGenerator.buildShrineClueSpots(room.id, floorNumber, biome)
    }
    var inspectedIndices by remember(room.id, floorNumber) {
        mutableStateOf(if (room.cleared) spots.indices.toSet() else emptySet())
    }
    var lastDiscoveryFeedback by remember(room.id, floorNumber) {
        mutableStateOf(
            if (room.cleared) {
                "All 3 hidden clues recorded at this shrine (+12 AP earned)!"
            } else {
                "Inspect the ${biome.displayName} shrine landmarks below to uncover 3 hidden runic clues."
            }
        )
    }
    var solvedDispatched by remember(room.id, floorNumber) { mutableStateOf(room.cleared) }

    val foundCluesCount = spots.count { it.hasClue && inspectedIndices.contains(it.index) }

    Surface(
        color = ObsidianSurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (room.cleared || foundCluesCount >= 3) EmeraldSage else palette.accentColor)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accentColor, modifier = Modifier.size(18.dp))
                    Text("Clue Search Mini-Game", style = MaterialTheme.typography.titleMedium, color = palette.accentColor)
                }
                Surface(
                    color = ObsidianBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (foundCluesCount >= 3) EmeraldSage else GuildGold)
                ) {
                    Text(
                        text = "Clues $foundCluesCount / 3",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (foundCluesCount >= 3) EmeraldSage else GuildGold,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("clue_shrine_progress")
                    )
                }
            }

            // Scenic biome shrine artwork Canvas
            Surface(
                color = palette.bedrock,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.wallVisited),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Ground horizon band
                    drawRect(
                        color = palette.floorRevealed,
                        topLeft = Offset(0f, h * 0.56f),
                        size = Size(w, h * 0.44f)
                    )
                    // Biome silhouette pillars/trees in backdrop
                    when (biome) {
                        DungeonBiome.FOREST_GROVE -> {
                            drawRect(color = Color(0xFF6B4C2E), topLeft = Offset(w * 0.14f, h * 0.25f), size = Size(12.dp.toPx(), h * 0.46f))
                            drawCircle(color = EmeraldSage.copy(alpha = 0.55f), radius = 26.dp.toPx(), center = Offset(w * 0.16f, h * 0.24f))
                            drawRect(color = Color(0xFF6B4C2E), topLeft = Offset(w * 0.80f, h * 0.22f), size = Size(12.dp.toPx(), h * 0.48f))
                            drawCircle(color = EmeraldSage.copy(alpha = 0.55f), radius = 28.dp.toPx(), center = Offset(w * 0.82f, h * 0.22f))
                        }
                        DungeonBiome.FROST_CAVERN -> {
                            val peak1 = Path().apply {
                                moveTo(w * 0.10f, h * 0.7f); lineTo(w * 0.18f, h * 0.15f); lineTo(w * 0.26f, h * 0.7f); close()
                            }
                            val peak2 = Path().apply {
                                moveTo(w * 0.74f, h * 0.7f); lineTo(w * 0.82f, h * 0.18f); lineTo(w * 0.90f, h * 0.7f); close()
                            }
                            drawPath(peak1, color = palette.wallVisited.copy(alpha = 0.65f))
                            drawPath(peak2, color = palette.wallVisited.copy(alpha = 0.65f))
                        }
                        else -> {
                            drawRect(color = palette.wallVisited.copy(alpha = 0.55f), topLeft = Offset(w * 0.14f, h * 0.16f), size = Size(14.dp.toPx(), h * 0.55f))
                            drawRect(color = palette.wallVisited.copy(alpha = 0.55f), topLeft = Offset(w * 0.81f, h * 0.16f), size = Size(14.dp.toPx(), h * 0.55f))
                        }
                    }

                    // Center Shrine Pedestal
                    drawRoundRect(
                        color = palette.corridorLit,
                        topLeft = Offset(w * 0.42f, h * 0.44f),
                        size = Size(w * 0.16f, h * 0.34f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Floating Clue Lantern Orbs matching found count (0..3)
                    val orbOffsets = listOf(w * 0.32f, w * 0.50f, w * 0.68f)
                    orbOffsets.forEachIndexed { idx, ox ->
                        val lit = idx < foundCluesCount
                        val oy = if (idx == 1) h * 0.28f else h * 0.38f
                        if (lit && !lowGraphicsMode) {
                            drawCircle(color = GuildGold.copy(alpha = 0.28f), radius = 14.dp.toPx(), center = Offset(ox, oy))
                        }
                        drawCircle(
                            color = if (lit) GuildGold else palette.wallUnexplored,
                            radius = if (lit) 7.dp.toPx() else 5.dp.toPx(),
                            center = Offset(ox, oy)
                        )
                    }
                }
            }

            Text(
                text = lastDiscoveryFeedback,
                style = MaterialTheme.typography.bodySmall,
                color = if (foundCluesCount >= 3) EmeraldSage else MaterialTheme.colorScheme.onSurface
            )

            // 5 Interactive Inspection Landmarks (min 48.dp touch target)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                spots.forEach { spot ->
                    val inspected = inspectedIndices.contains(spot.index)
                    val isFoundClue = inspected && spot.hasClue
                    val isEmptyDecoy = inspected && !spot.hasClue
                    OutlinedButton(
                        onClick = {
                            if (!inspected && !solvedDispatched) {
                                val nextSet = inspectedIndices + spot.index
                                inspectedIndices = nextSet
                                val newFoundCount = spots.count { it.hasClue && nextSet.contains(it.index) }
                                if (spot.hasClue) {
                                    lastDiscoveryFeedback = "Found Clue ($newFoundCount/3) at ${spot.label}: ${spot.discoveryText}"
                                    if (newFoundCount >= 3) {
                                        solvedDispatched = true
                                        onPlaySfx(SoundEffectKind.PUZZLE_SOLVE)
                                        onCompleted()
                                    } else {
                                        onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                    }
                                } else {
                                    lastDiscoveryFeedback = "${spot.label}: ${spot.discoveryText}"
                                    onPlaySfx(SoundEffectKind.PUZZLE_TAP)
                                }
                            }
                        },
                        enabled = !inspected && !solvedDispatched,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isFoundClue -> EmeraldSage
                                isEmptyDecoy -> ObsidianOutline
                                else -> palette.accentColor.copy(alpha = 0.7f)
                            }
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clue_spot_${spot.index}")
                    ) {
                        Icon(
                            imageVector = when {
                                isFoundClue -> Icons.Rounded.AutoAwesome
                                isEmptyDecoy -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Search
                            },
                            contentDescription = null,
                            tint = when {
                                isFoundClue -> GuildGold
                                isEmptyDecoy -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> palette.accentColor
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isFoundClue -> "${spot.label} (Clue!)"
                                isEmptyDecoy -> "${spot.label} (Empty)"
                                else -> spot.label
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                isFoundClue -> EmeraldSage
                                isEmptyDecoy -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        }
    }
}
