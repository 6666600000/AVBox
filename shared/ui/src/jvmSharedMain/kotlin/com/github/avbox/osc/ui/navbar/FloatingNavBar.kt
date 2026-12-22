package com.github.avbox.osc.ui.navbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import top.yukonga.miuix.kmp.blur.Backdrop
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

data class GlassTabItem(
    val icon: VariableSymbol,
    val label: String,
    /**
     * 图标字重；null 用字形默认字重。描边字形（直播 Tv / 追剧
     * Starred）由调用方传 SymbolWeights.Max 实心档，与其余
     * 实心字形统一（同横栏 GlassNavigationBar 口径）。
     */
    val iconWeight: Float? = null,
)

private fun Modifier.crossAxisSize(axis: NavAxis, length: Dp): Modifier =
    if (axis == NavAxis.Horizontal) height(length) else width(length)

private fun Modifier.mainAxisLength(axis: NavAxis, length: Dp): Modifier =
    if (axis == NavAxis.Horizontal) width(length) else height(length)

private fun Modifier.mainAxisStretch(axis: NavAxis): Modifier =
    if (axis == NavAxis.Horizontal) fillMaxWidth() else this

private fun Modifier.mainAxisPadding(axis: NavAxis, value: Dp): Modifier =
    if (axis == NavAxis.Horizontal) padding(horizontal = value) else padding(vertical = value)

private fun Modifier.crossAxisPadding(axis: NavAxis, value: Dp): Modifier =
    if (axis == NavAxis.Horizontal) padding(vertical = value) else padding(horizontal = value)

private fun GraphicsLayerScope.setMainAxisTranslation(axis: NavAxis, value: Float) {
    if (axis == NavAxis.Horizontal) translationX = value else translationY = value
}

@Composable
private fun NavContainer(
    axis: NavAxis,
    modifier: Modifier,
    horizontalContent: @Composable RowScope.() -> Unit,
    verticalContent: @Composable ColumnScope.() -> Unit,
) {
    if (axis == NavAxis.Horizontal) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            content = horizontalContent,
        )
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            content = verticalContent,
        )
    }
}

/**
 * 悬浮导航胶囊（feat/miuix）：容器换 miuix-glass 官方导航栏形态
 * ——bar 档 puredThinGlass（20dp blur，经官方
 * GlassNavigationBarDefaults.material dynamic 染色取材）、alpha 恒 1、
 * shading=false、style 固定浅色低光 GlassDefaults.Style（不随
 * 深浅切换，同官方 glassPanel 默认）、Middle 描边（直取官方
 * GlassNavigationBarDefaults.stroke()）、indicator 配官方默认值。
 * [backdrop] 是宿主 miuix rememberLayerBackdrop 录制的内容层，
 * 本栏在录制层之外采样它得到真实模糊；传 null 走官方
 * 不透明形态。玻璃常开，无开关。
 * 规格统一官方 GlassNavigationBar 一种形态（不再混
 * FloatingNavigationBar 档）：图标 + 标签（
 * [GlassNavigationBarDefaults.IconSize] 25dp +
 * [GlassNavigationBarDefaults.LabelSize] 11dp、LabelSpacing
 * 官方 0dp，同官方 GlassNavigationItem label 形态）、
 * 单槽主轴 48dp（见 NavMetrics.SLOT_MAIN_DP）、
 * 未选中 onBackground 全色（官方 GlassNavigationBar 默认；
 * 按压 alpha 0.6 由指示器色承担）、玻璃高 54dp
 * （GlassNavigationBarDefaults.Height）；无按压缩放
 * （pressScale 已去，指示器只平移 + 按压色）。拖拽指示器、
 * 阻尼动画与 action 槽位保留。
 */
