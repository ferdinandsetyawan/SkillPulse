package com.skillpulse.app.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.skillpulse.app.data.local.UserProfileCache
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.data.remote.firebase.UserProfileFields
import com.skillpulse.app.data.remote.firebase.friendlyAuthMessage
import com.skillpulse.app.data.remote.firebase.newUserDocument
import com.skillpulse.app.data.remote.firebase.profileFromFields
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val cache: UserProfileCache,
    private val onUserChanged: (UserProfile?) -> Unit = {}
) : AuthRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _currentUser = MutableStateFlow(initialProfile())
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    init {
        _currentUser.value?.let { onUserChanged(it) }
        auth.currentUser?.let { firebaseUser -> scope.launch { refreshProfile(firebaseUser) } }
    }

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = result.user ?: return AuthResult.Error(friendlyAuthMessage(IllegalStateException()))
            val profile = loadOrCreateProfile(firebaseUser)
            publish(profile)
            onUserChanged(profile)
            AuthResult.Success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Error(friendlyAuthMessage(e))
        }
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult {
        return try {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val firebaseUser = result.user ?: return AuthResult.Error(friendlyAuthMessage(IllegalStateException()))

            try {
                firebaseUser.updateProfile(
                    UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                ).await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to update Firebase display name during sign up", e)
            }

            val profile = UserProfile(
                uid = firebaseUser.uid,
                name = cleanName,
                email = cleanEmail,
                onboardingCompleted = false,
                recommendedSkillIds = emptyList()
            )

            try {
                withTimeoutOrNull(WRITE_TIMEOUT_MS) {
                    usersRef(firebaseUser.uid).set(newUserDocument(cleanName, cleanEmail)).await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to create Firestore user document during sign up", e)
            }

            publish(profile)
            onUserChanged(profile)
            AuthResult.Success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Error(friendlyAuthMessage(e))
        }
    }

    override suspend fun signOut() {
        auth.signOut()
        cache.clear()
        _currentUser.value = null
        onUserChanged(null)
    }

    override suspend fun signInWithGoogleMock(name: String, email: String): AuthResult =
        AuthResult.Error("Google Sign-In requires SHA-1 registration in Firebase Console. Please sign in with email and password.")

    override suspend fun sendPasswordReset(email: String): Result<String> {
        val cleanEmail = email.trim()
        return try {
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success("Password reset link sent to $cleanEmail. Check your inbox.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(friendlyAuthMessage(e), e))
        }
    }

    override suspend fun updateProfile(name: String, email: String, newPassword: String?): AuthResult {
        val firebaseUser = auth.currentUser
        val current = _currentUser.value
        if (firebaseUser == null || current == null) return AuthResult.Error("No active session.")

        val cleanName = name.trim()
        if (!email.trim().equals(current.email, ignoreCase = true)) {
            return AuthResult.Error("Changing your email is not supported in Firebase mode yet.")
        }

        return try {
            if (!newPassword.isNullOrBlank()) {
                firebaseUser.updatePassword(newPassword).await()
            }
            firebaseUser.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
            ).await()

            val updated = current.copy(name = cleanName)
            try {
                withTimeoutOrNull(WRITE_TIMEOUT_MS) {
                    usersRef(current.uid)
                        .set(mapOf(UserProfileFields.NAME to cleanName), SetOptions.merge())
                        .await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to sync updated profile name to Firestore", e)
            }

            publish(updated)
            AuthResult.Success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Error(friendlyAuthMessage(e))
        }
    }

    override suspend fun completeOnboarding(recommendedSkillIds: List<String>) {
        val current = _currentUser.value ?: return
        val updated = current.copy(onboardingCompleted = true, recommendedSkillIds = recommendedSkillIds)
        publish(updated)

        try {
            withTimeoutOrNull(WRITE_TIMEOUT_MS) {
                usersRef(current.uid).set(
                    mapOf(
                        UserProfileFields.ONBOARDING_COMPLETED to true,
                        UserProfileFields.RECOMMENDED_SKILL_IDS to recommendedSkillIds
                    ),
                    SetOptions.merge()
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to save onboarding state to Firestore", e)
        }
    }

    override suspend fun deleteAccount() {
        val firebaseUser = auth.currentUser
        val current = _currentUser.value
        try {
            if (current != null) {
                withTimeoutOrNull(DELETE_TIMEOUT_MS) {
                    deleteUserSubcollections(current.uid)
                    usersRef(current.uid).delete().await()
                }
            }
            firebaseUser?.delete()?.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed during remote account deletion", e)
        } finally {
            auth.signOut()
            cache.clear()
            _currentUser.value = null
            onUserChanged(null)
        }
    }

    private suspend fun deleteUserSubcollections(uid: String) {
        val userDoc = usersRef(uid)
        for (subcollection in USER_SUBCOLLECTIONS) {
            val snap = userDoc.collection(subcollection).get().await()
            if (snap.isEmpty) continue
            val batch = firestore.batch()
            snap.documents.forEach { doc -> batch.delete(doc.reference) }
            batch.commit().await()
        }
    }

    private fun usersRef(uid: String): DocumentReference =
        firestore.collection(UserProfileFields.COLLECTION).document(uid)

    private fun publish(profile: UserProfile) {
        _currentUser.value = profile
        cache.save(profile)
    }

    private fun initialProfile(): UserProfile? {
        val firebaseUser = auth.currentUser ?: return null
        return cache.load(firebaseUser.uid) ?: UserProfile(
            uid = firebaseUser.uid,
            name = displayNameOf(firebaseUser),
            email = firebaseUser.email.orEmpty(),
            onboardingCompleted = true,
            recommendedSkillIds = emptyList()
        )
    }

    private suspend fun refreshProfile(firebaseUser: FirebaseUser) {
        try {
            publish(loadOrCreateProfile(firebaseUser))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to refresh cached profile", e)
        }
    }

    private suspend fun loadOrCreateProfile(firebaseUser: FirebaseUser): UserProfile {
        val document = usersRef(firebaseUser.uid)
        val snapshot = document.get().await()
        if (snapshot.exists()) return snapshot.toProfile(firebaseUser)

        val name = displayNameOf(firebaseUser)
        val email = firebaseUser.email.orEmpty()
        try {
            withTimeoutOrNull(WRITE_TIMEOUT_MS) {
                document.set(newUserDocument(name, email)).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to initialize Firestore user document", e)
        }
        return UserProfile(
            uid = firebaseUser.uid,
            name = name,
            email = email,
            onboardingCompleted = false,
            recommendedSkillIds = emptyList()
        )
    }

    private fun DocumentSnapshot.toProfile(firebaseUser: FirebaseUser): UserProfile = profileFromFields(
        uid = firebaseUser.uid,
        fallbackName = displayNameOf(firebaseUser),
        fallbackEmail = firebaseUser.email.orEmpty(),
        name = getString(UserProfileFields.NAME),
        email = getString(UserProfileFields.EMAIL),
        onboardingCompleted = getBoolean(UserProfileFields.ONBOARDING_COMPLETED),
        recommendedSkillIds = get(UserProfileFields.RECOMMENDED_SKILL_IDS) as? List<*>
    )

    private fun displayNameOf(firebaseUser: FirebaseUser): String =
        firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: firebaseUser.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: "Learner"

    private companion object {
        const val TAG = "FirebaseAuthRepo"
        const val WRITE_TIMEOUT_MS = 4_000L
        const val DELETE_TIMEOUT_MS = 8_000L
        val USER_SUBCOLLECTIONS = listOf("progress", "activities", "studySessions", "bookmarks", "reports")
    }
}
