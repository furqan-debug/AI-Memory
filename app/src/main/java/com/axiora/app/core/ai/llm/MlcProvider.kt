package com.axiora.app.core.ai.llm

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MlcProvider @Inject constructor() : LLMProvider {

    override suspend fun generateText(prompt: String, systemPrompt: String?, maxTokens: Int): Result<String> {
        return Result.failure(NotImplementedError("MLC integration pending"))
    }

    override suspend fun generateStructuredData(prompt: String, jsonSchema: String, systemPrompt: String?): Result<String> {
        return Result.failure(NotImplementedError("MLC integration pending"))
    }
}
