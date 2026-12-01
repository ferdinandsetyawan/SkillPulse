package com.skillpulse.app.ui.screens.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.Lesson
import com.skillpulse.app.data.model.LessonPage
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SkillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LessonDetailUiState(
    val skill: Skill? = null,
    val lesson: Lesson? = null,
    val pageIndex: Int = 0,
    val comments: List<Comment> = emptyList(),
    val existingBookmarkNote: String = "",
    val isPageBookmarked: Boolean = false,
    val currentUserId: String = "",
    val currentUserName: String = "Learner",
    val glossarySheetTermQuery: String? = null,
    val glossaryResult: GlossaryTerm? = null,
    val isGlossaryLoading: Boolean = false,
    val glossaryError: String? = null,
    val feedbackMessage: String? = null
) {
    val currentPage: LessonPage?
        get() = lesson?.pages?.getOrNull(pageIndex)
    val totalPages: Int
        get() = lesson?.pages?.size ?: 0
    val isLastPage: Boolean
        get() = totalPages > 0 && pageIndex == totalPages - 1
}

private data class LessonLocalState(
    val pageIndex: Int = 0,
    val glossarySheetTermQuery: String? = null,
    val glossaryResult: GlossaryTerm? = null,
    val isGlossaryLoading: Boolean = false,
    val glossaryError: String? = null,
    val feedbackMessage: String? = null
)

