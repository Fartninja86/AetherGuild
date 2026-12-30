package com.example.data

import com.example.model.AdventureLogEntry
import com.example.model.AetherCreature
import com.example.model.HeroClass
import com.example.model.HeroProfile
import com.example.model.LogCategory
import com.example.model.VillagerMemory
import kotlinx.coroutines.flow.Flow

interface RpgDataSource {
    fun observeHeroProfile(userId: String): Flow<HeroProfile?>
    fun observeVillagers(userId: String): Flow<List<VillagerMemory>>
    fun observeCreatures(userId: String): Flow<List<AetherCreature>>
    fun observeJournal(userId: String): Flow<List<AdventureLogEntry>>

    suspend fun createInitialHero(
        heroName: String,
        heroClass: HeroClass,
        starterCreature: AetherCreature,
        initialUnlockedTokens: List<String> = listOf(heroClass.startNodeId)
    ): Result<Unit>

    suspend fun updateHeroFields(fields: Map<String, Any>): Result<Unit>

    suspend fun upsertVillagerMemory(
        villagerId: String,
        villagerName: String,
        role: String,
        affinity: Long,
        lastChoiceSummary: String,
        memoryNotes: List<String>,
        lastDialogue: String,
        exists: Boolean
    ): Result<Unit>

    suspend fun addCreature(creature: AetherCreature): Result<String>
    suspend fun updateCreature(creatureId: String, fields: Map<String, Any>): Result<Unit>
    suspend fun deleteCreature(creatureId: String): Result<Unit>
    suspend fun addJournalEntry(category: LogCategory, title: String, narration: String): Result<Unit>
    suspend fun deleteHeroSave(): Result<Unit> = Result.success(Unit)
}
