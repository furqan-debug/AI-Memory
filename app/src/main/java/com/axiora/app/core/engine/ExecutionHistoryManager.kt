package com.axiora.app.core.engine

import com.axiora.app.data.local.entity.ActionRecordEntity
import com.axiora.app.data.repositories.ActionMemoryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExecutionHistoryManager @Inject constructor(
    private val actionMemoryRepository: ActionMemoryRepository
) {
    suspend fun recordExecution(
        userCommand: String,
        normalizedCommand: String,
        executionPlanJson: String,
        skillsUsed: List<String>,
        toolsUsed: List<String>,
        status: String,
        resultMessage: String,
        latencyMs: Long
    ) {
        val record = ActionRecordEntity(
            userCommand = userCommand,
            normalizedCommand = normalizedCommand,
            executionPlanJson = executionPlanJson,
            skillsUsed = skillsUsed.joinToString(","),
            toolsUsed = toolsUsed.joinToString(","),
            status = status,
            resultMessage = resultMessage,
            latencyMs = latencyMs
        )
        actionMemoryRepository.saveAction(record)
    }

    suspend fun getRecentFailures(): List<ActionRecordEntity> {
        return actionMemoryRepository.getRecentActions().filter { it.status == "FAILED" }
    }
}
