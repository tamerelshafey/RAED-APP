package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SignInRequest(
    val email: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class SignUpMetadata(
    @Json(name = "full_name") val fullName: String,
    val role: String,
)

@JsonClass(generateAdapter = true)
data class SignUpRequest(
    val email: String,
    val password: String,
    val data: SignUpMetadata,
)

@JsonClass(generateAdapter = true)
data class RefreshTokenRequest(
    @Json(name = "refresh_token") val refreshToken: String,
)

@JsonClass(generateAdapter = true)
data class SupabaseUserDto(
    val id: String? = null,
    val email: String? = null,
    @Json(name = "user_metadata") val userMetadata: Map<String, Any?>? = null,
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access_token") val accessToken: String? = null,
    @Json(name = "refresh_token") val refreshToken: String? = null,
    @Json(name = "token_type") val tokenType: String? = null,
    @Json(name = "expires_in") val expiresIn: Long? = null,
    val user: SupabaseUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseErrorResponse(
    val error: String? = null,
    @Json(name = "error_description") val errorDescription: String? = null,
    val msg: String? = null,
    val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileDto(
    val id: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    val email: String? = null,
    val role: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    val points: Int? = null,
    @Json(name = "streak_days") val streakDays: Int? = null,
    @Json(name = "age_group") val ageGroup: String? = null,
)

@JsonClass(generateAdapter = true)
data class ProfileUpsertRequest(
    val id: String,
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val role: String,
)

@JsonClass(generateAdapter = true)
data class PillarProgressDto(
    val id: String? = null,
    @Json(name = "student_id") val studentId: String? = null,
    @Json(name = "pillar_key") val pillarKey: String? = null,
    @Json(name = "progress_percent") val progressPercent: Int? = null,
    @Json(name = "assessment_score") val assessmentScore: Int? = null,
)

@JsonClass(generateAdapter = true)
data class LearningPathStepDto(
    val id: String? = null,
    @Json(name = "student_id") val studentId: String? = null,
    @Json(name = "pillar_key") val pillarKey: String? = null,
    val title: String? = null,
    val description: String? = null,
    @Json(name = "step_order") val stepOrder: Int? = null,
    @Json(name = "is_completed") val isCompleted: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class DailyChallengeDto(
    val id: String? = null,
    @Json(name = "student_id") val studentId: String? = null,
    @Json(name = "pillar_key") val pillarKey: String? = null,
    val title: String? = null,
    val description: String? = null,
    val points: Int? = null,
    @Json(name = "is_completed") val isCompleted: Boolean? = null,
    @Json(name = "due_date") val dueDate: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateChallengeRequest(
    @Json(name = "student_id") val studentId: String,
    @Json(name = "pillar_key") val pillarKey: String,
    val title: String,
    val description: String,
    val points: Int,
    @Json(name = "is_completed") val isCompleted: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class CompleteUpdateRequest(
    @Json(name = "is_completed") val isCompleted: Boolean,
)

@JsonClass(generateAdapter = true)
data class PointsUpdateRequest(
    val points: Int,
)

@JsonClass(generateAdapter = true)
data class UserBadgeDto(
    val id: String? = null,
    @Json(name = "user_id") val userId: String? = null,
    val title: String? = null,
    val description: String? = null,
    @Json(name = "icon_key") val iconKey: String? = null,
    @Json(name = "earned_at") val earnedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class CoachingSessionDto(
    val id: String? = null,
    @Json(name = "student_id") val studentId: String? = null,
    @Json(name = "student_name") val studentName: String? = null,
    @Json(name = "coach_id") val coachId: String? = null,
    @Json(name = "coach_name") val coachName: String? = null,
    @Json(name = "scheduled_at") val scheduledAt: String? = null,
    val status: String? = null,
    @Json(name = "meeting_url") val meetingUrl: String? = null,
    @Json(name = "coach_notes") val coachNotes: String? = null,
)

@JsonClass(generateAdapter = true)
data class UpdateSessionNotesRequest(
    @Json(name = "coach_notes") val coachNotes: String,
    val status: String,
)

@JsonClass(generateAdapter = true)
data class ParentChildDto(
    @Json(name = "parent_id") val parentId: String? = null,
    @Json(name = "child_id") val childId: String? = null,
    @Json(name = "child_name") val childName: String? = null,
    @Json(name = "child_age_group") val childAgeGroup: String? = null,
    @Json(name = "child_points") val childPoints: Int? = null,
    @Json(name = "child_streak_days") val childStreakDays: Int? = null,
)
