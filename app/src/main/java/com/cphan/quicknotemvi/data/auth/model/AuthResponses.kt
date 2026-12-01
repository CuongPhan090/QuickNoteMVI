package com.cphan.quicknotemvi.data.auth.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse (
    @SerialName("access_token")
    val accessToken: String,
    @SerialName("refresh_token")
    val refreshToken: String,
    @SerialName("expires_at")
    val expiresAt: Long,
    val user: UserInfoResponse
)

@Serializable
data class UserInfoResponse(
    val id: String,
    val email: String
)

@Serializable
data class AuthErrorResponse(
    @SerialName("error_code")
    val errorCode: String? = null
)