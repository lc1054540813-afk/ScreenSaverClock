package com.example.screensaverclock

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 屏幕常亮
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
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClockScreen() {
    var showSeconds by rememberSaveable { mutableStateOf(true) }
    var use24Hour by rememberSaveable { mutableStateOf(true) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var phase by remember { mutableStateOf(0f) }

    // 对齐到整秒刷新，同时推进漂移相位
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            phase += 1f
            delay(1000L - System.currentTimeMillis() % 1000L)
        }
    }

    val timeFormatter = remember(use24Hour) {
        DateTimeFormatter.ofPattern(
            if (use24Hour) "HH:mm" else "h:mm",
            Locale.getDefault()
        )
    }
    val secondFormatter = remember { DateTimeFormatter.ofPattern("ss") }
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .combinedClickable(
                onClick = { showSeconds = !showSeconds },
                onLongClick = { use24Hour = !use24Hour }
            ),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val mainSp = with(density) {
            minOf(maxWidth / 3.6f, maxHeight / 2.4f).toSp()
        }
        val dateSp = with(density) { (maxHeight / 22f).toSp() }
        val secSp = with(density) {
            minOf(maxWidth / 10f, maxHeight / 8f).toSp()
        }

        // 缓慢漂移，防止 OLED 烧屏
        val dx = sin(phase.toDouble() / 47.0).toFloat() * 16f
        val dy = cos(phase.toDouble() / 71.0).toFloat() * 12f

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.offset(x = dx.dp, y = dy.dp)
        ) {
            Text(
                text = now.format(dateFormatter),
                color = Color(0xFF8A8F98),
                fontSize = dateSp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = now.format(timeFormatter),
                color = Color.White,
                fontSize = mainSp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Light
            )

            if (showSeconds) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = now.format(secondFormatter),
                    color = Color(0xFF5F6368),
                    fontSize = secSp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}