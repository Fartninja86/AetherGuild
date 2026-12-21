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
    val currentZone: AmbientMusicZone? = null
) {
    fun isZoneAudible(zone: AmbientMusicZone): Boolean =
        !masterMuted && !mutedZones.contains(zone)

    val isCurrentZoneAudible: Boolean
        get() = currentZone?.let { isZoneAudible(it) } ?: false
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
    ): ShortArray {
        val totalSamples = (sampleRate * durationSec).roundToInt().coerceAtLeast(1)
        val buffer = DoubleArray(totalSamples)

        when (zone) {
            AmbientMusicZone.TOWN -> renderTownLoop(buffer, sampleRate, durationSec)
            AmbientMusicZone.GUILD -> renderGuildLoop(buffer, sampleRate, durationSec)
            AmbientMusicZone.DUNGEON -> renderDungeonLoop(buffer, sampleRate, durationSec)
            AmbientMusicZone.MINI_GAME -> renderMiniGameLoop(buffer, sampleRate, durationSec)
        }

        // Smooth edge taper (25ms fade-in/out) to guarantee click-free looping
        val fadeSamples = (sampleRate * 0.025f).roundToInt().coerceAtMost(totalSamples / 4)
        for (i in 0 until fadeSamples) {
            val w = i.toDouble() / fadeSamples.toDouble()
            buffer[i] *= w
            buffer[totalSamples - 1 - i] *= w
        }

        return ShortArray(totalSamples) { i ->
            val scaled = (buffer[i].coerceIn(-0.92, 0.92) * 32767.0).roundToInt()
            scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderTownLoop(buf: DoubleArray, sr: Int, dur: Float) {
        // Cozy F-major pentatonic harp arpeggios over gentle warm drone (F3 -> C3 -> D3 -> Bb2)
        val padRoots = listOf(174.61, 130.81, 146.83, 116.54)
        val arpeggio = listOf(
            349.23, 440.00, 523.25, 440.00, // F4 A4 C5 A4
            261.63, 392.00, 523.25, 392.00, // C4 G4 C5 G4
            293.66, 349.23, 440.00, 587.33, // D4 F4 A4 D5
            233.08, 349.23, 466.16, 349.23  // Bb3 F4 Bb4 F4
        )
        addWarmPad(buf, sr, dur, padRoots, gain = 0.085)
        addPluckedSequence(buf, sr, dur, arpeggio, decayRate = 2.6, gain = 0.19, warmth = 0.35)
    }

    private fun renderGuildLoop(buf: DoubleArray, sr: Int, dur: Float) {
        // Spirited G Mixolydian tavern lute & warm fifths
        val padRoots = listOf(196.00, 174.61, 146.83, 196.00)
        val melody = listOf(
            392.00, 493.88, 587.33, 493.88, // G4 B4 D5 B4
            349.23, 440.00, 523.25, 440.00, // F4 A4 C5 A4
            293.66, 392.00, 440.00, 587.33, // D4 G4 A4 D5
            392.00, 440.00, 493.88, 392.00  // G4 A4 B4 G4
        )
        addWarmPad(buf, sr, dur, padRoots, gain = 0.095)
        addPluckedSequence(buf, sr, dur, melody, decayRate = 3.2, gain = 0.20, warmth = 0.48)
    }

    private fun renderDungeonLoop(buf: DoubleArray, sr: Int, dur: Float) {
        // Mysterious D-minor cavern drone + sparse crystalline chimes
        val padRoots = listOf(146.83, 130.81, 116.54, 110.00) // D3 C3 Bb2 A2
        val chimes = listOf(
            587.33, 0.0, 698.46, 0.0, // D5, rest, F5, rest
            659.25, 0.0, 523.25, 0.0, // E5, rest, C5, rest
            587.33, 440.00, 0.0, 466.16, // D5 A4, rest, Bb4
            440.00, 0.0, 523.25, 0.0  // A4, rest, C5, rest
        )
        addWarmPad(buf, sr, dur, padRoots, gain = 0.12)
        addPluckedSequence(buf, sr, dur, chimes, decayRate = 1.9, gain = 0.16, warmth = 0.20)
    }

    private fun renderMiniGameLoop(buf: DoubleArray, sr: Int, dur: Float) {
        // Brisk, playful C-Lydian marimba/pizzicato plucks
        val padRoots = listOf(130.81, 146.83, 164.81, 196.00)
        val plucks = listOf(
            523.25, 659.25, 783.99, 739.99, // C5 E5 G5 F#5
            783.99, 659.25, 587.33, 659.25, // G5 E5 D5 E5
            523.25, 587.33, 659.25, 783.99, // C5 D5 E5 G5
            880.00, 783.99, 659.25, 587.33  // A5 G5 E5 D5
        )
        addWarmPad(buf, sr, dur, padRoots, gain = 0.06)
        addPluckedSequence(buf, sr, dur, plucks, decayRate = 5.2, gain = 0.20, warmth = 0.15)
    }

    private fun addWarmPad(
        buf: DoubleArray,
        sr: Int,
        dur: Float,
        chordRoots: List<Double>,
        gain: Double
    ) {
        val segDur = dur / chordRoots.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val segIdx = ((t / segDur).toInt()).coerceIn(0, chordRoots.lastIndex)
            val localT = t - segIdx * segDur
            val env = sin(PI * (localT / segDur)).coerceIn(0.0, 1.0)
            val root = chordRoots[segIdx]
            val fifth = root * 1.4983
            val sample = (sin(2.0 * PI * root * t) * 0.65 + sin(2.0 * PI * fifth * t) * 0.35) * env * gain
            buf[i] += sample
        }
    }

    private fun addPluckedSequence(
        buf: DoubleArray,
        sr: Int,
        dur: Float,
        notes: List<Double>,
        decayRate: Double,
        gain: Double,
        warmth: Double
    ) {
        val stepDur = dur / notes.size
        notes.forEachIndexed { idx, freq ->
            if (freq <= 0.0) return@forEachIndexed
            val startSample = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val noteLengthSamples = (stepDur * 1.75 * sr).roundToInt()
            val attackSamples = (sr * 0.012).roundToInt().coerceAtLeast(1)
            for (k in 0 until noteLengthSamples) {
                val target = startSample + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val attack = if (k < attackSamples) k.toDouble() / attackSamples else 1.0
                val env = attack * exp(-decayRate * dt)
                val tone = sin(2.0 * PI * freq * dt) * (1.0 - warmth * 0.35) +
                    sin(2.0 * PI * (freq * 2.0) * dt) * (warmth * 0.25)
                buf[target] += tone * env * gain
            }
        }
    }
}

