package com.github.avbox.osc.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.Slider
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.squircle.squircleSurface

private val RowLeadingIconSize = 24.dp

private val RowLeadingIconGap = 16.dp

// 徽章：Miuix 无官方徽章组件；字形取官方 Icon 默认 24dp，盒 40dp
// （24 + 两侧 8dp，8dp 为 BasicComponent 官方 start/end 间距单位）。
private val IconBadgeSize = 40.dp

private val IconBadgeGlyphSize = 24.dp

private val IconBadgeRadius = 12.dp

// 官方 TextFieldDefaults.CornerRadius / InsideMargin(16,16)。
private val TextFieldShape = RoundedCornerShape(TextFieldDefaults.CornerRadius)

private val TextFieldIconSize = 20.dp

enum class SettingsCardPosition {
    SINGLE,
    FIRST,
    MIDDLE,
    LAST,
}

/**
 * Miuix 官方分组卡形态：一组一张官方 Card 包多行，行间官方
 * HorizontalDivider，无拼卡接缝。调用点仍按行传 position：
 * SettingsGroup 渲染单张 Card 并提供 [LocalSettingsGroupState]，
 * 组内 SettingsCard 只作行段（MIDDLE/LAST 顶部加分隔线）；
 * 组外独立 SettingsCard（如 FollowVodCard）自带一张 Card。
 * 分隔线左缩进对齐行标题列：带徽章/前置图标的行标题始于
 * 16（InsideMargin）+40（徽章盒）=56dp（前置图标 24+16 间距
 * 同为 56），组内任一行带徽章则全组分隔线缩进 56dp，否则
 * 16dp 对齐无徽章标题列；右缩进 16dp。
 */
private class SettingsGroupState {
    var hasBadgeRow by mutableStateOf(false)
        private set

    fun markBadgeRow() {
        if (!hasBadgeRow) hasBadgeRow = true
    }
}

private val LocalSettingsGroupState = staticCompositionLocalOf<SettingsGroupState?> { null }

private val DividerIndentBadge = 56.dp

private val DividerIndentPlain = 16.dp

private fun shapeFor(position: SettingsCardPosition): Shape = when (position) {
    SettingsCardPosition.SINGLE -> RoundedCornerShape(CardDefaults.CornerRadius)
    SettingsCardPosition.FIRST -> RoundedCornerShape(
        topStart = CardDefaults.CornerRadius,
        topEnd = CardDefaults.CornerRadius,
        bottomEnd = 0.dp,
        bottomStart = 0.dp,
    )
    SettingsCardPosition.MIDDLE -> RoundedCornerShape(0.dp)
    SettingsCardPosition.LAST -> RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomEnd = CardDefaults.CornerRadius,
        bottomStart = CardDefaults.CornerRadius,
    )
}

