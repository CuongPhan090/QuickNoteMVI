package com.cphan.quicknotemvi.data.auth.mapper

import com.cphan.quicknotemvi.data.auth.model.AuthResponse
import com.cphan.quicknotemvi.data.auth.model.Session


fun AuthResponse.toSession(): Session {
    return Session(
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresAt = expiresAt,
        userId = user.id,
        email = user.email
    )
}