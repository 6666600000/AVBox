package com.github.avbox.osc.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.TextUnit
import com.github.avbox.osc.ui.components.MiuixChip

/** 历史词 chip：与筛选/Weekday 同一选中语言与圆角（见 MiuixChip）。 */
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
) {
    // 几何由 MiuixChip 恒定一档。
    MiuixChip(
        label = label,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        centerLabel = centerLabel,
        labelFontSize = labelFontSize ?: TextUnit.Unspecified,
    )
}
