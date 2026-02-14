package com.farmeris.mobile.auth.data

import com.farmeris.mobile.auth.api.AuthApi
import com.farmeris.mobile.auth.model.AuthResponseDto
import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.auth.model.ErrorResponseDto
import com.farmeris.mobile.auth.model.LoginRequestDto
import com.farmeris.mobile.auth.model.RegisterRequestDto
import com.farmeris.mobile.core.session.SessionStore
import com.google.gson.Gson
import retrofit2.HttpException

class AuthRepository(
    private val authApi: AuthApi,
) {
    suspend fun login(login: String, password: String): Result<AuthSession> {
        return runCatching {
            val response = authApi.login(
                LoginRequestDto(
                    login = login,
                    password = password,
                ),
            )

            val session = response.toSession()
            SessionStore.save(session)

            if (session.csrfToken.isBlank()) {
                refreshCsrfToken().getOrThrow()
            } else {
                session
            }
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Result<AuthSession> {
        return runCatching {
            val response = authApi.register(
                RegisterRequestDto(
                    username = username,
                    email = email,
                    password = password,
                    passwordConfirmation = passwordConfirmation,
                ),
            )

            val session = response.toSession()
            SessionStore.save(session)

            if (session.csrfToken.isBlank()) {
                refreshCsrfToken().getOrThrow()
            } else {
                session
            }
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun refreshCsrfToken(): Result<AuthSession> {
        return runCatching {
            val currentSession = SessionStore.snapshot()
                ?: throw IllegalStateException("Login required before requesting CSRF token")

            val csrfToken = authApi.getCsrfToken()
            val updatedSession = currentSession.copy(csrfToken = csrfToken)
            SessionStore.save(updatedSession)
            updatedSession
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    suspend fun logout(): Result<Unit> {
        runCatching {
            authApi.logout()
        }

        SessionStore.clear()
        return Result.success(Unit)
    }

    private fun AuthResponseDto.toSession(): AuthSession {
        val jwt = jwtToken
            ?: throw IllegalStateException("Backend did not return JWT token")

        return AuthSession(
            userId = user.id,
            username = user.username,
            email = user.email,
            role = user.role,
            verified = user.verified,
            jwtToken = jwt,
            csrfToken = csrfToken,
        )
    }

    private fun mapError(error: Throwable): Throwable {
        return when (error) {
            is HttpException -> IllegalStateException(extractHttpErrorMessage(error), error)
            else -> error
        }
    }

    private fun extractHttpErrorMessage(error: HttpException): String {
        val errorBody = error.response()?.errorBody()?.string()
        if (errorBody.isNullOrBlank()) {
            return "Request failed (${error.code()})"
        }

        return runCatching {
            Gson().fromJson(errorBody, ErrorResponseDto::class.java).message
        }.getOrElse {
            "Request failed (${error.code()})"
        }
    }
}
