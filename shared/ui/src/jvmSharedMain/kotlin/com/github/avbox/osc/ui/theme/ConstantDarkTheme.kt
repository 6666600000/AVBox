package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.github.avbox.osc.util.ThemeMode

/**
 * 恒深色主题包装：视频/恒深画布之上的表面（播放器 chrome、
 * 面板、小窗头部卡）不跟随应用浅色主题。色板单一真源为
 * [Md3HybridTheme] 的深色/纯黑档（批 6 三套色板收敛：原
 * MiuixBridge HyperOS 色板与 md3host Colors 默认色板已删，
 * 恒深读点改派生自 md3HybridColorScheme，surfaceContainer
 * 深 #1C1C1E / 纯黑 #000000 与旧值逐字一致）；LocalThemeConfig
 * 同步恒深色（审计 M16），孤岛内读 config 的组件不再得到
 * 浅色结论。放在 ui.theme 供 ui 与 ui.player 共用，
 * 不新增包级循环边。
 */
@Composable
fun rememberConstantDarkColors(forceNonPureBlack: Boolean = false): ColorScheme {
    val config = LocalThemeConfig.current
    val pureBlack = if (forceNonPureBlack) false else config.pureBlack
    return remember(pureBlack) {
        md3HybridColorScheme(dark = true, pureBlack = pureBlack)
    }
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
