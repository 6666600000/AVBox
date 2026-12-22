package com.github.avbox.osc.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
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
 * 筛选 chip：统一走 [MiuixChip]（选中白卡 + primary 字/描边，
 * 未选中灰底，圆角 12dp），不再 primaryContainer 蓝填充。
 * [cornerRadius] 参数保留兼容旧调用点，实际圆角恒为统一值。
 */
@Composable
internal fun MiuixFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    minHeight: Dp = 32.dp,
    centerLabel: Boolean = false,
    labelFontSize: TextUnit? = null,
) {
    // 几何由 MiuixChip 恒定一档，cornerRadius/minHeight 仅签名兼容。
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
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 全站统一选中语言（同 MiuixChip）：选中白卡 + primary 字 +
    // 1dp primary 描边，未选中灰底 + onSurface 字、无描边；
    // 不再 primaryContainer 蓝填充。Card 无 border 参数，描边
    // 走 Modifier.border（同详情选集剧照卡）。
    val colors = MiuixTheme.colorScheme
    Card(
        modifier = modifier.then(
            if (selected) {
                Modifier.border(1.dp, colors.primary, RoundedCornerShape(cornerRadius))
            } else {
                Modifier
            },
        ),
        cornerRadius = cornerRadius,
        colors = CardDefaults.defaultColors(
            color = if (selected) colors.surfaceContainer else colors.surfaceContainerHigh,
            contentColor = if (selected) colors.primary else colors.onSurface,
        ),
        showIndication = true,
        onClick = onClick,
        content = content,
    )
}
