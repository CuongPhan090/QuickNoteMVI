package com.cphan.quicknotemvi.data.auth.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CredentialRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    @SerialName("refresh_token")
    val refreshToken: String,
)

@Serializable
data class PasswordResetCodeRequest(
    val email: String
)

@Serializable
@OptIn(ExperimentalSerializationApi::class)
data class ResetPasswordRequest(
    @SerialName("token")
    val resetToken: String,
    val email: String,
    @EncodeDefault
    val type: String = "recovery"
)

@Serializable
data class NewPasswordRequest(
    val password: String
)
