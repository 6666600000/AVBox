package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Badge as M3Badge
import androidx.compose.material3.BadgedBox as M3BadgedBox
import androidx.compose.material3.HorizontalDivider as M3HorizontalDivider
import androidx.compose.material3.FilledIconButton as M3FilledIconButton
import androidx.compose.material3.FilledTonalIconButton as M3FilledTonalIconButton
import androidx.compose.material3.Icon as M3Icon
import androidx.compose.material3.IconButton as M3IconButton
import androidx.compose.material3.IconButtonDefaults as M3IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton as M3OutlinedIconButton
import androidx.compose.material3.LocalContentColor as M3LocalContentColor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

/**
 * Text / Icon / IconButton / SmallTitle / HorizontalDivider /
 * DropdownArrowEndAction / Badge 垫片。签名对位存量 basic 调用点，
 * 内部走 foundation BasicText 与 material3 Icon/Badge/Divider。
 */

/** 内容色解析：显式色 > style 色 > 本包 LocalContentColor > material3 内容色。 */
@Composable
@ReadOnlyComposable
internal fun resolveContentColor(color: Color, styleColor: Color = Color.Unspecified): Color =
    color.takeOrElse {
        styleColor.takeOrElse {
            LocalContentColor.current.takeOrElse { M3LocalContentColor.current }
        }
    }

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = Md3Theme.textStyles.main,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(
            color = resolveContentColor(color, style.color),
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign ?: TextAlign.Unspecified,
            lineHeight = lineHeight,
            fontFamily = fontFamily,
            textDecoration = textDecoration,
            fontStyle = fontStyle,
            letterSpacing = letterSpacing,
        ),
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        autoSize = autoSize,
    )
}

/** ColorProducer 重载：组合期求值（无存量调用点，保留签名面）。 */
@Composable
fun Text(
    text: String,
    color: ColorProducer,
    modifier: Modifier = Modifier,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = Md3Theme.textStyles.main,
) {
    Text(
        text = text,
        modifier = modifier,
        color = color(),
        autoSize = autoSize,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = Md3Theme.textStyles.main,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = style.merge(
            color = resolveContentColor(color, style.color),
            fontSize = fontSize,
            fontWeight = fontWeight,
            textAlign = textAlign ?: TextAlign.Unspecified,
            lineHeight = lineHeight,
            fontFamily = fontFamily,
            textDecoration = textDecoration,
            fontStyle = fontStyle,
            letterSpacing = letterSpacing,
        ),
        onTextLayout = onTextLayout,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        inlineContent = inlineContent,
        autoSize = autoSize,
    )
}

@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    M3Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolveContentColor(tint),
    )
}

@Composable
fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    M3Icon(
        bitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolveContentColor(tint),
    )
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    M3Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolveContentColor(tint),
    )
}

/** ColorProducer tint 重载：组合期求值（无存量调用点，保留签名面）。 */
@Composable
fun Icon(
    painter: Painter,
    tint: ColorProducer?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    M3Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolveContentColor(tint?.invoke() ?: Color.Unspecified),
    )
}

/**
 * 图标按钮：MD3 触控 48dp。默认几何走原生 IconButton
 * （state layer/形变/disabled 派生全原生）；显式传
 * backgroundColor 时走 FilledTonal 语义面（灰面填充），
 * 显式改 minWidth/minHeight/cornerRadius 的存量调用点
 * 保持参数几何 + ripple。holdDownState 以 8% 状态层近似。
 */
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val defaultGeometry = minWidth == IconButtonDefaults.MinWidth &&
        minHeight == IconButtonDefaults.MinHeight &&
        cornerRadius == IconButtonDefaults.CornerRadius
    if (defaultGeometry && !holdDownState) {
        if (backgroundColor == Color.Unspecified) {
            M3IconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                content = content,
            )
        } else {
            M3FilledTonalIconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = M3IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = backgroundColor,
                ),
                content = content,
            )
        }
        return
    }
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(cornerRadius)
    val stateLayer = if (holdDownState) {
        resolveContentColor(Color.Unspecified).copy(alpha = 0.08f)
    } else {
        Color.Transparent
    }
    Box(
        modifier = modifier
            .sizeIn(minWidth = minWidth, minHeight = minHeight)
            .clip(shape)
            .then(
                if (backgroundColor != Color.Unspecified) {
                    Modifier.background(backgroundColor, shape)
                } else {
                    Modifier
                },
            )
            .background(stateLayer, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Filled IconButton（primary 容器档，全规范批 2 新增变体）。 */
@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    M3FilledIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        content = content,
    )
}

