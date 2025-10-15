package com.shivas.finance.navigator.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.shivas.finance.navigator.R
import com.shivas.finance.navigator.data.repository.PredictionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class NotificationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val predictionRepository: PredictionRepository
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        private const val CHANNEL_ID = "finance_navigator_channel"
        private const val NOTIFICATION_ID = 1
    }
    
    override suspend fun doWork(): Result {
        return try {
            val predictions = predictionRepository.getActivePredictions()
            val latestPredictions = predictions.first()
            
            if (latestPredictions.isNotEmpty()) {
                sendNotification(latestPredictions)
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    private fun sendNotification(predictions: List<com.shivas.finance.navigator.data.model.StockPrediction>) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Finance Navigator",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Stock predictions and market analysis"
        }
        notificationManager.createNotificationChannel(channel)
        
        // Create notification
        val buyPredictions = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.BUY }
        val sellPredictions = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.SELL }
        
        val title = "New Stock Predictions Available"
        val content = "BUY: ${buyPredictions.size} stocks | SELL: ${sellPredictions.size} stocks"
        
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}