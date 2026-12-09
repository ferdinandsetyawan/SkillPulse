package com.skillpulse.app.data.local.db

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.skillpulse.app.data.model.Article
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.model.GlossaryTerm
import com.skillpulse.app.data.model.RecentActivity
import com.skillpulse.app.data.model.ReportItem
import com.skillpulse.app.data.model.StudyItemType
import com.skillpulse.app.data.model.StudySession
import java.time.LocalDate
import java.time.LocalTime

object EntityMappers {
    private val gson = Gson()
    private val stringSetType = object : TypeToken<Set<String>>() {}.type
    private val stringIntMapType = object : TypeToken<Map<String, Int>>() {}.type

    fun EnrolledSkillProgress.toEntity(updatedAtMillis: Long = System.currentTimeMillis()): EnrolledSkillEntity =
        EnrolledSkillEntity(
            skillId = skillId,
            completedLessonIdsJson = gson.toJson(completedLessonIds),
            passedExerciseIdsJson = gson.toJson(passedExerciseIds),
            exerciseBestScoresJson = gson.toJson(exerciseBestScores),
            lessonCurrentPageJson = gson.toJson(lessonCurrentPage),
            updatedAtMillis = updatedAtMillis
        )

    fun EnrolledSkillEntity.toDomain(): EnrolledSkillProgress = EnrolledSkillProgress(
        skillId = skillId,
        completedLessonIds = decodeStringSet(completedLessonIdsJson),
        passedExerciseIds = decodeStringSet(passedExerciseIdsJson),
        exerciseBestScores = decodeStringIntMap(exerciseBestScoresJson),
        lessonCurrentPage = decodeStringIntMap(lessonCurrentPageJson)
    )

    fun RecentActivity.toEntity(createdAtMillis: Long = System.currentTimeMillis()): RecentActivityEntity =
        RecentActivityEntity(
            id = id,
            skillId = skillId,
            skillTitle = skillTitle,
            itemId = itemId,
            itemTitle = itemTitle,
            itemType = itemType.name,
            completedLabel = completedLabel,
            createdAtMillis = createdAtMillis
        )

    fun RecentActivityEntity.toDomain(): RecentActivity = RecentActivity(
        id = id,
        skillId = skillId,
        skillTitle = skillTitle,
        itemId = itemId,
        itemTitle = itemTitle,
        itemType = runCatching { StudyItemType.valueOf(itemType) }.getOrDefault(StudyItemType.Lesson),
        completedLabel = completedLabel
    )

    fun StudySession.toEntity(): StudySessionEntity = StudySessionEntity(
        id = id,
        skillId = skillId,
        skillTitle = skillTitle,
        itemId = itemId,
        itemTitle = itemTitle,
        itemType = itemType.name,
        durationMinutes = durationMinutes,
        dateIso = date.toString(),
        timeIso = time.toString()
    )

    fun StudySessionEntity.toDomain(): StudySession = StudySession(
        id = id,
        skillId = skillId,
        skillTitle = skillTitle,
        itemId = itemId,
        itemTitle = itemTitle,
        itemType = runCatching { StudyItemType.valueOf(itemType) }.getOrDefault(StudyItemType.Lesson),
        durationMinutes = durationMinutes,
        date = runCatching { LocalDate.parse(dateIso) }.getOrDefault(LocalDate.now()),
        time = runCatching { LocalTime.parse(timeIso) }.getOrDefault(LocalTime.of(9, 0))
    )

    fun Comment.toEntity(createdAtMillis: Long = System.currentTimeMillis()): CommentEntity = CommentEntity(
        id = id,
        targetType = targetType.name,
        targetId = targetId,
        targetTitle = targetTitle,
        parentCommentId = parentCommentId,
        userId = userId,
        userName = userName,
        content = content,
        timestampLabel = timestampLabel,
        skillId = skillId,
        lessonId = lessonId,
        createdAtMillis = createdAtMillis
    )

