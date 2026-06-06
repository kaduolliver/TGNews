package com.example.techglobalnews.data.remote.api

import com.example.techglobalnews.data.remote.dto.gnews.GNewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GNewsApi {

    @GET("search")
    suspend fun searchTechNews(
        @Query("q") query: String = "technology",
        @Query("lang") language: String = "pt",
        @Query("max") max: Int = 10,
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("apikey") apiKey: String
    ): GNewsResponseDto
}