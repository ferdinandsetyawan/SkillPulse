package com.skillpulse.app.data.remote.api

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface WikipediaApi {
    @GET("api/rest_v1/page/summary/{term}")
    suspend fun getSummary(@Path("term") term: String): Response<WikipediaSummaryDto>
}

data class WikipediaSummaryDto(
    val title: String?,
    val description: String?,
    val extract: String?,
    val thumbnail: WikipediaThumbnailDto?,
    @SerializedName("content_urls") val contentUrls: WikipediaContentUrlsDto?
)

data class WikipediaThumbnailDto(
    val source: String?
)

data class WikipediaContentUrlsDto(
    val desktop: WikipediaPageUrlDto?
)

data class WikipediaPageUrlDto(
    val page: String?
)