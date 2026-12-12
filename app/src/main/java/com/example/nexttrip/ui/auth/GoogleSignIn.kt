package com.example.nexttrip.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.nexttrip.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/** Needs an Activity context to show the account sheet. Throws GetCredentialException on failure/cancel. */
suspend fun getGoogleIdToken(activityContext: Context): String {
    val option = GetGoogleIdOption.Builder()
        .setServerClientId(activityContext.getString(R.string.default_web_client_id))
        .setFilterByAuthorizedAccounts(false)
        .build()
    val result = CredentialManager.create(activityContext)
        .getCredential(activityContext, GetCredentialRequest.Builder().addCredentialOption(option).build())
    val cred = result.credential
    check(cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        "Unexpected credential type"
    }
    return GoogleIdTokenCredential.createFrom(cred.data).idToken
}
