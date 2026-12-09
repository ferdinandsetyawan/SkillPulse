package com.skillpulse.app

import android.app.Application
import com.skillpulse.app.di.AppContainer
import com.skillpulse.app.di.LocalAppContainer
import com.skillpulse.app.notifications.StudyReminderNotificationHelper
import com.skillpulse.app.notifications.StudyReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class SkillPulseApp : Application() {
    lateinit var container: AppContainer
        private set

    lateinit var reminderScheduler: StudyReminderScheduler
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        StudyReminderNotificationHelper.ensureChannel(this)
        reminderScheduler = StudyReminderScheduler(applicationContext)
        container = LocalAppContainer(applicationContext, reminderScheduler)

        appScope.launch {
            combine(
                container.studyPlanRepository.sessions,
                container.settingsRepository.studyRemindersEnabled
            ) { sessions, enabled -> sessions to enabled }
                .distinctUntilChanged()
                .collect { (sessions, enabled) ->
                    if (enabled) {
                        reminderScheduler.rescheduleAll(sessions)
                    } else {
                        reminderScheduler.cancelAll()
                    }
                }
        }
    }
}
