package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3host.Md3ScrollBehavior
import com.github.avbox.osc.ui.md3host.Scaffold
import com.github.avbox.osc.ui.md3host.rememberTopAppBarState
import com.github.avbox.osc.ui.md3host.TonalIconButton
import com.github.avbox.osc.ui.md3host.Md3TopAppBar
import com.github.avbox.osc.ui.md3host.Md3TopAppBarDefaults
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3host.TonalDefaults
import com.github.avbox.osc.ui.md3host.EdgeStrokes
import com.github.avbox.osc.ui.md3host.TonalMaterials
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

/**
 * 边到边顶栏脚手架（feat/miuix）：宿主用 miuix
 * rememberLayerBackdrop 录制内容，顶栏控件在录制层之外经
 * [LocalGlassBackdrop] 采样，得到真实模糊；内容本身不注入
 * [LocalGlassBackdrop]，内容内的玻璃面维持不透明回退、不自
 * 采样（见 TonalTopBar）。内容子树另注入
 * [LocalSheetBackdrop] 供弹窗/菜单请求发起点捕获同一录制层，
 * 交根级 SheetHost 采样（宿主位在注入子树外）。玻璃常开，
 * 始终录制并注入。backgroundColor 被
 * rememberLayerBackdrop 捕获后不再更新，故以 containerColor
 * 为 key 重建（OneDown 主题切换同款教训）。
 *
 * 顶栏本体一律官方 Md3TopAppBar（rc06
 * miuix-glass/Md3TopAppBar.kt），不再自组复合行：
 * [collapseEnabled] 时 expandable 大标题（title1 展开、滚动
 * 折叠 title3 居中，subtitle/progressiveBlur 渐进带/按钮
 * 材质与浮起/标题模糊过渡全官方）；关闭时 expandable=false
 * 紧凑单行（52dp 栏行 + 官方 LargeTitleBottomPadding 4dp，
 * 标题 title3 居中）。复合控件走官方槽位：宽控件（如首页
 * 订阅源胶囊）入 navigationIcon 槽（官方
 * TopAppBarLayout 对该槽全宽测量、不截断，宽度上限由调用方
 * 按 actions 占位自限），次行内容入 [bottomContent]（官方
 * 钉在栏行之下，example tonal page TabRow/IconPage 搜索框
 * 同款）；标题槽是 String，承载不了复合控件，不再为此自创
 * titleContent 行。[largeTitle] 传空串即无标题复合栏（首页）。
 * 搜索框不入顶栏任何槽位：官方 SearchBar 自带
 * inputField/outsideEndAction/content 结构，入页面内容区
 * （见 SearchScreen），展开内容由其 content 承接。
 *
 * insets 同 example appPageTopBarInsets 分工：contentModifier
 * 承担状态栏顶（忽略可见性，保栏高稳定）+
 * displayCutout/navigationBars 横向 + [topBarStartInset]
 * （宽屏竖轨预留），defaultWindowInsetsPadding=false 防官方
 * 内部横向 inset 重复；玻璃控件横向内缩官方
 * Md3TopAppBarDefaults.HorizontalPadding（12dp），标题
 * TitlePadding 26dp。宽屏竖轨收起胶囊压栏时标题让位经
 * [LocalNavRailChrome]（titleAlpha/centerObstructionStart，
 * example AppContent 同款）。[topBandEnabled]=false 时关
 * progressiveBlur 且 bandBrush 传透明（首页横版 Hero 海报
 * 压顶不叠渐变带，同旧 topScrimEnabled=false 语义）；其余
 * 页面官方 bandBrush 以 containerColor 取档（HyperOS 色板
 * 不变）。
 */
