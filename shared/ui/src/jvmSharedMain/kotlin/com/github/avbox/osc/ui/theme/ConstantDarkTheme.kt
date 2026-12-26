package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.github.avbox.osc.ui.md3host.Colors
import com.github.avbox.osc.util.ThemeMode

/**
 * 恒深色主题包装：视频/恒深画布之上的表面（播放器 chrome、
 * 面板、小窗头部卡）不跟随应用浅色主题，读纯规范深色方案
 * （动态深色/种子深色随配置，批 3/6 再拆恒深语义）；
 * LocalThemeConfig 同步恒深色（审计 M16），孤岛内读 config
 * 的组件不再得到浅色结论。放在 ui.theme 供 ui 与
 * ui.player 共用，不新增包级循环边。
 */
@Composable
fun rememberConstantDarkColors(): Colors {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config) { config.copy(mode = ThemeMode.DARK) }
    val scheme = rememberMd3PureColorScheme(darkConfig, dark = true)
    return remember(scheme) { scheme.toHostColors() }
}

@Composable
fun ConstantDarkTheme(content: @Composable () -> Unit) {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config) { config.copy(mode = ThemeMode.DARK) }
    Md3PureTheme(config = darkConfig, dark = true) {
        CompositionLocalProvider(
            LocalThemeConfig provides darkConfig,
            content = content,
        )
    }
}
