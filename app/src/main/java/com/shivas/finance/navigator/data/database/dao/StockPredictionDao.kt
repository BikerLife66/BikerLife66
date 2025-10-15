package com.shivas.finance.navigator.data.database.dao

import androidx.room.*
import com.shivas.finance.navigator.data.model.StockPrediction
import kotlinx.coroutines.flow.Flow

@Dao
interface StockPredictionDao {
    
    @Query("SELECT * FROM stock_predictions ORDER BY createdAt DESC")
    fun getAllPredictions(): Flow<List<StockPrediction>>
    
    @Query("SELECT * FROM stock_predictions WHERE isExecuted = 0 ORDER BY createdAt DESC")
    fun getActivePredictions(): Flow<List<StockPrediction>>
    
    @Query("SELECT * FROM stock_predictions WHERE isExecuted = 1 ORDER BY createdAt DESC")
    fun getExecutedPredictions(): Flow<List<StockPrediction>>
    
    @Query("SELECT * FROM stock_predictions WHERE symbol = :symbol ORDER BY createdAt DESC")
    fun getPredictionsBySymbol(symbol: String): Flow<List<StockPrediction>>
    
    @Query("SELECT * FROM stock_predictions WHERE id = :id")
    suspend fun getPredictionById(id: Long): StockPrediction?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: StockPrediction): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPredictions(predictions: List<StockPrediction>)
    
    @Update
    suspend fun updatePrediction(prediction: StockPrediction)
    
    @Delete
    suspend fun deletePrediction(prediction: StockPrediction)
    
    @Query("DELETE FROM stock_predictions WHERE createdAt < :cutoffDate")
    suspend fun deleteOldPredictions(cutoffDate: String)
    
    @Query("SELECT COUNT(*) FROM stock_predictions WHERE isExecuted = 1")
    suspend fun getTotalExecutedPredictions(): Int
    
    @Query("SELECT COUNT(*) FROM stock_predictions WHERE isExecuted = 1 AND isCorrect = 1")
    suspend fun getCorrectPredictions(): Int
    
    @Query("SELECT AVG(actualGainLoss) FROM stock_predictions WHERE isExecuted = 1 AND actualGainLoss IS NOT NULL")
    suspend fun getAverageGainLoss(): Double?
}