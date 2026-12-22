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
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TextButton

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
