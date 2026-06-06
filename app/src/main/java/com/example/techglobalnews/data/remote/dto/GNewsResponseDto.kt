package com.example.techglobalnews.data.remote.dto.gnews

data class GNewsResponseDto(
    val totalArticles: Int?,
    val articles: List<GNewsArticleDto>?
)

data class GNewsArticleDto(
    val title: String?,
    val description: String?,
    val content: String?,
    val url: String?,
    val image: String?,
    val publishedAt: String?,
    val source: GNewsSourceDto?
)

data class GNewsSourceDto(
    val name: String?,
    val url: String?
)