package com.farmeris.mobile.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val message: String,
)
