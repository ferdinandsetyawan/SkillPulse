package com.skillpulse.app.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.skillpulse.app.data.model.StudySession
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class StudyReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun scheduleSession(session: StudySession) {
        val delayMillis = computeReminderDelayMillis(session.date, session.time) ?: run {
            cancelSession(session.id)
            return
        }
        val input = workDataOf(
            StudyReminderWorker.KEY_SESSION_ID to session.id,
            StudyReminderWorker.KEY_TITLE to "Study Reminder: ${session.skillTitle}",
            StudyReminderWorker.KEY_BODY to "${session.itemTitle} (${session.durationMinutes} min) starts soon."
        )
        val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .addTag(WORK_TAG)
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(session.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelSession(sessionId: String) {
        workManager.cancelUniqueWork(uniqueWorkName(sessionId))
    }

    fun cancelAll() {
        workManager.cancelAllWorkByTag(WORK_TAG)
    }

    fun rescheduleAll(sessions: List<StudySession>) {
        cancelAll()
        sessions.forEach(::scheduleSession)
    }

    fun sendTestReminder() {
        val input = workDataOf(
            StudyReminderWorker.KEY_SESSION_ID to TEST_SESSION_ID,
            StudyReminderWorker.KEY_TITLE to "Test Reminder",
            StudyReminderWorker.KEY_BODY to "Your SkillPulse study reminders are working."
        )
        val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
            .setInitialDelay(5, TimeUnit.SECONDS)
            .setInputData(input)
            .build()

        workManager.enqueueUniqueWork(
            uniqueWorkName(TEST_SESSION_ID),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun uniqueWorkName(sessionId: String): String = "study_reminder_$sessionId"

    companion object {
        private const val WORK_TAG = "skillpulse_study_reminders"
        private const val TEST_SESSION_ID = "test_reminder"
        private const val LEAD_TIME_MILLIS = 10L * 60L * 1000L

        fun computeReminderDelayMillis(
            date: LocalDate,
            time: LocalTime,
            nowMillis: Long = System.currentTimeMillis(),
            zoneId: ZoneId = ZoneId.systemDefault()
        ): Long? {
            val sessionMillis = LocalDateTime.of(date, time)
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli()
            if (sessionMillis <= nowMillis) return null
            val targetMillis = sessionMillis - LEAD_TIME_MILLIS
            return if (targetMillis > nowMillis) targetMillis - nowMillis else 0L
        }
    }
}
