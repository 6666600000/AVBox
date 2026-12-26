package com.github.avbox.osc.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.player.core.PlayState
import com.github.avbox.osc.player.state.ParamsChoice
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.player.state.SubtitleSearchSheetState
import com.github.avbox.osc.player.state.SubtitleSheetState
import com.github.avbox.osc.ui.platform.PlatformStartedEffect
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.osc.util.AppLog
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.player.gesture.VideoGestureHandler
import com.github.avbox.osc.player.gesture.VideoGestureSession
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.TextStyle
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3host.Md3NavigationBarDefaults
import com.github.avbox.osc.ui.md3host.tonalPanel
import com.github.avbox.osc.ui.md3host.TonalDefaults
import com.github.avbox.osc.ui.md3host.EdgeStrokes
import com.github.avbox.osc.ui.md3host.TonalShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

@Composable
fun PlayerOverlay(
    state: PlayerUiState,
    actions: PlayerActions,
    decodeChoice: ParamsChoice,
    gestureHandler: VideoGestureHandler,
    gestureSession: (width: Int, height: Int, screenWidth: Int, downY: Float) -> VideoGestureSession,
    onTapPending: () -> Unit,
    subtitleSheet: @Composable (SubtitleSheetState, () -> Unit) -> Unit = { _, _ -> },
    subtitleSearchSheet: @Composable (SubtitleSearchSheetState, () -> Unit) -> Unit = { _, _ -> },
    loadingVisibleOverride: Boolean? = null,
    chromeUnloadWhenHidden: Boolean = false,
    showCast: Boolean = true,
) {
    val screenWidthPx = with(LocalDensity.current) { screenWidthDp().dp.toPx().roundToInt() }
    // S1 常暗收口：顶栏/底栏/提示层整包恒深色，浅色主题下
    // 进度填充回白色、底栏白字（seek 形态不动）；面板宿主
    // 在根 popupHost 渲染，另经 themeWrapper 恒深色。
    PlayerDarkTheme {
    CompositionLocalProvider(LocalPlayerIconSet provides PlayerIconSet.of(state.playerIconSetCode)) {
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .videoGestureLayer(
                handler = gestureHandler,
                sessionProvider = { size, downY ->
                    val sizeW = size.width
                    val sizeH = size.height
                    if (state.overlayPanelOpen || sizeW <= 0 || sizeH <= 0) {
                        null
                    } else {
                        gestureSession(sizeW, sizeH, screenWidthPx, downY)
                    }
                },
                onTapPending = onTapPending,
            ),
    ) {
        val iconBox = playerIconBox(maxWidth - playerEdgePadding() * 2)
        PlayerTipLayer(state, actions)
        PlayerSlideVisibility(
            visible = state.topLeftVisible || (state.topRightVisible && !state.previewMode),
            fromTop = true,
            unloadWhenHidden = chromeUnloadWhenHidden,
        ) {
            PlayerTopBar(state, actions, showCast = showCast)
        }
        PlayerSlideVisibility(
            visible = state.controlsVisible,
            fromTop = false,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { state.updateBottomBarHeightPx(it.height.toFloat()) },
            unloadWhenHidden = chromeUnloadWhenHidden,
        ) {
            PlayerBottomBar(state, actions, showCast = showCast)
        }
        // 中央簇（纯规范版批 6 屏 18）：replay10 + 异形大
        // 播放/暂停钮（84dp inverseSurface 面 + primary 图标，
        // 视频面恒深字口径）+ forward10，间距 44；上/下集
        // 移底栏工具行。横竖全屏控制层可见时出现，预览/
        // 内嵌/锁定不加；点按走既有 actions，不改手势语义。
        if (state.controlsVisible && !state.previewMode &&
            !state.inlineMode && !state.locked
        ) {
            val playing = state.playbackActive
            val cookieScale = androidx.compose.animation.core.animateFloatAsState(
                targetValue = 1f,
                animationSpec = com.github.avbox.osc.ui.components.motionSpatialSpec(),
                label = "centerCookieScale",
            ).value
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(44.dp),
            ) {
                Box(
                    Modifier
                        .size(56.dp)
                        .playerPressEffect(onTap = { actions.onSeekRelative(-10_000L) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(
                            LocalPlayerIconSet.current.iconRes(PlayerIcon.Replay10),
                        ),
                        contentDescription = stringResource(Res.string.player_seek_back),
                        modifier = Modifier.size(34.dp),
                    )
                }
                CookieBadge(
                    size = 84.dp,
                    containerColor = Md3Theme.colorScheme.inverseSurface,
                    modifier = Modifier
                        .scale(cookieScale)
                        .semantics { role = Role.Button },
                    onClick = actions::onPlayPauseClicked,
                    contentDescription = stringResource(
                        if (playing) Res.string.common_pause else Res.string.common_play,
                    ),
                ) {
                    Image(
                        painter = painterResource(
                            LocalPlayerIconSet.current.iconRes(
                                if (playing) PlayerIcon.Pause else PlayerIcon.Play,
                            ),
                        ),
                        contentDescription = stringResource(
                            if (playing) Res.string.common_pause else Res.string.common_play,
                        ),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                            Md3Theme.colorScheme.primary,
                        ),
                        modifier = Modifier.size(44.dp),
                    )
                }
                Box(
                    Modifier
                        .size(56.dp)
                        .playerPressEffect(onTap = { actions.onSeekRelative(10_000L) }),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(
                            LocalPlayerIconSet.current.iconRes(PlayerIcon.Forward10),
                        ),
                        contentDescription = stringResource(Res.string.player_seek_forward),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
        var dismissedSkipKey by remember { mutableStateOf<String?>(null) }
        state.introSkip.activeKind?.let { kind ->
            val segment = state.introSkip.segments.firstOrNull { it.kind == kind }
            val contentIdentity = state.introSkip.contentKey.ifEmpty {
                state.title + "|" + state.episodeLabel
            }
            val dismissKey = contentIdentity + "|" + kind.name +
                ":" + (segment?.startMs ?: 0L) + ":" + (segment?.endMs ?: 0L)
            if (state.introSkip.enabled && !state.previewMode && !state.inlineMode && !state.locked &&
                dismissedSkipKey != dismissKey
            ) {
                var countdown by remember(dismissKey) { mutableStateOf(0f) }
                PlatformStartedEffect(dismissKey) {
                    var accumulatedMs = 0L
                    countdown = 0f
                    var lastTickAt = System.currentTimeMillis()
                    while (accumulatedMs < 5000L) {
                        delay(50L)
                        val now = System.currentTimeMillis()
                        val tickMs = (now - lastTickAt).coerceIn(0L, 250L)
                        lastTickAt = now
                        if (state.playState == PlayState.PLAYING && !state.dragging &&
                            !state.lifecyclePaused
                        ) {
                            accumulatedMs += tickMs
                            countdown = (accumulatedMs / 5000f).coerceIn(0f, 1f)
                        }
                    }
                    actions.onSkipSegmentClicked()
                }
                Row(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = playerEdgePadding(), bottom = maxHeight * 0.30f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // 跳过胶囊：secondaryContainer 浅容器 + 倒计时
                    // primary alpha 进度层，触控高 >=48（批 6 E4）。
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Md3Theme.colorScheme.secondaryContainer)
                            .playerPressEffect(onTap = actions::onSkipSegmentClicked),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        0f to Md3Theme.colorScheme.primary.copy(alpha = 0.25f),
                                        countdown to Md3Theme.colorScheme.primary.copy(alpha = 0.25f),
                                        countdown to Color.Transparent,
                                        1f to Color.Transparent,
                                    ),
                                    RoundedCornerShape(50),
                                ),
                        )
                        Text(
                            text = stringResource(
                                if (kind == SkipSegmentKind.INTRO) {
                                    Res.string.player_skip_intro
                                } else {
                                    Res.string.player_skip_outro
                                },
                            ) + "  " + kotlin.math.ceil(5f * (1f - countdown))
                                .toInt().coerceIn(1, 5) + "s",
                            color = Md3Theme.colorScheme.onSecondaryContainer,
                            style = playerTextStyle(PlayerDims.TS_24)
                                .copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            modifier = Modifier.padding(
                                horizontal = 20.dp,
                                vertical = 12.dp,
                            ),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .semantics {
                                role = Role.Button
                                onClick {
                                    dismissedSkipKey = dismissKey
                                    true
                                }
                            }
                            .playerPressEffect(onTap = { dismissedSkipKey = dismissKey }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "×",
                            color = Color.White,
                            style = playerTextStyle(PlayerDims.TS_30)
                                .copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        PlayerSlideHint(state)
        if (!state.seekPreviewVisible) {
            PlayerSeekHint(state)
        }
        val loadingVisible = loadingVisibleOverride ?: state.loadingVisible
        PlayerFadeVisibility(
            visible = loadingVisible && !state.tipVisible,
            instantExit = state.tipVisible,
        ) {
            PlayerLoadingLayer(state, loadingVisible)
        }
        PlayerNetSpeedCenter(state)
        PlayerSideButtons(state, actions, iconBox)
        if (state.inlineMode) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = playerEdgePadding(), bottom = 8.dp)
                    .size(TopBarActionSize)
                    .playerPressEffect(onTap = actions::onFullscreenClicked),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(LocalPlayerIconSet.current.iconRes(PlayerIcon.Fullscreen)),
                    contentDescription = stringResource(Res.string.player_fullscreen),
                    modifier = Modifier.size(TopBarActionIconSize),
                )
            }
        }
        PlayerFadeVisibility(
            visible = state.infoOsdVisible,
            instantExit = false,
        ) {
            PlayerInfoOsd(state, actions, maxWidth)
        }
        PlayerSpeedBoostHint(state)

        state.selectDialog?.let { dialogState ->
            PlayerSelectDialog(
                dialogState = dialogState,
                onDismiss = state::dismissSelectDialog,
            )
        }

        state.paramsSheet?.let { sheet ->
            PlayerParamsSheet(
                sheet = sheet,
                decodeChoice = decodeChoice,
                tab = state.paramsTab,
                onTabSelected = state::selectParamsTab,
                osdVisible = state.infoOsdVisible,
                onToggleOsd = actions::onInfoOsdClicked,
                onDismiss = state::dismissParamsSheet,
            )
        }

        if (state.skipSheetOpen) {
            SkipSettingSheet(state, actions) { state.dismissSkipSheet() }
        }
        state.danmuSettingSheet?.let { sheet ->
            DanmuSettingSheet(sheet) { state.dismissDanmuSettingSheet() }
        }
        state.danmuSearchSheet?.let { sheet ->
            DanmuSearchSheet(sheet) { state.dismissDanmuSearchSheet() }
        }
        state.subtitleSheet?.let { sheet ->
            subtitleSheet(sheet) { state.dismissSubtitleSheet() }
        }
        state.subtitleSearchSheet?.let { sheet ->
            subtitleSearchSheet(sheet) { state.dismissSubtitleSearchSheet() }
        }
    }
    }
    }

    LaunchedEffect(state.seekHintVisible, state.seekHintText) {
        if (state.seekHintVisible) {
            delay(1000)
            actions.hideSeekHint()
        }
    }
    LaunchedEffect(state.slideHintVisible, state.slideHintText) {
        if (state.slideHintVisible) {
            delay(1000)
            actions.hideSlideHint()
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            runCatching { actions.refreshSystemInfo() }
                .onFailure { AppLog.e("echo-osd-refresh-failed: $it") }
            delay(1000)
        }
    }
}

