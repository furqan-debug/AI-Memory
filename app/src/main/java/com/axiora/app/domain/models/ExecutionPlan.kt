package com.axiora.app.domain.models

import com.axiora.app.core.engine.RiskLevel

data class ExecutionPlan(
    val id: String = java.util.UUID.randomUUID().toString(),
    val intent: String,
    val steps: List<ExecutionStep>,
    val confirmationRequired: Boolean = false,
    val riskLevel: RiskLevel = RiskLevel.LOW
)

data class ExecutionStep(
    val skillId: String,
    val params: Map<String, Any>
)
