package com.farmeris.mobile.core.network

import com.farmeris.mobile.core.session.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthHeadersInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val currentSession = SessionStore.snapshot()
        val requestBuilder = chain.request().newBuilder()

        if (!currentSession?.jwtToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer ${currentSession?.jwtToken}")
        }

        if (!currentSession?.csrfToken.isNullOrBlank()) {
            requestBuilder.header("X-CSRF-Token", currentSession!!.csrfToken)
        }

        return chain.proceed(requestBuilder.build())
    }
}
