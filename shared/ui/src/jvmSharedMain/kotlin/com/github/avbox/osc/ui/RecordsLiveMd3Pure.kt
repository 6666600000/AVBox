package com.github.avbox.osc.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.md3.toImageVector
import kotlinx.coroutines.launch

/**
 * 直播/EPG/记录/收藏/追更纯规范官方组件隔离文件
 * （批 4，屏 09/10/11/12/13/24）：SegmentedListItem
 * 分组列表、ButtonGroup+ToggleButton 连接组、
 * FloatingActionButtonMenu+ToggleFloatingActionButton、
 * MaterialShapes 异形续播钮的实验 API 只在本文件 OptIn。
 * 签名按 material3 1.5.0 缓存 AAR 核对
 * （SegmentedListItem(onClick, shapes, modifier, enabled,
 * leadingContent, trailingContent, overlineContent,
 * supportingContent, verticalAlignment, onLongClick,
 * interactionSourceLabel, colors, elevation,
 * contentPadding, interactionSource, content)、
 * ListItemDefaults.segmentedShapes(index, count)/
 * segmentedColors(containerColor, contentColor, …)、
 * FloatingActionButtonMenu(expanded, button, modifier,
 * horizontalAlignment, content)、
 * FloatingActionButtonMenuItem(onClick, text, icon,
 * modifier, containerColor, contentColor)、
 * ToggleFloatingActionButton(checked, onCheckedChange,
 * modifier, containerColor, contentAlignment,
 * containerSize, containerCornerRadius, content)，
 * content scope 暴露 checkedProgress）。
 * 颜色只读 MaterialTheme 角色，形态走官方默认 token。
 */

