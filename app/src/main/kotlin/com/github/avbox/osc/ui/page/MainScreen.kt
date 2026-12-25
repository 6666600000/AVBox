package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.boot.AppBootstrap
import android.app.Activity
import android.content.Intent
import android.os.Build
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.github.avbox.osc.ui.md3host.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.R
import com.github.avbox.osc.server.ControlManager
import com.github.avbox.osc.ui.LivePageController
import com.github.avbox.osc.ui.LivePlayActivity
import com.github.avbox.osc.ui.LivePlayViewModel
import com.github.avbox.osc.ui.LiveScreen
import com.github.avbox.osc.ui.base.BaseActivity
import com.github.avbox.osc.ui.PageRoute
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.LocalNavRailChrome
import com.github.avbox.osc.ui.components.NavRailChrome
import com.github.avbox.osc.ui.components.LocalSheetHost
import com.github.avbox.osc.ui.components.LocalOverlayBlurSuppression
import com.github.avbox.osc.ui.components.OverlayBlurSuppressionState
import com.github.avbox.osc.ui.components.SheetHost
import com.github.avbox.osc.ui.components.SheetHostState
import com.github.avbox.osc.ui.currentWindowWidthClass
import com.github.avbox.osc.ui.navbar.FloatingNavBar
import com.github.avbox.osc.ui.navbar.NavRailOverlay
import com.github.avbox.osc.ui.navbar.NavAxis
import com.github.avbox.osc.ui.navbar.NavMetrics
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.util.ActivityStack
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3host.NavigationItem
import com.github.avbox.osc.ui.md3host.rememberMd3NavigationRailState
import com.github.avbox.osc.ui.md3.Md3Theme
import kotlinx.coroutines.launch
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons

