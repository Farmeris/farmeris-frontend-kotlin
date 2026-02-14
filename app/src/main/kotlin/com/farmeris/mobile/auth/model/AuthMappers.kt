package com.farmeris.mobile.auth.model

fun AuthResponseDto.toSession(): AuthSession {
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
