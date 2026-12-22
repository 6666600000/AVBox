package com.github.avbox.osc.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val SEEK_MAX = 1000

private const val SEEK_STEP_MS = 10_000L

private val PreviewPlayPauseBox = 40.dp

// MD3 Slider 形态（设计单位）：粗轨道 + 纵向 pill thumb + stop indicator。
// 真 Slider 的 press 跳变不发 onValueChange、drag cancel 仍发 finished，
// 承载不了既有拖拽预览/取消语义，故自绘同形态、手势逻辑原样保留。
private const val SEEK_TRACK_DIM = 8f

private const val SEEK_THUMB_WIDTH_DIM = 5f

private const val SEEK_THUMB_HEIGHT_DIM = 26f

private const val SEEK_THUMB_ACTIVE_HEIGHT_DIM = 30f

private const val SEEK_THUMB_GAP_DIM = 6f

private const val SEEK_STOP_DOT_DIM = 5f

@Composable
fun PlayerBottomBar(
    state: PlayerUiState,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
    showCast: Boolean = true,
) {
    PlayerDarkTheme {
        val fullscreen = !state.previewMode && !state.inlineMode
        if (fullscreen) {
            // 悬浮深色面板：surfaceContainer 半透明 + shapes.extraLarge(28dp)。
            val scheme = MaterialTheme.colorScheme
            val edge = playerEdgePadding()
            Box(
                modifier
                    .fillMaxWidth()
                    .padding(
                        start = edge,
                        end = edge,
                        bottom = playerDim(PlayerDims.VS_15),
                    )
                    .background(
                        scheme.surfaceContainer.copy(alpha = 0.86f),
                        MaterialTheme.shapes.extraLarge,
                    )
                    .border(
                        1.dp,
                        scheme.outlineVariant.copy(alpha = 0.4f),
                        MaterialTheme.shapes.extraLarge,
                    )
                    .padding(
                        horizontal = playerDim(PlayerDims.VS_24),
                        vertical = playerDim(PlayerDims.VS_12),
                    ),
            ) {
                PlayerBottomBarContent(state, actions, showCast, fullscreen = true)
            }
        } else {
            val edge = playerEdgePadding()
            val bottomPad = if (state.previewMode) {
                (16.dp + playerDim(PlayerDims.VS_30) / 2 - PreviewPlayPauseBox / 2)
                    .coerceAtLeast(0.dp)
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
                PlayerBottomBarContent(state, actions, showCast, fullscreen = false)
            }
        }
    }
}

