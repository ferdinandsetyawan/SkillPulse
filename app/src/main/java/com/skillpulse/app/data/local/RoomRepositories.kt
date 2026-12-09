package com.skillpulse.app.data.local

import com.skillpulse.app.data.fake.SeedData
import com.skillpulse.app.data.local.db.CacheDao
import com.skillpulse.app.data.local.db.CommunityDao
import com.skillpulse.app.data.local.db.EntityMappers.toCacheEntity
import com.skillpulse.app.data.local.db.EntityMappers.toDomain
import com.skillpulse.app.data.local.db.EntityMappers.toEntity
import com.skillpulse.app.data.local.db.SkillProgressDao
import com.skillpulse.app.data.local.db.StudySessionDao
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
import com.skillpulse.app.data.remote.DevToApi
import com.skillpulse.app.data.remote.FreeDictionaryApi
import com.skillpulse.app.data.remote.RemoteApiMappers.toArticle
import com.skillpulse.app.data.remote.RemoteApiMappers.toGlossaryTerm
import com.skillpulse.app.data.remote.WikipediaSummaryApi
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.GlossaryRepository
import com.skillpulse.app.data.repository.SkillRepository
import com.skillpulse.app.data.repository.StudyPlanRepository
import com.skillpulse.app.notifications.StudyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class RoomRetrofitSkillRepository(
    private val progressDao: SkillProgressDao,
    private val cacheDao: CacheDao,
    private val devToApi: DevToApi,
    private val settingsRepository: DataStoreSettingsRepository
) : SkillRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _skills = MutableStateFlow(SeedData.skills)
    override val skills: StateFlow<List<Skill>> = _skills.asStateFlow()

    override val enrolledProgress: StateFlow<Map<String, EnrolledSkillProgress>> =
        progressDao.observeEnrolledSkills()
            .map { entities ->
                entities.associate { entity -> entity.skillId to entity.toDomain() }
            }
            .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    override val recentActivities: StateFlow<List<RecentActivity>> =
        progressDao.observeRecentActivities()
            .map { entities -> entities.map { it.toDomain() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        scope.launch {
            if (!settingsRepository.hasSeeded("skill_demo") && progressDao.countEnrolledSkills() == 0) {
                val baseTime = System.currentTimeMillis()
                val progressEntities = SeedData.initialEnrolledProgress().values
                    .mapIndexed { idx, progress -> progress.toEntity(baseTime - idx * 1000L) }
                val activityEntities = SeedData.initialRecentActivities()
                    .mapIndexed { idx, activity -> activity.toEntity(baseTime - idx * 1000L) }
                progressDao.upsertEnrolledSkills(progressEntities)
                progressDao.upsertRecentActivities(activityEntities)
                settingsRepository.markSeeded("skill_demo")
            }
        }
    }

    override fun getSkillById(skillId: String): Skill? =
        _skills.value.firstOrNull { it.id == skillId }

    override fun getIntroQuizQuestions(): List<IntroQuizQuestion> = SeedData.introQuizQuestions

    override suspend fun enrollSkill(skillId: String) = withContext(Dispatchers.IO) {
        if (progressDao.getEnrolledSkill(skillId) != null) return@withContext
        progressDao.upsertEnrolledSkill(EnrolledSkillProgress(skillId = skillId).toEntity())
    }

    override suspend fun removeSkill(skillId: String) = withContext(Dispatchers.IO) {
        progressDao.deleteEnrolledSkill(skillId)
    }

    override suspend fun updateLessonPage(skillId: String, lessonId: String, pageNumber: Int) =
        withContext(Dispatchers.IO) {
            val existing = progressDao.getEnrolledSkill(skillId)?.toDomain()
                ?: EnrolledSkillProgress(skillId = skillId)
            val updated = existing.copy(
                lessonCurrentPage = existing.lessonCurrentPage + (lessonId to pageNumber)
            )
            progressDao.upsertEnrolledSkill(updated.toEntity())
        }

    override suspend fun completeLesson(skillId: String, lessonId: String) =
        withContext(Dispatchers.IO) {
            val skill = getSkillById(skillId) ?: return@withContext
            val lesson = skill.lessons.firstOrNull { it.id == lessonId } ?: return@withContext
            val existing = progressDao.getEnrolledSkill(skillId)?.toDomain()
                ?: EnrolledSkillProgress(skillId = skillId)
            val updated = existing.copy(
                completedLessonIds = existing.completedLessonIds + lessonId,
                lessonCurrentPage = existing.lessonCurrentPage + (lessonId to lesson.pages.size)
            )
            progressDao.upsertEnrolledSkill(updated.toEntity())
            progressDao.deleteActivitiesByItemId(lesson.id)
            progressDao.upsertRecentActivity(
                RecentActivity(
                    id = "ra_${UUID.randomUUID().toString().take(8)}",
                    skillId = skill.id,
                    skillTitle = skill.title,
                    itemId = lesson.id,
                    itemTitle = lesson.title,
                    itemType = StudyItemType.Lesson,
                    completedLabel = "Completed just now"
                ).toEntity()
            )
        }

    override suspend fun submitExerciseResult(
        skillId: String,
        exerciseId: String,
        correctCount: Int,
        totalQuestions: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val skill = getSkillById(skillId) ?: return@withContext false
        val exercise = skill.exercises.firstOrNull { it.id == exerciseId } ?: return@withContext false
        val percent = if (totalQuestions > 0) ((correctCount * 100f) / totalQuestions).toInt() else 0
        val passed = percent >= 60

        val existing = progressDao.getEnrolledSkill(skillId)?.toDomain()
            ?: EnrolledSkillProgress(skillId = skillId)
        val prevBest = existing.exerciseBestScores[exerciseId] ?: 0
        val updated = existing.copy(
            passedExerciseIds = if (passed) existing.passedExerciseIds + exerciseId else existing.passedExerciseIds,
            exerciseBestScores = existing.exerciseBestScores + (exerciseId to maxOf(prevBest, percent))
        )
        progressDao.upsertEnrolledSkill(updated.toEntity())

        if (passed) {
            progressDao.deleteActivitiesByItemId(exercise.id)
            progressDao.upsertRecentActivity(
                RecentActivity(
                    id = "ra_${UUID.randomUUID().toString().take(8)}",
                    skillId = skill.id,
                    skillTitle = skill.title,
                    itemId = exercise.id,
                    itemTitle = "${exercise.title} ($percent%)",
                    itemType = StudyItemType.Exercise,
                    completedLabel = "Passed just now"
                ).toEntity()
            )
        }
        passed
    }

    override suspend fun fetchFurtherReading(tag: String): Result<List<Article>> =
        withContext(Dispatchers.IO) {
            val tagKey = tag.trim().lowercase()
            val remoteArticles = runCatching {
                devToApi.getArticles(tag = tagKey, perPage = 6)
                    .mapNotNull { it.toArticle(fallbackTag = tagKey) }
            }.getOrNull().orEmpty()

            if (remoteArticles.isNotEmpty()) {
                val now = System.currentTimeMillis()
                cacheDao.deleteArticlesByTag(tagKey)
                cacheDao.upsertArticles(remoteArticles.map { it.toCacheEntity(tagKey, now) })
                return@withContext Result.success(remoteArticles)
            }

            val cached = cacheDao.getArticlesByTag(tagKey).map { it.toDomain() }
            if (cached.isNotEmpty()) {
                return@withContext Result.success(cached)
            }

            Result.success(SeedData.articlesByTag[tagKey].orEmpty())
        }

    fun resetForNewUser() {
        scope.launch {
            progressDao.clearEnrolledSkills()
            progressDao.clearRecentActivities()
        }
    }

    fun restoreDemoUserProgress() {
        scope.launch {
            if (progressDao.countEnrolledSkills() == 0) {
                val baseTime = System.currentTimeMillis()
                progressDao.upsertEnrolledSkills(
                    SeedData.initialEnrolledProgress().values
                        .mapIndexed { idx, progress -> progress.toEntity(baseTime - idx * 1000L) }
                )
                progressDao.upsertRecentActivities(
                    SeedData.initialRecentActivities()
                        .mapIndexed { idx, activity -> activity.toEntity(baseTime - idx * 1000L) }
                )
            }
        }
    }
}

