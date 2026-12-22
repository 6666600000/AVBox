package com.github.avbox.osc.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * 播放区 MD3 Expressive 基础：播放 chrome 与播放弹窗恒为深色（压在视频上），
 * 不随浅色主题变浅块。已是深色主题时原样保留（含动态配色/纯黑）；
 * 浅色主题时以当前 primary 为种子派生同色相深色 scheme，动态配色不丢。
 */
@Composable
fun rememberPlayerDarkColorScheme(): ColorScheme {
    val current = MaterialTheme.colorScheme
    return remember(current) {
        if (current.surface.luminance() < 0.5f) {
            current
        } else {
            dynamicColorScheme(
                seedColor = current.primary,
                isDark = true,
                style = PaletteStyle.TonalSpot,
            )
        }
    }
}

@Composable
fun PlayerDarkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = rememberPlayerDarkColorScheme(),
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
        motionScheme = MaterialTheme.motionScheme,
    ) {
        // 播放区尺寸由 PlayerDims 设计单位决定，不让 M3 组件的 48dp 最小触摸
        // 尺寸撑大既有几何（触摸目标专项不在本次范围）。
        CompositionLocalProvider(
            LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
            content = content,
        )
    }
}

/** 条件深色包裹：同一抽屉在播放全屏恒深色、详情内跟随主题时共用内容。 */
@Composable
fun PlayerDarkThemeIf(enabled: Boolean, content: @Composable () -> Unit) {
    if (enabled) PlayerDarkTheme(content) else content()
}

/**
 * 字号走 PlayerDims 设计单位（车机缩放），字重/字族对齐 typography 角色；
 * lineHeight 置空避免固定 sp 行高在设计单位放大时裁切。
 */
@Composable
fun playerTypeStyle(role: TextStyle, sizeMm: Float): TextStyle =
    role.copy(fontSize = playerTextSize(sizeMm), lineHeight = TextUnit.Unspecified)

enum class PlayerChromeButtonKind { Standard, Filled, Tonal, TonalSelected }

/**
 * 播放 chrome 图标钮：Standard=IconButton、Filled=FilledIconButton(primary)、
 * Tonal=FilledTonalIconButton（中性深色容器，压视频）、
 * TonalSelected=FilledTonalIconButton 选中态（secondaryContainer）。
 * 带长按时 M3 IconButton 无长按通道，退回同形态圆钮 + 既有 press 手势，
 * 保证长按逻辑（如弹幕长按开关）不回归。图标套装由调用方传 iconRes 决定。
 */
@Composable
fun PlayerChromeIconButton(
    iconRes: DrawableResource,
    contentDescription: String?,
    box: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: PlayerChromeButtonKind = PlayerChromeButtonKind.Standard,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val buttonModifier = modifier
        .size(box)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    val icon: @Composable (Color) -> Unit = { tint ->
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
    if (onLongClick != null) {
        val container = when (kind) {
            PlayerChromeButtonKind.Filled -> scheme.primary
            PlayerChromeButtonKind.TonalSelected -> scheme.secondaryContainer
            PlayerChromeButtonKind.Tonal -> scheme.surfaceContainerHigh.copy(alpha = 0.85f)
            PlayerChromeButtonKind.Standard -> Color.Transparent
        }
        val content = when (kind) {
            PlayerChromeButtonKind.Filled -> scheme.onPrimary
            PlayerChromeButtonKind.TonalSelected -> scheme.onSecondaryContainer
            else -> scheme.onSurface
        }
        Box(
            modifier = buttonModifier
                .background(container, CircleShape)
                .playerPressEffect(onTap = onClick, onLongClick = onLongClick),
            contentAlignment = Alignment.Center,
        ) { icon(content) }
        return
    }
    when (kind) {
        PlayerChromeButtonKind.Standard -> IconButton(
            onClick = onClick,
            shapes = IconButtonDefaults.shapes(),
            modifier = buttonModifier,
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = scheme.onSurface,
                disabledContentColor = scheme.onSurface,
            ),
        ) { icon(scheme.onSurface) }

        PlayerChromeButtonKind.Filled -> FilledIconButton(
            onClick = onClick,
            shapes = IconButtonDefaults.shapes(),
            modifier = buttonModifier,
            enabled = enabled,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = scheme.primary,
                contentColor = scheme.onPrimary,
                disabledContainerColor = scheme.primary,
                disabledContentColor = scheme.onPrimary,
            ),
        ) { icon(scheme.onPrimary) }

        PlayerChromeButtonKind.Tonal -> FilledTonalIconButton(
            onClick = onClick,
            shapes = IconButtonDefaults.shapes(),
            modifier = buttonModifier,
            enabled = enabled,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = scheme.surfaceContainerHigh.copy(alpha = 0.85f),
                contentColor = scheme.onSurface,
                disabledContainerColor = scheme.surfaceContainerHigh.copy(alpha = 0.85f),
                disabledContentColor = scheme.onSurface,
            ),
        ) { icon(scheme.onSurface) }

        PlayerChromeButtonKind.TonalSelected -> FilledTonalIconButton(
            onClick = onClick,
            shapes = IconButtonDefaults.shapes(),
            modifier = buttonModifier,
            enabled = enabled,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                disabledContainerColor = scheme.secondaryContainer,
                disabledContentColor = scheme.onSecondaryContainer,
            ),
        ) { icon(scheme.onSecondaryContainer) }
    }
}
