package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable

/**
 * 系统栏图标明暗 + 窗口底色同步：[surfaceArgb] 为当前主题
 * surface 角色值（动态色/种子生成随配置变化），窗口底色与
 * Compose 画布同色，深浅切换不露旧底。
 */
@Composable
expect fun PlatformThemeBars(isDark: Boolean, surfaceArgb: Int)
