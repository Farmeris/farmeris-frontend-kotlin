package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.data.AuthGateway
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.auth.data.AuthRepository
import com.farmeris.mobile.core.network.ApiClient
import com.farmeris.mobile.core.session.SessionStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthGateway = AuthRepository(ApiClient.authApi),
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = mutableUiState.asStateFlow()

    private val mutableEvents = MutableSharedFlow<AuthUiEvent>()
    val events = mutableEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            SessionStore.session.collect { session ->
                mutableUiState.update { it.copy(session = session) }
            }
        }
    }

    fun onLoginInputChanged(value: String) {
        mutableUiState.update { it.copy(loginInput = value, errorMessage = null) }
    }

    fun onLoginPasswordInputChanged(value: String) {
        mutableUiState.update { it.copy(loginPasswordInput = value, errorMessage = null) }
    }

    fun onRegisterUsernameChanged(value: String) {
        mutableUiState.update { it.copy(registerUsernameInput = value, errorMessage = null) }
    }

    fun onRegisterEmailChanged(value: String) {
        mutableUiState.update { it.copy(registerEmailInput = value, errorMessage = null) }
    }

    fun onRegisterPasswordChanged(value: String) {
        mutableUiState.update { it.copy(registerPasswordInput = value, errorMessage = null) }
    }

    fun onRegisterPasswordConfirmationChanged(value: String) {
        mutableUiState.update {
            it.copy(
                registerPasswordConfirmationInput = value,
                errorMessage = null,
            )
        }
    }

    fun switchToLoginMode() {
        mutableUiState.update { it.copy(mode = AuthMode.LOGIN, errorMessage = null) }
    }

    fun switchToRegisterMode() {
        mutableUiState.update { it.copy(mode = AuthMode.REGISTER, errorMessage = null) }
    }

    fun startGoogleOAuth() {
        viewModelScope.launch {
            mutableEvents.emit(AuthUiEvent.OpenGoogleOAuth)
        }
    }

    fun login() {
        val current = uiState.value
        if (current.loginInput.isBlank()) {
            mutableUiState.update { it.copy(errorMessage = "Login/email is required") }
            return
        }
        if (current.loginPasswordInput.length < 8) {
            mutableUiState.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(current.loginInput, current.loginPasswordInput)
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEvents.emit(AuthUiEvent.ShowMessage("Login successful"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Login failed")
                    }
                },
            )
        }
    }

    fun register() {
        val current = uiState.value

        if (current.registerUsernameInput.length < 3) {
            mutableUiState.update { it.copy(errorMessage = "Username must be at least 3 characters") }
            return
        }
        if (!current.registerEmailInput.contains("@")) {
            mutableUiState.update { it.copy(errorMessage = "Valid email is required") }
            return
        }
        if (current.registerPasswordInput.length < 8) {
            mutableUiState.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            return
        }
        if (current.registerPasswordInput != current.registerPasswordConfirmationInput) {
            mutableUiState.update { it.copy(errorMessage = "Password confirmation does not match") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.register(
                username = current.registerUsernameInput,
                email = current.registerEmailInput,
                password = current.registerPasswordInput,
                passwordConfirmation = current.registerPasswordConfirmationInput,
            )
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEvents.emit(AuthUiEvent.ShowMessage("Registration successful"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Registration failed")
                    }
                },
            )
        }
    }

    fun refreshCsrfToken() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.refreshCsrfToken()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEvents.emit(AuthUiEvent.ShowMessage("CSRF token refreshed"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Failed to refresh CSRF token")
                    }
                },
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.logout()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEvents.emit(AuthUiEvent.ShowMessage("Logged out"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Logout failed")
                    }
                },
            )
        }
    }
}
