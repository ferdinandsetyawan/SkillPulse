package com.skillpulse.app.data.fake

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
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.AuthResult
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SettingsRepository
import com.skillpulse.app.data.repository.SkillRepository
import com.skillpulse.app.data.repository.StudyPlanRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class FakeAuthRepository(
    private val onUserChanged: (UserProfile?) -> Unit = {}
) : AuthRepository {

    private data class StoredAccount(
        val uid: String,
        val name: String,
        val email: String,
        val password: String,
        val onboardingCompleted: Boolean,
        val recommendedSkillIds: List<String>
    )

    private val accounts = mutableMapOf(
        "demo@skillpulse.app" to StoredAccount(
            uid = "uid_demo",
            name = "Budianto",
            email = "demo@skillpulse.app",
            password = "password123",
            onboardingCompleted = true,
            recommendedSkillIds = listOf("skill_kotlin", "skill_uiux", "skill_sql")
        )
    )

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        delay(200)
        val normalized = email.trim().lowercase()
        val stored = accounts[normalized]
            ?: return AuthResult.Error("Account not found for $normalized. Check your email or sign up.")
        if (stored.password != password) {
            return AuthResult.Error("Incorrect password. Password must match your registered account.")
        }
        val profile = stored.toProfile()
        _currentUser.value = profile
        onUserChanged(profile)
        return AuthResult.Success(profile)
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult {
        delay(250)
        val normalized = email.trim().lowercase()
        if (accounts.containsKey(normalized)) {
            return AuthResult.Error("An account with $normalized already exists. Sign in instead.")
        }
        val newAccount = StoredAccount(
            uid = "uid_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            email = normalized,
            password = password,
            onboardingCompleted = false,
            recommendedSkillIds = emptyList()
        )
        accounts[normalized] = newAccount
        val profile = newAccount.toProfile()
        _currentUser.value = profile
        onUserChanged(profile)
        return AuthResult.Success(profile)
    }

    override suspend fun signInWithGoogleMock(name: String, email: String): AuthResult {
        delay(200)
        val normalized = email.trim().lowercase()
        val existing = accounts[normalized]
        val account = existing ?: StoredAccount(
            uid = "uid_google_${UUID.randomUUID().toString().take(6)}",
            name = name.trim(),
            email = normalized,
            password = "",
            onboardingCompleted = false,
            recommendedSkillIds = emptyList()
        ).also { accounts[normalized] = it }

        val profile = account.toProfile()
        _currentUser.value = profile
        onUserChanged(profile)
        return AuthResult.Success(profile)
    }

    override suspend fun sendPasswordReset(email: String): Result<String> {
        delay(150)
        val normalized = email.trim().lowercase()
        return if (normalized.contains("@") && normalized.contains(".")) {
            Result.success("Password reset instructions prepared for $normalized.")
        } else {
            Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
    }

    override suspend fun updateProfile(
        name: String,
        email: String,
        newPassword: String?
    ): AuthResult {
        delay(150)
        val current = _currentUser.value ?: return AuthResult.Error("No active session.")
        val oldKey = current.email.lowercase()
        val newKey = email.trim().lowercase()
        if (newKey != oldKey && accounts.containsKey(newKey)) {
            return AuthResult.Error("That email is already linked to another account.")
        }
        val oldStored = accounts.remove(oldKey)
        val updatedStored = StoredAccount(
            uid = current.uid,
            name = name.trim(),
            email = newKey,
            password = if (!newPassword.isNullOrBlank()) newPassword else (oldStored?.password ?: ""),
            onboardingCompleted = current.onboardingCompleted,
            recommendedSkillIds = current.recommendedSkillIds
        )
        accounts[newKey] = updatedStored
        val updatedProfile = updatedStored.toProfile()
        _currentUser.value = updatedProfile
        return AuthResult.Success(updatedProfile)
    }

    override suspend fun completeOnboarding(recommendedSkillIds: List<String>) {
        val current = _currentUser.value ?: return
        val key = current.email.lowercase()
        val oldStored = accounts[key]
        if (oldStored != null) {
            accounts[key] = oldStored.copy(
                onboardingCompleted = true,
                recommendedSkillIds = recommendedSkillIds
            )
        }
        _currentUser.value = current.copy(
            onboardingCompleted = true,
            recommendedSkillIds = recommendedSkillIds
        )
    }

    override suspend fun signOut() {
        _currentUser.value = null
        onUserChanged(null)
    }

    override suspend fun deleteAccount() {
        val current = _currentUser.value
        if (current != null) {
            accounts.remove(current.email.lowercase())
        }
        _currentUser.value = null
        onUserChanged(null)
    }

    private fun StoredAccount.toProfile(): UserProfile = UserProfile(
        uid = uid,
        name = name,
        email = email,
        onboardingCompleted = onboardingCompleted,
        recommendedSkillIds = recommendedSkillIds
    )
}

class FakeSkillRepository : SkillRepository {

    private val _skills = MutableStateFlow(SeedData.skills)
    override val skills: StateFlow<List<Skill>> = _skills.asStateFlow()

    private val _enrolledProgress = MutableStateFlow(SeedData.initialEnrolledProgress())
    override val enrolledProgress: StateFlow<Map<String, EnrolledSkillProgress>> = _enrolledProgress.asStateFlow()

    private val _recentActivities = MutableStateFlow(SeedData.initialRecentActivities())
    override val recentActivities: StateFlow<List<RecentActivity>> = _recentActivities.asStateFlow()

    override fun getSkillById(skillId: String): Skill? =
        _skills.value.firstOrNull { it.id == skillId }

    override fun getIntroQuizQuestions(): List<IntroQuizQuestion> = SeedData.introQuizQuestions

    override suspend fun enrollSkill(skillId: String) {
        if (_enrolledProgress.value.containsKey(skillId)) return
        _enrolledProgress.update { current ->
            current + (skillId to EnrolledSkillProgress(skillId = skillId))
        }
    }

    override suspend fun removeSkill(skillId: String) {
        _enrolledProgress.update { current -> current - skillId }
    }

    override suspend fun updateLessonPage(skillId: String, lessonId: String, pageNumber: Int) {
        _enrolledProgress.update { map ->
            val existing = map[skillId] ?: EnrolledSkillProgress(skillId = skillId)
            val updated = existing.copy(
                lessonCurrentPage = existing.lessonCurrentPage + (lessonId to pageNumber)
            )
            map + (skillId to updated)
        }
    }

    override suspend fun completeLesson(skillId: String, lessonId: String) {
        val skill = getSkillById(skillId) ?: return
        val lesson = skill.lessons.firstOrNull { it.id == lessonId } ?: return

        _enrolledProgress.update { map ->
            val existing = map[skillId] ?: EnrolledSkillProgress(skillId = skillId)
            val updated = existing.copy(
                completedLessonIds = existing.completedLessonIds + lessonId,
                lessonCurrentPage = existing.lessonCurrentPage + (lessonId to lesson.pages.size)
            )
            map + (skillId to updated)
        }

        prependActivity(
            RecentActivity(
                id = "ra_${UUID.randomUUID().toString().take(8)}",
                skillId = skill.id,
                skillTitle = skill.title,
                itemId = lesson.id,
                itemTitle = lesson.title,
                itemType = StudyItemType.Lesson,
                completedLabel = "Completed just now"
            )
        )
    }

    override suspend fun submitExerciseResult(
        skillId: String,
        exerciseId: String,
        correctCount: Int,
        totalQuestions: Int
    ): Boolean {
        val skill = getSkillById(skillId) ?: return false
        val exercise = skill.exercises.firstOrNull { it.id == exerciseId } ?: return false
        val percent = if (totalQuestions > 0) ((correctCount * 100f) / totalQuestions).toInt() else 0
        val passed = percent >= 60

        _enrolledProgress.update { map ->
            val existing = map[skillId] ?: EnrolledSkillProgress(skillId = skillId)
            val prevBest = existing.exerciseBestScores[exerciseId] ?: 0
            val updated = existing.copy(
                passedExerciseIds = if (passed) existing.passedExerciseIds + exerciseId else existing.passedExerciseIds,
                exerciseBestScores = existing.exerciseBestScores + (exerciseId to maxOf(prevBest, percent))
            )
            map + (skillId to updated)
        }

        if (passed) {
            prependActivity(
                RecentActivity(
                    id = "ra_${UUID.randomUUID().toString().take(8)}",
                    skillId = skill.id,
                    skillTitle = skill.title,
                    itemId = exercise.id,
                    itemTitle = "${exercise.title} ($percent%)",
                    itemType = StudyItemType.Exercise,
                    completedLabel = "Passed just now"
                )
            )
        }
        return passed
    }

    override suspend fun fetchFurtherReading(tag: String): Result<List<Article>> {
        delay(180)
        val articles = SeedData.articlesByTag[tag.lowercase()].orEmpty()
        return Result.success(articles)
    }

    fun resetForNewUser() {
        _enrolledProgress.value = emptyMap()
        _recentActivities.value = emptyList()
    }

    fun restoreDemoUserProgress() {
        if (_enrolledProgress.value.isEmpty()) {
            _enrolledProgress.value = SeedData.initialEnrolledProgress()
            _recentActivities.value = SeedData.initialRecentActivities()
        }
    }

    private fun prependActivity(activity: RecentActivity) {
        _recentActivities.update { list ->
            (listOf(activity) + list.filterNot { it.itemId == activity.itemId }).take(5)
        }
    }
}

class FakeStudyPlanRepository(
    private val skillProvider: () -> List<Skill>
) : StudyPlanRepository {

    private val _sessions = MutableStateFlow(SeedData.initialStudySessions())
    override val sessions: StateFlow<List<StudySession>> = _sessions.asStateFlow()

    override suspend fun addSession(
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    ) {
        val skillTitle = skillProvider().firstOrNull { it.id == skillId }?.title ?: "Skill"
        val created = StudySession(
            id = "ss_${UUID.randomUUID().toString().take(8)}",
            skillId = skillId,
            skillTitle = skillTitle,
            itemId = itemId,
            itemTitle = itemTitle,
            itemType = itemType,
            durationMinutes = durationMinutes,
            date = date,
            time = time
        )
        _sessions.update { current ->
            (current + created).sortedWith(compareBy<StudySession> { it.date }.thenBy { it.time })
        }
    }

    override suspend fun updateSession(
        sessionId: String,
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    ) {
        val skillTitle = skillProvider().firstOrNull { it.id == skillId }?.title ?: "Skill"
        _sessions.update { current ->
            current.map { existing ->
                if (existing.id == sessionId) {
                    existing.copy(
                        skillId = skillId,
                        skillTitle = skillTitle,
                        itemId = itemId,
                        itemTitle = itemTitle,
                        itemType = itemType,
                        durationMinutes = durationMinutes,
                        date = date,
                        time = time
                    )
                } else {
                    existing
                }
            }.sortedWith(compareBy<StudySession> { it.date }.thenBy { it.time })
        }
    }

    override suspend fun deleteSession(sessionId: String) {
        _sessions.update { current -> current.filterNot { it.id == sessionId } }
    }
}

class FakeCommunityRepository : CommunityRepository {

    private val _comments = MutableStateFlow(
        SeedData.initialComments(currentUid = "uid_demo", currentName = "Budianto")
    )
    override val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    private val _bookmarks = MutableStateFlow(SeedData.initialBookmarks())
    override val bookmarks: StateFlow<List<BookmarkNote>> = _bookmarks.asStateFlow()

    private val _reports = MutableStateFlow<List<ReportItem>>(emptyList())
    override val reports: StateFlow<List<ReportItem>> = _reports.asStateFlow()

    override suspend fun addComment(
        targetType: CommentTargetType,
        targetId: String,
        targetTitle: String,
        skillId: String,
        lessonId: String?,
        parentCommentId: String?,
        userId: String,
        userName: String,
        content: String
    ) {
        val item = Comment(
            id = "c_${UUID.randomUUID().toString().take(8)}",
            targetType = targetType,
            targetId = targetId,
            targetTitle = targetTitle,
            parentCommentId = parentCommentId,
            userId = userId,
            userName = userName,
            content = content.trim(),
            timestampLabel = "Just now",
            skillId = skillId,
            lessonId = lessonId
        )
        _comments.update { listOf(item) + it }
    }

    override suspend fun updateComment(commentId: String, newContent: String) {
        _comments.update { list ->
            list.map {
                if (it.id == commentId) it.copy(content = newContent.trim(), timestampLabel = "Edited just now") else it
            }
        }
    }

    override suspend fun deleteComment(commentId: String) {
        _comments.update { list ->
            list.filterNot { it.id == commentId || it.parentCommentId == commentId }
        }
    }

    override suspend fun addOrUpdateBookmark(bookmark: BookmarkNote) {
        _bookmarks.update { list ->
            val withoutSame = list.filterNot { it.id == bookmark.id }
            listOf(bookmark) + withoutSame
        }
    }

    override suspend fun updateBookmarkNote(bookmarkId: String, newNote: String) {
        _bookmarks.update { list ->
            list.map {
                if (it.id == bookmarkId) it.copy(note = newNote.trim()) else it
            }
        }
    }

    override suspend fun deleteBookmark(bookmarkId: String) {
        _bookmarks.update { list -> list.filterNot { it.id == bookmarkId } }
    }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        locationLabel: String,
        message: String
    ) {
        val report = ReportItem(
            id = "rep_${UUID.randomUUID().toString().take(8)}",
            reporterId = reporterId,
            targetType = targetType,
            targetId = targetId,
            locationLabel = locationLabel,
            message = message.trim(),
            createdAtLabel = "Just now"
        )
        _reports.update { listOf(report) + it }
    }
}

