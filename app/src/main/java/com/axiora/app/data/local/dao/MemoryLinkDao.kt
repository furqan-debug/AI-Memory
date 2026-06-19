package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.MemoryLinkEntity

@Dao
interface MemoryLinkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: MemoryLinkEntity)

    @Query("SELECT * FROM memory_links WHERE memoryId = :memoryId")
    suspend fun getLinksForMemory(memoryId: String): List<MemoryLinkEntity>

    @Query("SELECT * FROM memory_links WHERE linkedEntityId = :entityId")
    suspend fun getMemoriesForEntity(entityId: String): List<MemoryLinkEntity>
}
