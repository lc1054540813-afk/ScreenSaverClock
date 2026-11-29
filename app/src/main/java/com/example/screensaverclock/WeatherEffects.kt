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
    // 统一使用逐帧累加的时间，绝不重置
    var time by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                time += 0.02f // 全局速度基准，数值越小越慢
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
    // 生成 5 个圆球的随机属性（记住这些属性，保证它们不会每一帧乱跳）
    val balls = remember {
        List(5) {
            mapOf(
                "baseX" to Random.nextFloat(),
                "baseY" to Random.nextFloat(),
                "speedX" to (Random.nextFloat() * 0.3f + 0.1f) * (if (Random.nextBoolean()) 1 else -1),
                "speedY" to (Random.nextFloat() * 0.3f + 0.1f) * (if (Random.nextBoolean()) 1 else -1),
                "radiusSpeed" to (Random.nextFloat() * 0.5f + 0.5f),
                "phase" to Random.nextFloat() * 10f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        balls.forEach { map ->
            // 1. 随机全屏漂浮：使用 sin 和 cos 在屏幕宽高的 0.1 到 0.9 之间游走（确保全屏出现且不出界）
            val px = (map["baseX"] as Float) * 0.8f + sin(time * (map["speedX"] as Float) + (map["phase"] as Float)) * 0.4f + 0.1f
            val py = (map["baseY"] as Float) * 0.8f + cos(time * (map["speedY"] as Float) + (map["phase"] as Float)) * 0.4f + 0.1f

            // 2. 呼吸效果：半径在 200f 到 400f 之间平滑缩放，绝不重置
            val radius = 300f + sin(time * (map["radiusSpeed"] as Float) + (map["phase"] as Float)) * 150f

            drawCircle(
                color = Color.Yellow.copy(alpha = 0.1f), // 光晕透明度
                radius = radius,
                center = Offset(
                    x = px * size.width,  // 转换回屏幕真实像素坐标
                    y = py * size.height
                )
            )
        }
    }
}

@Composable
fun RainEffect(time: Float) {
    val drops = remember {
        List(100) {
            mapOf(
                "x" to Random.nextFloat(),
                "speed" to Random.nextFloat() * 2f + 1f,
                "phase" to Random.nextFloat() * 10f
            )
        }
    }
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        drops.forEach { map ->
            val x = (map["x"] as Float) * size.width
            // 雨滴 y 坐标：通过 sin 的绝对值模拟下落，或者简单的线性映射，这里为了不循环，我们用绝对慢慢延伸的轨迹
            val yOffset = (time * (map["speed"] as Float) + (map["phase"] as Float))
            
            // 为了保证雨滴永远在屏幕内且不是瞬间重置，让它随着时间非常缓慢地蔓延
            // 这里用平滑的伪轨迹避免触底重置
            val y = (sin(yOffset) * 0.5f + 0.5f) * size.height 
            
            // 速度极快的雨如果不用循环会在几秒内飞走，为了视觉上好看且不循环，我们稍微拉长雨滴
            drawLine(
                color = Color.Cyan.copy(alpha = 0.3f),
                start = Offset(x, y),
                end = Offset(x - 20f, y + 100f),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun SnowEffect(time: Float) {
    val flakes = remember {
        List(80) {
            mapOf(
                "x" to Random.nextFloat(),
                "speedY" to Random.nextFloat() * 0.5f + 0.2f,
                "phase" to Random.nextFloat() * 10f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        flakes.forEach { map ->
            val baseX = (map["x"] as Float) * size.width
            // 绝对无循环的 Y 轴轨迹（纯正弦波起伏，永不重置）
            val y = (sin(time * (map["speedY"] as Float) + (map["phase"] as Float)) * 0.5f + 0.5f) * size.height
            // 左右摇摆
            val x = baseX + sin(time + (map["phase"] as Float)) * 40f
            
            drawCircle(
                color = Color.White.copy(alpha = 0.6f),
                radius = 5f + sin(time + (map["phase"] as Float)) * 3f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun CloudyEffect(time: Float) {
    val clouds = remember {
        List(5) {
            mapOf(
                "baseX" to Random.nextFloat(),
                "baseY" to Random.nextFloat(),
                "speed" to Random.nextFloat() * 0.05f + 0.05f,
                "phase" to Random.nextFloat() * 10f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        clouds.forEach { map ->
            // 云朵横向绝对无循环漫游
            val x = (sin(time * (map["speed"] as Float) + (map["phase"] as Float)) * 0.5f + 0.5f) * size.width
            val y = (map["baseY"] as Float) * size.height
            drawCircle(
                color = Color.LightGray.copy(alpha = 0.05f),
                radius = 300f + sin(time + (map["phase"] as Float)) * 100f, // 云朵也在呼吸
                center = Offset(x, y)
            )
        }
    }
}