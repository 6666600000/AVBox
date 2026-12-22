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
import top.yukonga.miuix.kmp.basic.Scaffold
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.avbox.osc.R
import com.github.avbox.osc.server.ControlManager
import com.github.avbox.osc.ui.LivePlayActivity
import com.github.avbox.osc.ui.PageRoute
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.LocalNavRailChrome
import com.github.avbox.osc.ui.components.LocalSheetBackdrop
import com.github.avbox.osc.ui.components.NavRailChrome
import com.github.avbox.osc.ui.components.LocalSheetHost
import com.github.avbox.osc.ui.components.LocalOverlayBlurSuppression
import com.github.avbox.osc.ui.components.OverlayBlurSuppressionState
import com.github.avbox.osc.ui.components.SheetHost
import com.github.avbox.osc.ui.components.SheetHostState
import com.github.avbox.osc.ui.currentWindowWidthClass
import com.github.avbox.osc.ui.navbar.GlassNavRailOverlay
import com.github.avbox.osc.ui.navbar.NavAxis
import com.github.avbox.osc.ui.navbar.NavMetrics
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.util.ActivityStack
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.rememberGlassNavigationRailState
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
    FOLLOWING(Res.string.tab_following, MiuixIcons.Symbol.BookmarkSelected),
    SETTINGS(Res.string.tab_mine, MiuixIcons.Symbol.Profile),
}

/**
 * 导航胶囊内条目：直播与其他 tab 同列（点按打开直播页，不进 pager）。
 * 图标全实心字形：Tv / Starred 本身是描边形，Max 字重只加粗
 * 描边、内孔不闭合（实机仍线性），rc06 字形表亦无 Tv/Star
 * 实心变体，故直播换实心 ShortVideo（实心屏+播放三角）、
 * 追剧换实心 BookmarkSelected（实心书签），与首页/记录/我的
 * 实心字形统一。
 */
