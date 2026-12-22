package com.github.avbox.osc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val MiuixChipContentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)

/**
 * chip 默认触控高：miuix 无官方 Chip 组件，取官方可点控件
 * 最小高档 [ButtonDefaults.MinHeight]（40dp，同
 * IconButtonDefaults.MinHeight）。
 */
private val MiuixChipMinHeight: Dp = ButtonDefaults.MinHeight

/**
 * 全站 chip 统一选中语言（筛选/Weekday/历史/首页筛选同一套），
 * 直取官方 TabRow 选中语言（TabRowDefaults.tabRowColors 默认
 * selectedBackgroundColor/selectedContentColor）：选中 =
 * surfaceContainer 白卡 + onBackground Bold 字、无描边（不再
 * primary 字/描边）；未选中 = secondaryVariant 灰底（官方 Button 面）+
 * onSecondaryVariant 字、无描边。圆角默认官方 Contour 档
 * [TabRowDefaults.TabRowWithContourCornerRadius]（8dp，
 * TabRowCornerRadius 12dp 为标准档、不用）；capsule=true
 * 时为胶囊形（搜索历史/搜索结果站点筛选专用），
 * 文字 body2。默认几何一档：内边距 14×8dp、触控高
 * [MiuixChipMinHeight]（40dp）；[contentPadding]/[minHeight]
 * 参数真实生效（调用方显式传值即按传值，触控面与文字
 * 垂直居中随之调整），不再静默忽略。
 */
@Composable
fun MiuixChip(
    label: String,
    selected: Boolean,
    // null = 无点击语义的展示 chip（如分类/题材标签），
    // 不挂 clickable、不报按钮/单选语义。
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    /** 无选中语义的 chip（历史词）传 false：不报 selected 语义。 */
    selectable: Boolean = true,
    /** 额外描边（如 Weekday 的今日标记）；选中态无描边，故仅未选中时画。 */
    outlined: Boolean = false,
    contentPadding: PaddingValues = MiuixChipContentPadding,
    centerLabel: Boolean = false,
    labelFontSize: TextUnit = TextUnit.Unspecified,
    minHeight: Dp = MiuixChipMinHeight,
    /** 胶囊形（搜索历史/搜索结果站点筛选）：圆角取高度一半，
     * 同分段 TabRow 胶囊口径；默认仍官方 Contour 8dp，
     * 筛选/Weekday/首页分类等存量调用形态不变。 */
    capsule: Boolean = false,
) {
    val colors = MiuixTheme.colorScheme
    val shape = if (capsule) {
        CircleShape
    } else {
        RoundedCornerShape(TabRowDefaults.TabRowWithContourCornerRadius)
    }
    Surface(
        modifier = modifier.heightIn(min = minHeight).semantics {
            // chip 组均为单选（筛选/Weekday/分组），语义 Radio
            // 而非 Checkbox；无点击的展示 chip 不报 role。
            if (onClick != null) {
                role = if (selectable) Role.RadioButton else Role.Button
            }
            if (selectable) this.selected = selected
        },
        shape = shape,
        color = if (selected) colors.surfaceContainer else colors.secondaryVariant,
        contentColor = if (selected) colors.onBackground else colors.onSecondaryVariant,
        border = if (outlined && !selected) BorderStroke(1.dp, colors.primary) else null,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.body2,
            fontSize = labelFontSize,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) colors.onBackground else colors.onSecondaryVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centerLabel) TextAlign.Center else null,
            modifier = Modifier
                .then(if (centerLabel) Modifier.fillMaxWidth() else Modifier)
                .clip(shape)
                .then(
                    if (onClick != null) {
                        Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    } else {
                        Modifier
                    },
                )
                // 触控面本身撑到 minHeight（不只是 Surface 外框），
                // 内边距后文字在剩余高度内垂直居中。
                .heightIn(min = minHeight)
                .padding(contentPadding)
                .wrapContentHeight(Alignment.CenterVertically),
        )
    }
}
