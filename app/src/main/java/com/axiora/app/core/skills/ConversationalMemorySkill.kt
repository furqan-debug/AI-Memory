package com.axiora.app.core.skills

import com.axiora.app.data.local.entity.MemoryEntity
import com.axiora.app.domain.model.ImportanceLevel
import com.axiora.app.domain.models.GraphNode
import com.axiora.app.domain.repository.MemoryRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConversationalMemorySkill @Inject constructor(
    private val memoryRepository: MemoryRepository
) : Skill {
    override val id: String = "conversational_memory_skill"
    override val name: String = "Conversational Memory"
    override val description: String = "Saves unstructured input as a memory"
    override val requiredContext: List<String> = emptyList()

    override suspend fun execute(node: GraphNode): SkillResult {
        val text = node.params["text"] as? String
        
        if (text.isNullOrBlank()) {
            return SkillResult(false, "No text provided to remember")
        }
        
        val memory = MemoryEntity(
            id = UUID.randomUUID().toString(),
            summary = text,
            timestamp = System.currentTimeMillis(),
            importance = ImportanceLevel.MEDIUM,
            embedding = null,
            conversationId = null
        )

        memoryRepository.saveMemory(memory)
        return SkillResult(true, "Memory saved: $text")
    }

    override suspend fun recover(error: Exception): Boolean {
        return false
    }
}
