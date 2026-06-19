package com.memoryos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.memoryos.app.data.local.entity.ConversationSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ConversationSessionEntity)

    @Query("SELECT * FROM conversation_sessions ORDER BY startTime DESC")
    fun observeAll(): Flow<List<ConversationSessionEntity>>
}
