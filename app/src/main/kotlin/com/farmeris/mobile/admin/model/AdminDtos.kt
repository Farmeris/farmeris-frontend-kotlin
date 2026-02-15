package com.farmeris.mobile.admin.model

import kotlinx.serialization.Serializable

@Serializable
data class AdminUserDto(
    val id: String,
    val username: String,
    val email: String,
    val role: String,
    val verified: Boolean,
)

@Serializable
data class AdminErrorResponseDto(
    val message: String,
)
