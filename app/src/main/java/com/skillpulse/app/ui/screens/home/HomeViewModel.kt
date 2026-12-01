package com.skillpulse.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.RecentActivity
import com.skillpulse.app.data.model.StudySession
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.SkillRepository
import com.skillpulse.app.data.repository.StudyPlanRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class HomeUiState(
    val userName: String = "Learner",
    val skillsLearningCount: Int = 0,
    val skillsLearnedCount: Int = 0,
    val todayDate: LocalDate = LocalDate.now(),
    val todaySessions: List<StudySession> = emptyList(),
    val recentActivities: List<RecentActivity> = emptyList()
)

class HomeViewModel(
    authRepository: AuthRepository,
    skillRepository: SkillRepository,
    studyPlanRepository: StudyPlanRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        authRepository.currentUser,
        skillRepository.skills,
        skillRepository.enrolledProgress,
        studyPlanRepository.sessions,
        skillRepository.recentActivities
    ) { user, skills, enrolledMap, sessions, recent ->
        val today = LocalDate.now()
        var learningCount = 0
        var learnedCount = 0
        enrolledMap.forEach { (skillId, progress) ->
            val skill = skills.firstOrNull { it.id == skillId } ?: return@forEach
            if (progress.isSkillLearned(skill)) {
                learnedCount++
            } else {
                learningCount++
            }
        }

        HomeUiState(
            userName = user?.name ?: "Learner",
            skillsLearningCount = learningCount,
            skillsLearnedCount = learnedCount,
            todayDate = today,
            todaySessions = sessions.filter { it.date == today },
            recentActivities = recent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    companion object {
        fun factory(
            authRepository: AuthRepository,
            skillRepository: SkillRepository,
            studyPlanRepository: StudyPlanRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(authRepository, skillRepository, studyPlanRepository) as T
        }
    }
}
