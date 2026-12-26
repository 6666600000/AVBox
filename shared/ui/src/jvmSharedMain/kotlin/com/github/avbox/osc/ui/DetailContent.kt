package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.FollowReminderSheet
import com.github.avbox.osc.ui.components.PosterSize
import com.github.avbox.osc.ui.components.VodPoster
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.ui.platform.statusBarInsetsIgnoringVisibility
import com.github.avbox.osc.util.FollowDays
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

val HeroScrollFadeDistance = 300.dp

val DetailInlineHeaderHorizontalPadding = 16.dp

val DetailInlineHeaderVerticalPadding = 12.dp

val DetailInlineCardHorizontalMargin = 12.dp

val DetailInlineCardInsidePadding = 16.dp

val DetailInlineCardPosterLeft =
    DetailInlineCardHorizontalMargin + DetailInlineCardInsidePadding

val DetailInlinePosterWidth = 96.dp

val DetailInlinePosterHeight = 144.dp

/** 播放器滑入、头部高度收缩与飞行海报落位共用的归一终点。 */
const val DetailInlineSettleProgress = 0.92f

const val DetailHeroFadeOutProgress = 0.5f

const val DetailHeroImageRetireProgress = 0.12f

private const val DetailHiddenOffsetPx = -20_000

private const val DetailInlineMotionEdgeFraction = 0.1f

fun inlineSettleProgress(progress: Float): Float {
    val t = ((progress - DetailHeroImageRetireProgress) /
        (DetailInlineSettleProgress - DetailHeroImageRetireProgress)).coerceIn(0f, 1f)
    return when {
        t < DetailInlineMotionEdgeFraction -> {
            val u = t / DetailInlineMotionEdgeFraction
            DetailInlineMotionEdgeFraction * u * u * (2f - u)
        }
        t > 1f - DetailInlineMotionEdgeFraction -> {
            val u = (1f - t) / DetailInlineMotionEdgeFraction
            1f - DetailInlineMotionEdgeFraction * u * u * (2f - u)
        }
        else -> t
    }
}

val LocalDetailPlayProgress = staticCompositionLocalOf<() -> Float> { { 0f } }

val LocalDetailHeroImage = staticCompositionLocalOf { "" }

fun heroScrollProgress(firstVisibleIndex: Int, firstVisibleOffset: Int, referencePx: Int): Float = when {
    firstVisibleIndex > 0 -> 1f
    firstVisibleIndex < 0 -> 0f
    referencePx <= 0 -> 0f
    else -> (firstVisibleOffset.toFloat() / referencePx).coerceIn(0f, 1f)
}

/**
 * 详情内容（纯规范版批 3，屏 17/19/25/28）：海报头 +
 * SplitButton + 选集连接组 + 演职员 + 简介 + 分类，
 * 次操作收进官方悬浮工具栏，换源进官方选源底抽屉。
 * 跟随浅/深主题（画布为海报种子色 surface 随主题档，
 * 批 1 取色口径）；旧恒深包装/样式二/玻璃顶栏删净。
 * 小窗播放头部卡与飞行海报转场机制保留，只换形态。
 */
