package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.RaedDatabase
import com.example.data.local.SessionDataStore
import com.example.data.remote.SupabaseClientFactory
import com.example.data.repository.RaedRepository
import com.example.domain.model.UserRole
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CoachWorkspace
import com.example.ui.screens.ParentWorkspace
import com.example.ui.screens.StudentWorkspace
import com.example.ui.theme.RaedTheme
import com.example.ui.viewmodel.RaedViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        val sessionStore = SessionDataStore(applicationContext)
        val db = RaedDatabase.getInstance(applicationContext)
        val clientFactory = SupabaseClientFactory(sessionStore)
        RaedRepository(
            clientFactory = clientFactory,
            sessionDataStore = sessionStore,
            dao = db.raedDao(),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RaedTheme {
                val viewModel: RaedViewModel = viewModel(
                    factory = RaedViewModel.Factory(repository)
                )
                RaedAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun RaedAppRoot(viewModel: RaedViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage, uiState.statusMessage) {
        val message = uiState.errorMessage ?: uiState.statusMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (!uiState.session.isAuthenticated) {
                AuthScreen(
                    isSupabaseConfigured = uiState.isSupabaseConfigured,
                    isLoading = uiState.isLoading,
                    diagnostics = uiState.diagnostics,
                    isCheckingConnection = uiState.isCheckingConnection,
                    onCheckConnection = viewModel::runConnectionDiagnostics,
                    onSignIn = viewModel::signIn,
                    onSignUp = viewModel::signUp,
                )
            } else {
                when (uiState.session.role) {
                    UserRole.STUDENT -> StudentWorkspace(
                        uiState = uiState,
                        onRefresh = viewModel::refreshWorkspace,
                        onSignOut = viewModel::signOut,
                        onToggleChallenge = viewModel::completeChallenge,
                        onTogglePathStep = viewModel::togglePathStep,
                    )
                    UserRole.PARENT -> ParentWorkspace(
                        uiState = uiState,
                        onRefresh = viewModel::refreshWorkspace,
                        onSignOut = viewModel::signOut,
                        onSelectChild = viewModel::selectChild,
                    )
                    UserRole.COACH -> CoachWorkspace(
                        uiState = uiState,
                        onRefresh = viewModel::refreshWorkspace,
                        onSignOut = viewModel::signOut,
                        onSelectStudent = viewModel::selectCoachStudent,
                        onSaveSessionNotes = viewModel::updateSessionNotes,
                        onAssignChallenge = viewModel::assignChallenge,
                    )
                }
            }
        }
    }
}
