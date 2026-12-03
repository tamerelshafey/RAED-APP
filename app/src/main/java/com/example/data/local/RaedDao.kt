package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RaedDao {
    @Query("SELECT * FROM cached_profiles WHERE id = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<ProfileEntity?>

    @Query("SELECT * FROM cached_profiles WHERE roleRaw = 'student' ORDER BY fullName ASC")
    fun observeStudentProfiles(): Flow<List<ProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("SELECT * FROM cached_pillars WHERE studentId = :studentId")
    fun observePillars(studentId: String): Flow<List<PillarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replacePillars(items: List<PillarProgressEntity>)

    @Query("DELETE FROM cached_pillars WHERE studentId = :studentId")
    suspend fun clearPillarsForStudent(studentId: String)

    @Query("SELECT * FROM cached_path_steps WHERE studentId = :studentId ORDER BY stepOrder ASC")
    fun observePathSteps(studentId: String): Flow<List<PathStepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPathSteps(items: List<PathStepEntity>)

    @Query("DELETE FROM cached_path_steps WHERE studentId = :studentId")
    suspend fun clearPathStepsForStudent(studentId: String)

    @Query("UPDATE cached_path_steps SET isCompleted = :isCompleted WHERE id = :stepId")
    suspend fun updatePathStepCompleted(stepId: String, isCompleted: Boolean)

    @Query("SELECT * FROM cached_challenges WHERE studentId = :studentId ORDER BY isCompleted ASC, dueDate DESC")
    fun observeChallenges(studentId: String): Flow<List<ChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenges(items: List<ChallengeEntity>)

    @Query("DELETE FROM cached_challenges WHERE studentId = :studentId")
    suspend fun clearChallengesForStudent(studentId: String)

    @Query("UPDATE cached_challenges SET isCompleted = :isCompleted WHERE id = :challengeId")
    suspend fun updateChallengeCompleted(challengeId: String, isCompleted: Boolean)

    @Query("SELECT * FROM cached_badges WHERE userId = :userId ORDER BY earnedAt DESC")
    fun observeBadges(userId: String): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadges(items: List<BadgeEntity>)

    @Query("DELETE FROM cached_badges WHERE userId = :userId")
    suspend fun clearBadgesForUser(userId: String)

    @Query("SELECT * FROM cached_sessions ORDER BY scheduledAt ASC")
    fun observeSessions(): Flow<List<SessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessions(items: List<SessionEntity>)

    @Query("DELETE FROM cached_sessions")
    suspend fun clearSessions()

    @Query("UPDATE cached_sessions SET coachNotes = :notes, statusRaw = :statusRaw WHERE id = :sessionId")
    suspend fun updateSessionNotes(sessionId: String, notes: String, statusRaw: String)

    @Query("SELECT * FROM cached_linked_children WHERE parentId = :parentId")
    fun observeLinkedChildren(parentId: String): Flow<List<LinkedChildEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLinkedChildren(items: List<LinkedChildEntity>)

    @Query("DELETE FROM cached_linked_children WHERE parentId = :parentId")
    suspend fun clearLinkedChildren(parentId: String)

    @Query("DELETE FROM cached_profiles")
    suspend fun clearProfiles()

    @Query("DELETE FROM cached_pillars")
    suspend fun clearAllPillars()

    @Query("DELETE FROM cached_path_steps")
    suspend fun clearAllPathSteps()

    @Query("DELETE FROM cached_challenges")
    suspend fun clearAllChallenges()

    @Query("DELETE FROM cached_badges")
    suspend fun clearAllBadges()

    @Query("DELETE FROM cached_linked_children")
    suspend fun clearAllLinkedChildren()
}
