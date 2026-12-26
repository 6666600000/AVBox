package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator as M3LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * MD3 Expressive 强调形原语：花瓣 cookie 形状（Expressive
 * 强调形保留）与波浪进度（原生 LinearWavyProgressIndicator）。
 * 配色走混合版 token，本文件只提供形态。
 */

/**
 * 花瓣 cookie 形状：9 瓣、径向振幅 9%。极坐标采样 180 点
 * 连成闭合路径，任意尺寸等比缩放；用作播放钮/评分章/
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
 * cookie 形按钮面：[size] 为直径，内容居中。onClick 为空时
 * 只作装饰面（如评分章）；可点时带 ripple/state layer 与
 * Button 语义，[contentDescription] 作无障碍标签。
 */
@Composable
fun CookieBadge(
    size: Dp,
    containerColor: Color,
    modifier: Modifier = Modifier,
    shadowElevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .width(size)
            .height(size)
            // 播放器修复批：cookie 落影（mockup drop-shadow），
            // 默认 0 不影响评分章等存量调用。
            .shadow(shadowElevation, CookieShape, clip = false)
            .clip(CookieShape)
            .background(containerColor)
            .then(
                if (onClick != null) {
                    Modifier
                        .semantics {
                            if (contentDescription != null) {
                                this.contentDescription = contentDescription
                            }
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(),
                            role = Role.Button,
                            onClickLabel = contentDescription,
                            onClick = onClick,
                        )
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
 * wavy 相位动画开关（流畅度批 3）：官方组件无暂停相位
 * 的开关，非目标页/滚动中由宿主（MainScreen pager）置
 * false 改静态波形，避免相邻两页多条 wavy 逐帧重绘与
 * 页面位移抢帧。默认 true，独立页（直播 Activity 等）
 * 行为不变。偏差登记：静态轨为自绘，波形/颜色/高度
 * 与原生同 token（stroke 4 / amplitude 3 / wavelength
 * 28 + track gap + 末端 stop dot），只停相位。
 */
val LocalWavyAnimationEnabled = compositionLocalOf { true }

/**
 * 波浪进度：原生 LinearWavyProgressIndicator（相位动画/
 * 端点 flatten/track gap 全原生）。[strokeWidth]/[amplitude]/
 * [wavelength] 保留签名面，形态走原生 token。
 * [LocalWavyAnimationEnabled] 为 false 时自绘静态波形。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    val animated = LocalWavyAnimationEnabled.current
    val clamped = progress.coerceIn(0f, 1f)
    if (animated) {
        M3LinearWavyProgressIndicator(
            progress = { clamped },
            modifier = modifier.height(strokeWidth + amplitude * 2),
            color = color,
            trackColor = trackColor,
        )
    } else {
        Canvas(modifier = modifier.height(strokeWidth + amplitude * 2)) {
            val strokePx = strokeWidth.toPx()
            val ampPx = amplitude.toPx()
            val wavePx = wavelength.toPx()
            val cy = size.height / 2f
            val activeEnd = size.width * clamped
            // track：active 之后留 gap，末端 stop dot（原生形态）。
            val gapPx = strokePx * 2f
            val trackStart = (activeEnd + gapPx).coerceAtMost(size.width)
            if (trackStart < size.width) {
                drawLine(
                    color = trackColor,
                    start = androidx.compose.ui.geometry.Offset(trackStart, cy),
                    end = androidx.compose.ui.geometry.Offset(size.width, cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round,
                )
            }
            drawCircle(
                color = trackColor,
                radius = strokePx / 2f,
                center = androidx.compose.ui.geometry.Offset(size.width - strokePx / 2f, cy),
            )
            if (activeEnd > 0f) {
                val path = Path()
                val steps = (activeEnd / 2f).toInt().coerceAtLeast(2)
                for (i in 0..steps) {
                    val x = activeEnd * i / steps
                    val y = cy + ampPx * sin(2.0 * PI * x / wavePx).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
    }
}
