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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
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
import com.github.avbox.osc.ui.components.LocalSheetBackdrop
import com.github.avbox.osc.ui.components.LocalSheetHost
import com.github.avbox.osc.ui.components.LocalOverlayBlurSuppression
import com.github.avbox.osc.ui.components.OverlayBlurBox
import com.github.avbox.osc.ui.components.OverlayBlurSuppressionState
import com.github.avbox.osc.ui.components.SheetHost
import com.github.avbox.osc.ui.components.SheetHostState
import com.github.avbox.osc.ui.currentWindowWidthClass
import com.github.avbox.osc.ui.navbar.FloatingNavBar
import com.github.avbox.osc.ui.navbar.NavAxis
import com.github.avbox.osc.ui.navbar.NavMetrics
import com.github.avbox.osc.util.ActivityStack
import com.github.avbox.osc.util.BootGuard
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.MiuixTheme
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.SymbolWeights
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

/**
 * 导航胶囊内条目：直播与其他 tab 同列（点按打开直播页，不进 pager）。
 * [iconWeight] 为 null 时用字形默认字重；直播 Tv / 追剧 Starred
 * 是描边字形，默认字重下呈线性描边，与首页/记录/我的实心字形
 * 不统一，故传 [SymbolWeights.Max]（700）实心档（同设置徽章
 * 图标口径）。其余条目已实心，保持默认字重不加粗。
 */
private enum class NavEntry(
    val labelRes: StringResource,
    val icon: VariableSymbol,
    val tab: AppTab?,
    val iconWeight: Float? = null,
) {
    HOME(Res.string.tab_home, MiuixIcons.Symbol.HomeScreen, AppTab.HOME),
    LIVE(Res.string.common_live, MiuixIcons.Symbol.Tv, null, SymbolWeights.Max),
    RECORDS(Res.string.tab_records, MiuixIcons.Symbol.RecentTasks, AppTab.RECORDS),
    FOLLOWING(Res.string.tab_following, MiuixIcons.Symbol.Starred, AppTab.FOLLOWING, SymbolWeights.Max),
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
    val navBarsPadding = WindowInsets.navigationBars.asPaddingValues()
    val navBandExtent = NavMetrics.BAND_EXTENT_DP.dp
    val navReserve = NavMetrics.reserveDp(blurSupported, navAxis).dp
    val pageContentPadding: PaddingValues = when {
        railMode -> PaddingValues(
            start = navReserve + navBarsPadding.calculateStartPadding(layoutDirection),
            bottom = navBarsPadding.calculateBottomPadding(),
        )

        else -> PaddingValues(
            bottom = navBarsPadding.calculateBottomPadding() + navReserve,
        )
    }
    val entryLabels = visibleEntries.map { stringResource(it.labelRes) }
    val searchActionLabel = stringResource(Res.string.common_search)
    // GlassNavigationItem 只收 ImageVector：Symbol 静态化一次并缓存，避免每次重组重建。
    // 直播/追剧按 iconWeight 静态化实心档，其余字形默认字重。
    val entryIconVectors = remember {
        NavEntry.entries.associateWith { entry ->
            entry.iconWeight?.let { entry.icon.toImageVector(weight = it) }
                ?: entry.icon.toImageVector()
        }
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
        LocalSheetHost provides sheetHost,
        LocalSheetBackdrop provides if (blurSupported) glassBackdrop else null,
        LocalOverlayBlurSuppression provides overlayBlurSuppression,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            OverlayBlurBox {
                Scaffold(
                    containerColor = MiuixTheme.colorScheme.surface,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    // 不接管弹窗宿主：SheetHost 为唯一宿主（同 AppTopBarScaffold）。
                    popupHost = {},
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
                // 导航直接用官方 GlassNavigationBar（尺寸/动画/指示器/
                // 拖拽全官方默认），直播在胶囊内与其他 tab 同列，
                // 搜索走 trailingAction 独立玻璃钮。无模糊时 backdrop=null 官方不透明回退。
                // 宽屏竖轨暂保留 FloatingNavBar（官方 GlassNavigationRail
                // 为展开面板形态，与现有竖轨布局不同，未一并替换）。
                if (!railMode) {
                    val homeHorizontal = homeLayout == HomeLayout.Horizontal
                    if (!homeHorizontal) {
                        val scrimColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.9f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(navBandExtent)
                                .align(Alignment.BottomCenter)
                                .background(Brush.verticalGradient(0f to Color.Transparent, 1f to scrimColor)),
                        )
                    }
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
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .windowInsetsPadding(WindowInsets.systemBars)
                            .padding(vertical = 16.dp)
                            .padding(start = NavMetrics.MARGIN_DP.dp),
                    ) {
                        FloatingNavBar(
                            backdrop = if (blurSupported) glassBackdrop else null,
                            axis = navAxis,
                            selectedTabIndex = { selectedEntryIndex },
                            onTabSelected = selectEntry,
                            tabs = visibleEntries.mapIndexed { index, entry ->
                                // 竖轨同横栏：直播/追剧实心档字重一并传入。
                                com.github.avbox.osc.ui.navbar.GlassTabItem(
                                    entry.icon,
                                    entryLabels[index],
                                    entry.iconWeight,
                                )
                            },
                            interactive = { true },
                            actionItem = com.github.avbox.osc.ui.navbar.GlassTabItem(
                                MiuixIcons.Symbol.Search,
                                searchActionLabel,
                            ),
                            onActionClick = openSearch,
                        )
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
