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

sealed interface AuthUiAction {
    data class LoginInputChanged(val value: String) : AuthUiAction
    data class LoginPasswordInputChanged(val value: String) : AuthUiAction
    data class RegisterUsernameChanged(val value: String) : AuthUiAction
    data class RegisterEmailChanged(val value: String) : AuthUiAction
    data class RegisterPasswordChanged(val value: String) : AuthUiAction
    data class RegisterPasswordConfirmationChanged(val value: String) : AuthUiAction
    data object SwitchToLoginMode : AuthUiAction
    data object SwitchToRegisterMode : AuthUiAction
    data object StartGoogleSignIn : AuthUiAction
    data class SubmitGoogleIdToken(val idToken: String) : AuthUiAction
    data object SubmitLogin : AuthUiAction
    data object SubmitRegister : AuthUiAction
    data object RefreshCsrfToken : AuthUiAction
    data object Logout : AuthUiAction
}

sealed interface AuthUiEffect {
    data class ShowMessage(val message: String) : AuthUiEffect
    data object StartGoogleSignIn : AuthUiEffect
}
