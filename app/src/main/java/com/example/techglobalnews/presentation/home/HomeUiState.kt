package com.example.techglobalnews.presentation.home

import com.example.techglobalnews.domain.model.News

data class HomeUiState(
    val isLoading: Boolean = false,
    val news: List<News> = emptyList(),
    val error: String? = null,
    val selectedCategory: String = "Tudo"
)