package com.memoryos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.memoryos.app.data.local.entity.AudioChunkEntity
import com.memoryos.app.domain.model.ProcessingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioChunkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AudioChunkEntity)

    @Query("SELECT * FROM audio_chunks ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AudioChunkEntity>>

    @Query("SELECT * FROM audio_chunks WHERE id = :id LIMIT 1")
    suspend fun getChunkById(id: String): AudioChunkEntity?

    @Query("SELECT * FROM audio_chunks WHERE status = 'FAILED'")
    suspend fun getFailedChunks(): List<AudioChunkEntity>

    @Query("SELECT * FROM audio_chunks WHERE processed = 1")
    suspend fun getProcessedChunks(): List<AudioChunkEntity>

    @Query("UPDATE audio_chunks SET status = :status, processed = :processed WHERE id = :id")
    suspend fun updateStatus(id: String, status: ProcessingStatus, processed: Boolean)
}
