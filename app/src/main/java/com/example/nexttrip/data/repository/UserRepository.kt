package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.UserProfile

interface UserRepository {
    suspend fun getProfile(): Result<UserProfile>
    suspend fun updateProfile(name: String, phone: String): Result<Unit>
}
