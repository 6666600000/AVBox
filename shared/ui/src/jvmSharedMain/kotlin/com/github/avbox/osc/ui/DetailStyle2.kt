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
import androidx.compose.ui.text.TextStyle
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Text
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
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.components.ratingBadgeText
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import com.github.avbox.osc.ui.theme.isSystemDarkTheme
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

/**
 * 样式二自有字阶：数值逐项复刻旧 AVBoxTypography（M3 Typography
 * 已删）——titleLarge 18/26 Medium、headlineSmall 24/32 Medium、
 * titleMedium 16/24 Medium、bodyLarge 16/24、bodyMedium 14/20、
 * bodySmall 12/16、labelMedium 13/18 Medium；titleSmall/labelLarge
 * 旧走 M3 默认 14/20 Medium、字距 0.1sp。视觉不许变，故不换
 * Miuix textStyles，只换 Text/Icon 组件本体。
 */
private val Style2TitleLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
private val Style2HeadlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Medium)
private val Style2TitleMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium)
private val Style2TitleSmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp)
private val Style2BodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
private val Style2BodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
private val Style2BodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp)
private val Style2LabelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp)
private val Style2LabelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)


private data class Style2SheetColors(
    val bg: Color,
    val title: Color,
    val subtitle: Color,
    val doneBg: Color,
    val doneText: Color,
    val chipSelectedBg: Color,
    val chipSelectedText: Color,
    val chipBg: Color,
    val chipText: Color,
    val card: Color,
    val cardBorder: Color,
    val numberBox: Color,
    val numberText: Color,
    val field: Color,
    val fieldText: Color,
    val fieldHint: Color,
    val icon: Color,
)

