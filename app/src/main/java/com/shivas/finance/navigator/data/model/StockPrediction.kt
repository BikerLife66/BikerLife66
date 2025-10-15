package com.shivas.finance.navigator.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
data class StockPrediction(
    val id: Long = 0,
    val symbol: String,
    val companyName: String,
    val action: PredictionAction,
    val confidence: Float, // 0.0 to 1.0
    val newsHeadline: String,
    val newsUrl: String,
    val reasoning: String,
    val predictedPrice: Double? = null,
    val currentPrice: Double? = null,
    val createdAt: Date = Date(),
    val isExecuted: Boolean = false,
    val actualPrice: Double? = null,
    val actualGainLoss: Double? = null,
    val isCorrect: Boolean? = null
) : Parcelable

enum class PredictionAction {
    BUY, SELL, HOLD
}

@Parcelize
data class WinLossRecord(
    val id: Long = 0,
    val totalPredictions: Int = 0,
    val correctPredictions: Int = 0,
    val incorrectPredictions: Int = 0,
    val winRate: Float = 0.0f,
    val totalGainLoss: Double = 0.0,
    val lastUpdated: Date = Date()
) : Parcelable