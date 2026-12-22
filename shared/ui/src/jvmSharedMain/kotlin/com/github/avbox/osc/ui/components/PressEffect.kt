package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.GlassMotion

val PressMorphCornerRadius = 8.dp

/**
 * 按压缩放（feat/miuix）：弹簧换 miuix-glass 官方 GlassMotion
 * pressDown（0.99/0.15s）/ pressUp（0.99/0.3s），与 OneDown
 * pressScale 同款；缩放幅度仍由调用方 [pressedScale] 决定。
 */
@Composable
internal fun pressScaleValue(pressed: Boolean, pressedScale: Float): Float {
    val scale = animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (pressed) GlassMotion.pressDown() else GlassMotion.pressUp(),
        label = "pressScale",
    )
    return scale.value
}

@Composable
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = pressScaleValue(pressed, pressedScale)
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
