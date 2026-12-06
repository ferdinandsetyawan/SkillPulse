package com.skillpulse.app.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalSettingRepository(context: Context) : SettingsRepository {
    private val prefs = context.getSharedPreferences("skillpulse_settings", Context.MODE_PRIVATE)

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean(KEY_DARK_MODE, false))
    override val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _studyReminderEnabled = MutableStateFlow(prefs.getBoolean(KEY_REMINDERS, true))
    override val studyRemindersEnabled: StateFlow<Boolean> = _studyReminderEnabled.asStateFlow()

    override fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _isDarkMode.value = enabled
    }

    override fun setStudyRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDERS, enabled).apply()
        _studyReminderEnabled.value = enabled
    }

    private companion object {
        const val KEY_DARK_MODE = "darkMode"
        const val KEY_REMINDERS = "studyRemindersEnabled"
    }
}