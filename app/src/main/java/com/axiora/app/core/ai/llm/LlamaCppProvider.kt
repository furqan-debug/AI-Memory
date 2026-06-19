package com.axiora.app.core.ai.llm

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LlamaCppProvider @Inject constructor() : LLMProvider {

    // TODO: Initialize Llama.cpp backend here
    // private var llamaContext: LlamaContext? = null

    override suspend fun generateText(prompt: String, systemPrompt: String?, maxTokens: Int): Result<String> {
        return Result.failure(NotImplementedError("Llama.cpp integration pending Android NDK/AAR setup"))
    }

    override suspend fun generateStructuredData(prompt: String, jsonSchema: String, systemPrompt: String?): Result<String> {
        return Result.failure(NotImplementedError("Llama.cpp integration pending Android NDK/AAR setup"))
    }
}
