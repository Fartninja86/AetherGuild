package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

data class MechanicsTutorialChapter(
    val id: String,
    val title: String,
    val category: String,
    val accentHex: Long,
    val keySteps: List<String>,
    val proTip: String,
    val teacherQuip: String
)

object MechanicsTutorialCatalog {
    val chapters: List<MechanicsTutorialChapter> = listOf(
        MechanicsTutorialChapter(
            id = "tut_ff_combat",
            title = "1. Final Fantasy Action Combat & ATB",
            category = "Combat",
            accentHex = 0xFFE3B341,
            keySteps = listOf(
                "Tap STRIKE to chain a real-time 3-hit combo (Slash 1 → Combo 2 → FINISHER).",
                "Every combo hit charges your 2-segment ATB bar, MP, Stagger pressure, and Limit Break.",
                "Opening MAGIC activates Tactical Slow-Mo (14% speed) so you can browse spells calmly and spend 1 ATB bar."
            ),
            proTip = "Bank 2 full ATB bars before breaking an enemy so you can fire two back-to-back Weakness spells!",
            teacherQuip = "Hit them three times, breathe dramatically, and let slow-motion make you look smarter than you are!"
        ),
        MechanicsTutorialChapter(
            id = "tut_parry_break",
            title = "2. Parry, Stagger Break & Limit Breaks",
            category = "Combat Mastery",
            accentHex = 0xFFFF7043,
            keySteps = listOf(
                "Watch the enemy's red warning ring and telegraph alert before their signature attack lands.",
                "Tap PARRY! right before impact for a PERFECT PARRY (92% damage blocked, +28 ATB, +24% Stagger, +18% Limit).",
                "Hit 100% Stagger to trigger BREAK (5.5s enemy stun + 1.75x damage on everything). Unleash LIMIT! at 100%!"
            ),
            proTip = "Save your class Limit Break (e.g., Omnislash Horizon) for the 1.75x Stagger Break window for massive S-Rank bursts.",
            teacherQuip = "Nothing humiliates a giant boss faster than blocking its ultimate move with your elbows and yelling LIMIT!"
        ),
        MechanicsTutorialChapter(
            id = "tut_scan_insight",
            title = "3. Weaknesses & Malicious Arena Insight",
            category = "Arena & Strategy",
            accentHex = 0xFF4CC4E8,
            keySteps = listOf(
                "Tap SCAN (free!) on any foe — especially Malicious Arena Warriors — to reveal their Element Weakness and Resistance.",
                "Scanned foes take +22% faster Stagger damage and display exact WEAK! badges right inside your Magic menu.",
                "Arena challengers like Vance, Seraphina Vale, Ironclad Torin & Kassandra each have dirty tricks exposed by Insight."
            ),
            proTip = "Using a matching Elemental skill deals 1.5x damage and 2.1x Stagger pressure!",
            teacherQuip = "Read their secrets first! Fighting Vance blind is brave, stupid, and very flammable."
        ),
        MechanicsTutorialChapter(
            id = "tut_living_town",
            title = "4. Living Town, Weather & Roaming NPCs",
            category = "World Ecosystem",
            accentHex = 0xFF5EE2A0,
            keySteps = listOf(
                "Oakhaven Square changes across Morning, Afternoon, Evening, Night and dynamic weather (Sunlit Clear, Arcane Drizzle, Starlight Mist).",
                "5 named Shop Owners (Gold Ring) and 3 roaming NPC Adventurers (White Ring) move through daily schedules across the plaza.",
                "Tap any NPC chip or dot on the map to view their full character profile, bio, unhinged joke, and unique neural voice!"
            ),
            proTip = "Tap 'Shift Sky' anytime to watch weather bonuses rotate — matching nodes glow with a gold star (★)!",
            teacherQuip = "Yes, even the town has better weather forecasting than my horoscope."
        ),
        MechanicsTutorialChapter(
            id = "tut_gather_craft",
            title = "5. Gathering, Crafting vs Store Quality",
            category = "Economy & Forge",
            accentHex = 0xFFA28CFF,
            keySteps = listOf(
                "Tap glowing resource dots around the Town Map to gather Ironbark Ore, Dew-Petals, Sun-Shards, Gale Feathers, Ember Coal & Starlight Moss.",
                "Matching weather adds +1 BONUS material every time you harvest!",
                "You CAN buy supplies directly from stores for Gold — BUT self-crafting with world materials gives SUPERIOR bonuses & saves Gold!"
            ),
            proTip = "Master-crafted items grant extra Profession XP and better yields than standard store stock.",
            teacherQuip = "Store-bought potions work fine. Hand-crafted potions glow like pride and financial responsibility!"
        ),
        MechanicsTutorialChapter(
            id = "tut_sphere_stage",
            title = "6. Sphere Grid & F → SSS Stage Caps",
            category = "Progression",
            accentHex = 0xFFE3B341,
            keySteps = listOf(
                "Spend earned AP on the Sphere Grid to convert Sphere Levels, unlock Power/Mana/Ability nodes, and cross Key Sphere bridges.",
                "Every skill carries a Stage Rating cap (F, E, D, C, B, A, S, SS, SSS). Higher-tier skills keep scaling further!",
                "Watch Master mini-games are 100% FREE, include a Slow Motion toggle, and clearly show 1/3, 2/3, and 3/3 Masterwork goals."
            ),
            proTip = "Upgrade weapons & charms through their quality breakthroughs every 10 tiers to unlock massive damage spikes.",
            teacherQuip = "Turn on Slow Motion in Watch Master drills—nobody hands out medals for squinting at a blurry hammer!"
        ),
        MechanicsTutorialChapter(
            id = "tut_beasts",
            title = "7. Aether Beasts, Synergy & Merging",
            category = "Companions",
            accentHex = 0xFF5EE2A0,
            keySteps = listOf(
                "Set an active Aether Beast in the Sanctuary — it fights beside you and fires a FREE elemental Synergy Assist on cooldown!",
                "Match your Beast's element (Ember/Tide/Gale/Stone/Astral) to a foe's weakness for huge free Stagger.",
                "Bond daily, send beasts on scouting errands, equip Sanctuary harnesses, and MERGE duplicates to evolve higher stats."
            ),
            proTip = "An evolved companion drastically boosts both your Sphere Grid stats and Limit Break tempo.",
            teacherQuip = "Feed them berries, praise their shiny scales, and never ask Keeper Pippa why the lynx owns three wallets."
        ),
        MechanicsTutorialChapter(
            id = "tut_lite_voices",
            title = "8. Android Lite Mode & Neural Voices",
            category = "Performance & Audio",
            accentHex = 0xFF4CC4E8,
            keySteps = listOf(
                "Auto Performance AI checks your device hardware and toggles low-graphics & reduced animations automatically for smooth play.",
                "In combat and town, Lite Mode swaps heavy continuous frame loops for calm battery-friendly ticks.",
                "Every major character has their own distinct neural voice actor — cached locally for fast replays and zero extra API setup."
            ),
            proTip = "Open the Hero Hub anytime to switch between Auto AI, Full Graphics, and Android Lite mode.",
            teacherQuip = "Even a potato phone deserves crisp parries and charmingly unhinged faculty!"
        ),
        MechanicsTutorialChapter(
            id = "tut_world_fast_travel",
            title = "9. Active Corner Radar & Fast Travel",
            category = "World & Radar",
            accentHex = 0xFF4CC4E8,
            keySteps = listOf(
                "The top-right Corner Radar tracks your current area, NPCs, herbs, monsters, active quest objectives, hidden areas, and uncharted fog.",
                "As your hero levels up, your radar naturally sharpens to sense rarer flora, stronger monsters, and hidden spaces — while future Act objectives stay veiled until given.",
                "Open World Map & Stables from Cozy Town to fast travel across discovered towns for bonus Gold, Mount XP, and Rider Proficiency."
            ),
            proTip = "Tap the Corner Radar anytime to open the full Legend & Filter Inspector, or minimize it into a compact badge!",
            teacherQuip = "Walking across uncharted lands builds character. Fast-traveling on a hover-skiff once you've charted the road builds a schedule!"
        ),
        MechanicsTutorialChapter(
            id = "tut_mounts_racing",
            title = "10. Mounts, Vehicles & NPC Race Cups",
            category = "Mounts & Cups",
            accentHex = 0xFFE3B341,
            keySteps = listOf(
                "Collect and switch between Animals (Warhorse, Stag, Tiger), Monsters (Drake, Griffin, Coeurl), Vehicles (Chocowalker, Air-Skiff, Ironclad), and the Mythic Star-Kirin.",
                "Equip 3 Mount Gear slots (Saddle/Cockpit, Shoes/Thrusters, Barding/Armor) and tune Stride, Stamina & Gyro Handling in Gear & Tune.",
                "Race named NPC rivals across 3 lanes in Skill Cups and Events: hit ⚡ Boost Pads, dodge ▲ Hazards, tap TURBO! with stamina, and win Trophy Gear!"
            ),
            proTip = "Win the Oakhaven Meadow Cup first to unlock the Windweave Courier Harness for free!",
            teacherQuip = "Put jet-thrusters on a sabertooth if you want, I stopped questioning the stable budget weeks ago!"
        ),
        MechanicsTutorialChapter(
            id = "tut_town_bastion_defense",
            title = "11. Town Defense, Towers & Monster Surges",
            category = "Bastion & NPC AI",
            accentHex = 0xFFFF7043,
            keySteps = listOf(
                "Fortify Oakhaven's Perimeter Walls (Lv.1 Timber Palisade → Lv.5 Starlight Citadel), build & refit 4 Defense Towers (Ballista, Arcane Prism, Frost Mortar, Sunflare Beacon), and drill with Bastion-Captain Thorne.",
                "Dungeon clears raise Rift Magic Pressure—at 75%+ a Monster Surge erupts! Repel 3 lanes of monsters using Towers, Guard Formations, Hero Strikes & Bastion Cannon, or duel the Surge Alpha Boss.",
                "Join the National Defence Corps (15% Wall/Tower discount) OR stay Independent—the AI System automatically assigns a Powerful NPC Commander (Valerius, Seraphina, Aldwin, or Lyris) to lead defense & generate NPC Rescue Quests!"
            ),
            proTip = "Even if you're at 0G, the Free Militia Patrol Drill pays +15G and +25 Guard XP, and NPC Commanders can hold surges autonomously or lead rescue wings!",
            teacherQuip = "Join the National Defence or tell them to shove off—either way, Marshal Vance shows up with three hundred spears and an evacuation clipboard!"
        )
    )
}

