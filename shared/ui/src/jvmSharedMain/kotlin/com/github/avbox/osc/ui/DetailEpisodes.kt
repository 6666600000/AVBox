package com.github.avbox.osc.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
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
import com.github.avbox.osc.ui.theme.ConstantDarkTheme
import com.github.avbox.osc.ui.theme.rememberConstantDarkColors
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.miuixChipHeightDp
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.util.EpisodeMatcher
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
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
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.squircle.squircleBorder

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
    // 沉浸详情：深色底恒白字，分段胶囊 + 工具胶囊 + 剧照横滑，
    // 无「选集」标题行；false 时与原有渲染完全一致。
    immersive: Boolean = false,
) {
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
    if (immersive) {
        ImmersiveEpisodeSection(
            host = host,
            info = info,
            episodes = episodes,
            totalEpisodeCount = maxOf(
                episodes.size,
                info.seriesMap?.values?.maxOfOrNull { it.size } ?: 0,
                state.tmdbDetail?.episodeCount ?: 0,
            ),
            playIndex = playIndex,
            episodeNumbers = episodeNumbers,
            episodeMeta = episodeMeta,
            listState = listState,
        )
        return
    }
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
        val thumbnails = !episodeMeta.isNullOrEmpty()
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

// 沉浸选集：头部左集数分段胶囊（单集不显示）+ 右工具胶囊占满
// 剩余宽，剧照横滑 + 滚动指示。深色半透明材质、文字恒白，
// 不随浅色主题变色。TMDB/原始模式为本节内状态，默认 TMDB。
@Composable
private fun ImmersiveEpisodeSection(
    host: DetailHost,
    info: VodInfo,
    episodes: List<VodInfo.VodSeries>,
    totalEpisodeCount: Int,
    playIndex: Int,
    episodeNumbers: List<Int>,
    episodeMeta: List<TmdbEpisode>?,
    listState: LazyListState,
) {
    val primary = MiuixTheme.colorScheme.primary
    // 集数范围/工具胶囊接柔光玻璃+Regular 阴影（采样页级海报
    // backdrop；无模糊回退深灰、白字可读，同 hero 胶囊）。
    val capsuleFallback = Color(0xFF26262A)
    var tmdbMode by remember { mutableStateOf(true) }
    val tmdbModeText = stringResource(Res.string.detail_episode_tmdb_mode)
    val originalModeText = stringResource(Res.string.detail_episode_original_mode)
    val scope = rememberCoroutineScope()
    val firstVisible by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex }
    }
    // 步长按总集数算（26 集 -> 1/10/20），不按当前线路集数
    // （花絮 7 集曾误走步长 5 -> 1/5）。
    val step = if (totalEpisodeCount > 15) 10 else 5
    val segmentLabels = remember(totalEpisodeCount, step) {
        buildList {
            add(1)
            var label = step
            while (label <= totalEpisodeCount) {
                add(label)
                label += step
            }
        }
    }
    val selectedSegment = segmentLabels.lastOrNull { it <= firstVisible + 1 }
        ?: segmentLabels.firstOrNull()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // 操作区行距统一 12dp：hero 列底距 6 + 本节顶距 6
            // = 播放行到范围/工具行 12（阴影上扩预留含在这 12
            // 内，LazyColumn 无 clip，影落在深色画布完整渐隐）。
            .padding(top = 6.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (totalEpisodeCount > 1) {
                Row(
                    modifier = Modifier
                        .height(42.dp)
                        .glassTopBarSurface(CircleShape, capsuleFallback, forceDark = true)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    segmentLabels.forEach { label ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    scope.launch {
                                        listState.animateScrollToItem(
                                            (label - 1).coerceAtMost(episodes.lastIndex),
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            // 槽距 34dp、选中圆 30dp（数字 13→12sp
                            // 后圆同比例 32→30，槽距/胶囊高不变保触控）。
                            if (label == selectedSegment) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(primary),
                                )
                            }
                            Text(
                                text = label.toString(),
                                style = MiuixTheme.textStyles.body1,
                                fontSize = 12.sp,
                                fontWeight = if (label == selectedSegment) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .glassTopBarSurface(CircleShape, capsuleFallback, forceDark = true),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 四工具等宽均分（各 weight 1f，中心落在胶囊宽
                // 1/8、3/8、5/8、7/8），无间隔线；图标统一 20dp
                // （原 drawable 21dp / Symbol 20dp 两档，取 20 与
                // 右上动作胶囊图标同档）。
                // 星光：rc06 Symbol 无 Sparkles，用 Lucide 形态矢量（蓝=TMDB 模式）。
                ImmersiveToolDrawableIcon(
                    modifier = Modifier.weight(1f),
                    drawable = Res.drawable.ic_detail_sparkles,
                    tint = if (tmdbMode) primary else Color.White,
                    onClick = {
                        tmdbMode = !tmdbMode
                        PlatformToast.show(if (tmdbMode) tmdbModeText else originalModeText)
                    },
                )
                // 准星定位当前集：rc06 Symbol 无 Crosshair，用 Lucide 形态矢量。
                ImmersiveToolDrawableIcon(
                    modifier = Modifier.weight(1f),
                    drawable = Res.drawable.ic_detail_crosshair,
                    tint = Color.White,
                    onClick = {
                        if (playIndex in episodes.indices) {
                            scope.launch { listState.animateScrollToItem(playIndex) }
                        }
                    },
                )
                ImmersiveToolIcon(
                    modifier = Modifier.weight(1f),
                    icon = if (info.reverseSort) {
                        MiuixIcons.Symbol.Sort1
                    } else {
                        MiuixIcons.Symbol.Sort2
                    },
                    tint = Color.White,
                    onClick = { host.onToggleReverse() },
                )
                // 播放列表（叠层矩形+三角）：既有 ic_detail_episodes 字形与参考图一致。
                ImmersiveToolDrawableIcon(
                    modifier = Modifier.weight(1f),
                    drawable = Res.drawable.ic_detail_episodes,
                    tint = Color.White,
                    onClick = { host.onEpisodeSheetOpen() },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyRow(
            state = listState,
            modifier = Modifier.mouseDragScroll(listState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(episodes) { index, ep ->
                val originalName = ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString()
                val meta = episodeMeta?.getOrNull(index)
                val title = if (tmdbMode) {
                    meta?.name?.takeIf { it.isNotBlank() } ?: originalName
                } else {
                    originalName
                }
                val stillPath = if (tmdbMode) meta?.stillPath.orEmpty() else ""
                val coverUrl = if (stillPath.isEmpty()) info.pic else null
                if (stillPath.isNotEmpty() || !coverUrl.isNullOrBlank()) {
                    ImmersiveEpisodeCard(
                        title = title,
                        episodeNumber = episodeNumbers.getOrNull(index)?.takeIf { it > 0 }
                            ?: (index + 1),
                        showBadge = totalEpisodeCount > 1,
                        stillPath = stillPath,
                        coverUrl = coverUrl,
                        selected = index == playIndex,
                        onClick = { host.onEpisodeClick(index) },
                    )
                } else {
                    ImmersiveEpisodeNameCard(
                        name = title,
                        selected = index == playIndex,
                        onClick = { host.onEpisodeClick(index) },
                    )
                }
            }
        }
        if (episodes.size > 1) {
            val fraction = (firstVisible.toFloat() / (episodes.size - 1)).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, top = 12.dp)
                    .width(72.dp)
                    .height(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = 28.dp * fraction)
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(primary),
                )
            }
        }
    }
}

@Composable
private fun ImmersiveToolIcon(
    modifier: Modifier = Modifier,
    icon: VariableSymbol,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ImmersiveToolDrawableIcon(
    modifier: Modifier = Modifier,
    drawable: org.jetbrains.compose.resources.DrawableResource,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(drawable),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ImmersiveEpisodeCard(
    title: String,
    episodeNumber: Int,
    showBadge: Boolean,
    stillPath: String,
    coverUrl: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val primary = MiuixTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .width(160.dp)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.08f)),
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
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .defaultMinSize(minWidth = 19.dp, minHeight = 19.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            if (selected) primary else Color.Black.copy(alpha = 0.72f),
                        )
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = episodeNumber.toString(),
                        style = MiuixTheme.textStyles.footnote1,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.player_ic_play),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .offset(x = 1.dp)
                            .size(12.dp),
                    )
                }
                // 选中蓝边框必须画在剧照之上（此前 border 在图片下层被完全盖住）。
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .border(2.dp, primary, RoundedCornerShape(8.dp)),
                )
            }
        }
        Text(
            text = title,
            style = MiuixTheme.textStyles.body2,
            fontSize = 14.sp,
            color = Color.White,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 7.dp),
        )
    }
}

