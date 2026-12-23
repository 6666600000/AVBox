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
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

/**
 * 边到边顶栏脚手架（feat/miuix）：宿主用 miuix
 * rememberLayerBackdrop 录制内容，顶栏控件在录制层之外经
 * [LocalGlassBackdrop] 采样，得到真实模糊；内容本身不注入
 * [LocalGlassBackdrop]，内容内的玻璃面维持不透明回退、不自
 * 采样（见 GlassTopBar）。内容子树另注入
 * [LocalSheetBackdrop] 供弹窗/菜单请求发起点捕获同一录制层，
 * 交根级 SheetHost 采样（宿主位在注入子树外）。玻璃常开，
 * 始终录制并注入。backgroundColor 被
 * rememberLayerBackdrop 捕获后不再更新，故以 containerColor
 * 为 key 重建（OneDown 主题切换同款教训）。
 *
 * 顶栏本体一律官方 GlassTopAppBar（rc06
 * miuix-glass/GlassTopAppBar.kt），不再自组复合行：
 * [collapseEnabled] 时 expandable 大标题（title1 展开、滚动
 * 折叠 title3 居中，subtitle/progressiveBlur 渐进带/按钮
 * 材质与浮起/标题模糊过渡全官方）；关闭时 expandable=false
 * 紧凑单行（52dp 栏行 + 官方 LargeTitleBottomPadding 4dp，
 * 标题 title3 居中）。复合控件走官方槽位：宽控件（如首页
 * 订阅源胶囊）入 navigationIcon 槽（官方
 * TopAppBarLayout 对该槽全宽测量、不截断，宽度上限由调用方
 * 按 actions 占位自限），次行内容入 [bottomContent]（官方
 * 钉在栏行之下，example GlassPage TabRow/IconPage 搜索框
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
 * GlassTopAppBarDefaults.HorizontalPadding（12dp），标题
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
    // 官方 GlassTopAppBar title/largeTitle 同源：展开大标题与
    // 折叠/紧凑标题同文案；空串 = 无标题复合栏（首页胶囊入
    // navigationIcon 槽）。
    largeTitle: String = "",
    // 官方 GlassTopAppBar subtitle（大标题下副标题，如设置页
    // 版本号，example SettingsPage 同款；不再自创头卡承载）。
    largeSubtitle: String = "",
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.surface,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    // 官方 bottomContent：钉在栏行之下的次行（TabRow/搜索框
    // 形态，example GlassPage/IconPage 同款）；记录/配置分段、
    // 追更星期条走此槽（M10），不自创等价行。注意
    // topBarStartInset 已作用于整个顶栏含 bottomContent，
    // 次行内横距只留页边距、勿重复加 navStart。
    bottomContent: @Composable () -> Unit = {},
    collapseEnabled: Boolean = true,
    topBarStartInset: Dp = 0.dp,
    topBandEnabled: Boolean = true,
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
        // renderInRootScaffold=true 注册根宿主，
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
                val railChrome = LocalNavRailChrome.current
                GlassTopAppBar(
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
                    backdrop = backdrop,
                    scrollBehavior = scrollBehavior,
                    bandBrush = remember(containerColor, topBandEnabled) {
                        if (topBandEnabled) {
                            GlassTopAppBarDefaults.bandBrush(containerColor)
                        } else {
                            SolidColor(Color.Transparent)
                        }
                    },
                    titleAlpha = railChrome.titleAlpha,
                    centerObstructionStart = railChrome.centerObstructionStart(),
                    defaultWindowInsetsPadding = false,
                    navigationIcon = { navigationIcon?.invoke() },
                    actions = actions,
                    bottomContent = bottomContent,
                )
            }
        },
    ) { padding ->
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
                        padding.calculateTopPadding(),
                        padding.calculateBottomPadding(),
                    )
                }
            }
        }
    }
}

/**
 * 全站玻璃顶栏钮统一入口：官方 GlassIconButton 一体（玻璃面、
 * 描边、阴影、按压全官方），直径显式取官方
 * [GlassTopAppBarDefaults.ButtonSize]（44dp），字形 28dp
 * （example 玻璃顶栏钮同档）；返回钮字形按 example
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
    tint: Color = MiuixTheme.colorScheme.onSurface,
    fallbackColor: Color = MiuixTheme.colorScheme.surfaceContainerHigh,
    enabled: Boolean = true,
    size: Dp = GlassTopAppBarDefaults.ButtonSize,
    iconSize: Dp = 28.dp,
    // 透传官方 GlassIconButton 同名参数：默认继承顶栏材质
    // （含 underlay 遮罩，压纯色画布无碍）；压海报的首页
    // 两钮传 false，去 underlay 洗白、用按钮自身柔光玻璃
    // 直接采样 backdrop，与左胶囊同材质。
    inheritTopBarMaterial: Boolean = true,
    // 恒深画布（详情沉浸页返回钮）强制官方深色档材质/描边/
    // style，同 glassTopBarSurface forceDark 口径；同时不继承
    // 顶栏 underlay，避免浅档遮罩洗白。
    forceDark: Boolean = false,
) {
    val isBack = icon.name == MiuixIcons.Symbol.Back.name
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    if (forceDark) {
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
            inheritTopBarMaterial = false,
            style = GlassDefaults.style(true),
            material = GlassMaterials.PuredThinGlassDark,
            stroke = GlassEdgeStrokes.SmallDark,
            backdrop = LocalGlassBackdrop.current,
            size = size,
            fill = fallbackColor,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (isBack) MiuixIcons.Symbol.ChevronBackward else icon,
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
            inheritTopBarMaterial = inheritTopBarMaterial,
            backdrop = LocalGlassBackdrop.current,
            size = size,
            fill = fallbackColor,
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (isBack) MiuixIcons.Symbol.ChevronBackward else icon,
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
