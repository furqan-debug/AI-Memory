package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.MeetingEntity

@Dao
interface MeetingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MeetingEntity)

    @Query("SELECT * FROM meetings ORDER BY dateTimestamp DESC")
    suspend fun getAll(): List<MeetingEntity>
}
