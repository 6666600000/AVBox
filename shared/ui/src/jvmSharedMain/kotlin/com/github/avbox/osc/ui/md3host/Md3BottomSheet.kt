package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

import kotlinx.coroutines.launch

/** 底抽屉默认（数值/档位对位 rc06 Md3BottomSheetDefaults，容器 tonal 实色）。 */
object Md3BottomSheetDefaults {
    // MD3 scrim 约 32%。
    val ScrimColor: Color = Color(0x52000000)
    val InsideMargin: DpSize = DpSize(24.dp, 0.dp)
    val ButtonSize: Dp = 48.dp
    val DragHandleWidth: Dp = 32.dp
    val DragHandleHeight: Dp = 4.dp

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainerLow)

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = BottomSheetDefaults.backgroundColor()

    @Composable
    @ReadOnlyComposable
    fun buttonFill(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

    @Composable
    fun buttonMaterial(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainerHigh)

    @Composable
    @ReadOnlyComposable
    fun buttonStroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.SmallLight,
        dark = EdgeStrokes.SmallDark,
    )
}

/**
 * 底抽屉垫片：签名对位 rc06 `Md3BottomSheet`，语义对位
 * material3 ModalBottomSheet——scrim 外点关闭、返回关闭、
 * 拖拽把手/标题区与内容 overscroll 下拖关闭（阈值/速度）、
 * IME 与导航栏 insets 避让、退场动画播完回调
 * [onDismissFinished]。注册 Scaffold dialog 栈同窗渲染
 * （菜单 popup 栈恒在其上），容器 tonal 实色不采样
 * [backdrop]。[show] 由宿主状态机驱动：首帧 false 次帧
 * true 入场，closing 置 false 退场（存量时序不变）。
 * [allowDismiss]=false 时外点/拖拽/返回均不回调、不关闭，
 * 返回键被本层消费不穿透下层页面。
 */
@Composable
fun Md3BottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    progressiveBlur: Boolean = false,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = Md3BottomSheetDefaults.InsideMargin,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    material: TonalMaterial = Md3BottomSheetDefaults.material(),
    // 官方 ModalBottomSheet 无描边，旧 tonal 描边删除。
    stroke: EdgeStroke? = null,
    containerColor: Color = Md3BottomSheetDefaults.containerColor(),
    dimColor: Color = Md3BottomSheetDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val showState = remember { mutableStateOf(show) }
    LaunchedEffect(show) { showState.value = show }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentAllowDismiss by rememberUpdatedState(allowDismiss)

    RegisterOverlay(
        showState = showState,
        renderInRootScaffold = renderInRootScaffold,
        enableWindowDim = enableWindowDim,
        enableBackHandler = false,
        // 行程按面板高：宿主 AnimatedVisibility 内容为
        // 全屏 Box，slide { it } 是整屏高行程（矮面板
        // 飞得过远过快）。入场改面板内 fraction×面板高
        // （SheetPanel），宿主入场 None；退场保留零行程
        // slide 仅保活退场时长等面板滑完再 finish。
        enterTransition = androidx.compose.animation.EnterTransition.None,
        exitTransition = androidx.compose.animation.slideOutVertically(
            targetOffsetY = { 0 },
            animationSpec = Md3Motion.fastSpatial(),
        ),
        dimColor = dimColor,
        dimAlpha = null,
        onDismissFinished = onDismissFinished,
    ) {
        // 返回键恒由本层消费（模态陷阱）；allowDismiss 时才回调关闭。
        Md3BackHandler(enabled = showState.value) {
            if (currentAllowDismiss) currentOnDismiss()
        }
        SheetPanel(
            show = showState.value,
            modifier = modifier,
            title = title,
            startAction = startAction,
            endAction = endAction,
            headerBottomContent = headerBottomContent,
            cornerRadius = cornerRadius,
            sheetMaxWidth = sheetMaxWidth,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            dragHandleColor = dragHandleColor,
            stroke = stroke,
            containerColor = containerColor,
            allowDismiss = allowDismiss,
            enableNestedScroll = enableNestedScroll,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            onDismissRequest = { currentOnDismiss() },
            content = content,
        )
    }
}

