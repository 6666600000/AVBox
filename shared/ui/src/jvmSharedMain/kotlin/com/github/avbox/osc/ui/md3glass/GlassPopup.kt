package com.github.avbox.osc.ui.md3glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt

/** 弹窗尺寸（数值对位 rc06 GlassPopupSizing）。 */
data class GlassPopupSizing(
    val minWidth: Dp = GlassPopupDefaults.MinWidth,
    val maxWidth: Dp = GlassPopupDefaults.MaxWidth,
    val maxHeight: Dp = GlassPopupDefaults.MaxHeight,
    val safeMargin: Dp = GlassPopupDefaults.SafeMargin,
)

/** 弹窗视觉（对位 rc06 GlassPopupVisuals；容器 tonal 实色）。 */
class GlassPopupVisuals(
    val style: GlassStyle = GlassDefaults.Style,
    val alpha: Float = 1f,
    val stroke: EdgeStroke? = null,
    val shadow: GlassShadow? = GlassShadows.Regular,
    val material: GlassMaterial? = null,
    val containerColor: Color = Color.Unspecified,
)

/** 弹窗默认（数值逐项对位 rc06 GlassPopupDefaults，容器 tonal 实色）。 */
object GlassPopupDefaults {
    val MinWidth: Dp = 200.dp
    val MaxWidth: Dp = 288.dp
    val MaxHeight: Dp = 416.dp
    val SafeMargin: Dp = 12.dp
    val ContentPaddingVertical: Dp = 8.dp
    val CornerRadius: Dp = 24.dp
    val DropdownCornerRadius: Dp = 24.dp
    val ItemMinHeight: Dp = 44.dp
    val ItemPaddingHorizontal: Dp = 20.dp
    val ItemPaddingVertical: Dp = 10.dp
    val ItemIconSize: Dp = 24.dp
    val ItemIconGap: Dp = 8.dp
    val ItemTickSize: Dp = 16.dp
    val ItemArrowSize: Dp = 32.dp
    val ItemPressInset: Dp = 7.dp
    val ItemPressRadius: Dp = 15.dp

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.surfaceContainer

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
    fun visuals(
        style: GlassStyle = GlassDefaults.style(isDarkTheme()),
        alpha: Float = 1f,
        stroke: EdgeStroke? = stroke(),
        shadow: GlassShadow? = GlassShadows.Regular,
        material: GlassMaterial? = material(),
        containerColor: Color = containerColor(),
    ): GlassPopupVisuals = GlassPopupVisuals(
        style = style,
        alpha = alpha,
        stroke = stroke,
        shadow = shadow,
        material = material,
        containerColor = containerColor,
    )

    @Composable
    @ReadOnlyComposable
    fun itemPressedColor(): Color =
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    @Composable
    @ReadOnlyComposable
    fun maskColor(): Color = Color.Black.copy(alpha = 0.2f)

    @Composable
    @ReadOnlyComposable
    fun shape(cornerRadius: Dp = CornerRadius): Shape = RoundedCornerShape(cornerRadius)
}

/**
 * 锚定弹窗垫片：签名对位 rc06 `GlassPopup`（BoxScope 接收者），
 * 语义对位 material3 DropdownMenu——锚点下方展开、下方放不下
 * 且上方更宽敞时翻上、安全边距钳制、全屏外点消费关闭、
 * 内容超高纵滚、tonal 实色容器。返回键由宿主承接
 * （AnchoredMenu 只启用栈顶菜单 handler）。无 mask：
 * 外点关闭由本层消费层承担，不穿透下层抽屉/页面。
 */
