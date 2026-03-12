package com.cipecma.coreup.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.*

data class LoginResponse(val token: String)

data class User(
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String
)

data class UserInfoResponse(
    val user: User
)

data class Program(
    val id: Int,
    val name: String,
    @SerializedName("id_user") val userId: Int,
    @SerializedName("id_cat") val categoryId: Int?,
    @SerializedName("creator_name") val creatorName: String?,
    @SerializedName("category_name") val categoryName: String?
)

data class Exercise(
    val id: String,
    val name: String,
    val description: String?,
    @SerializedName("rest_time") val restTime: Int,
    val reps: Int,
    @SerializedName("nber_series") val seriesCount: Int,
    @SerializedName("time_series") val timeSeries: Int,
    @SerializedName("id_cat") val categoryId: Int,
    @SerializedName("id_muscle") val muscleId: Int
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
