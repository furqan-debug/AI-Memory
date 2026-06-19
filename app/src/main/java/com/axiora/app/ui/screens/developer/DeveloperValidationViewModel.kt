package com.axiora.app.ui.screens.developer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.axiora.app.core.engine.AxioraOrchestrator
import com.axiora.app.domain.models.PipelineTrace
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.InputStream
import javax.inject.Inject

data class ValidationState(
    val traces: List<PipelineTrace> = emptyList(),
    val isRunningBatch: Boolean = false,
    val selectedTrace: PipelineTrace? = null,
    
    // Metrics
    val totalRuns: Int = 0,
    val taskSuccessRate: Float = 0f,
    val llmInvocationRate: Float = 0f,
    val clarificationRate: Float = 0f,
    val averageLatency: Long = 0,
    val intentAccuracy: Float = 0f
)

@HiltViewModel
class DeveloperValidationViewModel @Inject constructor(
    private val orchestrator: AxioraOrchestrator,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(ValidationState())
    val state: StateFlow<ValidationState> = _state.asStateFlow()

    fun executeSingleCommand(command: String) {
        viewModelScope.launch {
            val trace = orchestrator.processCommand(command)
            val updatedTraces = _state.value.traces.toMutableList()
            updatedTraces.add(0, trace) // add to top
            _state.value = _state.value.copy(
                traces = updatedTraces,
                selectedTrace = trace
            )
        }
    }

    fun executeGoldenDataset() {
        if (_state.value.isRunningBatch) return
        _state.value = _state.value.copy(isRunningBatch = true)

        viewModelScope.launch {
            try {
                val inputStream: InputStream = context.assets.open("commands.json")
                val jsonString = inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)

                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val text = obj.getString("text")
                    
                    val expectedIntent = obj.optString("expectedIntent")
                    val trace = orchestrator.processCommand(text)
                    trace.expectedIntent = expectedIntent
                    
                    val updatedTraces = _state.value.traces.toMutableList()
                    updatedTraces.add(0, trace)
                    
                    _state.value = _state.value.copy(
                        traces = updatedTraces,
                        selectedTrace = trace
                    )
                    recalculateMetrics()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _state.value = _state.value.copy(isRunningBatch = false)
            }
        }
    }

    private fun recalculateMetrics() {
        val traces = _state.value.traces
        if (traces.isEmpty()) return

        val total = traces.size
        val successes = traces.count { it.isSuccess }
        val llmCalls = traces.count { it.intentResult?.source == "LLM" || it.intentResult?.source == "FALLBACK" }
        val clarifications = traces.count { it.requiresClarification }
        val avgLatency = traces.map { it.totalTime }.average().toLong()
        
        val correctIntents = traces.count { it.intentResult?.intent == it.expectedIntent }

        _state.value = _state.value.copy(
            totalRuns = total,
            taskSuccessRate = (successes.toFloat() / total) * 100f,
            llmInvocationRate = (llmCalls.toFloat() / total) * 100f,
            clarificationRate = (clarifications.toFloat() / total) * 100f,
            averageLatency = avgLatency,
            intentAccuracy = (correctIntents.toFloat() / total) * 100f
        )
    }


    fun selectTrace(trace: PipelineTrace) {
        _state.value = _state.value.copy(selectedTrace = trace)
    }

    fun clearHistory() {
        _state.value = ValidationState()
    }
}
