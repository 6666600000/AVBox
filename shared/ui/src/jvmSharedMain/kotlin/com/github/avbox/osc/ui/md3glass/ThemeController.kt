package com.github.avbox.osc.ui.md3glass

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** 配色模式（与 miuix 0.9.5-rc06 `ColorSchemeMode` 逐项对位）。 */
@Stable
enum class ColorSchemeMode {
    System,
    Light,
    Dark,
    MonetSystem,
    MonetLight,
    MonetDark,
}

/** 种子色配色风格（条目名与存量 PaletteStyle 一致，可 valueOf 映射）。 */
@Stable
enum class ThemePaletteStyle {
    TonalSpot,
    Neutral,
    Vibrant,
    Expressive,
    Rainbow,
    FruitSalad,
    Monochrome,
    Fidelity,
    Content,
    Cmf,
}

/** 种子色规格档（保留签名兼容；垫片派生不区分规格版本）。 */
@Stable
enum class ThemeColorSpec {
    Spec2021,
    Spec2025,
}

/**
 * 主题控制器垫片：签名对位 miuix `ThemeController`。
 * Light/Dark/System 直取传入色板；Monet 档以 [keyColor] 为种子
 * 手写 HSL 色调派生（色调档位对齐 rc06 MonetMapping 的
 * light/dark tone 表），不引 material-kolor（其与 utilities
 * 版本冲突致启动闪退的历史教训，见 Md3HybridTheme 注释）。
 * 无 keyColor 的 Monet 档退回传入的浅/深色板（无平台动态色
 * 通道，海报取色调用点恒传 keyColor）。
 */
@Stable
class ThemeController(
    colorSchemeMode: ColorSchemeMode = ColorSchemeMode.System,
    lightColors: Colors = lightColorScheme(),
    darkColors: Colors = darkColorScheme(),
    keyColor: Color? = null,
    colorSpec: ThemeColorSpec = ThemeColorSpec.Spec2021,
    paletteStyle: ThemePaletteStyle = ThemePaletteStyle.TonalSpot,
    isDark: Boolean? = null,
) {
    val colorSchemeMode: ColorSchemeMode by mutableStateOf(colorSchemeMode)
    val lightColors: Colors by mutableStateOf(lightColors)
    val darkColors: Colors by mutableStateOf(darkColors)
    val keyColor: Color? by mutableStateOf(keyColor)
    val colorSpec: ThemeColorSpec by mutableStateOf(colorSpec)
    val paletteStyle: ThemePaletteStyle by mutableStateOf(paletteStyle)
    val isDark: Boolean? by mutableStateOf(isDark)

    @Composable
    fun currentColors(): Colors = when (colorSchemeMode) {
        ColorSchemeMode.System -> {
            val dark = isDark ?: isSystemInDarkTheme()
            if (dark) darkColors else lightColors
        }

        ColorSchemeMode.Light -> lightColors

        ColorSchemeMode.Dark -> darkColors

        ColorSchemeMode.MonetSystem -> dynamicColors(isDark ?: isSystemInDarkTheme())

        ColorSchemeMode.MonetLight -> dynamicColors(dark = false)

        ColorSchemeMode.MonetDark -> dynamicColors(dark = true)
    }

    @Composable
    private fun dynamicColors(dark: Boolean): Colors {
        val seed = keyColor ?: return if (dark) darkColors else lightColors
        return remember(seed, paletteStyle, dark) {
            colorsFromSeed(seed, paletteStyle, dark)
        }
    }
}

/** 一条 HSL 色调阶：固定色相/饱和度，按 tone（0..100）取色。 */
private class TonalScale(
    private val hue: Float,
    private val saturation: Float,
) {
    fun tone(tone: Int): Color =
        Color.hsl(hue, saturation.coerceIn(0f, 1f), (tone / 100f).coerceIn(0f, 1f))
}

private fun Color.toHsl(): Triple<Float, Float, Float> {
    val r = red
    val g = green
    val b = blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val lightness = (maxC + minC) / 2f
    val delta = maxC - minC
    if (delta == 0f) return Triple(0f, 0f, lightness)
    val saturation = if (lightness > 0.5f) {
        delta / (2f - maxC - minC)
    } else {
        delta / (maxC + minC)
    }
    val hue = when (maxC) {
        r -> 60f * (((g - b) / delta) % 6f)
        g -> 60f * ((b - r) / delta + 2f)
        else -> 60f * ((r - g) / delta + 4f)
    }
    return Triple((hue + 360f) % 360f, saturation, lightness)
}

/**
 * 种子色 → Colors：primary/secondary/tertiary/neutral/
 * neutralVariant/error 六阶，饱和度按风格缩放（Neutral 弱、
 * Vibrant/Expressive 强、Monochrome 去色），角色 tone 档
 * 对齐 rc06 MonetMapping（primary 42/78、primaryContainer
 * 90/32、surface 97/7、surfaceContainer 94/15 等），使
 * Hero/详情海报取色的深棕画布、secondary 圆钮等显式用色点
 * 明度关系不变。HSL lightness 与 HCT tone 非同一标尺，
 * 为近似派生，实机色感待验证。
 */
