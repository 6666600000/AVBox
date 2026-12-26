package com.github.avbox.osc.ui.player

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
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.platform.screenWidthDp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource

private val PreviewTopPadding = 4.dp

private val FullscreenTopPadding = 12.dp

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
        } else if (iconSet == PlayerIconSet.Default &&
            (icon == PlayerIcon.Audio || icon == PlayerIcon.Video)
        ) {
            // 修复批第 6 项：默认集音轨/视频轨换 audiotrack/
            // movie 同族功能字形（库直接引用），替文档式图标；
            // 用户自选线性集保留各自字形（例外口径不变）。
            ShadowedPlayerSymbol(
                symbol = if (icon == PlayerIcon.Audio) {
                    Md3Icons.Symbol.Audiotrack
                } else {
                    Md3Icons.Symbol.Movie
                },
                contentDescription = contentDescription,
                size = iconSize,
            )
        } else {
            ShadowedPlayerIcon(
                iconRes = iconSet.iconRes(icon),
                contentDescription = contentDescription,
                size = iconSize,
            )
        }
    }
}

const val TOP_BAR_ROOT_TAG = "playerTopBarRoot"

const val TOP_BAR_BACK_TAG = "playerTopBarBack"

const val TOP_BAR_TITLE_TAG = "playerTopBarTitle"

const val TOP_BAR_META_TAG = "playerTopBarMeta"

const val TOP_BAR_ACTIONS_TAG = "playerTopBarActions"

@Composable
fun PlayerTopBar(state: PlayerUiState, actions: PlayerActions, showCast: Boolean = true) {
    val showActionsInTopBar = screenOrientationLandscape()
    val rightVisible = state.topRightVisible && !state.previewMode
    val edge = playerEdgePadding()
    val topPad = if (state.previewMode) PreviewTopPadding else FullscreenTopPadding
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
    // 电量/时间已移底栏倍速旁（A+3 第 3 案），顶栏只剩
    // 标题/摘要 + 六动作；动作行中心对标题行。
    val actionOffsetY = titleLineHeight / 2 - actionBoxHeight / 2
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
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                        val closeBox = maxOf(48.dp, playerDim(PlayerDims.VS_50))
                        Box(
                            Modifier
                                // 修复批第 7 项：关闭钮中心对标题行
                                // 中心（原对两行列居中卡中间）。
                                .offset(y = (titleLineHeight - closeBox) / 2)
                                .size(closeBox)
                                .playerPressEffect(onTap = { actions.onBackClicked() }),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShadowedPlayerIcon(
                                iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.Close),
                                contentDescription = stringResource(Res.string.common_back),
                                size = playerDim(PlayerDims.VS_40),
                                modifier = Modifier.testTag(TOP_BAR_BACK_TAG),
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
                                    style = playerTextStyle(PlayerDims.TS_26).copy(fontWeight = FontWeight.Bold),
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
                                        color = Color.White.copy(alpha = 0.85f),
                                        style = playerTextStyle(PlayerDims.TS_18).copy(fontWeight = FontWeight.Medium),
                                        lineHeight = playerTextSize(TopBarMetaLineHeight),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        // 修复批第 2/3 项：摘要标题下
                                        // 左对齐（原居中悬空），alpha
                                        // 0.85 落渐变最深处可读。
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.testTag(TOP_BAR_META_TAG),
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
                    }
                }
            }
        }
    }
}

internal fun batteryIcon(state: PlayerUiState): DrawableResource = when {
    state.batteryCharging -> Res.drawable.ic_battery_charging
    state.batteryPercent <= 16 -> Res.drawable.ic_battery_1
    state.batteryPercent <= 33 -> Res.drawable.ic_battery_2
    state.batteryPercent <= 50 -> Res.drawable.ic_battery_3
    state.batteryPercent <= 66 -> Res.drawable.ic_battery_4
    state.batteryPercent <= 83 -> Res.drawable.ic_battery_5
    else -> Res.drawable.ic_battery_6
}
