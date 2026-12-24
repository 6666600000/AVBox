package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember

/**
 * 弹窗布局工具垫片：签名对位 miuix `MiuixPopupUtils`
 * DialogLayout/PopupLayout/MiuixPopupHost，注册到 Scaffold
 * overlay 注册表渲染（dialog 栈在下、popup 栈在上）。
 * 存量宿主用法：右侧面板走 DialogLayout（与底抽屉同层
 * 同序，嵌套菜单仍在其上）、菜单走 PopupLayout
 * （enableWindowDim=false 时垫不可见消费层挡外点穿透，
 * enableBackHandler=false 时返回由菜单层自行承接）。
 */
class MiuixPopupUtils {

    companion object {

        @Composable
        fun DialogLayout(
            visible: MutableState<Boolean>,
            enterTransition: EnterTransition? = null,
            exitTransition: ExitTransition? = null,
            enableWindowDim: Boolean = true,
            enableAutoLargeScreen: Boolean = true,
            dimEnterTransition: EnterTransition? = null,
            dimExitTransition: ExitTransition? = null,
            dimAlpha: MutableState<Float>? = null,
            onDismissFinished: (() -> Unit)? = null,
            renderInRootScaffold: Boolean = true,
            content: (@Composable () -> Unit)? = null,
        ) {
            if (content == null) {
                val visibleState = visible
                if (visibleState.value) visibleState.value = false
                return
            }
            RegisterOverlay(
                showState = visible,
                isPopup = false,
                renderInRootScaffold = renderInRootScaffold,
                enableWindowDim = enableWindowDim,
                enableBackHandler = false,
                enterTransition = enterTransition,
                exitTransition = exitTransition,
                dimColor = null,
                dimAlpha = dimAlpha,
                onDismissFinished = onDismissFinished,
                content = content,
            )
        }

        @Composable
        fun PopupLayout(
            visible: MutableState<Boolean>,
            enterTransition: EnterTransition? = null,
            exitTransition: ExitTransition? = null,
            enableWindowDim: Boolean = true,
            enableBackHandler: Boolean = true,
            dimEnterTransition: EnterTransition? = null,
            dimExitTransition: ExitTransition? = null,
            renderInRootScaffold: Boolean = true,
            content: (@Composable () -> Unit)? = null,
        ) {
            if (content == null) {
                val visibleState = visible
                if (visibleState.value) visibleState.value = false
                return
            }
            RegisterOverlay(
                showState = visible,
                isPopup = true,
                renderInRootScaffold = renderInRootScaffold,
                enableWindowDim = enableWindowDim,
                enableBackHandler = enableBackHandler,
                enterTransition = enterTransition,
                exitTransition = exitTransition,
                dimColor = null,
                dimAlpha = null,
                onDismissFinished = null,
                content = content,
            )
        }

        /**
         * 当前 Scaffold 注册表宿主（Scaffold 默认 popupHost
         * 已承接；显式调用时渲染最近一层注册表）。
         */
        @Composable
        fun MiuixPopupHost() {
            val host = LocalOverlayHost.current ?: remember { OverlayHostState() }
            Md3PopupHost(host)
        }
    }
}