private const val PLAYER_DESIGN_WIDTH = 1280f

@Composable
private fun playerMmScale(): Float {
    val container = LocalWindowInfo.current.containerSize
    val longEdgePx = if (container.width > 0 && container.height > 0) {
        maxOf(container.width, container.height).toFloat()
    } else {
        maxOf(screenWidthDp(), screenHeightDp()) * LocalDensity.current.density
    }
    return if (longEdgePx > 0f) longEdgePx / PLAYER_DESIGN_WIDTH else 1f
}

@Composable
fun playerDim(mm: Float): Dp {
    val px = mm * playerMmScale()
    val pxInt = if (px == 0f) 0 else px.roundToInt().coerceAtLeast(1)
    return with(LocalDensity.current) { pxInt.toFloat().toDp() }
}

/**
 * 播放文字字阶：以 Miuix 官方 textStyles 角色为基（TS_18→footnote1、
 * TS_20→body2、TS_22→headline2、TS_24→headline1、TS_26→title4、
 * TS_30→title3，均为官方 Normal），字号仍按 1280 设计宽缩放
 * （playerTextSize），与 playerDim 缩放的控件尺寸保持比例——
 * 直接套固定 sp 字阶会与缩放后的按钮/面板脱节。面板内文字用此
 * Normal 形态；直接叠在视频画面上的叠字（顶/底栏、提示胶囊、
 * 跳过胶囊、弹幕）另行 copy(FontWeight.Medium) 保可读性。
 */
