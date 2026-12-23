package com.github.avbox.osc.ui.page

import com.github.avbox.osc.ui.platform.PlatformToast
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.MovieSort
import com.github.avbox.osc.util.SiteSearch
import com.github.avbox.osc.ui.ConfigManageActivity
import com.github.avbox.osc.ui.PartitionListActivity
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.AnchoredMenu
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.HeroSpotlight
import com.github.avbox.osc.ui.components.HomeHeroBackdrop
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.ProvideTmdbPosterLookup
import com.github.avbox.osc.ui.components.homeHeroBackdropSupported
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.SearchField
import com.github.avbox.osc.ui.components.SearchSettingsSheet
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionRow
import com.github.avbox.osc.ui.components.SettingsRow
import com.github.avbox.osc.ui.components.VodCard
import com.github.avbox.osc.ui.components.VodCardMenu
import com.github.avbox.osc.ui.components.VodCardStyle
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.components.heroSpotlightHeight
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.rememberVodCardMenuState
import com.github.avbox.osc.ui.page.jumpToSearch
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import com.github.avbox.osc.ui.theme.isSystemDarkTheme
import com.github.avbox.osc.ui.components.OfficialPullToRefresh
import com.github.avbox.osc.ui.theme.rememberSeedColors
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.github.avbox.osc.ui.components.miuixGlassBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.squircle.squircleClip

private val HomeSourceCapsuleMaxWidth = 240.dp

private const val HomeBackdropTintBlend = 0.35f

private const val CapsuleLogoZoom = 1.0f

private val HomeTopBarControlSpacing = 8.dp

// 首页顶栏左右控件同高：左侧订阅源胶囊与右侧圆形钮共用官方
// GlassTopAppBar 按钮高，避免胶囊与圆钮上下边错位。
private val HomeTopBarControlHeight = GlassTopAppBarDefaults.ButtonSize

