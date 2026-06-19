package com.memoryos.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.memoryos.app.workers.DailyRecapWorker
import com.memoryos.app.workers.WeeklyRecapWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class MemoryOsApplication : Application(), Configuration.Provider {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        scheduleRecapWorkers()
    }

    private fun scheduleRecapWorkers() {
        val workManager = WorkManager.getInstance(this)

        // Constraints: prefer when device is idle and charging for battery friendliness
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        // Schedule Daily Recap — once every 24 hours
        val dailyRequest = PeriodicWorkRequestBuilder<DailyRecapWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .setInitialDelay(1, TimeUnit.HOURS) // Give the app time to collect data on first install
            .build()

        workManager.enqueueUniquePeriodicWork(
            DailyRecapWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            dailyRequest
        )

        // Schedule Weekly Recap — once every 7 days
        val weeklyRequest = PeriodicWorkRequestBuilder<WeeklyRecapWorker>(
            repeatInterval = 7,
            repeatIntervalTimeUnit = TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .setInitialDelay(7, TimeUnit.DAYS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WeeklyRecapWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            weeklyRequest
        )
    }
}
