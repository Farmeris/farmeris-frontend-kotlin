package com.farmeris.mobile.auth.ui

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
        val viewModel = AuthViewModel()
        viewModel.onLoginInputChanged("")
        viewModel.onLoginPasswordInputChanged("StrongPass123")

        viewModel.login()

        assertEquals("Login/email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun login_withShortPassword_showsValidationError() {
        val viewModel = AuthViewModel()
        viewModel.onLoginInputChanged("alice@example.com")
        viewModel.onLoginPasswordInputChanged("short")

        viewModel.login()

        assertEquals("Password must be at least 8 characters", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withInvalidEmail_showsValidationError() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterUsernameChanged("alice")
        viewModel.onRegisterEmailChanged("invalid-email")
        viewModel.onRegisterPasswordChanged("StrongPass123")
        viewModel.onRegisterPasswordConfirmationChanged("StrongPass123")

        viewModel.register()

        assertEquals("Valid email is required", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_withMismatchedPasswordConfirmation_showsValidationError() {
        val viewModel = AuthViewModel()
        viewModel.onRegisterUsernameChanged("alice")
        viewModel.onRegisterEmailChanged("alice@example.com")
        viewModel.onRegisterPasswordChanged("StrongPass123")
        viewModel.onRegisterPasswordConfirmationChanged("StrongPass1234")

        viewModel.register()

        assertEquals("Password confirmation does not match", viewModel.uiState.value.errorMessage)
    }
}
