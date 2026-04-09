package com.cipecma.coreup.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

data class LoginResponse(val token: String)

data class User(
    val id: Int?,
    val username: String?,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name") val lastName: String
)

data class UserInfoResponse(val user: User)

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
    @SerializedName("id_cat") val categoryId: Int?
)

data class Category(
    val id: Int,
    val name: String
)

data class Friend(
    val id: Int,
    val username: String
)

data class FriendRequest(
    val id: Int,
    val username: String
)

data class FriendRequestInput(@SerializedName("receiver_id") val receiverId: Int)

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
    @SerializedName("muscle_name") val muscleName: String?,
    val workoutId: Int? = null,
    val weight: Double? = null
)

data class ProgramExercise(
    val id: Int,
    @SerializedName("id_program") val programId: Int,
    @SerializedName("id_exercice") val exerciseId: Int,
    @SerializedName("exercice_name") val exerciseName: String?,
    val reps: Int?,
    val weight: Double?,
    @SerializedName("nber_series") val seriesCount: Int?,
    @SerializedName("rest_time") val restTime: Int?,
    val description: String?
)

data class ProgramExerciseRequest(
    @SerializedName("id_exercice") val exerciseId: Int,
    val reps: Int? = null,
    val weight: Double? = null,
    @SerializedName("nber_series") val seriesCount: Int? = null
)

data class ExerciseComment(
    val id: Int,
    @SerializedName("id_exercice") val exerciseId: Int,
    @SerializedName("id_user") val userId: Int,
    @SerializedName("user_name") val userName: String?,
    val content: String,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("is_visible") val isVisible: Int
)

data class ExerciseCommentRequest(val content: String)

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
    suspend fun getPrograms(): Response<ApiResponse<List<Program>>>

    @GET("programs/{id}")
    suspend fun getProgram(@Path("id") id: Int): Program

    @POST("programs")
    suspend fun createProgram(@Body program: ProgramRequest): Program

    @PUT("programs/{id}")
    suspend fun updateProgram(@Path("id") id: Int, @Body program: ProgramRequest): Program

    @DELETE("programs/{id}")
    suspend fun deleteProgram(@Path("id") id: Int): Response<Unit>

    @GET("programs/{id}/exercices")
    suspend fun getProgramExercises(@Path("id") programId: Int): Response<ApiResponse<List<ProgramExercise>>>

    @POST("programs/{id}/exercices")
    suspend fun addExerciseToProgram(
        @Path("id") programId: Int,
        @Body request: ProgramExerciseRequest
    ): Response<ApiResponse<ProgramExercise>>

    @PUT("programs/{id}/exercices/{workoutId}")
    suspend fun updateProgramExercise(
        @Path("id") programId: Int,
        @Path("workoutId") workoutId: Int,
        @Body request: ProgramExerciseRequest
    ): Response<ApiResponse<ProgramExercise>>

    @DELETE("programs/{id}/exercices/{workoutId}")
    suspend fun deleteProgramExercise(@Path("id") programId: Int, @Path("workoutId") workoutId: Int): Response<Unit>

    @GET("exercice")
    suspend fun getExercises(): Response<ApiResponse<List<Exercise>>>

    @POST("exercice")
    suspend fun createExercise(@Body exercise: Exercise): Response<ApiResponse<Exercise>>

    @DELETE("exercice/{id}")
    suspend fun deleteExercise(@Path("id") id: Int): Response<Unit>

    @PUT("exercice/{id}")
    suspend fun updateExercise(@Path("id") id: Int, @Body exercise: Exercise): Response<ApiResponse<Exercise>>

    @GET("exercice/{id}")
    suspend fun getExercise(@Path("id") id: Int): ApiResponse<Exercise>

    @GET("exercice/{id}/comments")
    suspend fun getExerciseComments(@Path("id") exerciseId: Int): Response<ApiResponse<List<ExerciseComment>>>

    @POST("exercice/{id}/comments")
    suspend fun addExerciseComment(
        @Path("id") exerciseId: Int,
        @Body request: ExerciseCommentRequest
    ): Response<Unit>

    @GET("categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    @POST("categories")
    suspend fun createCategory(@Body category: Category): Response<ApiResponse<Category>>

    @GET("muscles")
    suspend fun getMuscles(): Response<ApiResponse<List<Category>>>

    @GET("users/search")
    suspend fun searchUsers(@Query("q") query: String): Response<ApiResponse<List<User>>>

    @GET("friends")
    suspend fun getFriends(): Response<ApiResponse<List<Friend>>>

    @DELETE("friends/{id}")
    suspend fun deleteFriend(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @GET("friends/{id}/programs")
    suspend fun getFriendPrograms(@Path("id") friendId: Int): Response<ApiResponse<List<Program>>>

    @GET("friends/requests")
    suspend fun getFriendRequests(): Response<ApiResponse<List<FriendRequest>>>

    @GET("friends/sent-requests")
    suspend fun getSentFriendRequests(): Response<ApiResponse<List<FriendRequest>>>

    @POST("friends/requests")
    suspend fun sendFriendRequest(@Body request: FriendRequestInput): Response<ApiResponse<Unit>>

    @POST("friends/requests/{id}/accept")
    suspend fun acceptFriendRequest(@Path("id") requestId: Int): Response<ApiResponse<Unit>>

    @POST("friends/requests/{id}/reject")
    suspend fun rejectFriendRequest(@Path("id") requestId: Int): Response<ApiResponse<Unit>>

    @POST("friends/requests/{id}/cancel")
    suspend fun cancelFriendRequest(@Path("id") requestId: Int): Response<ApiResponse<Unit>>
}
