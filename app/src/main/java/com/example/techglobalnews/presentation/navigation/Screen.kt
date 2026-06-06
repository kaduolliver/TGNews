package com.example.techglobalnews.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Details : Screen("details")
    data object Favorites : Screen("favorites")
    data object ViewedNews : Screen("viewed_news")
}