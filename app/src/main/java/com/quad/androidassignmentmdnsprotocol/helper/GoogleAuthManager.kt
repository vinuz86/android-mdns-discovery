package com.quad.androidassignmentmdnsprotocol.helper

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val CLIENT_ID = "626999529360-1sci4ng9jrqvopuhvvlkjjusjlsc2a28.apps.googleusercontent.com"

    private val signInOptions = GoogleSignInOptions.Builder(
        GoogleSignInOptions.DEFAULT_SIGN_IN
    )
        .requestIdToken(CLIENT_ID)// WEB CLIENT ID
        .requestEmail()
        .build()

    private val googleClient = GoogleSignIn.getClient(context, signInOptions)

    fun getSignInIntent(): Intent = googleClient.signInIntent

    fun getSignedInAccount(): GoogleSignInAccount? =
        GoogleSignIn.getLastSignedInAccount(context)

    fun getLastSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn.getLastSignedInAccount(context)
    }

    fun signOut() {
        googleClient.signOut()
    }
}