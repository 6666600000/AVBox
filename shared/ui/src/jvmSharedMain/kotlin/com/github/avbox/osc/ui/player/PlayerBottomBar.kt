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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.ui.components.AnchoredMenu
import com.github.avbox.osc.ui.components.motionFastSpatialSpec
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.platform.ParseListSource
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.util.PlaybackSpeed
import com.github.avbox.osc.util.PlayerTime.stringForTime
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3host.Md3NavigationBarDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuDefaults
import com.github.avbox.osc.ui.md3host.Md3MenuItem
import com.github.avbox.osc.ui.md3host.Md3MenuSizing
import com.github.avbox.osc.ui.md3host.tonalPanel
import com.github.avbox.osc.ui.md3host.TonalDefaults
import com.github.avbox.osc.ui.md3host.EdgeStrokes
import com.github.avbox.osc.ui.md3host.TonalShape
import androidx.compose.ui.draw.clip

private const val SEEK_MAX = 1000

private fun formatSeekMs(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) {
        "$h:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    } else {
        "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    }
}

private val PreviewPlayPauseBox = 48.dp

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
    val seekOnSurface = Md3Theme.colorScheme.onSurface
    val edge = playerEdgePadding()
    val portraitActions = !screenOrientationLandscape()
    val bottomPad = if (state.previewMode) {
        (16.dp + playerDim(PlayerDims.VS_30) / 2 - PreviewPlayPauseBox / 2).coerceAtLeast(0.dp)
    } else {
        8.dp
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
            .padding(start = edge, end = edge, top = 8.dp, bottom = bottomPad)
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
                            color = seekOnSurface,
                            style = playerTextStyle(PlayerDims.TS_20).copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 竖屏顶栏不显六动作（PlayerTopBar 横屏才显），
        // 弹幕/字幕等入口由底栏此图标行承接（第39条保
        // 入口）；横屏此行不显，顶栏六动作承接。
        if (portraitActions && !state.inlineMode) {
            PlayerActionIcons(
                actions = actions,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                size = if (state.previewMode) TopBarActionSize else maxOf(48.dp, playerDim(PlayerDims.VS_70)),
                iconSize = if (state.previewMode) TopBarActionIconSize else playerDim(PlayerDims.VS_40),
                spread = true,
                showCast = showCast,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                end = when {
                    state.previewMode -> 48.dp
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
                    color = seekOnSurface,
                    style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = Modifier.widthIn(min = 48.dp),
                )
            }
            if (state.inlineMode) {
                Text(
                    text = stringForTime(state.seekPreviewOrPosition) + " / " + stringForTime(state.duration),
                    color = seekOnSurface,
                    style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    modifier = Modifier.padding(start = playerDim(PlayerDims.VS_10)),
                )
                // 第 40 条：竖屏小窗（内嵌）无工具行，线路钮
                // 落 seek 行尾保换源入口；seek 为 weight 弹性
                // 收缩，整行不溢出。
                PlayerTextToolButton(
                    text = stringResource(Res.string.detail_line),
                    box = 48.dp,
                    horizontalPadding = 6.dp,
                    onClick = actions::onSourceClicked,
                )
            }
        }

        if (!state.previewMode && !state.inlineMode) {
            PlayerActionRow(
                state = state,
                actions = actions,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (state.showParseRow && !state.previewMode && !state.inlineMode) {
            val parseList = remember(state.parseListVersion) { ParseListSource.provider() }
            val parseRowState = rememberLazyListState()
            Row(
                Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.player_menu_parse),
                    color = seekOnSurface,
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
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (item.isDefault) {
                                        Md3Theme.colorScheme.secondaryContainer
                                    } else {
                                        Color.Transparent
                                    },
                                ),
                        ) {
                            PlayerMenuButton(
                                item.name.orEmpty(),
                                onClick = { actions.onParseSelected(index) },
                                textColor = if (item.isDefault) {
                                    Md3Theme.colorScheme.onSecondaryContainer
                                } else {
                                    Color.White
                                },
                                textSizeMm = PlayerDims.TS_20,
                            )
                        }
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
    // 底栏工具行定版（第39条+第40条）：左=上集/下集图标，
    // 右=选集/线路/参数/倍速/全屏。横屏删弹幕/字幕文字钮
    // （顶栏六动作保留承接）、横屏全屏隐藏全屏钮（本行
    // 仅全屏播放器渲染，预览/内嵌小窗不显本行，横屏即
    // 全屏态，小窗线路入口在 seek 行）；竖屏保留全屏钮，
    // 弹幕/字幕入口在上方底栏图标行（顶栏竖屏不显动作），
    // 工具行不重复文字钮。本底栏只点播 PlayContainer 渲染，
    // 直播走 ComposeLiveController 独立控制层不共用本行，
    // 故线路钮天然只点播出现（直播换源走第22条顶栏）。
    // 竖屏宽度（360dp 标准机）：边距 32 + 上下集 44×2 +
    // 三文字钮（文案约 25 + 内距 6×2）×3 + 倍速只显数值
    // （约 30 + 内距 12）+ 全屏 44 ≈ 321dp，不溢出；
    // 横屏内距 12、倍速带「倍速」前缀、触控盒 56 不变。
    val landscape = screenOrientationLandscape()
    val box = if (landscape) 56.dp else 44.dp
    val iconSize = if (landscape) 26.dp else 24.dp
    val textPadding = if (landscape) 12.dp else 6.dp
    Row(
        modifier.fillMaxWidth().testTag(TOOL_ROW_TAG),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TransportButton(
            icon = PlayerIcon.Prev,
            contentDescription = stringResource(Res.string.player_prev_episode),
            box = box,
            iconSize = iconSize,
            onClick = actions::onPreClicked,
        )
        TransportButton(
            icon = PlayerIcon.Next,
            contentDescription = stringResource(Res.string.player_next_episode),
            box = box,
            iconSize = iconSize,
            testTag = TOOL_NEXT_TAG,
            onClick = actions::onNextClicked,
        )
        Spacer(Modifier.weight(1f))
        val textBox = if (landscape) box else 48.dp
        PlayerTextToolButton(
            text = stringResource(Res.string.detail_episodes),
            box = textBox,
            horizontalPadding = textPadding,
            onClick = actions::onEpisodeClicked,
        )
        PlayerTextToolButton(
            text = stringResource(Res.string.detail_line),
            box = textBox,
            horizontalPadding = textPadding,
            onClick = actions::onSourceClicked,
        )
        PlayerTextToolButton(
            text = stringResource(Res.string.player_text_params),
            box = textBox,
            horizontalPadding = textPadding,
            onClick = actions::onParamsClicked,
        )
        SpeedButton(
            state = state,
            actions = actions,
            box = textBox,
            horizontalPadding = textPadding,
            compactLabel = !landscape,
        )
        if (!landscape) {
            TransportButton(
                icon = PlayerIcon.Fullscreen,
                contentDescription = stringResource(Res.string.player_fullscreen),
                box = box,
                iconSize = iconSize,
                onClick = actions::onFullscreenClicked,
            )
        }
    }
}

@Composable
private fun PlayerTextToolButton(
    text: String,
    box: Dp,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    horizontalPadding: Dp = 12.dp,
) {
    Box(
        Modifier
            .heightIn(min = box)
            .playerPressEffect(onTap = onClick, onLongClick = onLongClick)
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Md3Theme.colorScheme.onSurface,
            style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

const val TOOL_ROW_TAG = "playerToolRow"

const val TOOL_NEXT_TAG = "playerToolNext"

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
    val seekOnSurface = Md3Theme.colorScheme.onSurface
    val iconSet = LocalPlayerIconSet.current
    // 触控面 = 整个 box（>=40dp 官方档，见工具胶囊等宽格），
    // 不再只有图标/文字本身可点；Role.Button 语义由
    // playerPressEffect 合并子节点 contentDescription。
    Box(
        Modifier
            .size(box)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .playerPressEffect(onTap = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (iconSet == PlayerIconSet.Text && textLabel != null) {
            Text(
                text = textLabel,
                color = seekOnSurface,
                style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
        } else Image(
            painter = painterResource(iconSet.iconRes(icon)),
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
        )
    }
}


// 档位单源 PlaybackSpeed（第33条），与参数面板/默认倍速设置共用。
private val SpeedOptions = PlaybackSpeed.OPTIONS

private fun speedLabel(value: Float): String =
    if (value == value.toInt().toFloat()) "${value.toInt()}.0×" else "${value}×"

@Composable
private fun SpeedButton(
    state: PlayerUiState,
    actions: PlayerActions,
    box: Dp,
    horizontalPadding: Dp = 12.dp,
    compactLabel: Boolean = false,
) {
    val seekOnSurface = Md3Theme.colorScheme.onSurface
    var open by remember { mutableStateOf(false) }
    LaunchedEffect(state.controlsVisible) {
        if (!state.controlsVisible) open = false
    }
    Box(
        Modifier
            .heightIn(min = box)
            .playerPressEffect(onTap = { open = !open })
            .padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        // 倍速菜单走官方 Md3MenuPopup（经 AnchoredMenu 根宿主，
        // 无宿主时其全屏 Popup 回退渲染同一 Md3MenuPopup）：
        // popup 60dp 材质、Small 描边、SafeMargin 12dp、入/退场
        // morph、sizing 全官方（宽 200-288dp、maxHeight 416dp），
        // 行用官方 Md3MenuItem（项高 44dp、选中勾 + primary）。
        // 锚点取钮顶末角 + Alignment.End，面板右缘对齐钮右缘
        // 向左展开，放不下由官方 placement 翻到锚点上方。
        // themeWrapper 使材质/描边/底色与行色恒深色（视频之上
        // 不跟随浅色主题）；backdrop 播放页恒 null 不采样视频，
        // 走官方不透明回退。
        Box(modifier = Modifier.align(Alignment.TopEnd)) {
            AnchoredMenu(
                expanded = open && state.controlsVisible,
                onDismissRequest = { open = false },
                sizing = Md3MenuSizing(),
                horizontalAlignment = Alignment.End,
                // 上开菜单：锚点上移 8dp，弹窗底与倍速钮顶留间隙。
                anchorOffset = (-8).dp,
                themeWrapper = { content -> PlayerDarkTheme(content) },
            ) {
                Column {
                    SpeedOptions.forEachIndexed { index, option ->
                        Md3MenuItem(
                            text = speedLabel(option),
                            selected = option == state.playbackSpeed,
                            position = Md3MenuDefaults.itemPosition(
                                index,
                                SpeedOptions.size,
                            ),
                            onClick = {
                                actions.onSpeedSelected(option)
                                open = false
                            },
                        )
                    }
                }
            }
        }
        Text(
            // 稿面「倍速 1.0×」：前缀走文案资源，数值格式不变；
            // 竖屏加线路钮后宽度紧（见工具行注释），只显数值。
            text = if (compactLabel) {
                speedLabel(state.playbackSpeed)
            } else {
                stringResource(Res.string.player_speed_label, speedLabel(state.playbackSpeed))
            },
            color = seekOnSurface,
            style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
    }
}

// 信息胶囊玻璃：官方 bar 档（同 HintPill）——material 经
// Md3NavigationBarDefaults.material dynamic 染色、style 固定
// TonalDefaults.Style、Middle 描边（bar 档官方档位，
// 恒深色经官方 forTheme(isDark=true) 取 Middle 档）；整面包 PlayerDarkTheme 使
// material 恒深色保白字可读，backdrop 恒 null 不采样视频。
@Composable
private fun PlayerInfoPill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val darkColors = rememberPlayerDarkColors()
    PlayerDarkTheme {
        Row(
            modifier
                .tonalPanel(
                    shape = TonalShape(999.dp),
                    style = TonalDefaults.Style,
                    alpha = 1f,
                    material = Md3NavigationBarDefaults.material(),
                    stroke = EdgeStrokes.forTheme(isDark = true),
                    shading = false,
                    fallback = Modifier
                        .clip(TonalShape(999.dp))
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
    val seekOnSurface = Md3Theme.colorScheme.onSurface
    Text(
        text = stringForTime(state.seekPreviewOrPosition),
        color = seekOnSurface,
        style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
        maxLines = 1,
        textAlign = TextAlign.End,
        modifier = modifier.widthIn(min = 48.dp),
    )
}

@Composable
private fun PreviewPlayPauseButton(state: PlayerUiState, actions: PlayerActions) {
    val playing = state.playbackActive
    // A 深化小窗：cookie 主色钮（48dp 触控面），图标 22dp。
    CookieBadge(
        size = PreviewPlayPauseBox,
        containerColor = Md3Theme.colorScheme.primary,
        onClick = actions::onPlayPauseClicked,
        contentDescription = stringResource(if (playing) Res.string.common_pause else Res.string.common_play),
    ) {
        Image(
            painter = painterResource(
                LocalPlayerIconSet.current.iconRes(if (playing) PlayerIcon.Pause else PlayerIcon.Play)
            ),
            contentDescription = stringResource(if (playing) Res.string.common_pause else Res.string.common_play),
            colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.95f)),
            modifier = Modifier.size(22.dp),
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
    val trackHeightDp = playerDim(SEEK_TRACK_DIM)
    // SEEK_THUMB_*_DIM 为拇指直径（与轨道高同口径）：静止不画
    // （细条不突兀），拖动/scrubbing 时直径动画放大画出，
    // 松手随直径回落淡出。旧实现算了半径却从未绘制（死变量）。
    val thumbNormalDp = playerDim(SEEK_THUMB_DIM)
    val thumbActiveDp = playerDim(SEEK_THUMB_ACTIVE_DIM)
    // 竖 pill thumb：高 24 拖动 32（批 6 E3），宽 4。
    val thumbDiameterDp = animateFloatAsState(
        targetValue = if (thumbActive) 32f else 24f,
        animationSpec = motionFastSpatialSpec<Float>(),
        label = "seekThumbDiameter",
    ).value
    // Slider 语义：名称 + 进度区间 + setProgress 动作（走与拖动
    // 相同的 started/preview/finished 链，预览/刻度不受影响）。
    val seekFraction = when {
        draggingLocal -> dragProgress / SEEK_MAX
        state.dragging && state.duration > 0 ->
            state.seekPreviewPositionMs.toFloat() / state.duration
        state.duration > 0 -> state.position.toFloat() / state.duration
        else -> 0f
    }.coerceIn(0f, 1f)
    val seekDescription = stringResource(Res.string.player_seek_progress)
    val wavePhase = if (state.playbackActive) {
        val transition = androidx.compose.animation.core.rememberInfiniteTransition(
            label = "seekWave",
        )
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * kotlin.math.PI).toFloat(),
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(
                    1200,
                    easing = androidx.compose.animation.core.LinearEasing,
                ),
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
            ),
            label = "seekWavePhase",
        ).value
    } else {
        0f
    }

    var seekModifier = modifier
        .height(48.dp)
        .semantics {
            contentDescription = seekDescription
            progressBarRangeInfo = ProgressBarRangeInfo(seekFraction, 0f..1f)
            setProgress { target ->
                if (state.duration <= 0) {
                    false
                } else {
                    val progress = target.coerceIn(0f, 1f) * SEEK_MAX
                    actions.onSeekStarted()
                    actions.onSeekPreview(progress)
                    actions.onSeekFinished(progress)
                    true
                }
            }
        }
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

    // seek 自绘形态保留；加强版已播段改主色波浪加粗，
    // 未播/缓冲/刻度仍恒深色 onSurface alpha 档。
    val seekOnSurface = Md3Theme.colorScheme.onSurface
    val seekPrimary = Md3Theme.colorScheme.primary
    androidx.compose.foundation.layout.BoxWithConstraints(modifier = seekModifier) {
        Canvas(Modifier.fillMaxSize()) {
        val progress: Float = when {
            draggingLocal -> dragProgress
            state.dragging && state.duration > 0 ->
                state.seekPreviewPositionMs.toFloat() / state.duration * SEEK_MAX
            state.duration > 0 -> state.position.toFloat() / state.duration * SEEK_MAX
            else -> 0f
        }
        val buffered: Float =
            if (state.duration > 0) state.bufferedPercent / 100f * SEEK_MAX else 0f
        // track 4dp 圆角端点（批 6 E3），触控区外层 48。
        val trackHeight = 4.dp.toPx()
        val centerY = size.height / 2
        val corner = androidx.compose.ui.geometry.CornerRadius(trackHeight / 2, trackHeight / 2)
        drawRoundRect(
            color = seekOnSurface.copy(alpha = 0.3f),
            topLeft = Offset(0f, centerY - trackHeight / 2),
            size = androidx.compose.ui.geometry.Size(size.width, trackHeight),
            cornerRadius = corner,
        )
        if (buffered > 0f) {
            drawRoundRect(
                color = seekOnSurface.copy(alpha = 0.4f),
                topLeft = Offset(0f, centerY - trackHeight / 2),
                size = androidx.compose.ui.geometry.Size(
                    size.width * (buffered / SEEK_MAX), trackHeight,
                ),
                cornerRadius = corner,
            )
        }
        val progressX = size.width * (progress / SEEK_MAX)
        // stop indicator 小圆点：起点/终点/跳过段（替代竖 tick）。
        if (state.duration > 0) {
            val stopXs = mutableListOf(2.dp.toPx(), size.width - 2.dp.toPx())
            state.introSkip.segments.forEach { segment ->
                stopXs += size.width * (segment.startMs.toFloat() / state.duration)
                if (segment.kind == SkipSegmentKind.INTRO) {
                    stopXs += size.width * (segment.endMs.toFloat() / state.duration)
                }
            }
            stopXs.forEach { x ->
                drawCircle(
                    color = seekOnSurface,
                    radius = 2.dp.toPx(),
                    center = Offset(x.coerceIn(2.dp.toPx(), size.width - 2.dp.toPx()), centerY),
                )
            }
        }
        // 已播波浪：振幅 3dp、波长 24dp、线宽 4dp，播放相位动画。
        val waveAmpPx = 3.dp.toPx()
        val waveLengthPx = 24.dp.toPx()
        fun waveY(x: Float): Float =
            centerY + waveAmpPx * kotlin.math.sin(
                2.0 * kotlin.math.PI * x / waveLengthPx - wavePhase,
            ).toFloat()
        val gapPx = 4.dp.toPx()
        val waveEndX = (progressX - gapPx).coerceAtLeast(0f)
        if (progress > 0f && waveEndX > 0f) {
            val wavePath = Path()
            var waveX = 0f
            while (waveX <= waveEndX) {
                if (waveX == 0f) {
                    wavePath.moveTo(waveX, waveY(waveX))
                } else {
                    wavePath.lineTo(waveX, waveY(waveX))
                }
                waveX += 2f
            }
            wavePath.lineTo(waveEndX, waveY(waveEndX))
            drawPath(
                path = wavePath,
                color = seekPrimary,
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        // 竖 pill thumb 4×24（拖动 32），固定中线不跟波浪。
        val thumbWidthPx = 4.dp.toPx()
        val thumbHeightPx = thumbDiameterDp.dp.toPx()
        val thumbCenterX = progressX
            .coerceIn(thumbWidthPx / 2, (size.width - thumbWidthPx / 2).coerceAtLeast(thumbWidthPx / 2))
        drawRoundRect(
            color = seekPrimary,
            topLeft = Offset(thumbCenterX - thumbWidthPx / 2, centerY - thumbHeightPx / 2),
            size = androidx.compose.ui.geometry.Size(thumbWidthPx, thumbHeightPx),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                thumbWidthPx / 2, thumbWidthPx / 2,
            ),
        )
        }
        // value indicator：拖动时 thumb 上方时间 pill。
        if (thumbActive && state.duration > 0) {
            val targetMs = (seekFraction * state.duration).toLong()
            val label = formatSeekMs(targetMs)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        val w = 72.dp.roundToPx()
                        val total = maxWidth.roundToPx()
                        val x = (seekFraction * total).toInt()
                        androidx.compose.ui.unit.IntOffset(
                            x = (x - w / 2).coerceIn(0, (total - w).coerceAtLeast(0)),
                            y = (-40).dp.roundToPx(),
                        )
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(Md3Theme.colorScheme.inverseSurface)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = label,
                    style = Md3Theme.textStyles.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = Md3Theme.colorScheme.inverseOnSurface,
                    maxLines = 1,
                )
            }
        }
    }
}

