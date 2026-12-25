package com.github.avbox.osc.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip as M3AssistChip
import androidx.compose.material3.AssistChipDefaults as M3AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip as M3FilterChip
import androidx.compose.material3.FilterChipDefaults as M3FilterChipDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/** 胶囊档圆角（chip 高 32，半径取半即真胶囊）。 */
internal val Md3ChipCapsuleCornerRadius = 16.dp

/**
 * chip 实际高（dp）：MD3 FilterChip 高固定 32，与字号缩放
 * 无关。供需要预估行高的调用方（选集网格封顶）统一口径。
 * 入参保留签名面（旧 button 字号口径）。
 */
internal fun miuixChipHeightDp(buttonFontSizeDp: Float): Float = 32f

/**
 * 全站 chip（筛选/Weekday/历史/首页分类/题材标签同一套，
 * 全规范批 2 D3）：原生 MD3 FilterChip——高 32、labelLarge 14、
 * 圆角 8、未选中透明 + outline、选中 secondaryContainer
 * + check 18 + onSecondaryContainer（不再 primary 实心）。
 * [capsule] 时全胶囊形（搜索历史/站点/分类底保留）；
 * [compact] 等宽窄格（星期格）横内距收 4dp；
 * [small] 旧小号档并入规范 32 高（触控不再不足）；
 * 无选中语义的可点 chip 走 AssistChip；长按/纯展示走
 * 同几何自组面（原生 chip 无长按/无点击形态）。
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun Md3Chip(
    label: String,
    selected: Boolean,
    // null = 无点击语义的展示 chip（如题材标签），
    // 不挂 clickable、不报按钮/选中语义。
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    /** 无选中语义的 chip（历史词/分类底）传 false：不报 selected 语义。 */
    selectable: Boolean = true,
    /** 胶囊形（搜索历史/搜索结果站点/首页分类底）。 */
    capsule: Boolean = false,
    /** 等宽窄格紧凑档（星期格）：横内距 4dp。 */
    compact: Boolean = false,
    /** 小号档（首页分类胶囊）：并入规范 32 高。 */
    small: Boolean = false,
    /** chip 高（首页分类导航 chip 36，默认规范 32）；
     *  assist 形态触控外扩至 48。 */
    chipHeight: Dp = 32.dp,
    /** 尾箭头（导航 affordance，首页分类 chip）。 */
    trailingChevron: Boolean = false,
) {
    val shape: Shape = if (capsule) CircleShape else RoundedCornerShape(8.dp)
    val contentPadding = if (compact) {
        PaddingValues(horizontal = 4.dp)
    } else {
        M3FilterChipDefaults.ContentPadding
    }
    when {
        onClick != null && onLongClick == null && selectable -> {
            M3FilterChip(
                selected = selected,
                onClick = onClick,
                label = { ChipLabel(label) },
                modifier = modifier,
                shape = shape,
                colors = M3FilterChipDefaults.filterChipColors(
                    containerColor = Md3Theme.colorScheme.surfaceContainer,
                    labelColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    iconColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    selectedContainerColor = Md3Theme.colorScheme.secondaryContainer,
                    selectedLabelColor = Md3Theme.colorScheme.onSecondaryContainer,
                    selectedLeadingIconColor = Md3Theme.colorScheme.onSecondaryContainer,
                ),
                border = M3FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = Color.Transparent,
                    selectedBorderColor = Color.Transparent,
                ),
                contentPadding = contentPadding,
                leadingIcon = if (selected) {
                    {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Ok, defaultSize = 18.dp),
                            contentDescription = null,
                            tint = Md3Theme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    null
                },
            )
        }
        onClick != null && onLongClick == null -> {
            // ③⑫ 精致化：container 面 + 次级灰字、去描边
            // （登记偏离 MD3 assist 透明+outline 形态），
            // 灰面与搜索栏/底栏统一 container 一档。
            Box(
                modifier = modifier.height(
                    if (chipHeight > 32.dp) 48.dp else chipHeight,
                ),
                contentAlignment = Alignment.Center,
            ) {
            M3AssistChip(
                onClick = onClick,
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ChipLabel(
                            label,
                            color = Md3Theme.colorScheme.onSurfaceVariant,
                        )
                        if (trailingChevron) {
                            Icon(
                                painter = rememberSymbolPainter(
                                    Md3Icons.Symbol.ChevronForward,
                                    defaultSize = 16.dp,
                                ),
                                contentDescription = null,
                                tint = Md3Theme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                },
                modifier = Modifier.height(chipHeight),
                shape = shape,
                colors = M3AssistChipDefaults.assistChipColors(
                    containerColor = Md3Theme.colorScheme.surfaceContainer,
                    labelColor = Md3Theme.colorScheme.onSurfaceVariant,
                ),
                border = null,
                contentPadding = contentPadding,
            )
            }
        }
        else -> {
            val container = when {
                selected && selectable -> Md3Theme.colorScheme.secondaryContainer
                onClick == null -> Md3Theme.colorScheme.surfaceContainerHigh
                // 历史词等可点无选中 chip 同 ③：container 面。
                else -> Md3Theme.colorScheme.surfaceContainer
            }
            val content = if (selected && selectable) {
                Md3Theme.colorScheme.onSecondaryContainer
            } else {
                Md3Theme.colorScheme.onSurfaceVariantSummary
            }
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = modifier
                    .height(32.dp)
                    .clip(shape)
                    .background(container, shape)
                    .then(
                        if (container == Color.Transparent) {
                            Modifier.border(1.dp, Md3Theme.colorScheme.outline, shape)
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (onClick != null) {
                            Modifier
                                .semantics {
                                    role = Role.Button
                                    if (selectable) this.selected = selected
                                }
                                .combinedClickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(),
                                    role = Role.Button,
                                    onClick = onClick,
                                    onLongClick = onLongClick,
                                )
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = if (compact) 4.dp else 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selected && selectable) {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Ok, defaultSize = 18.dp),
                            contentDescription = null,
                            tint = content,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    ChipLabel(label, color = content)
                }
            }
        }
    }
}

@Composable
private fun ChipLabel(label: String, color: Color = Color.Unspecified) {
    // labelLarge 14/20 Medium；长标签单行省略，不换行撑高。
    Text(
        text = label,
        style = Md3Theme.textStyles.labelLarge,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
    )
}

/** 详情页兼容包装（详情本轮不动，非详情走 [Md3Chip]）。 */
@Composable
fun MiuixChip(
    label: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    selectable: Boolean = true,
    capsule: Boolean = false,
    compact: Boolean = false,
    small: Boolean = false,
) = Md3Chip(label, selected, onClick, modifier, onLongClick, selectable, capsule, compact, small)
