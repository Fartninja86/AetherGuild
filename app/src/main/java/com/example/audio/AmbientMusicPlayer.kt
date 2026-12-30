package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class AmbientMusicZone(val label: String, val subtitle: String) {
    TOWN("Towns", "Warm acoustic harp & flute breeze"),
    GUILD("Adventurer's Guild", "Spirited lute chords & hearth rhythm"),
    DUNGEON("Dungeons", "Deep cavern drone & crystal chimes"),
    MINI_GAME("Mini-Games", "Playful pizzicato & marimba plucks")
}

data class AmbientAudioState(
    val masterMuted: Boolean = false,
    val mutedZones: Set<AmbientMusicZone> = emptySet(),
    val currentZone: AmbientMusicZone? = null,
    val activeGenre: EventMusicGenre = EventMusicGenre.ACOUSTIC_FOLK,
    val genreLocked: Boolean = false,
    val lyricsVisible: Boolean = true,
    val customBallad: CustomBardBallad? = null
) {
    fun isZoneAudible(zone: AmbientMusicZone): Boolean =
        !masterMuted && !mutedZones.contains(zone)

    val isCurrentZoneAudible: Boolean
        get() = currentZone?.let { isZoneAudible(it) } ?: false

    val currentVerses: List<String>
        get() {
            val ballad = customBallad
            return if (ballad != null && ballad.genre == activeGenre && ballad.verses.isNotEmpty()) {
                ballad.verses
            } else {
                activeGenre.lyrics
            }
        }

    val currentTrackTitle: String
        get() {
            val ballad = customBallad
            return if (ballad != null && ballad.genre == activeGenre && ballad.title.isNotBlank()) {
                ballad.title
            } else {
                activeGenre.title
            }
        }
}

/**
 * Lightweight pure-Kotlin polyphonic synthesizer producing seamless 8-second loops
 * at 22050 Hz mono PCM16 so Android Lite devices play ambient RPG music with zero
 * streaming overhead or compressed asset bloat.
 */
object AmbientSynthEngine {
    const val SAMPLE_RATE = 22050
    const val LOOP_DURATION_SEC = 8.0f

    fun generateLoopPcm(
        zone: AmbientMusicZone,
        sampleRate: Int = SAMPLE_RATE,
        durationSec: Float = LOOP_DURATION_SEC
    ): ShortArray = EventGenreSynthEngine.generateLoopPcm(
        genre = EventMusicGenre.forZone(zone),
        sampleRate = sampleRate,
        durationSec = durationSec
    )

    fun generateGenreLoopPcm(
        genre: EventMusicGenre,
        sampleRate: Int = SAMPLE_RATE,
        durationSec: Float = LOOP_DURATION_SEC
    ): ShortArray = EventGenreSynthEngine.generateLoopPcm(
        genre = genre,
        sampleRate = sampleRate,
        durationSec = durationSec
    )
}

