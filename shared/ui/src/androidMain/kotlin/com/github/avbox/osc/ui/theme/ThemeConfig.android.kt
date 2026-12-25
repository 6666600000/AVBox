package com.github.avbox.osc.ui.theme

import android.content.Context

/**
 * 窗口底色固定 HyperOS 色板背景（浅 #F7F7F7 / 深 #000000，纯黑同深色），
 * 与 MiuixBridge 的 background 一致；不再按种子色/系统动态色推导。
 * [context] 保留兼容既有调用签名，现不再使用。
 */
@Suppress("UNUSED_PARAMETER")
fun ThemeConfig.windowSurfaceArgb(context: Context): Int =
    if (isDark(SystemDarkState.isDark)) 0xFF000000.toInt() else 0xFFF7F7F7.toInt()
