package com.memoryos.app.features.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoryos.app.core.ai.llm.LLMProvider
import com.memoryos.app.core.search.MemorySearchEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val searchEngine: MemorySearchEngine,
    private val llmProvider: LLMProvider
) : ViewModel() {
    private val _answer = MutableStateFlow("")
    val answer: StateFlow<String> = _answer.asStateFlow()

    fun ask(question: String) {
        viewModelScope.launch {
            val memories = searchEngine.search(question).map { it.summary }
            _answer.value = llmProvider.answer(question, memories)
        }
    }
}
