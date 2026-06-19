package com.axiora.app.core.agent.tools

import com.axiora.app.core.engine.RiskLevel
import com.axiora.app.core.agent.Tool
import com.axiora.app.core.agent.ToolResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessagingTool @Inject constructor() : Tool {
    override val id: String = "messaging_tool"
    override val name: String = "Message Sender"
    override val description: String = "Sends an SMS or WhatsApp message to a contact"
    override val riskLevel: RiskLevel = RiskLevel.HIGH

    override suspend fun validate(params: Map<String, Any>): Boolean {
        return params.containsKey("recipient") && params.containsKey("message")
    }

    override suspend fun execute(params: Map<String, Any>): ToolResult {
        val recipient = params["recipient"] as String
        val message = params["message"] as String
        // TODO: Implement actual SMS/Intent dispatch
        return ToolResult(true, "Message sent to $recipient")
    }

    override suspend fun rollback(params: Map<String, Any>): Boolean {
        // Cannot rollback a sent message
        return false
    }
}
