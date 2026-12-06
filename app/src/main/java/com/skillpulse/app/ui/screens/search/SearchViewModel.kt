package com.skillpulse.app.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.model.SkillCategory
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SearchMode {
    Skills,
    Glossary
}

data class SearchUiState(
    val mode: SearchMode = SearchMode.Skills,
    val skillQuery: String = "",
    val selectedCategory: SkillCategory? = null,
    val trendingSkills: List<Skill> = emptyList(),
    val filteredSkills: List<Skill> = emptyList(),
    val glossaryQuery: String = "",
    val recentTerms: List<String> = emptyList(),
    val glossaryResult: GlossaryTerm? = null,
    val isGlossaryLoading: Boolean = false,
    val glossaryError: String? = null,
    val hasSearchedGlossary: Boolean = false,
    val infoMessage: String? = null
)

private data class SearchLocalState(
    val mode: SearchMode = SearchMode.Skills,
    val skillQuery: String = "",
    val selectedCategory: SkillCategory? = null,
    val glossaryQuery: String = "",
    val glossaryResult: GlossaryTerm? = null,
    val isGlossaryLoading: Boolean = false,
    val glossaryError: String? = null,
    val hasSearchedGlossary: Boolean = false,
    val infoMessage: String? = null
)

class SearchViewModel(
    private val skillRepository: SkillRepository,
    private val glossaryRepository: GlossaryRepository,
    private val communityRepository: CommunityRepository
) : ViewModel() {

    private val localState = MutableStateFlow(SearchLocalState())
    private var lookupJob: Job? = null

    val uiState: StateFlow<SearchUiState> = combine(
        localState,
        skillRepository.skills,
        glossaryRepository.recentTerms
    ) { local, skills, recentTerms ->
        val query = local.skillQuery.trim()
        val trending = if (query.isBlank()) {
            skills.filter { it.isTrending }
        } else {
            skills.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.category.label.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
        }
        val categoryFiltered = skills.filter { skill ->
            val matchesCat = local.selectedCategory == null || skill.category == local.selectedCategory
            val matchesQuery = query.isBlank() ||
                skill.title.contains(query, ignoreCase = true) ||
                skill.category.label.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }

        SearchUiState(
            mode = local.mode,
            skillQuery = local.skillQuery,
            selectedCategory = local.selectedCategory,
            trendingSkills = trending,
            filteredSkills = categoryFiltered,
            glossaryQuery = local.glossaryQuery,
            recentTerms = recentTerms,
            glossaryResult = local.glossaryResult,
            isGlossaryLoading = local.isGlossaryLoading,
            glossaryError = local.glossaryError,
            hasSearchedGlossary = local.hasSearchedGlossary,
            infoMessage = local.infoMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    init {
        lookupGlossaryTerm("Wireframe")
    }

    fun setMode(mode: SearchMode) {
        localState.update { it.copy(mode = mode, infoMessage = null) }
    }

    fun onSkillQueryChange(query: String) {
        localState.update { it.copy(skillQuery = query) }
    }

    fun selectCategory(category: SkillCategory?) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun onGlossaryQueryChange(query: String) {
        localState.update { it.copy(glossaryQuery = query, glossaryError = null, infoMessage = null) }
    }

    fun lookupGlossaryTerm(term: String = localState.value.glossaryQuery) {
        val cleaned = term.trim()
        if (cleaned.isEmpty()) return
        localState.update {
            it.copy(
                glossaryQuery = cleaned,
                isGlossaryLoading = true,
                glossaryError = null,
                hasSearchedGlossary = true,
                infoMessage = null
            )
        }
        lookupJob?.cancel()
        lookupJob = viewModelScope.launch  {
            val res = glossaryRepository.lookupTerm(cleaned)
            res.onSuccess { found ->
                localState.update {
                    it.copy(
                        isGlossaryLoading = false,
                        glossaryResult = found,
                        glossaryError = null
                    )
                }
            }.onFailure { err ->
                localState.update {
                    it.copy(
                        isGlossaryLoading = false,
                        glossaryResult = null,
                        glossaryError = err.message ?: "Failed to load glossary term."
                    )
                }
            }
        }
    }

    fun bookmarkTerm(term: GlossaryTerm) {
        viewModelScope.launch {
            communityRepository.addOrUpdateBookmark(
                BookmarkNote(
                    id = "bm_term_${term.term.lowercase().replace(" ", "_")}",
                    skillId = "glossary",
                    skillTitle = "Glossary Term",
                    badgeCode = "GL",
                    lessonId = null,
                    lessonTitle = term.term,
                    pageNumber = null,
                    totalPages = null,
                    note = term.definition,
                    isGlossaryTerm = true
                )
            )
            localState.update { it.copy(infoMessage = "\"${term.term}\" saved to My Bookmarks.") }
        }
    }

    fun clearInfoMessage() {
        localState.update { it.copy(infoMessage = null) }
    }

    companion object {
        fun factory(
            skillRepository: SkillRepository,
            glossaryRepository: GlossaryRepository,
            communityRepository: CommunityRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SearchViewModel(skillRepository, glossaryRepository, communityRepository) as T
        }
    }
}
