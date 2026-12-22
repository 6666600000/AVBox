package com.github.avbox.osc.ui.platform

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * 平台加载指示器与形状（Miuix 全统一）：actual 一律 Miuix 组件，
 * 公开签名与调用点形态保持不变（modifier 承载尺寸/对齐）。
 */
@Composable
expect fun PlatformLoadingIndicator(modifier: Modifier = Modifier)

@Composable
expect fun PlatformLinearProgress(modifier: Modifier = Modifier)

@Composable
expect fun cookieCornerShape(): Shape

@Composable
expect fun appBadgeShape(): Shape

@Composable
expect fun PlatformMorphButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
)
