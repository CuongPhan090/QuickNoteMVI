package com.cphan.quicknotemvi.data.auth.token

import com.cphan.quicknotemvi.data.auth.mapper.toSession
import com.cphan.quicknotemvi.data.auth.model.RefreshTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import okhttp3.Authenticator
import okio.IOException

val refreshLock = Any()
fun tokenAuthenticator(tokenRefreshApi: TokenRefreshApi, tokenStore: TokenStore): Authenticator {

    return Authenticator { _, response ->
        // Already re-try once and still 401
        if (response.priorResponse != null) return@Authenticator null

        // Extract auth token
        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            ?: return@Authenticator null

        val accessToken: String? = synchronized(refreshLock) {
            runBlocking {
                val session = tokenStore.currentSession.first()
                when {
                    session == null -> null
                    session.accessToken != sentToken -> session.accessToken
                    else -> refresh(tokenRefreshApi, tokenStore, session.refreshToken)
                }
            }
        }

        accessToken?.let {
            response.request.newBuilder()
                .header("Authorization", "Bearer $it")
                .build()
        }
    }
}

/** Returns the new access token, or null if the refresh failed. */
private suspend fun refresh(tokenRefreshApi: TokenRefreshApi, tokenStore: TokenStore, refreshToken: String): String? {
    return try {
        val response = tokenRefreshApi.refreshToken(RefreshTokenRequest(refreshToken))
        val body = response.body()
        when {
            response.isSuccessful && body != null -> {
                val newSession = body.toSession()
                tokenStore.saveSession(newSession)
                newSession.accessToken
            }
            response.code() == 400 || response.code() == 401 -> {
                tokenStore.clear()
                null
            }
            else -> null
        }
    } catch (_: IOException) {
        null
    } catch (_: SerializationException) {
        null
    }
}