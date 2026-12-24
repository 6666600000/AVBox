package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.ButtonDefaults as M3ButtonDefaults
import androidx.compose.material3.Card as M3Card
import androidx.compose.material3.CardDefaults as M3CardDefaults
import androidx.compose.material3.LocalContentColor as M3LocalContentColor
import androidx.compose.material3.Surface as M3Surface
import androidx.compose.material3.TextButton as M3TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Button / TextButton / Card / Surface 垫片。
 * 形态数值（混合版效果图）：按钮全圆胶囊、卡圆角 28；
 * 故 ButtonDefaults.CornerRadius 取 999（全圆）、
 * CardDefaults.CornerRadius 取 28，存量显式传角的调用点不受影响，
 * 读 Defaults 常量做 clip/border 的调用点自动跟随新形态。
 */

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    // material3 Button 自带 ripple，无 indication 参数位；
    // 本参数仅保留签名面，传入值不生效（存量无调用点传它）。
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) colors.contentColor else colors.disabledContentColor,
    ) {
        M3Button(
            onClick = onClick,
            modifier = modifier.sizeIn(minWidth = minWidth, minHeight = minHeight),
            enabled = enabled,
            shape = RoundedCornerShape(cornerRadius),
            colors = M3ButtonDefaults.buttonColors(
                containerColor = colors.color,
                contentColor = colors.contentColor,
                disabledContainerColor = colors.disabledColor,
                disabledContentColor = colors.disabledContentColor,
            ),
            contentPadding = insideMargin,
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    CompositionLocalProvider(
        LocalContentColor provides if (enabled) colors.textColor else colors.disabledTextColor,
    ) {
        M3TextButton(
            onClick = onClick,
            modifier = modifier.sizeIn(minWidth = minWidth, minHeight = minHeight),
            enabled = enabled,
            shape = RoundedCornerShape(cornerRadius),
            colors = M3ButtonDefaults.textButtonColors(
                containerColor = colors.color,
                contentColor = colors.textColor,
                disabledContainerColor = colors.disabledColor,
                disabledContentColor = colors.disabledTextColor,
            ),
            contentPadding = insideMargin,
            interactionSource = interactionSource,
        ) {
            Text(
                text = text,
                style = textStyle ?: Md3Theme.textStyles.button,
                color = if (enabled) colors.textColor else colors.disabledTextColor,
            )
        }
    }
}

object ButtonDefaults {
    val MinWidth = 58.dp
    val MinHeight = 40.dp

    /** MD3ex 按钮全圆：999 与存量胶囊传参口径一致。 */
    val CornerRadius = 999.dp
    val InsideMargin = PaddingValues(horizontal = 16.dp, vertical = 13.dp)

    /**
     * 次级按钮色：存量 secondaryVariant 面 + onSecondaryVariant 字，
     * 经 Md3Colors 映射即 surfaceContainerHigh 面 + 主文字；
     * 禁用走 MD3 状态层（onSurface 12%/38%）。
     */
    @Composable
    fun buttonColors(
        color: Color = Md3Theme.colorScheme.secondaryVariant,
        disabledColor: Color = Md3Theme.colorScheme.disabledSecondaryVariant,
        contentColor: Color = Md3Theme.colorScheme.onSecondaryVariant,
        disabledContentColor: Color = Md3Theme.colorScheme.disabledOnSecondaryVariant,
    ): ButtonColors = remember(color, disabledColor, contentColor, disabledContentColor) {
        ButtonColors(color, disabledColor, contentColor, disabledContentColor)
    }

    /** 主按钮色：primary 实心 + onPrimary 字（混合版主操作档）。 */
    @Composable
    fun buttonColorsPrimary(
        color: Color = Md3Theme.colorScheme.primary,
        disabledColor: Color = Md3Theme.colorScheme.disabledPrimaryButton,
        contentColor: Color = Md3Theme.colorScheme.onPrimary,
        disabledContentColor: Color = Md3Theme.colorScheme.disabledOnPrimaryButton,
    ): ButtonColors = remember(color, disabledColor, contentColor, disabledContentColor) {
        ButtonColors(color, disabledColor, contentColor, disabledContentColor)
    }

    @Composable
    fun textButtonColors(
        color: Color = Md3Theme.colorScheme.secondaryVariant,
        disabledColor: Color = Md3Theme.colorScheme.disabledSecondaryVariant,
        textColor: Color = Md3Theme.colorScheme.onSecondaryVariant,
        disabledTextColor: Color = Md3Theme.colorScheme.disabledOnSecondaryVariant,
    ): TextButtonColors = remember(color, disabledColor, textColor, disabledTextColor) {
        TextButtonColors(color, disabledColor, textColor, disabledTextColor)
    }

    @Composable
    fun textButtonColorsPrimary(
        color: Color = Md3Theme.colorScheme.primary,
        disabledColor: Color = Md3Theme.colorScheme.disabledPrimaryButton,
        textColor: Color = Md3Theme.colorScheme.onPrimary,
        disabledTextColor: Color = Md3Theme.colorScheme.disabledOnPrimaryButton,
    ): TextButtonColors = remember(color, disabledColor, textColor, disabledTextColor) {
        TextButtonColors(color, disabledColor, textColor, disabledTextColor)
    }
}

@Immutable
data class ButtonColors(
    val color: Color,
    val disabledColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
)

@Immutable
data class TextButtonColors(
    val color: Color,
    val disabledColor: Color,
    val textColor: Color,
    val disabledTextColor: Color,
)

/**
 * 卡片：material3 Card，零投影（混合版靠面色分层，不靠阴影），
 * 内容 Column + insideMargin，contentColor 双路 provide。
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = CardDefaults.defaultColors(),
    content: @Composable ColumnScope.() -> Unit,
) {
    M3Card(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        colors = M3CardDefaults.cardColors(
            containerColor = colors.color,
            contentColor = colors.contentColor,
        ),
        elevation = M3CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colors.contentColor,
            M3LocalContentColor provides colors.contentColor,
        ) {
            Column(modifier = Modifier.padding(insideMargin), content = content)
        }
    }
}

/**
 * 可点卡重载：onClick/onLongPress 任一非空即可点，
 * showIndication 控制 ripple；holdDownState 以状态层近似。
 * 存量 pressFeedbackType 参数无调用点，未纳入签名（见回报）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = CardDefaults.defaultColors(),
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickable = onClick != null || onLongPress != null
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier = if (clickable) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = if (showIndication || holdDownState) ripple() else null,
            role = Role.Button,
            onClick = { onClick?.invoke() },
            onLongClick = onLongPress,
        )
    } else {
        Modifier
    }
    Card(
        modifier = modifier.then(clickModifier),
        cornerRadius = cornerRadius,
        insideMargin = insideMargin,
        colors = colors,
        content = content,
    )
}

object CardDefaults {
    /** 混合版卡圆角 28（效果图定版）。 */
    val CornerRadius = 28.dp
    val InsideMargin = PaddingValues(0.dp)

    @Composable
    fun defaultColors(
        color: Color = Md3Theme.colorScheme.surfaceContainer,
        contentColor: Color = Md3Theme.colorScheme.onSurfaceContainer,
    ): CardColors = remember(color, contentColor) {
        CardColors(color = color, contentColor = contentColor)
    }
}

