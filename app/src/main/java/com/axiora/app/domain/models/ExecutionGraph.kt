package com.axiora.app.domain.models

import com.axiora.app.core.engine.RiskLevel

data class ExecutionGraph(
    val id: String = java.util.UUID.randomUUID().toString(),
    val intent: String,
    val nodes: List<GraphNode>,
    val riskLevel: RiskLevel = RiskLevel.LOW,
    val requiresClarification: Boolean = false,
    val clarificationMessage: String? = null
)

data class GraphNode(
    val nodeId: String,
    val skillId: String,
    val params: Map<String, Any>,
    val dependsOn: List<String> = emptyList() // List of nodeIds that must complete before this node
)
