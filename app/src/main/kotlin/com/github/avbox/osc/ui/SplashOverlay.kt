package com.github.avbox.osc.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private var splashShownInProcess = false

private fun phase(progress: Float, start: Float, end: Float): Float {
    val raw = ((progress - start) / (end - start)).coerceIn(0f, 1f)
    return 1f - (1f - raw) * (1f - raw) * (1f - raw)
}

@Composable
fun SplashOverlay() {
    var visible by remember { mutableStateOf(!splashShownInProcess) }
    if (!visible) return
    val dark = LocalThemeConfig.current.isDark(isSystemInDarkTheme())
    // 底色与系统 splash（window_background）及 Miuix 画布连续：浅 #F7F7F7 / 深纯黑。
    val background = if (dark) Color(0xFF000000) else Color(0xFFF7F7F7)
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        splashShownInProcess = true
        progress.animateTo(1f, tween(durationMillis = 2600, easing = LinearEasing))
        visible = false
    }
    val t = progress.value
    val fadeOut = 1f - phase(t, 0.90f, 1f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(fadeOut)
            .background(background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                scope.launch {
                    progress.animateTo(1f, tween(durationMillis = 180, easing = LinearEasing))
                    visible = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(252.dp)) {
            val ring = phase(t, 0f, 0.40f)
            val stroke = 5.dp.toPx()
            val ringSize = 168.dp.toPx()
            val ringTopLeft = Offset(center.x - ringSize / 2f, center.y - ringSize / 2f)
            if (t > 0.50f) {
                for (i in 0..1) {
                    val ripple = ((t - 0.50f) * 1.6f + i * 0.5f) % 1f
                    val radius = ringSize / 2f + 10.dp.toPx() + ripple * 32.dp.toPx()
                    drawCircle(
                        color = Color(0xFF78C8FA).copy(alpha = 0.55f * (1f - ripple)),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(Color(0xFF56A8F5), Color(0xFFA5DCFF), Color(0xFF56A8F5)),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = 360f * ring,
                useCenter = false,
                topLeft = ringTopLeft,
                size = Size(ringSize, ringSize),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            val triRaw = ((t - 0.32f) / 0.22f).coerceIn(0f, 1f)
            if (triRaw > 0f) {
                val tri = phase(t, 0.32f, 0.54f) + 0.10f * sin(triRaw * PI.toFloat()) * (1f - triRaw)
                val cx = size.width / 2f
                val cy = size.height / 2f
                val x0 = cx - 24.dp.toPx() * tri
                val y0 = cy - 34.dp.toPx() * tri
                val y1 = cy + 34.dp.toPx() * tri
                val x1 = cx + 36.dp.toPx() * tri
                val r = 11.dp.toPx() * tri
                val path = Path().apply {
                    moveTo(x0, y0 + r)
                    lineTo(x0, y1 - r)
                    quadraticBezierTo(x0, y1, x0 + r * 0.87f, y1 - r * 0.5f)
                    lineTo(x1 - r * 0.87f, cy + r * 0.5f)
                    quadraticBezierTo(x1, cy, x1 - r * 0.87f, cy - r * 0.5f)
                    lineTo(x0 + r * 0.87f, y0 + r * 0.5f)
                    quadraticBezierTo(x0, y0, x0, y0 + r)
                    close()
                }
                drawPath(path, Color(0xFFA5DCFF))
            }
        }
    }
}
