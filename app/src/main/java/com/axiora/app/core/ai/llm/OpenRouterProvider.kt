package com.axiora.app.core.ai.llm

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
    
    // API key is securely injected from local.properties via BuildConfig
    private val apiKey = com.axiora.app.BuildConfig.OPENROUTER_API_KEY
    private val defaultModel = "google/gemma-3-4b-it"

    override suspend fun generateText(prompt: String, systemPrompt: String?, maxTokens: Int): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey == "YOUR_OPENROUTER_API_KEY") {
            return@withContext Result.failure(Exception("No API Key configured"))
        }

        try {
            val responseString = makeRequest(prompt, systemPrompt, maxTokens, null)
            Result.success(responseString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun generateStructuredData(prompt: String, jsonSchema: String, systemPrompt: String?): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey == "YOUR_OPENROUTER_API_KEY") {
            return@withContext Result.failure(Exception("No API Key configured"))
        }

        try {
            val responseString = makeRequest(prompt, systemPrompt, 1024, jsonSchema)
            Result.success(responseString)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun makeRequest(prompt: String, systemPrompt: String?, maxTokens: Int, jsonSchema: String?): String {
        val url = URL("https://openrouter.ai/api/v1/chat/completions")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Authorization", "Bearer $apiKey")
        connection.setRequestProperty("Content-Type", "application/json")
        connection.doOutput = true

        val messages = JSONArray().apply {
            if (systemPrompt != null) {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", systemPrompt)
                })
            }
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }

        val payload = JSONObject().apply {
            put("model", defaultModel)
            put("messages", messages)
            put("temperature", 0.1)
            put("max_tokens", maxTokens)
            
            if (jsonSchema != null) {
                // OpenRouter supports 'response_format' for some models. 
                // Alternatively, we inject it into the prompt if the model doesn't support structured outputs well.
                val formatObj = JSONObject().apply {
                    put("type", "json_schema")
                    put("json_schema", JSONObject().apply {
                        put("name", "extraction")
                        put("schema", JSONObject(jsonSchema))
                        put("strict", true)
                    })
                }
                put("response_format", formatObj)
            }
        }

        OutputStreamWriter(connection.outputStream).use { it.write(payload.toString()) }

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val responseString = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(responseString)
            val choices = jsonResponse.optJSONArray("choices")
            return choices?.optJSONObject(0)?.optJSONObject("message")?.optString("content") 
                ?: throw Exception("No response content")
        } else {
            val errorString = connection.errorStream?.bufferedReader()?.use { it.readText() }
            throw Exception("HTTP $responseCode: $errorString")
        }
    }
}
