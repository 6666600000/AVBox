package com.github.avbox.osc.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import com.github.avbox.osc.ui.components.MiuixChip

/** 历史词 chip：胶囊形灰底（四页优化图④），选中语言同
 * MiuixChip 未选中档；搜索联想词同走此 chip，形态一致。 */
@Composable
fun HistoryChip(
    word: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    MiuixChip(
        label = word,
        selected = false,
        selectable = false,
        onClick = onClick,
        onLongClick = onLongClick,
        capsule = true,
    )
}

/**
 * 筛选 chip：统一走 [MiuixChip]（官方 TabRow 选中语言：
 * surfaceContainer + onBackground Bold、无描边，未选中灰底，
 * 圆角 Contour 8dp）。
 */
@Composable
internal fun MiuixFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    centerLabel: Boolean = false,
    labelFontSize: TextUnit? = null,
    capsule: Boolean = false,
) {
    // 几何由 MiuixChip 恒定一档；capsule 仅搜索结果站点
    // 筛选传 true，详情选集等存量调用保持 Contour 圆角。
    MiuixChip(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        centerLabel = centerLabel,
        labelFontSize = labelFontSize ?: TextUnit.Unspecified,
        capsule = capsule,
    )
}
