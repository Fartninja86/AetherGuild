package com.example.ui.frontier

import com.example.audio.AmbientMusicPlayer
import com.example.audio.EventMusicGenre
import com.example.audio.SoundEffectKind
import com.example.audio.SoundEffectsPlayer
import com.example.model.survival.SectorScar
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Unified Frontier Audio & Juice event bus (Phase 2.3).
 * Routes hitstop, camera micro-shake, AP-spend flashes, directional rift cues,
 * and SoundEffectsPlayer / AmbientMusicPlayer / EventSoundtrackCatalog cues
 * through one lightweight bus.
 */
sealed interface FrontierJuiceEvent {
    val sfxKind: SoundEffectKind?
    val hitstopMs: Long
    val shakeStrength: Float
    val apFlashHex: Long?

    data class CombatHit(
        val isFinisherOrBreak: Boolean,
        val intensity: Float
    ) : FrontierJuiceEvent {
        override val sfxKind = if (isFinisherOrBreak) SoundEffectKind.FINISHER else SoundEffectKind.HIT
        override val hitstopMs = if (isFinisherOrBreak) 75L else 30L
        override val shakeStrength = intensity.coerceIn(2f, 14f)
        override val apFlashHex = if (isFinisherOrBreak) 0xFF5CE08B else null
    }

    data class TimedParryRefund(val refundedAp: Int) : FrontierJuiceEvent {
        override val sfxKind = SoundEffectKind.SKILL
        override val hitstopMs = 85L
        override val shakeStrength = 9f
        override val apFlashHex = 0xFF4CE0D2
    }

    data class ApSpent(val amount: Int, val triggeredFailSafe: Boolean) : FrontierJuiceEvent {
        override val sfxKind = if (triggeredFailSafe) SoundEffectKind.DEFEAT else SoundEffectKind.DASH
        override val hitstopMs = if (triggeredFailSafe) 55L else 0L
        override val shakeStrength = if (triggeredFailSafe) 6f else 2f
        override val apFlashHex = if (triggeredFailSafe) 0xFFF26B5B else 0xFFE6B84D
    }

    data class HearthOrRationRecovery(val restoredAp: Int) : FrontierJuiceEvent {
        override val sfxKind = SoundEffectKind.ELIXIR
        override val hitstopMs = 0L
        override val shakeStrength = 0f
        override val apFlashHex = 0xFF5CE08B
    }

    data class EraOrEventShift(val title: String, val scar: SectorScar?) : FrontierJuiceEvent {
        override val sfxKind = if (scar == SectorScar.RIFT_VEINS || scar == SectorScar.SIEGED) {
            SoundEffectKind.DRAMATIC_BOOM
        } else {
            SoundEffectKind.CINEMATIC_CHIME
        }
        override val hitstopMs = 45L
        override val shakeStrength = if (scar == SectorScar.SIEGED) 8f else 4f
        override val apFlashHex = scar?.tintHex ?: 0xFFB388FF
    }

    data object DefeatDrop : FrontierJuiceEvent {
        override val sfxKind = SoundEffectKind.DEFEAT
        override val hitstopMs = 95L
        override val shakeStrength = 12f
        override val apFlashHex = 0xFFF26B5B
    }

    data object VictoryClear : FrontierJuiceEvent {
        override val sfxKind = SoundEffectKind.REWARD
        override val hitstopMs = 60L
        override val shakeStrength = 5f
        override val apFlashHex = 0xFFE6B84D
    }
}

data class FrontierJuiceSnapshot(
    val lastEvent: FrontierJuiceEvent? = null,
    val eventCount: Int = 0,
    val activeHitstopMs: Long = 0L,
    val activeShake: Float = 0f,
    val activeApFlashHex: Long? = null,
    val activeMusicGenre: EventMusicGenre = EventMusicGenre.ACOUSTIC_FOLK,
    val lastSfxDispatched: SoundEffectKind? = null
)

class FrontierJuiceBus(
    private val sfxPlayer: SoundEffectsPlayer? = null,
    private val musicPlayer: AmbientMusicPlayer? = null,
    private val masterMutedProvider: () -> Boolean = { false },
    private val animationsEnabledProvider: () -> Boolean = { true }
) {
    private val _events = MutableSharedFlow<FrontierJuiceEvent>(extraBufferCapacity = 24)
    val events: SharedFlow<FrontierJuiceEvent> = _events.asSharedFlow()

    private val _state = MutableStateFlow(FrontierJuiceSnapshot())
    val state: StateFlow<FrontierJuiceSnapshot> = _state.asStateFlow()

    fun emit(event: FrontierJuiceEvent) {
        val animOk = animationsEnabledProvider()
        val effectiveHitstop = if (animOk) event.hitstopMs else 0L
        val effectiveShake = if (animOk) event.shakeStrength else 0f
        event.sfxKind?.let { kind ->
            sfxPlayer?.play(kind, masterMutedProvider())
        }
        _state.value = _state.value.copy(
            lastEvent = event,
            eventCount = _state.value.eventCount + 1,
            activeHitstopMs = effectiveHitstop,
            activeShake = effectiveShake,
            activeApFlashHex = event.apFlashHex,
            lastSfxDispatched = event.sfxKind ?: _state.value.lastSfxDispatched
        )
        _events.tryEmit(event)
    }

    fun syncGenreForContext(inCombat: Boolean, scar: SectorScar) {
        val genre = when {
            inCombat -> EventMusicGenre.BATTLE_ROCK
            scar == SectorScar.RIFT_VEINS -> EventMusicGenre.DUNGEON_SYNTH
            scar == SectorScar.FLOODED || scar == SectorScar.ASHFALL -> EventMusicGenre.STORM_STRINGS
            scar == SectorScar.SIEGED -> EventMusicGenre.BATTLE_ROCK
            else -> EventMusicGenre.ACOUSTIC_FOLK
        }
        _state.value = _state.value.copy(activeMusicGenre = genre)
        musicPlayer?.setEventGenre(genre, forceLock = false)
    }

    fun clearFlash() {
        _state.value = _state.value.copy(
            activeHitstopMs = 0L,
            activeShake = 0f,
            activeApFlashHex = null
        )
    }
}
