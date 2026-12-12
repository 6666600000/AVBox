package com.github.avbox.osc.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.AVBoxOptionMenu
import com.github.avbox.osc.ui.components.ImagePalette
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.PosterSize
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.isRatingNote
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.components.ratingBadgeText
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.EpisodeMatcher
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal val DetailStyle2Bg = Color(0xFF2E2010)

private val DetailStyle2SheetBg = Color(0xFF252233)

private const val DetailStyle2PosterRatio = 0.70f

fun detailStyle2PosterHeight(screenHeightDp: Int): Dp =
    (screenHeightDp * DetailStyle2PosterRatio).dp.coerceIn(420.dp, 640.dp)

@Composable
internal fun DetailStyle2Header(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    description: String?,
    collected: Boolean,
    onFollow: () -> Unit,
    topInset: Dp,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val title = info.name ?: "TVBox"
    val detail = rememberTmdbDetail(state, host, title, info.en, info.year)
    val doubanRating = ratingBadgeText(info.note)?.takeIf { it.toFloatOrNull() != null }
    val ratingText = detail?.rating
        ?.takeIf { it > 0.0 }
        ?.let { String.format(Locale.US, "%.1f", it) }
    val episodeTotal = info.seriesMap?.values?.maxOfOrNull { it.size } ?: 0
    val kind = stringResource(
        if (episodeTotal > 1) Res.string.detail_kind_series else Res.string.detail_kind_movie,
    )
    val types = info.type.orEmpty()
        .split(Regex("[,，、/|;；]+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(" · ")
    val meta = listOfNotNull(
        kind,
        info.year.takeIf { it > 0 }?.toString(),
        types.takeIf { it.isNotEmpty() },
    ).joinToString(" · ")
    val descriptionText = detail?.overview?.takeIf { it.isNotBlank() }
        ?: description?.takeIf { it.isNotBlank() }
    var descriptionExpanded by rememberSaveable(title) { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(detailStyle2PosterHeight(screenHeightDp())),
        ) {
            DetailHeroPoster(
                state = state,
                host = host,
                title = title,
                altTitle = info.en,
                picture = info.pic,
                year = info.year,
                onImage = { image ->
                    scope.launch {
                        val seed = withContext(Dispatchers.Default) { ImagePalette.seedOf(image) }
                        host.onSeedColor(seed)
                    }
                },
                onBackdropPic = host::onPosterPicture,
                paused = state.fullScreen || state.playMode == DetailPlayMode.Inline,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.18f),
                            0.28f to Color.Transparent,
                            0.58f to DetailStyle2Bg.copy(alpha = 0.16f),
                            0.82f to DetailStyle2Bg.copy(alpha = 0.72f),
                            1f to DetailStyle2Bg,
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 18.dp, top = 8.dp + topInset)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable { host.onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_left),
                    contentDescription = stringResource(Res.string.common_back),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DetailHeroTitle(
                    state = state,
                    host = host,
                    title = title,
                    altTitle = info.en,
                    year = info.year,
                    widthFraction = 0.60f,
                    color = Color.White,
                )
                if (ratingText != null || doubanRating != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp),
                    ) {
                        if (ratingText != null) {
                            Style2TmdbRating(ratingText)
                        }
                        if (doubanRating != null) {
                            Style2DoubanRating(doubanRating)
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                ) {
                    DetailStyle2SourceCapsule(state = state, info = info, host = host)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                DetailStyle2PlayRow(
                    collected = collected,
                    onPlay = host::onPlay,
                    onMusic = host::onMusic,
                    onCast = host::onCast,
                    onFollow = onFollow,
                    onCollect = host::onCollectToggle,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                )
            }
        }
        if (!descriptionText.isNullOrEmpty()) {
            Text(
                text = descriptionText,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 13.5.sp,
                lineHeight = 22.sp,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.95f),
                maxLines = if (descriptionExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { descriptionExpanded = !descriptionExpanded }
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
            )
        }
    }
}

