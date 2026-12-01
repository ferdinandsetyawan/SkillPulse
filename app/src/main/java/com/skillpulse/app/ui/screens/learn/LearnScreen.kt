package com.skillpulse.app.ui.screens.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.ExpandableDescriptionSection
import com.skillpulse.app.ui.components.SkillBadgeIcon
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseSearchBar
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.screens.home.MetricStatCard
import com.skillpulse.app.ui.theme.LightLockedSurface
import com.skillpulse.app.ui.theme.LightLockedText

@Composable
fun LearnScreen(
    viewModel: LearnViewModel,
    onOpenLesson: (skillId: String, lessonId: String) -> Unit,
    onOpenExercise: (skillId: String, exerciseId: String) -> Unit,
    onBrowseAllSkills: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showRemoveDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = SkillPulseTokens.PageInset,
            vertical = SkillPulseTokens.PageInset
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Learning Hub",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))
                SkillPulseSearchBar(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchQueryChange,
                    placeholder = "Search skill"
                )
            }
        }

        val selectedSkill = state.selectedSkill
        val progress = state.selectedProgress

        if (selectedSkill == null || progress == null) {
            item {
                EmptyStateView(
                    title = if (state.searchQuery.isBlank()) "No active skills yet" else "No matching enrolled skill",
                    description = if (state.searchQuery.isBlank()) {
                        "Pick a skill from the Search catalog to start lessons and scenario exercises."
                    } else {
                        "No enrolled skill matches \"${state.searchQuery}\"."
                    },
                    actionLabel = "Browse All Skills",
                    onActionClick = onBrowseAllSkills
                )
            }
        } else {
            item {
                Column {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.enrolledSkills, key = { it.id }) { skill ->
                            val isSelected = skill.id == selectedSkill.id
                            Column(
                                modifier = Modifier
                                    .clickable { viewModel.selectSkill(skill.id) }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = skill.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .height(2.5.dp)
                                        .width(if (isSelected) 48.dp else 0.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkillBadgeIcon(badgeText = selectedSkill.badgeCode, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = selectedSkill.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { showRemoveDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.heightIn(min = SkillPulseTokens.MinTouchTarget)
                        ) {
                            Text("Remove Skill", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    ExpandableDescriptionSection(description = selectedSkill.description)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(SkillPulseTokens.GridGap)
                ) {
                    MetricStatCard(
                        count = progress.completedCount(selectedSkill),
                        label = "Completed Lesson & Exercise",
                        modifier = Modifier.weight(1f)
                    )
                    MetricStatCard(
                        count = progress.overallPercent(selectedSkill),
                        valueSuffix = "%",
                        label = "Overall Completion",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(selectedSkill.lessons, key = { it.id }) { lesson ->
                val isCompleted = lesson.id in progress.completedLessonIds
                LearningModuleCard(
                    title = lesson.title,
                    subtitle = "${lesson.topic} · ${lesson.durationMinutes} min",
                    isCompleted = isCompleted,
                    isLocked = false,
                    progressPercent = if (isCompleted) 100 else 0,
                    onClick = { onOpenLesson(selectedSkill.id, lesson.id) }
                )
            }

            items(selectedSkill.exercises, key = { it.id }) { exercise ->
                val unlocked = progress.isExerciseUnlocked(exercise)
                val passed = exercise.id in progress.passedExerciseIds
                val bestScore = progress.exerciseBestScores[exercise.id]
                LearningModuleCard(
                    title = exercise.title,
                    subtitle = if (unlocked) {
                        "${exercise.questions.size} real-world scenarios · ${exercise.durationMinutes} min"
                    } else {
                        "Complete all lessons above to open this exercise"
                    },
                    isCompleted = passed,
                    isLocked = !unlocked,
                    progressPercent = if (passed) 100 else (bestScore ?: 0),
                    onClick = {
                        if (unlocked) onOpenExercise(selectedSkill.id, exercise.id)
                    }
                )
            }
        }
    }

    if (showRemoveDialog && state.selectedSkill != null) {
        val target = state.selectedSkill!!
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text("Remove ${target.title}?") },
            text = {
                Text("This removes ${target.title} from your active Learning Hub. You can re-add it later from Search.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeSkill(target.id)
                    showRemoveDialog = false
                }) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun LearningModuleCard(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isLocked: Boolean,
    progressPercent: Int,
    onClick: () -> Unit
) {
    val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    if (isLocked) {
        val lockedBg = if (isLightSurface) LightLockedSurface else MaterialTheme.colorScheme.surfaceVariant
        val lockedFg = if (isLightSurface) LightLockedText else MaterialTheme.colorScheme.onSurfaceVariant
        Card(
            shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
            colors = CardDefaults.cardColors(containerColor = lockedBg),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 69.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = lockedFg
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Normal,
                        color = lockedFg.copy(alpha = 0.85f)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = lockedFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Locked",
                        style = MaterialTheme.typography.labelSmall,
                        color = lockedFg
                    )
                }
            }
        }
    } else {
        SkillPulseElevatedCard(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 69.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$progressPercent%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
