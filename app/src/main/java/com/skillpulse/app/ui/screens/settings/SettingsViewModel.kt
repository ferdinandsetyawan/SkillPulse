package com.skillpulse.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.BookmarkNote
import com.skillpulse.app.data.model.Comment
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.AuthResult
import com.skillpulse.app.data.repository.CommunityRepository
import com.skillpulse.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val user: UserProfile? = null,
    val isDarkMode: Boolean = false,
    val studyRemindersEnabled: Boolean = true,
    val avatarPath: String? = null,
    val myComments: List<Comment> = emptyList(),
    val bookmarks: List<BookmarkNote> = emptyList(),
    val infoMessage: String? = null,
    val errorMessage: String? = null
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val communityRepository: CommunityRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val infoMessage = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        authRepository.currentUser,
        settingsRepository.isDarkMode,
        settingsRepository.studyRemindersEnabled,
        settingsRepository.avatarPath,
        communityRepository.comments,
        communityRepository.bookmarks,
        infoMessage,
        errorMessage
    ) { values ->
        val user = values[0] as UserProfile?
        val darkMode = values[1] as Boolean
        val reminders = values[2] as Boolean
        val avatar = values[3] as String?
        @Suppress("UNCHECKED_CAST")
        val allComments = values[4] as List<Comment>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[5] as List<BookmarkNote>
        val info = values[6] as String?
        val err = values[7] as String?

        val uid = user?.uid ?: "uid_demo"
        SettingsUiState(
            user = user,
            isDarkMode = darkMode,
            studyRemindersEnabled = reminders,
            avatarPath = avatar,
            myComments = allComments.filter { it.userId == uid },
            bookmarks = bookmarks,
            infoMessage = info,
            errorMessage = err
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setDarkMode(enabled: Boolean) {
        settingsRepository.setDarkMode(enabled)
    }

    fun setStudyRemindersEnabled(enabled: Boolean) {
        settingsRepository.setStudyRemindersEnabled(enabled)
        infoMessage.value = if (enabled) {
            "Study Plan reminders enabled."
        } else {
            "Study Plan reminders paused."
        }
    }

    fun updateAvatarPath(path: String?) {
        settingsRepository.setAvatarPath(path)
        infoMessage.value = if (path != null) {
            "Profile photo updated."
        } else {
            "Profile photo removed."
        }
    }

    fun showInfoMessage(message: String) {
        infoMessage.value = message
    }

    fun updateProfile(
        name: String,
        email: String,
        newPassword: String,
        confirmPassword: String,
        onUpdated: () -> Unit
    ) {
        errorMessage.value = null
        if (name.trim().length < 3) {
            errorMessage.value = "Name must contain at least 3 characters."
            return
        }
        if (!email.trim().contains("@") || !email.trim().contains(".")) {
            errorMessage.value = "Enter a valid email address."
            return
        }
        if (newPassword.isNotBlank()) {
            if (newPassword.length < 8) {
                errorMessage.value = "New password must contain min. 8 characters."
                return
            }
            if (newPassword != confirmPassword) {
                errorMessage.value = "Password confirmation does not match."
                return
            }
        }

        viewModelScope.launch {
            when (val res = authRepository.updateProfile(name, email, newPassword.ifBlank { null })) {
                is AuthResult.Success -> {
                    infoMessage.value = "Account profile updated."
                    onUpdated()
                }
                is AuthResult.Error -> {
                    errorMessage.value = res.message
                }
            }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            communityRepository.deleteComment(commentId)
            infoMessage.value = "Comment deleted."
        }
    }

    fun updateBookmarkNote(bookmarkId: String, newNote: String) {
        viewModelScope.launch {
            communityRepository.updateBookmarkNote(bookmarkId, newNote)
            infoMessage.value = "Bookmark note saved."
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch {
            communityRepository.deleteBookmark(bookmarkId)
            infoMessage.value = "Bookmark removed."
        }
    }

    fun logOut(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            clearMessages()
            authRepository.signOut()
            onLoggedOut()
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            clearMessages()
            authRepository.deleteAccount()
            onDeleted()
        }
    }

    fun clearMessages() {
        infoMessage.update { null }
        errorMessage.update { null }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            communityRepository: CommunityRepository,
            settingsRepository: SettingsRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SettingsViewModel(authRepository, communityRepository, settingsRepository) as T
        }
    }
}
