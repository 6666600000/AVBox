package com.github.avbox.osc.ui.md3host

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.graphics.Color

/**
 * MD3ex 垫片色板：角色集合与 miuix 0.9.5-rc06 `Colors` 逐项对位
 * （存量 MiuixBridge 以全角色命名参数构造、DetailHero/HomePage
 * 读 primaryContainer/surface/surfaceContainer/secondary 等），
 * 使 import 切换后调用点零改动。数值默认同 MD3ex 混合版色板（与 MiuixBridge 显式传入值一致，
 * secondaryContainer 统一为选中容器）；种子色派生见 ThemeController 的 Monet 档
 * （手写 HSL 色调派生，不引 material-kolor）。
 */
@Stable
class Colors(
    primary: Color,
    onPrimary: Color,
    primaryVariant: Color,
    onPrimaryVariant: Color,
    error: Color,
    onError: Color,
    errorContainer: Color,
    onErrorContainer: Color,
    disabledPrimary: Color,
    disabledOnPrimary: Color,
    disabledPrimaryButton: Color,
    disabledOnPrimaryButton: Color,
    disabledPrimarySlider: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryVariant: Color,
    onSecondaryVariant: Color,
    disabledSecondary: Color,
    disabledOnSecondary: Color,
    disabledSecondaryVariant: Color,
    disabledOnSecondaryVariant: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    secondaryContainerVariant: Color,
    onSecondaryContainerVariant: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    tertiaryContainerVariant: Color,
    background: Color,
    onBackground: Color,
    onBackgroundVariant: Color,
    surface: Color,
    onSurface: Color,
    surfaceVariant: Color,
    onSurfaceSecondary: Color,
    onSurfaceVariantSummary: Color,
    onSurfaceVariantActions: Color,
    disabledOnSurface: Color,
    surfaceContainer: Color,
    onSurfaceContainer: Color,
    onSurfaceContainerVariant: Color,
    surfaceContainerHigh: Color,
    onSurfaceContainerHigh: Color,
    surfaceContainerHighest: Color,
    onSurfaceContainerHighest: Color,
    outline: Color,
    dividerLine: Color,
    windowDimming: Color,
    sliderKeyPoint: Color,
    sliderKeyPointForeground: Color,
    sliderBackground: Color,
) {
    var primary by mutableStateOf(primary, structuralEqualityPolicy())
        internal set
    var onPrimary by mutableStateOf(onPrimary, structuralEqualityPolicy())
        internal set
    var primaryVariant by mutableStateOf(primaryVariant, structuralEqualityPolicy())
        internal set
    var onPrimaryVariant by mutableStateOf(onPrimaryVariant, structuralEqualityPolicy())
        internal set
    var error by mutableStateOf(error, structuralEqualityPolicy())
        internal set
    var onError by mutableStateOf(onError, structuralEqualityPolicy())
        internal set
    var errorContainer by mutableStateOf(errorContainer, structuralEqualityPolicy())
        internal set
    var onErrorContainer by mutableStateOf(onErrorContainer, structuralEqualityPolicy())
        internal set
    var disabledPrimary by mutableStateOf(disabledPrimary, structuralEqualityPolicy())
        internal set
    var disabledOnPrimary by mutableStateOf(disabledOnPrimary, structuralEqualityPolicy())
        internal set
    var disabledPrimaryButton by mutableStateOf(disabledPrimaryButton, structuralEqualityPolicy())
        internal set
    var disabledOnPrimaryButton by mutableStateOf(disabledOnPrimaryButton, structuralEqualityPolicy())
        internal set
    var disabledPrimarySlider by mutableStateOf(disabledPrimarySlider, structuralEqualityPolicy())
        internal set
    var primaryContainer by mutableStateOf(primaryContainer, structuralEqualityPolicy())
        internal set
    var onPrimaryContainer by mutableStateOf(onPrimaryContainer, structuralEqualityPolicy())
        internal set
    var secondary by mutableStateOf(secondary, structuralEqualityPolicy())
        internal set
    var onSecondary by mutableStateOf(onSecondary, structuralEqualityPolicy())
        internal set
    var secondaryVariant by mutableStateOf(secondaryVariant, structuralEqualityPolicy())
        internal set
    var onSecondaryVariant by mutableStateOf(onSecondaryVariant, structuralEqualityPolicy())
        internal set
    var disabledSecondary by mutableStateOf(disabledSecondary, structuralEqualityPolicy())
        internal set
    var disabledOnSecondary by mutableStateOf(disabledOnSecondary, structuralEqualityPolicy())
        internal set
    var disabledSecondaryVariant by mutableStateOf(disabledSecondaryVariant, structuralEqualityPolicy())
        internal set
    var disabledOnSecondaryVariant by mutableStateOf(disabledOnSecondaryVariant, structuralEqualityPolicy())
        internal set
    var secondaryContainer by mutableStateOf(secondaryContainer, structuralEqualityPolicy())
        internal set
    var onSecondaryContainer by mutableStateOf(onSecondaryContainer, structuralEqualityPolicy())
        internal set
    var secondaryContainerVariant by mutableStateOf(secondaryContainerVariant, structuralEqualityPolicy())
        internal set
    var onSecondaryContainerVariant by mutableStateOf(onSecondaryContainerVariant, structuralEqualityPolicy())
        internal set
    var tertiaryContainer by mutableStateOf(tertiaryContainer, structuralEqualityPolicy())
        internal set
    var onTertiaryContainer by mutableStateOf(onTertiaryContainer, structuralEqualityPolicy())
        internal set
    var tertiaryContainerVariant by mutableStateOf(tertiaryContainerVariant, structuralEqualityPolicy())
        internal set
    var background by mutableStateOf(background, structuralEqualityPolicy())
        internal set
    var onBackground by mutableStateOf(onBackground, structuralEqualityPolicy())
        internal set
    var onBackgroundVariant by mutableStateOf(onBackgroundVariant, structuralEqualityPolicy())
        internal set
    var surface by mutableStateOf(surface, structuralEqualityPolicy())
        internal set
    var onSurface by mutableStateOf(onSurface, structuralEqualityPolicy())
        internal set
    var surfaceVariant by mutableStateOf(surfaceVariant, structuralEqualityPolicy())
        internal set
    var onSurfaceSecondary by mutableStateOf(onSurfaceSecondary, structuralEqualityPolicy())
        internal set
    var onSurfaceVariantSummary by mutableStateOf(onSurfaceVariantSummary, structuralEqualityPolicy())
        internal set
    var onSurfaceVariantActions by mutableStateOf(onSurfaceVariantActions, structuralEqualityPolicy())
        internal set
    var disabledOnSurface by mutableStateOf(disabledOnSurface, structuralEqualityPolicy())
        internal set
    var surfaceContainer by mutableStateOf(surfaceContainer, structuralEqualityPolicy())
        internal set
    var onSurfaceContainer by mutableStateOf(onSurfaceContainer, structuralEqualityPolicy())
        internal set
    var onSurfaceContainerVariant by mutableStateOf(onSurfaceContainerVariant, structuralEqualityPolicy())
        internal set
    var surfaceContainerHigh by mutableStateOf(surfaceContainerHigh, structuralEqualityPolicy())
        internal set
    var onSurfaceContainerHigh by mutableStateOf(onSurfaceContainerHigh, structuralEqualityPolicy())
        internal set
    var surfaceContainerHighest by mutableStateOf(surfaceContainerHighest, structuralEqualityPolicy())
        internal set
    var onSurfaceContainerHighest by mutableStateOf(onSurfaceContainerHighest, structuralEqualityPolicy())
        internal set
    var outline by mutableStateOf(outline, structuralEqualityPolicy())
        internal set
    var dividerLine by mutableStateOf(dividerLine, structuralEqualityPolicy())
        internal set
    var windowDimming by mutableStateOf(windowDimming, structuralEqualityPolicy())
        internal set
    var sliderKeyPoint by mutableStateOf(sliderKeyPoint, structuralEqualityPolicy())
        internal set
    var sliderKeyPointForeground by mutableStateOf(sliderKeyPointForeground, structuralEqualityPolicy())
        internal set
    var sliderBackground by mutableStateOf(sliderBackground, structuralEqualityPolicy())
        internal set

    fun copy(
        primary: Color = this.primary,
        onPrimary: Color = this.onPrimary,
        primaryVariant: Color = this.primaryVariant,
        onPrimaryVariant: Color = this.onPrimaryVariant,
        error: Color = this.error,
        onError: Color = this.onError,
        errorContainer: Color = this.errorContainer,
        onErrorContainer: Color = this.onErrorContainer,
        disabledPrimary: Color = this.disabledPrimary,
        disabledOnPrimary: Color = this.disabledOnPrimary,
        disabledPrimaryButton: Color = this.disabledPrimaryButton,
        disabledOnPrimaryButton: Color = this.disabledOnPrimaryButton,
        disabledPrimarySlider: Color = this.disabledPrimarySlider,
        primaryContainer: Color = this.primaryContainer,
        onPrimaryContainer: Color = this.onPrimaryContainer,
        secondary: Color = this.secondary,
        onSecondary: Color = this.onSecondary,
        secondaryVariant: Color = this.secondaryVariant,
        onSecondaryVariant: Color = this.onSecondaryVariant,
        disabledSecondary: Color = this.disabledSecondary,
        disabledOnSecondary: Color = this.disabledOnSecondary,
        disabledSecondaryVariant: Color = this.disabledSecondaryVariant,
        disabledOnSecondaryVariant: Color = this.disabledOnSecondaryVariant,
        secondaryContainer: Color = this.secondaryContainer,
        onSecondaryContainer: Color = this.onSecondaryContainer,
        secondaryContainerVariant: Color = this.secondaryContainerVariant,
        onSecondaryContainerVariant: Color = this.onSecondaryContainerVariant,
        tertiaryContainer: Color = this.tertiaryContainer,
        onTertiaryContainer: Color = this.onTertiaryContainer,
        tertiaryContainerVariant: Color = this.tertiaryContainerVariant,
        background: Color = this.background,
        onBackground: Color = this.onBackground,
        onBackgroundVariant: Color = this.onBackgroundVariant,
        surface: Color = this.surface,
        onSurface: Color = this.onSurface,
        surfaceVariant: Color = this.surfaceVariant,
        onSurfaceSecondary: Color = this.onSurfaceSecondary,
        onSurfaceVariantSummary: Color = this.onSurfaceVariantSummary,
        onSurfaceVariantActions: Color = this.onSurfaceVariantActions,
        disabledOnSurface: Color = this.disabledOnSurface,
        surfaceContainer: Color = this.surfaceContainer,
        onSurfaceContainer: Color = this.onSurfaceContainer,
        onSurfaceContainerVariant: Color = this.onSurfaceContainerVariant,
        surfaceContainerHigh: Color = this.surfaceContainerHigh,
        onSurfaceContainerHigh: Color = this.onSurfaceContainerHigh,
        surfaceContainerHighest: Color = this.surfaceContainerHighest,
        onSurfaceContainerHighest: Color = this.onSurfaceContainerHighest,
        outline: Color = this.outline,
        dividerLine: Color = this.dividerLine,
        windowDimming: Color = this.windowDimming,
        sliderKeyPoint: Color = this.sliderKeyPoint,
        sliderKeyPointForeground: Color = this.sliderKeyPointForeground,
        sliderBackground: Color = this.sliderBackground,
    ): Colors = Colors(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryVariant,
        onPrimaryVariant = onPrimaryVariant,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        disabledPrimary = disabledPrimary,
        disabledOnPrimary = disabledOnPrimary,
        disabledPrimaryButton = disabledPrimaryButton,
        disabledOnPrimaryButton = disabledOnPrimaryButton,
        disabledPrimarySlider = disabledPrimarySlider,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryVariant = secondaryVariant,
        onSecondaryVariant = onSecondaryVariant,
        disabledSecondary = disabledSecondary,
        disabledOnSecondary = disabledOnSecondary,
        disabledSecondaryVariant = disabledSecondaryVariant,
        disabledOnSecondaryVariant = disabledOnSecondaryVariant,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        secondaryContainerVariant = secondaryContainerVariant,
        onSecondaryContainerVariant = onSecondaryContainerVariant,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        tertiaryContainerVariant = tertiaryContainerVariant,
        background = background,
        onBackground = onBackground,
        onBackgroundVariant = onBackgroundVariant,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceSecondary = onSurfaceSecondary,
        onSurfaceVariantSummary = onSurfaceVariantSummary,
        onSurfaceVariantActions = onSurfaceVariantActions,
        disabledOnSurface = disabledOnSurface,
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = onSurfaceContainer,
        onSurfaceContainerVariant = onSurfaceContainerVariant,
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurfaceContainerHighest = onSurfaceContainerHighest,
        outline = outline,
        dividerLine = dividerLine,
        windowDimming = windowDimming,
        sliderKeyPoint = sliderKeyPoint,
        sliderKeyPointForeground = sliderKeyPointForeground,
        sliderBackground = sliderBackground,
    )
}

