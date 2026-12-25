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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
import androidx.compose.ui.unit.sp
import coil3.Image
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AnchoredMenu
import com.github.avbox.osc.ui.components.HeroImageSizes
import com.github.avbox.osc.ui.components.ImagePalette
import com.github.avbox.osc.ui.components.PosterSize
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
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3glass.GlassPopupItem
import com.github.avbox.osc.ui.md3glass.GlassPopupSizing
import com.github.avbox.osc.ui.platform.PlatformStartedEffect
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.osc.ui.theme.ConstantDarkTheme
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
import com.github.avbox.osc.ui.md3.VariableSymbol
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.IconButtonDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.squircleClip
import com.github.avbox.osc.ui.md3.squircleBorder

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
    onPlay: () -> Unit,
    onCollect: () -> Unit,
    state: DetailUiState,
    host: DetailHost,
    rollPaused: Boolean = false,
    modifier: Modifier = Modifier,
    canvasColor: Color = Color.Black,
    scrollProgress: () -> Float = { 0f },
    onTmdbMatch: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val playProgress = LocalDetailPlayProgress.current
    // 顶栏/面板玻璃采样页级 PosterBackdrop 录制层（DetailScreen
    // 注入 LocalGlassBackdrop）；不在此录制海报层——海报的 DstIn
    // 渐隐离屏层会让录制结果为黑，顶栏控件成黑块。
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
                    // 海报层底边 alpha 渐隐（下方 DstIn）：hero 在列表里
                    // 滚动、页级 backdrop 固定，两层在 hero 底边相接处
                    // 颜色不可能处处相等，硬边即背景分层接缝。渐隐让
                    // 海报溶入 backdrop，任意滚动位置都无硬边。
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    if (playProgress() <= DetailHeroImageRetireProgress) {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0f to Color.White,
                                0.78f to Color.White,
                                1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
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
                            0.52f to canvasColor.copy(alpha = 0.28f),
                            0.74f to canvasColor.copy(alpha = 0.82f),
                            0.90f to canvasColor.copy(alpha = 0.96f),
                            1f to canvasColor,
                        ),
                    ),
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 加强版评分 cookie 章 r36（72dp）：标题上方左对齐，
            // 选中浅容器面；评分不再重复进元信息胶囊行。
            val heroRating = ratingText ?: doubanRating
            if (!heroRating.isNullOrBlank()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CookieBadge(
                        size = 72.dp,
                        containerColor = Md3Theme.colorScheme.primaryContainer,
                        modifier = Modifier.align(Alignment.CenterStart),
                    ) {
                        Text(
                            text = heroRating,
                            style = Md3Theme.textStyles.title4,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Md3Theme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            DetailHeroTitle(
                state = state,
                host = host,
                title = title,
                altTitle = altTitle,
                year = year,
                widthFraction = 0.54f,
                color = Color.White,
                logoHeight = 56.dp,
            )
            ImmersiveMetaCapsules(
                year = year,
                rating = null,
                episodeCount = detail?.episodeCount?.takeIf { it > 0 }
                    ?: state.info?.seriesMap?.values?.maxOfOrNull { it.size }
                    ?: 0,
                status = detail?.status.orEmpty(),
                note = note,
                modifier = Modifier.padding(top = 8.dp),
            )
            val genreLine = detail?.genres.orEmpty().joinToString(MetaSeparator).ifEmpty { types }
            if (genreLine.isNotEmpty()) {
                Text(
                    text = genreLine,
                    style = Md3Theme.textStyles.body2,
                    fontSize = 13.sp,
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
                modifier = Modifier.padding(top = 12.dp),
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
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        capsules.forEach { label ->
            Box(
                modifier = Modifier
                    // 元信息胶囊接柔光玻璃+Regular 阴影（采样页级
                    // 海报 backdrop；无模糊回退深灰、白字可读）。
                    .glassTopBarSurface(RoundedCornerShape(7.dp), Color(0xFF26262A), forceDark = true)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = label,
                    style = Md3Theme.textStyles.body2,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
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
    var lineMenuOpen by rememberSaveable { mutableStateOf(false) }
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
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1.95f)
                .height(42.dp)
                // 立即播放胶囊接柔光玻璃+Regular 阴影（同元信息）。
                .glassTopBarSurface(CircleShape, Color(0xFF26262A), forceDark = true)
                .clickable(onClick = onPlay)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            // 参考图实心三角：Symbol.Play 为描边三角，改用既有实心播放字形。
            Icon(
                painter = painterResource(Res.drawable.player_ic_play),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = continueLabel,
                style = Md3Theme.textStyles.title4,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(modifier = Modifier.weight(1f)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                // 线路胶囊接柔光玻璃+Regular 阴影（同播放胶囊）。
                .glassTopBarSurface(CircleShape, Color(0xFF26262A), forceDark = true)
                .clickable {
                    if (!info?.seriesFlags.isNullOrEmpty()) {
                        lineMenuOpen = true
                    } else {
                        PlatformToast.show(noLineText)
                    }
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = info?.playFlag.orEmpty().ifEmpty { stringResource(Res.string.detail_line) },
                style = Md3Theme.textStyles.title4,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (episodes.isNotEmpty()) {
                Text(
                    text = " (${episodes.size})",
                    style = Md3Theme.textStyles.title4,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(4.dp))
            // 详情线路胶囊照参考图保留下拉 ∨（其他页面胶囊箭头仍去除）。
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.ExpandMore2),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
        // 线路小弹窗锚点对齐胶囊底末角、面板右缘对齐胶囊右缘，
        // 锚点下移 8dp（AnchoredMenu 默认）不压胶囊。
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            LineSwitchMenu(
                expanded = lineMenuOpen,
                info = info,
                onSelect = onLineClick,
                onDismiss = { lineMenuOpen = false },
                forceDark = true,
            )
        }
        }
    }
}

@Composable
internal fun DetailHeroTopActions(
    onBack: () -> Unit,
    fallbackColor: Color,
    topInset: Dp = 0.dp,
    immersive: Boolean = false,
    collected: Boolean = false,
    followed: Boolean = false,
    onTmdbMatch: () -> Unit = {},
    onFollow: () -> Unit = {},
    onCollect: () -> Unit = {},
) {
    // 沉浸式恒白字压海报/深色画布；flat 跟随主题。
    val actionTint = if (immersive) Color.White else Md3Theme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
            .padding(start = 16.dp, end = 16.dp, top = 6.dp + topInset, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TopBarActionBox(
            icon = Md3Icons.Symbol.ChevronBackward,
            contentDescription = stringResource(Res.string.common_back),
            onClick = onBack,
            tint = actionTint,
            fallbackColor = if (immersive) Color.Black.copy(alpha = 0.32f) else fallbackColor,
            // 详情顶栏固定层（DetailContent 页级 overlay，不随列表
            // 滚动）：按钮官方 44dp 档不变，字形 20dp 与右上动作
            // 胶囊图标同大（用户 2026-12-24 定，偏离官方 28dp）。
            size = 44.dp,
            iconSize = 20.dp,
            forceDark = immersive,
        )
        Spacer(Modifier.weight(1f))
        if (immersive) {
            // 参考图右上动作胶囊：手动匹配 / 追更 / 收藏，玻璃采样
            // DetailContent 注入的滚动内容录制层，无模糊时深色半透明回退。
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .glassTopBarSurface(continuousCapsule(), Color.Black.copy(alpha = 0.32f), forceDark = true)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTmdbMatch),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Cut),
                        contentDescription = stringResource(Res.string.detail_tmdb_manual_match),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onFollow),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(
                            // 全实心：选中靠下方 primary 色区分，不靠线框/实心切换
                            Md3Icons.Symbol.BookmarkSelected,
                        ),
                        contentDescription = stringResource(Res.string.tab_following),
                        tint = if (followed) Md3Theme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCollect),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(
                            Md3Icons.Symbol.FavoritesFill, // 全实心，选中靠 primary 色
                        ),
                        contentDescription = stringResource(
                            if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                        ),
                        tint = if (collected) Md3Theme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(20.dp),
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
    captionColor: Color,
    info: VodInfo?,
    onLineClick: (String) -> Unit,
    flat: Boolean = false,
    card: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var lineMenuOpen by rememberSaveable { mutableStateOf(false) }
    val darkTheme = LocalThemeConfig.current.isDark(isSystemDarkTheme()) || flat
    val heroSeed = LocalDetailSeed.current ?: Md3Theme.colorScheme.primary.toArgb()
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
                    Md3Theme.colorScheme.onSurfaceVariantSummary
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
                    Md3Theme.colorScheme.onSurfaceVariantSummary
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
            Md3Theme.colorScheme.surfaceContainerHigh
        } else {
            expressiveScheme.secondary
        }
        val circleTint = if (card) {
            Md3Theme.colorScheme.onSurface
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
                Box {
                    HeroCircleButton(
                        icon = Md3Icons.Symbol.ConnectionSpeed,
                        contentDescription = stringResource(Res.string.detail_line),
                        tint = circleTint,
                        shape = CircleShape,
                        onClick = {
                            if (hasLines) {
                                lineMenuOpen = true
                            } else {
                                PlatformToast.show(noLineText)
                            }
                        },
                        containerColor = circleContainer,
                    )
                    Box(modifier = Modifier.align(Alignment.BottomStart)) {
                        LineSwitchMenu(
                            expanded = lineMenuOpen,
                            info = info,
                            onSelect = onLineClick,
                            onDismiss = { lineMenuOpen = false },
                            horizontalAlignment = Alignment.Start,
                        )
                    }
                }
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
                    painter = rememberSymbolPainter(Md3Icons.Symbol.Play),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Md3Theme.colorScheme.onPrimary),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.common_play),
                    style = Md3Theme.textStyles.button,
                    color = Md3Theme.colorScheme.onPrimary,
                )
            }
            HeroCircleButton(
                icon = Md3Icons.Symbol.BookmarkSelected, // 全实心，选中靠 tint/容器色
                contentDescription = stringResource(
                    if (collected) Res.string.detail_uncollect else Res.string.detail_collect,
                ),
                tint = when {
                    card && collected -> Md3Theme.colorScheme.primary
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
                Box {
                    HeroCircleButton(
                        icon = Md3Icons.Symbol.ConnectionSpeed,
                        contentDescription = stringResource(Res.string.detail_line),
                        tint = circleTint,
                        shape = CircleShape,
                        onClick = {
                            if (hasLines) {
                                lineMenuOpen = true
                            } else {
                                PlatformToast.show(noLineText)
                            }
                        },
                        containerColor = circleContainer,
                    )
                    Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                        LineSwitchMenu(
                            expanded = lineMenuOpen,
                            info = info,
                            onSelect = onLineClick,
                            onDismiss = { lineMenuOpen = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCircleButton(
    icon: VariableSymbol,
    contentDescription: String,
    tint: Color,
    shape: Shape,
    onClick: () -> Unit,
    containerColor: Color = Md3Theme.colorScheme.secondary,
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

/**
 * 线路选择锚定小弹窗（用户 2026-12-24 定，替原底抽屉两列卡网格）：
 * 同首页配置小弹窗形态——官方 AnchoredMenu/GlassPopup、固定宽
 * 260dp（官方档 200-288 内登记取舍）、官方 GlassPopupItem 双行
 * （线路名 + 共 N 个视频副行）、当前线路勾选、锚点下移 8dp
 * （AnchoredMenu 默认）不压触发胶囊/圆钮；点选切换并关闭，
 * 点当前只关闭。线路多时官方 maxHeight 416dp 内滚动。
 * 样式二线路为页内内联 chips（保留例外），不走此弹窗。
 */
@Composable
private fun LineSwitchMenu(
    expanded: Boolean,
    info: VodInfo?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    horizontalAlignment: Alignment.Horizontal = Alignment.End,
    // 沉浸式详情恒深色面：弹窗经 themeWrapper 恒深色档与胶囊
    // 同语言；flat/白卡跟随应用主题（同配置弹窗）。
    forceDark: Boolean = false,
) {
    val lines = info?.seriesFlags.orEmpty()
    AnchoredMenu(
        expanded = expanded && lines.isNotEmpty(),
        onDismissRequest = onDismiss,
        sizing = GlassPopupSizing(),
        horizontalAlignment = horizontalAlignment,
        themeWrapper = if (forceDark) {
            { content -> ConstantDarkTheme(content) }
        } else {
            null
        },
    ) {
        Column(modifier = Modifier.widthIn(max = 260.dp)) {
            lines.forEachIndexed { index, flag ->
                val name = flag.name.orEmpty()
                GlassPopupItem(
                    text = name,
                    summary = stringResource(
                        Res.string.detail_line_video_count,
                        info?.seriesMap?.get(name)?.size ?: 0,
                    ),
                    selected = name == info?.playFlag,
                    position = com.github.avbox.osc.ui.md3host.Md3MenuDefaults
                        .itemPosition(index, lines.size),
                    onClick = {
                        onDismiss()
                        if (name != info?.playFlag) onSelect(name)
                    },
                )
            }
        }
    }
}

val LocalDetailSeed = staticCompositionLocalOf<Int?> { null }

@Composable
internal fun DetailHeroTitle(state: DetailUiState, host: DetailHost, title: String, altTitle: String?, year: Int,
                            widthFraction: Float, color: Color, logoHeight: Dp = HeroLogoHeight) {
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
                .height(logoHeight),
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
        style = Md3Theme.textStyles.title1,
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
                style = Md3Theme.textStyles.body2,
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
                style = Md3Theme.textStyles.footnote2,
                fontWeight = FontWeight.Normal,
            )
        }
        // 评分值 Medium 为 B 组有意保留（核对后决定），勿回 Normal。
        Text(
            text = value,
            style = Md3Theme.textStyles.body2,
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
        style = Md3Theme.textStyles.body2,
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
        CircularProgressIndicator()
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

