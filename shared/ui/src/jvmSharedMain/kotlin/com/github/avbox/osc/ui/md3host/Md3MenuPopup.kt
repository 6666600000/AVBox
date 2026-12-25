package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.Check
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronRight
import io.github.hlcaptain.symbols.material.rounded.vectors.UnfoldMore
import kotlin.math.roundToInt

/** 弹窗尺寸（紧凑宽档 160-280 按内容、高上限 416、安全边 12、
 * 底部预留 96 躲悬浮底栏）。 */
data class Md3MenuSizing(
    val minWidth: Dp = Md3MenuDefaults.MinWidth,
    val maxWidth: Dp = Md3MenuDefaults.MaxWidth,
    val maxHeight: Dp = Md3MenuDefaults.MaxHeight,
    val safeMargin: Dp = Md3MenuDefaults.SafeMargin,
    // 底部预留（悬浮底栏高 64 + 底距 16 + 安全边）：下方
    // 空间判定扣除此量，靠下行菜单翻上不压底栏。
    val bottomSafeMargin: Dp = Md3MenuDefaults.BottomSafeMargin,
)

/** 弹窗视觉（容器 tonal 实色 surfaceContainer）。 */
class Md3MenuVisuals(
    val style: TonalStyle = TonalDefaults.Style,
    val alpha: Float = 1f,
    val stroke: EdgeStroke? = null,
    val shadow: TonalShadow? = TonalShadows.Regular,
    val material: TonalMaterial? = null,
    val containerColor: Color = Color.Unspecified,
)

/** 弹窗默认（MD3 menu 数值，容器 tonal 实色）。 */
object Md3MenuDefaults {
    // 紧凑宽档：宽 160-280 按最长项内容收拢（旧 min 224
    // 且内容 fillMaxWidth 把面板恒撑到 max 280，短选项
    // 菜单过宽——用户多次指出）、圆角 16、item 高 48、
    // 横距 12、图标间距 12、选中容器 secondaryContainer。
    val MinWidth: Dp = 160.dp
    val MaxWidth: Dp = 280.dp
    val MaxHeight: Dp = 416.dp
    val SafeMargin: Dp = 12.dp
    val BottomSafeMargin: Dp = 96.dp
    // MD3 Expressive 竖菜单：分组面内距 4、项间 2、
    // 组间 8（无分隔线，组间空隙分段）。
    val ContentPaddingVertical: Dp = 4.dp
    val GroupPadding: Dp = 4.dp
    val GroupSpacing: Dp = 8.dp
    val ItemSpacing: Dp = 2.dp
    val CornerRadius: Dp = 16.dp
    val DropdownCornerRadius: Dp = 16.dp
    val ItemMinHeight: Dp = 48.dp
    val ItemPaddingHorizontal: Dp = 12.dp
    val ItemPaddingVertical: Dp = 8.dp
    val ItemIconSize: Dp = 24.dp
    val ItemIconGap: Dp = 12.dp
    // 勾槽收窄（设置27条⑰）：槽/字形 18、勾后距 8，
    // 菜单文字左缘 4+8+18+8=38（旧 44）；图标项距仍 12。
    val ItemTickSize: Dp = 18.dp
    val ItemTickGap: Dp = 8.dp
    val ItemArrowSize: Dp = 20.dp
    val ItemPressInset: Dp = 4.dp
    val ItemPressRadius: Dp = 12.dp
    // 分段圆角内侧档：首项下/末项上/中间项上下均 4，
    // 外侧 12（组面 r16 内缩 pad4 的同心档）。
    val ItemInnerRadius: Dp = 4.dp

    /** 项在组内位置（分段圆角判定）。 */
    fun itemPosition(index: Int, count: Int): Md3MenuItemPosition = when {
        count <= 1 -> Md3MenuItemPosition.Single
        index <= 0 -> Md3MenuItemPosition.First
        index >= count - 1 -> Md3MenuItemPosition.Last
        else -> Md3MenuItemPosition.Middle
    }

