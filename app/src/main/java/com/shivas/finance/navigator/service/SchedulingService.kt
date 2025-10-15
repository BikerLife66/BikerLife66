package com.shivas.finance.navigator.service

import android.content.Context
import androidx.work.*
import com.shivas.finance.navigator.worker.NewsAnalysisWorker
import com.shivas.finance.navigator.worker.NotificationWorker
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SchedulingService @Inject constructor() {
    
    companion object {
        private val SCHEDULED_TIMES = listOf(
            LocalTime.of(8, 15),
            LocalTime.of(8, 30),
            LocalTime.of(8, 45),
            LocalTime.of(11, 0),
            LocalTime.of(11, 15),
            LocalTime.of(11, 45),
            LocalTime.of(15, 0),
            LocalTime.of(15, 15),
            LocalTime.of(15, 30)
        )
        
        private const val NEWS_ANALYSIS_WORK_NAME = "news_analysis_work"
        private const val NOTIFICATION_WORK_NAME = "notification_work"
    }
    
    fun scheduleNewsAnalysis(context: Context) {
        val workManager = WorkManager.getInstance(context)
        
        // Cancel existing work
        workManager.cancelUniqueWork(NEWS_ANALYSIS_WORK_NAME)
        
        // Schedule for each time
        SCHEDULED_TIMES.forEach { scheduledTime ->
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val workRequest = PeriodicWorkRequestBuilder<NewsAnalysisWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(scheduledTime))
                .setConstraints(constraints)
                .addTag("news_analysis")
                .build()
            
            workManager.enqueueUniqueWork(
                "${NEWS_ANALYSIS_WORK_NAME}_${scheduledTime.hour}_${scheduledTime.minute}",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
    
    fun scheduleNotifications(context: Context) {
        val workManager = WorkManager.getInstance(context)
        
        // Cancel existing work
        workManager.cancelUniqueWork(NOTIFICATION_WORK_NAME)
        
        // Schedule notifications 5 minutes after each news analysis
        SCHEDULED_TIMES.forEach { scheduledTime ->
            val notificationTime = scheduledTime.plusMinutes(5)
            
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(notificationTime))
                .setConstraints(constraints)
                .addTag("notification")
                .build()
            
            workManager.enqueueUniqueWork(
                "${NOTIFICATION_WORK_NAME}_${notificationTime.hour}_${notificationTime.minute}",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
    
    private fun calculateInitialDelay(scheduledTime: LocalTime): Long {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        val scheduledDateTime = today.atTime(scheduledTime)
        
        val delay = if (scheduledDateTime.isAfter(now)) {
            java.time.Duration.between(now, scheduledDateTime).toMillis()
        } else {
            // If time has passed today, schedule for tomorrow
            val tomorrow = today.plusDays(1)
            val tomorrowScheduled = tomorrow.atTime(scheduledTime)
            java.time.Duration.between(now, tomorrowScheduled).toMillis()
        }
        
        return delay
    }
    
    fun cancelAllScheduledWork(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWork()
    }
}