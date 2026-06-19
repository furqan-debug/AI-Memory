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
class WeeklyRecapWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val memoryRepository: MemoryRepository,
    private val taskDao: TaskDao,
    private val recapDao: RecapDao
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = Clock.System.now()
        val localDate = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
        val weekStartMs = now.toEpochMilliseconds() - WEEK_MS

        val memories = memoryRepository.getMemoriesSince(weekStartMs)

        if (memories.isEmpty()) return Result.success()

        // --- Most Discussed Topics This Week ---
        val topicsThisWeek = memories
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
            .take(10)

        val topicsSummary = if (topicsThisWeek.isNotEmpty()) {
            topicsThisWeek.joinToString("\n") { "• ${it.key} — mentioned ${it.value} time(s)" }
        } else {
            "No dominant topics this week."
        }

        // --- Open Tasks ---
        val openTasks = try { taskDao.getOpenTasks() } catch (_: Exception) { emptyList() }
        val openTasksSummary = if (openTasks.isNotEmpty()) {
            openTasks.take(10).joinToString("\n") { "• ${it.title}" }
        } else {
            "All tasks completed!"
        }

        // --- Promises / Commitments ---
        val commitments = memories.filter {
            it.summary.contains("promise", ignoreCase = true) ||
            it.summary.contains("will", ignoreCase = true) ||
            it.summary.contains("need to", ignoreCase = true)
        }
        val commitmentsSummary = if (commitments.isNotEmpty()) {
            commitments.take(5).joinToString("\n") { "• ${it.summary.take(100)}" }
        } else {
            "No commitments recorded this week."
        }

        // --- People This Week ---
        val peopleThisWeek = memories
            .mapNotNull { memory ->
                val seg = memory.summary
                    .substringAfter("People: ", "")
                    .substringBefore(" |", "")
                seg.ifBlank { null }
            }
            .flatMap { it.split(",").map { p -> p.trim() } }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(10)

        val peopleSummary = if (peopleThisWeek.isNotEmpty()) {
            peopleThisWeek.joinToString(", ") { "${it.key} (${it.value}x)" }
        } else {
            "No specific people identified."
        }

        // --- Build the weekly recap body ---
        val body = buildString {
            appendLine("📊 Weekly Summary")
            appendLine("${memories.size} memories captured over the past 7 days")
            appendLine()
            appendLine("🏷️ Most Discussed Topics")
            appendLine(topicsSummary)
            appendLine()
            appendLine("✅ Open Tasks")
            appendLine(openTasksSummary)
            appendLine()
            appendLine("🤝 Promises & Commitments")
            appendLine(commitmentsSummary)
            appendLine()
            appendLine("👥 People You Interacted With")
            appendLine(peopleSummary)
        }

        recapDao.upsert(
            DailyRecapEntity(
                id = UUID.randomUUID().toString(),
                dateEpochDay = localDate.toEpochDays().toLong(),
                title = "📅 Weekly Recap — Week of ${localDate.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${localDate.dayOfMonth}",
                body = body.trim(),
                createdAt = now.toEpochMilliseconds()
            )
        )

        return Result.success()
    }

    companion object {
        const val WORK_NAME = "weekly_recap"
        private const val WEEK_MS = 7 * 24 * 60 * 60 * 1000L
    }
}
