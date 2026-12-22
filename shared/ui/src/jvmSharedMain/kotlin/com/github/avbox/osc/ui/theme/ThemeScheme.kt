package com.github.avbox.osc.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.materialkolor.InternalMaterialKolorApi
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.dynamiccolor.MaterialDynamicColors
import com.materialkolor.hct.Hct
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFidelity
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

fun ThemeConfig.isDark(systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    else -> systemDark
}

fun resolveThemeScheme(platformScheme: ColorScheme?, config: ThemeConfig, dark: Boolean): ColorScheme = when {
    config.source == ThemeSource.CUSTOM -> customScheme(config.seedArgb, dark, config.style)
    platformScheme != null -> platformScheme
    dark -> darkColorScheme()
    else -> lightColorScheme()
}

private val schemeCache = ConcurrentHashMap<Triple<Int, Boolean, PaletteStyle>, ColorScheme>()

/**
 * 种子色 → M3 ColorScheme。直用 material-color-utilities 6.1.0
 * （与 Miuix 0.9.5-rc06 内置同版）的 Scheme* + MaterialDynamicColors，
 * 等价于旧 material-kolor 的 dynamicColorScheme（SPEC_2021 默认）。
 * material-kolor 本体已移除：其 5.0.1 按 utilities 5 编译，与 Miuix
 * 强制的 utilities 6.1.0 运行时不兼容（DynamicScheme 包迁移）会闪退。
 */
@OptIn(InternalMaterialKolorApi::class)
fun customScheme(seedArgb: Int, isDark: Boolean, style: PaletteStyle): ColorScheme =
    schemeCache.getOrPut(Triple(seedArgb, isDark, style)) {
        val hct = Hct.fromInt(seedArgb)
        val scheme: DynamicScheme = when (style) {
            PaletteStyle.TonalSpot -> SchemeTonalSpot(hct, isDark, 0.0)
            PaletteStyle.Neutral -> SchemeNeutral(hct, isDark, 0.0)
            PaletteStyle.Vibrant -> SchemeVibrant(hct, isDark, 0.0)
            PaletteStyle.Expressive -> SchemeExpressive(hct, isDark, 0.0)
            PaletteStyle.Rainbow -> SchemeRainbow(hct, isDark, 0.0)
            PaletteStyle.FruitSalad -> SchemeFruitSalad(hct, isDark, 0.0)
            PaletteStyle.Monochrome -> SchemeMonochrome(hct, isDark, 0.0)
            PaletteStyle.Fidelity -> SchemeFidelity(hct, isDark, 0.0)
            PaletteStyle.Content -> SchemeContent(hct, isDark, 0.0)
        }
        val colors = MaterialDynamicColors()
        fun argb(color: com.materialkolor.dynamiccolor.DynamicColor) = Color(color.getArgb(scheme))
        val base = if (isDark) darkColorScheme() else lightColorScheme()
        base.copy(
            primary = argb(colors.primary),
            onPrimary = argb(colors.onPrimary),
            primaryContainer = argb(colors.primaryContainer),
            onPrimaryContainer = argb(colors.onPrimaryContainer),
            inversePrimary = argb(colors.inversePrimary),
            secondary = argb(colors.secondary),
            onSecondary = argb(colors.onSecondary),
            secondaryContainer = argb(colors.secondaryContainer),
            onSecondaryContainer = argb(colors.onSecondaryContainer),
            tertiary = argb(colors.tertiary),
            onTertiary = argb(colors.onTertiary),
            tertiaryContainer = argb(colors.tertiaryContainer),
            onTertiaryContainer = argb(colors.onTertiaryContainer),
            background = argb(colors.background),
            onBackground = argb(colors.onBackground),
            surface = argb(colors.surface),
            onSurface = argb(colors.onSurface),
            surfaceVariant = argb(colors.surfaceVariant),
            onSurfaceVariant = argb(colors.onSurfaceVariant),
            surfaceTint = argb(colors.surfaceTint),
            inverseSurface = argb(colors.inverseSurface),
            inverseOnSurface = argb(colors.inverseOnSurface),
            error = argb(colors.error),
            onError = argb(colors.onError),
            errorContainer = argb(colors.errorContainer),
            onErrorContainer = argb(colors.onErrorContainer),
            outline = argb(colors.outline),
            outlineVariant = argb(colors.outlineVariant),
            scrim = argb(colors.scrim),
            surfaceBright = argb(colors.surfaceBright),
            surfaceDim = argb(colors.surfaceDim),
            surfaceContainer = argb(colors.surfaceContainer),
            surfaceContainerHigh = argb(colors.surfaceContainerHigh),
            surfaceContainerHighest = argb(colors.surfaceContainerHighest),
            surfaceContainerLow = argb(colors.surfaceContainerLow),
            surfaceContainerLowest = argb(colors.surfaceContainerLowest),
            primaryFixed = argb(colors.primaryFixed),
            primaryFixedDim = argb(colors.primaryFixedDim),
            onPrimaryFixed = argb(colors.onPrimaryFixed),
            onPrimaryFixedVariant = argb(colors.onPrimaryFixedVariant),
            secondaryFixed = argb(colors.secondaryFixed),
            secondaryFixedDim = argb(colors.secondaryFixedDim),
            onSecondaryFixed = argb(colors.onSecondaryFixed),
            onSecondaryFixedVariant = argb(colors.onSecondaryFixedVariant),
            tertiaryFixed = argb(colors.tertiaryFixed),
            tertiaryFixedDim = argb(colors.tertiaryFixedDim),
            onTertiaryFixed = argb(colors.onTertiaryFixed),
            onTertiaryFixedVariant = argb(colors.onTertiaryFixedVariant),
        )
    }

private val previewCache = ConcurrentHashMap<Pair<Int, PaletteStyle>, ColorScheme>()

suspend fun previewThemeScheme(seedArgb: Int, style: PaletteStyle): ColorScheme {
    previewCache[seedArgb to style]?.let { return it }
    return withContext(Dispatchers.Default) {
        previewCache.getOrPut(seedArgb to style) {
            customScheme(seedArgb, isDark = false, style = style)
        }
    }
}