@Composable
fun FloatingNavBar(
    modifier: Modifier = Modifier,
    backdrop: Backdrop?,
    axis: NavAxis,
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    onReselected: (Int) -> Unit = {},
    tabs: List<GlassTabItem>,
    interactive: () -> Boolean = { true },
    actionItem: GlassTabItem? = null,
    onActionClick: () -> Unit = {},
) {
    val tabsCount = tabs.size
    val actionSlot = actionItem?.let { NavMetrics.actionSlotFor(tabsCount) }
    val slotCount = tabsCount + if (actionItem != null) 1 else 0
    val isHorizontal = axis == NavAxis.Horizontal
    val containerColor = MiuixTheme.colorScheme.surfaceContainer
    val indicatorColor = GlassNavigationBarDefaults.indicatorColor()
    val indicatorPressedColor = GlassNavigationBarDefaults.indicatorPressedColor()

    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = if (isHorizontal) Alignment.CenterStart else Alignment.TopCenter
    ) {
        val totalStridePx = if (isHorizontal) {
            if (constraints.maxWidth == Constraints.Infinity) 0f else constraints.maxWidth.toFloat()
        } else {
            with(density) { (NavMetrics.SLOT_MAIN_DP * slotCount + 8).dp.toPx() }
        }
        val slotStridePx =
            if (totalStridePx > 0f) (totalStridePx - with(density) { 8f.dp.toPx() }) / slotCount else 0f
        val maxSlotPosition = (slotCount - 1).toFloat()

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density, totalStridePx) {
            derivedStateOf {
                if (totalStridePx == 0f) {
                    0f
                } else {
                    val fraction = (offsetAnimation.value / totalStridePx).fastCoerceIn(-1f, 1f)
                    with(density) {
                        4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                    }
                }
            }
        }

        val currentSelectedIndex = rememberUpdatedState(selectedTabIndex())
        var currentIndex by remember(currentSelectedIndex.value) {
            mutableIntStateOf(currentSelectedIndex.value)
        }

        val currentOnTabSelected by rememberUpdatedState(onTabSelected)
        val currentOnReselected by rememberUpdatedState(onReselected)
        val currentInteractive by rememberUpdatedState(interactive)

        class DampedDragAnimationHolder {
            var instance: DampedDragAnimation? = null
        }
        val dampedDragAnimationHolder = remember { DampedDragAnimationHolder() }

        val dampedDragAnimation = remember(
            animationScope, tabsCount, slotCount, density, slotStridePx, isHorizontal, isLtr
        ) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = NavMetrics.slotIndexOfTab(selectedTabIndex(), actionSlot).toFloat(),
                valueRange = 0f..maxOf(slotCount - 1, 0).toFloat(),
                visibilityThreshold = 0.001f,
                canDrag = { layerOffset ->
                    val animation = dampedDragAnimationHolder.instance
                        ?: return@DampedDragAnimation true
                    if (slotStridePx <= 0f) return@DampedDragAnimation false
                    val posInLayer = if (isHorizontal) layerOffset.x else layerOffset.y
                    val contentExtent = slotStridePx * slotCount
                    val rtl = isHorizontal && !isLtr
                    val base = if (rtl) contentExtent - slotStridePx else 0f
                    val translation =
                        animation.value.coerceIn(0f, maxSlotPosition) * slotStridePx *
                            (if (rtl) -1f else 1f)
                    base + translation + posInLayer in 0f..contentExtent
                },
                onDragStarted = {},
                onDragStopped = {
                    val slot = targetValue.fastRoundToInt().fastCoerceIn(0, slotCount - 1)
                    val page = NavMetrics.tabIndexOfSlot(slot, actionSlot)
                    currentIndex = page
                    animateToValue(NavMetrics.slotIndexOfTab(page, actionSlot).toFloat())
                    if (page != currentSelectedIndex.value) {
                        currentOnTabSelected(page)
                    } else {
                        currentOnReselected(page)
                    }
                    animationScope.launch {
                        offsetAnimation.animateTo(0f, GlassMotion.navDragFollow())
                    }
                },
                onDrag = { _, dragAmount ->
                    if (slotStridePx > 0f) {
                        val dragAlongAxis = if (isHorizontal) dragAmount.x else dragAmount.y
                        val direction = if (isHorizontal && !isLtr) -1f else 1f
                        updateValue(
                            (targetValue + dragAlongAxis / slotStridePx * direction)
                                .fastCoerceIn(0f, (slotCount - 1).toFloat())
                        )
                        animationScope.launch {
                            offsetAnimation.snapTo(offsetAnimation.value + dragAlongAxis)
                        }
                    }
                },
                enabled = { currentInteractive() }
            ).also { dampedDragAnimationHolder.instance = it }
        }

        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentSelectedIndex.value }.collectLatest { index ->
                currentIndex = index
                dampedDragAnimation.animateToValue(
                    NavMetrics.slotIndexOfTab(index, actionSlot).toFloat()
                )
            }
        }

        NavContainer(
            axis = axis,
            modifier = Modifier
                .graphicsLayer {
                    setMainAxisTranslation(axis, panelOffset)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .glassPanel(
                    backdrop = backdrop,
                    shape = GlassShape(999.dp),
                    style = GlassDefaults.Style,
                    alpha = 1f,
                    material = GlassNavigationBarDefaults.material(),
                    stroke = GlassNavigationBarDefaults.stroke(),
                    // 官方栏默认阴影 Float（glassPanel 默认 Regular）。
                    shadow = GlassShadows.Float,
                    shading = false,
                    fallback = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(containerColor),
                )
                .crossAxisSize(axis, GlassNavigationBarDefaults.Height)
                .mainAxisStretch(axis)
                // 官方 ContentPaddingHorizontal 8 / IndicatorPaddingVertical 3。
                .mainAxisPadding(axis, GlassNavigationBarDefaults.ContentPaddingHorizontal)
                .crossAxisPadding(axis, GlassNavigationBarDefaults.IndicatorPaddingVertical),
            horizontalContent = {
                NavSlotsRow(
                    tabs = tabs,
                    actionItem = actionItem,
                    actionSlot = actionSlot,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = onTabSelected,
                    onActionClick = onActionClick,
                    interactive = interactive,
                )
            },
            verticalContent = {
                NavSlotsColumn(
                    tabs = tabs,
                    actionItem = actionItem,
                    actionSlot = actionSlot,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = onTabSelected,
                    onActionClick = onActionClick,
                    interactive = interactive,
                )
            },
        )

        if (slotStridePx > 0f) {
        Box(
            Modifier
                .mainAxisPadding(axis, GlassNavigationBarDefaults.ContentPaddingHorizontal)
                .graphicsLayer {
                    val contentStride = totalStridePx - with(density) { (GlassNavigationBarDefaults.ContentPaddingHorizontal * 2).toPx() }
                    val singleTabStride = contentStride / slotCount
                    val progressOffset =
                        dampedDragAnimation.value.coerceIn(0f, maxSlotPosition) * singleTabStride
                    val rtlFlipped = isHorizontal && !isLtr
                    setMainAxisTranslation(
                        axis,
                        if (rtlFlipped) -progressOffset + panelOffset else progressOffset + panelOffset
                    )
                }
                .then(dampedDragAnimation.modifier)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    lerpColor(
                        indicatorColor,
                        indicatorPressedColor,
                        dampedDragAnimation.pressProgress,
                    )
                )
                // 指示器高 = 玻璃高 54 - 上下各 IndicatorPaddingVertical。
                .crossAxisSize(
                    axis,
                    GlassNavigationBarDefaults.Height - GlassNavigationBarDefaults.IndicatorPaddingVertical * 2,
                )
                .mainAxisLength(
                    axis,
                    with(density) {
                        ((totalStridePx - (GlassNavigationBarDefaults.ContentPaddingHorizontal * 2).toPx()) / slotCount).toDp()
                    },
                )
        )
        }
    }
}

