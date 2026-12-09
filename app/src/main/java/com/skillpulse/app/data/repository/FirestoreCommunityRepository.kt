package com.skillpulse.app.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.ReportItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreCommunityRepository(
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository
) : CommunityRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val uidFlow = authRepository.currentUser.map { it?.uid }.distinctUntilChanged()

    private fun userDoc(uid: String) = firestore.collection("users").document(uid)
    private fun commentsCol() = firestore.collection("comments")

    override val comments: StateFlow<List<Comment>> = uidFlow
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else observeComments() }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override val bookmarks: StateFlow<List<BookmarkNote>> = uidFlow
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else observeBookmarks(uid) }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override val reports: StateFlow<List<ReportItem>> = uidFlow
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else observeReports(uid) }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private fun observeComments() = callbackFlow<List<Comment>> {
        val reg = commentsCol()
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(COMMENT_FETCH_LIMIT)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val all = snap.documents.mapNotNull { doc ->
                    runCatching {
                        val edited = doc.getLong("editedAt")
                        val base = ageLabel(doc.getLong("createdAt") ?: 0L)
                        Comment(
                            id = doc.id,
                            targetType = CommentTargetType.valueOf(doc.getString("targetType") ?: "Skill"),
                            targetId = doc.getString("targetId") ?: "",
                            targetTitle = doc.getString("targetTitle") ?: "",
                            parentCommentId = doc.getString("parentCommentId"),
                            userId = doc.getString("userId") ?: "",
                            userName = doc.getString("userName") ?: "User",
                            content = doc.getString("content") ?: "",
                            timestampLabel = if (edited != null) "Edited ${ageLabel(edited).lowercase()}" else base,
                            skillId = doc.getString("skillId") ?: "",
                            lessonId = doc.getString("lessonId")
                        )
                    }.getOrNull()
                }
                val ids = all.map { it.id }.toSet()
                trySend(all.filter { it.parentCommentId == null || it.parentCommentId in ids })
            }
        awaitClose { reg.remove() }
    }

    private fun observeBookmarks(uid: String) = callbackFlow<List<BookmarkNote>> {
        val reg = userDoc(uid).collection("bookmarks")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    runCatching {
                        BookmarkNote(
                            id = doc.id,
                            skillId = doc.getString("skillId") ?: "",
                            skillTitle = doc.getString("skillTitle") ?: "",
                            badgeCode = doc.getString("badgeCode") ?: "",
                            lessonId = doc.getString("lessonId"),
                            lessonTitle = doc.getString("lessonTitle") ?: "",
                            pageNumber = doc.getLong("pageNumber")?.toInt(),
                            totalPages = doc.getLong("totalPages")?.toInt(),
                            note = doc.getString("note") ?: "",
                            isGlossaryTerm = doc.getBoolean("isGlossaryTerm") ?: false
                        )
                    }.getOrNull()
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    private fun observeReports(uid: String) = callbackFlow<List<ReportItem>> {
        val reg = userDoc(uid).collection("reports")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.map { doc ->
                    ReportItem(
                        id = doc.id,
                        reporterId = doc.getString("reporterId") ?: "",
                        targetType = doc.getString("targetType") ?: "",
                        targetId = doc.getString("targetId") ?: "",
                        locationLabel = doc.getString("locationLabel") ?: "",
                        message = doc.getString("message") ?: "",
                        createdAtLabel = ageLabel(doc.getLong("createdAt") ?: 0L)
                    )
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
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
    ) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val id = "c_${UUID.randomUUID().toString().take(8)}"
        safeAwait("addComment") {
            commentsCol().document(id).set(
                mapOf<String, Any?>(
                    "targetType" to targetType.name,
                    "targetId" to targetId,
                    "targetTitle" to targetTitle,
                    "skillId" to skillId,
                    "lessonId" to lessonId,
                    "parentCommentId" to parentCommentId,
                    "userId" to uid,
                    "userName" to userName,
                    "content" to content.trim(),
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    override suspend fun updateComment(commentId: String, newContent: String) {
        safeAwait("updateComment") {
            commentsCol().document(commentId).update(
                mapOf<String, Any>(
                    "content" to newContent.trim(),
                    "editedAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    override suspend fun deleteComment(commentId: String) {
        safeAwait("deleteComment") {
            val childReplies = commentsCol()
                .whereEqualTo("parentCommentId", commentId)
                .get()
                .await()
            val batch = firestore.batch()
            batch.delete(commentsCol().document(commentId))
            childReplies.documents.forEach { replyDoc -> batch.delete(replyDoc.reference) }
            batch.commit().await()
        }
    }

    override suspend fun addOrUpdateBookmark(bookmark: BookmarkNote) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("addOrUpdateBookmark") {
            userDoc(uid).collection("bookmarks").document(bookmark.id).set(
                mapOf<String, Any?>(
                    "skillId" to bookmark.skillId,
                    "skillTitle" to bookmark.skillTitle,
                    "badgeCode" to bookmark.badgeCode,
                    "lessonId" to bookmark.lessonId,
                    "lessonTitle" to bookmark.lessonTitle,
                    "pageNumber" to bookmark.pageNumber,
                    "totalPages" to bookmark.totalPages,
                    "note" to bookmark.note,
                    "isGlossaryTerm" to bookmark.isGlossaryTerm,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    override suspend fun updateBookmarkNote(bookmarkId: String, newNote: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("updateBookmarkNote") {
            userDoc(uid).collection("bookmarks").document(bookmarkId)
                .update("note", newNote.trim())
                .await()
        }
    }

    override suspend fun deleteBookmark(bookmarkId: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("deleteBookmark") {
            userDoc(uid).collection("bookmarks").document(bookmarkId).delete().await()
        }
    }

    override suspend fun submitReport(
        reporterId: String,
        targetType: String,
        targetId: String,
        locationLabel: String,
        message: String
    ) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val id = "rep_${UUID.randomUUID().toString().take(8)}"
        safeAwait("submitReport") {
            userDoc(uid).collection("reports").document(id).set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to targetType,
                    "targetId" to targetId,
                    "locationLabel" to locationLabel,
                    "message" to message.trim(),
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
        }
    }

    private suspend inline fun safeAwait(op: String, block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firestore community $op failed", e)
        }
    }

    private fun ageLabel(at: Long): String {
        val minutes = ((System.currentTimeMillis() - at) / 60_000L).coerceAtLeast(0)
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            minutes < 1440 -> "${minutes / 60}h ago"
            else -> "${minutes / 1440}d ago"
        }
    }

    private companion object {
        const val TAG = "FirestoreCommunityRepo"
        const val COMMENT_FETCH_LIMIT = 100L
    }
}
