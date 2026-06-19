package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.MemoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MemoryEntity)

    @Query("SELECT * FROM memories ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Query("SELECT memories.* FROM memories JOIN memories_fts ON memories.id = memories_fts.docid WHERE memories_fts MATCH :query ORDER BY timestamp DESC LIMIT :limit")
    suspend fun searchMemories(query: String, limit: Int): List<MemoryEntity>

    @Query("SELECT * FROM memories WHERE timestamp >= :from ORDER BY timestamp DESC")
    suspend fun getMemoriesSince(from: Long): List<MemoryEntity>

    @Query("SELECT * FROM memories ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMemories(limit: Int): List<MemoryEntity>
}
