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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.domain.model.DailyChallenge
import com.example.domain.model.EarnedBadge
import com.example.domain.model.LearningPathStep
import com.example.domain.model.SessionStatus
import com.example.domain.model.UserRole
import com.example.ui.components.CoachingSessionCard
import com.example.ui.components.FivePillarsOverviewSection
import com.example.ui.components.RaedEmptyStateCard
import com.example.ui.components.RaedTopWorkspaceHeader
import com.example.ui.components.arabicLabel
import com.example.ui.components.semanticColor
import com.example.ui.theme.LocalRaedSemanticColors
import com.example.ui.viewmodel.RaedUiState

private enum class StudentTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    PATHS(R.string.nav_paths, Icons.Filled.Explore, Icons.Outlined.Explore),
    SESSIONS(R.string.nav_sessions, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    ACHIEVEMENTS(R.string.nav_achievements, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
}

@Composable
fun StudentWorkspace(
    uiState: RaedUiState,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
    onToggleChallenge: (DailyChallenge) -> Unit,
    onTogglePathStep: (LearningPathStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentTab by remember { mutableStateOf(StudentTab.HOME) }

    BackHandler(enabled = currentTab != StudentTab.HOME) {
        currentTab = StudentTab.HOME
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        StudentTab.entries.forEach { tab ->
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
                                modifier = Modifier.testTag("student_tab_${tab.name.lowercase()}"),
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
                        StudentTab.entries.forEach { tab ->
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
                                modifier = Modifier.testTag("student_rail_${tab.name.lowercase()}"),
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
                                role = UserRole.STUDENT,
                                isRefreshing = uiState.isRefreshing,
                                onRefresh = onRefresh,
                                onSignOut = onSignOut,
                            )
                        }

                        when (currentTab) {
                            StudentTab.HOME -> {
                                item {
                                    StudentStatsBanner(
                                        points = uiState.profile?.points ?: 0,
                                        streakDays = uiState.profile?.streakDays ?: 0,
                                    )
                                }

                                val nextSession = uiState.sessions.firstOrNull {
                                    it.status == SessionStatus.SCHEDULED
                                }
                                if (nextSession != null) {
                                    item {
                                        Text(
                                            text = stringResource(R.string.student_next_session_title),
                                            style = MaterialTheme.typography.titleLarge,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        CoachingSessionCard(
                                            session = nextSession,
                                            showStudentName = false,
                                        )
                                    }
                                }

                                item {
                                    Text(
                                        text = stringResource(R.string.student_daily_challenges_title),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }

                                if (uiState.challenges.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.student_challenges_empty_title),
                                            body = stringResource(R.string.student_challenges_empty_body),
                                            showIllustration = false,
                                        )
                                    }
                                } else {
                                    items(uiState.challenges, key = { it.id }) { challenge ->
                                        DailyChallengeCard(
                                            challenge = challenge,
                                            onToggle = { onToggleChallenge(challenge) },
                                        )
                                    }
                                }
                            }

                            StudentTab.PATHS -> {
                                item {
                                    FivePillarsOverviewSection(pillars = uiState.pillars)
                                }
                                item {
                                    Text(
                                        text = stringResource(R.string.nav_paths),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                if (uiState.pathSteps.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.student_paths_empty_title),
                                            body = stringResource(R.string.student_paths_empty_body),
                                            showIllustration = false,
                                        )
                                    }
                                } else {
                                    items(uiState.pathSteps, key = { it.id }) { step ->
                                        LearningPathStepCard(
                                            step = step,
                                            onToggle = { onTogglePathStep(step) },
                                        )
                                    }
                                }
                            }

                            StudentTab.SESSIONS -> {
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
                                            showStudentName = false,
                                        )
                                    }
                                }
                            }

                            StudentTab.ACHIEVEMENTS -> {
                                item {
                                    StudentStatsBanner(
                                        points = uiState.profile?.points ?: 0,
                                        streakDays = uiState.profile?.streakDays ?: 0,
                                    )
                                }
                                item {
                                    Text(
                                        text = stringResource(R.string.student_badges_title),
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                }
                                if (uiState.badges.isEmpty()) {
                                    item {
                                        RaedEmptyStateCard(
                                            title = stringResource(R.string.student_badges_title),
                                            body = stringResource(R.string.student_badges_empty),
                                            showIllustration = false,
                                        )
                                    }
                                } else {
                                    items(uiState.badges, key = { it.id }) { badge ->
                                        BadgeCard(badge = badge)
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

@Composable
private fun StudentStatsBanner(
    points: Int,
    streakDays: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = "$points",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.student_points_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = "$streakDays",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = stringResource(R.string.student_streak_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyChallengeCard(
    challenge: DailyChallenge,
    onToggle: () -> Unit,
) {
    val pillarColor = challenge.pillar.semanticColor()
    val semantic = LocalRaedSemanticColors.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (challenge.isCompleted) semantic.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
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
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = pillarColor.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = challenge.pillar.arabicLabel(),
                        style = MaterialTheme.typography.labelMedium,
                        color = pillarColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "+${challenge.points} ${stringResource(R.string.student_points_label)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            Text(
                text = challenge.title,
                style = MaterialTheme.typography.titleMedium,
            )

            if (challenge.description.isNotBlank()) {
                Text(
                    text = challenge.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(
                onClick = onToggle,
                colors = if (challenge.isCompleted) {
                    ButtonDefaults.buttonColors(
                        containerColor = semantic.success.copy(alpha = 0.15f),
                        contentColor = semantic.success,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("challenge_complete_${challenge.id}"),
            ) {
                Icon(
                    imageVector = if (challenge.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (challenge.isCompleted) {
                        stringResource(R.string.student_completed_badge)
                    } else {
                        stringResource(R.string.student_mark_complete)
                    }
                )
            }
        }
    }
}

@Composable
private fun LearningPathStepCard(
    step: LearningPathStep,
    onToggle: () -> Unit,
) {
    val pillarColor = step.pillar.semanticColor()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("path_step_toggle_${step.id}"),
            ) {
                Icon(
                    imageVector = if (step.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = step.title,
                    tint = if (step.isCompleted) LocalRaedSemanticColors.current.success else pillarColor,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.pillar.arabicLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = pillarColor,
                )
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                )
                if (step.description.isNotBlank()) {
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(badge: EarnedBadge) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = badge.title,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = badge.title, style = MaterialTheme.typography.titleMedium)
                if (badge.description.isNotBlank()) {
                    Text(
                        text = badge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (badge.earnedAt.isNotBlank()) {
                    Text(
                        text = badge.earnedAt,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
