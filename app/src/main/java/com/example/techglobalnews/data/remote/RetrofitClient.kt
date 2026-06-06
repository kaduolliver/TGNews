package com.example.techglobalnews.data.remote

import com.example.techglobalnews.data.remote.api.GNewsApi
import com.example.techglobalnews.data.remote.api.HackerNewsApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val GNEWS_BASE_URL = "https://gnews.io/api/v4/"
    private const val HACKER_NEWS_BASE_URL = "https://hacker-news.firebaseio.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val gNewsApi: GNewsApi = Retrofit.Builder()
        .baseUrl(GNEWS_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GNewsApi::class.java)

    val hackerNewsApi: HackerNewsApi = Retrofit.Builder()
        .baseUrl(HACKER_NEWS_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(HackerNewsApi::class.java)
}