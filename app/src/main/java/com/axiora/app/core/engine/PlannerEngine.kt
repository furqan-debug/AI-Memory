package com.axiora.app.core.engine

import com.axiora.app.domain.models.ContextSnapshot
import com.axiora.app.domain.models.ExecutionGraph
import com.axiora.app.domain.models.IntentResult

interface PlannerEngine {
    suspend fun createPlan(intent: IntentResult, context: ContextSnapshot, rawText: String): ExecutionGraph
}
