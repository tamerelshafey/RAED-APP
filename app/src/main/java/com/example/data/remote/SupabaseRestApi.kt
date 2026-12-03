package com.example.data.remote

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SupabaseRestApi {
    @GET("rest/v1/")
    suspend fun getPostgrestOpenApi(
        @Header("Accept") accept: String = "application/openapi+json",
    ): Response<ResponseBody>

    @GET("rest/v1/{table}")
    suspend fun getProfiles(
        @Path("table") table: String,
        @Query("id") idFilter: String? = null,
        @Query("role") roleFilter: String? = null,
        @Query("select") select: String = "*",
    ): Response<List<ProfileDto>>

    @POST("rest/v1/{table}")
    suspend fun upsertProfile(
        @Path("table") table: String,
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body body: ProfileUpsertRequest,
    ): Response<List<ProfileDto>>

    @GET("rest/v1/{table}")
    suspend fun getPillarProgress(
        @Path("table") table: String,
        @Query("student_id") studentIdFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<PillarProgressDto>>

    @GET("rest/v1/{table}")
    suspend fun getLearningPaths(
        @Path("table") table: String,
        @Query("student_id") studentIdFilter: String,
        @Query("order") order: String = "step_order.asc",
        @Query("select") select: String = "*",
    ): Response<List<LearningPathStepDto>>

    @PATCH("rest/v1/{table}")
    suspend fun updateLearningPathStep(
        @Path("table") table: String,
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CompleteUpdateRequest,
    ): Response<List<LearningPathStepDto>>

    @GET("rest/v1/{table}")
    suspend fun getDailyChallenges(
        @Path("table") table: String,
        @Query("student_id") studentIdFilter: String,
        @Query("order") order: String = "due_date.desc",
        @Query("select") select: String = "*",
    ): Response<List<DailyChallengeDto>>

    @POST("rest/v1/{table}")
    suspend fun createDailyChallenge(
        @Path("table") table: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CreateChallengeRequest,
    ): Response<List<DailyChallengeDto>>

    @PATCH("rest/v1/{table}")
    suspend fun updateDailyChallenge(
        @Path("table") table: String,
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: CompleteUpdateRequest,
    ): Response<List<DailyChallengeDto>>

    @PATCH("rest/v1/{table}")
    suspend fun updateProfilePoints(
        @Path("table") table: String,
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: PointsUpdateRequest,
    ): Response<List<ProfileDto>>

    @GET("rest/v1/{table}")
    suspend fun getUserBadges(
        @Path("table") table: String,
        @Query("user_id") userIdFilter: String,
        @Query("order") order: String = "earned_at.desc",
        @Query("select") select: String = "*",
    ): Response<List<UserBadgeDto>>

    @GET("rest/v1/{table}")
    suspend fun getCoachingSessions(
        @Path("table") table: String,
        @Query("student_id") studentIdFilter: String? = null,
        @Query("coach_id") coachIdFilter: String? = null,
        @Query("order") order: String = "scheduled_at.asc",
        @Query("select") select: String = "*",
    ): Response<List<CoachingSessionDto>>

    @PATCH("rest/v1/{table}")
    suspend fun updateCoachingSessionNotes(
        @Path("table") table: String,
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body body: UpdateSessionNotesRequest,
    ): Response<List<CoachingSessionDto>>

    @GET("rest/v1/{table}")
    suspend fun getParentChildren(
        @Path("table") table: String,
        @Query("parent_id") parentIdFilter: String,
        @Query("select") select: String = "*",
    ): Response<List<ParentChildDto>>
}
