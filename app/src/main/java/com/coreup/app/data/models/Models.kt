package com.coreup.app.data.models

import com.google.gson.annotations.SerializedName

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String)
data class UserInfo(
    val id: Int,
    val email: String,
    @SerializedName("first_name") val firstName: String,
    @SerializedName("last_name")  val lastName: String
)
data class UserInfoResponse(val user: UserInfo)

data class User(
    val id: Int,
    val username: String?,
    @SerializedName("first_name") val firstName: String?,
    @SerializedName("last_name")  val lastName: String?
) {
    val displayName: String get() = when {
        !firstName.isNullOrBlank() && !lastName.isNullOrBlank() -> "$firstName $lastName"
        !username.isNullOrBlank() -> username!!
        else -> "User #$id"
    }
    val initials: String get() = when {
        !firstName.isNullOrBlank() && !lastName.isNullOrBlank() ->
            "${firstName[0]}${lastName[0]}".uppercase()
        !username.isNullOrBlank() -> username!!.take(2).uppercase()
        else -> "??"
    }
}

data class Exercise(
    val id: Int,
    val name: String,
    val description: String?,
    val reps: Int?,
    @SerializedName("nber_series")    val series: Int?,
    @SerializedName("rest_time")      val restTime: Int?,
    @SerializedName("category_name")  val category: String?,
    @SerializedName("muscle_name")    val muscleName: String?,
    @SerializedName("id_user")        val userId: Int?
)

data class Program(
    val id: Int,
    val name: String,
    val description: String?,
    @SerializedName("id_user") val userId: Int?
)

data class WorkoutExercise(
    val id: Int,
    @SerializedName("id_exercice")    val exerciseId: Int,
    @SerializedName("id_program")     val programId: Int,
    @SerializedName("exercice_name")  val exerciseName: String,
    val reps: Int?,
    @SerializedName("nber_series")    val series: Int?,
    @SerializedName("rest_time")      val restTime: Int?,
    val description: String?
)

data class Category(val id: Int, val name: String)
data class Muscle(val id: Int, val name: String)

data class Friend(
    val id: Int,
    val username: String?,
    @SerializedName("first_name") val firstName: String?,
    @SerializedName("last_name")  val lastName: String?
) {
    val displayName: String get() = when {
        !firstName.isNullOrBlank() && !lastName.isNullOrBlank() -> "$firstName $lastName"
        !username.isNullOrBlank() -> username!!
        else -> "User #$id"
    }
    val initials: String get() = when {
        !firstName.isNullOrBlank() && !lastName.isNullOrBlank() ->
            "${firstName[0]}${lastName[0]}".uppercase()
        !username.isNullOrBlank() -> username!!.take(2).uppercase()
        else -> "??"
    }
}

data class FriendRequest(
    val id: Int,
    val username: String?
) {
    val displayName: String get() = username?.takeIf { it.isNotBlank() } ?: "User #$id"
    val initials: String get() = username?.take(2)?.uppercase() ?: "??"
}

data class ApiResponse<T>(
    val status: String?,
    val message: String?,
    val error: String?,
    val messages: Map<String, String>?,
    val data: T?
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class AnthropicRequest(
    val model: String = "claude-sonnet-4-6",
    @SerializedName("max_tokens") val maxTokens: Int = 1024,
    val system: String,
    val messages: List<AnthropicMessage>
)

data class AnthropicMessage(
    val role: String,
    val content: String
)

data class AnthropicResponse(
    val content: List<AnthropicContent>
)

data class AnthropicContent(
    val type: String,
    val text: String
)

data class ExerciseComment(
    val id: Int,
    @SerializedName("id_exercice") val exerciseId: Int,
    @SerializedName("id_user")     val userId: Int,
    val content: String,
    @SerializedName("user_name")   val userName: String?,
    @SerializedName("created_at")  val createdAt: String?
)

data class RegisterResponse(val token: String?, val message: String?)
