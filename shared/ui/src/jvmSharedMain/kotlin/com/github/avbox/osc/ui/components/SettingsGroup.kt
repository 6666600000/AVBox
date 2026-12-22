package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Checkbox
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
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.basic.verticalScrollBar
import top.yukonga.miuix.kmp.interfaces.ExperimentalScrollBarApi
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

private val RowLeadingIconSize = 24.dp

// 官方 example ArrowSection 前置图标 Box padding(end=8.dp)，
// BasicComponent 布局另加 start 间隔 8dp，合计图标→标题 16dp；
// 此处只补前一半，旧 16dp 会叠成 24dp 使标题列右偏。
private val RowLeadingIconGap = 8.dp

// 徽章：Miuix 无官方徽章组件；字形取官方 Icon 默认 24dp，盒 40dp
// （24 + 两侧 8dp，8dp 为 BasicComponent 官方 start/end 间距单位）。
private val IconBadgeSize = 40.dp

private val IconBadgeGlyphSize = 24.dp

private val IconBadgeRadius = 12.dp

// 官方 TextFieldDefaults.CornerRadius / InsideMargin(16,16)。
private val TextFieldShape = RoundedCornerShape(TextFieldDefaults.CornerRadius)

private val TextFieldIconSize = 20.dp

/**
 * 设置页滚动规格（官方 example SettingsPage/ThemeSettingsPage）：
 * LazyColumn overscrollEffect=null + pageScrollModifiers
 * （scrollEndHaptic + overScrollVertical）+ VerticalScrollBar。
 * 本站设置页为 Column（保弹窗/行内状态不随懒列表回收），
 * 等价接法：滚动条修饰符须在 verticalScroll 之前（官方
 * verticalScrollBar 文档），overscroll 关闭系统辉光只留
 * Miuix overScrollVertical 回弹。trackPadding 跳过顶栏区。
 */
@OptIn(ExperimentalScrollBarApi::class)
@Composable
fun Modifier.settingsPageScroll(
    state: ScrollState,
    trackPadding: PaddingValues = PaddingValues(0.dp),
): Modifier = this
    .scrollEndHaptic()
    .overScrollVertical()
    .verticalScrollBar(state = state, trackPadding = trackPadding)
    .verticalScroll(state, overscrollEffect = null)

enum class SettingsCardPosition {
    SINGLE,
    FIRST,
    MIDDLE,
    LAST,
}

/**
 * Miuix 官方分组卡形态（example groupedCardItems）：一组一张
 * 官方 Card 包多行，行间无分隔线、无拼卡接缝。调用点仍按行
 * 传 position：SettingsGroup 渲染单张 Card 并提供
 * [LocalSettingsGroupState]，组内 SettingsCard 只作行段；
 * 组外独立 SettingsCard（如 FollowVodCard）自带一张 Card，
 * FIRST/MIDDLE/LAST 分段拼卡同样无行间分隔线。
 */
