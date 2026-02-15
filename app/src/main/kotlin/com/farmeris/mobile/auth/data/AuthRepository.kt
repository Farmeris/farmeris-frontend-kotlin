package com.farmeris.mobile.auth.data

import com.farmeris.mobile.auth.api.AuthApi
import com.farmeris.mobile.auth.model.AuthResponseDto
import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.auth.model.ErrorResponseDto
import com.farmeris.mobile.auth.model.GoogleIdTokenAuthRequestDto
import com.farmeris.mobile.auth.model.LoginRequestDto
import com.farmeris.mobile.auth.model.RegisterRequestDto
import com.farmeris.mobile.auth.model.toSession
import com.farmeris.mobile.core.serialization.JsonCodec
import com.farmeris.mobile.core.session.SessionRepository
import kotlinx.serialization.decodeFromString
import retrofit2.HttpException
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val sessionRepository: SessionRepository,
) : AuthGateway {
    private val json = JsonCodec.json

    override
    suspend fun loginWithGoogleIdToken(idToken: String): Result<AuthSession> {
        return runCatching {
            val response = authApi.loginWithGoogleIdToken(
                GoogleIdTokenAuthRequestDto(idToken = idToken),
            )
            finalizeSession(response)
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
    suspend fun login(login: String, password: String): Result<AuthSession> {
        return runCatching {
            val response = authApi.login(
                LoginRequestDto(
                    login = login,
                    password = password,
                ),
            )
            finalizeSession(response)
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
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
            finalizeSession(response)
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
    suspend fun refreshCsrfToken(): Result<AuthSession> {
        return runCatching {
            val currentSession = sessionRepository.snapshot()
                ?: throw IllegalStateException("Login required before requesting CSRF token")

            val csrfToken = authApi.getCsrfToken().use { responseBody ->
                responseBody.string().trim()
            }
            if (csrfToken.isBlank()) {
                throw IllegalStateException("Backend returned empty CSRF token")
            }
            val updatedSession = currentSession.copy(csrfToken = csrfToken)
            sessionRepository.save(updatedSession)
            updatedSession
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    override
    suspend fun logout(): Result<Unit> {
        return runCatching {
            authApi.logout()
            sessionRepository.clear()
            Unit
        }.recoverCatching { error ->
            throw mapError(error)
        }
    }

    private suspend fun finalizeSession(response: AuthResponseDto): AuthSession {
        val session = response.toSession()
        sessionRepository.save(session)

        return if (session.csrfToken.isBlank()) {
            refreshCsrfToken().getOrThrow()
        } else {
            session
        }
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

        val trimmedBody = errorBody.trim()
        if (trimmedBody.isBlank()) {
            return "Request failed (${error.code()})"
        }

        return runCatching {
            json.decodeFromString<ErrorResponseDto>(trimmedBody).message
        }.getOrElse {
            trimmedBody.ifBlank { "Request failed (${error.code()})" }
        }
    }
}
