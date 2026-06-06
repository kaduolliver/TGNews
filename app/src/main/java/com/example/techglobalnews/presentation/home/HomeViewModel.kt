package com.example.techglobalnews.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.techglobalnews.data.remote.RetrofitClient
import com.example.techglobalnews.data.repository.NewsRepositoryImpl
import com.example.techglobalnews.domain.model.News
import com.example.techglobalnews.domain.repository.NewsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository: NewsRepository = NewsRepositoryImpl(
        gNewsApi = RetrofitClient.gNewsApi,
        hackerNewsApi = RetrofitClient.hackerNewsApi
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var initialNews: List<News> = emptyList()

    private var searchJob: Job? = null

    init {
        loadNews()
    }

    fun selectCategory(category: String) {
        _uiState.value = _uiState.value.copy(
            selectedCategory = category
        )
    }

    fun loadNews() {
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val news = repository.getMixedTechNews()

                initialNews = news

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    news = news,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Erro ao carregar notícias"
                )
            }
        }
    }

    fun searchNews(query: String) {
        searchJob?.cancel()

        if (query.isBlank()) {
            restoreHome()
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val news = repository.searchNews(query)

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    news = news,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Erro ao buscar notícias"
                )
            }
        }
    }

    fun restoreHome() {
        searchJob?.cancel()

        if (initialNews.isNotEmpty()) {
            _uiState.value = _uiState.value.copy(
                selectedCategory = "Tudo",
                news = initialNews,
                isLoading = false,
                error = null
            )
        } else {
            _uiState.value = _uiState.value.copy(
                selectedCategory = "Tudo"
            )

            loadNews()
        }
    }
}