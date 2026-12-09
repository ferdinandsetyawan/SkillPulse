package com.skillpulse.app.ui.screens.introquiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.fake.IntroQuizScorer
import com.skillpulse.app.data.model.IntroQuizOption
import com.skillpulse.app.data.model.IntroQuizQuestion
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IntroQuizUiState(
    val questions: List<IntroQuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, IntroQuizOption> = emptyMap(),
    val recommendedSkills: List<Skill> = emptyList()
) {
    val currentQuestion: IntroQuizQuestion?
        get() = questions.getOrNull(currentIndex)
    val isLastQuestion: Boolean
        get() = questions.isNotEmpty() && currentIndex == questions.lastIndex
}

class IntroQuizViewModel(
    private val authRepository: AuthRepository,
    private val skillRepository: SkillRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        IntroQuizUiState(
            questions = skillRepository.getIntroQuizQuestions()
        )
    )
    val uiState: StateFlow<IntroQuizUiState> = _uiState.asStateFlow()

    fun selectOption(questionId: String, option: IntroQuizOption) {
        _uiState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionId to option))
        }
    }

    fun previousQuestion() {
        _uiState.update { state ->
            if (state.currentIndex > 0) state.copy(currentIndex = state.currentIndex - 1) else state
        }
    }

    fun nextOrFinish(onFinished: () -> Unit) {
        val state = _uiState.value
        if (!state.isLastQuestion) {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1) }
        } else {
            val picks = IntroQuizScorer.recommendSkills(
                selectedOptions = state.selectedAnswers,
                allSkills = skillRepository.skills.value
            )
            _uiState.update { it.copy(recommendedSkills = picks) }
            viewModelScope.launch {
                authRepository.completeOnboarding(picks.map { it.id })
                onFinished()
            }
        }
    }

    fun skipOnboarding(onSkipped: () -> Unit) {
        viewModelScope.launch {
            authRepository.completeOnboarding(emptyList())
            onSkipped()
        }
    }

    fun reset() {
        _uiState.value = IntroQuizUiState(
            questions = skillRepository.getIntroQuizQuestions()
        )
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            skillRepository: SkillRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                IntroQuizViewModel(authRepository, skillRepository) as T
        }
    }
}
