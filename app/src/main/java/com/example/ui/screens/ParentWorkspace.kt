package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EscalatorWarning
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EscalatorWarning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.UserRole
import com.example.ui.components.CoachingSessionCard
import com.example.ui.components.FivePillarsOverviewSection
import com.example.ui.components.RaedEmptyStateCard
import com.example.ui.components.RaedTopWorkspaceHeader
import com.example.ui.viewmodel.RaedUiState

private enum class ParentTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    CHILDREN(R.string.nav_children, Icons.Filled.EscalatorWarning, Icons.Outlined.EscalatorWarning),
    REPORTS(R.string.nav_reports, Icons.Filled.Assessment, Icons.Outlined.Assessment),
    SESSIONS(R.string.nav_sessions, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
}

@Composable
fun ParentWorkspace(
    uiState: RaedUiState,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    onSelectChild: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentTab by remember { mutableStateOf(ParentTab.CHILDREN) }
    val selectedChild = uiState.linkedChildren.firstOrNull {
        it.childId == uiState.session.selectedChildId
    } ?: uiState.linkedChildren.firstOrNull()

    BackHandler(enabled = currentTab != ParentTab.CHILDREN) {
        currentTab = ParentTab.CHILDREN
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        ParentTab.entries.forEach { tab ->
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
                                modifier = Modifier.testTag("parent_tab_${tab.name.lowercase()}"),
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
                        ParentTab.entries.forEach { tab ->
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
                                modifier = Modifier.testTag("parent_rail_${tab.name.lowercase()}"),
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
                                role = UserRole.PARENT,
                                isRefreshing = uiState.isRefreshing,
                                onRefresh = onRefresh,
                                onSignOut = onSignOut,
                            )
                        }

                        if (uiState.linkedChildren.isNotEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = stringResource(R.string.parent_select_child),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(uiState.linkedChildren, key = { it.childId }) { child ->
                                            FilterChip(
                                                selected = child.childId == selectedChild?.childId,
                                                onClick = { onSelectChild(child.childId) },
                                                label = { Text(child.fullName) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("select_child_${child.childId}"),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        when {
                            uiState.linkedChildren.isEmpty() -> {
                                item {
                                    RaedEmptyStateCard(
                                        title = stringResource(R.string.parent_no_children_title),
                                        body = stringResource(R.string.parent_no_children_body),
                                        showIllustration = true,
                                    )
                                }
                            }

                            currentTab == ParentTab.CHILDREN -> {
                                item {
                                    val completedChallenges = uiState.challenges.count { it.isCompleted }
                                    val totalChallenges = uiState.challenges.size
                                    val commitmentPercent = if (totalChallenges > 0) {
                                        (completedChallenges * 100) / totalChallenges
                                    } else 0

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.large,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = selectedChild?.fullName.orEmpty(),
                                                style = MaterialTheme.typography.titleLarge,
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "${stringResource(R.string.parent_weekly_commitment)}: $commitmentPercent%",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = "${selectedChild?.points ?: 0} ${stringResource(R.string.student_points_label)}",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "التحديات المكتملة: $completedChallenges من $totalChallenges",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                item {
                                    FivePillarsOverviewSection(pillars = uiState.pillars)
                                }
                            }

                            currentTab == ParentTab.REPORTS -> {
                                item {
                                    FivePillarsOverviewSection(pillars = uiState.pillars)
                                }
                                item {
                                    Text(
                                        text = stringResource(R.string.parent_coach_notes_title),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                val notedSessions = uiState.sessions.filter { !it.coachNotes.isNullOrBlank() }
                                if (notedSessions.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.sessions_empty_title),
                                            body = stringResource(R.string.sessions_empty_body),
                                            showIllustration = false,
                                        )
                                    }
                                } else {
                                    items(notedSessions, key = { it.id }) { session ->
                                        CoachingSessionCard(session = session, showStudentName = false)
                                    }
                                }
                            }

                            currentTab == ParentTab.SESSIONS -> {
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
                                        CoachingSessionCard(session = session, showStudentName = false)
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
