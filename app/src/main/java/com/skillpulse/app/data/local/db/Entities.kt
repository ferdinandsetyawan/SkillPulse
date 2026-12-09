package com.skillpulse.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enrolled_skills")
data class EnrolledSkillEntity(
    @PrimaryKey val skillId: String,
    val completedLessonIdsJson: String,
    val passedExerciseIdsJson: String,
    val exerciseBestScoresJson: String,
    val lessonCurrentPageJson: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "recent_activities")
data class RecentActivityEntity(
    @PrimaryKey val id: String,
    val skillId: String,
    val skillTitle: String,
    val itemId: String,
    val itemTitle: String,
    val itemType: String,
    val completedLabel: String,
    val createdAtMillis: Long
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val skillId: String,
    val skillTitle: String,
    val itemId: String,
    val itemTitle: String,
    val itemType: String,
    val durationMinutes: Int,
    val dateIso: String,
    val timeIso: String
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val targetType: String,
    val targetId: String,
    val targetTitle: String,
    val parentCommentId: String?,
    val userId: String,
    val userName: String,
    val content: String,
    val timestampLabel: String,
    val skillId: String,
    val lessonId: String?,
    val createdAtMillis: Long
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val skillId: String,
    val skillTitle: String,
    val badgeCode: String,
    val lessonId: String?,
    val lessonTitle: String,
    val pageNumber: Int?,
    val totalPages: Int?,
    val note: String,
    val isGlossaryTerm: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val reporterId: String,
    val targetType: String,
    val targetId: String,
    val locationLabel: String,
    val message: String,
    val createdAtLabel: String,
    val createdAtMillis: Long
)

@Entity(tableName = "glossary_cache")
data class GlossaryCacheEntity(
    @PrimaryKey val queryKey: String,
    val term: String,
    val phonetic: String?,
    val partOfSpeech: String?,
    val shortDescription: String,
    val definition: String,
    val example: String?,
    val sourceLabel: String,
    val referenceUrl: String,
    val cachedAtMillis: Long
)

@Entity(tableName = "article_cache")
data class ArticleCacheEntity(
    @PrimaryKey val id: String,
    val tagKey: String,
    val title: String,
    val author: String,
    val readingMinutes: Int,
    val url: String,
    val cachedAtMillis: Long
)
