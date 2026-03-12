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
    @SerializedName("category_name") val categoryName: String?,
    val exercises: List<Exercise>? = null
)

data class ProgramRequest(
    val name: String,
    val id_cat: Int?
)

data class Category(
    val id: Int,
    val name: String
)

data class Muscle(
    val id: Int,
    val name: String
)

data class Exercise(
    val id: Int,
    val name: String,
    val description: String?,
    @SerializedName("rest_time") val restTime: Int?,
    val reps: Int?,
    @SerializedName("nber_series") val seriesCount: Int,
    @SerializedName("time_series") val timeSeries: String?,
    @SerializedName("id_cat") val categoryId: Int,
    @SerializedName("id_muscle") val muscleId: Int,
    @SerializedName("category_name") val categoryName: String?,
    @SerializedName("muscle_name") val muscleName: String?
)

data class Series(
    val id: Int,
    @SerializedName("id_program") val programId: Int,
    @SerializedName("id_exercice") val exerciseId: Int,
    val reps: Int,
    val weight: Double,
    val date: String,
    @SerializedName("program_name") val programName: String?,
    @SerializedName("exercice_name") val exerciseName: String?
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

    @GET("programs/{id}")
    suspend fun getProgram(@Path("id") id: Int): Program

    @POST("programs")
    suspend fun createProgram(@Body program: ProgramRequest): Program

    @PUT("programs/{id}")
    suspend fun updateProgram(@Path("id") id: Int, @Body program: ProgramRequest): Program

    @DELETE("programs/{id}")
    suspend fun deleteProgram(@Path("id") id: Int): retrofit2.Response<Unit>

    @GET("exercice")
    suspend fun getExercises(): List<Exercise>

    @GET("exercice/{id}")
    suspend fun getExercise(@Path("id") id: Int): Exercise

    @GET("categories")
    suspend fun getCategories(): List<Category>

    @GET("muscles")
    suspend fun getMuscles(): List<Muscle>
}
