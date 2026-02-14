package com.farmeris.mobile.core.session

import com.farmeris.mobile.auth.model.AuthSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionStore {
    private val mutableSession = MutableStateFlow<AuthSession?>(null)

    val session: StateFlow<AuthSession?> = mutableSession.asStateFlow()

    fun snapshot(): AuthSession? = mutableSession.value

    fun save(session: AuthSession) {
        mutableSession.value = session
    }

    fun clear() {
        mutableSession.value = null
    }
}
