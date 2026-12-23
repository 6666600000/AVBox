package com.github.avbox.osc.ui

import androidx.compose.foundation.BorderStroke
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
import com.github.avbox.osc.ui.components.AnchoredMenu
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
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.clearFocusOnDrag
import com.github.avbox.osc.ui.page.SearchSourceResult
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.NavigationRail
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupItem
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults

@Composable
fun LayoutSwitchAction(
    selected: SearchLayout,
    onSelect: (SearchLayout) -> Unit,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        // 官方 IconButton 默认 40x40（恢复，不再缩 30dp）。
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                contentDescription = stringResource(Res.string.search_settings),
                tint = MiuixTheme.colorScheme.onSurface,
                            )
        }
        // 布局菜单并入官方 GlassPopup 形态（同 OptionMenu）：
        // sizing 全官方（宽 200-288dp、SafeMargin 12dp、morph），
        // 行用官方 GlassPopupItem（图标 + 选中勾/primary），
        // 不再自绘 Card 行/156dp 窄面板。
        AnchoredMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            sizing = GlassPopupSizing(),
        ) {
            Column(
                modifier = Modifier.widthIn(
                    min = GlassPopupDefaults.MinWidth,
                    max = GlassPopupDefaults.MaxWidth,
                ),
            ) {
                GlassPopupItem(
                    text = stringResource(Res.string.search_result_layout_horizontal),
                    icon = MiuixIcons.Symbol.HorizontalSplit.toImageVector(),
                    selected = selected == SearchLayout.Horizontal,
                    onClick = {
                        expanded = false
                        onSelect(SearchLayout.Horizontal)
                    },
                )
                GlassPopupItem(
                    text = stringResource(Res.string.search_result_layout_vertical),
                    icon = MiuixIcons.Symbol.VerticalSplit.toImageVector(),
                    selected = selected == SearchLayout.Vertical,
                    onClick = {
                        expanded = false
                        onSelect(SearchLayout.Vertical)
                    },
                )
                // 精准搜索收进顶栏菜单（勾选态即开关态），
                // 结果区不再常驻开关行占高/抢眼；空结果时
                // 同样可从此关掉。点击后关菜单看重筛结果。
                GlassPopupItem(
                    text = stringResource(Res.string.search_exact),
                    icon = MiuixIcons.Symbol.Filter.toImageVector(),
                    selected = exactMatch,
                    onClick = {
                        expanded = false
                        onExactMatchChange(!exactMatch)
                    },
                )
            }
        }
    }
}

// 官方 NavigationRail expanded 形态在竖版结果页的宽度：
// 登记偏离（用户 2026-12-23 拍板案A）：官方 ExpandedWidth
// 240dp（rc06 basic/NavigationRail.kt）为宽屏档，390dp 竖屏
// 只剩约 150dp 内容区不可用，故保留 160dp，
// 无图标行标签可用宽约 108dp（160-双侧 margin12-
// 双侧 content padding14），14sp 下「初忆｜天堂4K」
// 一类站点名可完整显示、不再截成「初忆｜…」。
internal val SearchRailWidth = 160.dp

/**
 * 站点名重复前缀（四页优化图①）：订阅源站点名普遍为
 * 「初忆 | 4KMP」形态，rail/结果卡标签里每行重复同一
 * 前缀只会把短名截断。全部命中站点共享同一非空前缀时
 * 展示去前缀短名（同搜索设置分组短名口径，分隔符
 * 「|」/「｜」/「丨」）；混合订阅（前缀不一）保留全名，避免
 * 不同订阅的同名站点无法区分。仅展示层，筛选/跳转仍
 * 用全名。
 */
