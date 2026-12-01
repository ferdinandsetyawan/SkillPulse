package com.skillpulse.app.ui.screens.introquiz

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.skillpulse.app.ui.components.CornerWaveBackground
import com.skillpulse.app.ui.components.SkillBadgeIcon
import com.skillpulse.app.ui.components.SkillPulseElevatedCard
import com.skillpulse.app.ui.components.SkillPulseOutlinedButton
import com.skillpulse.app.ui.components.SkillPulsePrimaryButton
import com.skillpulse.app.ui.components.SkillPulseTokens
import com.skillpulse.app.ui.components.SkillPulseTopBar

@Composable
fun IntroQuizWelcomeScreen(
    viewModel: IntroQuizViewModel,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onSkipToHome: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = false, showBottomRight = true)

        Column(modifier = Modifier.fillMaxSize()) {
            SkillPulseTopBar(
                title = "Getting Started",
                onBackClick = onBack,
                showDivider = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SkillPulseTokens.PageInset, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Let's Find Your Skills!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))

                Card(
                    shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Text(
                            text = "Tell us a little about yourself and we will recommend skills that match your interests.",
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "This takes about 2 minutes.",
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Your answers help personalize your skill recommendations.",
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))
                SkillPulsePrimaryButton(
                    text = "Start Skill Quiz",
                    onClick = onStartQuiz,
                    modifier = Modifier.fillMaxWidth(0.62f)
                )
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { viewModel.skipOnboarding(onSkipToHome) }) {
                    Text(
                        text = "Skip For Now",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

@Composable
fun IntroQuizQuestionScreen(
    viewModel: IntroQuizViewModel,
    onBack: () -> Unit,
    onQuizCompleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val question = state.currentQuestion ?: return
    val selectedOption = state.selectedAnswers[question.id]

    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = false, showBottomRight = true)

        Column(modifier = Modifier.fillMaxSize()) {
            SkillPulseTopBar(
                title = "Getting Started",
                onBackClick = {
                    if (state.currentIndex == 0) onBack() else viewModel.previousQuestion()
                },
                showDivider = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SkillPulseTokens.PageInset, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Let's Get To Know You",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(SkillPulseTokens.CardRadius),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "${question.number}/${state.questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = question.prompt,
                            fontSize = 21.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(18.dp))

                        question.options.forEach { option ->
                            val isSelected = selectedOption?.id == option.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectOption(question.id, option) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.selectOption(question.id, option) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = MaterialTheme.colorScheme.onPrimary,
                                        unselectedColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                    )
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = option.text,
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.currentIndex > 0) {
                        SkillPulseOutlinedButton(
                            text = "Previous",
                            onClick = { viewModel.previousQuestion() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SkillPulsePrimaryButton(
                        text = if (state.isLastQuestion) "See My Picks" else "Next Question",
                        onClick = { viewModel.nextOrFinish(onQuizCompleted) },
                        enabled = selectedOption != null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun IntroQuizResultScreen(
    viewModel: IntroQuizViewModel,
    onOpenSkillOverview: (String) -> Unit,
    onBrowseAllSkills: () -> Unit,
    onGoHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        CornerWaveBackground(showTopLeft = false, showBottomRight = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = SkillPulseTokens.PageInset, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your Skill Picks",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Based on your answers, here are three skills matched to your goals.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))

            Text(
                text = "Recommended For You",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(Modifier.height(12.dp))

            state.recommendedSkills.forEach { skill ->
                SkillPulseElevatedCard(
                    onClick = { onOpenSkillOverview(skill.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkillBadgeIcon(badgeText = skill.badgeCode, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = skill.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = skill.category.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "View More",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open ${skill.title}",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SkillPulsePrimaryButton(
                text = "Browse All Skills",
                onClick = onBrowseAllSkills,
                modifier = Modifier.fillMaxWidth(0.68f)
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onGoHome) {
                Text(
                    text = "Skip For Now",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}