@Composable
private fun PlayerBottomBarContent(
    state: PlayerUiState,
    actions: PlayerActions,
    showCast: Boolean,
    fullscreen: Boolean,
) {
    val portraitActions = !screenOrientationLandscape()
    val netSpeedInline = fullscreen && !portraitActions &&
        state.netSpeedTopRightVisible && state.netSpeedTopRight.isNotBlank()
    Column(Modifier.fillMaxWidth()) {
        if (fullscreen && !netSpeedInline) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                if (state.netSpeedTopRightVisible && state.netSpeedTopRight.isNotBlank()) {
                    PlayerInfoPill(modifier = Modifier.align(Alignment.CenterEnd)) {
                        Text(
                            text = state.netSpeedTopRight,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = playerTypeStyle(
                                MaterialTheme.typography.labelLarge,
                                PlayerDims.TS_20,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (portraitActions && !state.inlineMode) {
            PlayerActionIcons(
                actions = actions,
                danmuOpen = state.danmuOpen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                size = if (state.previewMode) TopBarActionSize else playerDim(PlayerDims.VS_70),
                iconSize = if (state.previewMode) {
                    TopBarActionIconSize
                } else {
                    playerDim(PlayerDims.VS_40)
                },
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
                    color = MaterialTheme.colorScheme.onSurface,
                    style = playerTypeStyle(
                        MaterialTheme.typography.labelLarge,
                        PlayerDims.TS_20,
                    ),
                    maxLines = 1,
                    modifier = Modifier.widthIn(min = 48.dp),
                )
            }
            if (state.inlineMode) {
                Text(
                    text = stringForTime(state.seekPreviewOrPosition) +
                        " / " + stringForTime(state.duration),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = playerTypeStyle(
                        MaterialTheme.typography.labelLarge,
                        PlayerDims.TS_20,
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(start = playerDim(PlayerDims.VS_10)),
                )
            }
        }

        if (fullscreen) {
            PlayerActionRow(
                state = state,
                actions = actions,
                netSpeedInline = netSpeedInline,
                portrait = portraitActions,
                modifier = Modifier.padding(top = playerDim(PlayerDims.VS_5)),
            )
        }

        if (state.showParseRow && fullscreen) {
            val parseList = remember(state.parseListVersion) { ParseListSource.provider() }
            val parseRowState = rememberLazyListState()
            Row(
                Modifier.padding(top = playerDim(PlayerDims.VS_10)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.player_menu_parse),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = playerTypeStyle(
                        MaterialTheme.typography.bodyLarge,
                        PlayerDims.TS_20,
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(end = playerDim(PlayerDims.VS_10)),
                )
                LazyRow(
                    state = parseRowState,
                    modifier = Modifier.mouseDragScroll(parseRowState),
                    horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_8)),
                ) {
                    items(parseList.size) { index ->
                        val item = parseList[index]
                        SheetFilterChip(
                            text = item.name.orEmpty(),
                            selected = item.isDefault,
                            onClick = { actions.onParseSelected(index) },
                            contentPadding = playerDim(PlayerDims.VS_12),
                        )
                    }
                }
            }
        }
    }
}

const val OVERLAY_PILL_ALPHA = 0.2f

@Composable
private fun PlayerActionRow(
    state: PlayerUiState,
    actions: PlayerActions,
    netSpeedInline: Boolean,
    portrait: Boolean,
    modifier: Modifier = Modifier,
) {
    val actionBox = playerDim(PlayerDims.VS_70)
    val actionIcon = playerDim(PlayerDims.VS_30)
    if (portrait) {
        // 竖屏宽度不足以同行放传输钮 + 三个 Chip，分两行避免传输钮被挤小。
        Column(modifier.fillMaxWidth()) {
            PlayerTransportRow(state = state, actions = actions, modifier = Modifier.fillMaxWidth())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = playerDim(PlayerDims.VS_5)),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SpeedButton(state = state, actions = actions, box = actionBox)
                Box(Modifier.width(playerDim(PlayerDims.VS_12)))
                ActionChip(
                    icon = PlayerIcon.Episodes,
                    label = stringResource(Res.string.detail_episodes),
                    contentDescription = stringResource(Res.string.detail_episodes),
                    iconSize = actionIcon,
                    onClick = actions::onEpisodeClicked,
                )
                Box(Modifier.width(playerDim(PlayerDims.VS_12)))
                ActionChip(
                    icon = PlayerIcon.Params,
                    label = stringResource(Res.string.player_text_params),
                    contentDescription = stringResource(Res.string.player_menu_more),
                    iconSize = actionIcon,
                    onClick = actions::onParamsClicked,
                )
            }
        }
        return
    }
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerTransportRow(state = state, actions = actions, modifier = Modifier.weight(1f))
        if (netSpeedInline) {
            Text(
                text = state.netSpeedTopRight,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = playerTypeStyle(
                    MaterialTheme.typography.labelLarge,
                    PlayerDims.TS_20,
                ),
                maxLines = 1,
                modifier = Modifier.padding(horizontal = playerDim(PlayerDims.VS_20)),
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_12)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpeedButton(state = state, actions = actions, box = actionBox)
            ActionChip(
                icon = PlayerIcon.Episodes,
                label = stringResource(Res.string.detail_episodes),
                contentDescription = stringResource(Res.string.detail_episodes),
                iconSize = actionIcon,
                onClick = actions::onEpisodeClicked,
            )
            ActionChip(
                icon = PlayerIcon.Params,
                label = stringResource(Res.string.player_text_params),
                contentDescription = stringResource(Res.string.player_menu_more),
                iconSize = actionIcon,
                onClick = actions::onParamsClicked,
            )
        }
    }
}

/** 倍速/选集/参数 Chip 化：未选中描边，纯文字套不带 leading icon。 */
@Composable
private fun ActionChip(
    icon: PlayerIcon,
    label: String,
    contentDescription: String,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val iconSet = LocalPlayerIconSet.current
    FilterChip(
        selected = false,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = playerTypeStyle(MaterialTheme.typography.labelLarge, PlayerDims.TS_20),
                maxLines = 1,
            )
        },
        leadingIcon = if (iconSet == PlayerIconSet.Text) {
            null
        } else {
            {
                Icon(
                    painter = painterResource(iconSet.iconRes(icon)),
                    contentDescription = contentDescription,
                    modifier = Modifier.size(iconSize),
                )
            }
        },
        modifier = Modifier.height(playerDim(PlayerDims.VS_50)),
        shape = MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = scheme.onSurface,
            iconColor = scheme.onSurface,
        ),
        border = BorderStroke(1.dp, scheme.outlineVariant),
        contentPadding = PaddingValues(horizontal = playerDim(PlayerDims.VS_20)),
    )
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
        // 顺序按效果图：快退 / 上一集 / 播放暂停(Filled primary) / 下一集 / 快进。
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
                icon = PlayerIcon.Prev,
                contentDescription = stringResource(Res.string.player_prev_episode),
                box = box,
                iconSize = sideIcon,
                onClick = actions::onPreClicked,
            )
            TransportButton(
                icon = if (playing) PlayerIcon.Pause else PlayerIcon.Play,
                contentDescription = stringResource(
                    if (playing) Res.string.common_pause else Res.string.common_play
                ),
                box = box,
                iconSize = sideIcon,
                filled = true,
                testTag = TRANSPORT_PLAY_PAUSE_TAG,
                onClick = actions::onPlayPauseClicked,
            )
            TransportButton(
                icon = PlayerIcon.Next,
                contentDescription = stringResource(Res.string.player_next_episode),
                box = box,
                iconSize = sideIcon,
                onClick = actions::onNextClicked,
            )
            TransportButton(
                icon = PlayerIcon.Forward10,
                contentDescription = stringResource(Res.string.player_seek_forward),
                box = box,
                iconSize = sideIcon,
                onClick = { actions.onSeekRelative(SEEK_STEP_MS) },
            )
        }
    }
}

