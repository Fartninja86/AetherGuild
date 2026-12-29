package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RecordVoiceOver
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.FamilyEmotionalEvent
import com.example.model.FamilyGuidanceChoice
import com.example.model.FoundFamilyCatalog
import com.example.model.FoundFamilyStore
import com.example.model.LivingTownEcosystemCatalog
import com.example.model.TownNpcProfile
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

/**
 * Interactive Found-Family Bonds & Emotional Events Journal:
 * Watch your townsfolk move through real struggles (fear, grief, loneliness, overwhelm, pride,
 * and belonging) and guide them using heartfelt choices + their unique neural voices!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoundFamilyBondDialog(
    userId: String,
    onDismiss: () -> Unit,
    onSpeakNpcVoice: (npc: TownNpcProfile, line: String) -> Unit = { _, _ -> },
    onApplyChoiceReward: (event: FamilyEmotionalEvent, choice: FamilyGuidanceChoice) -> Unit = { _, _ -> },
    onWatchHeartScene: ((event: FamilyEmotionalEvent, leadNpc: TownNpcProfile?) -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val store = remember(userId) { FoundFamilyStore(context, userId) }
    var state by remember(userId) { mutableStateOf(store.load()) }
    var selectedEventId by remember {
        mutableStateOf(
            FoundFamilyCatalog.events.firstOrNull { !state.completedEventIds.contains(it.id) }?.id
                ?: FoundFamilyCatalog.events.first().id
        )
    }
    val activeEvent = FoundFamilyCatalog.eventById(selectedEventId) ?: FoundFamilyCatalog.events.first()
    val leadNpc = LivingTownEcosystemCatalog.townNpcs.firstOrNull { it.id == activeEvent.leadNpcId }
    val isDone = state.completedEventIds.contains(activeEvent.id)
    val chosenId = state.chosenGuidanceByEvent[activeEvent.id]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.8.dp, Color(0xFFFFB74D)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 590.dp)
                .testTag("found_family_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, tint = EmberCoral, modifier = Modifier.size(20.dp))
                            Text("Found Family & Heart Events", style = MaterialTheme.typography.titleLarge, color = GuildGold, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Family Harmony: ${state.familyHarmonyPercent}% • ${state.completedEventIds.size}/${FoundFamilyCatalog.events.size} Moments Shared",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_found_family_dialog")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close family bonds")
                    }
                }

                LinearProgressIndicator(
                    progress = { state.familyHarmonyPercent / 100f },
                    color = Color(0xFFFFB74D),
                    trackColor = ObsidianSurfaceHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                )

                // Compact Bond Status Strip for the 8 town family members
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LivingTownEcosystemCatalog.townNpcs.forEach { npc ->
                        val bond = state.bondOf(npc.id)
                        val title = state.bondTitleFor(npc.id)
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, npc.accent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "${npc.shortName} $bond% ($title)",
                                style = MaterialTheme.typography.labelSmall,
                                color = npc.accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Event selector buttons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FoundFamilyCatalog.events.forEachIndexed { idx, ev ->
                        val done = state.completedEventIds.contains(ev.id)
                        val selected = ev.id == activeEvent.id
                        OutlinedButton(
                            onClick = { selectedEventId = ev.id },
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) GuildGold else if (done) EmeraldSage else ObsidianOutline
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("family_event_chip_${ev.id}")
                        ) {
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSage, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("Moment ${idx + 1}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Active Emotional Event Card
                Surface(
                    color = ObsidianSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.4.dp, activeEvent.toEmotion.color)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = activeEvent.fromEmotion.color.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = activeEvent.fromEmotion.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = activeEvent.fromEmotion.color,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = GuildGold, modifier = Modifier.size(14.dp))
                            Surface(
                                color = activeEvent.toEmotion.color.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = activeEvent.toEmotion.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = activeEvent.toEmotion.color,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(activeEvent.title, style = MaterialTheme.typography.titleMedium, color = GuildGold, fontWeight = FontWeight.Bold)
                        Text("${activeEvent.leadNpcName} • ${activeEvent.companionText}", style = MaterialTheme.typography.labelSmall, color = AetherCyan)

                        activeEvent.sceneBeats.forEach { beat ->
                            Text(beat, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }

                        Surface(
                            color = ObsidianBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, (leadNpc?.accent ?: GuildGold).copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("\"${activeEvent.emotionalQuote}\"", style = MaterialTheme.typography.bodyMedium, color = GuildGold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (leadNpc != null) {
                                        OutlinedButton(
                                            onClick = { onSpeakNpcVoice(leadNpc, activeEvent.emotionalQuote) },
                                            border = BorderStroke(1.dp, leadNpc.accent.copy(alpha = 0.7f)),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("family_speak_${activeEvent.id}")
                                        ) {
                                            Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = leadNpc.accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Hear ${leadNpc.shortName} (${leadNpc.prebuiltVoiceName})", color = leadNpc.accent)
                                        }
                                    }
                                    if (onWatchHeartScene != null) {
                                        Button(
                                            onClick = { onWatchHeartScene(activeEvent, leadNpc) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D), contentColor = ObsidianBg),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("family_watch_movie_${activeEvent.id}")
                                        ) {
                                            Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Watch Heart Scene", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (isDone) {
                            val chosen = activeEvent.choices.firstOrNull { it.id == chosenId }
                            Surface(
                                color = EmeraldSage.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldSage),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Shared Moment Complete", style = MaterialTheme.typography.labelMedium, color = EmeraldSage, fontWeight = FontWeight.Bold)
                                    chosen?.let {
                                        Text(it.outcomeLine, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                    }
                                }
                            }
                        } else {
                            Text("How do you guide them?", style = MaterialTheme.typography.labelMedium, color = AetherCyan, fontWeight = FontWeight.Bold)
                            activeEvent.choices.forEach { choice ->
                                Button(
                                    onClick = {
                                        if (!state.completedEventIds.contains(activeEvent.id)) {
                                            state = store.recordChoice(activeEvent, choice)
                                            onApplyChoiceReward(activeEvent, choice)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("family_choice_${activeEvent.id}_${choice.id}")
                                ) {
                                    Text(choice.label, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "+${choice.bondGain}% Bond • ${buildString {
                                        val parts = mutableListOf<String>()
                                        if (choice.rewardGold > 0L) parts += "+${choice.rewardGold}G"
                                        if (choice.rewardAp > 0L) parts += "+${choice.rewardAp} AP"
                                        if (choice.rewardElixirs > 0L) parts += "+${choice.rewardElixirs} Elixir(s)"
                                        append(parts.joinToString(" • "))
                                    }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSage,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
