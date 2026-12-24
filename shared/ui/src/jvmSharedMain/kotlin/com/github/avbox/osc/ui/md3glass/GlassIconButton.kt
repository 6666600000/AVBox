package com.github.avbox.osc.ui.md3glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 顶栏按钮上下文：GlassTopAppBar 向 navigationIcon/actions
 * 子树提供 fill/stroke/size/style/material，
 * GlassIconButton inheritTopBarMaterial 时继承（对位 rc06
 * LocalGlassHeaderContext）。
 */
internal class GlassHeaderContext(
    val fill: Color,
    val stroke: EdgeStroke?,
    val size: Dp,
    val style: GlassStyle,
    val material: GlassMaterial?,
)

internal val LocalGlassHeaderContext =
    staticCompositionLocalOf<GlassHeaderContext?> { null }

/**
 * 图标按钮垫片：签名对位 rc06 `GlassIconButton`，圆形
 * tonal 实色钮（material3 FilledTonalIconButton 语义：
 * Role.Button、ripple、content 居中）。[fill] 显式实色
 * 优先，其次 [material] 容器色，再次顶栏继承，最后
 * secondaryContainer；恒深面由调用方传深色 material/stroke
 * 或恒深主题承接。[surfaceAlpha] 作用填充透明度。
 */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inheritTopBarMaterial: Boolean = true,
    backdrop: Backdrop? = null,
    surfaceAlpha: Float = 1f,
    style: GlassStyle = GlassDefaults.style(isDarkTheme()),
    material: GlassMaterial? = null,
    size: Dp = 44.dp,
    shape: Shape = CircleShape,
    fill: Color = Color.Unspecified,
    stroke: EdgeStroke? = null,
    shadow: GlassShadow? = null,
    content: @Composable () -> Unit,
) {
    val headerContext = if (inheritTopBarMaterial) {
        LocalGlassHeaderContext.current
    } else {
        null
    }
    val resolvedFill = when {
        fill != Color.Unspecified -> fill
        material?.containerColor != null &&
            material.containerColor != Color.Unspecified -> material.containerColor
        headerContext != null -> headerContext.fill
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    val resolvedStroke = stroke ?: headerContext?.stroke
    val resolvedSize = if (inheritTopBarMaterial && headerContext != null &&
        size == 44.dp
    ) {
        headerContext.size
    } else {
        size
    }
    Box(
        modifier = modifier
            .size(resolvedSize)
            .then(
                if (shadow != null) {
                    Modifier.shadow(
                        elevation = (shadow.radius / 8f).coerceIn(0f, 12f).dp,
                        shape = shape,
                        clip = false,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(resolvedFill.copy(alpha = resolvedFill.alpha * surfaceAlpha))
            .then(
                if (resolvedStroke != null) {
                    Modifier.border(resolvedStroke.width, resolvedStroke.color, shape)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            )
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides contentColorOn(resolvedFill),
        ) {
            content()
        }
    }
}
