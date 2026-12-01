package com.cphan.quicknotemvi.data.auth

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<AuthState>

    suspend fun signIn(email: String, password: String): AuthResult
    suspend fun signUp(email: String, password: String): AuthResult
    suspend fun sendPasswordResetCode(email: String): AuthResult
    suspend fun verifyPasswordResetCode(email: String, code: String): AuthResult
    suspend fun setNewPassword(password: String): AuthResult
    suspend fun signOut()
}
