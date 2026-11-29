package com.example.screensaverclock

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// 1. 经典数字时钟 (居中缓慢漂移防烧屏版)
@Composable
fun ClassicClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    // 防烧屏缓慢相位
    var phase by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            phase += 0.05f // 控制漂移速度
            delay(1000)
        }
    }

    // 上下左右画圈漂移，幅度为 40dp，极难察觉但防烧屏
    val dx = (sin(phase.toDouble()) * 40).toFloat()
    val dy = (cos(phase.toDouble()) * 40).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = dx.dp, y = dy.dp),
        contentAlignment = Alignment.Center
    ) {
        // 显示日期
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = LocalDateTime.now().format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)),
                color = Color.Gray,
                fontSize = 20.sp,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(20.dp))
            // 显示时间
            Text(
                text = String.format("%02d:%02d", time.hour, time.minute),
                color = Color.White,
                fontSize = 80.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light
            )
        }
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

// 4. 翻页时钟 (居中缓慢漂移防烧屏版)
@Composable
fun FlipClock() {
    var time by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            time = LocalTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    // 防烧屏缓慢相位
    var phase by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) { phase += 0.05f; delay(1000) }
    }
    val dx = (sin(phase.toDouble()) * 40).toFloat()
    val dy = (cos(phase.toDouble()) * 40).toFloat()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(x = dx.dp, y = dy.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 小时
            FlipCard(time.hour.toString().padStart(2, '0'))
            // 冒号
            Text(":", color = Color.Gray, fontSize = 60.sp)

            // 分钟
            FlipCard(time.minute.toString().padStart(2, '0'))
            // 冒号
            Text(":", color = Color.Gray, fontSize = 60.sp)

            // 秒数（使用稍小的字号或者同样的卡片，这里保持一致以形成整体感）
            FlipCard(time.second.toString().padStart(2, '0'))
        }
    }
}

@Composable
fun FlipCard(timeText: String) {
    // 使用阴影和圆角模拟翻页卡片
    Box(
        modifier = Modifier
            .width(110.dp)
            .height(150.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)) // 阴影增加立体感
            .background(Color(0xFF1E1E1E), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF333333), RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        // 数字
        Text(
            text = timeText,
            color = Color.White,
            fontSize = 90.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}