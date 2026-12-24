package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.md3glass.Backdrop
import com.github.avbox.osc.ui.md3glass.GlassMotion
import com.github.avbox.osc.ui.md3glass.GlassPopup
import com.github.avbox.osc.ui.md3glass.GlassPopupDefaults
import com.github.avbox.osc.ui.md3glass.GlassPopupSizing

/**
 * 锚定菜单宿主：官方 miuix-glass [GlassPopup]（0.9.5-rc06）。
 *
 * GlassPopup 必须挂在页面根 Box（官方文档：place it in the page's
 * root BoxScope，避免被锚点容器裁剪），而存量调用点都在触发控件的
 * 小 Box 里。故本文件只在调用点留一个 1dp 锚点标记采集
 * boundsInWindow，把请求注册到根级 [SheetHostState] 的菜单栈
 * 宿主，由 SheetHost 在根 Box 按栈序渲染 GlassPopup（与底抽屉/
 * 对话框同宿主、菜单在其上层，抽屉内菜单亦然；菜单内再开
 * 菜单叠在父菜单之上、不顶替，关上层后下层仍在）。无 SheetHost 的上下文
 * （预览/独立窗口）退到全屏 Popup 窗口内渲染同一 GlassPopup，
 * backdrop 恒 null（跨窗口采样坐标不可靠，走官方不透明回退）。
 *
 * 形态全走官方默认值：popupViewGlass 60dp 材质（
 * [GlassPopupDefaults.material] 内含 dynamicGlassMaterial 染色
 * α0.72；该函数为 internal，只能经 Defaults 间接取）、Small
 * 描边、style 固定浅色低光（GlassDefaults.Style）、
 * maxHeight 416dp、SafeMargin 12dp、入/退场 morph 动画由
 * GlassPopup 自带（show=false 后保持组合至退场播完再注销）。
 * 官方 GlassPopup 无 mask，本宿主亦不垫 α0.4 mask。
 *
 * 锚点语义：标记位于调用点 Box 的放置位置（顶始角，或调用方
 * align(BottomEnd) 的零尺寸盒即行底末角）。面板默认以
 * Alignment.Start 对齐锚点左缘并由官方 placement 在窗口
 * SafeMargin 内夹紧、放不下翻到锚点上方；行底末角锚点因此
 * 表现为行下方右对齐，图标锚点表现为覆盖图标向右下展开
 * （官方 dropdown 覆盖锚点的形态）。[horizontalAlignment]
 * 传 End 时面板右缘对齐锚点右缘（播放器倍速钮在底栏右侧，
 * 面板向左展开不越 SafeMargin）。
 *
 * [themeWrapper] 双包：注册位包住 GlassPopup 求值材质/
 * 描边/底色，内容 lambda 内再包一层（根 popupHost 组合、
 * CompositionLocal 不随行）：播放器倍速菜单传 PlayerDarkTheme
 * 恒深色，不跟随浅色主题；普通菜单为 null 跟随应用主题。
 *
 * 圆角统一官方 CornerRadius 24dp，尺寸上限统一官方 sizing，
 * 底色统一官方 GlassPopupDefaults.containerColor()。
 *
 * backdrop 在发起点捕获 [LocalSheetBackdrop]（页级录制，
 * 内容内玻璃面不读该通道防自采样；顶栏槽位发起回退
 * [LocalGlassBackdrop]），随请求交根宿主采样；无注入
 * （播放/直播/独立 Popup 窗口）恒 null 官方不透明回退。
 */
@Composable
fun AnchoredMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    // sizing 全官方默认（minWidth 200dp 等 GlassPopupDefaults
    // 档），不再自创 minWidth=0。
    sizing: GlassPopupSizing = GlassPopupSizing(),
    // 锚点纵向偏移（全菜单统一 8dp）：官方 placement 弹窗顶=锚点顶、
    // 翻上时底=锚点底，零间隙会压住触发钮；下开菜单锚点下移 8dp
    // 留间隙，上开菜单（如倍速锚点在钮顶）传 -8.dp 对称留间隙。
    anchorOffset: Dp = 8.dp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    themeWrapper: (@Composable (@Composable () -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val host = LocalSheetHost.current
    val anchorOffsetPx = with(LocalDensity.current) { anchorOffset.toPx() }
    val backdrop = LocalSheetBackdrop.current ?: LocalGlassBackdrop.current
    val id = remember { Any() }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    // 曾经展开过才注册：设置页常驻的十余个未展开菜单不占宿主；
    // 关闭后保持注册至退场动画播完（GlassPopup 无退场完成回调，
    // 以官方 GlassMotion.popupMorph 弹簧播完为准，不再自创
    // 500ms 固定时长）。
    var registered by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) {
            registered = true
        } else if (registered) {
            Animatable(1f).animateTo(0f, GlassMotion.popupMorph())
            registered = false
        }
    }
    DisposableEffect(id) {
        onDispose { host?.clearMenu(id) }
    }
    LaunchedEffect(registered) {
        if (!registered) host?.clearMenu(id)
    }
    if (host != null && registered) {
        // 组合阶段读锚点 bounds：锚点移动（滚动/旋转）时重提交，
        // 菜单跟随锚点；未注册时不读，静止菜单零重组。
        val bounds = anchorBounds.translate(0f, anchorOffsetPx)
        SideEffect {
            host.submitMenu(
                MenuRequest(
                    id = id,
                    show = expanded,
                    onDismissRequest = onDismissRequest,
                    anchorBounds = bounds,
                    backdrop = backdrop,
                    sizing = sizing,
                    horizontalAlignment = horizontalAlignment,
                    themeWrapper = themeWrapper,
                    content = content,
                ),
            )
        }
    }
    Box(
        modifier = Modifier
            .size(1.dp)
            .onGloballyPositioned { anchorBounds = it.boundsInWindow() },
    )
    if (host == null && registered) {
        Popup(
            popupPositionProvider = MenuPopupPositionProvider,
            onDismissRequest = onDismissRequest,
            properties = PopupProperties(
                focusable = true,
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                clippingEnabled = false,
                usePlatformDefaultWidth = false,
            ),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                GlassMenuOverlay(
                    request = MenuRequest(
                        id = id,
                        show = expanded,
                        onDismissRequest = onDismissRequest,
                        anchorBounds = anchorBounds.translate(0f, anchorOffsetPx),
                        backdrop = null,
                        sizing = sizing,
                        horizontalAlignment = horizontalAlignment,
                        themeWrapper = themeWrapper,
                        content = content,
                    ),
                )
            }
        }
    }
}

