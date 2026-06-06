package com.example.techglobalnews.presentation.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.techglobalnews.core.ui.AppHeader
import com.example.techglobalnews.data.local.NewsLocalDataStore
import com.example.techglobalnews.domain.model.News
import com.example.techglobalnews.domain.model.NewsProvider
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onViewedNewsClick: () -> Unit,
    onNewsClick: (News) -> Unit
) {
    val context = LocalContext.current
    val dataStore = remember { NewsLocalDataStore(context) }
    val favorites by dataStore.favoriteNews.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppHeader(
            onHomeClick = onHomeClick,
            onFavoritesClick = onFavoritesClick,
            onViewedNewsClick = onViewedNewsClick
        )

        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Favoritos",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (favorites.isEmpty()) {
                Text(
                    text = "Nenhuma notícia favorita ainda.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(favorites, key = { it.id }) { item ->
                        SavedNewsCard(
                            news = item,
                            showUnfavoriteButton = true,
                            onClick = { onNewsClick(item) },
                            onUnfavoriteClick = {
                                coroutineScope.launch {
                                    dataStore.toggleFavorite(item)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedNewsCard(
    news: News,
    showUnfavoriteButton: Boolean,
    onClick: () -> Unit,
    onUnfavoriteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = news.imageUrl,
                contentDescription = news.title,
                modifier = Modifier
                    .width(82.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                ProviderBadge(news)

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = news.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (showUnfavoriteButton) {
                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = onUnfavoriteClick,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                    ) {
                        Text("Desfavoritar")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderBadge(news: News) {
    val providerName = when (news.provider) {
        NewsProvider.GNEWS -> "GNews"
        NewsProvider.HACKER_NEWS -> "Hacker News"
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = "$providerName • ${news.category}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold
        )
    }
}