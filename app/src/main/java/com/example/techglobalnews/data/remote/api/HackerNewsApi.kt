package com.example.techglobalnews.data.remote.api

import com.example.techglobalnews.data.remote.dto.hackernews.HackerNewsStoryDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HackerNewsApi {

    @GET("v0/topstories.json")
    suspend fun getTopStories(): List<Long>

    @GET("v0/item/{id}.json")
    suspend fun getStory(
        @Path("id") id: Long
    ): HackerNewsStoryDto
}