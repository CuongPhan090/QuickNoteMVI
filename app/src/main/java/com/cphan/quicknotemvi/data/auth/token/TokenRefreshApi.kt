package com.cphan.quicknotemvi.data.auth.token

import com.cphan.quicknotemvi.data.auth.model.AuthResponse
import com.cphan.quicknotemvi.data.auth.model.RefreshTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface TokenRefreshApi {

    @POST("auth/v1/token?grant_type=refresh_token")
    suspend fun refreshToken(@Body refreshToken: RefreshTokenRequest): Response<AuthResponse>
}