package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.github.avbox.osc.ui.md3.toMd3Colors
import com.github.avbox.osc.ui.md3host.Colors
import com.github.avbox.osc.util.ThemeSpecVersion

/**
 * 存量垫片 Colors 的派生入口（MD3 纯规范版批 1）：不再有
 * 固定混合色板，Colors 全部角色由纯规范 [ColorScheme] 经
 * Md3Theme 垫片映射（[toMd3Colors]，单一映射真源）派生。
 * Hero/详情海报取色走 [rememberSeedColors] 的官方
 * material-color-utilities 风格方案，只喂显式用色点，
 * 不整页换色。
 */
internal fun ColorScheme.toHostColors(): Colors {
    val c = toMd3Colors()
    return Colors(
        primary = c.primary,
        onPrimary = c.onPrimary,
        primaryVariant = c.primaryVariant,
        onPrimaryVariant = c.onPrimaryVariant,
        error = c.error,
        onError = c.onError,
        errorContainer = c.errorContainer,
        onErrorContainer = c.onErrorContainer,
        disabledPrimary = c.disabledPrimary,
        disabledOnPrimary = c.disabledOnPrimary,
        disabledPrimaryButton = c.disabledPrimaryButton,
        disabledOnPrimaryButton = c.disabledOnPrimaryButton,
        disabledPrimarySlider = c.disabledPrimarySlider,
        primaryContainer = c.primaryContainer,
        onPrimaryContainer = c.onPrimaryContainer,
        secondary = c.secondary,
        onSecondary = c.onSecondary,
        secondaryVariant = c.secondaryVariant,
        onSecondaryVariant = c.onSecondaryVariant,
        disabledSecondary = c.disabledSecondary,
        disabledOnSecondary = c.disabledOnSecondary,
        disabledSecondaryVariant = c.disabledSecondaryVariant,
        disabledOnSecondaryVariant = c.disabledOnSecondaryVariant,
        secondaryContainer = c.secondaryContainer,
        onSecondaryContainer = c.onSecondaryContainer,
        secondaryContainerVariant = c.secondaryContainerVariant,
        onSecondaryContainerVariant = c.onSecondaryContainerVariant,
        tertiaryContainer = c.tertiaryContainer,
        onTertiaryContainer = c.onTertiaryContainer,
        tertiaryContainerVariant = c.tertiaryContainerVariant,
        background = c.background,
        onBackground = c.onBackground,
        onBackgroundVariant = c.onBackgroundVariant,
        surface = c.surface,
        onSurface = c.onSurface,
        surfaceVariant = c.surfaceVariant,
        onSurfaceSecondary = c.onSurfaceSecondary,
        onSurfaceVariantSummary = c.onSurfaceVariantSummary,
        onSurfaceVariantActions = c.onSurfaceVariantActions,
        disabledOnSurface = c.disabledOnSurface,
        surfaceContainer = c.surfaceContainer,
        onSurfaceContainer = c.onSurfaceContainer,
        onSurfaceContainerVariant = c.onSurfaceContainerVariant,
        surfaceContainerHigh = c.surfaceContainerHigh,
        onSurfaceContainerHigh = c.onSurfaceContainerHigh,
        surfaceContainerHighest = c.surfaceContainerHighest,
        onSurfaceContainerHighest = c.onSurfaceContainerHighest,
        outline = c.outline,
        dividerLine = c.dividerLine,
        windowDimming = c.windowDimming,
        sliderKeyPoint = c.sliderKeyPoint,
        sliderKeyPointForeground = c.sliderKeyPointForeground,
        sliderBackground = c.sliderBackground,
    )
}

/**
 * 海报种子色 → 垫片 Colors：官方 Scheme*（按 [style]）生成
 * 完整 ColorScheme 后映射。只供 Hero/详情/首页背景等显式
 * 用色点取色，不替换整页主题。
 */
@Composable
fun rememberSeedColors(
    seedArgb: Int,
    dark: Boolean,
    style: PaletteStyle,
    specVersion: Int = ThemeSpecVersion.SPEC_2021,
    secondarySeedArgb: Int = com.github.avbox.osc.util.DefaultThemeSecondarySeedArgb,
): Colors =
    remember(seedArgb, dark, style, specVersion, secondarySeedArgb) {
        md3PureColorScheme(
            seedArgb,
            dark,
            style = style,
            specVersion = specVersion,
            secondarySeedArgb = secondarySeedArgb,
        )
            .toHostColors()
    }