@Composable
fun playerTextStyle(mm: Float): TextStyle {
    val role = when {
        mm >= PlayerDims.TS_30 -> Md3Theme.textStyles.title3
        mm >= PlayerDims.TS_26 -> Md3Theme.textStyles.title4
        mm >= PlayerDims.TS_24 -> Md3Theme.textStyles.headline1
        mm >= PlayerDims.TS_22 -> Md3Theme.textStyles.headline2
        mm >= PlayerDims.TS_20 -> Md3Theme.textStyles.body2
        else -> Md3Theme.textStyles.footnote1
    }
    val size = playerTextSize(mm)
    val ratio = if (role.fontSize.value > 0f) {
        role.lineHeight.value / role.fontSize.value
    } else {
        1.4f
    }
    return role.copy(fontSize = size, lineHeight = size * ratio)
}

@Composable
fun playerTextSize(mm: Float): TextUnit {
    // fontScale 无障碍缩放（批 6 E2）：px→sp 本会抵消 fontScale，
    // 先乘 fontScale 使渲染字号随系统字号档缩放；控件 dp 尺寸不变。
    val density = LocalDensity.current
    val px = mm * playerMmScale() * density.fontScale
    val safePx = if (px.isFinite()) px.coerceAtLeast(0f) else 0f
    return with(density) { safePx.toSp() }
}

