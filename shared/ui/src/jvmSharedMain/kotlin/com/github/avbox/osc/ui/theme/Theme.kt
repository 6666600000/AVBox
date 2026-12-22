package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.theme.MiuixTheme

val LocalThemeConfig = staticCompositionLocalOf { DefaultThemeConfig }

/**
 * 全站主题：只有 MiuixTheme 一层（M3 MaterialTheme/MotionScheme/
 * LocalRippleConfiguration 兼容层已删）。按压反馈由 Miuix 组件
 * 自带 indication（MiuixIndication 按压洗色）承担，动效走
 * GlassMotion folme 弹簧（见 components/MotionSpecs）。
 */
@Composable
fun AVBoxTheme(
    config: ThemeConfig = LocalThemeConfig.current,
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = config.isDark(isSystemDarkTheme())
    val controller = rememberMiuixController(config)

    if (manageStatusBarIcons) {
        PlatformThemeBars(isDark = darkTheme)
    }

    MiuixTheme(controller = controller) {
        CompositionLocalProvider(
            LocalThemeConfig provides config,
            content = content,
        )
    }
}
