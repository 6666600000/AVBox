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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import com.github.avbox.osc.ui.md3.CookieBadge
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
import com.github.avbox.osc.ui.platform.screenHeightDp
import androidx.compose.ui.text.font.FontWeight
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
 * 首页 A 规范版 hero：28dp 圆角卡片（左右页边距由调用方
 * padding 承接）、卡内底部 scrim + 左对齐标题/元信息、
 * cookie 播放钮右下、指示点在卡外下方居中。不再全幅海报
 * + 色晕延入内容区。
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
            .clip(Md3Theme.shapes.extraLarge),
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
                    // 矮横幅裁竖版海报只露约三成纵向，
                    // 偏上取景保人脸/标题字主体（-0.55
                    // 露出约 14%–45% 纵向带）。
                    alignment = BiasAlignment(0f, -0.55f),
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
                            // ⑤ scrim 0.55→黑 80%：亮海报下
                            // caption 白字更稳，上半更透。
                            Brush.verticalGradient(
                                0.30f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.78f),
                            ),
                        ),
                )
            }
        }
        // 更新状态 pill 左上（设计稿 .pill：黑 42% 底、
        // 11sp、top14/left16）；文案用源备注原样，
        // 无更新状态字段不硬造「今日更新」。
        HeroUpdatePill(
            video = current,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 14.dp),
        )
        // cookie 播放钮 56dp 白底右下（设计稿 .cookie），
        // 点按同卡片进详情。
        CookieBadge(
            size = 56.dp,
            containerColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
            onClick = { onCardClick(current) },
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                contentDescription = null,
                tint = Md3Theme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 88.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            HeroSpotlightCaption(video = current)
        }
    }
    if (count > 1) {
        HeroSpotlightDots(
            count = count,
            selected = pagerState.currentPage % count,
        )
    }
    }
}

// 更新状态提取：源备注短串含集/期/完结才算更新状态
// （i18n: keep 源备注更新状态提取），其余备注不进 Hero。
private fun heroUpdateStatus(video: Movie.Video): String? =
    video.note?.trim()?.takeIf { note ->
        note.length <= 12 && (note.contains("集") || note.contains("期") || note.contains("完结")) // i18n: keep(源备注更新状态提取)
    }

@Composable
private fun HeroUpdatePill(video: Movie.Video, modifier: Modifier = Modifier) {
    val updateStatus = heroUpdateStatus(video) ?: return
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = updateStatus,
            style = Md3Theme.textStyles.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroSpotlightCaption(video: Movie.Video) {
    val tmdbCache = LocalTmdbPosterCache.current
    var logoPath by remember(video.name, video.year, video.en) {
        mutableStateOf(tmdbCache?.tmdbCachedLogo(video.name, video.year, video.en))
    }
    LaunchedEffect(video.name, video.year, video.en) {
        if (logoPath == null) {
            logoPath = tmdbCache?.tmdbResolveLogo(video.name, video.year, video.en) ?: ""
        }
    }
    val logo = logoPath
    if (!logo.isNullOrEmpty()) {
        var logoAspect by remember(logo) { mutableStateOf(3f) }
        // 矮横幅内标题艺术字压到 40 高内，不与左上 pill 抢位。
        val logoWidth = kotlin.math.sqrt(160f * 40f * logoAspect).coerceIn(112f, 176f)
        val logoHeight = (logoWidth / logoAspect).coerceIn(28f, 40f)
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
            // 设计稿大标题 32/850 = headlineLarge 32 加粗。
            style = Md3Theme.textStyles.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    // 副标题（设计稿 .ps 12.5）：类型 · 年份 · 地区，
    // 字段有啥显啥、空整行隐藏；画质/总集数无现成字段
    // 不硬造，更新集数在左上 pill。
    val subtitle = listOfNotNull(
        video.type?.trim()?.takeIf { it.isNotEmpty() },
        video.year.takeIf { it > 0 }?.toString(),
        video.area?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(" · ")
    if (subtitle.isNotEmpty()) {
        Text(
            text = subtitle,
            style = Md3Theme.textStyles.summary13.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun HeroSpotlightDots(count: Int, selected: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = if (active) 16.dp else 6.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) {
                            Md3Theme.colorScheme.onSurface
                        } else {
                            // 非活动点次级灰 55%（30% 实机
                            // 几乎看不见），仍弱于活动点。
                            Md3Theme.colorScheme.onSurfaceVariant
                                .copy(alpha = 0.55f)
                        },
                    ),
            )
        }
    }
}
