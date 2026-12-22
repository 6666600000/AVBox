package com.github.avbox.osc.ui.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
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
import androidx.compose.ui.draw.shadow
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

private val PillShape = CircleShape
private const val NET_SPEED_CENTER_DELAY_MS = 300L

@Composable
private fun HintPill(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .shadow(4.dp, PillShape)
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.85f), PillShape)
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.35f), PillShape)
            .padding(horizontal = playerDim(PlayerDims.VS_20), vertical = playerDim(PlayerDims.VS_5)),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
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
fun PlayerTipLayer(state: PlayerUiState, indicatorSize: Dp? = null) {
    if (!state.tipVisible) return
    val scaled = indicatorSize != null
    val scheme = rememberPlayerDarkColorScheme()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (state.tipLoading) {
                ContainedLoadingIndicator(
                    modifier = if (indicatorSize == null) Modifier else Modifier.size(indicatorSize),
                    containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.85f),
                    indicatorColor = scheme.primary,
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.ic_warning),
                    contentDescription = null,
                    tint = scheme.onSurface,
                    modifier = Modifier.size(48.dp),
                )
            }
            if (state.tipMsg.isNotEmpty()) {
                Spacer(Modifier.height(if (scaled) playerDim(PlayerDims.VS_20) else 12.dp))
                Text(
                    text = state.tipMsg,
                    style = if (scaled) {
                        playerTypeStyle(MaterialTheme.typography.titleLarge, PlayerDims.TS_26)
                    } else {
                        MaterialTheme.typography.bodyMedium
                    },
                    color = scheme.onSurface,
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
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.size(playerDim(PlayerDims.VS_50)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_20)))
            Text(
                text = state.slideHintText,
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.headlineSmall, PlayerDims.TS_30),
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
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.size(playerDim(PlayerDims.VS_50)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_20)))
            Text(
                text = state.seekHintText,
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.headlineSmall, PlayerDims.TS_30),
            )
        }
    }
}

@Composable
fun PlayerLoadingLayer(state: PlayerUiState, visible: Boolean = state.loadingVisible) {
    if (!visible) return
    Box(Modifier.fillMaxSize()) {
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.Center)
                .size(playerDim(PlayerDims.VS_50)),
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = playerDim(PlayerDims.VS_5),
        )
        if (state.netSpeedTopRight.isNotBlank()) {
            Text(
                text = state.netSpeedTopRight,
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.labelLarge, PlayerDims.TS_20),
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = playerDim(PlayerDims.VS_50) / 2 + playerDim(PlayerDims.VS_10)),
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
            color = MaterialTheme.colorScheme.onSurface,
            style = playerTypeStyle(MaterialTheme.typography.labelLarge, PlayerDims.TS_20),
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
    Box(
        modifier = Modifier
            .align(if (startSide) Alignment.CenterStart else Alignment.CenterEnd)
            .padding(start = if (startSide) edge else 0.dp, end = if (startSide) 0.dp else edge)
            .playerSideEffect(alpha = sideAlpha, scale = sideScale),
        contentAlignment = Alignment.Center,
    ) {
        // 旋转/锁定 tonal 圆钮（效果图）；不可见时禁用点击，显隐动画不变。
        PlayerChromeIconButton(
            iconRes = iconRes,
            contentDescription = contentDescription,
            box = iconSize * 1.4f,
            iconSize = iconSize * 0.75f,
            onClick = onClick,
            kind = PlayerChromeButtonKind.Tonal,
            enabled = visible,
        )
    }
}

@Composable
fun PlayerSpeedBoostHint(state: PlayerUiState) {
    PlayerHintVisibility(visible = state.speedBoostVisible && !state.tipVisible) {
        HintPillLayer {
            Text(
                text = "%.1f X".format(state.speedBoostValue),
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.titleLarge, PlayerDims.TS_26),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
