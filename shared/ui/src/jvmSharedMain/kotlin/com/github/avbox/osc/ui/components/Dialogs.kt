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
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Md3Theme

@Composable
fun AVBoxDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    dismissible: Boolean = true,
    // 官方 Md3Dialog title/summary 槽（官方字阶/色）与固定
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
 * Md3Dialog 官方 title/summary 槽（官方字阶统一），按钮走
 * 官方 Md3DialogButton——确认恒 primary 主色（危险操作传
 * [confirmDestructive] 走官方 Destructive），取消 Normal；
 * 按钮行固定 footer，长摘要/内容滚动时不消失。确认/取消均
 * 先播退场动画再回调（LocalSheetDismissThen 语义）；点外/
 * 返回关闭走 [onDismissRequest]。[content] 为标题摘要之下的
 * 附加内容（如输入框），可空。[confirmEnabled] 为 false 时
 * 确认钮走官方 Md3DialogButton enabled 禁用态（输入为空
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
    confirmWarning: Boolean = false,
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
            // MD3 alert dialog：右对齐 text buttons、间距 8、
            // 危险确认 error 文字、普通确认 primary 文字。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    8.dp,
                    androidx.compose.ui.Alignment.End,
                ),
            ) {
                if (dismissText != null) {
                    TextButton(
                        text = dismissText,
                        onClick = { dismissThen { onDismiss?.invoke() } },
                    )
                }
                TextButton(
                    text = confirmText,
                    onClick = { dismissThen { onConfirm() } },
                    enabled = confirmEnabled,
                    colors = if (confirmDestructive) {
                        ButtonDefaults.textButtonColors(
                            textColor = Md3Theme.colorScheme.error,
                        )
                    } else if (confirmWarning) {
                        // 风险确认警告色（批4）：amber 不鼓励高风险，
                        // 浅深同值在两档容器上均可读。
                        ButtonDefaults.textButtonColors(
                            textColor = Color(0xFFD97706),
                        )
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
                )
            }
        },
    ) {
        content?.invoke(this)
    }
}
