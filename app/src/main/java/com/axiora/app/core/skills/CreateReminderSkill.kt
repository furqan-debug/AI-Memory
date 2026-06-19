package com.axiora.app.core.skills

import com.axiora.app.data.local.MemoryDatabase
import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreateReminderSkill @Inject constructor(
    private val memoryDatabase: MemoryDatabase
) : Skill {
    override val id: String = "create_reminder_skill"
    override val name: String = "Create Reminder"
    override val description: String = "Sets a reminder for the user"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        val topic = node.params["topic"] as? String ?: node.params["task"] as? String ?: "Something important"
        val time = node.params["time"] as? String ?: "Later"

        memoryDatabase.saveReminder(topic, time)

        return SkillResult(true, "Reminder set for $topic at $time")
    }

    override suspend fun recover(error: Exception): Boolean {
        return false
    }
}
