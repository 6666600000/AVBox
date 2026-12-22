package com.github.avbox.osc.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.HeroImageSizes
import com.github.avbox.osc.ui.components.ImagePalette
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.PosterSize
import com.github.avbox.osc.ui.components.SheetHeightFraction
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.theme.continuousCapsule
import org.jetbrains.compose.resources.painterResource
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.components.isRatingNote
import com.github.avbox.osc.ui.components.motionEffectsSpec
import com.github.avbox.osc.ui.components.motionSpatialSpec
import com.github.avbox.osc.ui.components.ratingBadgeText
import com.github.avbox.osc.ui.components.rememberHeroImageSizes
import com.github.avbox.osc.ui.components.tmdbUrlOf
import com.github.avbox.osc.ui.page.TmdbPosterStyle
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
import com.github.avbox.osc.ui.platform.PlatformStartedEffect
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.navigationBarInsetsIgnoringVisibility
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.osc.ui.theme.LocalThemeConfig
import com.github.avbox.osc.ui.theme.rememberSeedColors
import com.github.avbox.osc.ui.theme.isDark
import com.github.avbox.osc.ui.theme.isSystemDarkTheme
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.ui.theme.PaletteStyle
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.VerticalDivider
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.squircle.squircleBorder

private const val HERO_ROLL_INTERVAL_MS = 5000L



/**
 * 沉浸式海报底部圆角：海报全屏直边、渐变入深色画布，无圆角；
 * 飞行海报起始帧复用同值无缝接管，落位收敛到缩略图圆角。
 */
val DetailHeroBottomCornerRadius = 0.dp

/** 海报底部深色压暗关键点：只托艺术字/标题可读性，不改变海报边缘形态。 */
val DetailHeroScrimStops = arrayOf(
    0.58f to 0f,
    0.82f to 0.18f,
    1f to 0.42f,
)

private const val HERO_TMDB_LOADING_TIMEOUT_MS = 1200L

private const val HERO_TMDB_LOGO_TIMEOUT_MS = 1200L

private const val HeroLogoWidthFraction = 0.85f

private const val HeroFlatLogoWidthFraction = 0.42f

private const val HeroFlatDescriptionWidthFraction = 0.55f

private val HeroFlatBottomPadding = 28.dp

private val HeroContentHorizontalPadding = 16.dp

private val HeroContentTopPadding = 10.dp



// 播放钮官方 Button 尺寸：MinHeight 40dp / CornerRadius 16dp
// （ButtonDefaults），图标 24dp；不再 52 高全胶囊。
private val HeroPlayButtonHeight = ButtonDefaults.MinHeight

private val HeroActionSpacing = 16.dp

private val DetailActionGroupMaxWidth = 320.dp

private val HeroButtonRowSpacing = 16.dp

// 圆钮官方 IconButton 尺寸：MinWidth/MinHeight 40dp。
private val HeroRouteButtonSize = IconButtonDefaults.MinWidth

private val HeroPlayRowSpacing = 12.dp

private val HeroLogoHeight = 84.dp

private val HeroRatingIconSize = 14.dp

private val HeroRatingStarColor = Color(0xFFFFC107)

private val HeroDescriptionSpacing = 14.dp

private const val HeroDescriptionAlpha = 0.82f

private const val HeroDescriptionCollapsedLines = 3

private val MetaSeparator = " · "

private val TypeSeparators = Regex("[,，、/|;；]+")

