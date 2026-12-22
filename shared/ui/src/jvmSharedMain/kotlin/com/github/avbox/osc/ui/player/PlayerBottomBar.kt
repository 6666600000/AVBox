package com.github.avbox.osc.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.ui.components.motionFastSpatialSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.platform.ParseListSource
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.util.PlayerTime.stringForTime
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassShape
import androidx.compose.ui.draw.clip

private const val SEEK_MAX = 1000

private const val SEEK_STEP_MS = 10_000L

private val PreviewPlayPauseBox = 40.dp

private const val SEEK_TRACK_DIM = 8f

private const val SEEK_THUMB_DIM = 10f

private const val SEEK_THUMB_ACTIVE_DIM = 16f

@Composable
fun PlayerBottomBar(
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
    showCast: Boolean = true,
) {
    val edge = playerEdgePadding()
    val portraitActions = !screenOrientationLandscape()
    val bottomPad = if (state.previewMode) {
        (16.dp + playerDim(PlayerDims.VS_30) / 2 - PreviewPlayPauseBox / 2).coerceAtLeast(0.dp)
    } else {
        6.dp
    }
    Column(
        modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.5f to Color.Black.copy(alpha = 0.35f),
                    1f to Color.Black.copy(alpha = 0.7f),
                )
            )
            .padding(start = edge, end = edge, top = 10.dp, bottom = bottomPad)
    ) {
        if (!state.previewMode && !state.inlineMode) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                if (state.netSpeedTopRightVisible && state.netSpeedTopRight.isNotBlank()) {
                    PlayerInfoPill(modifier = Modifier.align(Alignment.CenterEnd)) {
                        Text(
                            text = state.netSpeedTopRight,
                            color = Color.White,
                            style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (portraitActions && !state.inlineMode) {
            PlayerActionIcons(
                actions = actions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                size = if (state.previewMode) TopBarActionSize else playerDim(PlayerDims.VS_70),
                iconSize = if (state.previewMode) TopBarActionIconSize else playerDim(PlayerDims.VS_40),
                spread = true,
                showCast = showCast,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                end = when {
                    state.previewMode -> 44.dp
                    state.inlineMode -> TopBarActionSize + playerDim(PlayerDims.VS_10)
                    else -> 0.dp
                },
            ),
        ) {
            if (state.previewMode || state.inlineMode) {
                PreviewPlayPauseButton(state, actions)
            }

            if (state.previewMode || !state.inlineMode) {
                CurrentTimeText(state)
            }
            PlayerSeekRow(
                state = state,
                actions = actions,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
            )
            if (state.previewMode || !state.inlineMode) {
                Text(
                    text = stringForTime(state.duration),
                    color = Color.White,
                    style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = Modifier.widthIn(min = 48.dp),
                )
            }
            if (state.inlineMode) {
                Text(
                    text = stringForTime(state.seekPreviewOrPosition) + " / " + stringForTime(state.duration),
                    color = Color.White,
                    style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = Modifier.padding(start = playerDim(PlayerDims.VS_10)),
                )
            }
        }

        if (!state.previewMode && !state.inlineMode) {
            PlayerActionRow(
                state = state,
                actions = actions,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        if (state.showParseRow && !state.previewMode && !state.inlineMode) {
            val parseList = remember(state.parseListVersion) { ParseListSource.provider() }
            val parseRowState = rememberLazyListState()
            Row(
                Modifier.padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.player_menu_parse),
                    color = Color.White,
                    style = playerTextStyle(PlayerDims.TS_20),
                    maxLines = 1,
                    modifier = Modifier.padding(end = playerDim(PlayerDims.VS_10)),
                )
                LazyRow(
                    state = parseRowState,
                    modifier = Modifier.mouseDragScroll(parseRowState),
                    horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_5)),
                ) {
                    items(parseList.size) { index ->
                        val item = parseList[index]
                        PlayerMenuButton(
                            item.name.orEmpty(),
                            onClick = { actions.onParseSelected(index) },
                            textColor = if (item.isDefault) rememberPlayerDarkColors().primary else Color.White,
                            textSizeMm = PlayerDims.TS_20,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerActionRow(
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
) {
    val actionBox = playerDim(PlayerDims.VS_70)
    val actionIcon = playerDim(PlayerDims.VS_40)
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerTransportRow(state = state, actions = actions, modifier = Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_12)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpeedButton(state = state, actions = actions, box = actionBox)
            TransportButton(
                icon = PlayerIcon.Episodes,
                textLabel = stringResource(Res.string.detail_episodes),
                contentDescription = stringResource(Res.string.detail_episodes),
                box = actionBox,
                iconSize = actionIcon,
                onClick = actions::onEpisodeClicked,
            )
            TransportButton(
                icon = PlayerIcon.Params,
                textLabel = stringResource(Res.string.player_text_params),
                contentDescription = stringResource(Res.string.player_menu_more),
                box = actionBox,
                iconSize = actionIcon,
                onClick = actions::onParamsClicked,
            )
        }
    }
}

private const val TRANSPORT_COUNT = 5

const val TRANSPORT_PLAY_PAUSE_TAG = "playerTransportPlayPause"

@Composable
private fun PlayerTransportRow(
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
) {
    val gap = playerDim(PlayerDims.VS_12)
    val preferred = playerDim(PlayerDims.VS_70)
    BoxWithConstraints(modifier) {
        val box = minOf(preferred, (maxWidth - gap * (TRANSPORT_COUNT - 1)) / TRANSPORT_COUNT)
            .coerceAtLeast(1.dp)
        val sideIcon = minOf(playerDim(PlayerDims.VS_40), box)
        val playing = state.playbackActive
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransportButton(
                icon = PlayerIcon.Replay10,
                contentDescription = stringResource(Res.string.player_seek_back),
                box = box,
                iconSize = sideIcon,
                onClick = { actions.onSeekRelative(-SEEK_STEP_MS) },
            )
            TransportButton(
                icon = if (playing) PlayerIcon.Pause else PlayerIcon.Play,
                contentDescription = stringResource(if (playing) Res.string.common_pause else Res.string.common_play),
                box = box,
                iconSize = sideIcon,
                testTag = TRANSPORT_PLAY_PAUSE_TAG,
                onClick = actions::onPlayPauseClicked,
            )
            TransportButton(
                icon = PlayerIcon.Forward10,
                contentDescription = stringResource(Res.string.player_seek_forward),
                box = box,
                iconSize = sideIcon,
                onClick = { actions.onSeekRelative(SEEK_STEP_MS) },
            )
            TransportButton(
                icon = PlayerIcon.Prev,
                contentDescription = stringResource(Res.string.player_prev_episode),
                box = box,
                iconSize = sideIcon,
                onClick = actions::onPreClicked,
            )
            TransportButton(
                icon = PlayerIcon.Next,
                contentDescription = stringResource(Res.string.player_next_episode),
                box = box,
                iconSize = sideIcon,
                onClick = actions::onNextClicked,
            )
        }
    }
}

@Composable
private fun TransportButton(
    icon: PlayerIcon,
    textLabel: String? = null,
    contentDescription: String,
    box: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    val iconSet = LocalPlayerIconSet.current
    Box(
        Modifier.size(box),
        contentAlignment = Alignment.Center,
    ) {
        if (iconSet == PlayerIconSet.Text && textLabel != null) {
            Text(
                text = textLabel,
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                modifier = Modifier.playerPressEffect(onTap = onClick),
            )
        } else Image(
            painter = painterResource(iconSet.iconRes(icon)),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(iconSize)
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
                .playerPressEffect(onTap = onClick),
        )
    }
}


private val SpeedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f)

private fun speedLabel(value: Float): String =
    if (value == value.toInt().toFloat()) "${value.toInt()}.0x" else "${value}x"

@Composable
private fun SpeedButton(state: PlayerUiState, actions: PlayerActions, box: Dp) {
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(state.controlsVisible) {
        if (!state.controlsVisible) open = false
    }
    val density = LocalDensity.current
    Box(Modifier.size(box), contentAlignment = Alignment.Center) {
        if (open && state.controlsVisible) {
            Popup(
                alignment = Alignment.BottomCenter,
                offset = IntOffset(0, with(density) { -box.roundToPx() }),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                val darkColors = rememberPlayerDarkColors()
                // 倍速面板玻璃：官方 popup 档——material/stroke 经
                // GlassPopupDefaults dynamic 染色/Small 描边、style
                // 固定 GlassDefaults.Style；整面包 PlayerDarkTheme
                // 使 material 恒深色（浅色主题下白字仍可读），
                // backdrop 恒 null 不采样视频。
                PlayerDarkTheme {
                Column(
                    modifier = Modifier
                        .width(playerDim(90f))
                        .glassPanel(
                            backdrop = null,
                            shape = GlassShape(24.dp),
                            style = GlassDefaults.Style,
                            alpha = 1f,
                            material = GlassPopupDefaults.material(),
                            stroke = GlassPopupDefaults.stroke(),
                            shading = false,
                            fallback = Modifier
                                .clip(GlassShape(24.dp))
                                .background(darkColors.surfaceContainer),
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SpeedOptions.forEach { option ->
                        val selected = option == state.playbackSpeed
                        Text(
                            text = speedLabel(option),
                            color = if (selected) darkColors.primary else darkColors.onSurface,
                            style = playerTextStyle(PlayerDims.TS_20),
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .playerPressEffect(onTap = {
                                    actions.onSpeedSelected(option)
                                    open = false
                                })
                                .padding(vertical = 8.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                }
            }
        }
        Text(
            text = speedLabel(state.playbackSpeed),
            color = Color.White,
            style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            modifier = Modifier.playerPressEffect(onTap = { open = !open }),
        )
    }
}

// 信息胶囊玻璃：官方 bar 档（同 HintPill）——material 经
// GlassNavigationBarDefaults.material dynamic 染色、style 固定
// GlassDefaults.Style、Small 描边；整面包 PlayerDarkTheme 使
// material 恒深色保白字可读，backdrop 恒 null 不采样视频。
@Composable
private fun PlayerInfoPill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val darkColors = rememberPlayerDarkColors()
    PlayerDarkTheme {
        Row(
            modifier
                .glassPanel(
                    backdrop = null,
                    shape = GlassShape(999.dp),
                    style = GlassDefaults.Style,
                    alpha = 1f,
                    material = GlassNavigationBarDefaults.material(),
                    stroke = GlassEdgeStrokes.SmallDark,
                    shading = false,
                    fallback = Modifier
                        .clip(GlassShape(999.dp))
                        .background(darkColors.surfaceContainer),
                )
                .padding(
                    horizontal = playerDim(PlayerDims.VS_10),
                    vertical = playerDim(PlayerDims.VS_5),
                ),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun CurrentTimeText(state: PlayerUiState, modifier: Modifier = Modifier) {
    Text(
        text = stringForTime(state.seekPreviewOrPosition),
        color = Color.White,
        style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
        maxLines = 1,
        textAlign = TextAlign.End,
        modifier = modifier.widthIn(min = 48.dp),
    )
}

@Composable
private fun PreviewPlayPauseButton(state: PlayerUiState, actions: PlayerActions) {
    val playing = state.playbackActive
    Box(
        modifier = Modifier.size(PreviewPlayPauseBox),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(
                LocalPlayerIconSet.current.iconRes(if (playing) PlayerIcon.Pause else PlayerIcon.Play)
            ),
            contentDescription = stringResource(if (playing) Res.string.common_pause else Res.string.common_play),
            colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.9f)),
            modifier = Modifier
                .size(22.dp)
                .playerPressEffect(onTap = actions::onPlayPauseClicked),
        )
    }
}

@Composable
private fun PlayerSeekRow(
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier,
) {
    var draggingLocal by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableStateOf(0f) }

    val thumbActive = draggingLocal || state.dragging
    val density = LocalDensity.current
    val trackHeightDp = playerDim(SEEK_TRACK_DIM)
    val thumbNormalDp = playerDim(SEEK_THUMB_DIM)
    val thumbActiveDp = playerDim(SEEK_THUMB_ACTIVE_DIM)
    val thumbRadiusDp = animateFloatAsState(
        targetValue = if (thumbActive) thumbActiveDp.value else thumbNormalDp.value,
        animationSpec = motionFastSpatialSpec<Float>(),
        label = "seekThumbRadius",
    ).value
    val thumbRadiusPx = with(density) { thumbRadiusDp.dp.toPx() }

    var seekModifier = modifier
        .height(playerDim(PlayerDims.VS_30))
        .onGloballyPositioned { coordinates ->
            state.updateSeekBarBounds(
                coordinates.positionInRoot().x,
                coordinates.size.width.toFloat(),
                if (state.controlsVisible) coordinates.positionInRoot().y else 0f,
            )
        }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.type == PointerEventType.Scroll && state.duration > 0) {
                        val delta = event.changes.firstOrNull()?.scrollDelta ?: continue
                        val dir = when {
                            delta.y != 0f -> if (delta.y > 0) 1 else -1
                            delta.x != 0f -> if (delta.x > 0) 1 else -1
                            else -> continue
                        }
                        actions.onSeekStep(dir)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        }
        .pointerInput(Unit) {
            detectTapGestures { offset ->
                if (state.duration <= 0) return@detectTapGestures
                val target = (offset.x / size.width * SEEK_MAX).coerceIn(0f, SEEK_MAX.toFloat())
                actions.onSeekStarted()
                actions.onSeekPreview(target)
                actions.onSeekFinished(target)
            }
        }
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragStart = { offset ->
                    if (state.duration > 0) {
                        actions.onSeekStarted()
                        draggingLocal = true
                        dragProgress = (offset.x / size.width * SEEK_MAX).coerceIn(0f, SEEK_MAX.toFloat())
                        actions.onSeekPreview(dragProgress)
                    }
                },
                onDragEnd = {
                    if (draggingLocal) {
                        actions.onSeekFinished(dragProgress)
                    }
                    draggingLocal = false
                },
                onDragCancel = {
                    if (draggingLocal) {
                        actions.onSeekCancelled()
                    }
                    draggingLocal = false
                },
            ) { change, dragAmount ->
                if (draggingLocal) {
                    dragProgress = (dragProgress + dragAmount / size.width * SEEK_MAX)
                        .coerceIn(0f, SEEK_MAX.toFloat())
                    actions.onSeekPreview(dragProgress)
                    change.consume()
                }
            }
        }

    Canvas(seekModifier) {
        val progress: Float = when {
            draggingLocal -> dragProgress
            state.dragging && state.duration > 0 ->
                state.seekPreviewPositionMs.toFloat() / state.duration * SEEK_MAX
            state.duration > 0 -> state.position.toFloat() / state.duration * SEEK_MAX
            else -> 0f
        }
        val buffered: Float =
            if (state.duration > 0) state.bufferedPercent / 100f * SEEK_MAX else 0f
        val trackHeight = trackHeightDp.toPx()
        val centerY = size.height / 2
        drawRect(
            color = Color(0x4DFFFFFF),
            topLeft = Offset(0f, centerY - trackHeight / 2),
            size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
        )
        if (buffered > 0f) {
            drawRect(
                color = Color(0x66FFFFFF),
                topLeft = Offset(0f, centerY - trackHeight / 2),
                size = androidx.compose.ui.geometry.Size(size.width * (buffered / SEEK_MAX), trackHeight),
                )
        }
        if (state.duration > 0) {
            val tickHalfHeight = trackHeight * 0.65f
            listOf(0f, size.width).forEach { tickX ->
                drawLine(
                    color = Color.White,
                    start = Offset(tickX, centerY - tickHalfHeight),
                    end = Offset(tickX, centerY + tickHalfHeight),
                    strokeWidth = 2.dp.toPx(),
                )
            }
            state.introSkip.segments.forEach { segment ->
                val tickPositions = if (segment.kind == SkipSegmentKind.INTRO) {
                    listOf(segment.startMs, segment.endMs)
                } else {
                    listOf(segment.startMs)
                }
                tickPositions.forEach { tickMs ->
                    val tickX = size.width * (tickMs.toFloat() / state.duration)
                    drawLine(
                        color = Color.White,
                        start = Offset(tickX, centerY - tickHalfHeight),
                        end = Offset(tickX, centerY + tickHalfHeight),
                        strokeWidth = 2.dp.toPx(),
                    )
                }
            }
        }
        if (progress > 0f) {
            drawRect(
                color = Color.White.copy(alpha = 0.95f),
                topLeft = Offset(0f, centerY - trackHeight / 2),
                size = androidx.compose.ui.geometry.Size(size.width * (progress / SEEK_MAX), trackHeight),
                )
        }
    }
}

