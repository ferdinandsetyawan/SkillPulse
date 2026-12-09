package com.skillpulse.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillProgressDao {
    @Query("SELECT * FROM enrolled_skills ORDER BY updatedAtMillis DESC")
    fun observeEnrolledSkills(): Flow<List<EnrolledSkillEntity>>

    @Query("SELECT * FROM enrolled_skills WHERE skillId = :skillId LIMIT 1")
    suspend fun getEnrolledSkill(skillId: String): EnrolledSkillEntity?

    @Query("SELECT COUNT(*) FROM enrolled_skills")
    suspend fun countEnrolledSkills(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEnrolledSkill(entity: EnrolledSkillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEnrolledSkills(entities: List<EnrolledSkillEntity>)

    @Query("DELETE FROM enrolled_skills WHERE skillId = :skillId")
    suspend fun deleteEnrolledSkill(skillId: String)

    @Query("DELETE FROM enrolled_skills")
    suspend fun clearEnrolledSkills()

    @Query("SELECT * FROM recent_activities ORDER BY createdAtMillis DESC LIMIT 5")
    fun observeRecentActivities(): Flow<List<RecentActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentActivity(entity: RecentActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentActivities(entities: List<RecentActivityEntity>)

    @Query("DELETE FROM recent_activities WHERE itemId = :itemId")
    suspend fun deleteActivitiesByItemId(itemId: String)

    @Query("DELETE FROM recent_activities")
    suspend fun clearRecentActivities()
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY dateIso ASC, timeIso ASC")
    fun observeSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY dateIso ASC, timeIso ASC")
    suspend fun getAllSessions(): List<StudySessionEntity>

    @Query("SELECT COUNT(*) FROM study_sessions")
    suspend fun countSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSession(entity: StudySessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSessions(entities: List<StudySessionEntity>)

    @Query("DELETE FROM study_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM comments ORDER BY createdAtMillis DESC")
    fun observeComments(): Flow<List<CommentEntity>>

    @Query("SELECT COUNT(*) FROM comments")
    suspend fun countComments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertComment(entity: CommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertComments(entities: List<CommentEntity>)

    @Query("UPDATE comments SET content = :newContent, timestampLabel = :timestampLabel WHERE id = :commentId")
    suspend fun updateComment(commentId: String, newContent: String, timestampLabel: String)

    @Query("DELETE FROM comments WHERE id = :commentId OR parentCommentId = :commentId")
    suspend fun deleteCommentTree(commentId: String)

    @Query("SELECT * FROM bookmarks ORDER BY updatedAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM bookmarks")
    suspend fun countBookmarks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(entity: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmarks(entities: List<BookmarkEntity>)

    @Query("UPDATE bookmarks SET note = :newNote, updatedAtMillis = :updatedAtMillis WHERE id = :bookmarkId")
    suspend fun updateBookmarkNote(bookmarkId: String, newNote: String, updatedAtMillis: Long)

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: String)

    @Query("SELECT * FROM reports ORDER BY createdAtMillis DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReport(entity: ReportEntity)
}

@Dao
interface CacheDao {
    @Query("SELECT * FROM glossary_cache WHERE queryKey = :queryKey LIMIT 1")
    suspend fun getGlossaryTerm(queryKey: String): GlossaryCacheEntity?

    @Query("SELECT term FROM glossary_cache ORDER BY cachedAtMillis DESC LIMIT 6")
    fun observeRecentGlossaryTerms(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlossaryTerm(entity: GlossaryCacheEntity)

    @Query("SELECT * FROM article_cache WHERE tagKey = :tagKey ORDER BY cachedAtMillis DESC")
    suspend fun getArticlesByTag(tagKey: String): List<ArticleCacheEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticles(entities: List<ArticleCacheEntity>)

    @Query("DELETE FROM article_cache WHERE tagKey = :tagKey")
    suspend fun deleteArticlesByTag(tagKey: String)
}