class LessonDetailViewModel(
    private val skillId: String,
    private val lessonId: String,
    initialPageNumber: Int,
    private val authRepository: AuthRepository,
    private val skillRepository: SkillRepository,
    private val communityRepository: CommunityRepository,
    private val glossaryRepository: GlossaryRepository
) : ViewModel() {

    private val localState = MutableStateFlow(
        LessonLocalState(pageIndex = (initialPageNumber - 1).coerceAtLeast(0))
    )

    val uiState: StateFlow<LessonDetailUiState> = combine(
        skillRepository.skills,
        communityRepository.comments,
        communityRepository.bookmarks,
        authRepository.currentUser,
        localState
    ) { skills, allComments, allBookmarks, user, local ->
        val skill = skills.firstOrNull { it.id == skillId }
        val lesson = skill?.lessons?.firstOrNull { it.id == lessonId }
        val safeIndex = if (lesson != null && lesson.pages.isNotEmpty()) {
            local.pageIndex.coerceIn(0, lesson.pages.lastIndex)
        } else {
            0
        }
        val currentPageNumber = safeIndex + 1
        val bookmarkId = bookmarkIdFor(skillId, lessonId, currentPageNumber)
        val existingBookmark = allBookmarks.firstOrNull { it.id == bookmarkId }
        val lessonComments = allComments.filter {
            it.targetType == CommentTargetType.Lesson && it.targetId == lessonId
        }

        LessonDetailUiState(
            skill = skill,
            lesson = lesson,
            pageIndex = safeIndex,
            comments = lessonComments,
            existingBookmarkNote = existingBookmark?.note ?: "",
            isPageBookmarked = existingBookmark != null,
            currentUserId = user?.uid ?: "uid_demo",
            currentUserName = user?.name ?: "Learner",
            glossarySheetTermQuery = local.glossarySheetTermQuery,
            glossaryResult = local.glossaryResult,
            isGlossaryLoading = local.isGlossaryLoading,
            glossaryError = local.glossaryError,
            feedbackMessage = local.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LessonDetailUiState()
    )

    fun previousPageOrExit(onExit: () -> Unit) {
        val current = localState.value.pageIndex
        if (current > 0) {
            val nextIdx = current - 1
            localState.update { it.copy(pageIndex = nextIdx) }
            viewModelScope.launch {
                skillRepository.updateLessonPage(skillId, lessonId, nextIdx + 1)
            }
        } else {
            onExit()
        }
    }

    fun nextPageOrComplete(onCompleted: () -> Unit) {
        val lesson = skillRepository.getSkillById(skillId)?.lessons?.firstOrNull { it.id == lessonId } ?: return
        val current = localState.value.pageIndex
        if (current < lesson.pages.lastIndex) {
            val nextIdx = current + 1
            localState.update { it.copy(pageIndex = nextIdx) }
            viewModelScope.launch {
                skillRepository.updateLessonPage(skillId, lessonId, nextIdx + 1)
            }
        } else {
            viewModelScope.launch {
                skillRepository.completeLesson(skillId, lessonId)
                onCompleted()
            }
        }
    }

    fun saveBookmark(note: String) {
        val state = uiState.value
        val skill = state.skill ?: return
        val lesson = state.lesson ?: return
        val pageNum = state.pageIndex + 1

        viewModelScope.launch {
            communityRepository.addOrUpdateBookmark(
                BookmarkNote(
                    id = bookmarkIdFor(skill.id, lesson.id, pageNum),
                    skillId = skill.id,
                    skillTitle = skill.title,
                    badgeCode = skill.badgeCode,
                    lessonId = lesson.id,
                    lessonTitle = lesson.title,
                    pageNumber = pageNum,
                    totalPages = lesson.pages.size,
                    note = note
                )
            )
            localState.update { it.copy(feedbackMessage = "Bookmark saved for Page $pageNum.") }
        }
    }

    fun submitProblemReport(message: String) {
        val state = uiState.value
        val skill = state.skill ?: return
        val lesson = state.lesson ?: return
        val pageNum = state.pageIndex + 1

        viewModelScope.launch {
            communityRepository.submitReport(
                reporterId = state.currentUserId,
                targetType = "lesson_page",
                targetId = "${lesson.id}_p$pageNum",
                locationLabel = "${skill.title} · ${lesson.title} · Page $pageNum/${lesson.pages.size}",
                message = message
            )
            localState.update { it.copy(feedbackMessage = "Problem report submitted. Thank you.") }
        }
    }

    fun addComment(content: String, parentCommentId: String?) {
        val state = uiState.value
        val skill = state.skill ?: return
        val lesson = state.lesson ?: return

        viewModelScope.launch {
            communityRepository.addComment(
                targetType = CommentTargetType.Lesson,
                targetId = lesson.id,
                targetTitle = "${skill.title} · ${lesson.title}",
                skillId = skill.id,
                lessonId = lesson.id,
                parentCommentId = parentCommentId,
                userId = state.currentUserId,
                userName = state.currentUserName,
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
        val uid = uiState.value.currentUserId
        viewModelScope.launch {
            communityRepository.submitReport(
                reporterId = uid,
                targetType = "comment",
                targetId = comment.id,
                locationLabel = "${comment.targetTitle} (${comment.userName})",
                message = reason
            )
            localState.update { it.copy(feedbackMessage = "Comment report submitted.") }
        }
    }

    fun openGlossaryTerm(termQuery: String) {
        localState.update {
            it.copy(
                glossarySheetTermQuery = termQuery,
                isGlossaryLoading = true,
                glossaryError = null,
                glossaryResult = null
            )
        }
        viewModelScope.launch {
            val result = glossaryRepository.lookupTerm(termQuery)
            result.onSuccess { term ->
                localState.update { it.copy(isGlossaryLoading = false, glossaryResult = term) }
            }.onFailure { err ->
                localState.update {
                    it.copy(isGlossaryLoading = false, glossaryError = err.message ?: "Lookup failed")
                }
            }
        }
    }

    fun closeGlossarySheet() {
        localState.update { it.copy(glossarySheetTermQuery = null) }
    }

    fun bookmarkGlossaryTerm(term: GlossaryTerm) {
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
            localState.update { it.copy(feedbackMessage = "\"${term.term}\" saved to bookmarks.") }
        }
    }

    fun clearFeedback() {
        localState.update { it.copy(feedbackMessage = null) }
    }

    private fun bookmarkIdFor(skillId: String, lessonId: String, pageNum: Int): String =
        "bm_${skillId}_${lessonId}_$pageNum"

    companion object {
        fun factory(
            skillId: String,
            lessonId: String,
            initialPageNumber: Int,
            authRepository: AuthRepository,
            skillRepository: SkillRepository,
            communityRepository: CommunityRepository,
            glossaryRepository: GlossaryRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = LessonDetailViewModel(
                skillId = skillId,
                lessonId = lessonId,
                initialPageNumber = initialPageNumber,
                authRepository = authRepository,
                skillRepository = skillRepository,
                communityRepository = communityRepository,
                glossaryRepository = glossaryRepository
            ) as T
        }
    }
}
