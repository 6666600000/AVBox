package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Checkbox
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Surface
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
import com.github.avbox.osc.ui.md3.CheckboxLocation
import com.github.avbox.osc.ui.md3.CheckboxPreference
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

// 徽章（设置精致化③④+彩色，2026-12-24）：统一盒 40dp
// 圆角 12、字形 22dp（GitHub 满幅字形内缩 19dp），容器为
// 图标色 16% 底（浅色字形先压暗 18% 提对比，设置27条㉓）；
// 哈希三形态（圆/方/cookie）退役。磁贴盒 40/字形 22 同档。
private val IconBadgeSize = 40.dp

private val IconBadgeGlyphSize = 22.dp

/**
 * 设置图标配色登记真源（2026-12-24 用户拍板：磁贴 A88 +
 * 设置列表所有图标彩色）。每行一色、克制饱和，深色各提亮
 * 一档；键为 VariableSymbol.name（语言无关、稳定），未登记
 * 图标按名哈希落入轮换表，新增设置行自动彩色不回灰。
 * 磁贴四色：配置蓝/主题紫/播放橙/弹幕绿（效果图定版值）。
 */
object SettingsIconPalette {
    // name -> (浅色, 深色)
    private val byIcon: Map<String, Pair<Color, Color>> = mapOf(
        "Link" to (Color(0xFF0066FF) to Color(0xFF4D94FF)),
        "SystemPersonalization" to (Color(0xFF7C5CD6) to Color(0xFFA68BEB)),
        "PlayCircle" to (Color(0xFFE07B2A) to Color(0xFFF09A4D)),
        "ShortVideo" to (Color(0xFFE07B2A) to Color(0xFFF09A4D)),
        "Messages" to (Color(0xFF2E9E6B) to Color(0xFF4CC38A)),
        "AppSettings" to (Color(0xFF0E9594) to Color(0xFF3EC6C5)),
        "Movie" to (Color(0xFFD64570) to Color(0xFFF2789F)),
        "Schedule" to (Color(0xFF5B6ABF) to Color(0xFF8B98E8)),
        "HomeScreen" to (Color(0xFF2F80ED) to Color(0xFF6FB1FF)),
        "Recent" to (Color(0xFFC98A1B) to Color(0xFFE8B34B)),
        "DeletedApps" to (Color(0xFFD64545) to Color(0xFFF27878)),
        "Wlan" to (Color(0xFF0891B2) to Color(0xFF38BDF8)),
        "NotesFill" to (Color(0xFF64748B) to Color(0xFF94A3B8)),
        "SystemUpdate" to (Color(0xFF3D9970) to Color(0xFF5FC49A)),
        "Log1" to (Color(0xFF8A6D3B) to Color(0xFFC4A35F)),
        "Settings" to (Color(0xFF5B6ABF) to Color(0xFF8B98E8)),
    )

    /** GitHub 品牌行（drawable 无 Symbol 名）：品牌近黑/深色近白。 */
    val github: Pair<Color, Color> = Color(0xFF24292F) to Color(0xFFE6EDF3)

    private val rotation: List<Pair<Color, Color>> = listOf(
        Color(0xFF0066FF) to Color(0xFF4D94FF),
        Color(0xFF7C5CD6) to Color(0xFFA68BEB),
        Color(0xFFE07B2A) to Color(0xFFF09A4D),
        Color(0xFF2E9E6B) to Color(0xFF4CC38A),
        Color(0xFFD64570) to Color(0xFFF2789F),
        Color(0xFF0891B2) to Color(0xFF38BDF8),
    )

    fun colorFor(iconName: String, dark: Boolean): Color {
        val pair = byIcon[iconName]
            ?: rotation[iconName.hashCode().mod(rotation.size)]
        return if (dark) pair.second else pair.first
    }

