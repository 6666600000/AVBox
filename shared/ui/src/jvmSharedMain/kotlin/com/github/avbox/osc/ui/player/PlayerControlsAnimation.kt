package com.github.avbox.osc.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3glass.GlassMotion

// 播放器控件显隐动效：Miuix 官方 GlassMotion folme 预设
// （入场 popupEnter 空间档、退场 dialogExit、alpha 走
// fadeIn/fadeOut 效果档），不再用 120ms tween + M3 easing。
// OSD 即时出现（exitMs=0 的调用方语义）由 PlayerFadeVisibility
// 的 instant 参数承接，不再靠 0ms tween。
const val PLAYER_HINT_SLIDE_DP = 8
const val PLAYER_SIDE_SCALE = 0.88f

private const val PLAYER_SLIDE_MARGIN_PX = 24

@Composable
fun PlayerSlideVisibility(
    visible: Boolean,
    fromTop: Boolean,
    modifier: Modifier = Modifier,
    unloadWhenHidden: Boolean = false,
    content: @Composable () -> Unit,
) {
    var contentHeightPx by remember { mutableIntStateOf(0) }
    var measured by remember { mutableStateOf(false) }
    val hiddenOffsetPx = if (fromTop) {
        -(contentHeightPx + PLAYER_SLIDE_MARGIN_PX)
    } else {
        contentHeightPx + PLAYER_SLIDE_MARGIN_PX
    }
    val offsetY by animateIntAsState(
        targetValue = if (visible) 0 else hiddenOffsetPx,
        animationSpec = if (visible) GlassMotion.popupEnter() else GlassMotion.dialogExit(),
        label = "playerSlideOffset",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) GlassMotion.fadeIn() else GlassMotion.fadeOut(),
        label = "playerSlideAlpha",
    )
    val settledHidden = !visible && alpha == 0f && offsetY == hiddenOffsetPx
    Box(
        modifier
            .onSizeChanged {
                if (it.height > 0) {
                    contentHeightPx = it.height
                    measured = true
                }
            }
            .offset { IntOffset(0, offsetY) }
            .graphicsLayer { this.alpha = alpha },
    ) {
        if (!unloadWhenHidden || !settledHidden || !measured) content()
    }
}

@Composable
fun playerHintSlidePx(): Int =
    with(LocalDensity.current) { PLAYER_HINT_SLIDE_DP.dp.toPx().toInt() }

fun playerHintEnter(slidePx: Int): EnterTransition =
    slideInVertically(
        animationSpec = GlassMotion.popupEnter(),
        initialOffsetY = { -slidePx },
    ) + fadeIn(animationSpec = GlassMotion.fadeIn())

fun playerHintExit(): ExitTransition =
    fadeOut(animationSpec = GlassMotion.fadeOut())

@Composable
fun playerSideAlpha(visible: Boolean): Float = animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = if (visible) GlassMotion.fadeIn() else GlassMotion.fadeOut(),
    label = "playerSideAlpha",
).value

@Composable
fun playerSideScale(visible: Boolean): Float = animateFloatAsState(
    targetValue = if (visible) 1f else PLAYER_SIDE_SCALE,
    animationSpec = GlassMotion.popupEnter(),
    label = "playerSideScale",
).value

fun Modifier.playerSideEffect(alpha: Float, scale: Float): Modifier = graphicsLayer {
    this.alpha = alpha
    scaleX = scale
    scaleY = scale
}

@Composable
fun PlayerHintVisibility(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = playerHintEnter(playerHintSlidePx()),
        exit = playerHintExit(),
    ) {
        content()
    }
}

@Composable
fun PlayerFadeVisibility(
    visible: Boolean,
    instantExit: Boolean = false,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = GlassMotion.fadeIn()),
        exit = if (instantExit) {
            ExitTransition.None
        } else {
            fadeOut(animationSpec = GlassMotion.fadeOut())
        },
    ) {
        content()
    }
}
