package com.example.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

/**
 * Ten distinct musical genres mapped to Riftborn Exile locations and live events.
 * Every genre synthesizes its own unique PCM16 loop with custom timbre, bassline,
 * rhythm, and synced poetic bardic lyrics.
 */
enum class EventMusicGenre(
    val title: String,
    val genreLabel: String,
    val eventCue: String,
    val bpm: Int,
    val accentHex: Long,
    val defaultZone: AmbientMusicZone,
    val lyrics: List<String>
) {
    ACOUSTIC_FOLK(
        title = "Lanterns of Oakhaven",
        genreLabel = "Acoustic Folk",
        eventCue = "Towns & Markets",
        bpm = 92,
        accentHex = 0xFFF3C65F,
        defaultZone = AmbientMusicZone.TOWN,
        lyrics = listOf(
            "Warm bread rises where the hearth-bells chime,",
            "Cobblestone tales keep steady time,",
            "Under the lantern boughs we trade our lore,",
            "Safe in the valley till the wilds call once more."
        )
    ),
    TAVERN_JIG(
        title = "Chalice & Clatter",
        genreLabel = "Tavern Jig",
        eventCue = "Guild & Festivals",
        bpm = 132,
        accentHex = 0xFFFFB347,
        defaultZone = AmbientMusicZone.GUILD,
        lyrics = listOf(
            "Raise your goblet to the guildhall beam!",
            "Sing of banners forged in amber gleam!",
            "Boots tap timber while the fiddle flies,",
            "Every exile finds a crest beneath these skies!"
        )
    ),
    DUNGEON_SYNTH(
        title = "Vault of Hollow Glass",
        genreLabel = "Dungeon Synth",
        eventCue = "Dungeons & Depths",
        bpm = 68,
        accentHex = 0xFF9C7AFF,
        defaultZone = AmbientMusicZone.DUNGEON,
        lyrics = listOf(
            "Torchlight flickers on obsidian stair,",
            "Ancient echoes drift through frozen air,",
            "Step with patience where the pillars weep,",
            "Secrets awaken from their endless sleep."
        )
    ),
    BATTLE_ROCK(
        title = "Ash & Iron Surge",
        genreLabel = "Battle Rock",
        eventCue = "Skirmish & Horde",
        bpm = 148,
        accentHex = 0xFFFF7A6B,
        defaultZone = AmbientMusicZone.DUNGEON,
        lyrics = listOf(
            "Steel meets thunder on the crimson ridge!",
            "Hold the line across the broken bridge!",
            "Sparks ignite beneath a roaring sky—",
            "Stand together, let the rift-beasts fly!"
        )
    ),
    STORM_STRINGS(
        title = "Gale Over Briar Pass",
        genreLabel = "Storm Strings",
        eventCue = "Severe Weather",
        bpm = 104,
        accentHex = 0xFF7BB8FF,
        defaultZone = AmbientMusicZone.TOWN,
        lyrics = listOf(
            "Silver lightning splits the churning cloud,",
            "Heavy raindrops weave a restless shroud,",
            "Cloaks pulled tight against the howling gale,",
            "Yet our lantern-flame will never fail."
        )
    ),
    MYSTICAL_LOFI(
        title = "Dew on Spirit Fruit",
        genreLabel = "Mystical Lo-Fi",
        eventCue = "Cultivation & Sanctum",
        bpm = 78,
        accentHex = 0xFF5EE2A0,
        defaultZone = AmbientMusicZone.TOWN,
        lyrics = listOf(
            "Petals spiral through the emerald mist,",
            "Roots remember every dawn we kissed,",
            "Breathe the nectar of the glowing bough,",
            "Quiet power blooms within you now."
        )
    ),
    HEROIC_FANFARE(
        title = "Crown of the Find",
        genreLabel = "Heroic Fanfare",
        eventCue = "Treasure & Victory",
        bpm = 122,
        accentHex = 0xFFFFD54F,
        defaultZone = AmbientMusicZone.GUILD,
        lyrics = listOf(
            "Sound the brass across the sunlit plain!",
            "Fortune answers every bold campaign!",
            "Gilded relics glint inside the chest—",
            "Honor crowns the seeker's daring quest!"
        )
    ),
    SACRED_CHOIR(
        title = "Warden of the Wellspring",
        genreLabel = "Sacred Choir",
        eventCue = "Wellspring Guardian",
        bpm = 72,
        accentHex = 0xFF4BE2EC,
        defaultZone = AmbientMusicZone.DUNGEON,
        lyrics = listOf(
            "Radiant waters rise from stone and flame,",
            "Silent sentinel whispers back your name,",
            "Test your spirit by the crystal tide,",
            "Only pure resolve may step inside."
        )
    ),
    PLAYFUL_CHIPTUNE(
        title = "Pixie Arcade Hop",
        genreLabel = "Chiptune",
        eventCue = "Mini-Games & Trials",
        bpm = 140,
        accentHex = 0xFFF48FB1,
        defaultZone = AmbientMusicZone.MINI_GAME,
        lyrics = listOf(
            "Jump the sparkles, catch the golden chime!",
            "Combo rising every single time!",
            "Quick feet twinkle in a pixel spin,",
            "One more round and watch the high score win!"
        )
    ),
    CAMP_LULLABY(
        title = "Embers Under Stars",
        genreLabel = "Camp Lullaby",
        eventCue = "Rest & Title Screen",
        bpm = 64,
        accentHex = 0xFFE0A96D,
        defaultZone = AmbientMusicZone.TOWN,
        lyrics = listOf(
            "Softly crackle little cedar sparks,",
            "Fireflies drift across the quiet dark,",
            "Rest your blade beside the glowing stone,",
            "Morning waits for hearts not yet alone."
        )
    );

    companion object {
        fun forZone(zone: AmbientMusicZone): EventMusicGenre = when (zone) {
            AmbientMusicZone.TOWN -> ACOUSTIC_FOLK
            AmbientMusicZone.GUILD -> TAVERN_JIG
            AmbientMusicZone.DUNGEON -> DUNGEON_SYNTH
            AmbientMusicZone.MINI_GAME -> PLAYFUL_CHIPTUNE
        }
    }
}