@Composable
private fun SheetPanel(
    show: Boolean,
    modifier: Modifier,
    title: String?,
    startAction: @Composable (() -> Unit)?,
    endAction: @Composable (() -> Unit)?,
    headerBottomContent: @Composable () -> Unit,
    cornerRadius: Dp,
    sheetMaxWidth: Dp,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    dragHandleColor: Color,
    stroke: EdgeStroke?,
    containerColor: Color,
    allowDismiss: Boolean,
    enableNestedScroll: Boolean,
    defaultWindowInsetsPadding: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val dragOffset = remember { Animatable(0f) }
    // 入/退场行程 fraction：1=面板高全程下沉、0=到位；
    // 入 defaultSpatial、退 fastSpatial。
    val slideFraction = remember { Animatable(1f) }
    LaunchedEffect(show) {
        slideFraction.animateTo(
            targetValue = if (show) 0f else 1f,
            animationSpec = if (show) {
                Md3Motion.defaultSpatial()
            } else {
                Md3Motion.fastSpatial()
            },
        )
    }
    var panelHeightPx by remember { mutableStateOf(0f) }
    var windowHeightPx by remember { mutableStateOf(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentAllowDismiss by rememberUpdatedState(allowDismiss)

    // Anchor 档位（MD3 modal sheet）：expanded（offset 0）/
    // half（露出半窗）/ hidden。初始 expanded（存量 UX），
    // 下拖可停 half，再拖过 half 后 35% 或快速下滑关闭。
    fun halfOffsetPx(): Float =
        (panelHeightPx - windowHeightPx * 0.5f).coerceAtLeast(0f)

    fun settleDrag(velocityY: Float) {
        val half = halfOffsetPx()
        val dismissThreshold = half + (panelHeightPx - half) * 0.35f
        if (currentAllowDismiss &&
            (dragOffset.value > dismissThreshold || velocityY > 1200f)
        ) {
            currentOnDismiss()
        } else {
            val target = if (half > 0f && dragOffset.value > half * 0.5f) {
                half
            } else {
                0f
            }
            scope.launch {
                dragOffset.animateTo(target, Md3Motion.defaultSpatial())
            }
        }
    }

    val nestedScrollConnection = remember(enableNestedScroll) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!enableNestedScroll) return Offset.Zero
                // 面板已下拖时，上滑先收回面板再滚内容。
                if (dragOffset.value > 0f && available.y < 0f) {
                    val consumed = maxOf(available.y, -dragOffset.value)
                    scope.launch { dragOffset.snapTo(dragOffset.value + consumed) }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!enableNestedScroll) return Offset.Zero
                // 内容到顶继续下拉：拖面板（不可关闭时只橡皮筋 10%）。
                if (available.y > 0f && source == NestedScrollSource.UserInput) {
                    val factor = if (currentAllowDismiss) 1f else 0.1f
                    scope.launch {
                        dragOffset.snapTo(dragOffset.value + available.y * factor)
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragOffset.value > 0f) {
                    settleDrag(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        windowHeightPx = with(density) { maxHeight.toPx() }
        // 占屏收敛（弹窗批3）：内容自适应高，统一上限 0.82 屏高。
        val maxPanelHeight = maxHeight * 0.82f
        // scrim 外点关闭区（dim 层只消费不回调，关闭在此承接）。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(allowDismiss) {
                    detectTapGestures {
                        if (currentAllowDismiss) currentOnDismiss()
                    }
                },
        )
        val shape = RoundedCornerShape(
            topStart = cornerRadius,
            topEnd = cornerRadius,
        )
        Column(
            modifier = modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = outsideMargin.width,
                    end = outsideMargin.width,
                    bottom = outsideMargin.height,
                )
                .widthIn(max = sheetMaxWidth)
                .fillMaxWidth()
                .heightIn(max = maxPanelHeight)
                .onSizeChanged { panelHeightPx = it.height.toFloat() }
                .graphicsLayer {
                    translationY = dragOffset.value +
                        slideFraction.value * panelHeightPx
                }
                .nestedScroll(nestedScrollConnection)
                .clip(shape)
                .background(containerColor)
                .then(
                    if (stroke != null) {
                        Modifier.border(stroke.width, stroke.color, shape)
                    } else {
                        Modifier
                    },
                )
                .pointerInput(Unit) {
                    // 面板本体消费点击，不落到 scrim 关闭区。
                    detectTapGestures { }
                }
                .semantics { if (title != null) paneTitle = title }
                .then(
                    if (defaultWindowInsetsPadding) {
                        Modifier.windowInsetsPadding(
                            WindowInsets.navigationBars.union(WindowInsets.ime),
                        )
                    } else {
                        Modifier
                    },
                ),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides contentColorOn(containerColor),
            ) {
                // 拖拽把手 + 标题行：整行可拖。
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(allowDismiss) {
                            detectVerticalDragGestures(
                                onDragEnd = { settleDrag(0f) },
                                onDragCancel = { settleDrag(0f) },
                            ) { change, dragAmount ->
                                change.consume()
                                val factor = if (currentAllowDismiss) 1f else 0.1f
                                scope.launch {
                                    dragOffset.snapTo(
                                        (dragOffset.value + dragAmount * factor)
                                            .coerceAtLeast(0f),
                                    )
                                }
                            }
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(
                                    width = Md3BottomSheetDefaults.DragHandleWidth,
                                    height = Md3BottomSheetDefaults.DragHandleHeight,
                                )
                                .clip(RoundedCornerShape(999.dp))
                                .background(dragHandleColor),
                        )
                    }
                    if (title != null || startAction != null || endAction != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = insideMargin.width),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (startAction != null) {
                                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                    startAction.invoke()
                                }
                            }
                            Text(
                                text = title.orEmpty(),
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Start,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (endAction != null) {
                                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                    endAction.invoke()
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
                Box(modifier = Modifier.padding(horizontal = insideMargin.width)) {
                    headerBottomContent()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = insideMargin.width,
                            end = insideMargin.width,
                            top = insideMargin.height,
                            bottom = insideMargin.height,
                        ),
                ) {
                    Column {
                        content(PaddingValues(0.dp))
                    }
                }
            }
        }
    }
}
