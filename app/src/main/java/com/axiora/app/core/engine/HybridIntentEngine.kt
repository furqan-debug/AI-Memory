package com.axiora.app.core.engine

import com.axiora.app.core.ai.llm.LLMProvider
import com.axiora.app.domain.models.CanonicalCommand
import com.axiora.app.domain.models.IntentResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HybridIntentEngine @Inject constructor(
    private val llmProvider: LLMProvider // Kept as fallback
) : IntentEngine {

    override suspend fun detectIntent(command: CanonicalCommand): IntentResult {
        val text = command.normalizedText
        return analyzeWithLlm(text)
    }

    private suspend fun analyzeWithLlm(text: String): IntentResult {
        val schema = """
        {
          "type": "object",
          "properties": {
            "intent": { "type": "string" },
            "confidence": { "type": "number" },
            "entities": {
              "type": "object",
              "additionalProperties": { "type": "string" }
            }
          },
          "required": ["intent", "confidence", "entities"]
        }
        """.trimIndent()
        
        val systemPrompt = "Determine the user's intent from the given text. Output JSON only. Valid intents are: CREATE_TASK, CANCEL_TASK, CALL_CONTACT, SEND_MESSAGE, SCHEDULE_MEETING, CREATE_REMINDER, CONVERSATIONAL. Extract any relevant parameters (person, task, time, meeting, message, phoneNumber) into the entities object."
        val response = llmProvider.generateStructuredData(text, schema, systemPrompt)
        
        if (response.isSuccess) {
            val responseData = response.getOrNull()
            if (responseData != null) {
                try {
                    val jsonStr = responseData.trim().removePrefix("```json").removeSuffix("```").trim()
                    val json = org.json.JSONObject(jsonStr)
                    val intentName = json.optString("intent", "CONVERSATIONAL")
                    val confidence = json.optDouble("confidence", 0.8).toFloat()
                    
                    val entitiesMap = mutableMapOf<String, String>()
                    val entitiesJson = json.optJSONObject("entities")
                    if (entitiesJson != null) {
                        val keys = entitiesJson.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            entitiesMap[key] = entitiesJson.getString(key)
                        }
                    }
                    
                    return IntentResult(
                        intent = intentName,
                        confidence = confidence,
                        source = "LLM",
                        entities = entitiesMap
                    )
                } catch (e: Exception) {
                    // If parsing fails, fall through
                }
            }
        }
        
        return IntentResult("CONVERSATIONAL", 0.8f, source = "FALLBACK")
    }
}
