package com.memoryos.app.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memoryos.app.data.local.dao.RecapDao
import com.memoryos.app.data.local.dao.TaskDao
import com.memoryos.app.data.local.entity.DailyRecapEntity
import com.memoryos.app.domain.repository.MemoryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

@HiltWorker
class DailyRecapWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val memoryRepository: MemoryRepository,
    private val taskDao: TaskDao,
    private val recapDao: RecapDao
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = Clock.System.now()
        val localDate = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
        val dayStartMs = now.toEpochMilliseconds() - DAY_MS

        // Gather data from the last 24 hours
        val memories = memoryRepository.getMemoriesSince(dayStartMs)

        if (memories.isEmpty()) {
            // Nothing to recap
            return Result.success()
        }

        // --- Important Conversations ---
        val importantMemories = memories
            .asSequence()
            .filter { (it.importance.name == "CRITICAL") || (it.importance.name == "HIGH") }
            .take(5)
            .toList()
        val conversationsSummary = if (importantMemories.isNotEmpty()) {
            importantMemories.joinToString("\n") { "• ${it.summary.take(120)}" }
        } else {
            "No high-priority conversations today."
        }

        // --- Open Tasks ---
        val openTasks = try { taskDao.getOpenTasks() } catch (_: Exception) { emptyList() }
        val tasksSummary = if (openTasks.isNotEmpty()) {
            openTasks.take(5).joinToString("\n") { "• ${it.title}" }
        } else {
            "No open tasks."
        }

        // --- People Mentioned ---
        val peopleMentioned = memories
            .mapNotNull { memory ->
                val peopleSegment = memory.summary
                    .substringAfter("People: ", "")
                    .substringBefore(" |", "")
                peopleSegment.ifBlank { null }
            }
            .flatMap { it.split(",").map { p -> p.trim() } }
            .filter { it.isNotBlank() }
            .distinct()

        val peopleSummary = if (peopleMentioned.isNotEmpty()) {
            peopleMentioned.joinToString(", ")
        } else {
            "No specific people mentioned."
        }

        // --- Commitments ---
        val commitmentMemories = memories.filter {
            it.summary.contains("promise", ignoreCase = true) ||
            it.summary.contains("will", ignoreCase = true) ||
            it.summary.contains("need to", ignoreCase = true)
        }.take(3)
        val commitmentsSummary = if (commitmentMemories.isNotEmpty()) {
            commitmentMemories.joinToString("\n") { "• ${it.summary.take(100)}" }
        } else {
            "No commitments detected."
        }

        // --- Topics ---
        val topics = memories
            .mapNotNull { memory ->
                val topicSegment = memory.summary
                    .substringAfter("Topics: ", "")
                    .substringBefore(" |", "")
                topicSegment.ifBlank { null }
            }
            .flatMap { it.split(",").map { t -> t.trim() } }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)

        val topicsSummary = if (topics.isNotEmpty()) {
            topics.joinToString(", ") { "${it.key} (${it.value}x)" }
        } else {
            "No dominant topics."
        }

        // --- Build the recap body ---
        val body = buildString {
            appendLine("📌 Important Conversations")
            appendLine(conversationsSummary)
            appendLine()
            appendLine("✅ Open Tasks")
            appendLine(tasksSummary)
            appendLine()
            appendLine("🤝 People Mentioned")
            appendLine(peopleSummary)
            appendLine()
            appendLine("🤝 Commitments")
            appendLine(commitmentsSummary)
            appendLine()
            appendLine("🏷️ Top Topics")
            appendLine(topicsSummary)
            appendLine()
            appendLine("📊 Stats: ${memories.size} memories captured today")
        }

        recapDao.upsert(
            DailyRecapEntity(
                id = UUID.randomUUID().toString(),
                dateEpochDay = localDate.toEpochDays().toLong(),
                title = "Daily Recap — ${localDate.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${localDate.dayOfMonth}",
                body = body.trim(),
                createdAt = now.toEpochMilliseconds()
            )
        )

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "daily_recap"
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}
