package com.axiora.app.core.skills

import com.axiora.app.data.local.MemoryDatabase
import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreateTaskSkill @Inject constructor(
    private val memoryDatabase: MemoryDatabase
) : Skill {
    override val id: String = "create_task_skill"
    override val name: String = "Create Task"
    override val description: String = "Creates a new task in the task manager"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        val person = node.params["person"] as? String
        val task = node.params["task"] as? String ?: "New task"
        val time = node.params["time"] as? String ?: "No deadline"

        if (person.isNullOrEmpty()) {
            return SkillResult(false, "Missing entity: Who is this task for?")
        }

        memoryDatabase.saveTask(task, person, time)

        return SkillResult(true, "Created task for $person to $task by $time")
    }

    override suspend fun recover(error: Exception): Boolean {
        return false
    }
}
