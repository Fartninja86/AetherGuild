package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.audio.AmbientAudioState
import com.example.audio.EventMusicGenre
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlinx.coroutines.delay

/**
 * Compact collapsible floating pill displaying the active genre track, live synced
 * bardic lyrics ticker, and one-tap access to the 10-genre Jukebox & AI Ballad Composer.
 * Honors [animationsEnabled] and [lowGraphicsMode] for Android Lite devices.
 */
@Composable
fun NowPlayingLyricsBar(
    audioState: AmbientAudioState,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    balladBusy: Boolean,
    balladError: String?,
    onToggleMasterMute: () -> Unit,
    onToggleLyricsVisible: (Boolean) -> Unit,
    onSelectGenre: (EventMusicGenre) -> Unit,
    onToggleGenreLock: () -> Unit,
    onComposeAiBallad: (EventMusicGenre) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    val genre = audioState.activeGenre
    val verses = audioState.currentVerses
    val accent = Color(genre.accentHex)
    val isAudible = audioState.isCurrentZoneAudible || !audioState.masterMuted
    val animate = animationsEnabled && !lowGraphicsMode

    var verseIndex by remember(genre, verses) { mutableIntStateOf(0) }
    LaunchedEffect(genre, verses, audioState.lyricsVisible, animate) {
        if (!audioState.lyricsVisible || verses.size <= 1) return@LaunchedEffect
        val periodMs = ((60_000L / genre.bpm.coerceAtLeast(60)) * 8L).coerceIn(3200L, 6200L)
        while (true) {
            delay(periodMs)
            verseIndex = (verseIndex + 1) % verses.size
        }
    }
    val currentLine = verses.getOrNull(verseIndex % verses.size.coerceAtLeast(1)).orEmpty()

    Surface(
        color = ObsidianSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isAudible) 0.72f else 0.35f)),
        shadowElevation = if (lowGraphicsMode) 0.dp else 4.dp,
        modifier = modifier
            .widthIn(max = 286.dp)
            .height(48.dp)
            .clickable { showSheet = true }
            .testTag("now_playing_pill")
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isAudible) Icons.Rounded.MusicNote else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (isAudible) "Music playing" else "Music muted",
                    tint = if (isAudible) accent else Color(0xFF9EA8C7),
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = audioState.currentTrackTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (audioState.genreLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Genre locked",
                            tint = GuildGold,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                if (audioState.lyricsVisible && currentLine.isNotEmpty()) {
                    if (animate) {
                        AnimatedContent(
                            targetState = currentLine,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "lyric_ticker"
                        ) { line ->
                            Text(
                                text = line,
                                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFFDDE3F5),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = currentLine,
                            style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                            color = Color(0xFFDDE3F5),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "${genre.genreLabel} • ${genre.bpm} BPM",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9EA8C7),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ExpandLess,
                contentDescription = "Open soundtrack jukebox",
                tint = Color(0xFFB7C0DA),
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showSheet) {
        SoundtrackJukeboxDialog(
            audioState = audioState,
            currentVerseIndex = verseIndex,
            balladBusy = balladBusy,
            balladError = balladError,
            onToggleMasterMute = onToggleMasterMute,
            onToggleLyricsVisible = onToggleLyricsVisible,
            onSelectGenre = onSelectGenre,
            onToggleGenreLock = onToggleGenreLock,
            onComposeAiBallad = onComposeAiBallad,
            onDismiss = { showSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundtrackJukeboxDialog(
    audioState: AmbientAudioState,
    currentVerseIndex: Int,
    balladBusy: Boolean,
    balladError: String?,
    onToggleMasterMute: () -> Unit,
    onToggleLyricsVisible: (Boolean) -> Unit,
    onSelectGenre: (EventMusicGenre) -> Unit,
    onToggleGenreLock: () -> Unit,
    onComposeAiBallad: (EventMusicGenre) -> Unit,
    onDismiss: () -> Unit
) {
    val genre = audioState.activeGenre
    val accent = Color(genre.accentHex)
    val verses = audioState.currentVerses
    val isAiBallad = audioState.customBallad?.genre == genre

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("soundtrack_jukebox_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BARD'S JUKEBOX",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = GuildGold
                        )
                        Text(
                            text = "${genre.genreLabel} • ${genre.eventCue} • ${genre.bpm} BPM",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("jukebox_close_button")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close jukebox", tint = Color(0xFFB7C0DA))
                    }
                }

                // Controls Row: Mute, Lyrics, Auto/Lock
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !audioState.masterMuted,
                        onClick = onToggleMasterMute,
                        leadingIcon = {
                            Icon(
                                imageVector = if (!audioState.masterMuted) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (audioState.masterMuted) "Muted" else "Sound On", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp).testTag("jukebox_mute_toggle")
                    )
                    FilterChip(
                        selected = audioState.lyricsVisible,
                        onClick = { onToggleLyricsVisible(!audioState.lyricsVisible) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Lyrics", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp).testTag("jukebox_lyrics_toggle")
                    )
                    FilterChip(
                        selected = audioState.genreLocked,
                        onClick = onToggleGenreLock,
                        leadingIcon = {
                            Icon(
                                imageVector = if (audioState.genreLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (audioState.genreLocked) "Locked" else "Auto", style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.height(48.dp).testTag("jukebox_lock_toggle")
                    )
                }

                // Live Bardic Lyrics Card
                AnimatedVisibility(visible = audioState.lyricsVisible) {
                    Surface(
                        color = ObsidianSurfaceHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = audioState.currentTrackTitle,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                                if (isAiBallad) {
                                    Text(
                                        text = "AI Ballad",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherCyan
                                    )
                                }
                            }
                            verses.forEachIndexed { idx, line ->
                                val active = idx == (currentVerseIndex % verses.size.coerceAtLeast(1))
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (active) Color.White else Color(0xFF9EA8C7)
                                )
                            }
                        }
                    }
                }

                // AI Ballad Composer Button
                Button(
                    onClick = { onComposeAiBallad(genre) },
                    enabled = !balladBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("compose_ai_ballad_button")
                ) {
                    if (balladBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ObsidianBg, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Composing ballad...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Compose AI Ballad for This Scene", fontWeight = FontWeight.Bold)
                    }
                }
                if (balladError != null) {
                    Text(
                        text = balladError,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmberCoral
                    )
                }

                // 10-Genre Event Audition Grid
                Text(
                    text = "Event Soundtrack Genres (10)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFD5DCF0)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EventMusicGenre.entries.forEach { option ->
                        val selected = option == genre
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGenre(option) },
                            label = {
                                Text(
                                    text = option.genreLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(option.accentHex).copy(alpha = 0.24f),
                                selectedLabelColor = Color(option.accentHex)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("genre_chip_${option.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}