    fun CommentEntity.toDomain(): Comment = Comment(
        id = id,
        targetType = runCatching { CommentTargetType.valueOf(targetType) }.getOrDefault(CommentTargetType.Skill),
        targetId = targetId,
        targetTitle = targetTitle,
        parentCommentId = parentCommentId,
        userId = userId,
        userName = userName,
        content = content,
        timestampLabel = timestampLabel,
        skillId = skillId,
        lessonId = lessonId
    )

    fun BookmarkNote.toEntity(updatedAtMillis: Long = System.currentTimeMillis()): BookmarkEntity =
        BookmarkEntity(
            id = id,
            skillId = skillId,
            skillTitle = skillTitle,
            badgeCode = badgeCode,
            lessonId = lessonId,
            lessonTitle = lessonTitle,
            pageNumber = pageNumber,
            totalPages = totalPages,
            note = note,
            isGlossaryTerm = isGlossaryTerm,
            updatedAtMillis = updatedAtMillis
        )

    fun BookmarkEntity.toDomain(): BookmarkNote = BookmarkNote(
        id = id,
        skillId = skillId,
        skillTitle = skillTitle,
        badgeCode = badgeCode,
        lessonId = lessonId,
        lessonTitle = lessonTitle,
        pageNumber = pageNumber,
        totalPages = totalPages,
        note = note,
        isGlossaryTerm = isGlossaryTerm
    )

    fun ReportItem.toEntity(createdAtMillis: Long = System.currentTimeMillis()): ReportEntity =
        ReportEntity(
            id = id,
            reporterId = reporterId,
            targetType = targetType,
            targetId = targetId,
            locationLabel = locationLabel,
            message = message,
            createdAtLabel = createdAtLabel,
            createdAtMillis = createdAtMillis
        )

    fun ReportEntity.toDomain(): ReportItem = ReportItem(
        id = id,
        reporterId = reporterId,
        targetType = targetType,
        targetId = targetId,
        locationLabel = locationLabel,
        message = message,
        createdAtLabel = createdAtLabel
    )

    fun GlossaryTerm.toCacheEntity(
        queryKey: String,
        cachedAtMillis: Long = System.currentTimeMillis()
    ): GlossaryCacheEntity = GlossaryCacheEntity(
        queryKey = queryKey,
        term = term,
        phonetic = phonetic,
        partOfSpeech = partOfSpeech,
        shortDescription = shortDescription,
        definition = definition,
        example = example,
        sourceLabel = sourceLabel,
        referenceUrl = referenceUrl,
        cachedAtMillis = cachedAtMillis
    )

    fun GlossaryCacheEntity.toDomain(): GlossaryTerm = GlossaryTerm(
        term = term,
        phonetic = phonetic,
        partOfSpeech = partOfSpeech,
        shortDescription = shortDescription,
        definition = definition,
        example = example,
        sourceLabel = sourceLabel,
        referenceUrl = referenceUrl
    )

    fun Article.toCacheEntity(
        tagKey: String,
        cachedAtMillis: Long = System.currentTimeMillis()
    ): ArticleCacheEntity = ArticleCacheEntity(
        id = "${tagKey}_$id",
        tagKey = tagKey,
        title = title,
        author = author,
        readingMinutes = readingMinutes,
        url = url,
        cachedAtMillis = cachedAtMillis
    )

    fun ArticleCacheEntity.toDomain(): Article = Article(
        id = id,
        title = title,
        author = author,
        readingMinutes = readingMinutes,
        tag = tagKey,
        url = url
    )

    private fun decodeStringSet(json: String): Set<String> =
        runCatching { gson.fromJson<Set<String>>(json, stringSetType) ?: emptySet() }
            .getOrDefault(emptySet())

    private fun decodeStringIntMap(json: String): Map<String, Int> =
        runCatching { gson.fromJson<Map<String, Int>>(json, stringIntMapType) ?: emptyMap() }
            .getOrDefault(emptyMap())
}