data class CustomBardBallad(
    val genre: EventMusicGenre,
    val title: String,
    val mood: String,
    val verses: List<String>,
    val isAiGenerated: Boolean = true
)

/**
 * Pure-Kotlin multi-genre synthesizer generating seamless PCM16 loops for all 10
 * [EventMusicGenre] tracks with zero streaming dependencies (Android Lite friendly).
 */
object EventGenreSynthEngine {
    fun generateLoopPcm(
        genre: EventMusicGenre,
        sampleRate: Int = AmbientSynthEngine.SAMPLE_RATE,
        durationSec: Float = AmbientSynthEngine.LOOP_DURATION_SEC
    ): ShortArray {
        val totalSamples = (sampleRate * durationSec).roundToInt().coerceAtLeast(1)
        val buffer = DoubleArray(totalSamples)

        when (genre) {
            EventMusicGenre.ACOUSTIC_FOLK -> renderAcousticFolk(buffer, sampleRate, durationSec)
            EventMusicGenre.TAVERN_JIG -> renderTavernJig(buffer, sampleRate, durationSec)
            EventMusicGenre.DUNGEON_SYNTH -> renderDungeonSynth(buffer, sampleRate, durationSec)
            EventMusicGenre.BATTLE_ROCK -> renderBattleRock(buffer, sampleRate, durationSec)
            EventMusicGenre.STORM_STRINGS -> renderStormStrings(buffer, sampleRate, durationSec)
            EventMusicGenre.MYSTICAL_LOFI -> renderMysticalLofi(buffer, sampleRate, durationSec)
            EventMusicGenre.HEROIC_FANFARE -> renderHeroicFanfare(buffer, sampleRate, durationSec)
            EventMusicGenre.SACRED_CHOIR -> renderSacredChoir(buffer, sampleRate, durationSec)
            EventMusicGenre.PLAYFUL_CHIPTUNE -> renderChiptune(buffer, sampleRate, durationSec)
            EventMusicGenre.CAMP_LULLABY -> renderCampLullaby(buffer, sampleRate, durationSec)
        }

        // Smooth edge taper (25ms fade-in/out) to guarantee click-free seamless looping
        val fadeSamples = (sampleRate * 0.025f).roundToInt().coerceAtMost(totalSamples / 4)
        for (i in 0 until fadeSamples) {
            val w = i.toDouble() / fadeSamples.toDouble()
            buffer[i] *= w
            buffer[totalSamples - 1 - i] *= w
        }

        return ShortArray(totalSamples) { i ->
            val v = buffer[i]
            val safe = if (v.isFinite()) v else 0.0
            val scaled = (safe.coerceIn(-0.92, 0.92) * 32767.0).roundToInt()
            scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderAcousticFolk(buf: DoubleArray, sr: Int, dur: Float) {
        val pads = listOf(174.61, 130.81, 146.83, 116.54)
        val harp = listOf(
            349.23, 440.00, 523.25, 440.00, 261.63, 392.00, 523.25, 392.00,
            293.66, 349.23, 440.00, 587.33, 233.08, 349.23, 466.16, 349.23
        )
        addPad(buf, sr, dur, pads, gain = 0.085, harmonic = 0.35)
        addPluck(buf, sr, dur, harp, decay = 2.6, gain = 0.20, warmth = 0.35)
        addKickPattern(buf, sr, dur, listOf(0, 8), gain = 0.08)
    }

    private fun renderTavernJig(buf: DoubleArray, sr: Int, dur: Float) {
        val bass = listOf(196.0, 146.83, 174.61, 146.83, 196.0, 130.81, 146.83, 196.0)
        val fiddle = listOf(
            392.0, 493.88, 587.33, 659.25, 587.33, 493.88, 440.0, 392.0,
            349.23, 440.0, 523.25, 587.33, 523.25, 440.0, 493.88, 392.0,
            392.0, 587.33, 659.25, 783.99, 659.25, 587.33, 493.88, 440.0
        )
        addPad(buf, sr, dur, listOf(196.0, 174.61, 146.83, 196.0), gain = 0.075, harmonic = 0.40)
        addPluck(buf, sr, dur, bass, decay = 4.2, gain = 0.16, warmth = 0.65)
        addPluck(buf, sr, dur, fiddle, decay = 4.8, gain = 0.17, warmth = 0.50)
        addKickPattern(buf, sr, dur, listOf(0, 3, 6, 9, 12, 15), gain = 0.12)
        addShaker(buf, sr, dur, steps = 16, gain = 0.045)
    }

    private fun renderDungeonSynth(buf: DoubleArray, sr: Int, dur: Float) {
        val drone = listOf(110.0, 103.83, 98.0, 82.41)
        val chimes = listOf(
            587.33, 0.0, 698.46, 0.0, 659.25, 0.0, 523.25, 0.0,
            587.33, 440.0, 0.0, 466.16, 440.0, 0.0, 392.0, 0.0
        )
        addPad(buf, sr, dur, drone, gain = 0.14, harmonic = 0.55)
        addPluck(buf, sr, dur, chimes, decay = 1.6, gain = 0.15, warmth = 0.22)
        addSubPulse(buf, sr, dur, listOf(55.0, 55.0, 49.0, 41.2), gain = 0.12)
    }

    private fun renderBattleRock(buf: DoubleArray, sr: Int, dur: Float) {
        val powerRoots = listOf(
            82.41, 82.41, 98.0, 82.41, 110.0, 110.0, 98.0, 92.50,
            82.41, 82.41, 98.0, 110.0, 123.47, 110.0, 98.0, 82.41
        )
        val lead = listOf(
            329.63, 392.0, 440.0, 392.0, 493.88, 440.0, 392.0, 329.63,
            329.63, 392.0, 493.88, 587.33, 493.88, 440.0, 392.0, 329.63
        )
        addDistortedGuitarRiff(buf, sr, dur, powerRoots, gain = 0.18)
        addSawLead(buf, sr, dur, lead, gain = 0.11, decay = 3.8)
        addKickPattern(buf, sr, dur, listOf(0, 2, 4, 6, 8, 10, 12, 14), gain = 0.18)
        addShaker(buf, sr, dur, steps = 16, gain = 0.065)
    }

    private fun renderStormStrings(buf: DoubleArray, sr: Int, dur: Float) {
        val minors = listOf(146.83, 130.81, 116.54, 138.59)
        val tremolo = listOf(
            293.66, 349.23, 440.0, 349.23, 261.63, 349.23, 392.0, 349.23,
            233.08, 293.66, 349.23, 466.16, 277.18, 349.23, 440.0, 554.37
        )
        addTremoloPad(buf, sr, dur, minors, tremHz = 5.5, gain = 0.13)
        addPluck(buf, sr, dur, tremolo, decay = 2.8, gain = 0.14, warmth = 0.55)
        addWindRainBed(buf, sr, dur, gain = 0.065)
    }

    private fun renderMysticalLofi(buf: DoubleArray, sr: Int, dur: Float) {
        val jazzChords = listOf(196.0, 164.81, 146.83, 174.61)
        val bell = listOf(
            587.33, 0.0, 523.25, 440.0, 0.0, 392.0, 440.0, 0.0,
            493.88, 0.0, 587.33, 0.0, 659.25, 523.25, 0.0, 440.0
        )
        addPad(buf, sr, dur, jazzChords, gain = 0.11, harmonic = 0.20)
        addPluck(buf, sr, dur, bell, decay = 2.2, gain = 0.15, warmth = 0.12)
        addKickPattern(buf, sr, dur, listOf(0, 6, 10), gain = 0.09)
        addWindRainBed(buf, sr, dur, gain = 0.025)
    }

    private fun renderHeroicFanfare(buf: DoubleArray, sr: Int, dur: Float) {
        val brassRoots = listOf(130.81, 174.61, 196.0, 261.63)
        val fanfare = listOf(
            523.25, 523.25, 659.25, 783.99, 0.0, 659.25, 783.99, 1046.50,
            880.0, 783.99, 659.25, 587.33, 659.25, 783.99, 1046.50, 0.0
        )
        addBrassChords(buf, sr, dur, brassRoots, gain = 0.12)
        addBrassLead(buf, sr, dur, fanfare, gain = 0.16)
        addKickPattern(buf, sr, dur, listOf(0, 4, 8, 12, 14), gain = 0.14)
    }

    private fun renderSacredChoir(buf: DoubleArray, sr: Int, dur: Float) {
        val choirRoots = listOf(164.81, 130.81, 146.83, 123.47)
        val highVoice = listOf(
            659.25, 0.0, 783.99, 0.0, 739.99, 0.0, 659.25, 0.0,
            587.33, 0.0, 659.25, 0.0, 493.88, 0.0, 587.33, 0.0
        )
        addChoirPad(buf, sr, dur, choirRoots, gain = 0.15)
        addPluck(buf, sr, dur, highVoice, decay = 1.4, gain = 0.13, warmth = 0.18)
    }

    private fun renderChiptune(buf: DoubleArray, sr: Int, dur: Float) {
        val bass = listOf(130.81, 130.81, 164.81, 196.0, 146.83, 146.83, 196.0, 130.81)
        val melody = listOf(
            523.25, 659.25, 783.99, 1046.50, 987.77, 783.99, 659.25, 783.99,
            587.33, 739.99, 880.0, 1174.66, 1046.50, 880.0, 783.99, 659.25
        )
        addSquareSequence(buf, sr, dur, bass, duty = 0.25, gain = 0.09, decay = 4.5)
        addSquareSequence(buf, sr, dur, melody, duty = 0.50, gain = 0.13, decay = 5.5)
        addKickPattern(buf, sr, dur, listOf(0, 4, 8, 12), gain = 0.09)
    }

    private fun renderCampLullaby(buf: DoubleArray, sr: Int, dur: Float) {
        val warm = listOf(146.83, 110.0, 123.47, 98.0)
        val lullaby = listOf(
            440.0, 0.0, 392.0, 329.63, 293.66, 0.0, 329.63, 0.0,
            392.0, 0.0, 440.0, 493.88, 440.0, 0.0, 329.63, 0.0
        )
        addPad(buf, sr, dur, warm, gain = 0.095, harmonic = 0.18)
        addPluck(buf, sr, dur, lullaby, decay = 2.0, gain = 0.16, warmth = 0.10)
    }

    // --- Synthesis Building Blocks ---

    private fun addPad(buf: DoubleArray, sr: Int, dur: Float, roots: List<Double>, gain: Double, harmonic: Double) {
        val segDur = dur / roots.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val idx = (t / segDur).toInt().coerceIn(0, roots.lastIndex)
            val env = sin(PI * ((t - idx * segDur) / segDur)).coerceIn(0.0, 1.0)
            val f = roots[idx]
            buf[i] += (sin(2.0 * PI * f * t) * (1.0 - harmonic * 0.35) +
                sin(2.0 * PI * (f * 1.4983) * t) * (harmonic * 0.55)) * env * gain
        }
    }

    private fun addTremoloPad(buf: DoubleArray, sr: Int, dur: Float, roots: List<Double>, tremHz: Double, gain: Double) {
        val segDur = dur / roots.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val idx = (t / segDur).toInt().coerceIn(0, roots.lastIndex)
            val baseEnv = sin(PI * ((t - idx * segDur) / segDur)).coerceIn(0.0, 1.0)
            val trem = 0.65 + 0.35 * sin(2.0 * PI * tremHz * t)
            val f = roots[idx]
            val minor3 = f * 1.1892
            buf[i] += (sin(2.0 * PI * f * t) * 0.55 + sin(2.0 * PI * minor3 * t) * 0.45) * baseEnv * trem * gain
        }
    }

