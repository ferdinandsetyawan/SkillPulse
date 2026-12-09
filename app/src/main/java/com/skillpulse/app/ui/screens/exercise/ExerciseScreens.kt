package com.skillpulse.app.ui.screens.exercise

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.ui.components.EmptyStateView
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseOutlinedButton
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.theme.ErrorRedBg
import com.skillpulse.app.ui.theme.ErrorRedBorder
import com.skillpulse.app.ui.theme.ErrorRedText
import com.skillpulse.app.ui.theme.SuccessGreenBg
import com.skillpulse.app.ui.theme.SuccessGreenBorder
import com.skillpulse.app.ui.theme.SuccessGreenText

@Composable
fun ExerciseScreen(
    viewModel: ExerciseViewModel,
    onExitToLearn: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.isCompleted) {
        ExerciseResultContent(
            state = state,
            onBackToLearn = onExitToLearn,
            onRetry = viewModel::retryExercise
        )
        return
    }

    val exercise = state.exercise
    val question = state.currentQuestion
    if (exercise == null || question == null) {
        Column(modifier = Modifier.fillMaxSize().padding(SkillPulseTokens.PageInset)) {
            EmptyStateView(
                title = "Exercise unavailable",
                description = "Could not load scenario questions for this skill.",
                actionLabel = "Back to Learning Hub",
                onActionClick = onExitToLearn
            )
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExitToLearn) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Learning Hub")
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = exercise.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.currentIndex + 1}/${state.totalQuestions}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onExitToLearn) {
                    Icon(Icons.Filled.Close, contentDescription = "Close exercise")
                }
            }
            LinearProgressIndicator(
                progress = { (state.currentIndex + 1).toFloat() / state.totalQuestions.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.PageInset, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(SkillPulseTokens.GridGap)
        ) {
            SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "REAL SCENARIO · ${question.title.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = question.scenario,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Choose the best decision:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    question.options.forEachIndexed { idx, optionText ->
                        val isSelected = state.selectedOptionIndex == idx
                        val isCorrectOption = idx == question.correctIndex
                        val rowBg = when {
                            state.isChecked && isCorrectOption -> SuccessGreenBg
                            state.isChecked && isSelected && !isCorrectOption -> ErrorRedBg
                            isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f)
                        }
                        val rowBorder = when {
                            state.isChecked && isCorrectOption -> SuccessGreenBorder
                            state.isChecked && isSelected && !isCorrectOption -> ErrorRedBorder
                            else -> Color.Transparent
                        }
                        val rowTextColor = when {
                            state.isChecked && isCorrectOption -> SuccessGreenText
                            state.isChecked && isSelected && !isCorrectOption -> ErrorRedText
                            else -> MaterialTheme.colorScheme.onPrimary
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(SkillPulseTokens.FieldRadius))
                                .background(rowBg)
                                .border(1.5.dp, rowBorder, RoundedCornerShape(SkillPulseTokens.FieldRadius))
                                .clickable(enabled = !state.isChecked) { viewModel.selectOption(idx) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { if (!state.isChecked) viewModel.selectOption(idx) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = rowTextColor,
                                    unselectedColor = rowTextColor.copy(alpha = 0.78f)
                                )
                            )
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || (state.isChecked && isCorrectOption)) FontWeight.SemiBold else FontWeight.Normal,
                                color = rowTextColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (state.isChecked) {
                val answeredCorrectly = state.selectedOptionIndex == question.correctIndex
                Card(
                    shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                    colors = CardDefaults.cardColors(
                        containerColor = if (answeredCorrectly) SuccessGreenBg else ErrorRedBg
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (answeredCorrectly) SuccessGreenBorder else ErrorRedBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (answeredCorrectly) Icons.Filled.CheckCircle else Icons.Filled.Close,
                            contentDescription = if (answeredCorrectly) "Correct" else "Incorrect",
                            tint = if (answeredCorrectly) SuccessGreenText else ErrorRedText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (answeredCorrectly) "Correct" else "Review Explanation",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (answeredCorrectly) SuccessGreenText else ErrorRedText
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = question.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (answeredCorrectly) SuccessGreenText else ErrorRedText
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!state.isChecked) {
                SkillPulsePrimaryButton(
                    text = "Check Answer",
                    onClick = viewModel::checkAnswer,
                    enabled = state.selectedOptionIndex != null,
                    modifier = Modifier.fillMaxWidth(0.65f)
                )
            } else {
                SkillPulsePrimaryButton(
                    text = if (state.isLastQuestion) "See Exercise Result" else "Next Question",
                    onClick = viewModel::nextOrFinish,
                    modifier = Modifier.fillMaxWidth(0.65f)
                )
            }
        }
    }
}

@Composable
private fun ExerciseResultContent(
    state: ExerciseUiState,
    onBackToLearn: () -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val skillTitle = state.skill?.title ?: "Skill"
    val exerciseTitle = state.exercise?.title ?: "Exercise"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = SkillPulseTokens.PageInset, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Exercise Result",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = onBackToLearn) {
                Icon(Icons.Filled.Close, contentDescription = "Close result")
            }
        }

        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(6.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${state.scorePercent}%",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = "${state.correctCount} / ${state.totalQuestions} Correct",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Surface(
            color = if (state.passed) SuccessGreenBg else ErrorRedBg,
            shape = RoundedCornerShape(999.dp)
        ) {
            Text(
                text = if (state.passed) "Exercise Passed · Progress Updated" else "Score below 60% · Try Again",
                style = MaterialTheme.typography.labelLarge,
                color = if (state.passed) SuccessGreenText else ErrorRedText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "Question Summary",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(8.dp))

        SkillPulseElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.outcomes.forEachIndexed { idx, outcome ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = if (outcome.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                            contentDescription = if (outcome.isCorrect) "Correct" else "Incorrect",
                            tint = if (outcome.isCorrect) SuccessGreenBorder else ErrorRedBorder,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Q${idx + 1} · ${outcome.question.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!outcome.isCorrect) {
                                Text(
                                    text = outcome.question.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        SkillPulsePrimaryButton(
            text = "Back to Learning Hub",
            onClick = onBackToLearn,
            modifier = Modifier.fillMaxWidth(0.75f)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(0.75f),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkillPulseOutlinedButton(
                text = "Retry",
                onClick = onRetry,
                modifier = Modifier.weight(1f)
            )
            SkillPulseOutlinedButton(
                text = "Share Result",
                onClick = {
                    runCatching {
                        val shareText = "I scored ${state.scorePercent}% on $exerciseTitle ($skillTitle) in SkillPulse."
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share exercise result"))
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
