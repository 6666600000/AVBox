package com.github.avbox.osc.ui.page

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun SelectCircle(
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (selected) MiuixTheme.colorScheme.primary else Color.Black.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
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
