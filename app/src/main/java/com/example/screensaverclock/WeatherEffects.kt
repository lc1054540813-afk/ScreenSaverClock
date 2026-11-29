package com.example.screensaverclock

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WeatherEffect(weather: WeatherType) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // 使用无限循环线性动画，让时间平滑流逝
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(Modifier.fillMaxSize()) {
        when (weather) {
            WeatherType.SUNNY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 每一帧基于时间计算，保证丝滑
                    val random = Random(111)
                    repeat(4) { i ->
                        // 基础位置基于随机数
                        val baseX = random.nextFloat() * size.width
                        val baseY = random.nextFloat() * size.height
                        
                        // 叠加正弦波运动，让光晕缓缓浮动（不重置）
                        val offsetX = sin((progress * 2 * Math.PI + i * 1.5).toFloat()) * 150f
                        val offsetY = kotlin.math.cos((progress * 2 * Math.PI + i * 1.5).toFloat()) * 150f
                        
                        drawCircle(
                            color = Color.Yellow.copy(alpha = 0.1f),
                            radius = 250f + random.nextFloat() * 150f,
                            center = Offset(baseX + offsetX, baseY + offsetY)
                        )
                    }
                }
            }
            WeatherType.RAINY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(123)
                    repeat(100) {
                        val x = random.nextFloat() * size.width
                        // 雨滴持续往下落
                        val y = ((random.nextFloat() + progress) % 1.5f) * size.height
                        drawLine(
                            color = Color.Cyan.copy(alpha = 0.3f),
                            start = Offset(x, y),
                            end = Offset(x - 20f, y + 100f),
                            strokeWidth = 3f
                        )
                    }
                }
            }
            WeatherType.SNOWY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(456)
                    repeat(80) {
                        val baseX = random.nextFloat() * size.width
                        // 雪花左右摇摆
                        val x = baseX + sin((progress * 6 * Math.PI + baseX).toFloat()) * 30f
                        val y = ((random.nextFloat() + progress * 0.5f) % 1.5f) * size.height
                        
                        drawCircle(
                            color = Color.White.copy(alpha = 0.6f),
                            radius = random.nextFloat() * 6f + 3f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
            WeatherType.CLOUDY, WeatherType.UNKNOWN -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(789)
                    repeat(5) {
                        val baseX = (random.nextFloat() * size.width + progress * size.width) % (size.width + 400f) - 200f
                        val baseY = random.nextFloat() * size.height
                        drawCircle(
                            color = Color.LightGray.copy(alpha = 0.05f),
                            radius = 300f,
                            center = Offset(baseX, baseY)
                        )
                    }
                }
            }
        }
    }
}