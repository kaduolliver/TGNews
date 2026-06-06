package com.example.techglobalnews.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.techglobalnews.presentation.details.DetailsScreen
import com.example.techglobalnews.presentation.details.NewsSelectionStore
import com.example.techglobalnews.presentation.favorites.FavoritesScreen
import com.example.techglobalnews.presentation.home.HomeScreen
import com.example.techglobalnews.presentation.viewed.ViewedNewsScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNewsClick = { news ->
                    NewsSelectionStore.selectedNews = news
                    navController.navigate(Screen.Details.route)
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route) {
                        launchSingleTop = true
                    }
                },
                onViewedNewsClick = {
                    navController.navigate(Screen.ViewedNews.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Details.route) {
            DetailsScreen(
                news = NewsSelectionStore.selectedNews,
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route) {
                        launchSingleTop = true
                    }
                },
                onViewedNewsClick = {
                    navController.navigate(Screen.ViewedNews.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onFavoritesClick = {

                },
                onViewedNewsClick = {
                    navController.navigate(Screen.ViewedNews.route) {
                        launchSingleTop = true
                    }
                },
                onNewsClick = { news ->
                    NewsSelectionStore.selectedNews = news
                    navController.navigate(Screen.Details.route)
                }
            )
        }

        composable(Screen.ViewedNews.route) {
            ViewedNewsScreen(
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onFavoritesClick = {
                    navController.navigate(Screen.Favorites.route) {
                        launchSingleTop = true
                    }
                },
                onViewedNewsClick = {

                },
                onNewsClick = { news ->
                    NewsSelectionStore.selectedNews = news
                    navController.navigate(Screen.Details.route)
                }
            )
        }
    }
}