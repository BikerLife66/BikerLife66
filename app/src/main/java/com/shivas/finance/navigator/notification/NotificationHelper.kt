package com.shivas.finance.navigator.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import android.R as AndroidR
import com.shivas.finance.navigator.data.model.StockPrediction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor() {
    
    companion object {
        private const val CHANNEL_ID = "finance_navigator_channel"
        private const val CHANNEL_NAME = "Finance Navigator"
        private const val CHANNEL_DESCRIPTION = "Stock predictions and market analysis notifications"
        private const val NOTIFICATION_ID = 1
    }
    
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                setShowBadge(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun sendPredictionNotification(
        context: Context,
        predictions: List<StockPrediction>
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val buyPredictions = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.BUY }
        val sellPredictions = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.SELL }
        
        val title = "📈 New Stock Predictions"
        val content = "BUY: ${buyPredictions.size} | SELL: ${sellPredictions.size} | HOLD: ${predictions.size - buyPredictions.size - sellPredictions.size}"
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(AndroidR.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(generateDetailedContent(predictions))
            )
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    fun sendHighConfidenceNotification(
        context: Context,
        prediction: StockPrediction
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val title = "🚨 High Confidence Alert"
        val content = "${prediction.action} ${prediction.symbol} - ${(prediction.confidence * 100).toInt()}% confidence"
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(AndroidR.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setAutoCancel(true)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${prediction.reasoning}\n\nNews: ${prediction.newsHeadline}")
            )
            .build()
        
        notificationManager.notify(prediction.symbol.hashCode(), notification)
    }
    
    private fun generateDetailedContent(predictions: List<StockPrediction>): String {
        val buyStocks = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.BUY }
            .joinToString("\n") { "• ${it.symbol} (${(it.confidence * 100).toInt()}%)" }
        
        val sellStocks = predictions.filter { it.action == com.shivas.finance.navigator.data.model.PredictionAction.SELL }
            .joinToString("\n") { "• ${it.symbol} (${(it.confidence * 100).toInt()}%)" }
        
        return buildString {
            if (buyStocks.isNotEmpty()) {
                append("BUY Recommendations:\n$buyStocks\n\n")
            }
            if (sellStocks.isNotEmpty()) {
                append("SELL Recommendations:\n$sellStocks")
            }
        }
    }
}