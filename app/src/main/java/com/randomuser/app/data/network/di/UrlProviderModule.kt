package com.randomuser.app.data.network.di

import com.randomuser.app.data.network.UrlProvider
import com.randomuser.app.data.network.UrlProviderInterface
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UrlProviderModule {

    @Provides
    @Singleton
    fun providesUrlProvider(): UrlProviderInterface {

        return UrlProvider()
    }
}