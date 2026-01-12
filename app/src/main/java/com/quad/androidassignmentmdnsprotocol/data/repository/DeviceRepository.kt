package com.quad.androidassignmentmdnsprotocol.data.repository

import com.quad.androidassignmentmdnsprotocol.data.local.DeviceDatabaseHelper
import com.quad.androidassignmentmdnsprotocol.data.local.DeviceEntity
import com.quad.androidassignmentmdnsprotocol.data.remote.MdnsDiscoveryManager
import javax.inject.Inject
import javax.inject.Singleton

    @Singleton
    class DeviceRepository @Inject constructor(
        private val db: DeviceDatabaseHelper,
        private val mdns: MdnsDiscoveryManager
    ) {

        fun loadStoredDevices(): List<DeviceEntity> {
            db.markAllOffline()
            return db.getAllDevices()
        }

        fun startDiscovery(onUpdate: (List<DeviceEntity>) -> Unit) {
            db.markAllOffline()

            mdns.startDiscovery { device ->
                db.insertOrUpdate(device)
                onUpdate(db.getAllDevices())
            }
        }
    }