internal fun commonSitePrefix(names: List<String>): String? {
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

internal fun displaySiteName(name: String, commonPrefix: String?): String {
    if (commonPrefix == null) return name
    val sep = name.indexOfFirst { it == '|' || it == '｜' || it == '丨' }
    if (sep <= 0 || name.substring(0, sep).trim() != commonPrefix) return name
    return name.substring(sep + 1).trim().ifEmpty { name }
}


@Composable
fun RailResults(
    hits: List<SearchSourceResult>,
    running: Boolean,
    selectedSource: String?,
    onSelectSource: (String?) -> Unit,
    topPad: Dp,
    listState: LazyListState,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
) {
    // 全部命中共享同一站点名前缀时 rail/结果卡标签去前缀
    // （见 commonSitePrefix）；按全部 hits 算而非筛选后，
    // 选站点/过滤时标签不跳变。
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
            // 全名与去前缀短名都可过滤（用户按看到的短名搜）。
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

    Row(modifier = Modifier.fillMaxSize()) {
        // 官方 NavigationRail expanded 宿主（rc06 源码
        // basic/NavigationRail.kt）：内置分隔线与纵向滚动列；
        // 行不用官方 NavigationRailItem——其 icon 为必填参数，
        // 用户要求左栏图标全删，行按官方 expanded pill 几何
        // （margin12/圆角16/content padding14、选中面
        // surfaceContainerHigh）自组无图标左对齐行，登记偏离。
        // 站点筛选进官方 header
        // 槽（其后 HeaderSpacing 24dp、列 VerticalPadding
        // 24dp 均官方默认）。defaultWindowInsetsPadding 关：
        // 顶距已由顶栏宿主 topPad 承担，再叠状态栏 inset
        // 会双重下沉。color 走 surface 画布（HyperOS 色板），
        // 与结果区同底、靠官方分隔线分界。
        NavigationRail(
            modifier = Modifier
                .padding(top = topPad)
                .clearFocusOnDrag(focusManager),
            expanded = true,
            header = {
                RailSiteFilterField(
                    query = siteQuery,
                    onQueryChange = { siteQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                )
            },
            color = MiuixTheme.colorScheme.surface,
            showDivider = true,
            defaultWindowInsetsPadding = false,
            minWidth = SearchRailWidth,
            expandedWidth = SearchRailWidth,
        ) {
            SearchRailItem(
                name = stringResource(Res.string.common_all),
                selected = selectedSource == null,
                onClick = { onSelectSource(null) },
            )
            visibleSites.forEach { result ->
                SearchRailItem(
                    name = displaySiteName(result.sourceName, commonPrefix),
                    selected = selectedSource == result.sourceKey,
                    onClick = { onSelectSource(result.sourceKey) },
                )
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .clearFocusOnDrag(focusManager),
        ) {
            val columns = WindowSize.rowColumns((maxWidth - 24.dp).value.toInt(), 3)
            val pageRows = remember(rows, columns) { rows.chunked(columns) }
            val pageRowKeys = remember(pageRows) {
                pageRows.uniqueLazyKeys { chunk ->
                    chunk.joinToString("|") { "${it.second.sourceKey.orEmpty()}:${it.second.id.orEmpty()}" }
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = topPad + 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (running) {
                    item(key = "rail_progress") {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        )
                    }
                }
                itemsIndexed(
                    pageRows,
                    key = { index, _ -> pageRowKeys.getOrElse(index) { "__idx_$index" } },
                ) { _, chunk ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                .padding(vertical = 32.dp),
                        )
                    }
                }
            }
        }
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
    // 官方 InputField（同主搜索框 SearchField 接线）：45dp
    // 最小高/胶囊/底色/内边距全官方默认，不再自组
    // Surface+BasicTextField 胶囊；expanded 承接官方
    // tap-to-expand 聚焦流程，提交清焦点（存量语义）。
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { focusManager.clearFocus() },
        expanded = expanded,
        onExpandedChange = { expanded = it },
        label = stringResource(Res.string.search_site_filter_hint),
        modifier = modifier
            .onFocusChanged { fieldFocused = it.isFocused },
        // leading/trailing 不传自定义：官方默认搜索图标 +
        // 默认清除钮（start16/end8、trailing 8/16 内距与 tint 全官方）。
    )
}

@Composable
fun SearchRailItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 无图标左对齐行（用户 2026-12-23 定：左栏图标全删）：
    // 官方 NavigationRailItem icon 必填无法无图标，故行自组，
    // 几何照 rc06 NavigationRailDefaults expanded pill
    // （横 margin 12dp、圆角 16dp、content padding 14dp、
    // 选中面 surfaceContainerHigh、字重 Medium）。字阶由
    // 官方 expanded 标签 16sp 降 body2 14sp：删图标后标签
    // 可用宽约 108dp，14sp 下常见站点名完整显示不截断，
    // 行高约 49dp 仍达触控下限。label 超宽 ellipsis。
    PressableCard(
        onClick = onClick,
        cornerRadius = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (selected) {
                        Modifier.background(
                            MiuixTheme.colorScheme.surfaceContainerHigh,
                        )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 14.dp, vertical = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = name,
                style = MiuixTheme.textStyles.body2,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
        cornerRadius = CardDefaults.CornerRadius,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(MiuixTheme.colorScheme.surfaceContainer),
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
                    .width(68.dp)
                    .fillMaxHeight(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = video.name ?: "",
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!video.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = video.note.orEmpty(),
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val meta = searchMetaText(video)
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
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
                            text = siteName,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            // 站点标签胶囊形灰底（四页优化图①），
                            // 同历史 chip 胶囊口径。
                            modifier = Modifier
                                .widthIn(max = 90.dp)
                                .clip(CircleShape)
                                .background(MiuixTheme.colorScheme.secondaryVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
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