private object MenuPopupPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: androidx.compose.ui.unit.IntRect,
        windowSize: androidx.compose.ui.unit.IntSize,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        popupContentSize: androidx.compose.ui.unit.IntSize,
    ): IntOffset = IntOffset.Zero
}

/** 根级菜单栈请求（由 [SheetHostState] 持有、SheetHost 按栈序渲染）。 */
class MenuRequest(
    val id: Any,
    val show: Boolean,
    val onDismissRequest: () -> Unit,
    val anchorBounds: Rect,
    val backdrop: Backdrop?,
    val sizing: GlassPopupSizing,
    val horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    val themeWrapper: (@Composable (@Composable () -> Unit) -> Unit)? = null,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * 菜单渲染层：官方 [GlassPopup]（无 mask，同官方形态）。
 * 必须位于根 Box 内（BoxScope），且排在底抽屉/对话框宿主
 * 之后以保证菜单在上层。外点关闭由 GlassPopup 自带的全屏
 * dismiss 层承担。
 */
@Composable
fun BoxScope.GlassMenuOverlay(request: MenuRequest, backEnabled: Boolean = request.show) {
    // 菜单在抽屉/对话框之上时返回先关菜单：本层后注册的
    // BackHandler 先于宿主面板的返回处理消费（与 GlassPopup
    // 自带预测返回重复触发亦幂等，调用方只置 expanded=false）。
    // 菜单栈内只栈顶展开层启用（SheetHost 判定），底层不抢。
    PlatformBackHandler(enabled = backEnabled && request.show) { request.onDismissRequest() }
    val boxScope = this
    val popup: @Composable () -> Unit = {
        with(boxScope) {
            GlassPopup(
                show = request.show,
                onDismissRequest = request.onDismissRequest,
                anchorBounds = request.anchorBounds,
                backdrop = request.backdrop,
                sizing = request.sizing,
                visuals = GlassPopupDefaults.visuals(
                    containerColor = GlassPopupDefaults.containerColor(),
                ),
                cornerRadius = GlassPopupDefaults.CornerRadius,
                horizontalAlignment = request.horizontalAlignment,
                // 内容 lambda 在根 popupHost 组合，注册位 wrapper
                // 的 CompositionLocal 不随行（同 BottomSheet
                // SheetThemed 双包）：内容再包一层，行色与
                // 材质/底色同主题（倍速菜单恒深色）。
                content = {
                    val contentWrapper = request.themeWrapper
                    if (contentWrapper != null) {
                        contentWrapper { request.content(this) }
                    } else {
                        request.content(this)
                    }
                },
            )
        }
    }
    // themeWrapper 注册位外层包：visuals 材质/描边/底色在此
    // 求值；内容行色靠 content 内再包（倍速恒深色）。
    val wrapper = request.themeWrapper
    if (wrapper != null) {
        wrapper(popup)
    } else {
        popup()
    }
}

/** 菜单栈宿主状态（同弹窗栈语义）：后开叠上、嵌套不顶替父层。 */
@Stable
class MenuHostState {
    private val requestsState = mutableStateListOf<MenuRequest>()

    /** 当前栈（底→顶）；组合期读取可订阅增删。 */
    val requests: List<MenuRequest> get() = requestsState

    /** 栈顶请求（兼容旧单槽读法；无请求为 null）。 */
    val request: MenuRequest? get() = requestsState.lastOrNull()

    fun submit(newRequest: MenuRequest) {
        val index = requestsState.indexOfFirst { it.id === newRequest.id }
        if (index >= 0) {
            // 同一请求的重组更新原地替换（内容/锚点/开关同步），
            // 不改变栈序（底层菜单重组不得翻到栈顶）。
            requestsState[index] = newRequest
        } else {
            requestsState.add(newRequest)
        }
    }

    fun clear(id: Any) {
        requestsState.removeAll { it.id === id }
    }
}