/** FilledTonal IconButton（灰面档，全规范批 2 新增变体）。 */
@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    M3FilledTonalIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = M3IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = Md3Theme.colorScheme.surfaceContainerHigh,
            contentColor = Md3Theme.colorScheme.onSurface,
        ),
        content = content,
    )
}

/** Outlined IconButton（全规范批 2 新增变体）。 */
@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    M3OutlinedIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        content = content,
    )
}

object IconButtonDefaults {
    /** MD3 触控目标 48dp。 */
    val MinWidth = 48.dp
    val MinHeight = 48.dp
    val CornerRadius = 48.dp
}

/** 分组小标题：titleSmall 14 Medium，默认横内距 16（MD3 compact 边距）。 */
@Composable
fun SmallTitle(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = Md3Theme.colorScheme.onBackgroundVariant,
    insideMargin: PaddingValues = SmallTitleDefaults.InsideMargin,
) {
    Text(
        text = text,
        modifier = modifier.padding(insideMargin),
        // 分组标题 14 SemiBold（设置精致化⑦）。
        style = Md3Theme.textStyles.titleSmall.copy(
            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        ),
        color = textColor,
    )
}

object SmallTitleDefaults {
    val InsideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
}

@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = DividerDefaults.Thickness,
    color: Color = DividerDefaults.DividerColor,
) {
    M3HorizontalDivider(modifier = modifier, thickness = thickness, color = color)
}

object DividerDefaults {
    /** MD3 Divider 1dp outlineVariant。 */
    val Thickness = 1.dp

    val DividerColor: Color
        @Composable
        @ReadOnlyComposable
        get() = Md3Theme.colorScheme.dividerLine
}

/** 下拉行尾箭头：unfold_more 20dp（设置精致化⑥，与跳转 chevron 区分）。 */
@Composable
fun RowScope.DropdownArrowEndAction(
    actionColor: Color,
    modifier: Modifier = Modifier,
    expanded: Boolean = false,
) {
    // 展开旋转 180°（spatial；UnfoldMore 上下对称，
    // 与 Md3DropdownPreference 同口径）。
    val rotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion
            .defaultSpatial(),
        label = "dropdownArrow",
    )
    Icon(
        painter = rememberSymbolPainter(Md3Icons.Symbol.UnfoldMore),
        contentDescription = null,
        tint = actionColor,
        modifier = modifier
            .align(Alignment.CenterVertically)
            // 与跳转 chevron 同档 24dp（旧 20dp 偏小）。
            .size(24.dp)
            .graphicsLayer {
                rotationZ = rotation
            },
    )
}

@Composable
fun BadgedBox(
    badge: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    M3BadgedBox(badge = badge, modifier = modifier, content = content)
}

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    containerColor: Color = BadgeDefaults.containerColor,
    contentColor: Color = BadgeDefaults.contentColor,
    content: @Composable (RowScope.() -> Unit)? = null,
) {
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        M3LocalContentColor provides contentColor,
    ) {
        M3Badge(
            modifier = modifier,
            containerColor = containerColor,
            contentColor = contentColor,
            content = content,
        )
    }
}

object BadgeDefaults {
    val Size = 6.dp
    val LargeSize = 16.dp

    val containerColor: Color
        @Composable
        @ReadOnlyComposable
        get() = Md3Theme.colorScheme.error

    val contentColor: Color
        @Composable
        @ReadOnlyComposable
        get() = Md3Theme.colorScheme.onError
}

/** 圆形底（内部共用）：搜索清除钮等。触控 48dp、视觉圆 24dp。 */
@Composable
internal fun CircleIconButton(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 24.dp),
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(containerColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
