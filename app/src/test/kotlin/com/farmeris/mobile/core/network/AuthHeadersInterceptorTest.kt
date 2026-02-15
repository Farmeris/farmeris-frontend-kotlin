package com.farmeris.mobile.core.network

import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.testing.FakeSessionRepository
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.test.runTest
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Connection
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Timeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthHeadersInterceptorTest {
    @Test
    fun intercept_withoutSession_doesNotInjectAuthHeaders() {
        val interceptor = AuthHeadersInterceptor(
            sessionRepository = FakeSessionRepository(),
        )
        val chain = RecordingChain(
            Request.Builder()
                .url("http://localhost/test")
                .get()
                .build(),
        )

        interceptor.intercept(chain)

        val proceeded = chain.proceededRequest
        assertNull(proceeded?.header("Authorization"))
        assertNull(proceeded?.header("X-CSRF-Token"))
        assertNull(proceeded?.header("Cookie"))
    }

    @Test
    fun intercept_withSession_injectsJwtAndCsrfAndMergesCookie() = runTest {
        val sessionRepository = FakeSessionRepository()
        sessionRepository.save(
            AuthSession(
                userId = "user-1",
                username = "alice",
                email = "alice@example.com",
                role = "buyer",
                verified = false,
                jwtToken = "jwt-token",
                csrfToken = "new-csrf",
            ),
        )

        val interceptor = AuthHeadersInterceptor(
            sessionRepository = sessionRepository,
        )
        val chain = RecordingChain(
            Request.Builder()
                .url("http://localhost/test")
                .header("Cookie", "foo=bar; csrf_token=old-token")
                .get()
                .build(),
        )

        interceptor.intercept(chain)

        val proceeded = chain.proceededRequest
        assertEquals("Bearer jwt-token", proceeded?.header("Authorization"))
        assertEquals("new-csrf", proceeded?.header("X-CSRF-Token"))

        val cookieHeader = proceeded?.header("Cookie").orEmpty()
        assertTrue(cookieHeader.contains("foo=bar"))
        assertTrue(cookieHeader.contains("csrf_token=new-csrf"))
        assertTrue(!cookieHeader.contains("csrf_token=old-token"))
    }
}

private class RecordingChain(
    private val initialRequest: Request,
) : Interceptor.Chain {
    var proceededRequest: Request? = null
        private set

    override fun request(): Request = initialRequest

    override fun proceed(request: Request): Response {
        proceededRequest = request
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body("{}".toResponseBody("application/json".toMediaType()))
            .build()
    }

    override fun connection(): Connection? = null

    override fun call(): Call {
        return object : Call {
            override fun request(): Request = initialRequest

            override fun execute(): Response {
                throw UnsupportedOperationException("Not needed for test chain")
            }

            override fun enqueue(responseCallback: Callback) {
                throw UnsupportedOperationException("Not needed for test chain")
            }

            override fun cancel() = Unit

            override fun isExecuted(): Boolean = false

            override fun isCanceled(): Boolean = false

            override fun timeout(): Timeout = Timeout.NONE

            override fun clone(): Call = this
        }
    }

    override fun connectTimeoutMillis(): Int = 10_000

    override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this

    override fun readTimeoutMillis(): Int = 10_000

    override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this

    override fun writeTimeoutMillis(): Int = 10_000

    override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this
}
