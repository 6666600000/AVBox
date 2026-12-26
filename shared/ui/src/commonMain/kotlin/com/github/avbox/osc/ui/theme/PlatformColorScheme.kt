package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable

/**
 * 平台动态取色（MD3 官方 dynamic color）：支持时返回系统
 * 壁纸派生的完整 ColorScheme，不支持（Android 12 以下）返回
 * null，由调用方回退种子生成。官方 API 无对比度参数，
 * 对比度三档在动态色下不生效（清单偏差 D-动态对比度）。
 */
@Composable
expect fun platformDynamicColorScheme(dark: Boolean): ColorScheme?
