package com.github.avbox.osc.ui.components

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.github.avbox.osc.ui.platform.playerSheetEndMaxWidth
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 弹窗/抽屉宿主（Miuix 化第 2 项）。
 *
 * BOTTOM / CENTER 改走 Miuix 官方 window 级宿主
 * [WindowBottomSheet] / [WindowDialog]（0.9.5-rc06）：滑入/缩放动画、
 * scrim、拖拽关闭、嵌套滚动、预测返回、IME/导航栏 insets 全部由
 * 官方 [top.yukonga.miuix.kmp.layout.BottomSheetContentLayout] /
 * DialogContentLayout 承担，本文件不再自研这部分机制。
 *
 * 选 window 级而非 Overlay 级的原因：OverlayBottomSheet/OverlayDialog
 * 必须挂在 Miuix Scaffold 的 MiuixPopupHost 上，而现有调用上下文里有
 * 无宿主的（播放设置路由、AppUpdater 自建 Dialog 窗口），且页面内
 * EdgeToEdgeTopBar 的 Scaffold 以 popupHost={} 关闭了宿主、会成为
 * root Scaffold 把 Overlay 注册吞掉。window 级宿主不依赖 Scaffold，
 * 在全部现有上下文里机制等价，且天然位于视频 SurfaceView 之上、
 * 不采样 backdrop（backgroundColor 恒为不透明色）。
 *
 * 保留自研的只有两块官方没有的机制：
 * 1. 单槽互斥宿主 [SheetHostState]：同一时刻只渲染一个请求，外部
 *    移除/程序关闭先播退场动画再回调，[LocalSheetDismissThen] 的
 *    「动画后执行」语义靠官方 onDismissFinished 落地。
 * 2. END 右侧抽屉：官方只有底部抽屉与居中/底附着对话框，没有
 *    右侧滑入形态，保留最小自研实现（[EndDrawerOverlay]）。
 */

val LocalSheetSlideFromEnd = staticCompositionLocalOf { false }

@Composable
fun AVBoxBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    headerContent: (@Composable () -> Unit)? = null,
    slideFromEnd: Boolean = LocalSheetSlideFromEnd.current,
    endMaxWidth: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    OverlayRequest(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        containerColor = containerColor,
        isScrollable = isScrollable,
        headerContent = headerContent,
        variant = if (slideFromEnd) SheetVariant.END else SheetVariant.BOTTOM,
        endMaxWidth = endMaxWidth,
        content = content,
    )
}

@Composable
fun OverlayRequest(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    headerContent: (@Composable () -> Unit)? = null,
    variant: SheetVariant = SheetVariant.BOTTOM,
    dismissible: Boolean = true,
    endMaxWidth: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedEndMaxWidth = resolveEndMaxWidth(endMaxWidth)
    // 无上层宿主时（播放设置路由、AppUpdater 窗口）本地建一个单槽
    // 宿主，关闭动画/回调语义与有宿主时完全一致；window 级官方
    // 组件不要求 Scaffold 祖先，本地宿主可直接渲染。
    val parentHost = LocalSheetHost.current
    val localHost = remember { SheetHostState() }
    val host = parentHost ?: localHost
    val id = remember { Any() }
    SideEffect {
        host.submit(
            SheetRequest(
                id, onDismissRequest, modifier, title, containerColor, isScrollable, headerContent, variant,
                dismissible, resolvedEndMaxWidth, content,
            ),
        )
    }
    DisposableEffect(id) {
        onDispose { host.clear(id) }
    }
    if (parentHost == null) {
        CompositionLocalProvider(LocalSheetHost provides host) {
            SheetHost(host)
        }
    }
}

@Composable
private fun resolveEndMaxWidth(explicit: Dp): Dp = when {
    explicit.isSpecified -> explicit
    LocalPlayerSheetStyle.current -> playerSheetEndMaxWidth()
    else -> SheetMaxWidth
}

@Composable
fun AVBoxOptionSheet(
    onDismissRequest: () -> Unit,
    title: String?,
    options: List<String>,
    selected: String?,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit,
) {
    AVBoxBottomSheet(
        onDismissRequest = onDismissRequest,
        title = title,
        containerColor = MiuixTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        var accepted by remember { mutableStateOf(false) }
        SettingsGroup(
            title = null,
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            options.forEachIndexed { index, option ->
                SettingsCard(
                    position = optionCardPosition(index, options.size),
                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                ) {
                    SettingsOptionRow(
                        title = option,
                        selected = option == selected,
                        onClick = {
                            if (!accepted) {
                                accepted = true
                                onSelect(option)
                                dismissAnimated()
                            }
                        },
                    )
                }
            }
        }
    }
}

