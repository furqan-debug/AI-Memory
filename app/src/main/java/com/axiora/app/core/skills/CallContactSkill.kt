package com.axiora.app.core.skills

import com.axiora.app.core.connectors.AndroidConnector
import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallContactSkill @Inject constructor(
    private val androidConnector: AndroidConnector
) : Skill {
    override val id: String = "call_contact_skill"
    override val name: String = "Call Contact"
    override val description: String = "Initiates a phone call to a given contact"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        var phoneNumber = node.params["phoneNumber"] as? String
        val person = node.params["person"] as? String
        
        if (phoneNumber.isNullOrEmpty() && !person.isNullOrEmpty()) {
            phoneNumber = androidConnector.resolveContactNumber(person)
        }

        if (phoneNumber.isNullOrEmpty()) {
            return SkillResult(false, "Missing entity: Who would you like to call?")
        }

        val success = androidConnector.callContact(phoneNumber)
        return if (success) {
            SkillResult(true, "Call initiated to ${person ?: phoneNumber}")
        } else {
            SkillResult(false, "Failed to initiate call")
        }
    }

    override suspend fun recover(error: Exception): Boolean {
        // Fallback: Try WhatsApp Call if regular call fails?
        return false
    }
}
