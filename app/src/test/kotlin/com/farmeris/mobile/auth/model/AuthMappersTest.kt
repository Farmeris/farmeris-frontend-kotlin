package com.farmeris.mobile.auth.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthMappersTest {
    @Test
    fun toSession_mapsAllFields_whenJwtPresent() {
        val dto = AuthResponseDto(
            jwtToken = "jwt-token",
            user = AuthUserDto(
                id = "user-1",
                username = "alice",
                email = "alice@example.com",
                role = "buyer",
                verified = false,
            ),
            csrfToken = "csrf-token",
        )

        val session = dto.toSession()

        assertEquals("user-1", session.userId)
        assertEquals("alice", session.username)
        assertEquals("alice@example.com", session.email)
        assertEquals("buyer", session.role)
        assertEquals("jwt-token", session.jwtToken)
        assertEquals("csrf-token", session.csrfToken)
    }

    @Test
    fun toSession_throwsMeaningfulError_whenJwtMissing() {
        val dto = AuthResponseDto(
            jwtToken = null,
            user = AuthUserDto(
                id = "user-1",
                username = "alice",
                email = "alice@example.com",
                role = "buyer",
                verified = false,
            ),
            csrfToken = "csrf-token",
        )

        val error = runCatching { dto.toSession() }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("Backend did not return JWT token", error?.message)
    }
}
