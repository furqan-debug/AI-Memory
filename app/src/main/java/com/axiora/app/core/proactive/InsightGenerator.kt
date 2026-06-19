package com.axiora.app.core.proactive

import com.axiora.app.data.local.dao.CommitmentDao
import com.axiora.app.core.engine.ExecutionHistoryManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InsightGenerator @Inject constructor(
    private val commitmentDao: CommitmentDao,
    private val historyManager: ExecutionHistoryManager
) {

    suspend fun generatePendingCommitmentInsights(): List<String> {
        val insights = mutableListOf<String>()
        val pending = commitmentDao.getAll().filter { !it.isFulfilled }
        
        for (commitment in pending) {
            insights.add("You have a pending commitment: ${commitment.description}")
        }
        return insights
    }
}

@Singleton
class SuggestionEngine @Inject constructor(
    private val insightGenerator: InsightGenerator
) {
    suspend fun generateProactiveSuggestions(): List<String> {
        return insightGenerator.generatePendingCommitmentInsights()
    }
}
