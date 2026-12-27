package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ripple
import com.github.avbox.osc.ui.md3host.pressMorph
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

/**
 * BasicComponent 与 preference 行垫片。行几何对 MD3 ListItem：
 * 最小高 56、insideMargin 默认 16、start/end 与正文间距 8；
 * 标题 16 Medium、摘要 13/18 次级色单行省略（设置精致化
 * ⑫⑤，2026-12-24）；两行高 64 为登记偏离（MD3 两行 72，
 * 设置精致化⑧）。
 * 整行点击语义：Switch/Checkbox 行点行即切换（同存量），
 * role 分别为 Switch/Checkbox；Arrow 行尾 ChevronForward。
 */

@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    // 一/二/三行最小高 56/64/88（两行 64 登记偏离 MD3 72）。
    val minHeight = when {
        bottomAction != null -> 88.dp
        summary != null -> 64.dp
        else -> 56.dp
    }
    BasicComponent(
        minHeight = minHeight,
        modifier = modifier,
        startAction = startAction,
        endActions = endActions,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        onClick = onClick,
        onClickLabel = onClickLabel,
        role = role,
        holdDownState = holdDownState,
        enabled = enabled,
        interactionSource = interactionSource,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = Md3Theme.textStyles.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                ),
                color = titleColor.color(enabled),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (summary != null) {
            Text(
                text = summary,
                style = Md3Theme.textStyles.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                ),
                color = summaryColor.color(enabled),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BasicComponent(
    modifier: Modifier = Modifier,
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    onClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    role: Role? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    minHeight: Dp = 56.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = source,
            indication = ripple(),
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    // holdDownState（弹窗打开时锚点行保持按压态）以 8% 状态层近似。
    val holdModifier = if (holdDownState) {
        Modifier.background(Md3Theme.colorScheme.onSurface.copy(alpha = 0.08f))
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            // 自组行按压形变（仅可点行；scale .97 spatial）。
            .then(
                if (onClick != null) {
                    Modifier.pressMorph(source, enabled)
                } else {
                    Modifier
                },
            )
            .then(clickModifier)
            .then(holdModifier)
            .heightIn(min = minHeight)
            .padding(insideMargin),
        // 无 bottomAction 时行内容在最小高内垂直居中：heightIn
        // 56/64 扣纵内距 16 后内区 40/48，单行内容（标题 24/
        // 开关 32）与双行（42）都矮于内区，默认 Top 把余量全
        // 压到底部，文字与开关偏上约 3-4dp。有 bottomAction
        // （滑杆行）保持 Top，标题贴顶、滑杆在下。
        verticalArrangement = if (bottomAction == null) {
            Arrangement.Center
        } else {
            Arrangement.Top
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (startAction != null) {
                startAction()
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                content()
            }
            if (endActions != null) {
                Spacer(modifier = Modifier.width(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    endActions()
                }
            }
        }
        if (bottomAction != null) {
            Spacer(modifier = Modifier.height(8.dp))
            bottomAction()
        }
    }
}

object BasicComponentDefaults {
    /** MD3 ListItem 横内距 16、纵内距 8（一/二/三行 56/72/88）。 */
    val InsideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    @Composable
    fun titleColor(
        color: Color = Md3Theme.colorScheme.onBackground,
        disabledColor: Color = Md3Theme.colorScheme.disabledOnSecondaryVariant,
    ): BasicComponentColors = remember(color, disabledColor) {
        BasicComponentColors(color = color, disabledColor = disabledColor)
    }

    @Composable
    fun summaryColor(
        color: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        disabledColor: Color = Md3Theme.colorScheme.disabledOnSecondaryVariant,
    ): BasicComponentColors = remember(color, disabledColor) {
        BasicComponentColors(color = color, disabledColor = disabledColor)
    }
}

@Immutable
data class BasicComponentColors(
    val color: Color,
    val disabledColor: Color,
) {
    fun color(enabled: Boolean): Color = if (enabled) color else disabledColor
}

private val EmptyEndActions: @Composable RowScope.() -> Unit = {}

@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptyEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val arrowColors = ArrowPreferenceDefaults.endActionColors()
    BasicComponent(
        modifier = modifier,
        insideMargin = insideMargin,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        endActions = {
            if (endActions !== EmptyEndActions) {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    endActions()
                }
            }
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.ChevronForward),
                contentDescription = null,
                // 跳转 chevron 与下拉 unfold 同档：24dp
                // onSurfaceVariant（旧 20dp outline 偏小偏淡，
                // 与 unfold 盒宽/色档不一、右缘视觉不对齐）；
                // 禁用仍置灰。值→箭头距 8dp 两行型统一。
                tint = if (enabled) {
                    Md3Theme.colorScheme.onSurfaceVariant
                } else {
                    arrowColors.color(enabled)
                },
                modifier = Modifier.size(24.dp),
            )
        },
        bottomAction = bottomAction,
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
    )
}

object ArrowPreferenceDefaults {
    @Composable
    fun endActionColors(): EndActionColors {
        val color = Md3Theme.colorScheme.onSurfaceVariantSummary
        val disabledColor = Md3Theme.colorScheme.disabledOnSecondaryVariant
        return remember(color, disabledColor) {
            EndActionColors(color = color, disabledColor = disabledColor)
        }
    }
}

