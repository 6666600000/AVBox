package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.preference.CheckboxPreference

// 站点列表官方形态（仓库 example CheckboxSection）：一张分组
// Card 包 CheckboxPreference 行（勾选靠左 Start 默认），不再
// 两列独立白卡+居中文字。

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
        // 抽屉背景仓库纯色：solidContainer 不捕获 backdrop，
        // 走官方不透明回退 GlassBottomSheetDefaults
        // .containerColor()（= BottomSheetDefaults
        // .backgroundColor()，浅灰/深黑画布），不再玻璃采样
        // 透出海报色；白/深卡浮于纯色画布之上。
        solidContainer = true,
        modifier = modifier.heightIn(max = maxSheetHeight),
        headerContent = if (showPosterStyle) {
            {
                SmallTitle(
                    text = stringResource(Res.string.search_home_poster),
                    insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                )
                // 官方 TabRowWithContour 直接落在纯色画布上，
                // 不再套外层白卡：默认轨道色 surface 与画布同色
                // 融为一体，选中片 surfaceContainer 白片浮起
                // （仓库 tabRowColors 默认）；纯文本无图标。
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
            SettingsGroup(title = null, cardHorizontalPadding = 0.dp, glass = true) {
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
            Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                SmallTitle(
                    text = stringResource(Res.string.search_sites),
                    insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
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
            // 全选/反选官方形态（仓库 example ButtonSection）：双
            // TextButton 等宽 weight(1f) + 12dp 间距、默认色
            // （secondaryVariant 灰面），不再挤在标题行右侧贴边
            // 并排成两块白矩形。
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
                TextButton(
                    text = stringResource(Res.string.common_select_all),
                    onClick = { onApplySelection(allKeys) },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                TextButton(
                    text = stringResource(Res.string.common_invert_selection),
                    onClick = { onApplySelection(allKeys - selected) },
                    modifier = Modifier.weight(1f),
                )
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
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 20.dp),
                ) {
                    SettingsGroup(title = null, cardHorizontalPadding = 0.dp, glass = true) {
                        sources.forEach { source ->
                            val key = source.key.orEmpty()
                            CheckboxPreference(
                                title = source.name?.takeIf { it.isNotEmpty() } ?: key,
                                checked = key in selected,
                                onCheckedChange = { checked ->
                                    onApplySelection(
                                        if (checked) selected + key else selected - key,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