/** 分组列表行（设计稿 glist：2dp 间隔、组外角大内角小）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedGroupRow(
    index: Int,
    count: Int,
    headline: String,
    modifier: Modifier = Modifier,
    supporting: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    dimmed: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        modifier = modifier,
        enabled = enabled,
        leadingContent = leading,
        trailingContent = trailing,
        supportingContent = supporting,
        onLongClick = onLongClick,
        colors = when {
            selected -> ListItemDefaults.segmentedColors(
                containerColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                leadingContentColor = scheme.onPrimaryContainer,
                trailingContentColor = scheme.onPrimaryContainer,
                supportingContentColor = scheme.onPrimaryContainer,
            )
            dimmed -> ListItemDefaults.segmentedColors(
                contentColor = scheme.onSurface.copy(alpha = 0.45f),
                leadingContentColor = scheme.onSurfaceVariant.copy(alpha = 0.45f),
                trailingContentColor = scheme.onSurfaceVariant.copy(alpha = 0.45f),
                supportingContentColor = scheme.onSurfaceVariant.copy(alpha = 0.45f),
            )
            else -> ListItemDefaults.segmentedColors()
        },
    ) {
        Text(
            text = headline,
            style = if (selected) {
                MaterialTheme.typography.bodyLargeEmphasized
            } else {
                MaterialTheme.typography.bodyLarge
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 图标容器 42dp（设计稿 ric）：三色 container 轮换。 */
@Composable
fun GroupRowIconContainer(index: Int, symbol: VariableSymbol, contentDescription: String?) {
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (index % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = rememberSymbolPainter(symbol),
            contentDescription = contentDescription,
            tint = content,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Immutable
data class ConnectedSegmentOption(
    val label: String,
    val icon: VariableSymbol? = null,
)

/**
 * 连接按钮组（设计稿 bgroup）：官方 ButtonGroup +
 * ToggleButton，首/中/尾 connected shapes，选中胶囊
 * 变宽与溢出菜单由官方组件承担。
 *
 * scrollable=true（首页分类/直播分组，段数随站点变）：
 * 设计稿 5 段等宽成立，实机 8 段等宽每段约 44dp，
 * 分类名全截成「…」（2026-12-26 实机）。改横向滚动
 * + 段宽按内容（最小 64dp、选中最小 88dp 变宽实心），
 * 名字完整不截断；官方 ButtonGroup 非懒加载且等宽，
 * 滚动形态用 ToggleButton 自组（同选集连接组口径）。
 * 记录/设置段数固定少，保持等宽填满。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedSegmentGroup(
    options: List<ConnectedSegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
) {
    if (options.isEmpty()) return
    if (scrollable) {
        ScrollableConnectedSegmentGroup(options, selectedIndex, onSelect, modifier)
        return
    }
    ButtonGroup(
        overflowIndicator = { menuState ->
            ButtonGroupDefaults.OverflowIndicator(menuState)
        },
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            ButtonGroupDefaults.ConnectedSpaceBetween,
        ),
    ) {
        options.forEachIndexed { index, option ->
            customItem(
                buttonGroupContent = {
                    ToggleButton(
                        checked = selectedIndex == index,
                        onCheckedChange = { checked ->
                            if (checked) onSelect(index)
                        },
                        modifier = Modifier.weight(1f),
                        shapes = connectedShapes(index, options.size),
                        icon = option.icon?.let { symbol ->
                            {
                                Icon(
                                    imageVector = symbol.toImageVector(),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                    ) {
                        Text(option.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                menuContent = { state ->
                    DropdownMenuItem(
                        text = { Text(option.label, maxLines = 1) },
                        onClick = {
                            onSelect(index)
                            state.dismiss()
                        },
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun connectedShapes(index: Int, count: Int) = when {
    count == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScrollableConnectedSegmentGroup(
    options: List<ConnectedSegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val itemOffsets = remember(options.size) { IntArray(options.size) }
    // 选中段滚进可视区（点选后变宽、外部切换同理）。
    // 首帧直接到位不动画：pager 隔页重建时重放横滚动画
    // 会让分类组切回页面时自己滑动。
    var firstScroll by remember { mutableStateOf(true) }
    LaunchedEffect(selectedIndex, options.size) {
        val target = itemOffsets.getOrNull(selectedIndex) ?: return@LaunchedEffect
        if (target > 0) {
            val dest = (target - 16).coerceAtLeast(0)
            if (firstScroll) {
                scrollState.scrollTo(dest)
            } else {
                scope.launch { scrollState.animateScrollTo(dest) }
            }
        }
        firstScroll = false
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(
            ButtonGroupDefaults.ConnectedSpaceBetween,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, option ->
            val selected = selectedIndex == index
            ToggleButton(
                checked = selected,
                onCheckedChange = { checked ->
                    if (checked) onSelect(index)
                },
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        itemOffsets[index] = coordinates.positionInParent().x.toInt()
                    }
                    .animateContentSize(animationSpec = motionSpatialSpec())
                    .widthIn(min = if (selected) 88.dp else 64.dp),
                shapes = connectedShapes(index, options.size),
                icon = option.icon?.let { symbol ->
                    {
                        Icon(
                            imageVector = symbol.toImageVector(),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            ) {
                Text(option.label, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Immutable
data class FabMenuEntry(
    val label: String,
    val icon: VariableSymbol,
    val onClick: () -> Unit,
)

/**
 * 官方 FAB 菜单（屏 24）：展开时 Toggle FAB 变圆、
 * add 图标随 checkedProgress 旋转 45° 成关闭，菜单项
 * 大而高对比（官方默认 primaryContainer 面）。尺寸/
 * 圆角/动效全走官方默认 token，不手抄弹簧数值。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecordsFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    entries: List<FabMenuEntry>,
    addContentDescription: String,
    modifier: Modifier = Modifier,
) {
    FloatingActionButtonMenu(
        expanded = expanded,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = expanded,
                onCheckedChange = onExpandedChange,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Add),
                    contentDescription = addContentDescription,
                    modifier = Modifier.rotate(checkedProgress * 45f),
                )
            }
        },
    ) {
        entries.forEach { entry ->
            FloatingActionButtonMenuItem(
                onClick = {
                    onExpandedChange(false)
                    entry.onClick()
                },
                text = { Text(entry.label, maxLines = 1) },
                icon = {
                    Icon(
                        painter = rememberSymbolPainter(entry.icon),
                        contentDescription = null,
                    )
                },
            )
        }
    }
}

/** 异形续播钮 42dp（设计稿记录行尾 cookie 形）。 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CookiePlayButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(MaterialShapes.Cookie9Sided.toShape())
            .background(scheme.primaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
            contentDescription = contentDescription,
            tint = scheme.onPrimaryContainer,
            modifier = Modifier.size(21.dp),
        )
    }
}

/** 行尾 chevron（设计稿 glist chev）。 */
@Composable
fun GroupRowChevron(tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Icon(
        painter = rememberSymbolPainter(Md3Icons.Symbol.ChevronForward),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(21.dp),
    )
}

/** 行尾 play_circle（设计稿正在播频道/当前节目）。 */
@Composable
fun GroupRowPlayCircle(tint: Color = MaterialTheme.colorScheme.primary) {
    Icon(
        painter = rememberSymbolPainter(Md3Icons.Symbol.PlayCircle),
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(24.dp),
    )
}

/** 三色轮换取色（与 GroupRowIconContainer 同口径）。 */
@Composable
fun groupRowContainerColors(index: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (index % 3) {
        0 -> scheme.primaryContainer to scheme.onPrimaryContainer
        1 -> scheme.secondaryContainer to scheme.onSecondaryContainer
        else -> scheme.tertiaryContainer to scheme.onTertiaryContainer
    }
}

/** 标题行右置小字（记录页分段计数等场景的横排容器）。 */
@Composable
fun GroupRowTrailingRow(content: @Composable () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) { content() }
}