@Composable
internal fun DetailHero(
    title: String,
    altTitle: String?,
    picture: String?,
    year: Int,
    area: String?,
    type: String?,
    note: String?,
    description: String?,
    collected: Boolean,
    onPosterPic: (String) -> Unit,
    onSeed: (Int?) -> Unit,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onCast: () -> Unit,
    onCollect: () -> Unit,
    onFollow: () -> Unit,
    state: DetailUiState,
    host: DetailHost,
    rollPaused: Boolean = false,
    modifier: Modifier = Modifier,
    topInset: Dp = 0.dp,
    sourceCapsule: (@Composable RowScope.() -> Unit)? = null,
    canvasColor: Color = Color.Black,
    scrollProgress: () -> Float = { 0f },
    onTmdbMatch: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val playProgress = LocalDetailPlayProgress.current
    // 顶栏/面板玻璃采样页级 PosterBackdrop 录制层（DetailScreen
    // 注入 LocalGlassBackdrop）；不在此录制海报层——海报的 DstIn
    // 渐隐离屏层会让录制结果为黑，顶栏控件成黑块。
    val circleColor = detailTopBarFallbackColor()
    val detail = rememberTmdbDetail(state, host, title, altTitle, year)
    val doubanRating = ratingBadgeText(note)?.takeIf { it.toFloatOrNull() != null }
    val ratingText = detail?.rating
        ?.takeIf { it > 0.0 }
        ?.let { String.format(Locale.US, "%.1f", it) }
    val types = type.orEmpty()
        .split(TypeSeparators)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(MetaSeparator)
    val metaTail = listOfNotNull(
        note?.trim().orEmpty().takeIf {
            it.isNotEmpty() && !isRatingNote(it) && !it.contains("更新") // i18n: keep(源备注更新状态提取)
        },
        year.takeIf { it > 0 }?.toString(),
        area?.takeIf { it.isNotBlank() },
        types.takeIf { it.isNotEmpty() },
    ).joinToString(MetaSeparator)
    val descriptionText = detail?.overview?.takeIf { it.isNotBlank() }
        ?: description?.takeIf { it.isNotBlank() }
    var descriptionExpanded by rememberSaveable(title) { mutableStateOf(false) }
    val screenHeight = screenHeightDp()
    val imageHeight = detailHeroImageHeight(screenHeight)
    val flat = flatHeroLayout(
        platformSmallestWidthDp(),
        screenWidthDp(),
        screenHeight,
    )
    val captionColor = if (flat) Color.White else heroCaptionColor()
    if (flat) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = screenHeight.dp)
                .clipToBounds(),
        ) {
            DetailHeroTopActions(
                onBack = onBack,
                fallbackColor = circleColor,
                topInset = topInset,
                sourceCapsule = sourceCapsule,
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(
                        start = HeroContentHorizontalPadding,
                        end = HeroContentHorizontalPadding,
                        bottom = HeroFlatBottomPadding,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DetailHeroTitle(
                    state = state,
                    host = host,
                    title = title,
                    altTitle = altTitle,
                    year = year,
                    widthFraction = HeroFlatLogoWidthFraction,
                    color = captionColor,
                )
                DetailHeroInfoBlock(
                    ratingText = ratingText,
                    doubanRating = doubanRating,
                    metaTail = metaTail,
                    descriptionText = descriptionText,
                    descriptionExpanded = descriptionExpanded,
                    onToggleDescription = { descriptionExpanded = !descriptionExpanded },
                    onPlay = onPlay,
                    collected = collected,
                    onCollect = onCollect,
                    onCast = onCast,
                    onFollow = onFollow,
                    captionColor = captionColor,
                    info = state.info,
                    onLineClick = host::onFlagClick,
                    flat = true,
                    modifier = Modifier.padding(top = HeroContentTopPadding),
                )
            }
        }
        return
    }
    // 沉浸式详情（样式一，照参考图）：全屏大海报 + 下段渐变到
    // 海报取色深色画布，艺术字居中，元信息胶囊行/类型行/播放+
    // 线路胶囊压在渐变上；滚动时海报层淡出（scrollProgress），
    // 前景随列表上移，画布为页级 PosterBackdrop 取色底。
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(imageHeight)
            .clipToBounds(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = (1f - scrollProgress().coerceIn(0f, 1f) * 0.92f).coerceIn(0f, 1f)
                }
                .drawWithContent {
                    if (playProgress() <= DetailHeroImageRetireProgress) drawContent()
                },
        ) {
            DetailHeroPoster(
                state = state,
                host = host,
                title = title,
                altTitle = altTitle,
                picture = picture,
                year = year,
                onImage = { image ->
                    scope.launch {
                        val seed = withContext(Dispatchers.Default) { ImagePalette.seedOf(image) }
                        onSeed(seed)
                    }
                },
                onBackdropPic = onPosterPic,
                paused = rollPaused,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.12f),
                            0.34f to Color.Transparent,
                            0.58f to canvasColor.copy(alpha = 0.22f),
                            0.80f to canvasColor.copy(alpha = 0.78f),
                            1f to canvasColor,
                        ),
                    ),
            )
        }
        DetailHeroTopActions(
            onBack = onBack,
            fallbackColor = circleColor,
            topInset = topInset,
            sourceCapsule = sourceCapsule,
            immersive = true,
            collected = collected,
            onTmdbMatch = onTmdbMatch,
            onRefresh = host::onRetry,
            onCollect = onCollect,
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DetailHeroTitle(
                state = state,
                host = host,
                title = title,
                altTitle = altTitle,
                year = year,
                widthFraction = 0.66f,
                color = Color.White,
            )
            ImmersiveMetaCapsules(
                year = year,
                rating = ratingText ?: doubanRating,
                episodeCount = detail?.episodeCount?.takeIf { it > 0 }
                    ?: state.info?.seriesMap?.values?.maxOfOrNull { it.size }
                    ?: 0,
                status = detail?.status.orEmpty(),
                note = note,
                modifier = Modifier.padding(top = 10.dp),
            )
            val genreLine = types.ifEmpty { detail?.genres.orEmpty().joinToString(MetaSeparator) }
            if (genreLine.isNotEmpty()) {
                Text(
                    text = genreLine,
                    style = MiuixTheme.textStyles.body2,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            ImmersivePlayRow(
                info = state.info,
                onPlay = onPlay,
                onLineClick = host::onFlagClick,
                modifier = Modifier.padding(top = 14.dp),
            )
            // 投屏/追剧参考图无此行，功能保留：播放行下玻璃行。
            DetailActionRow(
                onCast = onCast,
                onFollow = onFollow,
                modifier = Modifier.padding(top = 10.dp),
                containerColor = Color.White.copy(alpha = 0.10f),
                contentColor = Color.White,
                fullWidth = true,
            )
        }
    }
}

