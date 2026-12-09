package com.skillpulse.app.data.remote

import com.google.gson.annotations.SerializedName
import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.model.GlossaryTerm
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class DictionaryEntryDto(
    val word: String? = null,
    val phonetic: String? = null,
    val phonetics: List<DictionaryPhoneticDto> = emptyList(),
    val meanings: List<DictionaryMeaningDto> = emptyList(),
    val sourceUrls: List<String> = emptyList()
)

data class DictionaryPhoneticDto(
    val text: String? = null
)

data class DictionaryMeaningDto(
    val partOfSpeech: String? = null,
    val definitions: List<DictionaryDefinitionDto> = emptyList()
)

data class DictionaryDefinitionDto(
    val definition: String? = null,
    val example: String? = null
)

data class WikipediaSummaryDto(
    val title: String? = null,
    val description: String? = null,
    val extract: String? = null,
    @SerializedName("content_urls")
    val contentUrls: WikipediaContentUrlsDto? = null
)

data class WikipediaContentUrlsDto(
    val desktop: WikipediaDesktopUrlDto? = null
)

data class WikipediaDesktopUrlDto(
    val page: String? = null
)

data class DevToArticleDto(
    val id: Long = 0L,
    val title: String? = null,
    val url: String? = null,
    @SerializedName("reading_time_minutes")
    val readingTimeMinutes: Int = 5,
    val user: DevToAuthorDto? = null,
    @SerializedName("tag_list")
    val tagList: List<String> = emptyList()
)

data class DevToAuthorDto(
    val name: String? = null
)

interface FreeDictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun lookupWord(@Path("word") word: String): List<DictionaryEntryDto>
}

interface WikipediaSummaryApi {
    @GET("api/rest_v1/page/summary/{title}")
    suspend fun getSummary(@Path("title") title: String): WikipediaSummaryDto
}

interface DevToApi {
    @GET("api/articles")
    suspend fun getArticles(
        @Query("tag") tag: String,
        @Query("per_page") perPage: Int = 6
    ): List<DevToArticleDto>
}

object RemoteApiMappers {

    fun DictionaryEntryDto.toGlossaryTerm(fallbackQuery: String): GlossaryTerm? {
        val firstMeaning = meanings.firstOrNull() ?: return null
        val firstDefinition = firstMeaning.definitions.firstOrNull { !it.definition.isNullOrBlank() }
            ?: return null
        val resolvedWord = word?.takeIf { it.isNotBlank() } ?: fallbackQuery
        val resolvedPhonetic = phonetic?.takeIf { it.isNotBlank() }
            ?: phonetics.firstOrNull { !it.text.isNullOrBlank() }?.text
        val definitionText = firstDefinition.definition!!.trim()
        val slug = resolvedWord.trim().lowercase().replace(" ", "-")
        val reference = sourceUrls.firstOrNull { it.startsWith("http") }
            ?: "https://en.wiktionary.org/wiki/$slug"

        return GlossaryTerm(
            term = resolvedWord.replaceFirstChar { it.uppercase() },
            phonetic = resolvedPhonetic,
            partOfSpeech = firstMeaning.partOfSpeech?.takeIf { it.isNotBlank() },
            shortDescription = definitionText.take(96),
            definition = definitionText,
            example = firstDefinition.example?.takeIf { it.isNotBlank() },
            sourceLabel = "Free Dictionary API",
            referenceUrl = reference
        )
    }

    fun WikipediaSummaryDto.toGlossaryTerm(fallbackQuery: String): GlossaryTerm? {
        val summaryText = extract?.takeIf { it.isNotBlank() } ?: return null
        val resolvedTitle = title?.takeIf { it.isNotBlank() } ?: fallbackQuery
        val shortDesc = description?.takeIf { it.isNotBlank() }
            ?: summaryText.substringBefore(".").trim()
        val encodedSlug = resolvedTitle.trim().replace(" ", "_")
        val reference = contentUrls?.desktop?.page?.takeIf { it.startsWith("http") }
            ?: "https://en.wikipedia.org/wiki/$encodedSlug"

        return GlossaryTerm(
            term = resolvedTitle,
            phonetic = null,
            partOfSpeech = "encyclopedia",
            shortDescription = shortDesc.take(96),
            definition = summaryText.trim(),
            example = null,
            sourceLabel = "Wikipedia Summary API",
            referenceUrl = reference
        )
    }

    fun DevToArticleDto.toArticle(fallbackTag: String): Article? {
        val cleanTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val cleanUrl = url?.trim()?.takeIf { it.startsWith("http") } ?: return null
        val cleanAuthor = user?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "Dev.to Community"
        val cleanTag = tagList.firstOrNull { it.isNotBlank() } ?: fallbackTag
        val minutes = readingTimeMinutes.coerceIn(2, 45)
        return Article(
            id = "devto_$id",
            title = cleanTitle,
            author = cleanAuthor,
            readingMinutes = minutes,
            tag = cleanTag,
            url = cleanUrl
        )
    }
}
