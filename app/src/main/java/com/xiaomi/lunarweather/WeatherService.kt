package com.xiaomi.lunarweather

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

data class WeatherData(
    val temp: Int,
    val minTemp: Int,
    val maxTemp: Int,
    val humidity: Int,
    val description: String,
    val emoji: String
)

object WeatherService {
    fun fetchWeather(lat: Double, lon: Double): WeatherData? {
        return try {
            val urlStr = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,relative_humidity_2m,weather_code" +
                    "&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(response)
            val current = json.getJSONObject("current")
            val daily = json.getJSONObject("daily")

            val temp = current.getDouble("temperature_2m").roundToInt()
            val humidity = current.getInt("relative_humidity_2m")
            val code = current.getInt("weather_code")
            val maxT = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt()
            val minT = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt()

            val (desc, emoji) = decodeWmoCode(code)
            WeatherData(temp, minT, maxT, humidity, desc, emoji)
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeWmoCode(code: Int): Pair<String, String> = when (code) {
        0 -> "Trời quang" to "☀️"
        1, 2 -> "Ít mây" to "🌤️"
        3 -> "Nhiều mây" to "☁️"
        45, 48 -> "Sương mù" to "🌫️"
        51, 53, 55 -> "Mưa phùn" to "🌦️"
        61, 63, 65 -> "Có mưa" to "🌧️"
        80, 81, 82 -> "Mưa rào" to "🌦️"
        95, 96, 99 -> "Dông bão" to "⛈️"
        else -> "Mát mẻ" to "⛅"
    }
}
