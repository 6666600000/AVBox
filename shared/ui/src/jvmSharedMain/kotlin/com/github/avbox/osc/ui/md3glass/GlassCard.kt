package com.github.avbox.osc.ui.md3glass

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 卡片配色（对位 rc06 CardColors）。 */
class CardColors(
    val color: Color,
    val contentColor: Color,
)

/** 按压反馈类型（对位 rc06 PressFeedbackType；tonal 面仅保留档位）。 */
enum class PressFeedbackType {
    None,
    Sink,
    Tilt,
}

/** 卡片默认（数值对位 rc06 GlassCardDefaults，容器 tonal 实色）。 */
object GlassCardDefaults {
    val CornerRadius: Dp = 20.dp
    val InsideMargin: PaddingValues = PaddingValues(16.dp)

    @Composable
    @ReadOnlyComposable
    fun color(): Color = MaterialTheme.colorScheme.surfaceContainerHigh

    @Composable
    @ReadOnlyComposable
    fun colors(
        color: Color = color(),
        contentColor: Color = contentColorOn(color),
    ): CardColors = CardColors(color = color, contentColor = contentColor)
}

/**
 * 卡片垫片（无点击版）：签名对位 rc06 `GlassCard`，
 * material3 Card 承接，tonal 实色容器与抽屉/页面底拉开
 * 层级。[insideMargin] 为内容内边距。
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    insideMargin: PaddingValues = GlassCardDefaults.InsideMargin,
    colors: CardColors = GlassCardDefaults.colors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = colors.color,
            contentColor = colors.contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
            Column(modifier = Modifier.padding(insideMargin)) {
                content()
            }
        }
    }
}

/**
 * 卡片垫片（点击版）：[showIndication] 控制 ripple，
 * [onLongPress] 非空时启用长按，[holdDownState] 仅兼容
 * 参数（tonal 面无按压形变）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassCardDefaults.CornerRadius,
    insideMargin: PaddingValues = GlassCardDefaults.InsideMargin,
    colors: CardColors = GlassCardDefaults.colors(),
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = colors.color,
            contentColor = colors.contentColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
            Box(
                modifier = Modifier
                    .clip(shape)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = if (showIndication) ripple() else null,
                        role = Role.Button,
                        onClick = onClick,
                        onLongClick = onLongPress,
                    ),
            ) {
                Column(modifier = Modifier.padding(insideMargin)) {
                    content()
                }
            }
        }
    }
}
