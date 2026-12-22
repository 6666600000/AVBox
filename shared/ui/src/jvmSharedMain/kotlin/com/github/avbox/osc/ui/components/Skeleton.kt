package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 骨架占位：Miuix 官方无骨架/shimmer 组件，故只用官方填充
 * 色阶 surfaceContainerHighest 静态占位（浅色 #E8E8E8 对画布
 * #F7F7F7 有可辨对比；dividerLine 只作分隔/描边不作填充），
 * 不再自创 shimmer 扫光动效。
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MiuixTheme.colorScheme.surfaceContainerHighest),
    )
}
