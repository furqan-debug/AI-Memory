package com.axiora.app.domain.models

data class CanonicalCommand(
    val rawText: String,
    val normalizedText: String,
    val language: String, // "en", "ur", "ur-Latn", "mixed"
    val confidence: Float = 1.0f,
    val initialIntentHint: String? = null,
    val extractedEntities: Map<String, String> = emptyMap()
)