class RoomStudyPlanRepository(
    private val sessionDao: StudySessionDao,
    private val skillProvider: () -> List<Skill>,
    private val reminderScheduler: StudyReminderScheduler,
    private val remindersEnabledProvider: () -> Boolean,
    private val settingsRepository: DataStoreSettingsRepository
) : StudyPlanRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val sessions: StateFlow<List<StudySession>> =
        sessionDao.observeSessions()
            .map { entities ->
                entities.map { it.toDomain() }
                    .sortedWith(compareBy<StudySession> { it.date }.thenBy { it.time })
            }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        scope.launch {
            if (!settingsRepository.hasSeeded("study_plan_demo") && sessionDao.countSessions() == 0) {
                val initial = SeedData.initialStudySessions()
                sessionDao.upsertSessions(initial.map { it.toEntity() })
                settingsRepository.markSeeded("study_plan_demo")
                if (remindersEnabledProvider()) {
                    reminderScheduler.rescheduleAll(initial)
                }
            }
        }
    }

    override suspend fun addSession(
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    ) = withContext(Dispatchers.IO) {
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
        sessionDao.upsertSession(created.toEntity())
        if (remindersEnabledProvider()) {
            reminderScheduler.scheduleSession(created)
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
    ) = withContext(Dispatchers.IO) {
        val skillTitle = skillProvider().firstOrNull { it.id == skillId }?.title ?: "Skill"
        val updated = StudySession(
            id = sessionId,
            skillId = skillId,
            skillTitle = skillTitle,
            itemId = itemId,
            itemTitle = itemTitle,
            itemType = itemType,
            durationMinutes = durationMinutes,
            date = date,
            time = time
        )
        sessionDao.upsertSession(updated.toEntity())
        if (remindersEnabledProvider()) {
            reminderScheduler.scheduleSession(updated)
        } else {
            reminderScheduler.cancelSession(sessionId)
        }
    }

    override suspend fun deleteSession(sessionId: String) = withContext(Dispatchers.IO) {
        sessionDao.deleteSession(sessionId)
        reminderScheduler.cancelSession(sessionId)
    }

    suspend fun resyncReminders(enabled: Boolean) = withContext(Dispatchers.IO) {
        if (enabled) {
            val all = sessionDao.getAllSessions().map { it.toDomain() }
            reminderScheduler.rescheduleAll(all)
        } else {
            reminderScheduler.cancelAll()
        }
    }
}

