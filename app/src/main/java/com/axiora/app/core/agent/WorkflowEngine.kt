package com.axiora.app.core.agent

import com.axiora.app.core.engine.RiskLevel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkflowEngine @Inject constructor(
    private val permissionManager: PermissionManager
) {

    suspend fun executePlan(plan: List<ToolExecutionPlan>): WorkflowResult {
        val results = mutableListOf<ToolResult>()
        
        for (step in plan) {
            val tool = step.tool
            val params = step.params
            
            val isValid = tool.validate(params)
            if (!isValid) {
                return WorkflowResult(false, "Validation failed for tool ${tool.id}")
            }
            
            // Wait for permission if high risk
            if (tool.riskLevel == RiskLevel.HIGH) {
                val approved = permissionManager.requestPermission(tool, params)
                if (!approved) {
                    return WorkflowResult(false, "Permission denied for tool ${tool.id}")
                }
            }

            val result = tool.execute(params)
            results.add(result)
            
            if (!result.success) {
                // Perform rollback on previous tools
                // (Omitted detailed rollback logic for MVP)
                return WorkflowResult(false, "Tool ${tool.id} failed: ${result.message}")
            }
        }
        
        return WorkflowResult(true, "All tools executed successfully", results)
    }
}

data class WorkflowResult(
    val success: Boolean,
    val message: String,
    val toolResults: List<ToolResult> = emptyList()
)