@Composable
fun SettingsCard(
    position: SettingsCardPosition,
    modifier: Modifier = Modifier,
    color: Color? = null,
    shape: Shape? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val group = LocalSettingsGroupState.current
    if (group == null) {
        // 组外：SINGLE 自带官方 Card；FIRST/MIDDLE/LAST 是懒列表
        // 分组段（官方 example groupedCardItems 形态）：首段只圆上
        // 两角、末段只圆下两角、中间直角、无行间隙，中/末段顶部
        // 分隔线。position 不再被吞（订阅源逐行独立卡根因）。
        val container = color ?: MiuixTheme.colorScheme.surfaceContainer
        if (shape == null && position != SettingsCardPosition.SINGLE) {
            val r = CardDefaults.CornerRadius
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .squircleSurface(
                        color = container,
                        topStart = if (position == SettingsCardPosition.FIRST) r else 0.dp,
                        topEnd = if (position == SettingsCardPosition.FIRST) r else 0.dp,
                        bottomEnd = if (position == SettingsCardPosition.LAST) r else 0.dp,
                        bottomStart = if (position == SettingsCardPosition.LAST) r else 0.dp,
                    ),
            ) {
                if (position != SettingsCardPosition.FIRST) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = DividerIndentPlain, end = 16.dp),
                    )
                }
                content()
            }
        } else if (shape == null) {
            Card(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = CardDefaults.CornerRadius,
                colors = CardDefaults.defaultColors(color = container),
                content = content,
            )
        } else {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = shape,
                color = container,
                contentColor = MiuixTheme.colorScheme.onSurface,
            ) {
                Column(content = content)
            }
        }
        return
    }
    // 组内行段：单张组 Card 已提供卡面/圆角，这里只加分隔线；
    // 显式 color 的行段（调用方自选容器色时）
    // 自绘底色并按段位裁角，不溢出组 Card 圆角。
    val segmentShape = shape ?: shapeFor(position)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (color != null) {
                    Modifier.clip(segmentShape).background(color)
                } else {
                    Modifier
                },
            ),
    ) {
        if (position == SettingsCardPosition.MIDDLE || position == SettingsCardPosition.LAST) {
            HorizontalDivider(
                modifier = Modifier.padding(
                    start = if (group.hasBadgeRow) DividerIndentBadge else DividerIndentPlain,
                    end = 16.dp,
                ),
            )
        }
        content()
    }
}

@Composable
fun SettingsGroup(
    title: String?,
    modifier: Modifier = Modifier,
    // 官方 example 结构：分组自带卡外边距 12dp、页面不再包水平
    // padding，SmallTitle 默认 (28,8) 自然落位（12+行内距 16=28
    // 文字列）。抽屉内宿主 insideMargin 已给 12，传 0 避免叠加。
    cardHorizontalPadding: androidx.compose.ui.unit.Dp = 12.dp,
    titleInsideMargin: PaddingValues? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val groupState = remember { SettingsGroupState() }
    Column(modifier = modifier.fillMaxWidth()) {
        title?.let {
            if (titleInsideMargin != null) {
                SmallTitle(text = it, insideMargin = titleInsideMargin)
            } else {
                SmallTitle(text = it)
            }
        }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = cardHorizontalPadding),
            cornerRadius = CardDefaults.CornerRadius,
            colors = CardDefaults.defaultColors(
                color = MiuixTheme.colorScheme.surfaceContainer,
            ),
        ) {
            CompositionLocalProvider(LocalSettingsGroupState provides groupState) {
                content()
            }
        }
    }
}

