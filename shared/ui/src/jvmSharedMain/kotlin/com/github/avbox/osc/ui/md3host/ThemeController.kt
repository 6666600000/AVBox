package com.github.avbox.osc.ui.md3host

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs

/**
 * md3host 主题小工具（MD3 纯规范版批 1）：旧 ThemeController
 * 垫片与手写 HSL 种子派生已删除，色板真源收口到
 * ui.theme.Md3PureTheme；此处只留明度判定工具。
 */

/** 当前 MaterialTheme 是否深色档（以 surface 明度判定，恒深包装亦成立）。 */
@Composable
@ReadOnlyComposable
internal fun isDarkTheme(): Boolean =
    MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** 容器色之上的内容色：深容器白字、浅容器近黑字（自定义容器色亦成立）。 */
internal fun contentColorOn(container: Color): Color =
    if (container.luminance() < 0.5f) Color.White else Color.Black

/** 两色明度差（描边/分隔的可见性粗判）。 */
internal fun luminanceDistance(a: Color, b: Color): Float =
    abs(a.luminance() - b.luminance())
