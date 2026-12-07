package com.skillpulse.app.data.remote.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface DictionaryApi {
    @GET("api/v2/entries/en/{word}")
    suspend fun getEntries(@Path("word") word: String): Response<List<DictionaryEntryDto>>
}

data class DictionaryEntryDto(
    val word: String?,
    val phonetic: String?,
    val phonetics: List<PhoneticDto>?,
    val meanings: List<MeaningDto>?,
    val sourceUrls: List<String>?
)

data class PhoneticDto(
    val text: String?
)

data class MeaningDto(
    val partOfSpeech: String?,
    val definitions: List<DefinitionDto>?
)

data class DefinitionDto(
    val definition: String?,
    val example: String?
)