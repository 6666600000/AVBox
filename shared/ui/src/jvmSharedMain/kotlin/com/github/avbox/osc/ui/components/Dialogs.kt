package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AVBoxDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    dismissible: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) = OverlayRequest(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    containerColor = containerColor,
    isScrollable = isScrollable,
    variant = SheetVariant.CENTER,
    dismissible = dismissible,
    content = content,
)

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
        containerColor = colors.surfaceContainer,
        isScrollable = true,
        dismissible = dismissible,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(DialogContentPadding),
        ) {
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
                    ProvideTextStyle(MiuixTheme.textStyles.title3) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 16.dp)
                                .align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally),
                        ) {
                            it()
                        }
                    }
                }
            }
            text?.let {
                ProvideDialogContentColor(colors.onSurfaceVariantSummary) {
                    ProvideTextStyle(MiuixTheme.textStyles.body1) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 24.dp)
                                .align(Alignment.Start),
                        ) {
                            it()
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}

/** 同时喂 Miuix 与 M3 的 LocalContentColor，未换完的槽位内容颜色一致。 */
@Composable
private fun ProvideDialogContentColor(color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalContentColor provides color,
        androidx.compose.material3.LocalContentColor provides color,
        content = content,
    )
}

private val DialogContentPadding = PaddingValues(24.dp)
