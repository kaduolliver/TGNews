package com.example.techglobalnews.domain.repository

import com.example.techglobalnews.domain.model.News

interface NewsRepository {
    suspend fun getMixedTechNews(): List<News>

    suspend fun searchNews(
        query: String
    ): List<News>
}