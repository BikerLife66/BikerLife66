package com.shivas.finance.navigator.data.repository

import com.shivas.finance.navigator.data.database.dao.StockPredictionDao
import com.shivas.finance.navigator.data.database.dao.WinLossRecordDao
import com.shivas.finance.navigator.data.model.StockPrediction
import com.shivas.finance.navigator.data.model.WinLossRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PredictionRepository @Inject constructor(
    private val stockPredictionDao: StockPredictionDao,
    private val winLossRecordDao: WinLossRecordDao
) {
    
    fun getAllPredictions(): Flow<List<StockPrediction>> = stockPredictionDao.getAllPredictions()
    
    fun getActivePredictions(): Flow<List<StockPrediction>> = stockPredictionDao.getActivePredictions()
    
    fun getExecutedPredictions(): Flow<List<StockPrediction>> = stockPredictionDao.getExecutedPredictions()
    
    fun getPredictionsBySymbol(symbol: String): Flow<List<StockPrediction>> = 
        stockPredictionDao.getPredictionsBySymbol(symbol)
    
    suspend fun getPredictionById(id: Long): StockPrediction? = 
        stockPredictionDao.getPredictionById(id)
    
    suspend fun insertPrediction(prediction: StockPrediction): Long = 
        stockPredictionDao.insertPrediction(prediction)
    
    suspend fun insertPredictions(predictions: List<StockPrediction>) = 
        stockPredictionDao.insertPredictions(predictions)
    
    suspend fun updatePrediction(prediction: StockPrediction) = 
        stockPredictionDao.updatePrediction(prediction)
    
    suspend fun deletePrediction(prediction: StockPrediction) = 
        stockPredictionDao.deletePrediction(prediction)
    
    suspend fun getWinLossRecord(): Flow<WinLossRecord?> = winLossRecordDao.getLatestRecord()
    
    suspend fun updateWinLossRecord() {
        val totalExecuted = stockPredictionDao.getTotalExecutedPredictions()
        val correctPredictions = stockPredictionDao.getCorrectPredictions()
        val averageGainLoss = stockPredictionDao.getAverageGainLoss() ?: 0.0
        
        val winRate = if (totalExecuted > 0) correctPredictions.toFloat() / totalExecuted else 0.0f
        val incorrectPredictions = totalExecuted - correctPredictions
        
        val record = WinLossRecord(
            totalPredictions = totalExecuted,
            correctPredictions = correctPredictions,
            incorrectPredictions = incorrectPredictions,
            winRate = winRate,
            totalGainLoss = averageGainLoss * totalExecuted,
            lastUpdated = Date()
        )
        
        winLossRecordDao.insertRecord(record)
    }
    
    suspend fun executePrediction(predictionId: Long, actualPrice: Double) {
        val prediction = getPredictionById(predictionId) ?: return
        
        val actualGainLoss = when (prediction.action) {
            com.shivas.finance.navigator.data.model.PredictionAction.BUY -> 
                actualPrice - (prediction.currentPrice ?: 0.0)
            com.shivas.finance.navigator.data.model.PredictionAction.SELL -> 
                (prediction.currentPrice ?: 0.0) - actualPrice
            com.shivas.finance.navigator.data.model.PredictionAction.HOLD -> 0.0
        }
        
        val isCorrect = when (prediction.action) {
            com.shivas.finance.navigator.data.model.PredictionAction.BUY -> actualGainLoss > 0
            com.shivas.finance.navigator.data.model.PredictionAction.SELL -> actualGainLoss > 0
            com.shivas.finance.navigator.data.model.PredictionAction.HOLD -> true
        }
        
        val updatedPrediction = prediction.copy(
            isExecuted = true,
            actualPrice = actualPrice,
            actualGainLoss = actualGainLoss,
            isCorrect = isCorrect
        )
        
        updatePrediction(updatedPrediction)
        updateWinLossRecord()
    }
    
    suspend fun cleanupOldPredictions() {
        val cutoffDate = Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000) // 30 days ago
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
        stockPredictionDao.deleteOldPredictions(formatter.format(cutoffDate))
    }
}