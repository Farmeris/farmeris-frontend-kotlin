package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.data.AuthGateway
import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.testing.FakeSessionRepository
import com.farmeris.mobile.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AuthViewModelValidationTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun login_withBlankLogin_showsValidationError() {
        val viewModel = AuthViewModel(
            repository = NoopAuthGateway,
            sessionRepository = FakeSessionRepository(),
        )
        viewModel.onAction(AuthUiAction.LoginInputChanged(""))
        viewModel.onAction(AuthUiAction.LoginPasswordInputChanged("StrongPass123"))

        viewModel.onAction(AuthUiAction.SubmitLogin)

        assertEquals("Login/email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_withShortPassword_showsValidationError() {
        val viewModel = AuthViewModel(
            repository = NoopAuthGateway,
            sessionRepository = FakeSessionRepository(),
        )
        viewModel.onAction(AuthUiAction.LoginInputChanged("alice@example.com"))
        viewModel.onAction(AuthUiAction.LoginPasswordInputChanged("short"))

        viewModel.onAction(AuthUiAction.SubmitLogin)

        assertEquals("Password must be at least 8 characters", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withInvalidEmail_showsValidationError() {
        val viewModel = AuthViewModel(
            repository = NoopAuthGateway,
            sessionRepository = FakeSessionRepository(),
        )
        viewModel.onAction(AuthUiAction.RegisterUsernameChanged("alice"))
        viewModel.onAction(AuthUiAction.RegisterEmailChanged("invalid-email"))
        viewModel.onAction(AuthUiAction.RegisterPasswordChanged("StrongPass123"))
        viewModel.onAction(AuthUiAction.RegisterPasswordConfirmationChanged("StrongPass123"))

        viewModel.onAction(AuthUiAction.SubmitRegister)

        assertEquals("Valid email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withMismatchedPasswordConfirmation_showsValidationError() {
        val viewModel = AuthViewModel(
            repository = NoopAuthGateway,
            sessionRepository = FakeSessionRepository(),
        )
        viewModel.onAction(AuthUiAction.RegisterUsernameChanged("alice"))
        viewModel.onAction(AuthUiAction.RegisterEmailChanged("alice@example.com"))
        viewModel.onAction(AuthUiAction.RegisterPasswordChanged("StrongPass123"))
        viewModel.onAction(AuthUiAction.RegisterPasswordConfirmationChanged("StrongPass1234"))

        viewModel.onAction(AuthUiAction.SubmitRegister)

        assertEquals("Password confirmation does not match", viewModel.uiState.value.errorMessage)
    }
}

private object NoopAuthGateway : AuthGateway {
    override suspend fun loginWithGoogleIdToken(idToken: String): Result<AuthSession> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun login(login: String, password: String): Result<AuthSession> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Result<AuthSession> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun refreshCsrfToken(): Result<AuthSession> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }

    override suspend fun logout(): Result<Unit> {
        return Result.failure(IllegalStateException("Not used in validation tests"))
    }
}
