package com.skillpulse.app

import com.skillpulse.app.data.local.db.EntityMappers.toDomain
import com.skillpulse.app.data.local.db.EntityMappers.toEntity
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.EnrolledSkillProgress
import com.skillpulse.app.data.remote.DevToArticleDto
import com.skillpulse.app.data.remote.DevToAuthorDto
import com.skillpulse.app.data.remote.DictionaryDefinitionDto
import com.skillpulse.app.data.remote.DictionaryEntryDto
import com.skillpulse.app.data.remote.DictionaryMeaningDto
import com.skillpulse.app.data.remote.RemoteApiMappers.toArticle
import com.skillpulse.app.data.remote.RemoteApiMappers.toGlossaryTerm
import com.skillpulse.app.data.remote.WikipediaSummaryDto
import com.skillpulse.app.data.remote.firebase.UserProfileFields
import com.skillpulse.app.data.remote.firebase.decodeSkillIds
import com.skillpulse.app.data.remote.firebase.encodeSkillIds
import com.skillpulse.app.data.remote.firebase.friendlyAuthMessage
import com.skillpulse.app.data.remote.firebase.newUserDocument
import com.skillpulse.app.data.remote.firebase.profileFromFields
import com.skillpulse.app.notifications.StudyReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class BackendLocalHelpersTest {

    @Test
    fun enrolledSkillEntityMapper_roundTripsJsonCollectionsCleanly() {
        val original = EnrolledSkillProgress(
            skillId = "skill_kotlin",
            completedLessonIds = setOf("les_kt_1", "les_kt_2"),
            passedExerciseIds = setOf("ex_kt_1"),
            exerciseBestScores = mapOf("ex_kt_1" to 90),
            lessonCurrentPage = mapOf("les_kt_1" to 3, "les_kt_2" to 2)
        )

        val restored = original.toEntity(updatedAtMillis = 123456L).toDomain()

        assertEquals(original, restored)
    }

    @Test
    fun remoteApiMappers_convertDictionaryWikipediaAndDevToDtos() {
        val dictDto = DictionaryEntryDto(
            word = "coroutine",
            phonetic = "/ˈkɒr.uː.tiːn/",
            meanings = listOf(
                DictionaryMeaningDto(
                    partOfSpeech = "noun",
                    definitions = listOf(
                        DictionaryDefinitionDto(
                            definition = "A cooperative multitasking routine that suspends execution.",
                            example = "Kotlin uses coroutines for async calls."
                        )
                    )
                )
            )
        )
        val term = dictDto.toGlossaryTerm("coroutine")
        assertNotNull(term)
        assertEquals("Coroutine", term!!.term)
        assertEquals("Free Dictionary API", term.sourceLabel)

        val wikiTerm = WikipediaSummaryDto(
            title = "Wireframe",
            description = "Visual guide representing skeletal framework",
            extract = "A website wireframe is a visual guide used in interface design."
        ).toGlossaryTerm("wireframe")
        assertNotNull(wikiTerm)
        assertEquals("Wikipedia Summary API", wikiTerm!!.sourceLabel)

        val article = DevToArticleDto(
            id = 42L,
            title = "Kotlin Coroutines in Practice",
            url = "https://dev.to/example/kotlin-coroutines",
            readingTimeMinutes = 6,
            user = DevToAuthorDto(name = "Andi"),
            tagList = listOf("kotlin", "android")
        ).toArticle("kotlin")
        assertNotNull(article)
        assertEquals("devto_42", article!!.id)
        assertEquals("Andi", article.author)
    }

    @Test
    fun reminderScheduler_computesLeadDelayOrReturnsNullForPastSessions() {
        val zone = ZoneId.of("Asia/Jakarta")
        val date = LocalDate.of(2026, 12, 5)
        val time = LocalTime.of(19, 30)
        val sessionEpoch = LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()

        // 30 minutes before session -> 20 minutes delay (fires 10 minutes before session)
        val delayFar = StudyReminderScheduler.computeReminderDelayMillis(
            date = date,
            time = time,
            nowMillis = sessionEpoch - (30L * 60L * 1000L),
            zoneId = zone
        )
        assertEquals(20L * 60L * 1000L, delayFar)

        // 5 minutes before session -> immediate (0ms delay)
        val delayNear = StudyReminderScheduler.computeReminderDelayMillis(
            date = date,
            time = time,
            nowMillis = sessionEpoch - (5L * 60L * 1000L),
            zoneId = zone
        )
        assertEquals(0L, delayNear)

        // Session already in the past -> null (no notification scheduled)
        val delayPast = StudyReminderScheduler.computeReminderDelayMillis(
            date = date,
            time = time,
            nowMillis = sessionEpoch + 1000L,
            zoneId = zone
        )
        assertNull(delayPast)
    }

    @Test
    fun userProfileMapper_buildsDefaultsEncodesAndDecodesSkillIds() {
        val newDoc = newUserDocument("Budianto", "budi@skillpulse.app")
        assertEquals("Budianto", newDoc[UserProfileFields.NAME])
        assertEquals("budi@skillpulse.app", newDoc[UserProfileFields.EMAIL])
        assertEquals(false, newDoc[UserProfileFields.ONBOARDING_COMPLETED])

        val profile = profileFromFields(
            uid = "uid_123",
            fallbackName = "Learner",
            fallbackEmail = "fallback@skillpulse.app",
            name = " ",
            email = "budi@skillpulse.app",
            onboardingCompleted = true,
            recommendedSkillIds = listOf("skill_kotlin", 99, "skill_uiux")
        )
        assertEquals("uid_123", profile.uid)
        assertEquals("Learner", profile.name)
        assertTrue(profile.onboardingCompleted)
        assertEquals(listOf("skill_kotlin", "skill_uiux"), profile.recommendedSkillIds)

        val encoded = encodeSkillIds(listOf("skill_kotlin", "skill_sql"))
        assertEquals("skill_kotlin,skill_sql", encoded)
        assertEquals(listOf("skill_kotlin", "skill_sql"), decodeSkillIds(" skill_kotlin , , skill_sql "))
        assertFalse(profileFromFields("u", "N", "E", null, null, null, null).onboardingCompleted)
    }

    @Test
    fun friendlyAuthMessage_returnsSafeMessageWithoutLeakingRawExceptions() {
        val genericMsg = friendlyAuthMessage(IllegalStateException("raw internal stacktrace detail"))
        assertEquals("Something went wrong. Please try again.", genericMsg)
        assertFalse(genericMsg.contains("stacktrace"))
    }

    @Test
    fun glossaryBookmarkId_sanitizesSlashesPunctuationAndEmptyInput() {
        assertEquals("bm_term_ui_ux", BookmarkNote.glossaryId("UI/UX"))
        assertEquals("bm_term_ci_cd", BookmarkNote.glossaryId(" CI / CD "))
        assertEquals("bm_term_null_safety", BookmarkNote.glossaryId("Null safety"))
        assertEquals("bm_term_term", BookmarkNote.glossaryId("///"))
        val longId = BookmarkNote.glossaryId("A".repeat(120))
        assertTrue(longId.length <= 64)
        assertFalse(longId.contains("/"))
    }
}
