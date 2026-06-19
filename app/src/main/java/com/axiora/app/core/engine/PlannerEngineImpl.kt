package com.axiora.app.core.engine

import com.axiora.app.core.engine.RiskLevel
import com.axiora.app.domain.models.ContextSnapshot
import com.axiora.app.domain.models.ExecutionGraph
import com.axiora.app.domain.models.GraphNode
import com.axiora.app.domain.models.IntentResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlannerEngineImpl @Inject constructor() : PlannerEngine {

    override suspend fun createPlan(intent: IntentResult, context: ContextSnapshot, rawText: String): ExecutionGraph {
        
        val nodes = mutableListOf<GraphNode>()
        var riskLevel = RiskLevel.LOW
        var requiresClarification = false
        var clarificationMessage: String? = null

        // Pass extracted entities as params
        val params = intent.entities.toMutableMap<String, Any>()

        when (intent.intent) {
            "CALL_CONTACT" -> {
                if (!params.containsKey("person")) {
                    requiresClarification = true
                    clarificationMessage = "Who would you like to call?"
                } else {
                    nodes.add(GraphNode(nodeId = "call_1", skillId = "call_contact_skill", params = params))
                    riskLevel = RiskLevel.MEDIUM
                }
            }
            "SEND_MESSAGE" -> {
                if (!params.containsKey("person")) {
                    requiresClarification = true
                    clarificationMessage = "Who do you want to send the message to?"
                } else {
                    nodes.add(GraphNode(nodeId = "msg_1", skillId = "send_message_skill", params = params))
                    riskLevel = RiskLevel.HIGH
                }
            }
            "SCHEDULE_MEETING" -> {
                if (!params.containsKey("person") && !params.containsKey("time")) {
                    requiresClarification = true
                    clarificationMessage = "I need more information: participants, date, and duration."
                } else {
                    nodes.add(GraphNode(nodeId = "meet_1", skillId = "schedule_meeting_skill", params = params))
                    riskLevel = RiskLevel.MEDIUM
                }
            }
            "CREATE_TASK" -> {
                if (!params.containsKey("person")) {
                    if (rawText.contains("remind me", ignoreCase = true) || rawText.contains("for me", ignoreCase = true)) {
                        params["person"] = "me"
                        nodes.add(GraphNode(nodeId = "task_1", skillId = "create_task_skill", params = params))
                        riskLevel = RiskLevel.LOW
                    } else {
                        requiresClarification = true
                        clarificationMessage = "Who is this task for?"
                    }
                } else {
                    nodes.add(GraphNode(nodeId = "task_1", skillId = "create_task_skill", params = params))
                    riskLevel = RiskLevel.LOW
                }
            }
            "CREATE_REMINDER" -> {
                nodes.add(GraphNode(nodeId = "remind_1", skillId = "create_reminder_skill", params = params))
                riskLevel = RiskLevel.LOW
            }
            "CANCEL_TASK" -> {
                nodes.add(GraphNode(nodeId = "cancel_1", skillId = "conversational_memory_skill", params = params)) // Use conversational memory as fallback dummy skill for now until cancel task is made
                riskLevel = RiskLevel.LOW
            }
            else -> {
                nodes.add(GraphNode(nodeId = "conv_1", skillId = "conversational_memory_skill", params = mapOf("text" to rawText)))
            }
        }

        return ExecutionGraph(
            intent = intent.intent,
            nodes = nodes,
            riskLevel = riskLevel,
            requiresClarification = requiresClarification,
            clarificationMessage = clarificationMessage
        )
    }
}
