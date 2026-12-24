package com.github.avbox.osc.ui.md3glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density

/**
 * Backdrop 垫片：玻璃面已 tonal 实色化，不再录制/采样页面
 * 内容。接口形态对位 miuix-blur `Backdrop`，实现为空操作；
 * 存量注入通道（LocalGlassBackdrop/LocalSheetBackdrop）与
 * 捕获传递逻辑原样保留，消费者收到 backdrop 亦只走实色面，
 * 永不采样视频 SurfaceView。
 */
@Stable
interface Backdrop {

    val isCoordinatesDependent: Boolean
        get() = false

    val offsetResidualX: Float
        get() = 0f

    val offsetResidualY: Float
        get() = 0f

    val backdropCoordinates: LayoutCoordinates?
        get() = null

    fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)? = null,
        downscaleFactor: Float = 1f,
    ) {
        // tonal 实色面不采样，空实现。
    }
}

/** 层录制 backdrop 的空实现（仅保留 backgroundColor 供调试/回退取色）。 */
@Stable
class LayerBackdrop internal constructor(
    val backgroundColor: Color = Color.Unspecified,
) : Backdrop

/**
 * 创建并记住一个 [LayerBackdrop]。签名对位 miuix-blur：
 * [graphicsLayer]/[onDrawUnderlay] 仅兼容参数，不录制内容；
 * [backgroundColor] 变化时重建（宿主以 key(containerColor)
 * 包裹的口径不变）。
 */
@Composable
fun rememberLayerBackdrop(
    graphicsLayer: GraphicsLayer? = null,
    backgroundColor: Color = Color.Unspecified,
    onDrawUnderlay: (DrawScope.() -> Unit)? = null,
): LayerBackdrop = remember(backgroundColor) {
    LayerBackdrop(backgroundColor = backgroundColor)
}

/** 内容录制修饰符的空实现：原样返回，不改变布局与绘制。 */
@Stable
fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this
