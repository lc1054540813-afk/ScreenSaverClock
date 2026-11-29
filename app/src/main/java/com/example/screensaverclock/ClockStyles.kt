package com.example.screensaverclock

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.sin

// 1. 经典数字时钟 (原版)
@Composable
fun ClassicClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }
    Text(
        text = String.format("%02d:%02d", time.hour, time.minute),
        color = Color.White,
        fontSize = 80.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Light
    )
}

// 2. DVD 漂移时钟
@Composable
fun DvdClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    var x by remember { mutableStateOf(100f) }
    var y by remember { mutableStateOf(100f) }
    var dx by remember { mutableStateOf(2f) }
    var dy by remember { mutableStateOf(2f) }
    var color by remember { mutableStateOf(Color.Cyan) }
    val colors = listOf(Color.Cyan, Color.Magenta, Color.Yellow, Color.Green, Color.Red)

    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis {
                // 假设屏幕宽高(简单用固定值估算，实际可用 BoxWithConstraints)
                x += dx
                y += dy
                if (x < 0 || x > 800) { dx = -dx; color = colors.random() }
                if (y < 0 || y > 600) { dy = -dy; color = colors.random() }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Text(
            text = String.format("%02d:%02d", time.hour, time.minute),
            color = color,
            fontSize = 60.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.offset(x.dp, y.dp)
        )
    }
}

// 3. 老式圆盘时钟
@Composable
fun AnalogClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    Canvas(modifier = Modifier.size(300.dp)) {
        val radius = size.minDimension / 2
        val center = Offset(size.width / 2, size.height / 2)

        // 画表盘
        drawCircle(Color.White, radius, center, style = Stroke(4f))

        // 画刻度
        for (i in 0 until 12) {
            val angle = Math.PI / 6 * i
            val start = Offset(
                (center.x + (radius - 20) * sin(angle)).toFloat(),
                (center.y - (radius - 20) * cos(angle)).toFloat()
            )
            val end = Offset(
                (center.x + radius * sin(angle)).toFloat(),
                (center.y - radius * cos(angle)).toFloat()
            )
            drawLine(Color.White, start, end, strokeWidth = 4f)
        }

        // 画时针
        val hourAngle = (time.hour % 12 + time.minute / 60f) * (Math.PI / 6) - Math.PI / 2
        drawLine(
            Color.White,
            center,
            Offset(
                (center.x + radius * 0.5 * cos(hourAngle)).toFloat(),
                (center.y + radius * 0.5 * sin(hourAngle)).toFloat()
            ),
            strokeWidth = 12f
        )

        // 画分针
        val minAngle = time.minute * (Math.PI / 30) - Math.PI / 2
        drawLine(
            Color.White,
            center,
            Offset(
                (center.x + radius * 0.7 * cos(minAngle)).toFloat(),
                (center.y + radius * 0.7 * sin(minAngle)).toFloat()
            ),
            strokeWidth = 8f
        )

        // 画秒针
        val secAngle = time.second * (Math.PI / 30) - Math.PI / 2
        drawLine(
            Color.Red,
            center,
            Offset(
                (center.x + radius * 0.8 * cos(secAngle)).toFloat(),
                (center.y + radius * 0.8 * sin(secAngle)).toFloat()
            ),
            strokeWidth = 4f
        )
    }
}