package com.axiora.app.core.skills

import com.axiora.app.core.connectors.AndroidConnector
import com.axiora.app.core.connectors.WhatsAppConnector
import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SendMessageSkill @Inject constructor(
    private val androidConnector: AndroidConnector,
    private val whatsAppConnector: WhatsAppConnector
) : Skill {
    override val id: String = "send_message_skill"
    override val name: String = "Send Message"
    override val description: String = "Sends an SMS or WhatsApp message"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        val phoneNumber = node.params["phoneNumber"] as? String
        val message = node.params["message"] as? String
        val preferredChannel = node.params["channel"] as? String ?: "sms"

        val person = node.params["person"] as? String
        var resolvedPhone = phoneNumber
        if (resolvedPhone.isNullOrEmpty() && !person.isNullOrEmpty()) {
            resolvedPhone = androidConnector.resolveContactNumber(person)
        }
        val resolvedMessage = message ?: "Follow up regarding today's meeting." // Dummy message

        if (resolvedPhone.isNullOrEmpty() || resolvedMessage.isEmpty()) {
            return SkillResult(false, "Phone number or message is missing")
        }

        return if (preferredChannel == "whatsapp") {
            val success = whatsAppConnector.sendMessage(resolvedPhone!!, resolvedMessage)
            if (success) SkillResult(true, "WhatsApp message sent") else SkillResult(false, "WhatsApp failed")
        } else {
            val success = androidConnector.sendSms(resolvedPhone!!, resolvedMessage)
            if (success) SkillResult(true, "SMS sent") else SkillResult(false, "SMS failed")
        }
    }

    override suspend fun recover(error: Exception): Boolean {
        // Fallback channel logic could go here
        return false
    }
}
