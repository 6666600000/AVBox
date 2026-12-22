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
import top.yukonga.miuix.kmp.glass.GlassMotion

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

const val PLAYER_PRESS_SCALE = 0.9f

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
