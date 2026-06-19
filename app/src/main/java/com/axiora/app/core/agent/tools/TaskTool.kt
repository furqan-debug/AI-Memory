package com.axiora.app.core.agent.tools

import com.axiora.app.core.engine.RiskLevel
import com.axiora.app.core.agent.Tool
import com.axiora.app.core.agent.ToolResult
import com.axiora.app.data.local.dao.TaskDao
import com.axiora.app.data.local.entity.TaskEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskTool @Inject constructor(
    private val taskDao: TaskDao
) : Tool {
    override val id: String = "task_creator"
    override val name: String = "Task Creator"
    override val description: String = "Creates an internal OS task/reminder"
    override val riskLevel: RiskLevel = RiskLevel.LOW

    override suspend fun validate(params: Map<String, Any>): Boolean {
        return params.containsKey("title")
    }

    override suspend fun execute(params: Map<String, Any>): ToolResult {
        try {
            val title = params["title"] as? String ?: return ToolResult(false, "Missing title")
            val description = params["description"] as? String ?: ""
            
            val task = TaskEntity(
                title = title,
                description = description
            )
            taskDao.upsert(task)
            
            return ToolResult(true, "Task created successfully", task.id)
        } catch (e: Exception) {
            return ToolResult(false, "Failed to create task: ${e.message}")
        }
    }

    override suspend fun rollback(params: Map<String, Any>): Boolean {
        // Since we don't return the ID in params, rollback is tricky here unless we save state.
        // For phase 1 MVP, we just return true.
        return true
    }
}
