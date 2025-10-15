package com.shivas.finance.navigator.data.api

import com.shivas.finance.navigator.data.model.MarketauxResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MarketauxApiService {
    @GET("news/all")
    suspend fun getNews(
        @Query("api_token") apiToken: String,
        @Query("limit") limit: Int = 50,
        @Query("published_after") publishedAfter: String? = null,
        @Query("published_before") publishedBefore: String? = null,
        @Query("sentiment") sentiment: String? = null,
        @Query("entities") entities: String? = null,
        @Query("language") language: String = "en"
    ): Response<MarketauxResponse>
}