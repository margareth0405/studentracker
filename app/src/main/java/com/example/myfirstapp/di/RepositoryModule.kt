package com.example.myfirstapp.di

import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.data.repository.AuthRepositoryImpl
import com.example.myfirstapp.data.repository.PassRepository
import com.example.myfirstapp.data.repository.PassRepositoryImpl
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
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPassRepository(
        passRepositoryImpl: PassRepositoryImpl
    ): PassRepository
}
