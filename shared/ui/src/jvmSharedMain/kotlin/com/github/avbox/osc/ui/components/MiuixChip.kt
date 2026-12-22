package com.github.avbox.osc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MiuixChipContentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

private val MiuixChipMinHeight = 36.dp

/**
 * 全站 chip 统一选中语言（筛选/Weekday/历史/首页筛选同一套）：
 * 选中 = surfaceContainer 白卡 + primary 字 + 1dp primary 描边
 * （官方 primary 选中语言，容器不做 primary/primaryContainer
 * 蓝填充）；未选中 = surfaceContainerHigh 灰底 + onSurface 字、
 * 无描边。圆角统一 [TabRowDefaults.TabRowCornerRadius]（12dp），
 * 文字 body2。几何全站一档：内边距恒 14×8dp、最小高恒
 * [MiuixChipMinHeight]；[contentPadding]/[minHeight] 参数仅为
 * 存量调用签名兼容保留，不再改变几何（五种内边距/最小高收一）。
 */
@Composable
fun MiuixChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    /** 无选中语义的 chip（历史词）传 false：不报 selected 语义。 */
    selectable: Boolean = true,
    /** 额外描边（如 Weekday 的今日标记），与选中描边同色同宽。 */
    outlined: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    centerLabel: Boolean = false,
    labelFontSize: TextUnit = TextUnit.Unspecified,
    minHeight: Dp = 0.dp,
) {
    val colors = MiuixTheme.colorScheme
    val shape = RoundedCornerShape(TabRowDefaults.TabRowCornerRadius)
    Surface(
        modifier = modifier.heightIn(min = MiuixChipMinHeight).semantics {
            role = if (selectable) Role.Checkbox else Role.Button
            if (selectable) this.selected = selected
        },
        shape = shape,
        color = if (selected) colors.surfaceContainer else colors.surfaceContainerHigh,
        contentColor = if (selected) colors.primary else colors.onSurface,
        border = if (selected || outlined) BorderStroke(1.dp, colors.primary) else null,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.body2,
            fontSize = labelFontSize,
            color = if (selected) colors.primary else colors.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centerLabel) TextAlign.Center else null,
            modifier = Modifier
                .then(if (centerLabel) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(MiuixChipContentPadding),
        )
    }
}
