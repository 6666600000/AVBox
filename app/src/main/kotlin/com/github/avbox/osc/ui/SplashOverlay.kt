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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.R
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import kotlinx.coroutines.launch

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
    val background = if (dark) Color(0xFF0D1119) else Color(0xFFE6EEFA)
    val textColor = if (dark) Color(0xFFF0F6FF) else Color(0xFF16202E)
    val subtitleColor = if (dark) Color(0xFFAAB9CD) else Color(0xFF5A6B80)
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        splashShownInProcess = true
        progress.animateTo(1f, tween(durationMillis = 2200, easing = LinearEasing))
        visible = false
    }
    val t = progress.value
    val fadeOut = 1f - phase(t, 0.92f, 1f)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(modifier = Modifier.size(76.dp)) {
                    val ring = phase(t, 0f, 0.42f)
                    val stroke = 8.dp.toPx()
                    val inset = stroke / 2f
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(Color(0xFF5AAAF3), Color(0xFF8CD2FF), Color(0xFF5AAAF3)),
                            center = center
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * ring,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    val tri = phase(t, 0.35f, 0.55f)
                    if (tri > 0f) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val path = Path().apply {
                            moveTo(cx - 13.dp.toPx() * tri, cy - 17.dp.toPx() * tri)
                            lineTo(cx - 13.dp.toPx() * tri, cy + 17.dp.toPx() * tri)
                            lineTo(cx + 18.dp.toPx() * tri, cy)
                            close()
                        }
                        drawPath(path, Color(0xFF8CD2FF))
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Row {
                    "neBox".forEachIndexed { index, char ->
                        val p = phase(t, 0.30f + index * 0.07f, 0.55f + index * 0.07f)
                        Text(
                            text = char.toString(),
                            color = textColor,
                            fontSize = 50.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .alpha(p)
                                .offset(y = (18f * (1f - p)).dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .width((300f * phase(t, 0.62f, 0.87f)).dp)
                    .height(2.dp)
                    .background(Color(0xFF66B8F3))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                color = subtitleColor,
                fontSize = 16.sp,
                modifier = Modifier.alpha(phase(t, 0.70f, 0.95f))
            )
        }
    }
}
