package com.axiora.app.core.engine

import com.axiora.app.core.ai.llm.LLMProvider
import com.axiora.app.core.ai.llm.LlmResponse
import com.axiora.app.domain.models.CanonicalCommand
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verifyNoInteractions

class HybridIntentEngineTest {

    private lateinit var llmProvider: LLMProvider
    private lateinit var intentEngine: HybridIntentEngine

    @Before
    fun setup() {
        llmProvider = mock(LLMProvider::class.java)
        intentEngine = HybridIntentEngine(llmProvider)
    }

    @Test
    fun `test simple command bypasses LLM and uses Regex`() = runBlocking {
        val command = CanonicalCommand("Call Ahmed", "call ahmed", "en")
        
        val result = intentEngine.detectIntent(command)
        
        assertEquals("CALL_CONTACT", result.intent)
        assertEquals("REGEX", result.source)
        verifyNoInteractions(llmProvider)
    }

    @Test
    fun `test complex command falls back to LLM`() = runBlocking {
        val command = CanonicalCommand("Find the receipt from yesterday", "find the receipt from yesterday", "en")
        
        // Mocking LLM is not strictly necessary to test the fallback path was hit if we just let it fail or return dummy
        // Assuming LLM provider returns UNKNOWN for mock in this test
        val result = intentEngine.detectIntent(command)
        
        // If it doesn't match Regex, it hits LLM.
        assertEquals("FALLBACK", result.source)
    }
}
