package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 全站 chip（筛选/Weekday/历史/首页分类/题材标签同一套）：
 * miuix v0.9.5-rc06 无官方 Chip 组件，本体直接走官方组件，
 * 不再自创 Surface 选中面。几何一律官方 Button 默认规格
 * （[ButtonDefaults.CornerRadius] 16dp /
 * [ButtonDefaults.InsideMargin] / [ButtonDefaults.MinWidth] /
 * [ButtonDefaults.MinHeight] 40dp、button 字阶）；[capsule]
 * 时圆角取标称高一半（MinHeight/2，搜索历史/搜索结果站点/
 * 首页分类底胶囊，用户拍板保留）。
 *
 * 选中 = 官方 [ButtonDefaults.buttonColorsPrimary]（primary
 * 面 + onPrimary 字）；未选中/无选中语义 =
 * [ButtonDefaults.buttonColors] 默认（secondaryVariant 面 +
 * onSecondaryVariant 字）。不再选中白卡 + Bold——灰画布上
 * 白卡反而更淡，且仓库无此 chip 语言。
 *
 * 三种形态同色同圆角同内边距：
 * - 可点（无长按）：官方 [Button]；
 * - 可点 + 长按（搜索历史词）：官方 [Card] 的
 *   onClick/onLongPress 重载（Button 无长按），颜色由同一套
 *   ButtonColors 映射到 CardColors；
 * - 无点击展示标签（题材）：官方 [Card] 非点击重载。
 */
@Composable
fun MiuixChip(
    label: String,
    selected: Boolean,
    // null = 无点击语义的展示 chip（如题材标签），
    // 不挂 clickable、不报按钮/选中语义。
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    /** 无选中语义的 chip（历史词/分类底）传 false：不报 selected 语义。 */
    selectable: Boolean = true,
    /** 胶囊形（搜索历史/搜索结果站点/首页分类底）：圆角取
     * 标称高一半；默认官方 Button 16dp 圆角。 */
    capsule: Boolean = false,
) {
    val cornerRadius = if (capsule) {
        ButtonDefaults.MinHeight / 2
    } else {
        ButtonDefaults.CornerRadius
    }
    val colors = if (selected && selectable) {
        ButtonDefaults.buttonColorsPrimary()
    } else {
        ButtonDefaults.buttonColors()
    }
    val semanticsModifier = modifier.semantics {
        if (selectable && onClick != null) this.selected = selected
    }
    when {
        onClick != null && onLongClick == null -> {
            Button(
                onClick = onClick,
                modifier = semanticsModifier,
                cornerRadius = cornerRadius,
                colors = colors,
            ) {
                ChipLabel(label)
            }
        }
        onClick != null -> {
            Card(
                modifier = semanticsModifier
                    .semantics { role = Role.Button }
                    .defaultMinSize(
                        minWidth = ButtonDefaults.MinWidth,
                        minHeight = ButtonDefaults.MinHeight,
                    ),
                cornerRadius = cornerRadius,
                insideMargin = ButtonDefaults.InsideMargin,
                colors = CardDefaults.defaultColors(
                    color = colors.color,
                    contentColor = colors.contentColor,
                ),
                showIndication = true,
                onClick = onClick,
                onLongPress = onLongClick,
            ) {
                ChipLabel(label)
            }
        }
        else -> {
            Card(
                modifier = semanticsModifier.defaultMinSize(
                    minWidth = ButtonDefaults.MinWidth,
                    minHeight = ButtonDefaults.MinHeight,
                ),
                cornerRadius = cornerRadius,
                insideMargin = ButtonDefaults.InsideMargin,
                colors = CardDefaults.defaultColors(
                    color = colors.color,
                    contentColor = colors.contentColor,
                ),
            ) {
                ChipLabel(label)
            }
        }
    }
}

@Composable
private fun ChipLabel(label: String) {
    // 官方 TextButton 同款 button 字阶；长标签（站点名/集名）
    // 单行省略，不换行撑高 chip。
    Text(
        text = label,
        style = MiuixTheme.textStyles.button,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}
