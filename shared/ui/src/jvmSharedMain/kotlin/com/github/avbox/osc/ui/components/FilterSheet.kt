package com.github.avbox.osc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    sort: MovieSort.SortData,
    onDismiss: () -> Unit,
    onConfirm: (Map<String, String>) -> Unit,
) {
    var selection by remember(sort.id) { mutableStateOf(sort.filterSelect.toMap()) }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.filter_title, sort.name ?: ""),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        var accepted by remember { mutableStateOf(false) }
        val colors = MiuixTheme.colorScheme
        Column(modifier = Modifier.fillMaxWidth()) {
            sort.filters.forEach { filter ->
                Text(
                    text = filter.name ?: "",
                    style = MiuixTheme.textStyles.headline1,
                    color = colors.onSurface,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    filter.values.orEmpty().forEach { (valueKey, valueName) ->
                        val selected = selection[filter.key.orEmpty()] == valueKey
                        Surface(
                            onClick = {
                                selection = if (selected) {
                                    selection - filter.key.orEmpty()
                                } else {
                                    selection + (filter.key.orEmpty() to valueKey)
                                }
                            },
                            modifier = Modifier.semantics {
                                role = Role.Checkbox
                                this.selected = selected
                            },
                            shape = RoundedCornerShape(ButtonDefaults.CornerRadius),
                            // 官方 primary 选中语言：白卡 + primary 字/描边，
                            // 不做 primaryContainer 蓝填充。
                            color = if (selected) colors.surfaceContainer else colors.surfaceContainerHigh,
                            contentColor = if (selected) colors.primary else colors.onSurface,
                            border = if (selected) BorderStroke(1.dp, colors.primary) else null,
                        ) {
                            Text(
                                text = valueName,
                                style = MiuixTheme.textStyles.body2,
                                color = if (selected) colors.primary else colors.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    text = stringResource(Res.string.filter_clear),
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            selection = emptyMap()
                            onConfirm(emptyMap())
                            dismissAnimated()
                        }
                    },
                )
                TextButton(
                    text = stringResource(Res.string.common_confirm),
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            onConfirm(selection)
                            dismissAnimated()
                        }
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}
