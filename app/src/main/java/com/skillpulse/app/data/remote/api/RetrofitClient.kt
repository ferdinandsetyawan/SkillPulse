package com.skillpulse.app.data.remote.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val DICTIONARY_BASE_URL = "https://api.dictionaryapi.dev/"
    const val WIKIPEDIA_BASE_URL = "https://en.wikipedia.org/"
    const val DEVTO_BASE_URL = "https://dev.to/"

    private const val TIMEOUT_SECONDS = 15L

    private const val USER_AGENT = "SkillPulse/1.0 (student project; Android)"

    private val userAgentInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("User-Agent", USER_AGENT)
            .build()
        chain.proceed(request)
    }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(userAgentInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
    }

    fun <T : Any> create(baseUrl: String, service: Class<T>): T = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(service)

    val dictionaryApi: DictionaryApi by lazy { create(DICTIONARY_BASE_URL, DictionaryApi::class.java) }
    val wikipediaApi: WikipediaApi by lazy { create(WIKIPEDIA_BASE_URL, WikipediaApi::class.java) }
    val devToApi: DevToApi by lazy { create(DEVTO_BASE_URL, DevToApi::class.java) }
}