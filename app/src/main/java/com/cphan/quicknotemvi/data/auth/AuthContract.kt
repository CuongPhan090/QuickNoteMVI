package com.cphan.quicknotemvi.data.auth

sealed interface AuthState {
    data class SignedIn(val userId: String, val email: String): AuthState
    data object SignedOut: AuthState
    data object Unknown: AuthState
}

sealed interface AuthError {
    data object InvalidCredentials: AuthError
    data object EmailAlreadyRegistered: AuthError
    data object WeakPassword: AuthError
    data object SamePassword: AuthError
    data object InvalidEmail: AuthError
    data object InvalidOrExpiredCode: AuthError
    data object TooManyAttempts: AuthError
    data object Network: AuthError
    data object Unknown: AuthError
}

sealed interface AuthResult {
    data object Success: AuthResult
    data class Failure(val error: AuthError): AuthResult
}