private enum class NavEntry(
    val labelRes: StringResource,
    val icon: VariableSymbol,
    val tab: AppTab?,
) {
    HOME(Res.string.tab_home, MiuixIcons.Symbol.HomeScreen, AppTab.HOME),
    LIVE(Res.string.common_live, MiuixIcons.Symbol.ShortVideo, null),
    RECORDS(Res.string.tab_records, MiuixIcons.Symbol.RecentTasks, AppTab.RECORDS),
    FOLLOWING(Res.string.tab_following, MiuixIcons.Symbol.BookmarkSelected, AppTab.FOLLOWING),
    SETTINGS(Res.string.tab_mine, MiuixIcons.Symbol.Profile, AppTab.SETTINGS),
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
    val visibleEntries = NavEntry.entries.filter { entry ->
        when (entry) {
            NavEntry.LIVE -> !uiSettings.navLiveHidden
            NavEntry.RECORDS -> !uiSettings.navRecordsHidden
            NavEntry.FOLLOWING -> !uiSettings.navFollowingHidden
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
    val navBarsPadding = WindowInsets.navigationBars.asPaddingValues()
    // 宽屏竖轨官方 GlassNavigationRail：窗宽 >= 1200dp 展开
    // 面板、以下收起为顶部胶囊（example
    // shouldExpandNavigationRail 同款；跨阈值时回到该默认，
    // 阈值内用户手动展开/收起保留）。
    val windowWidthDp = LocalConfiguration.current.screenWidthDp
    val railExpandedDefault = NavMetrics.railExpandedForWidth(windowWidthDp)
    val railState = rememberGlassNavigationRailState(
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
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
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
    val entryLabels = visibleEntries.map { stringResource(it.labelRes) }
    val searchActionLabel = stringResource(Res.string.common_search)
    // GlassNavigationItem 只收 ImageVector：Symbol 静态化一次并缓存，避免每次重组重建。
    val entryIconVectors = remember {
        NavEntry.entries.associateWith { entry -> entry.icon.toImageVector() }
    }
    val searchIconVector = remember { MiuixIcons.Symbol.Search.toImageVector() }
    val navItems = remember(visibleEntries, entryLabels) {
        visibleEntries.mapIndexed { index, entry ->
            GlassNavigationItem(icon = entryIconVectors.getValue(entry), label = entryLabels[index])
        }
    }
    val openLive: () -> Unit = remember(context) {
        { context.startActivity(Intent(context, LivePlayActivity::class.java)) }
    }
    val openSearch: () -> Unit = remember(context) {
        { PageRoute.SEARCH.start(context) }
    }
    // 胶囊条目下标 <-> pager 页下标（直播不占 pager 页）。
    val selectedEntryIndex = visibleEntries.indexOfFirst {
        it.tab == visibleTabs.getOrElse(pagerState.targetPage) { AppTab.HOME }
    }.coerceAtLeast(0)
    val selectEntry: (Int) -> Unit = { index ->
        val entry = visibleEntries.getOrNull(index)
        if (entry == NavEntry.LIVE) {
            openLive()
        } else if (entry?.tab != null) {
            selectTab(visibleTabs.indexOf(entry.tab).coerceAtLeast(0))
        }
    }
    CompositionLocalProvider(
        // 竖轨收起胶囊压顶栏时标题让位（example AppContent
        // primaryTitleAlpha/centerObstructionStart 同款）；
        // 横栏模式恒不透明/无避让。
        LocalNavRailChrome provides NavRailChrome(
            titleAlpha = { if (railMode) railState.progress else 1f },
            centerObstructionStart = {
                if (railMode && !railState.expanded && railState.collapsedWidth > 0.dp) {
                    railState.collapsedStart
                } else {
                    Dp.Unspecified
                }
            },
        ),
        LocalSheetHost provides sheetHost,
        LocalSheetBackdrop provides if (blurSupported) glassBackdrop else null,
        LocalOverlayBlurSuppression provides overlayBlurSuppression,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                    containerColor = MiuixTheme.colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {},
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
                                .padding(innerPadding),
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
                // 导航直接用官方组件（尺寸/动画/指示器/拖拽/
                // 语义全官方默认）：横栏 GlassNavigationBar，
                // 直播在胶囊内与其他 tab 同列，搜索走
                // trailingAction 独立玻璃钮，左右 24dp；宽屏
                // 竖轨 GlassNavigationRail（展开面板/收起顶部
                // 胶囊），直播同列入轨，搜索独立钮右下锚定。
                // 偏好设置导航栏自定义开关过滤 visibleEntries
                // 两形态共用。无模糊时 backdrop=null 官方不透明回退。
                if (!railMode) {
                    // Snackbar 避让悬浮导航占位（官方 bottomBar 槽语义）。
                    AppSnackbar.BottomAvoidance(NavMetrics.FLOATING_OVERLAY_DP.dp)
                    GlassNavigationBar(
                        items = navItems,
                        selectedIndex = selectedEntryIndex,
                        onSelect = selectEntry,
                        backdrop = if (blurSupported) glassBackdrop else null,
                        // 官方 GlassNavigationBar example 口径：左右各留 24dp。
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth(),
                        trailingAction = {
                            // 官方 GlassNavigationBar example 口径：
                            // trailing 独立钮直径 = 栏高
                            // GlassNavigationBarDefaults.Height（54dp），
                            // 与胶囊同高。不传 size 时 GlassIconButton
                            // 默认 GlassTopAppBarDefaults.ButtonSize
                            // 44dp，比胶囊矮一截（截图问题根因）。
                            GlassIconButton(
                                onClick = openSearch,
                                backdrop = if (blurSupported) glassBackdrop else null,
                                size = GlassNavigationBarDefaults.Height,
                            ) {
                                Icon(
                                    imageVector = searchIconVector,
                                    contentDescription = searchActionLabel,
                                    // 与栏内条目图标同尺寸
                                    // （GlassNavigationBarDefaults.IconSize）。
                                    modifier = Modifier.size(
                                        GlassNavigationBarDefaults.IconSize,
                                    ),
                                )
                            }
                        },
                    )
                } else {
                    GlassNavRailOverlay(
                        items = navItems,
                        selectedIndex = selectedEntryIndex,
                        onSelect = selectEntry,
                        backdrop = if (blurSupported) glassBackdrop else null,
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
