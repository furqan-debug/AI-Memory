package com.axiora.app.domain.models

import com.axiora.app.core.skills.SkillResult

data class PipelineTrace(
    val commandId: String = java.util.UUID.randomUUID().toString(),
    val rawInput: String,
    
    // Outputs
    var canonicalCommand: CanonicalCommand? = null,
    var intentResult: IntentResult? = null,
    var executionGraph: ExecutionGraph? = null,
    var skillResults: List<SkillResult> = emptyList(),
    var isSuccess: Boolean = false,
    var requiresClarification: Boolean = false,
    var failureReason: String? = null,
    
    // Evaluation metadata (used by Benchmark Runner)
    var expectedIntent: String? = null,
    
    // Timings (ms)
    var languageEngineTime: Long = 0,
    var intentEngineTime: Long = 0,
    var plannerTime: Long = 0,
    var executionTime: Long = 0,
    var totalTime: Long = 0
)
