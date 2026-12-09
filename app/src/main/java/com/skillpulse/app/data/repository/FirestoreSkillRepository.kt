package com.skillpulse.app.data.repository

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.model.RecentActivity
import com.skillpulse.app.data.model.StudyItemType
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

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreSkillRepository(
    private val delegate: SkillRepository,
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository
) : SkillRepository by delegate {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val uidFlow = authRepository.currentUser.map { it?.uid }.distinctUntilChanged()

    private fun userDoc(uid: String) = firestore.collection("users").document(uid)

    override val enrolledProgress: StateFlow<Map<String, EnrolledSkillProgress>> = uidFlow
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyMap()) else observeProgress(uid)
        }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    override val recentActivities: StateFlow<List<RecentActivity>> = uidFlow
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else observeActivities(uid)
        }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private fun observeProgress(uid: String) = callbackFlow<Map<String, EnrolledSkillProgress>> {
        val reg = userDoc(uid).collection("progress").addSnapshotListener { snap, err ->
            if (err != null || snap == null) return@addSnapshotListener
            val result = snap.documents.associate { doc ->
                doc.id to EnrolledSkillProgress(
                    skillId = doc.id,
                    completedLessonIds = stringList(doc.get("completedLessonIds")).toSet(),
                    passedExerciseIds = stringList(doc.get("passedExerciseIds")).toSet(),
                    exerciseBestScores = intMap(doc.get("exerciseBestScores")),
                    lessonCurrentPage = intMap(doc.get("lessonCurrentPage"))
                )
            }
            trySend(result)
        }
        awaitClose { reg.remove() }
    }

    private fun observeActivities(uid: String) = callbackFlow<List<RecentActivity>> {
        val reg = userDoc(uid).collection("activities")
            .orderBy("completedAt", Query.Direction.DESCENDING)
            .limit(5)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null) return@addSnapshotListener
                val list = snap.documents.mapNotNull { doc ->
                    runCatching {
                        val type = StudyItemType.valueOf(doc.getString("itemType") ?: "Lesson")
                        RecentActivity(
                            id = doc.id,
                            skillId = doc.getString("skillId") ?: "",
                            skillTitle = doc.getString("skillTitle") ?: "",
                            itemId = doc.getString("itemId") ?: doc.id,
                            itemTitle = doc.getString("itemTitle") ?: "",
                            itemType = type,
                            completedLabel = ageLabel(type, doc.getLong("completedAt") ?: 0L)
                        )
                    }.getOrNull()
                }
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    override suspend fun enrollSkill(skillId: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        if (enrolledProgress.value.containsKey(skillId)) return
        safeAwait("enrollSkill") {
            userDoc(uid).collection("progress").document(skillId)
                .set(mapOf("skillId" to skillId), SetOptions.merge())
                .await()
        }
    }

    override suspend fun removeSkill(skillId: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("removeSkill") {
            userDoc(uid).collection("progress").document(skillId).delete().await()
        }
    }

    override suspend fun updateLessonPage(skillId: String, lessonId: String, pageNumber: Int) {
        val uid = authRepository.currentUser.value?.uid ?: return
        safeAwait("updateLessonPage") {
            userDoc(uid).collection("progress").document(skillId).set(
                mapOf(
                    "skillId" to skillId,
                    "lessonCurrentPage" to mapOf(lessonId to pageNumber)
                ),
                SetOptions.merge()
            ).await()
        }
    }

    override suspend fun completeLesson(skillId: String, lessonId: String) {
        val uid = authRepository.currentUser.value?.uid ?: return
        val skill = delegate.getSkillById(skillId) ?: return
        val lesson = skill.lessons.firstOrNull { it.id == lessonId } ?: return

        safeAwait("completeLesson") {
            userDoc(uid).collection("progress").document(skillId).set(
                mapOf(
                    "skillId" to skillId,
                    "completedLessonIds" to FieldValue.arrayUnion(lessonId),
                    "lessonCurrentPage" to mapOf(lessonId to lesson.pages.size)
                ),
                SetOptions.merge()
            ).await()
        }
        writeActivity(uid, skill.id, skill.title, lesson.id, lesson.title, StudyItemType.Lesson)
    }

    override suspend fun submitExerciseResult(
        skillId: String,
        exerciseId: String,
        correctCount: Int,
        totalQuestions: Int
    ): Boolean {
        val uid = authRepository.currentUser.value?.uid ?: return false
        val skill = delegate.getSkillById(skillId) ?: return false
        val exercise = skill.exercises.firstOrNull { it.id == exerciseId } ?: return false
        val percent = if (totalQuestions > 0) ((correctCount * 100f) / totalQuestions).toInt() else 0
        val passed = percent >= 60

        val prevBest = enrolledProgress.value[skillId]?.exerciseBestScores?.get(exerciseId) ?: 0
        val data = mutableMapOf<String, Any>(
            "skillId" to skillId,
            "exerciseBestScores" to mapOf(exerciseId to maxOf(prevBest, percent))
        )
        if (passed) data["passedExerciseIds"] = FieldValue.arrayUnion(exerciseId)

        safeAwait("submitExerciseResult") {
            userDoc(uid).collection("progress").document(skillId).set(data, SetOptions.merge()).await()
        }

        if (passed) {
            writeActivity(
                uid, skill.id, skill.title, exercise.id,
                "${exercise.title} ($percent%)", StudyItemType.Exercise
            )
        }
        return passed
    }

    private suspend fun writeActivity(
        uid: String,
        skillId: String,
        skillTitle: String,
        itemId: String,
        itemTitle: String,
        type: StudyItemType
    ) {
        safeAwait("writeActivity") {
            userDoc(uid).collection("activities").document(itemId).set(
                mapOf(
                    "skillId" to skillId,
                    "skillTitle" to skillTitle,
                    "itemId" to itemId,
                    "itemTitle" to itemTitle,
                    "itemType" to type.name,
                    "completedAt" to System.currentTimeMillis()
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
            Log.w(TAG, "Firestore operation $op failed", e)
        }
    }

    private fun stringList(value: Any?): List<String> =
        (value as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()

    private fun intMap(value: Any?): Map<String, Int> = (value as? Map<*, *>)?.entries
        ?.associate { it.key.toString() to ((it.value as? Number)?.toInt() ?: 0) }
        .orEmpty()

    private fun ageLabel(type: StudyItemType, at: Long): String {
        val verb = if (type == StudyItemType.Lesson) "Completed" else "Passed"
        val minutes = ((System.currentTimeMillis() - at) / 60_000L).coerceAtLeast(0)
        return when {
            minutes < 1 -> "$verb just now"
            minutes < 60 -> "$verb ${minutes}m ago"
            minutes < 1440 -> "$verb ${minutes / 60}h ago"
            else -> "$verb ${minutes / 1440}d ago"
        }
    }

    private companion object {
        const val TAG = "FirestoreSkillRepo"
    }
}