fun lightColorScheme(
    primary: Color = Color(0xFF0066FF),
    onPrimary: Color = Color(0xFFFFFFFF),
    primaryVariant: Color = Color(0xFF0066FF),
    onPrimaryVariant: Color = Color(0xFFFFFFFF),
    error: Color = Color(0xFFE94634),
    onError: Color = Color(0xFFFFFFFF),
    errorContainer: Color = Color(0xFFFDF6F4),
    onErrorContainer: Color = Color(0xFF410002),
    disabledPrimary: Color = Color(0xFFE6EFFF),
    disabledOnPrimary: Color = Color(0xFFE6EFFF),
    disabledPrimaryButton: Color = Color(0xFFE6EFFF),
    disabledOnPrimaryButton: Color = Color(0xFFFFFFFF),
    disabledPrimarySlider: Color = Color(0xFFCCE0FF),
    primaryContainer: Color = Color(0xFFE6EFFF),
    onPrimaryContainer: Color = Color(0xFF003D99),
    secondary: Color = Color(0xFFE6E6E6),
    onSecondary: Color = Color(0xFFFFFFFF),
    secondaryVariant: Color = Color(0xFFF2F2F2),
    onSecondaryVariant: Color = Color(0xFF111111),
    disabledSecondary: Color = Color(0xFFF2F2F2),
    disabledOnSecondary: Color = Color(0xFFFCFCFC),
    disabledSecondaryVariant: Color = Color(0xFFF2F2F2),
    disabledOnSecondaryVariant: Color = Color(0xFFB2B2B2),
    secondaryContainer: Color = Color(0xFFE6EFFF),
    onSecondaryContainer: Color = Color(0xFF003D99),
    secondaryContainerVariant: Color = Color(0xFFE6EFFF),
    onSecondaryContainerVariant: Color = Color(0xFF003D99),
    tertiaryContainer: Color = Color(0xFFEEEEEE),
    onTertiaryContainer: Color = Color(0xFF111111),
    tertiaryContainerVariant: Color = Color(0xFFEEEEEE),
    background: Color = Color(0xFFFFFFFF),
    onBackground: Color = Color(0xFF111111),
    onBackgroundVariant: Color = Color(0xFF666666),
    surface: Color = Color(0xFFFFFFFF),
    onSurface: Color = Color(0xFF111111),
    surfaceVariant: Color = Color(0xFFF5F5F5),
    onSurfaceSecondary: Color = Color(0xCC111111),
    onSurfaceVariantSummary: Color = Color(0xFF666666),
    onSurfaceVariantActions: Color = Color(0x66111111),
    disabledOnSurface: Color = Color(0xFFB2B2B2),
    surfaceContainer: Color = Color(0xFFF5F5F5),
    onSurfaceContainer: Color = Color(0xFF111111),
    onSurfaceContainerVariant: Color = Color(0xFF666666),
    surfaceContainerHigh: Color = Color(0xFFEEEEEE),
    onSurfaceContainerHigh: Color = Color(0xFF666666),
    surfaceContainerHighest: Color = Color(0xFFE0E0E0),
    onSurfaceContainerHighest: Color = Color(0xFF111111),
    outline: Color = Color(0xFFB8B8B8),
    dividerLine: Color = Color(0xFFEEEEEE),
    windowDimming: Color = Color(0x4D000000),
    sliderKeyPoint: Color = Color(0x4D0066FF),
    sliderKeyPointForeground: Color = Color(0xFF0066FF),
    sliderBackground: Color = Color(0x0F000000),
): Colors = Colors(
    primary = primary,
    onPrimary = onPrimary,
    primaryVariant = primaryVariant,
    onPrimaryVariant = onPrimaryVariant,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    disabledPrimary = disabledPrimary,
    disabledOnPrimary = disabledOnPrimary,
    disabledPrimaryButton = disabledPrimaryButton,
    disabledOnPrimaryButton = disabledOnPrimaryButton,
    disabledPrimarySlider = disabledPrimarySlider,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryVariant = secondaryVariant,
    onSecondaryVariant = onSecondaryVariant,
    disabledSecondary = disabledSecondary,
    disabledOnSecondary = disabledOnSecondary,
    disabledSecondaryVariant = disabledSecondaryVariant,
    disabledOnSecondaryVariant = disabledOnSecondaryVariant,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    secondaryContainerVariant = secondaryContainerVariant,
    onSecondaryContainerVariant = onSecondaryContainerVariant,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    tertiaryContainerVariant = tertiaryContainerVariant,
    background = background,
    onBackground = onBackground,
    onBackgroundVariant = onBackgroundVariant,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceSecondary = onSurfaceSecondary,
    onSurfaceVariantSummary = onSurfaceVariantSummary,
    onSurfaceVariantActions = onSurfaceVariantActions,
    disabledOnSurface = disabledOnSurface,
    surfaceContainer = surfaceContainer,
    onSurfaceContainer = onSurfaceContainer,
    onSurfaceContainerVariant = onSurfaceContainerVariant,
    surfaceContainerHigh = surfaceContainerHigh,
    onSurfaceContainerHigh = onSurfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    onSurfaceContainerHighest = onSurfaceContainerHighest,
    outline = outline,
    dividerLine = dividerLine,
    windowDimming = windowDimming,
    sliderKeyPoint = sliderKeyPoint,
    sliderKeyPointForeground = sliderKeyPointForeground,
    sliderBackground = sliderBackground,
)

