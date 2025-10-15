package com.shivas.finance.navigator.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class NewsArticle(
    val title: String,
    val description: String,
    val url: String,
    val publishedAt: String,
    val source: String,
    val sentiment: String? = null,
    val entities: List<Entity> = emptyList()
) : Parcelable

@Parcelize
data class Entity(
    val symbol: String,
    val name: String,
    val exchange: String,
    val country: String,
    val type: String,
    val industry: String? = null
) : Parcelable