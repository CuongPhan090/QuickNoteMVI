package com.cphan.quicknotemvi.di

import com.cphan.quicknotemvi.BuildConfig
import com.cphan.quicknotemvi.data.auth.SupabaseAuthApi
import com.cphan.quicknotemvi.data.auth.interceptor.authInterceptor
import com.cphan.quicknotemvi.data.auth.interceptor.refreshTokenInterceptor
import com.cphan.quicknotemvi.data.auth.token.TokenRefreshApi
import com.cphan.quicknotemvi.data.auth.token.TokenStore
import com.cphan.quicknotemvi.data.auth.token.tokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RefreshClient

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenRefreshApi: TokenRefreshApi, tokenStore: TokenStore, json: Json): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor(tokenStore))
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level =
                        if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
                    redactHeader("Authorization")
                    redactHeader("apikey")
                }
            )
            .authenticator(tokenAuthenticator(tokenRefreshApi, tokenStore))
            .build()
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
        }
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideSupabaseAuthApi(retrofit: Retrofit): SupabaseAuthApi {
        return retrofit.create(SupabaseAuthApi::class.java)
    }

    @Provides
    @Singleton
    @RefreshClient
    fun provideTokenRefreshOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(refreshTokenInterceptor())
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level =
                        if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
                    redactHeader("apikey")
                }
            )
            .build()
    }

    @Provides
    @Singleton
    @RefreshClient
    fun provideTokenRefreshRetrofit(@RefreshClient client: OkHttpClient, json: Json): Retrofit {
        return Retrofit.Builder()
            .baseUrl("${BuildConfig.SUPABASE_URL}/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideTokenRefreshApi(@RefreshClient retrofit: Retrofit): TokenRefreshApi {
        return retrofit.create(TokenRefreshApi::class.java)
    }
}