package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb

val LocalThemeConfig = staticCompositionLocalOf { DefaultThemeConfig }

/**
 * 全站主题：MD3 Expressive 纯规范版 MaterialExpressiveTheme
 * （[Md3PureTheme]，动态取色/种子生成）+ 存量垫片读面
 * Md3Theme 由 MaterialTheme 派生（不另存色板）。
 */
@Composable
fun AVBoxTheme(
    config: ThemeConfig = LocalThemeConfig.current,
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = config.isDark(isSystemDarkTheme())
    val colorScheme = rememberMd3PureColorScheme(config, darkTheme)

    if (manageStatusBarIcons) {
        PlatformThemeBars(isDark = darkTheme, surfaceArgb = colorScheme.surface.toArgb())
    }

    Md3PureTheme(config = config, dark = darkTheme) {
        CompositionLocalProvider(
            LocalThemeConfig provides config,
            content = content,
        )
    }
}