@Composable
private fun rememberStyle2SheetColors(): Style2SheetColors {
    val dark = LocalThemeConfig.current.isDark(isSystemDarkTheme())
    return if (dark) {
        Style2SheetColors(
            bg = Color(0xFF272A38),
            title = Color.White,
            subtitle = Color.White.copy(alpha = 0.60f),
            doneBg = Color.White.copy(alpha = 0.14f),
            doneText = Color.White,
            chipSelectedBg = Color.White,
            chipSelectedText = Color(0xFF1A1E28),
            chipBg = Color.White.copy(alpha = 0.13f),
            chipText = Color.White,
            card = Color.White.copy(alpha = 0.08f),
            cardBorder = Color.White.copy(alpha = 0.12f),
            numberBox = Color.White.copy(alpha = 0.12f),
            numberText = Color.White,
            field = Color.White.copy(alpha = 0.10f),
            fieldText = Color.White,
            fieldHint = Color.White.copy(alpha = 0.55f),
            icon = Color.White,
        )
    } else {
        Style2SheetColors(
            bg = Color(0xFFF4F6FA),
            title = Color(0xFF1A1E28),
            subtitle = Color(0xFF7A8494),
            doneBg = Color(0xFFE3E8F0),
            doneText = Color(0xFF3D4E6B),
            chipSelectedBg = Color(0xFF3D4E6B),
            chipSelectedText = Color.White,
            chipBg = Color(0xFFE3E8F0),
            chipText = Color(0xFF3D4E6B),
            card = Color(0xFFECEFF4),
            cardBorder = Color.Transparent,
            numberBox = Color(0xFFDDE3EC),
            numberText = Color(0xFF3D4E6B),
            field = Color(0xFFE3E8F0),
            fieldText = Color(0xFF1A1E28),
            fieldHint = Color(0xFF7A8494),
            icon = Color(0xFF1A1E28),
        )
    }
}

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
    onTmdbMatch: () -> Unit,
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
                    .size(44.dp)
                    // 样式二返回钮接玻璃面+Regular 阴影（样式二无
                    // backdrop 注入，走深棕回退+玻璃描边，白字可读）。
                    .glassTopBarSurface(CircleShape, Color(0xFF3A2C1A), forceDark = true)
                    .clickable { host.onBack() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_arrow_left),
                    contentDescription = stringResource(Res.string.common_back),
                    tint = Color.White,
                    // 返回字形 20dp 与样式一/右胶囊图标同口径。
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
                        style = Style2TitleMedium,
                        fontSize = 13.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                DetailStyle2PlayRow(
                    collected = collected,
                    onPlay = host::onPlay,
                    onTmdbMatch = onTmdbMatch,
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
                style = Style2BodyLarge,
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
    onTmdbMatch: () -> Unit,
    onCast: () -> Unit,
    onFollow: () -> Unit,
    onCollect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(0.95f)
                .height(46.dp)
                // 样式二播放胶囊接玻璃面+Regular 阴影（浅色回退
                // 保持原渐变浅端、黑字不变）。
                .glassTopBarSurface(CircleShape, Color(0xFFE7E1F6), forceDark = true)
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
                style = Style2TitleMedium,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF14181F),
            )
        }
        DetailStyle2IconGroup(
            collected = collected,
            onTmdbMatch = onTmdbMatch,
            onCast = onCast,
            onFollow = onFollow,
            onCollect = onCollect,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun DetailStyle2IconGroup(
    collected: Boolean,
    onTmdbMatch: () -> Unit,
    onCast: () -> Unit,
    onFollow: () -> Unit,
    onCollect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
            modifier = modifier
                .height(46.dp)
                // 样式二图标组胶囊接玻璃面+Regular 阴影（深棕回退）。
                .glassTopBarSurface(CircleShape, Color(0xFF3A2C1A), forceDark = true),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Style2IconAction(
                iconRes = Res.drawable.ic_detail_tmdb_match,
                contentDescription = stringResource(Res.string.detail_tmdb_manual_match),
                onClick = onTmdbMatch,
                modifier = Modifier.weight(1f),
            )
            Style2IconAction(
                iconRes = Res.drawable.ic_detail_cast,
                contentDescription = stringResource(Res.string.common_cast),
                onClick = onCast,
                modifier = Modifier.weight(1f),
            )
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
internal fun DetailStyle2TmdbMatchSheet(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    onDismiss: () -> Unit,
) {
    val colors = rememberStyle2SheetColors()
    val manual = state.tmdbManual
    var query by rememberSaveable(info.name) { mutableStateOf(info.name.orEmpty()) }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.bg,
        isScrollable = false,
        // 占屏自适应（弹窗批3）：宿主上限 0.82，短内容收拢。
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 10.dp),
        ) {
            Text(
                text = stringResource(Res.string.detail_tmdb_manual_match),
                style = Style2HeadlineSmall,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.title,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.doneBg)
                    .clickable { dismissAnimated() }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
            ) {
                Text(
                    text = stringResource(Res.string.common_done),
                    style = Style2TitleMedium,
                    fontSize = 16.sp,
                    color = colors.doneText,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.field)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.detail_tmdb_manual_hint),
                        fontSize = 15.sp,
                        color = colors.fieldHint,
                    )
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 15.sp,
                        color = colors.fieldText,
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = { host.onTmdbManualSearch(query) },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.chipSelectedBg)
                    .clickable { host.onTmdbManualSearch(query) }
                    .padding(horizontal = 20.dp, vertical = 11.dp),
            ) {
                Text(
                    text = stringResource(Res.string.common_search),
                    style = Style2TitleMedium,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.chipSelectedText,
                )
            }
        }
        if (manual.manual) {
            Text(
                text = stringResource(Res.string.detail_tmdb_manual_clear),
                style = Style2TitleMedium,
                fontSize = 15.sp,
                color = colors.doneText,
                modifier = Modifier
                    .padding(start = 20.dp, top = 14.dp)
                    .clickable {
                        host.onTmdbManualClear()
                        dismissAnimated()
                    },
            )
        }
        val statusText = when {
            !manual.enabled -> stringResource(Res.string.detail_tmdb_manual_disabled)
            manual.searching -> stringResource(Res.string.detail_tmdb_manual_searching)
            manual.failed -> stringResource(Res.string.detail_tmdb_manual_failed)
            manual.searched && manual.results.isEmpty() ->
                stringResource(Res.string.detail_tmdb_manual_empty)
            else -> null
        }
        if (statusText != null) {
            Text(
                text = statusText,
                style = Style2BodyMedium,
                fontSize = 14.sp,
                color = colors.subtitle,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
            )
        }
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(top = 16.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(
                manual.results,
                key = { index, hit -> hit.mediaType + "|" + hit.id + "|" + index },
            ) { _, hit ->
                val current = hit.id == manual.currentId &&
                    hit.mediaType == manual.currentMediaType
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.card)
                        .border(
                            if (current) 1.5.dp else 1.dp,
                            if (current) Color(0xFFE3C078) else colors.cardBorder,
                            RoundedCornerShape(18.dp),
                        )
                        .clickable {
                            host.onTmdbManualApply(hit)
                            dismissAnimated()
                        }
                        .padding(12.dp),
                ) {
                    if (hit.posterPath.isNotEmpty()) {
                        AsyncImage(
                            model = TmdbImages.imageUrl(hit.posterPath, false),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(54.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp)),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .aspectRatio(2f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.numberBox),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 14.dp),
                    ) {
                        Text(
                            text = hit.title,
                            style = Style2TitleMedium,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.title,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val kind = stringResource(
                            if (hit.mediaType == "tv") {
                                Res.string.detail_kind_series
                            } else {
                                Res.string.detail_kind_movie
                            },
                        )
                        val meta = listOfNotNull(
                            kind,
                            hit.year.takeIf { it > 0 }?.toString(),
                            hit.rating.takeIf { it > 0.0 }
                                ?.let { String.format(Locale.US, "%.1f", it) },
                            if (current) {
                                stringResource(Res.string.detail_tmdb_manual_current)
                            } else {
                                null
                            },
                        ).joinToString(" · ")
                        Text(
                            text = meta,
                            fontSize = 13.sp,
                            color = colors.subtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailStyle2SourceCapsule(state: DetailUiState, info: VodInfo, host: DetailHost) {
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    val entries = remember(state.sourceChips, state.currentSourceName, info) {
        buildList {
            if (state.currentSourceName != null && state.sourceChips.none { it.current }) {
                add(
                    DetailSourceChip(
                        key = "",
                        name = state.currentSourceName,
                        title = info.name,
                        pic = info.pic,
                        note = info.note,
                        year = info.year,
                        current = true,
                    ),
                )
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
            // 样式二源胶囊接玻璃面+Regular 阴影（深棕回退）。
            .glassTopBarSurface(CircleShape, Color(0xFF3A2C1A), forceDark = true)
            .clickable(enabled = entries.isNotEmpty()) {
                host.onSourceSheetOpen()
                sheetOpen = true
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = Style2TitleMedium,
            fontSize = 12.sp,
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
            searching = state.sourcesSearching,
            info = info,
            onSelect = { entry ->
                sheetOpen = false
                if (!entry.current && entry.key.isNotEmpty()) {
                    host.onSourceSwitch(entry.key, entry.id)
                }
            },
            onDismiss = { sheetOpen = false },
        )
    }
}

@Composable
private fun DetailStyle2SourceSheet(
    entries: List<DetailSourceChip>,
    searching: Boolean,
    info: VodInfo,
    onSelect: (DetailSourceChip) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = rememberStyle2SheetColors()
    var filterName by rememberSaveable { mutableStateOf<String?>(null) }
    val shown = if (filterName == null) entries else entries.filter { it.name == filterName }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.bg,
        isScrollable = false,
        // 占屏自适应（弹窗批3）：宿主上限 0.82，短内容收拢。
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
                style = Style2HeadlineSmall,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.title,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.doneBg)
                    .clickable { dismissAnimated() }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
            ) {
                Text(
                    text = stringResource(Res.string.common_done),
                    style = Style2TitleMedium,
                    fontSize = 16.sp,
                    color = colors.doneText,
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
            itemsIndexed(
                entries.groupBy { it.name }.entries.toList(),
                key = { _, group -> group.key },
            ) { _, group ->
                Style2FilterChip(
                    text = group.key + " · " + group.value.size,
                    selected = filterName == group.key,
                    onClick = { filterName = group.key },
                )
            }
        }
        if (searching || entries.size <= 1) {
            Text(
                text = stringResource(
                    if (searching) {
                        Res.string.detail_searching_sources
                    } else {
                        Res.string.detail_no_other_sources
                    },
                ),
                style = Style2BodyMedium,
                fontSize = 13.sp,
                color = colors.subtitle,
                modifier = Modifier.padding(start = 20.dp, top = 14.dp),
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(top = 18.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            gridItemsIndexed(
                shown,
                key = { index, entry -> entry.key + "|" + entry.id + "|" + index },
            ) { _, entry ->
                val current = entry.current
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable {
                                onSelect(entry)
                                dismissAnimated()
                            },
                    ) {
                        VodPoster(
                            name = entry.title ?: info.name,
                            pic = entry.pic ?: info.pic,
                            year = if (entry.year > 0) entry.year else info.year,
                            altName = info.en,
                            size = PosterSize.LARGE,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Text(
                            text = entry.name,
                            style = Style2LabelMedium,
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
                        val note = (entry.note ?: if (current) info.note else null)?.trim().orEmpty()
                        if (note.isNotEmpty() && !isRatingNote(note)) {
                            Text(
                                text = note,
                                style = Style2LabelMedium,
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
                        text = entry.title ?: info.name.orEmpty(),
                        style = Style2TitleSmall,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.title,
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
                            style = Style2BodySmall,
                            fontSize = 13.sp,
                            color = colors.subtitle,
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
    val colors = rememberStyle2SheetColors()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .height(40.dp)
            .background(if (selected) colors.chipSelectedBg else colors.chipBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
    ) {
        Text(
            text = text,
            style = Style2TitleMedium,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) colors.chipSelectedText else colors.chipText,
            maxLines = 1,
        )
    }
}

@Composable
private fun DetailStyle2EpisodeSheet(
    host: DetailHost,
    info: VodInfo,
    episodes: List<VodInfo.VodSeries>,
    playIndex: Int,
    currentFlag: String?,
    flags: List<String>,
    episodeNumbers: List<Int>,
    episodeMeta: List<com.github.avbox.osc.bean.TmdbEpisode>?,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = playIndex.takeIf { it in episodes.indices } ?: 0,
    )
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(
        initialFirstVisibleItemIndex = playIndex.takeIf { it in episodes.indices } ?: 0,
    )
    var gridMode by rememberSaveable { mutableStateOf(false) }
    var jumpText by rememberSaveable { mutableStateOf("") }
    fun numberAt(index: Int): Int = episodeNumbers.getOrNull(index)?.takeIf { it > 0 }
        ?: if (info.reverseSort) episodes.size - index else index + 1
    val colors = rememberStyle2SheetColors()
    fun scrollToIndex(index: Int) {
        if (index !in episodes.indices) return
        scope.launch {
            if (gridMode) gridState.animateScrollToItem(index) else listState.animateScrollToItem(index)
        }
    }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.bg,
        isScrollable = false,
        // 占屏自适应（弹窗批3）：宿主上限 0.82，短内容收拢。
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 10.dp),
        ) {
            Text(
                text = stringResource(Res.string.detail_all_episodes_count, episodes.size),
                style = Style2HeadlineSmall,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = colors.title,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.doneBg)
                    .clickable { dismissAnimated() }
                    .padding(horizontal = 24.dp, vertical = 11.dp),
            ) {
                Text(
                    text = stringResource(Res.string.common_done),
                    style = Style2TitleMedium,
                    fontSize = 16.sp,
                    color = colors.doneText,
                )
            }
        }
        if (flags.isNotEmpty()) {
            val flagState = rememberLazyListState()
            LazyRow(
                state = flagState,
                modifier = Modifier
                    .mouseDragScroll(flagState)
                    .padding(top = 18.dp),
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(flags, key = { _, flag -> flag }) { _, flag ->
                    val selected = flag == currentFlag
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .height(40.dp)
                            .background(if (selected) Color(0xFFE3C078) else colors.chipBg)
                            .clickable { host.onFlagClick(flag) }
                            .padding(horizontal = 16.dp),
                    ) {
                        Text(
                            text = flag,
                            style = Style2TitleMedium,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color(0xFF1A1E28) else colors.chipText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 12.dp, top = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.field)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                if (jumpText.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.detail_jump_episode),
                        fontSize = 15.sp,
                        color = colors.fieldHint,
                    )
                }
                androidx.compose.foundation.text.BasicTextField(
                    value = jumpText,
                    onValueChange = { value -> jumpText = value.filter { it.isDigit() }.take(6) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 15.sp,
                        color = colors.fieldText,
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Go,
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onGo = {
                            val target = jumpText.toIntOrNull()
                            if (target != null) {
                                val index = episodes.indices.firstOrNull { numberAt(it) == target }
                                    ?: (target - 1).takeIf { it in episodes.indices }
                                if (index != null) scrollToIndex(index)
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Style2SheetIcon(
                iconRes = Res.drawable.ic_detail_episodes,
                contentDescription = stringResource(Res.string.detail_episodes),
                onClick = { scrollToIndex(playIndex) },
            )
            Style2SheetIcon(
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
            Style2SheetIcon(
                iconRes = Res.drawable.ic_episode_grid_all,
                contentDescription = stringResource(Res.string.common_all),
                onClick = { gridMode = !gridMode },
            )
        }
        if (gridMode) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 16.dp),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                gridItemsIndexed(episodes, key = { index, _ -> index }) { index, _ ->
                    val selected = index == playIndex
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color(0xFFE3C078) else colors.card)
                            .clickable {
                                host.onEpisodeClick(index)
                                dismissAnimated()
                            }
                            .padding(vertical = 14.dp),
                    ) {
                        Text(
                            text = numberAt(index).toString(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color(0xFF1A1E28) else colors.title,
                            maxLines = 1,
                        )
                    }
                }
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .padding(top = 16.dp),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(episodes, key = { index, _ -> index }) { index, ep ->
                    val meta = episodeMeta?.getOrNull(index)
                    val number = numberAt(index)
                    val selected = index == playIndex
                    val subParts = listOfNotNull(
                        meta?.airDate?.takeIf { it.isNotBlank() },
                        meta?.runtime?.takeIf { it > 0 }?.let {
                            stringResource(Res.string.detail_minutes, it)
                        },
                    )
                    val subtitle = if (subParts.isNotEmpty()) {
                        subParts.joinToString(" · ")
                    } else {
                        meta?.name?.takeIf { it.isNotBlank() }
                            ?: ep.name?.takeIf { it.isNotBlank() }
                            ?: ""
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.card)
                            .border(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) Color(0xFFE3C078) else colors.cardBorder,
                                RoundedCornerShape(18.dp),
                            )
                            .clickable {
                                host.onEpisodeClick(index)
                                dismissAnimated()
                            }
                            .padding(14.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.numberBox),
                        ) {
                            Text(
                                text = number.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.numberText,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp, end = 12.dp),
                        ) {
                            Text(
                                text = String.format(Locale.US, "%02d", number),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.title,
                                maxLines = 1,
                            )
                            if (subtitle.isNotEmpty()) {
                                Text(
                                    text = subtitle,
                                    fontSize = 14.sp,
                                    color = colors.subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 5.dp),
                                )
                            }
                        }
                        val stillPath = meta?.stillPath.orEmpty()
                        if (stillPath.isNotEmpty()) {
                            AsyncImage(
                                model = TmdbImages.stillUrl(stillPath),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(118.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        } else if (!info.pic.isNullOrBlank()) {
                            VodPoster(
                                name = info.name,
                                pic = info.pic,
                                resolveTmdb = false,
                                modifier = Modifier
                                    .width(118.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Style2SheetIcon(iconRes: DrawableResource, contentDescription: String, onClick: () -> Unit) {
    val colors = rememberStyle2SheetColors()
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = colors.icon,
            modifier = Modifier.size(22.dp),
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
    var episodeSheetOpen by rememberSaveable { mutableStateOf(false) }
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
                            style = Style2TitleMedium,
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
                style = Style2TitleLarge,
                fontSize = 14.sp,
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
                        // 样式二集数范围胶囊接玻璃面+Regular 阴影。
                        .glassTopBarSurface(CircleShape, Color(0xFF3A2C1A), forceDark = true)
                        .clickable(enabled = ranges.isNotEmpty()) { rangeMenuOpen = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = shownRange?.let { "${it.first + 1}-${it.second}" }
                            ?: "1-${episodes.size}",
                        style = Style2TitleMedium,
                        fontSize = 11.sp,
                        color = Color.White,
                    )
                    if (ranges.isNotEmpty()) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_down),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
                // 锚点对齐集数范围胶囊底末角：面板右缘对
                // 胶囊右缘、胶囊下 4dp，不再从胶囊左上向右
                // 展开压胶囊越屏。
                Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                AVBoxOptionMenu(
                    expanded = rangeMenuOpen,
                    options = ranges.map { "${it.first + 1}-${it.second}" },
                    selectedIndex = rangeIndex,
                    onSelect = { index ->
                        rangeIndex = index
                        rangeMenuOpen = false
                    },
                    onDismissRequest = { rangeMenuOpen = false },
                    horizontalAlignment = Alignment.End,
                    anchorOffset = 0.dp,
                )
                }
            }
            Style2HeaderIcon(
                iconRes = Res.drawable.ic_episode_grid_all,
                contentDescription = stringResource(Res.string.common_all),
                onClick = { episodeSheetOpen = true },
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
                            style = Style2LabelLarge,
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
                            style = Style2TitleSmall,
                            fontSize = 12.sp,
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
                        style = Style2TitleMedium,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
    if (episodeSheetOpen) {
        DetailStyle2EpisodeSheet(
            host = host,
            info = info,
            episodes = episodes,
            playIndex = playIndex,
            currentFlag = currentFlag,
            flags = flags,
            episodeNumbers = episodeNumbers,
            episodeMeta = episodeMeta,
            onDismiss = { episodeSheetOpen = false },
        )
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
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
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
            style = Style2TitleLarge,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        val castState = rememberLazyListState()
        LazyRow(
            state = castState,
            modifier = Modifier
                .mouseDragScroll(castState)
                .padding(top = 12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            itemsIndexed(
                detail.cast,
                key = { index, member -> member.id.toString() + index },
            ) { _, member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(76.dp),
                ) {
                    AsyncImage(
                        model = TmdbImages.profileUrl(member.profilePath),
                        contentDescription = member.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f)),
                    )
                    Text(
                        text = member.name,
                        style = Style2TitleMedium,
                        fontSize = 12.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 7.dp),
                    )
                    if (member.character.isNotBlank()) {
                        Text(
                            text = stringResource(Res.string.detail_character, member.character),
                            style = Style2BodyMedium,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.60f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 3.dp),
                        )
                    }
                }
            }
        }
    }
}
