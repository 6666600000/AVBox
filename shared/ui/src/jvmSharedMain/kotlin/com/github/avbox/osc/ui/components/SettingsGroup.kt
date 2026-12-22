package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.RadioButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val RowLeadingIconSize = 24.dp

private val RowLeadingIconGap = 16.dp

private val TextFieldShape = RoundedCornerShape(16.dp)

private val TextFieldHeight = 48.dp

private val TextFieldIconSize = 20.dp

enum class SettingsCardPosition {
    SINGLE,
    FIRST,
    MIDDLE,
    LAST,
}

/** Miuix 分组卡圆角：外角用 Card 官方 16dp，组内接缝 4dp（Miuix Card 只有统一半径，非对称位置走 Miuix Surface）。 */
private fun shapeFor(position: SettingsCardPosition): Shape = when (position) {
    SettingsCardPosition.SINGLE -> RoundedCornerShape(CardDefaults.CornerRadius)
    SettingsCardPosition.FIRST -> RoundedCornerShape(
        topStart = CardDefaults.CornerRadius,
        topEnd = CardDefaults.CornerRadius,
        bottomEnd = 4.dp,
        bottomStart = 4.dp,
    )
    SettingsCardPosition.MIDDLE -> RoundedCornerShape(4.dp)
    SettingsCardPosition.LAST -> RoundedCornerShape(
        topStart = 4.dp,
        topEnd = 4.dp,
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
    val container = color ?: MiuixTheme.colorScheme.surfaceContainer
    if (shape == null && position == SettingsCardPosition.SINGLE) {
        Card(
            modifier = modifier.fillMaxWidth(),
            cornerRadius = CardDefaults.CornerRadius,
            colors = CardDefaults.defaultColors(color = container),
            content = content,
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape ?: shapeFor(position),
            color = container,
            contentColor = MiuixTheme.colorScheme.onSurface,
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun SettingsGroup(
    title: String?,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        title?.let {
            // HyperOS 分组标题为灰色小字，不用 SmallTitle 默认的 onBackgroundVariant（现呈蓝色）。
            SmallTitle(
                text = it,
                textColor = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                insideMargin = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 8.dp),
            )
        }
        content()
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
    if (onClick != null) {
        // ArrowPreference 自带 Miuix 箭头；valueText 进 endActions（箭头左侧）。
        ArrowPreference(
            title = title,
            summary = subtitle,
            modifier = modifier,
            startAction = startAction,
            endActions = {
                if (valueText != null) {
                    RowValue(text = valueText, enabled = enabled)
                }
            },
            onClick = onClick,
            enabled = enabled,
        )
    } else {
        // 无点击的行不该出现箭头，用 BasicComponent 同版式无箭头。
        BasicComponent(
            modifier = modifier,
            title = title,
            summary = subtitle,
            startAction = startAction,
            endActions = if (valueText != null) {
                { RowValue(text = valueText, enabled = enabled) }
            } else {
                null
            },
            enabled = enabled,
        )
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
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor ?: MiuixTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = tint ?: MiuixTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp),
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
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        startAction = leadingIcon?.let { res ->
            { RowLeadingIcon(res, enabled = true) }
        },
        valueText = valueText,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        steps = steps,
    )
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
    val startAction = RowStartAction(null, leadingIcon, title, enabled)
    if (onCheckedChange != null && subtitleMaxLines == Int.MAX_VALUE) {
        SwitchPreference(
            checked = checked,
            onCheckedChange = onCheckedChange,
            title = title,
            modifier = modifier,
            summary = subtitle,
            startAction = startAction,
            endActions = {
                if (valueText != null) {
                    RowValue(text = valueText, enabled = enabled)
                }
            },
            enabled = enabled,
        )
    } else {
        // SwitchPreference 的 summary 无 maxLines、且要求非空回调；
        // 限行/只读场景用 BasicComponent 内容槽同版式复刻，开关仍是 Miuix Switch。
        BasicComponent(
            modifier = modifier,
            startAction = startAction,
            endActions = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (valueText != null) {
                        RowValue(text = valueText, enabled = enabled, modifier = Modifier.padding(end = 8.dp))
                    }
                    SettingsSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
                }
            },
            onClick = onCheckedChange?.let { change -> { change(!checked) } },
            enabled = enabled,
        ) {
            Text(
                text = title,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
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
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MiuixTheme.textStyles.headline1,
            color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
        RadioButton(selected = selected, onClick = null)
    }
}

@Composable
fun RowLeadingIcon(icon: VariableSymbol, enabled: Boolean) {
    Icon(
        painter = rememberSymbolPainter(icon),
        contentDescription = null,
        tint = if (enabled) {
            MiuixTheme.colorScheme.onSurfaceVariantActions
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
        // 保留 HoistedBasicTextField 的状态桥接与安全输入，表面换 Miuix 色/圆角。
        Surface(
            shape = TextFieldShape,
            color = MiuixTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TextFieldHeight)
                    .padding(start = 16.dp, end = 8.dp),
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
                    masked = masked,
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
                if (masked) {
                    TextFieldIcon(
                        symbol = if (revealed) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                        contentDescription = null,
                        enabled = enabled,
                        onClick = { revealed = !revealed },
                    )
                } else if (clearable && value.isNotEmpty()) {
                    TextFieldIcon(
                        symbol = MiuixIcons.Symbol.Close1,
                        contentDescription = stringResource(Res.string.common_clear),
                        enabled = enabled,
                        onClick = { onValueChange("") },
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
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp)
            .size(TextFieldIconSize),
    )
}
