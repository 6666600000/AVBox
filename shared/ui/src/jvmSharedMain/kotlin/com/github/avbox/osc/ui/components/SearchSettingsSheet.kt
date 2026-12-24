package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.HorizontalDivider
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.Md3Theme

// 搜索站点抽屉（2026-12-24 用户令自首页「首页和搜索」
// 迁入搜索页，海报样式沉浸/普通分段整项删除、首页固定
// 沉浸）：固定头行取消/居中标题「搜索站点」/确定；
// 精准搜索、站点勾选先落草稿，点确定才回调应用，
// 取消/下滑/点遮罩直接丢弃草稿（原语义保留）。
// 精准开关与搜索页精准芯片同源（SearchSettingsStore），
// 确定后经 VM setExactMatch 即时重筛，不双源。
// 站点单列全名卡，行间分隔线，右侧圆角方框勾选，
// 整行 toggleable + Role.Checkbox；86 站长列表由底抽屉
// 滚动承接（maxSheetHeight 0.82 屏高）。

@Composable
fun SearchSettingsSheet(
    sources: List<SourceBean>,
    selected: Set<String>,
    onApplySelection: (Set<String>) -> Unit,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allKeys = remember(sources) { sources.map { it.key.orEmpty() }.toSet() }
    // 草稿态：打开时以当前值起步，确定前不回调父级。
    var draftSelected by remember { mutableStateOf(selected) }
    var draftExact by remember { mutableStateOf(exactMatch) }
    var accepted by remember { mutableStateOf(false) }

    val maxSheetHeight = (screenHeightDp() * 0.82f).dp

    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        // 标题进固定头行与取消/确定同排，官方标题槽留空。
        title = null,
        modifier = modifier.heightIn(max = maxSheetHeight),
        headerContent = {
            val dismissAnimated = LocalSheetDismiss.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(Res.string.common_cancel),
                    onClick = { dismissAnimated() },
                )
                Text(
                    text = stringResource(Res.string.search_sites),
                    style = Md3Theme.textStyles.titleLarge,
                    color = Md3Theme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                com.github.avbox.osc.ui.md3.Button(
                    onClick = {
                        if (!accepted) {
                            accepted = true
                            if (draftExact != exactMatch) {
                                onExactMatchChange(draftExact)
                            }
                            if (draftSelected != selected) {
                                onApplySelection(draftSelected)
                            }
                            dismissAnimated()
                        }
                    },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(text = stringResource(Res.string.common_confirm))
                }
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsGroup(title = null, cardHorizontalPadding = 0.dp) {
                SettingsCard(position = SettingsCardPosition.SINGLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.search_exact),
                        checked = draftExact,
                        onCheckedChange = { draftExact = it },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (draftSelected.isEmpty()) {
                            stringResource(Res.string.search_sites_none_hint)
                        } else {
                            stringResource(
                                Res.string.search_sites_selected_all_hint,
                                draftSelected.size,
                                allKeys.size,
                            )
                        },
                        style = Md3Theme.textStyles.bodyMedium,
                        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Md3Chip(
                    label = stringResource(Res.string.common_select_all),
                    selected = false,
                    selectable = false,
                    capsule = true,
                    compact = true,
                    onClick = { draftSelected = allKeys },
                )
                Spacer(Modifier.width(8.dp))
                Md3Chip(
                    label = stringResource(Res.string.common_invert_selection),
                    selected = false,
                    selectable = false,
                    capsule = true,
                    compact = true,
                    onClick = { draftSelected = allKeys - draftSelected },
                )
            }
            if (sources.isEmpty()) {
                Text(
                    text = stringResource(Res.string.search_sites_empty),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                )
            } else {
                SettingsGroup(
                    title = null,
                    modifier = Modifier.padding(top = 16.dp),
                    cardHorizontalPadding = 0.dp,
                ) {
                    sources.forEachIndexed { index, source ->
                        val key = source.key.orEmpty()
                        val checked = key in draftSelected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(
                                    value = checked,
                                    role = Role.Checkbox,
                                ) { nowChecked ->
                                    draftSelected = if (nowChecked) {
                                        draftSelected + key
                                    } else {
                                        draftSelected - key
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = source.name?.takeIf { it.isNotEmpty() } ?: key,
                                style = Md3Theme.textStyles.bodyMedium,
                                color = Md3Theme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(16.dp))
                            com.github.avbox.osc.ui.md3.Checkbox(
                                state = if (checked) {
                                    androidx.compose.ui.state.ToggleableState.On
                                } else {
                                    androidx.compose.ui.state.ToggleableState.Off
                                },
                                onClick = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        if (index != sources.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = Md3Theme.colorScheme.dividerLine,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
