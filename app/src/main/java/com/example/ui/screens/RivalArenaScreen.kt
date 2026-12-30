package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.example.data.AiRivalIntro
import com.example.model.ArenaRivalTemplate
import com.example.model.FfActionCombatEngine
import com.example.model.GameWorldCatalog
import com.example.model.HeroProfile
import com.example.model.LivingTownEcosystemCatalog
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.ui.components.DismissibleHintBanner
import com.example.ui.components.GameHintIds
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun RivalArenaScreen(
    hero: HeroProfile,
    rivalIntros: Map<String, AiRivalIntro>,
    aiBusy: Boolean,
    showArenaHint: Boolean = true,
    animationsEnabled: Boolean = true,
    onDismissArenaHint: () -> Unit = {},
    onScoutRival: (ArenaRivalTemplate) -> Unit,
    onStartDuel: (ArenaRivalTemplate) -> Unit,
    onSpeakCustomVoice: (speakerTag: String, voiceName: String, actingDirection: String, line: String) -> Unit = { _, _, _, _ -> }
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
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                DepthParallaxStage(
                    imageResId = R.drawable.img_arena_colosseum_1797824846098,
                    contentDescription = "Rival Arena Colosseum",
                    animationsEnabled = animationsEnabled,
                    lowGraphicsMode = !animationsEnabled,
                    accentColor = GuildGold,
                    secondaryAccent = EmberCoral,
                    cameraPreset = DepthCameraPreset.HERO_SWEEP,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.92f)))
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GuildGold, modifier = Modifier.size(18.dp))
                        Text("OAKHAVEN RIVAL ARENA", style = MaterialTheme.typography.titleLarge, color = GuildGold)
                    }
                    Text(
                        text = "Rating ${hero.arenaRating} • Victories ${hero.arenaWins} • Fair Telegraphed Action Duels",
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherCyan
                    )
                }
            }
        }

        item {
            DismissibleHintBanner(
                hintId = GameHintIds.ARENA_DUELS,
                text = "Scout any rival with AI Taunt & Read first, or challenge duels marked Ready to earn fast Gold, AP & Arena Rating.",
                visible = showArenaHint,
                animationsEnabled = animationsEnabled,
                onDismiss = { _ -> onDismissArenaHint() }
            )
        }

        items(GameWorldCatalog.arenaRivals, key = { it.id }) { rival ->
            val intro = rivalIntros[rival.id]
            val tactics = remember(rival.name) {
                FfActionCombatEngine.resolveFoeTactics(rival.name, isArena = true, isBoss = false)
            }
            val voiceProfile = LivingTownEcosystemCatalog.arenaRivalVoices[rival.id]
            val recommendedLv = (rival.hp / 120L).coerceAtLeast(1L)
            val isReady = hero.level * 120L >= rival.hp / 2L
            var showTactics by remember(rival.id) { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, if (isReady) EmeraldSage.copy(alpha = 0.55f) else ObsidianOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rival.name, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                            Text("${rival.title} • HP ${rival.hp} • ATK ${rival.atk}", style = MaterialTheme.typography.bodySmall, color = EmberCoral)
                            Text(
                                text = buildString {
                                    append(tactics.maliciousTitle)
                                    if (voiceProfile != null) {
                                        append(" • Voice: ${voiceProfile.prebuiltVoiceName}")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = if (isReady) EmeraldSage.copy(alpha = 0.16f) else ObsidianSurfaceHigh,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isReady) EmeraldSage else ObsidianOutline)
                            ) {
                                Text(
                                    text = if (isReady) "Ready" else "Lv.$recommendedLv+ Suggested",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isReady) EmeraldSage else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "+${rival.rewardGold}G / +${rival.rewardAp} AP",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = tactics.weakness.color.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, tactics.weakness.color.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "WEAK: ${tactics.weakness.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tactics.weakness.color,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Resists ${tactics.resistance.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { showTactics = !showTactics },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("toggle_rival_tactics_${rival.id}")
                        ) {
                            Text(if (showTactics) "Hide Insight" else "Insight Read", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    if (showTactics) {
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Malicious Intent: ${tactics.insightSummary}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                                Text("Parry Read: ${tactics.parryTip}", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            }
                        }
                    }

                    if (intro != null) {
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("\"${intro.taunt}\"", style = MaterialTheme.typography.bodyMedium)
                                Text("Tactical Read: ${intro.tacticalRead}", style = MaterialTheme.typography.bodySmall, color = AetherCyan)
                            }
                        }
                    }

                    if (voiceProfile != null) {
                        OutlinedButton(
                            onClick = {
                                val spoken = intro?.taunt?.takeIf { it.isNotBlank() } ?: voiceProfile.maliciousTauntLine
                                onSpeakCustomVoice(
                                    "rival:${rival.id}",
                                    voiceProfile.prebuiltVoiceName,
                                    voiceProfile.actingDirection,
                                    spoken
                                )
                            },
                            border = BorderStroke(1.dp, EmberCoral.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("voice_rival_${rival.id}")
                        ) {
                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hear ${rival.name.substringBefore(" ")} (${voiceProfile.prebuiltVoiceName})", color = EmberCoral)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onScoutRival(rival) },
                            enabled = !aiBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scout_rival_${rival.id}")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("AI Taunt & Read")
                        }
                        Button(
                            onClick = { onStartDuel(rival) },
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("duel_rival_${rival.id}")
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Challenge")
                        }
                    }
                }
            }
        }
    }
}
