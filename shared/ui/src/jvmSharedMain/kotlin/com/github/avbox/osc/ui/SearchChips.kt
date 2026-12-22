package com.github.avbox.osc.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HistoryChip(
    word: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, MiuixTheme.colorScheme.outline),
    ) {
        Text(
            text = word,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/**
 * Miuix 形态的筛选 chip（替代 M3 FilterChip）：选中 primaryContainer，
 * 未选中 surfaceContainer，与原 filterChipColors 角色对应。
 */
@Composable
internal fun MiuixFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    minHeight: Dp = 32.dp,
    centerLabel: Boolean = false,
    labelFontSize: TextUnit? = null,
) {
    val colors = MiuixTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = modifier,
        cornerRadius = cornerRadius,
        minWidth = 0.dp,
        minHeight = minHeight,
        colors = ButtonDefaults.buttonColors(
            color = if (selected) colors.primaryContainer else colors.surfaceContainer,
            contentColor = if (selected) {
                colors.onPrimaryContainer
            } else {
                colors.onSurfaceContainerVariant
            },
        ),
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.body2,
            fontSize = labelFontSize ?: TextUnit.Unspecified,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centerLabel) TextAlign.Center else null,
            modifier = if (centerLabel) Modifier.fillMaxWidth() else Modifier,
        )
    }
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
    val colors = MiuixTheme.colorScheme
    Card(
        modifier = modifier,
        cornerRadius = cornerRadius,
        colors = CardDefaults.defaultColors(
            color = if (selected) colors.primaryContainer else colors.surfaceContainer,
            contentColor = if (selected) {
                colors.onPrimaryContainer
            } else {
                colors.onSurfaceContainerVariant
            },
        ),
        showIndication = true,
        onClick = onClick,
        content = content,
    )
}
