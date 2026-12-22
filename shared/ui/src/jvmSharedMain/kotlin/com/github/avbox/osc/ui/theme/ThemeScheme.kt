package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.ThemeMode
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

fun ThemeConfig.isDark(systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    else -> systemDark
}

/**
 * 全局主题只保留一个强调色：背景、卡片、文字与次级容器均为固定中性纯色。
 * 旧的系统动态色与配色变体不再参与全局 scheme 生成。
 */
fun resolveThemeScheme(config: ThemeConfig, dark: Boolean): ColorScheme =
    pureColorScheme(config.seedArgb, dark, config.pureBlack)

private val pureSchemeCache = ConcurrentHashMap<Triple<Int, Boolean, Boolean>, ColorScheme>()

fun pureColorScheme(seedArgb: Int, dark: Boolean, pureBlack: Boolean = false): ColorScheme =
    pureSchemeCache.getOrPut(Triple(seedArgb, dark, pureBlack)) {
        buildPureColorScheme(seedArgb, dark, pureBlack)
    }

private fun buildPureColorScheme(seedArgb: Int, dark: Boolean, pureBlack: Boolean): ColorScheme {
    val palette = when {
        dark && pureBlack -> DarkPurePalette.copy(background = Color.Black, containerLowest = Color.Black)
        dark -> DarkPurePalette
        else -> LightPurePalette
    }
    val seed = Color(seedArgb).copy(alpha = 1f)
    val primary = seed.adjustForContrast(
        background = if (dark) palette.background else Color.White,
        lighten = dark,
    )
    val onPrimary = if (contrastRatio(primary, Color.White) >= contrastRatio(primary, Color.Black)) {
        Color.White
    } else {
        Color.Black
    }
    val primaryContainer = palette.card.blend(primary, 0.12f)
    val onPrimaryContainer = primary.adjustForContrast(primaryContainer, lighten = dark)
    val inversePrimary = seed.adjustForContrast(
        background = if (dark) Color.White else palette.inverseSurface,
        lighten = !dark,
    )
    val base = if (dark) darkColorScheme() else lightColorScheme()

    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = palette.secondary,
        onSecondary = palette.onSecondary,
        secondaryContainer = palette.secondaryContainer,
        onSecondaryContainer = palette.onSurface,
        tertiary = palette.tertiary,
        onTertiary = palette.onTertiary,
        tertiaryContainer = palette.tertiaryContainer,
        onTertiaryContainer = palette.onSurface,
        background = palette.background,
        onBackground = palette.onSurface,
        surface = palette.background,
        onSurface = palette.onSurface,
        surfaceVariant = palette.secondaryContainer,
        onSurfaceVariant = palette.onSurfaceVariant,
        surfaceTint = Color.Transparent,
        inverseSurface = palette.inverseSurface,
        inverseOnSurface = palette.inverseOnSurface,
        error = palette.error,
        onError = palette.onError,
        errorContainer = palette.errorContainer,
        onErrorContainer = palette.onErrorContainer,
        outline = palette.outline,
        outlineVariant = palette.outlineVariant,
        scrim = Color.Black,
        surfaceBright = palette.card,
        surfaceDim = palette.background,
        surfaceContainer = palette.secondaryContainer,
        surfaceContainerHigh = palette.containerHigh,
        surfaceContainerHighest = palette.containerHighest,
        surfaceContainerLow = palette.containerLow,
        surfaceContainerLowest = palette.containerLowest,
        primaryFixed = primaryContainer,
        primaryFixedDim = primary,
        onPrimaryFixed = onPrimaryContainer,
        onPrimaryFixedVariant = primary,
        secondaryFixed = palette.secondaryContainer,
        secondaryFixedDim = palette.secondary,
        onSecondaryFixed = palette.onSurface,
        onSecondaryFixedVariant = palette.secondary,
        tertiaryFixed = palette.tertiaryContainer,
        tertiaryFixedDim = palette.tertiary,
        onTertiaryFixed = palette.onSurface,
        onTertiaryFixedVariant = palette.tertiary,
    )
}

