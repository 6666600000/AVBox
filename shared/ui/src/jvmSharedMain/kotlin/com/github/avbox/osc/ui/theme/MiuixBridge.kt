package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.materialkolor.PaletteStyle
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

/**
 * Miuix 全面接入（feat/miuix）：主题真源换成 Miuix ThemeController。
 * 既有 ThemeConfig 语义保留：CUSTOM=种子色 Monet（keyColor+paletteStyle），
 * SYSTEM=平台动态色 Monet；深浅模式映射 ColorSchemeMode 的 Monet 变体。
 * Material3 ColorScheme 只作兼容层，由 Miuix Colors 派生，供尚未逐个
 * 替换的 M3 组件与 colorScheme.* 引用取色——颜色体系已是 Miuix 的。
 * 详情样式二自有色板不经此桥，原样保留。
 */
@Composable
fun rememberMiuixController(config: ThemeConfig): ThemeController {
    val mode = when (config.mode) {
        ThemeMode.LIGHT -> ColorSchemeMode.MonetLight
        ThemeMode.DARK -> ColorSchemeMode.MonetDark
        else -> ColorSchemeMode.MonetSystem
    }
    val keyColor = if (config.source == ThemeSource.CUSTOM) Color(config.seedArgb) else null
    val style = config.style.toMiuixPaletteStyle()
    return remember(mode, keyColor, style) {
        ThemeController(
            colorSchemeMode = mode,
            keyColor = keyColor,
            paletteStyle = style,
        )
    }
}

private fun PaletteStyle.toMiuixPaletteStyle(): ThemePaletteStyle = when (name) {
    "TonalSpot" -> ThemePaletteStyle.TonalSpot
    "Neutral" -> ThemePaletteStyle.Neutral
    "Vibrant" -> ThemePaletteStyle.Vibrant
    "Expressive" -> ThemePaletteStyle.Expressive
    "Rainbow" -> ThemePaletteStyle.Rainbow
    "FruitSalad" -> ThemePaletteStyle.FruitSalad
    "Monochrome" -> ThemePaletteStyle.Monochrome
    "Fidelity" -> ThemePaletteStyle.Fidelity
    "Content" -> ThemePaletteStyle.Content
    else -> ThemePaletteStyle.TonalSpot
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
