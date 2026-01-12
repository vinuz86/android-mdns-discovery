package com.quad.androidassignmentmdnsprotocol.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IpRepository @Inject constructor() {

    suspend fun getPublicIp(): String {
        return withContext(Dispatchers.IO) {
            val url = URL("https://api.ipify.org?format=json")
            val conn = url.openConnection() as HttpURLConnection
            conn.connect()

            val response = conn.inputStream.bufferedReader().readText()
            JSONObject(response).getString("ip")
        }
    }

    suspend fun getIpDetails(ip: String): JSONObject {
        return withContext(Dispatchers.IO) {
            val url = URL("https://ipinfo.io/$ip/geo")
            val conn = url.openConnection() as HttpURLConnection
            conn.connect()

            JSONObject(conn.inputStream.bufferedReader().readText())
        }
    }
}