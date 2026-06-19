package com.memoryos.app.core.ai.llm

interface LLMProvider {
    suspend fun answer(question: String, context: List<String>): String
}
