package com.example.data

import android.content.Context
import com.example.model.FinisherAuraStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ActiveBeastErrand(
    val creatureId: String,
    val creatureName: String,
    val errandId: String,
    val startedAtMs: Long,
    val completesAtMs: Long
) {
    fun remainingSec(nowMs: Long = System.currentTimeMillis()): Int =
        ((completesAtMs - nowMs) / 1000L).toInt().coerceAtLeast(0)

    fun isReady(nowMs: Long = System.currentTimeMillis()): Boolean = nowMs >= completesAtMs
}

data class EndgameProgressionState(
    val equippedPerkId: String? = null,
    val equippedAuraId: String = FinisherAuraStyle.HERO_DEFAULT.id,
    val equippedTitle: String? = null,
    val claimedAchievementIds: Set<String> = emptySet(),
    val claimedStoryChapterIds: Set<String> = emptySet(),
    val activeErrands: Map<String, ActiveBeastErrand> = emptyMap(),
    val spireBestFloor: Int = 0,
    val spireCurrentFloor: Int = 0,
    val spireCarryHp: Int = 0,
    val hintsEnabled: Boolean = true,
    val dismissedHintIds: Set<String> = emptySet()
) {
    fun shouldShowHint(hintId: String): Boolean = hintsEnabled && !dismissedHintIds.contains(hintId)
}

/**
 * Per-user persistent progression state stored cleanly in SharedPreferences so
 * errands, Endless Spire runs, perks, titles, and achievements persist immediately
 * across sessions for both Guest Mode and Cloud accounts without altering Firestore schemas.
 */
