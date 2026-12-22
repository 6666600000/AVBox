package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.ThemeMode
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * Miuix 全面接入（feat/miuix）：主题真源为 Miuix ThemeController，色板固定
 * HyperOS 原生色（非 Monet）：不再消费种子色/动态色/配色风格，
 * ThemeConfig 的 source/seedArgb/style 字段仅保留兼容旧存储数据。
 * 深浅模式映射 ColorSchemeMode 的 Light/Dark/System。
 * Material3 ColorScheme 只作兼容层，由 Miuix Colors 派生，供尚未逐个
 * 替换的 M3 组件与 colorScheme.* 引用取色——颜色体系已是 Miuix 的。
 * 详情样式二自有色板、Hero 海报取色不经此桥，原样保留。
 * 纯黑模式仍由 Theme.kt 在 M3 兼容层叠加 toPureBlack（深色底本已纯黑）。
 */

// HyperOS 原生色板（浅）：灰底白卡、主蓝、近黑主文字、灰次级、浅分隔线。
// 角色分层（官方口径）：surface/background = 页面画布灰，
// surfaceContainer = 卡片白，surfaceContainerHigh = 卡内嵌灰/轨道灰。
private val HyperOsLightColors: Colors = miuixLightColorScheme(
    primary = Color(0xFF0A59F7),
    primaryVariant = Color(0xFF0A59F7),
    // 主色 12% 叠白的派生浅底，供选中态容器用。
    primaryContainer = Color(0xFFE2EBFE),
    onPrimaryContainer = Color(0xFF0A59F7),
    onSecondaryVariant = Color(0xFF191919),
    background = Color(0xFFF7F7F7),
    onBackground = Color(0xFF191919),
    onBackgroundVariant = Color(0xFF8A8A8A),
    surface = Color(0xFFF7F7F7),
    onSurface = Color(0xFF191919),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurfaceVariantSummary = Color(0xFF8A8A8A),
    surfaceContainer = Color(0xFFFFFFFF),
    // 卡内嵌灰层（版本横条/胶囊轨底）。
    surfaceContainerHigh = Color(0xFFF2F2F2),
    onSurfaceContainer = Color(0xFF191919),
    onSurfaceContainerVariant = Color(0xFF8A8A8A),
    dividerLine = Color(0xFFEDEDED),
    sliderKeyPointForeground = Color(0xFF0A59F7),
)

// HyperOS 原生色板（深）：纯黑画布、#1C1C1E 卡、主蓝略提亮保对比、白字灰次级。
// surface/background = 纯黑画布，surfaceContainer = 卡面。
private val HyperOsDarkColors: Colors = miuixDarkColorScheme(
    primary = Color(0xFF2E7CF6),
    primaryVariant = Color(0xFF2E7CF6),
    // 主色 25% 叠卡面色的派生深底，供选中态容器用。
    primaryContainer = Color(0xFF203453),
    onPrimaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    onBackgroundVariant = Color(0xFF8A8A8A),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    onSurfaceVariantSummary = Color(0xFF8A8A8A),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF2C2C2E),
    onSurfaceContainer = Color(0xFFFFFFFF),
    onSurfaceContainerVariant = Color(0xFF8A8A8A),
    dividerLine = Color(0xFF2C2C2E),
    sliderKeyPointForeground = Color(0xFF2E7CF6),
)

@Composable
fun rememberMiuixController(config: ThemeConfig): ThemeController {
    val mode = when (config.mode) {
        ThemeMode.LIGHT -> ColorSchemeMode.Light
        ThemeMode.DARK -> ColorSchemeMode.Dark
        else -> ColorSchemeMode.System
    }
    return remember(mode) {
        ThemeController(
            colorSchemeMode = mode,
            lightColors = HyperOsLightColors,
            darkColors = HyperOsDarkColors,
        )
    }
}

/** Miuix Colors → M3 ColorScheme 兼容映射（角色就近对齐）。 */
fun Colors.toMaterialColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = primaryVariant,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = secondaryVariant,
        onTertiary = onSecondaryVariant,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceContainerVariant,
        surfaceTint = Color.Transparent,
        inverseSurface = onSurface,
        inverseOnSurface = surface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = dividerLine,
        scrim = windowDimming,
        surfaceBright = surfaceContainer,
        surfaceDim = background,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surface,
        surfaceContainerLowest = background,
    )
}
