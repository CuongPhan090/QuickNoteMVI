package com.cphan.quicknotemvi.data.auth.interceptor

import com.cphan.quicknotemvi.BuildConfig
import com.cphan.quicknotemvi.data.auth.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor

fun authInterceptor(tokenStore: TokenStore): Interceptor {
    return Interceptor { chain ->
        val request = runBlocking {
            val session = tokenStore.currentSession.first()
            val modifiedRequest = chain.request()
                .newBuilder()
                .header("apikey", BuildConfig.SUPABASE_KEY)
            if (session != null) modifiedRequest.header(
                "Authorization",
                "Bearer ${session.accessToken}"
            )
            modifiedRequest.build()
        }
        chain.proceed(request)
    }
}
