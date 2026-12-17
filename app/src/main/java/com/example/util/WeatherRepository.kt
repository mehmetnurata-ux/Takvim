package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.CancellationSignal
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.ContextCompat
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class WeatherCityCandidate(
    val name: String,
    val admin1: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayTitle: String
        get() = listOf(name, admin1, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

data class WeatherSnapshot(
    val mode: String = "none", // "none", "city", "gps"
    val cityLabel: String = "",
    val latitude: Double = Double.NaN,
    val longitude: Double = Double.NaN,
    val temperatureC: Int? = null,
    val weatherCode: Int = -1,
    val isDay: Boolean = true,
    val lastUpdatedMs: Long = 0L,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val hasCoordinates: Boolean
        get() = !latitude.isNaN() && !longitude.isNaN()

    val conditionLabel: String
        get() = WeatherRepository.describeWmoCode(weatherCode)

    val formattedTemp: String
        get() = temperatureC?.let { "${it}°C" } ?: "--°C"
}

object WeatherRepository {
    private const val STALE_THRESHOLD_MS = 20 * 60 * 1000L

    private var loaded = false
    var snapshot by mutableStateOf(WeatherSnapshot())
        private set

    fun ensureLoaded(context: Context) {
        if (loaded) return
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val mode = prefs.getString("weather_mode", "none") ?: "none"
        val city = prefs.getString("weather_city_label", "") ?: ""
        val latStr = prefs.getString("weather_lat", "") ?: ""
        val lonStr = prefs.getString("weather_lon", "") ?: ""
        val lat = latStr.toDoubleOrNull() ?: Double.NaN
        val lon = lonStr.toDoubleOrNull() ?: Double.NaN
        val hasTemp = prefs.contains("weather_temp_c")
        val tempC = if (hasTemp) prefs.getInt("weather_temp_c", 0) else null
        val code = prefs.getInt("weather_code", -1)
        val isDay = prefs.getBoolean("weather_is_day", true)
        val lastMs = prefs.getLong("weather_last_updated_ms", 0L)

        snapshot = WeatherSnapshot(
            mode = mode,
            cityLabel = city,
            latitude = lat,
            longitude = lon,
            temperatureC = tempC,
            weatherCode = code,
            isDay = isDay,
            lastUpdatedMs = lastMs
        )
        loaded = true
    }

    suspend fun searchCities(query: String): Result<List<WeatherCityCandidate>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext Result.success(emptyList())
        try {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=tr&format=json")
            val body = httpGet(url)
            val root = JSONObject(body)
            val arr = root.optJSONArray("results") ?: return@withContext Result.success(emptyList())
            val out = mutableListOf<WeatherCityCandidate>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                out.add(
                    WeatherCityCandidate(
                        name = obj.optString("name", ""),
                        admin1 = obj.optString("admin1", ""),
                        country = obj.optString("country", ""),
                        latitude = obj.optDouble("latitude", Double.NaN),
                        longitude = obj.optDouble("longitude", Double.NaN)
                    )
                )
            }
            Result.success(out.filter { it.name.isNotBlank() && !it.latitude.isNaN() && !it.longitude.isNaN() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun selectCity(context: Context, candidate: WeatherCityCandidate): Boolean {
        ensureLoaded(context)
        val label = candidate.name.ifBlank { candidate.displayTitle }
        saveCoordinates(
            context = context,
            mode = "city",
            cityLabel = label,
            lat = candidate.latitude,
            lon = candidate.longitude
        )
        return fetchAndPersist(context, candidate.latitude, candidate.longitude, "city", label)
    }

    suspend fun selectCityByName(context: Context, cityName: String): Boolean {
        ensureLoaded(context)
        snapshot = snapshot.copy(isLoading = true, errorMessage = null)
        val result = searchCities(cityName)
        val first = result.getOrNull()?.firstOrNull()
        return if (first != null) {
            selectCity(context, first)
        } else {
            val err = result.exceptionOrNull()?.let { "Bağlantı hatası" } ?: "Şehir bulunamadı"
            snapshot = snapshot.copy(isLoading = false, errorMessage = err)
            false
        }
    }

    suspend fun refreshFromDeviceLocation(context: Context): Boolean {
        ensureLoaded(context)
        if (!hasCoarseLocationPermission(context)) {
            snapshot = snapshot.copy(isLoading = false, errorMessage = "Konum izni verilmedi")
            return false
        }
        snapshot = snapshot.copy(isLoading = true, errorMessage = null)
        val location = resolveCurrentOrLastLocation(context)
        if (location == null) {
            snapshot = snapshot.copy(isLoading = false, errorMessage = "Konum alınamadı, şehir seçebilirsiniz")
            return false
        }
        val cityName = resolveCityNameFromCoords(context, location.latitude, location.longitude)
        saveCoordinates(
            context = context,
            mode = "gps",
            cityLabel = cityName,
            lat = location.latitude,
            lon = location.longitude
        )
        return fetchAndPersist(context, location.latitude, location.longitude, "gps", cityName)
    }

    suspend fun refreshIfNeeded(context: Context, force: Boolean = false): Boolean {
        ensureLoaded(context)
        val cur = snapshot
        if (!cur.hasCoordinates) return false
        val age = System.currentTimeMillis() - cur.lastUpdatedMs
        if (!force && cur.temperatureC != null && age in 0 until STALE_THRESHOLD_MS) {
            return true
        }
        if (!isNetworkAvailable(context)) {
            if (force) {
                snapshot = snapshot.copy(isLoading = false, errorMessage = "İnternet bağlantısı yok")
            }
            return false
        }
        return fetchAndPersist(context, cur.latitude, cur.longitude, cur.mode, cur.cityLabel)
    }

    fun clearWeather(context: Context) {
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .remove("weather_mode")
            .remove("weather_city_label")
            .remove("weather_lat")
            .remove("weather_lon")
            .remove("weather_temp_c")
            .remove("weather_code")
            .remove("weather_is_day")
            .remove("weather_last_updated_ms")
            .apply()
        snapshot = WeatherSnapshot()
        loaded = true
    }

    fun hasCoarseLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    private fun saveCoordinates(
        context: Context,
        mode: String,
        cityLabel: String,
        lat: Double,
        lon: Double
    ) {
        AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
            .putString("weather_mode", mode)
            .putString("weather_city_label", cityLabel)
            .putString("weather_lat", lat.toString())
            .putString("weather_lon", lon.toString())
            .apply()
        snapshot = snapshot.copy(
            mode = mode,
            cityLabel = cityLabel,
            latitude = lat,
            longitude = lon,
            errorMessage = null
        )
    }

    private suspend fun fetchAndPersist(
        context: Context,
        lat: Double,
        lon: Double,
        mode: String,
        cityLabel: String
    ): Boolean {
        snapshot = snapshot.copy(isLoading = true, errorMessage = null)
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(
                    String.format(
                        Locale.US,
                        "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,is_day&timezone=auto",
                        lat,
                        lon
                    )
                )
                val body = httpGet(url)
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val temp = current.getDouble("temperature_2m").roundToInt()
                val code = current.optInt("weather_code", 0)
                val isDay = current.optInt("is_day", 1) == 1
                val nowMs = System.currentTimeMillis()

                AppPreferencesManager.prefs(context, AppPrefStore.MAIN).edit()
                    .putString("weather_mode", mode)
                    .putString("weather_city_label", cityLabel)
                    .putString("weather_lat", lat.toString())
                    .putString("weather_lon", lon.toString())
                    .putInt("weather_temp_c", temp)
                    .putInt("weather_code", code)
                    .putBoolean("weather_is_day", isDay)
                    .putLong("weather_last_updated_ms", nowMs)
                    .apply()

                withContext(Dispatchers.Main) {
                    snapshot = WeatherSnapshot(
                        mode = mode,
                        cityLabel = cityLabel,
                        latitude = lat,
                        longitude = lon,
                        temperatureC = temp,
                        weatherCode = code,
                        isDay = isDay,
                        lastUpdatedMs = nowMs,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                true
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    snapshot = snapshot.copy(
                        isLoading = false,
                        errorMessage = "Hava durumu güncellenemedi"
                    )
                }
                false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun resolveCurrentOrLastLocation(context: Context): Location? = withContext(Dispatchers.Main) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var bestLast: Location? = null
        for (provider in providers) {
            try {
                if (lm.isProviderEnabled(provider)) {
                    val loc = lm.getLastKnownLocation(provider)
                    if (loc != null && (bestLast == null || loc.time > bestLast.time)) {
                        bestLast = loc
                    }
                }
            } catch (_: Exception) {
            }
        }
        val isRecent = bestLast != null && (System.currentTimeMillis() - bestLast.time) < 30 * 60 * 1000L
        if (isRecent) return@withContext bestLast

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeProvider = providers.firstOrNull { p ->
                try {
                    lm.isProviderEnabled(p)
                } catch (_: Exception) {
                    false
                }
            }
            if (activeProvider != null) {
                val fresh = suspendCancellableCoroutine<Location?> { cont ->
                    val signal = CancellationSignal()
                    cont.invokeOnCancellation { signal.cancel() }
                    try {
                        lm.getCurrentLocation(
                            activeProvider,
                            signal,
                            ContextCompat.getMainExecutor(context)
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    } catch (_: Exception) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
                if (fresh != null) return@withContext fresh
            }
        }
        bestLast
    }

    @Suppress("DEPRECATION")
    private suspend fun resolveCityNameFromCoords(context: Context, lat: Double, lon: Double): String =
        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale("tr", "TR"))
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                val first = addresses?.firstOrNull()
                first?.locality
                    ?: first?.subAdminArea
                    ?: first?.adminArea
                    ?: "Konumum"
            } catch (_: Exception) {
                "Konumum"
            }
        }

    private fun httpGet(url: URL): String {
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Açık"
        1, 2 -> "Az Bulutlu"
        3 -> "Çok Bulutlu"
        45, 48 -> "Sisli"
        51, 53, 55, 56, 57 -> "Çisenti"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Yağmurlu"
        71, 73, 75, 77, 85, 86 -> "Karlı"
        95, 96, 99 -> "Fırtınalı"
        else -> "Hava Durumu"
    }

    fun iconForWmoCode(code: Int, isDay: Boolean): ImageVector = when (code) {
        0 -> if (isDay) Icons.Default.WbSunny else Icons.Default.NightsStay
        1, 2, 3 -> Icons.Default.Cloud
        45, 48 -> Icons.Default.Grain
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Default.WaterDrop
        71, 73, 75, 77, 85, 86 -> Icons.Default.AcUnit
        95, 96, 99 -> Icons.Default.Thunderstorm
        else -> if (isDay) Icons.Default.WbSunny else Icons.Default.NightsStay
    }
}
