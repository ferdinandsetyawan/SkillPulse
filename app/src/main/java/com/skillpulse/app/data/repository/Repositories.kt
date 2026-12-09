package com.skillpulse.app.data.repository

import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.IntroQuizQuestion
import com.skillpulse.app.data.model.RecentActivity
import com.skillpulse.app.data.model.ReportItem
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.model.StudyItemType
import com.skillpulse.app.data.model.StudySession
import com.skillpulse.app.data.model.UserProfile
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.time.LocalTime

sealed class AuthResult {
    data class Success(val user: UserProfile) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

interface AuthRepository {
    val currentUser: StateFlow<UserProfile?>
    suspend fun signInWithEmail(email: String, password: String): AuthResult
    suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult
    suspend fun signInWithGoogleMock(name: String, email: String): AuthResult
    suspend fun sendPasswordReset(email: String): Result<String>
    suspend fun updateProfile(name: String, email: String, newPassword: String?): AuthResult
    suspend fun completeOnboarding(recommendedSkillIds: List<String>)
    suspend fun signOut()
    suspend fun deleteAccount()
}

interface SkillRepository {
    val skills: StateFlow<List<Skill>>
    val enrolledProgress: StateFlow<Map<String, EnrolledSkillProgress>>
    val recentActivities: StateFlow<List<RecentActivity>>

    fun getSkillById(skillId: String): Skill?
    fun getIntroQuizQuestions(): List<IntroQuizQuestion>
    suspend fun enrollSkill(skillId: String)
    suspend fun removeSkill(skillId: String)
    suspend fun updateLessonPage(skillId: String, lessonId: String, pageNumber: Int)
    suspend fun completeLesson(skillId: String, lessonId: String)
    suspend fun submitExerciseResult(
        skillId: String,
        exerciseId: String,
        correctCount: Int,
        totalQuestions: Int
    ): Boolean
    suspend fun fetchFurtherReading(tag: String): Result<List<Article>>
}

interface StudyPlanRepository {
    val sessions: StateFlow<List<StudySession>>

    suspend fun addSession(
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    )

    suspend fun updateSession(
        sessionId: String,
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    )

    suspend fun deleteSession(sessionId: String)
}

interface CommunityRepository {
    val comments: StateFlow<List<Comment>>
    val bookmarks: StateFlow<List<BookmarkNote>>
    val reports: StateFlow<List<ReportItem>>

    suspend fun addComment(
        targetType: CommentTargetType,
        targetId: String,
        targetTitle: String,
        skillId: String,
        lessonId: String?,
        parentCommentId: String?,
        userId: String,
        userName: String,
        content: String
    )

    suspend fun updateComment(commentId: String, newContent: String)
    suspend fun deleteComment(commentId: String)

    suspend fun addOrUpdateBookmark(bookmark: BookmarkNote)
    suspend fun updateBookmarkNote(bookmarkId: String, newNote: String)
    suspend fun deleteBookmark(bookmarkId: String)

    suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        locationLabel: String,
        message: String
    )
}

interface GlossaryRepository {
    val recentTerms: StateFlow<List<String>>
    suspend fun lookupTerm(query: String): Result<GlossaryTerm?>
}

interface SettingsRepository {
    val isDarkMode: StateFlow<Boolean>
    val studyRemindersEnabled: StateFlow<Boolean>
    val avatarPath: StateFlow<String?>

    fun setDarkMode(enabled: Boolean)
    fun setStudyRemindersEnabled(enabled: Boolean)
    fun setAvatarPath(path: String?)
}
