package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.CoachingSession
import com.example.domain.model.PillarType
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.UserRole
import com.example.ui.components.CoachingSessionCard
import com.example.ui.components.FivePillarsOverviewSection
import com.example.ui.components.RaedEmptyStateCard
import com.example.ui.components.RaedTopWorkspaceHeader
import com.example.ui.components.arabicLabel
import com.example.ui.viewmodel.RaedUiState

private enum class CoachTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    SCHEDULE(R.string.nav_schedule, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    STUDENTS(R.string.nav_students, Icons.Filled.Groups, Icons.Outlined.Groups),
}

@Composable
fun CoachWorkspace(
    uiState: RaedUiState,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    onSelectStudent: (String) -> Unit,
    onSaveSessionNotes: (sessionId: String, notes: String, markCompleted: Boolean) -> Unit,
    onAssignChallenge: (studentId: String, pillar: PillarType, title: String, description: String, points: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentTab by remember { mutableStateOf(CoachTab.SCHEDULE) }
    var editingSession by remember { mutableStateOf<CoachingSession?>(null) }
    var challengeTargetStudent by remember { mutableStateOf<UserProfile?>(null) }

    BackHandler(enabled = currentTab != CoachTab.SCHEDULE) {
        currentTab = CoachTab.SCHEDULE
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        CoachTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes),
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag("coach_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail {
                        CoachTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.titleRes),
                                    )
                                },
                                label = { Text(stringResource(tab.titleRes)) },
                                modifier = Modifier.testTag("coach_rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item {
                            RaedTopWorkspaceHeader(
                                displayName = uiState.profile?.fullName ?: uiState.session.fullName,
                                role = UserRole.COACH,
                                isRefreshing = uiState.isRefreshing,
                                onRefresh = onRefresh,
                                onSignOut = onSignOut,
                            )
                        }

                        when (currentTab) {
                            CoachTab.SCHEDULE -> {
                                item {
                                    Text(
                                        text = stringResource(R.string.coach_today_sessions_title),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                if (uiState.sessions.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.sessions_empty_title),
                                            body = stringResource(R.string.sessions_empty_body),
                                            showIllustration = true,
                                        )
                                    }
                                } else {
                                    items(uiState.sessions, key = { it.id }) { session ->
                                        CoachingSessionCard(
                                            session = session,
                                            showStudentName = true,
                                            actionLabel = stringResource(R.string.coach_add_note_button),
                                            onActionClick = { editingSession = session },
                                        )
                                    }
                                }
                            }

                            CoachTab.STUDENTS -> {
                                item {
                                    Text(
                                        text = stringResource(R.string.coach_assigned_students_title),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                if (uiState.coachStudents.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.coach_no_students_title),
                                            body = stringResource(R.string.coach_no_students_body),
                                            showIllustration = false,
                                        )
                                    }
                                } else {
                                    items(uiState.coachStudents, key = { it.id }) { student ->
                                        val isSelected = uiState.selectedCoachStudentId == student.id
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = MaterialTheme.shapes.medium,
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            ),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = student.fullName,
                                                            style = MaterialTheme.typography.titleMedium,
                                                        )
                                                        Text(
                                                            text = "${student.points} ${stringResource(R.string.student_points_label)}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.secondary,
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        OutlinedButton(
                                                            onClick = { onSelectStudent(student.id) },
                                                            modifier = Modifier
                                                                .minimumInteractiveComponentSize()
                                                                .testTag("inspect_student_${student.id}"),
                                                        ) {
                                                            Text(text = stringResource(R.string.nav_reports))
                                                        }
                                                        Button(
                                                            onClick = { challengeTargetStudent = student },
                                                            modifier = Modifier
                                                                .minimumInteractiveComponentSize()
                                                                .testTag("assign_challenge_${student.id}"),
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.AddTask,
                                                                contentDescription = null,
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (!uiState.selectedCoachStudentId.isNullOrBlank()) {
                                        item {
                                            FivePillarsOverviewSection(pillars = uiState.pillars)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingSession?.let { session ->
        SessionNotesDialog(
            session = session,
            onDismiss = { editingSession = null },
            onConfirm = { notes, markCompleted ->
                onSaveSessionNotes(session.id, notes, markCompleted)
                editingSession = null
            },
        )
    }

    challengeTargetStudent?.let { student ->
        AssignChallengeDialog(
            studentName = student.fullName,
            onDismiss = { challengeTargetStudent = null },
            onConfirm = { pillar, title, description, points ->
                onAssignChallenge(student.id, pillar, title, description, points)
                challengeTargetStudent = null
            },
        )
    }
}

@Composable
private fun SessionNotesDialog(
    session: CoachingSession,
    onDismiss: () -> Unit,
    onConfirm: (notes: String, markCompleted: Boolean) -> Unit,
) {
    var notes by remember(session.id) { mutableStateOf(session.coachNotes.orEmpty()) }
    var markCompleted by remember(session.id) {
        mutableStateOf(session.status == SessionStatus.COMPLETED)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.coach_note_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = session.studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.coach_note_field_label)) },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("coach_notes_input"),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = markCompleted,
                        onCheckedChange = { markCompleted = it },
                        modifier = Modifier.testTag("coach_mark_completed_checkbox"),
                    )
                    Text(
                        text = stringResource(R.string.session_status_completed),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(notes, markCompleted) },
                modifier = Modifier.testTag("save_session_notes_button"),
            ) {
                Text(stringResource(R.string.save_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssignChallengeDialog(
    studentName: String,
    onDismiss: () -> Unit,
    onConfirm: (pillar: PillarType, title: String, description: String, points: Int) -> Unit,
) {
    var selectedPillar by remember { mutableStateOf(PillarType.PERSONAL) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var points by remember { mutableIntStateOf(20) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.coach_challenge_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PillarType.entries.forEach { pillar ->
                        FilterChip(
                            selected = selectedPillar == pillar,
                            onClick = { selectedPillar = pillar },
                            label = { Text(pillar.arabicLabel()) },
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.coach_challenge_title_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("assign_challenge_title_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.coach_challenge_desc_label)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.coach_challenge_points_label))
                    listOf(10, 20, 30, 50).forEach { value ->
                        FilterChip(
                            selected = points == value,
                            onClick = { points = value },
                            label = { Text("+$value") },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedPillar, title, description, points) },
                modifier = Modifier.testTag("confirm_assign_challenge_button"),
            ) {
                Text(stringResource(R.string.save_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        },
    )
}