class RoomCommunityRepository(
    private val communityDao: CommunityDao,
    private val settingsRepository: DataStoreSettingsRepository
) : CommunityRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val comments: StateFlow<List<Comment>> =
        communityDao.observeComments()
            .map { entities -> entities.map { it.toDomain() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override val bookmarks: StateFlow<List<BookmarkNote>> =
        communityDao.observeBookmarks()
            .map { entities -> entities.map { it.toDomain() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override val reports: StateFlow<List<ReportItem>> =
        communityDao.observeReports()
            .map { entities -> entities.map { it.toDomain() } }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        scope.launch {
            if (!settingsRepository.hasSeeded("community_demo")) {
                val baseTime = System.currentTimeMillis()
                if (communityDao.countComments() == 0) {
                    val seededComments = SeedData.initialComments("uid_demo", "Budianto")
                        .mapIndexed { idx, comment -> comment.toEntity(baseTime - idx * 1000L) }
                    communityDao.upsertComments(seededComments)
                }
                if (communityDao.countBookmarks() == 0) {
                    val seededBookmarks = SeedData.initialBookmarks()
                        .mapIndexed { idx, bookmark -> bookmark.toEntity(baseTime - idx * 1000L) }
                    communityDao.upsertBookmarks(seededBookmarks)
                }
                settingsRepository.markSeeded("community_demo")
            }
        }
    }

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
    ) = withContext(Dispatchers.IO) {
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
        communityDao.upsertComment(item.toEntity())
    }

    override suspend fun updateComment(commentId: String, newContent: String) =
        withContext(Dispatchers.IO) {
            communityDao.updateComment(commentId, newContent.trim(), "Edited just now")
        }

    override suspend fun deleteComment(commentId: String) = withContext(Dispatchers.IO) {
        communityDao.deleteCommentTree(commentId)
    }

    override suspend fun addOrUpdateBookmark(bookmark: BookmarkNote) = withContext(Dispatchers.IO) {
        communityDao.upsertBookmark(bookmark.toEntity())
    }

    override suspend fun updateBookmarkNote(bookmarkId: String, newNote: String) =
        withContext(Dispatchers.IO) {
            communityDao.updateBookmarkNote(bookmarkId, newNote.trim(), System.currentTimeMillis())
        }

    override suspend fun deleteBookmark(bookmarkId: String) = withContext(Dispatchers.IO) {
        communityDao.deleteBookmark(bookmarkId)
    }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        locationLabel: String,
        message: String
    ) = withContext(Dispatchers.IO) {
        val report = ReportItem(
            id = "rep_${UUID.randomUUID().toString().take(8)}",
            reporterId = reporterId,
            targetType = targetType,
            targetId = targetId,
            locationLabel = locationLabel,
            message = message.trim(),
            createdAtLabel = "Just now"
        )
        communityDao.upsertReport(report.toEntity())
    }
}

