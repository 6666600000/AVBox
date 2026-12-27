package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.github.avbox.osc.ui.md3host.OfficialMenuGroup
import com.github.avbox.osc.ui.md3host.OfficialMenuPopup
import com.github.avbox.osc.ui.md3host.OfficialSelectableMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.ui.WindowSize
import com.github.avbox.osc.ui.components.ClearFocusOnImeDismiss
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.components.PressableCard
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionFastEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.page.SearchSourceResult
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.HorizontalDivider
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.InputField
import com.github.avbox.osc.ui.md3.SearchBarDefaults
import com.github.avbox.osc.ui.md3host.Md3Motion
import com.github.avbox.osc.ui.md3host.NavigationRail
import com.github.avbox.osc.ui.md3.SearchClearButton
import com.github.avbox.osc.ui.md3.Surface
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.Card

@Composable
fun LayoutSwitchAction(
    selected: SearchLayout,
    onSelect: (SearchLayout) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        // 设计稿屏 15 尾部 tune 筛选入口：官方 IconButton
        // 触控 48、图标 24；菜单承接结果布局单选（存量功能）。
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Tune),
                contentDescription = stringResource(Res.string.search_settings),
                tint = Md3Theme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
        // 布局菜单走官方 Expressive 分组菜单
        // （同 OptionMenu），不再自绘 Card 行。
        // 锚点对齐 ⋮ 钮底末角（搜索框 trailing 右侧）：
        // 面板右缘对钮右缘、钮下 4dp，不再从钮左缘向右
        // 展开越屏被夹紧压钮。
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            OfficialMenuPopup(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                OfficialMenuGroup {
                    OfficialSelectableMenuItem(
                        text = stringResource(
                            Res.string.search_result_layout_horizontal,
                        ),
                        icon = Md3Icons.Symbol.HorizontalSplit
                            .toImageVector(),
                        selected = selected == SearchLayout.Horizontal,
                        index = 0,
                        count = 2,
                        onClick = {
                            expanded = false
                            onSelect(SearchLayout.Horizontal)
                        },
                    )
                    OfficialSelectableMenuItem(
                        text = stringResource(
                            Res.string.search_result_layout_vertical,
                        ),
                        icon = Md3Icons.Symbol.VerticalSplit
                            .toImageVector(),
                        selected = selected == SearchLayout.Vertical,
                        index = 1,
                        count = 2,
                        onClick = {
                            expanded = false
                            onSelect(SearchLayout.Vertical)
                        },
                    )
                }
            }
        }
    }
}

// 搜索站点导航（全规范批 3）：compact 走 modal drawer，
// medium+ 走 80dp navigation rail；160dp expanded rail
// 登记偏离清零。选中容器 secondaryContainer，行带图标+计数。
internal val SearchRailWidth = 80.dp
internal val SearchDrawerWidth = 320.dp

/**
 * 站点名重复前缀（四页优化图①）：订阅源站点名普遍为
 * 「初忆 | 4KMP」形态，rail/结果卡标签里每行重复同一
 * 前缀只会把短名截断。全部命中站点共享同一非空前缀时
 * 展示去前缀短名（同搜索设置分组短名口径，分隔符
 * 「|」/「｜」/「丨」）；混合订阅（前缀不一）保留全名，避免
 * 不同订阅的同名站点无法区分。仅展示层，筛选/跳转仍
 * 用全名。
 */
fun commonSitePrefix(names: List<String>): String? {
    if (names.isEmpty()) return null
    val prefixes = names.map { name ->
        val sep = name.indexOfFirst { it == '|' || it == '｜' || it == '丨' }
        if (sep > 0 && name.substring(sep + 1).isNotBlank()) {
            name.substring(0, sep).trim().takeIf { it.isNotEmpty() }
        } else {
            null
        }
    }
    val first = prefixes.first() ?: return null
    return first.takeIf { prefix -> prefixes.all { it == prefix } }
}

fun displaySiteName(name: String, commonPrefix: String?): String {
    if (commonPrefix == null) return name
    val sep = name.indexOfFirst { it == '|' || it == '｜' || it == '丨' }
    if (sep <= 0 || name.substring(0, sep).trim() != commonPrefix) return name
    return name.substring(sep + 1).trim().ifEmpty { name }
}

