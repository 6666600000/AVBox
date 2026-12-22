package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults

/**
 * 锚定菜单宿主（自有等价，替代 M3 DropdownMenu）：foundation
 * Popup 锚定在调用点 Box 下方、左对齐，按 miuix-glass popup
 * 官方 SafeMargin（12dp）在窗口内夹紧、放不下时翻到锚点上方；
 * 纵向内边距取官方 ContentPaddingVertical（8dp），入场用
 * GlassMotion popupEnter 弹簧缩放+淡入。
 */
@Composable
fun AnchoredMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    shape: Shape,
    containerColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (!expanded) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, GlassMotion.popupEnter())
    }
    val safeMarginPx = with(LocalDensity.current) {
        GlassPopupDefaults.SafeMargin.roundToPx()
    }
    Popup(
        popupPositionProvider = AnchoredMenuPositionProvider(safeMarginPx),
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Surface(
            modifier = modifier.graphicsLayer {
                val p = progress.value.coerceIn(0f, 1f)
                alpha = p
                scaleX = 0.9f + 0.1f * p
                scaleY = 0.9f + 0.1f * p
                transformOrigin = TransformOrigin(0f, 0f)
            },
            shape = shape,
            color = containerColor,
            shadowElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = GlassPopupDefaults.ContentPaddingVertical),
            ) {
                content()
            }
        }
    }
}

private class AnchoredMenuPositionProvider(
    private val safeMarginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = maxOf(safeMarginPx, windowSize.width - popupContentSize.width - safeMarginPx)
        val x = anchorBounds.left.coerceIn(minOf(safeMarginPx, maxX), maxX)
        val below = anchorBounds.bottom
        val above = anchorBounds.top - popupContentSize.height
        val maxY = maxOf(safeMarginPx, windowSize.height - popupContentSize.height - safeMarginPx)
        val y = when {
            below + popupContentSize.height <= windowSize.height - safeMarginPx -> below
            above >= safeMarginPx -> above
            else -> maxY
        }
        return IntOffset(x, y)
    }
}
