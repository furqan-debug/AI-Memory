package com.axiora.app.data.repositories

import com.axiora.app.data.local.dao.ActionRecordDao
import com.axiora.app.data.local.entity.ActionRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActionMemoryRepository @Inject constructor(
    private val actionRecordDao: ActionRecordDao
) {
    suspend fun saveAction(record: ActionRecordEntity) = withContext(Dispatchers.IO) {
        actionRecordDao.insert(record)
    }

    suspend fun getRecentActions(): List<ActionRecordEntity> = withContext(Dispatchers.IO) {
        actionRecordDao.getAll()
    }

    suspend fun findRelatedActions(query: String): List<ActionRecordEntity> = withContext(Dispatchers.IO) {
        actionRecordDao.searchByCommand(query)
    }
}
