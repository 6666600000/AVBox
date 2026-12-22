package com.github.avbox.osc.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.github.avbox.osc.ui.components.MiuixChip
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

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

/** Miuix 形态的可选卡片（替代带双行 label 的 M3 FilterChip，如线路切换）。 */
@Composable
internal fun MiuixSelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 全站统一选中语言（同 MiuixChip，官方 TabRow 语言）：
    // 选中 surfaceContainer + onBackground、无描边，未选中
    // secondaryVariant 灰底 + onSecondaryVariant；标题 Bold 由调用方按 selected 给。
    val colors = MiuixTheme.colorScheme
    Card(
        modifier = modifier,
        cornerRadius = cornerRadius,
        colors = CardDefaults.defaultColors(
            color = if (selected) colors.surfaceContainer else colors.secondaryVariant,
            contentColor = if (selected) colors.onBackground else colors.onSecondaryVariant,
        ),
        showIndication = true,
        onClick = onClick,
        content = content,
    )
}