    fun itemShape(position: Md3MenuItemPosition): Shape = when (position) {
        Md3MenuItemPosition.Single -> RoundedCornerShape(ItemPressRadius)
        Md3MenuItemPosition.First -> RoundedCornerShape(
            topStart = ItemPressRadius,
            topEnd = ItemPressRadius,
            bottomStart = ItemInnerRadius,
            bottomEnd = ItemInnerRadius,
        )
        Md3MenuItemPosition.Middle -> RoundedCornerShape(ItemInnerRadius)
        Md3MenuItemPosition.Last -> RoundedCornerShape(
            topStart = ItemInnerRadius,
            topEnd = ItemInnerRadius,
            bottomStart = ItemPressRadius,
            bottomEnd = ItemPressRadius,
        )
    }

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = MaterialTheme.colorScheme.surfaceContainer

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    fun visuals(
        style: TonalStyle = TonalDefaults.style(isDarkTheme()),
        alpha: Float = 1f,
        stroke: EdgeStroke? = null,
        shadow: TonalShadow? = TonalShadows.Regular,
        material: TonalMaterial? = material(),
        containerColor: Color = containerColor(),
    ): Md3MenuVisuals = Md3MenuVisuals(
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
    fun maskColor(): Color = Color.Black.copy(alpha = 0.32f)

    @Composable
    @ReadOnlyComposable
    fun shape(cornerRadius: Dp = CornerRadius): Shape = RoundedCornerShape(cornerRadius)
}

/** 菜单项在组内位置（MD3ex 分段圆角）。 */
enum class Md3MenuItemPosition { Single, First, Middle, Last }

/**
 * MD3 Expressive 菜单分组面：surfaceContainer r16、内距 4、
 * 项间 2；多组时组间 8 空隙分段，不用分隔线。分组模式
 * （[Md3MenuPopup] grouped=true）下弹窗外层透明，各组自带
 * 面与阴影；单组菜单由弹窗自动包一层本组件。
 */
@Composable
fun Md3MenuGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerColor = Md3MenuDefaults.containerColor()
    val shape = RoundedCornerShape(Md3MenuDefaults.CornerRadius)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = (TonalShadows.Regular.radius / 8f).coerceIn(0f, 12f).dp,
                shape = shape,
                clip = false,
            )
            .clip(shape)
            .background(containerColor)
            .padding(Md3MenuDefaults.GroupPadding),
        verticalArrangement = Arrangement.spacedBy(Md3MenuDefaults.ItemSpacing),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColorOn(containerColor),
        ) {
            content()
        }
    }
}

/**
 * 锚定弹窗垫片：签名对位存量 `Md3MenuPopup` 调用（BoxScope 接收者），
 * 语义对位 material3 DropdownMenu——锚点下方展开、下方放不下
 * 且上方更宽敞时翻上、安全边距钳制、全屏外点消费关闭、
 * 内容超高纵滚、tonal 实色容器。返回键由宿主承接
 * （AnchoredMenu 只启用栈顶菜单 handler）。无 mask：
 * 外点关闭由本层消费层承担，不穿透下层抽屉/页面。
 */
