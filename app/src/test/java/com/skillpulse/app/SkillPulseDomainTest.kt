package com.skillpulse.app

import com.skillpulse.app.data.fake.FakeCommunityRepository
import com.skillpulse.app.data.fake.FakeGlossaryRepository
import com.skillpulse.app.data.fake.FakeSkillRepository
import com.skillpulse.app.data.fake.FakeStudyPlanRepository
import com.skillpulse.app.data.fake.IntroQuizScorer
import com.skillpulse.app.data.fake.SeedData
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.CommentTargetType
import com.skillpulse.app.data.model.StudyItemType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class SkillPulseDomainTest {

    @Test
    fun introQuizScorer_returnsThreeRecommendedSkillsWeightedByAnswers() {
        val questions = SeedData.introQuizQuestions
        val answers = mapOf(
            questions[0].id to questions[0].options[0],
            questions[1].id to questions[1].options[0], // Android & coding (+4 Programming)
            questions[2].id to questions[2].options[1],
            questions[3].id to questions[3].options[2],
            questions[4].id to questions[4].options[0]  // Technical project (+3 Programming)
        )

        val picks = IntroQuizScorer.recommendSkills(answers, SeedData.skills)
        assertEquals(3, picks.size)
        assertEquals("skill_kotlin", picks.first().id)
    }

    @Test
    fun skillProgress_unlocksExerciseAfterRequiredLessonsAndMarksSkillLearned() = runTest {
        val repo = FakeSkillRepository()
        repo.resetForNewUser()
        repo.enrollSkill("skill_kotlin")

        val kotlinSkill = repo.getSkillById("skill_kotlin")!!
        val exercise = kotlinSkill.exercises.first()

        // Locked before lessons completed
        assertFalse(repo.enrolledProgress.value["skill_kotlin"]!!.isExerciseUnlocked(exercise))

        // Complete all 3 lessons
        repo.completeLesson("skill_kotlin", "kt_l1")
        repo.completeLesson("skill_kotlin", "kt_l2")
        assertFalse(repo.enrolledProgress.value["skill_kotlin"]!!.isExerciseUnlocked(exercise))

        repo.completeLesson("skill_kotlin", "kt_l3")
        val progressAfterLessons = repo.enrolledProgress.value["skill_kotlin"]!!
        assertTrue(progressAfterLessons.isExerciseUnlocked(exercise))
        assertEquals(75, progressAfterLessons.overallPercent(kotlinSkill))
        assertFalse(progressAfterLessons.isSkillLearned(kotlinSkill))

        // Score below 60% does not pass
        val failed = repo.submitExerciseResult("skill_kotlin", exercise.id, correctCount = 2, totalQuestions = 5)
        assertFalse(failed)
        assertFalse(repo.enrolledProgress.value["skill_kotlin"]!!.isSkillLearned(kotlinSkill))

        // Score >= 60% passes and reaches 100%
        val passed = repo.submitExerciseResult("skill_kotlin", exercise.id, correctCount = 4, totalQuestions = 5)
        assertTrue(passed)
        val finalProgress = repo.enrolledProgress.value["skill_kotlin"]!!
        assertEquals(100, finalProgress.overallPercent(kotlinSkill))
        assertTrue(finalProgress.isSkillLearned(kotlinSkill))
    }

    @Test
    fun studyPlanCrud_addsUpdatesAndDeletesSessions() = runTest {
        val repo = FakeStudyPlanRepository { SeedData.skills }
        val initialCount = repo.sessions.value.size
        val targetDate = LocalDate.now().plusDays(5)

        repo.addSession(
            skillId = "skill_sql",
            itemId = "sql_l2",
            itemTitle = "Lesson 2 - Keys & Table Relationships",
            itemType = StudyItemType.Lesson,
            durationMinutes = 16,
            date = targetDate,
            time = LocalTime.of(20, 0)
        )
        assertEquals(initialCount + 1, repo.sessions.value.size)

        val added = repo.sessions.value.first { it.date == targetDate }
        repo.updateSession(
            sessionId = added.id,
            skillId = "skill_sql",
            itemId = "sql_l3",
            itemTitle = "Lesson 3 - Aggregation & Grouping",
            itemType = StudyItemType.Lesson,
            durationMinutes = 15,
            date = targetDate,
            time = LocalTime.of(21, 0)
        )
        val updated = repo.sessions.value.first { it.id == added.id }
        assertEquals("Lesson 3 - Aggregation & Grouping", updated.itemTitle)
        assertEquals(LocalTime.of(21, 0), updated.time)

        repo.deleteSession(added.id)
        assertEquals(initialCount, repo.sessions.value.size)
    }

    @Test
    fun communityAndGlossary_supportCommentsRepliesBookmarksAndLookup() = runTest {
        val community = FakeCommunityRepository()
        val glossary = FakeGlossaryRepository()

        community.addComment(
            targetType = CommentTargetType.Skill,
            targetId = "skill_kotlin",
            targetTitle = "Kotlin Fundamentals",
            skillId = "skill_kotlin",
            lessonId = null,
            parentCommentId = null,
            userId = "uid_test",
            userName = "Test User",
            content = "Great null safety walkthrough"
        )
        val created = community.comments.value.first { it.userId == "uid_test" }
        community.updateComment(created.id, "Updated null safety walkthrough")
        assertEquals("Updated null safety walkthrough", community.comments.value.first { it.id == created.id }.content)
        community.deleteComment(created.id)
        assertTrue(community.comments.value.none { it.id == created.id })

        community.addOrUpdateBookmark(
            BookmarkNote(
                id = "bm_test",
                skillId = "skill_sql",
                skillTitle = "SQL & Data Analytics",
                badgeCode = "SQL",
                lessonId = "sql_l1",
                lessonTitle = "Lesson 1 - Filtering & Sorting Data",
                pageNumber = 2,
                totalPages = 3,
                note = "Always parameterize WHERE queries"
            )
        )
        assertTrue(community.bookmarks.value.any { it.id == "bm_test" })

        val termResult = glossary.lookupTerm("Wireframe")
        assertTrue(termResult.isSuccess)
        assertNotNull(termResult.getOrNull())
        assertEquals("Wireframe", termResult.getOrNull()!!.term)
    }
}