// pager 四页与底栏顺序一致：首页/直播/记录/设置。
// 直播内嵌 pager 页（LivePageController 宿主），不再跳独立
// Activity；记录页 B 深化追更合并三段，底栏无追剧 tab。
// 图标全实心字形：Tv 本身描边形，故直播用实心 ShortVideo
// （实心屏+播放三角），与首页/记录/设置实心字形统一。
private enum class AppTab(val labelRes: StringResource, val icon: VariableSymbol) {
    HOME(Res.string.tab_home, Md3Icons.Symbol.HomeScreen),
    LIVE(Res.string.common_live, Md3Icons.Symbol.ShortVideo),
    RECORDS(Res.string.tab_records, Md3Icons.Symbol.RecentTasks),
    SETTINGS(Res.string.settings_title, Md3Icons.Symbol.Settings),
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
    // 官方槽位版：Md3Dialog title/summary + Md3DialogButton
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
            AppTab.LIVE -> !uiSettings.navLiveHidden
            AppTab.RECORDS -> !uiSettings.navRecordsHidden
            else -> true
        }
    }
    val pagerState = rememberPagerState(pageCount = { visibleTabs.size })

    // 导航自定义隐藏页后 pager 钳制：visibleTabs 缩减时页下标
    // 与 tab 身份脱钩（停在追更页关记录、停在我的页关任一页
    // 都会错位/超界，选中态与实际页不一致）。按身份对齐：
    // 当前 tab 仍可见则滚到其新下标；当前 tab 本身被隐藏则
    // 下标钳制到新范围末页。无动画直达，避免隐藏瞬间滑页。
    var previousVisibleTabs by remember { mutableStateOf<List<AppTab>?>(null) }
    LaunchedEffect(visibleTabs) {
        val previous = previousVisibleTabs
        previousVisibleTabs = visibleTabs
        if (previous == null || previous == visibleTabs) return@LaunchedEffect
        val currentTab = previous.getOrNull(pagerState.currentPage)
        val target = currentTab?.let { visibleTabs.indexOf(it) }
            ?.takeIf { it >= 0 }
            ?: pagerState.currentPage.coerceIn(0, visibleTabs.lastIndex)
        if (target != pagerState.currentPage) {
            pagerState.scrollToPage(target)
        }
    }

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
                    val liveIndex = AppTab.entries.filter { tab ->
                        when (tab) {
                            AppTab.LIVE ->
                                !homeViewModel.uiSettings.value.navLiveHidden
                            AppTab.RECORDS ->
                                !homeViewModel.uiSettings.value.navRecordsHidden
                            else -> true
                        }
                    }.indexOf(AppTab.LIVE)
                    if (liveIndex >= 0) {
                        pagerState.scrollToPage(liveIndex)
                    } else {
                        context.startActivity(Intent(context, LivePlayActivity::class.java))
                    }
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

    // 直播内嵌宿主：controller 与 Main 同生命周期，首次滑到直播页
    // 才 start（频道加载+内核），离开暂停、回来 takeover 续播；
    // 全屏时藏底栏并锁 pager 横滑，返回逐层退、根层回首页。
    val activity = context as? BaseActivity
    val currentVisibleTabs by rememberUpdatedState(visibleTabs)
    val liveVm = remember { LivePlayViewModel() }
    val liveController = remember(activity, liveVm) {
        activity?.let { act ->
            LivePageController(
                activity = act,
                vm = liveVm,
                embedded = true,
                onExit = {
                    val homeIndex = currentVisibleTabs.indexOf(AppTab.HOME)
                        .coerceAtLeast(0)
                    scope.launch { pagerState.animateScrollToPage(homeIndex) }
                },
            )
        }
    }
    val liveState by liveVm.state.collectAsStateWithLifecycle()
    val liveFullBox = liveState.frame.isFullBox
    val liveIsTarget = visibleTabs.getOrNull(pagerState.targetPage) == AppTab.LIVE
    val currentLiveIsTarget by rememberUpdatedState(liveIsTarget)
    LaunchedEffect(liveIsTarget, liveController) {
        liveController?.setPageActive(liveIsTarget)
    }
    val orientation = LocalConfiguration.current.orientation
    LaunchedEffect(orientation, liveController) {
        liveController?.onConfigurationChanged()
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, liveController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME ->
                    if (currentLiveIsTarget) liveController?.onResume()
                Lifecycle.Event.ON_PAUSE -> liveController?.onPause()
                Lifecycle.Event.ON_DESTROY -> liveController?.destroy()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    PlatformBackHandler(enabled = liveIsTarget && liveController != null) {
        liveController?.handleBack()
    }

    val sheetHost = remember { SheetHostState() }
    val overlayBlurSuppression = remember { OverlayBlurSuppressionState() }
    val navAnimationEnabled = !uiSettings.navAnimationDisabled

    val selectTab: (Int) -> Unit = { index ->
        scope.launch {
            if (navAnimationEnabled) {
                pagerState.animateScrollToPage(
                    index,
                    animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion.defaultSpatial(),
                )
            } else {
                pagerState.scrollToPage(index)
            }
        }
    }
    val surfaceColor = Md3Theme.colorScheme.surface
    val layoutDirection = LocalLayoutDirection.current

    val navAxis = NavMetrics.axisFor(currentWindowWidthClass())
    val railMode = navAxis == NavAxis.Vertical
    val navBarsPadding = WindowInsets.navigationBars.asPaddingValues()
    // 宽屏竖轨官方 Md3NavigationRail：窗宽 >= 1200dp 展开
    // 面板、以下收起为顶部胶囊（example
    // shouldExpandNavigationRail 同款；跨阈值时回到该默认，
    // 阈值内用户手动展开/收起保留）。
    val windowWidthDp = LocalConfiguration.current.screenWidthDp
    val railExpandedDefault = NavMetrics.railExpandedForWidth(windowWidthDp)
    val railState = rememberMd3NavigationRailState(
        initialExpanded = railExpandedDefault,
    )
    LaunchedEffect(railExpandedDefault) {
        railState.expanded = railExpandedDefault
    }
    // 内容起始预留随展开/收起动画（300ms 同官方 rail morph
    // 时长）：展开预留 Margin+ExpandedWidth，收起胶囊压顶栏
    // 行不预留。PaddingValues 架构下预留值在组合期读取，
    // morph 期间页面随预留重组（example 以 layout 期 inset
    // 避免，本地页架构不支持，见汇报取舍）。
    val railReserve by animateDpAsState(
        targetValue = NavMetrics.railReserveDp(railState.expanded).dp,
        animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion.defaultSpatial(),
        label = "railReserve",
    )
    val pageContentPadding: PaddingValues = when {
        railMode -> PaddingValues(
            start = railReserve + navBarsPadding.calculateStartPadding(layoutDirection),
            bottom = navBarsPadding.calculateBottomPadding(),
        )

        else -> PaddingValues(
            bottom = navBarsPadding.calculateBottomPadding() +
                NavMetrics.bottomReserveDp(navAxis).dp,
        )
    }
    val entryLabels = visibleTabs.map { stringResource(it.labelRes) }
    val searchActionLabel = stringResource(Res.string.common_search)
    // NavigationItem 只收 ImageVector：Symbol 静态化一次并缓存，避免每次重组重建。
    val entryIconVectors = remember {
        AppTab.entries.associateWith { entry -> entry.icon.toImageVector() }
    }
    val searchIconVector = remember { Md3Icons.Symbol.Search.toImageVector() }
    val navItems = remember(visibleTabs, entryLabels) {
        visibleTabs.mapIndexed { index, entry ->
            NavigationItem(icon = entryIconVectors.getValue(entry), label = entryLabels[index])
        }
    }
    val openSearch: () -> Unit = remember(context) {
        { PageRoute.SEARCH.start(context) }
    }
    // 底栏条目与 pager 页一一对应（直播已入 pager）。
    val selectedEntryIndex = pagerState.targetPage
        .coerceIn(0, visibleTabs.lastIndex.coerceAtLeast(0))
    val selectEntry: (Int) -> Unit = { index -> selectTab(index) }
    CompositionLocalProvider(
        // 竖轨收起胶囊压顶栏时标题让位（example AppContent
        // primaryTitleAlpha/centerObstructionStart 同款）；
        // 横栏模式恒不透明/无避让。
        // Wide rail 贴边占宽由 pageContentPadding 预留，
        // 不再压顶栏中心：标题恒不透明、无避让。
        LocalNavRailChrome provides NavRailChrome(
            titleAlpha = { 1f },
            centerObstructionStart = { Dp.Unspecified },
        ),
        LocalSheetHost provides sheetHost,
        LocalOverlayBlurSuppression provides overlayBlurSuppression,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                    containerColor = Md3Theme.colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {},
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(surfaceColor),
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = navAnimationEnabled && !liveFullBox,
                            beyondViewportPageCount = 1,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) { page ->
                            val pageLifecycleOwner = rememberLifecycleOwner(
                                maxLifecycle = if (page == pagerState.targetPage) {
                                    Lifecycle.State.RESUMED
                                } else {
                                    Lifecycle.State.STARTED
                                }
                            )
                            // Fade-through 顶层转场：页偏移驱动
                            // alpha/缩放（出场淡出微缩、入场淡入放大），
                            // 手势滑页与程序切换同口径。
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        // 偏移在图层期读取：滑页逐帧只重绘
                                        // 图层，不重组整页内容（此前组合期读
                                        // currentPageOffsetFraction 每帧重组四页）。
                                        val pageOffset = kotlin.math.abs(
                                            (pagerState.currentPage - page) +
                                                pagerState.currentPageOffsetFraction,
                                        ).coerceIn(0f, 1f)
                                        alpha = 1f - pageOffset
                                        val scale = 0.92f + 0.08f * (1f - pageOffset)
                                        scaleX = scale
                                        scaleY = scale
                                    },
                            ) {
                            CompositionLocalProvider(LocalLifecycleOwner provides pageLifecycleOwner) {
                                when (visibleTabs.getOrElse(page) { AppTab.HOME }) {
                                    AppTab.HOME -> HomePage(homeViewModel, pageContentPadding)
                                    AppTab.LIVE -> Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(
                                                if (liveFullBox) {
                                                    PaddingValues(0.dp)
                                                } else {
                                                    pageContentPadding
                                                },
                                            ),
                                    ) {
                                        if (liveController != null) {
                                            LiveScreen(
                                                state = liveState,
                                                actions = remember(liveController) {
                                                    liveController.liveActions()
                                                },
                                            )
                                        }
                                    }
                                    AppTab.RECORDS -> RecordsPageHost(
                                        contentPadding = pageContentPadding,
                                        showFollowing = !uiSettings.navFollowingHidden,
                                        onGoHome = {
                                            selectTab(
                                                visibleTabs.indexOf(AppTab.HOME)
                                                    .coerceAtLeast(0),
                                            )
                                        },
                                    )
                                    AppTab.SETTINGS -> SettingsPageHost(contentPadding = pageContentPadding)
                                }
                            }
                            }
                        }
                    }
                }
                // 窄屏悬浮底栏 D 案：导航胶囊 + 独立搜索圆钮，
                // 直播与其他 tab 同列，搜索钮走既有 openSearch
                // （与首页 SearchBar 并存同动作）；宽屏竖轨
                // Md3NavigationRail 不套悬浮，直播同列入轨，
                // 搜索独立钮右下锚定。偏好设置导航栏自定义
                // 开关过滤 visibleTabs 两形态共用。二级页
                // （详情/直播/搜索/设置子页）为独立 Activity，
                // 无底栏，显隐规则不变。
                if (liveFullBox) {
                    // 直播全屏：底栏/竖轨全藏，播放面占满。
                } else if (!railMode) {
                    // Snackbar 避让悬浮导航占位（官方 bottomBar 槽语义）。
                    AppSnackbar.BottomAvoidance(NavMetrics.FLOATING_OVERLAY_DP.dp)
                    FloatingNavBar(
                        items = navItems,
                        selectedIndex = selectedEntryIndex,
                        onSelect = selectEntry,
                        searchIcon = searchIconVector,
                        searchContentDescription = searchActionLabel,
                        onSearchClick = openSearch,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    )
                } else {
                    NavRailOverlay(
                        items = navItems,
                        selectedIndex = selectedEntryIndex,
                        onSelect = selectEntry,
                        state = railState,
                        searchIcon = searchIconVector,
                        searchContentDescription = searchActionLabel,
                        onSearchClick = openSearch,
                        expandContentDescription = stringResource(Res.string.detail_expand),
                        collapseContentDescription = stringResource(Res.string.detail_collapse),
                    )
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
