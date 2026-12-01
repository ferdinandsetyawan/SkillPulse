package com.skillpulse.app.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.data.model.StudyItemType
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.SkillBadgeIcon
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseTimelineItem
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.components.SkillPulseWordmark
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSeeAllStudyPlan: () -> Unit,
    onOpenLesson: (skillId: String, lessonId: String) -> Unit,
    onOpenExercise: (skillId: String, exerciseId: String) -> Unit,
    onBrowseSkills: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = SkillPulseTokens.PageInset,
            vertical = SkillPulseTokens.PageInset
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                SkillPulseWordmark(fontSizeSp = 26)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Welcome back, ${state.userName}!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SkillPulseTokens.GridGap)
            ) {
                MetricStatCard(
                    count = state.skillsLearningCount,
                    label = "Skills Learning",
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    count = state.skillsLearnedCount,
                    label = "Skills Learned",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Today's Study Plan",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onSeeAllStudyPlan)
                                .heightIn(min = 36.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "See all study plan",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Text(
                        text = state.todayDate.format(dateFormatter),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                    Spacer(Modifier.height(10.dp))

                    if (state.todaySessions.isEmpty()) {
                        Text(
                            text = "No sessions scheduled for today.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onSeeAllStudyPlan) {
                            Text("Schedule a study session")
                        }
                    } else {
                        state.todaySessions.forEachIndexed { index, session ->
                            SkillPulseTimelineItem(
                                timeText = session.time.format(timeFormatter),
                                skillTitle = session.skillTitle,
                                itemTitle = session.itemTitle,
                                durationMinutes = session.durationMinutes,
                                isActive = index == 0,
                                isLast = index == state.todaySessions.lastIndex,
                                onClick = {
                                    if (session.itemType == StudyItemType.Lesson) {
                                        onOpenLesson(session.skillId, session.itemId)
                                    } else {
                                        onOpenExercise(session.skillId, session.itemId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Exercises",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (state.recentActivities.isEmpty()) {
            item {
                EmptyStateView(
                    title = "No completed exercises yet",
                    description = "Enroll in a skill and finish your first lesson or scenario exercise.",
                    actionLabel = "Browse All Skills",
                    onActionClick = onBrowseSkills
                )
            }
        } else {
            items(state.recentActivities, key = { it.id }) { activity ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (activity.itemType == StudyItemType.Lesson) {
                                onOpenLesson(activity.skillId, activity.itemId)
                            } else {
                                onOpenExercise(activity.skillId, activity.itemId)
                            }
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkillBadgeIcon(
                        badgeText = if (activity.itemType == StudyItemType.Exercise) "EX" else "LS",
                        size = 44.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activity.skillTitle} - ${activity.itemTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = activity.completedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open ${activity.itemTitle}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MetricStatCard(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
    valueSuffix: String = ""
) {
    Card(
        shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = modifier.heightIn(min = 91.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "$count$valueSuffix",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.95f)
            )
        }
    }
}
