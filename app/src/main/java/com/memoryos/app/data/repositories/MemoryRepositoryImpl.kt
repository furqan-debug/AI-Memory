package com.memoryos.app.data.repositories

import com.memoryos.app.data.local.dao.MemoryDao
import com.memoryos.app.data.local.entity.MemoryEntity
import com.memoryos.app.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val memoryDao: MemoryDao
) : MemoryRepository {
    override fun observeMemories(): Flow<List<MemoryEntity>> = memoryDao.observeAll()

    override suspend fun saveMemory(memory: MemoryEntity) {
        memoryDao.upsert(memory)
    }

    override suspend fun getMemoriesSince(from: Long): List<MemoryEntity> = memoryDao.getMemoriesSince(from)
}
