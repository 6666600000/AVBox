package com.github.avbox.osc.ui.player

import androidx.compose.runtime.Composable
import com.github.avbox.osc.ui.theme.ConstantDarkTheme
import com.github.avbox.osc.ui.theme.rememberConstantDarkColors
import com.github.avbox.osc.ui.md3host.Colors

/**
 * 播放弹窗恒深色主题（feat/miuix）：实现收口到 ui.theme 的
 * [ConstantDarkTheme]（色板 + LocalThemeConfig 同步恒深色，
 * 审计 M16），此处保留播放器侧命名与既有调用点。
 * 面板本身走 miuix-glass 无 backdrop 不透明形态：视频是
 * SurfaceView，backdrop 采样不到其像素（Z-order 已知坑），
 * 不做真模糊，OverlayBlurSuppression 机制原样保留。
 */
@Composable
// 播放器恒深固定面板 #1C1C1E/瓦片 #2C2C2E：纯黑档不穿透（批 6 E1）。
fun rememberPlayerDarkColors(): Colors =
    rememberConstantDarkColors(forceNonPureBlack = true)

@Composable
fun PlayerDarkTheme(content: @Composable () -> Unit) {
    ConstantDarkTheme(forceNonPureBlack = true, content = content)
}
