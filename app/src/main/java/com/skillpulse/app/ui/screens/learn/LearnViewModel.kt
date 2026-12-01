package com.skillpulse.app.ui.screens.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LearnUiState(
    val searchQuery: String = "",
    val enrolledSkills: List<Skill> = emptyList(),
    val selectedSkill: Skill? = null,
    val selectedProgress: EnrolledSkillProgress? = null
)

class LearnViewModel(
    private val skillRepository: SkillRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedSkillId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LearnUiState> = combine(
        searchQuery,
        selectedSkillId,
        skillRepository.skills,
        skillRepository.enrolledProgress
    ) { query, selectedId, skills, enrolledMap ->
        val allEnrolled = skills.filter { enrolledMap.containsKey(it.id) }
        val filtered = if (query.isBlank()) {
            allEnrolled
        } else {
            allEnrolled.filter { it.title.contains(query.trim(), ignoreCase = true) }
        }
        val active = filtered.firstOrNull { it.id == selectedId } ?: filtered.firstOrNull()
        val progress = active?.let { enrolledMap[it.id] }

        LearnUiState(
            searchQuery = query,
            enrolledSkills = filtered,
            selectedSkill = active,
            selectedProgress = progress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearnUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun selectSkill(skillId: String) {
        selectedSkillId.value = skillId
    }

    fun removeSkill(skillId: String) {
        viewModelScope.launch {
            skillRepository.removeSkill(skillId)
            if (selectedSkillId.value == skillId) {
                selectedSkillId.value = null
            }
        }
    }

    companion object {
        fun factory(skillRepository: SkillRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LearnViewModel(skillRepository) as T
            }
    }
}
