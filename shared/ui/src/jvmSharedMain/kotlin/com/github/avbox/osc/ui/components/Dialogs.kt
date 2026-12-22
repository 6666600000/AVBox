package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
                        Text(text = dismissText, style = MiuixTheme.textStyles.button)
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
                    Text(text = confirmText, style = MiuixTheme.textStyles.button)
                }
            }
        },
    ) {
        content?.invoke(this)
    }
}

/**
 * 旧 composable 槽位版（存量调用方）：按钮已移固定 footer
 * 不随长内容滚动消失；标题字阶/确认钮颜色由调用方自绘，
 * 待调用方迁移到上方官方槽位版后删除本重载。
 */
@Composable
fun AVBoxAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    dismissible: Boolean = true,
) {
    val colors = MiuixTheme.colorScheme
    AVBoxDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        // 宿主背景色官方（GlassDialogDefaults background），
        // 不再显式压 surfaceContainer 实色。
        isScrollable = true,
        dismissible = dismissible,
        footerContent = {
            // 存量按钮形态不变（右对齐 TextButton 行），仅从
            // 滚动内容区移出固定；官方等宽 GlassDialogButton
            // 行形态随调用方迁移到官方槽位版一并落地。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        },
    ) {
        // 宿主 insideMargin 已是官方 24dp，内容不再自带边距。
        Column(modifier = Modifier.fillMaxWidth()) {
            icon?.let {
                ProvideDialogContentColor(colors.primary) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center,
                    ) {
                        it()
                    }
                }
            }
            title?.let {
                ProvideDialogContentColor(colors.onSurface) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally),
                    ) {
                        it()
                    }
                }
            }
            text?.let {
                ProvideDialogContentColor(colors.onSurfaceVariantSummary) {
                    Box(
                        modifier = Modifier.align(Alignment.Start),
                    ) {
                        it()
                    }
                }
            }
        }
    }
}

/** 喂 Miuix LocalContentColor，槽位内容颜色一致。 */
@Composable
private fun ProvideDialogContentColor(color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides color,
        content = content,
    )
}
