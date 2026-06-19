package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.ActionRecordEntity

@Dao
interface ActionRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ActionRecordEntity)

    @Query("SELECT * FROM action_records ORDER BY timestamp DESC")
    suspend fun getAll(): List<ActionRecordEntity>

    @Query("SELECT * FROM action_records WHERE normalizedCommand LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    suspend fun searchByCommand(query: String): List<ActionRecordEntity>
}
