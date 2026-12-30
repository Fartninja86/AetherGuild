package com.example.audio

import android.content.Context
import com.example.model.GuildCastCatalog
import com.example.model.GuildCharacterId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Multi-character neural voice controller for the Oakhaven Guild cast.
 * Powered by the shared Gemini 3.1 Flash TTS engine — each character speaks
 * with their own distinct prebuilt neural voice actor and acting style:
 * - Evelyn Mercer: Kore (crisp, dry bureaucratic wit)
 * - Seraphina Cole: Zephyr (bright, fastidious spreadsheet cryptid)
 * - Elder Lyra Kestrel: Aoede (calm, wise, deadpan menace)
 * - Master Garruk Stonehelm: Fenrir (gruff, soot-crazed dwarven veteran)
 * - Grandmaster Rowan Vance: Charon (deep, commanding sovereign aura)
 */
class GuildVoicePlayer(
    context: Context,
    private val engine: CharacterVoiceEngine = CharacterVoiceEngine(context),
    private val ownsEngine: Boolean = false
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _isMuted = MutableStateFlow(runCatching { prefs.getBoolean(KEY_MUTED, false) }.getOrDefault(false))
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    val activeSpeakerId: StateFlow<GuildCharacterId?> = engine.activeSpeakerTag
        .map { tag ->
            if (tag != null && tag.startsWith(TAG_PREFIX)) {
                GuildCharacterId.fromId(tag.removePrefix(TAG_PREFIX))
            } else null
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val isSpeaking: StateFlow<Boolean> = combine(
        engine.isSpeaking,
        engine.activeSpeakerTag
    ) { speaking, tag -> speaking && tag?.startsWith(TAG_PREFIX) == true }
        .stateIn(scope, SharingStarted.Eagerly, false)

    val isSynthesizing: StateFlow<Boolean> = combine(
        engine.isSynthesizing,
        engine.activeSpeakerTag
    ) { loading, tag -> loading && tag?.startsWith(TAG_PREFIX) == true }
        .stateIn(scope, SharingStarted.Eagerly, false)

    val lastError: StateFlow<String?> = engine.lastError

    fun speak(
        speakerId: GuildCharacterId,
        text: String,
        force: Boolean = false
    ) {
        if (text.isBlank()) return
        if (_isMuted.value) {
            if (force) {
                _isMuted.value = false
                prefs.edit().putBoolean(KEY_MUTED, false).apply()
            } else {
                return
            }
        }
        val profile = GuildCastCatalog.profileFor(speakerId)
        val vp = profile.voiceProfile
        engine.speak(
            speakerTag = "$TAG_PREFIX${speakerId.id}",
            spec = NeuralVoiceSpec(
                voiceId = speakerId.id,
                prebuiltVoiceName = vp.prebuiltVoiceName,
                actingDirection = vp.actingDirection
            ),
            rawLine = text,
            force = force
        )
    }

    fun toggleMute(speakerId: GuildCharacterId? = null, replayLine: String? = null) {
        val nextMuted = !_isMuted.value
        _isMuted.value = nextMuted
        prefs.edit().putBoolean(KEY_MUTED, nextMuted).apply()
        if (nextMuted) {
            stop()
        } else if (speakerId != null && !replayLine.isNullOrBlank()) {
            speak(speakerId, replayLine, force = true)
        }
    }

    fun stop() {
        if (engine.activeSpeakerTag.value?.startsWith(TAG_PREFIX) == true) {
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
        private const val TAG_PREFIX = "guild:"
        private const val PREFS_NAME = "guild_cast_voice"
        private const val KEY_MUTED = "muted"
    }
}
