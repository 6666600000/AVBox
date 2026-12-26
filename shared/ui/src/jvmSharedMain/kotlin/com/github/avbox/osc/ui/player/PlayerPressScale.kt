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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Symbol
import com.github.avbox.osc.ui.md3.VariableSymbol
import com.github.avbox.osc.ui.md3host.Md3Motion
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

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

// 官方 Md3Motion pressDown/pressUp 口径：按压目标缩放 0.99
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
 * 播放按钮按压缩放：弹簧用 miuix-glass 官方 Md3Motion
 * pressDown（0.99/0.15s）/ pressUp（0.99/0.3s）。
 */
@Composable
private fun playerPressScaleValue(pressed: Boolean): Float {
    val scale = animateFloatAsState(
        targetValue = if (pressed) PLAYER_PRESS_SCALE else 1f,
        animationSpec = if (pressed) Md3Motion.pressDown() else Md3Motion.pressUp(),
        label = "playerPressScale",
    )
    return scale.value
}

/**
 * 视频面白图标阴影保护（播放器修复批第 5 项）：同字形黑影
 * 副本下偏 1dp 垫底，亮色画面上边缘不发虚。影子副本不带
 * contentDescription，语义仍只有正身一份。
 */
@Composable
fun ShadowedPlayerIcon(
    iconRes: DrawableResource,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.55f)),
            modifier = Modifier.size(size).offset(y = 1.dp),
        )
        Image(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(size),
        )
    }
}

/** 库字形版阴影保护（音轨/视频轨 audiotrack/movie）。 */
@Composable
fun ShadowedPlayerSymbol(
    symbol: VariableSymbol,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Symbol(
            symbol = symbol,
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.55f),
            modifier = Modifier.size(size).offset(y = 1.dp),
        )
        Symbol(
            symbol = symbol,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(size),
        )
    }
}
