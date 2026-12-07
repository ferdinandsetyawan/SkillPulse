package com.skillpulse.app.data.repository

import com.skillpulse.app.data.local.GlossaryCache
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.remote.api.DictionaryApi
import com.skillpulse.app.data.remote.api.DictionaryEntryDto
import com.skillpulse.app.data.remote.api.WikipediaApi
import com.skillpulse.app.data.remote.api.WikipediaSummaryDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.IOException

class RealGlossaryRepository(
    private val dictionaryApi: DictionaryApi,
    private val wikipediaApi: WikipediaApi,
    private val cache: GlossaryCache,
    initialRecentTerms: List<String> = listOf("Wireframe", "SQL", "Coroutine", "Usability", "Null safety")
) : GlossaryRepository {
    private val _recentTerms = MutableStateFlow(initialRecentTerms)
    override val recentTerms: StateFlow<List<String>> = _recentTerms.asStateFlow()

    override suspend fun lookupTerm(query: String): Result<GlossaryTerm?> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return Result.success(null)
        val cacheKey = trimmed.lowercase()

        return try {
            val term = fetchRemote(trimmed)
            if (term != null) {
                cache.put(cacheKey, term)
                addRecent(term.term)
            }
            Result.success(term)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            val cached = cache.get(cacheKey)
            if (cached != null) {
                addRecent(cached.term)
                Result.success(cached)
            } else {
                Result.failure(IOException(OFFLINE_MESSAGE, e))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(UNEXPECTED_MESSAGE, e))
        }
    }

    private suspend fun fetchRemote(term: String): GlossaryTerm? {
        if (!term.contains(' ')) {
            fetchFromDictionary(term)?.let { return it }
        }
        return fetchFromWikipedia(term)
    }

    private suspend fun fetchFromDictionary(word: String): GlossaryTerm? {
        val response = dictionaryApi.getEntries(word)
        if (!response.isSuccessful) return null
        return response.body().orEmpty().firstNotNullOfOrNull { it.toGlossaryTerm(word) }
    }

    private suspend fun fetchFromWikipedia(term: String): GlossaryTerm? {
        for (candidate in wikipediaTitleCandidates(term)) {
            val response = wikipediaApi.getSummary(candidate)
            if (response.code() == 404) continue
            if (!response.isSuccessful) {
                throw IOException("Wikipedia returned HTTP ${response.code()}")
            }
            response.body()?.toGlossaryTerm()?.let { return it }
        }
        return null
    }

    private fun addRecent(term: String) {
        _recentTerms.update {
            current -> (listOf(term) + current.filterNot { it.equals(term, ignoreCase = true) }).take(6)
        }
    }

    companion object {
        const val OFFLINE_MESSAGE = "Can't reach the dictionary right now. Check your internet connection and try again."
        const val UNEXPECTED_MESSAGE = "Unexpected response while loading this term."

        internal fun wikipediaTitleCandidates(term: String): List<String> {
            val asTyped = term.trim().replace(' ', '_')
                .replaceFirstChar { it.uppercase() }
            val titleCase = term.trim().split(' ')
                .filter { it.isNotEmpty() }
                .joinToString("_") { word -> word.replaceFirstChar { it.uppercase() } }
            return listOf(asTyped, titleCase).distinct()
        }
    }
}

internal fun DictionaryEntryDto.toGlossaryTerm(fallbackWord: String): GlossaryTerm? {
    val meaning = meanings.orEmpty().firstOrNull { m -> m.definitions.orEmpty().any { !it.definition.isNullOrBlank() } } ?: return null
    val firstDefinition = meaning.definitions.orEmpty().first { !it.definition.isNullOrBlank() }
    val definitionText = firstDefinition.definition.orEmpty().trim()
    val resolvedWord = word?.takeIf { it.isNotBlank() } ?: fallbackWord

    return GlossaryTerm(
        term = resolvedWord,
        phonetic = phonetic?.takeIf { it.isNotBlank() } ?: phonetics.orEmpty().firstNotNullOfOrNull { it.text?.takeIf { text -> text.isNotBlank() } },
        partOfSpeech = meaning.partOfSpeech?.takeIf { it.isNotBlank() },
        shortDescription = definitionText.shorten(60),
        definition = definitionText,
        example = firstDefinition.example?.takeIf { it.isNotBlank() },
        sourceLabel = "Dictionary",
        referenceUrl = sourceUrls.orEmpty().firstOrNull { it.isNotBlank() } ?: "https://en.wiktionary.org/wiki/$resolvedWord"
    )
}

internal fun WikipediaSummaryDto.toGlossaryTerm(): GlossaryTerm? {
    val extractText = extract?.trim().orEmpty()
    if (extractText.isEmpty()) return null
    val pageTitle = title?.takeIf { it.isNotBlank() } ?: return null

    return GlossaryTerm(
        term = pageTitle,
        phonetic = null,
        partOfSpeech = null,
        shortDescription = description?.takeIf { it.isNotBlank() } ?: extractText.substringBefore(". ").shorten(60),
        definition = extractText,
        example = null,
        sourceLabel = "Wikipedia",
        referenceUrl = contentUrls?.desktop?.page?.takeIf { it.isNotBlank() } ?: "https://en.wikipedia.org/wiki/${pageTitle.replace(' ', '_')}"
    )
}

private fun String.shorten(maxLength: Int): String = if (length <= maxLength) this else take(maxLength - 1).trimEnd() + "…"