internal fun colorsFromSeed(
    seed: Color,
    paletteStyle: ThemePaletteStyle,
    dark: Boolean,
): Colors {
    val (hue, seedSaturation, _) = seed.toHsl()
    val primarySaturation = when (paletteStyle) {
        ThemePaletteStyle.Monochrome -> 0f
        ThemePaletteStyle.Neutral -> min(seedSaturation * 0.35f, 0.18f)
        ThemePaletteStyle.TonalSpot -> min(seedSaturation * 0.75f, 0.72f)
        ThemePaletteStyle.Content, ThemePaletteStyle.Fidelity -> seedSaturation
        ThemePaletteStyle.Vibrant, ThemePaletteStyle.Expressive,
        ThemePaletteStyle.Rainbow, ThemePaletteStyle.FruitSalad,
        ThemePaletteStyle.Cmf,
        -> min(seedSaturation * 1.25f, 1f)
    }
    val tertiaryHueShift = when (paletteStyle) {
        ThemePaletteStyle.Expressive -> 120f
        ThemePaletteStyle.FruitSalad -> -50f
        else -> 60f
    }
    val primaryPalette = TonalScale(hue, primarySaturation)
    val secondaryPalette = TonalScale(hue, primarySaturation * 0.35f)
    val tertiaryPalette = TonalScale((hue + tertiaryHueShift + 360f) % 360f, primarySaturation * 0.7f)
    val neutralPalette = TonalScale(hue, min(primarySaturation * 0.12f, 0.08f))
    val neutralVariantPalette = TonalScale(hue, min(primarySaturation * 0.25f, 0.16f))
    val errorPalette = TonalScale(25f, 0.75f)

    fun TonalScale.color(light: Int, darkTone: Int): Color =
        tone(if (dark) darkTone else light)

    val primary = primaryPalette.color(42, 78)
    val onPrimary = primaryPalette.color(100, 14)
    val disabledPrimary = neutralPalette.color(90, 24)
    val disabledForeground = neutralPalette.color(72, 43)
    val onSurface = neutralPalette.color(10, 94)
    val surfaceContainer = neutralPalette.color(94, 15)
    val surfaceContainerHigh = neutralPalette.color(92, 17)
    val surfaceContainerHighest = neutralPalette.color(87, 22)
    val onSurfaceVariant = neutralVariantPalette.color(42, 77)

    return Colors(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryPalette.color(36, 85),
        onPrimaryVariant = onPrimary,
        error = errorPalette.color(40, 80),
        onError = errorPalette.color(100, 20),
        errorContainer = errorPalette.color(92, 28),
        onErrorContainer = errorPalette.color(15, 94),
        disabledPrimary = disabledPrimary,
        disabledOnPrimary = disabledForeground,
        disabledPrimaryButton = disabledPrimary,
        disabledOnPrimaryButton = disabledForeground,
        disabledPrimarySlider = neutralPalette.color(83, 32),
        primaryContainer = primaryPalette.color(90, 32),
        onPrimaryContainer = primaryPalette.color(15, 94),
        secondary = neutralVariantPalette.color(88, 32),
        onSecondary = neutralVariantPalette.color(47, 78),
        secondaryVariant = surfaceContainerHigh,
        onSecondaryVariant = onSurface,
        disabledSecondary = neutralPalette.color(91, 21),
        disabledOnSecondary = disabledForeground,
        disabledSecondaryVariant = neutralPalette.color(95, 14),
        disabledOnSecondaryVariant = disabledForeground,
        secondaryContainer = neutralPalette.color(90, 25),
        onSecondaryContainer = neutralPalette.color(68, 50),
        secondaryContainerVariant = secondaryPalette.color(86, 35),
        onSecondaryContainerVariant = secondaryPalette.color(25, 90),
        tertiaryContainer = tertiaryPalette.color(91, 29),
        onTertiaryContainer = tertiaryPalette.color(22, 91),
        tertiaryContainerVariant = tertiaryPalette.color(86, 35),
        background = neutralPalette.color(98, 6),
        onBackground = onSurface,
        onBackgroundVariant = primary,
        surface = neutralPalette.color(97, 7),
        onSurface = onSurface,
        surfaceVariant = neutralPalette.color(89, 9),
        onSurfaceSecondary = onSurface.copy(alpha = 0.8f),
        onSurfaceVariantSummary = onSurface.copy(alpha = 0.65f),
        onSurfaceVariantActions = onSurface.copy(alpha = 0.45f),
        disabledOnSurface = disabledForeground,
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = onSurface,
        onSurfaceContainerVariant = onSurfaceVariant,
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceVariant,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurfaceContainerHighest = onSurface,
        outline = neutralVariantPalette.color(54, 57),
        dividerLine = neutralPalette.color(83, 25),
        windowDimming = Color.Black.copy(alpha = if (dark) 0.6f else 0.3f),
        sliderKeyPoint = neutralVariantPalette.color(65, 55).copy(alpha = 0.3f),
        sliderKeyPointForeground = primaryPalette.color(70, 62),
        sliderBackground = onSurface.copy(alpha = if (dark) 0.15f else 0.06f),
    )
}

/** 当前 MaterialTheme 是否深色档（以 surface 明度判定，恒深包装亦成立）。 */
@Composable
@ReadOnlyComposable
internal fun isDarkTheme(): Boolean =
    MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** 容器色之上的内容色：深容器白字、浅容器近黑字（自定义容器色亦成立）。 */
internal fun contentColorOn(container: Color): Color =
    if (container.luminance() < 0.5f) Color.White else Color(0xFF111111)

/** 两色明度差（描边/分隔的可见性粗判）。 */
internal fun luminanceDistance(a: Color, b: Color): Float =
    abs(a.luminance() - b.luminance())
