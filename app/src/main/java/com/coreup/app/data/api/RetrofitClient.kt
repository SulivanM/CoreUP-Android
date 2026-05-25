package com.coreup.app.data.api

import com.coreup.app.BuildConfig
import com.coreup.app.data.models.AnthropicRequest
import com.coreup.app.data.models.AnthropicResponse
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private var authToken: String = ""

    fun setToken(token: String) { authToken = token }
    fun clearToken() { authToken = "" }

    private val authInterceptor = Interceptor { chain ->
        val req = chain.request().newBuilder().apply {
            if (authToken.isNotEmpty()) addHeader("Authorization", "Bearer $authToken")
        }.build()
        chain.proceed(req)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    private val anthropicClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val anthropicApi: AnthropicApiService = Retrofit.Builder()
        .baseUrl("https://api.anthropic.com/")
        .client(anthropicClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AnthropicApiService::class.java)
}

interface AnthropicApiService {
    @POST("v1/messages")
    suspend fun sendMessage(
        @Header("x-api-key") apiKey: String,
        @Header("anthropic-version") version: String = "2023-06-01",
        @Body request: AnthropicRequest
    ): Response<AnthropicResponse>
}
