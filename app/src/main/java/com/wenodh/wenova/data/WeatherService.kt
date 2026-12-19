package com.wenodh.wenova.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class WeatherSnapshot(
    val city: String,
    val temperatureC: Int,
    val feelsLikeC: Int,
    val humidityPercent: Int,
    val windKph: Int,
    val description: String,
    val isDay: Boolean,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

object WeatherService {
    fun fetch(city: String): WeatherSnapshot {
        require(city.isNotBlank()) { "Enter a city first." }
        val encoded = URLEncoder.encode(city.trim(), "UTF-8")
        val location = getJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
            .optJSONArray("results")?.optJSONObject(0)
            ?: throw IllegalStateException("City not found. Try a nearby larger city.")
        val latitude = location.getDouble("latitude")
        val longitude = location.getDouble("longitude")
        val resolvedCity = location.optString("name", city)
        val country = location.optString("country", "")
        val forecast = getJson(
            "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m&timezone=auto"
        )
        val current = forecast.getJSONObject("current")
        return WeatherSnapshot(
            city = listOf(resolvedCity, country).filter { it.isNotBlank() }.joinToString(", "),
            temperatureC = current.getDouble("temperature_2m").toInt(),
            feelsLikeC = current.getDouble("apparent_temperature").toInt(),
            humidityPercent = current.getInt("relative_humidity_2m"),
            windKph = current.getDouble("wind_speed_10m").toInt(),
            description = weatherDescription(current.getInt("weather_code")),
            isDay = current.optInt("is_day", 1) == 1
        )
    }

    private fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode !in 200..299) throw IllegalStateException("Weather service unavailable.")
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    fun weatherDescription(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Conditions unavailable"
    }
}