    fun githubColor(dark: Boolean): Color =
        if (dark) github.second else github.first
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
 * 分组卡形态：一组一张 Card 包多行，组内非首行顶 inset
 * divider（dividerLine token）、无拼卡接缝。调用点仍按行
 * 传 position：SettingsGroup 渲染单张 Card 并提供
 * [LocalSettingsGroupState]，组内 SettingsCard 只作行段；
 * 组外独立 SettingsCard（如 FollowVodCard）自带一张 Card，
 * FIRST/MIDDLE/LAST 分段拼卡同样无行间分隔线。
 */
private val LocalSettingsGroupState = staticCompositionLocalOf<Boolean> { false }

// Expressive segmented list：外角大圆角、段间小圆角 4 +
// 2dp 间隙连接形（非 middle 直角无间隙拼卡）。
// 设置组卡圆角 20（与磁贴 A72 同步），不动全局 CardDefaults。
private val SettingsGroupCornerRadius = 20.dp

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

/** 卡面色（设置27条③）：surfaceContainer；纯黑档该 token
 * 与画布同为 #000000，抬一档 surfaceContainerHigh
 * （#0B0B0B）使卡面可辨，divider outlineVariant
 * （#1A1A1A）在其上仍可见。显式 color 调用点不经此。 */
@Composable
internal fun settingsCardColor(): Color {
    val scheme = Md3Theme.colorScheme
    return if (scheme.surfaceContainer == Color.Black) {
        scheme.surfaceContainerHigh
    } else {
        scheme.surfaceContainer
    }
}

@Composable
fun SettingsCard(
    position: SettingsCardPosition,
    modifier: Modifier = Modifier,
    color: Color? = null,
    shape: Shape? = null,
    // 组内行间 inset divider 起点（设置精致化⑬）：默认行内距
    // 16，带图标行传标题左缘（16+40+16=72）。
    dividerInset: Dp = 16.dp,
    // 玻璃抽屉内单卡走 Card tonal 档；页面档 false。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val inGroup = LocalSettingsGroupState.current
    if (!inGroup) {
        // 组外：SINGLE 自带官方 Card；FIRST/MIDDLE/LAST 是懒列表
        // 分组段（官方 example groupedCardItems 形态）：首段只圆上
        // 两角、末段只圆下两角、中间直角、无行间隙无分隔线。position 不再被吞（订阅源逐行独立卡根因）。
        // glass 段位（懒列表分组拼卡在玻璃抽屉内）：面色/
        // 圆角走 CardDefaults，与单卡同档。
        val container = color ?: if (glass) {
            Md3Theme.colorScheme.surfaceContainer
        } else {
            settingsCardColor()
        }
        if (shape == null && position != SettingsCardPosition.SINGLE) {
            val r = SettingsGroupCornerRadius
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
            val segmentShape = RoundedCornerShape(
                topStart = if (position == SettingsCardPosition.FIRST) r else 4.dp,
                topEnd = if (position == SettingsCardPosition.FIRST) r else 4.dp,
                bottomEnd = if (position == SettingsCardPosition.LAST) r else 4.dp,
                bottomStart = if (position == SettingsCardPosition.LAST) r else 4.dp,
            )
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(
                        bottom = if (position == SettingsCardPosition.LAST) {
                            0.dp
                        } else {
                            2.dp
                        },
                    )
                    .background(container, segmentShape)
                    .clip(segmentShape),
            ) {
                content()
            }
        } else if (shape == null && glass) {
            Card(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = SettingsGroupCornerRadius,
                insideMargin = CardDefaults.TonalInsideMargin,
                colors = CardDefaults.tonalColors(),
                content = content,
            )
        } else if (shape == null) {
            Card(
                modifier = modifier.fillMaxWidth(),
                cornerRadius = SettingsGroupCornerRadius,
                colors = CardDefaults.defaultColors(color = container),
                content = content,
            )
        } else {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = shape,
                color = container,
                contentColor = Md3Theme.colorScheme.onSurface,
            ) {
                Column(content = content)
            }
        }
        return
    }
    // 组内行段：单张组 Card 已提供卡面/圆角；非首行顶 inset
    // divider 1dp（设置精致化⑬，自标题左缘起），色走
    // dividerLine token（= outlineVariant：浅 #EEEEEE/
    // 深 #2C2C2E/纯黑 #1A1A1A，设置27条③，硬编码退役）；
    // 显式 color 的行段自绘底色并按段位裁角。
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
        if (position == SettingsCardPosition.MIDDLE ||
            position == SettingsCardPosition.LAST
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dividerInset, end = 16.dp)
                    .height(1.dp)
                    .background(Md3Theme.colorScheme.dividerLine),
            )
        }
        content()
    }
}

