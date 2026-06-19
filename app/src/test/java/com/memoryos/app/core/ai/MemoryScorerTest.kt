package com.memoryos.app.core.ai

import com.memoryos.app.domain.model.ExtractedMemorySignal
import com.memoryos.app.domain.model.ImportanceLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class MemoryScorerTest {
    private val scorer = MemoryScorer()

    @Test
    fun `returns critical when promise and task are present`() {
        val signal = ExtractedMemorySignal(
            people = listOf("Ahmed"),
            dates = listOf("Thursday"),
            tasks = listOf("follow up"),
            commitments = listOf("promise")
        )

        assertEquals(ImportanceLevel.CRITICAL, scorer.score(signal))
    }

    @Test
    fun `returns low for weak signals`() {
        assertEquals(ImportanceLevel.LOW, scorer.score(ExtractedMemorySignal()))
    }
}
