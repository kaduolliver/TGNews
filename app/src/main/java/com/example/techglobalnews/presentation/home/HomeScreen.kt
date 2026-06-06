package com.example.techglobalnews.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.techglobalnews.domain.model.News
import com.example.techglobalnews.domain.model.NewsProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import kotlin.random.Random
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.techglobalnews.core.ui.AppHeader

@Composable
fun HomeScreen(
    onNewsClick: (News) -> Unit,
    onFavoritesClick: () -> Unit,
    onViewedNewsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when {
        uiState.isLoading -> LoadingScreen()

        uiState.error != null -> {
            ErrorScreen(message = uiState.error ?: "Erro desconhecido")
        }

        else -> {
            HomeContent(
                news = uiState.news,
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = viewModel::selectCategory,
                onNewsClick = onNewsClick,
                onSearch = viewModel::searchNews,
                onRestoreHome = viewModel::restoreHome,
                onFavoritesClick = onFavoritesClick,
                onViewedNewsClick = onViewedNewsClick
            )
        }
    }
}

@Composable
private fun HomeContent(
    news: List<News>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onNewsClick: (News) -> Unit,
    onSearch: (String) -> Unit,
    onRestoreHome: () -> Unit,
    onFavoritesClick: () -> Unit,
    onViewedNewsClick: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val categories = listOf(
        "Tudo",
        "AI",
        "Dev",
        "Hardware",
        "Mobile",
        "Cybersecurity",
        "Tech"
    )

    val gNews = news.filter { it.provider == NewsProvider.GNEWS }
    val hackerNews = news.filter { it.provider == NewsProvider.HACKER_NEWS }

    val gNewsHero = gNews.firstOrNull()
    val hackerNewsHero = hackerNews.firstOrNull()

    val gNewsCards = gNews.drop(1).take(5)
    val hackerNewsCards = hackerNews.drop(1).take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AppHeader(
                onHomeClick = {
                    searchQuery = ""
                    onRestoreHome()
                },
                onFavoritesClick = onFavoritesClick,
                onViewedNewsClick = onViewedNewsClick
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = { Text("Buscar notícias dos últimos 7 dias...") },
                shape = RoundedCornerShape(18.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search,
                    autoCorrectEnabled = false
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        if (searchQuery.isNotBlank()) {
                            onSearch(searchQuery)
                        }
                    }
                )
            )
        }

        item {
            LazyRow(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            onCategorySelected(category)
                            searchQuery = ""

                            if (category == "Tudo") {
                                onRestoreHome()
                            } else {
                                onSearch(categoryToSearchQuery(category))
                            }
                        },
                        label = { Text(category) }
                    )
                }
            }
        }

        if (gNews.isEmpty() && hackerNews.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    EmptyResult()
                }
            }
        }

        if (gNewsHero != null) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionTitle(
                        title = "Destaque GNews",
                        subtitle = "Notícia principal da GNews"
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HeroNewsCard(
                        news = gNewsHero,
                        onClick = { onNewsClick(gNewsHero) }
                    )
                }
            }
        }

        if (gNewsCards.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionTitle(
                        title = "GNews",
                        subtitle = "Últimas notícias globais de tecnologia"
                    )
                }
            }

            items(
                items = gNewsCards,
                key = { it.id }
            ) { item ->
                NewsListCard(
                    news = item,
                    onClick = { onNewsClick(item) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        if (hackerNewsHero != null) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionTitle(
                        title = "Destaque Hacker News",
                        subtitle = "Notícia principal da Hacker News"
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    HeroNewsCard(
                        news = hackerNewsHero,
                        onClick = { onNewsClick(hackerNewsHero) }
                    )
                }
            }
        }

        if (hackerNewsCards.isNotEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionTitle(
                        title = "Hacker News",
                        subtitle = "Discussões, programação, startups e tecnologia"
                    )
                }
            }

            items(
                items = hackerNewsCards,
                key = { it.id }
            ) { item ->
                NewsListCard(
                    news = item,
                    onClick = { onNewsClick(item) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {

    val isHackerNews = title.contains(
        "hacker",
        ignoreCase = true
    )

    val backgroundColor =
        if (isHackerNews)
            androidx.compose.ui.graphics.Color(0xFF2B4FAB)
        else
            MaterialTheme.colorScheme.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 14.dp
            )
        ) {

            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = androidx.compose.ui.graphics.Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun HeroNewsCard(
    news: News,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box {
            AsyncImage(
                model = news.imageUrl,
                contentDescription = news.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.05f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp)
            ) {
                ProviderBadge(news)

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = news.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (!news.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = news.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsListCard(
    news: News,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!news.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = news.imageUrl,
                    contentDescription = news.title,
                    modifier = Modifier
                        .width(104.dp)
                        .height(84.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(14.dp))
            }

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

                if (!news.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = news.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = news.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ProviderBadge(
    news: News
) {
    val label = when (news.provider) {
        NewsProvider.GNEWS -> "GNews • ${news.category}"
        NewsProvider.HACKER_NEWS -> "Hacker News • ${news.category}"
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyResult() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Nenhuma notícia encontrada",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tente buscar outro termo ou selecione a categoria Tudo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private val techTips = listOf(
    "O Android é baseado no kernel Linux e roda em mais de 3 bilhões de dispositivos.",
    "Aprender Git é uma das habilidades mais valiosas para qualquer desenvolvedor.",
    "A maioria dos aplicativos modernos utiliza APIs REST para comunicação com servidores.",
    "A linguagem Kotlin é oficialmente recomendada pelo Google para desenvolvimento Android.",
    "Utilizar autenticação em dois fatores aumenta significativamente a segurança das suas contas."
)

@Composable
private fun LoadingScreen() {

    val randomTipIndex by remember {
        mutableIntStateOf(
            Random.nextInt(techTips.size)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TGNEWS",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(modifier = Modifier.height(32.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 28.dp,
                    vertical = 32.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 4.dp
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Carregando notícias",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Buscando as principais novidades de tecnologia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "💡 Dica Tech",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = techTips[randomTipIndex],
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun ErrorScreen(
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error
        )
    }
}

private fun categoryToSearchQuery(category: String): String {
    return when (category) {
        "AI" -> "inteligência artificial OR artificial intelligence OR AI OR OpenAI OR ChatGPT"
        "Dev" -> "programação OR developer OR software OR kotlin OR java OR python OR github"
        "Hardware" -> "hardware OR gpu OR cpu OR nvidia OR amd OR intel OR chip"
        "Mobile" -> "android OR ios OR iphone OR smartphone OR aplicativo OR mobile"
        "Cybersecurity" -> "cybersecurity OR segurança digital OR malware OR hacker OR vulnerabilidade"
        "Tech" -> "tecnologia OR inovação OR startup OR software OR hardware"
        else -> "tecnologia"
    }
}