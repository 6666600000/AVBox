package com.github.avbox.osc.ui.md3host

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 导航项（对位 rc06 NavigationItem）。 */
data class NavigationItem(
    val icon: ImageVector,
    // 未选中描边字形（FILL=0）；null 时未选中同实心靠颜色区分。
    val unselectedIcon: ImageVector? = null,
    val label: String? = null,
    val contentDescription: String? = null,
    val badge: String? = null,
)

/**
 * 导航度量存量读面：窄屏底栏已换官方 NavigationBar
 * （纯规范版批 2），自组栏实现已删；本对象仅供竖轨图标
 * 尺寸与播放器 tonal material 取材，批 6 审计再收口。
 * 官方值：栏高 80、指示器 64x32 secondaryContainer、
 * 图标 24、标签 labelMedium 12/16、容器 surfaceContainer。
 */
object Md3NavigationBarDefaults {
    val Height: Dp = 80.dp
    val ActionSpacing: Dp = 12.dp
    val IconSize: Dp = 24.dp
    val SelectedIconSize: Dp = 24.dp
    val IndicatorWidth: Dp = 64.dp
    val IndicatorHeight: Dp = 32.dp
    val LabelSize: Float = 12f
    val LargeLabelSize: Float = 16f
    val ContentPaddingVertical: Dp = 12.dp
    val LabelSpacing: Dp = 4.dp
    // 指示器中心与图标中心同为 30（条目内距 12 + 内容居中偏 6 + 图标半径 12）。
    val IndicatorPaddingVertical: Dp = 14.dp
    val ContentPaddingHorizontal: Dp = 8.dp
    val IndicatorOverhang: Dp = 0.dp
    val PressedAlpha: Float = 0.6f

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.surfaceContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorColor(): Color = MaterialTheme.colorScheme.secondaryContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorPressedColor(): Color =
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = PressedAlpha)
}
