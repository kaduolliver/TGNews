package com.example.techglobalnews.di

data class News(
    val id: Long,
    val title: String,
    val author: String,
    val url: String?,
    val score: Int,
    val time: Long
)