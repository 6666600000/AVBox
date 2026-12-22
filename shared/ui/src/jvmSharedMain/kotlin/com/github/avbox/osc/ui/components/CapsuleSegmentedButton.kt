package com.github.avbox.osc.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val TrackPadding = 4.dp

private val TrackSegmentSpacing = 4.dp

private val TrackContentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)

private val SeparatedSegmentSpacing = 8.dp

private val SeparatedContentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

private val ConnectedContentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)

/**
 * Miuix 分段选择：TabRow 只有纯文本且强制 fillMaxWidth，承载不了图标/徽标/不等宽/横滚，
 * 故用 Miuix Surface 复刻三样式，签名与回调不变；颜色直取官方
 * [TabRowDefaults.tabRowColors]（0.9.5-rc06 默认：轨道 surface、
 * 未选中 onSurfaceVariantSummary、选中 surfaceContainer 白卡 +
 * onBackground 黑字，深色随色板角色），圆角 TabRowCornerRadius。
 * 无轨道的 Connected/Separated 未选中段同取官方轨道色 surface。
 */
@Composable
fun <T> CapsuleSegmentedButton(
    options: List<SegmentOption<T>>,
    selectedValue: T,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    style: SegmentStyle = SegmentStyle.Connected,
    containerColor: Color = Color.Unspecified,
    pressMorph: Boolean = false,
    equalWidth: Boolean = true,
    enabled: Boolean = true,
) {
    val selectedIndex = options.indexOfFirst { it.value == selectedValue }.coerceAtLeast(0)
    val tabColors = TabRowDefaults.tabRowColors()
    val container = if (containerColor == Color.Unspecified) {
        tabColors.backgroundColor
    } else {
        containerColor
    }

    if (style == SegmentStyle.Track) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(TabRowDefaults.TabRowCornerRadius + TrackPadding),
            color = container,
        ) {
            Row(
                modifier = Modifier.padding(TrackPadding),
                horizontalArrangement = Arrangement.spacedBy(TrackSegmentSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEachIndexed { index, option ->
                    CapsuleToggleButton(
                        option = option,
                        checked = selectedIndex == index,
                        onCheckedChange = { onOptionSelected(option.value) },
                        index = index,
                        count = options.size,
                        style = style,
                        pressMorph = pressMorph,
                        enabled = enabled,
                        modifier = if (equalWidth) Modifier.weight(1f) else Modifier,
                    )
                }
            }
        }
        return
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            if (style == SegmentStyle.Separated) SeparatedSegmentSpacing else 2.dp,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            CapsuleToggleButton(
                option = option,
                checked = selectedIndex == index,
                onCheckedChange = { onOptionSelected(option.value) },
                index = index,
                count = options.size,
                style = style,
                containerColor = container,
                pressMorph = pressMorph,
                enabled = enabled,
                modifier = if (equalWidth) Modifier.weight(1f) else Modifier,
            )
        }
    }
}

@Composable
private fun <T> CapsuleToggleButton(
    option: SegmentOption<T>,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    index: Int,
    count: Int,
    style: SegmentStyle,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    pressMorph: Boolean = false,
    enabled: Boolean = true,
) {
    CapsuleSegmentToggle(
        checked = checked,
        onCheckedChange = onCheckedChange,
        index = index,
        count = count,
        style = style,
        modifier = modifier,
        containerColor = containerColor,
        pressMorph = pressMorph,
        enabled = enabled,
    ) {
        SegmentContent(
            option = option,
            checked = checked,
            badgeStyle = if (style == SegmentStyle.Track) {
                MiuixTheme.textStyles.footnote1
            } else {
                MiuixTheme.textStyles.body2
            },
        )
    }
}

@Composable
internal fun CapsuleSegmentToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    index: Int,
    count: Int,
    style: SegmentStyle,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    checkedContainerColor: Color? = null,
    checkedContentColor: Color? = null,
    pressMorph: Boolean = false,
    enabled: Boolean = true,
    role: Role = Role.RadioButton,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    // 官方按压反馈为 MiuixIndication 洗色（Surface 内置），不做缩放。

    val colors = MiuixTheme.colorScheme
    val tabColors = TabRowDefaults.tabRowColors()
    val uncheckedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        style == SegmentStyle.Track -> Color.Transparent
        else -> tabColors.backgroundColor
    }
    val resolvedContainer = if (checked) {
        checkedContainerColor ?: tabColors.selectedBackgroundColor
    } else {
        uncheckedContainer
    }
    val uncheckedContent = if (contentColor != Color.Unspecified) {
        contentColor
    } else {
        tabColors.contentColor
    }
    val resolvedContent = when {
        !enabled -> colors.disabledOnSecondaryVariant
        checked -> checkedContentColor ?: tabColors.selectedContentColor
        else -> uncheckedContent
    }

    val shape: Shape = when (style) {
        SegmentStyle.Track, SegmentStyle.Separated ->
            RoundedCornerShape(if (pressMorph && isPressed) PressMorphCornerRadius else TabRowDefaults.TabRowCornerRadius)

        SegmentStyle.Connected -> {
            val outer = TabRowDefaults.TabRowCornerRadius
            val inner = 4.dp
            val pressed = if (pressMorph && isPressed) PressMorphCornerRadius else null
            when {
                count <= 1 -> RoundedCornerShape(pressed ?: outer)
                index == 0 -> RoundedCornerShape(
                    topStart = pressed ?: outer,
                    bottomStart = pressed ?: outer,
                    topEnd = pressed ?: inner,
                    bottomEnd = pressed ?: inner,
                )
                index == count - 1 -> RoundedCornerShape(
                    topStart = pressed ?: inner,
                    bottomStart = pressed ?: inner,
                    topEnd = pressed ?: outer,
                    bottomEnd = pressed ?: outer,
                )
                else -> RoundedCornerShape(pressed ?: inner)
            }
        }
    }

    val contentPadding = when (style) {
        SegmentStyle.Track -> TrackContentPadding
        SegmentStyle.Separated -> SeparatedContentPadding
        SegmentStyle.Connected -> ConnectedContentPadding
    }

    Surface(
        onClick = { onCheckedChange(!checked) },
        modifier = modifier
            .semantics {
                this.role = role
                this.selected = checked
            }
        enabled = enabled,
        shape = shape,
        color = resolvedContainer,
        contentColor = resolvedContent,
        interactionSource = interactionSource,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides resolvedContent,
        ) {
            Row(
                modifier = Modifier.padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

@Composable
private fun <T> SegmentContent(option: SegmentOption<T>, checked: Boolean, badgeStyle: TextStyle) {
    if (option.icon != null) {
        Icon(imageVector = option.icon, contentDescription = null)
        Spacer(Modifier.size(8.dp))
    } else if (option.iconPainter != null) {
        Icon(painter = option.iconPainter, contentDescription = null)
        Spacer(Modifier.size(8.dp))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = option.label,
            fontWeight = FontWeight.Normal,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        option.badge?.let { badge ->
            Text(
                text = badge,
                style = badgeStyle,
                color = LocalContentColor.current.copy(alpha = 0.75f),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}
