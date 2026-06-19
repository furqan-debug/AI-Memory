package com.memoryos.app.core.embeddings

import kotlin.math.sqrt
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HashingEmbeddingService @Inject constructor() : EmbeddingService {
    override suspend fun generateEmbedding(text: String): FloatArray {
        val vector = FloatArray(128)
        text.split(" ").filter { it.isNotBlank() }.forEach { token ->
            val index = (token.hashCode() and Int.MAX_VALUE) % vector.size
            vector[index] += 1f
        }
        return vector
    }

    override suspend fun cosineSimilarity(first: FloatArray, second: FloatArray): Float {
        val dot = first.zip(second).sumOf { (a, b) -> (a * b).toDouble() }.toFloat()
        val normA = sqrt(first.sumOf { (it * it).toDouble() }.toFloat())
        val normB = sqrt(second.sumOf { (it * it).toDouble() }.toFloat())
        return if (normA == 0f || normB == 0f) 0f else dot / (normA * normB)
    }
}
