package com.example.nexttrip.di

import com.example.nexttrip.data.repository.FirebaseTripRepository
import com.example.nexttrip.data.repository.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TripModule {
    @Binds
    abstract fun bindTripRepository(impl: FirebaseTripRepository): TripRepository
}
