package com.example.techglobalnews.data.remote.dto.hackernews

data class HackerNewsStoryDto(
    val id: Long?,
    val by: String?,
    val title: String?,
    val url: String?,
    val score: Int?,
    val time: Long?,
    val type: String?
)