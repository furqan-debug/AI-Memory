package com.axiora.app.ui.screens.founder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.axiora.app.core.engine.AxioraOrchestrator
import com.axiora.app.domain.models.PipelineTrace
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DogfoodingEntry(
    val trace: PipelineTrace,
    var feedback: FeedbackType? = null
)

enum class FeedbackType {
    HELPFUL, NEUTRAL, FRUSTRATING
}

data class DogfoodingState(
    val entries: List<DogfoodingEntry> = emptyList(),
    
    // Metrics
    val commandsExecuted: Int = 0,
    val correctionsRequired: Int = 0,
    val clarificationsTriggered: Int = 0,
    val timeSavedMinutes: Int = 0,
    val proactiveSuggestionsAccepted: Int = 0,
    val frustrationEvents: Int = 0,
    
    // New Failure Analytics
    val intentFailures: Int = 0,
    val entityFailures: Int = 0,
    val clarificationFailures: Int = 0,
    val executionFailures: Int = 0,
    val topFailureReason: String = "None",
    val frustrationScore: Int = 0
)

@HiltViewModel
class FounderDiaryViewModel @Inject constructor(
    private val orchestrator: AxioraOrchestrator
) : ViewModel() {

    private val _state = MutableStateFlow(DogfoodingState())
    val state: StateFlow<DogfoodingState> = _state.asStateFlow()

    fun executeCommand(command: String) {
        viewModelScope.launch {
            val trace = orchestrator.processCommand(command)
            val newEntry = DogfoodingEntry(trace = trace)
            
            val updatedEntries = _state.value.entries.toMutableList()
            updatedEntries.add(0, newEntry) // Add to top of diary
            
            _state.value = _state.value.copy(entries = updatedEntries)
            recalculateMetrics()
        }
    }

    fun submitFeedback(entryIndex: Int, feedback: FeedbackType) {
        val updatedEntries = _state.value.entries.toMutableList()
        if (entryIndex in updatedEntries.indices) {
            val currentEntry = updatedEntries[entryIndex]
            updatedEntries[entryIndex] = currentEntry.copy(feedback = feedback)
            _state.value = _state.value.copy(entries = updatedEntries)
            recalculateMetrics()
        }
    }

    private fun recalculateMetrics() {
        val entries = _state.value.entries
        if (entries.isEmpty()) return

        val total = entries.size
        
        var frustrations = 0
        var clarifications = 0
        var intentFailures = 0
        var entityFailures = 0
        var clarificationFailures = 0
        var executionFailures = 0
        val failureReasonsMap = mutableMapOf<String, Int>()

        entries.forEach { entry ->
            val trace = entry.trace
            if (entry.feedback == FeedbackType.FRUSTRATING) {
                frustrations++
            }
            if (trace.requiresClarification) {
                clarifications++
                clarificationFailures++
                val reason = trace.failureReason ?: "Unknown Clarification"
                failureReasonsMap[reason] = failureReasonsMap.getOrDefault(reason, 0) + 1
            } else if (!trace.isSuccess) {
                val reason = trace.failureReason ?: "Unknown Failure"
                failureReasonsMap[reason] = failureReasonsMap.getOrDefault(reason, 0) + 1
                when {
                    reason.contains("Confidence too low") -> intentFailures++
                    reason.contains("Missing entity") -> entityFailures++
                    else -> executionFailures++
                }
            }
        }
        
        // Simple Heuristic for Time Saved
        val successfulTasks = entries.count { it.trace.isSuccess && it.feedback != FeedbackType.FRUSTRATING }
        val timeSaved = successfulTasks * 2
        
        var corrections = 0
        for (i in 0 until entries.size - 1) {
            val previous = entries[i+1]
            if (previous.trace.requiresClarification || previous.feedback == FeedbackType.FRUSTRATING) {
                corrections++
            }
        }

        val topFailure = failureReasonsMap.maxByOrNull { it.value }?.key ?: "None"
        
        // Frustration score = (Frustrating feedback * 5) + (Corrections * 2) + Failures
        val frustrationScore = (frustrations * 5) + (corrections * 2) + (intentFailures + entityFailures + executionFailures)

        _state.value = _state.value.copy(
            commandsExecuted = total,
            clarificationsTriggered = clarifications,
            timeSavedMinutes = timeSaved,
            frustrationEvents = frustrations,
            correctionsRequired = corrections,
            intentFailures = intentFailures,
            entityFailures = entityFailures,
            clarificationFailures = clarificationFailures,
            executionFailures = executionFailures,
            topFailureReason = topFailure,
            frustrationScore = frustrationScore
        )
    }
}
