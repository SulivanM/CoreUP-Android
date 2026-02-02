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

data class Program(
    val id: Int,
    val name: String,
    val id_user: Int,
    val id_cat: Int?,
    val creator_name: String?,
    val category_name: String?
)

data class Exercise(
    val id: String,
    val name: String,
    val description: String?,
    val rest_time: Int,
    val reps: Int,
    val nber_series: Int,
    val time_series: Int,
    val id_cat: Int,
    val id_muscle: Int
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

    @GET("programs")
    suspend fun getPrograms(): List<Program>

    @GET("exercice")
    suspend fun getExercises(): List<Exercise>
}