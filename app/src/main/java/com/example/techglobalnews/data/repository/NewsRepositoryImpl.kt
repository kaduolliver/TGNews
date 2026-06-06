package com.example.techglobalnews.data.repository

import android.util.Log
import com.example.techglobalnews.BuildConfig
import com.example.techglobalnews.data.remote.api.GNewsApi
import com.example.techglobalnews.data.remote.api.HackerNewsApi
import com.example.techglobalnews.domain.model.News
import com.example.techglobalnews.domain.model.NewsProvider
import com.example.techglobalnews.domain.repository.NewsRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import java.time.Instant
import java.time.temporal.ChronoUnit

class NewsRepositoryImpl(
    private val gNewsApi: GNewsApi,
    private val hackerNewsApi: HackerNewsApi
) : NewsRepository {

    override suspend fun getMixedTechNews(): List<News> = supervisorScope {
        val gNewsDeferred = async { getGNews() }
        val hackerNewsDeferred = async { getHackerNews() }

        val gNews = gNewsDeferred.await()
        val hackerNews = hackerNewsDeferred.await()

        buildList {
            addAll(gNews.take(6))
            addAll(hackerNews.take(6))
        }
    }

    override suspend fun searchNews(query: String): List<News> = supervisorScope {
        if (query.isBlank()) {
            return@supervisorScope getMixedTechNews()
        }

        val gNewsDeferred = async { searchGNews(query) }
        val hackerNewsDeferred = async { searchHackerNews(query) }

        val gNews = gNewsDeferred.await()
        val hackerNews = hackerNewsDeferred.await()

        buildList {
            addAll(gNews.take(6))
            addAll(hackerNews.take(6))
        }
    }

    private suspend fun getGNews(): List<News> {
        return runCatching {
            val response = gNewsApi.searchTechNews(
                query = "technology OR artificial intelligence OR software OR hardware OR programming OR cybersecurity OR startup",
                language = "en",
                max = 30,
                apiKey = BuildConfig.GNEWS_API_KEY
            )

            response.articles.orEmpty()
                .mapNotNull { article ->
                    val title = article.title ?: return@mapNotNull null
                    val url = article.url ?: return@mapNotNull null

                    News(
                        id = "gnews_${url.hashCode()}",
                        title = title,
                        description = article.description,
                        url = url,
                        imageUrl = article.image,
                        source = article.source?.name ?: "GNews",
                        publishedAt = article.publishedAt,
                        category = detectCategory(title, article.description),
                        provider = NewsProvider.GNEWS
                    )
                }
                .filter(::isTechNews)
        }.getOrElse { error ->
            Log.e("GNEWS_ERROR", "Falha ao carregar GNews", error)
            emptyList()
        }
    }

    private suspend fun getHackerNews(): List<News> {
        return runCatching {
            val ids = hackerNewsApi.getTopStories()

            ids.take(30).mapNotNull { id ->
                runCatching {
                    val story = hackerNewsApi.getStory(id)

                    val title = story.title ?: return@runCatching null
                    val storyUrl = story.url
                        ?: "https://news.ycombinator.com/item?id=${story.id ?: id}"

                    News(
                        id = "hn_${story.id ?: id}",
                        title = title,
                        description = "Hacker News • ${story.score ?: 0} points • by ${story.by.orEmpty()}",
                        url = storyUrl,
                        imageUrl = null,
                        source = "Hacker News",
                        publishedAt = story.time?.toString(),
                        category = detectCategory(title, null),
                        provider = NewsProvider.HACKER_NEWS
                    )
                }.getOrNull()
            }
        }.getOrElse { error ->
            Log.e("HACKER_NEWS_ERROR", "Falha ao carregar Hacker News", error)
            emptyList()
        }
    }

    private suspend fun searchGNews(query: String): List<News> {
        val to = Instant.now().toString()
        val from = Instant.now()
            .minus(7, ChronoUnit.DAYS)
            .toString()

        val translatedQuery = buildTechQuery(query)

        return runCatching {
            val response = gNewsApi.searchTechNews(
                query = translatedQuery,
                language = "en",
                max = 50,
                from = from,
                to = to,
                apiKey = BuildConfig.GNEWS_API_KEY
            )

            response.articles.orEmpty()
                .mapNotNull { article ->
                    val title = article.title ?: return@mapNotNull null
                    val url = article.url ?: return@mapNotNull null

                    News(
                        id = "gnews_search_${url.hashCode()}",
                        title = title,
                        description = article.description,
                        url = url,
                        imageUrl = article.image,
                        source = article.source?.name ?: "GNews",
                        publishedAt = article.publishedAt,
                        category = detectCategory(title, article.description),
                        provider = NewsProvider.GNEWS
                    )
                }
                .filter(::isTechNews)
        }.getOrElse { error ->
            Log.e("GNEWS_SEARCH_ERROR", "Falha ao buscar na GNews", error)
            emptyList()
        }
    }

    private suspend fun searchHackerNews(query: String): List<News> {
        val cleanQuery = normalizeSearchTerm(query)

        if (cleanQuery.isBlank()) {
            return getHackerNews()
        }

        return runCatching {
            val ids = hackerNewsApi.getTopStories()

            ids.take(120).mapNotNull { id ->
                runCatching {
                    val story = hackerNewsApi.getStory(id)

                    val title = story.title ?: return@runCatching null
                    val storyUrl = story.url
                        ?: "https://news.ycombinator.com/item?id=${story.id ?: id}"

                    val news = News(
                        id = "hn_search_${story.id ?: id}",
                        title = title,
                        description = "Hacker News • ${story.score ?: 0} points • by ${story.by.orEmpty()}",
                        url = storyUrl,
                        imageUrl = null,
                        source = "Hacker News",
                        publishedAt = story.time?.toString(),
                        category = detectCategory(title, null),
                        provider = NewsProvider.HACKER_NEWS
                    )

                    val searchableText = buildString {
                        append(news.title)
                        append(" ")
                        append(news.description.orEmpty())
                        append(" ")
                        append(news.category)
                    }.lowercase()

                    if (matchesQuery(searchableText, cleanQuery) && isTechNews(news)) {
                        news
                    } else {
                        null
                    }
                }.getOrNull()
            }
        }.getOrElse { error ->
            Log.e("HACKER_NEWS_SEARCH_ERROR", "Falha ao buscar na Hacker News", error)
            emptyList()
        }
    }

    private fun buildTechQuery(query: String): String {
        val cleanQuery = query.trim().lowercase()

        if (cleanQuery.isBlank()) {
            return "technology OR tecnologia"
        }

        return when {
            cleanQuery.contains("carro") ||
                    cleanQuery.contains("carros") ||
                    cleanQuery.contains("veiculo") ||
                    cleanQuery.contains("veículo") ||
                    cleanQuery.contains("veículos") ||
                    cleanQuery.contains("automotivo") -> {
                "tesla OR byd OR electric vehicle OR electric car OR autonomous vehicle OR autonomous car OR self-driving car OR driverless car OR robotaxi OR automotive technology"
            }

            cleanQuery.contains("celular") ||
                    cleanQuery.contains("smartphone") -> {
                "smartphone OR android OR iphone OR mobile technology"
            }

            cleanQuery == "ia" ||
                    cleanQuery.contains("inteligência artificial") ||
                    cleanQuery.contains("inteligencia artificial") -> {
                "artificial intelligence OR AI OR OpenAI OR ChatGPT OR Gemini OR Claude"
            }

            cleanQuery.contains("segurança") ||
                    cleanQuery.contains("seguranca") ||
                    cleanQuery.contains("cibersegurança") ||
                    cleanQuery.contains("ciberseguranca") -> {
                "cybersecurity OR cyber attack OR malware OR vulnerability OR data breach"
            }

            cleanQuery.contains("programação") ||
                    cleanQuery.contains("programacao") ||
                    cleanQuery.contains("desenvolvedor") -> {
                "programming OR software development OR developer OR GitHub OR Kotlin OR Java OR Python"
            }

            cleanQuery.contains("hardware") ||
                    cleanQuery.contains("chip") ||
                    cleanQuery.contains("processador") -> {
                "hardware OR chip OR processor OR GPU OR CPU OR Nvidia OR AMD OR Intel OR semiconductor"
            }

            else -> {
                "$cleanQuery OR $cleanQuery technology OR $cleanQuery tech"
            }
        }
    }

    private fun normalizeSearchTerm(query: String): String {
        val cleanQuery = query.trim().lowercase()

        return when {
            cleanQuery.contains("carro") ||
                    cleanQuery.contains("carros") ||
                    cleanQuery.contains("veiculo") ||
                    cleanQuery.contains("veículo") ||
                    cleanQuery.contains("automotivo") -> {
                "tesla OR byd OR electric vehicle OR electric car OR autonomous vehicle OR autonomous car OR self-driving car OR driverless car OR robotaxi OR automotive technology"
            }

            cleanQuery.contains("celular") ||
                    cleanQuery.contains("smartphone") -> {
                "smartphone OR android OR iphone OR mobile technology"
            }

            cleanQuery == "ia" ||
                    cleanQuery.contains("inteligência artificial") ||
                    cleanQuery.contains("inteligencia artificial") -> {
                "artificial intelligence OR ai OR openai OR chatgpt OR gemini OR claude"
            }

            cleanQuery.contains("segurança") ||
                    cleanQuery.contains("seguranca") ||
                    cleanQuery.contains("cibersegurança") ||
                    cleanQuery.contains("ciberseguranca") -> {
                "cybersecurity OR cyber attack OR malware OR vulnerability OR data breach"
            }

            cleanQuery.contains("programação") ||
                    cleanQuery.contains("programacao") ||
                    cleanQuery.contains("desenvolvedor") -> {
                "programming OR software development OR developer OR github OR kotlin OR java OR python"
            }

            cleanQuery.contains("hardware") ||
                    cleanQuery.contains("chip") ||
                    cleanQuery.contains("processador") -> {
                "hardware OR chip OR processor OR gpu OR cpu OR nvidia OR amd OR intel OR semiconductor"
            }

            else -> cleanQuery
        }
    }

    private fun isTechNews(news: News): Boolean {
        val text = buildString {
            append(news.title)
            append(" ")
            append(news.description.orEmpty())
            append(" ")
            append(news.source)
            append(" ")
            append(news.category)
        }.lowercase()

        val techKeywords = listOf(
            "ai",
            "ia",
            "artificial intelligence",
            "inteligência artificial",
            "inteligencia artificial",
            "machine learning",
            "deep learning",
            "chatgpt",
            "openai",
            "gemini",
            "claude",
            "llm",

            "android",
            "ios",
            "iphone",
            "smartphone",
            "mobile",
            "app",
            "aplicativo",

            "software",
            "hardware",
            "gpu",
            "cpu",
            "nvidia",
            "amd",
            "intel",
            "chip",
            "processor",
            "semiconductor",
            "semicondutor",

            "programming",
            "programação",
            "programacao",
            "developer",
            "desenvolvedor",
            "github",
            "kotlin",
            "java",
            "python",
            "javascript",
            "rust",

            "cloud",
            "nuvem",
            "aws",
            "azure",
            "google cloud",

            "cyber",
            "ciber",
            "security",
            "segurança",
            "seguranca",
            "cybersecurity",
            "malware",
            "vulnerability",
            "data breach",

            "startup",
            "tech",
            "tecnologia",
            "innovation",
            "inovação",
            "inovacao",

            "electric vehicle",
            "electric car",
            "ev",
            "carro elétrico",
            "veículo elétrico",
            "veiculo eletrico",
            "autonomous vehicle",
            "autonomous car",
            "self-driving",
            "driverless",
            "automotive technology",
            "tesla",
            "byd",
            "robotaxi"
        )

        return techKeywords.any { keyword ->
            keyword in text
        }
    }

    private fun detectCategory(
        title: String,
        description: String?
    ): String {
        val lower = "$title ${description.orEmpty()}".lowercase()

        return when {
            "ia" in lower ||
                    "ai" in lower ||
                    "artificial intelligence" in lower ||
                    "inteligência artificial" in lower ||
                    "inteligencia artificial" in lower ||
                    "openai" in lower ||
                    "chatgpt" in lower ||
                    "gemini" in lower ||
                    "claude" in lower ||
                    "llm" in lower -> "AI"

            "cyber" in lower ||
                    "ciber" in lower ||
                    "security" in lower ||
                    "segurança" in lower ||
                    "seguranca" in lower ||
                    "hack" in lower ||
                    "malware" in lower ||
                    "vulnerability" in lower ||
                    "vulnerabilidade" in lower ||
                    "data breach" in lower -> "Cybersecurity"

            "nvidia" in lower ||
                    "amd" in lower ||
                    "intel" in lower ||
                    "gpu" in lower ||
                    "cpu" in lower ||
                    "chip" in lower ||
                    "processor" in lower ||
                    "hardware" in lower ||
                    "semiconductor" in lower ||
                    "semicondutor" in lower -> "Hardware"

            "android" in lower ||
                    "ios" in lower ||
                    "iphone" in lower ||
                    "mobile" in lower ||
                    "smartphone" in lower ||
                    "celular" in lower ||
                    "aplicativo" in lower ||
                    "app" in lower -> "Mobile"

            "programming" in lower ||
                    "programação" in lower ||
                    "programacao" in lower ||
                    "developer" in lower ||
                    "desenvolvedor" in lower ||
                    "github" in lower ||
                    "kotlin" in lower ||
                    "java" in lower ||
                    "javascript" in lower ||
                    "python" in lower ||
                    "rust" in lower -> "Dev"

            "tesla" in lower ||
                    "byd" in lower ||
                    "electric vehicle" in lower ||
                    "electric car" in lower ||
                    "carro elétrico" in lower ||
                    "veículo elétrico" in lower ||
                    "veiculo eletrico" in lower ||
                    "autonomous vehicle" in lower ||
                    "autonomous car" in lower ||
                    "self-driving" in lower ||
                    "driverless" in lower ||
                    "robotaxi" in lower ||
                    "automotive technology" in lower -> "Tech"

            else -> "Tech"
        }
    }

    private fun matchesQuery(text: String, query: String): Boolean {
        val terms = query
            .replace("OR", " ")
            .replace("or", " ")
            .split(" ")
            .map { it.trim().lowercase() }
            .filter { it.length > 2 }

        return terms.any { term ->
            term in text
        }
    }
}