fun optionCardPosition(index: Int, size: Int): SettingsCardPosition = when {
    size <= 1 -> SettingsCardPosition.SINGLE
    index == 0 -> SettingsCardPosition.FIRST
    index == size - 1 -> SettingsCardPosition.LAST
    else -> SettingsCardPosition.MIDDLE
}

private val SheetMaxWidth = 640.dp

val LocalPlayerSheetStyle = staticCompositionLocalOf { false }

const val SheetHeightFraction = 0.6f

private const val SheetMaxHeightFraction = 0.9f

private const val SHEET_END_WIDTH_FRACTION = 0.45f

private val DialogMinWidth = 280.dp
// 官方 DialogDefaults.MaxWidth=420dp；存量宽对话框（更新说明等）
// 按 560dp 设计，保留并在此标注与官方的取舍。
private val DialogMaxWidth = 560.dp

private const val SHEET_DRAG_DISMISS_FRACTION = 0.25f
private const val SHEET_DRAG_DISMISS_VELOCITY = 1400f

enum class SheetVariant { BOTTOM, CENTER, END }

class SheetRequest(
    val id: Any,
    val onDismissRequest: () -> Unit,
    val modifier: Modifier,
    val title: String?,
    val containerColor: Color?,
    val isScrollable: Boolean,
    val headerContent: (@Composable () -> Unit)?,
    val variant: SheetVariant,
    val dismissible: Boolean,
    val endMaxWidth: Dp,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * 单槽互斥宿主状态机。同一时刻只保留一个 [request]；关闭分三条路：
 * - 用户关闭（scrim/返回/拖拽/[LocalSheetDismiss]）：[requestDismiss]
 *   置 closing 播退场动画，动画结束 [finish] 后才回调 onDismissRequest；
 * - [LocalSheetDismissThen]：[dismissThen] 动画结束后执行 action，
 *   不回调 onDismissRequest（action 负责移除调用方，与旧宿主一致）；
 * - 调用方外部移除：[clear] 先播退场动画再丢弃，不回调。
 * 不可关闭（dismissible=false）时用户关闭只回调 onDismissRequest
 * 不关面板，外部移除立即丢弃（旧宿主语义）。
 */
@Stable
class SheetHostState {
    private val panelCollapseState = mutableFloatStateOf(1f)

    var request by mutableStateOf<SheetRequest?>(null)
        private set

    var closing by mutableStateOf(false)
        private set

    private var pendingNotify = false
    private var pendingAfter: (() -> Unit)? = null

    val panelCollapse: State<Float> get() = panelCollapseState

    fun submit(newRequest: SheetRequest) {
        val current = request
        if (current?.id === newRequest.id) {
            // 同一请求的重组更新：只换内容，不打断正在播的退场动画。
            request = newRequest
            return
        }
        // 新请求顶替旧请求（单槽互斥）：旧退场回调作废，调用方已
        // 自行处理状态切换，不再补发旧 onDismissRequest。
        request = newRequest
        closing = false
        pendingNotify = false
        pendingAfter = null
        panelCollapseState.floatValue = 1f
    }

    /** 调用方组合移除（外部关闭）。 */
    fun clear(id: Any) {
        val current = request ?: return
        if (current.id !== id) return
        if (closing) return
        if (current.dismissible) {
            closing = true
            pendingNotify = false
            pendingAfter = null
        } else {
            drop()
        }
    }

    /** 用户请求关闭：scrim 点击、返回键、手势、LocalSheetDismiss。 */
    fun requestDismiss(id: Any) {
        val current = request ?: return
        if (current.id !== id || closing) return
        if (!current.dismissible) {
            current.onDismissRequest()
            return
        }
        closing = true
        pendingNotify = true
        pendingAfter = null
    }

    /** 退场动画结束后执行 [action]（LocalSheetDismissThen）。 */
    fun dismissThen(id: Any, action: () -> Unit) {
        val current = request ?: return
        if (current.id !== id || closing) return
        closing = true
        pendingNotify = false
        pendingAfter = action
    }

    /** 退场动画完成（官方 onDismissFinished / END 抽屉动画结束）。 */
    fun finish(id: Any) {
        val current = request ?: return
        if (current.id !== id) return
        val notify = pendingNotify
        val after = pendingAfter
        drop()
        if (notify) current.onDismissRequest()
        after?.invoke()
    }

    private fun drop() {
        request = null
        closing = false
        pendingNotify = false
        pendingAfter = null
        panelCollapseState.floatValue = 1f
    }

    internal fun updatePanelCollapse(value: Float) {
        // 负向断言：请求已 drop 后，snapshotFlow 里迟到的动画值
        // 不得把 panelCollapse 从 1 写回 <1，否则面板已消失但
        // OverlayBlurBox 整页模糊残留（首页两按钮 bug）。
        if (request == null) return
        panelCollapseState.floatValue = value.coerceIn(0f, 1f)
    }
}

val LocalSheetHost = staticCompositionLocalOf<SheetHostState?> { null }

val LocalSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun SheetHost(state: SheetHostState) {
    val req = state.request
    // 背景模糊半径随面板开合渐变：官方宿主不暴露动画进度，
    // BOTTOM/CENTER 在此以旧面板 spec 同步驱动 panelCollapse；
    // END 抽屉由其自身 collapse 直接喂入。
    val blurCollapse = remember { Animatable(1f) }
    val panelSpec = motionSpatialSpec<Float>()
    LaunchedEffect(req?.id, req?.variant, state.closing) {
        if (req == null || req.variant == SheetVariant.END) {
            // 无请求/END 自驱时把 BOTTOM/CENTER 的模糊动画值复位，
            // 避免下一次打开先收到上一轮残留的 <1 迟到值。
            if (blurCollapse.value != 1f) blurCollapse.snapTo(1f)
            return@LaunchedEffect
        }
        blurCollapse.animateTo(if (state.closing) 1f else 0f, panelSpec)
    }
    LaunchedEffect(blurCollapse) {
        snapshotFlow { blurCollapse.value }.collect { value ->
            val current = state.request
            if (current != null && current.variant != SheetVariant.END) {
                state.updatePanelCollapse(value)
            }
        }
    }
    if (req == null) return
    key(req.id) {
        when (req.variant) {
            SheetVariant.BOTTOM -> OfficialBottomSheet(state, req)
            SheetVariant.CENTER -> OfficialDialog(state, req)
            SheetVariant.END -> EndDrawerOverlay(state, req)
        }
    }
}

@Composable
fun SheetHostScaffold(content: @Composable () -> Unit) {
    val host = remember { SheetHostState() }
    val blurSuppression = remember { OverlayBlurSuppressionState() }
    CompositionLocalProvider(
        LocalSheetHost provides host,
        LocalOverlayBlurSuppression provides blurSuppression,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            OverlayBlurBox(panelCollapse = host.panelCollapse) {
                content()
            }
            SheetHost(host)
        }
    }
}