class EndgamePrefsStore(
    context: Context,
    userId: String
) {
    private val safeId = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    private val prefs = context.applicationContext.getSharedPreferences(
        "aetherguild_endgame_$safeId",
        Context.MODE_PRIVATE
    )

    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<EndgameProgressionState> = _state.asStateFlow()

    private fun loadState(): EndgameProgressionState = runCatching {
        val rawErrands = prefs.getStringSet(KEY_ERRANDS, emptySet()).orEmpty()
        val errands = rawErrands.mapNotNull { encoded ->
            val parts = encoded.split("|")
            if (parts.size >= 5) {
                ActiveBeastErrand(
                    creatureId = parts[0],
                    creatureName = parts[1],
                    errandId = parts[2],
                    startedAtMs = parts[3].toLongOrNull() ?: 0L,
                    completesAtMs = parts[4].toLongOrNull() ?: 0L
                )
            } else null
        }.associateBy { it.creatureId }

        EndgameProgressionState(
            equippedPerkId = prefs.getString(KEY_EQUIPPED_PERK, null),
            equippedAuraId = prefs.getString(KEY_EQUIPPED_AURA, FinisherAuraStyle.HERO_DEFAULT.id)
                ?: FinisherAuraStyle.HERO_DEFAULT.id,
            equippedTitle = prefs.getString(KEY_EQUIPPED_TITLE, null),
            claimedAchievementIds = prefs.getStringSet(KEY_CLAIMED_ACHIEVEMENTS, emptySet()).orEmpty().toSet(),
            claimedStoryChapterIds = prefs.getStringSet(KEY_CLAIMED_STORIES, emptySet()).orEmpty().toSet(),
            activeErrands = errands,
            spireBestFloor = prefs.getInt(KEY_SPIRE_BEST, 0).coerceAtLeast(0),
            spireCurrentFloor = prefs.getInt(KEY_SPIRE_CURRENT_FLOOR, 0).coerceAtLeast(0),
            spireCarryHp = prefs.getInt(KEY_SPIRE_CARRY_HP, 0).coerceAtLeast(0),
            hintsEnabled = prefs.getBoolean(KEY_HINTS_ENABLED, true),
            dismissedHintIds = prefs.getStringSet(KEY_DISMISSED_HINTS, emptySet()).orEmpty().toSet()
        )
    }.getOrElse {
        runCatching { prefs.edit().clear().apply() }
        EndgameProgressionState()
    }

    fun resetForNewGame() {
        runCatching { prefs.edit().clear().apply() }
        _state.value = EndgameProgressionState()
    }

    fun setEquippedPerk(perkId: String?) {
        prefs.edit().putString(KEY_EQUIPPED_PERK, perkId).apply()
        _state.update { it.copy(equippedPerkId = perkId) }
    }

    fun setEquippedAura(auraId: String) {
        prefs.edit().putString(KEY_EQUIPPED_AURA, auraId).apply()
        _state.update { it.copy(equippedAuraId = auraId) }
    }

    fun setEquippedTitle(title: String?) {
        prefs.edit().putString(KEY_EQUIPPED_TITLE, title).apply()
        _state.update { it.copy(equippedTitle = title) }
    }

    fun markAchievementClaimed(achievementId: String, autoEquipTitle: String? = null) {
        val next = _state.value.claimedAchievementIds + achievementId
        val editor = prefs.edit().putStringSet(KEY_CLAIMED_ACHIEVEMENTS, next)
        val nextTitle = if (_state.value.equippedTitle.isNullOrBlank() && !autoEquipTitle.isNullOrBlank()) {
            editor.putString(KEY_EQUIPPED_TITLE, autoEquipTitle)
            autoEquipTitle
        } else {
            _state.value.equippedTitle
        }
        editor.apply()
        _state.update { it.copy(claimedAchievementIds = next, equippedTitle = nextTitle) }
    }

    fun markStoryChapterClaimed(chapterId: String) {
        val next = _state.value.claimedStoryChapterIds + chapterId
        prefs.edit().putStringSet(KEY_CLAIMED_STORIES, next).apply()
        _state.update { it.copy(claimedStoryChapterIds = next) }
    }

    fun startErrand(errand: ActiveBeastErrand) {
        val updated = _state.value.activeErrands + (errand.creatureId to errand)
        persistErrands(updated)
        _state.update { it.copy(activeErrands = updated) }
    }

    fun removeErrand(creatureId: String) {
        val updated = _state.value.activeErrands - creatureId
        persistErrands(updated)
        _state.update { it.copy(activeErrands = updated) }
    }

    private fun persistErrands(map: Map<String, ActiveBeastErrand>) {
        val encoded = map.values.map { err ->
            val safeName = err.creatureName.replace("|", " ")
            "${err.creatureId}|$safeName|${err.errandId}|${err.startedAtMs}|${err.completesAtMs}"
        }.toSet()
        prefs.edit().putStringSet(KEY_ERRANDS, encoded).apply()
    }

    fun updateSpireProgress(
        currentFloor: Int,
        carryHp: Int
    ) {
        val best = maxOf(_state.value.spireBestFloor, currentFloor)
        prefs.edit()
            .putInt(KEY_SPIRE_BEST, best)
            .putInt(KEY_SPIRE_CURRENT_FLOOR, currentFloor)
            .putInt(KEY_SPIRE_CARRY_HP, carryHp.coerceAtLeast(0))
            .apply()
        _state.update {
            it.copy(
                spireBestFloor = best,
                spireCurrentFloor = currentFloor,
                spireCarryHp = carryHp.coerceAtLeast(0)
            )
        }
    }

    fun resetActiveSpireClimb() {
        prefs.edit()
            .putInt(KEY_SPIRE_CURRENT_FLOOR, 0)
            .putInt(KEY_SPIRE_CARRY_HP, 0)
            .apply()
        _state.update { it.copy(spireCurrentFloor = 0, spireCarryHp = 0) }
    }

    fun dismissHint(hintId: String) {
        val next = _state.value.dismissedHintIds + hintId
        prefs.edit().putStringSet(KEY_DISMISSED_HINTS, next).apply()
        _state.update { it.copy(dismissedHintIds = next) }
    }

    fun setHintsEnabled(enabled: Boolean) {
        val editor = prefs.edit().putBoolean(KEY_HINTS_ENABLED, enabled)
        val nextDismissed = if (enabled) {
            editor.remove(KEY_DISMISSED_HINTS)
            emptySet()
        } else {
            _state.value.dismissedHintIds
        }
        editor.apply()
        _state.update { it.copy(hintsEnabled = enabled, dismissedHintIds = nextDismissed) }
    }

    companion object {
        private const val KEY_EQUIPPED_PERK = "equipped_perk"
        private const val KEY_EQUIPPED_AURA = "equipped_aura"
        private const val KEY_EQUIPPED_TITLE = "equipped_title"
        private const val KEY_CLAIMED_ACHIEVEMENTS = "claimed_achievements"
        private const val KEY_CLAIMED_STORIES = "claimed_stories"
        private const val KEY_ERRANDS = "active_errands"
        private const val KEY_SPIRE_BEST = "spire_best_floor"
        private const val KEY_SPIRE_CURRENT_FLOOR = "spire_current_floor"
        private const val KEY_SPIRE_CARRY_HP = "spire_carry_hp"
        private const val KEY_HINTS_ENABLED = "hints_enabled"
        private const val KEY_DISMISSED_HINTS = "dismissed_hints"
    }
}
