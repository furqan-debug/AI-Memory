package com.axiora.app.core.engine

import com.axiora.app.core.skills.SkillExecutor
import javax.inject.Inject
import javax.inject.Singleton

import com.axiora.app.domain.models.PipelineTrace

@Singleton
class AxioraOrchestrator @Inject constructor(
    private val contextEngine: ContextEngine,
    private val languageEngine: LanguageEngine,
    private val intentEngine: IntentEngine,
    private val plannerEngine: PlannerEngine,
    private val executionPolicyEngine: ExecutionPolicyEngine,
    private val taskGraphPlanner: TaskGraphPlanner,
    private val historyManager: ExecutionHistoryManager,
    private val transcriptNormalizer: TranscriptNormalizer
) {

    suspend fun processCommand(rawText: String): PipelineTrace {
        val totalStartTime = System.currentTimeMillis()
        
        // 0. Transcript Normalization (STT Correction)
        val normalizedRawText = transcriptNormalizer.normalize(rawText)
        val trace = PipelineTrace(rawInput = normalizedRawText)

        // 1. Language Normalization
        val langStart = System.currentTimeMillis()
        val canonicalCommand = languageEngine.parseCommand(normalizedRawText)
        trace.languageEngineTime = System.currentTimeMillis() - langStart
        trace.canonicalCommand = canonicalCommand

        // 2. Context Snapshot
        val currentContext = contextEngine.getCurrentContext()

        // 2.5 Advanced Pronoun Resolution (Contextual)
        var resolvedText = canonicalCommand.normalizedText
        val activeEntities = currentContext.activeEntities

        // Replace PERSON pronouns
        val personRegex = Regex("""\b(?:him|her|them|usko|usay|isay)\b""", RegexOption.IGNORE_CASE)
        if (personRegex.containsMatchIn(resolvedText)) {
            val bestPerson = activeEntities.filter { it.type == com.axiora.app.domain.models.EntityType.PERSON }
                .maxByOrNull { it.decayScore * it.confidence }
            if (bestPerson != null) {
                resolvedText = resolvedText.replace(personRegex, bestPerson.value)
            }
        }

        // Replace DOCUMENT pronouns
        val docRegex = Regex("""\b(?:this document|the proposal)\b""", RegexOption.IGNORE_CASE)
        if (docRegex.containsMatchIn(resolvedText)) {
            val bestDoc = activeEntities.filter { it.type == com.axiora.app.domain.models.EntityType.DOCUMENT }
                .maxByOrNull { it.decayScore * it.confidence }
            if (bestDoc != null) {
                resolvedText = resolvedText.replace(docRegex, bestDoc.value)
            }
        }

        // Replace MEETING pronouns
        val meetingRegex = Regex("""\b(?:that meeting|the sync)\b""", RegexOption.IGNORE_CASE)
        if (meetingRegex.containsMatchIn(resolvedText)) {
            val bestMeeting = activeEntities.filter { it.type == com.axiora.app.domain.models.EntityType.MEETING }
                .maxByOrNull { it.decayScore * it.confidence }
            if (bestMeeting != null) {
                resolvedText = resolvedText.replace(meetingRegex, bestMeeting.value)
            }
        }

        // Replace TASK pronouns
        val taskRegex = Regex("""\b(?:it|that task|this task|that)\b""", RegexOption.IGNORE_CASE)
        if (taskRegex.containsMatchIn(resolvedText)) {
            val bestTask = activeEntities.filter { it.type == com.axiora.app.domain.models.EntityType.TASK }
                .maxByOrNull { it.decayScore * it.confidence }
            if (bestTask != null) {
                resolvedText = resolvedText.replace(taskRegex, bestTask.value)
            }
        }

        trace.canonicalCommand = trace.canonicalCommand?.copy(normalizedText = resolvedText)
        val resolvedCommand = trace.canonicalCommand ?: canonicalCommand

        // 3. Intent Recognition
        val intentStart = System.currentTimeMillis()
        val intentResult = intentEngine.detectIntent(resolvedCommand)
        trace.intentEngineTime = System.currentTimeMillis() - intentStart
        trace.intentResult = intentResult

        // 3.5 Strict Confidence Threshold Check
        if (intentResult.confidence < 0.70f) {
            trace.isSuccess = false
            trace.requiresClarification = true
            trace.failureReason = "Confidence too low (${intentResult.confidence}). Requires Clarification."
            trace.totalTime = System.currentTimeMillis() - totalStartTime
            return trace
        }

        // 4. Planning (Select Skills)
        val planStart = System.currentTimeMillis()
        val plan = plannerEngine.createPlan(intentResult, currentContext, normalizedRawText)
        trace.plannerTime = System.currentTimeMillis() - planStart
        trace.executionGraph = plan

        // Clarification Check
        if (plan.requiresClarification) {
            trace.isSuccess = false
            trace.requiresClarification = true
            trace.failureReason = "Requires Clarification: ${plan.clarificationMessage}"
            trace.totalTime = System.currentTimeMillis() - totalStartTime
            // In a real app we'd trigger TTS to ask the clarificationMessage
            return trace
        }

        // 5. Policy Check
        val policy = executionPolicyEngine.determinePolicy(plan.riskLevel, normalizedRawText)
        val approved = executionPolicyEngine.enforcePolicy(policy, intentResult.intent)
        
        if (!approved) {
            trace.isSuccess = false
            trace.failureReason = "Rejected by Policy: $policy"
            trace.totalTime = System.currentTimeMillis() - totalStartTime
            return trace
        }

        // 6. Execution via Graph Planner
        val execStart = System.currentTimeMillis()
        val results = taskGraphPlanner.executeGraph(plan)
        trace.executionTime = System.currentTimeMillis() - execStart
        trace.skillResults = results

        // 6.5 Update Active Context Entities
        intentResult.entities["person"]?.let {
            contextEngine.addActiveEntity(
                com.axiora.app.domain.models.ContextEntity(value = it, type = com.axiora.app.domain.models.EntityType.PERSON)
            )
        }
        intentResult.entities["task"]?.let {
            contextEngine.addActiveEntity(
                com.axiora.app.domain.models.ContextEntity(value = it, type = com.axiora.app.domain.models.EntityType.TASK)
            )
        }
        intentResult.entities["meeting"]?.let {
            contextEngine.addActiveEntity(
                com.axiora.app.domain.models.ContextEntity(value = it, type = com.axiora.app.domain.models.EntityType.MEETING)
            )
        }

        // 7. Memory & History Recording
        val isSuccess = results.isNotEmpty() && results.all { it.success }
        trace.isSuccess = isSuccess
        trace.totalTime = System.currentTimeMillis() - totalStartTime

        val status = if (isSuccess) "SUCCESS" else "FAILED"
        val message = results.joinToString(" | ") { it.message }

        historyManager.recordExecution(
            userCommand = rawText,
            normalizedCommand = canonicalCommand.normalizedText,
            executionPlanJson = "{}", // Serialize plan in a real implementation
            skillsUsed = plan.nodes.map { it.skillId },
            toolsUsed = emptyList(), // Populate from tools
            status = status,
            resultMessage = message,
            latencyMs = trace.totalTime
        )

        return trace
    }
}
