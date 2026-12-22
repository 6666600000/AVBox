package com.github.avbox.osc.ui.settings

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.theme.AVBoxTheme
import top.yukonga.miuix.kmp.basic.Scaffold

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
        // 官方 Snackbar 接法（example SnackbarSection）：挂根
        // Scaffold 的 snackbarHost 槽，由 Scaffold 定位小胶囊
        // （底部居中、盖内容层），不再自组 Box 覆盖层贴底拉满
        // 成大条。根级单槽而非各页 Scaffold：全局队列只有一条，
        // 各页（含 pager 预载页）逐个挂槽会多宿主抢渲染，且详情
        // 沉浸/直播/播放器/更新弹窗等无页 Scaffold 的根会漏挂；
        // 多个根同时存在时 AppSnackbar 只渲染最上层（播放器/
        // 弹窗盖住页面时消息仍可见且不重复绘制）。
        // 透明底 + insets 清零：画布/inset 仍由各页 Scaffold 与
        // 内容自理，根 Scaffold 不叠 padding（content 忽略
        // PaddingValues）；popupHost 置空不抢弹窗宿主——官方
        // 下拉走各页 AppTopBarScaffold 默认 MiuixPopupHost，
        // 抽屉/对话框/菜单走 SheetHost 自带 GlassOverlayHost，
        // 与此前无根 Scaffold 时的路由完全一致。
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            popupHost = {},
            snackbarHost = { AppSnackbar.Host() },
        ) {
            content()
        }
    }
}
