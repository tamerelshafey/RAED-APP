package com.example.data.repository

import com.example.data.config.SupabaseConfig
import com.example.data.config.SupabaseTableSchema
import com.example.data.local.BadgeEntity
import com.example.data.local.ChallengeEntity
import com.example.data.local.LinkedChildEntity
import com.example.data.local.PathStepEntity
import com.example.data.local.PillarProgressEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.RaedDao
import com.example.data.local.SessionDataStore
import com.example.data.local.SessionEntity
import com.example.data.remote.AuthResponse
import com.example.data.remote.CompleteUpdateRequest
import com.example.data.remote.CreateChallengeRequest
import com.example.data.remote.PointsUpdateRequest
import com.example.data.remote.ProfileUpsertRequest
import com.example.data.remote.RefreshTokenRequest
import com.example.data.remote.SignInRequest
import com.example.data.remote.SignUpMetadata
import com.example.data.remote.SignUpRequest
import com.example.data.remote.SupabaseClientFactory
import com.example.data.remote.SupabaseErrorResponse
import com.example.data.remote.UpdateSessionNotesRequest
import com.example.domain.model.CoachingSession
import com.example.domain.model.DailyChallenge
import com.example.domain.model.EarnedBadge
import com.example.domain.model.LearningPathStep
import com.example.domain.model.LinkedChild
import com.example.domain.model.PillarProgress
import com.example.domain.model.PillarType
import com.example.domain.model.SessionStatus
import com.example.domain.model.SupabaseDiagnostics
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

sealed class RaedResult<out T> {
    data class Success<T>(val data: T) : RaedResult<T>()
    data class Error(val message: String, val isConfigMissing: Boolean = false) : RaedResult<Nothing>()
}

