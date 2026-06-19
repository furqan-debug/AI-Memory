package com.memoryos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.memoryos.app.data.local.entity.DailyRecapEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecapDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyRecapEntity)

    @Query("SELECT * FROM daily_recaps ORDER BY dateEpochDay DESC")
    fun observeAll(): Flow<List<DailyRecapEntity>>

    @Query("SELECT * FROM daily_recaps WHERE dateEpochDay >= :sinceEpochDay ORDER BY dateEpochDay DESC")
    suspend fun getRecapsSince(sinceEpochDay: Long): List<DailyRecapEntity>
}