@Composable
fun GameMechanicsTutorialDialog(
    animationsEnabled: Boolean = true,
    lowGraphicsMode: Boolean = false,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var selectedIdx by remember { mutableIntStateOf(0) }
    var completedIds by remember { mutableStateOf(setOf(MechanicsTutorialCatalog.chapters.first().id)) }
    val chapters = MechanicsTutorialCatalog.chapters
    val active = chapters[selectedIdx]
    val accent = Color(active.accentHex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.8.dp, GuildGold),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .testTag("mechanics_tutorial_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = GuildGold, modifier = Modifier.size(22.dp))
                        Column {
                            Text("Complete How-to-Play Handbook", style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                            Text("Completed ${completedIds.size}/${chapters.size} Mechanics Lessons", style = MaterialTheme.typography.labelSmall, color = AetherCyan)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_mechanics_tutorial")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close tutorial handbook")
                    }
                }

                // Chapter selector list
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    chapters.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { chapter ->
                                val idx = chapters.indexOf(chapter)
                                val isSelected = idx == selectedIdx
                                val done = completedIds.contains(chapter.id)
                                OutlinedButton(
                                    onClick = {
                                        selectedIdx = idx
                                        completedIds = completedIds + chapter.id
                                    },
                                    border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, if (isSelected) Color(chapter.accentHex) else ObsidianOutline),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) Color(chapter.accentHex).copy(alpha = 0.16f) else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("tutorial_chapter_${chapter.id}")
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (done) EmeraldSage else Color.Gray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = chapter.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color(chapter.accentHex) else Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                val chapterArt = remember(active.id) {
                    when {
                        active.id.contains("arena") || active.id.contains("combat") -> R.drawable.img_arena_colosseum_1797824846098
                        active.id.contains("dungeon") || active.id.contains("boss") -> R.drawable.img_dungeon_sanctum_1797824845367
                        active.id.contains("creature") || active.id.contains("sanctuary") -> R.drawable.img_sanctuary_grove_1797824845029
                        active.id.contains("sphere") || active.id.contains("grid") -> R.drawable.img_sphere_grid_nexus_1797831323906
                        active.id.contains("rift") || active.id.contains("story") -> R.drawable.img_scene_cosmic_rift_1798522414188
                        active.id.contains("family") || active.id.contains("guild") -> R.drawable.img_scene_found_family_1798522415170
                        else -> R.drawable.img_town_evolving_1797824842905
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    DepthParallaxStage(
                        imageResId = chapterArt,
                        contentDescription = active.title,
                        animationsEnabled = animationsEnabled,
                        lowGraphicsMode = lowGraphicsMode,
                        accentColor = accent,
                        secondaryAccent = AetherCyan,
                        cameraPreset = if (selectedIdx % 2 == 0) DepthCameraPreset.ORBIT_DRIFT else DepthCameraPreset.HERO_SWEEP,
                        showHorizonGrid = active.id.contains("sphere") || active.id.contains("town"),
                        showVolumetricRays = true,
                        showDepthParticles = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.88f))))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = active.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = active.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Active Chapter Detail Card
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, accent)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(active.title, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
                        active.keySteps.forEachIndexed { i, step ->
                            Text(
                                text = "${i + 1}. $step",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(16.dp))
                                Text("Pro Tip: ${active.proTip}", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            }
                        }
                        Text(
                            text = "Prof. Quibble: \"${active.teacherQuip}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = GuildGold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val prev = (selectedIdx - 1).coerceAtLeast(0)
                            selectedIdx = prev
                            completedIds = completedIds + chapters[prev].id
                        },
                        enabled = selectedIdx > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Previous")
                    }
                    Button(
                        onClick = {
                            if (selectedIdx < chapters.lastIndex) {
                                val next = selectedIdx + 1
                                selectedIdx = next
                                completedIds = completedIds + chapters[next].id
                            } else {
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("tutorial_next_or_done_button")
                    ) {
                        Text(if (selectedIdx < chapters.lastIndex) "Next Lesson" else "Got It — Play!", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