@Composable
private fun ImmersiveMetaCapsules(
    year: Int,
    rating: String?,
    episodeCount: Int,
    status: String,
    note: String?,
    modifier: Modifier = Modifier,
) {
    val statusText = when {
        status.isNotBlank() -> status
        note.orEmpty().contains("完结") || note.orEmpty().contains("全集") -> "Ended" // i18n: keep(TMDB 状态原文形态)
        episodeCount <= 1 -> "Released" // i18n: keep(TMDB 状态原文形态)
        else -> ""
    }
    val capsules = buildList {
        if (year > 0) add(year.toString())
        if (!rating.isNullOrBlank()) add("$rating ★")
        if (episodeCount > 1) add("$episodeCount ep")
        if (statusText.isNotEmpty()) add(statusText)
    }
    if (capsules.isEmpty()) return
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        capsules.forEach { label ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = label,
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ImmersivePlayRow(
    info: VodInfo?,
    onPlay: () -> Unit,
    onLineClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var lineSheetOpen by rememberSaveable { mutableStateOf(false) }
    val noLineText = stringResource(Res.string.detail_line_empty)
    val episodes = info?.seriesMap?.get(info.playFlag).orEmpty()
    val currentEpisode = episodes.getOrNull(info?.playIndex ?: -1)
    val continueLabel = if ((info?.playIndex ?: 0) > 0 && currentEpisode != null) {
        stringResource(Res.string.detail_continue_play) + " · " +
            (currentEpisode.name?.takeIf { it.isNotBlank() } ?: "")
    } else {
        stringResource(Res.string.detail_play_now)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1.55f)
                .height(52.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .clickable(onClick = onPlay)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Play),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = continueLabel,
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(0.75.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .clickable {
                    if (!info?.seriesFlags.isNullOrEmpty()) {
                        lineSheetOpen = true
                    } else {
                        PlatformToast.show(noLineText)
                    }
                }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = buildString {
                    append(info?.playFlag.orEmpty().ifEmpty { stringResource(Res.string.detail_line) })
                    if (episodes.isNotEmpty()) append(" (${episodes.size})")
                },
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ArrowDown),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
    val lineInfo = info
    if (lineSheetOpen && lineInfo != null && !lineInfo.seriesFlags.isNullOrEmpty()) {
        LineSwitchSheet(
            info = lineInfo,
            onSelect = onLineClick,
            onDismiss = { lineSheetOpen = false },
        )
    }
}

@Composable
private fun DetailHeroTopActions(
    onBack: () -> Unit,
    fallbackColor: Color,
    topInset: Dp = 0.dp,
    sourceCapsule: (@Composable RowScope.() -> Unit)? = null,
    immersive: Boolean = false,
    collected: Boolean = false,
    onTmdbMatch: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onCollect: () -> Unit = {},
) {
    // 沉浸式恒白字压海报/深色画布；flat 跟随主题。
    val actionTint = if (immersive) Color.White else MiuixTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
            .padding(start = 16.dp, end = 16.dp, top = 6.dp + topInset, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarActionBox(
            icon = MiuixIcons.Symbol.Back,
            contentDescription = stringResource(Res.string.common_back),
            onClick = onBack,
            tint = actionTint,
            fallbackColor = if (immersive) Color.Black.copy(alpha = 0.32f) else fallbackColor,
        )
        Spacer(Modifier.weight(1f))
        if (sourceCapsule != null) {
            sourceCapsule()
            Spacer(Modifier.width(8.dp))
        }
        if (immersive) {
            // 参考图右上动作胶囊：手动匹配 / 刷新 / 收藏，玻璃采样
            // 页级海报录制层，无模糊时深色半透明回退。
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .glassTopBarSurface(continuousCapsule(), Color.Black.copy(alpha = 0.32f))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTmdbMatch),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_detail_tmdb_match),
                        contentDescription = stringResource(Res.string.detail_tmdb_manual_match),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRefresh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                        contentDescription = stringResource(Res.string.common_retry),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCollect),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(
                            if (collected) MiuixIcons.Symbol.BookmarkSelected else MiuixIcons.Symbol.Bookmark,
                        ),
                        contentDescription = stringResource(
                            if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                        ),
                        tint = if (collected) MiuixTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailHeroInfoBlock(
    ratingText: String?,
    doubanRating: String? = null,
    metaTail: String,
    descriptionText: String?,
    descriptionExpanded: Boolean,
    onToggleDescription: () -> Unit,
    onPlay: () -> Unit,
    collected: Boolean,
    onCollect: () -> Unit,
    onCast: () -> Unit,
    onFollow: () -> Unit,
    captionColor: Color,
    info: VodInfo?,
    onLineClick: (String) -> Unit,
    flat: Boolean = false,
    card: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var lineSheetOpen by rememberSaveable { mutableStateOf(false) }
    val darkTheme = LocalThemeConfig.current.isDark(isSystemDarkTheme()) || flat
    val heroSeed = LocalDetailSeed.current ?: MiuixTheme.colorScheme.primary.toArgb()
    // 海报种子色走 Miuix Monet（Expressive），只喂下方显式角色色。
    val expressiveScheme = rememberSeedColors(heroSeed, darkTheme, PaletteStyle.Expressive)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = motionSpatialSpec<IntSize>())
            .clipToBounds(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (ratingText != null || doubanRating != null || metaTail.isNotEmpty()) {
            DetailHeroRatingLine(
                rating = ratingText,
                doubanRating = doubanRating,
                tail = metaTail,
                color = captionColor,
                // A 白卡：元信息行走官方次级色（灰），评分值保持主文字色居中。
                tailColor = if (card) {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                } else {
                    captionColor
                },
            )
        }
        if (!descriptionText.isNullOrEmpty()) {
            DetailHeroDescription(
                text = descriptionText,
                expanded = descriptionExpanded,
                onToggle = onToggleDescription,
                // 白卡内简介走官方次级色角色，不再 caption α0.82；
                // flat 压海报保留白色（alpha 在组件内仅 flat 生效）。
                color = if (card) {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                } else {
                    captionColor
                },
                flat = flat,
                collapsedLines = if (card) 2 else HeroDescriptionCollapsedLines,
            )
        }
        val hasLines = !info?.seriesFlags.isNullOrEmpty()
        val noLineText = stringResource(Res.string.detail_line_empty)
        // 白卡内圆钮走卡内嵌灰 surfaceContainerHigh（浅 #F2F2F2 /
        // 深 #2C2C2E，方案图灰圆钮），不用海报种子色；flat 保留种子色。
        val circleContainer = if (card) {
            MiuixTheme.colorScheme.surfaceContainerHigh
        } else {
            expressiveScheme.secondary
        }
        val circleTint = if (card) {
            MiuixTheme.colorScheme.onSurface
        } else {
            expressiveScheme.onSecondary
        }
        Row(
            modifier = Modifier
                .padding(top = HeroActionSpacing)
                .then(if (card) Modifier.fillMaxWidth() else Modifier),
            horizontalArrangement = Arrangement.spacedBy(HeroPlayRowSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!card) {
                HeroCircleButton(
                    icon = MiuixIcons.Symbol.ConnectionSpeed,
                    contentDescription = stringResource(Res.string.detail_line),
                    tint = circleTint,
                    shape = CircleShape,
                    onClick = {
                        if (hasLines) {
                            lineSheetOpen = true
                        } else {
                            PlatformToast.show(noLineText)
                        }
                    },
                    containerColor = circleContainer,
                )
            }
            Button(
                onClick = onPlay,
                modifier = Modifier
                    .then(if (card) Modifier.weight(1f) else Modifier)
                    .height(HeroPlayButtonHeight),
                cornerRadius = ButtonDefaults.CornerRadius,
                minHeight = ButtonDefaults.MinHeight,
                colors = ButtonDefaults.buttonColorsPrimary(),
                insideMargin = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            ) {
                Image(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Play),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MiuixTheme.colorScheme.onPrimary),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.common_play),
                    style = MiuixTheme.textStyles.button,
                    color = MiuixTheme.colorScheme.onPrimary,
                )
            }
            HeroCircleButton(
                icon = if (collected) MiuixIcons.Symbol.BookmarkSelected else MiuixIcons.Symbol.Bookmark,
                contentDescription = stringResource(
                    if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                ),
                tint = when {
                    card && collected -> MiuixTheme.colorScheme.primary
                    card -> circleTint
                    collected -> expressiveScheme.onSecondaryContainer
                    else -> expressiveScheme.onSecondary
                },
                shape = CircleShape,
                onClick = onCollect,
                containerColor = when {
                    card -> circleContainer
                    collected -> expressiveScheme.secondaryContainer
                    else -> expressiveScheme.secondary
                },
            )
            if (card) {
                HeroCircleButton(
                    icon = MiuixIcons.Symbol.ConnectionSpeed,
                    contentDescription = stringResource(Res.string.detail_line),
                    tint = circleTint,
                    shape = CircleShape,
                    onClick = {
                        if (hasLines) {
                            lineSheetOpen = true
                        } else {
                            PlatformToast.show(noLineText)
                        }
                    },
                    containerColor = circleContainer,
                )
            }
        }
        DetailActionRow(
            onCast = onCast,
            onFollow = onFollow,
            modifier = Modifier.padding(top = HeroButtonRowSpacing, bottom = 10.dp),
            containerColor = if (card) {
                MiuixTheme.colorScheme.surfaceContainerHigh
            } else {
                expressiveScheme.secondaryVariant
            },
            contentColor = if (card) {
                MiuixTheme.colorScheme.onSurface
            } else {
                expressiveScheme.onSecondaryVariant
            },
            fullWidth = card,
        )
    }
    val lineInfo = info
    if (lineSheetOpen && lineInfo != null && !lineInfo.seriesFlags.isNullOrEmpty()) {
        LineSwitchSheet(
            info = lineInfo,
            onSelect = onLineClick,
            onDismiss = { lineSheetOpen = false },
        )
    }
}

