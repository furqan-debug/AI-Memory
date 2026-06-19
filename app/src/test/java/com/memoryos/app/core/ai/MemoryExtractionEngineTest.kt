package com.memoryos.app.core.ai

import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryExtractionEngineTest {
    private val engine = MemoryExtractionEngine()

    @Test
    fun `extracts people dates and topics`() {
        val result = engine.extract("Let's meet Ahmed next Thursday at 5 PM to discuss pricing.")

        assertTrue(result.people.any { it.contains("Ahmed") })
        assertTrue(result.dates.any { it.contains("Thursday", true) || it.contains("5 PM", true) })
        assertTrue(result.topics.any { it.contains("pricing") })
    }
}
