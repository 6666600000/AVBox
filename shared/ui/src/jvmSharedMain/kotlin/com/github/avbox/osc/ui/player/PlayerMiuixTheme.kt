package com.github.avbox.osc.ui.player

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.rememberMiuixController
import com.github.avbox.osc.ui.theme.toMaterialColorScheme
import com.github.avbox.osc.util.ThemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 播放弹窗恒深色主题（feat/miuix）：视频之上弹窗不跟随浅色主题，
 * 用与用户主题同种子/同风格的 MonetDark 控制器再包一层
 * MiuixTheme，M3 兼容色板由这套深色 Colors 派生。于是弹窗内
 * Miuix 组件（Switch/Slider/Text）与存量 MaterialTheme.colorScheme
 * 引用（投屏/字幕等 app 侧 sheet）一起恒深色，无需逐文件改色。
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
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    MiuixTheme(controller = controller) {
        MaterialTheme(
            colorScheme = MiuixTheme.colorScheme.toMaterialColorScheme(dark = true),
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