private val LocalSettingsGroupState = staticCompositionLocalOf<Boolean> { false }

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
    // 玻璃抽屉内单卡走官方 GlassCard（20dp 半透明）；页面档 false。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val inGroup = LocalSettingsGroupState.current
    if (!inGroup) {
        // 组外：SINGLE 自带官方 Card；FIRST/MIDDLE/LAST 是懒列表
        // 分组段（官方 example groupedCardItems 形态）：首段只圆上
        // 两角、末段只圆下两角、中间直角、无行间隙无分隔线。position 不再被吞（订阅源逐行独立卡根因）。
        val container = color ?: MiuixTheme.colorScheme.surfaceContainer
        if (shape == null && position != SettingsCardPosition.SINGLE) {
            val r = CardDefaults.CornerRadius
            // 官方 example CardSegment 接缝：非末段底边外延 2px
            // 同色，避免 0.5x 降采样 RenderNode 光栅化 AA 黑缝。
            val seamBleed = if (position != SettingsCardPosition.LAST && container.alpha == 1f) {
                Modifier.drawBehind {
                    val bleedTop = (size.height - 2f).coerceAtLeast(0f)
                    drawRect(
                        color = container,
                        topLeft = Offset(0f, bleedTop),
                        size = Size(size.width, size.height - bleedTop + 2f),
                    )
                }
            } else {
                Modifier
            }
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .then(seamBleed)
                    .squircleSurface(
                        color = container,
                        topStart = if (position == SettingsCardPosition.FIRST) r else 0.dp,
                        topEnd = if (position == SettingsCardPosition.FIRST) r else 0.dp,
                        bottomEnd = if (position == SettingsCardPosition.LAST) r else 0.dp,
                        bottomStart = if (position == SettingsCardPosition.LAST) r else 0.dp,
                    ),
            ) {
                content()
            }
        } else if (shape == null && glass) {
            GlassCard(
                modifier = modifier.fillMaxWidth(),
                content = content,
            )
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
    // 组内行段：单张组 Card 已提供卡面/圆角，行间无分隔线；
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
    // 玻璃抽屉内分组走官方 GlassCard；页面档普通 Card。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    
    Column(modifier = modifier.fillMaxWidth()) {
        title?.let {
            if (titleInsideMargin != null) {
                SmallTitle(text = it, insideMargin = titleInsideMargin)
            } else {
                SmallTitle(text = it)
            }
        }
        if (glass) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = cardHorizontalPadding),
            ) {
                CompositionLocalProvider(LocalSettingsGroupState provides true) {
                    content()
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = cardHorizontalPadding),
                cornerRadius = CardDefaults.CornerRadius,
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surfaceContainer,
                ),
            ) {
                CompositionLocalProvider(LocalSettingsGroupState provides true) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun RowStartAction(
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

/**
 * 设置行标题/摘要（仅官方组件无对应参数的回退行使用，如
 * SwitchPreference 摘要无限行、只读开关）：同官方
 * BasicComponent title/summary 渲染（headline1 Medium/body2、
 * onBackground/onSurfaceVariantSummary、disabled 色）。
 * 常规行直接走官方 Arrow/Switch/Slider/Checkbox
 * Preference，标题/摘要/箭头/Role/holdDownState/禁用置灰
 * 全由官方组件承担，不再自绘。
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
        // 官方 ArrowPreference：Next Light 箭头、value 区右距
        // 箭头 8dp、禁用时标题/摘要/value/箭头一并置灰；
        // 徽章/前置图标经 startAction 原样保留。
        if (valueText != null) {
            ArrowPreference(
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = startAction,
                endActions = { RowValue(text = valueText, enabled = enabled) },
                onClick = onClick,
                enabled = enabled,
            )
        } else {
            ArrowPreference(
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = startAction,
                onClick = onClick,
                enabled = enabled,
            )
        }
    } else {
        // 无点击的信息行：官方 ArrowPreference 恒显箭头，不适用；
        // 走官方 BasicComponent title/summary 形态、无箭头。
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
    SettingsIconBadgeBox(
        // 徽章图标全站统一实心档 SymbolWeights.Max（700），
        // 不再各字形默认字重混排（线性/实心观感不一）。
        rememberSymbolPainter(icon, weight = SymbolWeights.Max),
        contentDescription,
        containerColor,
        tint,
    )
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
    // 堆叠距（官方 example SliderSection）：非末行 SliderPreference
    // insideMargin=(16,16,16,0)，末行默认 (16,16,16,16)；
    // 否则相邻行底 16 + 次行顶 16 叠成 32dp。
    stackedAboveNext: Boolean = false,
) {
    // 官方 SliderPreference：bottomAction 官方 Slider、valueText
    // body2/onSurfaceVariantActions 右距 8dp、标题/摘要官方字阶。
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        startAction = leadingIcon?.let { res ->
            { RowLeadingIcon(res, enabled = true) }
        },
        valueText = valueText,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        // steps 档官方 example 传 Step 触觉（默认 Edge）。
        hapticEffect = if (steps > 0) {
            SliderDefaults.SliderHapticEffect.Step
        } else {
            SliderDefaults.DefaultHapticEffect
        },
        insideMargin = if (stackedAboveNext) {
            PaddingValues(16.dp, 16.dp, 16.dp, 0.dp)
        } else {
            PaddingValues(16.dp)
        },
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
    if (onCheckedChange != null && subtitleMaxLines == Int.MAX_VALUE) {
        // 官方 SwitchPreference：Role.Switch、整行点击切换、
        // value 区右距开关 8dp、禁用标题/摘要/开关一并置灰。
        if (valueText != null) {
            SwitchPreference(
                checked = checked,
                onCheckedChange = onCheckedChange,
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = RowStartAction(null, leadingIcon, title, enabled),
                endActions = { RowValue(text = valueText, enabled = enabled) },
                enabled = enabled,
            )
        } else {
            SwitchPreference(
                checked = checked,
                onCheckedChange = onCheckedChange,
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = RowStartAction(null, leadingIcon, title, enabled),
                enabled = enabled,
            )
        }
        return
    }
    // 官方 SwitchPreference 无只读（onCheckedChange 非空）与
    // 摘要限行参数：只读行/长 URL 摘要限 1 行的行保留
    // BasicComponent 同版式回退（Role.Switch、value 右距 8dp、
    // 开关不可点不置灰），避免长摘要撑高整行。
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
    if (onLongClick == null) {
        // 选中统一 B 勾选行（用户拍板）：官方 CheckboxPreference
        // 默认 CheckboxLocation.Start（勾选钮在标题前）、
        // Role.Checkbox、整行点击；订阅源/选项抽屉/配置线路/
        // 直播配置等全部单选行同此形态，标题不染 primary。
        // 点击已选行同样回调 onClick（调用方决定关闭/无操作）。
        if (trailing != null) {
            CheckboxPreference(
                title = title,
                checked = selected,
                onCheckedChange = { onClick() },
                modifier = modifier,
                endActions = { trailing() },
                checkboxLocation = CheckboxLocation.Start,
            )
        } else {
            CheckboxPreference(
                title = title,
                checked = selected,
                onCheckedChange = { onClick() },
                modifier = modifier,
                checkboxLocation = CheckboxLocation.Start,
            )
        }
        return
    }
    // 官方 CheckboxPreference 无长按参数：直播配置长按删除
    // 行保留同几何回退（最小行高 56dp、InsideMargin 16dp、
    // Role.Checkbox 语义与 Toggle 触觉同官方，勾选钮在前）。
    val hapticFeedback = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .semantics {
                role = Role.Checkbox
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
        Checkbox(
            state = if (selected) ToggleableState.On else ToggleableState.Off,
            onClick = null,
            modifier = Modifier.padding(end = 5.dp),
        )
        Text(
            text = title,
            style = MiuixTheme.textStyles.headline1,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing?.let { it() }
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
internal fun RowValue(text: String, enabled: Boolean, modifier: Modifier = Modifier) {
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
        if (!masked) {
            // 官方 Miuix TextField(state)：label 为浮动标签
            // （useLabelAsPlaceholder=false，有值时上浮缩小，
            // example TextFieldSection "With title" 同款），不再
            // 外置标题行 + 占位标签双层。提示语无官方槽位，
            // 落 supporting text（见下）。清除钮走官方
            // trailingIcon 槽；圆角/InsideMargin/聚焦边框全默认。
            TextField(
                state = rememberHoistedTextFieldState(value, onValueChange),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
                label = label,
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
            // 安全输入：官方文档指定 BasicSecureTextField，不要
            // 普通 TextField 加遮罩代替；表面按官方 TextField
            // chrome 复刻（圆角 16/InsideMargin 16/聚焦 2dp 边框/
            // secondaryContainer 底/浮动标签 17→10、上浮
            // InsideMargin.height/2、输入区下移同量）。
            // 清除钮与显隐钮并列 trailing：旧实现掩码分支吞掉
            // clearable，TMDB API Key 清除钮根本不渲染（失效根因）。
            val floating = value.isNotEmpty()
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
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = label,
                            fontSize = TextFieldLabelNormalSize.value.sp,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .layout { measurable, constraints ->
                                    // 浮动标签不占布局高（同官方
                                    // DecorationBox 标签与输入同格叠放）。
                                    val placeable = measurable.measure(constraints)
                                    layout(placeable.width, 0) {
                                        placeable.placeRelative(0, -placeable.height / 2)
                                    }
                                }
                                .graphicsLayer {
                                    val scale = if (floating) {
                                        TextFieldLabelFloatingSize.value /
                                            TextFieldLabelNormalSize.value
                                    } else {
                                        1f
                                    }
                                    scaleX = scale
                                    scaleY = scale
                                    transformOrigin = TransformOrigin(0f, 0f)
                                    translationY = if (floating) {
                                        -TextFieldDefaults.InsideMargin.height.toPx() / 2f
                                    } else {
                                        0f
                                    }
                                },
                        )
                        HoistedBasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = if (floating) {
                                        TextFieldDefaults.InsideMargin.height / 2
                                    } else {
                                        0.dp
                                    },
                                )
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
                        )
                    }
                    if (clearable && value.isNotEmpty()) {
                        TextFieldIcon(
                            symbol = MiuixIcons.Symbol.Close1,
                            contentDescription = stringResource(Res.string.common_clear),
                            enabled = enabled,
                            onClick = { onValueChange("") },
                        )
                    }
                    TextFieldIcon(
                        symbol = if (revealed) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                        contentDescription = null,
                        enabled = enabled,
                        onClick = { revealed = !revealed },
                    )
                }
            }
        }
        // supporting text：错误优先于提示（官方无此槽位，字阶/色
        // 取 body2 + error/onSurfaceVariantSummary 同摘要档）。
        val supporting = errorText ?: placeholder
        if (supporting != null) {
            Text(
                text = supporting,
                style = MiuixTheme.textStyles.body2,
                color = if (errorText != null) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
    }
}

// 官方 TextFieldDefaults 内部档：LabelFontSizeNormal 17 /
// LabelFontSizeFloating 10（internal 不可引，数值照源码）。
private val TextFieldLabelNormalSize = 17.dp

private val TextFieldLabelFloatingSize = 10.dp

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
