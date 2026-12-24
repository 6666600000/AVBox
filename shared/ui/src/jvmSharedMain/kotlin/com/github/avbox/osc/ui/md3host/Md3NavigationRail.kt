package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wide rail 默认（全规范批 3）：收起 80、展开 240、
 * 贴边无浮动边距、行高 56、图标 24。数值与
 * [NavigationRailDefaults] 同源（双实现已合并）。
 */
object Md3NavigationRailDefaults {
    val ExpandedWidth: Dp = NavigationRailDefaults.ExpandedWidth
    val CollapsedWidth: Dp = NavigationRailDefaults.MinWidth
    val Margin: Dp = 0.dp
    val CollapsedHeight: Dp = 64.dp
    val CollapsedTop: Dp = 0.dp
    val ItemHeight: Dp = NavigationRailDefaults.ItemHeight
    val IconSize: Dp = NavigationRailDefaults.IconSize
    const val ExpandContentDescription: String = "Expand navigation"
    const val CollapseContentDescription: String = "Collapse navigation"

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.surfaceContainer

    @Composable
    @ReadOnlyComposable
    fun indicatorColor(): Color = MaterialTheme.colorScheme.secondaryContainer
}

/**
 * Wide rail 状态：[expanded] 驱动收起 80 / 展开 240
 * morph，[progress] 为 0..1 动画进度；
 * [collapsedStart]/[collapsedWidth] 为当前 rail 占宽
 * （宿主内容预留读数，布局回调回填）。
 */
@Stable
class Md3NavigationRailState(initialExpanded: Boolean = false) {
    var expanded by mutableStateOf(initialExpanded)

    private val progressAnimatable = Animatable(if (initialExpanded) 1f else 0f)

    val progress: Float
        get() = progressAnimatable.value

    var collapsedStart by mutableStateOf(0.dp)
        internal set

    var collapsedWidth by mutableStateOf(
        if (initialExpanded) {
            Md3NavigationRailDefaults.ExpandedWidth
        } else {
            Md3NavigationRailDefaults.CollapsedWidth
        },
    )
        internal set

    internal suspend fun animateToExpanded(target: Boolean) {
        progressAnimatable.animateTo(
            targetValue = if (target) 1f else 0f,
            animationSpec = Md3Motion.defaultSpatial(),
        )
    }

    companion object {
        val Saver: Saver<Md3NavigationRailState, Boolean> = Saver(
            save = { it.expanded },
            restore = { Md3NavigationRailState(it) },
        )
    }
}

@Composable
fun rememberMd3NavigationRailState(
    initialExpanded: Boolean = false,
): Md3NavigationRailState = rememberSaveable(
    saver = Md3NavigationRailState.Saver,
) {
    Md3NavigationRailState(initialExpanded)
}

/**
 * Wide navigation rail（全规范批 3 合并实现）：贴边
 * surfaceContainer rail，收起 80（图标+labelMedium）
 * / 展开 240（56 pill 行），宽度随 [state] progress
 * morph，toggle 图标钮 48 在顶部，secondaryItems 在
 * 底部且可选中（下标接续 items）。overlay 填满宿主、
 * 仅 rail 本体消费触摸。搜索等独立钮由宿主锚定。
 * [collapsedTop]/[labelStyle]/[stroke]/[shadow] 为存量
 * 签名兼容参数，形态走规范 token 不再消费。
 */
@Composable
fun Md3NavigationRail(
    items: List<NavigationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    state: Md3NavigationRailState = rememberMd3NavigationRailState(),
    secondaryItems: List<NavigationItem> = emptyList(),
    showToggle: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    collapsedTop: Dp = Md3NavigationRailDefaults.CollapsedTop,
    expandedWidth: Dp = Md3NavigationRailDefaults.ExpandedWidth,
    style: TonalStyle = TonalDefaults.style(isDarkTheme()),
    alpha: Float = 1f,
    material: TonalMaterial? = Md3NavigationRailDefaults.material(),
    stroke: EdgeStroke? = Md3NavigationRailDefaults.stroke(),
    shadow: TonalShadow? = TonalShadows.Regular,
    selectedColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    indicatorColor: Color = Md3NavigationRailDefaults.indicatorColor(),
    indicatorPressedColor: Color =
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
    labelStyle: TextStyle = MaterialTheme.typography.labelLarge,
    expandContentDescription: String =
        Md3NavigationRailDefaults.ExpandContentDescription,
    collapseContentDescription: String =
        Md3NavigationRailDefaults.CollapseContentDescription,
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
        ?: MaterialTheme.colorScheme.surfaceContainer
    val progress = state.progress.coerceIn(0f, 1f)
    val railWidth = Md3NavigationRailDefaults.CollapsedWidth +
        (expandedWidth - Md3NavigationRailDefaults.CollapsedWidth) * progress
    val expandedForm = progress > 0.5f
    LaunchedEffect(railWidth) {
        state.collapsedStart = 0.dp
        state.collapsedWidth = railWidth
    }

    Box(modifier = modifier.fillMaxSize()) {
        // rail 容器底色垫底（贴边 surfaceContainer）。
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(railWidth)
                .fillMaxHeight()
                .graphicsLayer { this.alpha = alpha.coerceIn(0f, 1f) }
                .background(containerColor),
        )
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(railWidth)
                .fillMaxHeight()
                .graphicsLayer { this.alpha = alpha.coerceIn(0f, 1f) }
                .padding(top = statusBarTop + 12.dp, bottom = navBottom + 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 容器色底（贴边 rail 面）。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 0.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (showToggle) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            RailToggleButton(
                                expanded = state.expanded,
                                contentDescription = if (state.expanded) {
                                    collapseContentDescription
                                } else {
                                    expandContentDescription
                                },
                                color = unselectedColor,
                                onClick = { state.expanded = !state.expanded },
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        items.forEachIndexed { index, item ->
                            WideRailItem(
                                item = item,
                                selected = index == selectedIndex,
                                expanded = expandedForm,
                                selectedColor = selectedColor,
                                unselectedColor = unselectedColor,
                                indicatorColor = indicatorColor,
                                onClick = { onSelect(index) },
                            )
                        }
                    }
                    if (secondaryItems.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        secondaryItems.forEachIndexed { index, item ->
                            WideRailItem(
                                item = item,
                                selected = items.size + index == selectedIndex,
                                expanded = expandedForm,
                                selectedColor = selectedColor,
                                unselectedColor = unselectedColor,
                                indicatorColor = indicatorColor,
                                onClick = { onSelect(items.size + index) },
                            )
                        }
                    }
                }
            }
        }
    }
}