@Composable
fun AppTopBarScaffold(
    // 官方 Md3TopAppBar title/largeTitle 同源：展开大标题与
    // 折叠/紧凑标题同文案；空串 = 无标题复合栏（首页胶囊入
    // navigationIcon 槽）。
    largeTitle: String = "",
    // 官方 Md3TopAppBar subtitle（大标题下副标题，如设置页
    // 版本号，example SettingsPage 同款；不再自创头卡承载）。
    largeSubtitle: String = "",
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.surface,
    navigationIcon: (@Composable () -> Unit)? = null,
    // null = 无 actions（与 navigationIcon 同为 null 时顶栏
    // 展开态省 64dp 空栏行，见 Md3TopAppBar.hasBarContent）。
    actions: (@Composable RowScope.() -> Unit)? = null,
    // 官方 bottomContent：钉在栏行之下的次行（TabRow/搜索框
    // 形态，example tonal page/IconPage 同款）；记录/配置分段、
    // 追更星期条走此槽（M10），不自创等价行。注意
    // topBarStartInset 已作用于整个顶栏含 bottomContent，
    // 次行内横距只留页边距、勿重复加 navStart。
    bottomContent: @Composable () -> Unit = {},
    collapseEnabled: Boolean = true,
    // 同行标题（记录页）：28 Bold 与 actions 同行、吸顶缩 22。
    inlineTitle: Boolean = false,
    topBarStartInset: Dp = 0.dp,
    topBandEnabled: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.BoxScope.(topPadding: Dp, bottomPadding: Dp) -> Unit,
) {
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = if (collapseEnabled) {
        Md3ScrollBehavior(state = topAppBarState)
    } else {
        null
    }
    if (!collapseEnabled) {
        SideEffect {
            if (topAppBarState.heightOffset != 0f) topAppBarState.heightOffset = 0f
        }
    }
    Scaffold(
        modifier = if (scrollBehavior != null) {
            modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
        } else {
            modifier
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = containerColor,
        // popupHost 走官方默认 Md3PopupHost：官方
        // Md3DropdownPreference（renderInRootScaffold=false）
        // 的 PopupLayout 挂本页 Scaffold 渲染；SheetHost
        // 抽屉/对话框/AnchoredMenu 管线不变（其 Md3* 以
        // renderInRootScaffold=true 注册根宿主，
        // 不经此处）。此前 popupHost={} 会使官方下拉弹窗
        // 注册后永不渲染。
        // snackbarHost 显式留空：全局 Snackbar 队列只挂根
        // Scaffold 槽（AppThemeHost/DanmuThemeHost），页级
        // （含 pager 预载页）逐个挂槽会多宿主抢同一队列。
        snackbarHost = {},
        topBar = {
            run {
                val railChrome = LocalNavRailChrome.current
                Md3TopAppBar(
                    title = largeTitle,
                    largeTitle = largeTitle,
                    subtitle = largeSubtitle,
                    contentModifier = Modifier
                        .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                        .windowInsetsPadding(
                            WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
                        )
                        .windowInsetsPadding(
                            WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal),
                        )
                        .padding(start = topBarStartInset),
                    expandable = collapseEnabled,
                    progressiveBlur = topBandEnabled,
                    scrollBehavior = scrollBehavior,
                    // 设置精致化⑩：折叠实底 surface+底描边，
                    // 渐变色带透字退役（bandBrush=null 走实底）；
                    // hero 压顶页仍透明。
                    bandBrush = if (topBandEnabled) {
                        null
                    } else {
                        SolidColor(Color.Transparent)
                    },
                    titleStartInset = if (navigationIcon != null) {
                        16.dp + Md3TopAppBarDefaults.ButtonSize + 8.dp
                    } else {
                        16.dp
                    },
                    titleAlpha = railChrome.titleAlpha,
                    centerObstructionStart = railChrome.centerObstructionStart(),
                    defaultWindowInsetsPadding = false,
                    hasBarContent = navigationIcon != null || actions != null,
                    inlineTitle = inlineTitle,
                    navigationIcon = { navigationIcon?.invoke() },
                    actions = { actions?.invoke(this) },
                    bottomContent = bottomContent,
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(containerColor),
            ) {
                content(
                    padding.calculateTopPadding(),
                    padding.calculateBottomPadding(),
                )
            }
        }
    }
}

/**
 * 固定展开高 topPad：Spacer 型滚动页（设置主页/子页）首距
 * 用展开态栏高恒定，不随折叠实时收缩的 topPad 双重计入
 * （栏体收缩 + Spacer 收缩致内容与栏底脱节留空白带）。
 * 取历次 topPad 最大值即展开高（首帧大标题未测高时偏小，
 * 测高后自动补齐）；容器 padding 型页（记录/配置）不走
 * 此助手，仍用实时 topPad 随栏收缩扩容。
 */
@Composable
fun rememberExpandedTopPad(topPad: Dp): Dp {
    var expanded by remember { mutableStateOf(0.dp) }
    if (topPad > expanded) {
        SideEffect { expanded = topPad }
    }
    return maxOf(expanded, topPad)
}

/**
 * 全站玻璃顶栏钮统一入口：官方 TonalIconButton 一体（玻璃面、
 * 描边、阴影、按压全官方），直径显式取官方
 * [Md3TopAppBarDefaults.ButtonSize]（48dp），字形 24dp
 * （与标题 28/22 档和谐搭配，不与标题同大抢重）；返回钮字形按 example
 * BackNavigationIcon 玻璃档换 ChevronBackward（调用方传
 * Back 时在此统一映射，RTL 镜像），不再用非玻璃档 Back。
 * 无 backdrop 时的 fill 面色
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
    tint: Color = Md3Theme.colorScheme.onSurface,
    fallbackColor: Color = Md3Theme.colorScheme.surfaceContainerHigh,
    enabled: Boolean = true,
    size: Dp = Md3TopAppBarDefaults.ButtonSize,
    iconSize: Dp = 24.dp,
    // 透传官方 TonalIconButton 同名参数：默认继承顶栏材质
    // （含 underlay 遮罩，压纯色画布无碍）；压海报的首页
    // 两钮传 false，去 underlay 洗白、用按钮自身柔光玻璃
    // 直接采样 backdrop，与左胶囊同材质。
    inheritTopBarMaterial: Boolean = true,
    // 恒深画布（详情沉浸页返回钮）强制官方深色档材质/描边/
    // style，同 tonalTopBarSurface forceDark 口径；同时不继承
    // 顶栏 underlay，避免浅档遮罩洗白。
    forceDark: Boolean = false,
) {
    val isBack = icon.name == Md3Icons.Symbol.Back.name
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    if (forceDark) {
        TonalIconButton(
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
            inheritTopBarMaterial = false,
            style = TonalDefaults.style(true),
            material = TonalMaterials.TonalDark,
            stroke = EdgeStrokes.SmallDark,
            size = size,
            fill = fallbackColor,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (isBack) Md3Icons.Symbol.ChevronBackward else icon,
                ),
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        if (isBack && isRtl) scaleX = -1f
                    },
            )
        }
    } else {
        TonalIconButton(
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
            inheritTopBarMaterial = inheritTopBarMaterial,
            size = size,
            fill = fallbackColor,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (isBack) Md3Icons.Symbol.ChevronBackward else icon,
                ),
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        if (isBack && isRtl) scaleX = -1f
                    },
            )
        }
    }
}
