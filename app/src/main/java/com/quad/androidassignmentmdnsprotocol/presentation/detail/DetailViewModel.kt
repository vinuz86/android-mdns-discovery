package com.quad.androidassignmentmdnsprotocol.presentation.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.quad.androidassignmentmdnsprotocol.data.repository.IpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repo: IpRepository
) : ViewModel() {

    private val _data = MutableLiveData<JSONObject>()
    val data: LiveData<JSONObject> = _data

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    fun loadIpInfo() {
        viewModelScope.launch {
            _loading.value = true

            val ip = repo.getPublicIp()
            val details = repo.getIpDetails(ip)

            details.put("ip", ip)
            _data.value = details
            _loading.value = false
        }
    }
}