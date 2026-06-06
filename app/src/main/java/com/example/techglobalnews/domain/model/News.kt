package com.example.techglobalnews.domain.model

data class News(
    val id: String,
    val title: String,
    val description: String?,
    val url: String?,
    val imageUrl: String?,
    val source: String,
    val publishedAt: String?,
    val category: String,
    val provider: NewsProvider
)

enum class NewsProvider {
    GNEWS,
    HACKER_NEWS
}