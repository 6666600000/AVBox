package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wide navigation rail 默认（全规范批 3，MD3 Expressive
 * wide rail：收起 80、展开 240、贴边 surfaceContainer、
 * 指示器 secondaryContainer、图标 24、收起标签
 * labelMedium 12、展开标签 labelLarge 14、行高 56）。
 * 双实现（旧 Md3NavigationRail 浮动胶囊/面板 +
 * NavigationRail 侧栏）合并为本文件唯一核心，
 * Md3NavigationRail 只剩状态与 overlay 委托。
 */
object NavigationRailDefaults {
    val MinWidth: Dp = 80.dp
    val ExpandedWidth: Dp = 240.dp
    val VerticalPadding: Dp = 12.dp
    val HeaderSpacing: Dp = 12.dp
    val IconSize: Dp = 24.dp
    val IconTextSpacing: Dp = 4.dp
    val ItemHeight: Dp = 56.dp
    val IndicatorWidth: Dp = 64.dp
    val IndicatorHeight: Dp = 32.dp

    @Composable
    @ReadOnlyComposable
    fun color(): Color = MaterialTheme.colorScheme.surfaceContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorColor(): Color = MaterialTheme.colorScheme.secondaryContainer
}

enum class NavigationRailValue {
    Collapsed,
    Expanded,
}

/** 侧栏状态。 */
@Stable
class NavigationRailState(
    initialValue: NavigationRailValue = NavigationRailValue.Collapsed,
) {
    var currentValue by mutableStateOf(initialValue)
        internal set

    val isExpanded: Boolean
        get() = currentValue == NavigationRailValue.Expanded

    fun expand() {
        currentValue = NavigationRailValue.Expanded
    }

    fun collapse() {
        currentValue = NavigationRailValue.Collapsed
    }

    fun toggle() {
        currentValue = if (isExpanded) {
            NavigationRailValue.Collapsed
        } else {
            NavigationRailValue.Expanded
        }
    }

    companion object {
        val Saver: Saver<NavigationRailState, NavigationRailValue> = Saver(
            save = { it.currentValue },
            restore = { NavigationRailState(it) },
        )
    }
}

@Composable
fun rememberNavigationRailState(
    initialValue: NavigationRailValue = NavigationRailValue.Collapsed,
): NavigationRailState = rememberSaveable(
    saver = NavigationRailState.Saver,
) {
    NavigationRailState(initialValue)
}

/**
 * Wide rail 核心（内容槽版）：宽度在收起/展开间以
 * Expressive spatial 动画，header 槽、内容纵滚、
 * systemBars insets。搜索左栏等自定义行走此形态。
 */
@Composable
fun NavigationRail(
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
    header: @Composable (() -> Unit)? = null,
    color: Color = NavigationRailDefaults.color(),
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val width by animateDpAsState(
        targetValue = if (expanded) expandedWidth else minWidth,
        animationSpec = Md3Motion.defaultSpatial(),
        label = "wideRailWidth",
    )
    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(color)
            .then(
                if (defaultWindowInsetsPadding) {
                    Modifier.windowInsetsPadding(WindowInsets.systemBars)
                } else {
                    Modifier
                },
            )
            .padding(vertical = NavigationRailDefaults.VerticalPadding)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (header != null) {
            header()
            Spacer(modifier = Modifier.height(NavigationRailDefaults.HeaderSpacing))
        }
        content()
    }
}