@Composable
private fun TransportButton(
    icon: PlayerIcon,
    contentDescription: String,
    box: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    filled: Boolean = false,
    testTag: String? = null,
) {
    PlayerChromeIconButton(
        iconRes = LocalPlayerIconSet.current.iconRes(icon),
        contentDescription = contentDescription,
        box = box,
        iconSize = iconSize,
        onClick = onClick,
        kind = if (filled) {
            PlayerChromeButtonKind.Filled
        } else {
            PlayerChromeButtonKind.Standard
        },
        testTag = testTag,
    )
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
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.height(box), contentAlignment = Alignment.Center) {
        if (open && state.controlsVisible) {
            Popup(
                alignment = Alignment.BottomCenter,
                offset = IntOffset(0, with(density) { -box.roundToPx() }),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                PlayerDarkTheme {
                    Column(
                        modifier = Modifier
                            .width(playerDim(140f))
                            .background(
                                MaterialTheme.colorScheme.surfaceContainer,
                                MaterialTheme.shapes.large,
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                MaterialTheme.shapes.large,
                            )
                            .padding(playerDim(PlayerDims.VS_10)),
                        verticalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_8)),
                    ) {
                        SpeedOptions.forEach { option ->
                            SheetFilterChip(
                                text = speedLabel(option),
                                selected = option == state.playbackSpeed,
                                onClick = {
                                    actions.onSpeedSelected(option)
                                    open = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = playerDim(PlayerDims.VS_10),
                            )
                        }
                    }
                }
            }
        }
        // 倍速 Chip 选中态 primary 填充（效果图）。
        FilterChip(
            selected = true,
            onClick = { open = !open },
            label = {
                Text(
                    text = speedLabel(state.playbackSpeed),
                    style = playerTypeStyle(
                        MaterialTheme.typography.labelLarge,
                        PlayerDims.TS_20,
                    ),
                    maxLines = 1,
                )
            },
            modifier = Modifier
                .height(playerDim(PlayerDims.VS_50))
                .widthIn(min = playerDim(96f)),
            shape = MaterialTheme.shapes.small,
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = scheme.primary,
                selectedLabelColor = scheme.onPrimary,
            ),
            border = null,
            contentPadding = PaddingValues(horizontal = playerDim(PlayerDims.VS_20)),
        )
    }
}

@Composable
private fun PlayerInfoPill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.7f), CircleShape)
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.35f), CircleShape)
            .padding(
                horizontal = playerDim(PlayerDims.VS_10),
                vertical = playerDim(PlayerDims.VS_5),
            ),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun CurrentTimeText(state: PlayerUiState, modifier: Modifier = Modifier) {
    Text(
        text = stringForTime(state.seekPreviewOrPosition),
        color = MaterialTheme.colorScheme.onSurface,
        style = playerTypeStyle(MaterialTheme.typography.labelLarge, PlayerDims.TS_20),
        maxLines = 1,
        textAlign = androidx.compose.ui.text.style.TextAlign.End,
        modifier = modifier.widthIn(min = 48.dp),
    )
}