@Composable
private fun RowScope.NavSlotsRow(
    tabs: List<GlassTabItem>,
    actionItem: GlassTabItem?,
    actionSlot: Int?,
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    onActionClick: () -> Unit,
    interactive: () -> Boolean,
) {
    val currentIndex = selectedTabIndex()
    val enabled = interactive()
    repeat(tabs.size + if (actionItem != null) 1 else 0) { slot ->
        if (actionItem != null && slot == actionSlot) {
            NavTabItem(
                tab = actionItem,
                selected = false,
                enabled = enabled,
                onClick = onActionClick,
                role = Role.Button,
                modifier = Modifier.fillMaxHeight().weight(1f),
            )
        } else {
            val index = NavMetrics.tabIndexOfSlot(slot, actionSlot)
            NavTabItem(
                tab = tabs[index],
                selected = index == currentIndex,
                enabled = enabled,
                onClick = { onTabSelected(index) },
                modifier = Modifier.fillMaxHeight().weight(1f),
            )
        }
    }
}

@Composable
private fun ColumnScope.NavSlotsColumn(
    tabs: List<GlassTabItem>,
    actionItem: GlassTabItem?,
    actionSlot: Int?,
    selectedTabIndex: () -> Int,
    onTabSelected: (Int) -> Unit,
    onActionClick: () -> Unit,
    interactive: () -> Boolean,
) {
    val currentIndex = selectedTabIndex()
    val enabled = interactive()
    repeat(tabs.size + if (actionItem != null) 1 else 0) { slot ->
        if (actionItem != null && slot == actionSlot) {
            NavTabItem(
                tab = actionItem,
                selected = false,
                enabled = enabled,
                onClick = onActionClick,
                role = Role.Button,
                modifier = Modifier.fillMaxWidth().height(NavMetrics.SLOT_MAIN_DP.dp),
            )
        } else {
            val index = NavMetrics.tabIndexOfSlot(slot, actionSlot)
            NavTabItem(
                tab = tabs[index],
                selected = index == currentIndex,
                enabled = enabled,
                onClick = { onTabSelected(index) },
                modifier = Modifier.fillMaxWidth().height(NavMetrics.SLOT_MAIN_DP.dp),
            )
        }
    }
}

@Composable
private fun NavTabItem(
    tab: GlassTabItem,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    role: Role = Role.Tab,
) {
    // 官方 GlassNavigationBar 默认：选中/未选中均 onBackground
    // 全色，区分靠指示器底（动态色时选中 primary，本站固定色板）。
    val iconColor = MiuixTheme.colorScheme.onBackground
    // 官方 GlassNavigationItem 形态：图标下标签（LabelSize
    // 11dp 转 sp、LabelSpacing 0），选中/未选中同色靠指示器区分。
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                enabled = enabled,
                interactionSource = null,
                indication = null,
                role = role,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val iconWeight = tab.iconWeight
            Icon(
                // 指定字重（实心档）与字形默认字重分开取 painter，
                // 默认档条目渲染与改前完全一致。
                painter = if (iconWeight != null) {
                    rememberSymbolPainter(tab.icon, weight = iconWeight)
                } else {
                    rememberSymbolPainter(tab.icon)
                },
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(
                    GlassNavigationBarDefaults.IconSize,
                ),
            )
            Text(
                text = tab.label,
                color = iconColor,
                fontSize = with(LocalDensity.current) {
                    GlassNavigationBarDefaults.LabelSize.toSp()
                },
                maxLines = 1,
            )
        }
    }
}
