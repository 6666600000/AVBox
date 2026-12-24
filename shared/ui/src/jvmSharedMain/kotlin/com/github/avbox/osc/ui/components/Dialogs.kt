package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3glass.GlassDialogButton
import com.github.avbox.osc.ui.md3glass.GlassDialogButtonRole
import com.github.avbox.osc.ui.md3.Md3Theme

@Composable
fun AVBoxDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    dismissible: Boolean = true,
    // 官方 GlassDialog title/summary 槽（官方字阶/色）与固定
    // footer（按钮行不随内容滚动消失），直达宿主。
    title: String? = null,
    summary: String? = null,
    footerContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = OverlayRequest(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    containerColor = containerColor,
    isScrollable = isScrollable,
    variant = SheetVariant.CENTER,
    dismissible = dismissible,
    dialogTitle = title,
    dialogSummary = summary,
    footerContent = footerContent,
    content = content,
)

/**
 * 官方槽位版确认对话框（Miuix 官方对齐）：标题/摘要走
 * GlassDialog 官方 title/summary 槽（官方字阶统一），按钮走
 * 官方 GlassDialogButton——确认恒 primary 主色（危险操作传
 * [confirmDestructive] 走官方 Destructive），取消 Normal；
 * 按钮行固定 footer，长摘要/内容滚动时不消失。确认/取消均
 * 先播退场动画再回调（LocalSheetDismissThen 语义）；点外/
 * 返回关闭走 [onDismissRequest]。[content] 为标题摘要之下的
 * 附加内容（如输入框），可空。[confirmEnabled] 为 false 时
 * 确认钮走官方 GlassDialogButton enabled 禁用态（输入为空
 * 不可保存/确认的存量语义），点击不关闭对话框。
 */
@Composable
fun AVBoxAlertDialog(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
    confirmDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
    onDismissRequest: () -> Unit = { onDismiss?.invoke() },
    dismissible: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    AVBoxDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        dismissible = dismissible,
        title = title,
        summary = summary,
        footerContent = {
            val dismissThen = LocalSheetDismissThen.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (dismissText != null) {
                    GlassDialogButton(
                        onClick = { dismissThen { onDismiss?.invoke() } },
                        modifier = Modifier.weight(1f),
                        role = GlassDialogButtonRole.Normal,
                    ) {
                        Text(text = dismissText, style = Md3Theme.textStyles.button)
                    }
                }
                GlassDialogButton(
                    onClick = { dismissThen { onConfirm() } },
                    enabled = confirmEnabled,
                    modifier = Modifier.weight(1f),
                    role = if (confirmDestructive) {
                        GlassDialogButtonRole.Destructive
                    } else {
                        GlassDialogButtonRole.Primary
                    },
                ) {
                    Text(text = confirmText, style = Md3Theme.textStyles.button)
                }
            }
        },
    ) {
        content?.invoke(this)
    }
}