@Immutable
data class EndActionColors(
    val color: Color,
    val disabledColor: Color,
) {
    fun color(enabled: Boolean): Color = if (enabled) color else disabledColor
}

@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = EmptyEndActions,
    bottomAction: (@Composable () -> Unit)? = null,
    switchColors: SwitchColors = SwitchDefaults.switchColors(),
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val currentChecked by rememberUpdatedState(checked)
    val currentEnabled by rememberUpdatedState(enabled)
    BasicComponent(
        modifier = modifier,
        insideMargin = insideMargin,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        endActions = {
            if (endActions !== EmptyEndActions) {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    endActions()
                }
            }
            // 单交互节点：整行承担点击/语义，开关只呈现，
            // 不再双 ripple/双语义（全规范 B10）。
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                colors = switchColors,
            )
        },
        bottomAction = bottomAction,
        onClick = {
            if (currentEnabled) currentOnCheckedChange(!currentChecked)
        },
        role = Role.Switch,
        holdDownState = holdDownState,
        enabled = enabled,
    )
}

enum class CheckboxLocation {
    Start,
    End,
}

@Composable
fun CheckboxPreference(
    title: String,
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    checkboxColors: CheckboxColors = CheckboxDefaults.checkboxColors(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    checkboxLocation: CheckboxLocation = CheckboxLocation.Start,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val currentChecked by rememberUpdatedState(checked)
    val currentEnabled by rememberUpdatedState(enabled)
    val toggle: (() -> Unit)? = if (onCheckedChange != null) {
        {
            if (currentEnabled) currentOnCheckedChange?.invoke(!currentChecked)
        }
    } else {
        null
    }
    val checkbox: @Composable () -> Unit = {
        // 单交互节点：整行承担点击/语义，盒只呈现（B10）。
        Checkbox(
            state = if (checked) ToggleableState.On else ToggleableState.Off,
            onClick = null,
            enabled = enabled,
            colors = checkboxColors,
        )
    }
    BasicComponent(
        modifier = modifier,
        insideMargin = insideMargin,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = if (checkboxLocation == CheckboxLocation.Start || startAction != null) {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (checkboxLocation == CheckboxLocation.Start) {
                        checkbox()
                    }
                    if (startAction != null) {
                        if (checkboxLocation == CheckboxLocation.Start) {
                            Spacer(modifier = Modifier.width(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .weight(1f, fill = false),
                        ) {
                            startAction()
                        }
                    }
                }
            }
        } else {
            null
        },
        endActions = {
            if (endActions != null) {
                Row(
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .align(Alignment.CenterVertically)
                        .weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    endActions()
                }
            }
            if (checkboxLocation == CheckboxLocation.End) {
                checkbox()
            }
        },
        bottomAction = bottomAction,
        onClick = toggle,
        role = Role.Checkbox,
        holdDownState = holdDownState,
        enabled = enabled,
    )
}

@Composable
fun SliderPreference(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    valueText: String? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    sliderHeight: Dp = SliderDefaults.MinHeight,
    sliderColors: SliderColors = SliderDefaults.sliderColors(),
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
) {
    BasicComponent(
        modifier = modifier,
        insideMargin = insideMargin,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        endActions = if (valueText != null || endActions != null) {
            {
                if (valueText != null) {
                    Text(
                        text = valueText,
                        style = Md3Theme.textStyles.bodyMedium,
                        color = summaryColor.color(enabled),
                    )
                }
                if (endActions != null) {
                    if (valueText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    endActions()
                }
            }
        } else {
            null
        },
        bottomAction = {
            if (bottomAction != null) {
                bottomAction()
                Spacer(modifier = Modifier.height(8.dp))
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                valueRange = valueRange,
                steps = steps,
                onValueChangeFinished = onValueChangeFinished,
                reverseDirection = reverseDirection,
                height = sliderHeight,
                colors = sliderColors,
                hapticEffect = hapticEffect,
                showKeyPoints = showKeyPoints,
                keyPoints = keyPoints,
                magnetThreshold = magnetThreshold,
            )
        },
        onClick = onClick,
        holdDownState = holdDownState,
        enabled = enabled,
    )
}

/**
 * 单选行（全规范批 2 新增原语）：RadioButton + 选中容器
 * （secondaryContainer），单交互节点；OptionMenu/配置管理
 * 等单选列表批次接入，替代误用的 CheckboxPreference。
 */
@Composable
fun RadioPreference(
    title: String,
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) {
    val container = if (selected) {
        Md3Theme.colorScheme.secondaryContainer
    } else {
        Color.Transparent
    }
    BasicComponent(
        modifier = modifier.background(container),
        insideMargin = insideMargin,
        title = title,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = enabled,
                )
                if (startAction != null) {
                    Spacer(modifier = Modifier.width(16.dp))
                    startAction()
                }
            }
        },
        endActions = endActions,
        onClick = onClick,
        role = Role.RadioButton,
        holdDownState = holdDownState,
        enabled = enabled,
    )
}
