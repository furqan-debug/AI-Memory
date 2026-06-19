package com.axiora.app.core.agent

import com.axiora.app.core.ai.llm.LLMProvider
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AgentPlanner @Inject constructor(
    private val llmProvider: LLMProvider,
    private val tools: Set<@JvmSuppressWildcards Tool>
) {

    suspend fun createExecutionPlan(intent: String, context: String): List<ToolExecutionPlan> {
        val availableToolsStr = tools.joinToString("\n") { 
            "- ${it.id} (${it.name}): ${it.description} [Risk: ${it.riskLevel}]" 
        }

        val systemPrompt = """
            You are the planning engine for Axiora OS.
            Based on the user's intent and context, determine the sequence of tools to execute.
            Available Tools:
            $availableToolsStr
            
            Return a JSON object containing a "plan" array.
            Each element in the array must be an object with "tool_id" and "params" (a JSON object of parameters).
        """.trimIndent()

        val schema = """
        {
          "type": "object",
          "properties": {
            "plan": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "tool_id": { "type": "string" },
                  "params": { "type": "object" }
                },
                "required": ["tool_id", "params"],
                "additionalProperties": false
              }
            }
          },
          "required": ["plan"],
          "additionalProperties": false
        }
        """.trimIndent()

        val response = llmProvider.generateStructuredData(intent, schema, systemPrompt)
        
        if (response.isSuccess) {
            val jsonStr = response.getOrNull() ?: return emptyList()
            try {
                val json = JSONObject(jsonStr)
                val planArray = json.optJSONArray("plan") ?: return emptyList()
                
                val result = mutableListOf<ToolExecutionPlan>()
                for (i in 0 until planArray.length()) {
                    val step = planArray.getJSONObject(i)
                    val toolId = step.getString("tool_id")
                    val paramsObj = step.getJSONObject("params")
                    
                    val paramsMap = mutableMapOf<String, Any>()
                    paramsObj.keys().forEach { key ->
                        paramsMap[key] = paramsObj.get(key)
                    }
                    
                    val tool = tools.find { it.id == toolId }
                    if (tool != null) {
                        result.add(ToolExecutionPlan(tool, paramsMap))
                    }
                }
                return result
            } catch (e: Exception) {
                return emptyList()
            }
        }
        return emptyList()
    }
}

data class ToolExecutionPlan(
    val tool: Tool,
    val params: Map<String, Any>
)
