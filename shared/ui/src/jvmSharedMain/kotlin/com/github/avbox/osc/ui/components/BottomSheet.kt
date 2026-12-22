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
import androidx.compose.foundation.layout.WindowInsets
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
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 弹窗/抽屉宿主（Miuix 化第 2 项，玻璃全改 A 组）。
 *
 * BOTTOM / CENTER 走官方 miuix-glass [GlassBottomSheet] /
 * [GlassDialog]（0.9.5-rc06）：dialogGlass 60dp 材质（Defaults
 * 内含 dynamicGlassMaterial 染色 α0.72，该函数为 internal，
 * 只能经 Defaults 间接取）、描边按官方档位（底抽屉 Middle、
 * 对话框 Small）、黑 20% Scrim
 * （GlassDialogDefaults.ScrimColor）、SheetMotion/DialogMotion
 * .Glass、拖拽关闭、嵌套滚动、预测返回、IME/导航栏 insets
 * 全由官方承担。遮罩只留官方 dim/Scrim，自研整页模糊
 * （OverlayBlurBox）已停用，不再双重遮罩。
 *
 * Glass* 为 Scaffold-hosted Overlay：必须有 Miuix Scaffold 的
 * MiuixPopupHost 承接。存量页面 Scaffold 以 popupHost={} 关闭
 * 宿主、且有无宿主上下文（播放设置路由、AppUpdater 窗口），
 * 故 SheetHost 自带一个透明全屏 Scaffold 作专用宿主并以
 * renderInRootScaffold=false 注册到它自身，不依赖祖先 Scaffold
 * （首页 MainScreen 的 SheetHost 同理，展开必有面板）。
 *
 * backdrop 在请求发起点捕获：页宿主经 [LocalSheetBackdrop]
 * 把页级录制注入内容子树（AppTopBarScaffold/MainScreen/
 * DetailScreen），OverlayRequest 捕获后随请求交给本宿主渲染
 * 时采样——宿主位本身在注入子树之外，直接读恒 null。内容内
 * 玻璃面不读该通道（防自采样，见 GlassTopBar）。无注入
 * （播放/直播页叠在视频 SurfaceView 上、AppUpdater 独立窗口、
 * 详情样式二）时为 null，走官方不透明回退（containerColor +
 * 描边 + Scrim），永不采样视频；END 右侧抽屉恒不透明（叠在
 * 播放页之上）。宿主背景色官方：底抽屉
 * GlassBottomSheetDefaults.containerColor()（浅色灰画布、
 * 深色黑画布，白/深卡浮于其上）、对话框
 * GlassDialogDefaults.containerColor()（background）；调用方
 * 显式 containerColor 仍优先（样式二/播放深色面板等）。
 *
 * 保留自研的只有官方没有的机制：
 * 1. 单槽互斥宿主 [SheetHostState]：同一时刻只渲染一个请求，
 *    外部移除/程序关闭先播退场动画再回调，
 *    [LocalSheetDismissThen] 的「动画后执行」语义靠官方
 *    onDismissFinished 落地；菜单单槽（MenuHostState）同挂
 *    本宿主、渲染在抽屉/对话框之上（见 AnchoredMenu）。
 * 2. END 右侧抽屉：官方只有底部抽屉与居中/底附着对话框，
 *    没有右侧滑入形态，保留最小自研实现（[EndDrawerOverlay]，
 *    表面/Scrim 数值对齐官方 Glass 档）。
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
    // CENTER 官方槽位：title/summary 直达 GlassDialog 官方
    // title/summary（官方字阶/色），footer 固定在滚动区之下
    // （按钮不随长内容滚动消失）。BOTTOM 的 title 走底抽屉
    // 官方标题槽，footer 同理固定。
    dialogTitle: String? = null,
    dialogSummary: String? = null,
    footerContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedEndMaxWidth = resolveEndMaxWidth(endMaxWidth)
    // 无上层宿主时（播放设置路由、AppUpdater 窗口）本地建一个单槽
    // 宿主，关闭动画/回调语义与有宿主时完全一致；SheetHost 自带
    // 透明 Scaffold 承接官方 Glass Overlay，不要求祖先 Scaffold。
    // 发起点捕获页级录制 backdrop（顶栏槽位发起时回退读
    // LocalGlassBackdrop）；宿主渲染位在注入子树外，读不到。
    val capturedBackdrop = LocalSheetBackdrop.current ?: LocalGlassBackdrop.current
    val parentHost = LocalSheetHost.current
    val localHost = remember { SheetHostState() }
    val host = parentHost ?: localHost
    val id = remember { Any() }
    SideEffect {
        host.submit(
            SheetRequest(
                id, onDismissRequest, modifier, title, containerColor, isScrollable, headerContent, variant,
                dismissible, resolvedEndMaxWidth, capturedBackdrop, dialogTitle, dialogSummary,
                footerContent, content,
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
        // 宿主背景色官方（灰/黑画布），选项卡为白/深卡浮于其上。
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
// 官方 DialogDefaults.MaxWidth=420dp。
private val DialogMaxWidth = DialogDefaults.MaxWidth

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
    /** 发起点捕获的页级录制 backdrop；null=官方不透明回退。 */
    val backdrop: Backdrop? = null,
    val dialogTitle: String? = null,
    val dialogSummary: String? = null,
    val footerContent: (@Composable () -> Unit)? = null,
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
    /** 根级单槽菜单宿主（AnchoredMenu 注册、SheetHost 渲染）。 */
    val menuHost = MenuHostState()

    fun submitMenu(request: MenuRequest) = menuHost.submit(request)

    fun clearMenu(id: Any) = menuHost.clear(id)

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
        // 不得把 panelCollapse 从 1 写回 <1（整页模糊已停用，
        // 此状态仅保留作 END 抽屉进度与复位语义锁定）。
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
    val menuRequest = state.menuHost.request
    if (req == null && menuRequest == null) return
    Box(modifier = Modifier.fillMaxSize()) {
        if (req != null) {
            key(req.id) {
                when (req.variant) {
                    SheetVariant.BOTTOM -> OfficialBottomSheet(state, req)
                    SheetVariant.CENTER -> OfficialDialog(state, req)
                    SheetVariant.END -> EndDrawerOverlay(state, req)
                }
            }
        }
        // 菜单层在抽屉/对话框之上（抽屉内菜单亦然，无 mask）。
        if (menuRequest != null) {
            key(menuRequest.id) {
                GlassMenuOverlay(menuRequest)
            }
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
            content()
            SheetHost(host)
        }
    }
}

/**
 * 官方 GlassBottomSheet/GlassDialog 的正常用法是常驻组合、
 * show 由 false→true 触发入场；本宿主是请求出现才挂载，若首帧
 * 直接 show=true，官方内部 visible/slide 状态可能停在未入场态，
 * 表现为只有 Scrim、面板不出现。故挂载首帧先 show=false，
 * 下一帧再置 true，复刻官方示例的开关时序（首页展开无面板
 * bug 的防回归点，勿删）。
 *
 * 同时给退场加看门狗：closing 后若官方 onDismissFinished 迟迟
 * 不回调（入场未完成就关闭等），900ms 后强制 finish，避免请求
 * 永久残留。正常退场远快于此，finish 先到会移除组合并取消
 * 看门狗。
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

/**
 * 官方 Glass Overlay 的专用宿主：透明全屏 Scaffold 提供
 * MiuixPopupHost，Glass* 以 renderInRootScaffold=false 注册
 * 到它自身。只在有请求时组合；透明底不消费触摸（Scrim/dim
 * 由官方 DialogEntry 与面板布局承担），insets 清零避免与
 * 页面 Scaffold 重复计算。
 */
@Composable
private fun GlassOverlayHost(content: @Composable () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        content()
    }
}

@Composable
private fun OfficialBottomSheet(state: SheetHostState, req: SheetRequest) {
    val windowHeight = LocalWindowInfo.current.containerDpSize.height
    val backdrop = req.backdrop
    GlassOverlayHost {
        GlassBottomSheet(
            onDismissRequest = { state.requestDismiss(req.id) },
            show = rememberOfficialSheetShow(state, req),
            // 有页级录制注入才真采样；无注入/视频之上为 null，
            // 走官方不透明回退，永不采样 SurfaceView。
            backdrop = backdrop,
            // 调用方 modifier 先行（fillMaxHeight 分数以全窗为基准，
            // 与旧宿主一致），再叠 90% 窗高上限。
            modifier = req.modifier.heightIn(max = windowHeight * SheetMaxHeightFraction),
            title = req.title,
            renderInRootScaffold = false,
            sheetMaxWidth = BottomSheetDefaults.maxWidth,
            // 宿主背景色官方：显式 containerColor 优先，否则同
            // GlassBottomSheet 默认（有 backdrop 且支持 shader 时
            // background，否则 GlassBottomSheetDefaults 画布色）。
            containerColor = req.containerColor ?: if (
                backdrop != null && isRuntimeShaderSupported()
            ) {
                MiuixTheme.colorScheme.background
            } else {
                GlassBottomSheetDefaults.containerColor()
            },
            // 描边 Middle（官方 GlassBottomSheetDefaults.stroke）；
            // material/dimColor 走官方默认（60dp dialogGlass
            // α0.72 染色、黑 20% Scrim）。
            stroke = GlassBottomSheetDefaults.stroke(),
            onDismissFinished = { state.finish(req.id) },
            // insideMargin 保留 24dp 横向（存量内容按 24dp 设计，
            // 官方 Glass 档 12dp 会整体移位）；outsideMargin 官方。
            insideMargin = BottomSheetDefaults.insideMargin,
            outsideMargin = BottomSheetDefaults.outsideMargin,
            allowDismiss = req.dismissible,
        ) {
            SheetRequestContent(state, req, includeHeader = true)
        }
    }
}

@Composable
private fun OfficialDialog(state: SheetHostState, req: SheetRequest) {
    val backdrop = req.backdrop
    GlassOverlayHost {
        GlassDialog(
            onDismissRequest = { state.requestDismiss(req.id) },
            show = rememberOfficialSheetShow(state, req),
            backdrop = backdrop,
            modifier = Modifier.widthIn(min = DialogMinWidth).then(req.modifier),
            renderInRootScaffold = false,
            // 官方 title/summary 槽（官方字阶/色）；String 版
            // AVBoxAlertDialog 经此渲染，旧 composable 槽位版
            // 两者为 null、标题仍在内容区（待调用方迁移）。
            title = req.dialogTitle,
            summary = req.dialogSummary,
            // 宿主背景色官方 background；material/stroke/dimColor
            // 走官方默认（60dp dialogGlass α0.72、Small 描边、
            // 黑 20% Scrim）。
            containerColor = req.containerColor ?: GlassDialogDefaults.containerColor(),
            onDismissFinished = { state.finish(req.id) },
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
}

/**
 * 请求内容包装：喂 LocalSheetDismiss/LocalSheetDismissThen 与
 * Miuix LocalContentColor，headerContent 固定在滚动区
 * 之上（旧宿主 header 不随内容滚动），isScrollable 时内容区
 * 独立纵滚（与旧宿主一致，LazyColumn 调用点均传 false）。
 */
@Composable
private fun SheetRequestContent(state: SheetHostState, req: SheetRequest, includeHeader: Boolean) {
    // GlassDialog 无 allowDismiss 参数：不可关闭时官方预测返回
    // 手势完成后若 show 保持 true，面板缩放/变暗进度不会复位。
    // 内容内后注册的 BackHandler 先于官方 NavigationBackHandler
    // 消费返回，只回调不关面板（旧宿主语义）；真机手势待验证。
    if (req.variant == SheetVariant.CENTER && !req.dismissible) {
        PlatformBackHandler { req.onDismissRequest() }
    }
    CompositionLocalProvider(
        LocalSheetDismiss provides { state.requestDismiss(req.id) },
        LocalSheetDismissThen provides { action: () -> Unit -> state.dismissThen(req.id, action) },
        // 嵌套请求（抽屉/对话框内再开菜单/对话框）沿用同一
        // 页级 backdrop，不因宿主位在注入子树外而丢采样。
        LocalSheetBackdrop provides req.backdrop,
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
            // footer（对话框按钮行）固定在滚动区之下，长内容
            // 滚动时按钮不消失。
            req.footerContent?.invoke()
        }
    }
}

/**
 * END 右侧抽屉（官方无此形态，保留的最小自研）：右侧滑入、
 * 全高、横向拖拽关闭、返回键。Scrim 与底抽屉/对话框统一
 * 官方黑 20%（GlassDialogDefaults.ScrimColor），表面走
 * miuix-glass popup 官方 visuals（60dp 材质 α0.72、描边
 * Middle 同官方底抽屉档、style 固定浅色低光）的不透明
 * 回退，视频上不采样。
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
                .background(GlassDialogDefaults.ScrimColor)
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
            val fallbackColor = req.containerColor
                ?: GlassBottomSheetDefaults.containerColor()
            // miuix-glass popup 官方 visuals（alpha=1）；抽屉叠在
            // 播放页 SurfaceView 之上，永不采样 backdrop，走官方
            // 不透明回退（宿主背景色官方），描边/阴影保留。
            val glass = glassSurface(
                backdrop = null,
                visuals = GlassPopupDefaults.visuals(
                    alpha = 1f,
                    stroke = GlassBottomSheetDefaults.stroke(),
                    containerColor = fallbackColor,
                ),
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
                    // END 抽屉叠在播放页视频之上：嵌套菜单/对话框
                    // 同样不采样，恒不透明。
                    LocalSheetBackdrop provides null,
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
