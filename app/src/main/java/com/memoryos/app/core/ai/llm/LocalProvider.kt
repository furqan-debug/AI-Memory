package com.memoryos.app.core.ai.llm

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalProvider @Inject constructor() : LLMProvider {
    override suspend fun answer(question: String, context: List<String>): String {
        return buildString {
            appendLine("Question: $question")
            appendLine()
            appendLine("Relevant memories:")
            context.take(5).forEachIndexed { index, item ->
                appendLine("${index + 1}. $item")
            }
        }.trim()
    }
}