private data class PurePalette(
    val background: Color,
    val card: Color,
    val secondaryContainer: Color,
    val containerLowest: Color,
    val containerLow: Color,
    val containerHigh: Color,
    val containerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
)

private val LightPurePalette = PurePalette(
    background = Color(0xFFF7F7F8),
    card = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFEFF1),
    containerLowest = Color(0xFFFFFFFF),
    containerLow = Color(0xFFFBFBFC),
    containerHigh = Color(0xFFE7E7EA),
    containerHighest = Color(0xFFDFDFE3),
    onSurface = Color(0xFF1A1A1C),
    onSurfaceVariant = Color(0xFF6B6B70),
    secondary = Color(0xFF6B6B70),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF5F5F66),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE7E7EA),
    outline = Color(0xFF8A8A90),
    outlineVariant = Color(0xFFE2E2E6),
    inverseSurface = Color(0xFF1A1A1C),
    inverseOnSurface = Color(0xFFF2F2F4),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val DarkPurePalette = PurePalette(
    background = Color(0xFF101012),
    card = Color(0xFF1C1C1F),
    secondaryContainer = Color(0xFF2A2A2E),
    containerLowest = Color(0xFF0B0B0D),
    containerLow = Color(0xFF161619),
    containerHigh = Color(0xFF323237),
    containerHighest = Color(0xFF3A3A40),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFF9A9AA0),
    secondary = Color(0xFF9A9AA0),
    onSecondary = Color(0xFF101012),
    tertiary = Color(0xFFB8B8BE),
    onTertiary = Color(0xFF101012),
    tertiaryContainer = Color(0xFF323237),
    outline = Color(0xFF6E6E76),
    outlineVariant = Color(0xFF2E2E33),
    inverseSurface = Color(0xFFF2F2F4),
    inverseOnSurface = Color(0xFF1A1A1C),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

private fun Color.blend(other: Color, fraction: Float): Color = Color(
    red = red + (other.red - red) * fraction,
    green = green + (other.green - green) * fraction,
    blue = blue + (other.blue - blue) * fraction,
    alpha = 1f,
)

private fun Color.adjustForContrast(background: Color, lighten: Boolean): Color {
    var result = this
    val target = if (lighten) Color.White else Color.Black
    var step = 0
    while (contrastRatio(result, background) < 4.5f && step < 50) {
        result = result.blend(target, 0.04f)
        step++
    }
    return result
}

private fun contrastRatio(first: Color, second: Color): Float {
    val firstLuminance = first.relativeLuminance()
    val secondLuminance = second.relativeLuminance()
    return (max(firstLuminance, secondLuminance) + 0.05f) /
        (min(firstLuminance, secondLuminance) + 0.05f)
}

private fun Color.relativeLuminance(): Float {
    fun linear(channel: Float): Float =
        if (channel <= 0.04045f) channel / 12.92f
        else ((channel + 0.055f) / 1.055f).pow(2.4f)

    return 0.2126f * linear(red) + 0.7152f * linear(green) + 0.0722f * linear(blue)
}

private val contentSchemeCache = ConcurrentHashMap<Triple<Int, Boolean, PaletteStyle>, ColorScheme>()

/**
 * 内容氛围配色（海报/封面提取色）专用，不用于全局主题。
 */
fun customScheme(seedArgb: Int, isDark: Boolean, style: PaletteStyle): ColorScheme =
    contentSchemeCache.getOrPut(Triple(seedArgb, isDark, style)) {
        dynamicColorScheme(seedColor = Color(seedArgb), isDark = isDark, style = style)
    }

fun previewThemeScheme(seedArgb: Int): ColorScheme = pureColorScheme(seedArgb, dark = false)
