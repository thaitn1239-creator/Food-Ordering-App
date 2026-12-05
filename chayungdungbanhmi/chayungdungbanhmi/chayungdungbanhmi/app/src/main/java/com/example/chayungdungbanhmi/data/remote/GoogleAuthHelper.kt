package com.example.chayungdungbanhmi.data.remote

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

const val WEB_CLIENT_ID = "221864552455-koepc5kll2uaf67l0uc2khvhf855um9o.apps.googleusercontent.com"

var lastGoogleError: String = ""

suspend fun signInWithGoogle(context: Context): GoogleIdTokenCredential? {
    lastGoogleError = ""
    val credentialManager = CredentialManager.create(context)
    val option = GetSignInWithGoogleOption.Builder(WEB_CLIENT_ID).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
    return try {
        val result = credentialManager.getCredential(context = context, request = request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            GoogleIdTokenCredential.createFrom(credential.data)
        } else {
            lastGoogleError = "Loại credential lạ: ${credential.type}"
            null
        }
    } catch (e: GetCredentialException) {
        lastGoogleError = "${e.javaClass.simpleName}: ${e.message}"
        android.util.Log.e("GoogleSignIn", lastGoogleError, e)
        null
    } catch (e: GoogleIdTokenParsingException) {
        lastGoogleError = "Parsing: ${e.message}"
        android.util.Log.e("GoogleSignIn", lastGoogleError, e)
        null
    }
}