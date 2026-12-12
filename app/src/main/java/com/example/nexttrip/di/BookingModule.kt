package com.example.nexttrip.di

import com.example.nexttrip.data.repository.BookingRepository
import com.example.nexttrip.data.repository.FirebaseBookingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class BookingModule {
    @Binds
    abstract fun bindBookingRepository(impl: FirebaseBookingRepository): BookingRepository
}
