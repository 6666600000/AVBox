package com.github.avbox.osc.ui.md3host

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.FabPosition as MaterialFabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold as MaterialScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** FAB 位置（对位 miuix basic `FabPosition`）。 */
@Immutable
@JvmInline
value class FabPosition internal constructor(private val value: Int) {
    companion object {
        val Start = FabPosition(0)
        val Center = FabPosition(1)
        val End = FabPosition(2)
        val EndOverlay = FabPosition(3)
    }

    override fun toString(): String = when (this) {
        Start -> "FabPosition.Start"
        Center -> "FabPosition.Center"
        End -> "FabPosition.End"
        else -> "FabPosition.EndOverlay"
    }
}

/** 悬浮工具栏位置（对位 miuix basic `ToolbarPosition`）。 */
@Immutable
@JvmInline
value class ToolbarPosition internal constructor(private val value: Int) {
    companion object {
        val TopStart = ToolbarPosition(0)
        val CenterStart = ToolbarPosition(1)
        val BottomStart = ToolbarPosition(2)
        val TopEnd = ToolbarPosition(3)
        val CenterEnd = ToolbarPosition(4)
        val BottomEnd = ToolbarPosition(5)
        val TopCenter = ToolbarPosition(6)
        val BottomCenter = ToolbarPosition(7)
    }

    override fun toString(): String = when (this) {
        TopStart -> "ToolbarPosition.TopStart"
        CenterStart -> "ToolbarPosition.CenterStart"
        BottomStart -> "ToolbarPosition.BottomStart"
        TopEnd -> "ToolbarPosition.TopEnd"
        CenterEnd -> "ToolbarPosition.CenterEnd"
        BottomEnd -> "ToolbarPosition.BottomEnd"
        TopCenter -> "ToolbarPosition.TopCenter"
        else -> "ToolbarPosition.BottomCenter"
    }
}

private fun ToolbarPosition.toAlignment(): Alignment = when (this) {
    ToolbarPosition.TopStart -> Alignment.TopStart
    ToolbarPosition.CenterStart -> Alignment.CenterStart
    ToolbarPosition.BottomStart -> Alignment.BottomStart
    ToolbarPosition.TopEnd -> Alignment.TopEnd
    ToolbarPosition.CenterEnd -> Alignment.CenterEnd
    ToolbarPosition.BottomEnd -> Alignment.BottomEnd
    ToolbarPosition.TopCenter -> Alignment.TopCenter
    else -> Alignment.BottomCenter
}

/**
 * Scaffold 垫片：签名对位 miuix basic `Scaffold`，本体走
 * material3 Scaffold 承接 topBar/bottomBar/snackbarHost/
 * floatingActionButton 与 content PaddingValues（栏高 +
 * contentWindowInsets 口径同 material3）；floatingToolbar
 * 以覆盖层对齐槽承接；[popupHost] 默认渲染本 Scaffold 的
 * overlay 注册表（dialog 栈 + popup 栈，见 OverlayHost），
 * 覆盖在内容与栏体之上、snackbar 之上（菜单恒最上）。
 *
 * 注册表分工同 miuix：每个 Scaffold 自有注册表，
 * renderInRootScaffold=true 的弹窗注册到最外层 Scaffold
 * （AppThemeHost 根），false 注册到最近一层（页级下拉）。
 * 调用方显式传 popupHost={} 即关闭本层宿主渲染（同 miuix，
 * 注册后不渲染，慎用）。
 */
@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    floatingToolbar: @Composable () -> Unit = {},
    floatingToolbarPosition: ToolbarPosition = ToolbarPosition.BottomCenter,
    snackbarHost: @Composable () -> Unit = {},
    popupHost: (@Composable () -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentWindowInsets: WindowInsets =
        WindowInsets.systemBars.union(WindowInsets.displayCutout),
    content: @Composable (PaddingValues) -> Unit,
) {
    val host = remember { OverlayHostState() }
    val parentRoot = LocalRootOverlayHost.current
    val rootHost = parentRoot ?: host
    CompositionLocalProvider(
        LocalOverlayHost provides host,
        LocalRootOverlayHost provides rootHost,
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            MaterialScaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = topBar,
                bottomBar = bottomBar,
                snackbarHost = snackbarHost,
                // EndOverlay 不占 Scaffold 槽位（不顶起 snackbar/
                // 内容 padding），下方覆盖层贴边渲染。
                floatingActionButton = if (
                    floatingActionButtonPosition == FabPosition.EndOverlay
                ) {
                    {}
                } else {
                    floatingActionButton
                },
                floatingActionButtonPosition = when (floatingActionButtonPosition) {
                    FabPosition.Start -> MaterialFabPosition.Start
                    FabPosition.Center -> MaterialFabPosition.Center
                    else -> MaterialFabPosition.End
                },
                containerColor = containerColor,
                contentWindowInsets = contentWindowInsets,
                content = content,
            )
            // floatingToolbar 避让 systemBars/cutout + 16dp 边距。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.systemBars.union(WindowInsets.displayCutout),
                    )
                    .padding(16.dp),
                contentAlignment = floatingToolbarPosition.toAlignment(),
            ) {
                floatingToolbar()
            }
            if (floatingActionButtonPosition == FabPosition.EndOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.systemBars.union(WindowInsets.displayCutout),
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomEnd,
                ) {
                    floatingActionButton()
                }
            }
            if (popupHost != null) {
                popupHost()
            } else {
                Md3PopupHost(host)
            }
        }
    }
}
