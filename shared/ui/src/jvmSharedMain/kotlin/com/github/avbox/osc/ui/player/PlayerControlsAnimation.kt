package com.github.avbox.osc.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import com.github.avbox.osc.ui.md3host.Md3Motion

// 播放器控件显隐动效：官方 MotionScheme 六档单真源
// Md3Motion——位移/缩放走 spatial、alpha 走 effects，
// 入场 default 档、退场 fast 档（动画批 A 组统一口径，
// 不再走 popupEnter/fadeIn 等存量别名档）。OSD 即时
// 退场（exitMs=0 的调用方语义）由 PlayerFadeVisibility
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
        animationSpec = if (visible) {
            Md3Motion.defaultSpatial()
        } else {
            Md3Motion.fastSpatial()
        },
        label = "playerSlideOffset",
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) {
            Md3Motion.defaultEffects()
        } else {
            Md3Motion.fastEffects()
        },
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
        animationSpec = Md3Motion.defaultSpatial(),
        initialOffsetY = { -slidePx },
    ) + fadeIn(animationSpec = Md3Motion.defaultEffects())

fun playerHintExit(slidePx: Int): ExitTransition =
    slideOutVertically(
        animationSpec = Md3Motion.fastSpatial(),
        targetOffsetY = { -slidePx },
    ) + fadeOut(animationSpec = Md3Motion.fastEffects())

@Composable
fun playerSideAlpha(visible: Boolean): Float = animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = if (visible) {
        Md3Motion.defaultEffects()
    } else {
        Md3Motion.fastEffects()
    },
    label = "playerSideAlpha",
).value

@Composable
fun playerSideScale(visible: Boolean): Float = animateFloatAsState(
    targetValue = if (visible) 1f else PLAYER_SIDE_SCALE,
    animationSpec = if (visible) {
        Md3Motion.defaultSpatial()
    } else {
        Md3Motion.fastSpatial()
    },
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val slidePx = playerHintSlidePx()
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = playerHintEnter(slidePx),
        exit = playerHintExit(slidePx),
    ) {
        content()
    }
}

/**
 * 跳过片头/片尾胶囊进出：贴右缘自自身宽滑入/滑出
 * （spatial）+ alpha（effects），入 default、出 fast。
 * 调用方须在 visible 转 false 后仍能渲染最后一帧内容
 * （快照 kind/dismissKey），退场才完整。
 */
@Composable
fun PlayerSkipVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInHorizontally(
            animationSpec = Md3Motion.defaultSpatial(),
            initialOffsetX = { it },
        ) + fadeIn(animationSpec = Md3Motion.defaultEffects()),
        exit = slideOutHorizontally(
            animationSpec = Md3Motion.fastSpatial(),
            targetOffsetX = { it },
        ) + fadeOut(animationSpec = Md3Motion.fastEffects()),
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
        enter = fadeIn(animationSpec = Md3Motion.defaultEffects()),
        exit = if (instantExit) {
            ExitTransition.None
        } else {
            fadeOut(animationSpec = Md3Motion.fastEffects())
        },
    ) {
        content()
    }
}
