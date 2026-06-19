package com.memoryos.app.domain.repository

import com.memoryos.app.data.local.entity.MemoryEntity
import kotlinx.coroutines.flow.Flow

interface MemoryRepository {
    fun observeMemories(): Flow<List<MemoryEntity>>
    suspend fun saveMemory(memory: MemoryEntity)
    suspend fun getMemoriesSince(from: Long): List<MemoryEntity>
}
