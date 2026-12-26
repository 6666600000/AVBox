package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Checkbox
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Switch
import com.github.avbox.osc.ui.md3.SwitchColors
import com.github.avbox.osc.ui.md3.SwitchDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.TextField
import com.github.avbox.osc.ui.md3.TextFieldDefaults
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.SymbolWeights
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.SliderDefaults
import com.github.avbox.osc.ui.md3.ArrowPreference
import com.github.avbox.osc.ui.md3.RadioButton
import com.github.avbox.osc.ui.md3.RadioPreference
import com.github.avbox.osc.ui.md3.SliderPreference
import com.github.avbox.osc.ui.md3.SwitchPreference
import com.github.avbox.osc.ui.md3host.verticalScrollBar
import com.github.avbox.osc.ui.md3host.ExperimentalScrollBarApi
import com.github.avbox.osc.ui.md3host.overScrollVertical
import com.github.avbox.osc.ui.md3host.scrollEndHaptic

private val RowLeadingIconSize = 24.dp

// 前置图标 24dp + 本距 8dp + BasicComponent start 间隔
// 16dp，标题左缘 16+24+8+16=64dp（徽章行 72dp，见①）。
private val RowLeadingIconGap = 8.dp

// 图标容器（设计稿 ric）：盒 42dp、圆角 medium 12、
// 字形 22dp（GitHub 满幅字形内缩 19dp），三色 container
// 轮换实底。
private val IconBadgeSize = 42.dp

private val IconBadgeGlyphSize = 22.dp

/**
 * 设置图标容器配色（纯规范版批 5，屏 20）：设计稿 glist
 * ric 三色轮换——primary/secondary/tertiary container +
 * 对应 onContainer，全 token，旧彩虹硬编码调色板
 * （含 0066FF 两处）删除。轮换槽位按图标名登记，
 * 未登记图标按名哈希落槽，新增设置行自动入轮换。
 */
object SettingsIconPalette {
    private val slotByIcon: Map<String, Int> = mapOf(
        "Link" to 0,
        "PlayCircle" to 0,
        "HomeScreen" to 0,
        "Wlan" to 0,
        "SystemPersonalization" to 1,
        "AppSettings" to 1,
        "Schedule" to 1,
        "NotesFill" to 1,
        "Messages" to 2,
        "Movie" to 2,
        "Recent" to 2,
        "DeletedApps" to 2,
        "SystemUpdate" to 2,
        "Log1" to 1,
        "Settings" to 1,
        "ShortVideo" to 0,
    )

    fun slotFor(iconName: String): Int =
        slotByIcon[iconName] ?: iconName.hashCode().mod(3)
}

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
 * 分组段形态（纯规范版批 5）：调用点按行传 position，
 * 每段自带 surfaceContainerLow 面与段落圆角，段间 2dp
 * 间隙、无分隔线；组内组外（选项抽屉/订阅源拼卡）同口径。
 */
private val LocalSettingsGroupState = staticCompositionLocalOf<Boolean> { false }

// Expressive segmented list（纯规范版批 5，屏 20/21）：
// 段落圆角外角 extraLarge 28、段间内角 extraSmall 4、
// 段间 2dp 间隙（设计稿 glist），每段自带
// surfaceContainerLow 面，不再单卡 + inset 分隔线。
private val SettingsGroupCornerRadius = 28.dp

@Composable
private fun shapeFor(position: SettingsCardPosition): Shape = when (position) {
    SettingsCardPosition.SINGLE -> RoundedCornerShape(SettingsGroupCornerRadius)
    SettingsCardPosition.FIRST -> RoundedCornerShape(
        topStart = SettingsGroupCornerRadius,
        topEnd = SettingsGroupCornerRadius,
        bottomEnd = 4.dp,
        bottomStart = 4.dp,
    )
    SettingsCardPosition.MIDDLE -> Md3Theme.shapes.extraSmall
    SettingsCardPosition.LAST -> RoundedCornerShape(
        topStart = 4.dp,
        topEnd = 4.dp,
        bottomEnd = SettingsGroupCornerRadius,
        bottomStart = SettingsGroupCornerRadius,
    )
}

/** 段面色（设计稿 glist row = surfaceContainerLow）。 */
@Composable
internal fun settingsCardColor(): Color =
    Md3Theme.colorScheme.surfaceContainerLow

