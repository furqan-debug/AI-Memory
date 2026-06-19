package com.memoryos.app.core.ai

import com.memoryos.app.domain.model.ExtractedMemorySignal
import java.util.Locale
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryExtractionEngine @Inject constructor() {
    private val personRegex = Pattern.compile("\\b(Ahmed|Ali|Sara|Professor|Dr\\.?\\s+[A-Z][a-z]+|[A-Z][a-z]{2,})\\b")
    private val timeRegex = Pattern.compile("\\b(\\d{1,2}\\s?(AM|PM|am|pm)|tomorrow|today|next\\s+\\w+|monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b")
    private val taskRegex = Pattern.compile("\\b(need to|todo|follow up|submit|send|finish|complete|promise|will)\\b", Pattern.CASE_INSENSITIVE)
    private val locationRegex = Pattern.compile("\\b(room\\s+\\d+|office|lab|campus|cafe|zoom)\\b", Pattern.CASE_INSENSITIVE)

    fun extract(transcript: String): ExtractedMemorySignal {
        val normalized = transcript.lowercase(Locale.getDefault())
        val people = personRegex.matcher(transcript).results().map { it.group() }.toList().distinct()
        val dates = timeRegex.matcher(transcript).results().map { it.group() }.toList().distinct()
        val tasks = taskRegex.matcher(transcript).results().map { it.group() }.toList().distinct()
        val locations = locationRegex.matcher(transcript).results().map { it.group() }.toList().distinct()
        val topics = listOfNotNull(
            "pricing".takeIf { normalized.contains("pricing") },
            "project".takeIf { normalized.contains("project") },
            "meeting".takeIf { normalized.contains("meeting") },
            "assignment".takeIf { normalized.contains("assignment") }
        )

        return ExtractedMemorySignal(
            people = people,
            dates = dates,
            times = dates.filter { it.contains("am", true) || it.contains("pm", true) },
            locations = locations,
            tasks = tasks,
            commitments = tasks.filter { it.contains("promise", true) || it.contains("will", true) },
            topics = topics
        )
    }
}
