package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.HeroImageSizes
import com.github.avbox.osc.ui.components.ImagePalette
import com.github.avbox.osc.ui.components.PosterSize
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.isRatingNote
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.ratingBadgeText
import com.github.avbox.osc.ui.components.rememberHeroImageSizes
import com.github.avbox.osc.ui.components.tmdbUrlOf
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.page.TmdbPosterStyle
import com.github.avbox.osc.ui.platform.PlatformStartedEffect
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.isDark
import com.github.avbox.osc.ui.theme.isSystemDarkTheme
import com.github.avbox.osc.ui.theme.rememberSeedColors
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource

private const val HERO_ROLL_INTERVAL_MS = 5000L

private const val HERO_TMDB_LOADING_TIMEOUT_MS = 1200L

private const val HERO_TMDB_LOGO_TIMEOUT_MS = 1200L

private val HeroLogoHeight = 56.dp

private val MetaSeparator = " · "

private val TypeSeparators = Regex("[,，、/|;；]+")

val LocalDetailSeed = staticCompositionLocalOf<Int?> { null }

/**
 * 详情海报头（纯规范版批 3，屏 17/19/28）：海报头 +
 * 左下标题强调字重 + 元信息行，下方官方 SplitButton
 * （播放主钮 + 下拉换源）+ 当前源摘要行。详情跟随
 * 浅/深主题：海报面恒白字压 scrim 渐变（设计稿），
 * 海报以下读主题角色；海报取色按批 1 已统一的风格/
 * 规范消费，只喂 SplitButton 容器色显式用色点。
 * 旧沉浸恒深画布/玻璃胶囊/线路小弹窗/评分 cookie 章
 * 已删净，不留开关。flat（展开窗口）同骨架压全屏
 * 海报底，批 6 再对屏 27。
 */
@Composable
internal fun DetailHero(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    sourceSheetOpen: Boolean,
    onSourceSheetChange: (Boolean) -> Unit,
    rollPaused: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val playProgress = LocalDetailPlayProgress.current
    val title = info.name ?: "TVBox"
    val detail = rememberTmdbDetail(state, host, title, info.en, info.year)
    val rating = detail?.rating?.takeIf { it > 0.0 }
        ?.let { String.format(Locale.US, "%.1f", it) }
        ?: ratingBadgeText(info.note)?.takeIf { it.toFloatOrNull() != null }
    val types = detail?.genres.orEmpty().joinToString(MetaSeparator).ifEmpty {
        info.type.orEmpty().split(TypeSeparators)
            .map { it.trim() }.filter { it.isNotEmpty() }
            .joinToString(MetaSeparator)
    }
    val episodeCount = detail?.episodeCount?.takeIf { it > 0 }
        ?: info.seriesMap?.values?.maxOfOrNull { it.size }
        ?: 0
    val meta = listOfNotNull(
        info.year.takeIf { it > 0 }?.toString(),
        types.takeIf { it.isNotEmpty() },
        info.area?.takeIf { it.isNotBlank() },
        episodeCount.takeIf { it > 1 }?.let {
            stringResource(Res.string.detail_episodes_count, it)
        },
        info.note?.trim()?.takeIf {
            it.isNotEmpty() && !isRatingNote(it)
        },
        rating?.let { "★ $it" },
    ).joinToString(MetaSeparator)

    val episodes = info.seriesMap?.get(info.playFlag).orEmpty()
    val currentEpisode = episodes.getOrNull(info.playIndex)
    val playLabel = when {
        currentEpisode != null && info.playIndex > 0 ->
            stringResource(Res.string.detail_continue_play) + MetaSeparator +
                (currentEpisode.name?.takeIf { it.isNotBlank() }
                    ?: (info.playIndex + 1).toString())
        currentEpisode != null && episodes.size > 1 ->
            stringResource(
                Res.string.detail_play_episode,
                currentEpisode.name?.takeIf { it.isNotBlank() }
                    ?: (info.playIndex + 1).toString(),
            )
        else -> stringResource(Res.string.detail_play_now)
    }
    val currentSource = listOfNotNull(
        state.currentSourceName?.takeIf { it.isNotBlank() },
        info.playFlag?.takeIf { it.isNotBlank() },
    ).joinToString(MetaSeparator)

    // 海报种子色显式用色点：SplitButton 容器/内容色，
    // 风格/规范与主题本体同消费（批 1 定案），深浅跟随主题。
    val themeConfig = LocalThemeConfig.current
    val dark = themeConfig.isDark(isSystemDarkTheme())
    val seed = LocalDetailSeed.current
    val seedColors = seed?.let {
        rememberSeedColors(it, dark, themeConfig.style, themeConfig.specVersion, themeConfig.secondarySeedArgb)
    }
    val splitContainer = seedColors?.primary ?: MaterialTheme.colorScheme.primary
    val splitContent = seedColors?.onPrimary ?: MaterialTheme.colorScheme.onPrimary

    val screenHeight = screenHeightDp()
    val flat = flatHeroLayout(platformSmallestWidthDp(), screenWidthDp(), screenHeight)
    if (flat) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = screenHeight.dp)
                .clipToBounds(),
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(
                        start = Md3Spacing.pageMargin,
                        end = Md3Spacing.pageMargin,
                        bottom = Md3Spacing.xl,
                    ),
            ) {
                DetailHeroTitle(state, host, title, info.en, info.year)
                if (meta.isNotEmpty()) {
                    DetailHeroMeta(meta)
                }
                Spacer(Modifier.height(Md3Spacing.lg))
                DetailPlaySplitButton(
                    label = playLabel,
                    sourceSheetOpen = sourceSheetOpen,
                    onPlay = host::onPlay,
                    onSourceSheetChange = onSourceSheetChange,
                    containerColor = splitContainer,
                    contentColor = splitContent,
                )
                if (currentSource.isNotEmpty()) {
                    DetailCurrentSourceLine(currentSource, onPoster = true)
                }
            }
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(detailHeroImageHeight(screenHeight))
                .clipToBounds(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        if (playProgress() <= DetailHeroImageRetireProgress) drawContent()
                    },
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
                            val argb = withContext(Dispatchers.Default) {
                                ImagePalette.seedOf(image)
                            }
                            host.onSeedColor(argb)
                        }
                    },
                    onBackdropPic = host::onPosterPicture,
                    paused = rollPaused,
                    modifier = Modifier.fillMaxSize(),
                )
                val scrim = MaterialTheme.colorScheme.scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to scrim.copy(alpha = 0.35f),
                                0.32f to Color.Transparent,
                                0.62f to Color.Transparent,
                                1f to scrim.copy(alpha = 0.62f),
                            ),
                        ),
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(
                        start = Md3Spacing.pageMargin + Md3Spacing.xs,
                        end = Md3Spacing.pageMargin + Md3Spacing.xs,
                        bottom = Md3Spacing.lg,
                    ),
            ) {
                DetailHeroTitle(state, host, title, info.en, info.year)
                if (meta.isNotEmpty()) {
                    DetailHeroMeta(meta)
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Md3Spacing.pageMargin,
                    end = Md3Spacing.pageMargin,
                    top = Md3Spacing.lg,
                ),
        ) {
            DetailPlaySplitButton(
                label = playLabel,
                sourceSheetOpen = sourceSheetOpen,
                onPlay = host::onPlay,
                onSourceSheetChange = onSourceSheetChange,
                containerColor = splitContainer,
                contentColor = splitContent,
            )
            if (currentSource.isNotEmpty()) {
                DetailCurrentSourceLine(currentSource, onPoster = false)
            }
        }
    }
}

