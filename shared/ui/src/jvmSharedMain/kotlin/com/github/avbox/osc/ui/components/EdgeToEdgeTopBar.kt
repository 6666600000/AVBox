package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBarDefaults
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

/**
 * 顶栏行高：官方 TopAppBarDefaults.CollapsedHeight（52dp）。
 * 纯文本标题页走官方 expandable 大标题（largeTitle），复合槽位页
 * 自组小顶栏 title3。
 */
private val TopBarHeight: Dp = TopAppBarDefaults.CollapsedHeight

/**
 * 边到边顶栏脚手架（feat/miuix）：宿主用 miuix
 * rememberLayerBackdrop 录制内容，顶栏槽位（小控件、搜索框）
 * 在录制层之外经 [LocalGlassBackdrop] 采样，得到真实模糊；
 * 内容本身不注入 [LocalGlassBackdrop]，内容内的玻璃面维持
 * 不透明回退、不自采样（见 GlassTopBar）。内容子树另注入
 * [LocalSheetBackdrop] 供弹窗/菜单请求发起点捕获同一录制层，
 * 交根级 SheetHost 采样（宿主位在注入子树外）。玻璃常开，
 * 始终录制并注入。
 * 签名、padding
 * 语义与 TopScrim 不变；TopScrim 在录制层之外叠加，不被采样。
 * backgroundColor 被 rememberLayerBackdrop 捕获后不再更新，
 * 故以 containerColor 为 key 重建（OneDown 主题切换同款教训）。
 *
 * 顶栏本体自组而非 miuix TopAppBar：miuix 0.9.5-rc06 的
 * TopAppBar/SmallTopAppBar 标题槽是 String，承载不了现有
 * titleContent（首页订阅胶囊、搜索框、桌面胶囊等复合控件），
 * bottomContent 又会叠加一整行高度。故宿主换 miuix Scaffold +
 * MiuixScrollBehavior，栏体用 miuix Surface 自组等价行：
 * 几何按官方小顶栏（行高 CollapsedHeight 52dp；无导航图标标题始于
 * TitlePadding 26dp、有则导航图标始于 NavigationIconPadding
 * 16dp 且标题在其后 TitleControlSpacing 12dp、actions 右距
 * ActionIconPadding 16dp、标题槽尾距保留 4dp 不挤复合槽位），
 * 数值直取 TopAppBarDefaults 公开档位，透明底色、状态栏
 * inset 与 topBarStartInset 语义不变。collapseEnabled 时
 * MiuixScrollBehavior 驱动 heightOffset 整栏折叠隐藏
 * （旧 M3 exitUntilCollapsed 对小顶栏即整栏折叠），栏高与
 * Scaffold 给出的 topPadding 同步收缩、内容居中裁剪；
 * 关闭时不接 nestedScroll，栏体 pinned。栏面拖拽折叠与
 * 空白处点击消费同 miuix TopAppBarLayout 行为。
 */
