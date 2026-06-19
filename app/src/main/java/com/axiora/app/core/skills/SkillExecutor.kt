package com.axiora.app.core.skills

import com.axiora.app.domain.models.GraphNode
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkillExecutor @Inject constructor(
    private val registry: SkillRegistry
) {

    suspend fun executeNode(node: GraphNode): SkillResult {
        val skill = registry.getSkill(node.skillId)
        if (skill == null) {
            return SkillResult(false, "Skill not found: ${node.skillId}")
        }

        return try {
            val result = skill.execute(node)
            if (!result.success) {
                val recovered = skill.recover(Exception(result.message))
                if (recovered) {
                    SkillResult(true, "Recovered from: ${result.message}")
                } else {
                    result
                }
            } else {
                result
            }
        } catch (e: Exception) {
            skill.recover(e)
            SkillResult(false, "Skill crashed: ${e.message}")
        }
    }
}
