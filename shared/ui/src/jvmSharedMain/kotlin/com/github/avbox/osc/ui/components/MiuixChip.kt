package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 胶囊档圆角：chip 实际高不是标称 [ButtonDefaults.MinHeight]
 * 40dp——官方 InsideMargin 纵距 13dp×2 + button 字阶
 * 17sp 行高，实际约 46–50dp（随字体/字号缩放浮动），
 * 取标称高一半 20dp 不是真胶囊。squircle 绘制把角半径
 * 钳到短边一半（miuix-squircle SquircleBackground
 * cornerTilePx coerceAtMost halfMin，纯胶囊走圆角矩形
 * 路径），故给足量半径即恒为真胶囊，与实际高/字号缩放
 * 无关；squircle 关闭时 RoundedCornerShape 同样钳制。
 */
internal val MiuixChipCapsuleCornerRadius = 50.dp

/**
 * chip 实际高估算（dp）：纵内距（官方 InsideMargin 上下
 * 合计）+ button 字阶行高，行高按字号 1.45 倍上界估
 * （官方 button 字阶未设 lineHeight，实际行高由字体
 * 度量决定，约 1.2–1.4 倍），与标称最小高取大。供需要
 * 预估行高的调用方（选集网格封顶）统一口径，不再按
 * 40dp 标称高少估。入参为 button 字号换算的 dp 值
 * （含系统字号缩放）。
 */
internal fun miuixChipHeightDp(buttonFontSizeDp: Float): Float {
    val verticalMargin = ButtonDefaults.InsideMargin.calculateTopPadding().value +
        ButtonDefaults.InsideMargin.calculateBottomPadding().value
    return maxOf(
        ButtonDefaults.MinHeight.value,
        verticalMargin + buttonFontSizeDp * 1.45f,
    )
}

/**
 * 全站 chip（筛选/Weekday/历史/首页分类/题材标签同一套）：
 * miuix v0.9.5-rc06 无官方 Chip 组件，本体直接走官方组件，
 * 不再自创 Surface 选中面。几何一律官方 Button 默认规格
 * （[ButtonDefaults.CornerRadius] 16dp /
 * [ButtonDefaults.InsideMargin] /
 * [ButtonDefaults.MinWidth] /
 * [ButtonDefaults.MinHeight] 40dp、button 字阶）；[capsule]
 * 时圆角取 [MiuixChipCapsuleCornerRadius]（搜索历史/搜索
 * 结果站点/首页分类底胶囊，用户拍板保留）。
 *
 * [compact] 为等宽窄格专用紧凑变体（追更星期 8 格/提醒
 * 抽屉 7 格）：官方默认横内距 16dp×2 + MinWidth 58dp
 * 在 360dp 屏每格约 36.8dp 时把文字区挤到约 5dp，
 * 「周一」必截断。紧凑档横内距收到 4dp、minWidth 置零、
 * 字阶降官方 body2（14sp，两字约 28dp，360dp 八格文字区
 * 约 28.8dp 可容纳），纵内距/最小高/选中面/圆角仍官方
 * 默认，行高与普通 chip 基本一致。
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
     * [MiuixChipCapsuleCornerRadius]；默认官方 Button
     * 16dp 圆角。 */
    capsule: Boolean = false,
    /** 等宽窄格紧凑档（星期格）：横内距 4dp、minWidth 0、
     * body2 字阶，其余官方默认。 */
    compact: Boolean = false,
    /** 小号档（首页分类胶囊）：高约 30dp、body2 字阶。 */
    small: Boolean = false,
) {
    val cornerRadius = if (capsule) {
        MiuixChipCapsuleCornerRadius
    } else {
        ButtonDefaults.CornerRadius
    }
    val insideMargin = if (small) {
        PaddingValues(horizontal = 14.dp, vertical = 5.dp)
    } else if (compact) {
        PaddingValues(
            horizontal = 4.dp,
            vertical = ButtonDefaults.InsideMargin.calculateTopPadding(),
        )
    } else {
        ButtonDefaults.InsideMargin
    }
    val minWidth: Dp = if (compact || small) 0.dp else ButtonDefaults.MinWidth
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
                minWidth = minWidth,
                colors = colors,
                insideMargin = insideMargin,
                minHeight = if (small) 30.dp else ButtonDefaults.MinHeight,
            ) {
                ChipLabel(label, compact || small)
            }
        }
        onClick != null -> {
            Card(
                modifier = semanticsModifier
                    .semantics { role = Role.Button }
                    .defaultMinSize(
                        minWidth = minWidth,
                        minHeight = ButtonDefaults.MinHeight,
                    ),
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                colors = CardDefaults.defaultColors(
                    color = colors.color,
                    contentColor = colors.contentColor,
                ),
                showIndication = true,
                onClick = onClick,
                onLongPress = onLongClick,
            ) {
                ChipLabel(label, compact)
            }
        }
        else -> {
            Card(
                modifier = semanticsModifier.defaultMinSize(
                    minWidth = minWidth,
                    minHeight = ButtonDefaults.MinHeight,
                ),
                cornerRadius = cornerRadius,
                insideMargin = insideMargin,
                colors = CardDefaults.defaultColors(
                    color = colors.color,
                    contentColor = colors.contentColor,
                ),
            ) {
                ChipLabel(label, compact)
            }
        }
    }
}

@Composable
private fun ChipLabel(label: String, compact: Boolean) {
    // 官方 TextButton 同款 button 字阶；紧凑档降官方
    // body2。长标签（站点名/集名）单行省略，不换行撑高。
    Text(
        text = label,
        style = if (compact) {
            MiuixTheme.textStyles.body2
        } else {
            MiuixTheme.textStyles.button
        },
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}
