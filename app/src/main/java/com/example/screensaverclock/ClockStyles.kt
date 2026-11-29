package com.example.screensaverclock

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// 1. 经典数字时钟 (全屏漫游版)
@Composable
fun ClassicClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    val density = LocalDensity.current
    val textSize = 80.sp // 大字号
    val textDp = with(density) { textSize.toDp() }
    
    // 粗略估算文字占据的像素宽高
    val textWidthPx = with(density) { (textDp * 2.5f).toPx() } 
    val textHeightPx = with(density) { (textDp * 1.2f).toPx() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val maxHeightPx = constraints.maxHeight.toFloat()
        
        // 初始位置在屏幕中央
        var x by remember { mutableStateOf((maxWidthPx - textWidthPx) / 2f) }
        var y by remember { mutableStateOf((maxHeightPx - textHeightPx) / 2f) }
        
        // 移动速度，每次刷新移动的像素
        var dx by remember { mutableStateOf(2.5f) }
        var dy by remember { mutableStateOf(3.5f) }

        LaunchedEffect(maxWidthPx, maxHeightPx) {
            while (true) {
                withFrameMillis {
                    x += dx
                    y += dy

                    // 碰到边缘反弹
                    if (x <= 0) { x = 0f; dx = -dx }
                    else if (x >= maxWidthPx - textWidthPx) { x = maxWidthPx - textWidthPx; dx = -dx }

                    if (y <= 0) { y = 0f; dy = -dy }
                    else if (y >= maxHeightPx - textHeightPx) { y = maxHeightPx - textHeightPx; dy = -dy }
                }
            }
        }

        Text(
            text = String.format("%02d:%02d", time.hour, time.minute),
            color = Color.White,
            fontSize = textSize,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Light,
            // 使用像素级绝对定位
            modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }
        )
    }
}

// 2. DVD 漂移时钟 (保留之前的像素级修正)
@Composable
fun DvdClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    val density = LocalDensity.current
    val textWidthPx = with(density) { 200.dp.toPx() }
    val textHeightPx = with(density) { 80.dp.toPx() }
    val safeMargin = with(density) { 20.dp.toPx() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val maxHeightPx = constraints.maxHeight.toFloat()

        var x by remember { mutableStateOf((maxWidthPx - textWidthPx) / 2) }
        var y by remember { mutableStateOf((maxHeightPx - textHeightPx) / 2) }
        
        var dx by remember { mutableStateOf(4f) }
        var dy by remember { mutableStateOf(4f) }
        var color by remember { mutableStateOf(Color.Cyan) }
        val colors = listOf(Color.Cyan, Color.Magenta, Color.Yellow, Color.Green, Color.Red)

        LaunchedEffect(maxWidthPx, maxHeightPx) {
            while (true) {
                withFrameMillis {
                    x += dx
                    y += dy

                    if (x <= safeMargin) { x = safeMargin; dx = -dx; color = colors.random() }
                    else if (x + textWidthPx >= maxWidthPx - safeMargin) { x = maxWidthPx - textWidthPx - safeMargin; dx = -dx; color = colors.random() }

                    if (y <= safeMargin) { y = safeMargin; dy = -dy; color = colors.random() }
                    else if (y + textHeightPx >= maxHeightPx - safeMargin) { y = maxHeightPx - textHeightPx - safeMargin; dy = -dy; color = colors.random() }
                }
            }
        }

        Text(
            text = String.format("%02d:%02d", time.hour, time.minute),
            color = color,
            fontSize = 60.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.offset { IntOffset(x.roundToInt(), y.roundToInt()) }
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

        drawCircle(Color.White, radius, center, style = Stroke(4f))

        for (i in 0 until 12) {
            val angle = Math.PI / 6 * i
            val start = Offset((center.x + (radius - 20) * sin(angle)).toFloat(), (center.y - (radius - 20) * cos(angle)).toFloat())
            val end = Offset((center.x + radius * sin(angle)).toFloat(), (center.y - radius * cos(angle)).toFloat())
            drawLine(Color.White, start, end, strokeWidth = 4f)
        }

        val hourAngle = (time.hour % 12 + time.minute / 60f) * (Math.PI / 6) - Math.PI / 2
        drawLine(Color.White, center, Offset((center.x + radius * 0.5 * cos(hourAngle)).toFloat(), (center.y + radius * 0.5 * sin(hourAngle)).toFloat()), strokeWidth = 12f)

        val minAngle = time.minute * (Math.PI / 30) - Math.PI / 2
        drawLine(Color.White, center, Offset((center.x + radius * 0.7 * cos(minAngle)).toFloat(), (center.y + radius * 0.7 * sin(minAngle)).toFloat()), strokeWidth = 8f)

        val secAngle = time.second * (Math.PI / 30) - Math.PI / 2
        drawLine(Color.Red, center, Offset((center.x + radius * 0.8 * cos(secAngle)).toFloat(), (center.y + radius * 0.8 * sin(secAngle)).toFloat()), strokeWidth = 4f)
    }
}