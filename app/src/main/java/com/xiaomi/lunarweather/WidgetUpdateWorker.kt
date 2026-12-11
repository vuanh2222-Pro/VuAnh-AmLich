package com.xiaomi.lunarweather

import android.Manifest
import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

class WidgetUpdateWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val prefs = appContext.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
        var lat = prefs.getFloat("lat", 21.0285f).toDouble()
        var lon = prefs.getFloat("lon", 105.8542f).toDouble()

        val hasFine = ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            appContext, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            try {
                val fused = LocationServices.getFusedLocationProviderClient(appContext)
                val loc = fused.lastLocation.await()
                if (loc != null) {
                    lat = loc.latitude
                    lon = loc.longitude
                    prefs.edit().putFloat("lat", lat.toFloat()).putFloat("lon", lon.toFloat()).apply()
                    val geo = Geocoder(appContext, Locale("vi", "VN"))
                    @Suppress("DEPRECATION")
                    val addr = geo.getFromLocation(lat, lon, 1)?.firstOrNull()
                    val cityName = addr?.subAdminArea ?: addr?.adminArea
                    if (!cityName.isNullOrBlank()) {
                        prefs.edit().putString("w_city", cityName).apply()
                    }
                }
            } catch (_: Exception) { }
        }

        val weather = WeatherService.fetchWeather(lat, lon)
        if (weather != null) {
            prefs.edit()
                .putInt("w_temp", weather.temp)
                .putInt("w_min", weather.minTemp)
                .putInt("w_max", weather.maxTemp)
                .putInt("w_hum", weather.humidity)
                .putString("w_desc", weather.description)
                .putString("w_emoji", weather.emoji)
                .apply()
        }

        val mgr = AppWidgetManager.getInstance(appContext)
        val ids = mgr.getAppWidgetIds(ComponentName(appContext, LunarWeatherWidget::class.java))
        for (id in ids) {
            LunarWeatherWidget.updateWidgetUI(appContext, mgr, id)
        }
        Result.success()
    }
}