@Composable
fun BoxScope.Md3MenuPopup(
    show: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect,
    modifier: Modifier = Modifier,
    sizing: Md3MenuSizing = Md3MenuSizing(),
    visuals: Md3MenuVisuals = Md3MenuDefaults.visuals(),
    cornerRadius: Dp = Md3MenuDefaults.CornerRadius,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    contentPadding: PaddingValues =
        PaddingValues(vertical = Md3MenuDefaults.ContentPaddingVertical),
    // 分组模式：外层透明无面，content 自行放 Md3MenuGroup
    // 多组（组间 8）；false 时 content 自动包单组面。
    grouped: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    var boxPosition by remember { mutableStateOf(Offset.Zero) }
    // 入场动画真播：animateFloatAsState 首帧初值=终值，
    // 菜单只在展开时才组合，progress 生来 1、从不播入场
    // （用户指出无弹出动画）。Animatable 恒从 0 起，
    // show 翻转驱动 scale/fade/位移 morph。
    // spec 分工（M3）：scale/位移走 spatial，alpha 走
    // effects（无过冲），不再单 progress 弹簧串全部属性；
    // 退场 fast 档。几何 0.88/10dp 为用户已确认动图口径。
    val spatialAnim = remember { Animatable(0f) }
    val fadeAnim = remember { Animatable(0f) }
    LaunchedEffect(show) {
        val target = if (show) 1f else 0f
        launch {
            spatialAnim.animateTo(
                targetValue = target,
                animationSpec = Md3Motion.popupMorph(entering = show),
            )
        }
        fadeAnim.animateTo(
            targetValue = target,
            animationSpec = Md3Motion.popupMorphFade(entering = show),
        )
    }
    val progress = spatialAnim.value
    val fadeProgress = fadeAnim.value
    if (!show && progress <= 0.01f && fadeProgress <= 0.01f) return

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
            val bottomSafePx = with(density) { sizing.bottomSafeMargin.toPx() }
            val spaceBelow = boxHeightPx - anchorBottom - bottomSafePx
            val spaceAbove = anchorTop - safeMarginPx
            // 按实高翻（设置27条⑯）：已测得面板实高时以实高
            // 判定下方是否放得下（3 项小菜单不再按 maxHeight
            // 416 误翻上）；首开未测时保守按 maxHeight，首帧
            // 隐藏（见 measuredShow），测得后同帧重排再显。
            var panelWidthPx by remember { mutableStateOf(0f) }
            var panelHeightPx by remember { mutableStateOf(0f) }
            var measuredShow by remember { mutableStateOf<Boolean?>(null) }
            val effectiveHeightPx = if (panelHeightPx > 0f) {
                minOf(panelHeightPx, maxHeightPx)
            } else {
                maxHeightPx
            }
            val placeBelow = spaceBelow >= effectiveHeightPx ||
                spaceBelow >= spaceAbove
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
            val menuScrollState = rememberScrollState()
            val slidePx = with(density) { 10.dp.toPx() }
            Column(
                modifier = modifier
                    .offset {
                        IntOffset(targetX.roundToInt(), targetY.roundToInt())
                    }
                    .onGloballyPositioned {
                        panelWidthPx = it.size.width.toFloat()
                        panelHeightPx = it.size.height.toFloat()
                        measuredShow = show
                    }
                    // 按内容收宽（同 M3 DropdownMenu 接法）：
                    // 面板宽=最长项固有宽钳在 [minWidth,
                    // maxWidth]，不再被项 fillMaxWidth 撑满
                    // maxWidth。长项/长摘要仍至上限省略。
                    .width(IntrinsicSize.Max)
                    .widthIn(min = sizing.minWidth, max = sizing.maxWidth)
                    .heightIn(max = panelMaxHeight)
                    .graphicsLayer {
                        val scale = 0.88f + 0.12f * progress
                        scaleX = scale
                        scaleY = scale
                        // 朝锚点滑入：下开自上 10dp 落下、上开
                        // 自下 10dp 升起，与 scale/fade 同 morph。
                        translationY = (1f - progress) *
                            (if (placeBelow) -slidePx else slidePx)
                        // 首帧藏（⑯）：本次展开尚未测得实尺寸前
                        // alpha=0，避免宽高为 0/旧值时在锚点角
                        // 闪一帧错位面板；退场（show=false）不藏。
                        val measured = !show || measuredShow == true
                        alpha = if (measured) {
                            (fadeProgress * visuals.alpha).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        transformOrigin = TransformOrigin(
                            originX,
                            if (placeBelow) 0f else 1f,
                        )
                    }
                    .then(
                        if (!grouped && visuals.shadow != null) {
                            Modifier.shadow(
                                elevation = (visuals.shadow.radius / 8f).coerceIn(0f, 12f).dp,
                                shape = shape,
                                clip = false,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .then(
                        if (grouped) {
                            Modifier
                        } else {
                            Modifier.clip(shape).background(containerColor)
                        },
                    )
                    .pointerInput(Unit) {
                        detectTapGestures { /* 面板本体消费 */ }
                    }
                    .verticalScroll(menuScrollState)
                    .drawWithContent {
                        drawContent()
                        // 渐隐宿主统一（弹窗批3）：菜单可滚时底
                        // 渐隐，终点取容器色，滚到底消失。
                        if (menuScrollState.canScrollForward) {
                            val fadeH = 36.dp.toPx()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, containerColor),
                                    startY = size.height - fadeH,
                                    endY = size.height,
                                ),
                                topLeft = Offset(0f, size.height - fadeH),
                                size = Size(size.width, fadeH),
                            )
                        }
                    }
                    .padding(if (grouped) PaddingValues(0.dp) else contentPadding),
                verticalArrangement = Arrangement.spacedBy(
                    if (grouped) {
                        Md3MenuDefaults.GroupSpacing
                    } else {
                        Md3MenuDefaults.ItemSpacing
                    },
                ),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides contentColorOn(containerColor),
                ) {
                    if (grouped) {
                        content()
                    } else {
                        // 单组菜单同分组面形态：内距 4/项间 2，
                        // 只是面由外层容器承接、不再套一层。
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Md3MenuDefaults.GroupPadding),
                            verticalArrangement = Arrangement.spacedBy(
                                Md3MenuDefaults.ItemSpacing,
                            ),
                        ) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * 弹窗菜单项垫片：签名对位存量 `Md3MenuItem` 调用，
 * material3 DropdownMenuItem 语义（Role 语义、选中勾、
 * 按压色、禁用置灰、summary 副行、箭头槽）。
 */
@Composable
fun Md3MenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    showArrow: Boolean = false,
    arrowRotation: Float = 0f,
    // 组内位置（MD3ex 分段圆角）；列表调用传
    // Md3MenuDefaults.itemPosition(index, count)。
    position: Md3MenuItemPosition = Md3MenuItemPosition.Single,
    contentColor: Color = LocalContentColor.current,
    summaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    // 选中深字（MD3ex 图）：选中靠 secondaryContainer 面+
    // 勾，文字走 onSurface 深字，不再蓝字叠蓝底蓝勾。
    selectedContentColor: Color = MaterialTheme.colorScheme.onSurface,
    pressedColor: Color = Md3MenuDefaults.itemPressedColor(),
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
            .heightIn(min = Md3MenuDefaults.ItemMinHeight)
            .clip(Md3MenuDefaults.itemShape(position))
            .background(
                when {
                    selected && enabled ->
                        MaterialTheme.colorScheme.secondaryContainer
                    pressed && enabled -> pressedColor
                    else -> Color.Transparent
                },
            )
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
                horizontal = Md3MenuDefaults.ItemPaddingHorizontal -
                    Md3MenuDefaults.ItemPressInset,
                vertical = Md3MenuDefaults.ItemPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 前导槽常驻单列：选中勾占槽，未选图标占同一槽
        // （图标不再叠加第二列双缩进），文字左缘恒
        // 组pad4+项pad8+槽18+距8=38，带图标行与勾选行齐平。
        Box(
            modifier = Modifier.size(Md3MenuDefaults.ItemTickSize),
            contentAlignment = Alignment.Center,
        ) {
            when {
                selected -> Icon(
                    imageVector = Icons.Rounded.Filled.Check,
                    contentDescription = null,
                    tint = resolvedContentColor,
                    modifier = Modifier.size(Md3MenuDefaults.ItemTickSize),
                )
                icon != null -> Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = resolvedContentColor,
                    modifier = Modifier.size(Md3MenuDefaults.ItemArrowSize),
                )
            }
        }
        Spacer(modifier = Modifier.width(Md3MenuDefaults.ItemTickGap))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = resolvedContentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (summary != null) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) {
                        summaryColor
                    } else {
                        summaryColor.copy(alpha = 0.38f)
                    },
                    // 摘要单行中间省略：长 URL 保头尾
                    // （host 与文件名），不折孤字撑高行。
                    maxLines = 1,
                    overflow = TextOverflow.MiddleEllipsis,
                )
            }
        }
        if (showArrow) {
            Icon(
                imageVector = Icons.Rounded.Filled.ChevronRight,
                contentDescription = null,
                // 次级灰收敛（⑳⑥）：箭头同摘要 onSurfaceVariant，
                // 不再主色 60% alpha 另起一档灰；禁用同档 38%。
                tint = if (enabled) summaryColor else summaryColor.copy(alpha = 0.38f),
                modifier = Modifier
                    .size(Md3MenuDefaults.ItemArrowSize)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }
    }
}

