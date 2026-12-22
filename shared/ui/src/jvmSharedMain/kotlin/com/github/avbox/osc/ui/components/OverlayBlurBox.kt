package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.platform.isOverlayBlurSupported

private const val OverlayBlurRadiusDp = 22f

@Composable
fun OverlayBlurBox(
    panelCollapse: State<Float>,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val supported = isOverlayBlurSupported() &&
        LocalOverlayBlurSuppression.current?.suppressed != true
    // 只在跨过开/关阈值时重组（挂/卸 graphicsLayer）；半径在
    // graphicsLayer 的绘制阶段读取。若在组合阶段读 panelCollapse
    // 并用 Modifier.blur(radius)，动画每帧都会重组整个内容子树，
    // 进而每帧重提 SheetRequest、干扰官方 WindowBottomSheet 的
    // 入场动画与回调（首页点按钮只剩整页模糊、面板不出现）。
    val blurActive by remember(panelCollapse, supported) {
        derivedStateOf { supported && panelCollapse.value < 0.999f }
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (blurActive) {
                    Modifier.graphicsLayer {
                        val radiusPx = (
                            OverlayBlurRadiusDp *
                                (1f - panelCollapse.value).coerceIn(0f, 1f)
                            ).dp.toPx()
                        renderEffect = if (radiusPx > 0f) {
                            BlurEffect(radiusPx, radiusPx, TileMode.Clamp)
                        } else {
                            null
                        }
                    }
                } else {
                    Modifier
                },
            ),
        content = content,
    )
}
