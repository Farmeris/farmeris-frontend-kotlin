package com.farmeris.mobile.core.session

import android.content.Context
import android.content.SharedPreferences
import com.farmeris.mobile.auth.model.AuthSession
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionStore {
    private const val PREFS_NAME = "farmeris_session_store"
    private const val KEY_AUTH_SESSION = "auth_session"

    private val mutableSession = MutableStateFlow<AuthSession?>(null)
    private val gson = Gson()

    private var sharedPreferences: SharedPreferences? = null

    val session: StateFlow<AuthSession?> = mutableSession.asStateFlow()

    fun initialize(context: Context) {
        if (sharedPreferences != null) {
            return
        }

        sharedPreferences = context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE,
        )

        val rawSession = sharedPreferences?.getString(KEY_AUTH_SESSION, null)
        val restoredSession = rawSession?.let {
            runCatching {
                gson.fromJson(it, AuthSession::class.java)
            }.getOrNull()
        }

        mutableSession.value = restoredSession
        if (rawSession != null && restoredSession == null) {
            sharedPreferences?.edit()?.remove(KEY_AUTH_SESSION)?.apply()
        }
    }

    fun snapshot(): AuthSession? = mutableSession.value

    fun save(session: AuthSession) {
        mutableSession.value = session
        sharedPreferences?.edit()
            ?.putString(KEY_AUTH_SESSION, gson.toJson(session))
            ?.apply()
    }

    fun clear() {
        mutableSession.value = null
        sharedPreferences?.edit()
            ?.remove(KEY_AUTH_SESSION)
            ?.apply()
    }
}
