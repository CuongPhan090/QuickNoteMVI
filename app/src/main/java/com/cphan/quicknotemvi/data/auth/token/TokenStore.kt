package com.cphan.quicknotemvi.data.auth.token

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.cphan.quicknotemvi.data.auth.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

interface TokenStore {
    val currentSession: Flow<Session?>
    suspend fun saveSession(session: Session)
    suspend fun clear()
}

class TokenStoreImpl(
    private val dataStore: DataStore<Preferences>
): TokenStore {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val EXPIRES_AT = longPreferencesKey("expires_at")
        private val USER_ID = stringPreferencesKey("user_id")
        private val EMAIL = stringPreferencesKey("email")
    }

    override val currentSession: Flow<Session?> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences())
            else throw e
        }
        .map { prefs ->
            val accessToken = prefs[ACCESS_TOKEN]
            val refreshToken = prefs[REFRESH_TOKEN]
            val expiresAt = prefs[EXPIRES_AT]
            val userId = prefs[USER_ID]
            val email = prefs[EMAIL]

            if (accessToken != null && refreshToken != null && expiresAt != null && userId != null && email != null) {
                Session(accessToken, refreshToken, expiresAt, userId, email)
            } else null
        }

    override suspend fun saveSession(session: Session) {
        dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = session.accessToken
            prefs[REFRESH_TOKEN] = session.refreshToken
            prefs[EXPIRES_AT] = session.expiresAt
            prefs[USER_ID] = session.userId
            prefs[EMAIL] = session.email
        }
    }

    override suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(ACCESS_TOKEN)
            prefs.remove(REFRESH_TOKEN)
            prefs.remove(EXPIRES_AT)
            prefs.remove(USER_ID)
            prefs.remove(EMAIL)
        }
    }
}
