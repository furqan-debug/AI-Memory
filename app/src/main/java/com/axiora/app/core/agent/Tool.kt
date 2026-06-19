package com.axiora.app.core.agent

import com.axiora.app.core.engine.RiskLevel

data class ToolResult(
    val success: Boolean,
    val message: String,
    val data: Any? = null
)

interface Tool {
    val id: String
    val name: String
    val description: String
    val riskLevel: RiskLevel

    suspend fun validate(params: Map<String, Any>): Boolean
    suspend fun execute(params: Map<String, Any>): ToolResult
    suspend fun rollback(params: Map<String, Any>): Boolean
}
