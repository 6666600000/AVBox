package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopup
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing

/**
 * 锚定菜单宿主：官方 miuix-glass [GlassPopup]（0.9.5-rc06）。
 *
 * GlassPopup 必须挂在页面根 Box（官方文档：place it in the page's
 * root BoxScope，避免被锚点容器裁剪），而存量调用点都在触发控件的
 * 小 Box 里。故本文件只在调用点留一个 1dp 锚点标记采集
 * boundsInWindow，把请求注册到根级 [SheetHostState] 的单槽菜单
 * 宿主，由 SheetHost 在根 Box 渲染 GlassPopup（与底抽屉/对话框
 * 同宿主、菜单在其上层，抽屉内菜单亦然）。无 SheetHost 的上下文
 * （预览/独立窗口）退到全屏 Popup 窗口内渲染同一 GlassPopup，
 * backdrop 恒 null（跨窗口采样坐标不可靠，走官方不透明回退）。
 *
 * 形态全走官方默认值：popupViewGlass 60dp 材质（
 * [GlassPopupDefaults.material] 内含 dynamicGlassMaterial 染色
 * α0.72；该函数为 internal，只能经 Defaults 间接取）、Small
 * 描边、style 固定浅色低光（GlassDefaults.Style）、
 * maxHeight 416dp、SafeMargin 12dp、入/退场 morph 动画由
 * GlassPopup 自带（show=false 后保持组合至退场播完再注销）。
 * 面板后另垫官方 [GlassPopupDefaults.maskColor] α0.4 mask，
 * 随 show 同步淡入/淡出。
 *
 * 锚点语义：标记位于调用点 Box 的放置位置（顶始角，或调用方
 * align(BottomEnd) 的零尺寸盒即行底末角）。面板以
 * Alignment.Start 对齐锚点左缘并由官方 placement 在窗口
 * SafeMargin 内夹紧、放不下翻到锚点上方；行底末角锚点因此
 * 表现为行下方右对齐，图标锚点表现为覆盖图标向右下展开
 * （官方 dropdown 覆盖锚点的形态）。
 *
 * [shape]/[modifier]/[containerColor] 为存量签名兼容保留：
 * 圆角统一官方 CornerRadius 24dp，尺寸上限统一官方 sizing
 * （存量 heightIn(max=280dp) 之类由 maxHeight 416dp 取代），
 * 底色统一官方 GlassPopupDefaults.containerColor()（两菜单
 * 不再一处官方一处 surfaceContainer），均不再生效。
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
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    sizing: GlassPopupSizing = GlassPopupSizing(minWidth = 0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val host = LocalSheetHost.current
    val backdrop = LocalSheetBackdrop.current ?: LocalGlassBackdrop.current
    val id = remember { Any() }
    var anchorBounds by remember { mutableStateOf(Rect.Zero) }
    // 曾经展开过才注册：设置页常驻的十余个未展开菜单不占宿主；
    // 关闭后保持注册至退场动画播完（GlassPopup 无退场完成回调，
    // 以 morph 弹簧的可见时长 500ms 为准，alpha 淡出仅 150ms）。
    var registered by remember { mutableStateOf(false) }
    LaunchedEffect(expanded) {
        if (expanded) {
            registered = true
        } else if (registered) {
            delay(MenuExitRetainMs)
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
        val bounds = anchorBounds
        SideEffect {
            host.submitMenu(
                MenuRequest(
                    id = id,
                    show = expanded,
                    onDismissRequest = onDismissRequest,
                    anchorBounds = bounds,
                    backdrop = backdrop,
                    sizing = sizing,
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
                        anchorBounds = anchorBounds,
                        backdrop = null,
                        sizing = sizing,
                            content = content,
                    ),
                )
            }
        }
    }
}

private const val MenuExitRetainMs = 500L

private object MenuPopupPositionProvider : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: androidx.compose.ui.unit.IntRect,
        windowSize: androidx.compose.ui.unit.IntSize,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        popupContentSize: androidx.compose.ui.unit.IntSize,
    ): IntOffset = IntOffset.Zero
}

/** 根级单槽菜单请求（由 [SheetHostState] 持有、SheetHost 渲染）。 */
class MenuRequest(
    val id: Any,
    val show: Boolean,
    val onDismissRequest: () -> Unit,
    val anchorBounds: Rect,
    val backdrop: Backdrop?,
    val sizing: GlassPopupSizing,
    val content: @Composable ColumnScope.() -> Unit,
)

/**
 * 菜单渲染层：α0.4 mask + 官方 [GlassPopup]。必须位于根 Box 内
 * （BoxScope），且排在底抽屉/对话框宿主之后以保证菜单在上层。
 * mask 只绘制不消费触摸，外点关闭由 GlassPopup 自带的全屏
 * dismiss 层承担。
 */
@Composable
fun BoxScope.GlassMenuOverlay(request: MenuRequest) {
    // 菜单在抽屉/对话框之上时返回先关菜单：本层后注册的
    // BackHandler 先于宿主面板的返回处理消费（与 GlassPopup
    // 自带预测返回重复触发亦幂等，调用方只置 expanded=false）。
    PlatformBackHandler(enabled = request.show) { request.onDismissRequest() }
    val maskAlpha by animateFloatAsState(
        targetValue = if (request.show) 1f else 0f,
        animationSpec = GlassMotion.popupMorphFade(request.show),
        label = "glassMenuMask",
    )
    if (maskAlpha > 0.001f) {
        val mask = GlassPopupDefaults.maskColor()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(mask.copy(alpha = mask.alpha * maskAlpha)),
        )
    }
    GlassPopup(
        show = request.show,
        onDismissRequest = request.onDismissRequest,
        anchorBounds = request.anchorBounds,
        backdrop = request.backdrop,
        sizing = request.sizing,
        visuals = GlassPopupDefaults.visuals(containerColor = GlassPopupDefaults.containerColor()),
        cornerRadius = GlassPopupDefaults.CornerRadius,
        horizontalAlignment = Alignment.Start,
        content = request.content,
    )
}

/** 单槽菜单宿主状态：同一时刻只渲染一个菜单请求。 */
@Stable
class MenuHostState {
    var request by mutableStateOf<MenuRequest?>(null)
        private set

    fun submit(newRequest: MenuRequest) {
        // 同一请求的重组更新直接替换（内容/锚点/开关同步）；
        // 新请求顶替旧请求（外点关闭保证旧菜单先关，单槽互斥）。
        request = newRequest
    }

    fun clear(id: Any) {
        if (request?.id === id) request = null
    }
}
