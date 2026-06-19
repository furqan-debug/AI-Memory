package com.axiora.app.domain.models

data class IntentResult(
    val intent: String,
    val confidence: Float,
    val entities: Map<String, String> = emptyMap(),
    val source: String // "REGEX", "DICTIONARY", "ONNX", "LLM"
)
