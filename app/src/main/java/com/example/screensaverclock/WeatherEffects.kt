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
    
    // 统一的时间流逝参数 (控制下落速度和飘动)
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(Modifier.fillMaxSize()) {
        when (weather) {
            WeatherType.SUNNY -> {
                // 晴天：整个屏幕有多个光晕缓缓移动
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(111)
                    repeat(3) { i ->
                        val baseX = random.nextFloat() * size.width
                        val baseY = random.nextFloat() * size.height
                        // 缓慢画圈移动
                        val x = baseX + sin((progress * 2 * Math.PI + i).toFloat()) * 100f
                        val y = baseY + kotlin.math.cos((progress * 2 * Math.PI + i).toFloat()) * 100f
                        
                        drawCircle(
                            color = Color.Yellow.copy(alpha = 0.08f),
                            radius = 250f + random.nextFloat() * 150f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
            WeatherType.RAINY -> {
                // 下雨：全屏雨滴
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(123)
                    repeat(100) { // 100滴雨
                        val x = random.nextFloat() * size.width
                        // 加上 progress 让雨滴往下落
                        val y = (random.nextFloat() + progress) % 1.5f * size.height
                        drawLine(
                            color = Color.Cyan.copy(alpha = 0.4f),
                            start = Offset(x, y),
                            // 雨滴倾斜
                            end = Offset(x - 30f, y + 150f),
                            strokeWidth = 5f
                        )
                    }
                }
            }
            WeatherType.SNOWY -> {
                // 下雪：全屏雪花飘落
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(456)
                    repeat(80) { // 80片雪花
                        // x 轴加一点正弦波动，模拟左右飘
                        val baseX = random.nextFloat() * size.width
                        val x = baseX + sin((progress * 4 * Math.PI + baseX).toFloat()) * 40f
                        val y = (random.nextFloat() + progress * 0.4f) % 1.5f * size.height
                        
                        drawCircle(
                            color = Color.White.copy(alpha = 0.7f),
                            radius = random.nextFloat() * 8f + 4f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
            WeatherType.CLOUDY, WeatherType.UNKNOWN -> {
                // 多云：全屏大块云朵阴影飘过
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(789)
                    repeat(6) { i ->
                        val x = (random.nextFloat() * size.width + progress * 300f * (i + 1)) % (size.width + 400f) - 200f
                        val y = random.nextFloat() * size.height
                        
                        drawCircle(
                            color = Color.LightGray.copy(alpha = 0.04f),
                            radius = 300f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}