/**
 * 官方 WindowBottomSheet/WindowDialog 的正常用法是常驻组合、
 * show 由 false→true 触发入场；本宿主是请求出现才挂载，若首帧
 * 直接 show=true，官方内部 visible/slide 状态可能停在未入场态，
 * 表现为只有宿主背景模糊、面板不出现。故挂载首帧先 show=false，
 * 下一帧再置 true，复刻官方示例的开关时序。
 *
 * 同时给退场加看门狗：closing 后若官方 onDismissFinished 迟迟
 * 不回调（入场未完成就关闭等），900ms 后强制 finish，避免请求
 * 与 panelCollapse 永久残留、整页模糊不恢复。正常退场远快于此，
 * finish 先到会移除组合并取消看门狗。
 */
@Composable
private fun rememberOfficialSheetShow(state: SheetHostState, req: SheetRequest): Boolean {
    var entered by remember(req.id) { mutableStateOf(false) }
    LaunchedEffect(req.id) { entered = true }
    LaunchedEffect(state.closing, entered) {
        if (!state.closing) return@LaunchedEffect
        if (!entered) {
            state.finish(req.id)
            return@LaunchedEffect
        }
        delay(900L)
        if (state.request?.id === req.id && state.closing) {
            state.finish(req.id)
        }
    }
    return entered && !state.closing
}

