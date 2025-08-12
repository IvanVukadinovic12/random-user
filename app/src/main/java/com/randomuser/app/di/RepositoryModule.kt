package com.randomuser.app.di

import com.randomuser.app.data.network.services.randomuser.RandomUserService
import com.randomuser.app.data.network.services.randomuser.RandomUserServiceInterface
import com.randomuser.app.data.repository.UserRepositoryImpl
import com.randomuser.app.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRandomUserService(
        randomUserService: RandomUserService
    ): RandomUserServiceInterface

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository
}
