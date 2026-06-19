package com.axiora.app.core.skills

import com.axiora.app.core.connectors.GoogleConnector
import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleMeetingSkill @Inject constructor(
    private val googleConnector: GoogleConnector
) : Skill {
    override val id: String = "schedule_meeting_skill"
    override val name: String = "Schedule Meeting"
    override val description: String = "Schedules a meeting via Google Calendar"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        val title = node.params["title"] as? String ?: "New Meeting"
        val person = node.params["person"] as? String ?: node.params["participants"] as? String ?: ""
        val participants = listOf(person).filter { it.isNotBlank() }
        val timeString = node.params["time"] as? String ?: "now"
        val startTime = System.currentTimeMillis() // Mocking parse from timeString

        val connected = googleConnector.isConnected()
        if (!connected) {
            return SkillResult(false, "Google Calendar is not connected")
        }

        val success = googleConnector.scheduleMeeting(title, participants, startTime)
        return if (success) {
            SkillResult(true, "Meeting '$title' scheduled successfully")
        } else {
            SkillResult(false, "Failed to schedule meeting")
        }
    }

    override suspend fun recover(error: Exception): Boolean {
        return false
    }
}
