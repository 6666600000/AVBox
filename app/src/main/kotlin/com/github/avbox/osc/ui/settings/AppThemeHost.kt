package com.github.avbox.osc.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.theme.AVBoxTheme

@Composable
internal fun AppThemeHost(
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val config by ThemeSettingsFlows.theme.collectAsState(initial = ThemeSettingsFlows.currentTheme)
    AVBoxTheme(
        config = config,
        manageStatusBarIcons = manageStatusBarIcons,
    ) {
        // 官方 Snackbar 宿主单点接入：各 Activity 根、播放器
        // PlayerSurfaceHost、更新弹窗都经此挂载；多宿主时
        // AppSnackbar 只渲染最上层（播放器/弹窗盖住页面时
        // 消息仍可见且不重复绘制）。
        Box {
            content()
            AppSnackbar.Host(modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}
