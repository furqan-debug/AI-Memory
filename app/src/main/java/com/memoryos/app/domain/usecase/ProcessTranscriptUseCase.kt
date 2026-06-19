package com.memoryos.app.domain.usecase

import com.memoryos.app.core.ai.MemoryExtractionEngine
import com.memoryos.app.core.ai.MemoryScorer
import com.memoryos.app.core.embeddings.EmbeddingService
import com.memoryos.app.data.local.entity.MemoryEntity
import com.memoryos.app.domain.repository.MemoryRepository
import java.util.UUID
import javax.inject.Inject

class ProcessTranscriptUseCase @Inject constructor(
    private val extractionEngine: MemoryExtractionEngine,
    private val memoryScorer: MemoryScorer,
    private val embeddingService: EmbeddingService,
    private val memoryRepository: MemoryRepository
) {
    suspend operator fun invoke(transcript: String, timestamp: Long, conversationId: String? = null) {
        val signal = extractionEngine.extract(transcript)
        val importance = memoryScorer.score(signal, repeatedTopic = signal.topics.isNotEmpty())
        val embedding = embeddingService.generateEmbedding(transcript).joinToString(",")
        val summary = buildString {
            append(transcript.take(180))
            if (signal.topics.isNotEmpty()) {
                append(" | Topics: ${signal.topics.joinToString()}")
            }
            if (signal.people.isNotEmpty()) {
                append(" | People: ${signal.people.joinToString()}")
            }
        }
        memoryRepository.saveMemory(
            MemoryEntity(
                id = UUID.randomUUID().toString(),
                summary = summary,
                timestamp = timestamp,
                importance = importance,
                embedding = embedding,
                conversationId = conversationId
            )
        )
    }
}
