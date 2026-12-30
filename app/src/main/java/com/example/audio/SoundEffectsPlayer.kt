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
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SoundEffectKind(val durationSec: Float) {
    HIT(0.075f),
    SKILL(0.16f),
    DASH(0.085f),
    ELIXIR(0.15f),
    BEAST(0.16f),
    PUZZLE_TAP(0.045f),
    PUZZLE_SOLVE(0.24f),
    FINISHER(0.28f),
    DEFEAT(0.24f),
    REWARD(0.22f),
    CINEMATIC_CHIME(0.62f),
    DRAMATIC_BOOM(0.55f),
    HEARTWARMING_SWELL(0.72f)
}

/**
 * Pure-Kotlin PCM16 SFX synthesizer producing short crisp arcade/RPG audio cues
 * with precomputed buffers so playback never allocates on the Compose UI thread.
 */
object SoundEffectsSynth {
    const val SAMPLE_RATE = 22050

    fun synthesizePcm(kind: SoundEffectKind, sampleRate: Int = SAMPLE_RATE): ShortArray {
        val total = (sampleRate * kind.durationSec).roundToInt().coerceAtLeast(1)
        val buf = DoubleArray(total)

        for (i in 0 until total) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - (i.toDouble() / total)) * exp(-t * 8.0)
            val wave = when (kind) {
                SoundEffectKind.HIT -> {
                    val freq = 260.0 - t * 1400.0
                    sin(2.0 * PI * freq.coerceAtLeast(70.0) * t) * 0.55 +
                        sin(2.0 * PI * 420.0 * t) * exp(-t * 32.0) * 0.35
                }
                SoundEffectKind.SKILL -> {
                    val f1 = 440.0 + t * 1100.0
                    val f2 = 660.0 + t * 1500.0
                    (sin(2.0 * PI * f1 * t) + sin(2.0 * PI * f2 * t) * 0.6) * 0.40
                }
                SoundEffectKind.DASH -> {
                    val f = 320.0 + t * 1800.0
                    sin(2.0 * PI * f * t) * exp(-t * 16.0) * 0.48
                }
                SoundEffectKind.ELIXIR -> {
                    val step = if (t < kind.durationSec * 0.5f) 523.25 else 783.99
                    sin(2.0 * PI * step * t) * 0.44
                }
                SoundEffectKind.BEAST -> {
                    val f = 392.0 + sin(t * 45.0) * 90.0
                    (sin(2.0 * PI * f * t) + sin(2.0 * PI * (f * 1.5) * t) * 0.5) * 0.42
                }
                SoundEffectKind.PUZZLE_TAP -> {
                    sin(2.0 * PI * 680.0 * t) * exp(-t * 40.0) * 0.42
                }
                SoundEffectKind.PUZZLE_SOLVE -> {
                    val f = when {
                        t < 0.08 -> 523.25
                        t < 0.16 -> 659.25
                        else -> 783.99
                    }
                    (sin(2.0 * PI * f * t) + sin(2.0 * PI * f * 2.0 * t) * 0.25) * 0.42
                }
                SoundEffectKind.FINISHER -> {
                    val sweep = 330.0 + t * 1950.0
                    (sin(2.0 * PI * sweep * t) * 0.55 + sin(2.0 * PI * 140.0 * t) * 0.45) * 0.65
                }
                SoundEffectKind.DEFEAT -> {
                    val f = 260.0 - t * 650.0
                    sin(2.0 * PI * f.coerceAtLeast(85.0) * t) * 0.55
                }
                SoundEffectKind.REWARD -> {
                    val f = if (t < 0.10) 587.33 else 880.0
                    sin(2.0 * PI * f * t) * 0.46
                }
                SoundEffectKind.CINEMATIC_CHIME -> {
                    // Warm shimmering harp chord swell (D5 + A5 + F#6 hint)
                    val swell = (t / 0.14).coerceIn(0.0, 1.0)
                    val decay = exp(-t * 3.1)
                    (sin(2.0 * PI * 587.33 * t) * 0.34 +
                        sin(2.0 * PI * 880.0 * t) * 0.28 +
                        sin(2.0 * PI * 1174.66 * t) * 0.16) * swell * decay * 1.35
                }
                SoundEffectKind.DRAMATIC_BOOM -> {
                    // Sub-bass plot-twist impact with metallic tension overtone
                    val bassFreq = (96.0 - t * 62.0).coerceAtLeast(38.0)
                    val boom = sin(2.0 * PI * bassFreq * t) * exp(-t * 4.2) * 0.72
                    val shimmer = sin(2.0 * PI * 293.66 * t) * exp(-t * 7.5) * 0.22
                    boom + shimmer
                }
                SoundEffectKind.HEARTWARMING_SWELL -> {
                    // Tender major-9th arpeggio bloom (F4 -> A4 -> C5 -> G5)
                    val notes = doubleArrayOf(349.23, 440.00, 523.25, 783.99)
                    val idx = (t / 0.14).toInt().coerceIn(0, notes.lastIndex)
                    val localT = (t - idx * 0.14).coerceAtLeast(0.0)
                    val attack = (localT / 0.04).coerceIn(0.0, 1.0)
                    val ring = sin(2.0 * PI * notes[idx] * t) * 0.36 +
                        sin(2.0 * PI * 261.63 * t) * 0.18
                    ring * attack * 1.25
                }
            }
            buf[i] = wave * env
        }

        val fade = (sampleRate * 0.004).roundToInt().coerceAtLeast(1)
        for (i in 0 until fade.coerceAtMost(total / 3)) {
            val w = i.toDouble() / fade
            buf[i] *= w
            buf[total - 1 - i] *= w
        }

        return ShortArray(total) { i ->
            (buf[i].coerceIn(-0.90, 0.90) * 32767.0).roundToInt().toShort()
        }
    }
}

