package com.farmeris.mobile.testing

import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.core.session.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSessionRepository(
    initialSession: AuthSession? = null,
) : SessionRepository {
    private val mutableSession = MutableStateFlow(initialSession)

    override val session: StateFlow<AuthSession?> = mutableSession.asStateFlow()

    override fun snapshot(): AuthSession? = mutableSession.value

    override suspend fun save(session: AuthSession) {
        mutableSession.value = session
    }

    override suspend fun clear() {
        mutableSession.value = null
    }
}
