package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 搜索设置布局（仓库规范内优化密度）：
// - 海报样式/精准搜索随内容滚动，不再固定在 header 占高，
//   滚到站点区时整屏都给站点；抽屉上限 0.88 屏高。
// - 站点按名称前缀（「初忆 | 4KMP」的「初忆」）分组，组名
//   作 SmallTitle、行内只留短名，去掉 90 行重复前缀；
//   组内双列官方 CheckboxPreference 行（勾选靠左 Start
//   默认、整行点击），单列 90 行压到约 45 行。
// - 官方 InputField 过滤框按名称/key
//   过滤；全选/反选仍官方双 TextButton 等宽行，作用于
//   全部站点不受过滤影响。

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
    var query by remember { mutableStateOf("") }
    var filterExpanded by remember { mutableStateOf(false) }

    // 前缀分组：名称含「|」/「｜」/「丨」时拆组名与短名（订阅配置常用「丨」作分隔，漏了它分组与去前缀全失效、行内全名换行），
    // 无分隔符归入无题组；过滤同时匹配全名与 key。
    val groups = remember(sources, query) {
        val q = query.trim()
        sources
            .filter { source ->
                q.isEmpty() ||
                    source.name.orEmpty().contains(q, ignoreCase = true) ||
                    source.key.orEmpty().contains(q, ignoreCase = true)
            }
            .groupBy { source ->
                val name = source.name.orEmpty()
                val sep = name.indexOfFirst { it == '|' || it == '｜' || it == '丨' }
                if (sep > 0) name.substring(0, sep).trim() else ""
            }
    }

    val maxSheetHeight = (screenHeightDp() * 0.88f).dp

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
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showPosterStyle) {
                SmallTitle(
                    text = stringResource(Res.string.search_home_poster),
                    insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                )
                // 官方 TabRowWithContour 直接落在纯色画布上，
                // 不再套外层白卡。默认轨道色 surface 与画布同色
                // 融为一体，未选中项看不清（2026-12-23 实机），
                // 轨道改官方 tabRowColors 的 surfaceContainerHighest
                // 灰面（同播放器参数分段先例），选中片
                // surfaceContainer 白片浮起；纯文本无图标。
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
                        .padding(top = 8.dp, bottom = 12.dp),
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor =
                            MiuixTheme.colorScheme.surfaceContainerHighest,
                    ),
                    // 分段全改胶囊圆角（半径 = 官方高度一半）。
                    cornerRadius = TabRowDefaults.TabRowWithContourHeight / 2,
                )
            }
            SettingsGroup(title = null, cardHorizontalPadding = 0.dp, glass = true) {
                // 组单 Card（surfaceContainer 白/深卡）浮于官方
                // 画布色抽屉之上，不再自压 surfaceContainerHigh。
                SettingsCard(
                    position = SettingsCardPosition.SINGLE,
                ) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.search_exact),
                        subtitle = stringResource(Res.string.search_exact_summary),
                        checked = exactMatch,
                        onCheckedChange = onExactMatchChange,
                    )
                }
            }
            // 站点标题与已选计数同行，省一行纵向空间。
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallTitle(
                    text = stringResource(Res.string.search_sites),
                    insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (selected.isEmpty()) {
                        stringResource(Res.string.search_sites_none_hint)
                    } else {
                        stringResource(
                            Res.string.search_sites_selected_hint,
                            selected.size,
                            allKeys.size,
                        )
                    },
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
            if (sources.isNotEmpty()) {
                // 官方 InputField 直用（同搜索 rail 过滤框接线）：
                // 45dp 最小高/胶囊/底色/默认搜索图标与清除钮
                // 全官方默认，落在纯色抽屉上不叠玻璃面。
                InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = {},
                    expanded = filterExpanded,
                    onExpandedChange = { filterExpanded = it },
                    label = stringResource(Res.string.search_site_filter_hint),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            // 全选/反选官方形态（仓库 example ButtonSection）：双
            // TextButton 等宽 weight(1f) + 12dp 间距、默认色
            // （secondaryVariant 灰面）。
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
            if (sources.isEmpty() || groups.isEmpty()) {
                Text(
                    text = stringResource(
                        if (sources.isEmpty()) {
                            Res.string.search_sites_empty
                        } else {
                            Res.string.search_sites_filter_empty
                        },
                    ),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
                Spacer(Modifier.height(8.dp))
            } else {
                groups.forEach { (prefix, groupSources) ->
                    if (prefix.isNotEmpty()) {
                        val groupSelected = groupSources.count {
                            it.key.orEmpty() in selected
                        }
                        SmallTitle(
                            text = stringResource(
                                Res.string.search_sites_group_selected,
                                prefix,
                                groupSelected,
                                groupSources.size,
                            ),
                            insideMargin = PaddingValues(
                                horizontal = 0.dp,
                                vertical = 8.dp,
                            ),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (prefix.isEmpty()) 12.dp else 0.dp),
                    ) {
                        SettingsGroup(
                            title = null,
                            cardHorizontalPadding = 0.dp,
                            glass = true,
                        ) {
                            groupSources.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    pair.forEach { source ->
                                        val key = source.key.orEmpty()
                                        val fullName = source.name
                                            ?.takeIf { it.isNotEmpty() } ?: key
                                        val sepIndex = fullName.indexOfFirst {
                                            it == '|' || it == '｜' || it == '丨'
                                        }
                                        val shortName = if (
                                            prefix.isEmpty() || sepIndex < 0
                                        ) {
                                            fullName
                                        } else {
                                            fullName.substring(sepIndex + 1)
                                                .trim()
                                                .ifEmpty { fullName }
                                        }
                                        CheckboxPreference(
                                            title = shortName,
                                            checked = key in selected,
                                            onCheckedChange = { checked ->
                                                onApplySelection(
                                                    if (checked) {
                                                        selected + key
                                                    } else {
                                                        selected - key
                                                    },
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