@Composable
fun AppTopBarScaffold(
    titleContent: @Composable () -> Unit = {},
    // 纯文本标题页传 largeTitle：走官方 TopAppBar expandable
    // 大标题（example AdaptiveTopAppBar 窄屏形态，title1 展开
    // 滚动折叠 title3）；复合槽位页（胶囊/搜索框）不传，自组行。
    largeTitle: String? = null,
    // 官方 TopAppBar subtitle（大标题下副标题，如设置页版本号，
    // example SettingsPage 同款；不再自创头卡承载）。
    largeSubtitle: String = "",
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.surface,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {},
    collapseEnabled: Boolean = true,
    topBarStartInset: Dp = 0.dp,
    topScrimEnabled: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.BoxScope.(topPadding: Dp, bottomPadding: Dp) -> Unit,
) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = if (collapseEnabled) {
        MiuixScrollBehavior(state = topAppBarState)
    } else {
        null
    }
    if (!collapseEnabled) {
        SideEffect {
            if (topAppBarState.heightOffset != 0f) topAppBarState.heightOffset = 0f
        }
    }
    val backdrop = key(containerColor) {
        rememberLayerBackdrop(backgroundColor = containerColor)
    }
    val scope = rememberCoroutineScope()
    val dragState = rememberDraggableState { delta ->
        topAppBarState.heightOffset += delta
    }
    Scaffold(
        modifier = if (scrollBehavior != null) {
            modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        } else {
            modifier
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = containerColor,
        // popupHost 走官方默认 MiuixPopupHost：官方
        // GlassDropdownPreference（renderInRootScaffold=false）
        // 的 PopupLayout 挂本页 Scaffold 渲染；SheetHost
        // 抽屉/对话框/AnchoredMenu 管线不变（其 Glass* 以
        // renderInRootScaffold=false 注册到自带 GlassOverlayHost，
        // 不经此处）。此前 popupHost={} 会使官方下拉弹窗
        // 注册后永不渲染。
        // snackbarHost 显式留空：全局 Snackbar 队列只挂根
        // Scaffold 槽（AppThemeHost/DanmuThemeHost），页级
        // （含 pager 预载页）逐个挂槽会多宿主抢同一队列。
        snackbarHost = {},
        topBar = {
          CompositionLocalProvider(
            LocalGlassBackdrop provides backdrop,
          ) {
            if (largeTitle != null) {
                TopAppBar(
                    title = largeTitle,
                    subtitle = largeSubtitle,
                    modifier = Modifier
                        .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                        .padding(start = topBarStartInset),
                    expandable = true,
                    color = Color.Transparent,
                    navigationIcon = { navigationIcon?.invoke() },
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                    defaultWindowInsetsPadding = false,
                )
            } else Surface(
                modifier = Modifier
                    .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                    .padding(start = topBarStartInset)
                    .then(
                        if (collapseEnabled) {
                            Modifier.draggable(
                                state = dragState,
                                orientation = Orientation.Vertical,
                                onDragStopped = { velocity ->
                                    val limit = topAppBarState.heightOffsetLimit
                                    val target = if (
                                        velocity > 500f ||
                                        (velocity > -500f && topAppBarState.collapsedFraction < 0.5f)
                                    ) {
                                        0f
                                    } else {
                                        limit
                                    }
                                    scope.launch {
                                        animate(
                                            initialValue = topAppBarState.heightOffset,
                                            targetValue = target,
                                            animationSpec = if (target == 0f) GlassMotion.barExpand() else GlassMotion.barCollapse(),
                                        ) { value, _ ->
                                            topAppBarState.heightOffset = value
                                        }
                                    }
                                },
                            )
                        } else {
                            Modifier
                        },
                    )
                    .pointerInput(Unit) {
                        detectTapGestures { /* 消费空白处点击，同 miuix TopAppBarLayout */ }
                    },
                color = Color.Transparent,
                contentColor = MiuixTheme.colorScheme.onSurface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .layout { measurable, constraints ->
                            val minHeightPx = TopBarHeight.roundToPx()
                            val placeable = measurable.measure(
                                constraints.copy(
                                    minHeight = minHeightPx,
                                    maxHeight = Constraints.Infinity,
                                ),
                            )
                            val offsetPx = if (collapseEnabled) {
                                topAppBarState.heightOffset.roundToInt()
                                    .coerceIn(-placeable.height, 0)
                            } else {
                                0
                            }
                            layout(placeable.width, placeable.height + offsetPx) {
                                placeable.placeRelative(0, offsetPx / 2)
                            }
                        }
                        .onSizeChanged { size ->
                            val limit = -size.height.toFloat()
                            if (topAppBarState.heightOffsetLimit != limit) {
                                topAppBarState.heightOffsetLimit = limit
                            }
                        }
                        .clipToBounds(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (navigationIcon != null) {
                        Box(
                            modifier = Modifier.padding(
                                start = TopAppBarDefaults.NavigationIconPadding,
                            ),
                        ) { navigationIcon() }
                    } else {
                        Spacer(modifier = Modifier.width(TopAppBarDefaults.TitlePadding))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(
                                start = if (navigationIcon != null) {
                                    TopAppBarDefaults.TitleControlSpacing
                                } else {
                                    0.dp
                                },
                                end = 4.dp,
                            ),
                    ) {
                        titleContent()
                    }
                    Row(
                        modifier = Modifier.padding(end = TopAppBarDefaults.ActionIconPadding),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        actions()
                    }
                }
            }
          }
        },
    ) { padding ->
        val topPadding = padding.calculateTopPadding()
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    // 画布色必须画进录制层内部：layerBackdrop 的
                    // backgroundColor 是录制层底色，主题切换时若只靠
                    // 它/Scaffold 底色，录制层可能继续呈现旧主题的
                    // 黑底（深→浅后卡片白、页面底纯黑）。background
                    // 放在 layerBackdrop 之后即位于录制内容内，随
                    // containerColor 重组即时重绘当前画布色。
                    .background(containerColor),
            ) {
                CompositionLocalProvider(
                    LocalSheetBackdrop provides backdrop,
                ) {
                    content(
                        topPadding,
                        padding.calculateBottomPadding(),
                    )
                }
            }
            if (topScrimEnabled) {
                TopScrim(height = topPadding)
            }
        }
    }
}

@Composable
fun TopScrim(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    height: Dp = with(LocalDensity.current) {
        (statusBarInsetsIgnoringVisibility().getTop(this) * 1.2f).toDp()
    },
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            // 复合槽位约束下最接近官方 GlassTopAppBar 的形态：
            // 栏体本体承载不了复合 titleContent（见上），故渐变
            // 带直取官方 GlassTopAppBarDefaults.bandBrush，
            // 不再手写 alpha 档位。
            .background(GlassTopAppBarDefaults.bandBrush(color)),
    )
}

/**
 * 全站玻璃顶栏钮统一入口：官方 GlassIconButton 一体（玻璃面、
 * 描边、阴影、按压全官方），直径显式取官方
 * [GlassTopAppBarDefaults.ButtonSize]（44dp，不再 40dp 自组
 * 胶囊/IconButton+玻璃面拼装）。无 backdrop 时的 fill 面色
 * 全站统一 surfaceContainerHigh（官方 buttonFill 口径；详情
 * 沉浸压海报时由调用方传深色半透明回退保留）。backdrop 取
 * 宿主注入的录制层真实采样。禁用态官方无 enabled 参数，
 * 以 alpha + disabled 语义 + 点击守卫承接（同旧 Manage 钮）。
 */
@Composable
fun TopBarActionBox(
    icon: VariableSymbol,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MiuixTheme.colorScheme.onSurface,
    fallbackColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    enabled: Boolean = true,
) {
    GlassIconButton(
        onClick = { if (enabled) onClick() },
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .then(
                if (enabled) {
                    Modifier
                } else {
                    Modifier.semantics { disabled() }
                },
            ),
        backdrop = LocalGlassBackdrop.current,
        size = GlassTopAppBarDefaults.ButtonSize,
        fill = fallbackColor,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = contentDescription,
            tint = tint,
        )
    }
}
