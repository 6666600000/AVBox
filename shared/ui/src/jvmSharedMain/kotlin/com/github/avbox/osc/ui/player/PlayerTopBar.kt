package com.github.avbox.osc.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.ui.platform.platformSmallestWidthDp
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val PreviewTopPadding = 4.dp

private val FullscreenTopPadding = 12.dp

private val TopBarSysInfoMinHeight = 16.dp

private val TopBarBatteryIconSize = 16.dp

val TopBarActionSize = 42.dp

val TopBarActionIconSize = 28.dp

@Composable
fun PlayerActionIcons(
    actions: PlayerActions,
    modifier: Modifier = Modifier,
    danmuOpen: Boolean = false,
    size: Dp = playerDim(PlayerDims.VS_60),
    iconSize: Dp = playerDim(PlayerDims.VS_40),
    spread: Boolean = false,
    showCast: Boolean = true,
) {
    Row(
        modifier,
        horizontalArrangement = if (spread) Arrangement.Start else Arrangement.spacedBy(playerDim(PlayerDims.VS_8)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerActionIconButton(
            icon = PlayerIcon.Skip,
            textLabel = stringResource(Res.string.player_text_skip),
            contentDescription = stringResource(Res.string.player_skip_setting),
            box = size,
            iconSize = iconSize,
            expand = spread,
            onClick = actions::onSkipSettingClicked,
        )
        if (showCast) {
            PlayerActionIconButton(
                icon = PlayerIcon.Cast,
                textLabel = stringResource(Res.string.common_cast),
                contentDescription = stringResource(Res.string.common_cast),
                box = size,
                iconSize = iconSize,
                expand = spread,
                onClick = actions::onCastClicked,
            )
        }
        PlayerActionIconButton(
            icon = PlayerIcon.Subtitle,
            textLabel = stringResource(Res.string.player_menu_subtitle),
            contentDescription = stringResource(Res.string.player_menu_subtitle),
            box = size,
            iconSize = iconSize,
            expand = spread,
            onClick = actions::onSubtitleClicked,
        )
        PlayerActionIconButton(
            icon = PlayerIcon.Danmu,
            textLabel = stringResource(Res.string.player_menu_danmu),
            contentDescription = stringResource(Res.string.player_menu_danmu),
            box = size,
            iconSize = iconSize,
            expand = spread,
            selected = danmuOpen,
            onClick = actions::onDanmuSettingClicked,
            onLongClick = actions::onDanmuSettingLongClicked,
        )
        PlayerActionIconButton(
            icon = PlayerIcon.Audio,
            textLabel = stringResource(Res.string.player_menu_audio_track),
            contentDescription = stringResource(Res.string.player_menu_audio_track),
            box = size,
            iconSize = iconSize,
            expand = spread,
            onClick = actions::onAudioTrackClicked,
        )
        PlayerActionIconButton(
            icon = PlayerIcon.Video,
            textLabel = stringResource(Res.string.player_text_video),
            contentDescription = stringResource(Res.string.player_menu_video_track),
            box = size,
            iconSize = iconSize,
            expand = spread,
            onClick = actions::onVideoTrackClicked,
        )
    }
}

@Composable
private fun RowScope.PlayerActionIconButton(
    icon: PlayerIcon,
    textLabel: String,
    contentDescription: String,
    box: Dp,
    iconSize: Dp,
    expand: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
) {
    val iconSet = LocalPlayerIconSet.current
    Box(
        if (expand) Modifier.weight(1f).height(box) else Modifier.size(box),
        contentAlignment = Alignment.Center,
    ) {
        if (iconSet == PlayerIconSet.Text) {
            val scheme = MaterialTheme.colorScheme
            Text(
                text = textLabel,
                color = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.labelLarge, PlayerDims.TS_20),
                maxLines = 1,
                modifier = Modifier
                    .then(
                        if (selected) {
                            Modifier.background(scheme.secondaryContainer, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .playerPressEffect(onTap = onClick, onLongClick = onLongClick)
                    .padding(
                        horizontal = playerDim(PlayerDims.VS_12),
                        vertical = playerDim(PlayerDims.VS_5),
                    ),
            )
        } else {
            PlayerChromeIconButton(
                iconRes = iconSet.iconRes(icon),
                contentDescription = contentDescription,
                box = box,
                iconSize = iconSize,
                onClick = onClick,
                onLongClick = onLongClick,
                kind = if (selected) {
                    PlayerChromeButtonKind.TonalSelected
                } else {
                    PlayerChromeButtonKind.Standard
                },
            )
        }
    }
}

const val TOP_BAR_ROOT_TAG = "playerTopBarRoot"

const val TOP_BAR_BACK_TAG = "playerTopBarBack"

@Composable
fun PlayerTopBar(state: PlayerUiState, actions: PlayerActions, showCast: Boolean = true) {
    val showActionsInTopBar = screenOrientationLandscape()
    val rightVisible = state.topRightVisible && !state.previewMode
    val edge = playerEdgePadding()
    val topPad = if (state.previewMode) PreviewTopPadding else FullscreenTopPadding
    val batteryIconSize = if (platformSmallestWidthDp() >= 600) {
        playerDim(PlayerDims.VS_24)
    } else {
        TopBarBatteryIconSize
    }
    val density = LocalDensity.current
    val topInset = if (screenWidthDp() >= 600) {
        WindowInsets.displayCutout
    } else {
        WindowInsets.safeDrawing
    }
    val topInsetPx = topInset.getTop(density)
    var barTopPx by remember { mutableStateOf(Float.NaN) }
    val extraTop = if (barTopPx.isNaN()) {
        0.dp
    } else {
        with(density) { (topInsetPx - barTopPx).coerceIn(0f, topInsetPx.toFloat()).toDp() }
    }
    PlayerDarkTheme {
    Box(
        Modifier
            .fillMaxWidth()
            .testTag(TOP_BAR_ROOT_TAG)
            .onGloballyPositioned {
                barTopPx = it.positionInWindow().y
            }
    ) {
        Box {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(playerDim(PlayerDims.VS_140))
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.65f),
                                0.45f to Color.Black.copy(alpha = 0.28f),
                                1f to Color.Transparent,
                            )
                        )
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            start = edge,
                            end = edge,
                            top = topPad + extraTop,
                            bottom = playerDim(PlayerDims.VS_5),
                        ),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (state.topLeftVisible) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        PlayerChromeIconButton(
                            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.Close),
                            contentDescription = stringResource(Res.string.common_back),
                            box = playerDim(PlayerDims.VS_50),
                            iconSize = playerDim(PlayerDims.VS_30),
                            onClick = { actions.onBackClicked() },
                            kind = PlayerChromeButtonKind.Tonal,
                            testTag = TOP_BAR_BACK_TAG,
                        )
                        Column(
                            modifier = Modifier.padding(start = playerDim(PlayerDims.VS_10)),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val titleLine = when {
                                    state.title.isBlank() -> state.episodeLabel
                                    state.episodeLabel.isBlank() -> state.title
                                    else -> state.title + " " + state.episodeLabel
                                }
                                Text(
                                    text = titleLine,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = playerTypeStyle(
                                        MaterialTheme.typography.titleLarge,
                                        PlayerDims.TS_26,
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                            }
                            val sizeLine = if (state.videoQuality.isBlank()) {
                                state.videoSize
                            } else {
                                state.videoSize + " · " + state.videoQuality
                            }
                            if (sizeLine.isNotBlank()) {
                                Text(
                                    text = sizeLine,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = playerTypeStyle(
                                        MaterialTheme.typography.bodyMedium,
                                        PlayerDims.TS_18,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (rightVisible) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.heightIn(min = TopBarSysInfoMinHeight),
                        ) {
                            if (state.batteryPercent in 0..100) {
                                Text(
                                    text = "${state.batteryPercent}%",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = playerTypeStyle(
                                        MaterialTheme.typography.labelMedium,
                                        PlayerDims.TS_18,
                                    ),
                                    maxLines = 1,
                                )
                                Image(
                                    painter = painterResource(batteryIcon(state)),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(start = 4.dp, end = playerDim(PlayerDims.VS_10))
                                        .size(batteryIconSize),
                                )
                            }
                            Text(
                                text = state.sysTime,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = playerTypeStyle(
                                    MaterialTheme.typography.labelMedium,
                                    PlayerDims.TS_18,
                                ),
                                maxLines = 1,
                            )
                        }
                        if (showActionsInTopBar) {
                            PlayerActionIcons(actions = actions, danmuOpen = state.danmuOpen, showCast = showCast)
                        }
                    }
                }
            }
        }
    }
    }
}

private fun batteryIcon(state: PlayerUiState): DrawableResource = when {
    state.batteryCharging -> Res.drawable.ic_battery_charging
    state.batteryPercent <= 16 -> Res.drawable.ic_battery_1
    state.batteryPercent <= 33 -> Res.drawable.ic_battery_2
    state.batteryPercent <= 50 -> Res.drawable.ic_battery_3
    state.batteryPercent <= 66 -> Res.drawable.ic_battery_4
    state.batteryPercent <= 83 -> Res.drawable.ic_battery_5
    else -> Res.drawable.ic_battery_6
}
