package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.config.SupabaseConfig
import com.example.data.repository.RaedRepository
import com.example.data.repository.RaedResult
import com.example.domain.model.CoachingSession
import com.example.domain.model.DailyChallenge
import com.example.domain.model.EarnedBadge
import com.example.domain.model.LearningPathStep
import com.example.domain.model.LinkedChild
import com.example.domain.model.PillarProgress
import com.example.domain.model.PillarType
import com.example.domain.model.SupabaseDiagnostics
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RaedUiState(
    val session: UserSession = UserSession(),
    val isSupabaseConfigured: Boolean = SupabaseConfig.isConfigured,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val profile: UserProfile? = null,
    val pillars: List<PillarProgress> = emptyList(),
    val pathSteps: List<LearningPathStep> = emptyList(),
    val challenges: List<DailyChallenge> = emptyList(),
    val badges: List<EarnedBadge> = emptyList(),
    val sessions: List<CoachingSession> = emptyList(),
    val linkedChildren: List<LinkedChild> = emptyList(),
    val coachStudents: List<UserProfile> = emptyList(),
    val selectedCoachStudentId: String? = null,
    val diagnostics: SupabaseDiagnostics? = null,
    val isCheckingConnection: Boolean = false,
)

private data class LocalControlsState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val selectedCoachStudentId: String? = null,
    val diagnostics: SupabaseDiagnostics? = null,
    val isCheckingConnection: Boolean = false,
)

