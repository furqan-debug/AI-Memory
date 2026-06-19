package com.axiora.app.core.proactive

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import android.app.NotificationManager
import android.app.NotificationChannel
import android.os.Build
import androidx.core.app.NotificationCompat

@HiltWorker
class ProactiveWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val insightGenerator: InsightGenerator
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val insights = insightGenerator.generatePendingCommitmentInsights()
            
            if (insights.isNotEmpty()) {
                showInsightNotification(insights)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showInsightNotification(insights: List<String>) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "axiora_proactive",
                "Axiora Insights",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val style = NotificationCompat.InboxStyle()
        insights.forEach { style.addLine(it) }

        val notification = NotificationCompat.Builder(applicationContext, "axiora_proactive")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Axiora Intelligence")
            .setContentText("You have ${insights.size} new insights")
            .setStyle(style)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(2001, notification)
    }

    companion object {
        const val WORK_NAME = "proactive_intelligence_worker"
    }
}
