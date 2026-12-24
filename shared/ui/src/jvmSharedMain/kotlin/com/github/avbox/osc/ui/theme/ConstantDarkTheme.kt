package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.ui.md3host.Colors

/**
 * 恒深色主题包装：视频/恒深画布之上的表面（播放器 chrome、
 * 面板、小窗头部卡）不跟随应用浅色主题，用深色 HyperOS
 * 色板控制器再包一层 Md3Theme；LocalThemeConfig 同步
 * 恒深色（审计 M16），孤岛内读 config 的组件不再得到
 * 浅色结论。放在 ui.theme 供 ui 与 ui.player 共用，
 * 不新增包级循环边。
 */
@Composable
fun rememberConstantDarkColors(forceNonPureBlack: Boolean = false): Colors {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config, forceNonPureBlack) {
        config.copy(
            mode = ThemeMode.DARK,
            pureBlack = if (forceNonPureBlack) false else config.pureBlack,
        )
    }
    val controller = rememberMiuixController(darkConfig)
    return controller.currentColors()
}

@Composable
fun ConstantDarkTheme(content: @Composable () -> Unit) {
    ConstantDarkTheme(forceNonPureBlack = false, content = content)
}

@Composable
fun ConstantDarkTheme(
    forceNonPureBlack: Boolean,
    content: @Composable () -> Unit,
) {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config, forceNonPureBlack) {
        config.copy(
            mode = ThemeMode.DARK,
            pureBlack = if (forceNonPureBlack) false else config.pureBlack,
        )
    }
    Md3HybridTheme(dark = true, pureBlack = darkConfig.pureBlack) {
        CompositionLocalProvider(
            LocalThemeConfig provides darkConfig,
            content = content,
        )
    }
}
