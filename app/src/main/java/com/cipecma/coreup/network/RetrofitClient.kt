package com.cipecma.coreup.network

import com.cipecma.coreup.auth.AuthManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://slam.cipecma.net/2426/smichel/coreup/api/"

    private val authenticatedClient: OkHttpClient
        get() = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val token = AuthManager.getToken()
                val authenticatedRequest = if (token != null) {
                    request.newBuilder()
                        .addHeader("Authorization", "Bearer $token")
                        .build()
                } else {
                    request
                }

                val response = chain.proceed(authenticatedRequest)

                if (!response.isSuccessful || response.body != null) {
                    android.util.Log.d("API_DEBUG", "URL: ${request.url}")
                    android.util.Log.d("API_DEBUG", "Code: ${response.code}")
                }

                response
            }
            .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(authenticatedClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
