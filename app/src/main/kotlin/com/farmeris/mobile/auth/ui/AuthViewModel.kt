package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.data.AuthGateway
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmeris.mobile.core.session.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthGateway,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = mutableUiState.asStateFlow()

    private val mutableEffects = MutableSharedFlow<AuthUiEffect>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val effects: SharedFlow<AuthUiEffect> = mutableEffects.asSharedFlow()

    init {
        viewModelScope.launch {
            sessionRepository.session.collect { session ->
                mutableUiState.update { it.copy(session = session) }
            }
        }
    }

    fun onAction(action: AuthUiAction) {
        when (action) {
            is AuthUiAction.LoginInputChanged -> onLoginInputChanged(action.value)
            is AuthUiAction.LoginPasswordInputChanged -> onLoginPasswordInputChanged(action.value)
            is AuthUiAction.RegisterUsernameChanged -> onRegisterUsernameChanged(action.value)
            is AuthUiAction.RegisterEmailChanged -> onRegisterEmailChanged(action.value)
            is AuthUiAction.RegisterPasswordChanged -> onRegisterPasswordChanged(action.value)
            is AuthUiAction.RegisterPasswordConfirmationChanged -> onRegisterPasswordConfirmationChanged(action.value)
            AuthUiAction.SwitchToLoginMode -> switchToLoginMode()
            AuthUiAction.SwitchToRegisterMode -> switchToRegisterMode()
            AuthUiAction.StartGoogleSignIn -> startGoogleSignIn()
            is AuthUiAction.SubmitGoogleIdToken -> loginWithGoogleIdToken(action.idToken)
            AuthUiAction.SubmitLogin -> login()
            AuthUiAction.SubmitRegister -> register()
            AuthUiAction.RefreshCsrfToken -> refreshCsrfToken()
            AuthUiAction.Logout -> logout()
        }
    }

    private fun onLoginInputChanged(value: String) {
        mutableUiState.update { it.copy(loginInput = value, errorMessage = null) }
    }

    private fun onLoginPasswordInputChanged(value: String) {
        mutableUiState.update { it.copy(loginPasswordInput = value, errorMessage = null) }
    }

    private fun onRegisterUsernameChanged(value: String) {
        mutableUiState.update { it.copy(registerUsernameInput = value, errorMessage = null) }
    }

    private fun onRegisterEmailChanged(value: String) {
        mutableUiState.update { it.copy(registerEmailInput = value, errorMessage = null) }
    }

    private fun onRegisterPasswordChanged(value: String) {
        mutableUiState.update { it.copy(registerPasswordInput = value, errorMessage = null) }
    }

    private fun onRegisterPasswordConfirmationChanged(value: String) {
        mutableUiState.update {
            it.copy(
                registerPasswordConfirmationInput = value,
                errorMessage = null,
            )
        }
    }

    private fun switchToLoginMode() {
        mutableUiState.update { it.copy(mode = AuthMode.LOGIN, errorMessage = null) }
    }

    private fun switchToRegisterMode() {
        mutableUiState.update { it.copy(mode = AuthMode.REGISTER, errorMessage = null) }
    }

    private fun startGoogleSignIn() {
        viewModelScope.launch {
            mutableEffects.emit(AuthUiEffect.StartGoogleSignIn)
        }
    }

    private fun login() {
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
                    mutableEffects.emit(AuthUiEffect.ShowMessage("Login successful"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Login failed")
                    }
                },
            )
        }
    }

    private fun loginWithGoogleIdToken(idToken: String) {
        val normalizedIdToken = idToken.trim()
        if (normalizedIdToken.isBlank()) {
            mutableUiState.update { it.copy(errorMessage = "Google ID token is required") }
            return
        }

        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.loginWithGoogleIdToken(normalizedIdToken)
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEffects.emit(AuthUiEffect.ShowMessage("Google sign-in successful"))
                },
                onFailure = { error ->
                    val message = error.message ?: "Google sign-in failed"
                    mutableUiState.update {
                        it.copy(errorMessage = message)
                    }
                    mutableEffects.emit(AuthUiEffect.ShowMessage(message))
                },
            )
        }
    }

    private fun register() {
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
                    mutableEffects.emit(AuthUiEffect.ShowMessage("Registration successful"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Registration failed")
                    }
                },
            )
        }
    }

    private fun refreshCsrfToken() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.refreshCsrfToken()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEffects.emit(AuthUiEffect.ShowMessage("CSRF token refreshed"))
                },
                onFailure = { error ->
                    mutableUiState.update {
                        it.copy(errorMessage = error.message ?: "Failed to refresh CSRF token")
                    }
                },
            )
        }
    }

    private fun logout() {
        viewModelScope.launch {
            mutableUiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.logout()
            mutableUiState.update { it.copy(isLoading = false) }

            result.fold(
                onSuccess = {
                    mutableEffects.emit(AuthUiEffect.ShowMessage("Logged out"))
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