@Composable
fun SettingsCard(
    position: SettingsCardPosition,
    modifier: Modifier = Modifier,
    color: Color? = null,
    shape: Shape? = null,
    // 旧 inset divider 起点参数：段落形态无分隔线，保留
    // 签名兼容存量调用，不再消费。
    dividerInset: Dp = 16.dp,
    // 旧玻璃抽屉档参数：段面口径全站一套，不再分档。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 段落圆角分段面（屏 20/21）：每段 surfaceContainerLow
    // 自带面，外角 28/内角 4，段间 2dp 间隙由非末段底距
    // 承担；组内组外同形态（选项抽屉/订阅源拼卡同口径）。
    val container = color ?: settingsCardColor()
    val segmentShape = shape ?: shapeFor(position)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                bottom = when (position) {
                    SettingsCardPosition.SINGLE,
                    SettingsCardPosition.LAST -> 0.dp
                    else -> 2.dp
                },
            )
            .clip(segmentShape)
            .background(container),
        content = content,
    )
}

@Composable
fun SettingsGroup(
    title: String?,
    modifier: Modifier = Modifier,
    // MD3 compact 边距 16dp：分组自带段外边距 16、页面不再
    // 包水平 padding，组头与段左缘对齐。抽屉内宿主
    // insideMargin 已给边距时传 0 避免叠加。
    cardHorizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    titleInsideMargin: PaddingValues? = null,
    // 旧玻璃抽屉档参数：段面口径全站一套，不再分档。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        title?.let {
            // 组头（设计稿 13/750 onSurfaceVariant，题段距 10）：
            // 左缘随段外边距与段左缘对齐。
            SmallTitle(
                text = it,
                textColor = Md3Theme.colorScheme.onSurfaceVariant,
                insideMargin = titleInsideMargin
                    ?: PaddingValues(
                        start = cardHorizontalPadding,
                        top = 8.dp,
                        bottom = 10.dp,
                    ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = cardHorizontalPadding),
        ) {
            CompositionLocalProvider(LocalSettingsGroupState provides true) {
                content()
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
                SettingsIconBadge(
                    icon, title, iconContainerColor, iconTint, enabled = enabled,
                )
            } else if (drawableIcon != null) {
                SettingsIconBadge(
                    drawableIcon, title, iconContainerColor, iconTint,
                    enabled = enabled,
                )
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
    // 行尾自绘槽（状态徽章等）：valueText 之后、箭头之前，
    // 右距箭头 8dp 同 value 区；页面不再直调 ArrowPreference。
    trailingContent: (@Composable () -> Unit)? = null,
) {
    SettingsRowImpl(
        title = title,
        modifier = modifier,
        subtitle = subtitle,
        valueText = valueText,
        enabled = enabled,
        startAction = RowStartAction(icon, leadingIcon, title, enabled, iconContainerColor, iconTint),
        onClick = onClick,
        trailingContent = trailingContent,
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
 * SwitchPreference 摘要限行、只读开关）：同
 * BasicComponent title/summary 渲染（bodyLarge Medium 单行/
 * 摘要 13/18 最多 2 行（设置27条②）、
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
    subtitleMaxLines: Int = 2,
) {
    Text(
        text = title,
        style = Md3Theme.textStyles.bodyLarge,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = if (enabled) {
            Md3Theme.colorScheme.onBackground
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
        },
    )
    if (subtitle != null) {
        Text(
            text = subtitle,
            style = Md3Theme.textStyles.summary13,
            color = if (enabled) {
                Md3Theme.colorScheme.onSurfaceVariantSummary
            } else {
                Md3Theme.colorScheme.disabledOnSecondaryVariant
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
    trailingContent: (@Composable () -> Unit)? = null,
) {
    // value 文案与行尾自绘槽并排（间隙 8dp）；两者皆空时
    // 不传 endActions，版式与旧行逐字一致。
    val endActions: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? =
        if (valueText != null || trailingContent != null) {
            {
                if (valueText != null) {
                    RowValue(text = valueText, enabled = enabled)
                }
                if (valueText != null && trailingContent != null) {
                    Spacer(Modifier.width(8.dp))
                }
                trailingContent?.invoke()
            }
        } else {
            null
        }
    if (onClick != null) {
        // ArrowPreference：ChevronForward 20dp outline 色、
        // value 区右距箭头 8dp、禁用标题/摘要/value/箭头置灰；
        // 徽章/前置图标经 startAction 原样保留。
        if (endActions != null) {
            ArrowPreference(
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = startAction,
                endActions = endActions,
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
        // 无点击的信息行：ArrowPreference 恒显箭头，不适用；
        // 走 BasicComponent title/summary 形态、无箭头。
        BasicComponent(
            modifier = modifier,
            title = title,
            summary = subtitle,
            startAction = startAction,
            endActions = endActions,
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
    badgeSize: Dp = IconBadgeSize,
    glyphSize: Dp = IconBadgeGlyphSize,
    enabled: Boolean = true,
) {
    // ric 三色轮换（屏 20）：container 实底 + onContainer
    // 字形；显式 containerColor/tint 仍优先。禁用置灰。
    val scheme = Md3Theme.colorScheme
    val (container, content) = when (SettingsIconPalette.slotFor(icon.name)) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
    SettingsIconBadgeBox(
        rememberSymbolPainter(icon, weight = SymbolWeights.Max),
        contentDescription,
        if (enabled) {
            containerColor ?: container
        } else {
            scheme.onSurface.copy(alpha = 0.08f)
        },
        if (enabled) tint ?: content else scheme.disabledOnSecondaryVariant,
        badgeSize,
        glyphSize,
    )
}

/** 品牌图标（无对应 Symbol，如 GitHub）保留原 drawable 的重载；
 * 字形满幅内缩 19dp，容器走 secondaryContainer 轮换档。 */
@Composable
fun SettingsIconBadge(
    icon: DrawableResource,
    contentDescription: String? = null,
    containerColor: Color? = null,
    tint: Color? = null,
    badgeSize: Dp = IconBadgeSize,
    glyphSize: Dp = 19.dp,
    enabled: Boolean = true,
) {
    val scheme = Md3Theme.colorScheme
    SettingsIconBadgeBox(
        painterResource(icon),
        contentDescription,
        if (enabled) {
            containerColor ?: scheme.secondaryContainer
        } else {
            scheme.onSurface.copy(alpha = 0.08f)
        },
        if (enabled) {
            tint ?: scheme.onSecondaryContainer
        } else {
            scheme.disabledOnSecondaryVariant
        },
        badgeSize,
        glyphSize,
    )
}

@Composable
private fun SettingsIconBadgeBox(
    painter: Painter,
    contentDescription: String?,
    containerColor: Color,
    tint: Color,
    badgeSize: Dp,
    glyphSize: Dp,
) {
    Box(
        modifier = Modifier
            .size(badgeSize)
            .clip(Md3Theme.shapes.medium)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painter,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(glyphSize),
        )
    }
}

/**
 * 滑杆行统一封装（组件统一批 1）：三页私有复制
 * （Danmu/Play/Preference）回切至此。值区 bodyMedium +
 * tnum、轨下 min/max 端点 labelSmall + tnum，禁用同档
 * 置灰；[minText]/[maxText] 任一非空才渲染端点行，
 * 端点行底距非末行 12 / 组末行（[lastInGroup]）16。
 * 无端点时内距走 [stackedAboveNext] 旧口径。
 */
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
    enabled: Boolean = true,
    minText: String? = null,
    maxText: String? = null,
    lastInGroup: Boolean = false,
    // 堆叠距（官方 example SliderSection）：非末行 SliderPreference
    // insideMargin=(16,16,16,0)，末行默认 (16,16,16,16)；
    // 否则相邻行底 16 + 次行顶 16 叠成 32dp。带端点行时
    // 内距底恒 0，底距由端点行承担。
    stackedAboveNext: Boolean = false,
) {
    val hasEndpoints = minText != null || maxText != null
    Column(modifier = modifier) {
        SliderPreference(
            value = value,
            onValueChange = onValueChange,
            title = title,
            startAction = leadingIcon?.let { res ->
                { RowLeadingIcon(res, enabled = enabled) }
            },
            endActions = valueText?.let { text ->
                {
                    Text(
                        text = text,
                        style = Md3Theme.textStyles.bodyMedium.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (enabled) {
                            Md3Theme.colorScheme.onSurfaceVariantSummary
                        } else {
                            Md3Theme.colorScheme.disabledOnSecondaryVariant
                        },
                    )
                }
            },
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            // steps 档官方 example 传 Step 触觉（默认 Edge）。
            hapticEffect = if (steps > 0) {
                SliderDefaults.SliderHapticEffect.Step
            } else {
                SliderDefaults.DefaultHapticEffect
            },
            insideMargin = if (hasEndpoints || stackedAboveNext) {
                PaddingValues(16.dp, 16.dp, 16.dp, 0.dp)
            } else {
                PaddingValues(16.dp)
            },
        )
        if (hasEndpoints) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 2.dp,
                        bottom = if (lastInGroup) 16.dp else 12.dp,
                    ),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            ) {
                SliderEndpointText(minText ?: "", enabled)
                SliderEndpointText(maxText ?: "", enabled)
            }
        }
    }
}

@Composable
private fun SliderEndpointText(text: String, enabled: Boolean) {
    Text(
        text = text,
        style = Md3Theme.textStyles.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = if (enabled) {
            Md3Theme.colorScheme.onSurfaceVariantSummary
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
        },
    )
}

/** 设置开关配色：官方 SwitchDefaults 全默认（开 primary
 * 轨道 + 带勾 thumb、关 surfaceContainerHighest 轨道 +
 * outline 拇指/边框），旧关态轨道压暗自创档删除。 */
@Composable
private fun settingsSwitchColors(): SwitchColors =
    SwitchDefaults.switchColors()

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
        colors = settingsSwitchColors(),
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
    subtitleMaxLines: Int = 2,
    valueText: String? = null,
    enabled: Boolean = true,
    leadingIcon: VariableSymbol? = null,
    // 行尾自绘槽（状态徽章等）：valueText 之后、开关之前，
    // 右距开关 8dp 同 value 区；页面不再直调
    // SwitchPreference（关态色走 settingsSwitchColors）。
    trailingContent: (@Composable () -> Unit)? = null,
) {
    // 摘要统一最多 2 行（②）：限 2 行及以上走 SwitchPreference
    // （BasicComponent 摘要 2 行）；限 1 行（长 URL）走回退。
    if (onCheckedChange != null && subtitleMaxLines >= 2) {
        // 官方 SwitchPreference：Role.Switch、整行点击切换、
        // value 区右距开关 8dp、禁用标题/摘要/开关一并置灰。
        if (valueText != null || trailingContent != null) {
            SwitchPreference(
                checked = checked,
                onCheckedChange = onCheckedChange,
                title = title,
                modifier = modifier,
                summary = subtitle,
                startAction = RowStartAction(null, leadingIcon, title, enabled),
                endActions = {
                    if (valueText != null) {
                        RowValue(text = valueText, enabled = enabled)
                    }
                    if (valueText != null && trailingContent != null) {
                        Spacer(Modifier.width(8.dp))
                    }
                    trailingContent?.invoke()
                },
                switchColors = settingsSwitchColors(),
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
                switchColors = settingsSwitchColors(),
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
        // 回退同高（①）：无摘要 56/有摘要 64，同标题版
        // BasicComponent（内容版默认恒 56 会矮 8）。
        minHeight = if (subtitle != null) 64.dp else 56.dp,
        startAction = RowStartAction(null, leadingIcon, title, enabled),
        endActions = {
            if (valueText != null) {
                RowValue(text = valueText, enabled = enabled, modifier = Modifier.padding(end = 8.dp))
            }
            if (trailingContent != null) {
                trailingContent()
                Spacer(Modifier.width(8.dp))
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
        // 单选行 Radio 化（全规范批 4）：RadioButton +
        // selected container（secondaryContainer），
        // Role.RadioButton，整行单交互节点；订阅源/选项
        // 抽屉/配置线路/直播配置等全部单选行同此形态。
        RadioPreference(
            title = title,
            selected = selected,
            onClick = onClick,
            modifier = modifier
                .padding(horizontal = 8.dp, vertical = 2.dp)
                .clip(Md3Theme.shapes.large),
            endActions = trailing?.let { trailingContent ->
                { trailingContent() }
            },
        )
        return
    }
    // 长按变体（直播配置长按删除）：同 Radio 形态 +
    // selected container，Role.RadioButton。
    val hapticFeedback = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clip(Md3Theme.shapes.large)
            .then(
                if (selected) {
                    Modifier.background(Md3Theme.colorScheme.secondaryContainer)
                } else {
                    Modifier
                },
            )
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
        )
        Text(
            text = title,
            style = Md3Theme.textStyles.headline1,
            fontWeight = FontWeight.Medium,
            color = Md3Theme.colorScheme.onSurface,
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
            Md3Theme.colorScheme.onBackground
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
        },
        modifier = Modifier.size(RowLeadingIconSize),
    )
    Spacer(Modifier.width(RowLeadingIconGap))
}

@Composable
internal fun RowValue(text: String, enabled: Boolean, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = Md3Theme.textStyles.body2,
        // 官方 value 区色 onSurfaceVariantActions（example
        // BasicComponentSection endActions / SliderPreference 同档）。
        color = if (enabled) {
            Md3Theme.colorScheme.onSurfaceVariantActions
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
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
    containerColor: Color? = null,
    keyboardType: androidx.compose.ui.text.input.KeyboardType? = null,
    imeAction: androidx.compose.ui.text.input.ImeAction =
        androidx.compose.ui.text.input.ImeAction.Done,
    onKeyboardAction: androidx.compose.foundation.text.input.KeyboardActionHandler? = null,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocusLost: () -> Unit = {},
) {
    var revealed by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    ClearFocusOnImeDismiss(focusManager, focused)
    Column(modifier = modifier.fillMaxWidth()) {
        // md3 TextField(state) 一体：label 浮动标签；掩码走
        // outputTransformation（同长圆点替换，选区/光标映射
        // 不变），显隐切换即摘挂 transformation，不再自复刻
        // TextField chrome。清除/显隐钮并列 trailingIcon 槽。
        // 提示语无槽位，落 supporting
        // text（见下）。
        TextField(
            state = rememberHoistedTextFieldState(value, onValueChange),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (focusRequester != null) {
                        Modifier.focusRequester(focusRequester)
                    } else {
                        Modifier
                    },
                )
                .onFocusChanged {
                    if (focused && !it.isFocused) onFocusLost()
                    focused = it.isFocused
                },
            label = label,
            enabled = enabled,
            isError = errorText != null,
            colors = TextFieldDefaults.textFieldColors(
                backgroundColor = containerColor
                    ?: Md3Theme.colorScheme.surfaceContainerHigh,
            ),
            lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = when {
                    masked && !revealed ->
                        androidx.compose.ui.text.input.KeyboardType.Password
                    keyboardType != null -> keyboardType
                    else -> androidx.compose.ui.text.input.KeyboardType.Text
                },
                autoCorrectEnabled = false,
                imeAction = imeAction,
            ),
            onKeyboardAction = onKeyboardAction,
            outputTransformation = if (masked && !revealed) {
                MaskOutputTransformation
            } else {
                null
            },
            trailingIcon = if ((clearable && value.isNotEmpty()) || masked) {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (clearable && value.isNotEmpty()) {
                            TextFieldIcon(
                                symbol = Md3Icons.Symbol.Close1,
                                contentDescription = stringResource(Res.string.common_clear),
                                enabled = enabled,
                                onClick = { onValueChange("") },
                            )
                        }
                        if (masked) {
                            TextFieldIcon(
                                symbol = if (revealed) {
                                    Md3Icons.Symbol.Hide
                                } else {
                                    Md3Icons.Symbol.Show
                                },
                                contentDescription = null,
                                enabled = enabled,
                                onClick = { revealed = !revealed },
                            )
                        }
                    }
                }
            } else {
                null
            },
        )
        // supporting text：错误优先于提示（无此槽位，字阶/色
        // 取 body2 + error/onSurfaceVariantSummary 同摘要档）。
        val supporting = errorText ?: placeholder
        if (supporting != null) {
            Text(
                text = supporting,
                style = Md3Theme.textStyles.body2,
                color = if (errorText != null) {
                    Md3Theme.colorScheme.error
                } else {
                    Md3Theme.colorScheme.onSurfaceVariantSummary
                },
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// 掩码 outputTransformation：等长圆点替换显示文本，
// 真值/选区/光标位置映射不变（TextField 掩码接法）。
private val MaskOutputTransformation =
    androidx.compose.foundation.text.input.OutputTransformation {
        if (length > 0) replace(0, length, "\u2022".repeat(length))
    }

@Composable
private fun TextFieldIcon(
    symbol: VariableSymbol,
    contentDescription: String?,
    enabled: Boolean,
    stateDescription: String? = null,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .then(
                if (stateDescription != null) {
                    Modifier.semantics { this.stateDescription = stateDescription }
                } else {
                    Modifier
                },
            ),
    ) {
        Icon(
            painter = rememberSymbolPainter(symbol),
            contentDescription = contentDescription,
            tint = if (enabled) {
                Md3Theme.colorScheme.onSurfaceVariantSummary
            } else {
                Md3Theme.colorScheme.disabledOnSecondaryVariant
            },
            modifier = Modifier.size(TextFieldIconSize),
        )
    }
}
