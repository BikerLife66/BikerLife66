package com.shivas.finance.navigator.data.repository

import com.shivas.finance.navigator.data.api.MarketauxApiService
import com.shivas.finance.navigator.data.model.NewsArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepository @Inject constructor(
    private val apiService: MarketauxApiService
) {
    
    companion object {
        private const val API_TOKEN = "YOUR_MARKETAUX_API_TOKEN" // Replace with actual API token
    }
    
    suspend fun getLatestNews(): Result<List<NewsArticle>> = withContext(Dispatchers.IO) {
        try {
            val currentTime = Date()
            val oneHourAgo = Date(currentTime.time - 60 * 60 * 1000) // 1 hour ago
            
            val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val publishedAfter = formatter.format(oneHourAgo)
            
            val response = apiService.getNews(
                apiToken = API_TOKEN,
                limit = 50,
                publishedAfter = publishedAfter,
                language = "en"
            )
            
            if (response.isSuccessful) {
                val newsArticles = response.body()?.data ?: emptyList()
                Result.success(newsArticles)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getNewsBySentiment(sentiment: String): Result<List<NewsArticle>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNews(
                apiToken = API_TOKEN,
                limit = 50,
                sentiment = sentiment,
                language = "en"
            )
            
            if (response.isSuccessful) {
                val newsArticles = response.body()?.data ?: emptyList()
                Result.success(newsArticles)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getNewsByEntities(entities: List<String>): Result<List<NewsArticle>> = withContext(Dispatchers.IO) {
        try {
            val entitiesString = entities.joinToString(",")
            val response = apiService.getNews(
                apiToken = API_TOKEN,
                limit = 50,
                entities = entitiesString,
                language = "en"
            )
            
            if (response.isSuccessful) {
                val newsArticles = response.body()?.data ?: emptyList()
                Result.success(newsArticles)
            } else {
                Result.failure(Exception("API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}