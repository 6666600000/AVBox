package com.github.avbox.osc.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.Res
import com.github.avbox.shared.ui.resources.search_exact
import com.github.avbox.shared.ui.resources.search_layout_group
import com.github.avbox.shared.ui.resources.search_layout_sites
import com.github.avbox.shared.ui.resources.search_sites
import com.github.avbox.shared.ui.resources.search_sites_selected_hint
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.components.Md3Chip

/** 历史词 chip：胶囊形（用户拍板保留），无选中语义走
 * [Md3Chip] 未选中档（官方 buttonColors 默认面）；长按删除
 * 由 Md3Chip 内官方 Card onLongPress 承接。搜索联想词同走
 * 此 chip，形态一致。 */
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
        capsule = true,
    )
}

/**
 * 筛选 chip：统一走 [Md3Chip]（官方 Button 本体：选中
 * buttonColorsPrimary、未选中 buttonColors 默认，默认圆角
 * 16dp/InsideMargin/MinHeight）。
 */
@Composable
internal fun Md3FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    capsule: Boolean = false,
) {
    // 几何由 Md3Chip 官方 Button 默认规格恒定一档；capsule
    // 仅搜索结果站点筛选传 true（胶囊用户拍板保留），详情
    // 选集等存量调用保持 16dp 圆角。
    Md3Chip(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        capsule = capsule,
    )
}

/** 详情页兼容包装（详情本轮不动，非详情走 [Md3FilterChip]）。 */
@Composable
internal fun MiuixFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    capsule: Boolean = false,
) = Md3FilterChip(selected, onClick, label, modifier, capsule)

/**
 * A 深化选项行：精准搜索/横版分组/竖版站点外露为
 * FilterChip 胶囊带勾（不再只藏搜索框 ⋮ 菜单，菜单保留
 * 同步勾选态）。空闲/输入/结果三态同行同位。行首
 * 「搜索站点 已选n/n」入口 chip（2026-12-24 自首页迁入，
 * 行首保可见不被横滚遮）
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
            .horizontalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Md3Chip(
            label = stringResource(Res.string.search_sites) + " " +
                stringResource(
                    Res.string.search_sites_selected_hint,
                    sitesSelected,
                    sitesTotal,
                ),
            selected = false,
            selectable = false,
            onClick = onOpenSites,
            capsule = true,
        )
        Md3FilterChip(
            selected = exactMatch,
            onClick = { onExactMatchChange(!exactMatch) },
            label = stringResource(Res.string.search_exact),
            capsule = true,
        )
        Md3FilterChip(
            selected = resultLayout == SearchLayout.Horizontal,
            onClick = { onSelectLayout(SearchLayout.Horizontal) },
            label = stringResource(Res.string.search_layout_group),
            capsule = true,
        )
        Md3FilterChip(
            selected = resultLayout == SearchLayout.Vertical,
            onClick = { onSelectLayout(SearchLayout.Vertical) },
            label = stringResource(Res.string.search_layout_sites),
            capsule = true,
        )
    }
}
