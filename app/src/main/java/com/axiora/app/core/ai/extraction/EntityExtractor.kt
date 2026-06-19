package com.axiora.app.core.ai.extraction

data class ExtractedEntity(
    val label: String,
    val text: String,
    val confidence: Float = 1.0f
)

interface EntityExtractor {
    suspend fun extract(text: String): List<ExtractedEntity>
}
