package com.skillpulse.app.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skillpulse.app.data.model.UserProfile
import com.skillpulse.app.data.repository.AuthRepository
import com.skillpulse.app.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val infoMessage: String? = null,
    val isLoading: Boolean = false
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, generalError = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, generalError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null, generalError = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(generalError = null, infoMessage = null) }
    }

    fun fillDemoCredentials() {
        _uiState.update {
            it.copy(
                email = "demo@skillpulse.app",
                password = "password123",
                emailError = null,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun signIn(onSuccess: (UserProfile) -> Unit) {
        val state = _uiState.value
        val emailErr = validateEmail(state.email)
        val passErr = validatePassword(state.password)
        if (emailErr != null || passErr != null) {
            _uiState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val result = authRepository.signInWithEmail(state.email, state.password)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(result.user)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
            }
        }
    }

    fun signUp(onSuccess: (UserProfile) -> Unit) {
        val state = _uiState.value
        val nameErr = validateName(state.name)
        val emailErr = validateEmail(state.email)
        val passErr = validatePassword(state.password)
        val confirmErr = if (state.confirmPassword != state.password) {
            "Passwords do not match"
        } else {
            null
        }
        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val result = authRepository.signUpWithEmail(state.name, state.email, state.password)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(result.user)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
            }
        }
    }

    fun signInWithGoogleMock(name: String, email: String, onSuccess: (UserProfile) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val result = authRepository.signInWithGoogleMock(name, email)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(result.user)
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.message) }
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(email)
            result.onSuccess { msg ->
                _uiState.update { it.copy(infoMessage = msg, generalError = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(generalError = err.message ?: "Could not send reset email.") }
            }
        }
    }

    private fun validateName(name: String): String? =
        if (name.trim().length < 3) "Name must contain at least 3 characters" else null

    private fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return if (trimmed.isEmpty() || !trimmed.contains("@") || !trimmed.contains(".")) {
            "Enter a valid email address"
        } else {
            null
        }
    }

    private fun validatePassword(password: String): String? =
        if (password.length < 8) "Password must contain min. 8 characters" else null

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AuthViewModel(authRepository) as T
            }
    }
}
