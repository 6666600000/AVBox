package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 侧导航默认（数值对位 rc06 GlassNavigationRailDefaults，容器 tonal 实色）。 */
object GlassNavigationRailDefaults {
    val ExpandedWidth: Dp = 250.dp
    val Margin: Dp = 12.dp
    val CollapsedHeight: Dp = 44.dp
    val CollapsedTop: Dp = 4.dp
    val ItemHeight: Dp = 48.dp
    val IconSize: Dp = 24.dp
    const val ExpandContentDescription: String = "Expand navigation"
    const val CollapseContentDescription: String = "Collapse navigation"

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = GlassEdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = GlassEdgeStrokes.MiddleLight,
        dark = GlassEdgeStrokes.MiddleDark,
    )

    @Composable
    fun material(): GlassMaterial =
        tonalMaterial(MaterialTheme.colorScheme.secondaryContainer)

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.secondaryContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorColor(): Color = MaterialTheme.colorScheme.primaryContainer
}

/**
 * 侧导航状态：[expanded] 可写驱动 morph，[progress] 为
 * 0（收起胶囊）..1（展开面板）动画进度，
 * [collapsedStart]/[collapsedWidth] 为收起胶囊在窗口的
 * 左边/宽度（宿主标题让位协调读数，布局回调回填）。
 */
@Stable
class GlassNavigationRailState(initialExpanded: Boolean = false) {
    var expanded by mutableStateOf(initialExpanded)

    private val progressAnimatable = Animatable(if (initialExpanded) 1f else 0f)

    val progress: Float
        get() = progressAnimatable.value

    var collapsedStart by mutableStateOf(0.dp)
        internal set

    var collapsedWidth by mutableStateOf(0.dp)
        internal set

    internal suspend fun animateToExpanded(target: Boolean) {
        progressAnimatable.animateTo(
            targetValue = if (target) 1f else 0f,
            animationSpec = GlassMotion.barExpand(),
        )
    }

    companion object {
        val Saver: Saver<GlassNavigationRailState, Boolean> = Saver(
            save = { it.expanded },
            restore = { GlassNavigationRailState(it) },
        )
    }
}

@Composable
fun rememberGlassNavigationRailState(
    initialExpanded: Boolean = false,
): GlassNavigationRailState = rememberSaveable(
    saver = GlassNavigationRailState.Saver,
) {
    GlassNavigationRailState(initialExpanded)
}

/**
 * 浮动侧导航垫片：签名对位 rc06 `GlassNavigationRail`。
 * overlay 填满宿主、仅面板/胶囊消费触摸（下层页面照常
 * 可点）；展开为左侧 tonal 面板（图标+label 行、选中
 * pill、secondaryItems 底部、纵滚），收起为顶部居中
 * 胶囊（仅 label 行 + 选中 pill + toggle），morph 由
 * [state] progress 驱动。搜索等独立钮由宿主锚定，不在此。
 */