    private fun addChoirPad(buf: DoubleArray, sr: Int, dur: Float, roots: List<Double>, gain: Double) {
        val segDur = dur / roots.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val idx = (t / segDur).toInt().coerceIn(0, roots.lastIndex)
            val env = sin(PI * ((t - idx * segDur) / segDur)).coerceIn(0.0, 1.0)
            val f = roots[idx]
            val vibrato = 1.0 + 0.004 * sin(2.0 * PI * 4.8 * t)
            val v1 = sin(2.0 * PI * f * vibrato * t)
            val v2 = sin(2.0 * PI * (f * 1.4983) * vibrato * t) * 0.55
            val v3 = sin(2.0 * PI * (f * 2.0) * vibrato * t) * 0.35
            buf[i] += (v1 + v2 + v3) * 0.52 * env * gain
        }
    }

    private fun addBrassChords(buf: DoubleArray, sr: Int, dur: Float, roots: List<Double>, gain: Double) {
        val segDur = dur / roots.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val idx = (t / segDur).toInt().coerceIn(0, roots.lastIndex)
            val local = (t - idx * segDur) / segDur
            val env = sin(PI * local).coerceIn(0.0, 1.0)
            val f = roots[idx]
            val bright = (sin(2.0 * PI * f * t) + 0.5 * sin(2.0 * PI * f * 2 * t) + 0.25 * sin(2.0 * PI * f * 3 * t))
            buf[i] += bright * 0.55 * env * gain
        }
    }

    private fun addBrassLead(buf: DoubleArray, sr: Int, dur: Float, notes: List<Double>, gain: Double) {
        val stepDur = dur / notes.size
        notes.forEachIndexed { idx, freq ->
            if (freq <= 0.0) return@forEachIndexed
            val start = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val len = (stepDur * 1.15 * sr).roundToInt()
            val attack = (sr * 0.025).roundToInt().coerceAtLeast(1)
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val env = (if (k < attack) k.toDouble() / attack else 1.0) * exp(-2.2 * dt)
                val tone = sin(2.0 * PI * freq * dt) * 0.65 +
                    sin(2.0 * PI * freq * 2.0 * dt) * 0.30 +
                    sin(2.0 * PI * freq * 3.0 * dt) * 0.14
                buf[target] += tone * env * gain
            }
        }
    }

    private fun addPluck(buf: DoubleArray, sr: Int, dur: Float, notes: List<Double>, decay: Double, gain: Double, warmth: Double) {
        val stepDur = dur / notes.size
        notes.forEachIndexed { idx, freq ->
            if (freq <= 0.0) return@forEachIndexed
            val start = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val len = (stepDur * 1.7 * sr).roundToInt()
            val attack = (sr * 0.012).roundToInt().coerceAtLeast(1)
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val env = (if (k < attack) k.toDouble() / attack else 1.0) * exp(-decay * dt)
                val tone = sin(2.0 * PI * freq * dt) * (1.0 - warmth * 0.35) +
                    sin(2.0 * PI * (freq * 2.0) * dt) * (warmth * 0.25)
                buf[target] += tone * env * gain
            }
        }
    }

    private fun addDistortedGuitarRiff(buf: DoubleArray, sr: Int, dur: Float, roots: List<Double>, gain: Double) {
        val stepDur = dur / roots.size
        roots.forEachIndexed { idx, freq ->
            val start = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val len = (stepDur * 0.92 * sr).roundToInt()
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val env = exp(-4.8 * dt)
                val raw = sin(2.0 * PI * freq * dt) + 0.7 * sin(2.0 * PI * (freq * 1.4983) * dt)
                val clipped = (raw * 1.85).coerceIn(-0.85, 0.85)
                buf[target] += clipped * env * gain
            }
        }
    }

    private fun addSawLead(buf: DoubleArray, sr: Int, dur: Float, notes: List<Double>, gain: Double, decay: Double) {
        val stepDur = dur / notes.size
        notes.forEachIndexed { idx, freq ->
            if (freq <= 0.0) return@forEachIndexed
            val start = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val len = (stepDur * 1.05 * sr).roundToInt()
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val phase = (freq * dt) - floor(freq * dt)
                val saw = phase * 2.0 - 1.0
                buf[target] += saw * exp(-decay * dt) * gain
            }
        }
    }

    private fun addSquareSequence(buf: DoubleArray, sr: Int, dur: Float, notes: List<Double>, duty: Double, gain: Double, decay: Double) {
        val stepDur = dur / notes.size
        notes.forEachIndexed { idx, freq ->
            if (freq <= 0.0) return@forEachIndexed
            val start = (idx * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            val len = (stepDur * 0.9 * sr).roundToInt()
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val phase = (freq * dt) - floor(freq * dt)
                val sq = if (phase < duty) 1.0 else -1.0
                buf[target] += sq * exp(-decay * dt) * gain
            }
        }
    }

    private fun addSubPulse(buf: DoubleArray, sr: Int, dur: Float, notes: List<Double>, gain: Double) {
        val seg = dur / notes.size
        for (i in buf.indices) {
            val t = i.toDouble() / sr
            val idx = (t / seg).toInt().coerceIn(0, notes.lastIndex)
            val pulse = 0.5 + 0.5 * sin(2.0 * PI * 0.75 * t)
            buf[i] += sin(2.0 * PI * notes[idx] * t) * pulse * gain
        }
    }

    private fun addKickPattern(buf: DoubleArray, sr: Int, dur: Float, hits: List<Int>, gain: Double) {
        val stepDur = dur / 16f
        val len = (sr * 0.14).roundToInt()
        for (hit in hits) {
            val start = (hit * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                val dt = k.toDouble() / sr
                val pitch = 135.0 * exp(-22.0 * dt) + 42.0
                buf[target] += sin(2.0 * PI * pitch * dt) * exp(-14.0 * dt) * gain
            }
        }
    }

    private fun addShaker(buf: DoubleArray, sr: Int, dur: Float, steps: Int, gain: Double) {
        val stepDur = dur / steps
        val len = (sr * 0.045).roundToInt()
        var lfsr = 0x51A7
        for (s in 0 until steps) {
            val start = (s * stepDur * sr).roundToInt().coerceIn(0, buf.lastIndex)
            for (k in 0 until len) {
                val target = start + k
                if (target >= buf.size) break
                lfsr = (lfsr * 1103515245 + 12345) and 0x7FFFFFFF
                val noise = ((lfsr / 1073741824.0) - 1.0)
                val dt = k.toDouble() / sr
                buf[target] += sign(noise) * exp(-48.0 * dt) * gain * 0.5
            }
        }
    }

    private fun addWindRainBed(buf: DoubleArray, sr: Int, dur: Float, gain: Double) {
        var seed = 0x1337BEEF.toInt()
        var lp = 0.0
        for (i in buf.indices) {
            seed = seed * 1664525 + 1013904223
            val white = (seed.toDouble() / Int.MAX_VALUE.toDouble())
            lp = lp * 0.92 + white * 0.08
            val swell = 0.65 + 0.35 * sin(2.0 * PI * (i.toDouble() / sr) / dur)
            buf[i] += lp * swell * gain
        }
    }
}