@Composable
fun SettingsGroup(
    title: String?,
    modifier: Modifier = Modifier,
    // MD3 compact 边距 16dp：分组自带卡外边距 16、页面不再包水平
    // padding，SmallTitle (16,8) 与卡左缘对齐。抽屉内宿主
    // insideMargin 已给边距时传 0 避免叠加。
    cardHorizontalPadding: androidx.compose.ui.unit.Dp = 16.dp,
    titleInsideMargin: PaddingValues? = null,
    // 玻璃抽屉内分组走 Card tonal 档；页面档普通 Card。
    glass: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    
    Column(modifier = modifier.fillMaxWidth()) {
        title?.let {
            // 标题对列（设置27条④）：标题左缘随卡外边距
            // cardHorizontalPadding 与卡左缘对齐（抽屉内 0 边距
            // 时不再独偏 16）；标题顶 8+宿主组距 8=组间 16
            // （设置页口径）、题卡距 8。标题灰收敛摘要档
            // onSurfaceVariantSummary（㉖）。
            SmallTitle(
                text = it,
                textColor = Md3Theme.colorScheme.onSurfaceVariantSummary,
                insideMargin = titleInsideMargin
                    ?: PaddingValues(
                        start = cardHorizontalPadding,
                        top = 8.dp,
                        bottom = 8.dp,
                    ),
            )
        }
        if (glass) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = cardHorizontalPadding),
                cornerRadius = SettingsGroupCornerRadius,
                insideMargin = CardDefaults.TonalInsideMargin,
                colors = CardDefaults.tonalColors(),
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
                cornerRadius = SettingsGroupCornerRadius,
                colors = CardDefaults.defaultColors(
                    color = settingsCardColor(),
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
    val dark = Md3Theme.colorScheme.surface.luminance() < 0.5f
    // 对比压暗（㉓）：调色板色浅色档向黑压 18%（橙/琥珀等
    // 浅色字形在 16% 同色底上对比不足）；显式 tint 不动。
    val iconColor = tint ?: SettingsIconPalette.colorFor(icon.name, dark).let {
        if (dark) it else lerp(it, Color.Black, 0.18f)
    }
    SettingsIconBadgeBox(
        // 徽章图标全站实心（字重轴已失效，Max 仅保留签名），
        // 不再各字形默认字重混排（线性/实心观感不一）。
        rememberSymbolPainter(icon, weight = SymbolWeights.Max),
        contentDescription,
        // 禁用置灰（㉓）：字形/容器同 disabled 档，不留彩色。
        if (enabled) {
            containerColor ?: iconColor.copy(alpha = 0.16f)
        } else {
            Md3Theme.colorScheme.onSurface.copy(alpha = 0.08f)
        },
        if (enabled) iconColor else Md3Theme.colorScheme.disabledOnSecondaryVariant,
        badgeSize,
        glyphSize,
    )
}

/** 品牌图标（无对应 Symbol，如 GitHub）保留原 drawable 的重载；
 * 字形满幅内缩 19dp（设置精致化④）。 */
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
    val dark = Md3Theme.colorScheme.surface.luminance() < 0.5f
    val iconColor = tint ?: SettingsIconPalette.githubColor(dark)
    SettingsIconBadgeBox(
        painterResource(icon),
        contentDescription,
        if (enabled) {
            containerColor ?: iconColor.copy(alpha = 0.16f)
        } else {
            Md3Theme.colorScheme.onSurface.copy(alpha = 0.08f)
        },
        if (enabled) iconColor else Md3Theme.colorScheme.disabledOnSecondaryVariant,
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

/** 设置开关配色（设置27条㉖）：关态轨道由
 * surfaceContainerHighest 向 outline 压 40% 加深
 * （浅 #E8E8E8→约 #D4D4D4、深 #3A3A3C→约 #474749），
 * 在卡面（浅 #F5F5F5/深 #1C1C1E）上可辨；开态/禁用
 * 仍 SwitchDefaults 默认档。SwitchPreference 与回退
 * SettingsSwitch 共用，两路径同色。 */
@Composable
private fun settingsSwitchColors(): SwitchColors = SwitchDefaults.switchColors(
    uncheckedTrackColor = lerp(
        Md3Theme.colorScheme.surfaceContainerHighest,
        Md3Theme.colorScheme.outline,
        0.4f,
    ),
)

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
    shape: Shape = RoundedCornerShape(16.dp),
    uriKeyboard: Boolean = false,
    onFocusLost: (() -> Unit)? = null,
) {
    var revealed by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    ClearFocusOnImeDismiss(focusManager, focused)
    val scheme = Md3Theme.colorScheme
    val container = containerColor ?: scheme.surfaceContainer
    val supporting = errorText ?: placeholder
    val revealedText = stringResource(Res.string.common_on)
    val hiddenText = stringResource(Res.string.common_off)
    M3TextField(
        state = rememberHoistedTextFieldState(value, onValueChange),
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                if (focused && !focusState.isFocused) onFocusLost?.invoke()
                focused = focusState.isFocused
            },
        enabled = enabled,
        isError = errorText != null,
        label = { Text(text = label) },
        supportingText = supporting?.let { text ->
            { Text(text = text, style = Md3Theme.textStyles.bodySmall) }
        },
        shape = shape,
        lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = when {
                masked && !revealed -> androidx.compose.ui.text.input.KeyboardType.Password
                uriKeyboard -> androidx.compose.ui.text.input.KeyboardType.Uri
                else -> androidx.compose.ui.text.input.KeyboardType.Text
            },
            autoCorrectEnabled = false,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
        ),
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
                            contentDescription = stringResource(
                                if (revealed) Res.string.common_hide else Res.string.common_show,
                            ),
                            enabled = enabled,
                            stateDescription = if (revealed) revealedText else hiddenText,
                            onClick = { revealed = !revealed },
                        )
                    }
                }
            }
        } else {
            null
        },
        colors = M3TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            disabledContainerColor = scheme.surfaceContainerHigh,
            errorContainerColor = container,
            focusedIndicatorColor = scheme.primary,
            unfocusedIndicatorColor = scheme.outline,
            disabledIndicatorColor = scheme.outline.copy(alpha = 0.38f),
            errorIndicatorColor = scheme.error,
            focusedLabelColor = scheme.primary,
            unfocusedLabelColor = scheme.onSurfaceVariantSummary,
            disabledLabelColor = scheme.disabledOnSecondaryVariant,
            errorLabelColor = scheme.error,
            cursorColor = scheme.primary,
            errorCursorColor = scheme.error,
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            disabledTextColor = scheme.onSurface.copy(alpha = 0.38f),
            errorTextColor = scheme.onSurface,
            focusedSupportingTextColor = scheme.onSurfaceVariantSummary,
            unfocusedSupportingTextColor = scheme.onSurfaceVariantSummary,
            disabledSupportingTextColor = scheme.disabledOnSecondaryVariant,
            errorSupportingTextColor = scheme.error,
        ),
    )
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
