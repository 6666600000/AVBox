package com.github.avbox.osc.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.Res
import com.github.avbox.shared.ui.resources.search_layout_group
import com.github.avbox.shared.ui.resources.search_layout_sites
import com.github.avbox.shared.ui.resources.search_exact_short
import com.github.avbox.shared.ui.resources.search_scope_short
import com.github.avbox.shared.ui.resources.search_sites_selected_hint
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.components.Md3Chip

/** 历史/热搜词 chip（纯规范版批 2 屏 14）：官方 chip
 * small 圆角、透明 + outlineVariant 描边，无选中语义；
 * 长按删除由 Md3Chip 自组面 combinedClickable 承接。 */
@Composable
fun HistoryChip(
    word: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Md3Chip(
        label = word,
        selected = false,
        selectable = false,
        onClick = onClick,
        onLongClick = onLongClick,
    )
}

/**
 * 筛选 chip：统一走 [Md3Chip]（官方 FilterChip 本体：
 * 选中 secondaryContainer + 勾、未选中透明 + 描边）。
 */
@Composable
internal fun Md3FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    capsule: Boolean = false,
    compact: Boolean = false,
) {
    // 几何由官方 FilterChip 默认规格恒定一档；capsule
    // 仅存量调用保留，批 2 屏内已清零。
    Md3Chip(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        capsule = capsule,
        compact = compact,
    )
}

/**
 * 选项行：范围 n/n｜精准｜分组｜列表短名一屏全显
 * （精致化①②⑪，不横滚）；精准只在此行，⋮ 菜单只留
 * 布局单选（③）。空闲/输入/结果三态同行同位。行首
 * 「范围」入口 chip 点开搜索范围 sheet。
 * 点开站点抽屉，未选中档（非筛选语义）。
 */
@Composable
fun SearchOptionChipRow(
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    resultLayout: SearchLayout,
    onSelectLayout: (SearchLayout) -> Unit,
    sitesSelected: Int,
    sitesTotal: Int,
    onOpenSites: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Md3Chip(
            label = stringResource(Res.string.search_scope_short) + " " +
                stringResource(
                    Res.string.search_sites_selected_hint,
                    sitesSelected,
                    sitesTotal,
                ),
            selected = false,
            selectable = false,
            onClick = onOpenSites,
            compact = true,
        )
        Md3FilterChip(
            selected = exactMatch,
            onClick = { onExactMatchChange(!exactMatch) },
            label = stringResource(Res.string.search_exact_short),
            compact = true,
        )
        Md3FilterChip(
            selected = resultLayout == SearchLayout.Horizontal,
            onClick = { onSelectLayout(SearchLayout.Horizontal) },
            label = stringResource(Res.string.search_layout_group),
            compact = true,
        )
        Md3FilterChip(
            selected = resultLayout == SearchLayout.Vertical,
            onClick = { onSelectLayout(SearchLayout.Vertical) },
            label = stringResource(Res.string.search_layout_sites),
            compact = true,
        )
    }
}
