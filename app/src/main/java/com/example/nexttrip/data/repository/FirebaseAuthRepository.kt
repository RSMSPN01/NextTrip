package com.example.nexttrip.data.repository

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    @ApplicationContext private val context: Context,
) : AuthRepository {

    override val isLoggedIn: Boolean get() = auth.currentUser != null

    override suspend fun signUp(name: String, email: String, password: String) = runCatchingAuth {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user!!
        user.updateProfile(userProfileChangeRequest { displayName = name }).await()
        ensureUserDoc(user, name)
    }

    override suspend fun signIn(email: String, password: String) = runCatchingAuth {
        ensureUserDoc(auth.signInWithEmailAndPassword(email, password).await().user!!)
    }

    override suspend fun signInWithGoogle(idToken: String) = runCatchingAuth {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        ensureUserDoc(auth.signInWithCredential(credential).await().user!!)
    }

    override suspend fun signOut() = runCatchingAuth {
        auth.signOut()
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }

    private suspend fun ensureUserDoc(user: FirebaseUser, name: String? = null) {
        val ref = firestore.collection("users").document(user.uid)
        if (ref.get().await().exists()) return
        ref.set(
            mapOf(
                "name" to (name ?: user.displayName.orEmpty()),
                "email" to user.email.orEmpty(),
                "phone" to "",
                "createdAt" to Timestamp.now(),
            ),
        ).await()
    }

    // Result.runCatching would swallow coroutine cancellation.
    private inline fun runCatchingAuth(block: () -> Unit): Result<Unit> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