private data class WorkspaceBundle(
    val profile: UserProfile? = null,
    val pillars: List<PillarProgress> = emptyList(),
    val pathSteps: List<LearningPathStep> = emptyList(),
    val challenges: List<DailyChallenge> = emptyList(),
    val badges: List<EarnedBadge> = emptyList(),
    val sessions: List<CoachingSession> = emptyList(),
    val linkedChildren: List<LinkedChild> = emptyList(),
    val coachStudents: List<UserProfile> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class RaedViewModel(
    private val repository: RaedRepository,
) : ViewModel() {

    private val controls = MutableStateFlow(LocalControlsState())

    private val workspaceBundleFlow = combine(
        repository.sessionFlow,
        controls,
    ) { session, ctrl ->
        val activeStudentId = when (session.role) {
            UserRole.STUDENT -> session.userId
            UserRole.PARENT -> session.selectedChildId
            UserRole.COACH -> ctrl.selectedCoachStudentId.orEmpty()
        }
        Triple(session, activeStudentId, ctrl)
    }.flatMapLatest { (session, activeStudentId, _) ->
        if (!session.isAuthenticated) {
            flowOf(WorkspaceBundle())
        } else {
            val pillarsFlow = if (activeStudentId.isNotBlank()) {
                repository.observePillars(activeStudentId)
            } else {
                flowOf(emptyList())
            }
            val pathsFlow = if (activeStudentId.isNotBlank()) {
                repository.observePathSteps(activeStudentId)
            } else {
                flowOf(emptyList())
            }
            val challengesFlow = if (activeStudentId.isNotBlank()) {
                repository.observeChallenges(activeStudentId)
            } else {
                flowOf(emptyList())
            }
            val badgesFlow = if (activeStudentId.isNotBlank()) {
                repository.observeBadges(activeStudentId)
            } else {
                flowOf(emptyList())
            }
            val childrenFlow = if (session.role == UserRole.PARENT) {
                repository.observeLinkedChildren(session.userId)
            } else {
                flowOf(emptyList())
            }
            val coachStudentsFlow = if (session.role == UserRole.COACH) {
                repository.observeStudentProfiles()
            } else {
                flowOf(emptyList())
            }

            combine(
                repository.observeProfile(session.userId),
                pillarsFlow,
                pathsFlow,
                challengesFlow,
                badgesFlow,
                repository.observeSessions(),
                childrenFlow,
                coachStudentsFlow,
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                WorkspaceBundle(
                    profile = values[0] as UserProfile?,
                    pillars = values[1] as List<PillarProgress>,
                    pathSteps = values[2] as List<LearningPathStep>,
                    challenges = values[3] as List<DailyChallenge>,
                    badges = values[4] as List<EarnedBadge>,
                    sessions = values[5] as List<CoachingSession>,
                    linkedChildren = values[6] as List<LinkedChild>,
                    coachStudents = values[7] as List<UserProfile>,
                )
            }
        }
    }

    val uiState: StateFlow<RaedUiState> = combine(
        repository.sessionFlow,
        controls,
        workspaceBundleFlow,
    ) { session, ctrl, bundle ->
        RaedUiState(
            session = session,
            isSupabaseConfigured = SupabaseConfig.isConfigured,
            isLoading = ctrl.isLoading,
            isRefreshing = ctrl.isRefreshing,
            errorMessage = ctrl.errorMessage,
            statusMessage = ctrl.statusMessage,
            profile = bundle.profile,
            pillars = bundle.pillars,
            pathSteps = bundle.pathSteps,
            challenges = bundle.challenges,
            badges = bundle.badges,
            sessions = bundle.sessions,
            linkedChildren = bundle.linkedChildren,
            coachStudents = bundle.coachStudents,
            selectedCoachStudentId = ctrl.selectedCoachStudentId,
            diagnostics = ctrl.diagnostics,
            isCheckingConnection = ctrl.isCheckingConnection,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RaedUiState(),
    )

    init {
        viewModelScope.launch {
            repository.sessionFlow.collect { session ->
                if (session.isAuthenticated && SupabaseConfig.isConfigured) {
                    refreshWorkspace()
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            controls.update { it.copy(errorMessage = "يرجى إدخال البريد الإلكتروني وكلمة المرور") }
            return
        }
        viewModelScope.launch {
            controls.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            when (val res = repository.signIn(email, password)) {
                is RaedResult.Success -> {
                    controls.update { it.copy(isLoading = false) }
                    refreshWorkspace()
                }
                is RaedResult.Error -> {
                    controls.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun signUp(fullName: String, email: String, password: String, role: UserRole) {
        if (fullName.isBlank()) {
            controls.update { it.copy(errorMessage = "يرجى إدخال الاسم الكامل") }
            return
        }
        if (email.isBlank() || password.length < 6) {
            controls.update {
                it.copy(errorMessage = "يرجى إدخال بريد إلكتروني صحيح وكلمة مرور من 6 أحرف على الأقل")
            }
            return
        }
        viewModelScope.launch {
            controls.update { it.copy(isLoading = true, errorMessage = null, statusMessage = null) }
            when (val res = repository.signUp(fullName, email, password, role)) {
                is RaedResult.Success -> {
                    controls.update { it.copy(isLoading = false) }
                    refreshWorkspace()
                }
                is RaedResult.Error -> {
                    controls.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun refreshWorkspace() {
        viewModelScope.launch {
            controls.update { it.copy(isRefreshing = true, errorMessage = null) }
            when (val res = repository.refreshWorkspace()) {
                is RaedResult.Success -> controls.update { it.copy(isRefreshing = false) }
                is RaedResult.Error -> controls.update {
                    it.copy(isRefreshing = false, errorMessage = res.message)
                }
            }
        }
    }

    fun completeChallenge(challenge: DailyChallenge) {
        val currentPoints = uiState.value.profile?.points ?: 0
        viewModelScope.launch {
            when (val res = repository.completeChallenge(challenge, currentPoints)) {
                is RaedResult.Success -> controls.update {
                    it.copy(statusMessage = if (!challenge.isCompleted) "أحسنت! تم احتساب نقاط التحدي." else null)
                }
                is RaedResult.Error -> controls.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun togglePathStep(step: LearningPathStep) {
        viewModelScope.launch {
            when (val res = repository.togglePathStep(step)) {
                is RaedResult.Success -> Unit
                is RaedResult.Error -> controls.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun selectChild(childId: String) {
        viewModelScope.launch {
            controls.update { it.copy(isRefreshing = true) }
            repository.selectChild(childId)
            controls.update { it.copy(isRefreshing = false) }
        }
    }

    fun selectCoachStudent(studentId: String) {
        controls.update { it.copy(selectedCoachStudentId = studentId) }
        viewModelScope.launch {
            repository.loadStudentDetailsForCoach(studentId)
        }
    }

    fun updateSessionNotes(sessionId: String, notes: String, markCompleted: Boolean) {
        viewModelScope.launch {
            controls.update { it.copy(isLoading = true) }
            when (val res = repository.updateSessionNotes(sessionId, notes, markCompleted)) {
                is RaedResult.Success -> controls.update {
                    it.copy(isLoading = false, statusMessage = "تم حفظ ملخص الجلسة في Supabase.")
                }
                is RaedResult.Error -> controls.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun assignChallenge(
        studentId: String,
        pillar: PillarType,
        title: String,
        description: String,
        points: Int,
    ) {
        if (title.isBlank()) {
            controls.update { it.copy(errorMessage = "يرجى كتابة عنوان التحدي") }
            return
        }
        viewModelScope.launch {
            controls.update { it.copy(isLoading = true) }
            when (val res = repository.assignChallenge(studentId, pillar, title, description, points)) {
                is RaedResult.Success -> controls.update {
                    it.copy(isLoading = false, statusMessage = "تم إسناد التحدي بنجاح.")
                }
                is RaedResult.Error -> controls.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun runConnectionDiagnostics() {
        viewModelScope.launch {
            controls.update { it.copy(isCheckingConnection = true) }
            val result = repository.checkSupabaseConnection()
            controls.update {
                it.copy(
                    isCheckingConnection = false,
                    diagnostics = result,
                )
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            controls.update { LocalControlsState() }
            repository.signOut()
        }
    }

    fun clearMessages() {
        controls.update { it.copy(errorMessage = null, statusMessage = null) }
    }

    class Factory(private val repository: RaedRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RaedViewModel(repository) as T
        }
    }
}
