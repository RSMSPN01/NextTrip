package com.example.nexttrip.data.repository

import com.example.nexttrip.data.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseUserRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : UserRepository {

    private fun doc() = firestore.collection("users").document(auth.currentUser?.uid ?: error("Not signed in"))

    override suspend fun getProfile() = catching {
        doc().get().await().toObject(UserProfile::class.java)
            // Doc is created at sign-in; fall back to Auth data if it is somehow missing.
            ?: UserProfile(name = auth.currentUser?.displayName.orEmpty(), email = auth.currentUser?.email.orEmpty())
    }

    override suspend fun updateProfile(name: String, phone: String) = catching {
        doc().set(mapOf("name" to name, "phone" to phone), SetOptions.merge()).await()
        Unit
    }

    private inline fun <T> catching(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
