package com.quad.androidassignmentmdnsprotocol.utils

sealed class AuthResult {
    object Authenticated : AuthResult()
    data class LoggedOut(val reason: String) : AuthResult()
}