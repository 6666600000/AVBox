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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp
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
    // B 全幅到顶：顶角直角贴屏顶、仅底角 28，裁切避顶部
    // 大字，顶部 scrim 保状态栏/搜索浮层可读。
    fullBleed: Boolean = false,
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
            .clip(
                if (fullBleed) {
                    RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                } else {
                    RoundedCornerShape(28.dp)
                },
            ),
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
                    alignment = BiasAlignment(0f, if (fullBleed) 0.10f else -0.30f),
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
                                0.55f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.80f),
                            ),
                        ),
                )
            }
        }
        if (fullBleed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }
        // cookie 播放钮 48dp 右下卡内，点按同卡片进详情。
        CookieBadge(
            size = 48.dp,
            containerColor = Md3Theme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp),
            onClick = { onCardClick(current) },
        ) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                contentDescription = null,
                tint = Md3Theme.colorScheme.onPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 76.dp, bottom = 16.dp),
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
        val logoWidth = kotlin.math.sqrt(200f * 56f * logoAspect).coerceIn(128f, 220f)
        val logoHeight = (logoWidth / logoAspect).coerceIn(32f, 56f)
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
            style = Md3Theme.textStyles.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    // C 案：简介一行 + 更新状态 pill/元信息行，评分不再显示。
    // 字段有啥显啥、空整项隐藏（首页接口 des/type/area 可能为空）。
    val description = remember(video.des) {
        video.des.orEmpty()
            .replace(Regex("<[^>]+>"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    if (description.isNotEmpty()) {
        Text(
            text = description,
            style = Md3Theme.textStyles.bodyMedium.copy(
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
            color = Color.White.copy(alpha = 0.75f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
    val updateStatus = video.note?.trim()?.takeIf { note ->
        note.length <= 12 && (note.contains("集") || note.contains("期") || note.contains("完结")) // i18n: keep(源备注更新状态提取)
    }
    val meta = listOfNotNull(
        video.year.takeIf { it > 0 }?.toString(),
        video.type?.trim()?.takeIf { it.isNotEmpty() },
        video.area?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(" · ")
    // meta 行恒预留 26 高：字段全空时 logo 形态回退标题
    // 文字，不再只剩 logo、左下整行缺失左右失衡。
    run {
        Row(
            modifier = Modifier.padding(top = 8.dp).height(26.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!updateStatus.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Md3Theme.colorScheme.primary)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = updateStatus,
                        style = Md3Theme.textStyles.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Md3Theme.colorScheme.onPrimary,
                        maxLines = 1,
                    )
                }
            }
            val metaText = meta.ifEmpty {
                if (!logo.isNullOrEmpty() && updateStatus.isNullOrEmpty()) {
                    video.name.orEmpty()
                } else {
                    ""
                }
            }
            if (metaText.isNotEmpty()) {
                Text(
                    text = metaText,
                    style = Md3Theme.textStyles.bodySmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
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
                    .clip(RoundedCornerShape(percent = 50))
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
