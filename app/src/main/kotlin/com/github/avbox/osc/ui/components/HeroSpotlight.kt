package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.github.avbox.osc.ui.RatingBadge
import com.github.avbox.osc.ui.platform.screenHeightDp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.osc.bean.TMDB_SOURCE_KEY
import com.github.avbox.osc.util.AppLog
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

private const val HERO_SPOTLIGHT_PAGES_PER_SET = 100_000

/**
 * 首页 hero 横幅构图（HTML 适配版）：28dp 圆角卡、左上
 * 标签 pill、底部 scrim + 大标题/简介（无简介退回元信息）+
 * 白底「立即观看」按钮、轮播点卡内右下。轮播为现 pager
 * 真轮播，按钮与卡片同走 onCardClick 进详情。
 */
@Composable
fun HeroSpotlight(
    videos: List<Movie.Video>,
    backdropColor: Color,
    onBackdropSeed: (Int?) -> Unit,
    onPosterPic: (String) -> Unit,
    onCardClick: (Movie.Video) -> Unit,
    modifier: Modifier = Modifier,
    fadeToBackdrop: Boolean = false,
    cardHeight: Dp = heroSpotlightHeight(screenHeightDp()),
) {
    if (videos.isEmpty()) return
    val count = videos.size
    val pagerState = rememberPagerState(
        initialPage = count * (HERO_SPOTLIGHT_PAGES_PER_SET / 2),
        pageCount = { count * HERO_SPOTLIGHT_PAGES_PER_SET },
    )
    val heroHeight = cardHeight
    val current = videos[pagerState.currentPage % count]
    val scope = rememberCoroutineScope()
    var pendingPic by remember { mutableStateOf<String?>(null) }
    var settledPage by remember { mutableStateOf(pagerState.settledPage) }

    LaunchedEffect(pagerState, videos) {
        snapshotFlow { pagerState.settledPage }.collect { settledPage = it }
    }

    val settledVideo = videos[settledPage % count]
    val settledPic = settledVideo.pic
    val heroSize = rememberHeroImageSizes().poster
    val settledTmdbPath = if (settledVideo.sourceKey == TMDB_SOURCE_KEY) {
        null
    } else {
        LocalTmdbPosterLookup.current(settledVideo.name, settledVideo.year, settledVideo.en)
    }
    val settledUrl = settledTmdbPath
        ?.takeIf { it.isNotEmpty() }
        ?.let { tmdbUrlOf(it, heroSize) }
        ?: settledPic

    LaunchedEffect(settledPage, settledUrl) {
        val hit = HomeBackdrop.has(settledPic)
        AppLog.i("echo-home-backdrop settle page=$settledPage hit=$hit pic=${settledPic.orEmpty().takeLast(24)}")
        onPosterPic(settledUrl.orEmpty())
        if (hit) {
            onBackdropSeed(HomeBackdrop.seedOf(settledPic))
        } else {
            pendingPic = settledPic
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clip(RoundedCornerShape(28.dp)),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            val video = videos[page % count]
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onCardClick(video) },
            ) {
                VodPoster(
                    name = video.name,
                    pic = video.pic,
                    modifier = Modifier.fillMaxSize(),
                    size = heroSize,
                    year = video.year,
                    sourceKey = video.sourceKey,
                    tmdbCacheOnly = true,
                    alignment = BiasAlignment(0f, -0.30f),
                    altName = video.en,
                    onImage = { image ->
                        val pic = video.pic
                        if (!HomeBackdrop.has(pic)) {
                            scope.launch {
                                val seed = withContext(Dispatchers.Default) { ImagePalette.seedOf(image) }
                                HomeBackdrop.put(pic, seed)
                                AppLog.i("echo-home-backdrop seed=${seed ?: -1} pic=${pic.orEmpty().takeLast(24)}")
                                if (pic == pendingPic) onBackdropSeed(seed)
                            }
                        }
                    },
                )
                // 卡内底部 scrim：标题/元信息白字可读，不延出卡外。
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
            }
        }
        // 标签 pill：tertiaryContainer 底（HTML 横幅构图）。
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 16.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(Md3Theme.colorScheme.tertiaryContainer)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(Res.string.home_recommend),
                style = Md3Theme.textStyles.labelLarge,
                color = Md3Theme.colorScheme.onTertiaryContainer,
                maxLines = 1,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            HeroSpotlightCaption(video = current)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onCardClick(current) },
                colors = ButtonDefaults.buttonColors(
                    color = Color.White,
                    contentColor = Color(0xFF0B1220),
                ),
                minHeight = 40.dp,
            ) {
                Icon(
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                    contentDescription = null,
                    tint = Color(0xFF0B1220),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(Res.string.home_watch_now),
                    style = Md3Theme.textStyles.button,
                    color = Color(0xFF0B1220),
                )
            }
        }
        if (count > 1) {
            HeroSpotlightDots(
                count = count,
                selected = pagerState.currentPage % count,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 24.dp),
            )
        }
    }
    }
}

