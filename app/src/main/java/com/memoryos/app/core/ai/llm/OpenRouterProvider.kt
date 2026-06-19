package com.memoryos.app.core.ai.llm

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenRouterProvider @Inject constructor() : LLMProvider {
    
    // In a production app, the API key should be injected from a secure DataStore or BuildConfig
    private val apiKey = "YOUR_OPENROUTER_API_KEY" // Placeholder
    private val model = "google/gemma-3-4b-it"

    override suspend fun answer(question: String, context: List<String>): String = withContext(Dispatchers.IO) {
        if (apiKey == "YOUR_OPENROUTER_API_KEY") {
            return@withContext buildString {
                appendLine("[No API Key configured] Here are the relevant memories for your question:")
                context.take(5).forEachIndexed { index, item -> appendLine("${index + 1}. $item") }
            }
        }

        try {
            val url = URL("https://openrouter.ai/api/v1/chat/completions")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val systemPrompt = "You are MemoryOS, an AI personal memory assistant. You will answer questions using ONLY the provided memories. If the answer is not in the memories, say so. Memories:\n" +
                    context.joinToString("\n") { "- $it" }

            val messages = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", question)
                })
            }

            val payload = JSONObject().apply {
                put("model", model)
                put("messages", messages)
                put("temperature", 0.3)
            }

            OutputStreamWriter(connection.outputStream).use { it.write(payload.toString()) }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseString = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonResponse = JSONObject(responseString)
                val choices = jsonResponse.optJSONArray("choices")
                choices?.optJSONObject(0)?.optJSONObject("message")?.optString("content") ?: "No response generated."
            } else {
                "Error contacting LLM provider: HTTP $responseCode"
            }
        } catch (e: Exception) {
            "Failed to reach LLM provider: ${e.message}"
        }
    }
}
