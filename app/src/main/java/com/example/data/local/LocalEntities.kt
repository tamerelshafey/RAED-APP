package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.CoachingSession
import com.example.domain.model.DailyChallenge
import com.example.domain.model.EarnedBadge
import com.example.domain.model.LearningPathStep
import com.example.domain.model.LinkedChild
import com.example.domain.model.PillarProgress
import com.example.domain.model.PillarType
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole

@Entity(tableName = "cached_profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val roleRaw: String,
    val avatarUrl: String?,
    val points: Int,
    val streakDays: Int,
    val ageGroup: String?,
) {
    fun toDomain() = UserProfile(
        id = id,
        fullName = fullName,
        email = email,
        role = UserRole.fromRaw(roleRaw),
        avatarUrl = avatarUrl,
        points = points,
        streakDays = streakDays,
        ageGroup = ageGroup,
    )
}

@Entity(tableName = "cached_pillars")
data class PillarProgressEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val pillarKey: String,
    val progressPercent: Int,
    val assessmentScore: Int,
) {
    fun toDomain() = PillarProgress(
        id = id,
        studentId = studentId,
        pillar = PillarType.fromKey(pillarKey),
        progressPercent = progressPercent.coerceIn(0, 100),
        assessmentScore = assessmentScore.coerceIn(0, 100),
    )
}

@Entity(tableName = "cached_path_steps")
data class PathStepEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val pillarKey: String,
    val title: String,
    val description: String,
    val stepOrder: Int,
    val isCompleted: Boolean,
) {
    fun toDomain() = LearningPathStep(
        id = id,
        studentId = studentId,
        pillar = PillarType.fromKey(pillarKey),
        title = title,
        description = description,
        stepOrder = stepOrder,
        isCompleted = isCompleted,
    )
}

@Entity(tableName = "cached_challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val pillarKey: String,
    val title: String,
    val description: String,
    val points: Int,
    val isCompleted: Boolean,
    val dueDate: String,
) {
    fun toDomain() = DailyChallenge(
        id = id,
        studentId = studentId,
        pillar = PillarType.fromKey(pillarKey),
        title = title,
        description = description,
        points = points,
        isCompleted = isCompleted,
        dueDate = dueDate,
    )
}

@Entity(tableName = "cached_badges")
data class BadgeEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val earnedAt: String,
) {
    fun toDomain() = EarnedBadge(
        id = id,
        title = title,
        description = description,
        iconKey = iconKey,
        earnedAt = earnedAt,
    )
}

@Entity(tableName = "cached_sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val studentId: String,
    val studentName: String,
    val coachId: String,
    val coachName: String,
    val scheduledAt: String,
    val statusRaw: String,
    val meetingUrl: String?,
    val coachNotes: String?,
) {
    fun toDomain() = CoachingSession(
        id = id,
        studentId = studentId,
        studentName = studentName,
        coachId = coachId,
        coachName = coachName,
        scheduledAt = scheduledAt,
        status = SessionStatus.fromRaw(statusRaw),
        meetingUrl = meetingUrl,
        coachNotes = coachNotes,
    )
}

@Entity(tableName = "cached_linked_children")
data class LinkedChildEntity(
    @PrimaryKey val childId: String,
    val parentId: String,
    val fullName: String,
    val ageGroup: String?,
    val points: Int,
    val streakDays: Int,
) {
    fun toDomain() = LinkedChild(
        childId = childId,
        fullName = fullName,
        ageGroup = ageGroup,
        points = points,
        streakDays = streakDays,
    )
}
