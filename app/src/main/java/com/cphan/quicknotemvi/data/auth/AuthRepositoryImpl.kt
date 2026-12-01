package com.cphan.quicknotemvi.data.auth

import com.cphan.quicknotemvi.data.auth.model.AuthErrorResponse
import com.cphan.quicknotemvi.data.auth.model.AuthResponse
import com.cphan.quicknotemvi.data.auth.model.CredentialRequest
import com.cphan.quicknotemvi.data.auth.model.NewPasswordRequest
import com.cphan.quicknotemvi.data.auth.model.PasswordResetCodeRequest
import com.cphan.quicknotemvi.data.auth.model.ResetPasswordRequest
import com.cphan.quicknotemvi.data.auth.model.Session
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: SupabaseAuthApi,
    private val tokenStore: TokenStore,
    private val json: Json
) : AuthRepository {

    override val authState: Flow<AuthState> = tokenStore.currentSession.map {
        when (it) {
            null -> AuthState.SignedOut
            else -> AuthState.SignedIn(it.userId, it.email)
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): AuthResult {
        return safeApi {
            val credentialRequest = CredentialRequest(email, password)
            val response = authApi.signIn(credentialRequest)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenStore.saveSession(body.toSession())
                return@safeApi AuthResult.Success
            }
            AuthResult.Failure(response.toAuthError(fallback = AuthError.InvalidCredentials))
        }
    }

    override suspend fun signUp(
        email: String,
        password: String
    ): AuthResult {
        return safeApi {
            val credentialRequest = CredentialRequest(email, password)
            val response = authApi.signUp(credentialRequest)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenStore.saveSession(body.toSession())
                return@safeApi AuthResult.Success
            }
            AuthResult.Failure(response.toAuthError())
        }
    }

    override suspend fun sendPasswordResetCode(email: String): AuthResult {
        return safeApi {
            val response = authApi.sendPasswordResetCode(PasswordResetCodeRequest(email))
            if (response.isSuccessful) return@safeApi AuthResult.Success
            AuthResult.Failure(response.toAuthError())
        }
    }

    override suspend fun verifyPasswordResetCode(
        email: String,
        code: String
    ): AuthResult {
        return safeApi {
            val response = authApi.verifyPasswordResetCode(ResetPasswordRequest(email, code))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                tokenStore.saveSession(body.toSession())
                return@safeApi AuthResult.Success
            }
            AuthResult.Failure(response.toAuthError())
        }
    }

    override suspend fun setNewPassword(password: String): AuthResult {
        return safeApi {
            val response = authApi.setNewPassword(NewPasswordRequest(password))
            if (response.isSuccessful) return@safeApi AuthResult.Success
            AuthResult.Failure(response.toAuthError())
        }
    }

    override suspend fun signOut() {
        try {
            authApi.signOut()
        } catch (e: IOException) {
            // offline: the server session expires on its own; local sign-out still happens
        } catch (e: SerializationException) {
            // offline: the server session expires on its own; local sign-out still happens
        } finally {
            withContext(NonCancellable) {
                tokenStore.clear()
            }
        }
    }

    private fun AuthResponse.toSession(): Session {
        return Session(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAt = expiresAt,
            userId = user.id,
            email = user.email
        )
    }

    private fun Response<*>.toAuthError(fallback: AuthError = AuthError.Unknown): AuthError {
        val text: String? = errorBody()?.string()
        val errorCode = text?.let {
            runCatching {
                json.decodeFromString<AuthErrorResponse>(it)
            }
        }?.getOrNull()?.errorCode

        return when (errorCode) {
            "invalid_credentials" -> AuthError.InvalidCredentials
            "email_exists", "user_already_exists" -> AuthError.EmailAlreadyRegistered
            "weak_password" -> AuthError.WeakPassword
            "same_password" -> AuthError.SamePassword
            "email_address_invalid", "validation_failed" -> AuthError.InvalidEmail
            "otp_expired" -> AuthError.InvalidOrExpiredCode
            "over_request_rate_limit", "over_email_send_rate_limit" -> AuthError.TooManyAttempts
            else -> {
                if (code() == 429) AuthError.TooManyAttempts
                else fallback
            }
        }
    }

    private suspend fun safeApi(
        block: suspend () -> AuthResult
    ): AuthResult {
        return try {
            block()
        } catch (e: IOException) {
            AuthResult.Failure(AuthError.Network)
        } catch (e: SerializationException) {
            AuthResult.Failure(AuthError.Unknown)
        }
    }
}