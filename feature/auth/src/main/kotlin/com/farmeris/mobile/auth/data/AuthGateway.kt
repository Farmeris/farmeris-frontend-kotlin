package com.farmeris.mobile.auth.data

import com.farmeris.mobile.auth.model.AuthSession

interface AuthGateway {
    suspend fun loginWithGoogleIdToken(idToken: String): Result<AuthSession>

    suspend fun login(login: String, password: String): Result<AuthSession>

    suspend fun register(
        username: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Result<AuthSession>

    suspend fun refreshCsrfToken(): Result<AuthSession>

    suspend fun logout(): Result<Unit>
}
