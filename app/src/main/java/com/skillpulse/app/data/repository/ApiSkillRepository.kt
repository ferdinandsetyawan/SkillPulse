package com.skillpulse.app.data.repository

import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.remote.api.DevToApi
import com.skillpulse.app.data.remote.api.DevToArticleDto
import kotlinx.coroutines.CancellationException
import java.io.IOException

class ApiSkillRepository(
    private val delegate: SkillRepository,
    private val devToApi: DevToApi
) : SkillRepository by delegate {
    override suspend fun fetchFurtherReading(tag: String): Result<List<Article>> {
        val cleanTag = tag.trim().lowercase()
        return try {
            val response = devToApi.getArticles(cleanTag, ARTICLES_PER_PAGE)
            if(response.isSuccessful) {
                val articles = response.body().orEmpty().mapNotNull { it.toArticle(cleanTag) }
                Result.success(articles)
            } else {
                Result.failure(IOException("dev.to returned HTTP ${response.code()}"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(IOException(LOAD_FAILED_MESSAGE, e))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(LOAD_FAILED_MESSAGE, e))
        }
    }

    companion object {
        const val ARTICLES_PER_PAGE = 4
        const val LOAD_FAILED_MESSAGE = "Couldn't load articles. Check your connection and try again."
    }
}

internal fun DevToArticleDto.toArticle(tag: String): Article? {
    val articleId = id ?: return null
    val articleTitle = title?.takeIf { it.isNotBlank() } ?: return null
    val articleUrl = url?.takeIf { it.isNotBlank() } ?: return null
    return Article(
        id = "devto_$articleId",
        title = articleTitle,
        author = user?.name?.takeIf { it.isNotBlank() } ?: "dev.to",
        readingMinutes = (readingTimeMinutes ?: 1).coerceAtLeast(1),
        tag = tag,
        url = articleUrl
    )
}