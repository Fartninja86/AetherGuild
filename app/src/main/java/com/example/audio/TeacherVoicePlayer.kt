package com.example.audio

import android.content.Context
import com.example.model.AcademyPaceTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Character voice controller for Professor Barnaby Quibble.
 * Powered by the shared Gemini 3.1 Flash TTS neural voice actor (`Puck`)
 * with dynamic acting direction shaped by the player's Academy pace.
 */
class TeacherVoicePlayer(
    context: Context,
    private val engine: CharacterVoiceEngine = CharacterVoiceEngine(context),
    private val ownsEngine: Boolean = false
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isMuted = MutableStateFlow(runCatching { prefs.getBoolean(KEY_MUTED, false) }.getOrDefault(false))
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    val isSpeaking: StateFlow<Boolean> = combine(
        engine.isSpeaking,
        engine.activeSpeakerTag
    ) { speaking, speaker -> speaking && speaker == SPEAKER_TAG }
        .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)

    val isSynthesizing: StateFlow<Boolean> = combine(
        engine.isSynthesizing,
        engine.activeSpeakerTag
    ) { loading, speaker -> loading && speaker == SPEAKER_TAG }
        .stateIn(scope, kotlinx.coroutines.flow.SharingStarted.Eagerly, false)

    val lastError: StateFlow<String?> = engine.lastError

    fun speak(text: String, pace: AcademyPaceTier? = null, force: Boolean = false) {
        if (text.isBlank()) return
        if (_isMuted.value) {
            if (force) {
                _isMuted.value = false
                prefs.edit().putBoolean(KEY_MUTED, false).apply()
            } else {
                return
            }
        }
        val direction = when (pace) {
            AcademyPaceTier.BLITZ ->
                "An eccentric, caffeinated, delightfully unhinged fantasy academy professor in breathless shock at how absurdly fast the student finished. Fast comedic energy, wide-eyed disbelief."
            AcademyPaceTier.STEADY ->
                "An eccentric, witty, slightly sleep-deprived fantasy academy professor who is suspiciously impressed by a normal competent student. Lively dry humor, warm theatrical tone."
            AcademyPaceTier.SLOW ->
                "An eccentric, dramatically exhausted fantasy academy professor sighing with theatrical exhaustion after waiting forever for the student. Playfully exasperated, deadpan comedic timing."
            null ->
                "An eccentric, caffeinated, wildly unhinged veteran fantasy academy professor who has oriented thousands of freshmen and has a brilliant dry sense of humor. Expressive, theatrical, laugh-out-loud delivery."
        }
        engine.speak(
            speakerTag = SPEAKER_TAG,
            spec = NeuralVoiceSpec(
                voiceId = "quibble_${pace?.code ?: "default"}",
                prebuiltVoiceName = VOICE_NAME,
                actingDirection = direction
            ),
            rawLine = text,
            force = force
        )
    }

    fun toggleMute(currentLine: String? = null, currentPace: AcademyPaceTier? = null) {
        val nextMuted = !_isMuted.value
        _isMuted.value = nextMuted
        prefs.edit().putBoolean(KEY_MUTED, nextMuted).apply()
        if (nextMuted) {
            stop()
        } else if (!currentLine.isNullOrBlank()) {
            speak(currentLine, currentPace, force = true)
        }
    }

    fun stop() {
        if (engine.activeSpeakerTag.value == SPEAKER_TAG) {
            engine.stop()
        }
    }

    fun release() {
        scope.cancel()
        if (ownsEngine) {
            engine.release()
        }
    }

    companion object {
        const val SPEAKER_TAG = "academy_quibble"
        const val VOICE_NAME = "Puck"
        private const val PREFS_NAME = "academy_teacher_voice"
        private const val KEY_MUTED = "muted"
    }
}