@Composable
private fun ImmersiveEpisodeNameCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .border(
                width = if (selected) 2.dp else 0.75.dp,
                color = if (selected) {
                    MiuixTheme.colorScheme.primary
                } else {
                    Color.White.copy(alpha = 0.15f)
                },
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name,
            style = MiuixTheme.textStyles.body2,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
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
                .squircleClip(CardDefaults.CornerRadius)
                .background(
                    if (card) MiuixTheme.colorScheme.surfaceContainerHigh else detailCardColor(),
                )
                // 选集三形态统一选中语言：选中 1dp primary 描边 +
                // primary 标题（同名卡/sheet chip）；未选中
                // dividerLine 边界，纯黑模式占位底与画布可分。
                .squircleBorder(
                    width = if (selected) 1.dp else 0.75.dp,
                    color = if (selected) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.dividerLine
                    },
                    cornerRadius = CardDefaults.CornerRadius,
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
                    .squircleClip(8.dp)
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
    // 选中语言（同剧照卡/sheet chip；筛选 chip 已改官方
    // Button Primary，不再同此）：选中白卡
    // + primary 字 + 1dp primary 描边，不再 primaryContainer
    // 蓝填充；未选中卡内嵌灰（白卡内）/白卡（卡外），纯黑下
    // 选中黑卡靠 primary 描边、未选中靠 dividerLine 描边分界。
    val colors = MiuixTheme.colorScheme
    Card(
        modifier = modifier
            .defaultMinSize(minHeight = DetailItemHeight)
            .widthIn(min = DetailItemMinWidth, max = maxWidth)
            .squircleBorder(
                width = if (selected) 1.dp else 0.75.dp,
                color = if (selected) colors.primary else colors.dividerLine,
                cornerRadius = CardDefaults.CornerRadius,
            ),
        cornerRadius = CardDefaults.CornerRadius,
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
    // 官方 Button 全默认档（圆角/最小尺寸/insideMargin/字阶），
    // 只保留透明底色语义，不再全覆写几何。
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            color = Color.Transparent,
            contentColor = MiuixTheme.colorScheme.onSurfaceContainer,
        ),
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = null,
            tint = MiuixTheme.colorScheme.onSurfaceContainer,
        )
        Text(
            text = text,
            style = MiuixTheme.textStyles.button,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EpisodeSheet(state: DetailUiState, host: DetailHost, showQuality: Boolean) {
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
    // pagerState 上提到 header/content 共同作用域：画质/
    // 分组行走官方 headerBottomContent 槽（经宿主
    // headerContent 转发，固定标题区之下），网格留在正文。
    // 以 remember(keys) 重建 PagerState 保留原 key 重置
    // 语义（切线路/集数变化整表重置），但不把 key 包到
    // 宿主外——宿主请求 id 保持稳定，不重播入场动画。
    val initialIndex = playIndex.takeIf { it in episodes.indices } ?: 0
    val pagerState = remember(currentFlag, playIndex, episodes.size, info.reverseSort) {
        PagerState(
            currentPage = initialIndex / groupCount,
            pageCount = { groups.size.coerceAtLeast(1) },
        )
    }
    val pagerScope = rememberCoroutineScope()
    val pageAnimationSpec = motionSpatialSpec<Float>()
    // S3/S4：全屏选集恒深色（容器+标题+内容同主题，不再
    // 浅色白抽屉压视频），横屏靠屏幕右侧、竖屏底抽屉；
    // 非全屏跟随详情（官方画布/玻璃采样海报）不变。
    // 高度内容自适应（上限 0.9 屏高 + 网格按行数封顶），
    // 集少时收拢、不再固定 0.6 屏高留空。
    val fullscreenSheet = state.fullScreen
    val darkContainerColor = rememberConstantDarkColors().surfaceContainer
    AVBoxBottomSheet(
        onDismissRequest = { host.onEpisodeSheetDismiss() },
        containerColor = if (fullscreenSheet) darkContainerColor else null,
        solidContainer = fullscreenSheet,
        themeWrapper = if (fullscreenSheet) {
            { content -> ConstantDarkTheme(content) }
        } else {
            null
        },
        rightInLandscape = fullscreenSheet,
        title = if (info.name.isNullOrEmpty()) {
                stringResource(Res.string.detail_episodes)
            } else {
                stringResource(Res.string.detail_episodes_of, info.name.orEmpty())
            },
        isScrollable = false,
        modifier = Modifier.heightIn(max = (screenHeightDp() * 0.9f).dp),
        headerContent = if ((showQuality && qualityOptions.size > 1) || groups.isNotEmpty()) {
            {
                key(currentFlag, playIndex, episodes.size, info.reverseSort) {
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
                }
                }
            }
        } else {
            null
        },
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val maxNameUnits = episodes.mapIndexed { index, ep ->
            episodeNameUnits(ep.name?.takeIf { it.isNotBlank() } ?: (index + 1).toString())
        }.maxOrNull() ?: 1f
        val columnUpperBound = 4
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                // fill=false：网格按行数收拢，长网格吃满上限滚动。
                .weight(1f, fill = false),
        ) {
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
            // 底距只留内容档 16dp：宿主 GlassBottomSheet
            // defaultWindowInsetsPadding 已加导航栏 inset，
            // 此处再加即双叠（M3 去重）。
            val gridBottomPadding = EpisodeGridSidePadding
            // 网格内容高封顶：一页行数 × chip 实际高 + 行距
            // + 底距；集少时抽屉随之收拢，集多时仍由 0.9
            // 上限截断后网格内滚动。chip 实际高走
            // miuixChipHeightDp 统一口径（官方 InsideMargin
            // 纵距 + button 字阶行高上界，约 50.7dp），不再
            // 按标称最小高 40dp 少估 6–10dp/行裁末行；列数
            // 估算的 body2 字号口径存量不变，不在此批调整。
            val pageRows = ((minOf(episodes.size, groupCount) + columnCount - 1) / columnCount)
                .coerceAtLeast(1)
            val buttonFontSizeDp = with(LocalDensity.current) {
                MiuixTheme.textStyles.button.fontSize.toDp().value
            }
            val chipHeight = miuixChipHeightDp(buttonFontSizeDp).dp
            val gridContentHeight = chipHeight * pageRows +
                EpisodeGridSpacing * (pageRows - 1) + gridBottomPadding
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = groups.size,
                userScrollEnabled = groups.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = gridContentHeight),
            ) { page ->
                val pageStart = page * groupCount
                val pageEpisodes = episodes.subList(pageStart, minOf(pageStart + groupCount, episodes.size))
                // 同 pagerState：keys 变化重建网格状态，
                // 保留原 key 整表重置语义。
                val gridState = remember(
                    currentFlag, playIndex, episodes.size, info.reverseSort, page,
                ) {
                    LazyGridState(
                        firstVisibleItemIndex = (initialIndex - pageStart)
                            .takeIf { it in pageEpisodes.indices } ?: 0,
                    )
                }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = EpisodeGridSidePadding,
                        end = EpisodeGridSidePadding,
                        bottom = gridBottomPadding,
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
                        )
                    }
                }
            }
        }
    }
}
internal val EpisodeGridSidePadding = 16.dp

internal val EpisodeGridSpacing = 8.dp

// chip 横内距单侧（官方 ButtonDefaults.InsideMargin
// 横距 16dp），总横距 = 单侧 ×2；旧口径靠 16+16 slack
// 凑齐总宽，口径脆弱，此处写明单侧语义，数值不变。
internal const val ChipHorizontalPaddingPerSideDp = 16f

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
        fontSizeDp * maxNameUnits.coerceAtLeast(1f) + ChipHorizontalPaddingPerSideDp * 2
    var columns = 1
    while (columns < upperBound) {
        val next = columns + 1
        val needed = minCellWidth * next + EpisodeGridSpacing.value * (next - 1)
        if (needed > contentWidth) break
        columns = next
    }
    return columns
}
