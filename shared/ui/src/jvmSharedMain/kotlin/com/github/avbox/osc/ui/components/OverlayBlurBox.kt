package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier

/**
 * 历史整页模糊层，已停用：底抽屉/对话框切官方
 * GlassBottomSheet/GlassDialog 后，遮罩只留官方 dim/Scrim
 * （黑 20%），不再叠加自研整页 BlurEffect 双重遮罩——旧实现
 * 与官方 scrim 叠加过暗，且 panelCollapse 迟到值曾导致首页
 * 展开只剩整页模糊、面板不出现。
 *
 * 本组件保留签名作直通容器（MainScreen 等存量调用点不变），
 * [panelCollapse] 不再被读取；SheetHostState.panelCollapse
 * 状态本身保留（END 抽屉仍喂入、单测锁定其复位语义）。
 */
@Composable
fun OverlayBlurBox(
    panelCollapse: State<Float>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        content = content,
    )
}