@Composable
internal fun DetailContent(
    state: DetailUiState,
    host: DetailHost,
    listState: LazyListState,
    topInset: Dp = 0.dp,
    inlineInset: Dp = 0.dp,
    canvasColor: Color = Color.Unspecified,
) {
    val info = state.info ?: return
    val currentFlag = info.playFlag
    val episodes = info.seriesMap?.get(currentFlag).orEmpty()
    val playIndex = info.playIndex
    val description = remember(info.des) { removeHtmlTag(info.des) }
    var followScheduleOpen by rememberSaveable { mutableStateOf(false) }
    var tmdbSheetOpen by rememberSaveable(info.name) { mutableStateOf(false) }
    var sourceSheetOpen by rememberSaveable { mutableStateOf(false) }
    val openTmdbMatch = {
        host.onTmdbManualOpen()
        tmdbSheetOpen = true
    }
    val progress = LocalDetailPlayProgress.current
    var heroHeightPx by remember { mutableIntStateOf(0) }
    var inlineHeightPx by remember { mutableIntStateOf(0) }
    val heroActive by remember { derivedStateOf { progress() < DetailHeroFadeOutProgress } }
    val inlinePosterVisible by remember {
        derivedStateOf { progress() >= DetailInlineSettleProgress }
    }
    val scrolledPastHero by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    val canvas = if (canvasColor == Color.Unspecified) {
        MaterialTheme.colorScheme.surface
    } else {
        canvasColor
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvas),
    ) {
        LazyColumn(
            state = listState,
            overscrollEffect = null,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
        ) {
            item(key = "detail_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .headerMorphHeight(progress, inlineInset, { heroHeightPx }, { inlineHeightPx }),
                ) {
                    DetailHero(
                        state = state,
                        host = host,
                        info = info,
                        sourceSheetOpen = sourceSheetOpen,
                        onSourceSheetChange = { sourceSheetOpen = it },
                        rollPaused = state.fullScreen ||
                            state.playMode == DetailPlayMode.Inline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset {
                                if (heroActive) IntOffset.Zero
                                else IntOffset(0, DetailHiddenOffsetPx)
                            }
                            .onSizeChanged {
                                if (it.height > 0 &&
                                    (progress() == 0f || progress() >= 1f || heroHeightPx == 0)
                                ) {
                                    heroHeightPx = it.height
                                }
                            }
                            .graphicsLayer {
                                alpha = (1f - progress() / DetailHeroFadeOutProgress)
                                    .coerceIn(0f, 1f)
                            }
                            .drawWithContent {
                                if (progress() < DetailHeroFadeOutProgress) drawContent()
                            },
                    )
                    DetailInlineHeader(
                        info = info,
                        description = description,
                        posterUrl = LocalDetailHeroImage.current,
                        posterAlpha = if (inlinePosterVisible) 1f else 0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset {
                                val base = inlineInset.toPx().roundToInt()
                                IntOffset(0, if (heroActive) base + DetailHiddenOffsetPx else base)
                            }
                            .onSizeChanged { inlineHeightPx = it.height }
                            .graphicsLayer {
                                alpha = ((progress() - DetailHeroFadeOutProgress) /
                                    (DetailInlineSettleProgress - DetailHeroFadeOutProgress))
                                    .coerceIn(0f, 1f)
                            }
                            .drawWithContent {
                                if (progress() > DetailHeroFadeOutProgress) drawContent()
                            },
                    )
                }
            }
            if (episodes.isNotEmpty()) {
                item(key = "episodes") {
                    EpisodeRow(state, host, info, episodes, playIndex, currentFlag)
                }
            }
            item(key = "cast") {
                TmdbCastSection(state, host, info.name, info.en, info.year)
            }
            item(key = "synopsis") {
                DetailSynopsisSection(state, host, info.name, info.en, info.year, description)
            }
            item(key = "genres") {
                TmdbGenreSection(state, host, info.name, info.en, info.year)
            }
        }

        if (heroActive) {
            val onPoster = !scrolledPastHero
            FilledTonalIconButton(
                onClick = host::onBack,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (onPoster) {
                        MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (onPoster) {
                        DetailPosterContentColor
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                ),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(statusBarInsetsIgnoringVisibility())
                    .padding(start = Md3Spacing.md, top = Md3Spacing.sm + topInset)
                    .graphicsLayer {
                        alpha = (1f - progress() / DetailHeroFadeOutProgress)
                            .coerceIn(0f, 1f)
                    },
            ) {
                Icon(
                    imageVector = Md3Icons.Symbol.Back.toImageVector(),
                    contentDescription = stringResource(Res.string.common_back),
                )
            }
        }

        if (state.playMode == DetailPlayMode.Detail && !state.fullScreen) {
            DetailFloatingToolbar(
                collected = state.collected,
                followed = state.followed,
                onCollect = host::onCollectToggle,
                onFollow = { followScheduleOpen = true },
                onCast = host::onCast,
                onTmdbMatch = openTmdbMatch,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = Md3Spacing.lg),
            )
        }
    }

    if (sourceSheetOpen) {
        DetailSourceSheet(
            state = state,
            info = info,
            host = host,
            onDismiss = { sourceSheetOpen = false },
        )
    }
    if (tmdbSheetOpen) {
        DetailTmdbMatchSheet(
            state = state,
            host = host,
            info = info,
            onDismiss = { tmdbSheetOpen = false },
        )
    }
    if (followScheduleOpen) {
        FollowReminderSheet(
            initialDays = state.followUpdateDays?.let { FollowDays.decode(it) }
                ?.takeIf { it.isNotEmpty() } ?: setOf(0),
            initialHour = state.followUpdateHour,
            onDismissRequest = { followScheduleOpen = false },
            onSave = { days, hour -> host.onFollowSave(days, hour) },
        )
    }
}

private fun Modifier.headerMorphHeight(
    progress: () -> Float,
    inset: Dp,
    heroHeightPx: () -> Int,
    inlineHeightPx: () -> Int,
): Modifier = layout { measurable, constraints ->
    val settle = inlineSettleProgress(progress())
    val childConstraints = Constraints(
        minWidth = 0,
        maxWidth = constraints.maxWidth,
        minHeight = 0,
        maxHeight = Constraints.Infinity,
    )
    val natural = measurable.measure(childConstraints)
    val insetPx = inset.toPx() * settle
    val from = heroHeightPx().takeIf { it > 0 } ?: natural.height
    val to = inlineHeightPx().takeIf { it > 0 } ?: natural.height
    val height = when {
        settle <= 0f -> natural.height
        settle >= 1f -> (inset.toPx() + to).roundToInt()
        else -> (insetPx + from + (to - from) * settle).roundToInt()
    }.coerceAtLeast(0)
    val width = if (constraints.maxWidth == Constraints.Infinity) {
        natural.width
    } else {
        constraints.maxWidth
    }
    layout(width, height) {
        natural.place(0, 0)
    }
}

/** 小窗播放头部卡：官方 Card + 主题角色，跟随浅/深。 */
@Composable
private fun DetailInlineHeader(
    info: VodInfo,
    description: String?,
    posterUrl: String,
    posterAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val meta = listOfNotNull(
        info.note?.trim()?.takeIf { it.isNotEmpty() },
        info.year.takeIf { it > 0 }?.toString(),
        info.area?.trim()?.takeIf { it.isNotEmpty() },
    ).joinToString(" · ")
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = DetailInlineCardHorizontalMargin,
                vertical = Md3Spacing.xs,
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = DetailInlineCardInsidePadding,
                vertical = Md3Spacing.sm,
            ),
            verticalAlignment = Alignment.Top,
        ) {
            VodPoster(
                name = info.name,
                pic = posterUrl.ifEmpty { info.pic },
                year = info.year,
                altName = info.en,
                size = PosterSize.THUMB,
                modifier = Modifier
                    .width(DetailInlinePosterWidth)
                    .height(DetailInlinePosterHeight)
                    .graphicsLayer { alpha = posterAlpha }
                    .clip(MaterialTheme.shapes.medium),
            )
            Spacer(Modifier.width(Md3Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = info.name ?: "TVBox",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (meta.isNotEmpty()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = Md3Spacing.xs),
                    )
                }
                if (!description.isNullOrEmpty()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = Md3Spacing.sm),
                    )
                }
            }
        }
    }
}
