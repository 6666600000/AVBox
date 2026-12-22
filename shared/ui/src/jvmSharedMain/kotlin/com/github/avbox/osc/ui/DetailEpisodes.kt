package com.github.avbox.osc.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.TmdbEpisode
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.SheetHeightFraction
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.platform.navigationBarInsetsIgnoringVisibility
import com.github.avbox.osc.util.EpisodeMatcher
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val EpisodeThumbWidth = 210.dp

@Composable
internal fun EpisodeRow(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    episodes: List<VodInfo.VodSeries>,
    playIndex: Int,
    currentFlag: String?,
    // A 白卡流：卡内无分区图标、未选中集卡走卡内嵌灰（白卡上不隐形）。
    card: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!card) {
                SectionTitleIcon(rememberSymbolPainter(MiuixIcons.Symbol.Playlist))
            }
            Text(
                text = stringResource(Res.string.detail_episodes),
                style = MiuixTheme.textStyles.title4,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (card) 0.dp else 8.dp),
            )
            PillAction(
                icon = if (info.reverseSort) {
                    MiuixIcons.Symbol.Sort1
                } else {
                    MiuixIcons.Symbol.Sort2
                },
                text = stringResource(if (info.reverseSort) Res.string.detail_order_asc else Res.string.detail_order_desc),
                onClick = { host.onToggleReverse() },
            )
            Spacer(Modifier.width(2.dp))
            PillAction(
                icon = MiuixIcons.Symbol.GridView,
                text = stringResource(Res.string.common_all),
                onClick = { host.onEpisodeSheetOpen() },
            )
        }
        val listState = rememberLazyListState()
        var prevReverseSort by remember { mutableStateOf(info.reverseSort) }
        var prevEpisodes by remember { mutableStateOf<List<VodInfo.VodSeries>?>(null) }
        val seasonHint = remember(info.name, currentFlag) {
            host.seasonHintFor(info.name, currentFlag)
        }
        val episodeNumbers = remember(episodes, info.reverseSort) {
            episodes.map { EpisodeMatcher.extractEpisodeNumber(it.name) }
        }
        val episodeMeta = rememberEpisodeMeta(
            state,
            host,
            info.name,
            info.en,
            info.year,
            episodes.size,
            seasonHint,
            episodeNumbers,
            info.reverseSort,
        )
        val thumbnails = !episodeMeta.isNullOrEmpty()
        LaunchedEffect(playIndex, currentFlag, episodes.size, info.reverseSort) {
            if (episodes.isEmpty()) return@LaunchedEffect
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
            val listReplaced = prevEpisodes !== episodes
            prevEpisodes = episodes
            val reverseChanged = info.reverseSort != prevReverseSort
            prevReverseSort = info.reverseSort
            if (reverseChanged && !listReplaced) return@LaunchedEffect
            if (playIndex >= 0) listState.scrollToItem(minOf(playIndex, episodes.size - 1))
        }
        val edgePadding = 16.dp
        BoxWithConstraints {
            val nameCardMaxWidth = (maxWidth - edgePadding * 2).coerceAtLeast(DetailItemMinWidth)
            LazyRow(
                state = listState,
                modifier = Modifier.mouseDragScroll(listState),
                contentPadding = PaddingValues(horizontal = edgePadding),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(episodes) { index, ep ->
                    if (thumbnails) {
                        EpisodeCard(
                            name = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString(),
                            episodeNumber = episodeNumbers.getOrNull(index)?.takeIf { it > 0 } ?: (index + 1),
                            episode = episodeMeta?.getOrNull(index),
                            selected = index == playIndex,
                            onClick = { host.onEpisodeClick(index) },
                            card = card,
                        )
                    } else if (!info.pic.isNullOrBlank()) {
                        EpisodeCard(
                            name = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString(),
                            episodeNumber = if (info.reverseSort) episodes.size - index else index + 1,
                            episode = null,
                            coverUrl = info.pic,
                            selected = index == playIndex,
                            onClick = { host.onEpisodeClick(index) },
                            card = card,
                        )
                    } else {
                        EpisodeNameCard(
                            name = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString(),
                            selected = index == playIndex,
                            onClick = { host.onEpisodeClick(index) },
                            maxWidth = nameCardMaxWidth,
                            card = card,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun rememberEpisodeMeta(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
    episodeCount: Int,
    seasonHint: Int?,
    episodeNumbers: List<Int>,
    reversed: Boolean,
): List<TmdbEpisode>? {
    val enabled = !name.isNullOrBlank() && episodeCount > 0
    val sourceOrder = remember(episodeNumbers, reversed) {
        if (reversed) episodeNumbers.reversed() else episodeNumbers
    }
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, name, altName, year, episodeCount, seasonHint, sourceOrder, epoch) {
        host.ensureTmdbEpisodeMeta(name, altName, year, episodeCount, seasonHint, sourceOrder)
    }
    val meta = state.tmdbEpisodeMeta
    if (!enabled) return null
    return if (reversed) meta?.asReversed() else meta
}

@Composable
private fun EpisodeCard(
    name: String,
    episodeNumber: Int,
    episode: TmdbEpisode?,
    selected: Boolean,
    onClick: () -> Unit,
    coverUrl: String? = null,
    card: Boolean = false,
) {
    val stillPath = episode?.stillPath.orEmpty()
    val title = episode?.name?.takeIf { it.isNotBlank() } ?: name
    Card(
        modifier = Modifier.width(EpisodeThumbWidth),
        cornerRadius = CardDefaults.CornerRadius,
        colors = CardDefaults.defaultColors(
            color = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.onSurface,
        ),
        showIndication = true,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(CardDefaults.CornerRadius))
                .background(
                    if (card) MiuixTheme.colorScheme.surfaceContainerHigh else detailCardColor(),
                )
                // 选集三形态统一选中语言：选中 1dp primary 描边 +
                // primary 标题（同名卡/sheet chip）；未选中
                // dividerLine 边界，纯黑模式占位底与画布可分。
                .border(
                    1.dp,
                    if (selected) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.dividerLine
                    },
                    RoundedCornerShape(CardDefaults.CornerRadius),
                ),
        ) {
            if (stillPath.isNotEmpty()) {
                AsyncImage(
                    model = TmdbImages.stillUrl(stillPath),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (!coverUrl.isNullOrBlank()) {
                VodPoster(
                    name = title,
                    pic = coverUrl,
                    resolveTmdb = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Text(
                text = episodeNumber.toString(),
                style = MiuixTheme.textStyles.footnote1,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 7.dp, vertical = 1.dp),
            )
        }
        Text(
            text = title,
            style = MiuixTheme.textStyles.body2,
            color = if (selected) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
    }
}

@Composable
private fun EpisodeNameCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    maxWidth: Dp,
    modifier: Modifier = Modifier,
    card: Boolean = false,
) {
    // 统一选中语言（同 MiuixChip/剧照卡/sheet chip）：选中白卡
    // + primary 字 + 1dp primary 描边，不再 primaryContainer
    // 蓝填充；未选中卡内嵌灰（白卡内）/白卡（卡外），纯黑下
    // 选中黑卡靠 primary 描边、未选中靠 dividerLine 描边分界。
    val colors = MiuixTheme.colorScheme
    Card(
        modifier = modifier
            .defaultMinSize(minHeight = DetailItemHeight)
            .widthIn(min = DetailItemMinWidth, max = maxWidth)
            .border(
                1.dp,
                if (selected) colors.primary else colors.dividerLine,
                RoundedCornerShape(CardDefaults.CornerRadius),
            ),
        cornerRadius = CardDefaults.CornerRadius,
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        colors = CardDefaults.defaultColors(
            color = when {
                selected -> colors.surfaceContainer
                // 白卡内未选中集卡走卡内嵌灰，否则白上白隐形。
                card -> colors.surfaceContainerHigh
                else -> detailCardColor()
            },
            contentColor = if (selected) colors.primary else colors.onSurface,
        ),
        showIndication = true,
        onClick = onClick,
    ) {
        Text(
            text = name,
            style = MiuixTheme.textStyles.body2,
            color = if (selected) colors.primary else colors.onSurface,
            maxLines = Int.MAX_VALUE,
            softWrap = true,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PillAction(icon: VariableSymbol, text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        cornerRadius = 8.dp,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = ButtonDefaults.buttonColors(
            color = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.onSurface,
        ),
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EpisodeSheet(state: DetailUiState, host: DetailHost, slideFromEnd: Boolean, showQuality: Boolean) {
    if (!state.episodeSheetOpen) return
    val info = state.info ?: return
    val currentFlag = info.playFlag
    val episodes = info.seriesMap?.get(currentFlag).orEmpty()
    val playIndex = info.playIndex
    val qualityOptions = state.qualityOptions
    val qualitySelected = state.qualitySelected

    val groupCount = when {
        episodes.size > 400 -> 120
        episodes.size > 100 -> 60
        else -> 20
    }
    val groups = if (episodes.size > groupCount) {
        val result = ArrayList<String>()
        var i = 0
        while (i < episodes.size) {
            val end = minOf(i + groupCount, episodes.size)
            result.add("${i + 1} - $end")
            i += groupCount
        }
        result
    } else {
        emptyList()
    }
    AVBoxBottomSheet(
        onDismissRequest = { host.onEpisodeSheetDismiss() },
        title = if (info.name.isNullOrEmpty()) {
                stringResource(Res.string.detail_episodes)
            } else {
                stringResource(Res.string.detail_episodes_of, info.name.orEmpty())
            },
        isScrollable = false,
        slideFromEnd = slideFromEnd,
        modifier = if (slideFromEnd) {
            Modifier
        } else {
            Modifier.fillMaxHeight(SheetHeightFraction)
        },
    ) {
        key(currentFlag, playIndex, episodes.size, info.reverseSort) {
            val initialIndex = playIndex.takeIf { it in episodes.indices } ?: 0
            val pagerState = rememberPagerState(initialPage = initialIndex / groupCount) {
                groups.size.coerceAtLeast(1)
            }
            val pagerScope = rememberCoroutineScope()
            val pageAnimationSpec = motionSpatialSpec<Float>()
            val dismissAnimated = LocalSheetDismiss.current
            Column(modifier = Modifier.fillMaxWidth()) {
                if (showQuality && qualityOptions.size > 1) {
                    val qualityState = rememberLazyListState()
                    val qualityKeys = remember(qualityOptions) { qualityOptions.uniqueLazyKeys { it } }
                    LazyRow(
                        state = qualityState,
                        modifier = Modifier.mouseDragScroll(qualityState),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(
                            qualityOptions,
                            key = { index, _ -> qualityKeys.getOrElse(index) { "__idx_$index" } },
                        ) { index, option ->
                            MiuixFilterChip(
                                selected = index == qualitySelected,
                                onClick = { host.onQualitySwitch(index) },
                                label = option,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                if (groups.isNotEmpty()) {
                    val selectedGroup = pagerState.targetPage
                    val groupState = rememberLazyListState(initialFirstVisibleItemIndex = selectedGroup)
                    val groupKeys = remember(groups) { groups.uniqueLazyKeys { it } }
                    LaunchedEffect(selectedGroup) {
                        val layout = snapshotFlow { groupState.layoutInfo }
                            .first { it.totalItemsCount == groups.size }
                        val visible = layout.visibleItemsInfo.any {
                            it.index == selectedGroup && it.offset >= layout.viewportStartOffset &&
                                it.offset + it.size <= layout.viewportEndOffset
                        }
                        if (!visible) groupState.animateScrollToItem(selectedGroup)
                    }
                    LazyRow(
                        state = groupState,
                        modifier = Modifier.mouseDragScroll(groupState),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(
                            groups,
                            key = { index, _ -> groupKeys.getOrElse(index) { "__idx_$index" } },
                        ) { index, label ->
                            MiuixFilterChip(
                                selected = index == selectedGroup,
                                onClick = {
                                    pagerScope.launch {
                                        pagerState.animateScrollToPage(index, animationSpec = pageAnimationSpec)
                                    }
                                },
                                label = label,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                val maxNameUnits = episodes.mapIndexed { index, ep ->
                    episodeNameUnits(ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString())
                }.maxOrNull() ?: 1f
                val columnUpperBound = if (slideFromEnd) 2 else 4
                val gridModifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                BoxWithConstraints(modifier = gridModifier) {
                    val fontSizeDp = with(LocalDensity.current) {
                        MiuixTheme.textStyles.body2.fontSize.toDp().value
                    }
                    val columnCount = episodeGridColumns(
                        maxWidthDp = maxWidth.value,
                        fontSizeDp = fontSizeDp,
                        maxNameUnits = maxNameUnits,
                        upperBound = columnUpperBound,
                    )
                    val episodeKeys = remember(episodes) { episodes.uniqueLazyKeys { it.name.orEmpty() } }
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = groups.size,
                        userScrollEnabled = groups.isNotEmpty(),
                        modifier = Modifier.fillMaxSize(),
                    ) { page ->
                        val pageStart = page * groupCount
                        val pageEpisodes = episodes.subList(pageStart, minOf(pageStart + groupCount, episodes.size))
                        val gridState = rememberLazyGridState(
                            initialFirstVisibleItemIndex = (initialIndex - pageStart)
                                .takeIf { it in pageEpisodes.indices } ?: 0,
                        )
                        LazyVerticalGrid(
                            state = gridState,
                            columns = GridCells.Fixed(columnCount),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = EpisodeGridSidePadding,
                                end = EpisodeGridSidePadding,
                                bottom = navigationBarInsetsIgnoringVisibility().asPaddingValues().calculateBottomPadding() + EpisodeGridSidePadding,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(EpisodeGridSpacing),
                            verticalArrangement = Arrangement.spacedBy(EpisodeGridSpacing),
                        ) {
                            gridItemsIndexed(
                                pageEpisodes,
                                key = { index, _ -> episodeKeys.getOrElse(pageStart + index) { "__idx_${pageStart + index}" } },
                            ) { pageIndex, ep ->
                                val index = pageStart + pageIndex
                                MiuixFilterChip(
                                    selected = index == playIndex,
                                    onClick = {
                                        host.onEpisodeClick(index)
                                        dismissAnimated()
                                    },
                                    label = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString(),
                                    modifier = Modifier.fillMaxWidth(),
                                    centerLabel = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

internal val EpisodeLabelFontSize = 13.sp

internal val EpisodeGridSidePadding = 16.dp

internal val EpisodeGridSpacing = 8.dp

internal const val ChipHorizontalPaddingDp = 16f

internal const val ChipTextSlackDp = 16f

private const val AsciiCharWidthUnits = 0.6

internal fun episodeNameUnits(name: String): Float =
    name.sumOf { if (it.code < 0x80) AsciiCharWidthUnits else 1.0 }.toFloat()

internal fun episodeGridColumns(
    maxWidthDp: Float,
    fontSizeDp: Float,
    maxNameUnits: Float,
    upperBound: Int,
): Int {
    if (upperBound <= 1) return 1
    val contentWidth = maxWidthDp - EpisodeGridSidePadding.value * 2
    val minCellWidth =
        fontSizeDp * maxNameUnits.coerceAtLeast(1f) + ChipHorizontalPaddingDp + ChipTextSlackDp
    var columns = 1
    while (columns < upperBound) {
        val next = columns + 1
        val needed = minCellWidth * next + EpisodeGridSpacing.value * (next - 1)
        if (needed > contentWidth) break
        columns = next
    }
    return columns
}
