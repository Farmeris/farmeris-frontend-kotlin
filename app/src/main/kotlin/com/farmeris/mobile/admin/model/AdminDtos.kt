package com.farmeris.mobile.admin.model

data class AdminUserDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val verified: Boolean,
)

data class AdminErrorResponseDto(
    val message: String,
)
