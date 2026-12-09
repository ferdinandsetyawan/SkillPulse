package com.skillpulse.app.data.model

import java.time.LocalDate
import java.time.LocalTime

enum class SkillCategory(val label: String) {
    Programming("Programming"),
    UiUxDesign("UI/UX Design"),
    DataAi("Data & AI"),
    CareerSoftSkills("Career & Soft Skills")
}

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val onboardingCompleted: Boolean = false,
    val recommendedSkillIds: List<String> = emptyList()
)

data class LessonPage(
    val pageNumber: Int,
    val subtopic: String,
    val summaryPoint: String,
    val body: String,
    val keyTerms: List<String>
)

data class Lesson(
    val id: String,
    val skillId: String,
    val order: Int,
    val title: String,
    val topic: String,
    val durationMinutes: Int,
    val pages: List<LessonPage>
)

data class ExerciseQuestion(
    val id: String,
    val title: String,
    val scenario: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class Exercise(
    val id: String,
    val skillId: String,
    val order: Int,
    val title: String,
    val durationMinutes: Int,
    val requiredLessonIds: List<String>,
    val questions: List<ExerciseQuestion>
)

data class Skill(
    val id: String,
    val title: String,
    val badgeCode: String,
    val category: SkillCategory,
    val description: String,
    val isTrending: Boolean,
    val articleTag: String,
    val glossaryTerms: List<String>,
    val lessons: List<Lesson>,
    val exercises: List<Exercise>
) {
    val totalItems: Int get() = lessons.size + exercises.size
}

data class EnrolledSkillProgress(
    val skillId: String,
    val completedLessonIds: Set<String> = emptySet(),
    val passedExerciseIds: Set<String> = emptySet(),
    val exerciseBestScores: Map<String, Int> = emptyMap(),
    val lessonCurrentPage: Map<String, Int> = emptyMap()
) {
    fun completedCount(skill: Skill): Int =
        completedLessonIds.count { id -> skill.lessons.any { it.id == id } } +
            passedExerciseIds.count { id -> skill.exercises.any { it.id == id } }

    fun overallPercent(skill: Skill): Int {
        val total = skill.totalItems
        if (total == 0) return 0
        return ((completedCount(skill) * 100f) / total).toInt().coerceIn(0, 100)
    }

    fun isSkillLearned(skill: Skill): Boolean =
        skill.totalItems > 0 && completedCount(skill) >= skill.totalItems

    fun isExerciseUnlocked(exercise: Exercise): Boolean =
        exercise.requiredLessonIds.all { it in completedLessonIds }
}

enum class StudyItemType {
    Lesson,
    Exercise
}

data class StudySession(
    val id: String,
    val skillId: String,
    val skillTitle: String,
    val itemId: String,
    val itemTitle: String,
    val itemType: StudyItemType,
    val durationMinutes: Int,
    val date: LocalDate,
    val time: LocalTime
)

data class RecentActivity(
    val id: String,
    val skillId: String,
    val skillTitle: String,
    val itemId: String,
    val itemTitle: String,
    val itemType: StudyItemType,
    val completedLabel: String
)

enum class CommentTargetType {
    Skill,
    Lesson
}

data class Comment(
    val id: String,
    val targetType: CommentTargetType,
    val targetId: String,
    val targetTitle: String,
    val parentCommentId: String? = null,
    val userId: String,
    val userName: String,
    val content: String,
    val timestampLabel: String,
    val skillId: String,
    val lessonId: String? = null
)

data class BookmarkNote(
    val id: String,
    val skillId: String,
    val skillTitle: String,
    val badgeCode: String,
    val lessonId: String?,
    val lessonTitle: String,
    val pageNumber: Int?,
    val totalPages: Int?,
    val note: String,
    val isGlossaryTerm: Boolean = false
) {
    companion object {
        fun glossaryId(term: String): String {
            val slug = term.trim()
                .lowercase()
                .replace(Regex("[^a-z0-9_]+"), "_")
                .trim('_')
                .ifEmpty { "term" }
            return ("bm_term_$slug").take(64)
        }
    }
}

data class ReportItem(
    val id: String,
    val reporterId: String,
    val targetType: String,
    val targetId: String,
    val locationLabel: String,
    val message: String,
    val createdAtLabel: String
)

data class GlossaryTerm(
    val term: String,
    val phonetic: String?,
    val partOfSpeech: String?,
    val shortDescription: String,
    val definition: String,
    val example: String?,
    val sourceLabel: String,
    val referenceUrl: String
)

data class Article(
    val id: String,
    val title: String,
    val author: String,
    val readingMinutes: Int,
    val tag: String,
    val url: String
)

data class IntroQuizOption(
    val id: String,
    val text: String,
    val categoryWeights: Map<SkillCategory, Int>
)

data class IntroQuizQuestion(
    val id: String,
    val number: Int,
    val prompt: String,
    val options: List<IntroQuizOption>
)