class RaedRepository(
    private val clientFactory: SupabaseClientFactory,
    private val sessionDataStore: SessionDataStore,
    private val dao: RaedDao,
) {
    val sessionFlow: Flow<UserSession> = sessionDataStore.sessionFlow

    fun observeProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId).map { it?.toDomain() }

    fun observeStudentProfiles(): Flow<List<UserProfile>> =
        dao.observeStudentProfiles().map { list -> list.map { it.toDomain() } }

    fun observePillars(studentId: String): Flow<List<PillarProgress>> =
        dao.observePillars(studentId).map { list -> list.map { it.toDomain() } }

    fun observePathSteps(studentId: String): Flow<List<LearningPathStep>> =
        dao.observePathSteps(studentId).map { list -> list.map { it.toDomain() } }

    fun observeChallenges(studentId: String): Flow<List<DailyChallenge>> =
        dao.observeChallenges(studentId).map { list -> list.map { it.toDomain() } }

    fun observeBadges(userId: String): Flow<List<EarnedBadge>> =
        dao.observeBadges(userId).map { list -> list.map { it.toDomain() } }

    fun observeSessions(): Flow<List<CoachingSession>> =
        dao.observeSessions().map { list -> list.map { it.toDomain() } }

    fun observeLinkedChildren(parentId: String): Flow<List<LinkedChild>> =
        dao.observeLinkedChildren(parentId).map { list -> list.map { it.toDomain() } }

    suspend fun checkSupabaseConnection(): SupabaseDiagnostics {
        if (!SupabaseConfig.isConfigured) {
            return SupabaseDiagnostics(
                isSecretsConfigured = false,
                isReachable = false,
                httpStatusCode = null,
                discoveredTables = emptyList(),
                missingExpectedTables = SupabaseTableSchema.allExpectedTables,
                summaryMessage = "لم يتم العثور على قيم حقيقية لـ SUPABASE_URL و SUPABASE_ANON_KEY في لوحة الأسرار (Secrets).",
            )
        }
        return try {
            val response = clientFactory.restApi.getPostgrestOpenApi()
            val code = response.code()
            val rawBody = response.body()?.string().orEmpty()
            if (!response.isSuccessful) {
                val msg = when (code) {
                    401, 403 -> "تم الوصول إلى الخادم ولكن مفتاح SUPABASE_ANON_KEY مرفوض ($code)."
                    else -> "تعذر قراءة مخطط PostgREST من Supabase (رمز الحالة: $code)."
                }
                return SupabaseDiagnostics(
                    isSecretsConfigured = true,
                    isReachable = code in 200..499,
                    httpStatusCode = code,
                    discoveredTables = emptyList(),
                    missingExpectedTables = SupabaseTableSchema.allExpectedTables,
                    summaryMessage = msg,
                )
            }

            val discovered = parseOpenApiTables(rawBody)
            val missing = SupabaseTableSchema.allExpectedTables.filterNot { it in discovered }
            val summary = if (discovered.isEmpty()) {
                "تم الاتصال بـ Supabase بنجاح، لكن لم يتم كشف جداول في مخطط OpenAPI العام."
            } else if (missing.isEmpty()) {
                "الاتصال سليم وجميع الجداول السبعة لمنصة رائد متطابقة ومكشوفة في Supabase."
            } else {
                "الاتصال سليم وتم اكتشاف ${discovered.size} جدولاً/مساراً في Supabase."
            }
            SupabaseDiagnostics(
                isSecretsConfigured = true,
                isReachable = true,
                httpStatusCode = code,
                discoveredTables = discovered,
                missingExpectedTables = missing,
                summaryMessage = summary,
            )
        } catch (e: IOException) {
            SupabaseDiagnostics(
                isSecretsConfigured = true,
                isReachable = false,
                httpStatusCode = null,
                discoveredTables = emptyList(),
                missingExpectedTables = SupabaseTableSchema.allExpectedTables,
                summaryMessage = "تعذر الوصول إلى ${SupabaseConfig.url} — تحقق من صحة الرابط واتصال الإنترنت.",
            )
        } catch (e: Exception) {
            SupabaseDiagnostics(
                isSecretsConfigured = true,
                isReachable = false,
                httpStatusCode = null,
                discoveredTables = emptyList(),
                missingExpectedTables = SupabaseTableSchema.allExpectedTables,
                summaryMessage = "حدث خطأ أثناء فحص الاتصال: ${e.localizedMessage ?: "غير معروف"}",
            )
        }
    }

    internal fun parseOpenApiTables(openApiJson: String): List<String> {
        if (openApiJson.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(openApiJson)
            val paths = root.optJSONObject("paths") ?: return@runCatching emptyList()
            val names = mutableListOf<String>()
            val keys = paths.keys()
            while (keys.hasNext()) {
                val rawPath = keys.next().trim('/')
                if (rawPath.isNotBlank() && !rawPath.startsWith("rpc/")) {
                    names.add(rawPath)
                }
            }
            names.sorted()
        }.getOrDefault(emptyList())
    }

    suspend fun signIn(email: String, password: String): RaedResult<UserSession> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error(
                message = "لم يتم ضبط SUPABASE_URL أو SUPABASE_ANON_KEY في لوحة الأسرار (Secrets) بعد.",
                isConfigMissing = true,
            )
        }
        return try {
            val response = clientFactory.authApi.signInWithPassword(
                request = SignInRequest(email = email.trim(), password = password)
            )
            handleAuthResponse(response, fallbackRole = null, fallbackName = "", isSignUp = false)
        } catch (e: IOException) {
            RaedResult.Error("تعذر الاتصال بالخادم، تحقق من اتصال الإنترنت.")
        } catch (e: Exception) {
            RaedResult.Error("حدث خطأ غير متوقع أثناء تسجيل الدخول.")
        }
    }

    suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
    ): RaedResult<UserSession> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error(
                message = "لم يتم ضبط SUPABASE_URL أو SUPABASE_ANON_KEY في لوحة الأسرار (Secrets) بعد.",
                isConfigMissing = true,
            )
        }
        return try {
            val response = clientFactory.authApi.signUp(
                request = SignUpRequest(
                    email = email.trim(),
                    password = password,
                    data = SignUpMetadata(fullName = fullName.trim(), role = role.rawValue),
                )
            )
            handleAuthResponse(response, fallbackRole = role, fallbackName = fullName.trim(), isSignUp = true)
        } catch (e: IOException) {
            RaedResult.Error("تعذر الاتصال بالخادم، تحقق من اتصال الإنترنت.")
        } catch (e: Exception) {
            RaedResult.Error("تعذر إنشاء الحساب في الوقت الحالي.")
        }
    }

    private suspend fun handleAuthResponse(
        response: Response<AuthResponse>,
        fallbackRole: UserRole?,
        fallbackName: String,
        isSignUp: Boolean,
    ): RaedResult<UserSession> {
        if (!response.isSuccessful) {
            return RaedResult.Error(parseSupabaseError(response))
        }
        val body = response.body()
        val accessToken = body?.accessToken.orEmpty()
        val userId = body?.user?.id.orEmpty()
        if (accessToken.isBlank() || userId.isBlank()) {
            return RaedResult.Error("تم إنشاء الحساب. يرجى تأكيد البريد الإلكتروني ثم تسجيل الدخول.")
        }

        val metadataRole = body?.user?.userMetadata?.get("role")?.toString()
        val metadataName = body?.user?.userMetadata?.get("full_name")?.toString()
        val initialSession = UserSession(
            accessToken = accessToken,
            refreshToken = body?.refreshToken.orEmpty(),
            userId = userId,
            email = body?.user?.email.orEmpty(),
            fullName = metadataName?.takeIf { it.isNotBlank() } ?: fallbackName,
            role = fallbackRole ?: UserRole.fromRaw(metadataRole),
        )
        sessionDataStore.saveSession(initialSession)

        val profileRes = fetchAndCacheOwnProfile(initialSession, createIfMissing = isSignUp)
        val finalSession = if (profileRes != null) {
            initialSession.copy(
                fullName = profileRes.fullName.ifBlank { initialSession.fullName },
                role = profileRes.role,
            ).also { sessionDataStore.saveSession(it) }
        } else {
            dao.upsertProfile(
                ProfileEntity(
                    id = initialSession.userId,
                    fullName = initialSession.fullName.ifBlank { initialSession.email.substringBefore('@') },
                    email = initialSession.email,
                    roleRaw = initialSession.role.rawValue,
                    avatarUrl = null,
                    points = 0,
                    streakDays = 0,
                    ageGroup = null,
                )
            )
            initialSession
        }
        return RaedResult.Success(finalSession)
    }

    suspend fun selectChild(childId: String) {
        sessionDataStore.updateSelectedChildId(childId)
        val session = sessionDataStore.currentSession()
        if (session.isAuthenticated && SupabaseConfig.isConfigured) {
            syncStudentDetails(childId)
        }
    }

    suspend fun refreshWorkspace(): RaedResult<Unit> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error(
                message = "لم يتم ضبط SUPABASE_URL أو SUPABASE_ANON_KEY في لوحة الأسرار (Secrets) بعد.",
                isConfigMissing = true,
            )
        }
        val session = sessionDataStore.currentSession()
        if (!session.isAuthenticated) {
            return RaedResult.Error("الجلسة غير نشطة، يرجى تسجيل الدخول.")
        }
        return try {
            val refreshedProfile = fetchAndCacheOwnProfile(session, createIfMissing = false)
            val activeRole = refreshedProfile?.role ?: session.role
            if (refreshedProfile != null && activeRole != session.role) {
                sessionDataStore.saveSession(
                    session.copy(role = activeRole, fullName = refreshedProfile.fullName)
                )
            }

            when (activeRole) {
                UserRole.STUDENT -> {
                    syncStudentDetails(session.userId)
                    syncSessions(studentId = session.userId, coachId = null)
                }
                UserRole.PARENT -> {
                    val childrenRes = executeWithTokenRefresh {
                        clientFactory.restApi.getParentChildren(
                            table = SupabaseTableSchema.PARENT_CHILDREN,
                            parentIdFilter = "eq.${session.userId}",
                        )
                    }
                    if (childrenRes.isSuccessful) {
                        val children = childrenRes.body().orEmpty().mapNotNull { dto ->
                            val cId = dto.childId ?: return@mapNotNull null
                            LinkedChildEntity(
                                childId = cId,
                                parentId = session.userId,
                                fullName = dto.childName.orEmpty().ifBlank { "طالب" },
                                ageGroup = dto.childAgeGroup,
                                points = dto.childPoints ?: 0,
                                streakDays = dto.childStreakDays ?: 0,
                            )
                        }
                        dao.clearLinkedChildren(session.userId)
                        dao.upsertLinkedChildren(children)

                        val targetChildId = session.selectedChildId
                            .takeIf { id -> children.any { it.childId == id } }
                            ?: children.firstOrNull()?.childId.orEmpty()
                        if (targetChildId.isNotBlank()) {
                            sessionDataStore.updateSelectedChildId(targetChildId)
                            syncStudentDetails(targetChildId)
                            syncSessions(studentId = targetChildId, coachId = null)
                        }
                    }
                }
                UserRole.COACH -> {
                    syncSessions(studentId = null, coachId = session.userId)
                    val studentsRes = executeWithTokenRefresh {
                        clientFactory.restApi.getProfiles(
                            table = SupabaseTableSchema.PROFILES,
                            roleFilter = "eq.${UserRole.STUDENT.rawValue}",
                        )
                    }
                    if (studentsRes.isSuccessful) {
                        studentsRes.body().orEmpty().forEach { dto ->
                            val id = dto.id ?: return@forEach
                            dao.upsertProfile(
                                ProfileEntity(
                                    id = id,
                                    fullName = dto.fullName.orEmpty().ifBlank { "طالب" },
                                    email = dto.email.orEmpty(),
                                    roleRaw = dto.role ?: UserRole.STUDENT.rawValue,
                                    avatarUrl = dto.avatarUrl,
                                    points = dto.points ?: 0,
                                    streakDays = dto.streakDays ?: 0,
                                    ageGroup = dto.ageGroup,
                                )
                            )
                        }
                    }
                }
            }
            RaedResult.Success(Unit)
        } catch (e: IOException) {
            RaedResult.Error("تعذر تحديث البيانات من Supabase، يتم عرض آخر نسخة محفوظة.")
        } catch (e: Exception) {
            RaedResult.Error("حدث خطأ أثناء مزامنة البيانات مع الخادم.")
        }
    }

    private suspend fun fetchAndCacheOwnProfile(
        session: UserSession,
        createIfMissing: Boolean,
    ): UserProfile? {
        val response = executeWithTokenRefresh {
            clientFactory.restApi.getProfiles(
                table = SupabaseTableSchema.PROFILES,
                idFilter = "eq.${session.userId}",
            )
        }
        var dto = response.body()?.firstOrNull()
        if (dto == null && response.isSuccessful && createIfMissing) {
            val upsertRes = executeWithTokenRefresh {
                clientFactory.restApi.upsertProfile(
                    table = SupabaseTableSchema.PROFILES,
                    body = ProfileUpsertRequest(
                        id = session.userId,
                        fullName = session.fullName.ifBlank { session.email.substringBefore('@') },
                        email = session.email,
                        role = session.role.rawValue,
                    ),
                )
            }
            dto = upsertRes.body()?.firstOrNull()
        }
        dto ?: return null
        val entity = ProfileEntity(
            id = dto.id ?: session.userId,
            fullName = dto.fullName.orEmpty().ifBlank { session.fullName },
            email = dto.email.orEmpty().ifBlank { session.email },
            roleRaw = dto.role ?: session.role.rawValue,
            avatarUrl = dto.avatarUrl,
            points = dto.points ?: 0,
            streakDays = dto.streakDays ?: 0,
            ageGroup = dto.ageGroup,
        )
        dao.upsertProfile(entity)
        return entity.toDomain()
    }

    private suspend fun syncStudentDetails(studentId: String) {
        val pillarsRes = executeWithTokenRefresh {
            clientFactory.restApi.getPillarProgress(
                table = SupabaseTableSchema.PILLAR_PROGRESS,
                studentIdFilter = "eq.$studentId",
            )
        }
        if (pillarsRes.isSuccessful) {
            val entities = pillarsRes.body().orEmpty().mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                PillarProgressEntity(
                    id = id,
                    studentId = dto.studentId ?: studentId,
                    pillarKey = dto.pillarKey ?: PillarType.PERSONAL.key,
                    progressPercent = dto.progressPercent ?: 0,
                    assessmentScore = dto.assessmentScore ?: 0,
                )
            }
            dao.clearPillarsForStudent(studentId)
            dao.replacePillars(entities)
        }

        val pathsRes = executeWithTokenRefresh {
            clientFactory.restApi.getLearningPaths(
                table = SupabaseTableSchema.LEARNING_PATHS,
                studentIdFilter = "eq.$studentId",
            )
        }
        if (pathsRes.isSuccessful) {
            val entities = pathsRes.body().orEmpty().mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                PathStepEntity(
                    id = id,
                    studentId = dto.studentId ?: studentId,
                    pillarKey = dto.pillarKey ?: PillarType.PERSONAL.key,
                    title = dto.title.orEmpty(),
                    description = dto.description.orEmpty(),
                    stepOrder = dto.stepOrder ?: 0,
                    isCompleted = dto.isCompleted ?: false,
                )
            }
            dao.clearPathStepsForStudent(studentId)
            dao.upsertPathSteps(entities)
        }

        val challengesRes = executeWithTokenRefresh {
            clientFactory.restApi.getDailyChallenges(
                table = SupabaseTableSchema.DAILY_CHALLENGES,
                studentIdFilter = "eq.$studentId",
            )
        }
        if (challengesRes.isSuccessful) {
            val entities = challengesRes.body().orEmpty().mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                ChallengeEntity(
                    id = id,
                    studentId = dto.studentId ?: studentId,
                    pillarKey = dto.pillarKey ?: PillarType.PERSONAL.key,
                    title = dto.title.orEmpty(),
                    description = dto.description.orEmpty(),
                    points = dto.points ?: 10,
                    isCompleted = dto.isCompleted ?: false,
                    dueDate = dto.dueDate.orEmpty(),
                )
            }
            dao.clearChallengesForStudent(studentId)
            dao.upsertChallenges(entities)
        }

        val badgesRes = executeWithTokenRefresh {
            clientFactory.restApi.getUserBadges(
                table = SupabaseTableSchema.USER_BADGES,
                userIdFilter = "eq.$studentId",
            )
        }
        if (badgesRes.isSuccessful) {
            val entities = badgesRes.body().orEmpty().mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                BadgeEntity(
                    id = id,
                    userId = dto.userId ?: studentId,
                    title = dto.title.orEmpty(),
                    description = dto.description.orEmpty(),
                    iconKey = dto.iconKey.orEmpty(),
                    earnedAt = dto.earnedAt.orEmpty(),
                )
            }
            dao.clearBadgesForUser(studentId)
            dao.upsertBadges(entities)
        }
    }

    private suspend fun syncSessions(studentId: String?, coachId: String?) {
        val sessionsRes = executeWithTokenRefresh {
            clientFactory.restApi.getCoachingSessions(
                table = SupabaseTableSchema.COACHING_SESSIONS,
                studentIdFilter = studentId?.let { "eq.$it" },
                coachIdFilter = coachId?.let { "eq.$it" },
            )
        }
        if (sessionsRes.isSuccessful) {
            val entities = sessionsRes.body().orEmpty().mapNotNull { dto ->
                val id = dto.id ?: return@mapNotNull null
                SessionEntity(
                    id = id,
                    studentId = dto.studentId.orEmpty(),
                    studentName = dto.studentName.orEmpty().ifBlank { "طالب" },
                    coachId = dto.coachId.orEmpty(),
                    coachName = dto.coachName.orEmpty().ifBlank { "المدرب" },
                    scheduledAt = dto.scheduledAt.orEmpty(),
                    statusRaw = dto.status ?: SessionStatus.SCHEDULED.rawValue,
                    meetingUrl = dto.meetingUrl,
                    coachNotes = dto.coachNotes,
                )
            }
            dao.clearSessions()
            dao.upsertSessions(entities)
        }
    }

    suspend fun completeChallenge(
        challenge: DailyChallenge,
        currentPoints: Int,
    ): RaedResult<Unit> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error("يرجى ضبط إعدادات Supabase في لوحة الأسرار أولاً.", isConfigMissing = true)
        }
        val newCompleted = !challenge.isCompleted
        dao.updateChallengeCompleted(challenge.id, newCompleted)
        return try {
            val res = executeWithTokenRefresh {
                clientFactory.restApi.updateDailyChallenge(
                    table = SupabaseTableSchema.DAILY_CHALLENGES,
                    idFilter = "eq.${challenge.id}",
                    body = CompleteUpdateRequest(isCompleted = newCompleted),
                )
            }
            if (!res.isSuccessful) {
                dao.updateChallengeCompleted(challenge.id, challenge.isCompleted)
                return RaedResult.Error(parseSupabaseError(res))
            }
            val delta = if (newCompleted) challenge.points else -challenge.points
            val updatedPoints = (currentPoints + delta).coerceAtLeast(0)
            executeWithTokenRefresh {
                clientFactory.restApi.updateProfilePoints(
                    table = SupabaseTableSchema.PROFILES,
                    idFilter = "eq.${challenge.studentId}",
                    body = PointsUpdateRequest(points = updatedPoints),
                )
            }
            refreshWorkspace()
            RaedResult.Success(Unit)
        } catch (e: IOException) {
            dao.updateChallengeCompleted(challenge.id, challenge.isCompleted)
            RaedResult.Error("تعذر حفظ التقدم بسبب انقطاع الاتصال.")
        }
    }

    suspend fun togglePathStep(step: LearningPathStep): RaedResult<Unit> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error("يرجى ضبط إعدادات Supabase أولاً.", isConfigMissing = true)
        }
        val targetState = !step.isCompleted
        dao.updatePathStepCompleted(step.id, targetState)
        return try {
            val res = executeWithTokenRefresh {
                clientFactory.restApi.updateLearningPathStep(
                    table = SupabaseTableSchema.LEARNING_PATHS,
                    idFilter = "eq.${step.id}",
                    body = CompleteUpdateRequest(isCompleted = targetState),
                )
            }
            if (!res.isSuccessful) {
                dao.updatePathStepCompleted(step.id, step.isCompleted)
                RaedResult.Error(parseSupabaseError(res))
            } else {
                RaedResult.Success(Unit)
            }
        } catch (e: IOException) {
            dao.updatePathStepCompleted(step.id, step.isCompleted)
            RaedResult.Error("تعذر تحديث خطوة المسار، تحقق من الشبكة.")
        }
    }

    suspend fun updateSessionNotes(
        sessionId: String,
        notes: String,
        markCompleted: Boolean,
    ): RaedResult<Unit> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error("يرجى ضبط إعدادات Supabase أولاً.", isConfigMissing = true)
        }
        val status = if (markCompleted) SessionStatus.COMPLETED.rawValue else SessionStatus.SCHEDULED.rawValue
        return try {
            val res = executeWithTokenRefresh {
                clientFactory.restApi.updateCoachingSessionNotes(
                    table = SupabaseTableSchema.COACHING_SESSIONS,
                    idFilter = "eq.$sessionId",
                    body = UpdateSessionNotesRequest(coachNotes = notes.trim(), status = status),
                )
            }
            if (!res.isSuccessful) {
                RaedResult.Error(parseSupabaseError(res))
            } else {
                dao.updateSessionNotes(sessionId, notes.trim(), status)
                RaedResult.Success(Unit)
            }
        } catch (e: IOException) {
            RaedResult.Error("تعذر حفظ ملاحظات الجلسة.")
        }
    }

    suspend fun assignChallenge(
        studentId: String,
        pillar: PillarType,
        title: String,
        description: String,
        points: Int,
    ): RaedResult<Unit> {
        if (!SupabaseConfig.isConfigured) {
            return RaedResult.Error("يرجى ضبط إعدادات Supabase أولاً.", isConfigMissing = true)
        }
        return try {
            val res = executeWithTokenRefresh {
                clientFactory.restApi.createDailyChallenge(
                    table = SupabaseTableSchema.DAILY_CHALLENGES,
                    body = CreateChallengeRequest(
                        studentId = studentId,
                        pillarKey = pillar.key,
                        title = title.trim(),
                        description = description.trim(),
                        points = points.coerceIn(5, 200),
                    ),
                )
            }
            if (!res.isSuccessful) {
                RaedResult.Error(parseSupabaseError(res))
            } else {
                syncStudentDetails(studentId)
                RaedResult.Success(Unit)
            }
        } catch (e: IOException) {
            RaedResult.Error("تعذر إرسال التحدي الجديد إلى Supabase.")
        }
    }

    suspend fun loadStudentDetailsForCoach(studentId: String) {
        if (SupabaseConfig.isConfigured) {
            syncStudentDetails(studentId)
        }
    }

    suspend fun signOut() {
        try {
            if (SupabaseConfig.isConfigured) {
                clientFactory.authApi.signOut()
            }
        } catch (_: Exception) {
            // Clear local session regardless of network outcome
        }
        sessionDataStore.clearSession()
        dao.clearProfiles()
        dao.clearAllPillars()
        dao.clearAllPathSteps()
        dao.clearAllChallenges()
        dao.clearAllBadges()
        dao.clearSessions()
        dao.clearAllLinkedChildren()
    }

    private suspend fun <T> executeWithTokenRefresh(call: suspend () -> Response<T>): Response<T> {
        val initial = call()
        if (initial.code() != 401) return initial
        val current = sessionDataStore.currentSession()
        if (current.refreshToken.isBlank()) return initial

        val refreshRes = clientFactory.authApi.refreshToken(
            request = RefreshTokenRequest(current.refreshToken)
        )
        val body = refreshRes.body()
        if (refreshRes.isSuccessful && !body?.accessToken.isNullOrBlank()) {
            sessionDataStore.saveSession(
                current.copy(
                    accessToken = body?.accessToken.orEmpty(),
                    refreshToken = body?.refreshToken ?: current.refreshToken,
                )
            )
            return call()
        }
        return initial
    }

    private fun <T> parseSupabaseError(response: Response<T>): String {
        val raw = response.errorBody()?.string().orEmpty()
        val parsed = runCatching {
            clientFactory.moshi.adapter(SupabaseErrorResponse::class.java).fromJson(raw)
        }.getOrNull()
        val detail = parsed?.errorDescription ?: parsed?.msg ?: parsed?.message ?: parsed?.error
        return when {
            response.code() == 401 -> "بيانات الدخول غير صحيحة أو انتهت الجلسة."
            response.code() == 403 -> "ليس لديك صلاحية تنفيذ هذا الإجراء (RLS)."
            response.code() == 404 -> "الجدول أو المسار غير موجود في Supabase (${response.code()})."
            !detail.isNullOrBlank() -> detail
            else -> "فشل الطلب من الخادم (${response.code()})"
        }
    }
}