@Composable
fun HomePage(
    vm: HomeViewModel,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val navStart = contentPadding.calculateStartPadding(LocalLayoutDirection.current)
    val navBottom = contentPadding.calculateBottomPadding()
    val screenHeightDp = LocalConfiguration.current.screenHeightDp
    val context = LocalContext.current
    val currentSource by vm.currentSource.collectAsStateWithLifecycle()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val rec by vm.rec.collectAsStateWithLifecycle()
    val partitions by vm.partitions.collectAsStateWithLifecycle()
    val sorts by vm.sorts.collectAsStateWithLifecycle()
    val activeSortId by vm.activeSortId.collectAsStateWithLifecycle()
    val vodMenu = rememberVodCardMenuState(
        lookupCollected = vm::isVideoCollected,
        onCollectToggle = vm::toggleVideoCollect,
    )

    val listState = rememberLazyListState()
    // hero 滚出进度供 backdrop 淡至 surface（B 案分区去底后
    // 滚动态内容不压固定海报晕）；像素高随屏高/密度算一次。
    val density = LocalDensity.current
    val heroHeightPx = remember(screenHeightDp, density) {
        with(density) { heroSpotlightHeight(screenHeightDp).toPx() }
    }

    val pageLoading by vm.pageLoading.collectAsStateWithLifecycle()
    val sortLoadFailed by vm.sortLoadFailed.collectAsStateWithLifecycle()
    val homeLayout by vm.homeLayout.collectAsStateWithLifecycle()
    LaunchedEffect(homeLayout) { vm.onLayoutChanged() }
    LaunchedEffect(vm) {
        vm.pageErrorEvents.collect { msg ->
            PlatformToast.show(msg, true)
        }
    }

    LaunchedEffect(vm) {
        vm.actionMessages.collect { msg ->
            PlatformToast.show(msg)
            vm.refreshPartitions()
        }
    }

    var showSourceSheet by remember { mutableStateOf(false) }
    var showConfigMenu by remember { mutableStateOf(false) }
    var showSearchSettings by remember { mutableStateOf(false) }
    val subscribes by vm.subscribeItems.collectAsStateWithLifecycle()
    val activeSubscribeIndex by vm.activeSubscribeIndex.collectAsStateWithLifecycle()
    var backdropSeed by remember { mutableStateOf<Int?>(null) }
    var backdropPic by remember { mutableStateOf("") }
    val heroBackdropEnabled = homeLayout == HomeLayout.Horizontal &&
        homeHeroBackdropSupported
    val themeConfig = LocalThemeConfig.current
    val darkTheme = themeConfig.isDark(isSystemDarkTheme())
    val backdropSeedValue = backdropSeed?.takeIf { heroBackdropEnabled }
    // Hero 背景种子色走 Miuix Monet（rememberSeedColors），只喂背景
    // 容器色，不整页换色；无种子时即主题 surface（纯黑同深色底）。
    val seedColors = backdropSeedValue?.let { seed ->
        rememberSeedColors(seed, darkTheme, themeConfig.style)
    }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val backdropContainer by animateColorAsState(
        targetValue = if (seedColors == null) {
            surfaceColor
        } else {
            lerp(seedColors.primaryContainer, seedColors.surface, HomeBackdropTintBlend)
        },
        animationSpec = motionEffectsSpec<Color>(),
        label = "homeBackdrop",
    )

        // 复合顶栏走官方 GlassTopAppBar 紧凑单行：标题槽是
        // String 承载不了订阅源胶囊，胶囊入官方 navigationIcon
        // 槽（TopAppBarLayout 全宽测量不截断）、More/搜索入
        // actions 槽，largeTitle 空串无标题；不入 bottomContent
        // 次行（会把单行栏撑成两行、内容整体下移）。横版 Hero
        // 海报压顶关官方渐变带（topBandEnabled=false），竖版开。
        AppTopBarScaffold(
            collapseEnabled = false,
            topBarStartInset = navStart,
            topBandEnabled = homeLayout != HomeLayout.Horizontal,
            containerColor = backdropContainer,
            navigationIcon = {
                BoxWithConstraints {
                    Row(
                        modifier = Modifier
                            .widthIn(
                                // navigationIcon 槽量到整栏宽，胶囊
                                // 上限须自限：扣左右官方内缩
                                // HorizontalPadding×2、actions 双钮
                                // ButtonSize×2 + 钮距 8dp、胶囊与
                                // actions 最小间距，避免窄屏压钮。
                                max = minOf(
                                    HomeSourceCapsuleMaxWidth,
                                    (maxWidth -
                                        GlassTopAppBarDefaults.HorizontalPadding * 2 -
                                        GlassTopAppBarDefaults.ButtonSize * 2 -
                                        8.dp - HomeTopBarControlSpacing)
                                        .coerceAtLeast(0.dp),
                                ),
                            )
                            // 源胶囊含 logo+文字无法换 GlassIconButton，
                            // 保留自组胶囊但与右侧圆钮共用同一高度和
                            // 柔光玻璃面（glassTopBarSurface 采样顶栏
                            // backdrop），上下边严格对齐。
                            .glassTopBarSurface(RoundedCornerShape(999.dp), MiuixTheme.colorScheme.surfaceContainerHigh)
                            .height(HomeTopBarControlHeight)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = LocalIndication.current,
                                role = Role.Button,
                            ) {
                                vm.refreshSubscribes()
                                showSourceSheet = true
                            }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val capsuleLogo = remember { ContextCompat.getDrawable(context, R.drawable.onebox_icon) }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .squircleClip(8.dp)
                                .drawBehind {
                                    capsuleLogo?.let { drawable ->
                                        val w = size.width
                                        val h = size.height
                                        drawable.setBounds(
                                            (w / 2 - w * CapsuleLogoZoom / 2).roundToInt(),
                                            (h / 2 - h * CapsuleLogoZoom / 2).roundToInt(),
                                            (w / 2 + w * CapsuleLogoZoom / 2).roundToInt(),
                                            (h / 2 + h * CapsuleLogoZoom / 2).roundToInt(),
                                        )
                                        drawable.draw(drawContext.canvas.nativeCanvas)
                                    }
                                },
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentSource?.name?.takeIf { it.isNotEmpty() } ?: stringResource(Res.string.home_subscription_source),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSecondaryVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            },
            actions = {
                // 两个官方 GlassIconButton 一体钮，直径与左侧
                // 订阅源胶囊同高；inheritTopBarMaterial=false
                // 去顶栏 underlay 洗白、自身柔光玻璃直接采样
                // hero 海报，与左胶囊同材质（其他页顶栏钮压
                // 纯色画布保持默认继承）；
                // 右钮切换订阅配置：按钮下方锚定小弹窗点选
                // （不整页跳转、不开抽屉），与左胶囊的配置内
                // 站点切换分工：左换站点、右换配置（搜索入口
                // 保留在底部导航独立钮）。
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopBarActionBox(
                        icon = MiuixIcons.Symbol.More,
                        contentDescription = stringResource(Res.string.home_search_settings_title),
                        onClick = { showSearchSettings = true },
                        size = HomeTopBarControlHeight,
                        inheritTopBarMaterial = false,
                    )
                    Box {
                        TopBarActionBox(
                            icon = MiuixIcons.Symbol.Replace,
                            contentDescription = stringResource(Res.string.home_switch_config),
                            onClick = {
                                vm.refreshSubscribes()
                                showConfigMenu = true
                            },
                            size = HomeTopBarControlHeight,
                            iconSize = 26.dp,
                            inheritTopBarMaterial = false,
                        )
                        // 锚点对齐钮底末角、面板右缘对齐钮右缘：
                        // 小弹窗在右钮正下方展开（官方 GlassPopup
                        // 经 AnchoredMenu 根宿主，行用官方
                        // GlassPopupItem，当前配置勾选）。
                        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                            AnchoredMenu(
                                expanded = showConfigMenu,
                                onDismissRequest = { showConfigMenu = false },
                                sizing = GlassPopupSizing(),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Column(
                                    // 固定宽 260dp（官方档 200-288 内）：长 URL 走
                                    // 副行截断不再撑满 288；双行名称+URL 副行
                                    // （官方 summary 14sp），配置管理分隔+图标区分。
                                    modifier = Modifier.width(260.dp),
                                ) {
                                    if (subscribes.isEmpty()) {
                                        GlassPopupItem(
                                            text = stringResource(Res.string.config_empty_subscribe),
                                            selected = false,
                                            onClick = { showConfigMenu = false },
                                        )
                                    }
                                    subscribes.forEachIndexed { index, item ->
                                        GlassPopupItem(
                                            text = item.name.ifEmpty { item.url },
                                            summary = if (item.name.isNotEmpty()) item.url else null,
                                            selected = index == activeSubscribeIndex,
                                            onClick = {
                                                showConfigMenu = false
                                                when {
                                                    vm.isSubscribeDisabled(item) ->
                                                        PlatformToast.show(
                                                            context.getString(R.string.toast_source_auto_disabled),
                                                            true,
                                                        )
                                                    index != activeSubscribeIndex ->
                                                        vm.switchSubscribe(item)
                                                }
                                            },
                                        )
                                    }
                                    // 添加/删除仍走整页：分隔线+齿轮图标+箭头
                                    // 与配置列表行区分，进配置管理整页。
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.75.dp),
                                        thickness = 0.5.dp,
                                    )
                                    GlassPopupItem(
                                        text = stringResource(Res.string.settings_config_manage),
                                        icon = MiuixIcons.Symbol.AppSettings.toImageVector(),
                                        showArrow = true,
                                        selected = false,
                                        onClick = {
                                            showConfigMenu = false
                                            ConfigManageActivity.start(context)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { topPad, _ ->
            if (heroBackdropEnabled && backdropPic.isNotEmpty()) {
                HomeHeroBackdrop(
                    pic = backdropPic,
                    scrimColor = backdropContainer,
                    surfaceColor = surfaceColor,
                    scrollFade = {
                        when {
                            listState.firstVisibleItemIndex > 0 -> 1f
                            heroHeightPx > 0f ->
                                listState.firstVisibleItemScrollOffset / heroHeightPx
                            else -> 0f
                        }
                    },
                )
            }
            when {
                pageLoading -> LoadStateBox(
                    state = LoadState.Loading,
                    emptyText = "",
                    errorText = "",
                    retryText = "",
                    modifier = Modifier.fillMaxSize(),
                )
                sources.isEmpty() -> LoadStateBox(
                    state = LoadState.Empty,
                    emptyText = stringResource(Res.string.home_no_source),
                    errorText = "",
                    retryText = "",
                    emptyIcon = MiuixIcons.Symbol.NoContent,
                    emptyAction = {
                        Button(onClick = { ConfigManageActivity.start(context) }) {
                            Text(stringResource(Res.string.config_add_subscribe))
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> {
                if (homeLayout == HomeLayout.Vertical) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ProvideTmdbPosterLookup(vm) {
                            HomeGridLayout(
                                onPullRefresh = { vm.reload() },
                                sorts = sorts,
                                partitions = partitions,
                                activeSortId = activeSortId,
                                sortLoadFailed = sortLoadFailed,
                                sourceKey = currentSource?.key,
                                topPadding = topPad,
                                contentPadding = contentPadding,
                                onCardClick = { video -> handleCardClick(vm, video, context) },
                                onCardLongClick = { video -> vodMenu.show(video) },
                                onSelectSort = { vm.ensureLoaded(it) },
                                onApplyFilter = { sortId, selection ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.applyFilter(it, selection) }
                                },
                                onRetrySort = { vm.retrySort() },
                                onRetryPartition = { sortId ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.retryPartition(it) }
                                },
                                onLoadMore = { sortId ->
                                    vm.partitions.value.firstOrNull { it.sort.id.orEmpty() == sortId }
                                        ?.let { vm.loadMorePartition(it) }
                                },
                            )
                        }
                    }
                } else OfficialPullToRefresh(
                    // reload 后整页切 loading 态，刷新头不驻留，
                    // isRefreshing 恒 false 同旧 dragPullRefresh。
                    isRefreshing = false,
                    onRefresh = { vm.reload() },
                    // 顶端钳制：下拉不推 hero、不露 backdrop 空档。
                    clampContent = true,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topPad),
                ) {
                LazyColumn(
                    state = listState,
                    // 关系统 overscroll 拉伸，顶端下拉只走钳制刷新。
                    overscrollEffect = null,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 0.dp,
                        top = 0.dp,
                        bottom = 88.dp + navBottom,
                    ),
                ) {
                    item(key = "hero") {
                        when {
                            rec.state == HomePartitionState.Ready && rec.videos.isNotEmpty() -> {
                                ProvideTmdbPosterLookup(vm) {
                                    HeroSpotlight(
                                        videos = rec.videos.take(HomeViewModel.HERO_VIDEO_COUNT),
                                        backdropColor = backdropContainer,
                                        onBackdropSeed = { argb -> backdropSeed = argb },
                                        onPosterPic = { pic -> backdropPic = pic },
                                        onCardClick = { video -> handleCardClick(vm, video, context) },
                                        fadeToBackdrop = heroBackdropEnabled,
                                    )
                                }
                            }
                            rec.state == HomePartitionState.Loading -> {
                                // 官方无骨架屏：LoadStateBox 加载态，
                                // 高度仍占 Hero 位防锚点漂移。
                                LoadStateBox(
                                    state = LoadState.Loading,
                                    emptyText = "",
                                    errorText = "",
                                    retryText = "",
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight(screenHeightDp)),
                                )
                            }
                            rec.state == HomePartitionState.Error -> {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .height(heroSpotlightHeight(screenHeightDp))
                                        .background(MiuixTheme.colorScheme.surface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    LoadStateBox(
                                        state = LoadState.Error(),
                                        emptyText = "",
                                        errorText = stringResource(Res.string.home_load_timeout),
                                        retryText = stringResource(Res.string.common_retry),
                                        errorIcon = MiuixIcons.Symbol.Error1,
                                        onRetry = { vm.loadHome() },
                                    )
                                }
                            }
                            else -> {
                                Spacer(modifier = Modifier.height(topPad + 8.dp))
                            }
                        }
                    }
                    item(key = "cats") {
                        HomeCategoryChips(
                            sorts = sorts,
                            onOpenSort = { sort -> PartitionListActivity.startForPartition(context, sort) },
                            modifier = Modifier.padding(start = navStart),
                        )
                    }
                    if (rec.state != HomePartitionState.Empty &&
                        (rec.state == HomePartitionState.Loading ||
                            rec.videos.size > HomeViewModel.HERO_VIDEO_COUNT)
                    ) {
                        item(key = "rec") {
                            ProvideTmdbPosterLookup(vm) {
                                PartitionSection(
                                    title = stringResource(Res.string.home_recommend),
                                    state = rec.state,
                                    videos = rec.videos.drop(HomeViewModel.HERO_VIDEO_COUNT),
                                    onLoadMore = {},
                                    onCardClick = { video -> handleCardClick(vm, video, context) },
                                    onCardLongClick = { video -> vodMenu.show(video) },
                                    modifier = Modifier.padding(start = navStart),
                                )
                            }
                        }
                    }
                    if (sortLoadFailed) {
                        item(key = "sort_error") {
                            LoadStateBox(
                                state = LoadState.Error(),
                                emptyText = "",
                                errorText = stringResource(Res.string.common_load_failed_network),
                                retryText = stringResource(Res.string.common_retry),
                                errorIcon = MiuixIcons.Symbol.Error1,
                                onRetry = { vm.retrySort() },
                                modifier = Modifier
                                    .fillParentMaxWidth()
                                    .padding(start = navStart),
                            )
                        }
                    }
                    itemsIndexed(partitions, key = { index, p -> index.toString() + "_" + p.sort.id.orEmpty() }) { _, p ->
                        ProvideTmdbPosterLookup(vm) {
                            PartitionSection(
                                title = p.sort.name ?: "",
                                state = p.state,
                                videos = p.videos,
                                onLoadMore = { vm.loadMorePartition(p) },
                                onCardClick = { video -> handleCardClick(vm, video, context) },
                                onCardLongClick = { video -> vodMenu.show(video) },
                                onOpenAll = {
                                    PartitionListActivity.startForPartition(context, p.sort)
                                },
                                onRetry = { vm.retryPartition(p) },
                                modifier = Modifier.padding(start = navStart),
                            )
                        }
                    }
                }
                }
            }
            }
        }

    if (showSourceSheet) {
        AVBoxBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            modifier = Modifier.heightIn(max = (screenHeightDp * 0.9f).dp),
            title = stringResource(Res.string.home_subscription_source),
            // 第四批统一：同其他底抽屉玻璃采样透海报
            // （旧注释称同搜索设置口径有误，搜索设置实为采样）。
            isScrollable = false,
        ) {
            val dismissAnimated = LocalSheetDismiss.current
            val keyboard = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            var query by remember { mutableStateOf("") }
            val filtered = remember(sources, query) { SiteSearch.filter(sources, query) }
            val listState = rememberLazyListState()
            val selectedIndex = filtered.indexOfFirst { it.key == currentSource?.key }
            LaunchedEffect(query.isEmpty()) {
                if (query.isEmpty() && selectedIndex > 0) listState.scrollToItem(selectedIndex)
            }
            SearchField(
                query = query,
                onQueryChange = { query = it },
                onSearch = { keyboard?.hide() },
                hint = stringResource(Res.string.home_site_search_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    // 与搜索页统一官方 SearchBar InputField 规格：
                    // 胶囊形（SearchField 内 CircleShape 等价 50%）、
                    // 最小高度 SearchBarDefaults.InputFieldMinHeight(45dp)。
                    .height(SearchBarDefaults.InputFieldMinHeight),
                // 配置切换已收至顶栏右钮小弹窗，站点抽屉只管
                // 配置内站点（搜索框尾部订阅下拉已删，与小弹窗
                // 重复、原版亦已删）。
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .clearFocusOnDrag(focusManager)
                    .pointerInput(focusManager) {
                        detectTapGestures(onTap = { focusManager.clearFocus() })
                    },
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        LoadStateBox(
                            state = LoadState.Empty,
                            emptyText = stringResource(
                                if (query.isEmpty()) Res.string.config_empty_subscribe else Res.string.home_site_search_empty,
                            ),
                            errorText = "",
                            retryText = "",
                            emptyIcon = MiuixIcons.Symbol.NoContent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        )
                    }
                }
                itemsIndexed(filtered) { index, bean ->
                    val selected = bean.key == currentSource?.key
                    SettingsCard(
                        position = when {
                            filtered.size == 1 -> SettingsCardPosition.SINGLE
                            index == 0 -> SettingsCardPosition.FIRST
                            index == filtered.size - 1 -> SettingsCardPosition.LAST
                            else -> SettingsCardPosition.MIDDLE
                        },
                        // 分组段无行间隙、白卡面（官方 groupedCardItems）。
                        color = MiuixTheme.colorScheme.surfaceContainer,
                    ) {
                        SettingsOptionRow(
                            title = bean.name ?: bean.key.orEmpty(),
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    vm.switchSource(bean)
                                }
                                dismissAnimated()
                            },
                        )
                    }
                }
                item {
                    SettingsGroup(title = null, modifier = Modifier.padding(top = 20.dp), cardHorizontalPadding = 0.dp) {
                        SettingsCard(
                            position = SettingsCardPosition.SINGLE,
                        ) {
                            SettingsRow(
                                title = stringResource(Res.string.settings_config_manage),
                                onClick = {
                                    dismissAnimated()
                                    ConfigManageActivity.start(context)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSearchSettings) {
        val searchSources by vm.searchSources.collectAsStateWithLifecycle()
        val searchSettings by vm.searchSettings.collectAsStateWithLifecycle()
        SearchSettingsSheet(
            sources = searchSources.sources,
            selected = searchSources.pickedKeys,
            onApplySelection = { vm.applySourceSelection(it) },
            exactMatch = searchSettings.exactMatch,
            onExactMatchChange = vm::setExactMatch,
            homeLayout = homeLayout,
            onHomeLayoutChange = vm::setHomeLayout,
            onDismiss = { showSearchSettings = false },
        )
    }

    val menuContext = LocalContext.current
    VodCardMenu(vodMenu) { menuContext.jumpToSearch(it) }
}

private fun handleCardClick(vm: HomeViewModel, video: Movie.Video, context: android.content.Context) {
    context.dispatchVodCardClick(video, onAction = { vm.handleAction(it) })
}

@Composable
private fun PartitionSection(
    title: String,
    state: HomePartitionState,
    videos: List<Movie.Video>,
    onLoadMore: () -> Unit,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    onOpenAll: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    cardWidth: Dp = 110.dp,
    modifier: Modifier = Modifier,
) {
    // B 案：分区不带不透明底，种子色晕由 backdrop 延入内容区
    // 淡至 surface；滚过 hero 后 backdrop 已淡至 surface，
    // 标题/剧名不压海报色。
    // 对齐层次：分区上距 16dp，标题/卡首张左 inset
    // 统一 16dp 一条线，「全部」右 inset 同为 16dp；
    // 卡剧名居中卡宽（VodCard Stacked）。
    Column(modifier = modifier.padding(top = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 底距 8→12：「全部」胶囊阴影下扩预留，避免影尾
                // 被下方海报卡盖切。
                .padding(end = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 分区标题 title4 18sp Bold onBackground，与分类
            // 小标题 subtitle 14sp 灰、卡名 body2 14sp 拉开层次。
            Text(
                text = title,
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
            )
            if (onOpenAll != null) {
                // 胶囊尾箭头全站去除（M9）：「全部」只留文字。
                HomeCapsule(
                    text = stringResource(Res.string.common_all),
                    onClick = onOpenAll,
                )
            }
        }
        when (state) {
            HomePartitionState.Idle -> Unit

            HomePartitionState.Loading -> LoadStateBox(
                // 官方无骨架屏：LoadStateBox 加载态；高度按卡片
                // 海报 2:3 预留，切换真实卡不大幅跳位。
                state = LoadState.Loading,
                emptyText = "",
                errorText = "",
                retryText = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cardWidth * 1.5f),
            )

            HomePartitionState.Empty -> LoadStateBox(
                state = LoadState.Empty,
                emptyText = stringResource(Res.string.common_empty_content),
                errorText = "",
                retryText = "",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            HomePartitionState.Error -> LoadStateBox(
                state = LoadState.Error(),
                emptyText = "",
                errorText = stringResource(Res.string.common_load_failed_network),
                retryText = stringResource(Res.string.common_retry),
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            HomePartitionState.Ready -> {
                val videoKeys = remember(videos) { videos.uniqueLazyKeys { it.id.orEmpty() } }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        videos,
                        key = { index, _ -> videoKeys.getOrElse(index) { "__idx_$index" } },
                    ) { _, video ->
                        VodCard(
                            video = video,
                            onClick = { onCardClick(video) },
                            onLongClick = { onCardLongClick(video) },
                            modifier = Modifier.width(cardWidth),
                            style = VodCardStyle.Stacked,
                        )
                    }
                    item(key = "more_$title") {
                        LaunchedEffect(videos.size) { onLoadMore() }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryChips(
    sorts: List<MovieSort.SortData>,
    onOpenSort: (MovieSort.SortData) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (sorts.isEmpty()) return
    // B 案：同分区去不透明底，压在色晕淡出段上（晕至此已浅）。
    // 顶距 16→10、标题下距 8→2：给下方 LazyRow 纵向阴影
    // 预留让位，胶囊视觉位置不变（10+2+12=16+8）。
    Column(modifier = modifier.padding(top = 10.dp)) {
        // 全部分类小标题保留官方 SmallTitle（subtitle 14sp 灰），
        // insideMargin 左 28→16 与胶囊首项对齐。
        SmallTitle(
            text = stringResource(Res.string.home_all_categories),
            insideMargin = PaddingValues(start = 16.dp, end = 16.dp, bottom = 2.dp),
        )
        LazyRow(
            // 纵向 contentPadding 12dp：LazyRow 视口裁切，分类
            // 胶囊玻璃阴影（外扩约 21dp、可见段约 10dp）须在
            // 视口内预留，否则上下影被行边缘切平。
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(sorts) { sort ->
                // 分类胶囊接柔光玻璃（用户拍板）：同分区「全部」
                // HomeCapsule 的 miuixGlassBar 采样色晕，不再
                // MiuixChip 实色面；横内距 14dp 与原 small 档
                // 几何一致（高约 30dp、body2）。
                HomeCapsule(
                    text = sort.name ?: "",
                    onClick = { onOpenSort(sort) },
                    horizontalPadding = 14.dp,
                )
            }
        }
    }
}

@Composable
private fun HomeCapsule(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Normal,
    horizontalPadding: Dp = 10.dp,
) {
    // 首页玻璃胶囊（分区「全部」/分类胶囊共用）：圆角
    // 20dp 即真胶囊，miuixGlassBar 柔光玻璃采样色晕；
    // 无尾箭头（M9）。
    Row(
        modifier = modifier
            .miuixGlassBar(
                cornerRadius = 20.dp,
                fallbackColor = MiuixTheme.colorScheme.secondaryVariant,
                shadow = true,
            )
            .heightIn(min = 30.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MiuixTheme.textStyles.body2,
            fontWeight = fontWeight,
            color = MiuixTheme.colorScheme.onSecondaryVariant,
            maxLines = 1,
        )
    }
}
