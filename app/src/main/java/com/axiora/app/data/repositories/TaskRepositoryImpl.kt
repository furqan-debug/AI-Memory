package com.axiora.app.data.repositories

import com.axiora.app.data.local.dao.TaskDao
import com.axiora.app.data.local.entity.TaskEntity
import com.axiora.app.domain.repository.TaskRepository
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
