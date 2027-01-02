package com.example.data

import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.LogCategory
import com.example.model.VillagerMemory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Non-fatal cloud synchronization status for local-first Frontier runs.
 * Gameplay, saves, combat, and progression always succeed locally even when
 * auth, App Check, or Firestore enters [Degraded].
 */
sealed interface SyncStatus {
    data object LocalOnly : SyncStatus
    data object Syncing : SyncStatus
    data class Synced(val lastSyncedAtMs: Long) : SyncStatus
    data class Degraded(
        val reason: String,
        val operation: String,
        val path: String? = null
    ) : SyncStatus {
        val bannerText: String
            get() = "Cloud sync paused ($operation): $reason — local save active."
    }
}

/**
 * Optional, non-blocking cloud snapshot sink. Never called on the critical gameplay path.
 */
fun interface CloudSnapshotPusher {
    suspend fun pushSnapshot(snapshot: HeroProfile): Result<Unit>
}

/**
 * Phase 1.1 Local-First Run Spine:
 * - [localSource] (`LocalGuestRpgRepository`) is ALWAYS the single source of truth during a run.
 * - Optional [cloudPusher] runs asynchronously in the background and never blocks or fails gameplay.
 * - Missing/invalid auth tokens or App Check failures cleanly map to [SyncStatus.Degraded].
 */
class FrontierSyncBridge(
    val localSource: RpgDataSource,
    private val cloudPusher: CloudSnapshotPusher? = null,
    private val authTokenProvider: () -> String? = { null },
    private val appCheckHealthProvider: () -> AppCheckHealth = { lastAppCheckHealth },
    private val backgroundScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) : RpgDataSource {

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.LocalOnly)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    override fun observeHeroProfile(userId: String): Flow<HeroProfile?> =
        localSource.observeHeroProfile(userId)

    override fun observeVillagers(userId: String): Flow<List<VillagerMemory>> =
        localSource.observeVillagers(userId)

    override fun observeCreatures(userId: String): Flow<List<AetherCreature>> =
        localSource.observeCreatures(userId)

    override fun observeJournal(userId: String): Flow<List<AdventureLogEntry>> =
        localSource.observeJournal(userId)

    override suspend fun createInitialHero(
        heroName: String,
        heroClass: HeroClass,
        starterCreature: AetherCreature,
        initialUnlockedTokens: List<String>
    ): Result<Unit> = localSource.createInitialHero(
        heroName = heroName,
        heroClass = heroClass,
        starterCreature = starterCreature,
        initialUnlockedTokens = initialUnlockedTokens
    )

    override suspend fun updateHeroFields(fields: Map<String, Any>): Result<Unit> =
        localSource.updateHeroFields(fields)

    override suspend fun upsertVillagerMemory(
        villagerId: String,
        villagerName: String,
        role: String,
        affinity: Long,
        lastChoiceSummary: String,
        memoryNotes: List<String>,
        lastDialogue: String,
        exists: Boolean
    ): Result<Unit> = localSource.upsertVillagerMemory(
        villagerId, villagerName, role, affinity, lastChoiceSummary, memoryNotes, lastDialogue, exists
    )

    override suspend fun addCreature(creature: AetherCreature): Result<String> =
        localSource.addCreature(creature)

    override suspend fun updateCreature(creatureId: String, fields: Map<String, Any>): Result<Unit> =
        localSource.updateCreature(creatureId, fields)

    override suspend fun deleteCreature(creatureId: String): Result<Unit> =
        localSource.deleteCreature(creatureId)

    override suspend fun addJournalEntry(
        category: LogCategory,
        title: String,
        narration: String
    ): Result<Unit> = localSource.addJournalEntry(category, title, narration)

    override suspend fun deleteHeroSave(): Result<Unit> = localSource.deleteHeroSave()

    /**
     * Attempts an optional background snapshot push. Returns immediately and never throws.
     * Local state is already committed before this method is invoked.
     */
    fun scheduleBackgroundSnapshotPush(hero: HeroProfile) {
        val pusher = cloudPusher ?: run {
            _syncStatus.value = SyncStatus.LocalOnly
            return
        }
        val appCheckHealth = appCheckHealthProvider()
        if (appCheckHealth == AppCheckHealth.DEGRADED) {
            _syncStatus.value = SyncStatus.Degraded(
                reason = lastAppCheckMessage ?: "App Check degraded",
                operation = OperationType.WRITE.value,
                path = "users/${hero.userId}"
            )
            return
        }
        val token = runCatching { authTokenProvider() }.getOrNull()
        if (token.isNullOrBlank()) {
            _syncStatus.value = SyncStatus.Degraded(
                reason = "Missing or invalid auth token",
                operation = OperationType.WRITE.value,
                path = "users/${hero.userId}"
            )
            return
        }
        _syncStatus.value = SyncStatus.Syncing
        backgroundScope.launch {
            runCatching {
                pusher.pushSnapshot(hero)
            }.onSuccess { result ->
                result.onSuccess {
                    _syncStatus.value = SyncStatus.Synced(clockMs())
                }.onFailure { err ->
                    _syncStatus.value = toDegradedSyncStatus(
                        exception = err,
                        operationType = OperationType.WRITE,
                        path = "users/${hero.userId}"
                    )
                }
            }.onFailure { err ->
                _syncStatus.value = toDegradedSyncStatus(
                    exception = err,
                    operationType = OperationType.WRITE,
                    path = "users/${hero.userId}"
                )
            }
        }
    }

    /**
     * Synchronous check helper used by tests and diagnostics to report degraded auth cleanly.
     */
    fun evaluateCloudReadiness(userId: String = "guest_local"): SyncStatus {
        if (cloudPusher == null) return SyncStatus.LocalOnly.also { _syncStatus.value = it }
        if (appCheckHealthProvider() == AppCheckHealth.DEGRADED) {
            return SyncStatus.Degraded(
                reason = lastAppCheckMessage ?: "App Check degraded",
                operation = OperationType.GET.value,
                path = "users/$userId"
            ).also { _syncStatus.value = it }
        }
        val token = runCatching { authTokenProvider() }.getOrNull()
        if (token.isNullOrBlank()) {
            return SyncStatus.Degraded(
                reason = "Missing or invalid auth token",
                operation = OperationType.GET.value,
                path = "users/$userId"
            ).also { _syncStatus.value = it }
        }
        return _syncStatus.value.takeIf { it is SyncStatus.Synced }
            ?: SyncStatus.LocalOnly.also { _syncStatus.value = it }
    }

    fun markDegraded(reason: String, operation: OperationType = OperationType.WRITE, path: String? = null) {
        _syncStatus.value = SyncStatus.Degraded(
            reason = reason.take(140),
            operation = operation.value,
            path = path
        )
    }

    fun dismissDegradedToLocal() {
        if (_syncStatus.value is SyncStatus.Degraded) {
            _syncStatus.value = SyncStatus.LocalOnly
        }
    }
}
