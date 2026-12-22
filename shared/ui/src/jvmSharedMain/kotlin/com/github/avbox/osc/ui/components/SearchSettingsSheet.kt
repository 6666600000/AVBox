package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleSurface

// 来源卡四角统一 12dp squircle 面（官方 Contour 档），勾选靠左。

@Composable
fun SearchSettingsSheet(
    sources: List<SourceBean>,
    selected: Set<String>,
    onApplySelection: (Set<String>) -> Unit,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    showPosterStyle: Boolean = true,
    homeLayout: HomeLayout = HomeLayout.Horizontal,
    onHomeLayoutChange: (HomeLayout) -> Unit = {},
) {
    val allKeys = remember(sources) { sources.map { it.key.orEmpty() }.toSet() }

    val maxSheetHeight = (screenHeightDp() * 0.7f).dp

    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.search_settings),
        // 不覆盖 containerColor：走官方 GlassBottomSheet 画布色
        // （浅灰/深黑），白/深卡浮于其上。
        modifier = modifier.heightIn(max = maxSheetHeight),
        headerContent = if (showPosterStyle) {
            {
                Text(
                    text = stringResource(Res.string.search_home_poster),
                    style = MiuixTheme.textStyles.headline1,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp),
                )
                // 官方 TabRowWithContour（画布色上的描边轨道，45dp 高）；
                // 官方 TabRow 纯文本，原图标随之去掉。
                TabRowWithContour(
                    tabs = listOf(
                        stringResource(Res.string.search_layout_horizontal),
                        stringResource(Res.string.search_layout_vertical),
                    ),
                    selectedTabIndex = if (homeLayout == HomeLayout.Horizontal) 0 else 1,
                    onTabSelected = { index ->
                        onHomeLayoutChange(
                            if (index == 0) HomeLayout.Horizontal else HomeLayout.Vertical,
                        )
                    },
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor = MiuixTheme.colorScheme.surfaceContainerHigh,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                )
            }
        } else {
            null
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SettingsGroup(title = null, cardHorizontalPadding = 0.dp) {
                // 组单 Card（surfaceContainer 白/深卡）浮于官方
                // 画布色抽屉之上，不再自压 surfaceContainerHigh。
                SettingsCard(
                    position = SettingsCardPosition.SINGLE,
                ) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.search_exact),
                        checked = exactMatch,
                        onCheckedChange = onExactMatchChange,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.search_sites),
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (selected.isEmpty()) {
                            stringResource(Res.string.search_sites_none_hint)
                        } else {
                            stringResource(Res.string.search_sites_selected_hint, selected.size, allKeys.size)
                        },
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                TextButton(text = stringResource(Res.string.common_select_all), onClick = { onApplySelection(allKeys) })
                TextButton(text = stringResource(Res.string.common_invert_selection), onClick = { onApplySelection(allKeys - selected) })
            }
            if (sources.isEmpty()) {
                // 空文案字阶：body2 + 摘要色，与搜索页空提示统一。
                Text(
                    text = stringResource(Res.string.search_sites_empty),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    sources.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            val left = pair[0]
                            val leftKey = left.key.orEmpty()
                            SourceCard(
                                name = left.name?.takeIf { it.isNotEmpty() } ?: leftKey,
                                selected = leftKey in selected,
                                onClick = {
                                    onApplySelection(
                                        if (leftKey in selected) selected - leftKey else selected + leftKey,
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                            val right = pair.getOrNull(1)
                            if (right != null) {
                                val rightKey = right.key.orEmpty()
                                SourceCard(
                                    name = right.name?.takeIf { it.isNotEmpty() } ?: rightKey,
                                    selected = rightKey in selected,
                                    onClick = {
                                        onApplySelection(
                                            if (rightKey in selected) selected - rightKey else selected + rightKey,
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 多选官方形态 Checkbox（不再自绘圆点）；选中语言全站统一：
    // 白卡 + primary 字 + 1dp primary 描边。未选中底色取
    // surfaceContainerHighest：抽屉官方灰画布（浅 #F7F7F7）
    // 上 surfaceContainerHigh（#F2F2F2）层级过近近乎融底，
    // Highest（#E8E8E8/深 #3A3A3C）与画布可辨。
    val colors = MiuixTheme.colorScheme
    // 勾选位置全组统一靠左（官方 CheckboxPreference 默认 Start），
    // 不再左右列镜像；圆角四角统一官方 Contour 档 12dp。
    val radius = 12.dp
    Box(
        modifier = modifier
            .squircleSurface(
                color = if (selected) colors.surfaceContainer else colors.surfaceContainerHighest,
                cornerRadius = radius,
            )
            .then(
                if (selected) {
                    Modifier.squircleBorder(
                        width = 1.dp,
                        color = colors.primary,
                        cornerRadius = radius,
                    )
                } else {
                    Modifier
                },
            )
            .toggleable(
                value = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            ),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name,
                style = MiuixTheme.textStyles.body2,
                color = if (selected) colors.primary else colors.onSurfaceContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp),
            )
            Checkbox(
                state = if (selected) ToggleableState.On else ToggleableState.Off,
                onClick = null,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 12.dp),
            )
        }
    }
}
