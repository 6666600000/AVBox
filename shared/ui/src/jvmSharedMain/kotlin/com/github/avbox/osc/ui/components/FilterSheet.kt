package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text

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
        Column(modifier = Modifier.fillMaxWidth()) {
            if (sort.filters.isEmpty()) {
                LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.common_empty_content),
                    errorText = "",
                    retryText = "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            }
            sort.filters.forEach { filter ->
                // 文字列对齐官方 28dp：宿主 insideMargin 12 +
                // 标题内距 16（SmallTitleDefaults 28 为页面档，
                // 抽屉内直用会叠成 40）。
                SmallTitle(
                    text = filter.name ?: "",
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    filter.values.orEmpty().forEach { (valueKey, valueName) ->
                        val selected = selection[filter.key.orEmpty()] == valueKey
                        MiuixChip(
                            label = valueName,
                            selected = selected,
                            onClick = {
                                selection = if (selected) {
                                    selection - filter.key.orEmpty()
                                } else {
                                    selection + (filter.key.orEmpty() to valueKey)
                                }
                            },
                        )
                    }
                }
            }
            // 第四批统一：清除/确定双钮并排（Normal+Primary，
            // 同对话框 footer 排法），不再右下蓝字 TextButton。
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            selection = emptyMap()
                            onConfirm(emptyMap())
                            dismissAnimated()
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(Res.string.filter_clear))
                }
                Button(
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            onConfirm(selection)
                            dismissAnimated()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(stringResource(Res.string.common_confirm))
                }
            }
        }
    }
}
