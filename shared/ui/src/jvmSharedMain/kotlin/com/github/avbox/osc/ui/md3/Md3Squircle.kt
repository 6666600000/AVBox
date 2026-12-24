package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Dp

/**
 * squircle 垫片：MD3ex 形态用标准圆角矩形，不再走连续曲率
 * shader。签名对位存量 squircle 调用点（含四角与 lambda 边框
 * 重载），extension 参数保留签名面但不生效（圆角半径即形态）。
 * 半径超过短边一半时 RoundedCornerShape 自动钳制为胶囊，
 * 与存量 999.dp 传参口径一致。
 */

object SquircleDefaults {
    val Extension = 1.1f
    val ExtensionMin = 1.0f
    val ExtensionMax = 2f
}

/** 兼容读面：垫片恒为圆角矩形，此开关不改变形态。 */
val LocalSquircleEnabled = staticCompositionLocalOf { true }

fun Modifier.squircleClip(
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = clip(RoundedCornerShape(cornerRadius))

fun Modifier.squircleClip(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = clip(
    RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
    ),
)

fun Modifier.squircleBackground(
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = background(color, RoundedCornerShape(cornerRadius))

fun Modifier.squircleBackground(
    color: Color,
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = background(
    color,
    RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
    ),
)

/** 面 + 裁切一体（存量 squircleSurface 语义）：先填面再裁内容。 */
fun Modifier.squircleSurface(
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = this
    .background(color, RoundedCornerShape(cornerRadius))
    .clip(RoundedCornerShape(cornerRadius))

fun Modifier.squircleSurface(
    color: Color,
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier {
    val shape = RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
    )
    return this
        .background(color, shape)
        .clip(shape)
}

fun Modifier.squircleBorder(
    width: Dp,
    color: Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = border(width = width, color = color, shape = RoundedCornerShape(cornerRadius))

/** 延迟求值边框：width/color 在绘制期读取，避免动画期重组。 */
fun Modifier.squircleBorder(
    width: () -> Dp,
    color: () -> Color,
    cornerRadius: Dp,
    extension: Float = SquircleDefaults.Extension,
): Modifier = drawWithContent {
    drawContent()
    val strokeWidth = width().toPx()
    if (strokeWidth > 0f) {
        val shape = RoundedCornerShape(cornerRadius)
        val outline = shape.createOutline(
            size = Size(size.width, size.height),
            layoutDirection = layoutDirection,
            density = this,
        )
        // DrawScope 无公开 drawOutline（foundation 内部），按 Outline
        // 形态分派等价绘制：RoundedCornerShape 的 outline 恒为 Rounded。
        val stroke = Stroke(width = strokeWidth)
        when (outline) {
            is Outline.Rectangle -> drawRect(
                color = color(),
                topLeft = outline.rect.topLeft,
                size = outline.rect.size,
                style = stroke,
            )
            is Outline.Rounded -> drawRoundRect(
                color = color(),
                topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
                size = Size(outline.roundRect.width, outline.roundRect.height),
                cornerRadius = CornerRadius(
                    outline.roundRect.topLeftCornerRadius.x,
                    outline.roundRect.topLeftCornerRadius.y,
                ),
                style = stroke,
            )
            is Outline.Generic -> drawPath(
                path = outline.path,
                color = color(),
                style = stroke,
            )
        }
    }
}
