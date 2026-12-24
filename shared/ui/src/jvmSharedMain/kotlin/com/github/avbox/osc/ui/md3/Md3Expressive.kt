package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * MD3 Expressive 加强版原语（feat/md3ex，效果图
 * onebox-md3ex-strong-v1）：花瓣 cookie 形状与波浪进度。
 * 配色仍走混合版 token（主色实心只用于主操作、选中浅容器），
 * 本文件只提供形态，不另存色板。
 */

/**
 * 花瓣 cookie 形状：9 瓣、径向振幅 9%（同效果图脚本
 * cookie(lobes=9, amp=0.09)）。极坐标采样 180 点连成闭合
 * 路径，任意尺寸等比缩放；用作播放钮/评分章/搜索钮/
 * 设置图标容器等 expressive 强调面。
 */
val CookieShape: Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val baseR = minOf(size.width, size.height) / 2f
    val steps = 180
    for (i in 0..steps) {
        val theta = 2.0 * PI * i / steps
        val r = baseR * (1.0 + 0.09 * cos(9.0 * theta)) / 1.09
        val x = cx + (r * cos(theta)).toFloat()
        val y = cy + (r * sin(theta)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/**
 * cookie 形按钮面：[size] 为直径（效果图 r 的两倍），
 * 内容居中。onClick 为空时只作装饰面（如评分章）。
 */
@Composable
fun CookieBadge(
    size: Dp,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .width(size)
            .height(size)
            .clip(CookieShape)
            .background(containerColor)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * 波浪进度（MD3ex LinearWavyProgressIndicator 形态）：
 * 已播段为正弦波（振幅 [amplitude]、波长 [wavelength]、
 * 线宽 [strokeWidth]），未播段为圆头直轨。高度 =
 * strokeWidth + amplitude*2，波峰不裁切。
 */
@Composable
fun WavyProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    strokeWidth: Dp = 4.dp,
    amplitude: Dp = 3.dp,
    wavelength: Dp = 28.dp,
) {
    val fraction = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier.height(strokeWidth + amplitude * 2)) {
        val strokePx = strokeWidth.toPx()
        val ampPx = amplitude.toPx()
        val wavePx = wavelength.toPx().coerceAtLeast(1f)
        val centerY = size.height / 2f
        val progressX = size.width * fraction
        // 未播直轨（全宽垫底，已播波浪压在其上）。
        drawLine(
            color = trackColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )
        if (progressX > 0f) {
            val path = Path()
            val stepPx = 2f
            var x = 0f
            while (x <= progressX) {
                val y = centerY + ampPx * sin(2.0 * PI * x / wavePx).toFloat()
                if (x == 0f) path.moveTo(x, y) else path.lineTo(x, y)
                x += stepPx
            }
            val endY = centerY + ampPx * sin(2.0 * PI * progressX / wavePx).toFloat()
            path.lineTo(progressX, endY)
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
    }
}
