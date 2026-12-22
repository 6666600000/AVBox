package com.github.avbox.osc.ui.page

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.symbol.VariableSymbol

/**
 * 编辑选择框：官方 Checkbox 本体（26dp、全默认色），不自绘圆底/对勾。
 * onClick=null 只报 Role.Checkbox + toggleableState 语义、不自带切换，
 * 选中切换仍由父卡 onClick 承担，避免双触发。
 */
@Composable
fun SelectCheckbox(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Checkbox(
        state = ToggleableState(selected),
        onClick = null,
        modifier = modifier,
    )
}

@Composable
fun ManageActionIcon(
    icon: VariableSymbol,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    // 顶栏管理钮与全站玻璃顶栏钮同一入口（官方 GlassIconButton
    // 一体 44dp、面色 surfaceContainerHigh），不再 IconButton
    // 40dp + glassTopBarSurface 自组拼装。
    TopBarActionBox(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        enabled = enabled,
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AVBoxAlertDialog(
        title = title,
        summary = text,
        confirmText = stringResource(Res.string.common_delete),
        // 存量语义：确认回调后紧跟 onDismiss 关宿主状态。
        onConfirm = { onConfirm(); onDismiss() },
        confirmDestructive = true,
        dismissText = stringResource(Res.string.common_cancel),
        onDismiss = onDismiss,
        onDismissRequest = onDismiss,
    )
}