class SoundEffectsPlayer(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _sfxMuted = MutableStateFlow(runCatching { prefs.getBoolean(KEY_SFX_MUTED, false) }.getOrDefault(false))
    val sfxMuted: StateFlow<Boolean> = _sfxMuted.asStateFlow()

    @Volatile
    private var cachedPcm: Map<SoundEffectKind, ShortArray> = emptyMap()

    @Volatile
    private var lastHitAtMs: Long = 0L

    init {
        scope.launch {
            cachedPcm = SoundEffectKind.entries.associateWith { kind ->
                SoundEffectsSynth.synthesizePcm(kind)
            }
        }
    }

    fun toggleSfxMute() {
        val next = !_sfxMuted.value
        prefs.edit().putBoolean(KEY_SFX_MUTED, next).apply()
        _sfxMuted.value = next
    }

    fun play(kind: SoundEffectKind, masterMuted: Boolean = false) {
        if (masterMuted || _sfxMuted.value) return
        val now = System.currentTimeMillis()
        if (kind == SoundEffectKind.HIT && now - lastHitAtMs < 90L) return
        if (kind == SoundEffectKind.HIT) lastHitAtMs = now

        scope.launch {
            val pcm = cachedPcm[kind] ?: SoundEffectsSynth.synthesizePcm(kind)
            runCatching {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                val format = AudioFormat.Builder()
                    .setSampleRate(SoundEffectsSynth.SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
                val track = AudioTrack.Builder()
                    .setAudioAttributes(attrs)
                    .setAudioFormat(format)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(0.55f)
                track.play()
                val waitMs = (kind.durationSec * 1000f).toLong() + 90L
                kotlinx.coroutines.delay(waitMs)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        scope.cancel()
    }

    companion object {
        private const val PREFS_NAME = "aetherguild_audio_prefs"
        private const val KEY_SFX_MUTED = "sfx_muted"
    }
}
