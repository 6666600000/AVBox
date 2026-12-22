package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.boot.AppBootstrap
import android.app.Activity
import android.content.Intent
import android.os.Build
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import top.yukonga.miuix.kmp.basic.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.R
import com.github.avbox.osc.server.ControlManager
import com.github.avbox.osc.ui.LivePlayActivity
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.LocalSheetBackdrop
import com.github.avbox.osc.ui.components.LocalSheetHost
import com.github.avbox.osc.ui.components.LocalOverlayBlurSuppression
import com.github.avbox.osc.ui.components.OverlayBlurBox
import com.github.avbox.osc.ui.components.OverlayBlurSuppressionState
import com.github.avbox.osc.ui.components.SheetHost
import com.github.avbox.osc.ui.components.SheetHostState
import com.github.avbox.osc.ui.currentWindowWidthClass
import com.github.avbox.osc.ui.navbar.FloatingNavBar
import com.github.avbox.osc.ui.navbar.GlassTabItem
import com.github.avbox.osc.ui.navbar.NavAxis
import com.github.avbox.osc.ui.navbar.NavMetrics
import com.github.avbox.osc.util.ActivityStack
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarDisplayMode
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.NavigationRailItem
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

private enum class AppTab(val labelRes: StringResource, val icon: VariableSymbol) {
    HOME(Res.string.tab_home, MiuixIcons.Symbol.HomeScreen),
    RECORDS(Res.string.tab_records, MiuixIcons.Symbol.RecentTasks),
    FOLLOWING(Res.string.tab_following, MiuixIcons.Symbol.Starred),
    SETTINGS(Res.string.tab_mine, MiuixIcons.Symbol.Profile),
}

@Composable
fun MainScreen() {
    LaunchedEffect(Unit) { AppBootstrap.start() }
    val boot by AppBootstrap.state.collectAsState()
    Box(modifier = Modifier.fillMaxSize()) {
        MainContent(
            bootErrorMsg = (boot as? AppBootstrap.Boot.Error)?.msg,
        )
    }
}

@Composable
private fun BootErrorDialog(msg: String) {
    // 官方槽位版：GlassDialog title/summary + GlassDialogButton
    // （确认 primary），按钮固定 footer 不随长错误信息滚动。
    AVBoxAlertDialog(
        title = stringResource(Res.string.config_load_failed),
        summary = msg,
        confirmText = stringResource(Res.string.common_retry),
        onConfirm = { AppBootstrap.retry() },
        dismissText = stringResource(Res.string.common_cancel),
        onDismiss = { AppBootstrap.continueOffline() },
        onDismissRequest = {},
        dismissible = false,
    )
}

