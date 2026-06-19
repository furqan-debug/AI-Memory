package com.memoryos.app.core.embeddings

interface EmbeddingService {
    suspend fun generateEmbedding(text: String): FloatArray
    suspend fun cosineSimilarity(first: FloatArray, second: FloatArray): Float
}
