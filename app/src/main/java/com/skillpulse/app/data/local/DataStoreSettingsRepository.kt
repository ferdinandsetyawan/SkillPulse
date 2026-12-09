package com.skillpulse.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.skillpulse.app.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.skillPulsePreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "skillpulse_preferences"
)

class DataStoreSettingsRepository(
    context: Context,
    private val onRemindersEnabledChanged: (Boolean) -> Unit = {}
) : SettingsRepository {

    private val dataStore = context.applicationContext.skillPulsePreferencesDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val STUDY_REMINDERS = booleanPreferencesKey("study_reminders")
        val AVATAR_PATH = stringPreferencesKey("avatar_path")
    }

    private val safePreferences: Flow<Preferences> = dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(emptyPreferences())
        } else {
            throw exception
        }
    }

    override val isDarkMode: StateFlow<Boolean> = safePreferences
        .map { prefs -> prefs[Keys.DARK_MODE] ?: false }
        .stateIn(scope, SharingStarted.Eagerly, false)

    override val studyRemindersEnabled: StateFlow<Boolean> = safePreferences
        .map { prefs -> prefs[Keys.STUDY_REMINDERS] ?: true }
        .stateIn(scope, SharingStarted.Eagerly, true)

    override val avatarPath: StateFlow<String?> = safePreferences
        .map { prefs -> prefs[Keys.AVATAR_PATH]?.takeIf { it.isNotBlank() } }
        .stateIn(scope, SharingStarted.Eagerly, null)

    override fun setDarkMode(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[Keys.DARK_MODE] = enabled }
        }
    }

    override fun setStudyRemindersEnabled(enabled: Boolean) {
        scope.launch {
            dataStore.edit { prefs -> prefs[Keys.STUDY_REMINDERS] = enabled }
            onRemindersEnabledChanged(enabled)
        }
    }

    override fun setAvatarPath(path: String?) {
        scope.launch {
            dataStore.edit { prefs ->
                if (path.isNullOrBlank()) {
                    prefs.remove(Keys.AVATAR_PATH)
                } else {
                    prefs[Keys.AVATAR_PATH] = path
                }
            }
        }
    }

    suspend fun hasSeeded(seedKey: String): Boolean {
        val prefs = safePreferences.first()
        return prefs[booleanPreferencesKey("seeded_$seedKey")] ?: false
    }

    suspend fun markSeeded(seedKey: String) {
        dataStore.edit { prefs ->
            prefs[booleanPreferencesKey("seeded_$seedKey")] = true
        }
    }
}