@Composable
private fun OfficialBottomSheet(state: SheetHostState, req: SheetRequest) {
    val windowHeight = LocalWindowInfo.current.containerDpSize.height
    WindowBottomSheet(
        show = rememberOfficialSheetShow(state, req),
        // 调用方 modifier 先行（fillMaxHeight 分数以全窗为基准，
        // 与旧宿主一致），再叠 90% 窗高上限。
        modifier = req.modifier.heightIn(max = windowHeight * SheetMaxHeightFraction),
        title = req.title,
        // 恒不透明：弹窗可能叠在播放页 SurfaceView 之上，
        // 永不采样 backdrop（视频不在录制层内，采样只会得到黑/空）。
        backgroundColor = req.containerColor ?: MiuixTheme.colorScheme.surfaceContainer,
        sheetMaxWidth = BottomSheetDefaults.maxWidth,
        onDismissRequest = { state.requestDismiss(req.id) },
        onDismissFinished = { state.finish(req.id) },
        // 官方宿主边距：insideMargin 默认 DpSize(24.dp, 0.dp)，
        // 内容不再自带横向边距（存量调用点同步去 16/20dp）。
        insideMargin = BottomSheetDefaults.insideMargin,
        outsideMargin = BottomSheetDefaults.outsideMargin,
        allowDismiss = req.dismissible,
    ) {
        SheetRequestContent(state, req, includeHeader = true)
    }
}

@Composable
private fun OfficialDialog(state: SheetHostState, req: SheetRequest) {
    WindowDialog(
        show = rememberOfficialSheetShow(state, req),
        modifier = Modifier.widthIn(min = DialogMinWidth).then(req.modifier),
        // 标题/正文/按钮由 AVBoxAlertDialog 内容自绘，官方 title/
        // summary 槽位不启用，避免与存量内容双份排版。
        backgroundColor = req.containerColor ?: MiuixTheme.colorScheme.surfaceContainer,
        onDismissRequest = { state.requestDismiss(req.id) },
        onDismissFinished = { state.finish(req.id) },
        // 官方宿主边距：insideMargin DpSize(24.dp, 24.dp)、
        // outsideMargin DpSize(12.dp, 12.dp)，内容不再自带边距。
        outsideMargin = DialogDefaults.outsideMargin,
        insideMargin = DialogDefaults.insideMargin,
        maxWidth = DialogMaxWidth,
        // 旧宿主恒居中缩放；官方默认小屏底附着滑入。强制居中
        // 形态保持机制等价，不借宿主迁移改对话框形态。
        largeScreen = true,
        cornerRadius = DialogDefaults.CornerRadius,
    ) {
        SheetRequestContent(state, req, includeHeader = false)
    }
}

/**
 * 请求内容包装：喂 LocalSheetDismiss/LocalSheetDismissThen 与
 * Miuix LocalContentColor，headerContent 固定在滚动区
 * 之上（旧宿主 header 不随内容滚动），isScrollable 时内容区
 * 独立纵滚（与旧宿主一致，LazyColumn 调用点均传 false）。
 */
@Composable
private fun SheetRequestContent(state: SheetHostState, req: SheetRequest, includeHeader: Boolean) {
    // WindowDialog 无 allowDismiss 参数：不可关闭时官方预测返回
    // 手势完成后若 show 保持 true，面板缩放/变暗进度不会复位。
    // 内容内后注册的 BackHandler 先于官方 NavigationBackHandler
    // 消费返回，只回调不关面板（旧宿主语义）；真机手势待验证。
    if (req.variant == SheetVariant.CENTER && !req.dismissible) {
        PlatformBackHandler { req.onDismissRequest() }
    }
    CompositionLocalProvider(
        LocalSheetDismiss provides { state.requestDismiss(req.id) },
        LocalSheetDismissThen provides { action: () -> Unit -> state.dismissThen(req.id, action) },
        LocalContentColor provides MiuixTheme.colorScheme.onSurface,
    ) {
        Column {
            if (includeHeader) {
                req.headerContent?.invoke()
            }
            if (req.isScrollable) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    content = req.content,
                )
            } else {
                Column(modifier = Modifier.weight(1f, fill = false), content = req.content)
            }
        }
    }
}

/**
 * END 右侧抽屉（官方无此形态，保留的最小自研）：右侧滑入、
 * 全高、横向拖拽关闭、scrim、返回键、背景模糊进度喂入。
 * 表面仍走 miuix-glass popup 官方 visuals 的不透明回退。
 */
