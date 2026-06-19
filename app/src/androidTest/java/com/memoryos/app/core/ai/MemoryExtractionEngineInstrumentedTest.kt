package com.memoryos.app.core.ai

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MemoryExtractionEngineInstrumentedTest {
    @Test
    fun extractsMeetingSignalsOnDevice() {
        val result = MemoryExtractionEngine().extract(
            "I will send the proposal to Ahmed tomorrow at 5 PM from the campus lab."
        )

        assertTrue(result.people.isNotEmpty())
        assertTrue(result.tasks.isNotEmpty())
        assertTrue(result.locations.isNotEmpty())
    }
}
