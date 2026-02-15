package com.farmeris.mobile.core.session

import com.farmeris.mobile.auth.model.AuthSession
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    val session: StateFlow<AuthSession?>

    fun snapshot(): AuthSession?

    suspend fun save(session: AuthSession)

    suspend fun clear()
}