/** 结果卡站点短名（精致化⑦）：「🎆 | 花火 | APP」→「花火」、
 * 「初忆 | 4KMP」→「4KMP」；无分隔保留全名。仅卡上 pill
 * 展示，抽屉/分组仍用 displaySiteName 保可区分。 */
internal fun shortSiteName(name: String): String {
    val parts = name.split('|', '｜', '丨').map { it.trim() }.filter { it.isNotEmpty() }
    return when {
        parts.size >= 3 -> parts[1]
        parts.size == 2 -> parts[1]
        else -> name
    }
}


@Composable
fun RailResults(
    hits: List<SearchSourceResult>,
    running: Boolean,
    totalSites: Int = hits.size,
    doneSites: Int = hits.size,
    selectedSource: String?,
    onSelectSource: (String?) -> Unit,
    topPad: Dp,
    listState: LazyListState,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
) {
    val commonPrefix = remember(hits) {
        commonSitePrefix(hits.map { it.sourceName })
    }
    val rows = remember(hits, selectedSource, commonPrefix) {
        hits
            .filter { selectedSource == null || it.sourceKey == selectedSource }
            .flatMap { result ->
                val label = displaySiteName(result.sourceName, commonPrefix)
                result.videos.map { label to it }
            }
    }
    var siteQuery by rememberSaveable { mutableStateOf("") }
    val visibleSites = remember(hits, siteQuery, commonPrefix) {
        val keyword = siteQuery.trim()
        if (keyword.isEmpty()) {
            hits
        } else {
            hits.filter {
                it.sourceName.contains(keyword, ignoreCase = true) ||
                    displaySiteName(it.sourceName, commonPrefix)
                        .contains(keyword, ignoreCase = true)
            }
        }
    }
    LaunchedEffect(selectedSource) {
        if (rows.isNotEmpty()) listState.scrollToItem(0)
    }
    val focusManager = LocalFocusManager.current
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    val selectedLabel = hits.firstOrNull { it.sourceKey == selectedSource }
        ?.let { displaySiteName(it.sourceName, commonPrefix) }
        ?: stringResource(Res.string.common_all)
    val totalCount = hits.sumOf { it.videos.size }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        Row(modifier = Modifier.fillMaxSize()) {
            if (!compact) {
                // medium+：80dp rail（图标+labelMedium+计数）。
                NavigationRail(
                    modifier = Modifier
                        .padding(top = topPad)
                        .clearFocusOnDrag(focusManager),
                    expanded = false,
                    color = Md3Theme.colorScheme.surfaceContainer,
                    defaultWindowInsetsPadding = false,
                    minWidth = SearchRailWidth,
                    expandedWidth = SearchRailWidth,
                ) {
                    SearchRailItem(
                        name = stringResource(Res.string.common_all),
                        count = totalCount,
                        selected = selectedSource == null,
                        onClick = { onSelectSource(null) },
                    )
                    visibleSites.forEach { result ->
                        SearchRailItem(
                            name = displaySiteName(result.sourceName, commonPrefix),
                            count = result.videos.size,
                            selected = selectedSource == result.sourceKey,
                            onClick = { onSelectSource(result.sourceKey) },
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                if (compact) {
                    // compact：站点选择 assist chip 开 modal drawer。
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = topPad + 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier
                                .animateContentSize(
                                    animationSpec = motionSpatialSpec(),
                                )
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    },
                                    indication = LocalIndication.current,
                                    onClick = { drawerOpen = true },
                                ),
                            color = Md3Theme.colorScheme.secondaryContainer,
                            contentColor = Md3Theme.colorScheme.onSecondaryContainer,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    painter = rememberSymbolPainter(
                                        Md3Icons.Symbol.Link,
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = selectedLabel,
                                    style = Md3Theme.textStyles.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = rows.size.toString(),
                                    style = Md3Theme.textStyles.labelLarge,
                                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                                )
                                Icon(
                                    painter = rememberSymbolPainter(
                                        Md3Icons.Symbol.ExpandMore,
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
                if (!compact) {
                    Text(
                        text = stringResource(
                            Res.string.search_group_count,
                            selectedLabel,
                            rows.size,
                        ),
                        style = Md3Theme.textStyles.sectionRefined,
                        color = Md3Theme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            start = 16.dp, end = 16.dp, top = topPad + 12.dp,
                        ),
                    )
                }
                SearchResultsGrid(
                    rows = rows,
                    running = running,
                    selectedSource = selectedSource,
                    topPad = if (compact) 12.dp else topPad + 8.dp,
                    listState = listState,
                    onCardClick = onCardClick,
                    onCardLongClick = onCardLongClick,
                    modifier = Modifier
                        .weight(1f)
                        .clearFocusOnDrag(focusManager),
                )
            }
        }
        // compact modal drawer：scrim 32% + 左贴边面板
        // （surfaceContainerLow、末侧圆角 16、行 56 pill）。
        AnimatedVisibility(
            visible = compact && drawerOpen,
            enter = fadeIn(animationSpec = Md3Motion.defaultEffects()),
            exit = fadeOut(animationSpec = Md3Motion.fastEffects()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.32f),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { drawerOpen = false },
                    ),
            )
        }
        AnimatedVisibility(
            visible = compact && drawerOpen,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = Md3Motion.defaultSpatial(),
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { -it },
                animationSpec = Md3Motion.fastSpatial(),
            ),
        ) {
            Column(
                modifier = Modifier
                    .width(minOf(SearchDrawerWidth, maxWidth - 56.dp))
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                    )
                    .background(Md3Theme.colorScheme.surfaceContainerLow)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(top = topPad + 16.dp, bottom = 16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(Res.string.search_select_site),
                    style = Md3Theme.textStyles.titleLarge,
                    color = Md3Theme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                )
                RailSiteFilterField(
                    query = siteQuery,
                    onQueryChange = { siteQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(16.dp))
                SearchDrawerItem(
                    name = stringResource(Res.string.common_all),
                    count = totalCount,
                    selected = selectedSource == null,
                    onClick = {
                        onSelectSource(null)
                        drawerOpen = false
                    },
                )
                visibleSites.forEachIndexed { index, result ->
                    SearchDrawerItem(
                        name = displaySiteName(result.sourceName, commonPrefix),
                        count = result.videos.size,
                        selected = selectedSource == result.sourceKey,
                        onClick = {
                            onSelectSource(result.sourceKey)
                            drawerOpen = false
                        },
                    )
                    if (index != visibleSites.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 28.dp),
                            color = Md3Theme.colorScheme.dividerLine,
                        )
                    }
                }
                Text(
                    text = stringResource(
                        Res.string.search_site_disable_hint,
                    ),
                    style = Md3Theme.textStyles.labelMedium,
                    color = Md3Theme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(
                        start = 24.dp, end = 24.dp, top = 16.dp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SearchResultsGrid(
    rows: List<Pair<String, Movie.Video>>,
    running: Boolean,
    selectedSource: String?,
    topPad: Dp,
    listState: LazyListState,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val columns = WindowSize.rowColumns((maxWidth - 32.dp).value.toInt(), 3)
        val pageRows = remember(rows, columns) { rows.chunked(columns) }
        val pageRowKeys = remember(pageRows) {
            pageRows.uniqueLazyKeys { chunk ->
                chunk.joinToString("|") { "${it.second.sourceKey.orEmpty()}:${it.second.id.orEmpty()}" }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topPad,
                bottom = 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 波浪进度+状态行由 SearchResultsSection 顶部统一承接。
            itemsIndexed(
                pageRows,
                key = { index, _ -> pageRowKeys.getOrElse(index) { "__idx_$index" } },
            ) { _, chunk ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.animateItem(
                        fadeInSpec = motionEffectsSpec(),
                        placementSpec = null,
                        fadeOutSpec = motionFastEffectsSpec(),
                    ),
                ) {
                    chunk.forEach { (siteName, video) ->
                        SearchResultRow(
                            video = video,
                            siteName = siteName.takeIf { selectedSource == null },
                            onClick = { onCardClick(video) },
                            onLongClick = { onCardLongClick(video) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - chunk.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            if (rows.isEmpty() && !running) {
                item(key = "rail_empty") {
                    LoadStateBox(
                        state = LoadState.Empty,
                        emptyText = stringResource(Res.string.search_site_empty),
                        errorText = "",
                        retryText = "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                            .animateItem(
                                fadeInSpec = motionEffectsSpec(),
                                placementSpec = null,
                                fadeOutSpec = motionFastEffectsSpec(),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchDrawerItem(
    name: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            Md3Theme.colorScheme.onSecondaryContainer
        } else {
            Md3Theme.colorScheme.onSurfaceVariantSummary
        },
        animationSpec = Md3Motion.defaultEffects(),
        label = "drawerItemContent",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            Md3Theme.colorScheme.secondaryContainer
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        animationSpec = Md3Motion.defaultEffects(),
        label = "drawerItemContainer",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = name,
            style = Md3Theme.textStyles.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = count.toString(),
            style = Md3Theme.textStyles.labelMedium.copy(
                fontFeatureSettings = "tnum",
            ),
            color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        )
    }
}

@Composable
private fun RailSiteFilterField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    var fieldFocused by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    ClearFocusOnImeDismiss(focusManager, fieldFocused)
    // InputField 真源（同主搜索框 SearchField）：官方
    // SearchBar 56 形态 token 自组；聚焦上报展开，提交
    // 清焦点（存量语义），不截获系统返回。
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { focusManager.clearFocus() },
        expanded = expanded,
        onExpandedChange = { expanded = it },
        label = stringResource(Res.string.search_site_filter_hint),
        modifier = modifier
            .height(SearchBarDefaults.InputFieldMinHeight)
            .onFocusChanged { fieldFocused = it.isFocused },
        // leading/trailing 不传自定义：默认搜索图标 24 +
        // 默认清除钮，内距走 SearchBarDefaults 真源。
    )
}

@Composable
fun SearchRailItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    // 80 rail 行：指示器 64x32 压图标、labelMedium 标签、
    // 计数小字；选中 secondaryContainer。
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            Md3Theme.colorScheme.onSecondaryContainer
        } else {
            Md3Theme.colorScheme.onSurfaceVariantSummary
        },
        animationSpec = Md3Motion.defaultEffects(),
        label = "railItemContent",
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) {
            Md3Theme.colorScheme.secondaryContainer
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        animationSpec = Md3Motion.defaultEffects(),
        label = "railItemIndicator",
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .width(64.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(indicatorColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Link),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = Md3Theme.textStyles.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        if (count != null) {
            Text(
                text = count.toString(),
                style = Md3Theme.textStyles.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SearchResultRow(
    video: Movie.Video,
    siteName: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PressableCard(
        onClick = onClick,
        onLongClick = onLongClick,
        cornerRadius = 16.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(Md3Theme.colorScheme.surfaceContainer)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VodPoster(
                name = video.name,
                pic = video.pic,
                year = video.year,
                sourceKey = video.sourceKey,
                tmdbCacheOnly = true,
                altName = video.en,
                modifier = Modifier
                    .width(64.dp)
                    .height(88.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 12.dp, end = 4.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                Text(
                    text = video.name ?: "",
                    style = Md3Theme.textStyles.titleMediumEmphasized,
                    color = Md3Theme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                // 基线槽恒定（⑧）：note 空也占一行高。
                Text(
                    text = video.note.orEmpty(),
                    style = Md3Theme.textStyles.bodySmall,
                    color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(16.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val meta = searchMetaText(video)
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = Md3Theme.textStyles.bodySmall,
                            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    if (siteName != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = shortSiteName(siteName),
                            style = Md3Theme.textStyles.labelSmall,
                            color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // 站点标签胶囊形灰底（四页优化图①），
                            // 同历史 chip 胶囊口径。
                            modifier = Modifier
                                .widthIn(max = 72.dp)
                                .clip(CircleShape)
                                .background(Md3Theme.colorScheme.surface)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

fun searchMetaText(video: Movie.Video): String = listOfNotNull(
    video.year.takeIf { it > 0 }?.toString(),
    video.area?.takeIf { it.isNotBlank() },
    video.type?.takeIf { it.isNotBlank() },
).joinToString(" · ")
