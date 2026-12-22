package com.github.avbox.osc.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.rememberMiuixController
import com.github.avbox.osc.util.ThemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 播放弹窗恒深色主题（feat/miuix）：视频之上弹窗不跟随浅色主题，
 * 用深色 HyperOS 色板的控制器再包一层 MiuixTheme（M3 兼容层
 * 已删，弹窗内组件全读 MiuixTheme.colorScheme/textStyles）。
 * 面板本身走 miuix-glass 无 backdrop 不透明形态：视频是
 * SurfaceView，backdrop 采样不到其像素（Z-order 已知坑），
 * 不做真模糊，OverlayBlurSuppression 机制原样保留。
 */
@Composable
fun rememberPlayerDarkColors(): Colors {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config) { config.copy(mode = ThemeMode.DARK) }
    val controller = rememberMiuixController(darkConfig)
    return controller.currentColors()
}

@Composable
fun PlayerDarkTheme(content: @Composable () -> Unit) {
    val config = LocalThemeConfig.current
    val darkConfig = remember(config) { config.copy(mode = ThemeMode.DARK) }
    val controller = rememberMiuixController(darkConfig)
    MiuixTheme(controller = controller, content = content)
}
