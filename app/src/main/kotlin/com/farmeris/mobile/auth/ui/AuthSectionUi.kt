package com.farmeris.mobile.auth.ui

import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.farmeris.mobile.R
import com.farmeris.mobile.auth.model.AuthSession

class AuthSectionUi(
    activity: AppCompatActivity,
) {
    val section: View = activity.findViewById(R.id.authSection)

    private val modeContainer: View = activity.findViewById(R.id.authModeContainer)
    private val modeLoginButton: Button = activity.findViewById(R.id.authModeLoginButton)
    private val modeRegisterButton: Button = activity.findViewById(R.id.authModeRegisterButton)
    private val guestContainer: View = activity.findViewById(R.id.authGuestContainer)
    private val authenticatedContainer: View = activity.findViewById(R.id.authAuthenticatedContainer)
    private val loginFieldsContainer: View = activity.findViewById(R.id.authLoginFieldsContainer)
    private val registerFieldsContainer: View = activity.findViewById(R.id.authRegisterFieldsContainer)

    private val loginInput: EditText = activity.findViewById(R.id.authLoginInput)
    private val loginPasswordInput: EditText = activity.findViewById(R.id.authLoginPasswordInput)
    private val registerUsernameInput: EditText = activity.findViewById(R.id.authRegisterUsernameInput)
    private val registerEmailInput: EditText = activity.findViewById(R.id.authRegisterEmailInput)
    private val registerPasswordInput: EditText = activity.findViewById(R.id.authRegisterPasswordInput)
    private val registerPasswordConfirmationInput: EditText =
        activity.findViewById(R.id.authRegisterPasswordConfirmationInput)

    private val loginButton: Button = activity.findViewById(R.id.authLoginButton)
    private val registerButton: Button = activity.findViewById(R.id.authRegisterButton)
    private val googleOauthButton: Button = activity.findViewById(R.id.authGoogleOauthButton)
    private val logoutButton: Button = activity.findViewById(R.id.authLogoutButton)
    private val refreshCsrfButton: Button = activity.findViewById(R.id.authRefreshCsrfButton)

    private val loadingBar: ProgressBar = activity.findViewById(R.id.authLoadingBar)
    private val errorText: TextView = activity.findViewById(R.id.authErrorText)
    private val sessionText: TextView = activity.findViewById(R.id.authSessionText)

    fun bindActions(
        onSwitchLoginMode: () -> Unit,
        onSwitchRegisterMode: () -> Unit,
        onStartGoogleOAuth: () -> Unit,
        onLogin: (AuthLoginForm) -> Unit,
        onRegister: (AuthRegisterForm) -> Unit,
        onRefreshCsrf: () -> Unit,
        onLogout: () -> Unit,
    ) {
        modeLoginButton.setOnClickListener { onSwitchLoginMode() }
        modeRegisterButton.setOnClickListener { onSwitchRegisterMode() }
        googleOauthButton.setOnClickListener { onStartGoogleOAuth() }
        loginButton.setOnClickListener {
            onLogin(
                AuthLoginForm(
                    login = loginInput.text.toString(),
                    password = loginPasswordInput.text.toString(),
                ),
            )
        }
        registerButton.setOnClickListener {
            onRegister(
                AuthRegisterForm(
                    username = registerUsernameInput.text.toString(),
                    email = registerEmailInput.text.toString(),
                    password = registerPasswordInput.text.toString(),
                    passwordConfirmation = registerPasswordConfirmationInput.text.toString(),
                ),
            )
        }
        refreshCsrfButton.setOnClickListener { onRefreshCsrf() }
        logoutButton.setOnClickListener { onLogout() }
    }

    fun render(
        state: AuthUiState,
        sessionNoneText: String,
    ) {
        loginInput.setTextIfChanged(state.loginInput)
        loginPasswordInput.setTextIfChanged(state.loginPasswordInput)
        registerUsernameInput.setTextIfChanged(state.registerUsernameInput)
        registerEmailInput.setTextIfChanged(state.registerEmailInput)
        registerPasswordInput.setTextIfChanged(state.registerPasswordInput)
        registerPasswordConfirmationInput.setTextIfChanged(state.registerPasswordConfirmationInput)

        loadingBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE

        errorText.text = state.errorMessage.orEmpty()
        errorText.visibility = if (state.errorMessage.isNullOrBlank()) {
            View.GONE
        } else {
            View.VISIBLE
        }

        val isAuthenticated = state.session != null
        guestContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE
        authenticatedContainer.visibility = if (isAuthenticated) View.VISIBLE else View.GONE
        modeContainer.visibility = if (isAuthenticated) View.GONE else View.VISIBLE

        sessionText.text = state.session.toSummaryOrDefault(sessionNoneText)

        val isLoginMode = state.mode == AuthMode.LOGIN
        loginFieldsContainer.visibility = if (isLoginMode) View.VISIBLE else View.GONE
        registerFieldsContainer.visibility = if (isLoginMode) View.GONE else View.VISIBLE
        loginButton.visibility = if (isLoginMode) View.VISIBLE else View.GONE
        registerButton.visibility = if (isLoginMode) View.GONE else View.VISIBLE
        modeLoginButton.isEnabled = !isLoginMode
        modeRegisterButton.isEnabled = isLoginMode
    }

    private fun EditText.setTextIfChanged(newValue: String) {
        if (text.toString() != newValue) {
            setText(newValue)
            setSelection(newValue.length)
        }
    }
}

data class AuthLoginForm(
    val login: String,
    val password: String,
)

data class AuthRegisterForm(
    val username: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String,
)

private fun AuthSession?.toSummaryOrDefault(defaultText: String): String {
    return this?.toSummary() ?: defaultText
}