fun darkColorScheme(
    primary: Color = Color(0xFF4D94FF),
    onPrimary: Color = Color(0xFFFFFFFF),
    primaryVariant: Color = Color(0xFF4D94FF),
    onPrimaryVariant: Color = Color(0xFFFFFFFF),
    error: Color = Color(0xFFF12522),
    onError: Color = Color(0xFFFFFFFF),
    errorContainer: Color = Color(0xFF2E0603),
    onErrorContainer: Color = Color(0xFFFFDAD6),
    disabledPrimary: Color = Color(0xFF253E64),
    disabledOnPrimary: Color = Color(0xFF677993),
    disabledPrimaryButton: Color = Color(0xFF253E64),
    disabledOnPrimaryButton: Color = Color(0xFF677893),
    disabledPrimarySlider: Color = Color(0xFF44587C),
    primaryContainer: Color = Color(0xFF1A2B4A),
    onPrimaryContainer: Color = Color(0xFF99C2FF),
    secondary: Color = Color(0xFF505050),
    onSecondary: Color = Color(0xFFFFFFFF),
    secondaryVariant: Color = Color(0xFF434343),
    onSecondaryVariant: Color = Color(0xFFD9D9D9),
    disabledSecondary: Color = Color(0xFF3F3F3F),
    disabledOnSecondary: Color = Color(0xFF797979),
    disabledSecondaryVariant: Color = Color(0xFF404040),
    disabledOnSecondaryVariant: Color = Color(0xFF707170),
    secondaryContainer: Color = Color(0xFF1A2B4A),
    onSecondaryContainer: Color = Color(0xFF99C2FF),
    secondaryContainerVariant: Color = Color(0xFF1A2B4A),
    onSecondaryContainerVariant: Color = Color(0xFF99C2FF),
    tertiaryContainer: Color = Color(0xFF2C2C2E),
    onTertiaryContainer: Color = Color(0xFFF5F5F5),
    tertiaryContainerVariant: Color = Color(0xFF2C2C2E),
    background: Color = Color(0xFF0C0C0C),
    onBackground: Color = Color(0xFFFFFFFF),
    onBackgroundVariant: Color = Color(0xFF8A8A8A),
    surface: Color = Color(0xFF0C0C0C),
    onSurface: Color = Color(0xFFFFFFFF),
    surfaceVariant: Color = Color(0xFF1C1C1E),
    onSurfaceSecondary: Color = Color(0xCCFFFFFF),
    onSurfaceVariantSummary: Color = Color(0xFF8A8A8A),
    onSurfaceVariantActions: Color = Color(0x66FFFFFF),
    disabledOnSurface: Color = Color(0xFF666666),
    surfaceContainer: Color = Color(0xFF1C1C1E),
    onSurfaceContainer: Color = Color(0xFFFFFFFF),
    onSurfaceContainerVariant: Color = Color(0xFF8A8A8A),
    surfaceContainerHigh: Color = Color(0xFF2C2C2E),
    onSurfaceContainerHigh: Color = Color(0xFF8A8A8A),
    surfaceContainerHighest: Color = Color(0xFF3A3A3C),
    onSurfaceContainerHighest: Color = Color(0xFFFFFFFF),
    outline: Color = Color(0xFF5A5A5C),
    dividerLine: Color = Color(0xFF2C2C2E),
    windowDimming: Color = Color(0x99000000),
    sliderKeyPoint: Color = Color(0x4D4D94FF),
    sliderKeyPointForeground: Color = Color(0xFF4D94FF),
    sliderBackground: Color = Color(0x26FFFFFF),
): Colors = Colors(
    primary = primary,
    onPrimary = onPrimary,
    primaryVariant = primaryVariant,
    onPrimaryVariant = onPrimaryVariant,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    disabledPrimary = disabledPrimary,
    disabledOnPrimary = disabledOnPrimary,
    disabledPrimaryButton = disabledPrimaryButton,
    disabledOnPrimaryButton = disabledOnPrimaryButton,
    disabledPrimarySlider = disabledPrimarySlider,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryVariant = secondaryVariant,
    onSecondaryVariant = onSecondaryVariant,
    disabledSecondary = disabledSecondary,
    disabledOnSecondary = disabledOnSecondary,
    disabledSecondaryVariant = disabledSecondaryVariant,
    disabledOnSecondaryVariant = disabledOnSecondaryVariant,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    secondaryContainerVariant = secondaryContainerVariant,
    onSecondaryContainerVariant = onSecondaryContainerVariant,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    tertiaryContainerVariant = tertiaryContainerVariant,
    background = background,
    onBackground = onBackground,
    onBackgroundVariant = onBackgroundVariant,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceSecondary = onSurfaceSecondary,
    onSurfaceVariantSummary = onSurfaceVariantSummary,
    onSurfaceVariantActions = onSurfaceVariantActions,
    disabledOnSurface = disabledOnSurface,
    surfaceContainer = surfaceContainer,
    onSurfaceContainer = onSurfaceContainer,
    onSurfaceContainerVariant = onSurfaceContainerVariant,
    surfaceContainerHigh = surfaceContainerHigh,
    onSurfaceContainerHigh = onSurfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
    onSurfaceContainerHighest = onSurfaceContainerHighest,
    outline = outline,
    dividerLine = dividerLine,
    windowDimming = windowDimming,
    sliderKeyPoint = sliderKeyPoint,
    sliderKeyPointForeground = sliderKeyPointForeground,
    sliderBackground = sliderBackground,
)
