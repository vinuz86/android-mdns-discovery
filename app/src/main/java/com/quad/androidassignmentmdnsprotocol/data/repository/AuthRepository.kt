package com.quad.androidassignmentmdnsprotocol.data.repository

import android.content.Context
import com.quad.androidassignmentmdnsprotocol.data.local.TokenDataStore
import com.quad.androidassignmentmdnsprotocol.helper.GoogleAuthManager
import com.quad.androidassignmentmdnsprotocol.utils.AuthResult
import com.quad.androidassignmentmdnsprotocol.utils.NetworkChecker
import com.quad.androidassignmentmdnsprotocol.utils.Resource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class AuthRepository @Inject constructor(
    private val tokenStore: TokenDataStore,
    private val networkChecker: NetworkChecker,
    private val googleAuthManager: GoogleAuthManager,
) {

    suspend fun silentAuth(): AuthResult {
        //Check network FIRST
        if (!networkChecker.isAvailable()) {
            forceLogout()
            return AuthResult.LoggedOut("NO_NETWORK")
        }

        //Check cached token
        val token = tokenStore.getToken()
        if (token.isNullOrEmpty()) {
            return AuthResult.LoggedOut("NO_TOKEN")
        }

        //Check Google silent sign-in
        val account = googleAuthManager.getLastSignedInAccount()
        return if (account != null) {
            AuthResult.Authenticated
        } else {
            forceLogout()
            AuthResult.LoggedOut("SESSION_EXPIRED")
        }
    }

    suspend fun forceLogout() {
        tokenStore.clear()
        googleAuthManager.signOut()
    }


suspend fun googleLogin(idToken: String): Resource<Unit> {
    return try {
        tokenStore.saveToken(idToken)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error("Google login failed")
    }
  }
}