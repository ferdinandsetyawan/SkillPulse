package com.skillpulse.app.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.skillpulse.app.data.model.Skill
import com.skillpulse.app.data.model.StudyItemType
import com.skillpulse.app.data.model.StudySession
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
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreStudyPlanRepository(
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository,
    private val skillProvider: () -> List<Skill>
) : StudyPlanRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private fun sessionsCollection(uid: String) =
        firestore.collection("users").document(uid).collection("studySessions")

    override val sessions: StateFlow<List<StudySession>> =
        authRepository.currentUser
            .map { it?.uid }
            .distinctUntilChanged()
            .flatMapLatest { uid ->
                if (uid == null) flowOf(emptyList()) else observe(uid)
            }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private fun observe(uid: String) = callbackFlow<List<StudySession>> {
        val registration = sessionsCollection(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val list = snapshot.documents.mapNotNull { doc ->
                runCatching {
                    StudySession(
                        id = doc.id,
                        skillId = doc.getString("skillId") ?: return@runCatching null,
                        skillTitle = doc.getString("skillTitle") ?: "Skill",
                        itemId = doc.getString("itemId") ?: "",
                        itemTitle = doc.getString("itemTitle") ?: "",
                        itemType = StudyItemType.valueOf(doc.getString("itemType") ?: "Lesson"),
                        durationMinutes = (doc.getLong("durationMinutes") ?: 0L).toInt(),
                        date = LocalDate.parse(doc.getString("date")),
                        time = LocalTime.parse(doc.getString("time"))
                    )
                }.getOrNull()
            }.sortedWith(compareBy<StudySession> { it.date }.thenBy { it.time })
            trySend(list)
        }
        awaitClose { registration.remove() }
    }

    private fun toMap(
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    ): Map<String, Any> {
        val skillTitle = skillProvider().firstOrNull { it.id == skillId }?.title ?: "Skill"
        return mapOf(
            "skillId" to skillId,
            "skillTitle" to skillTitle,
            "itemId" to itemId,
            "itemTitle" to itemTitle,
            "itemType" to itemType.name,
            "durationMinutes" to durationMinutes,
            "date" to date.toString(),
            "time" to time.toString()
        )
    }

    override suspend fun addSession(
        skillId: String,
        itemId: String,
        itemTitle: String,
        itemType: StudyItemType,
        durationMinutes: Int,
        date: LocalDate,
        time: LocalTime
    ) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val id = "ss_${UUID.randomUUID().toString().take(8)}"
        safeAwait("addSession") {
            sessionsCollection(uid).document(id)
                .set(toMap(skillId, itemId, itemTitle, itemType, durationMinutes, date, time))
                .await()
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
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("updateSession") {
            sessionsCollection(uid).document(sessionId)
                .set(toMap(skillId, itemId, itemTitle, itemType, durationMinutes, date, time))
                .await()
        }
    }

    override suspend fun deleteSession(sessionId: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("deleteSession") {
            sessionsCollection(uid).document(sessionId).delete().await()
        }
    }

    private suspend inline fun safeAwait(op: String, block: () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Firestore study plan $op failed", e)
        }
    }

    private companion object {
        const val TAG = "FirestoreStudyPlanRepo"
    }
}
