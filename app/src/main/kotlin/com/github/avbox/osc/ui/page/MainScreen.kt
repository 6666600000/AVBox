package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.boot.AppBootstrap
import android.app.Activity
import android.content.Intent
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon as M3Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text as M3Text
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.github.avbox.osc.ui.navbar.NavRailOverlay
import com.github.avbox.osc.ui.navbar.NavAxis
import com.github.avbox.osc.ui.navbar.NavMetrics
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.util.ActivityStack
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.md3host.NavigationItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import com.github.avbox.osc.ui.md3.Md3Theme
import kotlinx.coroutines.launch
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.LocalWavyAnimationEnabled
import kotlin.math.abs
import kotlin.math.sign

// pager 四页与底栏顺序一致：首页/直播/记录/设置。
// 直播内嵌 pager 页（LivePageController 宿主），不再跳独立
// Activity；记录页 B 深化追更合并三段，底栏无追剧 tab。
// 图标字形：直播用 ShortVideo（屏+播放三角）。选中实心
// （Rounded FILL=1）/ 未选中描边（同 jar Icons.Rounded
// FILL=0，批 6 核 jar 定案 D-图标族关闭）配对。
private enum class AppTab(
    val labelRes: StringResource,
    val icon: VariableSymbol,
    val unselectedIcon: VariableSymbol,
) {
    HOME(Res.string.tab_home, Md3Icons.Symbol.HomeScreen, Md3Icons.Symbol.HomeScreenOutline),
    LIVE(Res.string.common_live, Md3Icons.Symbol.ShortVideo, Md3Icons.Symbol.ShortVideoOutline),
    RECORDS(Res.string.tab_records, Md3Icons.Symbol.RecentTasks, Md3Icons.Symbol.RecentTasksOutline),
    SETTINGS(Res.string.settings_title, Md3Icons.Symbol.Settings, Md3Icons.Symbol.SettingsOutline),
}

/**
 * 程序切页（流畅度批 1+2）：页面位移走官方 spatial 档
 * （slowEffects 是 alpha/颜色档，驱动位移起步猛+拖尾）；
 * 跨 >=2 页先无动画跳到目标邻页再动画最后一页，不滑过
 * 中间页（直播预览不闪过、三页不轮流合成）。
 */
