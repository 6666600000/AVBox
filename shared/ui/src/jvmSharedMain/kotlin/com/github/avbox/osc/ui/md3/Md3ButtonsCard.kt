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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button as M3Button
import androidx.compose.material3.ButtonDefaults as M3ButtonDefaults
import androidx.compose.material3.Card as M3Card
import androidx.compose.material3.CardDefaults as M3CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton as M3ExtendedFab
import androidx.compose.material3.FloatingActionButton as M3Fab
import androidx.compose.material3.LargeFloatingActionButton as M3LargeFab
import androidx.compose.material3.MediumFloatingActionButton as M3MediumFab
import androidx.compose.material3.SmallFloatingActionButton as M3SmallFab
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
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
        // 默认全圆走原生 ButtonShapes 按压形变（Expressive），
        // 显式传角的存量调用点保持固定圆角。
        val buttonColors = M3ButtonDefaults.buttonColors(
            containerColor = colors.color,
            contentColor = colors.contentColor,
            disabledContainerColor = colors.disabledColor,
            disabledContentColor = colors.disabledContentColor,
        )
        if (cornerRadius == ButtonDefaults.CornerRadius) {
            M3Button(
                onClick = onClick,
                shapes = M3ButtonDefaults.shapes(),
                modifier = modifier.sizeIn(minWidth = minWidth, minHeight = minHeight),
                enabled = enabled,
                colors = buttonColors,
                contentPadding = insideMargin,
                interactionSource = interactionSource,
                content = content,
            )
            return@CompositionLocalProvider
        }
        M3Button(
            onClick = onClick,
            modifier = modifier.sizeIn(minWidth = minWidth, minHeight = minHeight),
            enabled = enabled,
            shape = RoundedCornerShape(cornerRadius),
            colors = buttonColors,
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
    insideMargin: PaddingValues = ButtonDefaults.TextButtonInsideMargin,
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

/**
 * 加载钮（组件统一批 4 合并 TraktPrimaryButton/TmdbTestButton）：
 * 运行中保持本钮容器色不因 disabled 变灰 + 18dp spinner；
 * 非运行禁用走正常禁用灰。[primary]=true 为 primary 实心档，
 * false 为 secondaryContainer tonal 档。
 */
@Composable
fun LoadingButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    val scheme = Md3Theme.colorScheme
    val container = if (primary) scheme.primary else scheme.secondaryContainer
    val content = if (primary) scheme.onPrimary else scheme.onSecondaryContainer
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = if (loading) {
            // 运行钮 disabled 槽位回填本色，防变灰误读为不可用。
            ButtonDefaults.buttonColors(
                color = container,
                disabledColor = container,
                contentColor = content,
                disabledContentColor = content,
            )
        } else if (primary) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors(
                color = container,
                contentColor = content,
            )
        },
    ) {
        if (loading) {
            LoadingIndicator(
                modifier = Modifier.size(18.dp),
                color = content,
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = Md3Theme.textStyles.labelLarge)
    }
}

object ButtonDefaults {
    val MinWidth = 58.dp
    val MinHeight = 40.dp

    /** MD3ex 按钮全圆：999 与存量胶囊传参口径一致。 */
    val CornerRadius = 999.dp
    /** MD3 Button 高 40、横内距 24、纵内距 8、labelLarge 14/20。 */
    val InsideMargin = PaddingValues(horizontal = 24.dp, vertical = 8.dp)

    /** MD3 TextButton 横内距 12、纵内距 8。 */
    val TextButtonInsideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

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

    /** MD3 TextButton：透明容器 + primary 文字 + state layer。 */
    @Composable
    fun textButtonColors(
        color: Color = Color.Transparent,
        disabledColor: Color = Color.Transparent,
        textColor: Color = Md3Theme.colorScheme.primary,
        disabledTextColor: Color = Md3Theme.colorScheme.disabledOnSecondaryVariant,
    ): TextButtonColors = remember(color, disabledColor, textColor, disabledTextColor) {
        TextButtonColors(color, disabledColor, textColor, disabledTextColor)
    }

