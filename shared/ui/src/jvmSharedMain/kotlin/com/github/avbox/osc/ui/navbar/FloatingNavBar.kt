package com.github.avbox.osc.ui.navbar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.github.avbox.osc.ui.theme.LiquidGlassConfig
import top.yukonga.miuix.kmp.blur.Backdrop
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

data class GlassTabItem(
    val iconRes: DrawableResource,
    val label: String,
    val iconScale: Float = 1f
)

private fun Modifier.crossAxisSize(axis: NavAxis, length: Dp): Modifier =
    if (axis == NavAxis.Horizontal) height(length) else width(length)

private fun Modifier.mainAxisLength(axis: NavAxis, length: Dp): Modifier =
    if (axis == NavAxis.Horizontal) width(length) else height(length)

private fun Modifier.mainAxisStretch(axis: NavAxis): Modifier =
    if (axis == NavAxis.Horizontal) fillMaxWidth() else this

private fun Modifier.mainAxisPadding(axis: NavAxis, value: Dp): Modifier =
    if (axis == NavAxis.Horizontal) padding(horizontal = value) else padding(vertical = value)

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
 * ——bar 档 puredThinGlass（20dp blur）、alpha 恒 1、shading=false、
 * GlassNavigationBarDefaults 的 material/stroke/indicator 配色。
 * [backdrop] 是宿主 miuix rememberLayerBackdrop 录制的内容层，
 * 本栏在录制层之外采样它得到真实模糊；传 null（或
 * config.navbarEnabled=false）走官方不透明形态。
 * 拖拽指示器、阻尼动画、action 槽位与按压生长原样保留；
 * 原 lens 采样用的 alpha-0 着色层与 InteractiveHighlight 退役。
 * config.navbarEnabled=false 时仍为纯实色（无描边/阴影）。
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
    config: LiquidGlassConfig,
    solidContainerColor: Color? = null,
    interactive: () -> Boolean = { true },
    actionItem: GlassTabItem? = null,
    onActionClick: () -> Unit = {},
) {
    val tabsCount = tabs.size
    val actionSlot = actionItem?.let { NavMetrics.actionSlotFor(tabsCount) }
    val slotCount = tabsCount + if (actionItem != null) 1 else 0
    val isBlurEnabled = config.navbarEnabled
    val isHorizontal = axis == NavAxis.Horizontal
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val solidColor = solidContainerColor ?: MiuixTheme.colorScheme.surfaceContainer
    val containerColor = if (isBlurEnabled) {
        MiuixTheme.colorScheme.surfaceContainer
    } else {
        solidColor
    }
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
                initialScale = 1f,
                pressedScale = 78f / 56f,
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
                        offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f))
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
                    if (isBlurEnabled) {
                        val progress = dampedDragAnimation.pressProgress
                        val mainAxisExtent = if (isHorizontal) size.width else size.height
                        if (mainAxisExtent > 0f) {
                            val scale = lerp(1f, 1f + 16f.dp.toPx() / mainAxisExtent, progress)
                            scaleX = scale
                            scaleY = scale
                        }
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .then(
                    if (isBlurEnabled) {
                        Modifier.glassPanel(
                            backdrop = backdrop,
                            shape = GlassShape(999.dp),
                            style = GlassDefaults.style(isDark),
                            alpha = 1f,
                            material = GlassNavigationBarDefaults.material(),
                            stroke = GlassNavigationBarDefaults.stroke(),
                            shading = false,
                            fallback = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(containerColor),
                        )
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(containerColor)
                    }
                )
                .crossAxisSize(axis, 64.dp)
                .mainAxisStretch(axis)
                .padding(4.dp),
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
                .mainAxisPadding(axis, 4.dp)
                .graphicsLayer {
                    val contentStride = totalStridePx - with(density) { 8f.dp.toPx() }
                    val singleTabStride = contentStride / slotCount
                    val progressOffset =
                        dampedDragAnimation.value.coerceIn(0f, maxSlotPosition) * singleTabStride
                    val rtlFlipped = isHorizontal && !isLtr
                    setMainAxisTranslation(
                        axis,
                        if (rtlFlipped) -progressOffset + panelOffset else progressOffset + panelOffset
                    )
                    scaleX = dampedDragAnimation.scaleX
                    scaleY = dampedDragAnimation.scaleY
                    val velocity = dampedDragAnimation.velocity / 10f
                    val stretch = 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                    val squash = 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    if (isHorizontal) {
                        scaleX /= stretch
                        scaleY *= squash
                    } else {
                        scaleY /= stretch
                        scaleX *= squash
                    }
                }
                .then(dampedDragAnimation.modifier)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    lerpColor(
                        indicatorColor,
                        indicatorPressedColor,
                        if (isBlurEnabled) dampedDragAnimation.pressProgress else 0f,
                    )
                )
                .crossAxisSize(axis, 56.dp)
                .mainAxisLength(
                    axis,
                    with(density) { ((totalStridePx - 8f.dp.toPx()) / slotCount).toDp() }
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
    val iconColor = if (selected) MiuixTheme.colorScheme.onSurface
    else MiuixTheme.colorScheme.onSurfaceContainerVariant
    val textColor = iconColor
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                enabled = enabled,
                interactionSource = null,
                indication = null,
                role = role,
                onClick = onClick
            ),
        verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(tab.iconRes),
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size((24 * tab.iconScale).dp)
        )
        if (selected) {
            Text(
                text = tab.label,
                style = MiuixTheme.textStyles.footnote2,
                color = textColor,
                maxLines = 1
            )
        }
    }
}
