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
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.page.SearchSourceResult
import com.github.avbox.osc.ui.platform.PlatformLinearProgress
import com.github.avbox.osc.ui.theme.ContinuousMenuContainer
import com.github.avbox.osc.ui.uniqueLazyKeys
import com.github.avbox.osc.util.SearchLayout
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.TabRowDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun LayoutSwitchAction(
    selected: SearchLayout,
    onSelect: (SearchLayout) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        // 官方 IconButton 默认 40x40（恢复，不再缩 30dp）。
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                contentDescription = stringResource(Res.string.search_result_layout),
                tint = MiuixTheme.colorScheme.onSurface,
                            )
        }
        AnchoredMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = ContinuousMenuContainer,
            // 官方画布色，不再 surfaceContainer 白卡覆盖。
            containerColor = MiuixTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .width(156.dp)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LayoutSwitchCard(
                    icon = MiuixIcons.Symbol.HorizontalSplit,
                    label = stringResource(Res.string.search_result_layout_horizontal),
                    selected = selected == SearchLayout.Horizontal,
                    onClick = {
                        expanded = false
                        onSelect(SearchLayout.Horizontal)
                    },
                )
                LayoutSwitchCard(
                    icon = MiuixIcons.Symbol.VerticalSplit,
                    label = stringResource(Res.string.search_result_layout_vertical),
                    selected = selected == SearchLayout.Vertical,
                    onClick = {
                        expanded = false
                        onSelect(SearchLayout.Vertical)
                    },
                )
            }
        }
    }
}

@Composable
fun LayoutSwitchCard(
    icon: VariableSymbol,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    // 统一选中语言（同 MiuixChip）：选中白卡 + primary 字/图标
    // + 1dp primary 描边，未选中灰底 + onSurface 字。
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selected) {
                    Modifier.border(
                        1.dp,
                        MiuixTheme.colorScheme.primary,
                        RoundedCornerShape(CardDefaults.CornerRadius),
                    )
                } else {
                    Modifier
                },
            ),
        cornerRadius = CardDefaults.CornerRadius,
        colors = CardDefaults.defaultColors(
            color = if (selected) {
                MiuixTheme.colorScheme.surfaceContainer
            } else {
                MiuixTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (selected) {
                MiuixTheme.colorScheme.primary
            } else {
                MiuixTheme.colorScheme.onSurface
            },
        ),
        showIndication = true,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 选中 primary 标题/图标 + 对勾，描边见上。
            Icon(
                painter = rememberSymbolPainter(icon),
                contentDescription = null,
                tint = if (selected) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.onSurface
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                color = if (selected) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.onSurface
                },
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Ok),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

internal val SearchRailWidth = 140.dp


@Composable
fun RailResults(
    hits: List<SearchSourceResult>,
    running: Boolean,
    selectedSource: String?,
    onSelectSource: (String?) -> Unit,
    topPad: Dp,
    railState: LazyListState,
    listState: LazyListState,
    onCardClick: (Movie.Video) -> Unit,
    onCardLongClick: (Movie.Video) -> Unit,
) {
    val rows = remember(hits, selectedSource) {
        hits
            .filter { selectedSource == null || it.sourceKey == selectedSource }
            .flatMap { result -> result.videos.map { result.sourceName to it } }
    }

    var siteQuery by rememberSaveable { mutableStateOf("") }
    val visibleSites = remember(hits, siteQuery) {
        val keyword = siteQuery.trim()
        if (keyword.isEmpty()) {
            hits
        } else {
            hits.filter { it.sourceName.contains(keyword, ignoreCase = true) }
        }
    }

    val railKeys = remember(visibleSites) { visibleSites.uniqueLazyKeys { "rail_" + it.sourceKey } }

    LaunchedEffect(selectedSource) {
        if (rows.isNotEmpty()) listState.scrollToItem(0)
    }

    val focusManager = LocalFocusManager.current

    Row(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = railState,
            modifier = Modifier
                .width(SearchRailWidth)
                .clearFocusOnDrag(focusManager),
            contentPadding = PaddingValues(start = 12.dp, end = 10.dp, top = topPad + 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            item(key = "rail_filter") {
                RailSiteFilterField(
                    query = siteQuery,
                    onQueryChange = { siteQuery = it },
                )
            }
            item(key = "rail_all") {
                SearchRailItem(
                    name = stringResource(Res.string.common_all),
                    selected = selectedSource == null,
                    onClick = { onSelectSource(null) },
                    icon = MiuixIcons.Symbol.GridView,
                )
            }
            itemsIndexed(visibleSites, key = { index, _ -> railKeys.getOrElse(index) { "__idx_$index" } }) { _, result ->
                SearchRailItem(
                    name = result.sourceName,
                    selected = selectedSource == result.sourceKey,
                    onClick = { onSelectSource(result.sourceKey) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = motionEffectsSpec(),
                        placementSpec = motionSpatialSpec(),
                        fadeOutSpec = motionEffectsSpec(),
                    ),
                )
            }
        }
        // 官方默认分隔线色（dividerLine），不再 α0.4 自调。
        VerticalDivider(
            modifier = Modifier.padding(top = topPad + 8.dp, bottom = 12.dp),
        )
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .clearFocusOnDrag(focusManager),
        ) {
            val columns = WindowSize.rowColumns((maxWidth - 22.dp).value.toInt(), 3)
            val pageRows = remember(rows, columns) { rows.chunked(columns) }
            val pageRowKeys = remember(pageRows) {
                pageRows.uniqueLazyKeys { chunk ->
                    chunk.joinToString("|") { "${it.second.sourceKey.orEmpty()}:${it.second.id.orEmpty()}" }
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 10.dp, end = 12.dp, top = topPad + 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (running) {
                    item(key = "rail_progress") {
                        PlatformLinearProgress(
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { fieldFocused = it.isFocused },
        leadingIcon = {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                // 官方搜索清除钮（20dp 灰圆叉）。
                SearchClearButton(
                    onClick = { onQueryChange("") },
                    contentDescription = stringResource(Res.string.common_clear),
                )
            }
        } else {
            null
        },
    )
}

@Composable
fun SearchRailItem(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    icon: VariableSymbol? = null,
    modifier: Modifier = Modifier,
) {
    // 与 chip 同一选中语言：选中白卡 + primary 字/描边，
    // 未选中灰底，圆角统一 TabRowCornerRadius(12dp)。
    val colors = MiuixTheme.colorScheme
    val contentColor = if (selected) colors.primary else colors.onSurface
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TabRowDefaults.TabRowCornerRadius),
        color = if (selected) colors.surfaceContainer else colors.surfaceContainerHigh,
        contentColor = contentColor,
        border = if (selected) BorderStroke(1.dp, colors.primary) else null,
    ) {
        Row(
            modifier = Modifier
                // 官方 BasicComponent 行几何：最小行高 56dp。
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    painter = rememberSymbolPainter(icon),
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = name,
                style = MiuixTheme.textStyles.body2,
                color = contentColor,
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
        shape = RoundedCornerShape(16.dp),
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
                    style = MiuixTheme.textStyles.headline2,
                    color = MiuixTheme.colorScheme.onSurface,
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
                            modifier = Modifier
                                .widthIn(max = 90.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MiuixTheme.colorScheme.surface.copy(alpha = 0.7f))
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
