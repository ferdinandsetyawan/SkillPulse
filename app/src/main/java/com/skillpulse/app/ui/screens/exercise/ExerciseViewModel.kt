package com.skillpulse.app.ui.screens.exercise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.Exercise
import com.skillpulse.app.data.model.ExerciseQuestion
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuestionAnswerOutcome(
    val question: ExerciseQuestion,
    val selectedOptionIndex: Int,
    val isCorrect: Boolean
)

data class ExerciseUiState(
    val skill: Skill? = null,
    val exercise: Exercise? = null,
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isChecked: Boolean = false,
    val outcomes: List<QuestionAnswerOutcome> = emptyList(),
    val isCompleted: Boolean = false,
    val passed: Boolean = false
) {
    val currentQuestion: ExerciseQuestion?
        get() = exercise?.questions?.getOrNull(currentIndex)
    val totalQuestions: Int
        get() = exercise?.questions?.size ?: 0
    val isLastQuestion: Boolean
        get() = totalQuestions > 0 && currentIndex == totalQuestions - 1
    val correctCount: Int
        get() = outcomes.count { it.isCorrect }
    val scorePercent: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount * 100f) / totalQuestions).toInt()
}

class ExerciseViewModel(
    private val skillId: String,
    private val exerciseId: String,
    private val skillRepository: SkillRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitial())
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    private fun loadInitial(): ExerciseUiState {
        val skill = skillRepository.getSkillById(skillId)
        val exercise = skill?.exercises?.firstOrNull { it.id == exerciseId }
        return ExerciseUiState(skill = skill, exercise = exercise)
    }

    fun selectOption(index: Int) {
        if (_uiState.value.isChecked) return
        _uiState.update { it.copy(selectedOptionIndex = index) }
    }

    fun checkAnswer() {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        val selected = state.selectedOptionIndex ?: return
        if (state.isChecked) return

        val isCorrect = selected == q.correctIndex
        val outcome = QuestionAnswerOutcome(
            question = q,
            selectedOptionIndex = selected,
            isCorrect = isCorrect
        )
        _uiState.update {
            it.copy(
                isChecked = true,
                outcomes = it.outcomes + outcome
            )
        }
    }

    fun nextOrFinish() {
        val state = _uiState.value
        if (!state.isChecked) return
        if (!state.isLastQuestion) {
            _uiState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOptionIndex = null,
                    isChecked = false
                )
            }
        } else {
            viewModelScope.launch {
                val passed = skillRepository.submitExerciseResult(
                    skillId = skillId,
                    exerciseId = exerciseId,
                    correctCount = state.correctCount,
                    totalQuestions = state.totalQuestions
                )
                _uiState.update { it.copy(isCompleted = true, passed = passed) }
            }
        }
    }

    fun retryExercise() {
        _uiState.value = loadInitial()
    }

    companion object {
        fun factory(
            skillId: String,
            exerciseId: String,
            skillRepository: SkillRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ExerciseViewModel(skillId, exerciseId, skillRepository) as T
        }
    }
}