/** 基础行配色（标题/摘要色）。 */
class BasicComponentColors(
    val titleColor: Color,
    val summaryColor: Color,
)

/** 基础行默认（insideMargin 16/8 同 md3 BasicComponent）。 */
object BasicComponentDefaults {
    // 同 md3 BasicComponent InsideMargin（16,8）：下拉行与
    // 普通设置行同几何（设置27条①，旧纵 12 使行高 +8）。
    val InsideMargin: PaddingValues =
        PaddingValues(horizontal = 16.dp, vertical = 8.dp)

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
 * 下拉选择行垫片：签名对位存量 `Md3DropdownPreference` 调用。
 * 行形态同 md3 BasicComponent 几何（最小高无摘要 56/
 * 有摘要 64、insideMargin 16/8、start/end 间距 16、标题
 * bodyLarge Medium、摘要 13/18 最多 2 行、徽章行标题 x72）：
 * 标题/摘要 + 当前值（值→箭头 8）+ 上下箭头，Role.DropdownList；
 * 点击在根 popup 栈注册锚定菜单（排 dialog 栈之后，抽屉内
 * 下拉亦在抽屉之上），外点消费层挡穿透；打开期间行不可
 * 再点（只开不 toggle）；空选项自动禁用；选中回调并关闭。
 * 无 Scaffold 宿主时退到全屏 Popup 窗口内渲染同一菜单。
 */
@Composable
fun Md3DropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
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
    // 与 AnchoredMenu 回退路径同 sizing（宽 160-280 按内容、
    // 高上限 416），两路径菜单尺寸一致（⑯，旧 480 独一份）。
    sizing: Md3MenuSizing = Md3MenuSizing(),
    visuals: Md3MenuVisuals = Md3MenuDefaults.visuals(),
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val expandedState = remember { mutableStateOf(false) }
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChange)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    val rowEnabled = enabled && items.isNotEmpty()
    val valueText = items.getOrNull(selectedIndex).orEmpty()

    LaunchedEffect(expandedState.value) {
        currentOnExpandedChange?.invoke(expandedState.value)
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 同 BasicComponent 最小高：无摘要 56/有摘要 64（①）。
                .heightIn(min = if (summary != null) 64.dp else 56.dp)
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
                // 同 BasicComponent start 间距 16：徽章行标题
                // 左缘 16+40+16=72 与普通行对列（①，旧 12 为 68）。
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    // 同 BasicComponent 标题 bodyLarge Medium（①）。
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    // 空选项亦置灰（⑭）：色档读 rowEnabled 非 enabled。
                    color = if (rowEnabled) {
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
                        // 同 BasicComponent 摘要 13/18、最多 2 行（①②）。
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = if (rowEnabled) {
                            summaryColor.summaryColor
                        } else {
                            summaryColor.summaryColor.copy(alpha = 0.38f)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            // 同 BasicComponent end 间距 16（正文→值区），
            // 值→箭头 8 同回退行（①，旧 0/4）。
            Spacer(modifier = Modifier.width(16.dp))
            if (showValue && valueText.isNotEmpty()) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (rowEnabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            // 上下箭头：Material Symbols 库 UnfoldMore 24dp，
            // 与跳转 chevron 同盒宽同色档、右缘对齐。
            Icon(
                imageVector = Icons.Rounded.Filled.UnfoldMore,
                contentDescription = null,
                // 次级灰收敛（⑳⑥）：箭头同值区 onSurfaceVariant，
                // 禁用/空选项 38%（旧标题色 60%/30% 两档灰）。
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (rowEnabled) 1f else 0.38f,
                ),
                modifier = Modifier.size(24.dp),
            )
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
                Md3MenuPopup(
                    show = expandedState.value,
                    onDismissRequest = { expandedState.value = false },
                    anchorBounds = anchorBounds,
                    sizing = sizing,
                    visuals = visuals,
                    cornerRadius = Md3MenuDefaults.DropdownCornerRadius,
                    horizontalAlignment = Alignment.End,
                ) {
                    items.forEachIndexed { index, item ->
                        Md3MenuItem(
                            text = item,
                            selected = index == selectedIndex,
                            position = Md3MenuDefaults.itemPosition(index, items.size),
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
                Md3MenuPopup(
                    show = true,
                    onDismissRequest = { expandedState.value = false },
                    anchorBounds = anchorBounds,
                    sizing = sizing,
                    visuals = visuals,
                    cornerRadius = Md3MenuDefaults.DropdownCornerRadius,
                    horizontalAlignment = Alignment.End,
                ) {
                    items.forEachIndexed { index, item ->
                        Md3MenuItem(
                            text = item,
                            selected = index == selectedIndex,
                            position = Md3MenuDefaults.itemPosition(index, items.size),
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