/** Wide rail 核心（state 版）：toggle 图标钮 48 在 header 上方。 */
@Composable
fun NavigationRail(
    state: NavigationRailState,
    modifier: Modifier = Modifier,
    header: @Composable (() -> Unit)? = null,
    color: Color = NavigationRailDefaults.color(),
    showDivider: Boolean = false,
    defaultWindowInsetsPadding: Boolean = true,
    minWidth: Dp = NavigationRailDefaults.MinWidth,
    expandedWidth: Dp = NavigationRailDefaults.ExpandedWidth,
    content: @Composable ColumnScope.() -> Unit,
) {
    NavigationRail(
        modifier = modifier,
        expanded = state.isExpanded,
        header = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RailToggleButton(
                    expanded = state.isExpanded,
                    contentDescription = if (state.isExpanded) {
                        "Collapse navigation"
                    } else {
                        "Expand navigation"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = { state.toggle() },
                )
                if (header != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    header()
                }
            }
        },
        color = color,
        showDivider = showDivider,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        minWidth = minWidth,
        expandedWidth = expandedWidth,
        content = content,
    )
}

/**
 * Wide rail 条目行（唯一实现）：收起为图标+标签纵排
 * （指示器 64x32 压图标行），展开为 56 高 pill 行
 * （图标+labelLarge）；选中容器 secondaryContainer、
 * 选中色 onSecondaryContainer、Role.Tab 语义。
 * [expanded] 由宿主进度/状态决定形态。
 */
@Composable
internal fun WideRailItem(
    item: NavigationItem,
    selected: Boolean,
    expanded: Boolean,
    selectedColor: Color,
    unselectedColor: Color,
    indicatorColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemColor = if (selected) selectedColor else unselectedColor
    if (expanded) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(NavigationRailDefaults.ItemHeight)
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (selected) indicatorColor else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick,
                )
                .semantics {
                    role = Role.Tab
                    this.selected = selected
                    contentDescription = item.contentDescription ?: item.label.orEmpty()
                }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RailItemIcon(item, itemColor, selected)
            if (item.label != null) {
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = itemColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    } else {
        // 点击区满 64 高（含标签），ripple 只裁在
        // 64x32 指示器内，不露指示器外灰层（与底栏
        // pill 同口径，用户 2026-12-25）。
        val interaction = remember { MutableInteractionSource() }
        Column(
            modifier = modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                )
                .semantics {
                    role = Role.Tab
                    this.selected = selected
                    contentDescription = item.contentDescription ?: item.label.orEmpty()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(NavigationRailDefaults.IndicatorWidth)
                    .height(NavigationRailDefaults.IndicatorHeight)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) indicatorColor else Color.Transparent)
                    .indication(interaction, ripple()),
                contentAlignment = Alignment.Center,
            ) {
                RailItemIcon(item, itemColor, selected)
            }
            if (item.label != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = itemColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RailItemIcon(item: NavigationItem, tint: Color, selected: Boolean = true) {
    // 选中实心 / 未选中描边配对（批 6 D-图标族定案）。
    val vector = if (selected) item.icon else item.unselectedIcon ?: item.icon
    if (item.badge != null) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ) {
                    Text(text = item.badge)
                }
            },
        ) {
            Icon(
                imageVector = vector,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(NavigationRailDefaults.IconSize),
            )
        }
    } else {
        Icon(
            imageVector = vector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(NavigationRailDefaults.IconSize),
        )
    }
}

/** Rail 展开/收起 toggle：48 触控、图标形态（非文字）。 */
@Composable
internal fun RailToggleButton(
    expanded: Boolean,
    contentDescription: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            )
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val strokeWidth = size.minDimension * 0.09f
            // 菜单图标（展开）/ 关闭图标（收起）：MD3 rail
            // header toggle 形态。
            if (expanded) {
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.28f, size.height * 0.28f),
                    end = Offset(size.width * 0.72f, size.height * 0.72f),
                    strokeWidth = strokeWidth,
                )
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.72f, size.height * 0.28f),
                    end = Offset(size.width * 0.28f, size.height * 0.72f),
                    strokeWidth = strokeWidth,
                )
            } else {
                listOf(0.32f, 0.5f, 0.68f).forEach { fraction ->
                    drawLine(
                        color = color,
                        start = Offset(size.width * 0.24f, size.height * fraction),
                        end = Offset(size.width * 0.76f, size.height * fraction),
                        strokeWidth = strokeWidth,
                    )
                }
            }
        }
    }
}