@Composable
private fun PreviewPlayPauseButton(state: PlayerUiState, actions: PlayerActions) {
    val playing = state.playbackActive
    PlayerChromeIconButton(
        iconRes = LocalPlayerIconSet.current.iconRes(
            if (playing) PlayerIcon.Pause else PlayerIcon.Play
        ),
        contentDescription = stringResource(
            if (playing) Res.string.common_pause else Res.string.common_play
        ),
        box = PreviewPlayPauseBox,
        iconSize = 22.dp,
        onClick = actions::onPlayPauseClicked,
        kind = PlayerChromeButtonKind.Filled,
    )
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
    val scheme = MaterialTheme.colorScheme
    val trackHeightDp = playerDim(SEEK_TRACK_DIM)
    val thumbWidthDp = playerDim(SEEK_THUMB_WIDTH_DIM)
    val thumbWidthPx = with(density) { thumbWidthDp.toPx() }
    val thumbGapDp = playerDim(SEEK_THUMB_GAP_DIM)
    val stopDotDp = playerDim(SEEK_STOP_DOT_DIM)
    val thumbHeightDp = animateFloatAsState(
        targetValue = if (thumbActive) {
            playerDim(SEEK_THUMB_ACTIVE_HEIGHT_DIM).value
        } else {
            playerDim(SEEK_THUMB_HEIGHT_DIM).value
        },
        animationSpec = motionFastSpatialSpec<Float>(),
        label = "seekThumbHeight",
    ).value

    fun progressAt(offsetX: Float, widthPx: Int): Float {
        val usable = (widthPx - thumbWidthPx).coerceAtLeast(1f)
        return ((offsetX - thumbWidthPx / 2f) / usable * SEEK_MAX)
            .coerceIn(0f, SEEK_MAX.toFloat())
    }

    val seekModifier = modifier
        .height(playerDim(PlayerDims.VS_30))
        .onGloballyPositioned { coordinates ->
            // 预览窗锚点随面板几何：上报 thumb 中心行程（左 = 行程起点）。
            state.updateSeekBarBounds(
                coordinates.positionInRoot().x + thumbWidthPx / 2f,
                (coordinates.size.width - thumbWidthPx).coerceAtLeast(1f),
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
                val target = progressAt(offset.x, size.width)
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
                        dragProgress = progressAt(offset.x, size.width)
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
                    val usable = (size.width - thumbWidthPx).coerceAtLeast(1f)
                    dragProgress = (dragProgress + dragAmount / usable * SEEK_MAX)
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
        val thumbWidth = thumbWidthDp.toPx()
        val thumbHeight = thumbHeightDp.dp.toPx()
        val gap = thumbGapDp.toPx()
        val centerY = size.height / 2
        val trackTop = centerY - trackHeight / 2
        val leftEnd = thumbWidth / 2f
        val rightEnd = size.width - thumbWidth / 2f
        val usable = (rightEnd - leftEnd).coerceAtLeast(1f)
        val thumbX = leftEnd + usable * (progress / SEEK_MAX).coerceIn(0f, 1f)
        val bufferedX = leftEnd + usable * (buffered / SEEK_MAX).coerceIn(0f, 1f)
        val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

        fun trackSegment(fromX: Float, toX: Float, color: Color) {
            if (toX <= fromX) return
            drawRoundRect(
                color = color,
                topLeft = Offset(fromX, trackTop),
                size = Size(toX - fromX, trackHeight),
                cornerRadius = corner,
            )
        }

        // 未播轨道 + 缓冲段（thumb 两侧留 MD3 gap）。
        trackSegment(thumbX + gap, rightEnd, scheme.surfaceContainerHighest)
        if (bufferedX > thumbX + gap) {
            trackSegment(
                thumbX + gap,
                bufferedX,
                scheme.onSurfaceVariant.copy(alpha = 0.55f),
            )
        }
        // 已播轨道 primary。
        trackSegment(leftEnd, thumbX - gap, scheme.primary)

        // Stop indicator：轨道末端 + 片头/片尾刻度标记。
        val dotRadius = stopDotDp.toPx() / 2f
        fun stopDot(x: Float, segmentMark: Boolean) {
            val color = when {
                x < thumbX - gap -> scheme.onPrimary
                segmentMark -> scheme.onSurface
                else -> scheme.onSurfaceVariant
            }
            drawCircle(color = color, radius = dotRadius, center = Offset(x, centerY))
        }
        if (state.duration > 0) {
            state.introSkip.segments.forEach { segment ->
                val tickPositions = if (segment.kind == SkipSegmentKind.INTRO) {
                    listOf(segment.startMs, segment.endMs)
                } else {
                    listOf(segment.startMs)
                }
                tickPositions.forEach { tickMs ->
                    val tickX = leftEnd + usable * (tickMs.toFloat() / state.duration)
                        .coerceIn(0f, 1f)
                    stopDot(tickX, segmentMark = true)
                }
            }
        }
        stopDot(rightEnd, segmentMark = false)

        // Pill thumb。
        drawRoundRect(
            color = scheme.primary,
            topLeft = Offset(thumbX - thumbWidth / 2f, centerY - thumbHeight / 2f),
            size = Size(thumbWidth, thumbHeight),
            cornerRadius = CornerRadius(thumbWidth / 2f, thumbWidth / 2f),
        )
    }
}
