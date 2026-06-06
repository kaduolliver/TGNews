package com.example.techglobalnews.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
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
fun DetailsScreen(
    news: News?,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onViewedNewsClick: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val coroutineScope = rememberCoroutineScope()

    val localDataStore = remember {
        NewsLocalDataStore(context)
    }

    if (news == null) {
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Notícia não encontrada",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(onClick = onBackClick) {
                    Text("Voltar")
                }
            }
        }

        return
    }

    val isFavorite by localDataStore
        .isFavoriteFlow(news.id)
        .collectAsState(initial = false)

    LaunchedEffect(news.id) {
        localDataStore.markAsViewed(news)
    }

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
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                shape = RoundedCornerShape(28.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.45f)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        AsyncImage(
                            model = news.imageUrl,
                            contentDescription = news.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.45f)
                                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        ProviderBadge(news)

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = news.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!news.description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = news.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = "Fonte: ${news.source}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(
                            onClick = onFavoriteClick@{
                                coroutineScope.launch {
                                    localDataStore.toggleFavorite(news)
                                }
                            }
                        ) {
                            Text(
                                text = if (isFavorite) "★ Remover dos favoritos" else "☆ Adicionar aos favoritos",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                news.url?.let { uriHandler.openUri(it) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            enabled = !news.url.isNullOrBlank()
                        ) {
                            Text("Abrir notícia completa")
                        }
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold
        )
    }
}