package com.quad.androidassignmentmdnsprotocol.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceDatabaseHelper @Inject constructor(
    @ApplicationContext context: Context
) : SQLiteOpenHelper(context, "devices.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE devices(
                ip TEXT PRIMARY KEY,
                name TEXT,
                online INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {}

    fun insertOrUpdate(device: DeviceEntity) {
        writableDatabase.execSQL(
            """
            INSERT OR REPLACE INTO devices(ip, name, online)
            VALUES(?,?,?)
            """,
            arrayOf(
                device.ipAddress,
                device.deviceName,
                if (device.isOnline) 1 else 0
            )
        )
    }

    fun getAllDevices(): List<DeviceEntity> {
        val list = mutableListOf<DeviceEntity>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM devices", null)

        while (cursor.moveToNext()) {
            list.add(
                DeviceEntity(
                    deviceName = cursor.getString(1),
                    ipAddress = cursor.getString(0),
                    isOnline = cursor.getInt(2) == 1
                )
            )
        }
        cursor.close()
        return list
    }

    fun markAllOffline() {
        writableDatabase.execSQL("UPDATE devices SET online = 0")
    }
}