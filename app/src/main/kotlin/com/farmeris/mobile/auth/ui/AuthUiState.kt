package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.model.AuthSession

enum class AuthMode {
    LOGIN,
    REGISTER,
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val loginInput: String = "",
    val loginPasswordInput: String = "",
    val registerUsernameInput: String = "",
    val registerEmailInput: String = "",
    val registerPasswordInput: String = "",
    val registerPasswordConfirmationInput: String = "",
    val session: AuthSession? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface AuthUiEvent {
    data class ShowMessage(val message: String) : AuthUiEvent
    data object OpenGoogleOAuth : AuthUiEvent
}