@Composable
private fun Style2TmdbRating(value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF01B4E4), Color(0xFF90CEA1)),
                    ),
                )
                .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Text(
                text = "TMDB",
                color = Color(0xFF0D253F),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 11.sp,
            )
        }
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun Style2DoubanRating(value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF00B51D))
                .padding(horizontal = 6.dp, vertical = 3.dp),
        ) {
            Text(
                text = "豆", // i18n: keep(豆瓣评分徽标)
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 11.sp,
            )
        }
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun DetailStyle2PlayRow(
    collected: Boolean,
    onPlay: () -> Unit,
    onMusic: () -> Unit,
    onCast: () -> Unit,
    onFollow: () -> Unit,
    onCollect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showMusicCast = LocalDetailMusicCast.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(0.95f)
                .height(46.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(Color(0xFFE7E1F6), Color(0xFFD5EAF9))))
                .clickable(onClick = onPlay),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.player_ic_play),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.Black),
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = stringResource(Res.string.detail_play_now),
                style = MaterialTheme.typography.titleMedium,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF14181F),
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showMusicCast) {
                Style2IconAction(
                    iconRes = Res.drawable.ic_detail_music_player,
                    contentDescription = stringResource(Res.string.detail_music_player),
                    onClick = onMusic,
                    modifier = Modifier.weight(1f),
                )
                Style2IconAction(
                    iconRes = Res.drawable.ic_detail_cast,
                    contentDescription = stringResource(Res.string.common_cast),
                    onClick = onCast,
                    modifier = Modifier.weight(1f),
                )
            }
            Style2IconAction(
                iconRes = Res.drawable.ic_tab_following,
                contentDescription = stringResource(Res.string.tab_following),
                onClick = onFollow,
                modifier = Modifier.weight(1f),
            )
            Style2IconAction(
                iconRes = if (collected) {
                    Res.drawable.ic_tab_collect_filled
                } else {
                    Res.drawable.ic_tab_collect
                },
                contentDescription = stringResource(
                    if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                ),
                onClick = onCollect,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Style2IconAction(
    iconRes: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun DetailStyle2SourceCapsule(state: DetailUiState, info: VodInfo, host: DetailHost) {
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    val entries = remember(state.sourceChips, state.currentSourceName) {
        buildList {
            if (state.currentSourceName != null &&
                state.sourceChips.none { it.name == state.currentSourceName }
            ) {
                add(DetailSourceChip("", state.currentSourceName))
            }
            addAll(state.sourceChips)
        }
    }
    val label = state.currentSourceName
        ?: if (state.sourcesSearching) {
            stringResource(Res.string.detail_finding_source)
        } else {
            stringResource(Res.string.detail_switch_source)
        }
    Row(
        modifier = Modifier
            .height(26.dp)
            .widthIn(max = 220.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(enabled = entries.isNotEmpty()) { sheetOpen = true }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 13.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
            painter = painterResource(Res.drawable.ic_arrow_down),
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(15.dp),
        )
    }
    if (sheetOpen) {
        DetailStyle2SourceSheet(
            entries = entries,
            currentSourceName = state.currentSourceName,
            info = info,
            onSelect = { key ->
                sheetOpen = false
                if (key.isNotEmpty()) host.onSourceSwitch(key)
            },
            onDismiss = { sheetOpen = false },
        )
    }
}

@Composable
private fun DetailStyle2SourceSheet(
    entries: List<DetailSourceChip>,
    currentSourceName: String?,
    info: VodInfo,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var filterName by rememberSaveable { mutableStateOf<String?>(null) }
    val shown = if (filterName == null) entries else entries.filter { it.name == filterName }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DetailStyle2SheetBg,
        isScrollable = false,
        slideFromEnd = false,
        modifier = Modifier.fillMaxHeight(0.82f),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 10.dp),
        ) {
            Text(
                text = stringResource(Res.string.detail_available_sources),
                style = MaterialTheme.typography.headlineSmall,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable { dismissAnimated() }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
            ) {
                Text(
                    text = stringResource(Res.string.common_done),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 16.sp,
                    color = Color.White,
                )
            }
        }
        val filterState = rememberLazyListState()
        LazyRow(
            state = filterState,
            modifier = Modifier
                .mouseDragScroll(filterState)
                .padding(top = 18.dp),
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "all") {
                Style2FilterChip(
                    text = stringResource(Res.string.common_all) + " · " + entries.size,
                    selected = filterName == null,
                    onClick = { filterName = null },
                )
            }
            itemsIndexed(entries, key = { _, entry -> entry.key + entry.name }) { _, entry ->
                Style2FilterChip(
                    text = entry.name + " · 1",
                    selected = filterName == entry.name,
                    onClick = { filterName = entry.name },
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 18.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            gridItemsIndexed(shown, key = { _, entry -> entry.key + entry.name }) { _, entry ->
                val current = entry.name == currentSourceName
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable {
                                onSelect(if (current) "" else entry.key)
                                dismissAnimated()
                            },
                    ) {
                        VodPoster(
                            name = info.name,
                            pic = info.pic,
                            year = info.year,
                            altName = info.en,
                            size = PosterSize.LARGE,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .clip(RoundedCornerShape(bottomEnd = 12.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                        val note = info.note?.trim().orEmpty()
                        if (current && note.isNotEmpty() && !isRatingNote(note)) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.60f)),
                                        ),
                                    )
                                    .padding(start = 9.dp, end = 9.dp, top = 16.dp, bottom = 6.dp),
                            )
                        }
                    }
                    Text(
                        text = info.name.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                    if (current) {
                        Text(
                            text = stringResource(Res.string.detail_current_resource),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.60f),
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Style2FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .height(40.dp)
            .background(if (selected) Color.White else Color.White.copy(alpha = 0.13f))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.Black else Color.White,
            maxLines = 1,
        )
    }
}

