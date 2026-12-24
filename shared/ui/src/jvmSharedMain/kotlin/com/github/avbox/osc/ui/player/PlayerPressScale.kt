package com.github.avbox.osc.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.github.avbox.osc.ui.md3glass.GlassMotion

class PlayerPressState {

    var pressed by mutableStateOf(false)
        private set

    fun start() {
        pressed = true
    }

    fun stop() {
        pressed = false
    }
}

// 官方 GlassMotion pressDown/pressUp 口径：按压目标缩放 0.99
// （与下方注释一致，旧 0.9 自创值退役）。
const val PLAYER_PRESS_SCALE = 0.99f

@Composable
fun Modifier.playerPressEffect(
    onTap: () -> Unit,
    onLongClick: (() -> Unit)? = null,
): Modifier {
    val state = remember { PlayerPressState() }
    val scale = playerPressScaleValue(state.pressed)
    val tap by rememberUpdatedState(onTap)
    val longClick by rememberUpdatedState(onLongClick)
    val hasLongClick = onLongClick != null
    return this
        // 触控面即调用方给的 box（播放钮已扩到官方 >=40dp 档）；
        // 语义合并子图标/文字的 contentDescription，Role.Button +
        // onClick/onLongClick 动作供无障碍触发（指针路径不变）。
        .semantics(mergeDescendants = true) {
            role = Role.Button
            onClick {
                tap()
                true
            }
            if (hasLongClick) {
                onLongClick {
                    longClick?.invoke()
                    true
                }
            }
        }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(hasLongClick) {
            detectTapGestures(
                onPress = {
                    state.start()
                    tryAwaitRelease()
                    state.stop()
                },
                onTap = { tap() },
                onLongPress = if (hasLongClick) {
                    { longClick?.invoke() }
                } else {
                    null
                },
            )
        }
}

/**
 * 播放按钮按压缩放：弹簧用 miuix-glass 官方 GlassMotion
 * pressDown（0.99/0.15s）/ pressUp（0.99/0.3s）。
 */
@Composable
private fun playerPressScaleValue(pressed: Boolean): Float {
    val scale = animateFloatAsState(
        targetValue = if (pressed) PLAYER_PRESS_SCALE else 1f,
        animationSpec = if (pressed) GlassMotion.pressDown() else GlassMotion.pressUp(),
        label = "playerPressScale",
    )
    return scale.value
}
