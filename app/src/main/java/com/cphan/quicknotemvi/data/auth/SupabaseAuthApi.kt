package com.cphan.quicknotemvi.data.auth

import com.cphan.quicknotemvi.data.auth.model.AuthResponse
import com.cphan.quicknotemvi.data.auth.model.RefreshTokenRequest
import com.cphan.quicknotemvi.data.auth.model.ResetPasswordRequest
import com.cphan.quicknotemvi.data.auth.model.CredentialRequest
import com.cphan.quicknotemvi.data.auth.model.NewPasswordRequest
import com.cphan.quicknotemvi.data.auth.model.PasswordResetCodeRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT

interface SupabaseAuthApi {

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(@Body credential: CredentialRequest): Response<AuthResponse>

    @POST("auth/v1/signup")
    suspend fun signUp(@Body credential: CredentialRequest): Response<AuthResponse>

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshToken(@Body refreshToken: RefreshTokenRequest): Response<AuthResponse>

    @POST("auth/v1/logout")
    suspend fun signOut(): Response<Unit>

    @POST("auth/v1/recover")
    suspend fun sendPasswordResetCode(@Body emailRequest: PasswordResetCodeRequest): Response<Unit>

    @POST("auth/v1/verify")
    suspend fun verifyPasswordResetCode(
        @Body resetPasswordInfoDto: ResetPasswordRequest
    ): Response<AuthResponse>

    @PUT("auth/v1/user")
    suspend fun setNewPassword(@Body passwordRequest: NewPasswordRequest): Response<Unit>
}
