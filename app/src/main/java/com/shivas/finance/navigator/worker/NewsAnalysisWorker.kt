package com.shivas.finance.navigator.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.shivas.finance.navigator.data.repository.NewsRepository
import com.shivas.finance.navigator.data.repository.PredictionRepository
import com.shivas.finance.navigator.domain.analyzer.StockAnalyzer
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class NewsAnalysisWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val newsRepository: NewsRepository,
    private val predictionRepository: PredictionRepository,
    private val stockAnalyzer: StockAnalyzer
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            // Fetch latest news
            val newsResult = newsRepository.getLatestNews()
            
            if (newsResult.isSuccess) {
                val newsArticles = newsResult.getOrThrow()
                
                // Analyze news and generate predictions
                val predictions = stockAnalyzer.analyzeNewsAndGeneratePredictions(newsArticles)
                
                // Save predictions to database
                if (predictions.isNotEmpty()) {
                    predictionRepository.insertPredictions(predictions)
                }
                
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }
}