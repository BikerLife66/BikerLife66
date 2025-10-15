package com.shivas.finance.navigator.service

import android.content.Context
import androidx.work.*
import com.shivas.finance.navigator.worker.NewsAnalysisWorker
import com.shivas.finance.navigator.worker.NotificationWorker
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SchedulingService @Inject constructor() {
    
    companion object {
        private val SCHEDULED_TIMES = listOf(
            Pair(8, 15),
            Pair(8, 30),
            Pair(8, 45),
            Pair(11, 0),
            Pair(11, 15),
            Pair(11, 45),
            Pair(15, 0),
            Pair(15, 15),
            Pair(15, 30)
        )
        
        private const val NEWS_ANALYSIS_WORK_NAME = "news_analysis_work"
        private const val NOTIFICATION_WORK_NAME = "notification_work"
    }
    
    fun scheduleNewsAnalysis(context: Context) {
        val workManager = WorkManager.getInstance(context)
        
        // Cancel existing work
        workManager.cancelUniqueWork(NEWS_ANALYSIS_WORK_NAME)
        
        // Schedule for each time
        SCHEDULED_TIMES.forEach { (hour, minute) ->
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val workRequest = PeriodicWorkRequestBuilder<NewsAnalysisWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(hour, minute))
                .setConstraints(constraints)
                .addTag("news_analysis")
                .build()
            
            workManager.enqueueUniqueWork(
                "${NEWS_ANALYSIS_WORK_NAME}_${hour}_${minute}",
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
        SCHEDULED_TIMES.forEach { (hour, minute) ->
            val notificationHour = if (minute + 5 >= 60) (hour + 1) % 24 else hour
            val notificationMinute = (minute + 5) % 60
            
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            
            val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(notificationHour, notificationMinute))
                .setConstraints(constraints)
                .addTag("notification")
                .build()
            
            workManager.enqueueUniqueWork(
                "${NOTIFICATION_WORK_NAME}_${notificationHour}_${notificationMinute}",
                ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }
    }
    
    private fun calculateInitialDelay(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val scheduledTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        val delay = if (scheduledTime.after(now)) {
            scheduledTime.timeInMillis - now.timeInMillis
        } else {
            // If time has passed today, schedule for tomorrow
            scheduledTime.add(Calendar.DAY_OF_MONTH, 1)
            scheduledTime.timeInMillis - now.timeInMillis
        }
        
        return delay
    }
    
    fun cancelAllScheduledWork(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWork()
    }
}