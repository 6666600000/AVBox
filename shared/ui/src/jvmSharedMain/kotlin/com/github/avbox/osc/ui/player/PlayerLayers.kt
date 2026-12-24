package com.github.avbox.osc.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.github.avbox.osc.ui.md3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.player.state.LockVisibility
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.ProgressIndicatorDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3glass.GlassNavigationBarDefaults
import com.github.avbox.osc.ui.md3glass.glassPanel
import com.github.avbox.osc.ui.md3glass.GlassDefaults
import com.github.avbox.osc.ui.md3glass.GlassEdgeStrokes
import com.github.avbox.osc.ui.md3glass.GlassShape
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.ui.draw.clip

private const val NET_SPEED_CENTER_DELAY_MS = 300L

// 提示胶囊玻璃：官方 bar 档——material 经
// GlassNavigationBarDefaults.material dynamic 染色取材、style
// 固定 GlassDefaults.Style、Middle 描边（bar 档官方档位，
// 恒深色主题经官方 forTheme(isDark=true) 取 Middle 档）。material 按主题判深浅，
// 故整面包 PlayerDarkTheme（同 PlayerSheets 先例），浅色主题下
// 亦恒深色面、白字可读；backdrop 恒 null 不采样视频，
// fallback 深色实色保底。
@Composable
private fun HintPill(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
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
                    stroke = GlassEdgeStrokes.forTheme(isDark = true),
                    shading = false,
                    fallback = Modifier
                        .clip(GlassShape(999.dp))
                        .background(darkColors.surfaceContainer),
                )
                .padding(horizontal = playerDim(PlayerDims.VS_20), vertical = playerDim(PlayerDims.VS_5)),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun HintPillLayer(content: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        HintPill(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = playerDim(PlayerDims.VS_60)),
            content = content,
        )
    }
}

@Composable
fun PlayerTipLayer(state: PlayerUiState) {
    if (!state.tipVisible) return
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (state.tipLoading) {
                // 全站统一官方默认 30dp 环。
                CircularProgressIndicator(
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = Color.White,
                        backgroundColor = Color.White.copy(alpha = 0.2f),
                    ),
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_warning),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp),
                )
            }
            if (state.tipMsg.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = state.tipMsg,
                    style = Md3Theme.textStyles.body2,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }
    }
}

@Composable
fun PlayerSlideHint(state: PlayerUiState) {
    PlayerHintVisibility(visible = state.slideHintVisible) {
        HintPillLayer {
            Image(
                painter = painterResource(
                    LocalPlayerIconSet.current.iconRes(if (state.slideHintBrightness) PlayerIcon.Brightness else PlayerIcon.Volume)
                ),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(playerDim(PlayerDims.VS_50)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_20)))
            Text(
                text = state.slideHintText,
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_30),
            )
        }
    }
}

@Composable
fun PlayerSeekHint(state: PlayerUiState) {
    PlayerHintVisibility(visible = state.seekHintVisible) {
        HintPillLayer {
            Image(
                painter = painterResource(
                    LocalPlayerIconSet.current.iconRes(if (state.seekHintForward) PlayerIcon.ParamsTimeEnd else PlayerIcon.ParamsTimeStart)
                ),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(playerDim(PlayerDims.VS_50)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_20)))
            Text(
                text = state.seekHintText,
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_30),
            )
        }
    }
}

@Composable
fun PlayerLoadingLayer(state: PlayerUiState, visible: Boolean = state.loadingVisible) {
    if (!visible) return
    Box(Modifier.fillMaxSize()) {
        // 全站统一官方默认 30dp 环。
        CircularProgressIndicator(
            modifier = Modifier.align(Alignment.Center),
            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                foregroundColor = Color.White,
                backgroundColor = Color.White.copy(alpha = 0.2f),
            ),
        )
        if (state.netSpeedTopRight.isNotBlank()) {
            Text(
                text = state.netSpeedTopRight,
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_20),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 25.dp),
            )
        }
    }
}

@Composable
fun PlayerNetSpeedCenter(state: PlayerUiState) {
    val target = state.netSpeedCenterVisible && !state.tipVisible
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(target) {
        if (!target) {
            visible = false
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(NET_SPEED_CENTER_DELAY_MS)
        visible = true
    }
    if (!visible) return
    Box(Modifier.fillMaxSize()) {
        Text(
            text = state.netSpeedCenter,
            color = Color.White,
            style = playerTextStyle(PlayerDims.TS_20),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = playerDim(PlayerDims.VS_40)),
        )
    }
}

@Composable
fun PlayerSideButtons(state: PlayerUiState, actions: PlayerActions, iconBox: Dp) {
    if (state.inlineMode) return
    if (state.lockState == LockVisibility.GONE) return
    val shown = state.lockState == LockVisibility.SHOWN
    val edge = playerEdgePadding()
    val iconSize = iconBox * ICON_TO_BOX_RATIO
    Box(Modifier.fillMaxSize()) {
        SideButton(
            iconRes = LocalPlayerIconSet.current.iconRes(PlayerIcon.Rotate),
            contentDescription = stringResource(
                if (state.isPortrait) Res.string.player_rotate_landscape else Res.string.player_rotate_portrait
            ),
            startSide = true,
            edge = edge,
            iconSize = iconSize,
            visible = shown && !state.locked,
            onClick = actions::onRotateClicked,
        )
        SideButton(
            iconRes = LocalPlayerIconSet.current.iconRes(if (state.locked) PlayerIcon.Lock else PlayerIcon.Unlock),
            contentDescription = stringResource(Res.string.player_lock),
            startSide = false,
            edge = edge,
            iconSize = iconSize,
            visible = shown,
            onClick = actions::onLockClicked,
        )
    }
}

@Composable
private fun BoxScope.SideButton(
    iconRes: DrawableResource,
    contentDescription: String,
    startSide: Boolean,
    edge: Dp,
    iconSize: Dp,
    visible: Boolean,
    onClick: () -> Unit,
) {
    val sideAlpha = playerSideAlpha(visible)
    val sideScale = playerSideScale(visible)
    // 触控面扩到官方 >=40dp 档：box 放大、offset 向边缘回收
    // 一半差值，图标中心与视觉位置不变。
    val touchSize = maxOf(iconSize, 40.dp)
    val touchOffset = (touchSize - iconSize) / 2
    Box(
        modifier = Modifier
            .align(if (startSide) Alignment.CenterStart else Alignment.CenterEnd)
            .padding(start = if (startSide) edge else 0.dp, end = if (startSide) 0.dp else edge)
            .offset(x = if (startSide) -touchOffset else touchOffset)
            .size(touchSize)
            .playerSideEffect(alpha = sideAlpha, scale = sideScale)
            .then(
                if (visible) {
                    Modifier.playerPressEffect(onTap = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = if (visible) contentDescription else null,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun PlayerSpeedBoostHint(state: PlayerUiState) {
    PlayerHintVisibility(visible = state.speedBoostVisible && !state.tipVisible) {
        HintPillLayer {
            Text(
                text = "%.1f X".format(state.speedBoostValue),
                color = Color.White,
                style = playerTextStyle(PlayerDims.TS_26)
                    .copy(fontWeight = FontWeight.Medium),
            )
        }
    }
}
