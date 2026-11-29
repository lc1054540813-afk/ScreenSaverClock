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
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.math.cos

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

enum class ClockStyle { CLASSIC, DVD, ANALOG, FLIP }

@Composable
fun ClockScreen() {
    var clockStyle by remember { mutableStateOf(ClockStyle.CLASSIC) }
    var weather by remember { mutableStateOf(WeatherType.CLOUDY) }
    var showSettings by remember { mutableStateOf(false) }

    // 打开时获取真实天气
    LaunchedEffect(Unit) {
        weather = WeatherRepository.fetchWeather()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showSettings = !showSettings }
    ) {
        // 背景天气动画
        WeatherEffect(weather)

        // 核心时钟渲染
        when (clockStyle) {
            ClockStyle.CLASSIC -> ClassicClock()
            ClockStyle.DVD -> DvdClock()
            ClockStyle.ANALOG -> {
                // ... 圆盘逻辑保持不动
                var phase by remember { mutableStateOf(0f) }
                LaunchedEffect(Unit) {
                    while(true) { phase += 0.1f; delay(1000) }
                }
                val dx = (sin(phase.toDouble() / 5.0) * 30).toFloat()
                val dy = (cos(phase.toDouble() / 7.0) * 20).toFloat()

                Box(
                    modifier = Modifier.fillMaxSize().offset(x = dx.dp, y = dy.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnalogClock()
                }
            }
            // 【加在这里】渲染翻页时钟
            ClockStyle.FLIP -> FlipClock()
        }

        // 底部设置面板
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
                    // 【加在这里】翻页按钮
                    Button(onClick = { clockStyle = ClockStyle.FLIP }) { Text("翻页") }
                }
                Spacer(Modifier.height(10.dp))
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