class FakeGlossaryRepository : GlossaryRepository {

    private val _recentTerms = MutableStateFlow(
        listOf("Wireframe", "SQL", "Coroutine", "Usability", "Null safety")
    )
    override val recentTerms: StateFlow<List<String>> = _recentTerms.asStateFlow()

    override suspend fun lookupTerm(query: String): Result<GlossaryTerm?> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return Result.success(null)
        delay(160)

        if (trimmed.equals("error_test", ignoreCase = true)) {
            return Result.failure(IllegalStateException("Network connection timed out while querying glossary."))
        }

        val match = SeedData.glossaryTerms.firstOrNull {
            it.term.equals(trimmed, ignoreCase = true)
        } ?: SeedData.glossaryTerms.firstOrNull {
            it.term.contains(trimmed, ignoreCase = true) ||
                it.shortDescription.contains(trimmed, ignoreCase = true)
        }

        if (match != null) {
            _recentTerms.update { current ->
                (listOf(match.term) + current.filterNot { it.equals(match.term, ignoreCase = true) }).take(6)
            }
        }
        return Result.success(match)
    }
}

class FakeSettingsRepository : SettingsRepository {
    private val _isDarkMode = MutableStateFlow(false)
    override val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _studyRemindersEnabled = MutableStateFlow(true)
    override val studyRemindersEnabled: StateFlow<Boolean> = _studyRemindersEnabled.asStateFlow()

    private val _avatarPath = MutableStateFlow<String?>(null)
    override val avatarPath: StateFlow<String?> = _avatarPath.asStateFlow()

    override fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    override fun setStudyRemindersEnabled(enabled: Boolean) {
        _studyRemindersEnabled.value = enabled
    }

    override fun setAvatarPath(path: String?) {
        _avatarPath.value = path
    }
}
