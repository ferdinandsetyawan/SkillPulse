package com.skillpulse.app.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface DevToApi {
    @GET("api/articles")
    suspend fun getArticles(
        @Query("tag") tag: String,
        @Query("per_page") perPage: Int
    ): Response<List<DevToArticleDto>>
}

data class DevToArticleDto(
    val id: Long?,
    val title: String?,
    val user: DevToUserDto?,
    @SerializedName("reading_time_minutes") val readingTimeMinutes: Int?,
    val url: String?,
    @SerializedName("cover_image") val coverImage: String?
)

data class DevToUserDto(
    val name: String?
)