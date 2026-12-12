package com.example.nexttrip.di

import com.example.nexttrip.data.repository.FirebaseUserRepository
import com.example.nexttrip.data.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class UserModule {
    @Binds
    abstract fun bindUserRepository(impl: FirebaseUserRepository): UserRepository
}
