package com.example.domain.model

enum class UserRole(val rawValue: String) {
    STUDENT("student"),
    PARENT("parent"),
    COACH("coach");

    companion object {
        fun fromRaw(raw: String?): UserRole {
            return when (raw?.trim()?.lowercase()) {
                "parent", "guardian", "ولي أمر" -> PARENT
                "coach", "mentor", "trainer", "مدرب" -> COACH
                else -> STUDENT
            }
        }
    }
}

enum class PillarType(val key: String) {
    PSYCHOLOGICAL("psychological"),
    SOCIAL("social"),
    VALUES_FAITH("values_faith"),
    HEALTH("health"),
    PERSONAL("personal");

    companion object {
        fun fromKey(key: String?): PillarType {
            return when (key?.trim()?.lowercase()) {
                "psychological", "mental", "نفسي" -> PSYCHOLOGICAL
                "social", "اجتماعي" -> SOCIAL
                "values_faith", "values", "faith", "spiritual", "قيم", "إيمان" -> VALUES_FAITH
                "health", "physical", "صحي" -> HEALTH
                "personal", "skills", "شخصي" -> PERSONAL
                else -> PERSONAL
            }
        }
    }
}

enum class SessionStatus(val rawValue: String) {
    SCHEDULED("scheduled"),
    COMPLETED("completed"),
    CANCELLED("cancelled");

    companion object {
        fun fromRaw(raw: String?): SessionStatus {
            return when (raw?.trim()?.lowercase()) {
                "completed", "done" -> COMPLETED
                "cancelled", "canceled" -> CANCELLED
                else -> SCHEDULED
            }
        }
    }
}

data class UserSession(
    val accessToken: String = "",
    val refreshToken: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: UserRole = UserRole.STUDENT,
    val selectedChildId: String = "",
) {
    val isAuthenticated: Boolean
        get() = accessToken.isNotBlank() && userId.isNotBlank()
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val avatarUrl: String?,
    val points: Int,
    val streakDays: Int,
    val ageGroup: String?,
)

data class PillarProgress(
    val id: String,
    val studentId: String,
    val pillar: PillarType,
    val progressPercent: Int,
    val assessmentScore: Int,
)

data class LearningPathStep(
    val id: String,
    val studentId: String,
    val pillar: PillarType,
    val title: String,
    val description: String,
    val stepOrder: Int,
    val isCompleted: Boolean,
)

data class DailyChallenge(
    val id: String,
    val studentId: String,
    val pillar: PillarType,
    val title: String,
    val description: String,
    val points: Int,
    val isCompleted: Boolean,
    val dueDate: String,
)

data class EarnedBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val earnedAt: String,
)

data class CoachingSession(
    val id: String,
    val studentId: String,
    val studentName: String,
    val coachId: String,
    val coachName: String,
    val scheduledAt: String,
    val status: SessionStatus,
    val meetingUrl: String?,
    val coachNotes: String?,
)

data class LinkedChild(
    val childId: String,
    val fullName: String,
    val ageGroup: String?,
    val points: Int,
    val streakDays: Int,
)

data class CoachStudentSummary(
    val studentId: String,
    val fullName: String,
    val ageGroup: String?,
    val points: Int,
    val streakDays: Int,
    val nextSessionAt: String?,
)

data class SupabaseDiagnostics(
    val isSecretsConfigured: Boolean,
    val isReachable: Boolean,
    val httpStatusCode: Int?,
    val discoveredTables: List<String>,
    val missingExpectedTables: List<String>,
    val summaryMessage: String,
    val checkedAtMillis: Long = System.currentTimeMillis(),
)

