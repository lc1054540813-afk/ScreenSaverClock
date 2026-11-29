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
import kotlin.random.Random

// 如果你之前建了 WeatherType 枚举，这里删掉，用刚才 WeatherRepository.kt 里的那个

@Composable
fun WeatherEffect(weather: WeatherType) {
    val infiniteTransition = rememberInfiniteTransition()
    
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
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.Yellow.copy(alpha = 0.15f),
                        radius = 250f + progress * 50f,
                        center = Offset(size.width * 0.8f, size.height * 0.2f)
                    )
                }
            }
            WeatherType.RAINY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(123)
                    repeat(60) {
                        val x = random.nextFloat() * size.width
                        val y = (random.nextFloat() + progress) % 1.5f * size.height
                        drawLine(
                            color = Color.Cyan.copy(alpha = 0.3f),
                            start = Offset(x, y),
                            end = Offset(x - 20f, y + 100f),
                            strokeWidth = 4f
                        )
                    }
                }
            }
            WeatherType.SNOWY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(456)
                    repeat(50) {
                        val x = (random.nextFloat() + progress * 0.2f) % 1f * size.width
                        val y = (random.nextFloat() + progress * 0.3f) % 1.5f * size.height
                        drawCircle(
                            color = Color.White.copy(alpha = 0.5f),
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
                        val x = (random.nextFloat() * size.width + progress * 100f) % size.width
                        val y = random.nextFloat() * size.height * 0.5f
                        drawCircle(
                            color = Color.LightGray.copy(alpha = 0.05f),
                            radius = 200f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}