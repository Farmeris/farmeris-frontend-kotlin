package com.farmeris.mobile.core.session

import kotlinx.serialization.Serializable

@Serializable
data class AuthSession(
    val userId: String,
    val username: String,
    val email: String,
    val role: String,
    val verified: Boolean,
    val jwtToken: String,
    val csrfToken: String,
) {
    fun toSummary(): String {
        val verifiedLabel = if (verified) "yes" else "no"
        val tokenPreview = jwtToken.take(18)
        val csrfPreview = csrfToken.take(18)

        return "User: $username ($email)\nRole: $role\nVerified: $verifiedLabel\nJWT: $tokenPreview...\nCSRF: $csrfPreview..."
    }
}
