package com.axiora.app.core.engine

import com.axiora.app.core.ai.extraction.ExtractedEntity
import com.axiora.app.domain.models.ContextSnapshot
import com.axiora.app.domain.models.ExecutionGraph
import com.axiora.app.domain.models.IntentResult

interface CognitiveEngine {
    suspend fun understandIntent(text: String): IntentResult
    suspend fun extractEntities(text: String): List<ExtractedEntity>
    suspend fun generateExecutionPlan(intent: IntentResult, context: ContextSnapshot): ExecutionGraph
}
