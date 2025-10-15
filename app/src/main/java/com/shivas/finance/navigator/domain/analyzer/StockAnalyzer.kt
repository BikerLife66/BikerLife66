package com.shivas.finance.navigator.domain.analyzer

import com.shivas.finance.navigator.data.model.NewsArticle
import com.shivas.finance.navigator.data.model.PredictionAction
import com.shivas.finance.navigator.data.model.StockPrediction
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StockAnalyzer @Inject constructor() {
    
    fun analyzeNewsAndGeneratePredictions(newsArticles: List<NewsArticle>): List<StockPrediction> {
        val predictions = mutableListOf<StockPrediction>()
        
        newsArticles.forEach { article ->
            val stockEntities = article.entities.filter { it.type == "stock" }
            
            stockEntities.forEach { entity ->
                val prediction = analyzeStockFromNews(article, entity)
                if (prediction != null) {
                    predictions.add(prediction)
                }
            }
        }
        
        return predictions
    }
    
    private fun analyzeStockFromNews(article: NewsArticle, entity: com.shivas.finance.navigator.data.model.Entity): StockPrediction? {
        val sentiment = analyzeSentiment(article.title, article.description)
        val action = determineAction(sentiment, article.title, article.description)
        val confidence = calculateConfidence(sentiment, article.title, article.description)
        val reasoning = generateReasoning(article, sentiment, action)
        
        return StockPrediction(
            symbol = entity.symbol,
            companyName = entity.name,
            action = action,
            confidence = confidence,
            newsHeadline = article.title,
            newsUrl = article.url,
            reasoning = reasoning
        )
    }
    
    private fun analyzeSentiment(title: String, description: String): SentimentScore {
        val text = "$title $description".lowercase()
        
        val positiveWords = listOf(
            "profit", "growth", "increase", "rise", "up", "gain", "surge", "boost",
            "positive", "strong", "excellent", "outstanding", "beat", "exceed",
            "breakthrough", "success", "win", "victory", "acquisition", "merger",
            "expansion", "launch", "innovation", "breakthrough", "record", "high"
        )
        
        val negativeWords = listOf(
            "loss", "decline", "decrease", "fall", "down", "drop", "plunge", "crash",
            "negative", "weak", "poor", "miss", "disappoint", "fail", "failure",
            "crisis", "scandal", "investigation", "lawsuit", "bankruptcy", "layoff",
            "cut", "reduction", "downgrade", "warning", "concern", "risk"
        )
        
        val positiveCount = positiveWords.count { text.contains(it) }
        val negativeCount = negativeWords.count { text.contains(it) }
        
        val totalWords = text.split(" ").size
        val positiveRatio = positiveCount.toFloat() / totalWords
        val negativeRatio = negativeCount.toFloat() / totalWords
        
        return SentimentScore(
            positive = positiveRatio,
            negative = negativeRatio,
            neutral = 1.0f - positiveRatio - negativeRatio
        )
    }
    
    private fun determineAction(sentiment: SentimentScore, title: String, description: String): PredictionAction {
        val text = "$title $description".lowercase()
        
        // Check for specific action words
        when {
            text.contains("buy") || text.contains("purchase") || text.contains("acquire") -> return PredictionAction.BUY
            text.contains("sell") || text.contains("divest") || text.contains("exit") -> return PredictionAction.SELL
            text.contains("hold") || text.contains("maintain") || text.contains("keep") -> return PredictionAction.HOLD
        }
        
        // Determine based on sentiment
        return when {
            sentiment.positive > 0.1f && sentiment.positive > sentiment.negative -> PredictionAction.BUY
            sentiment.negative > 0.1f && sentiment.negative > sentiment.positive -> PredictionAction.SELL
            else -> PredictionAction.HOLD
        }
    }
    
    private fun calculateConfidence(sentiment: SentimentScore, title: String, description: String): Float {
        val text = "$title $description".lowercase()
        
        // Base confidence on sentiment strength
        val sentimentStrength = maxOf(sentiment.positive, sentiment.negative)
        
        // Increase confidence for specific financial terms
        val financialTerms = listOf(
            "earnings", "revenue", "profit", "loss", "guidance", "forecast",
            "analyst", "upgrade", "downgrade", "target", "price", "valuation"
        )
        
        val financialTermCount = financialTerms.count { text.contains(it) }
        val financialBonus = (financialTermCount * 0.1f).coerceAtMost(0.3f)
        
        // Increase confidence for recent news (assuming recent news is more relevant)
        val recencyBonus = 0.1f
        
        return (sentimentStrength + financialBonus + recencyBonus).coerceIn(0.1f, 0.95f)
    }
    
    private fun generateReasoning(article: NewsArticle, sentiment: SentimentScore, action: PredictionAction): String {
        val sentimentDescription = when {
            sentiment.positive > sentiment.negative -> "positive sentiment"
            sentiment.negative > sentiment.positive -> "negative sentiment"
            else -> "neutral sentiment"
        }
        
        return "Based on $sentimentDescription in the news: \"${article.title}\". " +
                "The analysis suggests a $action recommendation due to market sentiment and news content."
    }
    
    private data class SentimentScore(
        val positive: Float,
        val negative: Float,
        val neutral: Float
    )
}