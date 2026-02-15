package com.farmeris.mobile.auth.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val login: String,
    val password: String,
)

@Serializable
data class RegisterRequestDto(
    val username: String,
    val email: String,
    val password: String,
    @SerialName("password_confirmation")
    val passwordConfirmation: String,
)

@Serializable
data class GoogleIdTokenAuthRequestDto(
    @SerialName("id_token")
    val idToken: String,
)

@Serializable
data class AuthResponseDto(
    @SerialName("jwt_token")
    val jwtToken: String?,
    val user: AuthUserDto,
    @SerialName("csrf_token")
    val csrfToken: String,
)

@Serializable
data class AuthUserDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val verified: Boolean,
)

typealias ErrorResponseDto = com.farmeris.mobile.core.model.ErrorResponseDto
