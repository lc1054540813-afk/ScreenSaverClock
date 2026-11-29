package com.example.screensaverclock

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color.Black)) {
                ClockScreen()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

enum class ClockStyle { CLASSIC, DVD, ANALOG }

@Composable
fun ClockScreen() {
    var clockStyle by remember { mutableStateOf(ClockStyle.CLASSIC) }
    var weather by remember { mutableStateOf(WeatherType.CLOUDY) } // 默认多云
    var showSettings by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    // 打开时获取真实天气
    LaunchedEffect(Unit) {
        weather = WeatherRepository.fetchWeather()
    }

    // 每秒更新时间
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    // 缓慢漂移防烧屏
    var phase by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            phase += 0.5f
            delay(1000)
        }
    }
    val dx = (kotlin.math.sin(phase.toDouble() / 47.0) * 15).toFloat()
    val dy = (kotlin.math.cos(phase.toDouble() / 71.0) * 10).toFloat()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showSettings = !showSettings }
    ) {
        // 真实天气背景
        WeatherEffect(weather)

        // 漂移的时间
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = dx.dp, y = dy.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = now.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)),
                    color = Color.Gray,
                    fontSize = 20.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(20.dp))
                
                when (clockStyle) {
                    ClockStyle.CLASSIC -> ClassicClock()
                    ClockStyle.DVD -> DvdClock()
                    ClockStyle.ANALOG -> AnalogClock()
                }
            }
        }

        // 设置面板
        if (showSettings) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 50.dp)
                    .background(Color.DarkGray.copy(alpha = 0.8f), CircleShape)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("时钟样式", color = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { clockStyle = ClockStyle.CLASSIC }) { Text("经典") }
                    Button(onClick = { clockStyle = ClockStyle.DVD }) { Text("DVD") }
                    Button(onClick = { clockStyle = ClockStyle.ANALOG }) { Text("圆盘") }
                }
                Spacer(Modifier.height(10.dp))
                // 天气现在自动获取，这里只做个展示
                Text("当前天气: ${when(weather) {
                    WeatherType.SUNNY -> "晴天"
                    WeatherType.RAINY -> "下雨"
                    WeatherType.SNOWY -> "下雪"
                    WeatherType.CLOUDY, WeatherType.UNKNOWN -> "多云/未知"
                }}", color = Color.Cyan)
            }
        }
    }
}