@Composable
fun playerEdgePadding(): Dp =
    if (screenWidthDp() >= 600) 48.dp else 16.dp

@Composable
fun PlayerMenuButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    textColor: Color = Color.White,
    textSizeMm: Float = PlayerDims.TS_20,
) {
    var pressed by remember { mutableStateOf(false) }
    val buttonModifier = modifier
        .semantics {
            role = Role.Button
            onClick {
                onClick()
                true
            }
        }
        .pointerInput(onClick, onLongClick) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onTap = { onClick() },
                onLongPress = onLongClick?.let { cb -> { cb() } },
            )
        }
        .background(
            if (pressed) Color.White.copy(alpha = 0.16f) else Color.Transparent,
            RoundedCornerShape(playerDim(PlayerDims.VS_12)),
        )
        .heightIn(min = 48.dp)
        .padding(horizontal = 12.dp, vertical = 8.dp)
    Text(
        text = text,
        color = textColor,
        style = playerTextStyle(textSizeMm).copy(fontWeight = FontWeight.Medium),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = buttonModifier,
    )
}

const val ICON_TO_BOX_RATIO = PlayerDims.VS_40 / PlayerDims.VS_70

private const val PILL_MAX_ICONS = 8

@Composable
fun playerIconBox(availableWidth: Dp): Dp {
    val gap = playerDim(PlayerDims.VS_8)
    return minOf(
        playerDim(PlayerDims.VS_70),
        (availableWidth - gap * (PILL_MAX_ICONS + 1)) / PILL_MAX_ICONS,
    ).coerceAtLeast(1.dp)
}
