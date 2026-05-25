package com.coreup.app.data.api

import com.coreup.app.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("api/auth/login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): Response<LoginResponse>

    @GET("api/auth/login/info")
    suspend fun getMyInfo(): Response<UserInfoResponse>

    @GET("api/users/search")
    suspend fun searchUsers(@Query("q") query: String): Response<ApiResponse<List<User>>>

    @GET("api/exercice")
    suspend fun getExercises(): Response<ApiResponse<List<Exercise>>>

    @GET("api/exercice/{id}")
    suspend fun getExercise(@Path("id") id: Int): Response<ApiResponse<Exercise>>

    @POST("api/exercice")
    suspend fun createExercise(@Body body: Map<String, String>): Response<ApiResponse<Exercise>>

    @PUT("api/exercice/{id}")
    suspend fun updateExercise(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse<Exercise>>

    @DELETE("api/exercice/{id}")
    suspend fun deleteExercise(@Path("id") id: Int): Response<ApiResponse<Any>>

    @GET("api/categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    @GET("api/muscles")
    suspend fun getMuscles(): Response<ApiResponse<List<Muscle>>>

    @PUT("api/programs/{id}")
    suspend fun updateProgram(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse<Program>>

    @GET("api/programs")
    suspend fun getPrograms(): Response<ApiResponse<List<Program>>>

    @GET("api/programs/{id}/exercices")
    suspend fun getProgramExercises(@Path("id") id: Int): Response<ApiResponse<List<WorkoutExercise>>>

    @POST("api/programs")
    suspend fun createProgram(@Body program: Map<String, String>): Response<ApiResponse<Program>>

    @DELETE("api/programs/{id}")
    suspend fun deleteProgram(@Path("id") id: Int): Response<ApiResponse<Any>>

    @POST("api/programs/{id}/exercices")
    suspend fun addExerciseToProgram(@Path("id") programId: Int, @Body body: Map<String, Int>): Response<ApiResponse<Any>>

    @POST("api/programs/{id}/exercices")
    suspend fun addExerciseToProgramStr(@Path("id") programId: Int, @Body body: Map<String, String>): Response<ApiResponse<Any>>

    @DELETE("api/programs/{id}/exercices/{workoutId}")
    suspend fun deleteExerciseFromProgram(@Path("id") programId: Int, @Path("workoutId") workoutId: Int): Response<ApiResponse<Any>>

    @PUT("api/programs/{id}/exercices/{workoutId}")
    suspend fun updateWorkoutExercise(@Path("id") programId: Int, @Path("workoutId") workoutId: Int, @Body body: Map<String, String>): Response<ApiResponse<Any>>

    @GET("api/friends")
    suspend fun getFriends(): Response<ApiResponse<List<Friend>>>

    @GET("api/friends/requests")
    suspend fun getFriendRequests(): Response<ApiResponse<List<FriendRequest>>>

    @GET("api/friends/sent-requests")
    suspend fun getSentRequests(): Response<ApiResponse<List<FriendRequest>>>

    @POST("api/friends/requests")
    suspend fun sendFriendRequest(@Body body: Map<String, Int>): Response<ApiResponse<Any>>

    @POST("api/friends/requests/{id}/accept")
    suspend fun acceptFriendRequest(@Path("id") requesterId: Int): Response<ApiResponse<Any>>

    @POST("api/friends/requests/{id}/reject")
    suspend fun rejectFriendRequest(@Path("id") requesterId: Int): Response<ApiResponse<Any>>

    @POST("api/friends/requests/{id}/cancel")
    suspend fun cancelFriendRequest(@Path("id") receiverId: Int): Response<ApiResponse<Any>>

    @DELETE("api/friends/{id}")
    suspend fun removeFriend(@Path("id") friendId: Int): Response<ApiResponse<Any>>

    @GET("api/friends/{id}/programs")
    suspend fun getFriendPrograms(@Path("id") friendId: Int): Response<ApiResponse<List<Program>>>

    @PUT("api/users/{id}")
    suspend fun updateUser(@Path("id") id: Int, @Body body: Map<String, String>): Response<ApiResponse<Any>>

    @FormUrlEncoded
    @POST("api/auth/register")
    suspend fun register(
        @Field("email")      email: String,
        @Field("password")   password: String,
        @Field("username")   username: String,
        @Field("first_name") firstName: String,
        @Field("last_name")  lastName: String
    ): Response<RegisterResponse>

    @GET("api/exercice/{id}/comments")
    suspend fun getExerciseComments(@Path("id") id: Int): Response<ApiResponse<List<ExerciseComment>>>

    @FormUrlEncoded
    @POST("api/exercice/{id}/comments")
    suspend fun addExerciseComment(
        @Path("id")      exerciseId: Int,
        @Field("content") content: String
    ): Response<ApiResponse<Any>>
}
