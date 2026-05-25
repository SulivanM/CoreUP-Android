package com.coreup.app.di

import android.content.Context
import com.coreup.app.data.api.ApiService
import com.coreup.app.data.api.RetrofitClient
import com.coreup.app.data.local.TokenStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideTokenStore(@ApplicationContext ctx: Context): TokenStore = TokenStore(ctx)

    @Provides @Singleton
    fun provideApiService(): ApiService = RetrofitClient.api
}
