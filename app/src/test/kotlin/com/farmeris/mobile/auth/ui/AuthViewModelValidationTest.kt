package com.farmeris.mobile.auth.ui

import com.farmeris.mobile.auth.data.AuthGateway
import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.core.session.SessionStore
import com.farmeris.mobile.testing.MainDispatcherRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelValidationTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Before
    fun setUp() {
        SessionStore.clear()
    }

    @After
    fun tearDown() {
        SessionStore.clear()
    }

    @Test
    fun login_withBlankLogin_showsValidationError() {
        val viewModel = AuthViewModel(repository = NoopAuthGateway)
        viewModel.onLoginInputChanged("")
        viewModel.onLoginPasswordInputChanged("StrongPass123")

        viewModel.login()

        assertEquals("Login/email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_withShortPassword_showsValidationError() {
        val viewModel = AuthViewModel(repository = NoopAuthGateway)
        viewModel.onLoginInputChanged("alice@example.com")
        viewModel.onLoginPasswordInputChanged("short")

        viewModel.login()

        assertEquals("Password must be at least 8 characters", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withInvalidEmail_showsValidationError() {
        val viewModel = AuthViewModel(repository = NoopAuthGateway)
        viewModel.onRegisterUsernameChanged("alice")
        viewModel.onRegisterEmailChanged("invalid-email")
        viewModel.onRegisterPasswordChanged("StrongPass123")
        viewModel.onRegisterPasswordConfirmationChanged("StrongPass123")

        viewModel.register()

        assertEquals("Valid email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withMismatchedPasswordConfirmation_showsValidationError() {
        val viewModel = AuthViewModel(repository = NoopAuthGateway)
        viewModel.onRegisterUsernameChanged("alice")
        viewModel.onRegisterEmailChanged("alice@example.com")
        viewModel.onRegisterPasswordChanged("StrongPass123")
        viewModel.onRegisterPasswordConfirmationChanged("StrongPass1234")

        viewModel.register()

        assertEquals("Password confirmation does not match", viewModel.uiState.value.errorMessage)
    }
}

private object NoopAuthGateway : AuthGateway {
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