class AmbientMusicPlayer(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val audioMutex = Mutex()

    private var track: AudioTrack? = null
    private var playingZone: AmbientMusicZone? = null
    private var inForeground: Boolean = true

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AmbientAudioState> = _state.asStateFlow()

    private fun loadInitialState(): AmbientAudioState {
        val masterMuted = prefs.getBoolean(KEY_MASTER_MUTED, false)
        val mutedZones = AmbientMusicZone.entries.filter { zone ->
            prefs.getBoolean(zonePrefKey(zone), false)
        }.toSet()
        return AmbientAudioState(
            masterMuted = masterMuted,
            mutedZones = mutedZones,
            currentZone = AmbientMusicZone.TOWN
        )
    }

    fun setZone(zone: AmbientMusicZone?) {
        if (_state.value.currentZone == zone) return
        _state.value = _state.value.copy(currentZone = zone)
        syncPlaybackAsync()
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

    /**
     * Quick mute button helper inside a specific screen/dialog:
     * - If master is muted, unmutes master (and ensures this zone is audible).
     * - Otherwise toggles the mute state specifically for [zone].
     */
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
                val zone = targetState.currentZone
                val shouldPlay = fg && zone != null && targetState.isZoneAudible(zone)
                if (!shouldPlay) {
                    stopAndReleaseTrackLocked()
                    return@withLock
                }
                if (playingZone == zone && track != null) {
                    runCatching {
                        if (track?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                            track?.play()
                        }
                    }
                    return@withLock
                }
                stopAndReleaseTrackLocked()
                startLoopForZoneLocked(zone!!)
            }
        }
    }

    private fun startLoopForZoneLocked(zone: AmbientMusicZone) {
        runCatching {
            val pcm = AmbientSynthEngine.generateLoopPcm(zone)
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
            playingZone = zone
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
        playingZone = null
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
    }
}
