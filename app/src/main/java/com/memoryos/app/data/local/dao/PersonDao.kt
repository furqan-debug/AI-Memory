package com.memoryos.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.memoryos.app.data.local.entity.PersonEntity

@Dao
interface PersonDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PersonEntity)

    @Query("SELECT * FROM people ORDER BY name ASC")
    suspend fun getAll(): List<PersonEntity>
}