class AmbientMusicPlayer(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val audioMutex = Mutex()

    private var track: AudioTrack? = null
    private var playingGenre: EventMusicGenre? = null
    private var inForeground: Boolean = true

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AmbientAudioState> = _state.asStateFlow()

    private fun loadInitialState(): AmbientAudioState = runCatching {
        val masterMuted = prefs.getBoolean(KEY_MASTER_MUTED, false)
        val lyricsVisible = prefs.getBoolean(KEY_LYRICS_VISIBLE, true)
        val mutedZones = AmbientMusicZone.entries.filter { zone ->
            prefs.getBoolean(zonePrefKey(zone), false)
        }.toSet()
        AmbientAudioState(
            masterMuted = masterMuted,
            mutedZones = mutedZones,
            currentZone = AmbientMusicZone.TOWN,
            activeGenre = EventMusicGenre.ACOUSTIC_FOLK,
            lyricsVisible = lyricsVisible
        )
    }.getOrDefault(
        AmbientAudioState(
            masterMuted = false,
            mutedZones = emptySet(),
            currentZone = AmbientMusicZone.TOWN,
            activeGenre = EventMusicGenre.ACOUSTIC_FOLK,
            lyricsVisible = true
        )
    )

    fun setZone(zone: AmbientMusicZone?) {
        val st = _state.value
        val nextGenre = when {
            st.genreLocked -> st.activeGenre
            zone != null -> EventMusicGenre.forZone(zone)
            else -> st.activeGenre
        }
        if (st.currentZone == zone && st.activeGenre == nextGenre) return
        _state.value = st.copy(currentZone = zone, activeGenre = nextGenre)
        syncPlaybackAsync()
    }

    fun setEventGenre(genre: EventMusicGenre, forceLock: Boolean = false) {
        val st = _state.value
        if (st.genreLocked && !forceLock) return
        val nextLock = if (forceLock) true else st.genreLocked
        if (st.activeGenre == genre && st.genreLocked == nextLock) return
        _state.value = st.copy(activeGenre = genre, genreLocked = nextLock)
        syncPlaybackAsync()
    }

    fun releaseGenreLock() {
        val st = _state.value
        if (!st.genreLocked) return
        val autoGenre = st.currentZone?.let { EventMusicGenre.forZone(it) } ?: EventMusicGenre.ACOUSTIC_FOLK
        _state.value = st.copy(genreLocked = false, activeGenre = autoGenre)
        syncPlaybackAsync()
    }

    fun toggleGenreLock() {
        if (_state.value.genreLocked) {
            releaseGenreLock()
        } else {
            _state.value = _state.value.copy(genreLocked = true)
        }
    }

    fun setLyricsVisible(visible: Boolean) {
        prefs.edit().putBoolean(KEY_LYRICS_VISIBLE, visible).apply()
        _state.value = _state.value.copy(lyricsVisible = visible)
    }

    fun setCustomBallad(ballad: CustomBardBallad) {
        _state.value = _state.value.copy(customBallad = ballad, lyricsVisible = true)
    }

    fun clearCustomBallad() {
        _state.value = _state.value.copy(customBallad = null)
    }

    fun toggleMasterMute() {
        val next = !_state.value.masterMuted
        prefs.edit().putBoolean(KEY_MASTER_MUTED, next).apply()
        _state.value = _state.value.copy(masterMuted = next)
        syncPlaybackAsync()
    }

    fun setZoneMuted(zone: AmbientMusicZone, muted: Boolean) {
        prefs.edit().putBoolean(zonePrefKey(zone), muted).apply()
        val updated = if (muted) {
            _state.value.mutedZones + zone
        } else {
            _state.value.mutedZones - zone
        }
        _state.value = _state.value.copy(mutedZones = updated)
        syncPlaybackAsync()
    }

    fun toggleZoneMute(zone: AmbientMusicZone) {
        val currentlyMuted = _state.value.mutedZones.contains(zone)
        setZoneMuted(zone, !currentlyMuted)
    }

    fun toggleMuteForZoneOrMaster(zone: AmbientMusicZone) {
        val st = _state.value
        if (st.masterMuted) {
            prefs.edit()
                .putBoolean(KEY_MASTER_MUTED, false)
                .putBoolean(zonePrefKey(zone), false)
                .apply()
            _state.value = st.copy(
                masterMuted = false,
                mutedZones = st.mutedZones - zone
            )
            syncPlaybackAsync()
        } else {
            toggleZoneMute(zone)
        }
    }

    fun setAppForeground(foreground: Boolean) {
        inForeground = foreground
        syncPlaybackAsync()
    }

    private fun syncPlaybackAsync() {
        val targetState = _state.value
        val fg = inForeground
        scope.launch {
            audioMutex.withLock {
                val zone = targetState.currentZone ?: targetState.activeGenre.defaultZone
                val genre = targetState.activeGenre
                val shouldPlay = fg && targetState.isZoneAudible(zone)
                if (!shouldPlay) {
                    stopAndReleaseTrackLocked()
                    return@withLock
                }
                if (playingGenre == genre && track != null) {
                    runCatching {
                        if (track?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                            track?.play()
                        }
                    }
                    return@withLock
                }
                stopAndReleaseTrackLocked()
                startLoopForGenreLocked(genre)
            }
        }
    }

    private fun startLoopForGenreLocked(genre: EventMusicGenre) {
        runCatching {
            val pcm = AmbientSynthEngine.generateGenreLoopPcm(genre)
            val byteSize = pcm.size * 2
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(AmbientSynthEngine.SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()

            audioTrack.write(pcm, 0, pcm.size)
            audioTrack.setLoopPoints(0, pcm.size, -1)
            audioTrack.setVolume(0.55f)
            audioTrack.play()
            track = audioTrack
            playingGenre = genre
        }.onFailure {
            stopAndReleaseTrackLocked()
        }
    }

    private fun stopAndReleaseTrackLocked() {
        runCatching {
            track?.pause()
            track?.flush()
            track?.release()
        }
        track = null
        playingGenre = null
    }

    fun release() {
        scope.launch {
            audioMutex.withLock {
                stopAndReleaseTrackLocked()
            }
            scope.cancel()
        }
    }

    private fun zonePrefKey(zone: AmbientMusicZone): String = "mute_zone_${zone.name.lowercase()}"

    companion object {
        private const val PREFS_NAME = "aetherguild_audio_prefs"
        private const val KEY_MASTER_MUTED = "master_muted"
        private const val KEY_LYRICS_VISIBLE = "lyrics_visible"
    }
}
