package com.quad.androidassignmentmdnsprotocol.presentation.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quad.androidassignmentmdnsprotocol.data.repository.AuthRepository
import com.quad.androidassignmentmdnsprotocol.utils.AuthResult
import com.quad.androidassignmentmdnsprotocol.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableLiveData<AuthResult>()
    val authState: LiveData<AuthResult> = _authState

    fun onGoogleLoginSuccess(idToken: String) {
        viewModelScope.launch {
            authRepository.googleLogin(idToken)
            _authState.value = AuthResult.Authenticated
        }
    }

    fun performSilentAuth() {
        viewModelScope.launch {
            _authState.value = authRepository.silentAuth()
        }
    }
}