package com.github.avbox.osc.ui.md3host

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
 * 顶栏按钮上下文：Md3TopAppBar 向 navigationIcon/actions
 * 子树提供 fill/stroke/size/style/material，
 * TonalIconButton inheritTopBarMaterial 时继承（对位 rc06
 * LocalTopBarHeaderContext）。
 */
internal class TopBarHeaderContext(
    val fill: Color,
    val stroke: EdgeStroke?,
    val size: Dp,
    val style: TonalStyle,
    val material: TonalMaterial?,
)

internal val LocalTopBarHeaderContext =
    staticCompositionLocalOf<TopBarHeaderContext?> { null }

/**
 * 图标按钮垫片：签名对位 rc06 `TonalIconButton`，圆形
 * tonal 实色钮（material3 FilledTonalIconButton 语义：
 * Role.Button、ripple、content 居中）。[fill] 显式实色
 * 优先，其次 [material] 容器色，再次顶栏继承，最后
 * surfaceContainerHigh 灰面；恒深面由调用方传深色 material/stroke
 * 或恒深主题承接。[surfaceAlpha] 作用填充透明度。
 */
@Composable
fun TonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inheritTopBarMaterial: Boolean = true,
    surfaceAlpha: Float = 1f,
    style: TonalStyle = TonalDefaults.style(isDarkTheme()),
    material: TonalMaterial? = null,
    size: Dp = 48.dp,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    fill: Color = Color.Unspecified,
    stroke: EdgeStroke? = null,
    shadow: TonalShadow? = null,
    content: @Composable () -> Unit,
) {
    val headerContext = if (inheritTopBarMaterial) {
        LocalTopBarHeaderContext.current
    } else {
        null
    }
    val resolvedFill = when {
        fill != Color.Unspecified -> fill
        material?.containerColor != null &&
            material.containerColor != Color.Unspecified -> material.containerColor
        headerContext != null -> headerContext.fill
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val resolvedStroke = stroke ?: headerContext?.stroke
    val resolvedSize = if (inheritTopBarMaterial && headerContext != null &&
        size == 48.dp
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
            .background(
                if (enabled) {
                    resolvedFill.copy(alpha = resolvedFill.alpha * surfaceAlpha)
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                },
            )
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
                enabled = enabled,
                onClick = onClick,
            )
            .semantics { role = Role.Button },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
        ) {
            content()
        }
    }
}