@Composable
internal fun DetailStyle2Episodes(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    episodes: List<VodInfo.VodSeries>,
    playIndex: Int,
    currentFlag: String?,
) {
    val flags = info.seriesFlags.orEmpty().mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val seasonHint = remember(info.name, currentFlag) { host.seasonHintFor(info.name, currentFlag) }
    val episodeNumbers = remember(episodes, info.reverseSort) {
        episodes.map { EpisodeMatcher.extractEpisodeNumber(it.name) }
    }
    val episodeMeta = rememberEpisodeMeta(
        state, host, info.name, info.en, info.year,
        episodes.size, seasonHint, episodeNumbers, info.reverseSort,
    )
    val rangeSize = when {
        episodes.size > 400 -> 120
        episodes.size > 100 -> 60
        episodes.size > 20 -> 20
        else -> 10
    }
    val ranges = remember(episodes.size, rangeSize) {
        if (episodes.size <= rangeSize) {
            emptyList()
        } else {
            (0 until episodes.size step rangeSize).map { start ->
                start to minOf(start + rangeSize, episodes.size)
            }
        }
    }
    var rangeIndex by rememberSaveable(currentFlag, episodes.size) {
        mutableStateOf(
            if (ranges.isEmpty()) {
                -1
            } else {
                ranges.indexOfFirst { playIndex in it.first until it.second }.coerceAtLeast(0)
            },
        )
    }
    var rangeMenuOpen by remember { mutableStateOf(false) }
    val shownRange = ranges.getOrNull(rangeIndex)
    val shownIndices = if (shownRange == null) {
        episodes.indices.toList()
    } else {
        (shownRange.first until shownRange.second).toList()
    }
    LaunchedEffect(currentFlag, info.reverseSort) {
        val target = shownIndices.indexOf(playIndex)
        if (target > 0) listState.scrollToItem(target)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
    ) {
        if (flags.isNotEmpty()) {
            val flagState = rememberLazyListState()
            LazyRow(
                state = flagState,
                modifier = Modifier.mouseDragScroll(flagState),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                itemsIndexed(flags, key = { _, flag -> flag }) { _, flag ->
                    val selected = flag == currentFlag
                    Column(
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .clickable { host.onFlagClick(flag) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = flag,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .height(3.dp)
                                .fillMaxWidth()
                                .clip(CircleShape)
                                .background(if (selected) Color(0xFFE8C98A) else Color.Transparent),
                        )
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 22.dp),
        ) {
            Text(
                text = stringResource(Res.string.detail_episodes_count, episodes.size),
                style = MaterialTheme.typography.titleLarge,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Style2HeaderIcon(
                iconRes = if (info.reverseSort) {
                    Res.drawable.ic_episode_order_asc
                } else {
                    Res.drawable.ic_episode_reverse
                },
                contentDescription = stringResource(
                    if (info.reverseSort) Res.string.detail_order_asc else Res.string.detail_order_desc,
                ),
                onClick = { host.onToggleReverse() },
            )
            Style2HeaderIcon(
                iconRes = Res.drawable.ic_detail_episodes,
                contentDescription = stringResource(Res.string.detail_episodes),
                onClick = {
                    val targetRange = ranges.indexOfFirst {
                        playIndex in it.first until it.second
                    }
                    if (targetRange >= 0) rangeIndex = targetRange
                    scope.launch {
                        val target = if (targetRange >= 0) {
                            playIndex - ranges[targetRange].first
                        } else {
                            playIndex
                        }
                        if (target >= 0) listState.animateScrollToItem(target)
                    }
                },
            )
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable(enabled = ranges.isNotEmpty()) { rangeMenuOpen = true }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = shownRange?.let { "${it.first + 1}-${it.second}" }
                            ?: "1-${episodes.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.sp,
                        color = Color.White,
                    )
                    if (ranges.isNotEmpty()) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_down),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                AVBoxOptionMenu(
                    expanded = rangeMenuOpen,
                    options = ranges.map { "${it.first + 1}-${it.second}" },
                    selectedIndex = rangeIndex,
                    onSelect = { index ->
                        rangeIndex = index
                        rangeMenuOpen = false
                    },
                    onDismissRequest = { rangeMenuOpen = false },
                )
            }
            Style2HeaderIcon(
                iconRes = Res.drawable.ic_episode_grid_all,
                contentDescription = stringResource(Res.string.common_all),
                onClick = { host.onEpisodeSheetOpen() },
            )
        }
        LazyRow(
            state = listState,
            modifier = Modifier
                .mouseDragScroll(listState)
                .padding(top = 16.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(shownIndices, key = { _, index -> index }) { _, index ->
                val ep = episodes[index]
                val meta = episodeMeta?.getOrNull(index)
                val number = episodeNumbers.getOrNull(index)?.takeIf { it > 0 }
                    ?: if (info.reverseSort) episodes.size - index else index + 1
                val epTitle = meta?.name?.takeIf { it.isNotBlank() }
                    ?: ep.name?.takeIf { it.isNotBlank() }
                    ?: number.toString()
                val selected = index == playIndex
                Column(
                    modifier = Modifier
                        .width(186.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .then(
                            if (selected) {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                            } else {
                                Modifier
                            },
                        )
                        .clickable { host.onEpisodeClick(index) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 1f),
                    ) {
                        val stillPath = meta?.stillPath.orEmpty()
                        if (stillPath.isNotEmpty()) {
                            AsyncImage(
                                model = TmdbImages.stillUrl(stillPath),
                                contentDescription = epTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else if (!info.pic.isNullOrBlank()) {
                            VodPoster(
                                name = epTitle,
                                pic = info.pic,
                                resolveTmdb = false,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.45f to Color.Transparent,
                                        1f to Color.Black.copy(alpha = 0.72f),
                                    ),
                                ),
                        )
                        Text(
                            text = number.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color.Black.copy(alpha = 0.50f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                        Text(
                            text = epTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%02d", number),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Style2HeaderIcon(
    iconRes: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun DetailStyle2Cast(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.cast.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 30.dp),
    ) {
        Text(
            text = stringResource(Res.string.detail_cast_count, detail.cast.size),
            style = MaterialTheme.typography.titleLarge,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        val castState = rememberLazyListState()
        LazyRow(
            state = castState,
            modifier = Modifier
                .mouseDragScroll(castState)
                .padding(top = 18.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            itemsIndexed(
                detail.cast,
                key = { index, member -> member.id.toString() + index },
            ) { _, member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(108.dp),
                ) {
                    AsyncImage(
                        model = TmdbImages.profileUrl(member.profilePath),
                        contentDescription = member.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f)),
                    )
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 16.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                    )
                    if (member.character.isNotBlank()) {
                        Text(
                            text = stringResource(Res.string.detail_character, member.character),
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.60f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 5.dp),
                        )
                    }
                }
            }
        }
    }
}
