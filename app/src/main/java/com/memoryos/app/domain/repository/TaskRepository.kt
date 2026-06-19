package com.memoryos.app.domain.repository

import com.memoryos.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<TaskEntity>>
    suspend fun saveTask(task: TaskEntity)
}
