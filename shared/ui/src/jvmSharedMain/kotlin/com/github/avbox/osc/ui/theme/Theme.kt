package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalThemeConfig = staticCompositionLocalOf { DefaultThemeConfig }

/**
 * 全站主题：MD3ex 混合版 MaterialTheme + 过渡期 Md3Theme 双层
 * （feat/md3ex 第一批地基）。按压反馈存量由 Miuix 组件自带
 * indication 承担，新 MD3 组件走 MaterialTheme ripple。
 */
@Composable
fun AVBoxTheme(
    config: ThemeConfig = LocalThemeConfig.current,
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = config.isDark(isSystemDarkTheme())

    if (manageStatusBarIcons) {
        PlatformThemeBars(isDark = darkTheme)
    }

    // MD3ex 第一批：MaterialTheme（混合版 token）与 Md3Theme 双层，
    // 存量组件读 Miuix 色板（已同步混合值），新 MD3 组件读 MaterialTheme。
    Md3HybridTheme(dark = darkTheme, pureBlack = config.pureBlack) {
        CompositionLocalProvider(
            LocalThemeConfig provides config,
            content = content,
        )
    }
}