@Composable
fun BoxScope.GlassPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    sizing: GlassPopupSizing = GlassPopupSizing(),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    cornerRadius: Dp = GlassPopupDefaults.CornerRadius,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    contentPadding: PaddingValues =
        PaddingValues(vertical = GlassPopupDefaults.ContentPaddingVertical),
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    var boxPosition by remember { mutableStateOf(Offset.Zero) }
    val progress by animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = if (show) GlassMotion.popupEnter() else GlassMotion.popupExit(),
        label = "glassPopupProgress",
    )
    if (!show && progress <= 0.01f) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { boxPosition = it.positionInWindow() },
    ) {
        // 外点关闭消费层（不穿透）。
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(show) {
                    detectTapGestures {
                        if (show) currentOnDismiss()
                    }
                },
        )
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val safeMarginPx = with(density) { sizing.safeMargin.toPx() }
            val maxHeightPx = with(density) { sizing.maxHeight.toPx() }
            val boxWidthPx = constraints.maxWidth.toFloat()
            val boxHeightPx = constraints.maxHeight.toFloat()
            val anchorLeft = anchorBounds.left - boxPosition.x
            val anchorRight = anchorBounds.right - boxPosition.x
            val anchorTop = anchorBounds.top - boxPosition.y
            val anchorBottom = anchorBounds.bottom - boxPosition.y
            val spaceBelow = boxHeightPx - anchorBottom - safeMarginPx
            val spaceAbove = anchorTop - safeMarginPx
            val placeBelow = spaceBelow >= maxHeightPx || spaceBelow >= spaceAbove
            val availableHeight = if (placeBelow) spaceBelow else spaceAbove
            val panelMaxHeight = with(density) {
                minOf(maxHeightPx, availableHeight.coerceAtLeast(0f)).toDp()
            }
            val containerColor = visuals.containerColor
                .takeIf { it != Color.Unspecified }
                ?: visuals.material?.containerColor
                    ?.takeIf { it != Color.Unspecified }
                ?: MaterialTheme.colorScheme.surfaceContainer
            val shape = RoundedCornerShape(cornerRadius)
            var panelWidthPx by remember { mutableStateOf(0f) }
            var panelHeightPx by remember { mutableStateOf(0f) }
            val targetX = when (horizontalAlignment) {
                Alignment.End -> anchorRight - panelWidthPx
                Alignment.CenterHorizontally ->
                    (anchorLeft + anchorRight - panelWidthPx) / 2f
                else -> anchorLeft
            }.coerceIn(
                safeMarginPx,
                (boxWidthPx - panelWidthPx - safeMarginPx).coerceAtLeast(safeMarginPx),
            )
            val targetY = if (placeBelow) {
                anchorBottom + with(density) { 4.dp.toPx() }
            } else {
                anchorTop - panelHeightPx - with(density) { 4.dp.toPx() }
            }.coerceAtLeast(safeMarginPx)
            val originX = if (panelWidthPx > 0f) {
                ((anchorLeft + anchorRight) / 2f - targetX) / panelWidthPx
            } else {
                0.5f
            }.coerceIn(0f, 1f)
            Column(
                modifier = modifier
                    .offset {
                        IntOffset(targetX.roundToInt(), targetY.roundToInt())
                    }
                    .onGloballyPositioned {
                        panelWidthPx = it.size.width.toFloat()
                        panelHeightPx = it.size.height.toFloat()
                    }
                    .widthIn(min = sizing.minWidth, max = sizing.maxWidth)
                    .heightIn(max = panelMaxHeight)
                    .graphicsLayer {
                        val scale = 0.85f + 0.15f * progress
                        scaleX = scale
                        scaleY = scale
                        alpha = (progress * visuals.alpha).coerceIn(0f, 1f)
                        transformOrigin = TransformOrigin(
                            originX,
                            if (placeBelow) 0f else 1f,
                        )
                    }
                    .then(
                        if (visuals.shadow != null) {
                            Modifier.shadow(
                                elevation = (visuals.shadow.radius / 8f).coerceIn(0f, 12f).dp,
                                shape = shape,
                                clip = false,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(containerColor)
                    .then(
                        if (visuals.stroke != null) {
                            Modifier.border(
                                visuals.stroke.width,
                                visuals.stroke.color,
                                shape,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .pointerInput(Unit) {
                        detectTapGestures { /* 面板本体消费 */ }
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColorOn(containerColor),
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * 弹窗菜单项垫片：签名对位 rc06 `GlassPopupItem`，
 * material3 DropdownMenuItem 语义（Role 语义、选中勾、
 * 按压色、禁用置灰、summary 副行、箭头槽）。
 */
@Composable
fun GlassPopupItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    showArrow: Boolean = false,
    arrowRotation: Float = 0f,
    contentColor: Color = LocalContentColor.current,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    selectedContentColor: Color = MaterialTheme.colorScheme.primary,
    pressedColor: Color = GlassPopupDefaults.itemPressedColor(),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val resolvedContentColor = when {
        !enabled -> contentColor.copy(alpha = 0.38f)
        selected -> selectedContentColor
        else -> contentColor
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = GlassPopupDefaults.ItemMinHeight)
            .padding(horizontal = GlassPopupDefaults.ItemPressInset)
            .clip(RoundedCornerShape(GlassPopupDefaults.ItemPressRadius))
            .background(if (pressed && enabled) pressedColor else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                onClick = onClick,
            )
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .padding(
                horizontal = GlassPopupDefaults.ItemPaddingHorizontal -
                    GlassPopupDefaults.ItemPressInset,
                vertical = GlassPopupDefaults.ItemPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 选中勾槽常驻，选中/未选文字不跳动。
        Box(
            modifier = Modifier.size(GlassPopupDefaults.ItemTickSize),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Canvas(modifier = Modifier.size(GlassPopupDefaults.ItemTickSize)) {
                    val strokeWidth = size.minDimension * 0.14f
                    val path = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.76f)
                        lineTo(size.width * 0.84f, size.height * 0.26f)
                    }
                    drawPath(
                        path = path,
                        color = resolvedContentColor,
                        style = Stroke(width = strokeWidth),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(GlassPopupDefaults.ItemIconGap))
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedContentColor,
                modifier = Modifier.size(GlassPopupDefaults.ItemIconSize),
            )
            Spacer(modifier = Modifier.width(GlassPopupDefaults.ItemIconGap))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = resolvedContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) {
                        summaryColor
                    } else {
                        summaryColor.copy(alpha = 0.38f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showArrow) {
            Canvas(
                modifier = Modifier
                    .size(GlassPopupDefaults.ItemArrowSize)
                    .graphicsLayer { rotationZ = arrowRotation },
            ) {
                val strokeWidth = size.minDimension * 0.09f
                val path = Path().apply {
                    moveTo(size.width * 0.42f, size.height * 0.32f)
                    lineTo(size.width * 0.62f, size.height * 0.5f)
                    lineTo(size.width * 0.42f, size.height * 0.68f)
                }
                drawPath(
                    path = path,
                    color = resolvedContentColor.copy(alpha = 0.6f),
                    style = Stroke(width = strokeWidth),
                )
            }
        }
    }
}

/** 基础行配色（对位 rc06 BasicComponentColors）。 */
class BasicComponentColors(
    val titleColor: Color,
    val summaryColor: Color,
)

/** 基础行默认（对位 rc06 BasicComponentDefaults，tonal 取色）。 */
object BasicComponentDefaults {
    val InsideMargin: PaddingValues =
        PaddingValues(horizontal = 16.dp, vertical = 12.dp)

    @Composable
    @ReadOnlyComposable
    fun titleColor(): BasicComponentColors = BasicComponentColors(
        titleColor = MaterialTheme.colorScheme.onSurface,
        summaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    @Composable
    @ReadOnlyComposable
    fun summaryColor(): BasicComponentColors = BasicComponentColors(
        titleColor = MaterialTheme.colorScheme.onSurface,
        summaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * 下拉选择行垫片：签名对位 rc06 `GlassDropdownPreference`。
 * 行形态：标题/摘要 + 当前值 + 上下箭头，Role.DropdownList；
 * 点击在根 popup 栈注册锚定菜单（排 dialog 栈之后，抽屉内
 * 下拉亦在抽屉之上），外点消费层挡穿透；打开期间行不可
 * 再点（只开不 toggle）；空选项自动禁用；选中回调并关闭。
 * 无 Scaffold 宿主时退到全屏 Popup 窗口内渲染同一菜单。
 */
@Composable
fun GlassDropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    renderInRootScaffold: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: @Composable (() -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    sizing: GlassPopupSizing = GlassPopupSizing(
        maxWidth = 320.dp,
        maxHeight = 480.dp,
    ),
    visuals: GlassPopupVisuals = GlassPopupDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val expandedState = remember { mutableStateOf(false) }
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChange)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    val rowEnabled = enabled && items.isNotEmpty() && !expandedState.value
    val valueText = items.getOrNull(selectedIndex).orEmpty()

    LaunchedEffect(expandedState.value) {
        currentOnExpandedChange?.invoke(expandedState.value)
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { anchorBounds = it.boundsInWindow() }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    enabled = rowEnabled,
                    onClick = { expandedState.value = true },
                )
                .semantics { role = Role.DropdownList }
                .padding(insideMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (startAction != null) {
                startAction()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) {
                        titleColor.titleColor
                    } else {
                        titleColor.titleColor.copy(alpha = 0.38f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (summary != null) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (enabled) {
                            summaryColor.summaryColor
                        } else {
                            summaryColor.summaryColor.copy(alpha = 0.38f)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (showValue && valueText.isNotEmpty()) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            // 上下箭头（Canvas 自绘，不引图标库）。
            Canvas(modifier = Modifier.size(18.dp)) {
                val color = titleColor.titleColor.copy(
                    alpha = if (enabled) 0.6f else 0.3f,
                )
                val strokeWidth = size.minDimension * 0.11f
                val up = Path().apply {
                    moveTo(size.width * 0.3f, size.height * 0.42f)
                    lineTo(size.width * 0.5f, size.height * 0.26f)
                    lineTo(size.width * 0.7f, size.height * 0.42f)
                }
                val down = Path().apply {
                    moveTo(size.width * 0.3f, size.height * 0.58f)
                    lineTo(size.width * 0.5f, size.height * 0.74f)
                    lineTo(size.width * 0.7f, size.height * 0.58f)
                }
                drawPath(up, color, style = Stroke(width = strokeWidth))
                drawPath(down, color, style = Stroke(width = strokeWidth))
            }
        }
        bottomAction?.invoke()
    }

    val hasHost = LocalRootOverlayHost.current != null ||
        LocalOverlayHost.current != null
    if (hasHost) {
        RegisterOverlay(
            showState = expandedState,
            isPopup = true,
            renderInRootScaffold = renderInRootScaffold,
            enableWindowDim = false,
            enableBackHandler = true,
            enterTransition = null,
            exitTransition = null,
            dimColor = null,
            dimAlpha = null,
            onDismissFinished = null,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                GlassPopup(
                    show = expandedState.value,
                    onDismissRequest = { expandedState.value = false },
                    anchorBounds = anchorBounds,
                    backdrop = backdrop,
                    sizing = sizing,
                    visuals = visuals,
                    cornerRadius = GlassPopupDefaults.DropdownCornerRadius,
                    horizontalAlignment = Alignment.End,
                ) {
                    items.forEachIndexed { index, item ->
                        GlassPopupItem(
                            text = item,
                            selected = index == selectedIndex,
                            onClick = {
                                expandedState.value = false
                                currentOnSelected(index)
                            },
                        )
                    }
                }
            }
        }
    } else if (expandedState.value) {
        Popup(
            onDismissRequest = { expandedState.value = false },
            properties = PopupProperties(
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                clippingEnabled = false,
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                GlassPopup(
                    show = true,
                    onDismissRequest = { expandedState.value = false },
                    anchorBounds = anchorBounds,
                    backdrop = backdrop,
                    sizing = sizing,
                    visuals = visuals,
                    cornerRadius = GlassPopupDefaults.DropdownCornerRadius,
                    horizontalAlignment = Alignment.End,
                ) {
                    items.forEachIndexed { index, item ->
                        GlassPopupItem(
                            text = item,
                            selected = index == selectedIndex,
                            onClick = {
                                expandedState.value = false
                                currentOnSelected(index)
                            },
                        )
                    }
                }
            }
        }
    }
}
