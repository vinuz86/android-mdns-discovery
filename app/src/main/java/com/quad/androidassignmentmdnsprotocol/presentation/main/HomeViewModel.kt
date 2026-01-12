package com.quad.androidassignmentmdnsprotocol.presentation.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quad.androidassignmentmdnsprotocol.data.local.DeviceEntity
import com.quad.androidassignmentmdnsprotocol.data.repository.AuthRepository
import com.quad.androidassignmentmdnsprotocol.data.repository.DeviceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: DeviceRepository,
    private val authRepository: AuthRepository
) : ViewModel() {


    private val _devices = MutableLiveData<List<DeviceEntity>>()
    val devices: LiveData<List<DeviceEntity>> = _devices

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _logoutEvent = MutableLiveData<Unit>()
    val logoutEvent: LiveData<Unit> = _logoutEvent

    fun loadDevices() {
        _loading.value = true
        _devices.value = repo.loadStoredDevices()

        repo.startDiscovery { updated ->
            _loading.postValue(false)
            _devices.postValue(updated)
        }
    }

    fun logoutDueToNetwork() {
        viewModelScope.launch {
            authRepository.forceLogout()
            _logoutEvent.postValue(Unit)
        }
    }
}