    /** 同 [textButtonColors]（旧实心档按全规范清除，保留工厂名）。 */
    @Composable
    fun textButtonColorsPrimary(
        color: Color = Color.Transparent,
        disabledColor: Color = Color.Transparent,
        textColor: Color = Md3Theme.colorScheme.primary,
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
    showIndication: Boolean = true,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // holdDownState（弹窗打开时锚点保持按压态）以 onSurface
    // 8% 状态层叠容器色近似；可点卡恒有 ripple/state layer
    // （showIndication 保留签名面，false 不再关反馈，全规范 B3）。
    val container = if (holdDownState) {
        Md3Theme.colorScheme.onSurface.copy(alpha = 0.08f).compositeOver(colors.color)
    } else {
        colors.color
    }
    val cardColors = M3CardDefaults.cardColors(
        containerColor = container,
        contentColor = colors.contentColor,
    )
    val shape = RoundedCornerShape(cornerRadius)
    val elevation = M3CardDefaults.cardElevation(defaultElevation = 0.dp)
    val body: @Composable () -> Unit = {
        CompositionLocalProvider(
            LocalContentColor provides colors.contentColor,
            M3LocalContentColor provides colors.contentColor,
        ) {
            Column(modifier = Modifier.padding(insideMargin), content = content)
        }
    }
    when {
        onClick != null && onLongPress == null -> M3Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = cardColors,
            elevation = elevation,
            content = { body() },
        )
        onClick != null || onLongPress != null -> {
            val interactionSource = remember { MutableInteractionSource() }
            M3Card(
                modifier = modifier.combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    role = Role.Button,
                    onClick = { onClick?.invoke() },
                    onLongClick = onLongPress,
                ),
                shape = shape,
                colors = cardColors,
                elevation = elevation,
                content = { body() },
            )
        }
        else -> M3Card(
            modifier = modifier,
            shape = shape,
            colors = cardColors,
            elevation = elevation,
            content = { body() },
        )
    }
}

object CardDefaults {
    /** 混合版卡圆角 28（效果图定版）。 */
    val CornerRadius = 28.dp
    val InsideMargin = PaddingValues(0.dp)

    /** tonal 卡内距（原 TonalCardDefaults.InsideMargin，批 4 合并保留）。 */
    val TonalInsideMargin = PaddingValues(16.dp)

    @Composable
    fun defaultColors(
        color: Color = Md3Theme.colorScheme.surfaceContainer,
        contentColor: Color = Md3Theme.colorScheme.onSurfaceContainer,
    ): CardColors = remember(color, contentColor) {
        CardColors(color = color, contentColor = contentColor)
    }

    /**
     * tonal 卡色（原 md3host TonalCardDefaults.colors，批 4 合并）：
     * 内容色按容器明度派生（暗面白字/亮面 #111111），与
     * [defaultColors] 的 onSurfaceContainer 角色色在深色下
     * 差一档（纯白 vs #F5F5F5），存量 tonal 调用点走此工厂
     * 保持原样。
     */
    @Composable
    fun tonalColors(
        color: Color = Md3Theme.colorScheme.surfaceContainer,
        contentColor: Color = if (color.luminance() < 0.5f) {
            Color.White
        } else {
            Color(0xFF111111)
        },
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

/**
 * FAB 家族（全规范批 2 新增原语）：原生 material3
 * Small/Medium/Large/Extended，容器 primaryContainer、
 * 内容 onPrimaryContainer（混合版选中浅容器档），
 * 形状/形变/状态层走原生 Expressive token。
 * 现无业务调用点，供骨架/页面批次接入。
 */
@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
    contentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
    content: @Composable () -> Unit,
) {
    M3Fab(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}

@Composable
fun SmallFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
    contentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
    content: @Composable () -> Unit,
) {
    M3SmallFab(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}

@Composable
fun MediumFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
    contentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
    content: @Composable () -> Unit,
) {
    M3MediumFab(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}

@Composable
fun LargeFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
    contentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
    content: @Composable () -> Unit,
) {
    M3LargeFab(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}

@Composable
fun ExtendedFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
    contentColor: Color = Md3Theme.colorScheme.onPrimaryContainer,
    content: @Composable RowScope.() -> Unit,
) {
    M3ExtendedFab(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        content = content,
    )
}
