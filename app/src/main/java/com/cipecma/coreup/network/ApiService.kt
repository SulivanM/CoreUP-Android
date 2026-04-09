package com.cipecma.coreup.network

import retrofit2.Response
import retrofit2.http.*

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
