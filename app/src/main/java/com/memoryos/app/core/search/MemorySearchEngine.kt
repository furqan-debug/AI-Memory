package com.memoryos.app.core.search

import com.memoryos.app.core.embeddings.EmbeddingService
import com.memoryos.app.data.local.dao.MemoryDao
import com.memoryos.app.domain.model.MemorySearchResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemorySearchEngine @Inject constructor(
    private val memoryDao: MemoryDao,
    private val embeddingService: EmbeddingService
) {
    suspend fun search(query: String, limit: Int = 10): List<MemorySearchResult> {
        val queryEmbedding = embeddingService.generateEmbedding(query)
        return memoryDao.searchMemories("%$query%", limit).map { memory ->
            val candidateEmbedding = memory.embedding?.split(",")?.mapNotNull { it.toFloatOrNull() }?.toFloatArray()
                ?: embeddingService.generateEmbedding(memory.summary)
            val score = embeddingService.cosineSimilarity(queryEmbedding, candidateEmbedding)
            MemorySearchResult(memoryId = memory.id, summary = memory.summary, similarity = score)
        }.sortedByDescending { it.similarity }.take(limit)
    }
}