@Composable
private fun HeroCircleButton(
    icon: VariableSymbol,
    contentDescription: String,
    tint: Color,
    shape: Shape,
    onClick: () -> Unit,
    containerColor: Color = MiuixTheme.colorScheme.secondary,
) {
    // 按压反馈由 Miuix IconButton 自带 indication 洗色承担（旧 pressScale 已删）。
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(HeroRouteButtonSize)
            .clip(shape),
        backgroundColor = containerColor,
        cornerRadius = IconButtonDefaults.CornerRadius,
        minWidth = IconButtonDefaults.MinWidth,
        minHeight = IconButtonDefaults.MinHeight,
    ) {
        Icon(
            painter = rememberSymbolPainter(icon),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun LineSwitchSheet(
    info: VodInfo,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val lines = info.seriesFlags.orEmpty()
    val current = info.playFlag
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.detail_line),
        isScrollable = false,
        modifier = Modifier.fillMaxHeight(SheetHeightFraction),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val lineKeys = remember(lines) { lines.uniqueLazyKeys { it.name.orEmpty() } }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = navigationBarInsetsIgnoringVisibility().asPaddingValues().calculateBottomPadding() + 16.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            gridItemsIndexed(
                lines,
                key = { index, _ -> lineKeys.getOrElse(index) { "__idx_$index" } },
            ) { _, flag ->
                val name = flag.name.orEmpty()
                MiuixSelectableCard(
                    selected = name == current,
                    onClick = {
                        onSelect(name)
                        dismissAnimated()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = CardDefaults.CornerRadius,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = name,
                            style = MiuixTheme.textStyles.body2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(
                                Res.string.detail_line_video_count,
                                info.seriesMap?.get(name)?.size ?: 0,
                            ),
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

val LocalDetailSeed = staticCompositionLocalOf<Int?> { null }

/** 投屏/追剧行单项。 */
private data class DetailActionItem(
    val icon: VariableSymbol,
    val contentDescription: String,
    val onClick: () -> Unit,
)

@Composable
internal fun DetailActionRow(
    onCast: () -> Unit,
    onFollow: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MiuixTheme.colorScheme.secondaryVariant,
    contentColor: Color = MiuixTheme.colorScheme.onSecondaryVariant,
    fullWidth: Boolean = false,
) {
    val actions = buildList {
        add(
            DetailActionItem(
                icon = MiuixIcons.Symbol.ScreenCasting,
                contentDescription = stringResource(Res.string.common_cast),
                onClick = onCast,
            ),
        )
        add(
            DetailActionItem(
                icon = MiuixIcons.Symbol.Starred,
                contentDescription = stringResource(Res.string.tab_following),
                onClick = onFollow,
            ),
        )
    }
    // 官方行高：BasicComponent 最小行高 56dp，圆角
    // CardDefaults.CornerRadius(16dp)；每项图标+文字标签。
    Card(
        modifier = modifier
            .then(
                if (fullWidth) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier.widthIn(max = DetailActionGroupMaxWidth).fillMaxWidth(0.5f)
                },
            )
            .height(56.dp),
        cornerRadius = CardDefaults.CornerRadius,
        colors = CardDefaults.defaultColors(
            color = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            actions.forEachIndexed { index, item ->
                if (index > 0) {
                    VerticalDivider(
                        modifier = Modifier.height(24.dp),
                        color = MiuixTheme.colorScheme.dividerLine,
                    )
                }
                IconButton(
                    onClick = item.onClick,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = CardDefaults.CornerRadius,
                    minWidth = 0.dp,
                    minHeight = 56.dp,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = rememberSymbolPainter(item.icon),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = item.contentDescription,
                            style = MiuixTheme.textStyles.body2,
                            color = contentColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DetailHeroTitle(state: DetailUiState, host: DetailHost, title: String, altTitle: String?, year: Int,
                            widthFraction: Float, color: Color) {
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
    if (logo == null) {
        if (waitExpired) DetailHeroTitleText(title, color)
    } else if (logo.isEmpty()) {
        DetailHeroTitleText(title, color)
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .height(HeroLogoHeight),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = TmdbImages.logoUrl(logo),
                contentDescription = title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun DetailHeroTitleText(title: String, color: Color) {
    Text(
        text = title,
        style = MiuixTheme.textStyles.title2,
        fontWeight = FontWeight.Normal,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun DetailHeroRatingLine(
    rating: String?,
    doubanRating: String?,
    tail: String,
    color: Color,
    tailColor: Color = color,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (rating != null || doubanRating != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (rating != null) {
                    RatingBadge(label = "TMDB", badgeColor = Color(0xFF01B4E4), value = rating, color = color)
                }
                if (doubanRating != null) {
                    RatingBadge(label = "豆", badgeColor = Color(0xFF00B51D), value = doubanRating, color = color) // i18n: keep(豆瓣评分徽标)
                }
            }
        }
        if (tail.isNotEmpty()) {
            Text(
                text = tail,
                style = MiuixTheme.textStyles.body2,
                color = tailColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
fun RatingBadge(label: String, badgeColor: Color, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // 徽标官方 Badge 胶囊形态（全圆角），不再圆角 4 方块。
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(badgeColor)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = label,
                color = Color.White,
                style = MiuixTheme.textStyles.footnote2,
                fontWeight = FontWeight.Normal,
            )
        }
        // 评分值 Medium 为 B 组有意保留（核对后决定），勿回 Normal。
        Text(
            text = value,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            color = color,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun DetailHeroDescription(
    text: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    color: Color,
    flat: Boolean,
    collapsedLines: Int = HeroDescriptionCollapsedLines,
) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.body2,
        // 次级色角色已由调用方给色；alpha 压暗仅 flat 海报态。
        color = if (flat) color.copy(alpha = HeroDescriptionAlpha) else color,
        textAlign = if (flat) TextAlign.Center else TextAlign.Start,
        maxLines = if (expanded) Int.MAX_VALUE else collapsedLines,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth(if (flat) HeroFlatDescriptionWidthFraction else 1f)
            .padding(top = HeroDescriptionSpacing)
            .squircleClip(8.dp)
            .clickable(onClick = onToggle),
    )
}

@Composable
private fun heroCaptionColor(): Color =
    if (LocalThemeConfig.current.isDark(isSystemDarkTheme())) {
        Color.White
    } else {
        Color.Black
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
        PlatformLoadingIndicator()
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

