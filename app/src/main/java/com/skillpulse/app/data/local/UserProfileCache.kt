package com.skillpulse.app.data.local

import android.content.Context
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.data.remote.firebase.decodeSkillIds
import com.skillpulse.app.data.remote.firebase.encodeSkillIds

class UserProfileCache(context: Context) {
    private val prefs = context.getSharedPreferences("skillpulse_profile_cache", Context.MODE_PRIVATE)

    fun save(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_UID, profile.uid)
            .putString(KEY_NAME, profile.name)
            .putString(KEY_EMAIL, profile.email)
            .putBoolean(KEY_ONBOARDING, profile.onboardingCompleted)
            .putString(KEY_SKILLS, encodeSkillIds(profile.recommendedSkillIds))
            .apply()
    }

    fun load(uid: String): UserProfile? {
        if (prefs.getString(KEY_UID, null) != uid) return null
        return UserProfile(
            uid = uid,
            name = prefs.getString(KEY_NAME, null).orEmpty(),
            email = prefs.getString(KEY_EMAIL, null).orEmpty(),
            onboardingCompleted = prefs.getBoolean(KEY_ONBOARDING, false),
            recommendedSkillIds = decodeSkillIds(prefs.getString(KEY_SKILLS, null))
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_UID = "uid"
        const val KEY_NAME = "name"
        const val KEY_EMAIL = "email"
        const val KEY_ONBOARDING = "onboardingCompleted"
        const val KEY_SKILLS = "recommendedSkillIds"
    }
}
