package com.example.techglobalnews.data.remote.dto

data class StoryDto(
    val id: Long,
    val by: String?,
    val title: String?,
    val url: String?,
    val score: Int?,
    val time: Long?
)