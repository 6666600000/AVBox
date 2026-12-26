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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import com.github.avbox.osc.ui.md3.Text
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
import androidx.compose.ui.text.style.TextAlign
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

private const val TopBarTitleLineHeight = 34f

private const val TopBarMetaLineHeight = 24f

val TopBarActionSize = 48.dp

val TopBarActionIconSize = 24.dp

@Composable
fun PlayerActionIcons(
    actions: PlayerActions,
    modifier: Modifier = Modifier,
    size: Dp = maxOf(48.dp, playerDim(PlayerDims.VS_60)),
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
) {
    val iconSet = LocalPlayerIconSet.current
    // 触控面 = 整个 box（顶栏 VS_60/预览 42dp、竖屏展开行高
    // VS_70，均 >=40dp 官方档），不再只有图标/文字可点。
    Box(
        (if (expand) Modifier.weight(1f).height(box) else Modifier.size(box))
            .playerPressEffect(onTap = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        if (iconSet == PlayerIconSet.Text) {
            Text(
                text = textLabel,
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_20).copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
            )
        } else {
            Image(
                painter = painterResource(iconSet.iconRes(icon)),
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

const val TOP_BAR_ROOT_TAG = "playerTopBarRoot"

const val TOP_BAR_BACK_TAG = "playerTopBarBack"

const val TOP_BAR_TITLE_TAG = "playerTopBarTitle"

const val TOP_BAR_META_TAG = "playerTopBarMeta"

const val TOP_BAR_ACTIONS_TAG = "playerTopBarActions"

const val TOP_BAR_SYS_INFO_TAG = "playerTopBarSysInfo"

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
    val titleLineHeight = playerDim(TopBarTitleLineHeight * density.fontScale)
    val metaLineHeight = playerDim(TopBarMetaLineHeight * density.fontScale)
    val actionBoxHeight = maxOf(48.dp, playerDim(PlayerDims.VS_60))
    val sysInfoTextHeight = if (state.batteryPercent in 0..100 || state.sysTime.isNotBlank()) {
        playerDim(22f * density.fontScale)
    } else {
        0.dp
    }
    val sysInfoBatteryHeight = if (state.batteryPercent in 0..100) batteryIconSize else 0.dp
    val sysInfoHeight = maxOf(TopBarSysInfoMinHeight, sysInfoTextHeight, sysInfoBatteryHeight)
    // 右侧仍保留「图标行 + 系统信息行」的原始布局高度，只用 offset 把两行中心
    // 分别对到标题行与分辨率行，避免顶栏总高度和图标触控区发生变化。
    val actionOffsetY = titleLineHeight / 2 - actionBoxHeight / 2
    val sysInfoOffsetY = titleLineHeight + metaLineHeight / 2 - actionBoxHeight - sysInfoHeight / 2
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
                        Box(
                            Modifier
                                .size(maxOf(48.dp, playerDim(PlayerDims.VS_50)))
                                .playerPressEffect(onTap = { actions.onBackClicked() }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(LocalPlayerIconSet.current.iconRes(PlayerIcon.Close)),
                                contentDescription = stringResource(Res.string.common_back),
                                modifier = Modifier
                                    .size(playerDim(PlayerDims.VS_40))
                                    .testTag(TOP_BAR_BACK_TAG),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = playerDim(PlayerDims.VS_10)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(titleLineHeight),
                                // 稿面标题左对齐（屏 18），旧居中删除。
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                val titleLine = when {
                                    state.title.isBlank() -> state.episodeLabel
                                    state.episodeLabel.isBlank() -> state.title
                                    else -> state.title + " " + state.episodeLabel
                                }
                                Text(
                                    text = titleLine,
                                    color = Color.White,
                                    style = playerTextStyle(PlayerDims.TS_26).copy(fontWeight = FontWeight.Medium),
                                    lineHeight = playerTextSize(TopBarTitleLineHeight),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag(TOP_BAR_TITLE_TAG),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(metaLineHeight),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                val sizeLine = if (state.videoQuality.isBlank()) {
                                    state.videoSize
                                } else {
                                    state.videoSize + " · " + state.videoQuality
                                }
                                if (sizeLine.isNotBlank()) {
                                    Text(
                                        text = sizeLine,
                                        color = Color.White.copy(alpha = 0.72f),
                                        style = playerTextStyle(PlayerDims.TS_18).copy(fontWeight = FontWeight.Medium),
                                        lineHeight = playerTextSize(TopBarMetaLineHeight),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag(TOP_BAR_META_TAG),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (rightVisible) {
                    Column(horizontalAlignment = Alignment.End) {
                        if (showActionsInTopBar) {
                            PlayerActionIcons(
                                actions = actions,
                                modifier = Modifier
                                    .offset(y = actionOffsetY)
                                    .testTag(TOP_BAR_ACTIONS_TAG),
                                showCast = showCast,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .offset(y = if (showActionsInTopBar) sysInfoOffsetY else 0.dp)
                                .height(sysInfoHeight)
                                .testTag(TOP_BAR_SYS_INFO_TAG),
                        ) {
                            if (state.batteryPercent in 0..100) {
                                Text(
                                    text = "${state.batteryPercent}%",
                                    color = Color.White,
                                    style = playerTextStyle(PlayerDims.TS_18).copy(fontWeight = FontWeight.Medium),
                                    lineHeight = playerTextSize(TopBarMetaLineHeight),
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
                                color = Color.White,
                                style = playerTextStyle(PlayerDims.TS_18).copy(fontWeight = FontWeight.Medium),
                                lineHeight = playerTextSize(TopBarMetaLineHeight),
                                maxLines = 1,
                            )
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
