package com.axiora.app.domain.model

data class MemorySearchResult(
    val memoryId: String,
    val summary: String,
    val similarity: Float
)