@Immutable
data class CardColors(
    val color: Color,
    val contentColor: Color,
)

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = SurfaceDefaults.Shape,
    color: Color = Md3Theme.colorScheme.surface,
    contentColor: Color = Md3Theme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    content: @Composable () -> Unit,
) {
    M3Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = border,
        shadowElevation = shadowElevation,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = SurfaceDefaults.Shape,
    color: Color = Md3Theme.colorScheme.surface,
    contentColor: Color = Md3Theme.colorScheme.onSurface,
    border: BorderStroke? = null,
    shadowElevation: Dp = SurfaceDefaults.ShadowElevation,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable () -> Unit,
) {
    // material3 Surface(onClick) 无 indication 参数，内部 clickable
    // 读 LocalIndication；垫片签名保留 indication，经 CompositionLocal
    // 下发对位（默认即 LocalIndication.current，下发同值无行为变化）。
    CompositionLocalProvider(
        *buildList {
            if (indication != null) add(LocalIndication provides indication)
        }.toTypedArray(),
    ) {
        M3Surface(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            color = color,
            contentColor = contentColor,
            border = border,
            shadowElevation = shadowElevation,
            interactionSource = interactionSource,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

object SurfaceDefaults {
    val Shape: Shape = RectangleShape
    val ShadowElevation: Dp = 0.dp
}
