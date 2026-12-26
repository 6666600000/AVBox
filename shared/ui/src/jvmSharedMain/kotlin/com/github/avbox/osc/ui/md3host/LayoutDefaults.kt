package com.github.avbox.osc.ui.md3host

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * 底抽屉布局默认（数值对位 rc06 BottomSheetDefaults；
 * 背景色 tonal 化：surfaceContainer 实色）。
 */
object BottomSheetDefaults {

    @Composable
    @ReadOnlyComposable
    fun backgroundColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow

    @Composable
    @ReadOnlyComposable
    fun dragHandleColor(): Color =
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)

    // 底抽屉顶圆角 extraLargeIncreased 32（屏 25）。
    val cornerRadius: Dp = 32.dp
    val maxWidth: Dp = 640.dp
    val outsideMargin: DpSize = DpSize(0.dp, 0.dp)
    val insideMargin: DpSize = DpSize(24.dp, 0.dp)
}

/**
 * 对话框布局默认（数值对位 rc06 DialogDefaults；
 * 背景色 tonal 化：surfaceContainerHigh 实色，
 * material3 AlertDialog 容器档）。
 */
object DialogDefaults {

    @Composable
    @ReadOnlyComposable
    fun titleColor(): Color = MaterialTheme.colorScheme.onSurface

    @Composable
    @ReadOnlyComposable
    fun summaryColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    @ReadOnlyComposable
    fun backgroundColor(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

    val MaxWidth: Dp = 560.dp
    val MinWidth: Dp = 280.dp
    val CornerRadius: Dp = 32.dp
    val outsideMargin: DpSize = DpSize(24.dp, 24.dp)
    val insideMargin: DpSize = DpSize(24.dp, 24.dp)
}
