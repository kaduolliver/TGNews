package com.example.techglobalnews.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.techglobalnews.domain.model.News
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.newsDataStore by preferencesDataStore(name = "news_local_store")

class NewsLocalDataStore(
    private val context: Context
) {
    private val gson = Gson()

    private val favoriteNewsKey = stringSetPreferencesKey("favorite_news")
    private val viewedNewsKey = stringSetPreferencesKey("viewed_news")

    val favoriteNews: Flow<List<News>> =
        context.newsDataStore.data.map { preferences ->
            preferences[favoriteNewsKey]
                .orEmpty()
                .mapNotNull { json ->
                    runCatching {
                        gson.fromJson(json, News::class.java)
                    }.getOrNull()
                }
        }

    val viewedNews: Flow<List<News>> =
        context.newsDataStore.data.map { preferences ->
            preferences[viewedNewsKey]
                .orEmpty()
                .mapNotNull { json ->
                    runCatching {
                        gson.fromJson(json, News::class.java)
                    }.getOrNull()
                }
        }

    suspend fun toggleFavorite(news: News) {
        context.newsDataStore.edit { preferences ->
            val current = preferences[favoriteNewsKey].orEmpty().toMutableSet()
            val currentNews = current.mapNotNull { json ->
                runCatching {
                    gson.fromJson(json, News::class.java)
                }.getOrNull()
            }

            val alreadyFavorite = currentNews.any { it.id == news.id }

            if (alreadyFavorite) {
                current.removeAll { json ->
                    runCatching {
                        gson.fromJson(json, News::class.java).id == news.id
                    }.getOrDefault(false)
                }
            } else {
                current.add(gson.toJson(news))
            }

            preferences[favoriteNewsKey] = current
        }
    }

    suspend fun markAsViewed(news: News) {
        context.newsDataStore.edit { preferences ->
            val current = preferences[viewedNewsKey].orEmpty().toMutableSet()

            current.removeAll { json ->
                runCatching {
                    gson.fromJson(json, News::class.java).id == news.id
                }.getOrDefault(false)
            }

            current.add(gson.toJson(news))

            preferences[viewedNewsKey] = current
        }
    }

    fun isFavoriteFlow(newsId: String): Flow<Boolean> =
        favoriteNews.map { list ->
            list.any { it.id == newsId }
        }
}