class RoomRetrofitGlossaryRepository(
    private val cacheDao: CacheDao,
    private val dictionaryApi: FreeDictionaryApi,
    private val wikipediaApi: WikipediaSummaryApi
) : GlossaryRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val defaultTerms = listOf("Wireframe", "SQL", "Coroutine", "Usability", "Null safety")

    override val recentTerms: StateFlow<List<String>> =
        cacheDao.observeRecentGlossaryTerms()
            .map { cached -> (cached + defaultTerms).distinct().take(6) }
            .stateIn(scope, SharingStarted.Eagerly, defaultTerms)

    override suspend fun lookupTerm(query: String): Result<GlossaryTerm?> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@withContext Result.success(null)

            if (trimmed.equals("error_test", ignoreCase = true)) {
                return@withContext Result.failure(
                    IllegalStateException("Network connection timed out while querying glossary.")
                )
            }

            val queryKey = trimmed.lowercase()

            // Prefer curated SkillPulse seed definitions first for instant tech concepts,
            // while still caching in Room so recent searches persist.
            val seedExact = SeedData.glossaryTerms.firstOrNull {
                it.term.equals(trimmed, ignoreCase = true)
            }
            if (seedExact != null) {
                cacheDao.upsertGlossaryTerm(seedExact.toCacheEntity(queryKey))
                return@withContext Result.success(seedExact)
            }

            var networkFailure: Throwable? = null
            val dictionaryTerm = try {
                if (!trimmed.contains(" ")) {
                    dictionaryApi.lookupWord(trimmed.lowercase())
                        .firstOrNull()
                        ?.toGlossaryTerm(trimmed)
                } else {
                    null
                }
            } catch (t: Throwable) {
                if (t is IOException) networkFailure = t
                null
            }

            if (dictionaryTerm != null) {
                cacheDao.upsertGlossaryTerm(dictionaryTerm.toCacheEntity(queryKey))
                return@withContext Result.success(dictionaryTerm)
            }

            val wikiTerm = try {
                wikipediaApi.getSummary(trimmed.replace(" ", "_"))
                    .toGlossaryTerm(trimmed)
            } catch (t: Throwable) {
                if (t is IOException) networkFailure = t
                null
            }

            if (wikiTerm != null) {
                cacheDao.upsertGlossaryTerm(wikiTerm.toCacheEntity(queryKey))
                return@withContext Result.success(wikiTerm)
            }

            val cached = cacheDao.getGlossaryTerm(queryKey)?.toDomain()
            if (cached != null) {
                return@withContext Result.success(cached)
            }

            val seedPartial = SeedData.glossaryTerms.firstOrNull {
                it.term.contains(trimmed, ignoreCase = true) ||
                    it.shortDescription.contains(trimmed, ignoreCase = true)
            }
            if (seedPartial != null) {
                cacheDao.upsertGlossaryTerm(seedPartial.toCacheEntity(queryKey))
                return@withContext Result.success(seedPartial)
            }

            if (networkFailure != null) {
                return@withContext Result.failure(
                    IllegalStateException("Offline: could not fetch '$trimmed'. Check your connection.")
                )
            }

            Result.success(null)
        }
}
