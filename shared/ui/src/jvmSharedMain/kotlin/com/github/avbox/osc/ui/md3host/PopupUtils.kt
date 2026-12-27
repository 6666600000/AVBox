package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember

/**
 * 弹窗布局工具：DialogLayout/Md3PopupHost，注册到
 * Scaffold overlay 注册表渲染。右侧面板走 DialogLayout
 * （与底抽屉同层同序）；菜单全走官方分组菜单独立
 * Popup，不经本宿主。
 */
class PopupUtils {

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

        /**
         * 当前 Scaffold 注册表宿主（Scaffold 默认 popupHost
         * 已承接；显式调用时渲染最近一层注册表）。
         */
        @Composable
        fun Md3PopupHost() {
            val host = LocalOverlayHost.current ?: remember { OverlayHostState() }
            Md3PopupHost(host)
        }
    }
}
