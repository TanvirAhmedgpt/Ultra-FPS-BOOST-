package com.example.engine

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.concurrent.TimeUnit

data class DeviceNetworkInfo(
    val deviceIp: String = "Offline",
    val locationLabel: String = "Unknown",
    val ispName: String = "",
    val androidVersionLabel: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
)

/**
 * Lightweight HTTPS IP & approximate city/country lookup using existing OkHttp.
 * - Requires zero GPS/location permissions (strictly IP-based city/country).
 * - Uses free no-key HTTPS endpoints (ipwho.is with freeipapi.com fallback).
 * - Caches result in memory for 10 minutes to minimize network usage.
 */
object DeviceNetworkInfoProvider {

    private const val CACHE_TTL_MS = 10L * 60L * 1000L

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(7, TimeUnit.SECONDS)
            .build()
    }

    private val mutex = Mutex()
    private var cachedInfo: DeviceNetworkInfo? = null
    private var cachedAtMs: Long = 0L

    suspend fun fetch(forceRefresh: Boolean = false): DeviceNetworkInfo = withContext(Dispatchers.IO) {
        mutex.withLock {
            val now = System.currentTimeMillis()
            val current = cachedInfo
            if (!forceRefresh && current != null && (now - cachedAtMs) < CACHE_TTL_MS) {
                return@withLock current
            }

            val resolved = fetchFromIpWhoIs()
                ?: fetchFromFreeIpApi()
                ?: DeviceNetworkInfo(
                    deviceIp = readLocalIpv4() ?: "Offline",
                    locationLabel = "Unknown",
                    ispName = ""
                )

            cachedInfo = resolved
            cachedAtMs = now
            resolved
        }
    }

    private fun fetchFromIpWhoIs(): DeviceNetworkInfo? = runCatching {
        val req = Request.Builder()
            .url("https://ipwho.is/")
            .header("User-Agent", "ULTRA-FPS-Android")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@runCatching null
            val body = res.body?.string().orEmpty()
            if (body.isBlank()) return@runCatching null
            val json = JSONObject(body)
            if (json.has("success") && !json.optBoolean("success", true)) return@runCatching null

            val ip = json.optString("ip").trim().take(64)
            if (ip.isBlank()) return@runCatching null

            val city = json.optString("city").trim()
            val region = json.optString("region").trim()
            val country = json.optString("country").trim()
            val location = listOf(city, region.takeIf { it != city && city.isBlank() } ?: "", country)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
                .ifBlank { "Unknown" }
                .take(100)

            val isp = json.optJSONObject("connection")?.optString("isp")?.trim().orEmpty().take(80)
            DeviceNetworkInfo(
                deviceIp = ip,
                locationLabel = location,
                ispName = isp
            )
        }
    }.getOrNull()

    private fun fetchFromFreeIpApi(): DeviceNetworkInfo? = runCatching {
        val req = Request.Builder()
            .url("https://freeipapi.com/api/json")
            .header("User-Agent", "ULTRA-FPS-Android")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@runCatching null
            val body = res.body?.string().orEmpty()
            if (body.isBlank()) return@runCatching null
            val json = JSONObject(body)
            val ip = json.optString("ipAddress").trim().take(64)
            if (ip.isBlank()) return@runCatching null

            val city = json.optString("cityName").trim()
            val country = json.optString("countryName").trim()
            val location = listOf(city, country)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
                .ifBlank { "Unknown" }
                .take(100)

            DeviceNetworkInfo(
                deviceIp = ip,
                locationLabel = location,
                ispName = ""
            )
        }
    }.getOrNull()

    private fun readLocalIpv4(): String? = runCatching {
        val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching null
        while (interfaces.hasMoreElements()) {
            val iface = interfaces.nextElement()
            if (!iface.isUp || iface.isLoopback) continue
            val addrs = iface.inetAddresses
            while (addrs.hasMoreElements()) {
                val addr = addrs.nextElement()
                if (!addr.isLoopbackAddress && addr is Inet4Address) {
                    val host = addr.hostAddress
                    if (!host.isNullOrBlank()) return@runCatching host.take(64)
                }
            }
        }
        null
    }.getOrNull()
}
