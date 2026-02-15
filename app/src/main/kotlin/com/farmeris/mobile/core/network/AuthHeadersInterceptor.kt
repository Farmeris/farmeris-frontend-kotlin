package com.farmeris.mobile.core.network

import com.farmeris.mobile.core.session.SessionRepository
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthHeadersInterceptor @Inject constructor(
    private val sessionRepository: SessionRepository,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val currentSession = sessionRepository.snapshot()
        val request = chain.request()
        val requestBuilder = request.newBuilder()

        if (!currentSession?.jwtToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer ${currentSession.jwtToken}")
        }

        if (!currentSession?.csrfToken.isNullOrBlank()) {
            val csrfToken = currentSession.csrfToken
            requestBuilder.header("X-CSRF-Token", csrfToken)

            val existingCookieHeader = request.header("Cookie")
            val mergedCookieHeader = mergeCookie(existingCookieHeader, "csrf_token", csrfToken)
            requestBuilder.header("Cookie", mergedCookieHeader)
        }

        return chain.proceed(requestBuilder.build())
    }

    private fun mergeCookie(existingCookieHeader: String?, cookieName: String, cookieValue: String): String {
        val desiredCookie = "$cookieName=$cookieValue"
        if (existingCookieHeader.isNullOrBlank()) {
            return desiredCookie
        }

        val existingWithoutTarget = existingCookieHeader
            .split(';')
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("$cookieName=") }

        return (existingWithoutTarget + desiredCookie).joinToString("; ")
    }
}
