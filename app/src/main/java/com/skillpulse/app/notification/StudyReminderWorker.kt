package com.skillpulse.app.notification

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class StudyReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params){
    override fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "Time to study"
        val text = inputData.getString(KEY_TEXT) ?: "Your study session is starting."
        val id = inputData.getInt(KEY_ID, 0)

        NotificationHelper.show(applicationContext, id, title, text)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_TEXT = "text"
        const val KEY_ID = "id"
    }
}