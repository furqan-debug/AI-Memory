package com.axiora.app.core.ai

import com.axiora.app.domain.model.ExtractedMemorySignal
import com.axiora.app.domain.model.ImportanceLevel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryScorer @Inject constructor() {
    fun score(signal: ExtractedMemorySignal, repeatedTopic: Boolean = false): ImportanceLevel {
        var points = 0
        if (signal.tasks.isNotEmpty()) points += 3
        if (signal.dates.isNotEmpty()) points += 2
        if (signal.people.isNotEmpty()) points += 2
        if (signal.locations.isNotEmpty()) points += 1
        if (repeatedTopic) points += 1
        if (signal.commitments.isNotEmpty()) points += 3

        return when {
            points >= 7 -> ImportanceLevel.CRITICAL
            points >= 5 -> ImportanceLevel.HIGH
            points >= 3 -> ImportanceLevel.MEDIUM
            else -> ImportanceLevel.LOW
        }
    }
}