@Composable
private fun DetailHeroMeta(meta: String) {
    Text(
        text = meta,
        style = MaterialTheme.typography.bodyMediumEmphasized,
        color = DetailPosterContentColor.copy(alpha = 0.92f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = Md3Spacing.xs),
    )
}

@Composable
private fun DetailCurrentSourceLine(currentSource: String, onPoster: Boolean) {
    Text(
        text = stringResource(Res.string.detail_current_source_hint, currentSource),
        style = MaterialTheme.typography.bodySmall,
        color = if (onPoster) {
            DetailPosterContentColor.copy(alpha = 0.85f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = Md3Spacing.sm),
    )
}

/**
 * 标题：TMDB 艺术字 logo 存量功能保留（左对齐压海报），
 * 无 logo 时 displaySmall 强调字重（设计稿 38px 档）；
 * 偏差 D-详情标题艺术字登记。
 */
@Composable
internal fun DetailHeroTitle(
    state: DetailUiState,
    host: DetailHost,
    title: String,
    altTitle: String?,
    year: Int,
) {
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, title, altTitle, year, epoch) {
        host.ensureTmdbLogo(title, altTitle, year)
    }
    val logoPath = state.tmdbLogoPath
    var waitExpired by remember(title, altTitle, year, epoch) { mutableStateOf(false) }
    LaunchedEffect(title, altTitle, year, epoch, logoPath) {
        waitExpired = false
        if (logoPath == null) {
            delay(HERO_TMDB_LOGO_TIMEOUT_MS)
            waitExpired = true
        }
    }
    val logo = logoPath
    when {
        logo.isNullOrEmpty() -> {
            if (logo != null || waitExpired) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = DetailPosterContentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        else -> AsyncImage(
            model = TmdbImages.logoUrl(logo),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(HeroLogoHeight),
        )
    }
}

@Composable
fun DetailHeroPoster(
    state: DetailUiState,
    host: DetailHost,
    title: String,
    altTitle: String?,
    picture: String?,
    year: Int,
    onImage: (Image) -> Unit,
    onBackdropPic: (String) -> Unit,
    paused: Boolean = false,
    forceBackdrop: Boolean = false,
    sizesOverride: HeroImageSizes? = null,
    onCurrentImage: (Image) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val epoch by TmdbImages.configEpoch.collectAsState()
    val posterStyleCode = state.posterStyleCode
    val style = remember(posterStyleCode) { TmdbPosterStyle.of(posterStyleCode) }
    val wide = forceBackdrop || (screenOrientationLandscape() && state.fullScreen)
    val sizes = sizesOverride ?: rememberHeroImageSizes()
    val tmdbActive = TmdbImages.isActive()
    val source = heroImageSource(style, wide, tmdbActive)
    val heroKey = remember(title, altTitle, year, epoch) { listOf<Any?>(title, altTitle, year, epoch) }
    LaunchedEffect(host, source, title, altTitle, year, epoch) {
        host.ensureTmdbPosterPath(title, altTitle, year)
        when (source) {
            HeroImageSource.POSTER -> host.ensureTmdbHeroImages(title, altTitle, year)
            HeroImageSource.BACKDROP -> host.ensureTmdbHeroBackdrops(title, altTitle, year)
            HeroImageSource.NONE -> Unit
        }
    }
    val posterState = state.tmdbHeroImages
    val backdropState = state.tmdbHeroBackdrops
    val posterPathState = state.tmdbPosterPath
    val images = when (source) {
        HeroImageSource.POSTER -> posterState?.takeIf { it.key == heroKey }?.paths
        HeroImageSource.BACKDROP -> backdropState?.takeIf { it.key == heroKey }?.paths
        HeroImageSource.NONE -> null
    }
    val urls = remember(images, source, sizes) { heroUrls(images, source, sizes) }
    if (urls.isEmpty()) {
        val fixedPath = if (tmdbActive) posterPathState?.takeIf { it.key == heroKey }?.path else ""
        val resolving = (source != HeroImageSource.NONE && images == null) || fixedPath == null
        var waitExpired by remember(title, year, epoch) { mutableStateOf(false) }
        LaunchedEffect(title, year, epoch, resolving) {
            waitExpired = false
            if (resolving) {
                delay(HERO_TMDB_LOADING_TIMEOUT_MS)
                waitExpired = true
            }
        }
        val fixedUrl = fixedPath?.takeIf { it.isNotEmpty() }?.let { tmdbUrlOf(it, sizes.poster) }
        LaunchedEffect(fixedUrl, picture) {
            val url = fixedUrl ?: picture
            if (!url.isNullOrEmpty()) onBackdropPic(url)
        }
        if (resolving && !waitExpired) {
            DetailHeroPosterLoading(modifier)
            return
        }
        VodPoster(
            name = title,
            pic = picture,
            size = sizes.poster,
            year = year,
            altName = altTitle,
            tmdbPath = fixedPath,
            fade = false,
            modifier = modifier,
            onImage = { image ->
                onImage(image)
                onCurrentImage(image)
            },
        )
        return
    }
    val seedIndex = remember(title, urls) {
        if (style == TmdbPosterStyle.Random) Random.nextInt(urls.size) else 0
    }
    var index by remember(title, urls) { mutableIntStateOf(seedIndex) }
    if (style == TmdbPosterStyle.Roll && urls.size > 1 && !paused) {
        PlatformStartedEffect(urls) {
            while (true) {
                delay(HERO_ROLL_INTERVAL_MS)
                index = (index + 1) % urls.size
            }
        }
    }
    val context = LocalPlatformContext.current
    LaunchedEffect(index, urls) {
        if (urls.size > 1) {
            val request = ImageRequest.Builder(context).data(urls[(index + 1) % urls.size]).build()
            SingletonImageLoader.get(context).enqueue(request)
        }
    }
    LaunchedEffect(urls) { onBackdropPic(urls[seedIndex]) }
    var seedSent by remember(title, urls) { mutableStateOf(false) }
    val rollSpatialSpec = motionSpatialSpec<IntOffset>()
    val rollEffectsSpec = motionEffectsSpec<Float>()
    AnimatedContent(
        targetState = urls[index],
        transitionSpec = {
            (slideInHorizontally(rollSpatialSpec) { it } + fadeIn(rollEffectsSpec))
                .togetherWith(
                    slideOutHorizontally(rollSpatialSpec) { -it } + fadeOut(rollEffectsSpec),
                )
        },
        label = "heroPosterRoll",
        modifier = modifier,
    ) { targetUrl ->
        VodPoster(
            name = title,
            pic = targetUrl,
            size = PosterSize.LARGE,
            resolveTmdb = false,
            fade = false,
            modifier = Modifier.fillMaxSize(),
            onImage = { image ->
                if (!seedSent) {
                    seedSent = true
                    onImage(image)
                }
                onCurrentImage(image)
            },
        )
    }
}

@Composable
private fun DetailHeroPosterLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        LoadingIndicator(contained = true)
    }
}

private enum class HeroImageSource { NONE, POSTER, BACKDROP }

private fun heroImageSource(style: TmdbPosterStyle, wide: Boolean, active: Boolean): HeroImageSource = when {
    !active -> HeroImageSource.NONE
    wide -> HeroImageSource.BACKDROP
    style == TmdbPosterStyle.Random || style == TmdbPosterStyle.Roll -> HeroImageSource.POSTER
    else -> HeroImageSource.NONE
}

private fun heroUrls(images: List<String>?, source: HeroImageSource, sizes: HeroImageSizes): List<String> =
    images.orEmpty().map {
        tmdbUrlOf(it, if (source == HeroImageSource.BACKDROP) sizes.backdrop else sizes.poster)
    }

