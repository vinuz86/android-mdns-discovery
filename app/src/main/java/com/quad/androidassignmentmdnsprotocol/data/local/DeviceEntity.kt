package com.quad.androidassignmentmdnsprotocol.data.local

enum class DeviceType {
    TV, PRINTER, IOT, UNKNOWN
}

data class DeviceEntity(
    val deviceName: String,
    val ipAddress: String,
    val isOnline: Boolean,
    val type: DeviceType = DeviceType.UNKNOWN
)