@Composable
private fun MainContent(bootErrorMsg: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val homeViewModel: HomeViewModel = viewModel()
    val uiSettings by homeViewModel.uiSettings.collectAsStateWithLifecycle()
    val visibleTabs = AppTab.entries.filter { tab ->
        when (tab) {
            AppTab.RECORDS -> !uiSettings.navRecordsHidden
            AppTab.FOLLOWING -> !uiSettings.navFollowingHidden
            else -> true
        }
    }
    val pagerState = rememberPagerState(pageCount = { visibleTabs.size })

    LaunchedEffect(Unit) {
        if (homeViewModel.defaultLiveLaunched) return@LaunchedEffect
        AppBootstrap.state.collect { boot ->
            if (boot is AppBootstrap.Boot.Ready && !homeViewModel.defaultLiveLaunched) {
                homeViewModel.markDefaultLiveLaunched()
                val disabled = BootGuard.takeSafeDisabledNotice()
                if (disabled.isNotEmpty()) {
                    PlatformToast.show(context.getString(R.string.toast_source_auto_disabled), true)
                }
                if (homeViewModel.uiSettings.value.defaultLoadLive) {
                    context.startActivity(Intent(context, LivePlayActivity::class.java))
                }
            }
        }
    }

    LaunchedEffect(pagerState) {
        withFrameNanos { }
        withFrameNanos { }
        pagerState.scrollBy(1f)
        pagerState.scrollBy(-1f)
    }

    PlatformBackHandler {
        if (homeViewModel.onBackPressedOnce()) {
            ActivityStack.getInstance().finishAllActivity()
            ControlManager.get().stopServer()
            (context as? Activity)?.finishAffinity()
        } else {
            PlatformToast.show(context.getString(R.string.toast_press_again_to_exit))
        }
    }

    val sheetHost = remember { SheetHostState() }
    val overlayBlurSuppression = remember { OverlayBlurSuppressionState() }
    val navAnimationEnabled = !uiSettings.navAnimationDisabled
    val navLiveHidden = uiSettings.navLiveHidden
    val homeLayout by homeViewModel.homeLayout.collectAsStateWithLifecycle()

    val selectTab: (Int) -> Unit = { index ->
        scope.launch {
            if (navAnimationEnabled) {
                pagerState.animateScrollToPage(index)
            } else {
                pagerState.scrollToPage(index)
            }
        }
    }
    // 玻璃常开；仅系统不支持模糊（Android 12 以下）时回退实色导航。
    val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    // 宿主录制（miuix 官方接线）：pager 内容被 layerBackdrop 录制，
    // 悬浮导航栏在录制层之外采样得到真实模糊。miuix layerBackdrop
    // 录制范围是整个 pager；
    // backgroundColor 被捕获后不再更新，以底色为 key 重建，
    // 避免主题切换后录制层仍涂旧色（OneDown 同款教训）。
    // 不向 pager 注入 LocalGlassBackdrop：内容内的玻璃面维持
    // 不透明回退、不自采样；各页顶栏由 AppTopBarScaffold 自行录制。
    // pager backdrop 经 LocalSheetBackdrop 注入，供弹窗/菜单
    // 请求发起点捕获交 SheetHost 采样（各页 AppTopBarScaffold
    // 会以其页级录制覆盖；无顶栏脚手架的页回退到此 pager 录制）。
    // 系统不支持模糊时 pager 未录制，注入 null 走不透明回退。
    val glassBackdropBgColor = MiuixTheme.colorScheme.surface
    val glassBackdrop = key(glassBackdropBgColor) {
        rememberLayerBackdrop(backgroundColor = glassBackdropBgColor)
    }
    val layoutDirection = LocalLayoutDirection.current

    val navAxis = NavMetrics.axisFor(currentWindowWidthClass())
    val railMode = navAxis == NavAxis.Vertical
    val surfaceNavVisible = !blurSupported
    val navBarsPadding = WindowInsets.navigationBars.asPaddingValues()
    val navBandExtent = NavMetrics.BAND_EXTENT_DP.dp
    val navReserve = NavMetrics.reserveDp(blurSupported, navAxis).dp
    val pageContentPadding: PaddingValues = when {
        railMode -> PaddingValues(
            start = navReserve + navBarsPadding.calculateStartPadding(layoutDirection),
            bottom = navBarsPadding.calculateBottomPadding(),
        )

        blurSupported -> PaddingValues(
            bottom = navBarsPadding.calculateBottomPadding() + navReserve,
        )

        else -> PaddingValues(0.dp)
    }
    val tabLabels = visibleTabs.map { stringResource(it.labelRes) }
    val glassTabs = remember(tabLabels) {
        // 全 tab 图标同档官方 FloatingNavigationBarDefaults.IconSize(28dp)，
        // Records 不再 1.18× 放大。
        visibleTabs.mapIndexed { index, tab -> GlassTabItem(tab.icon, tabLabels[index]) }
    }
    val liveActionLabel = stringResource(Res.string.common_live)
    val liveActionItem = remember(liveActionLabel) { GlassTabItem(MiuixIcons.Symbol.Tv, liveActionLabel) }
    // NavigationBar/RailItem 只收 ImageVector：Symbol 静态化一次并缓存，避免每次重组重建。
    val tabIconVectors = remember { AppTab.entries.associateWith { it.icon.toImageVector() } }
    val liveIconVector = remember(liveActionItem) { liveActionItem.icon.toImageVector() }
    val openLive: () -> Unit = remember(context) {
        { context.startActivity(Intent(context, LivePlayActivity::class.java)) }
    }
    CompositionLocalProvider(
        LocalSheetHost provides sheetHost,
        LocalSheetBackdrop provides if (blurSupported) glassBackdrop else null,
        LocalOverlayBlurSuppression provides overlayBlurSuppression,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            OverlayBlurBox(panelCollapse = sheetHost.panelCollapse) {
                Scaffold(
                    containerColor = MiuixTheme.colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    // 不接管弹窗宿主：SheetHost 为唯一宿主（同 AppTopBarScaffold）。
                    popupHost = {},
                    bottomBar = {
                        if (surfaceNavVisible && !railMode) {
                            // 窄屏实色底栏（系统不支持模糊时）：Miuix basic
                            // NavigationBar，替代 MD3 ShortNavigationBar。
                            // IconOnly 与玻璃栏一致仅图标（label 参数
                            // 保留，语义树仍有名称）；图标为 Miuix Symbol
                            // 静态化的 ImageVector（tabIconVectors 缓存），
                            // 同宽屏 NavigationRail 接线；底色取 miuix
                            // surfaceContainerHigh，无分隔线，导航栏
                            // inset 由组件默认处理（同旧组件）。
                            NavigationBar(
                                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                                showDivider = false,
                                mode = NavigationBarDisplayMode.IconOnly,
                            ) {
                                visibleTabs.forEachIndexed { index, tab ->
                                    if (!navLiveHidden && index == NavMetrics.actionSlotFor(visibleTabs.size)) {
                                        NavigationBarItem(
                                            selected = false,
                                            onClick = openLive,
                                            icon = liveIconVector,
                                            label = liveActionItem.label,
                                        )
                                    }
                                    NavigationBarItem(
                                        selected = pagerState.targetPage == index,
                                        onClick = { selectTab(index) },
                                        icon = tabIconVectors.getValue(tab),
                                        label = stringResource(tab.labelRes),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (blurSupported) {
                                    Modifier.layerBackdrop(glassBackdrop)
                                } else {
                                    Modifier
                                }
                            )
                            // 同 EdgeToEdgeTopBar：当前画布色画进录制层
                            // 内部，深→浅切换时不依赖录制层捕获的旧
                            // backgroundColor，避免整页底残留纯黑。
                            .background(glassBackdropBgColor),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = navAnimationEnabled,
                            beyondViewportPageCount = 3,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (blurSupported) Modifier else Modifier.padding(innerPadding)),
                        ) { page ->
                            val pageLifecycleOwner = rememberLifecycleOwner(
                                maxLifecycle = if (page == pagerState.targetPage) {
                                    Lifecycle.State.RESUMED
                                } else {
                                    Lifecycle.State.STARTED
                                }
                            )
                            CompositionLocalProvider(LocalLifecycleOwner provides pageLifecycleOwner) {
                                when (visibleTabs.getOrElse(page) { AppTab.HOME }) {
                                    AppTab.HOME -> HomePage(homeViewModel, pageContentPadding)
                                    AppTab.RECORDS -> RecordsPageHost(contentPadding = pageContentPadding)
                                    AppTab.FOLLOWING -> FollowingPageHost(contentPadding = pageContentPadding)
                                    AppTab.SETTINGS -> SettingsPageHost(contentPadding = pageContentPadding)
                                }
                            }
                        }
                    }
                }
                if (blurSupported) {
                    val homeHorizontal = homeLayout == HomeLayout.Horizontal
                    if (navAxis == NavAxis.Horizontal && !homeHorizontal) {
                        val scrimColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.9f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(navBandExtent)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(0f to Color.Transparent, 1f to scrimColor)),
                        )
                    }
                    Box(
                        modifier = if (navAxis == NavAxis.Horizontal) {
                            val slotCount = visibleTabs.size + if (navLiveHidden) 0 else 1
                            Modifier
                                .align(Alignment.BottomCenter)
                                .width((slotCount * 76 + 8).dp)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(bottom = NavMetrics.MARGIN_DP.dp)
                        } else {
                            Modifier
                                .align(Alignment.CenterStart)
                                .windowInsetsPadding(WindowInsets.systemBars)
                                .padding(vertical = 16.dp)
                                .padding(start = NavMetrics.MARGIN_DP.dp)
                        },
                    ) {
                        FloatingNavBar(
                            backdrop = glassBackdrop,
                            axis = navAxis,
                            selectedTabIndex = { pagerState.targetPage },
                            onTabSelected = selectTab,
                            tabs = glassTabs,
                            interactive = { true },
                            actionItem = if (navLiveHidden) null else liveActionItem,
                            onActionClick = openLive,
                        )
                    }
                }
                if (surfaceNavVisible && railMode) {
                    // 宽屏实色轨（系统不支持模糊时）：Miuix basic NavigationRail
                    // 形态，替代 MD3 NavigationRail。仅图标与玻璃栏
                    // 一致：官方 Rail 无 IconOnly 模式，label 传空
                    // 不显文字，名称经 semantics contentDescription
                    // 保留无障碍。minWidth 锁 NavMetrics 预留宽度，
                    // 布局契约不变；图标为 Miuix Symbol 静态化的
                    // ImageVector（tabIconVectors 缓存），直播 action
                    // 槽位与选中语义原样保留。insets 由父级
                    // windowInsetsPadding 处理，故关默认 insets padding。
                    NavigationRail(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.systemBars),
                        color = MiuixTheme.colorScheme.surfaceContainerHigh,
                        showDivider = false,
                        defaultWindowInsetsPadding = false,
                        minWidth = NavMetrics.SURFACE_RAIL_WIDTH_DP.dp,
                    ) {
                        visibleTabs.forEachIndexed { index, tab ->
                            if (!navLiveHidden && index == NavMetrics.actionSlotFor(visibleTabs.size)) {
                                NavigationRailItem(
                                    selected = false,
                                    onClick = openLive,
                                    icon = liveIconVector,
                                    label = "",
                                    modifier = Modifier.semantics {
                                        contentDescription = liveActionItem.label
                                    },
                                )
                            }
                            val tabLabel = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = pagerState.currentPage == index,
                                onClick = { selectTab(index) },
                                icon = tabIconVectors.getValue(tab),
                                label = "",
                                modifier = Modifier.semantics {
                                    contentDescription = tabLabel
                                },
                            )
                        }
                    }
                }
            }
            SheetHost(sheetHost)
            // 启动错误对话框在注入子树内发起，捕获 pager backdrop
            // 真采样（此前在 MainContent 外、宿主恒 null 不透明）。
            if (bootErrorMsg != null) {
                BootErrorDialog(bootErrorMsg)
            }
        }
    }
}
