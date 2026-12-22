package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape

// 连续曲率圆角已随自带液态玻璃删除，
// 统一用标准 RoundedCornerShape（圆角半径不变）。
actual fun continuousRoundedRectangle(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
): Shape = RoundedCornerShape(
    topStart = topStart,
    topEnd = topEnd,
    bottomEnd = bottomEnd,
    bottomStart = bottomStart,
)

actual fun continuousRoundedRectangle(radius: CornerSize): Shape = RoundedCornerShape(radius)

actual fun continuousCapsule(): Shape = RoundedCornerShape(percent = 50)
