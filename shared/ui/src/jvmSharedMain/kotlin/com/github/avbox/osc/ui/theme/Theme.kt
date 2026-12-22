package com.github.avbox.osc.ui.theme

import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.github.avbox.osc.util.ThemeSource

val LocalGlobalColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

val LocalThemeConfig = staticCompositionLocalOf { DefaultThemeConfig }

val LocalGlassConfig = staticCompositionLocalOf { DefaultGlassConfig }

@Composable
fun AVBoxTheme(
    config: ThemeConfig = LocalThemeConfig.current,
    glassConfig: LiquidGlassConfig = LocalGlassConfig.current,
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = config.isDark(isSystemDarkTheme())
    val platformScheme = platformColorScheme(darkTheme, config.source != ThemeSource.CUSTOM)
    val baseScheme = resolveThemeScheme(platformScheme, config, darkTheme)
    val colorScheme = if (darkTheme && config.pureBlack) baseScheme.toPureBlack() else baseScheme

    if (manageStatusBarIcons) {
        PlatformThemeBars(isDark = darkTheme)
    }

    CompositionLocalProvider(
        LocalRippleConfiguration provides rememberRippleConfiguration(),
        LocalGlobalColorScheme provides colorScheme,
        LocalThemeConfig provides config,
        LocalGlassConfig provides glassConfig,
    ) {
        // MD3 Expressive 入口：动态/自定义配色仍由 colorScheme 传入不改，
        // 形状走 AVBoxShapes 梯度，字阶走 AVBoxTypography（15+15 emphasized）。
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = AVBoxShapes,
            typography = AVBoxTypography,
            content = content,
        )
    }
}

@Suppress("DEPRECATION")
@Composable
private fun rememberRippleConfiguration(): RippleConfiguration = remember {
    RippleConfiguration(
        // 状态层 alpha 回 MD3 规范值（hover 0.08 / focus·pressed 0.10 / dragged 0.16），
        // 不再翻倍。
        rippleAlpha = RippleAlpha(
            hoveredAlpha = 0.08f,
            focusedAlpha = 0.10f,
            pressedAlpha = 0.10f,
            draggedAlpha = 0.16f,
        ),
    )
}
