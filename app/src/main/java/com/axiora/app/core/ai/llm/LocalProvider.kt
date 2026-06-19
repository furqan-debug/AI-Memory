package com.axiora.app.core.ai.llm

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalProvider @Inject constructor() : LLMProvider {
    override suspend fun generateText(prompt: String, systemPrompt: String?, maxTokens: Int): Result<String> {
        // Mock Implementation for Local Provider
        return Result.success("Mock Response for: $prompt")
    }

    override suspend fun generateStructuredData(prompt: String, jsonSchema: String, systemPrompt: String?): Result<String> {
        // Mock Implementation for Local Provider
        return Result.success("{\"intent\": \"UNKNOWN\", \"confidence\": 0.0}")
    }
}
