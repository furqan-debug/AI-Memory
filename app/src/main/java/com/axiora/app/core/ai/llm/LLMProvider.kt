package com.axiora.app.core.ai.llm

interface LLMProvider {
    /**
     * Generates a free-form text response based on the given prompt.
     */
    suspend fun generateText(prompt: String, systemPrompt: String? = null, maxTokens: Int = 1024): Result<String>
    
    /**
     * Generates a structured JSON response corresponding to the requested schema.
     */
    suspend fun generateStructuredData(prompt: String, jsonSchema: String, systemPrompt: String? = null): Result<String>
}
