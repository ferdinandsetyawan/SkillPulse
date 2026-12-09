package com.skillpulse.app.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class StudyReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val sessionId = inputData.getString(KEY_SESSION_ID) ?: return Result.failure()
        val title = inputData.getString(KEY_TITLE) ?: "Time to study with SkillPulse"
        val body = inputData.getString(KEY_BODY) ?: "Your scheduled study session is starting soon."
        StudyReminderNotificationHelper.showReminder(applicationContext, sessionId, title, body)
        return Result.success()
    }

    companion object {
        const val KEY_SESSION_ID = "session_id"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
    }
}
