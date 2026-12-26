package com.github.avbox.osc.ui.components

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.CookieStateBadge
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3host.Scaffold
import com.github.avbox.osc.ui.md3host.BottomSheetDefaults
import com.github.avbox.osc.ui.md3host.DialogDefaults
import com.github.avbox.osc.ui.md3host.Md3BottomSheet
import com.github.avbox.osc.ui.md3host.Md3BottomSheetDefaults
import com.github.avbox.osc.ui.md3host.Md3Dialog
import com.github.avbox.osc.ui.md3host.Md3DialogDefaults
import com.github.avbox.osc.ui.md3.LocalContentColor
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3host.PopupUtils

/**
 * 弹窗/抽屉宿主（Miuix 化第 2 项，玻璃全改 A 组）。
 *
 * BOTTOM / CENTER 走官方 miuix-glass [Md3BottomSheet] /
 * [Md3Dialog]（0.9.5-rc06）：dialogTonal 60dp 材质（Defaults
 * 内含 tonalMaterial 染色 α0.72，该函数为 internal，
 * 只能经 Defaults 间接取）、描边按官方档位（底抽屉 Middle、
 * 对话框 Small）、黑 20% Scrim
 * （Md3DialogDefaults.ScrimColor）、SheetMotion/DialogMotion
 * 、拖拽关闭、嵌套滚动、预测返回、IME/导航栏 insets
 * 全由官方承担。遮罩只留官方 dim/Scrim，自研整页模糊
 * 已删除，不再双重遮罩。
 *
 * Md3* 为 Scaffold-hosted Overlay：必须有 Miuix Scaffold 的
 * Md3PopupHost 承接。官方接法（example + Scaffold 源码）是
 * 根 Scaffold 自带 popupHost、Overlay 以默认
 * renderInRootScaffold=true 注册到最外层 Scaffold 的
 * dialogStates/popupStates 列表渲染。本宿主同此：AppThemeHost
 * 根 Scaffold 不再关闭 popupHost，抽屉/对话框/菜单一律注册
 * 根宿主，不再自带临时透明 Scaffold（PlayerDialog 同此）。
 * 前提是调用方位于根 Scaffold 之内——
 * 现有全部调用点（各 Activity、播放器、AppUpdater 窗口）均
 * 经 AppThemeHost，成立；无根 Scaffold 的预览上下文须自备
 * Scaffold，同官方组件的要求。
 *
 * backdrop 在请求发起点捕获：页宿主经 [LocalSheetBackdrop]
 * 把页级录制注入内容子树（AppTopBarScaffold/MainScreen/
 * DetailScreen），OverlayRequest 捕获后随请求交给本宿主渲染
 * 时采样——宿主位本身在注入子树之外，直接读恒 null。内容内
 * 玻璃面不读该通道（防自采样，见 TonalTopBar）。无注入
 * （播放/直播页叠在视频 SurfaceView 上、AppUpdater 独立窗口、
 * 详情样式二）时为 null，走官方不透明回退（containerColor +
 * 描边 + Scrim），永不采样视频。宿主背景色官方：底抽屉
 * Md3BottomSheetDefaults.containerColor()（浅色灰画布、
 * 深色黑画布，白/深卡浮于其上）、对话框
 * Md3DialogDefaults.containerColor()（background）；调用方
 * 显式 containerColor 仍优先（样式二/播放深色面板等）。
 *
 * 保留自研的只有调用方 API 形态决定的机制：调用点以条件
 * 组合出现/消失（无官方 show 参数），故 [SheetHostState] 把
 * 请求维护成栈（同官方 dialogStates 列表：后开的叠在先开的
 * 之上，嵌套对话框/抽屉内菜单不顶替父层，旧单槽互斥已
 * 退役），外部移除/程序关闭先播退场动画再回调，
 * [LocalSheetDismissThen] 的「动画后执行」语义靠官方
 * onDismissFinished 落地。菜单同为栈（MenuHostState，见
 * AnchoredMenu：后开叠上、同 id 原地更新不翻序），经官方
 * PopupLayout 注册根 popupStates，
 * 由 Md3PopupHost 排在 dialogStates 之后渲染，恒在
 * 抽屉/对话框之上，且其不可见消费层挡住下层点击穿透。
 * 右侧面板（SheetVariant.RIGHT）：Miuix 官方仓库无右侧抽屉
 * 宿主（example 只有 Md3BottomSheet/Md3Dialog），此为
 * 用户已定的自创容器例外——容器自研（靠屏幕右侧、滑入/
 * 滑出、Scrim、返回关闭），行内仍用官方组件；经官方
 * PopupUtils.DialogLayout 注册根 dialogStates 渲染，
 * 栈序/退场看门狗与底抽屉共用同一 SheetHostState。
 * 横屏大面板（播放选集/参数/线路/弹幕等）走右侧，竖屏
 * 保持官方底抽屉。
 */

