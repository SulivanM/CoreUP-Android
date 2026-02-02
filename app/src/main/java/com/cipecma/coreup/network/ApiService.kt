package com.cipecma.coreup.network

import retrofit2.http.*

data class LoginResponse(val token: String)

data class User(
    val email: String,
    val first_name: String,
    val last_name: String
)

data class UserInfoResponse(
    val user: User
)

interface ApiService {
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): LoginResponse

    @GET("auth/login/info")
    suspend fun getUserInfo(): UserInfoResponse
}