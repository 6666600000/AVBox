package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

import kotlinx.coroutines.launch

/** 底抽屉默认（数值/档位对位 rc06 GlassBottomSheetDefaults，容器 tonal 实色）。 */
object GlassBottomSheetDefaults {
    val ScrimColor: Color = Color(0x33000000)
    val InsideMargin: DpSize = DpSize(12.dp, 0.dp)
    val ProgressiveBlurRadius: Dp = 32.dp
    val ProgressiveBlurOverhang: Dp = 24.dp
    val ButtonSize: Dp = 44.dp

    @Composable
    fun material(): GlassMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = GlassEdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = GlassEdgeStrokes.MiddleLight,
        dark = GlassEdgeStrokes.MiddleDark,
    )

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = BottomSheetDefaults.backgroundColor()

    @Composable
    @ReadOnlyComposable
    fun buttonFill(): Color = MaterialTheme.colorScheme.secondaryContainer

    @Composable
    fun buttonMaterial(): GlassMaterial =
        tonalMaterial(MaterialTheme.colorScheme.secondaryContainer)

    @Composable
    @ReadOnlyComposable
    fun buttonStroke(): EdgeStroke = GlassEdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = GlassEdgeStrokes.SmallLight,
        dark = GlassEdgeStrokes.SmallDark,
    )
}

/**
 * 底抽屉垫片：签名对位 rc06 `GlassBottomSheet`，语义对位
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
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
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
    insideMargin: DpSize = GlassBottomSheetDefaults.InsideMargin,
    dragHandleColor: Color = BottomSheetDefaults.dragHandleColor(),
    material: GlassMaterial = GlassBottomSheetDefaults.material(),
    stroke: EdgeStroke? = GlassBottomSheetDefaults.stroke(),
    containerColor: Color = GlassBottomSheetDefaults.containerColor(),
    dimColor: Color = GlassBottomSheetDefaults.ScrimColor,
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
        isPopup = false,
        renderInRootScaffold = renderInRootScaffold,
        enableWindowDim = enableWindowDim,
        enableBackHandler = false,
        enterTransition = null,
        exitTransition = null,
        dimColor = dimColor,
        dimAlpha = null,
        onDismissFinished = onDismissFinished,
    ) {
        // 返回键恒由本层消费（模态陷阱）；allowDismiss 时才回调关闭。
        Md3BackHandler(enabled = showState.value) {
            if (currentAllowDismiss) currentOnDismiss()
        }
        SheetPanel(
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
    var panelHeightPx by remember { mutableStateOf(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentAllowDismiss by rememberUpdatedState(allowDismiss)

    fun settleDrag(velocityY: Float) {
        val threshold = panelHeightPx * 0.35f
        if (currentAllowDismiss &&
            (dragOffset.value > threshold || velocityY > 1200f)
        ) {
            currentOnDismiss()
        } else {
            scope.launch {
                dragOffset.animateTo(
                    0f,
                    spring(dampingRatio = 0.85f, stiffness = 450f),
                )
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
        val maxPanelHeight = maxHeight * 0.94f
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
                .graphicsLayer { translationY = dragOffset.value }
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
                            .padding(top = 10.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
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
                            Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                startAction?.invoke()
                            }
                            Text(
                                text = title.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = contentColorOn(containerColor),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                                endAction?.invoke()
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
