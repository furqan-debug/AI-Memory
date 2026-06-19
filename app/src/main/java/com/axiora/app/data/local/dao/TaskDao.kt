package com.axiora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.axiora.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TaskEntity)

    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY dueDate ASC")
    suspend fun getOpenTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE isCompleted = 1 AND creationTimestamp >= :since ORDER BY creationTimestamp DESC")
    suspend fun getCompletedTasksSince(since: Long): List<TaskEntity>
}
