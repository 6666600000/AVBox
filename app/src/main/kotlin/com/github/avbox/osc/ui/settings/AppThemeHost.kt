package com.github.avbox.osc.ui.settings

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.platform.LocalSnackbarScope
import com.github.avbox.osc.ui.theme.AVBoxTheme
import com.github.avbox.osc.ui.md3glass.Scaffold

@Composable
internal fun AppThemeHost(
    manageStatusBarIcons: Boolean = true,
    content: @Composable () -> Unit,
) {
    val config by ThemeSettingsFlows.theme.collectAsState(initial = ThemeSettingsFlows.currentTheme)
    // 本根的 Snackbar 避让作用域：底部导航等悬浮栏经
    // AppSnackbar.BottomAvoidance 注册到本作用域，只抬高本根
    // 的 Snackbar，不串到叠在其上的其他 Activity/播放器根。
    val snackbarScope = remember { AppSnackbar.nextScopeId() }
    AVBoxTheme(
        config = config,
        manageStatusBarIcons = manageStatusBarIcons,
    ) {
        // 官方根 Scaffold 接法（example + Scaffold 源码）：
        // popupHost 走默认 MiuixPopupHost，承接全站
        // renderInRootScaffold=true 的抽屉/对话框/菜单/下拉
        // （dialogStates/popupStates 列表渲染，菜单恒在
        // 对话框之上）；此前 popupHost 置空迫使 SheetHost
        // 自带临时透明 Scaffold，已退役。各页 Scaffold 的
        // popupHost 保持默认即可，本地注册与根注册互不干扰。
        // snackbarHost 挂官方 Snackbar 小胶囊（底部居中、盖
        // 内容层、在 popup 层之下，同官方槽位顺序）；根级单
        // 槽而非各页 Scaffold：全局队列只有一条，各页（含
        // pager 预载页）逐个挂槽会多宿主抢渲染，且详情沉浸/
        // 直播/播放器/更新弹窗等无页 Scaffold 的根会漏挂；
        // 多个根同时存在时 AppSnackbar 只渲染最上层（播放器/
        // 弹窗盖住页面时消息仍可见且不重复绘制）。
        // 透明底 + insets 清零：画布/inset 仍由各页 Scaffold
        // 与内容自理，根 Scaffold 不叠 padding（content 忽略
        // PaddingValues）；Snackbar 的系统导航栏/IME/悬浮
        // 导航避让由 AppSnackbar.Host 自带（根 insets 清零后
        // Scaffold 槽位定位不含底部 inset，不能再叠一层）。
        CompositionLocalProvider(LocalSnackbarScope provides snackbarScope) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { AppSnackbar.Host(scopeId = snackbarScope) },
            ) {
                content()
            }
        }
    }
}
