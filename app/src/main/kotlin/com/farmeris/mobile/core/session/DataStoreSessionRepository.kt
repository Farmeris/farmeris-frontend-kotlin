package com.farmeris.mobile.core.session

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.farmeris.mobile.auth.model.AuthSession
import com.farmeris.mobile.core.serialization.JsonCodec
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.IOException

private const val DATASTORE_NAME = "farmeris_session_datastore"
private const val LEGACY_PREFS_NAME = "farmeris_session_store"
private const val SESSION_KEY_NAME = "auth_session"
private const val MIGRATED_KEY_NAME = "legacy_migrated"

private val SESSION_KEY = stringPreferencesKey(SESSION_KEY_NAME)
private val MIGRATED_KEY = booleanPreferencesKey(MIGRATED_KEY_NAME)

private val Context.sessionDataStore by preferencesDataStore(
    name = DATASTORE_NAME,
)

@Singleton
class DataStoreSessionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : SessionRepository {
    private val json = JsonCodec.json
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val session: StateFlow<AuthSession?> = context.sessionDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            preferences.decodeSessionOrNull()
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = null,
        )

    init {
        scope.launch {
            migrateLegacySessionIfNeeded()
        }
    }

    override fun snapshot(): AuthSession? = session.value

    override suspend fun save(session: AuthSession) {
        context.sessionDataStore.edit { preferences ->
            preferences[SESSION_KEY] = json.encodeToString(session)
        }
    }

    override suspend fun clear() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(SESSION_KEY)
        }
    }

    private fun Preferences.decodeSessionOrNull(): AuthSession? {
        val rawSession = this[SESSION_KEY] ?: return null

        return runCatching {
            json.decodeFromString<AuthSession>(rawSession)
        }.getOrNull()
    }

    private suspend fun migrateLegacySessionIfNeeded() {
        context.sessionDataStore.edit { preferences ->
            if (preferences[MIGRATED_KEY] == true) {
                return@edit
            }

            val legacyPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            val legacyRawSession = legacyPrefs.getString(SESSION_KEY_NAME, null)

            if (preferences[SESSION_KEY] == null && !legacyRawSession.isNullOrBlank()) {
                preferences[SESSION_KEY] = legacyRawSession
            }
            preferences[MIGRATED_KEY] = true

            legacyPrefs.edit()
                .remove(SESSION_KEY_NAME)
                .apply()
        }
    }
}
