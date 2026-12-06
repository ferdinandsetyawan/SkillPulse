package com.skillpulse.app

import android.app.Application
import com.skillpulse.app.di.AppContainer
import com.skillpulse.app.di.ApiAppContainer
import com.skillpulse.app.notification.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SkillPulseApp : Application() {
    lateinit var container: AppContainer
        private set

    lateinit var reminderScheduler: ReminderScheduler
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = ApiAppContainer(this)
        reminderScheduler = ReminderScheduler(this)

        appScope.launch {
            combine(
                container.studyPlanRepository.sessions,
                container.settingsRepository.studyRemindersEnabled
            ) { sessions, enabled -> sessions to enabled }
                .collect { (sessions, enabled) -> reminderScheduler.sync(sessions, enabled) }
        }
    }
}
