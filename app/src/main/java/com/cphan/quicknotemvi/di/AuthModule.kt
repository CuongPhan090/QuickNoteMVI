package com.cphan.quicknotemvi.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.cphan.quicknotemvi.data.auth.AuthRepository
import com.cphan.quicknotemvi.data.auth.AuthRepositoryImpl
import com.cphan.quicknotemvi.data.auth.SupabaseAuthApi
import com.cphan.quicknotemvi.data.auth.token.TokenStore
import com.cphan.quicknotemvi.data.auth.token.TokenStoreImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("session") }
        )
    }

    @Provides
    @Singleton
    fun provideTokenStore(dataStore: DataStore<Preferences>): TokenStore {
        return TokenStoreImpl(dataStore)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        authApi: SupabaseAuthApi,
        tokenStore: TokenStore,
        json: Json
    ): AuthRepository {
        return AuthRepositoryImpl(
            authApi = authApi,
            tokenStore = tokenStore,
            json = json
        )
    }
}