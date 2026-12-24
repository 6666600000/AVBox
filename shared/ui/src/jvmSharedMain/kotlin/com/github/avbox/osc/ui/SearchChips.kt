package com.github.avbox.osc.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