@Composable
private fun RowStartAction(
    icon: VariableSymbol?,
    leadingIcon: VariableSymbol?,
    title: String,
    enabled: Boolean,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    // 无对应 Symbol 的品牌图标（如 GitHub）保留原 drawable，走此槽位。
    drawableIcon: DrawableResource? = null,
): (@Composable () -> Unit)? {
    if (icon == null && leadingIcon == null && drawableIcon == null) return null
    // 通知组分隔线缩进对齐徽章行标题列（56dp）。
    val groupState = LocalSettingsGroupState.current
    SideEffect { groupState?.markBadgeRow() }
    return {
        Row(verticalAlignment = Alignment.CenterVertically) {
            leadingIcon?.let { RowLeadingIcon(it, enabled) }
            if (icon != null) {
                SettingsIconBadge(icon, title, iconContainerColor, iconTint)
            } else if (drawableIcon != null) {
                SettingsIconBadge(drawableIcon, title, iconContainerColor, iconTint)
            }
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    icon: VariableSymbol? = null,
    leadingIcon: VariableSymbol? = null,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    SettingsRowImpl(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        valueText = valueText,
        enabled = enabled,
        startAction = RowStartAction(icon, leadingIcon, title, enabled, iconContainerColor, iconTint),
        onClick = onClick,
    )
}

/** 品牌图标（无对应 Symbol，如 GitHub）保留原 drawable 的重载；[icon] 必填以免与 Symbol 版歧义。 */
@Composable
fun SettingsRow(
    title: String,
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    iconContainerColor: Color? = null,
    iconTint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    SettingsRowImpl(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        valueText = valueText,
        enabled = enabled,
        startAction = RowStartAction(
            icon = null,
            leadingIcon = null,
            title = title,
            enabled = enabled,
            iconContainerColor = iconContainerColor,
            iconTint = iconTint,
            drawableIcon = icon,
        ),
        onClick = onClick,
    )
}

/**
 * 设置行标题/摘要：同官方 BasicComponent（headline1 Medium/body2、
 * onBackground/onSurfaceVariantSummary、disabled 色）；
 * ArrowPreference/SwitchPreference 无字重参数，故走 BasicComponent
 * 内容槽，insideMargin/最小行高 56dp 仍全官方默认。
 */
@Composable
private fun SettingsRowText(
    title: String,
    subtitle: String?,
    enabled: Boolean,
    subtitleMaxLines: Int = Int.MAX_VALUE,
) {
    Text(
        text = title,
        style = MiuixTheme.textStyles.headline1,
        fontWeight = FontWeight.Medium,
        color = if (enabled) {
            MiuixTheme.colorScheme.onBackground
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        },
    )
    if (subtitle != null) {
        Text(
            text = subtitle,
            style = MiuixTheme.textStyles.body2,
            color = if (enabled) {
                MiuixTheme.colorScheme.onSurfaceVariantSummary
            } else {
                MiuixTheme.colorScheme.disabledOnSecondaryVariant
            },
            maxLines = subtitleMaxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 官方 ArrowPreference 箭头原样：Next Light、10x16dp、占位 12x32dp、onSurfaceVariantActions。 */
@Composable
private fun SettingsRowArrow(enabled: Boolean) {
    val tint = if (enabled) {
        MiuixTheme.colorScheme.onSurfaceVariantActions
    } else {
        MiuixTheme.colorScheme.disabledOnSecondaryVariant
    }
    val flip = if (LocalLayoutDirection.current == LayoutDirection.Rtl) {
        Modifier.graphicsLayer { scaleX = -1f }
    } else {
        Modifier
    }
    Image(
        painter = rememberSymbolPainter(MiuixIcons.Symbol.Next, weight = SymbolWeights.Light),
        contentDescription = null,
        colorFilter = ColorFilter.tint(tint),
        modifier = Modifier
            .size(width = 10.dp, height = 16.dp)
            .wrapContentSize(unbounded = true)
            .size(width = 12.dp, height = 32.dp)
            .then(flip),
    )
}

@Composable
private fun SettingsRowImpl(
    title: String,
    modifier: Modifier,
    subtitle: String?,
    valueText: String?,
    enabled: Boolean,
    startAction: (@Composable () -> Unit)?,
    onClick: (() -> Unit)?,
) {
    BasicComponent(
        modifier = modifier,
        startAction = startAction,
        endActions = if (valueText != null || onClick != null) {
            {
                // 官方 ArrowPreference：value 区右距箭头 8dp。
                if (valueText != null) {
                    RowValue(
                        text = valueText,
                        enabled = enabled,
                        modifier = if (onClick != null) {
                            Modifier.padding(end = 8.dp)
                        } else {
                            Modifier
                        },
                    )
                }
                if (onClick != null) {
                    SettingsRowArrow(enabled = enabled)
                }
            }
        } else {
            null
        },
        onClick = onClick,
        enabled = enabled,
    ) {
        SettingsRowText(title = title, subtitle = subtitle, enabled = enabled)
    }
}

@Composable
fun SettingsIconBadge(
    icon: VariableSymbol,
    contentDescription: String? = null,
    containerColor: Color? = null,
    tint: Color? = null,
) {
    SettingsIconBadgeBox(rememberSymbolPainter(icon), contentDescription, containerColor, tint)
}

/** 品牌图标（无对应 Symbol，如 GitHub）保留原 drawable 的重载。 */
@Composable
fun SettingsIconBadge(
    icon: DrawableResource,
    contentDescription: String? = null,
    containerColor: Color? = null,
    tint: Color? = null,
) {
    SettingsIconBadgeBox(painterResource(icon), contentDescription, containerColor, tint)
}

@Composable
private fun SettingsIconBadgeBox(
    painter: Painter,
    contentDescription: String?,
    containerColor: Color?,
    tint: Color?,
) {
    Box(
        modifier = Modifier
            .size(IconBadgeSize)
            .squircleClip(IconBadgeRadius)
            .background(containerColor ?: MiuixTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = tint ?: MiuixTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(IconBadgeGlyphSize),
        )
    }
}

@Composable
fun SettingsSliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    valueText: String? = null,
    leadingIcon: VariableSymbol? = null,
) {
    if (leadingIcon != null) {
        val groupState = LocalSettingsGroupState.current
        SideEffect { groupState?.markBadgeRow() }
    }
    // 官方 SliderPreference 版式（BasicComponent + bottomAction 官方 Slider、
    // valueText body2/onSurfaceVariantActions），标题字重 Medium（见 SettingsRowText）。
    BasicComponent(
        modifier = modifier,
        startAction = leadingIcon?.let { res ->
            { RowLeadingIcon(res, enabled = true) }
        },
        endActions = if (valueText != null) {
            {
                Text(
                    text = valueText,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    // 官方 SliderPreference end 区恒右距 8dp。
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        } else {
            null
        },
        bottomAction = {
            Slider(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                onValueChangeFinished = onValueChangeFinished,
                valueRange = valueRange,
                steps = steps,
                // steps 档官方 example 传 Step 触觉（默认 Edge）。
                hapticEffect = if (steps > 0) {
                    SliderDefaults.SliderHapticEffect.Step
                } else {
                    SliderDefaults.DefaultHapticEffect
                },
            )
        },
    ) {
        SettingsRowText(title = title, subtitle = null, enabled = true)
    }
}

@Composable
fun SettingsSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    subtitleMaxLines: Int = Int.MAX_VALUE,
    valueText: String? = null,
    enabled: Boolean = true,
    leadingIcon: VariableSymbol? = null,
) {
    // 官方 SwitchPreference 版式（value 区右距开关 8dp、Role.Switch、开关自带
    // 回调 + 整行点击切换），标题字重 Medium（见 SettingsRowText）；
    // summary 限行/只读（onCheckedChange 为空）同版式，开关不可点。
    BasicComponent(
        modifier = modifier,
        startAction = RowStartAction(null, leadingIcon, title, enabled),
        endActions = {
            if (valueText != null) {
                RowValue(text = valueText, enabled = enabled, modifier = Modifier.padding(end = 8.dp))
            }
            SettingsSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
        onClick = onCheckedChange?.let { change -> { change(!checked) } },
        role = Role.Switch,
        enabled = enabled,
    ) {
        SettingsRowText(
            title = title,
            subtitle = subtitle,
            enabled = enabled,
            subtitleMaxLines = subtitleMaxLines,
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SettingsOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val hapticFeedback = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            // 官方 BasicComponent 行几何：最小行高 56dp、InsideMargin 16dp
            // （RadioButtonPreference 同）；长按为本站附加，故不走官方组件，
            // 但补齐官方 Role.RadioButton 语义与 Toggle 触觉。
            .heightIn(min = 56.dp)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            }
            .combinedClickable(
                onClick = {
                    hapticFeedback.performHapticFeedback(
                        if (selected) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
                    )
                    onClick()
                },
                onLongClick = onLongClick,
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MiuixTheme.textStyles.headline1,
            fontWeight = FontWeight.Medium,
            color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing?.let {
            it()
            // 官方 RadioButtonPreference endActions 右距单选钮 8dp。
            Spacer(Modifier.width(8.dp))
        }
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
fun RowLeadingIcon(icon: VariableSymbol, enabled: Boolean) {
    Icon(
        painter = rememberSymbolPainter(icon),
        contentDescription = null,
        tint = if (enabled) {
            MiuixTheme.colorScheme.onBackground
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        },
        modifier = Modifier.size(RowLeadingIconSize),
    )
    Spacer(Modifier.width(RowLeadingIconGap))
}

@Composable
private fun RowValue(text: String, enabled: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.body2,
        // 官方 value 区色 onSurfaceVariantActions（example
        // BasicComponentSection endActions / SliderPreference 同档）。
        color = if (enabled) {
            MiuixTheme.colorScheme.onSurfaceVariantActions
        } else {
            MiuixTheme.colorScheme.disabledOnSecondaryVariant
        },
        modifier = modifier,
    )
}

@Composable
fun SettingsTextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    masked: Boolean = false,
    clearable: Boolean = false,
) {
    var revealed by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    ClearFocusOnImeDismiss(focusManager, focused)
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.subtitle,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        )
        if (!masked) {
            // 官方 Miuix TextField(state) 全默认规格：圆角
            // TextFieldDefaults.CornerRadius(16dp)、InsideMargin
            // (16,16)、底 secondaryContainer（色板已补 HyperOS
            // 卡内嵌灰）、label 色 onSecondaryContainer、聚焦
            // 2dp primary 边框、main 字阶。清除钮走官方
            // trailingIcon 槽。
            TextField(
                state = rememberHoistedTextFieldState(value, onValueChange),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
                label = placeholder.orEmpty(),
                useLabelAsPlaceholder = true,
                enabled = enabled,
                lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
                trailingIcon = if (clearable && value.isNotEmpty()) {
                    {
                        TextFieldIcon(
                            symbol = MiuixIcons.Symbol.Close1,
                            contentDescription = stringResource(Res.string.common_clear),
                            enabled = enabled,
                            onClick = { onValueChange("") },
                        )
                    }
                } else {
                    null
                },
            )
        } else {
            // 安全输入：官方 TextField 无 secure 变体，官方文档
            // 指定 BasicSecureTextField；表面按官方 TextField
            // chrome 复刻（圆角/InsideMargin/聚焦边框，底色
            // secondaryContainer 与官方 TextField 一致）。
            Surface(
                shape = TextFieldShape,
                color = MiuixTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 2.dp,
                        color = if (focused) {
                            MiuixTheme.colorScheme.primary
                        } else {
                            Color.Transparent
                        },
                        shape = TextFieldShape,
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = TextFieldDefaults.InsideMargin.width,
                            end = 10.dp,
                            top = TextFieldDefaults.InsideMargin.height,
                            bottom = TextFieldDefaults.InsideMargin.height,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HoistedBasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focused = it.isFocused },
                        enabled = enabled,
                        textStyle = MiuixTheme.textStyles.main.copy(
                            color = if (enabled) {
                                MiuixTheme.colorScheme.onSurface
                            } else {
                                MiuixTheme.colorScheme.disabledOnSurface
                            },
                        ),
                        cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
                        masked = true,
                        revealSecret = revealed,
                        decorator = TextFieldDecorator { inner ->
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (value.isEmpty() && placeholder != null) {
                                    Text(
                                        text = placeholder,
                                        style = MiuixTheme.textStyles.main,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            }
                        },
                    )
                    TextFieldIcon(
                        symbol = if (revealed) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                        contentDescription = null,
                        enabled = enabled,
                        onClick = { revealed = !revealed },
                    )
                }
            }
        }
        if (errorText != null) {
            Text(
                text = errorText,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun TextFieldIcon(
    symbol: VariableSymbol,
    contentDescription: String?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Icon(
        painter = rememberSymbolPainter(symbol),
        contentDescription = contentDescription,
        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp)
            .size(TextFieldIconSize),
    )
}
