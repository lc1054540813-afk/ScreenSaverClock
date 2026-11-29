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

enum class WeatherType { SUNNY, RAINY, SNOWY }

@Composable
fun WeatherEffect(weather: WeatherType) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // 统一的时间流逝参数
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(Modifier.fillMaxSize()) {
        when (weather) {
            WeatherType.SUNNY -> {
                // 晴天：画个发光的太阳，或者一束光
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.Yellow.copy(alpha = 0.2f),
                        radius = 200f + progress * 50f,
                        center = Offset(size.width * 0.8f, size.height * 0.2f)
                    )
                }
            }
            WeatherType.RAINY -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val random = Random(123)
                    repeat(50) {
                        val x = random.nextFloat() * size.width
                        val y = (random.nextFloat() + progress) % 1.5f * size.height
                        drawLine(
                            color = Color.Cyan.copy(alpha = 0.4f),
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
                    repeat(40) {
                        val x = (random.nextFloat() + progress * 0.2f) % 1f * size.width
                        val y = (random.nextFloat() + progress * 0.5f) % 1.5f * size.height
                        drawCircle(
                            color = Color.White.copy(alpha = 0.6f),
                            radius = random.nextFloat() * 8f + 4f,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}