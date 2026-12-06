package com.skillpulse.app.ui.screens.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SkillOverviewUiState(
    val skill: Skill? = null,
    val isEnrolled: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val currentUserId: String = "",
    val currentUserName: String = "Learner",
    val articles: List<Article> = emptyList(),
    val isArticlesLoading: Boolean = false,
    val articlesError: String? = null,
    val infoMessage: String? = null
)

private data class OverviewLocalState(
    val articles: List<Article> = emptyList(),
    val isArticlesLoading: Boolean = false,
    val articlesError: String? = null,
    val infoMessage: String? = null
)

class SkillOverviewViewModel(
    private val skillId: String,
    private val authRepository: AuthRepository,
    private val skillRepository: SkillRepository,
    private val communityRepository: CommunityRepository
) : ViewModel() {

    private val localState = MutableStateFlow(OverviewLocalState())

    val uiState: StateFlow<SkillOverviewUiState> = combine(
        skillRepository.skills,
        skillRepository.enrolledProgress,
        communityRepository.comments,
        authRepository.currentUser,
        localState
    ) { skills, enrolledMap, allComments, user, local ->
        val skill = skills.firstOrNull { it.id == skillId }
        val skillComments = allComments.filter {
            it.targetType == CommentTargetType.Skill && it.targetId == skillId
        }
        SkillOverviewUiState(
            skill = skill,
            isEnrolled = enrolledMap.containsKey(skillId),
            comments = skillComments,
            currentUserId = user?.uid ?: "uid_demo",
            currentUserName = user?.name ?: "Learner",
            articles = local.articles,
            isArticlesLoading = local.isArticlesLoading,
            articlesError = local.articlesError,
            infoMessage = local.infoMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SkillOverviewUiState()
    )

    init {
        loadArticles()
    }

    fun loadArticles() {
        val tag = skillRepository.getSkillById(skillId)?.articleTag ?: return
        viewModelScope.launch {
            localState.update { it.copy(isArticlesLoading = true, articlesError = null) }
            val result = skillRepository.fetchFurtherReading(tag)
            localState.update {
                it.copy(
                    isArticlesLoading = false,
                    articles = result.getOrDefault(emptyList()),
                    articlesError = result.exceptionOrNull()?.let { e -> e.message ?: "Couldn't load articles." }
                )
            }
        }
    }

    fun enrollSkill(onEnrolled: () -> Unit) {
        viewModelScope.launch {
            skillRepository.enrollSkill(skillId)
            onEnrolled()
        }
    }

    fun addComment(content: String, parentCommentId: String?) {
        val user = authRepository.currentUser.value ?: return
        val skill = skillRepository.getSkillById(skillId) ?: return
        viewModelScope.launch {
            communityRepository.addComment(
                targetType = CommentTargetType.Skill,
                targetId = skillId,
                targetTitle = skill.title,
                skillId = skillId,
                lessonId = null,
                parentCommentId = parentCommentId,
                userId = user.uid,
                userName = user.name,
                content = content
            )
        }
    }

    fun editComment(commentId: String, newContent: String) {
        viewModelScope.launch {
            communityRepository.updateComment(commentId, newContent)
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            communityRepository.deleteComment(commentId)
        }
    }

    fun reportComment(comment: Comment, reason: String) {
        val uid = authRepository.currentUser.value?.uid ?: "uid_demo"
        viewModelScope.launch {
            communityRepository.submitReport(
                reporterId = uid,
                targetType = "comment",
                targetId = comment.id,
                locationLabel = "${comment.targetTitle} (${comment.userName})",
                message = reason
            )
            localState.update { it.copy(infoMessage = "Report submitted. Thank you for helping keep discussions helpful.") }
        }
    }

    fun clearMessage() {
        localState.update { it.copy(infoMessage = null) }
    }

    companion object {
        fun factory(
            skillId: String,
            authRepository: AuthRepository,
            skillRepository: SkillRepository,
            communityRepository: CommunityRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SkillOverviewViewModel(skillId, authRepository, skillRepository, communityRepository) as T
        }
    }
}