@Composable
private fun HeroSpotlightCaption(video: Movie.Video) {
    val tmdbCache = LocalTmdbPosterCache.current
    var logoPath by remember(video.name, video.year, video.en) {
        mutableStateOf(tmdbCache?.tmdbCachedLogo(video.name, video.year, video.en))
    }
    var tmdbRating by remember(video.name, video.year, video.en) {
        mutableStateOf(tmdbCache?.tmdbCachedRating(video.name, video.year, video.en) ?: 0.0)
    }
    LaunchedEffect(video.name, video.year, video.en) {
        if (logoPath == null) {
            logoPath = tmdbCache?.tmdbResolveLogo(video.name, video.year, video.en) ?: ""
        }
        if (tmdbRating <= 0.0) {
            tmdbRating = tmdbCache?.tmdbResolveRating(video.name, video.year, video.en) ?: 0.0
        }
    }
    val logo = logoPath
    if (!logo.isNullOrEmpty()) {
        var logoAspect by remember(logo) { mutableStateOf(3f) }
        val logoWidth = kotlin.math.sqrt(220f * 64f * logoAspect).coerceIn(140f, 260f)
        val logoHeight = (logoWidth / logoAspect).coerceIn(36f, 72f)
        AsyncImage(
            model = TmdbImages.logoUrl(logo),
            contentDescription = video.name,
            contentScale = ContentScale.Fit,
            onSuccess = { state ->
                val size = state.painter.intrinsicSize
                if (size.width > 0f && size.height > 0f) {
                    logoAspect = size.width / size.height
                }
            },
            modifier = Modifier
                .width(logoWidth.dp)
                .height(logoHeight.dp),
        )
    } else {
        Text(
            text = video.name ?: "",
            style = Md3Theme.textStyles.headlineSmall,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    val des = video.des?.trim().orEmpty()
    if (des.isNotEmpty()) {
        Text(
            text = des,
            style = Md3Theme.textStyles.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
        return
    }
    val noteRating = ratingBadgeText(video.note)?.takeIf { it != video.note?.trim() }
    val fallback = when {
        video.note?.trim()?.let { note ->
            note.length <= 12 && (note.contains("集") || note.contains("期") || note.contains("完结")) // i18n: keep(源备注更新状态提取)
        } == true -> video.note?.trim().orEmpty()
        video.year > 0 -> video.year.toString()
        else -> null
    }
    if (tmdbRating > 0.0 || !noteRating.isNullOrBlank()) {
        Row(
            modifier = Modifier.padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (video.year > 0) {
                Text(
                    text = video.year.toString(),
                    style = Md3Theme.textStyles.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                )
            }
            if (tmdbRating > 0.0) {
                RatingBadge(
                    label = "TMDB",
                    badgeColor = Color(0xFF01B4E4),
                    value = String.format(java.util.Locale.US, "%.1f", tmdbRating),
                    // 评分行压 hero 底部种子色晕（浅色为浅色晕），
                    // 白字不可读，改 onSurface（深色下即白）。
                    color = Color.White,
                )
            }
            if (!noteRating.isNullOrBlank()) {
                RatingBadge(
                    label = "豆", // i18n: keep(豆瓣评分徽标)
                    badgeColor = Color(0xFF00B51D),
                    value = noteRating,
                    color = Color.White,
                )
            }
        }
    } else if (!fallback.isNullOrBlank()) {
        Text(
            text = fallback,
            style = Md3Theme.textStyles.bodyMedium,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun HeroSpotlightDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        if (active) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.45f)
                        },
                    ),
            )
        }
    }
}
