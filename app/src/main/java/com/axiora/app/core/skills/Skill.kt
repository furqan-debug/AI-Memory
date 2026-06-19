package com.axiora.app.core.skills

import com.axiora.app.domain.models.GraphNode

data class SkillResult(
    val success: Boolean,
    val message: String,
    val data: Any? = null
)

interface Skill {
    val id: String
    val name: String
    val description: String
    val requiredContext: List<String>
    
    suspend fun execute(node: GraphNode): SkillResult
    suspend fun recover(error: Exception): Boolean
}