@Composable
private fun EndDrawerOverlay(state: SheetHostState, req: SheetRequest) {
    val scope = rememberCoroutineScope()
    val collapse = remember { Animatable(1f) }
    val latestState by rememberUpdatedState(state)
    LaunchedEffect(Unit) {
        snapshotFlow { collapse.value }.collect { latestState.updatePanelCollapse(it) }
    }
    var entered by remember { mutableStateOf(false) }
    val panelSpec = motionSpatialSpec<Float>()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        collapse.animateTo(0f, panelSpec)
        entered = true
    }

    LaunchedEffect(state.closing) {
        if (!state.closing) return@LaunchedEffect
        focusManager.clearFocus(force = true)
        keyboard?.hide()
        collapse.animateTo(1f, panelSpec)
        state.finish(req.id)
    }

    PlatformBackHandler(enabled = entered) { state.requestDismiss(req.id) }

    var panelWidthPx by remember { mutableIntStateOf(0) }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val panelMaxWidth = minOf(req.endMaxWidth, maxWidth * SHEET_END_WIDTH_FRACTION)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = (1f - collapse.value).coerceIn(0f, 1f) }
                .background(MiuixTheme.colorScheme.windowDimming)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.any { it.positionChanged() }) {
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
                .clickable(
                    enabled = entered,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { state.requestDismiss(req.id) },
                ),
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            val sheetRadius = BottomSheetDefaults.cornerRadius
            val sheetShape = RoundedCornerShape(topStart = sheetRadius, bottomStart = sheetRadius)
            val fallbackColor = req.containerColor ?: MiuixTheme.colorScheme.surfaceContainer
            // miuix-glass popup 官方 visuals（alpha=1）；抽屉叠在
            // 播放页 SurfaceView 之上，永不采样 backdrop，走官方
            // 不透明回退 surfaceContainer，描边/阴影保留。
            val glass = glassSurface(
                backdrop = null,
                visuals = GlassPopupDefaults.visuals(alpha = 1f, containerColor = fallbackColor),
                cornerRadius = sheetRadius,
            )(sheetShape)
            Box(
                modifier = Modifier
                    .widthIn(max = panelMaxWidth)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .then(req.modifier)
                    .graphicsLayer {
                        translationX = collapse.value.coerceIn(0f, 1f) * size.width
                    }
                    .onGloballyPositioned { panelWidthPx = it.size.width }
                    .then(glass),
            ) {
                CompositionLocalProvider(
                    LocalSheetDismiss provides { state.requestDismiss(req.id) },
                    LocalSheetDismissThen provides { action: () -> Unit -> state.dismissThen(req.id, action) },
                    LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                            ) {
                    Column(modifier = Modifier.clip(sheetShape)) {
                        Column(
                            modifier = Modifier.draggable(
                                state = sheetDragState(collapse, entered, panelWidthPx),
                                orientation = Orientation.Horizontal,
                                onDragStopped = { velocity ->
                                    val dismiss = collapse.value > SHEET_DRAG_DISMISS_FRACTION ||
                                        velocity > SHEET_DRAG_DISMISS_VELOCITY
                                    if (dismiss) {
                                        state.requestDismiss(req.id)
                                    } else {
                                        scope.launch { collapse.animateTo(0f, panelSpec) }
                                    }
                                },
                            ),
                        ) {
                            req.headerContent?.let { header ->
                                Box(modifier = Modifier.padding(top = 16.dp)) { header() }
                            }
                            req.title?.let {
                                Text(
                                    text = it,
                                    style = MiuixTheme.textStyles.title4,
                                    color = MiuixTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(
                                        start = 24.dp,
                                        end = 24.dp,
                                        top = 16.dp,
                                        bottom = 8.dp,
                                    ),
                                )
                            }
                        }
                        if (req.isScrollable) {
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState()),
                                content = req.content,
                            )
                        } else {
                            Column(modifier = Modifier.weight(1f, fill = false), content = req.content)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun sheetDragState(
    collapse: Animatable<Float, *>,
    entered: Boolean,
    panelSpanPx: Int,
): DraggableState {
    val scope = rememberCoroutineScope()
    return rememberDraggableState { delta ->
        if (entered && panelSpanPx > 0) {
            scope.launch {
                collapse.snapTo(
                    (collapse.value + delta / panelSpanPx).coerceIn(0f, 1f),
                )
            }
        }
    }
}
