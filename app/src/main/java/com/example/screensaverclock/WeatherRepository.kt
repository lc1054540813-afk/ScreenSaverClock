package com.example.screensaverclock

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

enum class WeatherType { SUNNY, RAINY, SNOWY, CLOUDY, UNKNOWN }

object WeatherRepository {
    // 使用免费的 wttr.in 接口，?format=%C 只返回当前天气状况（如 Sunny, Rain, Snow）
    suspend fun fetchWeather(): WeatherType = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://wttr.in/?format=%C")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val responseCode = connection.responseCode
            if (responseCode == 200) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }.trim().lowercase()
                connection.disconnect()

                // 根据返回的文字判断天气类型
                when {
                    response.contains("rain") || response.contains("shower") || response.contains("drizzle") -> WeatherType.RAINY
                    response.contains("snow") || response.contains("blizzard") || response.contains("ice") -> WeatherType.SNOWY
                    response.contains("sun") || response.contains("clear") -> WeatherType.SUNNY
                    else -> WeatherType.CLOUDY
                }
            } else {
                WeatherType.UNKNOWN
            }
        } catch (e: Exception) {
            e.printStackTrace()
            WeatherType.UNKNOWN
        }
    }
}