package com.shivas.finance.navigator.data.model

data class MarketauxResponse(
    val data: List<NewsArticle>,
    val meta: Meta
)

data class Meta(
    val found: Int,
    val returned: Int,
    val page: Int
)