private suspend fun PagerState.animateToTab(index: Int) {
    val distance = index - currentPage
    if (abs(distance) >= 2) {
        scrollToPage(index - distance.sign)
    }
    animateScrollToPage(
        index,
        animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion.defaultSpatial(),
    )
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
                    scope.launch { pagerState.animateToTab(homeIndex) }
                },
            )
        }
    }
    val liveState by liveVm.state.collectAsStateWithLifecycle()
    val liveFullBox = liveState.frame.isFullBox
    val liveIsTarget = visibleTabs.getOrNull(pagerState.targetPage) == AppTab.LIVE
    val currentLiveIsTarget by rememberUpdatedState(liveIsTarget)
    // 流畅度批 4：切入直播等 pager settled 后再 start
    // （频道加载+解码不与切页动画同帧抢帧）；切走 target
    // 一变即 pause（口径不变）；穿越直播页 target 不是
    // 直播、settled 也不落直播，不启动。
    val liveIsSettled = visibleTabs.getOrNull(pagerState.settledPage) == AppTab.LIVE
    LaunchedEffect(liveIsTarget, liveIsSettled, liveController) {
        when {
            !liveIsTarget -> liveController?.setPageActive(false)
            liveIsSettled -> liveController?.setPageActive(true)
        }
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
                pagerState.animateToTab(index)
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
    // 展开窗口官方 WideNavigationRail（批 6 屏 27）：窗宽
    // >= 1200dp 默认展开、以下收起，跨阈值回到该默认，
    // 阈值内用户手动展开/收起保留。内容起始预留取 rail
    // 实测宽（onWidthChanged 回报），不手抄官方宽数值；
    // morph 期间页面随预留重组（本地页架构取舍同批 2）。
    val windowWidthDp = LocalConfiguration.current.screenWidthDp
    val railExpandedDefault = NavMetrics.railExpandedForWidth(windowWidthDp)
    val railState = rememberWideNavigationRailState(
        initialValue = if (railExpandedDefault) {
            WideNavigationRailValue.Expanded
        } else {
            WideNavigationRailValue.Collapsed
        },
    )
    LaunchedEffect(railExpandedDefault) {
        railState.snapTo(
            if (railExpandedDefault) {
                WideNavigationRailValue.Expanded
            } else {
                WideNavigationRailValue.Collapsed
            },
        )
    }
    var railReserve by remember { mutableStateOf(NavMetrics.RAIL_COLLAPSED_DP.dp) }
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
    val entryUnselectedIconVectors = remember {
        AppTab.entries.associateWith { entry -> entry.unselectedIcon.toImageVector() }
    }
    val searchIconVector = remember { Md3Icons.Symbol.Search.toImageVector() }
    val navItems = remember(visibleTabs, entryLabels) {
        visibleTabs.mapIndexed { index, entry ->
            NavigationItem(
                icon = entryIconVectors.getValue(entry),
                unselectedIcon = entryUnselectedIconVectors.getValue(entry),
                label = entryLabels[index],
            )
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
                            // Lateral 同级横滑（M3）：滑动本身即
                            // 转场，不叠 alpha/scale 淡化（官方
                            // caution：淡化削弱同级关系），也不挂
                            // 常驻 graphicsLayer 全屏合成。
                            // 流畅度批 5：每页不透明 surface 背景，
                            // 合成器可遮挡剔除，不再两页全量合成。
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(surfaceColor),
                            ) {
                            // 流畅度批 3：wavy 相位动画只在目标页
                            // 且滚动停稳时跑，相邻页静态波形。
                            CompositionLocalProvider(
                                LocalLifecycleOwner provides pageLifecycleOwner,
                                LocalWavyAnimationEnabled provides
                                    (page == pagerState.targetPage &&
                                        !pagerState.isScrollInProgress),
                            ) {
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
                                        isActivePage = page == pagerState.targetPage,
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
                // 窄屏官方 NavigationBar（纯规范版批 2 屏 05）：
                // 高 80、贴底全宽、指示器 secondaryContainer
                // （组件默认）、标签恒显；旧悬浮胶囊 + 外挂
                // 搜索圆钮已删，搜索入口按设计稿只在首页
                // SearchBar。图标选中实心 / 未选中描边配对
                // （批 6 D-图标族定案）。展开窗口官方
                // WideNavigationRail（屏 27），header
                // FAB 承接搜索。偏好设置导航栏自定义开关过滤
                // visibleTabs 两形态共用。二级页（详情/直播/
                // 搜索/设置子页）为独立 Activity，无底栏，
                // 显隐规则不变。
                if (liveFullBox) {
                    // 直播全屏：底栏/竖轨全藏，播放面占满。
                } else if (!railMode) {
                    // Snackbar 避让导航栏占位（官方 bottomBar 槽语义）。
                    AppSnackbar.BottomAvoidance(NavMetrics.BAR_HEIGHT_DP.dp)
                    NavigationBar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(),
                    ) {
                        navItems.forEachIndexed { index, item ->
                            NavigationBarItem(
                                selected = index == selectedEntryIndex,
                                onClick = { selectEntry(index) },
                                icon = {
                                    M3Icon(
                                        imageVector = if (index == selectedEntryIndex) {
                                            item.icon
                                        } else {
                                            item.unselectedIcon ?: item.icon
                                        },
                                        contentDescription = item.label,
                                    )
                                },
                                label = item.label?.let { label ->
                                    { M3Text(text = label, maxLines = 1) }
                                },
                            )
                        }
                    }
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
                        onWidthChanged = { width -> railReserve = width },
                        modifier = Modifier.align(Alignment.CenterStart),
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