@Composable
fun AVBoxBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    containerColor: Color? = null,
    isScrollable: Boolean = true,
    // 纯色容器：不捕获页级 backdrop，Md3BottomSheet 走官方
    // 不透明回退（Md3BottomSheetDefaults.containerColor()，
    // 即仓库 BottomSheetDefaults.backgroundColor() 纯色画布），
    // 不再透出海报的玻璃采样底。
    solidContainer: Boolean = false,
    headerContent: (@Composable () -> Unit)? = null,
    // 主题包装透传（同 OverlayRequest.themeWrapper，双包机制
    // 见 SheetThemed）：播放器面板传恒深色，容器/标题/内容
    // 同主题求值，浅色主题下不再黑标题/白容器分裂。
    themeWrapper: (@Composable (@Composable () -> Unit) -> Unit)? = null,
    // 横屏大面板靠屏幕右侧（自创容器，见文件头）；竖屏保持
    // 官方 Md3BottomSheet 底抽屉。默认关，普通抽屉不受影响。
    rightInLandscape: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    OverlayRequest(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = title,
        containerColor = containerColor,
        isScrollable = isScrollable,
        solidContainer = solidContainer,
        headerContent = headerContent,
        variant = if (rightInLandscape && screenOrientationLandscape()) {
            SheetVariant.RIGHT
        } else {
            SheetVariant.BOTTOM
        },
        themeWrapper = themeWrapper,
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
    // CENTER 官方槽位：title/summary 直达 Md3Dialog 官方
    // title/summary（官方字阶/色），footer 固定在滚动区之下
    // （按钮不随长内容滚动消失）。BOTTOM 的 title 走底抽屉
    // 官方标题槽，footer 同理固定。
    dialogTitle: String? = null,
    dialogSummary: String? = null,
    dialogIcon: VariableSymbol? = null,
    footerContent: (@Composable () -> Unit)? = null,
    // 纯色容器（见 AVBoxBottomSheet）：backdrop 置空走官方
    // 不透明纯色回退，不采样页级录制。
    solidContainer: Boolean = false,
    // 主题包装（同 MenuRequest.themeWrapper，双包机制见
    // SheetThemed）：PlayerDialog 传 PlayerDarkTheme 恒深色，
    // 不跟随应用主题。
    themeWrapper: (@Composable (@Composable () -> Unit) -> Unit)? = null,
    // 面板宽体系（批 6 E10）：null=官方对话框 420；播放器面板
    // 传档位宽（360/440/560），CENTER/RIGHT 均按此钳制。
    panelMaxWidth: androidx.compose.ui.unit.Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 无上层 SheetHost 时（播放设置路由、AppUpdater 窗口）本地
    // 建一个栈宿主，关闭动画/回调语义与有宿主时完全一致；
    // 渲染仍注册 AppThemeHost 根 Scaffold 的 popupHost（官方
    // Scaffold-hosted 前提，见文件头）。
    // 发起点捕获页级录制 backdrop（顶栏槽位发起时回退读
    // LocalGlassBackdrop）；宿主渲染位在注入子树外，读不到。
    // 纯色容器不捕获，恒 null。模糊抑制状态同理捕获后随请求
    // 交内容子树（渲染位在 SheetHostScaffold 注入之外）。
    val capturedBlurSuppression = LocalOverlayBlurSuppression.current
    val parentHost = LocalSheetHost.current
    val localHost = remember { SheetHostState() }
    val host = parentHost ?: localHost
    val id = remember { Any() }
    SideEffect {
        host.submit(
            SheetRequest(
                id, onDismissRequest, modifier, title, containerColor, isScrollable, headerContent, variant,
                dismissible, dialogTitle, dialogSummary,
                footerContent, content, capturedBlurSuppression, themeWrapper, panelMaxWidth,
                dialogIcon,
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
fun AVBoxOptionSheet(
    onDismissRequest: () -> Unit,
    title: String?,
    options: List<String>,
    selected: String?,
    modifier: Modifier = Modifier,
    // M13 动作菜单（海报长按）：动作行无勾选钮，走官方
    // BasicComponent 标题行；勾只表单选选中。默认单选形态。
    action: Boolean = false,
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
            cardHorizontalPadding = 0.dp,
            glass = true,
        ) {
            options.forEachIndexed { index, option ->
                SettingsCard(
                    position = optionCardPosition(index, options.size),
                ) {
                    val onRowClick = {
                        if (!accepted) {
                            accepted = true
                            onSelect(option)
                            dismissAnimated()
                        }
                    }
                    if (action) {
                        BasicComponent(title = option, onClick = onRowClick)
                    } else {
                        SettingsOptionRow(
                            title = option,
                            selected = option == selected,
                            onClick = onRowClick,
                        )
                    }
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

// 官方 DialogDefaults.MaxWidth=420dp。
private val DialogMaxWidth = DialogDefaults.MaxWidth

enum class SheetVariant { BOTTOM, CENTER, RIGHT }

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
    /** 发起点捕获的页级录制 backdrop；null=官方不透明回退。 */
    val dialogTitle: String? = null,
    val dialogSummary: String? = null,
    val footerContent: (@Composable () -> Unit)? = null,
    val content: @Composable ColumnScope.() -> Unit,
    /** 发起点捕获的模糊抑制状态；内容子树在注入范围外渲染，须随请求带入。 */
    val blurSuppression: OverlayBlurSuppressionState? = null,
    /** 主题包装：注册点与渲染 lambda 内双包（见 SheetThemed）。 */
    val themeWrapper: (@Composable (@Composable () -> Unit) -> Unit)? = null,
    val panelMaxWidth: androidx.compose.ui.unit.Dp? = null,
    val dialogIcon: VariableSymbol? = null,
)

/**
 * 弹窗栈宿主状态机（同官方 Md3PopupHost 的 dialogStates
 * 列表语义）：请求按提交顺序入栈、后开的叠在先开的之上，
 * 嵌套对话框/抽屉内再开一层不顶替父层；同一 id 的重组更新
 * 原地替换内容、不改变栈序（旧单槽下两个同时组合的请求会
 * 互相顶替并在重组时翻转）。关闭分三条路，均按条目独立：
 * - 用户关闭（scrim/返回/拖拽/[LocalSheetDismiss]）：
 *   [requestDismiss] 置该条目 closing 播退场动画，动画结束
 *   [finish] 后才回调 onDismissRequest；
 * - [LocalSheetDismissThen]：[dismissThen] 动画结束后执行
 *   action，不回调 onDismissRequest（action 负责移除调用方，
 *   与旧宿主一致）；退场中再来的 action 入队、[finish] 时
 *   按序全执行，不静默丢弃（连点选集/确认的收尾回调）；
 *   条目已移除（退场已完成）时立即执行——「动画后」已满足；
 * - 调用方外部移除：[clear] 先播退场动画再丢弃，不回调。
 * 不可关闭（dismissible=false）时用户关闭只回调
 * onDismissRequest 不关面板，外部移除立即丢弃（旧宿主语义）。
 * 迟到的 clear/finish/requestDismiss 只作用于 id 匹配的条目，
 * 不影响栈内其他层。
 */
@Stable
class SheetHostState {
    /** 根级菜单栈宿主（AnchoredMenu 注册、SheetHost 渲染）。 */
    val menuHost = MenuHostState()

    fun submitMenu(request: MenuRequest) = menuHost.submit(request)

    fun clearMenu(id: Any) = menuHost.clear(id)

    /** 栈内一条请求及其独立的关闭状态。 */
    @Stable
    class Entry internal constructor(initial: SheetRequest) {
        var request by mutableStateOf(initial)
            private set

        var closing by mutableStateOf(false)
            private set

        internal var pendingNotify = false
        internal val pendingAfter = mutableListOf<() -> Unit>()

        internal fun update(newRequest: SheetRequest) {
            request = newRequest
        }

        internal fun beginClosing(notify: Boolean, after: (() -> Unit)?) {
            closing = true
            pendingNotify = notify
            if (after != null) pendingAfter.add(after)
        }
    }

    private val entriesState = mutableStateListOf<Entry>()

    /** 当前栈（底→顶）；组合期读取可订阅增删。 */
    val entries: List<Entry> get() = entriesState

    /** 栈顶请求（兼容旧单槽读法；无请求为 null）。 */
    val request: SheetRequest? get() = entriesState.lastOrNull()?.request

    /** 栈顶是否正在退场（兼容旧单槽读法）。 */
    val closing: Boolean get() = entriesState.lastOrNull()?.closing ?: false

    fun submit(newRequest: SheetRequest) {
        val existing = entry(newRequest.id)
        if (existing != null) {
            // 同一请求的重组更新：只换内容，不打断退场动画、
            // 不改变栈序。
            existing.update(newRequest)
            return
        }
        entriesState.add(Entry(newRequest))
    }

    /** 调用方组合移除（外部关闭）。 */
    fun clear(id: Any) {
        val entry = entry(id) ?: return
        if (entry.closing) return
        if (entry.request.dismissible) {
            entry.beginClosing(notify = false, after = null)
        } else {
            // 不可关闭条目立即丢弃：已排队的回调不得随之丢失，
            // 先摘除再按 finish 顺序补发（notify 在前、action 在后）。
            val notify = entry.pendingNotify
            val after = entry.pendingAfter.toList()
            val dismissed = entry.request
            drop(entry)
            if (notify) dismissed.onDismissRequest()
            after.forEach { it() }
        }
    }

    /** 用户请求关闭：scrim 点击、返回键、手势、LocalSheetDismiss。 */
    fun requestDismiss(id: Any) {
        val entry = entry(id) ?: return
        if (entry.closing) return
        if (!entry.request.dismissible) {
            entry.request.onDismissRequest()
            return
        }
        entry.beginClosing(notify = true, after = null)
    }

    /** 退场动画结束后执行 [action]（LocalSheetDismissThen）。 */
    fun dismissThen(id: Any, action: () -> Unit) {
        val entry = entry(id)
        if (entry == null) {
            // 条目已移除=退场已完成，「动画后」已满足，立即执行
            // 而非静默丢弃（迟到连点的收尾回调）。
            action()
            return
        }
        if (entry.closing) {
            // 退场中（用户关闭/外部移除/先行 dismissThen）再来的
            // action 入队，finish 时按序执行，不丢弃；notify
            // 口径维持先行关闭方式不变。
            entry.pendingAfter.add(action)
            return
        }
        entry.beginClosing(notify = false, after = action)
    }

    /** 退场动画完成（官方 onDismissFinished 或看门狗）。 */
    fun finish(id: Any) {
        val entry = entry(id) ?: return
        val notify = entry.pendingNotify
        val after = entry.pendingAfter.toList()
        val dismissed = entry.request
        drop(entry)
        if (notify) dismissed.onDismissRequest()
        after.forEach { it() }
    }

    private fun entry(id: Any): Entry? =
        entriesState.firstOrNull { it.request.id === id }

    private fun drop(entry: Entry) {
        entriesState.remove(entry)
    }
}

val LocalSheetHost = staticCompositionLocalOf<SheetHostState?> { null }

val LocalSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun SheetHost(state: SheetHostState) {
    val entries = state.entries
    val menuRequests = state.menuHost.requests
    if (entries.isEmpty() && menuRequests.isEmpty()) return
    // 本 Box 只做注册点：抽屉/对话框/菜单的实际渲染全在根
    // Scaffold 的 Md3PopupHost（renderInRootScaffold=true），
    // 栈序由官方 dialogStates 注册顺序决定，菜单经 popupStates
    // 排在其后恒在最上。Box 本身不绘制、不消费触摸。
    Box(modifier = Modifier.fillMaxSize()) {
        entries.forEach { entry ->
            key(entry.request.id) {
                // themeWrapper 注册点外层包：容器色/描边/材质等
                // 参数在此求值（参数捕获靠它）；但内容 lambda
                // 在根 Scaffold 组合、CompositionLocal 不随行，
                // 渲染位须再包一层（SheetThemed），只包此处
                // 会分裂成深容器+黑标题+浅行（1.4.144 实机）。
                val wrapper = entry.request.themeWrapper
                if (wrapper != null) {
                    wrapper { SheetEntry(state, entry) }
                } else {
                    SheetEntry(state, entry)
                }
            }
        }
        // 菜单栈按提交顺序注册（后开在上）；返回键只归栈内
        // 最上层仍展开的菜单，底层菜单不抢先消费。
        val topShownMenu = menuRequests.indexOfLast { it.show }
        menuRequests.forEachIndexed { index, menuRequest ->
            key(menuRequest.id) {
                MenuPopupHostLayer(menuRequest, backEnabled = index == topShownMenu)
            }
        }
    }
}

/**
 * 菜单注册层：官方 [PopupUtils.PopupLayout]（同
 * Md3DropdownPreference 内部接法）把 Md3MenuPopup 交根
 * Scaffold popupStates 渲染——排在 dialogStates 之后，菜单
 * 恒在抽屉/对话框之上（旧实现菜单画在 SheetHost 的 Box 里，
 * sheet 改注册根宿主后会被 scrim 盖住）。enableWindowDim=false
 * 时官方 PopupEntry 垫一层不可见全屏消费层，外点只关菜单、
 * 不穿透点击下层页面/抽屉行（嵌套双可点）；返回键由
 * MenuOverlay 自带 BackHandler 处理，故
 * enableBackHandler=false 防双重消费。visible 在请求存续期
 * 恒 true，开关 morph 由 Md3MenuPopup 的 show 驱动，请求注销
 * （退场播完）后本层随之卸载。
 */
@Composable
private fun SheetEntry(state: SheetHostState, entry: SheetHostState.Entry) {
    when (entry.request.variant) {
        SheetVariant.BOTTOM -> OfficialBottomSheet(state, entry)
        SheetVariant.CENTER -> OfficialDialog(state, entry)
        SheetVariant.RIGHT -> RightPanel(state, entry)
    }
}

@Composable
private fun MenuPopupHostLayer(request: MenuRequest, backEnabled: Boolean) {
    val visible = remember(request.id) { mutableStateOf(true) }
    PopupUtils.PopupLayout(
        visible = visible,
        enableWindowDim = false,
        enableBackHandler = false,
        enterTransition = EnterTransition.None,
        exitTransition = ExitTransition.None,
        renderInRootScaffold = true,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MenuOverlay(request, backEnabled = backEnabled)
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
 * 官方 Md3BottomSheet/Md3Dialog 的正常用法是常驻组合、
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
private fun rememberOfficialSheetShow(
    state: SheetHostState,
    entry: SheetHostState.Entry,
): Boolean {
    val id = entry.request.id
    var entered by remember(id) { mutableStateOf(false) }
    LaunchedEffect(id) { entered = true }
    LaunchedEffect(entry.closing, entered) {
        if (!entry.closing) return@LaunchedEffect
        if (!entered) {
            state.finish(id)
            return@LaunchedEffect
        }
        delay(900L)
        if (entry.closing && state.entries.any { it === entry }) {
            state.finish(id)
        }
    }
    return entered && !entry.closing
}

/**
 * themeWrapper 双包的渲染位一半：BOTTOM/CENTER/RIGHT 宿主
 * renderInRootScaffold=true，内容 lambda 在根 Scaffold 的
 * Md3PopupHost 组合，注册点外层 wrapper 的
 * CompositionLocal（Md3Theme 等）不随行。故渲染 lambda
 * 内部（RightPanel DialogLayout 体、SheetRequestContent、
 * headerBottomContent）再应用一次 req.themeWrapper，容器/
 * 标题/内容同主题；注册点外层保留，容器色/描边/材质参数
 * 在注册位求值靠它。普通请求 wrapper=null 原样渲染。
 */
@Composable
private fun SheetThemed(req: SheetRequest, content: @Composable () -> Unit) {
    val wrapper = req.themeWrapper
    if (wrapper != null) wrapper(content) else content()
}

/**
 * BOTTOM 自渲染标题：官方 Md3BottomSheet 无 titleColor、
 * 标题在内容 lambda 外（根宿主位）渲染，wrapper 主题到不了
 * 标题槽。故 wrapper!=null 时官方 title 传 null，改在
 * headerBottomContent 内 wrapper 中自渲染，照 rc06 官方
 * TitleAndActionsRow 值（BottomSheetContentLayout.kt
 * v0.9.5-rc06:1279-1301）：title4 字号 Medium 居中
 * onSurface，top 6dp / bottom 12dp。无 wrapper 的普通
 * 底抽屉保持官方标题路径不变。
 */
@Composable
private fun SheetSelfTitle(title: String) {
    // 与 Md3BottomSheet 标题槽统一：titleLarge 左对齐。
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.titleLargeEmphasized,
            textAlign = TextAlign.Start,
            color = Md3Theme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun OfficialBottomSheet(state: SheetHostState, entry: SheetHostState.Entry) {
    val req = entry.request
    Md3BottomSheet(
        onDismissRequest = { state.requestDismiss(req.id) },
        show = rememberOfficialSheetShow(state, entry),
        // 有页级录制注入才真采样；无注入/视频之上为 null，
        // 走官方不透明回退，永不采样 SurfaceView。根 popupHost
        // 在页级录制层之外渲染，满足官方「backdrop 排除宿主
        // 与 scrim」要求。
        // 调用方 modifier 先行（fillMaxHeight 分数以全窗为基准）；
        // 高度上限走官方 Md3BottomSheet 内部约束，不再自叠
        // 90% 窗高上限。
        modifier = req.modifier,
        // wrapper 非空时标题改 headerBottomContent 内自渲染
        // （SheetSelfTitle），官方标题槽在 wrapper 外会黑字。
        title = if (req.themeWrapper == null) req.title else null,
        // 官方默认：注册最外层 Scaffold（AppThemeHost 根
        // Scaffold 的 Md3PopupHost），不再自带临时 Scaffold。
        renderInRootScaffold = true,
        sheetMaxWidth = BottomSheetDefaults.maxWidth,
        // 宿主背景色官方：显式 containerColor 优先，否则同
        // Md3BottomSheet 默认（有 backdrop 且支持 shader 时
        // background，否则 Md3BottomSheetDefaults 画布色）。
        containerColor = req.containerColor
            ?: Md3BottomSheetDefaults.containerColor(),
        // 描边 Middle（官方 Md3BottomSheetDefaults.stroke）；
        // material/dimColor 走官方默认（60dp dialogTonal
        // α0.72 染色、黑 20% Scrim）。
        onDismissFinished = { state.finish(req.id) },
        // insideMargin MD3 档（12dp，存量 24dp 退役；
        // 内容自带 padding 不再补偿宿主边距）；outsideMargin 官方。
        insideMargin = Md3BottomSheetDefaults.InsideMargin,
        outsideMargin = BottomSheetDefaults.outsideMargin,
        allowDismiss = req.dismissible,
        // header 走官方 headerBottomContent 槽（标题行之下固定区），
        // 宿主 locals 显式带入（同正文）。
        headerBottomContent = {
            SheetThemed(req) {
                Column {
                    if (req.themeWrapper != null) {
                        req.title?.let { SheetSelfTitle(it) }
                    }
                    req.headerContent?.let { header ->
                        SheetRequestLocals(state, req) { header() }
                    }
                }
            }
        },
    ) {
        SheetRequestContent(state, req)
    }
}

@Composable
private fun OfficialDialog(state: SheetHostState, entry: SheetHostState.Entry) {
    val req = entry.request
    Md3Dialog(
        onDismissRequest = { state.requestDismiss(req.id) },
        show = rememberOfficialSheetShow(state, entry),
        modifier = req.modifier,
        // 官方默认：注册最外层 Scaffold 的 Md3PopupHost。
        renderInRootScaffold = true,
        // 官方 title/summary 槽（官方字阶/色）；String 版
        // AVBoxAlertDialog 经此渲染，旧 composable 槽位版
        // 两者为 null、标题仍在内容区（待调用方迁移）。
        title = req.dialogTitle,
        summary = req.dialogSummary,
        icon = req.dialogIcon?.let { symbol ->
            {
                CookieStateBadge(
                    icon = symbol,
                    size = 52.dp,
                    iconSize = 27.dp,
                    containerColor = androidx.compose.material3.MaterialTheme
                        .colorScheme.tertiaryContainer,
                    contentColor = androidx.compose.material3.MaterialTheme
                        .colorScheme.onTertiaryContainer,
                )
            }
        },
        // 宿主背景色官方 background；material/stroke/dimColor
        // 走官方默认（60dp dialogTonal α0.72、Small 描边、
        // 黑 20% Scrim）。
        containerColor = req.containerColor ?: Md3DialogDefaults.containerColor(),
        onDismissFinished = { state.finish(req.id) },
        outsideMargin = DialogDefaults.outsideMargin,
        insideMargin = DialogDefaults.insideMargin,
        maxWidth = req.panelMaxWidth ?: DialogMaxWidth,
        // largeScreen 走官方默认（DialogDefaults.isLargeScreen
        // 按窗宽判定：小屏底附着、大屏居中），不再强制居中；
        // minWidth 亦官方（原自创 280dp 退役）。
    ) {
        SheetRequestContent(state, req)
    }
}


/**
 * 右侧面板容器（自创例外，官方无右侧抽屉）：靠屏幕右侧、
 * 圆角/Scrim 对齐官方底抽屉档（BottomSheetDefaults
 * .cornerRadius=28dp、黑 20% Scrim，rc06
 * BottomSheetContentLayout.kt:1365 / Md3DialogDefaults
 * .ScrimColor 口径），经官方 DialogLayout 注册根宿主，
 * 挂载首帧 show=false 下一帧 true（同官方时序防整页
 * 模糊/面板不出现），退场滑出播完 finish、看门狗兜底。行内组件仍官方，内容经 SheetRequestContent
 * 喂宿主 locals（关闭回调/嵌套栈）。
 */
@Composable
private fun RightPanel(state: SheetHostState, entry: SheetHostState.Entry) {
    val req = entry.request
    val visible = remember(req.id) { mutableStateOf(true) }
    var entered by remember(req.id) { mutableStateOf(false) }
    LaunchedEffect(req.id) { entered = true }
    val show = entered && !entry.closing
    // 退场：滑出动画播完再 finish；看门狗兜底防请求残留。
    LaunchedEffect(entry.closing, entered) {
        if (!entry.closing) return@LaunchedEffect
        if (!entered) {
            state.finish(req.id)
            return@LaunchedEffect
        }
        delay(320L)
        if (entry.closing && state.entries.any { it === entry }) {
            state.finish(req.id)
        }
    }
    val slide by animateFloatAsState(
        targetValue = if (show) 0f else 1f,
        animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion.defaultSpatial(),
        label = "rightPanelSlide",
    )
    PlatformBackHandler(enabled = !entry.closing) { state.requestDismiss(req.id) }
    // DialogLayout 注册 dialogStates 与官方底抽屉同层同序，
    // 菜单（popupStates）仍在其上、嵌套对话框按注册序叠放；
    // 不用 PopupLayout（会把面板抬到菜单层盖住嵌套菜单）。
    PopupUtils.DialogLayout(
        visible = visible,
        enableWindowDim = false,
        enableAutoLargeScreen = false,
        enterTransition = EnterTransition.None,
        exitTransition = ExitTransition.None,
        renderInRootScaffold = true,
    ) {
        // 渲染位再包 wrapper：容器色/标题/内容同主题（双包，
        // 见 SheetThemed），否则深容器+黑标题+浅行分裂。
        SheetThemed(req) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val panelWidth = req.panelMaxWidth?.coerceIn(320.dp, 560.dp)
                ?: (maxWidth * 0.36f).coerceIn(320.dp, 400.dp)
            // Scrim：MD3 黑 32% 单层（修旧双乘近无遮罩），
            // 随滑入进度淡入；点按关闭。
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = 0.32f * (1f - slide)),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { state.requestDismiss(req.id) },
            )
            // Side sheet 贴边：全高、仅起始侧圆角 16、
            // surfaceContainerLow（调用方显式容器色优先）。
            Column(
                modifier = req.modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = panelWidth * slide)
                    .width(panelWidth)
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
                    )
                    .background(
                        req.containerColor
                            ?: androidx.compose.material3.MaterialTheme
                                .colorScheme.surfaceContainerLow,
                    )
                    // 横屏导航栏/挖孔在侧边：内容吃 systemBars
                    // inset 不被压住（官方宿主内部处理，侧面板自加）。
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                if (req.title != null || req.headerContent != null) {
                    req.title?.let { panelTitle ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = panelTitle,
                                style = androidx.compose.material3.MaterialTheme
                                    .typography.titleLarge,
                                color = Md3Theme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                    ) { state.requestDismiss(req.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        Md3Icons.Symbol.Close1,
                                    ),
                                    contentDescription = null,
                                    tint = Md3Theme.colorScheme.onSurfaceVariantSummary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                    req.headerContent?.let { header ->
                        SheetRequestLocals(state, req) { header() }
                    }
                }
                // 内容区吃满面板剩余高，长内容在面板内滚动，
                // 不撑出屏幕（底抽屉由官方宿主封顶，此处自封）。
                Box(modifier = Modifier.weight(1f)) {
                    SheetRequestContent(state, req)
                }
            }
        }
        }
    }
}

/**
 * 请求内容包装：喂 LocalSheetDismiss/LocalSheetDismissThen 与
 * Miuix LocalContentColor；header 经官方 headerBottomContent
 * 槽固定在标题区，isScrollable 时内容区独立纵滚（与旧宿主
 * 一致，LazyColumn 调用点均传 false）。
 */
@Composable
private fun SheetRequestLocals(
    state: SheetHostState,
    req: SheetRequest,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        // 内容在根 popupHost 位组合，注册点的 CompositionLocal
        // 不随行：宿主/关闭回调/backdrop/模糊抑制必须在此
        // 显式带入。LocalSheetHost 带入后，嵌套请求（抽屉/
        // 对话框内再开菜单/对话框）注册同一栈宿主叠在父层
        // 之上（官方嵌套 dialog 形态），菜单不再退到独立
        // Popup 窗口、嵌套对话框不再另建本地宿主。
        LocalSheetHost provides state,
        LocalSheetDismiss provides { state.requestDismiss(req.id) },
        LocalSheetDismissThen provides { action: () -> Unit -> state.dismissThen(req.id, action) },
        LocalOverlayBlurSuppression provides req.blurSuppression,
        LocalContentColor provides Md3Theme.colorScheme.onSurface,
        content = content,
    )
}

@Composable
private fun SheetRequestContent(state: SheetHostState, req: SheetRequest) {
    // Md3Dialog 无 allowDismiss 参数：不可关闭时官方预测返回
    // 手势完成后若 show 保持 true，面板缩放/变暗进度不会复位。
    // 内容内后注册的 BackHandler 先于官方 NavigationBackHandler
    // 消费返回，只回调不关面板（旧宿主语义）；真机手势待验证。
    if (req.variant == SheetVariant.CENTER && !req.dismissible) {
        PlatformBackHandler { req.onDismissRequest() }
    }
    // 渲染位再包 wrapper（双包见 SheetThemed）：正文行色
    // 与容器/标题同主题，横竖、BOTTOM/CENTER/RIGHT 全覆盖。
    SheetThemed(req) {
    SheetRequestLocals(state, req) {
        Column {
            if (req.isScrollable) {
                // 渐隐宿主统一（弹窗批3）：可滚时底渐隐提示，
                // 终点取容器色，滚到底消失；调用点不再各自拼。
                val scrollState = rememberScrollState()
                val fadeColor = req.containerColor ?: when (req.variant) {
                    SheetVariant.BOTTOM -> Md3BottomSheetDefaults.containerColor()
                    SheetVariant.CENTER -> Md3DialogDefaults.containerColor()
                    SheetVariant.RIGHT ->
                        androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow
                }
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    Column(
                        modifier = Modifier.verticalScroll(scrollState),
                        content = req.content,
                    )
                    if (scrollState.canScrollForward) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(36.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, fadeColor),
                                    ),
                                ),
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.weight(1f, fill = false), content = req.content)
            }
            // footer（对话框按钮行）固定在滚动区之下，长内容
            // 滚动时按钮不消失。
            req.footerContent?.invoke()
        }
    }
    }
}
