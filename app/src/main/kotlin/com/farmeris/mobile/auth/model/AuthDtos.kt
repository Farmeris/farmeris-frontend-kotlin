package com.farmeris.mobile.auth.model

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    val login: String,
    val password: String,
)

data class RegisterRequestDto(
    val username: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,
)

data class AuthResponseDto(
    @SerializedName("jwt_token")
    val jwtToken: String?,
    val user: AuthUserDto,
    @SerializedName("csrf_token")
    val csrfToken: String,
)

data class AuthUserDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val verified: Boolean,
)

data class ErrorResponseDto(
    val message: String,
)
