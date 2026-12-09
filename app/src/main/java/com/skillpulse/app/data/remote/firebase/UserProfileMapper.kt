package com.skillpulse.app.data.remote.firebase

import com.skillpulse.app.data.model.UserProfile

object UserProfileFields {
    const val COLLECTION = "users"
    const val NAME = "name"
    const val EMAIL = "email"
    const val ONBOARDING_COMPLETED = "onboardingCompleted"
    const val RECOMMENDED_SKILL_IDS = "recommendedSkillIds"
}

fun newUserDocument(name: String, email: String): Map<String, Any> = mapOf(
    UserProfileFields.NAME to name,
    UserProfileFields.EMAIL to email,
    UserProfileFields.ONBOARDING_COMPLETED to false,
    UserProfileFields.RECOMMENDED_SKILL_IDS to emptyList<String>()
)

fun profileFromFields(
    uid: String,
    fallbackName: String,
    fallbackEmail: String,
    name: String?,
    email: String?,
    onboardingCompleted: Boolean?,
    recommendedSkillIds: List<*>?
): UserProfile = UserProfile(
    uid = uid,
    name = name?.takeIf { it.isNotBlank() } ?: fallbackName,
    email = email?.takeIf { it.isNotBlank() } ?: fallbackEmail,
    onboardingCompleted = onboardingCompleted ?: false,
    recommendedSkillIds = recommendedSkillIds.orEmpty().filterIsInstance<String>()
)

fun encodeSkillIds(ids: List<String>): String = ids.joinToString(",")

fun decodeSkillIds(raw: String?): List<String> =
    raw.orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
