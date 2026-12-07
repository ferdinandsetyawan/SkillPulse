package com.skillpulse.app.notification

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.skillpulse.app.data.model.StudySession
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class ReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun sync(sessions: List<StudySession>, remindersEnabled: Boolean) {
        workManager.cancelAllWorkByTag(TAG)
        if (!remindersEnabled) return

        val now = LocalDateTime.now()
        sessions.forEach { session ->
            val untilStartMs = Duration.between(now, LocalDateTime.of(session.date, session.time)).toMillis()
            if (untilStartMs <= 0) return@forEach

            val leadMs = TimeUnit.MINUTES.toMillis(LEAD_MINUTES)
            val remindEarly = untilStartMs > leadMs
            val delayMs = if (remindEarly) untilStartMs - leadMs else untilStartMs
            val whenText = if (remindEarly) "starts in $LEAD_MINUTES minutes" else "starts now"

            val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        StudyReminderWorker.KEY_TITLE to "Time to study!",
                        StudyReminderWorker.KEY_TEXT to "${session.skillTitle}: ${session.itemTitle} $whenText",
                        StudyReminderWorker.KEY_ID to session.id.hashCode()
                    )
                ).addTag(TAG).build()
            workManager.enqueueUniqueWork("reminder_${session.id}", ExistingWorkPolicy.REPLACE, request)
        }
    }

    fun sendTestReminder() {
        val request = OneTimeWorkRequestBuilder<StudyReminderWorker>()
            .setInitialDelay(5, TimeUnit.SECONDS)
            .setInputData(
                workDataOf(
                    StudyReminderWorker.KEY_TITLE to "Test reminder",
                    StudyReminderWorker.KEY_TEXT to "Your study reminders are working.",
                    StudyReminderWorker.KEY_ID to TEST_ID
                )
            ).build()
        workManager.enqueue(request)
    }

    private companion object {
        const val TAG = "study_reminder"
        const val TEST_ID = 9999
        const val LEAD_MINUTES = 10L
    }
}
