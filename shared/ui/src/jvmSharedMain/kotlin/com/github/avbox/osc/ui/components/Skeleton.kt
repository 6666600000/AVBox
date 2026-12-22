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
 * 骨架占位：Miuix 官方无骨架/shimmer 组件，故只用官方色阶
 * dividerLine 静态占位（浅色 #EDEDED 对画布 #F7F7F7 有可辨
 * 对比，旧 surfaceContainerHigh #F2F2F2 近乎融底），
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
            .background(MiuixTheme.colorScheme.dividerLine),
    )
}
