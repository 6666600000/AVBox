package com.github.avbox.osc.ui.md3glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import com.github.avbox.osc.ui.md3host.Md3MenuItem
import com.github.avbox.osc.ui.md3host.Md3MenuItemPosition
import com.github.avbox.osc.ui.md3host.Md3MenuSizing
import com.github.avbox.osc.ui.md3host.Md3TopAppBarDefaults

/**
 * 详情页兼容垫片（全规范批 3/4 玻璃命名/backdrop 清零）：
 * 详情页本轮不动，其存量 import（md3glass 包名、
 * GlassPopupItem/GlassPopupSizing/GlassTopAppBarDefaults、
 * layerBackdrop/rememberLayerBackdrop）在此以别名/空操作
 * 承接；非详情代码一律走 md3host tonal 形态，不再采样。
 */
typealias GlassPopupSizing = Md3MenuSizing
typealias GlassTopAppBarDefaults = Md3TopAppBarDefaults

@Composable
fun GlassPopupItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    summary: String? = null,
    enabled: Boolean = true,
    selected: Boolean = false,
    showArrow: Boolean = false,
    arrowRotation: Float = 0f,
    position: Md3MenuItemPosition = Md3MenuItemPosition.Single,
) {
    Md3MenuItem(
        text = text,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        summary = summary,
        enabled = enabled,
        selected = selected,
        showArrow = showArrow,
        arrowRotation = arrowRotation,
        position = position,
    )
}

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

@Stable
class LayerBackdrop internal constructor(
    val backgroundColor: Color = Color.Unspecified,
) : Backdrop

@Composable
fun rememberLayerBackdrop(
    graphicsLayer: GraphicsLayer? = null,
    backgroundColor: Color = Color.Unspecified,
    onDrawUnderlay: (DrawScope.() -> Unit)? = null,
): LayerBackdrop = remember(backgroundColor) {
    LayerBackdrop(backgroundColor = backgroundColor)
}

@Stable
fun Modifier.layerBackdrop(backdrop: LayerBackdrop): Modifier = this
