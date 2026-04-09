package com.cipecma.coreup.network

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val status: String,
    val message: String?,
    val data: T
)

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
