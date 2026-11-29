package com.example.screensaverclock

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.math.cos
import kotlin.random.Random

@Composable
fun WeatherEffect(weather: WeatherType) {
    var time by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                time += 0.02f // 全局速度，越小越慢
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (weather) {
            WeatherType.SUNNY -> SunnyEffect(time)
            WeatherType.RAINY -> RainEffect(time)
            WeatherType.SNOWY -> SnowEffect(time)
            WeatherType.CLOUDY, WeatherType.UNKNOWN -> CloudyEffect(time)
        }
    }
}

@Composable
fun SunnyEffect(time: Float) {
    val balls = remember {
        List(5) {
            mapOf(
                "speedX" to (Random.nextFloat() * 0.4f + 0.2f) * (if (Random.nextBoolean()) 1 else -1),
                "speedY" to (Random.nextFloat() * 0.4f + 0.2f) * (if (Random.nextBoolean()) 1 else -1),
                "radiusSpeed" to (Random.nextFloat() * 0.5f + 0.5f),
                "phase" to Random.nextFloat() * 10f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        balls.forEach { map ->
            // 真正的全屏覆盖：
            // x 在 [size.width * 0.1, size.width * 0.9] 之间移动
            val px = (sin(time * (map["speedX"] as Float) + (map["phase"] as Float)) * 0.4f + 0.5f) * size.width
            // y 在 [size.height * 0.1, size.height * 0.9] 之间移动（不偏科）
            val py = (cos(time * (map["speedY"] as Float) + (map["phase"] as Float)) * 0.4f + 0.5f) * size.height

            // 呼吸效果
            val radius = 300f + sin(time * (map["radiusSpeed"] as Float) + (map["phase"] as Float)) * 150f

            drawCircle(
                color = Color.Yellow.copy(alpha = 0.1f),
                radius = radius,
                center = Offset(px, py)
            )
        }
    }
}

// 以下是雨、雪、云保持不变（已经是无循环版本）
@Composable
fun RainEffect(time: Float) {
    val drops = remember {
        List(100) {
            mapOf("x" to Random.nextFloat(), "speed" to Random.nextFloat() * 2f + 1f, "phase" to Random.nextFloat() * 10f)
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        drops.forEach { map ->
            val x = (map["x"] as Float) * size.width
            val y = (sin(time * (map["speed"] as Float) + (map["phase"] as Float)) * 0.5f + 0.5f) * size.height
            drawLine(Color.Cyan.copy(alpha = 0.3f), start = Offset(x, y), end = Offset(x - 20f, y + 100f), strokeWidth = 4f)
        }
    }
}

@Composable
fun SnowEffect(time: Float) {
    val flakes = remember {
        List(80) { mapOf("x" to Random.nextFloat(), "speedY" to Random.nextFloat() * 0.5f + 0.2f, "phase" to Random.nextFloat() * 10f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { map ->
            val baseX = (map["x"] as Float) * size.width
            val y = (sin(time * (map["speedY"] as Float) + (map["phase"] as Float)) * 0.5f + 0.5f) * size.height
            val x = baseX + sin(time + (map["phase"] as Float)) * 40f
            drawCircle(Color.White.copy(alpha = 0.6f), radius = 5f + sin(time + (map["phase"] as Float)) * 3f, center = Offset(x, y))
        }
    }
}

@Composable
fun CloudyEffect(time: Float) {
    val clouds = remember {
        List(5) { mapOf("baseY" to Random.nextFloat(), "speed" to Random.nextFloat() * 0.1f + 0.05f, "phase" to Random.nextFloat() * 10f) }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        clouds.forEach { map ->
            val x = (sin(time * (map["speed"] as Float) + (map["phase"] as Float)) * 0.5f + 0.5f) * size.width
            val y = (map["baseY"] as Float) * size.height
            drawCircle(Color.LightGray.copy(alpha = 0.05f), radius = 300f + sin(time + (map["phase"] as Float)) * 100f, center = Offset(x, y))
        }
    }
}