package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.model.AuthSession

data class AuthUiState(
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
}
