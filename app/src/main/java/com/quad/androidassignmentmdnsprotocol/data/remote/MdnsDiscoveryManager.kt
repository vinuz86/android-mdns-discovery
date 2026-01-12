package com.quad.androidassignmentmdnsprotocol.data.remote

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log
import com.quad.androidassignmentmdnsprotocol.data.local.DeviceEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MdnsDiscoveryManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val SERVICE_TYPES = listOf(
        "_googlecast._tcp.",
        "_airplay._tcp.",
        "_ipp._tcp.",
        "_http._tcp."
    )

    private val nsdManager =
        context.getSystemService(Context.NSD_SERVICE) as NsdManager

    private var discoveryListener: NsdManager.DiscoveryListener? = null


    fun startDiscovery(onDeviceFound: (DeviceEntity) -> Unit) {
        if (discoveryListener != null) return

        SERVICE_TYPES.forEach { type ->
            discover(type, onDeviceFound)
        }
    }

    private fun discover(
        serviceType: String,
        onDeviceFound: (DeviceEntity) -> Unit
    ) {
        val listener = object : NsdManager.DiscoveryListener {

            override fun onDiscoveryStarted(type: String) {
                Log.d("mDNS", "Discovery started for $type")
            }

            override fun onServiceFound(service: NsdServiceInfo) {
                resolveService(service, onDeviceFound)
            }

            override fun onServiceLost(service: NsdServiceInfo) {}

            override fun onDiscoveryStopped(type: String) {}

            override fun onStartDiscoveryFailed(type: String, error: Int) {
                Log.e("mDNS", "Start failed $type : $error")
            }

            override fun onStopDiscoveryFailed(type: String, error: Int) {}
        }

        nsdManager.discoverServices(
            serviceType,
            NsdManager.PROTOCOL_DNS_SD,
            listener
        )
    }

    fun stopDiscovery() {
        discoveryListener?.let {
            nsdManager.stopServiceDiscovery(it)
        }
        discoveryListener = null
    }

    private fun resolveService(
        service: NsdServiceInfo,
        onDeviceFound: (DeviceEntity) -> Unit
    ) {
        nsdManager.resolveService(service,
            object : NsdManager.ResolveListener {
                override fun onResolveFailed(service: NsdServiceInfo, error: Int) {}

                override fun onServiceResolved(resolved: NsdServiceInfo) {
                    val ip = resolved.host?.hostAddress ?: return
                    onDeviceFound(
                        DeviceEntity(
                            deviceName = resolved.serviceName,
                            ipAddress = ip,
                            isOnline = true
                        )
                    )
                }
            })
    }
}