@Composable
fun GlassNavigationRail(
    items: List<GlassNavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    state: GlassNavigationRailState = rememberGlassNavigationRailState(),
    secondaryItems: List<GlassNavigationItem> = emptyList(),
    showToggle: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    collapsedTop: Dp = GlassNavigationRailDefaults.CollapsedTop,
    expandedWidth: Dp = GlassNavigationRailDefaults.ExpandedWidth,
    style: GlassStyle = GlassDefaults.style(isDarkTheme()),
    alpha: Float = 1f,
    material: GlassMaterial? = GlassNavigationRailDefaults.material(),
    stroke: EdgeStroke? = GlassNavigationRailDefaults.stroke(),
    shadow: GlassShadow? = GlassShadows.Regular,
    selectedColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    unselectedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    indicatorColor: Color = GlassNavigationRailDefaults.indicatorColor(),
    indicatorPressedColor: Color =
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
    labelStyle: TextStyle = MaterialTheme.typography.labelLarge,
    expandContentDescription: String =
        GlassNavigationRailDefaults.ExpandContentDescription,
    collapseContentDescription: String =
        GlassNavigationRailDefaults.CollapseContentDescription,
    scrollState: ScrollState = rememberScrollState(),
) {
    LaunchedEffect(state.expanded) {
        state.animateToExpanded(state.expanded)
    }
    val density = LocalDensity.current
    val statusBarTop = if (defaultWindowInsetsPadding) {
        with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    } else {
        0.dp
    }
    val navBottom = if (defaultWindowInsetsPadding) {
        with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    } else {
        0.dp
    }
    val containerColor = material?.containerColor
        ?.takeIf { it != Color.Unspecified }
        ?: MaterialTheme.colorScheme.secondaryContainer
    val progress = state.progress.coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize()) {
        if (progress > 0.01f) {
            // 展开面板（左侧）。
            val panelWidth by animateDpAsState(
                targetValue = expandedWidth,
                animationSpec = GlassMotion.barExpand(),
                label = "glassRailPanelWidth",
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(
                        start = GlassNavigationRailDefaults.Margin,
                        top = statusBarTop + GlassNavigationRailDefaults.Margin,
                        bottom = navBottom + GlassNavigationRailDefaults.Margin,
                    )
                    .width(panelWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        this.alpha = (alpha * progress).coerceIn(0f, 1f)
                        translationX = (1f - progress) * -size.width * 0.3f
                    }
                    .then(
                        if (shadow != null) {
                            Modifier.shadow(
                                elevation = (shadow.radius / 8f).coerceIn(0f, 12f).dp,
                                shape = RoundedCornerShape(28.dp),
                                clip = false,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(containerColor)
                    .then(
                        if (stroke != null) {
                            Modifier.border(
                                stroke.width,
                                stroke.color,
                                RoundedCornerShape(28.dp),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .padding(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items.forEachIndexed { index, item ->
                        RailItemRow(
                            item = item,
                            selected = index == selectedIndex,
                            selectedColor = selectedColor,
                            unselectedColor = unselectedColor,
                            indicatorColor = indicatorColor,
                            labelStyle = labelStyle,
                            onClick = { onSelect(index) },
                        )
                    }
                }
                if (secondaryItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    secondaryItems.forEachIndexed { index, item ->
                        RailItemRow(
                            item = item,
                            selected = false,
                            selectedColor = selectedColor,
                            unselectedColor = unselectedColor,
                            indicatorColor = indicatorColor,
                            labelStyle = labelStyle,
                            onClick = { onSelect(items.size + index) },
                        )
                    }
                }
                if (showToggle) {
                    Spacer(modifier = Modifier.height(8.dp))
                    RailToggleButton(
                        expanded = true,
                        contentDescription = collapseContentDescription,
                        color = unselectedColor,
                        onClick = { state.expanded = false },
                    )
                }
            }
        }
        if (progress < 0.99f) {
            // 收起胶囊（顶部居中）。
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = statusBarTop + collapsedTop)
                    .height(GlassNavigationRailDefaults.CollapsedHeight)
                    .onGloballyPositioned { coordinates ->
                        val bounds = coordinates.boundsInWindow()
                        state.collapsedStart = with(density) { bounds.left.toDp() }
                        state.collapsedWidth = with(density) {
                            (bounds.right - bounds.left).toDp()
                        }
                    }
                    .graphicsLayer {
                        this.alpha = (alpha * (1f - progress)).coerceIn(0f, 1f)
                    }
                    .then(
                        if (shadow != null) {
                            Modifier.shadow(
                                elevation = (shadow.radius / 8f).coerceIn(0f, 12f).dp,
                                shape = RoundedCornerShape(999.dp),
                                clip = false,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(999.dp))
                    .background(containerColor)
                    .then(
                        if (stroke != null) {
                            Modifier.border(
                                stroke.width,
                                stroke.color,
                                RoundedCornerShape(999.dp),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val itemColor = if (selected) selectedColor else unselectedColor
                    Box(
                        modifier = Modifier
                            .height(
                                GlassNavigationRailDefaults.CollapsedHeight - 8.dp,
                            )
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (selected) indicatorColor else Color.Transparent,
                            )
                            .clickable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = ripple(),
                                onClick = { onSelect(index) },
                            )
                            .semantics {
                                role = Role.Tab
                                this.selected = selected
                                contentDescription =
                                    item.contentDescription ?: item.label.orEmpty()
                            }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.label.orEmpty(),
                            style = labelStyle,
                            fontSize = 13.sp,
                            color = itemColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (showToggle) {
                    RailToggleButton(
                        expanded = false,
                        contentDescription = expandContentDescription,
                        color = unselectedColor,
                        onClick = { state.expanded = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun RailItemRow(
    item: GlassNavigationItem,
    selected: Boolean,
    selectedColor: Color,
    unselectedColor: Color,
    indicatorColor: Color,
    labelStyle: TextStyle,
    onClick: () -> Unit,
) {
    val itemColor = if (selected) selectedColor else unselectedColor
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(GlassNavigationRailDefaults.ItemHeight)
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
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = itemColor,
                    modifier = Modifier.size(GlassNavigationRailDefaults.IconSize),
                )
            }
        } else {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = itemColor,
                modifier = Modifier.size(GlassNavigationRailDefaults.IconSize),
            )
        }
        if (item.label != null) {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = item.label,
                style = labelStyle,
                color = itemColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RailToggleButton(
    expanded: Boolean,
    contentDescription: String,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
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
        Canvas(modifier = Modifier.size(18.dp)) {
            val strokeWidth = size.minDimension * 0.11f
            val path = Path().apply {
                if (expanded) {
                    moveTo(size.width * 0.62f, size.height * 0.28f)
                    lineTo(size.width * 0.38f, size.height * 0.5f)
                    lineTo(size.width * 0.62f, size.height * 0.72f)
                } else {
                    moveTo(size.width * 0.38f, size.height * 0.28f)
                    lineTo(size.width * 0.62f, size.height * 0.5f)
                    lineTo(size.width * 0.38f, size.height * 0.72f)
                }
            }
            drawPath(path, color, style = Stroke(width = strokeWidth))
            drawLine(
                color = color,
                start = Offset(
                    if (expanded) size.width * 0.78f else size.width * 0.22f,
                    size.height * 0.24f,
                ),
                end = Offset(
                    if (expanded) size.width * 0.78f else size.width * 0.22f,
                    size.height * 0.76f,
                ),
                strokeWidth = strokeWidth,
            )
        }
    }
}
