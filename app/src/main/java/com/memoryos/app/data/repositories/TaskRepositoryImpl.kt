package com.memoryos.app.data.repositories

import com.memoryos.app.data.local.dao.TaskDao
import com.memoryos.app.data.local.entity.TaskEntity
import com.memoryos.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {
    override fun observeTasks(): Flow<List<TaskEntity>> = taskDao.observeAll()

    override suspend fun saveTask(task: TaskEntity) {
        taskDao.upsert(task)
    }
}
